import AppIntents
import Foundation
import WidgetKit

private let clockEntryCount = 120
private let dayEntryCount = 40
private let clockReloadSeconds: TimeInterval = 3600
private let missingDesignReloadSeconds: TimeInterval = 900
private let forecastReloadSeconds: TimeInterval = 10_800
private let missingForecastReloadSeconds: TimeInterval = 3600
private let secondsPerMinute: TimeInterval = 60
private let secondsPerDay: TimeInterval = 86_400
private let expiredClockCharacters = ["-", "-", ":", "-", "-"]

struct WidgetEntry: TimelineEntry {
    let date: Date
    let widgetId: Int?
    let sheet: WidgetSheet?
    let day: WidgetDayEntry?
    let time: [String]?
    let weather: WeatherTexts?
    let isPreview: Bool

    init(
        date: Date,
        widgetId: Int? = nil,
        sheet: WidgetSheet? = nil,
        day: WidgetDayEntry? = nil,
        time: [String]? = nil,
        weather: WeatherTexts? = nil,
        isPreview: Bool = false,
    ) {
        self.date = date
        self.widgetId = widgetId
        self.sheet = sheet
        self.day = day
        self.time = time
        self.weather = weather
        self.isPreview = isPreview
    }
}

struct WidgetTimelineProvider: AppIntentTimelineProvider {
    func placeholder(in context: Context) -> WidgetEntry {
        WidgetEntry(date: .now, isPreview: true)
    }

    func snapshot(for configuration: PickDesign, in context: Context) async -> WidgetEntry {
        if context.isPreview {
            return WidgetEntry(date: .now, isPreview: true)
        }
        let ready = loadReadyWidget(for: configuration.design)
        if let ready, let place = ready.sheet.weather {
            return weatherEntries(for: ready, place: place, forecast: Forecasts.stored(for: ready), now: .now)[0]
        }
        return buildSnapshotEntry(
            now: .now,
            calendar: gregorianCalendar(),
            usesTwelveHour: usesTwelveHourClock(),
            loadReady: { ready },
        )
    }

    func timeline(for configuration: PickDesign, in context: Context) async -> Timeline<WidgetEntry> {
        let ready = loadReadyWidget(for: configuration.design)
        if let ready, let place = ready.sheet.weather {
            let forecast = context.isPreview
                ? Forecasts.stored(for: ready)
                : await Forecasts.shared.current(for: ready, place: place, now: .now)
            let entries = weatherEntries(for: ready, place: place, forecast: forecast, now: .now)
            return Timeline(entries: entries, policy: .after(weatherReloadDate(for: forecast, now: .now)))
        }
        let built = buildWidgetTimeline(
            now: .now,
            calendar: gregorianCalendar(),
            usesTwelveHour: usesTwelveHourClock(),
            loadReady: { ready },
        )
        return Timeline(entries: built.entries, policy: .after(built.reloadDate))
    }
}

func loadReadyWidget(for design: Design?, in root: URL? = WidgetStorage.folder) -> ReadyWidget? {
    guard let design else { return WidgetStorage.newestReadyWidget(in: root) }
    guard let parsed = parseDesignIdentifier(design.id) else { return nil }
    return WidgetStorage.readyWidget(id: parsed.widgetId, title: parsed.title, in: root)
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

func nearestArea(in areas: [[Int]], for size: CGSize) -> WidgetAreaSize? {
    areas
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
    guard let ready = loadReady() else {
        return ([WidgetEntry(date: now)], now.addingTimeInterval(missingDesignReloadSeconds))
    }
    if ready.sheet.kind == "CLOCK" {
        return (
            clockEntries(id: ready.id, sheet: ready.sheet, now: now, calendar: calendar, usesTwelveHour: usesTwelveHour),
            now.addingTimeInterval(clockReloadSeconds),
        )
    }
    let today = calendar.startOfDay(for: now)
    let nextMidnight = startOfDay(adding: 1, to: today, in: calendar)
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

func weatherEntries(for ready: ReadyWidget, place: WeatherPlace, forecast: Forecast?, now: Date) -> [WidgetEntry] {
    let writer = WeatherWriter(
        place: place,
        forecast: forecast,
        isFahrenheit: usesFahrenheit(),
        usesTwelveHour: usesTwelveHourClock(),
    )
    let second = Int(now.timeIntervalSince1970)
    return ([second] + writer.changes.filter { $0 > second }).map { moment in
        WidgetEntry(
            date: Date(timeIntervalSince1970: Double(moment)),
            widgetId: ready.id,
            sheet: ready.sheet,
            day: ready.sheet.days.first,
            weather: writer.texts(at: moment),
        )
    }
}

func weatherReloadDate(for forecast: Forecast?, now: Date) -> Date {
    guard let forecast, forecast.isFresh(at: now) else {
        return now.addingTimeInterval(missingForecastReloadSeconds)
    }
    return Date(timeIntervalSince1970: Double(forecast.loadedAt)).addingTimeInterval(forecastReloadSeconds)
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
