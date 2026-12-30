import SwiftUI

/// Coloured light behind everything: without it there is nothing for the glass to bend.
struct AuroraBackground: View {
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        let base = scheme == .dark ? Color(red: 0.043, green: 0.047, blue: 0.078) : Color(red: 0.93, green: 0.94, blue: 0.97)
        let strength = scheme == .dark ? 0.45 : 0.6
        MeshGradient(
            width: 3,
            height: 3,
            points: [
                [0, 0], [0.5, 0], [1, 0],
                [0, 0.5], [0.55, 0.45], [1, 0.5],
                [0, 1], [0.5, 1], [1, 1],
            ],
            colors: [
                .pink.mix(with: base, by: 1 - strength), base, .blue.mix(with: base, by: 1 - strength),
                base, base, base,
                .teal.mix(with: base, by: 1 - strength), base, .purple.mix(with: base, by: 1 - strength),
            ]
        )
        .ignoresSafeArea()
    }
}

/// Liquid Glass for controls and navigation. iOS 26 draws the real material; iOS 18 gets a frosted
/// pane with a specular rim. Reduce Transparency is honoured by both.
private struct LiquidGlass<S: InsettableShape>: ViewModifier {
    let shape: S
    let interactive: Bool
    @Environment(\.accessibilityReduceTransparency) private var reduceTransparency

    func body(content: Content) -> some View {
        if reduceTransparency {
            content.background(Color(.secondarySystemBackground), in: shape)
        } else if #available(iOS 26, *) {
            content.glassEffect(interactive ? .regular.interactive() : .regular, in: shape)
        } else {
            content
                .background(.ultraThinMaterial, in: shape)
                .overlay(shape.strokeBorder(rim, lineWidth: 1).allowsHitTesting(false))
                .shadow(color: .black.opacity(0.18), radius: 14, y: 8)
        }
    }

    private var rim: LinearGradient {
        LinearGradient(colors: [.white.opacity(0.7), .white.opacity(0.08), .white.opacity(0.35)], startPoint: .top, endPoint: .bottom)
    }
}

extension View {
    func liquidGlass(in shape: some InsettableShape, interactive: Bool = false) -> some View {
        modifier(LiquidGlass(shape: shape, interactive: interactive))
    }

    /// The screen's one primary action: prominent tinted glass.
    @ViewBuilder
    func primaryGlassButton() -> some View {
        if #available(iOS 26, *) {
            buttonStyle(.glassProminent).controlSize(.large)
        } else {
            buttonStyle(.borderedProminent).buttonBorderShape(.capsule).controlSize(.large)
        }
    }

    /// Lets the aurora show through a Form or List.
    func onAurora() -> some View {
        scrollContentBackground(.hidden).background { AuroraBackground() }
    }
}

/// The content-layer material for rows: readable first, translucent second.
struct MaterialCard: View {
    var body: some View {
        RoundedRectangle(cornerRadius: 22, style: .continuous)
            .fill(.regularMaterial)
            .overlay(
                RoundedRectangle(cornerRadius: 22, style: .continuous)
                    .strokeBorder(.white.opacity(0.3), lineWidth: 1)
            )
            .shadow(color: .black.opacity(0.1), radius: 8, y: 4)
    }
}

/// A spherical checkbox.
struct CheckOrb: View {
    let done: Bool
    let tone: Color

    var body: some View {
        Circle()
            .fill(RadialGradient(
                colors: done ? [Color(red: 0.5, green: 0.94, blue: 0.66), Color(red: 0.09, green: 0.51, blue: 0.25)] : [.white.opacity(0.7), tone.opacity(0.18)],
                center: UnitPoint(x: 0.35, y: 0.28),
                startRadius: 0,
                endRadius: 18
            ))
            .overlay(Circle().strokeBorder(done ? Color.clear : tone, lineWidth: 2))
            .overlay { if done { Image(systemName: "checkmark").font(.caption.bold()).foregroundStyle(.white) } }
            .frame(width: 26, height: 26)
            .shadow(color: .black.opacity(0.18), radius: 3, y: 2)
            .frame(width: 44, height: 44)
            .contentShape(Rectangle())
    }
}
