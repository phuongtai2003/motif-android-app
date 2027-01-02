import AppIntents
import Foundation

struct Design: AppEntity {
    static let typeDisplayRepresentation: TypeDisplayRepresentation = "Design"
    static let defaultQuery = Designs()

    let id: String
    let title: String
    let kind: String

    var widgetId: Int? {
        parseDesignIdentifier(id)?.widgetId
    }

    var displayRepresentation: DisplayRepresentation {
        if kind.isEmpty {
            return DisplayRepresentation(title: "\(title)")
        }
        return DisplayRepresentation(title: "\(title)", subtitle: "\(kind)")
    }

    init(id: String, title: String, kind: String) {
        self.id = id
        self.title = title
        self.kind = kind
    }

    init(ready: ReadyWidget) {
        self.id = designIdentifier(widgetId: ready.id, title: ready.sheet.title)
        self.title = ready.sheet.title
        self.kind = widgetKindLabel(for: ready.sheet.kind)
    }
}

struct Designs: EntityQuery {
    func entities(for identifiers: [String]) async throws -> [Design] {
        resolveDesigns(for: identifiers)
    }

    func suggestedEntities() async throws -> [Design] {
        suggestedDesigns()
    }
}

struct PickDesign: WidgetConfigurationIntent {
    static let title: LocalizedStringResource = "Design"
    static let description = IntentDescription("Pick a widget that you made in Motif.")

    @Parameter(title: "Design")
    var design: Design?
}

func designIdentifier(widgetId: Int, title: String) -> String {
    "\(widgetId):\(title)"
}

func parseDesignIdentifier(_ identifier: String) -> (widgetId: Int, title: String)? {
    guard let separator = identifier.firstIndex(of: ":") else { return nil }
    let prefix = String(identifier[..<separator])
    guard let widgetId = positiveWidgetId(prefix) else { return nil }
    let title = String(identifier[identifier.index(after: separator)...])
    return (widgetId, title)
}

func widgetKindLabel(for kind: String) -> String {
    switch kind {
    case "CLOCK": "Clock widget"
    case "DATE": "Date widget"
    case "MONTH": "Month widget"
    case "COUNTDOWN": "Countdown widget"
    case "PROGRESS": "Progress widget"
    case "QUOTE": "Quote widget"
    case "WEATHER": "Weather widget"
    default: kind.lowercased().capitalized + " widget"
    }
}

func suggestedDesigns(in root: URL? = WidgetStorage.folder) -> [Design] {
    WidgetStorage.readyWidgets(in: root).map(Design.init)
}

func resolveDesigns(for identifiers: [String], in root: URL? = WidgetStorage.folder) -> [Design] {
    identifiers.map { identifier in
        guard let parsed = parseDesignIdentifier(identifier) else {
            return Design(id: identifier, title: "Design", kind: "")
        }
        if let ready = WidgetStorage.readyWidget(id: parsed.widgetId, title: parsed.title, in: root) {
            return Design(ready: ready)
        }
        return Design(id: identifier, title: parsed.title, kind: "")
    }
}
