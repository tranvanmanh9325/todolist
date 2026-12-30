import SwiftUI
import TodoKit

/// The app's own dropdowns, calendar, time wheel, switch and dialog, drawn in Liquid Glass.

/// Locale for dates, matching the language the strings are shown in.
private var uiLocale: Locale {
    let language = Bundle.main.preferredLocalizations.first ?? "en"
    let device = Locale.current
    let matches = device.language.languageCode?.identifier == Locale(identifier: language).language.languageCode?.identifier
    return matches ? device : Locale(identifier: language)
}

/// Due dates are stored as Gregorian yyyy-MM-dd, whatever calendar the device prefers.
private var gregorian: Calendar {
    var calendar = Calendar(identifier: .gregorian)
    calendar.locale = uiLocale
    calendar.firstWeekday = Calendar.current.firstWeekday
    return calendar
}

func displayDate(_ day: String) -> String {
    guard let date = Dates.parse(day, calendar: gregorian) else { return day }
    return date.formatted(.dateTime.day().month(.abbreviated).year().locale(uiLocale))
}

extension Color {
    /// `#RRGGBB`, as project colours are stored.
    init(hex: String) {
        let value = UInt32(hex.dropFirst(), radix: 16) ?? 0x808080
        self.init(red: Double((value >> 16) & 0xFF) / 255, green: Double((value >> 8) & 0xFF) / 255, blue: Double(value & 0xFF) / 255)
    }
}

/// One row of a glass menu.
struct MenuRow: View {
    let label: Text
    var icon: Image?
    var iconTint: Color = .primary
    var selected = false
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: 10) {
                if let icon { icon.foregroundStyle(iconTint).frame(width: 20) }
                label.lineLimit(1)
                Spacer(minLength: 12)
                if selected { Image(systemName: "checkmark").font(.footnote.bold()) }
            }
            .foregroundStyle(selected ? AnyShapeStyle(.tint) : AnyShapeStyle(.primary))
            .fontWeight(selected ? .semibold : .regular)
            .padding(.horizontal, 14)
            .frame(height: 44)
            .background(selected ? AnyShapeStyle(.tint.opacity(0.14)) : AnyShapeStyle(.clear), in: RoundedRectangle(cornerRadius: 14, style: .continuous))
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(selected ? .isSelected : [])
    }
}

/// The body of a popover menu; it scrolls once it outgrows the screen.
struct MenuList<Content: View>: View {
    let rows: Int
    @ViewBuilder let content: Content

    var body: some View {
        ScrollView {
            VStack(spacing: 2) { content }.padding(8)
        }
        .scrollBounceBehavior(.basedOnSize)
        .frame(width: 260, height: min(CGFloat(rows) * 46 + 16, 380))
        .presentationCompactAdaptation(.popover)
    }
}

struct Choice<Value: Hashable>: Identifiable {
    let value: Value
    let label: Text
    var icon: Image?
    var iconTint: Color = .primary
    var id: Value { value }
}

/// A form row that opens a glass menu, in place of `Picker`.
struct GlassSelect<Value: Hashable>: View {
    let title: LocalizedStringKey
    @Binding var selection: Value
    let choices: [Choice<Value>]
    @State private var open = false

    var body: some View {
        let current = choices.first { $0.value == selection }
        Button { open = true } label: {
            HStack(spacing: 8) {
                Text(title).foregroundStyle(.primary)
                Spacer()
                if let icon = current?.icon { icon.foregroundStyle(current?.iconTint ?? .primary) }
                current?.label.foregroundStyle(.secondary).lineLimit(1)
                Image(systemName: "chevron.up.chevron.down").font(.caption2.weight(.semibold)).foregroundStyle(.tertiary)
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .popover(isPresented: $open) {
            MenuList(rows: choices.count) {
                ForEach(choices) { choice in
                    MenuRow(label: choice.label, icon: choice.icon, iconTint: choice.iconTint, selected: choice.value == selection) {
                        selection = choice.value
                        open = false
                    }
                }
            }
        }
    }
}

/// A form row showing a value; tapping it unfolds the calendar or the time wheel below.
struct ValueRow: View {
    let title: LocalizedStringKey
    let value: String
    let open: Bool
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack {
                Text(title).foregroundStyle(.primary)
                Spacer()
                Text(verbatim: value)
                    .monospacedDigit()
                    .padding(.horizontal, 12)
                    .padding(.vertical, 6)
                    .background(.quaternary, in: Capsule())
                    .foregroundStyle(open ? AnyShapeStyle(.tint) : AnyShapeStyle(.primary))
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }
}

struct GlassCalendar: View {
    /// yyyy-MM-dd
    @Binding var day: String
    @State private var month: Date

    init(day: Binding<String>) {
        _day = day
        _month = State(initialValue: Dates.parse(day.wrappedValue, calendar: gregorian) ?? Date())
    }

    var body: some View {
        let calendar = gregorian
        let symbols = calendar.shortStandaloneWeekdaySymbols
        let first = calendar.firstWeekday - 1
        let today = Dates.day(Date(), calendar: calendar)
        let cells = MonthGrid.cells(for: month, calendar: calendar)

        VStack(spacing: 8) {
            HStack {
                step(-1, "chevron.left", "calendar.previous")
                Spacer()
                Text(month.formatted(.dateTime.month(.wide).year().locale(uiLocale)))
                    .font(.headline)
                    .accessibilityAddTraits(.isHeader)
                Spacer()
                step(1, "chevron.right", "calendar.next")
            }
            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 0), count: 7), spacing: 4) {
                ForEach(0..<7, id: \.self) {
                    Text(symbols[(first + $0) % 7]).font(.caption2.weight(.semibold)).foregroundStyle(.secondary).lineLimit(1)
                }
                ForEach(cells.indices, id: \.self) { index in
                    if let date = cells[index] {
                        cell(date, calendar: calendar, today: today)
                    } else {
                        Color.clear.frame(height: 38)
                    }
                }
            }
        }
        .padding(.vertical, 4)
    }

    private func step(_ months: Int, _ icon: String, _ label: LocalizedStringKey) -> some View {
        Button {
            month = gregorian.date(byAdding: .month, value: months, to: month) ?? month
        } label: {
            Image(systemName: icon).frame(width: 44, height: 36).contentShape(Rectangle())
        }
        .buttonStyle(.borderless)
        .accessibilityLabel(Text(label))
    }

    private func cell(_ date: Date, calendar: Calendar, today: String) -> some View {
        let value = Dates.day(date, calendar: calendar)
        let selected = value == day
        return Button { day = value } label: {
            Text(verbatim: "\(calendar.component(.day, from: date))")
                .fontWeight(selected || value == today ? .bold : .regular)
                .foregroundStyle(selected ? AnyShapeStyle(.white) : value == today ? AnyShapeStyle(.tint) : AnyShapeStyle(.primary))
                .frame(width: 38, height: 38)
                .background(selected ? AnyShapeStyle(.tint) : AnyShapeStyle(.clear), in: Circle())
                .overlay(Circle().strokeBorder(.tint, lineWidth: value == today && !selected ? 1 : 0))
                .contentShape(Circle())
        }
        .buttonStyle(.borderless)
        .accessibilityLabel(Text(date.formatted(.dateTime.weekday(.wide).day().month(.wide).year().locale(uiLocale))))
        .accessibilityAddTraits(selected ? .isSelected : [])
    }
}

/// A column of numbers that snaps; the one in the middle band is the value.
private struct Wheel: View {
    let label: LocalizedStringKey
    let count: Int
    @Binding var value: Int
    @State private var position: Int?

    var body: some View {
        ScrollView {
            LazyVStack(spacing: 0) {
                ForEach(0..<count, id: \.self) { number in
                    Text(verbatim: String(format: "%02d", number))
                        .font(number == value ? .title2.weight(.semibold) : .body)
                        .monospacedDigit()
                        .foregroundStyle(number == value ? AnyShapeStyle(.tint) : AnyShapeStyle(.secondary))
                        .frame(maxWidth: .infinity)
                        .frame(height: 44)
                        .contentShape(Rectangle())
                        .onTapGesture { withAnimation { position = number } }
                }
            }
            .scrollTargetLayout()
        }
        .contentMargins(.vertical, 44, for: .scrollContent)
        .scrollTargetBehavior(.viewAligned)
        .scrollPosition(id: $position, anchor: .center)
        .scrollIndicators(.hidden)
        .frame(width: 80, height: 132)
        .onAppear { position = value }
        .onChange(of: position) { _, new in
            if let new { value = new }
        }
        .accessibilityElement()
        .accessibilityLabel(Text(label))
        .accessibilityValue(Text(verbatim: "\(value)"))
        .accessibilityAdjustableAction { direction in
            position = (value + (direction == .increment ? 1 : count - 1)) % count
        }
    }
}

struct GlassTimeWheel: View {
    /// HH:mm[:ss]
    @Binding var time: String

    var body: some View {
        HStack {
            Wheel(label: "time.hour", count: 24, value: part(0))
            Text(verbatim: ":").font(.title2)
            Wheel(label: "time.minute", count: 60, value: part(1))
        }
        .frame(maxWidth: .infinity)
        .background(Capsule().fill(.quaternary).frame(height: 44))
    }

    private var parts: [Int] {
        let values = time.split(separator: ":").compactMap { Int($0) }
        return values.count >= 2 ? values : [9, 0]
    }

    private func part(_ index: Int) -> Binding<Int> {
        Binding(get: { parts[index] }, set: { new in
            var next = parts
            next[index] = new
            time = String(format: "%02d:%02d", next[0], next[1])
        })
    }
}

/// A glass capsule switch. VoiceOver still sees a standard switch.
struct GlassToggleStyle: ToggleStyle {
    func makeBody(configuration: Configuration) -> some View {
        Button {
            withAnimation(.bouncy(duration: 0.3)) { configuration.isOn.toggle() }
        } label: {
            HStack {
                configuration.label.foregroundStyle(.primary)
                Spacer()
                Capsule()
                    .fill(configuration.isOn ? AnyShapeStyle(.tint) : AnyShapeStyle(.quaternary))
                    .overlay(Capsule().strokeBorder(.white.opacity(0.35), lineWidth: 1))
                    .frame(width: 52, height: 32)
                    .overlay(alignment: configuration.isOn ? .trailing : .leading) {
                        Circle().fill(.white.gradient).shadow(color: .black.opacity(0.25), radius: 2, y: 1).padding(3)
                    }
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityRepresentation {
            Toggle(isOn: configuration.$isOn) { configuration.label }.toggleStyle(.switch)
        }
    }
}

/// A centred glass panel, in place of system alerts.
struct GlassDialog<Content: View>: View {
    let title: LocalizedStringKey
    let confirm: LocalizedStringKey
    var confirmDisabled = false
    let onCancel: () -> Void
    let onConfirm: () -> Void
    @ViewBuilder var content: Content

    var body: some View {
        ZStack {
            Color.black.opacity(0.35)
                .ignoresSafeArea()
                .onTapGesture(perform: onCancel)
                .accessibilityHidden(true)
            VStack(spacing: 16) {
                Text(title).font(.headline).multilineTextAlignment(.center).accessibilityAddTraits(.isHeader)
                content
                HStack(spacing: 10) {
                    Button(action: onCancel) {
                        Text("common.cancel").frame(maxWidth: .infinity, minHeight: 48).background(.quaternary, in: Capsule())
                    }
                    .buttonStyle(.plain)
                    Button(action: onConfirm) { Text(confirm).frame(maxWidth: .infinity) }
                        .primaryGlassButton()
                        .disabled(confirmDisabled)
                }
            }
            .padding(20)
            .frame(maxWidth: 360)
            .liquidGlass(in: RoundedRectangle(cornerRadius: 32, style: .continuous))
            .padding(24)
            .accessibilityAddTraits(.isModal)
            .accessibilityAction(.escape, onCancel)
        }
    }
}
