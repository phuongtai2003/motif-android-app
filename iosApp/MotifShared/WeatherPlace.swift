import Foundation

struct WeatherPlace: Decodable {
    let name: String
    let latitude: Double
    let longitude: Double
    let timeZone: String
    let skies: [WeatherSky]

    var calendar: Calendar {
        gregorianCalendar(timeZone: TimeZone(identifier: timeZone) ?? .autoupdatingCurrent)
    }

    func sky(for code: Int) -> WeatherSky? {
        skies.first { $0.codes.contains(code) }
    }
}

struct WeatherSky: Decodable {
    let codes: [Int]
    let day: String
    let night: String
    let words: String
}
