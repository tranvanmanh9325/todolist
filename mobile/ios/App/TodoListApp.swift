import SwiftUI
import TodoKit

@main
struct TodoListApp: App {
    @State private var model = AppModel()

    var body: some Scene {
        WindowGroup {
            Group {
                if model.signedIn {
                    TasksScreen()
                } else {
                    AuthScreen()
                }
            }
            .environment(model)
            .tint(.red)
        }
    }
}
