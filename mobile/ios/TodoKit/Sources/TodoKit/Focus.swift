import Foundation

public struct DailyFocus: Codable, Sendable, Equatable {
    public let day: String
    public let minutes: Int
    public let sessions: Int
}

public struct FocusInput: Codable, Sendable, Equatable {
    public let taskId: Int?
    public let minutes: Int
    public let day: String

    public init(taskId: Int?, minutes: Int, day: String) {
        self.taskId = taskId
        self.minutes = minutes
        self.day = day
    }
}

public struct FocusTimer: Codable, Sendable, Equatable {
    public static let defaultMinutes = 25
    public static let breakMinutes = 5

    public let taskId: Int?
    public let title: String
    public let onBreak: Bool
    public let total: TimeInterval
    /// Set while running; an absolute time keeps the timer right after the app has been closed.
    public private(set) var endsAt: Date?
    /// Time left while paused.
    public private(set) var left: TimeInterval

    public init(taskId: Int?, title: String, minutes: Int, onBreak: Bool = false, now: Date = Date()) {
        self.taskId = taskId
        self.title = title
        self.onBreak = onBreak
        total = TimeInterval(minutes * 60)
        left = total
        endsAt = now.addingTimeInterval(total)
    }

    public func timeLeft(at now: Date = Date()) -> TimeInterval {
        min(max(endsAt?.timeIntervalSince(now) ?? left, 0), left)
    }

    public mutating func pause(at now: Date = Date()) {
        left = timeLeft(at: now)
        endsAt = nil
    }

    public mutating func resume(at now: Date = Date()) {
        endsAt = now.addingTimeInterval(left)
    }

    /// Whole minutes actually spent, which is what gets recorded.
    public func spentMinutes(at now: Date = Date()) -> Int {
        Int((total - timeLeft(at: now)) / 60)
    }

    /// 04:59, or 1:04:59 from an hour up.
    public static func clock(_ interval: TimeInterval) -> String {
        let seconds = Int(interval.rounded(.up))
        let rest = String(format: "%02d:%02d", seconds / 60 % 60, seconds % 60)
        return seconds >= 3600 ? "\(seconds / 3600):\(rest)" : rest
    }
}
