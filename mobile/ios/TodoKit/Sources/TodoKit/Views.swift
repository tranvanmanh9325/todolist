import Foundation

public enum TaskView: String, CaseIterable, Sendable {
    case inbox, today, upcoming, completed
}

public enum Dates {
    /// Calendar date in the given time zone as yyyy-MM-dd; sorts and compares as a string.
    public static func day(_ date: Date, calendar: Calendar = .current) -> String {
        let parts = calendar.dateComponents([.year, .month, .day], from: date)
        return String(format: "%04d-%02d-%02d", parts.year ?? 0, parts.month ?? 0, parts.day ?? 0)
    }

    public static func parse(_ day: String, time: String? = nil, calendar: Calendar = .current) -> Date? {
        let date = day.split(separator: "-").compactMap { Int($0) }
        guard date.count == 3 else { return nil }
        let clock = (time ?? "00:00").split(separator: ":").compactMap { Int($0) }
        guard clock.count >= 2 else { return nil }
        return calendar.date(from: DateComponents(year: date[0], month: date[1], day: date[2], hour: clock[0], minute: clock[1]))
    }
}

extension TodoTask {
    public func reminderDate(calendar: Calendar = .current) -> Date? {
        guard let dueDate, let dueTime, let reminderMinutes,
              let due = Dates.parse(dueDate, time: dueTime, calendar: calendar) else { return nil }
        return due.addingTimeInterval(TimeInterval(-reminderMinutes * 60))
    }
}

extension Array where Element == TodoTask {
    public func select(_ view: TaskView, query: String = "", projectId: Int? = nil, today: String = Dates.day(Date())) -> [TodoTask] {
        func byDue(_ a: TodoTask, _ b: TodoTask) -> Bool {
            (a.dueDate ?? "9999", a.dueTime ?? "99", a.priority, a.id) < (b.dueDate ?? "9999", b.dueTime ?? "99", b.priority, b.id)
        }
        let needle = query.trimmingCharacters(in: .whitespaces)
        if !needle.isEmpty {
            return filter {
                $0.title.localizedCaseInsensitiveContains(needle) || $0.description?.localizedCaseInsensitiveContains(needle) == true
            }.sorted(by: byDue)
        }
        if let projectId {
            return filter { $0.completedAt == nil && $0.projectId == projectId }.sorted(by: byDue)
        }
        switch view {
        case .inbox: return filter { $0.completedAt == nil && $0.projectId == nil }.sorted(by: byDue)
        case .today: return filter { $0.completedAt == nil && ($0.dueDate.map { $0 <= today } ?? false) }.sorted(by: byDue)
        case .upcoming: return filter { $0.completedAt == nil && ($0.dueDate.map { $0 > today } ?? false) }.sorted(by: byDue)
        case .completed: return filter { $0.completedAt != nil }.sorted { ($0.completedAt ?? "") > ($1.completedAt ?? "") }
        }
    }
}
