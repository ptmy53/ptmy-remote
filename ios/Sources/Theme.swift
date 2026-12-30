import SwiftUI
import UIKit

// MARK: - Design system (PTMY Remote)

enum PTMYTheme {
    static let bgBase = Color(red: 0.035, green: 0.040, blue: 0.090)
    static let bgMid = Color(red: 0.075, green: 0.088, blue: 0.200)
    static let bgBottom = Color(red: 0.045, green: 0.055, blue: 0.120)

    static let blue = Color(red: 0.13, green: 0.47, blue: 0.96)
    static let cyan = Color(red: 0.13, green: 0.83, blue: 0.93)
    static let teal = Color(red: 0.05, green: 0.72, blue: 0.62)
    static let emerald = Color(red: 0.13, green: 0.78, blue: 0.53)

    static let muted = Color(red: 0.60, green: 0.64, blue: 0.76)
    static let success = Color(red: 0.20, green: 0.83, blue: 0.60)
    static let warning = Color(red: 0.98, green: 0.75, blue: 0.14)
    static let danger = Color(red: 0.97, green: 0.44, blue: 0.44)

    static let accentGradient = LinearGradient(
        colors: [Color(red: 0.10, green: 0.50, blue: 0.96), Color(red: 0.05, green: 0.72, blue: 0.62)],
        startPoint: .topLeading,
        endPoint: .bottomTrailing
    )

    static let okGradient = LinearGradient(
        colors: [Color(red: 0.24, green: 0.84, blue: 0.98), Color(red: 0.05, green: 0.72, blue: 0.62)],
        startPoint: .topLeading,
        endPoint: .bottomTrailing
    )

    static let glassStroke = LinearGradient(
        colors: [Color.white.opacity(0.30), Color.white.opacity(0.06)],
        startPoint: .topLeading,
        endPoint: .bottomTrailing
    )

    static let cardFill = LinearGradient(
        colors: [Color.white.opacity(0.11), Color.white.opacity(0.045)],
        startPoint: .topLeading,
        endPoint: .bottomTrailing
    )
}

// MARK: - Haptics

enum Haptics {
    static func tap() {
        let generator = UIImpactFeedbackGenerator(style: .medium)
        generator.prepare()
        generator.impactOccurred()
    }

    static func soft() {
        let generator = UIImpactFeedbackGenerator(style: .soft)
        generator.impactOccurred()
    }

    static func success() {
        let generator = UINotificationFeedbackGenerator()
        generator.notificationOccurred(.success)
    }
}

// MARK: - Button style

struct PressButtonStyle: ButtonStyle {
    var scale: CGFloat = 0.92

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? scale : 1.0)
            .opacity(configuration.isPressed ? 0.82 : 1.0)
            .animation(.spring(response: 0.22, dampingFraction: 0.65), value: configuration.isPressed)
    }
}

// MARK: - Liquid Glass helpers (iOS 26+ with material fallback)

extension View {
    func fallbackCard(_ radius: CGFloat) -> some View {
        self
            .background(
                RoundedRectangle(cornerRadius: radius, style: .continuous)
                    .fill(PTMYTheme.cardFill)
            )
            .overlay(
                RoundedRectangle(cornerRadius: radius, style: .continuous)
                    .strokeBorder(PTMYTheme.glassStroke, lineWidth: 1)
            )
    }

    func fallbackCircle() -> some View {
        self
            .background(Circle().fill(PTMYTheme.cardFill))
            .overlay(Circle().strokeBorder(PTMYTheme.glassStroke, lineWidth: 1))
    }

    @ViewBuilder
    func glassCard(_ radius: CGFloat = 28) -> some View {
        #if compiler(>=6.2)
        if #available(iOS 26.0, *) {
            self.glassEffect(.regular, in: RoundedRectangle(cornerRadius: radius, style: .continuous))
        } else {
            self.fallbackCard(radius)
        }
        #else
        self.fallbackCard(radius)
        #endif
    }

    @ViewBuilder
    func glassCircle() -> some View {
        #if compiler(>=6.2)
        if #available(iOS 26.0, *) {
            self.glassEffect(.regular, in: Circle())
        } else {
            self.fallbackCircle()
        }
        #else
        self.fallbackCircle()
        #endif
    }
}

// MARK: - Ambient background

struct AmbientBackground: View {
    @State private var drift = false

    var body: some View {
        ZStack {
            LinearGradient(
                colors: [PTMYTheme.bgBase, PTMYTheme.bgMid, PTMYTheme.bgBottom],
                startPoint: .top,
                endPoint: .bottom
            )
            glow(color: PTMYTheme.cyan, opacity: 0.26, diameter: 440, x: -150, y: -330)
                .offset(x: drift ? 26 : -24, y: drift ? 18 : -16)
            glow(color: PTMYTheme.emerald, opacity: 0.26, diameter: 480, x: 170, y: 340)
                .offset(x: drift ? -26 : 24, y: drift ? -18 : 16)
            glow(color: PTMYTheme.blue, opacity: 0.20, diameter: 380, x: 130, y: -70)
                .offset(x: drift ? -16 : 16, y: 0)
        }
        .ignoresSafeArea()
        .onAppear {
            withAnimation(.easeInOut(duration: 8.5).repeatForever(autoreverses: true)) {
                drift = true
            }
        }
    }

    private func glow(color: Color, opacity: Double, diameter: CGFloat, x: CGFloat, y: CGFloat) -> some View {
        Circle()
            .fill(
                RadialGradient(
                    colors: [color.opacity(opacity), color.opacity(0)],
                    center: .center,
                    startRadius: 8,
                    endRadius: diameter * 0.5
                )
            )
            .frame(width: diameter, height: diameter)
            .blur(radius: 26)
            .offset(x: x, y: y)
    }
}

// MARK: - Shine overlay (Magic UI "shiny button" style)

struct ShineOverlay: View {
    var cornerRadius: CGFloat = 24
    @State private var phase: CGFloat = -0.6

    var body: some View {
        GeometryReader { geo in
            let width = geo.size.width
            let height = geo.size.height
            Rectangle()
                .fill(
                    LinearGradient(
                        colors: [Color.white.opacity(0), Color.white.opacity(0.24), Color.white.opacity(0)],
                        startPoint: .leading,
                        endPoint: .trailing
                    )
                )
                .frame(width: width * 0.42, height: height * 1.5)
                .rotationEffect(.degrees(16))
                .offset(x: phase * width, y: -height * 0.25)
        }
        .clipShape(RoundedRectangle(cornerRadius: cornerRadius, style: .continuous))
        .allowsHitTesting(false)
        .onAppear {
            phase = -0.6
            withAnimation(.linear(duration: 3.2).repeatForever(autoreverses: false)) {
                phase = 1.6
            }
        }
    }
}

// MARK: - Adaptive canvas

/// Lays out its content on a fixed design canvas (390×844) and scales the whole
/// canvas uniformly so it always fits any iPhone screen without overflowing.
struct ScaledCanvas<Content: View>: View {
    let designWidth: CGFloat
    let designHeight: CGFloat
    let content: Content

    init(designWidth: CGFloat = 390, designHeight: CGFloat = 844, @ViewBuilder content: () -> Content) {
        self.designWidth = designWidth
        self.designHeight = designHeight
        self.content = content()
    }

    var body: some View {
        GeometryReader { geo in
            let scale = min(geo.size.width / designWidth, geo.size.height / designHeight)
            content
                .frame(width: designWidth, height: designHeight)
                .scaleEffect(scale, anchor: .center)
                .frame(width: geo.size.width, height: geo.size.height)
        }
    }
}

// MARK: - Text editor background

struct ClearTextEditorBackground: ViewModifier {
    @ViewBuilder
    func body(content: Content) -> some View {
        if #available(iOS 16.0, *) {
            content.scrollContentBackground(.hidden)
        } else {
            content.onAppear {
                UITextView.appearance().backgroundColor = .clear
            }
        }
    }
}

// MARK: - Sheet header

struct SheetHeader: View {
    let title: String
    let subtitle: String
    let onClose: () -> Void

    var body: some View {
        HStack(alignment: .top, spacing: 12) {
            VStack(alignment: .leading, spacing: 3) {
                Text(title)
                    .font(.system(size: 28, weight: .bold, design: .rounded))
                    .foregroundColor(.white)
                Text(subtitle)
                    .font(.system(size: 13, weight: .medium))
                    .foregroundColor(PTMYTheme.muted)
            }
            Spacer(minLength: 0)
            Button(action: onClose) {
                Image(systemName: "xmark")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.white)
                    .frame(width: 38, height: 38)
                    .glassCircle()
            }
            .buttonStyle(PressButtonStyle(scale: 0.9))
        }
    }
}
