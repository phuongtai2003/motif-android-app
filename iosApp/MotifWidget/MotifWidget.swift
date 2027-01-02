import Foundation
import SwiftUI
import WidgetKit

private let appGroupIdentifier = "group.dev.taiphuong.motif"
private let widgetKindIdentifier = "motif"
private let clockEntryCount = 120
private let dayEntryCount = 40
private let clockReloadSeconds: TimeInterval = 3600
private let secondsPerMinute: TimeInterval = 60
private let secondsPerDay: TimeInterval = 86_400
private let expiredClockCharacters = ["-", "-", ":", "-", "-"]
private let renderScale: CGFloat = 3
private let defaultWhiteArgb = -1
private let defaultBlackArgb = -16_777_216

struct ReadyWidget {
    let id: Int
    let sheet: WidgetSheet
}

struct WidgetAreaSize: Equatable {
    let width: Int
    let height: Int
}

struct WidgetSheet: Decodable {
    let title: String
    let kind: String
    let background: Int
    let textColor: Int
    let areas: [[Int]]
    let days: [WidgetDayEntry]
}

struct WidgetDayEntry: Decodable {
    let day: String
    let page: String
    let texts: [String: [String]]
    let sentence: String
}

struct WidgetPageFile: Decodable {
    let texts: [WidgetLiveText]
    let pieces: [WidgetPiece]
}

struct WidgetLiveText: Decodable {
    let name: String
    let left: CGFloat
    let baseline: CGFloat
    let width: CGFloat
    let isCentered: Bool

    var isUsable: Bool {
        left.isFinite && baseline.isFinite && width.isFinite && width >= 0
    }
}

struct WidgetPiece: Decodable {
    let name: String
    let text: String
    let file: String
    let left: CGFloat
    let top: CGFloat
    let width: CGFloat
    let height: CGFloat
    let advance: CGFloat
    let advances: [String: CGFloat]

    var isUsable: Bool {
        left.isFinite && top.isFinite && width.isFinite && height.isFinite &&
            width > 0 && height > 0 && advance.isFinite &&
            advances.values.allSatisfy(\.isFinite) && isSafeFileName(file)
    }

    func advanceWidth(before next: WidgetPiece?) -> CGFloat {
        next.flatMap { advances[$0.text] } ?? advance
    }
}

struct WidgetEntry: TimelineEntry {
    let date: Date
    let widgetId: Int?
    let sheet: WidgetSheet?
    let day: WidgetDayEntry?
    let time: [String]?
    let isPreview: Bool

    init(
        date: Date,
        widgetId: Int? = nil,
        sheet: WidgetSheet? = nil,
        day: WidgetDayEntry? = nil,
        time: [String]? = nil,
        isPreview: Bool = false,
    ) {
        self.date = date
        self.widgetId = widgetId
        self.sheet = sheet
        self.day = day
        self.time = time
        self.isPreview = isPreview
    }
}

enum WidgetStorage {
    static var folder: URL? {
        FileManager.default
            .containerURL(forSecurityApplicationGroupIdentifier: appGroupIdentifier)?
            .appendingPathComponent("widgets")
    }

    static func readyWidgets(in root: URL? = folder) -> [ReadyWidget] {
        guard let root,
              let names = try? FileManager.default.contentsOfDirectory(atPath: root.path)
        else { return [] }
        return names
            .compactMap { name -> Int? in
                guard let id = Int(name), id > 0, String(id) == name else { return nil }
                return id
            }
            .sorted(by: >)
            .compactMap { id -> ReadyWidget? in
                let path = root.appendingPathComponent("\(id)/days.json").path
                guard let bytes = FileManager.default.contents(atPath: path),
                      let sheet = try? JSONDecoder().decode(WidgetSheet.self, from: bytes)
                else { return nil }
                return ReadyWidget(id: id, sheet: sheet)
            }
    }

    static func read<Content: Decodable>(_ path: String) -> Content? {
        guard let bytes = data(path) else { return nil }
        return try? JSONDecoder().decode(Content.self, from: bytes)
    }

    static func data(_ path: String) -> Data? {
        guard let fullPath = folder?.appendingPathComponent(path).path else { return nil }
        return FileManager.default.contents(atPath: fullPath)
    }
}

func isSafeFileName(_ name: String) -> Bool {
    !name.isEmpty && !name.contains("/") && !name.contains("..")
}

func gregorianCalendar(timeZone: TimeZone = .autoupdatingCurrent) -> Calendar {
    var calendar = Calendar(identifier: .gregorian)
    calendar.timeZone = timeZone
    return calendar
}

func usesTwelveHourClock(locale: Locale = .autoupdatingCurrent) -> Bool {
    let format = DateFormatter.dateFormat(fromTemplate: "j", options: 0, locale: locale) ?? ""
    return usesTwelveHourFormat(format)
}

func usesTwelveHourFormat(_ format: String) -> Bool {
    var insideQuotes = false
    for character in format {
        if character == "'" {
            insideQuotes.toggle()
        } else if !insideQuotes && (character == "h" || character == "K") {
            return true
        }
    }
    return false
}

func clockCharacters(for date: Date, calendar: Calendar, usesTwelveHour: Bool) -> [String] {
    let parts = calendar.dateComponents([.hour, .minute], from: date)
    let hourValue = parts.hour ?? 0
    let minuteValue = parts.minute ?? 0
    let hour = usesTwelveHour
        ? "\((hourValue + 11) % 12 + 1)"
        : String(format: "%02d", hourValue)
    let minute = String(format: "%02d", minuteValue)
    return (hour + ":" + minute).map(String.init)
}

func dayIdentifier(for date: Date, calendar: Calendar) -> String {
    let parts = calendar.dateComponents([.year, .month, .day], from: date)
    return String(format: "%04d-%02d-%02d", parts.year ?? 0, parts.month ?? 0, parts.day ?? 0)
}

func nearestArea(in areas: [[Int]], for size: CGSize) -> WidgetAreaSize? {
    guard size.width.isFinite && size.height.isFinite else { return nil }
    return areas
        .filter { $0.count == 2 && $0[0] > 0 && $0[1] > 0 }
        .map { WidgetAreaSize(width: $0[0], height: $0[1]) }
        .min { first, second in
            abs(CGFloat(first.width) - size.width) + abs(CGFloat(first.height) - size.height) <
                abs(CGFloat(second.width) - size.width) + abs(CGFloat(second.height) - size.height)
        }
}

func buildWidgetTimeline(
    now: Date,
    calendar: Calendar,
    usesTwelveHour: Bool,
    loadReady: () -> ReadyWidget?,
) -> (entries: [WidgetEntry], reloadDate: Date) {
    let today = calendar.startOfDay(for: now)
    let nextMidnight = startOfDay(adding: 1, to: today, in: calendar)
    guard let ready = loadReady() else {
        return ([WidgetEntry(date: now)], nextMidnight)
    }
    if ready.sheet.kind == "CLOCK" {
        return (
            clockEntries(id: ready.id, sheet: ready.sheet, now: now, calendar: calendar, usesTwelveHour: usesTwelveHour),
            now.addingTimeInterval(clockReloadSeconds),
        )
    }
    return (dayEntries(id: ready.id, sheet: ready.sheet, today: today, calendar: calendar), nextMidnight)
}

func buildSnapshotEntry(
    now: Date,
    calendar: Calendar,
    usesTwelveHour: Bool,
    loadReady: () -> ReadyWidget?,
) -> WidgetEntry {
    guard let ready = loadReady() else {
        return WidgetEntry(date: now)
    }
    if ready.sheet.kind == "CLOCK" {
        let time = clockCharacters(for: now, calendar: calendar, usesTwelveHour: usesTwelveHour)
        return WidgetEntry(date: now, widgetId: ready.id, sheet: ready.sheet, day: ready.sheet.days.first, time: time)
    }
    let key = dayIdentifier(for: now, calendar: calendar)
    let day = ready.sheet.days.first { $0.day == key }
    return WidgetEntry(date: now, widgetId: ready.id, sheet: ready.sheet, day: day)
}

private func startOfDay(adding days: Int, to today: Date, in calendar: Calendar) -> Date {
    guard let target = calendar.date(byAdding: .day, value: days, to: today) else {
        return today.addingTimeInterval(Double(days) * secondsPerDay)
    }
    return calendar.startOfDay(for: target)
}

private func clockEntries(
    id: Int,
    sheet: WidgetSheet,
    now: Date,
    calendar: Calendar,
    usesTwelveHour: Bool,
) -> [WidgetEntry] {
    let start = calendar.dateInterval(of: .minute, for: now)?.start ?? now
    let active = (0..<clockEntryCount).map { minute in
        let moment = start.addingTimeInterval(Double(minute) * secondsPerMinute)
        let characters = clockCharacters(for: moment, calendar: calendar, usesTwelveHour: usesTwelveHour)
        return WidgetEntry(date: moment, widgetId: id, sheet: sheet, day: sheet.days.first, time: characters)
    }
    let end = start.addingTimeInterval(Double(clockEntryCount) * secondsPerMinute)
    let expired = WidgetEntry(date: end, widgetId: id, sheet: sheet, day: sheet.days.first, time: expiredClockCharacters)
    return active + [expired]
}

private func dayEntries(id: Int, sheet: WidgetSheet, today: Date, calendar: Calendar) -> [WidgetEntry] {
    let byDay = Dictionary(sheet.days.map { ($0.day, $0) }, uniquingKeysWith: { first, _ in first })
    let active = (0..<dayEntryCount).map { offset in
        let date = startOfDay(adding: offset, to: today, in: calendar)
        let day = byDay[dayIdentifier(for: date, calendar: calendar)]
        return WidgetEntry(date: date, widgetId: id, sheet: sheet, day: day)
    }
    let end = startOfDay(adding: dayEntryCount, to: today, in: calendar)
    return active + [WidgetEntry(date: end, widgetId: id, sheet: sheet, day: nil)]
}

struct WidgetTimelineProvider: TimelineProvider {
    func placeholder(in context: Context) -> WidgetEntry {
        WidgetEntry(date: .now, isPreview: true)
    }

    func getSnapshot(in context: Context, completion: @escaping (WidgetEntry) -> Void) {
        if context.isPreview {
            completion(WidgetEntry(date: .now, isPreview: true))
            return
        }
        let entry = buildSnapshotEntry(
            now: .now,
            calendar: gregorianCalendar(),
            usesTwelveHour: usesTwelveHourClock(),
            loadReady: { WidgetStorage.readyWidgets().first },
        )
        completion(entry)
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<WidgetEntry>) -> Void) {
        let built = buildWidgetTimeline(
            now: .now,
            calendar: gregorianCalendar(),
            usesTwelveHour: usesTwelveHourClock(),
            loadReady: { WidgetStorage.readyWidgets().first },
        )
        completion(Timeline(entries: built.entries, policy: .after(built.reloadDate)))
    }
}

private struct PlacedPiece: Identifiable {
    let id: Int
    let image: UIImage
    let width: CGFloat
    let height: CGFloat
    let x: CGFloat
    let y: CGFloat
}

private struct RenderedWidget {
    let areaWidth: CGFloat
    let areaHeight: CGFloat
    let background: UIImage
    let pieces: [PlacedPiece]
    let label: String
}

struct WidgetContentView: View {
    let entry: WidgetEntry

    var body: some View {
        GeometryReader { space in
            content(space.size)
        }
        .containerBackground(containerColor, for: .widget)
    }

    private var containerColor: Color {
        if entry.isPreview {
            return Color(red: 0.79, green: 0.95, blue: 0.43)
        }
        return colorFromArgb(entry.sheet?.background ?? defaultWhiteArgb)
    }

    @ViewBuilder
    private func content(_ size: CGSize) -> some View {
        if entry.isPreview {
            previewView(size)
        } else if let rendered = renderedWidget(for: size) {
            ZStack(alignment: .topLeading) {
                Image(uiImage: rendered.background)
                    .resizable()
                    .widgetAccentedRenderingMode(.fullColor)
                    .frame(width: rendered.areaWidth, height: rendered.areaHeight)
                ForEach(rendered.pieces) { item in
                    Image(uiImage: item.image)
                        .resizable()
                        .widgetAccentedRenderingMode(.fullColor)
                        .frame(width: item.width, height: item.height)
                        .offset(x: item.x, y: item.y)
                }
            }
            .frame(width: rendered.areaWidth, height: rendered.areaHeight, alignment: .topLeading)
            .scaleEffect(x: size.width / rendered.areaWidth, y: size.height / rendered.areaHeight, anchor: .topLeading)
            .accessibilityElement()
            .accessibilityLabel(rendered.label)
        } else {
            fallbackView(size)
        }
    }

    private func previewView(_ size: CGSize) -> some View {
        Text("Your widget from Motif")
            .font(.headline)
            .multilineTextAlignment(.center)
            .padding()
            .foregroundStyle(Color(red: 0.11, green: 0.13, blue: 0.08))
            .frame(width: size.width, height: size.height)
    }

    private func fallbackView(_ size: CGSize) -> some View {
        Text(entry.sheet == nil ? "Make a widget in Motif" : "Open Motif once")
            .multilineTextAlignment(.center)
            .padding()
            .foregroundStyle(colorFromArgb(entry.sheet?.textColor ?? defaultBlackArgb))
            .frame(width: size.width, height: size.height)
    }

    private func renderedWidget(for size: CGSize) -> RenderedWidget? {
        guard size.width.isFinite && size.height.isFinite && size.width > 0 && size.height > 0,
              let id = entry.widgetId,
              let sheet = entry.sheet,
              let day = entry.day,
              isSafeFileName(day.page),
              let area = nearestArea(in: sheet.areas, for: size)
        else { return nil }
        let base = "\(id)/\(area.width)x\(area.height) \(day.page)"
        guard let page: WidgetPageFile = WidgetStorage.read("\(base).json"),
              let bytes = WidgetStorage.data("\(base).png"),
              let picture = UIImage(data: bytes, scale: renderScale),
              let pieces = placedPieces(page: page, day: day, base: base)
        else { return nil }
        return RenderedWidget(
            areaWidth: CGFloat(area.width),
            areaHeight: CGFloat(area.height),
            background: picture,
            pieces: pieces,
            label: accessibilityText(for: day),
        )
    }

    private func placedPieces(page: WidgetPageFile, day: WidgetDayEntry, base: String) -> [PlacedPiece]? {
        var result: [PlacedPiece] = []
        for live in page.texts {
            guard live.isUsable else { return nil }
            let keys = entry.time ?? day.texts[live.name] ?? []
            guard let row = piecesFor(live: live, keys: keys, from: page.pieces),
                  let placed = placeRow(row, in: live, base: base, startingId: result.count)
            else { return nil }
            result.append(contentsOf: placed)
        }
        return result
    }

    private func piecesFor(live: WidgetLiveText, keys: [String], from all: [WidgetPiece]) -> [WidgetPiece]? {
        var row: [WidgetPiece] = []
        for key in keys {
            guard let piece = all.first(where: { $0.name == live.name && $0.text == key }),
                  piece.isUsable
            else { return nil }
            row.append(piece)
        }
        return row
    }

    private func placeRow(
        _ row: [WidgetPiece],
        in live: WidgetLiveText,
        base: String,
        startingId: Int,
    ) -> [PlacedPiece]? {
        let widths = row.indices.map { index in
            row[index].advanceWidth(before: index + 1 < row.count ? row[index + 1] : nil)
        }
        let totalWidth = widths.reduce(0, +)
        guard totalWidth.isFinite else { return nil }
        var pen = live.isCentered ? live.left + (live.width - totalWidth) / 2 : live.left
        var placed: [PlacedPiece] = []
        for (piece, width) in zip(row, widths) {
            let x = pen + piece.left
            let y = live.baseline + piece.top
            guard x.isFinite && y.isFinite,
                  let bytes = WidgetStorage.data("\(base)/\(piece.file)"),
                  let image = UIImage(data: bytes, scale: renderScale)
            else { return nil }
            placed.append(
                PlacedPiece(
                    id: startingId + placed.count,
                    image: image,
                    width: piece.width,
                    height: piece.height,
                    x: x,
                    y: y,
                ),
            )
            pen += width
            guard pen.isFinite else { return nil }
        }
        return placed
    }

    private func accessibilityText(for day: WidgetDayEntry) -> String {
        guard let time = entry.time else { return day.sentence }
        return time.contains("-") ? "Open Motif once" : time.joined()
    }

    private func colorFromArgb(_ argb: Int) -> Color {
        Color(
            .sRGB,
            red: Double(argb >> 16 & 255) / 255,
            green: Double(argb >> 8 & 255) / 255,
            blue: Double(argb & 255) / 255,
        )
    }
}

@main
struct MotifWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: widgetKindIdentifier, provider: WidgetTimelineProvider()) { entry in
            WidgetContentView(entry: entry)
        }
        .configurationDisplayName("Motif")
        .description("Shows a widget that you made in Motif.")
        .supportedFamilies([.systemSmall, .systemMedium, .systemLarge])
        .contentMarginsDisabled()
    }
}
