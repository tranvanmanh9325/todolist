import Foundation
#if canImport(FoundationNetworking)
import FoundationNetworking
#endif

/// Persists the refresh token. The app backs this with the Keychain.
public protocol TokenStore: Sendable {
    func load() -> String?
    func save(_ token: String?)
}

public typealias Transport = @Sendable (URLRequest) async throws -> (Data, Int)

public struct APIError: Error, Equatable {
    public let status: Int
    public let code: String

    public init(status: Int, code: String) {
        self.status = status
        self.code = code
    }
}

public let urlSessionTransport: Transport = { request in
    do {
        let (data, response) = try await URLSession.shared.data(for: request)
        return (data, (response as? HTTPURLResponse)?.statusCode ?? 0)
    } catch {
        throw APIError(status: 0, code: "NETWORK")
    }
}

public actor APIClient {
    private let baseURL: URL
    private let store: TokenStore
    private let transport: Transport
    private var accessToken: String?
    private var refreshing: Task<Void, Error>?

    public init(baseURL: URL, store: TokenStore, transport: @escaping Transport = urlSessionTransport) {
        self.baseURL = baseURL
        self.store = store
        self.transport = transport
    }

    public nonisolated var hasSession: Bool { store.load() != nil }

    // MARK: Account

    public func login(email: String, password: String) async throws {
        try await open("auth/login", ["email": email, "password": password])
    }

    public func signInWithGoogle(idToken: String) async throws {
        try await open("auth/google", ["idToken": idToken])
    }

    public func register(name: String, email: String, password: String) async throws {
        try await open("auth/register", ["name": name, "email": email, "password": password])
    }

    public func forgotPassword(email: String) async throws {
        _ = try await send("POST", "auth/password/forgot", body: ["email": email])
    }

    public func verifyCode(email: String, code: String) async throws -> String {
        struct Response: Decodable { let resetToken: String }
        let data = try await send("POST", "auth/password/verify", body: ["email": email, "code": code])
        return try JSONDecoder().decode(Response.self, from: data).resetToken
    }

    public func resetPassword(token: String, password: String) async throws {
        _ = try await send("POST", "auth/password/reset", body: ["resetToken": token, "password": password])
    }

    public func logout() async {
        if let token = store.load() {
            _ = try? await send("POST", "auth/logout", body: ["refreshToken": token])
        }
        clear()
    }

    public func deleteAccount() async throws {
        _ = try await authorized("DELETE", "me")
        clear()
    }

    // MARK: Tasks and projects

    public func tasks() async throws -> [TodoTask] {
        try JSONDecoder().decode([TodoTask].self, from: try await authorized("GET", "tasks"))
    }

    public func projects() async throws -> [Project] {
        try JSONDecoder().decode([Project].self, from: try await authorized("GET", "projects"))
    }

    public func save(_ input: TaskInput, id: Int? = nil) async throws {
        _ = try await authorized(id == nil ? "POST" : "PUT", id.map { "tasks/\($0)" } ?? "tasks", body: input)
    }

    public func setCompleted(_ completed: Bool, id: Int) async throws {
        _ = try await authorized("POST", "tasks/\(id)/\(completed ? "complete" : "reopen")")
    }

    public func deleteTask(id: Int) async throws {
        _ = try await authorized("DELETE", "tasks/\(id)")
    }

    public func createProject(name: String, color: String) async throws {
        _ = try await authorized("POST", "projects", body: ["name": name, "color": color])
    }

    // MARK: Focus

    public func focusDays(from day: String) async throws -> [DailyFocus] {
        try JSONDecoder().decode([DailyFocus].self, from: try await authorized("GET", "focus-sessions", query: ["from": day]))
    }

    public func recordFocus(_ input: FocusInput) async throws {
        _ = try await authorized("POST", "focus-sessions", body: input)
    }

    // MARK: Plumbing

    private func open(_ path: String, _ body: [String: String]) async throws {
        accept(try JSONDecoder().decode(Session.self, from: try await send("POST", path, body: body)))
    }

    private func accept(_ session: Session) {
        accessToken = session.accessToken
        store.save(session.refreshToken)
    }

    private func clear() {
        accessToken = nil
        store.save(nil)
    }

    private func authorized(_ method: String, _ path: String, query: [String: String] = [:], body: (any Encodable & Sendable)? = nil) async throws -> Data {
        if accessToken == nil { try await refresh() }
        let used = accessToken
        do {
            return try await send(method, path, query: query, body: body, token: used)
        } catch let error as APIError where error.status == 401 {
            // Another request may already have renewed the token while this one was in flight.
            if accessToken == used { try await refresh() }
            return try await send(method, path, query: query, body: body, token: accessToken)
        }
    }

    /// Single-flight: each refresh token works only once, so concurrent callers share one request.
    private func refresh() async throws {
        if let refreshing { return try await refreshing.value }
        let task = Task {
            guard let token = store.load() else { throw APIError(status: 401, code: "SESSION_EXPIRED") }
            do {
                let data = try await send("POST", "auth/refresh", body: ["refreshToken": token])
                accept(try JSONDecoder().decode(Session.self, from: data))
            } catch let error as APIError where error.status == 401 {
                clear()
                throw error
            }
        }
        refreshing = task
        defer { refreshing = nil }
        try await task.value
    }

    private func send(_ method: String, _ path: String, query: [String: String] = [:], body: (any Encodable & Sendable)? = nil, token: String? = nil) async throws -> Data {
        var url = baseURL.appendingPathComponent("api/v1/" + path)
        if !query.isEmpty, var parts = URLComponents(url: url, resolvingAgainstBaseURL: false) {
            parts.queryItems = query.map { URLQueryItem(name: $0.key, value: $0.value) }
            url = parts.url ?? url
        }
        var request = URLRequest(url: url)
        request.httpMethod = method
        if let body {
            request.setValue("application/json", forHTTPHeaderField: "Content-Type")
            request.httpBody = try JSONEncoder().encode(body)
        }
        if let token { request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization") }
        let (data, status) = try await transport(request)
        guard (200..<300).contains(status) else {
            struct Problem: Decodable { let code: String? }
            let code = (try? JSONDecoder().decode(Problem.self, from: data))?.code
            throw APIError(status: status, code: code ?? "UNKNOWN")
        }
        return data
    }
}
