import Foundation

private let weatherSource = "Open-Meteo.com"
private let noForecast = "No forecast"
private let noValue = "–"
private let nextTimeCount = 4
private let hoursBetweenTimes = 3
private let secondsPerHour = 3_600
private let secondsUntilTooOld = 7 * 86_400

struct WeatherHour {
    let hour: String
    let sky: String
    let degrees: String
}

struct WeatherTexts {
    let temperature: String
    let highAndLow: String
    let sky: String
    let source: String
    let hours: [WeatherHour]
    let sentence: String

    func text(for live: WidgetLiveText) -> String? {
        let number = live.number ?? 0
        let nextTime = hours.indices.contains(number) ? hours[number] : nil
        return switch live.name {
        case "TEMPERATURE": temperature
        case "HIGH_AND_LOW": highAndLow
        case "SKY": sky
        case "SOURCE": source
        case "HOUR": nextTime?.hour
        case "HOUR_SKY": nextTime?.sky
        case "HOUR_DEGREES": nextTime?.degrees
        default: nil
        }
    }
}

struct WeatherWriter {
    private struct LocalHour {
        let forecast: ForecastHour
        let day: String
        let hour: Int
        let minute: Int
    }

    private let place: WeatherPlace
    private let isFahrenheit: Bool
    private let usesTwelveHour: Bool
    private let hours: [LocalHour]
    private let shownHours: [LocalHour]

    init(place: WeatherPlace, forecast: Forecast?, isFahrenheit: Bool, usesTwelveHour: Bool) {
        self.place = place
        self.isFahrenheit = isFahrenheit
        self.usesTwelveHour = usesTwelveHour
        let calendar = place.calendar
        hours = (forecast?.hours ?? []).map { hour in
            let date = Date(timeIntervalSince1970: Double(hour.start))
            let clock = calendar.dateComponents([.hour, .minute], from: date)
            return LocalHour(
                forecast: hour,
                day: dayIdentifier(for: date, calendar: calendar),
                hour: clock.hour ?? 0,
                minute: clock.minute ?? 0,
            )
        }
        let tooOldFrom = (forecast?.loadedAt ?? 0) + secondsUntilTooOld
        shownHours = hours.filter { $0.forecast.start + secondsPerHour <= tooOldFrom }
    }

    var changes: [Int] {
        let starts = shownHours.map(\.forecast.start)
        return Set(starts + starts.map { $0 + secondsPerHour }).sorted()
    }

    func texts(at second: Int) -> WeatherTexts {
        let hourStarts = (second - secondsPerHour + 1)...second
        guard let current = shownHours.first(where: { hourStarts.contains($0.forecast.start) }) else {
            return textsWithoutForecast
        }
        let celsiusOfDay = hours.filter { $0.day == current.day }.map(\.forecast.celsius)
        let temperature = degrees(current.forecast.celsius)
        let high = degrees(celsiusOfDay.max() ?? current.forecast.celsius)
        let low = degrees(celsiusOfDay.min() ?? current.forecast.celsius)
        let words = place.sky(for: current.forecast.code)?.words
        return WeatherTexts(
            temperature: temperature,
            highAndLow: "▲ \(high)  ▼ \(low)",
            sky: sky(current),
            source: "\(time(current)) · \(weatherSource)",
            hours: nextTimes(after: current),
            sentence: ["Weather in \(place.name)", temperature, words, "high \(high)", "low \(low)"]
                .compactMap { $0 }
                .joined(separator: ", "),
        )
    }

    private var textsWithoutForecast: WeatherTexts {
        WeatherTexts(
            temperature: noValue,
            highAndLow: noForecast,
            sky: "",
            source: weatherSource,
            hours: Array(repeating: timeWithoutForecast, count: nextTimeCount),
            sentence: "Weather in \(place.name), no forecast",
        )
    }

    private var timeWithoutForecast: WeatherHour {
        WeatherHour(hour: noValue, sky: "", degrees: noValue)
    }

    private func nextTimes(after current: LocalHour) -> [WeatherHour] {
        let next = shownHours
            .filter { $0.forecast.start > current.forecast.start && $0.hour % hoursBetweenTimes == 0 }
            .prefix(nextTimeCount)
            .map { WeatherHour(hour: time($0), sky: sky($0), degrees: degrees($0.forecast.celsius)) }
        return next + Array(repeating: timeWithoutForecast, count: nextTimeCount - next.count)
    }

    private func degrees(_ celsius: Double) -> String {
        let value = isFahrenheit ? celsius * 9 / 5 + 32 : celsius
        return "\(Int((value + 0.5).rounded(.down)))°"
    }

    private func sky(_ hour: LocalHour) -> String {
        guard let sky = place.sky(for: hour.forecast.code) else { return "" }
        return hour.forecast.isDay ? sky.day : sky.night
    }

    private func time(_ local: LocalHour) -> String {
        guard usesTwelveHour else { return String(format: "%02d:%02d", local.hour, local.minute) }
        let hour = (local.hour + 11) % 12 + 1
        return String(format: "%d:%02d", hour, local.minute) + (local.hour < 12 ? " AM" : " PM")
    }
}

func usesFahrenheit(locale: Locale = .autoupdatingCurrent) -> Bool {
    let formatter = MeasurementFormatter()
    formatter.locale = locale
    return formatter.string(from: Measurement(value: 0, unit: UnitTemperature.celsius)).contains("F")
}
