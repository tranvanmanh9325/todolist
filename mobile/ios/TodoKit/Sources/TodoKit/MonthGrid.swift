import Foundation

public enum MonthGrid {
    /// The days of the month containing `month`, in weeks starting on the calendar's first weekday;
    /// `nil` marks a cell outside the month.
    public static func cells(for month: Date, calendar: Calendar) -> [Date?] {
        guard let start = calendar.dateInterval(of: .month, for: month)?.start,
              let days = calendar.range(of: .day, in: .month, for: start) else { return [] }
        let leading = (calendar.component(.weekday, from: start) - calendar.firstWeekday + 7) % 7
        var cells = [Date?](repeating: nil, count: leading)
        cells += days.map { calendar.date(byAdding: .day, value: $0 - 1, to: start) }
        cells += [Date?](repeating: nil, count: (7 - cells.count % 7) % 7)
        return cells
    }
}
