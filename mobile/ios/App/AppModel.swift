import Foundation
import Observation
import TodoKit
import UserNotifications

@MainActor @Observable
final class AppModel {
    private let client: APIClient

    var signedIn: Bool
    var tasks: [TodoTask] = []
    var projects: [Project] = []
    var focusDays: [DailyFocus] = []
    let focus = FocusStore()
    var busy = false
    var errorCode: String?

    init() {
        let configured = Bundle.main.object(forInfoDictionaryKey: "APIBaseURL") as? String
        let url = configured.flatMap(URL.init(string:)) ?? URL(string: "http://localhost:5173")!
        client = APIClient(baseURL: url, store: KeychainStore())
        signedIn = client.hasSession
        focus.record = { [weak self] session in
            Task { await self?.perform(reload: true) { try await $0.recordFocus(session) } }
        }
        if signedIn { focus.restore() }
    }

    /// Every `error.<code>` key in the string catalog.
    private static let translatedCodes: Set<String> = [
        "UNKNOWN", "NETWORK", "BAD_CREDENTIALS", "EMAIL_TAKEN", "CODE_INVALID", "RESET_TOKEN_INVALID", "WRONG_PASSWORD", "RATE_LIMITED", "VALIDATION_FAILED", "CONFLICT", "SESSION_EXPIRED",
    ]

    /// Runs a client call, tracking progress, the error code and whether the session survived.
    @discardableResult
    func perform(reload: Bool = false, _ action: @Sendable (APIClient) async throws -> Void) async -> Bool {
        busy = true
        errorCode = nil
        defer {
            busy = false
            signedIn = client.hasSession
            if !signedIn {
                tasks = []
                projects = []
                focusDays = []
            }
        }
        do {
            try await action(client)
            if reload && client.hasSession {
                tasks = try await client.tasks()
                projects = try await client.projects()
                let weekStart = Calendar.current.date(byAdding: .day, value: -6, to: Date()) ?? Date()
                focusDays = try await client.focusDays(from: Dates.day(weekStart))
                await scheduleReminders()
            }
            return true
        } catch {
            let code = (error as? APIError)?.code ?? "UNKNOWN"
            errorCode = Self.translatedCodes.contains(code) ? code : "UNKNOWN"
            return false
        }
    }

    func refresh() async {
        await perform(reload: true) { _ in }
    }

    func logout() async {
        UNUserNotificationCenter.current().removeAllPendingNotificationRequests()
        focus.clear()
        await perform { await $0.logout() }
    }

    func deleteAccount() async {
        UNUserNotificationCenter.current().removeAllPendingNotificationRequests()
        focus.clear()
        await perform { try await $0.deleteAccount() }
    }

    /// iOS keeps at most 64 pending notifications, so only the soonest are scheduled.
    private func scheduleReminders() async {
        let center = UNUserNotificationCenter.current()
        guard (try? await center.requestAuthorization(options: [.alert, .sound])) == true else { return }
        center.removeAllPendingNotificationRequests()
        focus.scheduleNotification()
        let upcoming = tasks
            .filter { $0.completedAt == nil }
            .compactMap { task in task.reminderDate().map { (task, $0) } }
            .filter { $0.1 > Date() }
            .sorted { $0.1 < $1.1 }
            .prefix(64)
        for (task, date) in upcoming {
            let content = UNMutableNotificationContent()
            content.title = task.title
            content.sound = .default
            let parts = Calendar.current.dateComponents([.year, .month, .day, .hour, .minute], from: date)
            let trigger = UNCalendarNotificationTrigger(dateMatching: parts, repeats: false)
            try? await center.add(UNNotificationRequest(identifier: "task-\(task.id)", content: content, trigger: trigger))
        }
    }
}
