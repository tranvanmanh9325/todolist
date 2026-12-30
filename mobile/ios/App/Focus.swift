import AVFoundation
import Observation
import SwiftUI
import TodoKit
import UserNotifications

enum Sound: String, CaseIterable {
    case off, rain, brown, white
}

/// Looping noise synthesised on the device, so there are no audio files or licences.
@MainActor
private final class Ambient {
    private let engine = AVAudioEngine()
    private let player = AVAudioPlayerNode()
    private let format = AVAudioFormat(standardFormatWithSampleRate: 22_050, channels: 1)
    private var playing = Sound.off

    init() {
        engine.attach(player)
        engine.connect(player, to: engine.mainMixerNode, format: format)
    }

    func play(_ sound: Sound) {
        guard sound != playing else { return }
        playing = sound
        player.stop()
        guard sound != .off, let buffer = noise(sound) else {
            engine.stop()
            return
        }
        try? AVAudioSession.sharedInstance().setCategory(.playback, options: .mixWithOthers)
        guard (try? engine.start()) != nil else { return }
        player.scheduleBuffer(buffer, at: nil, options: .loops)
        player.play()
    }

    private func noise(_ sound: Sound) -> AVAudioPCMBuffer? {
        guard let format, let buffer = AVAudioPCMBuffer(pcmFormat: format, frameCapacity: 22_050 * 8),
              let samples = buffer.floatChannelData?[0] else { return nil }
        buffer.frameLength = buffer.frameCapacity
        var last: Float = 0
        var drop: Float = 0
        for index in 0..<Int(buffer.frameLength) {
            let white = Float.random(in: -1...1)
            switch sound {
            case .brown:
                last = (last + 0.02 * white) / 1.02
                samples[index] = last * 3.5
            case .rain:
                // A soft hiss with short random taps for the drops.
                last = 0.6 * last + 0.4 * white
                if Float.random(in: 0...1) < 0.0012 { drop = 0.7 }
                drop *= 0.985
                samples[index] = last * 0.22 + drop * white * 0.5
            default:
                samples[index] = white * 0.25
            }
        }
        return buffer
    }
}

/// The one running focus timer. It survives the app being closed; `record` gets the minutes spent.
@MainActor @Observable
final class FocusStore {
    private(set) var timer: FocusTimer?
    private(set) var sound: Sound
    @ObservationIgnored var record: (FocusInput) -> Void = { _ in }
    @ObservationIgnored private let ambient = Ambient()
    @ObservationIgnored private var finishing: Task<Void, Never>?

    private static let timerKey = "focus-timer"
    private static let soundKey = "focus-sound"
    private static let notification = "focus-end"

    init() {
        timer = UserDefaults.standard.data(forKey: Self.timerKey).flatMap { try? JSONDecoder().decode(FocusTimer.self, from: $0) }
        sound = UserDefaults.standard.string(forKey: Self.soundKey).flatMap(Sound.init) ?? .off
    }

    /// Called once the app is ready, so a session that ran out while it was closed gets recorded.
    func restore() {
        watch()
        play()
    }

    func start(_ task: TodoTask? = nil) {
        stop()
        set(FocusTimer(taskId: task?.id, title: task?.title ?? "", minutes: task?.durationMinutes ?? FocusTimer.defaultMinutes))
    }

    func toggle() {
        guard var next = timer else { return }
        if next.endsAt == nil { next.resume() } else { next.pause() }
        set(next)
    }

    func stop() {
        guard let current = timer else { return }
        set(nil)
        log(current, minutes: current.spentMinutes(), at: Date())
    }

    func choose(_ next: Sound) {
        sound = next
        UserDefaults.standard.set(next.rawValue, forKey: Self.soundKey)
        play()
    }

    /// Signing out: nothing is recorded, and the next account starts clean.
    func clear() {
        set(nil)
    }

    private func log(_ timer: FocusTimer, minutes: Int, at date: Date) {
        guard !timer.onBreak, minutes >= 1 else { return }
        record(FocusInput(taskId: timer.taskId, minutes: minutes, day: Dates.day(date)))
    }

    private func set(_ next: FocusTimer?) {
        store(next)
        scheduleNotification()
        watch()
        play()
    }

    private func store(_ next: FocusTimer?) {
        timer = next
        let data = next.flatMap { try? JSONEncoder().encode($0) }
        UserDefaults.standard.set(data, forKey: Self.timerKey)
    }

    private func play() {
        ambient.play(timer?.endsAt != nil && timer?.onBreak == false ? sound : .off)
    }

    private func watch() {
        finishing?.cancel()
        guard let current = timer, let endsAt = current.endsAt else { return }
        finishing = Task { [weak self] in
            try? await Task.sleep(for: .seconds(max(endsAt.timeIntervalSinceNow, 0)))
            guard !Task.isCancelled else { return }
            self?.finish(current, at: endsAt)
        }
    }

    private func finish(_ current: FocusTimer, at endsAt: Date) {
        // The break waits for the user to start it. The delivered notification is left alone.
        var next: FocusTimer?
        if !current.onBreak {
            let now = Date()
            next = FocusTimer(taskId: current.taskId, title: current.title, minutes: FocusTimer.breakMinutes, onBreak: true, now: now)
            next?.pause(at: now)
        }
        store(next)
        play()
        log(current, minutes: Int(current.total / 60), at: endsAt)
    }

    /// The "finished" alert is delivered by the system, so it arrives with the app closed.
    func scheduleNotification() {
        let center = UNUserNotificationCenter.current()
        center.removePendingNotificationRequests(withIdentifiers: [Self.notification])
        guard let timer, let endsAt = timer.endsAt, endsAt.timeIntervalSinceNow > 1 else { return }
        let content = UNMutableNotificationContent()
        content.title = String(localized: timer.onBreak ? "focus.breakDone" : "focus.done")
        content.body = timer.title
        content.sound = .default
        let trigger = UNTimeIntervalNotificationTrigger(timeInterval: endsAt.timeIntervalSinceNow, repeats: false)
        center.add(UNNotificationRequest(identifier: Self.notification, content: content, trigger: trigger))
    }
}

/// "in 3 days", "2 hours ago"; nil for a task due today with no time.
func countdown(day: String, time: String?, now: Date = Date()) -> String? {
    guard let due = Dates.parse(day, time: time) else { return nil }
    let formatter = RelativeDateTimeFormatter()
    formatter.locale = uiLocale
    formatter.dateTimeStyle = .numeric
    if time != nil { return formatter.localizedString(for: due, relativeTo: now) }
    if day == Dates.day(now) { return nil }
    let calendar = Calendar.current
    let days = calendar.dateComponents([.day], from: calendar.startOfDay(for: now), to: due).day ?? 0
    return formatter.localizedString(from: DateComponents(day: days))
}

/// The running timer: a ring, pause and stop, and the ambient sound.
struct FocusBar: View {
    let focus: FocusStore

    var body: some View {
        if let timer = focus.timer {
            TimelineView(.periodic(from: .now, by: 0.5)) { context in
                let left = timer.timeLeft(at: context.date)
                HStack(spacing: 12) {
                    ZStack {
                        Circle().stroke(.quaternary, lineWidth: 5)
                        Circle().trim(from: 0, to: 1 - left / timer.total)
                            .stroke(.tint, style: StrokeStyle(lineWidth: 5, lineCap: .round))
                            .rotationEffect(.degrees(-90))
                        Text(verbatim: FocusTimer.clock(left)).font(.footnote.weight(.semibold)).monospacedDigit()
                    }
                    .frame(width: 60, height: 60)

                    VStack(alignment: .leading, spacing: 2) {
                        Text(timer.onBreak ? "focus.break" : "focus.title").fontWeight(.semibold)
                        if !timer.title.isEmpty { Text(timer.title).font(.caption).lineLimit(2) }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)

                    if !timer.onBreak { soundMenu }
                    control(timer.endsAt == nil ? "focus.resume" : "focus.pause", timer.endsAt == nil ? "play.fill" : "pause.fill") {
                        focus.toggle()
                    }
                    control("focus.stop", "stop.fill") { focus.stop() }
                }
            }
            .padding(12)
            .liquidGlass(in: RoundedRectangle(cornerRadius: 26, style: .continuous), interactive: true)
            .padding(.horizontal, 16)
        }
    }

    @State private var choosing = false

    private var soundMenu: some View {
        control("focus.sound", focus.sound == .off ? "speaker.slash" : "speaker.wave.2") { choosing = true }
            .popover(isPresented: $choosing) {
                MenuList(rows: Sound.allCases.count) {
                    ForEach(Sound.allCases, id: \.self) { sound in
                        MenuRow(label: Text(LocalizedStringKey("sound.\(sound.rawValue)")), selected: sound == focus.sound) {
                            focus.choose(sound)
                            choosing = false
                        }
                    }
                }
            }
    }

    private func control(_ label: LocalizedStringKey, _ icon: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: icon).frame(width: 40, height: 44).contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(Text(label))
    }
}

/// Focus minutes over the last seven days, with a button to start a session that has no task.
struct FocusStats: View {
    let days: [DailyFocus]
    let start: () -> Void

    var body: some View {
        let calendar = Calendar.current
        let week = (-6...0).compactMap { calendar.date(byAdding: .day, value: $0, to: Date()) }.map { date in
            (date: date, minutes: days.first { $0.day == Dates.day(date) }?.minutes ?? 0)
        }
        let best = max(week.map(\.minutes).max() ?? 0, 1)
        VStack(alignment: .leading, spacing: 10) {
            Text("focus.stats").fontWeight(.semibold)
            Text("focus.summary \(week.last?.minutes ?? 0) \(week.reduce(0) { $0 + $1.minutes })").font(.caption).foregroundStyle(.secondary)
            HStack(alignment: .bottom) {
                ForEach(week, id: \.date) { day in
                    VStack(spacing: 4) {
                        Capsule().fill(.tint).frame(width: 14, height: max(4, 48 * CGFloat(day.minutes) / CGFloat(best)))
                        Text(day.date.formatted(.dateTime.weekday(.abbreviated).locale(uiLocale))).font(.caption2).lineLimit(1)
                    }
                    .frame(maxWidth: .infinity)
                    .accessibilityElement(children: .ignore)
                    .accessibilityLabel(Text(day.date.formatted(.dateTime.weekday(.wide).locale(uiLocale))))
                    .accessibilityValue(Text("task.minutes \(day.minutes)"))
                }
            }
            .frame(height: 72, alignment: .bottom)
            Button(action: start) { Text("focus.startFor \(FocusTimer.defaultMinutes)").frame(maxWidth: .infinity) }
                .primaryGlassButton()
        }
        .padding(.vertical, 6)
    }
}
