import SwiftUI
import TodoKit

struct AuthScreen: View {
    private enum Step { case login, register, forgotEmail, forgotCode, forgotPassword }

    @Environment(AppModel.self) private var model
    @State private var step = Step.login
    @State private var name = ""
    @State private var email = ""
    @State private var password = ""
    @State private var code = ""
    @State private var resetToken = ""

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    if step == .register {
                        TextField("auth.name", text: $name).textContentType(.name)
                    }
                    if step == .login || step == .register || step == .forgotEmail {
                        TextField("auth.email", text: $email)
                            .textContentType(.emailAddress)
                            .keyboardType(.emailAddress)
                            .textInputAutocapitalization(.never)
                            .autocorrectionDisabled()
                    }
                    if step == .forgotCode {
                        TextField("auth.code", text: $code).keyboardType(.numberPad).textContentType(.oneTimeCode)
                    }
                    if step == .login || step == .register || step == .forgotPassword {
                        SecureField(step == .forgotPassword ? "auth.newPassword" : "auth.password", text: $password)
                            .textContentType(step == .login ? .password : .newPassword)
                    }
                } footer: {
                    if step == .forgotCode { Text("auth.codeSent") }
                    if step == .register || step == .forgotPassword { Text("auth.passwordHint") }
                }
                .listRowBackground(Rectangle().fill(.regularMaterial))

                if let code = model.errorCode {
                    Text(LocalizedStringKey("error.\(code)")).foregroundStyle(.red)
                }

                Section {
                    Button { Task { await submit() } } label: { Text(primaryTitle).frame(maxWidth: .infinity) }
                        .primaryGlassButton()
                        .disabled(model.busy)
                }
                .listRowBackground(Color.clear)
                .listRowInsets(EdgeInsets())

                if step == .login || step == .register {
                    GoogleButton()
                        .listRowBackground(Color.clear)
                        .listRowInsets(EdgeInsets())
                }

                Section {
                    if step == .login {
                        Button("auth.forgot") { go(.forgotEmail) }
                        Button("auth.signUp") { go(.register) }
                    } else {
                        Button("auth.back") { go(.login) }
                    }
                }
                .listRowBackground(Rectangle().fill(.regularMaterial))
            }
            .onAurora()
            .navigationTitle(title)
        }
    }

    private var title: LocalizedStringKey {
        switch step {
        case .login: "auth.welcome"
        case .register: "auth.create"
        default: "auth.forgot"
        }
    }

    private var primaryTitle: LocalizedStringKey {
        switch step {
        case .login: "auth.signIn"
        case .register: "auth.signUp"
        case .forgotEmail: "auth.sendCode"
        case .forgotCode: "auth.verify"
        case .forgotPassword: "auth.changePassword"
        }
    }

    private func go(_ next: Step) {
        step = next
        password = ""
        model.errorCode = nil
    }

    private func submit() async {
        let (name, email, password, code, token) = (name, email.trimmingCharacters(in: .whitespaces), password, code, resetToken)
        switch step {
        case .login:
            await model.perform { try await $0.login(email: email, password: password) }
        case .register:
            await model.perform { try await $0.register(name: name, email: email, password: password) }
        case .forgotEmail:
            if await model.perform({ try await $0.forgotPassword(email: email) }) { go(.forgotCode) }
        case .forgotCode:
            let box = TokenBox()
            if await model.perform({ await box.set(try await $0.verifyCode(email: email, code: code)) }) {
                resetToken = await box.value
                go(.forgotPassword)
            }
        case .forgotPassword:
            if await model.perform({ try await $0.resetPassword(token: token, password: password) }) { go(.login) }
        }
    }
}

private actor TokenBox {
    private(set) var value = ""
    func set(_ token: String) { value = token }
}
