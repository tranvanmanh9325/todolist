import SwiftUI
import TodoKit

/// The editor target: a task being edited, or nil for a new one.
private struct Editing: Identifiable {
    let task: TodoTask?
    var id: Int { task?.id ?? 0 }
}

func priorityTone(_ priority: Int) -> Color {
    switch priority {
    case 1: .red
    case 2: .orange
    case 3: .blue
    default: .secondary
    }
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
    @State private var menu = false

    var body: some View {
        NavigationStack {
            List {
                if !model.projects.isEmpty {
                    projectChips
                        .listRowBackground(Color.clear)
                        .listRowSeparator(.hidden)
                        .listRowInsets(EdgeInsets())
                }
                if view == .today && projectId == nil && query.isEmpty {
                    FocusStats(days: model.focusDays) { model.focus.start() }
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
            .safeAreaInset(edge: .bottom) {
                VStack(spacing: 8) {
                    FocusBar(focus: model.focus)
                    viewBar
                }
            }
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
                    Button("nav.settings", systemImage: "ellipsis.circle") { menu = true }
                        .popover(isPresented: $menu) {
                            MenuList(rows: 3) {
                                MenuRow(label: Text("project.new"), icon: Image(systemName: "folder.badge.plus")) {
                                    menu = false
                                    newProject = ""
                                }
                                MenuRow(label: Text("nav.logout"), icon: Image(systemName: "rectangle.portrait.and.arrow.right")) {
                                    menu = false
                                    Task { await model.logout() }
                                }
                                MenuRow(label: Text("settings.deleteAccount"), icon: Image(systemName: "trash"), iconTint: .red) {
                                    menu = false
                                    confirmDelete = true
                                }
                            }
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
        }
        .overlay { dialogs }
        .animation(.snappy, value: newProject != nil)
        .animation(.snappy, value: confirmDelete)
        .task { await model.refresh() }
        .onChange(of: scenePhase) { _, phase in
            if phase == .active { Task { await model.refresh() } }
        }
    }

    @ViewBuilder
    private var dialogs: some View {
        if let name = newProject {
            let trimmed = name.trimmingCharacters(in: .whitespaces)
            GlassDialog(title: "project.new", confirm: "common.save", confirmDisabled: trimmed.isEmpty) {
                newProject = nil
            } onConfirm: {
                newProject = nil
                Task { await model.perform(reload: true) { try await $0.createProject(name: trimmed, color: "#db4c3f") } }
            } content: {
                TextField("project.name", text: Binding(get: { newProject ?? "" }, set: { newProject = $0 }))
                    .padding(14)
                    .background(.quaternary, in: RoundedRectangle(cornerRadius: 16, style: .continuous))
            }
        }
        if confirmDelete {
            GlassDialog(title: "settings.deleteConfirm", confirm: "settings.deleteAccount") {
                confirmDelete = false
            } onConfirm: {
                confirmDelete = false
                Task { await model.deleteAccount() }
            } content: {
                EmptyView()
            }
        }
    }

    private var projectChips: some View {
        ScrollView(.horizontal) {
            HStack(spacing: 8) {
                ForEach(model.projects) { project in
                    let selected = projectId == project.id
                    Button {
                        withAnimation(.snappy) { projectId = selected ? nil : project.id }
                    } label: {
                        HStack(spacing: 6) {
                            Circle().fill(Color(hex: project.color)).frame(width: 10, height: 10)
                            Text(project.name)
                        }
                        .padding(.horizontal, 16)
                        .frame(minHeight: 44)
                        .background(selected ? AnyShapeStyle(.tint.opacity(0.18)) : AnyShapeStyle(.regularMaterial), in: Capsule())
                        .overlay(Capsule().strokeBorder(selected ? AnyShapeStyle(.tint) : AnyShapeStyle(.white.opacity(0.3)), lineWidth: 1))
                    }
                    .buttonStyle(.borderless)
                    .foregroundStyle(.primary)
                    .accessibilityAddTraits(selected ? .isSelected : [])
                }
            }
            .padding(.vertical, 4)
        }
        .scrollIndicators(.hidden)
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

    private func row(_ task: TodoTask) -> some View {
        let done = task.completedAt != nil
        return HStack(alignment: .top, spacing: 12) {
            Button {
                Task { await model.perform(reload: true) { try await $0.setCompleted(!done, id: task.id) } }
            } label: {
                CheckOrb(done: done, tone: priorityTone(task.priority))
            }
            .buttonStyle(.borderless)
            .accessibilityLabel(Text(done ? "task.reopen" : "task.complete"))

            VStack(alignment: .leading, spacing: 2) {
                Text(task.title).strikethrough(done)
                let left = done ? nil : task.dueDate.flatMap { countdown(day: $0, time: task.dueTime) }
                let meta = [task.dueDate, task.dueTime.map { String($0.prefix(5)) }, left, task.priority < 4 ? "P\(task.priority)" : nil]
                    .compactMap { $0 }
                if !meta.isEmpty {
                    Text(meta.joined(separator: " · ")).font(.caption).foregroundStyle(.secondary)
                }
            }
            Spacer()
            if !done {
                Button("focus.start", systemImage: "timer") { model.focus.start(task) }
                    .labelStyle(.iconOnly)
                    .frame(width: 44, height: 44)
                    .buttonStyle(.borderless)
            }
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
