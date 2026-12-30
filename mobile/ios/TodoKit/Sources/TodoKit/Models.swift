import Foundation

public struct User: Codable, Sendable, Equatable {
    public let id: Int
    public let name: String
    public let email: String
}

public struct Session: Codable, Sendable {
    public let accessToken: String
    public let refreshToken: String?
    public let user: User
}

public enum RepeatRule: String, Codable, Sendable, CaseIterable {
    case none = "NONE", daily = "DAILY", weekdays = "WEEKDAYS", weekly = "WEEKLY", monthly = "MONTHLY", yearly = "YEARLY"
}

public struct TaskInput: Codable, Sendable, Equatable {
    public var title: String
    public var description: String?
    public var projectId: Int?
    public var priority: Int
    /// yyyy-MM-dd
    public var dueDate: String?
    /// HH:mm[:ss]
    public var dueTime: String?
    public var durationMinutes: Int?
    public var repeatRule: RepeatRule
    public var reminderMinutes: Int?

    public init(title: String = "", description: String? = nil, projectId: Int? = nil, priority: Int = 4,
                dueDate: String? = nil, dueTime: String? = nil, durationMinutes: Int? = nil,
                repeatRule: RepeatRule = .none, reminderMinutes: Int? = nil) {
        self.title = title
        self.description = description
        self.projectId = projectId
        self.priority = priority
        self.dueDate = dueDate
        self.dueTime = dueTime
        self.durationMinutes = durationMinutes
        self.repeatRule = repeatRule
        self.reminderMinutes = reminderMinutes
    }
}

public struct TodoTask: Codable, Sendable, Identifiable, Equatable {
    public let id: Int
    public var title: String
    public var description: String?
    public var projectId: Int?
    public var priority: Int
    public var dueDate: String?
    public var dueTime: String?
    public var durationMinutes: Int?
    public var repeatRule: RepeatRule
    public var reminderMinutes: Int?
    public var completedAt: String?

    public init(id: Int, title: String, description: String? = nil, projectId: Int? = nil, priority: Int = 4,
                dueDate: String? = nil, dueTime: String? = nil, repeatRule: RepeatRule = .none,
                reminderMinutes: Int? = nil, completedAt: String? = nil) {
        self.id = id
        self.title = title
        self.description = description
        self.projectId = projectId
        self.priority = priority
        self.dueDate = dueDate
        self.dueTime = dueTime
        self.durationMinutes = nil
        self.repeatRule = repeatRule
        self.reminderMinutes = reminderMinutes
        self.completedAt = completedAt
    }

    public var input: TaskInput {
        TaskInput(title: title, description: description, projectId: projectId, priority: priority,
                  dueDate: dueDate, dueTime: dueTime, durationMinutes: durationMinutes,
                  repeatRule: repeatRule, reminderMinutes: reminderMinutes)
    }
}

public struct Project: Codable, Sendable, Identifiable, Equatable {
    public let id: Int
    public let name: String
    public let color: String
}
