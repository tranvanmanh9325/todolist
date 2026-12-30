import AuthenticationServices
import CryptoKit
import SwiftUI
import TodoKit

/// "Sign in with Google", shown only when `GOOGLE_IOS_CLIENT_ID` was set at build time.
struct GoogleButton: View {
    @Environment(AppModel.self) private var model
    @Environment(\.webAuthenticationSession) private var browser

    private var clientId: String {
        Bundle.main.object(forInfoDictionaryKey: "GoogleClientID") as? String ?? ""
    }

    var body: some View {
        if !clientId.isEmpty {
            Button { Task { await signIn() } } label: {
                HStack(spacing: 10) {
                    Image("GoogleG").accessibilityHidden(true)
                    Text("auth.google").fontWeight(.medium)
                }
                .frame(maxWidth: .infinity, minHeight: 48)
                .background(.regularMaterial, in: Capsule())
                .contentShape(Capsule())
            }
            .buttonStyle(.plain)
            .disabled(model.busy)
        }
    }

    private func signIn() async {
        let google = GoogleOAuth(clientId: clientId)
        let verifier = random()
        let state = random()
        let challenge = base64URL(Data(SHA256.hash(data: Data(verifier.utf8))))
        guard let url = google.authorizationURL(challenge: challenge, state: state),
              // Throws when the reader closes the sheet, which needs no message.
              let callback = try? await browser.authenticate(using: url, callbackURLScheme: google.callbackScheme),
              let code = google.code(from: callback, state: state) else { return }
        await model.perform { client in
            try await client.signInWithGoogle(idToken: try await google.idToken(code: code, verifier: verifier))
        }
    }

    private func random() -> String {
        base64URL(SymmetricKey(size: .bits256).withUnsafeBytes { Data($0) })
    }

    private func base64URL(_ data: Data) -> String {
        data.base64EncodedString()
            .replacingOccurrences(of: "+", with: "-")
            .replacingOccurrences(of: "/", with: "_")
            .replacingOccurrences(of: "=", with: "")
    }
}
