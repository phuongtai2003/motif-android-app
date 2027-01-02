import Foundation

private let forecastAddress = "https://api.open-meteo.com/v1/forecast"
private let forecastParameters =
    "hourly=temperature_2m,weather_code,is_day&timeformat=unixtime&timezone=auto&forecast_days=8"
private let formatVersion = 1
private let secondsUntilOld = 3 * 3_600
private let secondsOfOneFailure = 0.0..<60.0
private let longestLoad: Duration = .seconds(5)
private let largestAnswer = 65_536
private let largestForecastFile = 65_536
private let mostHours = 200
private let secondsUntilYear10000 = 0...253_402_300_799
private let possibleCelsius = -90.0...60.0

struct ForecastHour: Codable {
    let start: Int
    let celsius: Double
    let code: Int
    let isDay: Bool

    var isUsable: Bool {
        secondsUntilYear10000.contains(start) && possibleCelsius.contains(celsius)
    }
}

struct Forecast: Codable {
    let version: Int
    let loadedAt: Int
    let hours: [ForecastHour]

    var isUsable: Bool {
        version == formatVersion && secondsUntilYear10000.contains(loadedAt)
            && !hours.isEmpty && hours.allSatisfy(\.isUsable)
    }

    func isFresh(at now: Date) -> Bool {
        (0..<secondsUntilOld).contains(Int(now.timeIntervalSince1970) - loadedAt)
    }
}

actor Forecasts {
    static let shared = Forecasts()

    private var loads: [Int: Task<Forecast?, Never>] = [:]
    private var failures: [Int: Date] = [:]

    static func stored(for ready: ReadyWidget, in root: URL? = WidgetStorage.folder) -> Forecast? {
        guard let forecast: Forecast = WidgetStorage.read(fileName(of: ready), upTo: largestForecastFile, in: root),
              forecast.isUsable
        else { return nil }
        return forecast
    }

    func current(for ready: ReadyWidget, place: WeatherPlace, now: Date) async -> Forecast? {
        let stored = Self.stored(for: ready)
        if let stored, stored.isFresh(at: now) { return stored }
        if let failure = failures[ready.id], secondsOfOneFailure.contains(now.timeIntervalSince(failure)) { return stored }
        let load = loads[ready.id] ?? Task { await loadForecast(for: place, now: now) }
        loads[ready.id] = load
        let loaded = await load.value
        loads[ready.id] = nil
        guard let loaded else {
            failures[ready.id] = now
            return stored
        }
        Self.store(loaded, for: ready)
        return loaded
    }

    private static func store(_ forecast: Forecast, for ready: ReadyWidget) {
        guard let file = WidgetStorage.folder?.appendingPathComponent(fileName(of: ready)),
              let bytes = try? JSONEncoder().encode(forecast)
        else { return }
        try? bytes.write(to: file, options: .atomic)
    }

    private static func fileName(of ready: ReadyWidget) -> String {
        "\(ready.id)/forecast.json"
    }
}

func readForecast(_ answer: Data, now: Date) -> Forecast? {
    guard let hourly = try? JSONDecoder().decode(OpenMeteoAnswer.self, from: answer).hourly,
          Set([hourly.time.count, hourly.temperature_2m.count, hourly.weather_code.count, hourly.is_day.count]).count == 1
    else { return nil }
    let hours = hourly.time.indices.compactMap(hourly.hour).sorted { $0.start < $1.start }.prefix(mostHours)
    guard !hours.isEmpty else { return nil }
    return Forecast(version: formatVersion, loadedAt: Int(now.timeIntervalSince1970), hours: Array(hours))
}

private struct OpenMeteoAnswer: Decodable {
    let hourly: Hourly

    struct Hourly: Decodable {
        let time: [Readable<Int>]
        let temperature_2m: [Readable<Double>]
        let weather_code: [Readable<Int>]
        let is_day: [Readable<Int>]

        func hour(_ index: Int) -> ForecastHour? {
            guard let start = time[index].value,
                  let celsius = temperature_2m[index].value,
                  let code = weather_code[index].value,
                  let daylight = is_day[index].value
            else { return nil }
            let hour = ForecastHour(start: start, celsius: celsius, code: code, isDay: daylight == 1)
            return hour.isUsable ? hour : nil
        }
    }
}

private struct Readable<Value: Decodable>: Decodable {
    let value: Value?

    init(from decoder: Decoder) throws {
        value = try? decoder.singleValueContainer().decode(Value.self)
    }
}

private func loadForecast(for place: WeatherPlace, now: Date) async -> Forecast? {
    let position = String(format: "latitude=%.2f&longitude=%.2f", place.latitude, place.longitude)
    guard let address = URL(string: "\(forecastAddress)?\(position)&\(forecastParameters)"),
          let answer = try? await read(address)
    else { return nil }
    return readForecast(answer, now: now)
}

private func read(_ address: URL) async throws -> Data? {
    let session = URLSession(configuration: configurationThatKeepsNothing(), delegate: NoRedirects(), delegateQueue: nil)
    let deadline = Task {
        try await Task.sleep(for: longestLoad)
        session.invalidateAndCancel()
    }
    defer {
        deadline.cancel()
        session.invalidateAndCancel()
    }
    let (bytes, response) = try await session.bytes(for: request(for: address))
    guard (response as? HTTPURLResponse)?.statusCode == 200 else { return nil }
    var answer = Data()
    for try await byte in bytes {
        guard answer.count < largestAnswer else { return nil }
        answer.append(byte)
    }
    return answer
}

private func configurationThatKeepsNothing() -> URLSessionConfiguration {
    let configuration = URLSessionConfiguration.ephemeral
    configuration.httpCookieStorage = nil
    configuration.urlCache = nil
    return configuration
}

private func request(for address: URL) -> URLRequest {
    var request = URLRequest(url: address)
    request.setValue("Motif", forHTTPHeaderField: "User-Agent")
    request.setValue("identity", forHTTPHeaderField: "Accept-Encoding")
    request.setValue("en", forHTTPHeaderField: "Accept-Language")
    return request
}

private final class NoRedirects: NSObject, URLSessionTaskDelegate {
    func urlSession(
        _ session: URLSession,
        task: URLSessionTask,
        willPerformHTTPRedirection response: HTTPURLResponse,
        newRequest request: URLRequest,
    ) async -> URLRequest? {
        nil
    }
}
