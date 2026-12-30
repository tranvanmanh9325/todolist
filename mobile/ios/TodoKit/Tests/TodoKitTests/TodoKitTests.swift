import Foundation
import Testing
#if canImport(FoundationNetworking)
import FoundationNetworking
#endif
@testable import TodoKit

final class MemoryStore: TokenStore, @unchecked Sendable {
    private let lock = NSLock()
    private var token: String?
    init(_ token: String?) { self.token = token }
    func load() -> String? { lock.withLock { token } }
    func save(_ value: String?) { lock.withLock { token = value } }
}

actor Counter {
    private(set) var value = 0
    func increment() { value += 1 }
}

private let session = Data(#"{"accessToken":"a","refreshToken":"next","user":{"id":1,"name":"n","email":"e"}}"#.utf8)

@Suite struct ViewTests {
    let tasks = [
        TodoTask(id: 1, title: "a", dueDate: "2026-12-30"),
        TodoTask(id: 2, title: "b", projectId: 7, dueDate: "2026-12-31"),
        TodoTask(id: 3, title: "c", dueDate: "2027-01-05"),
        TodoTask(id: 4, title: "Buy MILK", completedAt: "2026-12-31T00:00:00Z"),
    ]

    @Test func filtersEachView() {
        func ids(_ view: TaskView, query: String = "", projectId: Int? = nil) -> [Int] {
            tasks.select(view, query: query, projectId: projectId, today: "2026-12-31").map(\.id)
        }
        #expect(ids(.today) == [1, 2])
        #expect(ids(.upcoming) == [3])
        #expect(ids(.inbox) == [1, 3])
        #expect(ids(.completed) == [4])
        #expect(ids(.inbox, projectId: 7) == [2])
        #expect(ids(.inbox, query: "milk") == [4])
    }

    @Test func reminderCanFallOnThePreviousDay() throws {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = try #require(TimeZone(identifier: "UTC"))
        let task = TodoTask(id: 1, title: "a", dueDate: "2027-01-01", dueTime: "00:10:00", reminderMinutes: 30)
        let date = try #require(task.reminderDate(calendar: calendar))
        #expect(Dates.day(date, calendar: calendar) == "2026-12-31")
        #expect(calendar.component(.minute, from: date) == 40)
    }
}

@Suite struct ClientTests {
    @Test func concurrentRequestsRefreshOnce() async throws {
        let refreshes = Counter()
        let store = MemoryStore("first")
        let client = APIClient(baseURL: URL(string: "http://test")!, store: store) { request in
            if request.url!.path.hasSuffix("auth/refresh") {
                await refreshes.increment()
                try await Task.sleep(for: .milliseconds(50))
                return (session, 200)
            }
            return (Data("[]".utf8), 200)
        }
        async let a = client.tasks()
        async let b = client.projects()
        _ = try await (a, b)
        #expect(await refreshes.value == 1)
        #expect(store.load() == "next")
    }

    @Test func rejectedRefreshTokenEndsTheSessionButOutagesDoNot() async {
        for (status, kept) in [(401, false), (503, true)] {
            let store = MemoryStore("old")
            let client = APIClient(baseURL: URL(string: "http://test")!, store: store) { _ in (Data("{}".utf8), status) }
            await #expect(throws: APIError.self) { try await client.tasks() }
            #expect((store.load() != nil) == kept)
        }
    }
}

@Suite struct MonthGridTests {
    @Test func weeksStartOnTheCalendarsFirstWeekday() throws {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = try #require(TimeZone(identifier: "UTC"))
        // 1 December 2026 is a Tuesday.
        let december = try #require(Dates.parse("2026-12-15", calendar: calendar))

        calendar.firstWeekday = 2
        let monday = MonthGrid.cells(for: december, calendar: calendar)
        #expect(monday.count == 35)
        #expect(monday[1].map { Dates.day($0, calendar: calendar) } == "2026-12-01")

        calendar.firstWeekday = 1
        let sunday = MonthGrid.cells(for: december, calendar: calendar)
        #expect(sunday.compactMap { $0 }.count == 31)
        #expect(sunday.count % 7 == 0)
        #expect(sunday[2].map { Dates.day($0, calendar: calendar) } == "2026-12-01")
    }
}

@Suite struct FocusTimerTests {
    @Test func pausedTimeIsNotCounted() {
        let start = Date(timeIntervalSince1970: 0)
        func at(_ minutes: Double) -> Date { start.addingTimeInterval(minutes * 60) }

        var timer = FocusTimer(taskId: nil, title: "", minutes: 25, now: start)
        timer.pause(at: at(10))
        #expect(timer.timeLeft(at: at(60)) == 15 * 60)
        timer.resume(at: at(60))
        #expect(timer.timeLeft(at: at(65)) == 10 * 60)
        #expect(timer.spentMinutes(at: at(65)) == 15)
        #expect(timer.spentMinutes(at: at(999)) == 25)
        #expect(FocusTimer.clock(64 * 60 + 0.5) == "1:04:01")
    }
}

@Suite struct GoogleOAuthTests {
    let google = GoogleOAuth(clientId: "123-abc.apps.googleusercontent.com")

    @Test func acceptsOnlyTheRedirectItAskedFor() throws {
        #expect(google.callbackScheme == "com.googleusercontent.apps.123-abc")
        let url = try #require(google.authorizationURL(challenge: "c", state: "s1")).absoluteString
        #expect(url.contains("code_challenge_method=S256"))
        #expect(url.contains("redirect_uri=com.googleusercontent.apps.123-abc:/oauth2redirect"))

        let callback = try #require(URL(string: "com.googleusercontent.apps.123-abc:/oauth2redirect?state=s1&code=4%2Fxyz"))
        #expect(google.code(from: callback, state: "s1") == "4/xyz")
        #expect(google.code(from: callback, state: "forged") == nil)
    }

    @Test func exchangesTheCodeForAnIdToken() async throws {
        let token = try await google.idToken(code: "4/x+y", verifier: "v") { request in
            let body = String(decoding: request.httpBody ?? Data(), as: UTF8.self)
            #expect(body.contains("code=4%2Fx%2By"))
            #expect(body.contains("code_verifier=v"))
            return (Data(#"{"id_token":"the-token"}"#.utf8), 200)
        }
        #expect(token == "the-token")
    }
}
