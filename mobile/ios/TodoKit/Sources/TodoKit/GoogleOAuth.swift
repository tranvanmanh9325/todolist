import Foundation
#if canImport(FoundationNetworking)
import FoundationNetworking
#endif

/// Google sign-in for native apps: the authorization code flow with PKCE, in the system browser.
public struct GoogleOAuth: Sendable {
    public let clientId: String

    public init(clientId: String) {
        self.clientId = clientId
    }

    /// The reversed client ID, which Google accepts as an iOS redirect scheme.
    public var callbackScheme: String {
        clientId.split(separator: ".").reversed().joined(separator: ".")
    }

    var redirectURI: String { callbackScheme + ":/oauth2redirect" }

    /// `challenge` is the base64url SHA-256 of the verifier.
    public func authorizationURL(challenge: String, state: String) -> URL? {
        var parts = URLComponents(string: "https://accounts.google.com/o/oauth2/v2/auth")
        parts?.queryItems = [
            URLQueryItem(name: "client_id", value: clientId),
            URLQueryItem(name: "redirect_uri", value: redirectURI),
            URLQueryItem(name: "response_type", value: "code"),
            URLQueryItem(name: "scope", value: "openid email profile"),
            URLQueryItem(name: "code_challenge", value: challenge),
            URLQueryItem(name: "code_challenge_method", value: "S256"),
            URLQueryItem(name: "state", value: state),
        ]
        return parts?.url
    }

    /// The code from the redirect, or nil when the state does not match the request that was made.
    public func code(from callback: URL, state: String) -> String? {
        let items = URLComponents(url: callback, resolvingAgainstBaseURL: false)?.queryItems ?? []
        func value(_ name: String) -> String? { items.first { $0.name == name }?.value }
        guard value("state") == state else { return nil }
        return value("code")
    }

    func tokenRequest(code: String, verifier: String) -> URLRequest {
        var request = URLRequest(url: URL(string: "https://oauth2.googleapis.com/token")!)
        request.httpMethod = "POST"
        request.setValue("application/x-www-form-urlencoded", forHTTPHeaderField: "Content-Type")
        var allowed = CharacterSet.alphanumerics
        allowed.insert(charactersIn: "-._~")
        let fields = [
            ("client_id", clientId), ("code", code), ("code_verifier", verifier),
            ("grant_type", "authorization_code"), ("redirect_uri", redirectURI),
        ]
        request.httpBody = Data(fields.map { "\($0)=\($1.addingPercentEncoding(withAllowedCharacters: allowed) ?? "")" }
            .joined(separator: "&").utf8)
        return request
    }

    public func idToken(code: String, verifier: String, transport: Transport = urlSessionTransport) async throws -> String {
        struct Response: Decodable { let id_token: String }
        let (data, status) = try await transport(tokenRequest(code: code, verifier: verifier))
        guard status == 200, let response = try? JSONDecoder().decode(Response.self, from: data) else {
            throw APIError(status: status, code: "UNKNOWN")
        }
        return response.id_token
    }
}
