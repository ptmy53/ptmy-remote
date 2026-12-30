import SwiftUI
import UIKit
import Darwin

// MARK: - Discovery

struct DiscoveredDevice: Identifiable, Hashable {
    let id = UUID()
    let name: String
    let host: String
}

final class DiscoveryModel: NSObject, ObservableObject, NetServiceBrowserDelegate, NetServiceDelegate {
    @Published var devices: [DiscoveredDevice] = []
    @Published var scanning = false
    var onFound: ((DiscoveredDevice) -> Void)?

    private let browser = NetServiceBrowser()
    private var services: [NetService] = []

    override init() {
        super.init()
        browser.delegate = self
    }

    func scan() {
        if scanning { return }
        devices.removeAll()
        for service in services { service.stop() }
        services.removeAll()
        scanning = true
        browser.stop()
        browser.searchForServices(ofType: "_zankkb._tcp.", inDomain: "local.")
        DispatchQueue.main.asyncAfter(deadline: .now() + 6) { [weak self] in
            self?.browser.stop()
            self?.scanning = false
        }
    }

    func netServiceBrowser(_ browser: NetServiceBrowser, didFind service: NetService, moreComing: Bool) {
        services.append(service)
        service.delegate = self
        service.resolve(withTimeout: 5)
    }

    func netServiceDidResolveAddress(_ sender: NetService) {
        let host = DiscoveryModel.ipv4(from: sender.addresses) ?? DiscoveryModel.cleanHost(sender.hostName)
        guard !host.isEmpty else { return }
        let name = sender.name
        let device = DiscoveredDevice(name: name, host: host)
        DispatchQueue.main.async {
            if !self.devices.contains(where: { $0.host == host }) {
                self.devices.append(device)
                self.onFound?(device)
            }
        }
    }

    func netService(_ sender: NetService, didNotResolve errorDict: [String: NSNumber]) {}

    static func cleanHost(_ raw: String?) -> String {
        guard let raw = raw else { return "" }
        return raw.hasSuffix(".") ? String(raw.dropLast()) : raw
    }

    static func ipv4(from addresses: [Data]?) -> String? {
        guard let addresses = addresses else { return nil }
        for data in addresses {
            guard data.count >= MemoryLayout<sockaddr_in>.size else { continue }
            var sin = sockaddr_in()
            _ = withUnsafeMutableBytes(of: &sin) { buffer in
                data.copyBytes(to: buffer, count: MemoryLayout<sockaddr_in>.size)
            }
            if sin.sin_family == sa_family_t(AF_INET) {
                var addr = sin.sin_addr
                var out = [CChar](repeating: 0, count: Int(INET_ADDRSTRLEN))
                if inet_ntop(AF_INET, &addr, &out, socklen_t(INET_ADDRSTRLEN)) != nil {
                    return String(cString: out)
                }
            }
        }
        return nil
    }
}

// MARK: - Main screen

struct ContentView: View {
    @AppStorage("boxHost") private var host: String = "192.168.1.7"
    @AppStorage("appLang") private var lang: String = L10n.defaultLanguage()
    @StateObject private var discovery = DiscoveryModel()

    @State private var text: String = ""
    @State private var status: String = ""
    @State private var connected = false
    @State private var deviceName: String = ""
    @State private var showSettings = false
    @State private var showText = false
    @State private var showPad = false
    @State private var didAutoScan = false
    @State private var didAutoConnect = false
    @State private var lastPoint: CGPoint? = nil
    @State private var dragMoved = false
    @State private var pulseScale: CGFloat = 0.6
    @State private var pulseOpacity: Double = 0.0
    @State private var volumeLevel: Int = 7
    @State private var showVolumeHud: Bool = false
    @State private var volumePop: CGFloat = 1.0
    @State private var hudHideWork: DispatchWorkItem? = nil

    private func T(_ key: String) -> String {
        L10n.t(key, lang)
    }

    var body: some View {
        ZStack {
            AmbientBackground()
            ScaledCanvas {
                mainCanvas
            }
        }
        .preferredColorScheme(.dark)
        .sheet(isPresented: $showSettings) { settingsSheet }
        .sheet(isPresented: $showText) { textSheet }
        .sheet(isPresented: $showPad) { padSheet }
        .onAppear { setup() }
    }

    private var mainCanvas: some View {
        ZStack(alignment: .top) {
            VStack(spacing: 0) {
                topBar
                Spacer(minLength: 0)
                DPadView(size: 326, onKey: { key in sendKey(key) })
                Spacer(minLength: 0)
                volumeRocker
                Spacer(minLength: 0)
                quickActions
                Spacer(minLength: 0)
                bottomDock
                footer
            }
            if showVolumeHud {
                volumeHudView
                    .padding(.top, 62)
                    .transition(.opacity.combined(with: .scale(scale: 0.94, anchor: .top)))
            }
        }
        .padding(.horizontal, 20)
        .padding(.top, 10)
        .padding(.bottom, 8)
        .frame(width: 390, height: 844)
    }

    private var filledVolumeSegments: Int {
        return Int((Double(volumeLevel) / 15.0 * 12.0).rounded())
    }

    private var volumeHudView: some View {
        HStack(spacing: 10) {
            Image(systemName: volumeLevel == 0 ? "speaker.slash" : "speaker.wave.2")
                .font(.system(size: 15, weight: .semibold))
                .foregroundColor(.white)
            VStack(alignment: .leading, spacing: 0) {
                Text(T("volume").uppercased())
                    .font(.system(size: 9, weight: .bold))
                    .kerning(1.0)
                    .foregroundColor(PTMYTheme.muted)
                    .lineLimit(1)
                Text("\(volumeLevel)")
                    .font(.system(size: 22, weight: .heavy, design: .rounded))
                    .foregroundColor(.white)
                    .scaleEffect(volumePop, anchor: .leading)
                    .frame(minWidth: 26, alignment: .leading)
            }
            HStack(spacing: 2.5) {
                ForEach(0..<12, id: \.self) { index in
                    RoundedRectangle(cornerRadius: 2)
                        .fill(index < filledVolumeSegments ? AnyShapeStyle(PTMYTheme.accentGradient) : AnyShapeStyle(Color.white.opacity(0.14)))
                        .frame(width: 5, height: 8)
                }
            }
        }
        .padding(.horizontal, 16)
        .frame(height: 58)
        .glassCard(29)
    }

    private func adjustVolume(_ delta: Int) {
        volumeLevel = max(0, min(15, volumeLevel + delta))
        withAnimation(.spring(response: 0.28, dampingFraction: 0.72)) {
            showVolumeHud = true
            volumePop = 1.2
        }
        withAnimation(.easeOut(duration: 0.22).delay(0.09)) {
            volumePop = 1.0
        }
        hudHideWork?.cancel()
        let work = DispatchWorkItem {
            withAnimation(.easeOut(duration: 0.22)) {
                showVolumeHud = false
            }
        }
        hudHideWork = work
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.4, execute: work)
    }

    // MARK: Top bar

    private var topBar: some View {
        HStack(spacing: 12) {
            Image("BrandMark")
                .resizable()
                .aspectRatio(contentMode: .fill)
                .frame(width: 44, height: 44)
                .clipShape(RoundedRectangle(cornerRadius: 13, style: .continuous))
                .shadow(color: PTMYTheme.teal.opacity(0.45), radius: 10, x: 0, y: 5)
            VStack(alignment: .leading, spacing: 1) {
                Text("PTMY Remote")
                    .font(.system(size: 21, weight: .bold, design: .rounded))
                    .foregroundColor(.white)
                    .lineLimit(1)
                    .minimumScaleFactor(0.75)
                Text(connectionSubtitle)
                    .font(.system(size: 12, weight: .medium))
                    .foregroundColor(PTMYTheme.muted)
                    .lineLimit(1)
                    .minimumScaleFactor(0.75)
            }
            .layoutPriority(1)
            Spacer(minLength: 6)
            Button(action: {
                Haptics.soft()
                hideKeyboard()
                showSettings = true
            }) {
                HStack(spacing: 7) {
                    Circle()
                        .fill(connected ? PTMYTheme.success : PTMYTheme.warning)
                        .frame(width: 8, height: 8)
                    Text(connected ? T("connected") : T("connect"))
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundColor(.white)
                        .lineLimit(1)
                    Image(systemName: "gearshape.fill")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundColor(Color.white.opacity(0.65))
                }
                .padding(.horizontal, 12)
                .frame(height: 38)
                .contentShape(Rectangle())
            }
            .buttonStyle(PressButtonStyle(scale: 0.95))
            .glassCard(19)
        }
    }

    private var connectionSubtitle: String {
        if connected {
            return deviceName.isEmpty ? host : deviceName
        }
        return T("not_connected")
    }

    // MARK: Volume

    private var volumeRocker: some View {
        HStack(spacing: 0) {
            rockerButton("speaker.minus", key: "volume_down")
            rockerDivider
            rockerButton("speaker.slash", key: "mute")
            rockerDivider
            rockerButton("speaker.plus", key: "volume_up")
        }
        .frame(width: 272, height: 58)
        .glassCard(29)
    }

    private var rockerDivider: some View {
        Rectangle()
            .fill(Color.white.opacity(0.12))
            .frame(width: 1, height: 24)
    }

    private func rockerButton(_ icon: String, key: String) -> some View {
        Button(action: {
            Haptics.soft()
            if key == "volume_up" {
                adjustVolume(1)
            } else if key == "volume_down" {
                adjustVolume(-1)
            }
            sendKey(key)
        }) {
            Image(systemName: icon)
                .font(.system(size: 21, weight: .semibold))
                .foregroundColor(.white)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .contentShape(Rectangle())
        }
        .buttonStyle(PressButtonStyle(scale: 0.90))
    }

    // MARK: Quick actions

    private var quickActions: some View {
        HStack(spacing: 8) {
            quickAction("arrow.uturn.backward", T("back")) {
                sendKey("back")
            }
            quickAction("house", T("home")) {
                sendKey("home")
            }
            quickAction("square.stack", T("recents")) {
                sendKey("recents")
            }
            quickAction("line.3.horizontal", T("menu")) {
                hideKeyboard()
                showSettings = true
            }
        }
    }

    private func quickAction(_ icon: String, _ label: String, action: @escaping () -> Void) -> some View {
        Button(action: {
            Haptics.tap()
            action()
        }) {
            VStack(spacing: 7) {
                Image(systemName: icon)
                    .font(.system(size: 21, weight: .regular))
                    .foregroundColor(.white)
                    .frame(width: 56, height: 56)
                    .glassCircle()
                Text(label)
                    .font(.system(size: 11, weight: .medium))
                    .foregroundColor(PTMYTheme.muted)
                    .lineLimit(1)
                    .minimumScaleFactor(0.65)
            }
            .frame(maxWidth: .infinity)
            .contentShape(Rectangle())
        }
        .buttonStyle(PressButtonStyle(scale: 0.93))
    }

    // MARK: Bottom dock

    private var bottomDock: some View {
        HStack(spacing: 14) {
            dockButton(icon: "keyboard", title: T("text"), subtitle: T("text_sub"), primary: true) {
                hideKeyboard()
                showText = true
            }
            dockButton(icon: "hand.draw", title: T("touchpad"), subtitle: T("touchpad_sub"), primary: false) {
                hideKeyboard()
                showPad = true
            }
        }
    }

    private func dockButton(icon: String, title: String, subtitle: String, primary: Bool, action: @escaping () -> Void) -> some View {
        Button(action: {
            Haptics.tap()
            action()
        }) {
            HStack(spacing: 11) {
                Image(systemName: icon)
                    .font(.system(size: 20, weight: .regular))
                    .foregroundColor(.white)
                    .frame(width: 42, height: 42)
                    .background(Circle().fill(Color.white.opacity(0.16)))
                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(.white)
                        .lineLimit(1)
                        .minimumScaleFactor(0.8)
                    Text(subtitle)
                        .font(.system(size: 11, weight: .medium))
                        .foregroundColor(Color.white.opacity(0.72))
                        .lineLimit(1)
                        .minimumScaleFactor(0.8)
                }
                Spacer(minLength: 0)
            }
            .padding(.horizontal, 13)
            .frame(maxWidth: .infinity)
            .frame(height: 76)
            .background(
                RoundedRectangle(cornerRadius: 24, style: .continuous)
                    .fill(primary ? AnyShapeStyle(PTMYTheme.accentGradient) : AnyShapeStyle(PTMYTheme.cardFill))
            )
            .overlay(
                RoundedRectangle(cornerRadius: 24, style: .continuous)
                    .strokeBorder(Color.white.opacity(primary ? 0.22 : 0.14), lineWidth: 1)
            )
            .shadow(color: primary ? PTMYTheme.teal.opacity(0.42) : Color.black.opacity(0.28), radius: 14, x: 0, y: 8)
            .overlay {
                if primary {
                    ShineOverlay(cornerRadius: 24)
                }
            }
            .contentShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
        }
        .buttonStyle(PressButtonStyle(scale: 0.95))
    }

    // MARK: Footer

    private var footer: some View {
        Text(status.isEmpty ? T("status_ready") : status)
            .font(.system(size: 12, weight: .medium))
            .foregroundColor(connected ? PTMYTheme.muted : PTMYTheme.warning)
            .lineLimit(1)
            .padding(.top, 8)
    }

    // MARK: Settings sheet

    private var settingsSheet: some View {
        ZStack {
            AmbientBackground()
            ScaledCanvas {
                ScrollView(showsIndicators: false) {
                    VStack(alignment: .leading, spacing: 16) {
                        SheetHeader(title: T("settings_title"), subtitle: T("settings_subtitle")) {
                            hideKeyboard()
                            showSettings = false
                        }
                        connectionCard
                        scanButton
                        if !discovery.devices.isEmpty {
                            deviceList
                        }
                        manualCard
                        languageCard
                        infoCard
                    }
                    .padding(20)
                }
                .frame(width: 390, height: 844)
            }
        }
        .preferredColorScheme(.dark)
    }

    private var connectionCard: some View {
        HStack(spacing: 12) {
            ZStack {
                Circle()
                    .fill((connected ? PTMYTheme.success : PTMYTheme.warning).opacity(0.18))
                    .frame(width: 46, height: 46)
                Image(systemName: connected ? "wifi" : "wifi.slash")
                    .font(.system(size: 18, weight: .semibold))
                    .foregroundColor(connected ? PTMYTheme.success : PTMYTheme.warning)
            }
            VStack(alignment: .leading, spacing: 3) {
                Text(connected ? T("connected") : T("not_connected"))
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(.white)
                Text(connected ? "\(host):8765" : T("select_device_hint"))
                    .font(.system(size: 12, weight: .medium))
                    .foregroundColor(PTMYTheme.muted)
                    .lineLimit(1)
            }
            Spacer(minLength: 0)
        }
        .padding(16)
        .glassCard(24)
    }

    private var scanButton: some View {
        Button(action: {
            Haptics.soft()
            discovery.scan()
            status = T("scanning")
        }) {
            HStack(spacing: 10) {
                if discovery.scanning {
                    ProgressView()
                        .progressViewStyle(.circular)
                        .tint(.white)
                        .scaleEffect(0.9)
                } else {
                    Image(systemName: "dot.radiowaves.left.and.right")
                        .font(.system(size: 16, weight: .semibold))
                }
                Text(discovery.scanning ? T("scanning") : T("scan"))
                    .font(.system(size: 16, weight: .bold))
                    .lineLimit(1)
            }
            .foregroundColor(.white)
            .frame(maxWidth: .infinity)
            .frame(height: 54)
            .background(RoundedRectangle(cornerRadius: 27, style: .continuous).fill(PTMYTheme.accentGradient))
            .shadow(color: PTMYTheme.teal.opacity(0.38), radius: 12, x: 0, y: 6)
            .contentShape(RoundedRectangle(cornerRadius: 27, style: .continuous))
        }
        .buttonStyle(PressButtonStyle(scale: 0.97))
        .disabled(discovery.scanning)
        .opacity(discovery.scanning ? 0.75 : 1.0)
    }

    private var deviceList: some View {
        VStack(alignment: .leading, spacing: 10) {
            sectionLabel(T("found_devices"))
            ForEach(discovery.devices) { device in
                Button(action: {
                    Haptics.soft()
                    host = device.host
                    deviceName = device.name
                    connect(to: device.host)
                }) {
                    HStack(spacing: 12) {
                        Image(systemName: "tv.fill")
                            .font(.system(size: 16, weight: .semibold))
                            .foregroundColor(PTMYTheme.cyan)
                            .frame(width: 38, height: 38)
                            .background(Circle().fill(Color.white.opacity(0.08)))
                        VStack(alignment: .leading, spacing: 2) {
                            Text(device.name)
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundColor(.white)
                                .lineLimit(1)
                            Text(device.host)
                                .font(.system(size: 12, weight: .medium))
                                .foregroundColor(PTMYTheme.muted)
                        }
                        Spacer(minLength: 0)
                        Image(systemName: "chevron.right")
                            .font(.system(size: 13, weight: .semibold))
                            .foregroundColor(PTMYTheme.muted)
                    }
                    .padding(14)
                    .frame(maxWidth: .infinity)
                    .background(RoundedRectangle(cornerRadius: 18, style: .continuous).fill(Color.white.opacity(0.06)))
                    .overlay(RoundedRectangle(cornerRadius: 18, style: .continuous).strokeBorder(Color.white.opacity(0.10), lineWidth: 1))
                    .contentShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
                }
                .buttonStyle(PressButtonStyle(scale: 0.97))
            }
        }
    }

    private var manualCard: some View {
        VStack(alignment: .leading, spacing: 10) {
            sectionLabel(T("manual_address"))
            HStack(spacing: 10) {
                TextField("192.168.1.7", text: $host)
                    .keyboardType(.numbersAndPunctuation)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .foregroundColor(.white)
                    .font(.system(size: 16, weight: .medium))
                    .padding(.horizontal, 14)
                    .frame(height: 50)
                    .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(Color.white.opacity(0.08)))
                    .overlay(RoundedRectangle(cornerRadius: 16, style: .continuous).strokeBorder(Color.white.opacity(0.12), lineWidth: 1))
                Button(action: {
                    hideKeyboard()
                    deviceName = ""
                    connect()
                }) {
                    Text(T("connect_btn"))
                        .font(.system(size: 15, weight: .bold))
                        .foregroundColor(.white)
                        .padding(.horizontal, 18)
                        .frame(height: 50)
                        .background(RoundedRectangle(cornerRadius: 16, style: .continuous).fill(PTMYTheme.accentGradient))
                        .shadow(color: PTMYTheme.teal.opacity(0.35), radius: 10, x: 0, y: 5)
                        .contentShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
                }
                .buttonStyle(PressButtonStyle(scale: 0.95))
            }
        }
    }

    private var languageCard: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 8) {
                Image(systemName: "globe")
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundColor(PTMYTheme.cyan)
                sectionLabel(T("language"))
            }
            VStack(spacing: 6) {
                ForEach(L10n.codes, id: \.self) { code in
                    Button(action: {
                        Haptics.soft()
                        lang = code
                    }) {
                        HStack(spacing: 10) {
                            Text(L10n.name(code))
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundColor(.white)
                            Spacer(minLength: 0)
                            if lang == code {
                                Image(systemName: "checkmark.circle.fill")
                                    .font(.system(size: 18, weight: .semibold))
                                    .foregroundColor(PTMYTheme.teal)
                            }
                        }
                        .padding(.horizontal, 12)
                        .frame(height: 42)
                        .frame(maxWidth: .infinity)
                        .background(
                            RoundedRectangle(cornerRadius: 13, style: .continuous)
                                .fill(lang == code ? Color.white.opacity(0.12) : Color.clear)
                        )
                        .contentShape(Rectangle())
                    }
                    .buttonStyle(PressButtonStyle(scale: 0.98))
                }
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .glassCard(24)
    }

    private var infoCard: some View {
        VStack(alignment: .leading, spacing: 10) {
            sectionLabel(T("info"))
            infoRow("wifi", T("info_wifi"))
            infoRow("accessibility", T("info_accessibility"))
            infoRow("lock.shield", T("info_local"))
            Text(appVersionText)
                .font(.system(size: 12, weight: .medium))
                .foregroundColor(PTMYTheme.muted)
                .padding(.top, 2)
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .glassCard(24)
    }

    private func sectionLabel(_ text: String) -> some View {
        Text(text)
            .font(.system(size: 11, weight: .bold))
            .kerning(1.2)
            .foregroundColor(PTMYTheme.muted)
    }

    private func infoRow(_ icon: String, _ text: String) -> some View {
        HStack(alignment: .top, spacing: 10) {
            Image(systemName: icon)
                .font(.system(size: 14, weight: .semibold))
                .foregroundColor(PTMYTheme.cyan)
                .frame(width: 20)
            Text(text)
                .font(.system(size: 13, weight: .medium))
                .foregroundColor(Color.white.opacity(0.82))
                .fixedSize(horizontal: false, vertical: true)
            Spacer(minLength: 0)
        }
    }

    // MARK: Text sheet

    private var textSheet: some View {
        ZStack {
            AmbientBackground()
            ScaledCanvas {
                ScrollView(showsIndicators: false) {
                    VStack(spacing: 16) {
                        SheetHeader(title: T("text_title"), subtitle: T("text_subtitle")) {
                            hideKeyboard()
                            showText = false
                        }
                        ZStack(alignment: .topLeading) {
                            if text.isEmpty {
                                Text(T("text_placeholder"))
                                    .font(.system(size: 18, weight: .regular))
                                    .foregroundColor(PTMYTheme.muted.opacity(0.75))
                                    .padding(.top, 18)
                                    .padding(.leading, 20)
                                    .allowsHitTesting(false)
                            }
                            TextEditor(text: $text)
                                .font(.system(size: 18, weight: .regular))
                                .foregroundColor(.white)
                                .modifier(ClearTextEditorBackground())
                                .padding(8)
                                .frame(minHeight: 150)
                        }
                        .background(RoundedRectangle(cornerRadius: 22, style: .continuous).fill(Color.white.opacity(0.07)))
                        .overlay(RoundedRectangle(cornerRadius: 22, style: .continuous).strokeBorder(Color.white.opacity(0.14), lineWidth: 1))

                        HStack(spacing: 12) {
                            sheetButton(icon: "paperplane", title: T("send"), primary: true) {
                                sendText()
                            }
                            sheetButton(icon: "doc.on.clipboard", title: T("paste_send"), primary: false) {
                                pasteAndSend()
                            }
                        }
                        HStack(spacing: 12) {
                            sheetButton(icon: "delete.left", title: T("delete"), primary: false) {
                                sendKey("backspace")
                            }
                            sheetButton(icon: "return", title: T("enter"), primary: false) {
                                sendKey("enter")
                            }
                        }
                        Text(status.isEmpty ? T("status_ready") : status)
                            .font(.system(size: 12, weight: .medium))
                            .foregroundColor(PTMYTheme.muted)
                            .padding(.top, 4)
                    }
                    .padding(20)
                }
                .frame(width: 390, height: 844)
            }
        }
        .preferredColorScheme(.dark)
    }

    private func sheetButton(icon: String, title: String, primary: Bool, action: @escaping () -> Void) -> some View {
        Button(action: {
            Haptics.tap()
            action()
        }) {
            HStack(spacing: 8) {
                Image(systemName: icon)
                    .font(.system(size: 16, weight: .bold))
                Text(title)
                    .font(.system(size: 16, weight: .bold))
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)
            }
            .foregroundColor(.white)
            .frame(maxWidth: .infinity)
            .frame(height: 56)
            .background(
                RoundedRectangle(cornerRadius: 18, style: .continuous)
                    .fill(primary ? AnyShapeStyle(PTMYTheme.accentGradient) : AnyShapeStyle(Color.white.opacity(0.09)))
            )
            .overlay(
                RoundedRectangle(cornerRadius: 18, style: .continuous)
                    .strokeBorder(Color.white.opacity(primary ? 0.0 : 0.12), lineWidth: 1)
            )
            .shadow(color: primary ? PTMYTheme.teal.opacity(0.38) : Color.clear, radius: 12, x: 0, y: 6)
            .contentShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
        }
        .buttonStyle(PressButtonStyle(scale: 0.96))
    }

    // MARK: Touchpad sheet

    private var padSheet: some View {
        ZStack {
            AmbientBackground()
            ScaledCanvas {
            VStack(spacing: 16) {
                SheetHeader(title: T("touchpad"), subtitle: T("pad_hint")) {
                    showPad = false
                }
                ZStack {
                    RoundedRectangle(cornerRadius: 28, style: .continuous)
                        .fill(LinearGradient(
                            colors: [Color.white.opacity(0.10), Color.white.opacity(0.035)],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        ))
                    RoundedRectangle(cornerRadius: 28, style: .continuous)
                        .strokeBorder(PTMYTheme.glassStroke, lineWidth: 1)
                    VStack(spacing: 10) {
                        Image(systemName: "hand.draw.fill")
                            .font(.system(size: 42, weight: .regular))
                            .foregroundColor(Color.white.opacity(0.20))
                        Text(T("pad_drag"))
                            .font(.system(size: 13, weight: .medium))
                            .foregroundColor(Color.white.opacity(0.35))
                    }
                    .allowsHitTesting(false)
                    Circle()
                        .stroke(PTMYTheme.cyan, lineWidth: 2)
                        .frame(width: 72, height: 72)
                        .scaleEffect(pulseScale)
                        .opacity(pulseOpacity)
                        .allowsHitTesting(false)
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .contentShape(RoundedRectangle(cornerRadius: 28, style: .continuous))
                .gesture(
                    DragGesture(minimumDistance: 0)
                        .onChanged { value in
                            if let last = lastPoint {
                                let dx = Int((value.location.x - last.x) * 2)
                                let dy = Int((value.location.y - last.y) * 2)
                                if abs(dx) > 1 || abs(dy) > 1 {
                                    dragMoved = true
                                    sendMouse(dx: dx, dy: dy, click: false)
                                }
                            } else {
                                dragMoved = false
                            }
                            lastPoint = value.location
                        }
                        .onEnded { _ in
                            if !dragMoved {
                                sendMouse(dx: 0, dy: 0, click: true)
                                triggerPulse()
                            }
                            lastPoint = nil
                            dragMoved = false
                        }
                )
            }
            .padding(20)
            .frame(width: 390, height: 844)
            }
        }
        .preferredColorScheme(.dark)
    }

    private func triggerPulse() {
        pulseScale = 0.6
        pulseOpacity = 0.9
        withAnimation(.easeOut(duration: 0.4)) {
            pulseScale = 1.9
            pulseOpacity = 0.0
        }
    }

    // MARK: Version

    private var appVersionText: String {
        let version = Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "?"
        let build = Bundle.main.infoDictionary?["CFBundleVersion"] as? String ?? "?"
        return "\(T("version")): \(version) (\(build))"
    }

    // MARK: Lifecycle / network

    private func setup() {
        status = T("status_ready")
        discovery.onFound = { device in
            DispatchQueue.main.async {
                if !self.connected && !self.didAutoConnect {
                    self.didAutoConnect = true
                    self.host = device.host
                    self.deviceName = device.name
                    self.connect(to: device.host)
                }
            }
        }
        connect()
        if !didAutoScan {
            didAutoScan = true
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.7) {
                discovery.scan()
            }
        }
    }

    private func hideKeyboard() {
        UIApplication.shared.sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
    }

    private func baseURL() -> URL? {
        let value = host.trimmingCharacters(in: .whitespacesAndNewlines)
        if value.isEmpty { return nil }
        if value.hasPrefix("http://") || value.hasPrefix("https://") {
            return URL(string: value)
        }
        return URL(string: "http://\(value):8765")
    }

    private func connect(to rawHost: String? = nil) {
        let value = (rawHost ?? host).trimmingCharacters(in: .whitespacesAndNewlines)
        if rawHost != nil {
            host = value
        }
        let base: URL?
        if value.hasPrefix("http://") || value.hasPrefix("https://") {
            base = URL(string: value)
        } else if value.isEmpty {
            base = nil
        } else {
            base = URL(string: "http://\(value):8765")
        }
        guard let health = base?.appendingPathComponent("health") else {
            status = T("invalid_addr")
            connected = false
            return
        }
        status = T("connecting")
        var request = URLRequest(url: health)
        request.timeoutInterval = 3
        request.cachePolicy = .reloadIgnoringLocalCacheData
        URLSession.shared.dataTask(with: request) { _, response, error in
            DispatchQueue.main.async {
                if error != nil {
                    self.status = self.T("cannot_connect")
                    self.connected = false
                    return
                }
                let code = (response as? HTTPURLResponse)?.statusCode ?? 0
                if code == 200 {
                    self.status = self.T("connected_ok")
                    self.connected = true
                    Haptics.success()
                } else {
                    self.status = self.T("response") + ": \(code)"
                    self.connected = false
                }
            }
        }.resume()
    }

    private func sendText() {
        hideKeyboard()
        guard let base = baseURL() else {
            status = T("need_connect")
            return
        }
        var request = URLRequest(url: base.appendingPathComponent("send"))
        request.httpMethod = "POST"
        request.httpBody = text.data(using: .utf8)
        request.timeoutInterval = 4
        status = T("sending")
        URLSession.shared.dataTask(with: request) { _, _, error in
            DispatchQueue.main.async {
                if error != nil {
                    self.status = self.T("error")
                } else {
                    self.status = self.T("sent")
                    Haptics.success()
                }
            }
        }.resume()
    }

    private func pasteAndSend() {
        let value = UIPasteboard.general.string ?? ""
        if value.isEmpty {
            status = T("paste_empty")
            return
        }
        text = value
        sendText()
    }

    private func sendKey(_ key: String) {
        hideKeyboard()
        guard let base = baseURL() else {
            status = T("need_connect")
            return
        }
        var request = URLRequest(url: base.appendingPathComponent("key"))
        request.httpMethod = "POST"
        request.httpBody = key.data(using: .utf8)
        request.timeoutInterval = 4
        URLSession.shared.dataTask(with: request) { _, _, error in
            DispatchQueue.main.async {
                if error != nil {
                    self.status = self.T("error")
                } else {
                    self.status = self.T("key_prefix") + ": \(key)"
                }
            }
        }.resume()
    }

    private func sendMouse(dx: Int, dy: Int, click: Bool) {
        guard let base = baseURL() else { return }
        var components = URLComponents(url: base.appendingPathComponent("mouse"), resolvingAgainstBaseURL: false)
        components?.queryItems = [
            URLQueryItem(name: "dx", value: String(dx)),
            URLQueryItem(name: "dy", value: String(dy)),
            URLQueryItem(name: "click", value: click ? "1" : "0")
        ]
        guard let url = components?.url else { return }
        var request = URLRequest(url: url)
        request.httpMethod = "GET"
        request.timeoutInterval = 2
        URLSession.shared.dataTask(with: request) { _, _, _ in }.resume()
        if click {
            Haptics.tap()
            status = T("tap")
        }
    }
}

// MARK: - D-Pad

struct DPadView: View {
    let size: CGFloat
    let onKey: (String) -> Void
    @State private var pressedKey: String? = nil

    var body: some View {
        let arrow = size * 0.235
        let ok = size * 0.36
        return ZStack {
            Circle()
                .fill(
                    LinearGradient(
                        colors: [Color.white.opacity(0.11), Color.white.opacity(0.035)],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    )
                )
                .overlay(Circle().strokeBorder(PTMYTheme.glassStroke, lineWidth: 1))
                .shadow(color: Color.black.opacity(0.45), radius: 26, x: 0, y: 14)

            Circle()
                .stroke(PTMYTheme.cyan.opacity(0.10), lineWidth: 14)
                .blur(radius: 10)
                .padding(size * 0.10)

            arrowButton("chevron.up", key: "up", buttonSize: arrow)
                .offset(y: -(size * 0.325))
            arrowButton("chevron.down", key: "down", buttonSize: arrow)
                .offset(y: size * 0.325)
            arrowButton("chevron.left", key: "left", buttonSize: arrow)
                .offset(x: -(size * 0.325))
            arrowButton("chevron.right", key: "right", buttonSize: arrow)
                .offset(x: size * 0.325)

            okButton(buttonSize: ok)
        }
        .frame(width: size, height: size)
    }

    private func arrowButton(_ icon: String, key: String, buttonSize: CGFloat) -> some View {
        Button(action: {
            Haptics.tap()
            pressedKey = key
            onKey(key)
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.16) {
                if pressedKey == key {
                    pressedKey = nil
                }
            }
        }) {
            Image(systemName: icon)
                .font(.system(size: buttonSize * 0.40, weight: .semibold))
                .foregroundColor(.white)
                .frame(width: buttonSize, height: buttonSize)
                .contentShape(Circle())
        }
        .buttonStyle(PressButtonStyle())
        .glassCircle()
        .overlay(
            Circle()
                .stroke(PTMYTheme.cyan.opacity(pressedKey == key ? 0.9 : 0), lineWidth: 2)
                .animation(.easeOut(duration: 0.14), value: pressedKey)
        )
    }

    private func okButton(buttonSize: CGFloat) -> some View {
        Button(action: {
            Haptics.tap()
            onKey("ok")
        }) {
            Text("OK")
                .font(.system(size: buttonSize * 0.25, weight: .heavy, design: .rounded))
                .foregroundColor(.white)
                .frame(width: buttonSize, height: buttonSize)
                .background(Circle().fill(PTMYTheme.okGradient))
                .overlay(Circle().strokeBorder(Color.white.opacity(0.35), lineWidth: 1))
                .shadow(color: PTMYTheme.teal.opacity(0.55), radius: 18, x: 0, y: 8)
                .contentShape(Circle())
        }
        .buttonStyle(PressButtonStyle(scale: 0.90))
    }
}
