import SwiftUI
import TodoKit

struct TaskEditor: View {
    private enum Picking { case date, time }

    let task: TodoTask?
    @State private var input: TaskInput
    @State private var picking: Picking?
    @Environment(AppModel.self) private var model
    @Environment(\.dismiss) private var dismiss

    init(task: TodoTask?, defaults: TaskInput) {
        self.task = task
        _input = State(initialValue: task?.input ?? defaults)
    }

    var body: some View {
        NavigationStack {
            Form {
                TextField("task.title", text: $input.title)
                TextField("task.description", text: Binding(
                    get: { input.description ?? "" },
                    set: { input.description = $0.isEmpty ? nil : $0 }
                ), axis: .vertical)

                Section {
                    Toggle("task.date", isOn: hasDate).toggleStyle(GlassToggleStyle())
                    if let dueDate = input.dueDate {
                        ValueRow(title: "task.date", value: displayDate(dueDate), open: picking == .date) { toggle(.date) }
                        if picking == .date {
                            GlassCalendar(day: Binding(get: { input.dueDate ?? dueDate }, set: { input.dueDate = $0 }))
                        }
                        Toggle("task.time", isOn: hasTime).toggleStyle(GlassToggleStyle())
                        if let dueTime = input.dueTime {
                            ValueRow(title: "task.time", value: String(dueTime.prefix(5)), open: picking == .time) { toggle(.time) }
                            if picking == .time {
                                GlassTimeWheel(time: Binding(get: { input.dueTime ?? dueTime }, set: { input.dueTime = $0 }))
                            }
                            GlassSelect(title: "task.reminder", selection: $input.reminderMinutes, choices: reminders)
                        }
                        GlassSelect(title: "task.repeat", selection: $input.repeatRule, choices: RepeatRule.allCases.map {
                            Choice(value: $0, label: Text(LocalizedStringKey("repeat.\($0.rawValue)")))
                        })
                    }
                }

                GlassSelect(title: "task.priority", selection: $input.priority, choices: (1...4).map {
                    Choice(value: $0, label: Text(verbatim: "P\($0)"), icon: Image(systemName: "flag.fill"), iconTint: priorityTone($0))
                })
                GlassSelect(title: "task.project", selection: $input.projectId, choices: projectChoices)
            }
            .onAurora()
            .toolbar {
                ToolbarItem(placement: .cancellationAction) { Button("common.cancel") { dismiss() } }
                ToolbarItem(placement: .confirmationAction) {
                    Button("common.save") {
                        let (input, id) = (input, task?.id)
                        Task {
                            if await model.perform(reload: true, { try await $0.save(input, id: id) }) { dismiss() }
                        }
                    }
                    .disabled(input.title.trimmingCharacters(in: .whitespaces).isEmpty || model.busy)
                }
            }
        }
    }

    private func toggle(_ target: Picking) {
        withAnimation(.snappy) { picking = picking == target ? nil : target }
    }

    private var reminders: [Choice<Int?>] {
        [Choice<Int?>(value: nil, label: Text("task.none")), Choice<Int?>(value: 0, label: Text("task.atTime"))]
            + [10, 30, 60, 120, 1440].map { Choice<Int?>(value: $0, label: Text("task.minutesBefore \($0)")) }
    }

    private var projectChoices: [Choice<Int?>] {
        [Choice<Int?>(value: nil, label: Text("nav.inbox"), icon: Image(systemName: "tray"))]
            + model.projects.map {
                Choice<Int?>(value: $0.id, label: Text(verbatim: $0.name), icon: Image(systemName: "circle.fill"), iconTint: Color(hex: $0.color))
            }
    }

    private var hasDate: Binding<Bool> {
        Binding(get: { input.dueDate != nil }, set: { on in
            input.dueDate = on ? Dates.day(Date()) : nil
            if !on {
                input.dueTime = nil
                input.repeatRule = .none
                input.reminderMinutes = nil
            }
        })
    }

    private var hasTime: Binding<Bool> {
        Binding(get: { input.dueTime != nil }, set: { on in
            input.dueTime = on ? "09:00" : nil
            if !on { input.reminderMinutes = nil }
        })
    }
}
