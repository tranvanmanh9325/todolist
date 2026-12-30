import SwiftUI
import TodoKit

/// The editor target: a task being edited, or nil for a new one.
private struct Editing: Identifiable {
    let task: TodoTask?
    var id: Int { task?.id ?? 0 }
}

struct TasksScreen: View {
    @Environment(AppModel.self) private var model
    @Environment(\.scenePhase) private var scenePhase
    @State private var view = TaskView.today
    @State private var projectId: Int?
    @State private var query = ""
    @State private var editing: Editing?
    @State private var newProject: String?
    @State private var confirmDelete = false

    var body: some View {
        NavigationStack {
            List {
                if !model.projects.isEmpty {
                    Picker("task.project", selection: $projectId) {
                        Text("task.none").tag(Int?.none)
                        ForEach(model.projects) { Text($0.name).tag(Int?.some($0.id)) }
                    }
                    .listRowBackground(MaterialCard())
                    .listRowSeparator(.hidden)
                }
                if let code = model.errorCode {
                    Text(LocalizedStringKey("error.\(code)")).foregroundStyle(.red)
                }
                ForEach(model.tasks.select(view, query: query, projectId: projectId)) { task in
                    row(task)
                        .listRowBackground(MaterialCard())
                        .listRowSeparator(.hidden)
                }
            }
            .listRowSpacing(10)
            .onAurora()
            .safeAreaInset(edge: .bottom) { viewBar }
            .overlay {
                if model.tasks.select(view, query: query, projectId: projectId).isEmpty && !model.busy {
                    ContentUnavailableView("empty.title", systemImage: "checkmark.circle")
                        .allowsHitTesting(false)
                }
            }
            .navigationTitle("app.name")
            .searchable(text: $query, prompt: "nav.search")
            .refreshable { await model.refresh() }
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    Menu {
                        Button("project.new") { newProject = "" }
                        Button("nav.logout") { Task { await model.logout() } }
                        Button("settings.deleteAccount", role: .destructive) { confirmDelete = true }
                    } label: {
                        Label("nav.settings", systemImage: "ellipsis.circle")
                    }
                }
                ToolbarItem(placement: .primaryAction) {
                    Button("nav.addTask", systemImage: "plus") { editing = Editing(task: nil) }
                }
            }
            .sheet(item: $editing) { target in
                TaskEditor(
                    task: target.task,
                    defaults: TaskInput(projectId: projectId, dueDate: view == .today && projectId == nil ? Dates.day(Date()) : nil)
                )
            }
            .alert("project.new", isPresented: Binding(get: { newProject != nil }, set: { if !$0 { newProject = nil } })) {
                TextField("project.name", text: Binding(get: { newProject ?? "" }, set: { newProject = $0 }))
                Button("common.save") {
                    let name = (newProject ?? "").trimmingCharacters(in: .whitespaces)
                    guard !name.isEmpty else { return }
                    Task { await model.perform(reload: true) { try await $0.createProject(name: name, color: "#DC2626") } }
                }
                Button("common.cancel", role: .cancel) {}
            }
            .confirmationDialog("settings.deleteConfirm", isPresented: $confirmDelete, titleVisibility: .visible) {
                Button("settings.deleteAccount", role: .destructive) { Task { await model.deleteAccount() } }
            }
        }
        .task { await model.refresh() }
        .onChange(of: scenePhase) { _, phase in
            if phase == .active { Task { await model.refresh() } }
        }
    }

    /// Floating glass tab bar for the four views.
    private var viewBar: some View {
        HStack(spacing: 4) {
            ForEach(TaskView.allCases, id: \.self) { item in
                Button {
                    withAnimation(.bouncy) { view = item }
                } label: {
                    VStack(spacing: 3) {
                        Image(systemName: icon(item)).font(.title3)
                        Text(LocalizedStringKey("nav.\(item.rawValue)")).font(.caption2.weight(.semibold)).lineLimit(1)
                    }
                    .frame(maxWidth: .infinity, minHeight: 50)
                    .background(view == item ? AnyShapeStyle(.tint.opacity(0.18)) : AnyShapeStyle(.clear), in: Capsule())
                    .contentShape(Capsule())
                }
                .buttonStyle(.plain)
                .foregroundStyle(view == item ? AnyShapeStyle(.tint) : AnyShapeStyle(.secondary))
                .accessibilityAddTraits(view == item ? .isSelected : [])
            }
        }
        .padding(6)
        .liquidGlass(in: Capsule(), interactive: true)
        .padding(.horizontal, 16)
    }

    private func icon(_ item: TaskView) -> String {
        switch item {
        case .inbox: "tray"
        case .today: "calendar"
        case .upcoming: "calendar.badge.clock"
        case .completed: "checkmark.circle"
        }
    }

    private func tone(_ priority: Int) -> Color {
        switch priority {
        case 1: .red
        case 2: .orange
        case 3: .blue
        default: .secondary
        }
    }

    private func row(_ task: TodoTask) -> some View {
        let done = task.completedAt != nil
        return HStack(alignment: .top, spacing: 12) {
            Button {
                Task { await model.perform(reload: true) { try await $0.setCompleted(!done, id: task.id) } }
            } label: {
                CheckOrb(done: done, tone: tone(task.priority))
            }
            .buttonStyle(.borderless)
            .accessibilityLabel(Text(done ? "task.reopen" : "task.complete"))

            VStack(alignment: .leading, spacing: 2) {
                Text(task.title).strikethrough(done)
                let meta = [task.dueDate, task.dueTime.map { String($0.prefix(5)) }, task.priority < 4 ? "P\(task.priority)" : nil]
                    .compactMap { $0 }
                if !meta.isEmpty {
                    Text(meta.joined(separator: " · ")).font(.caption).foregroundStyle(.secondary)
                }
            }
            Spacer()
        }
        .contentShape(Rectangle())
        .onTapGesture { editing = Editing(task: task) }
        .swipeActions {
            Button("task.delete", role: .destructive) {
                Task { await model.perform(reload: true) { try await $0.deleteTask(id: task.id) } }
            }
        }
    }
}
