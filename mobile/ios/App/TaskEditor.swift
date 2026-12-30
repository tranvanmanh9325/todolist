import SwiftUI
import TodoKit

struct TaskEditor: View {
    let task: TodoTask?
    @State private var input: TaskInput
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
                    Toggle("task.date", isOn: hasDate)
                    if input.dueDate != nil {
                        DatePicker("task.date", selection: date, displayedComponents: .date)
                        Toggle("task.time", isOn: hasTime)
                        if input.dueTime != nil {
                            DatePicker("task.time", selection: time, displayedComponents: .hourAndMinute)
                            Picker("task.reminder", selection: $input.reminderMinutes) {
                                Text("task.none").tag(Int?.none)
                                Text("task.atTime").tag(Int?.some(0))
                                ForEach([10, 30, 60, 120, 1440], id: \.self) { Text("task.minutesBefore \($0)").tag(Int?.some($0)) }
                            }
                        }
                        Picker("task.repeat", selection: $input.repeatRule) {
                            ForEach(RepeatRule.allCases, id: \.self) { Text(LocalizedStringKey("repeat.\($0.rawValue)")).tag($0) }
                        }
                    }
                }

                Picker("task.priority", selection: $input.priority) {
                    ForEach(1...4, id: \.self) { Text(verbatim: "P\($0)").tag($0) }
                }
                Picker("task.project", selection: $input.projectId) {
                    Text("nav.inbox").tag(Int?.none)
                    ForEach(model.projects) { Text($0.name).tag(Int?.some($0.id)) }
                }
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

    private var date: Binding<Date> {
        Binding(get: { input.dueDate.flatMap { Dates.parse($0) } ?? Date() }, set: { input.dueDate = Dates.day($0) })
    }

    private var time: Binding<Date> {
        Binding(
            get: { input.dueDate.flatMap { Dates.parse($0, time: input.dueTime) } ?? Date() },
            set: {
                let parts = Calendar.current.dateComponents([.hour, .minute], from: $0)
                input.dueTime = String(format: "%02d:%02d", parts.hour ?? 0, parts.minute ?? 0)
            }
        )
    }
}
