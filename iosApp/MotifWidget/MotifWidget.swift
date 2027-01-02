import SwiftUI
import UIKit
import WidgetKit

private let renderScale: CGFloat = 3
private let defaultWhiteArgb = -1
private let defaultBlackArgb = -16_777_216

func isPrivacySensitiveKind(_ kind: String?) -> Bool {
    kind == "COUNTDOWN" || kind == "QUOTE" || kind == "DESIGN_OF_THE_DAY"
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
        .privacySensitive(isPrivacySensitiveKind(entry.sheet?.kind))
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
        guard size.width > 0 && size.height > 0,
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
        AppIntentConfiguration(kind: widgetKindIdentifier, intent: PickDesign.self, provider: WidgetTimelineProvider()) { entry in
            WidgetContentView(entry: entry)
        }
        .configurationDisplayName("Motif")
        .description("Shows a widget that you made in Motif.")
        .supportedFamilies([.systemSmall, .systemMedium, .systemLarge])
        .contentMarginsDisabled()
        .promptsForUserConfiguration()
    }
}
