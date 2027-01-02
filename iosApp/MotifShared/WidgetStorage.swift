import CoreGraphics
import Foundation

let appGroupIdentifier = "group.dev.taiphuong.motif"
let widgetKindIdentifier = "motif"
private let largestDaysFile = 524_288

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
    let weather: WeatherPlace?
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
    let number: Int?

    var isUsable: Bool {
        width >= 0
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
        width > 0 && height > 0 && isSafeFileName(file)
    }

    func advanceWidth(before next: WidgetPiece?) -> CGFloat {
        next.flatMap { advances[$0.text] } ?? advance
    }
}

enum WidgetStorage {
    static var folder: URL? {
        FileManager.default
            .containerURL(forSecurityApplicationGroupIdentifier: appGroupIdentifier)?
            .appendingPathComponent("widgets")
    }

    static func readyWidgets(in root: URL? = folder) -> [ReadyWidget] {
        widgetIds(in: root).compactMap { readyWidget(id: $0, in: root) }
    }

    static func newestReadyWidget(in root: URL? = folder) -> ReadyWidget? {
        widgetIds(in: root).lazy.compactMap { readyWidget(id: $0, in: root) }.first
    }

    static func readyWidget(id: Int, title: String, in root: URL? = folder) -> ReadyWidget? {
        guard let ready = readyWidget(id: id, in: root), ready.sheet.title == title else { return nil }
        return ready
    }

    static func readyWidget(id: Int, in root: URL? = folder) -> ReadyWidget? {
        guard id > 0, let sheet: WidgetSheet = read("\(id)/days.json", upTo: largestDaysFile, in: root)
        else { return nil }
        return ReadyWidget(id: id, sheet: sheet)
    }

    static func read<Content: Decodable>(_ path: String, in root: URL? = folder) -> Content? {
        guard let bytes = data(path, in: root) else { return nil }
        return try? JSONDecoder().decode(Content.self, from: bytes)
    }

    static func read<Content: Decodable>(_ path: String, upTo limit: Int, in root: URL? = folder) -> Content? {
        guard let fullPath = root?.appendingPathComponent(path).path,
              let bytes = try? FileHandle(forReadingAtPath: fullPath)?.read(upToCount: limit + 1),
              bytes.count <= limit
        else { return nil }
        return try? JSONDecoder().decode(Content.self, from: bytes)
    }

    static func data(_ path: String, in root: URL? = folder) -> Data? {
        guard let fullPath = root?.appendingPathComponent(path).path else { return nil }
        return FileManager.default.contents(atPath: fullPath)
    }

    private static func widgetIds(in root: URL?) -> [Int] {
        guard let root,
              let names = try? FileManager.default.contentsOfDirectory(atPath: root.path)
        else { return [] }
        return names.compactMap(positiveWidgetId).sorted(by: >)
    }
}

func positiveWidgetId(_ name: String) -> Int? {
    guard let id = Int(name), id > 0, String(id) == name else { return nil }
    return id
}

func isSafeFileName(_ name: String) -> Bool {
    !name.isEmpty && !name.contains("/") && !name.contains("..")
}

func gregorianCalendar(timeZone: TimeZone = .autoupdatingCurrent) -> Calendar {
    var calendar = Calendar(identifier: .gregorian)
    calendar.timeZone = timeZone
    return calendar
}

func dayIdentifier(for date: Date, calendar: Calendar) -> String {
    let parts = calendar.dateComponents([.year, .month, .day], from: date)
    return String(format: "%04d-%02d-%02d", parts.year ?? 0, parts.month ?? 0, parts.day ?? 0)
}
