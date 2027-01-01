import SwiftUI

private let pageColor = Color(hex: 0xFFF4EC)
private let panelColor = Color(hex: 0xFFFFFF)
private let textColor = Color(hex: 0x2B1712)
private let quietText = Color(hex: 0x65514B)
private let lineColor = textColor.opacity(0.18)
private let trackColor = textColor.opacity(0.14)
private let primary = Color(hex: 0xC8452B)
private let onPrimary = Color(hex: 0xFFFFFF)
private let primaryText = Color(hex: 0xB74129)
private let accent = Color(hex: 0xF2A541)
private let onAccent = Color(hex: 0x111111)
private let fillColor = Color(hex: 0xFFFFFF)
private let emptyStar = Color(hex: 0xE1D5CD)
private let corners = RoundedRectangle(cornerRadius: 32, style: .circular)
private let cardCorners = RoundedRectangle(cornerRadius: 20, style: .circular)
private let stickerCorners = RoundedRectangle(cornerRadius: 22, style: .circular)
private let tagCorners = RoundedRectangle(cornerRadius: 16, style: .circular)
private let barCorners = UnevenRoundedRectangle(
    topLeadingRadius: 12, bottomLeadingRadius: 0, bottomTrailingRadius: 0, topTrailingRadius: 12, style: .circular
)
private let buttonCorners = RoundedRectangle(cornerRadius: 29, style: .circular)
private let chipCorners = RoundedRectangle(cornerRadius: 20, style: .circular)
private let myMessageCorners = UnevenRoundedRectangle(
    topLeadingRadius: 20, bottomLeadingRadius: 20, bottomTrailingRadius: 4, topTrailingRadius: 20, style: .circular
)
private let messageCorners = UnevenRoundedRectangle(
    topLeadingRadius: 20, bottomLeadingRadius: 4, bottomTrailingRadius: 20, topTrailingRadius: 20, style: .circular
)
private let pressMotion = Animation.spring(response: 0.28, dampingFraction: 0.45)
private let quietTextOnPanel = Color(hex: 0x655450)
private let fillColorOnPanel = Color(hex: 0xFFF4EC, opacity: 0.55)
private let thumbEdgeOnPanel = Color(hex: 0xFFFFFF)

struct PlayfulView: View {
    var body: some View {
        GeometryReader { page in
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    VStack(alignment: .leading, spacing: 17) {
                        Caption(text: "Every Thursday")
                        Title(text: "Soup for a rainy day")
                    }
                    VStack(alignment: .leading, spacing: 17) {
                        WideScene(emoji: "🍜", height: 132)
                        Panel {
                            BigValue(value: "4", caption: "Plates", size: 68)
                            VStack(spacing: 10) {
                                Item(emoji: "🧅", title: "Onions", detail: "cut small", value: "2")
                                Item(emoji: "🥕", title: "Carrots", detail: "in rings", value: "4")
                                Item(emoji: "🧄", title: "Garlic")
                            }
                        }
                        HStack(spacing: 14) {
                            Picture(emoji: "🥄", size: 72)
                                .frame(width: 76)
                            Paragraph(text: "Stir it slowly.")
                        }
                        TwoSides(firstName: "Soup", first: "58", secondName: "Stew", second: "55", size: 40)
                        Panel {
                            VStack(spacing: 8) {
                                Message(text: "Is it ready?", isMine: false, maxWidth: 221)
                                Message(
                                    text: "Two more minutes, then you can bring the bowls and the big spoon.",
                                    isMine: true,
                                    maxWidth: 221
                                )
                            }
                        }
                        CenteredLines(
                            first: "Turn the heat down",
                            large: "and wait for the first bubble",
                            last: "then add the noodles"
                        )
                        VStack(spacing: 0) {
                            CheckItem(text: "Cut the onions", isDone: true)
                            CheckItem(text: "Boil the water", isDone: false)
                        }
                        VStack(spacing: 0) {
                            HeaderRow(cells: ["Day", "Soup", "Guests"])
                            CellRow(cells: ["Mon", "Ramen", "4"])
                            Line()
                            CellRow(cells: ["Tue", "Borscht", "12"])
                        }
                        Tags(words: ["Warm", "Quick", "For four"])
                        Bars(numbers: [4, 7, 5.5, 9, -2], height: 110)
                        Panel {
                            Curve(numbers: [3, 7, 9, 8, 5, 2, 1, 3, 6, 9], height: 96)
                        }
                        Ring(percent: 82, caption: "Of the soup is left", size: 220)
                        HStack(spacing: 12) {
                            Ring(percent: 20, size: 150)
                            Ring(percent: 64, caption: "Warm", size: 150)
                        }
                        Panel {
                            ProgressRow(percent: 64, start: "Step 3 of 5", end: "18 min left")
                        }
                        Stars(picked: "4.5")
                        Setting(name: "Keep it warm", isOn: true)
                        Setting(name: "Ring when the noodles are soft enough to eat with a spoon", isOn: false)
                        Panel {
                            ValueSlider(name: "Heat", percent: 64)
                            Counter(name: "Plates", number: 4)
                        }
                        Choice(words: ["Mild", "Warm", "Hot", "Very hot", "Dragon"])
                        Loader(text: "Heating the big pot")
                    }
                    .padding(.vertical, 17)
                    Spacer(minLength: 0)
                    VStack(alignment: .leading, spacing: 17) {
                        MainButton(text: "Start cooking") {}
                        NavigationRow(items: [("🍜", "Soup"), ("🥕", "Shopping"), ("👤", "Me")])
                    }
                }
                .padding(24)
                .frame(maxWidth: 360, minHeight: page.size.height)
                .frame(maxWidth: .infinity)
            }
        }
        .background(pageColor)
    }
}

private struct Panel<Content: View>: View {
    @ViewBuilder let content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: 12) { content }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(18)
            .background(panelColor, in: corners)
    }
}

private struct Caption: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 13, lineHeight: 18)
            .foregroundStyle(quietText)
            .lineLimit(2)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}

private struct Title: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 30, weight: .bold, lineHeight: 36)
            .tracking(-0.4)
            .foregroundStyle(textColor)
            .lineLimit(3)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}

private struct WideScene: View {
    let emoji: String
    let height: CGFloat

    var body: some View {
        Text(emoji)
            .font(.system(size: height * 0.5))
            .frame(height: height)
            .frame(maxWidth: .infinity)
            .background { circles }
            .background {
                LinearGradient(colors: [primary, accent], startPoint: .topLeading, endPoint: .bottomTrailing)
            }
            .clipShape(corners)
    }

    private var circles: some View {
        GeometryReader { scene in
            Circle()
                .fill(accent.opacity(0.55))
                .frame(width: height * 1.24, height: height * 1.24)
                .position(x: scene.size.width * 0.86, y: height * 0.95)
            Circle()
                .fill(pageColor.opacity(0.22))
                .frame(width: height, height: height)
                .position(x: scene.size.width * 0.12, y: height * 0.12)
        }
    }
}

private struct BigValue: View {
    let value: String
    var caption = ""
    let size: CGFloat
    var isCentered = false

    var body: some View {
        VStack(alignment: isCentered ? .center : .leading, spacing: 4) {
            Text(value)
                .style(size: size, weight: .bold, lineHeight: size * 1.18)
                .tracking(size * -0.022)
                .foregroundStyle(primary)
                .lineLimit(1)
                .minimumScaleFactor(0.5)
            if !caption.isEmpty {
                Text(caption)
                    .style(size: 13, lineHeight: 18)
                    .foregroundStyle(quietTextOnPanel)
                    .multilineTextAlignment(isCentered ? .center : .leading)
                    .lineLimit(2)
            }
        }
        .frame(maxWidth: .infinity, alignment: isCentered ? .center : .leading)
    }
}

private struct Item: View {
    var emoji = ""
    let title: String
    var detail = ""
    var value = ""

    var body: some View {
        HStack(spacing: 12) {
            if !emoji.isEmpty {
                Text(emoji)
                    .font(.system(size: 22))
                    .frame(width: 44, height: 44)
                    .background(accent, in: stickerCorners)
            }
            VStack(alignment: .leading, spacing: 0) {
                Text(title)
                    .style(size: 15, weight: .bold, lineHeight: 20)
                    .foregroundStyle(textColor)
                    .lineLimit(2)
                if !detail.isEmpty {
                    Text(detail)
                        .style(size: 13, lineHeight: 18)
                        .foregroundStyle(quietTextOnPanel)
                        .lineLimit(1)
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            if !value.isEmpty {
                Text(value)
                    .style(size: 13, weight: .bold, lineHeight: 18)
                    .foregroundStyle(textColor)
                    .multilineTextAlignment(.trailing)
                    .lineLimit(2)
            }
        }
    }
}

private struct Picture: View {
    let emoji: String
    let size: CGFloat

    var body: some View {
        Text(emoji)
            .font(.system(size: size * 0.5))
            .frame(width: size, height: size)
            .background(accent, in: Circle())
            .frame(maxWidth: .infinity)
    }
}

private struct Paragraph: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 16, lineHeight: 24)
            .foregroundStyle(textColor)
            .lineLimit(6)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}

private struct TwoSides: View {
    let firstName: String
    let first: String
    let secondName: String
    let second: String
    let size: CGFloat
    @ScaledMetric var height: CGFloat = 118

    var body: some View {
        HStack(spacing: 10) {
            Side(name: firstName, number: first, size: size, color: onPrimary, fill: primary)
            Side(name: secondName, number: second, size: size, color: onAccent, fill: accent)
        }
        .frame(height: height)
    }
}

private struct Side: View {
    let name: String
    let number: String
    let size: CGFloat
    let color: Color
    let fill: Color

    var body: some View {
        VStack(spacing: 0) {
            Text(name)
                .style(size: 13, weight: .bold, lineHeight: 18)
            Text(number)
                .style(size: size, weight: .bold, lineHeight: 56)
                .tracking(-0.4)
                .minimumScaleFactor(0.5)
        }
        .foregroundStyle(color)
        .lineLimit(1)
        .padding(.horizontal, 8)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(fill, in: cardCorners)
    }
}

private struct Message: View {
    let text: String
    let isMine: Bool
    let maxWidth: CGFloat

    var body: some View {
        Text(text)
            .style(size: 15, lineHeight: 21)
            .foregroundStyle(isMine ? onPrimary : textColor)
            .lineLimit(4)
            .padding(.horizontal, 14)
            .padding(.vertical, 10)
            .background {
                if isMine { myMessageCorners.fill(primary) } else { messageCorners.fill(fillColorOnPanel) }
            }
            .frame(maxWidth: maxWidth, alignment: isMine ? .trailing : .leading)
            .frame(maxWidth: .infinity, alignment: isMine ? .trailing : .leading)
    }
}

private struct CenteredLines: View {
    let first: String
    let large: String
    let last: String

    var body: some View {
        VStack(spacing: 10) {
            QuietLine(text: first)
            Text(large)
                .style(size: 26, weight: .bold, lineHeight: 34)
                .foregroundStyle(primaryText)
                .multilineTextAlignment(.center)
                .lineLimit(3)
            QuietLine(text: last)
        }
        .frame(maxWidth: .infinity)
    }
}

private struct QuietLine: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 17, lineHeight: 26)
            .foregroundStyle(quietText)
            .multilineTextAlignment(.center)
            .lineLimit(2)
    }
}

private struct CheckItem: View {
    let text: String
    @State var isDone: Bool

    var body: some View {
        Button { isDone.toggle() } label: {
            HStack(spacing: 14) {
                CheckBox(isDone: isDone, shape: Circle())
                Text(text)
                    .style(size: 16, lineHeight: 24)
                    .strikethrough(isDone)
                    .foregroundStyle(isDone ? quietText : textColor)
                    .multilineTextAlignment(.leading)
                    .lineLimit(2)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(.vertical, 8)
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityValue(isDone ? "On" : "Off")
        .accessibilityAddTraits(.isToggle)
    }
}

private struct CheckBox<Outline: InsettableShape>: View {
    let isDone: Bool
    let shape: Outline

    var body: some View {
        ZStack {
            if isDone {
                shape.fill(primary)
                CheckMark()
                    .stroke(onPrimary, style: StrokeStyle(lineWidth: 2.6, lineCap: .round, lineJoin: .round))
                    .frame(width: 14, height: 14)
            } else {
                shape.strokeBorder(textColor, lineWidth: 1.5)
            }
        }
        .frame(width: 24, height: 24)
    }
}

private struct CheckMark: Shape {
    nonisolated func path(in rect: CGRect) -> Path {
        var path = Path()
        path.move(to: CGPoint(x: rect.width * 0.08, y: rect.height * 0.55))
        path.addLine(to: CGPoint(x: rect.width * 0.38, y: rect.height * 0.85))
        path.addLine(to: CGPoint(x: rect.width * 0.95, y: rect.height * 0.2))
        return path
    }
}

private struct SmallerWhilePressed: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .contentShape(Rectangle())
            .scaleEffect(configuration.isPressed ? 0.93 : 1)
            .animation(pressMotion, value: configuration.isPressed)
    }
}

private struct HeaderRow: View {
    let cells: [String]

    var body: some View {
        HStack(alignment: .top, spacing: 8) {
            ForEach(cells.indices, id: \.self) { column in
                let isAtEnd = column > 0 && column == cells.count - 1
                Text(cells[column])
                    .style(size: 14, weight: .bold, lineHeight: 20)
                    .foregroundStyle(quietText)
                    .multilineTextAlignment(isAtEnd ? .trailing : .leading)
                    .lineLimit(2)
                    .frame(maxWidth: .infinity, alignment: isAtEnd ? .trailing : .leading)
            }
        }
        .padding(.vertical, 9)
        .padding(.bottom, 1.5)
        .overlay(alignment: .bottom) { textColor.opacity(0.5).frame(height: 1.5) }
    }
}

private struct CellRow: View {
    let cells: [String]

    var body: some View {
        HStack(alignment: .top, spacing: 8) {
            ForEach(cells.indices, id: \.self) { column in
                let isAtEnd = column > 0 && column == cells.count - 1
                Text(cells[column])
                    .style(size: 14, weight: column == 0 ? .bold : .regular, lineHeight: 20)
                    .foregroundStyle(textColor)
                    .multilineTextAlignment(isAtEnd ? .trailing : .leading)
                    .lineLimit(2)
                    .frame(maxWidth: .infinity, alignment: isAtEnd ? .trailing : .leading)
            }
        }
        .padding(.vertical, 9)
    }
}

private struct Line: View {
    var body: some View {
        lineColor.frame(height: 1)
    }
}

private struct Tags: View {
    let words: [String]

    var body: some View {
        WrappingRow(spacing: 8) {
            ForEach(words.indices, id: \.self) { index in
                Text(words[index])
                    .style(size: 13, weight: .bold, lineHeight: 18)
                    .foregroundStyle(onAccent)
                    .lineLimit(1)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 7)
                    .background(accent, in: tagCorners)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

private struct WrappingRow: Layout {
    let spacing: CGFloat

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        frames(of: subviews, in: proposal.width ?? .infinity).reduce(CGRect.zero) { $0.union($1) }.size
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        for (subview, frame) in zip(subviews, frames(of: subviews, in: bounds.width)) {
            let corner = CGPoint(x: bounds.minX + frame.minX, y: bounds.minY + frame.minY)
            subview.place(at: corner, proposal: ProposedViewSize(frame.size))
        }
    }

    private func frames(of subviews: Subviews, in width: CGFloat) -> [CGRect] {
        var corner = CGPoint.zero
        var rowHeight: CGFloat = 0
        return subviews.map { subview in
            let size = subview.sizeThatFits(ProposedViewSize(width: width, height: nil))
            if corner.x > 0, corner.x + size.width > width {
                corner = CGPoint(x: 0, y: corner.y + rowHeight + spacing)
                rowHeight = 0
            }
            let frame = CGRect(origin: corner, size: size)
            corner.x += size.width + spacing
            rowHeight = max(rowHeight, size.height)
            return frame
        }
    }
}

private struct Bars: View {
    let numbers: [CGFloat]
    let height: CGFloat

    var body: some View {
        let heights = heightsOf(numbers)
        let highest = heights.firstIndex(of: heights.max() ?? 1)
        HStack(alignment: .bottom, spacing: 8) {
            ForEach(heights.indices, id: \.self) { index in
                barCorners
                    .fill(index == highest ? primary : accent)
                    .frame(height: height * heights[index])
                    .frame(maxWidth: 64)
            }
        }
        .frame(maxWidth: .infinity)
    }
}

private func heightsOf(_ numbers: [CGFloat]) -> [CGFloat] {
    let ground = min(numbers.min() ?? 0, 0)
    let span = (numbers.max() ?? 0) - ground
    return numbers.map { number in span > 0 ? max((number - ground) / span, 0.05) : 0.05 }
}

private struct Curve: View {
    let numbers: [CGFloat]
    let height: CGFloat

    var body: some View {
        Canvas { context, size in
            let points = pointsOf(numbers, in: size)
            let line = smoothPath(through: points)
            var area = line
            area.addLine(to: CGPoint(x: points[points.count - 1].x, y: size.height))
            area.addLine(to: CGPoint(x: points[0].x, y: size.height))
            area.closeSubpath()
            let colors = Gradient(colors: [accent.opacity(0.75), accent.opacity(0.12)])
            let bottom = CGPoint(x: 0, y: size.height)
            context.fill(area, with: .linearGradient(colors, startPoint: .zero, endPoint: bottom))
            let style = StrokeStyle(lineWidth: 5, lineCap: .round, lineJoin: .round)
            context.stroke(line, with: .color(primary), style: style)
        }
        .frame(height: height)
    }
}

private func smoothPath(through points: [CGPoint]) -> Path {
    var path = Path()
    path.move(to: points[0])
    for (from, to) in zip(points, points.dropFirst()) {
        let middle = (from.x + to.x) / 2
        path.addCurve(to: to, control1: CGPoint(x: middle, y: from.y), control2: CGPoint(x: middle, y: to.y))
    }
    return path
}

private func pointsOf(_ numbers: [CGFloat], in size: CGSize) -> [CGPoint] {
    let lowest = numbers.min() ?? 0
    let span = (numbers.max() ?? 0) - lowest
    let room: CGFloat = 8
    let step = (size.width - 2 * room) / CGFloat(numbers.count - 1)
    return numbers.indices.map { index in
        let part = span > 0 ? (numbers[index] - lowest) / span * 0.92 : 0
        return CGPoint(x: room + step * CGFloat(index), y: room + (size.height - 2 * room) * (1 - part))
    }
}

private struct Ring: View {
    let percent: Int
    var caption = ""
    let size: CGFloat

    var body: some View {
        let label = "\(percent)%"
        let line = StrokeStyle(lineWidth: size / 11, lineCap: .round)
        VStack(spacing: 6) {
            ZStack(alignment: .bottom) {
                HalfRing(percent: 100).stroke(trackColor, style: line)
                HalfRing(percent: percent).stroke(primary, style: line)
                Text(label)
                    .style(size: size * 0.18, weight: .bold, lineHeight: size * 0.2)
                    .foregroundStyle(textColor)
                    .lineLimit(1)
                    .minimumScaleFactor(0.5)
            }
            .frame(width: size, height: size * 0.5545)
            if !caption.isEmpty {
                Text(caption)
                    .style(size: 13, lineHeight: 18)
                    .foregroundStyle(quietText)
                    .lineLimit(1)
            }
        }
        .frame(maxWidth: .infinity)
    }
}

private struct HalfRing: Shape {
    let percent: Int

    nonisolated func path(in rect: CGRect) -> Path {
        let line = rect.width / 11
        let height = (rect.height - line) * 2
        let oval = CGRect(x: line / 2, y: line / 2, width: rect.width - line, height: height)
        return Path(ellipseIn: oval).trimmedPath(from: 0.5, to: 0.5 + CGFloat(percent) / 200)
    }
}

private struct ProgressRow: View {
    let percent: Int
    var start = ""
    var end = ""

    var body: some View {
        VStack(spacing: 8) {
            if !start.isEmpty || !end.isEmpty {
                HStack(spacing: 8) {
                    Text(start)
                        .style(size: 13, weight: .bold, lineHeight: 18)
                        .foregroundStyle(textColor)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    Text(end)
                        .style(size: 13, lineHeight: 18)
                        .foregroundStyle(quietTextOnPanel)
                        .frame(maxWidth: .infinity, alignment: .trailing)
                }
                .lineLimit(1)
            }
            Canvas { context, size in
                let line = StrokeStyle(lineWidth: 5, lineCap: .round, lineJoin: .round)
                let start = CGPoint(x: 2.5, y: size.height / 2)
                let waveWidth = max((size.width - 5) * CGFloat(percent) / 100 - 2.5, 1)
                let wave = wavePath(from: start, width: waveWidth, waveLength: 26, waveHeight: 4.5)
                var rest = Path()
                rest.move(to: CGPoint(x: start.x + waveWidth + 12, y: start.y))
                rest.addLine(to: CGPoint(x: size.width - 2.5, y: start.y))
                if start.x + waveWidth + 12 < size.width - 2.5 {
                    context.stroke(rest, with: .color(trackColor), style: line)
                }
                context.stroke(wave, with: .color(primary), style: line)
            }
            .frame(height: 16)
        }
    }
}

private func wavePath(
    from start: CGPoint,
    width: CGFloat,
    waveLength: CGFloat,
    waveHeight: CGFloat,
    turn: CGFloat = 0
) -> Path {
    var path = Path()
    let steps = max(Int(width / 2), 1)
    for step in 0...steps {
        let x = width * CGFloat(step) / CGFloat(steps)
        let angle = 2 * .pi * (x / waveLength - turn)
        let point = CGPoint(x: start.x + x, y: start.y + waveHeight * sin(angle))
        if step == 0 { path.move(to: point) } else { path.addLine(to: point) }
    }
    return path
}

private struct Stars: View {
    @State var picked: String

    var body: some View {
        HStack(spacing: 8) {
            Text(picked)
                .style(size: 40, weight: .bold, lineHeight: 48)
                .tracking(-0.4)
                .foregroundStyle(textColor)
                .lineLimit(1)
                .padding(.trailing, 6)
            ForEach(1...5, id: \.self) { star in
                let isFull = Double(star) - 0.5 <= Double(picked) ?? 0
                Button { picked = String(star) } label: {
                    Star()
                        .fill(isFull ? primary : emptyStar)
                        .stroke(isFull ? primary : emptyStar, style: StrokeStyle(lineWidth: 4, lineJoin: .round))
                        .frame(width: 26, height: 26)
                }
                .buttonStyle(SmallerWhilePressed())
                .accessibilityLabel(String(star))
                .accessibilityAddTraits(picked == String(star) ? .isSelected : [])
            }
        }
        .frame(maxWidth: .infinity, minHeight: 52, alignment: .leading)
    }
}

private struct Star: Shape {
    nonisolated func path(in rect: CGRect) -> Path {
        var path = Path()
        for index in 0..<10 {
            let angle = CGFloat(index) * .pi / 5
            let radius = index.isMultiple(of: 2) ? rect.width / 2 : rect.width * 0.24
            let point = CGPoint(x: rect.midX + radius * sin(angle), y: rect.height * 0.525 - radius * cos(angle))
            if index == 0 { path.move(to: point) } else { path.addLine(to: point) }
        }
        path.closeSubpath()
        return path
    }
}

private struct Setting: View {
    let name: String
    @State var isOn: Bool

    var body: some View {
        Button { isOn.toggle() } label: {
            HStack(spacing: 12) {
                Text(name)
                    .style(size: 16, weight: .medium, lineHeight: 24)
                    .foregroundStyle(textColor)
                    .multilineTextAlignment(.leading)
                    .lineLimit(2)
                    .frame(maxWidth: .infinity, alignment: .leading)
                SwitchTrack(isOn: isOn)
            }
            .frame(minHeight: 40)
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityValue(isOn ? "On" : "Off")
        .accessibilityAddTraits(.isToggle)
    }
}

private struct SwitchTrack: View {
    let isOn: Bool

    var body: some View {
        Circle()
            .fill(isOn ? onPrimary : textColor)
            .frame(width: 24, height: 24)
            .padding(4)
            .frame(width: 56, height: 32, alignment: isOn ? .trailing : .leading)
            .background(isOn ? primary : trackColor, in: Capsule(style: .circular))
            .overlay { if !isOn { Capsule(style: .circular).strokeBorder(textColor, lineWidth: 1.5) } }
            .animation(.default, value: isOn)
    }
}

private struct ValueSlider: View {
    let name: String
    let percent: Int
    var gap: CGFloat = 8

    var body: some View {
        let label = "\(percent)%"
        VStack(spacing: gap) {
            HStack(spacing: 8) {
                Text(name)
                    .style(size: 13, weight: .bold, lineHeight: 18)
                    .frame(maxWidth: .infinity, alignment: .leading)
                Text(label)
                    .style(size: 13, weight: .bold, lineHeight: 18)
            }
            .foregroundStyle(textColor)
            .lineLimit(1)
            GeometryReader { track in
                let part = CGFloat(percent) / 100
                ZStack(alignment: .leading) {
                    trackColor
                        .overlay(alignment: .leading) { primary.frame(width: track.size.width * part) }
                        .clipShape(Capsule(style: .circular))
                        .frame(height: 10)
                    Circle()
                        .fill(primary)
                        .padding(3)
                        .background(thumbEdgeOnPanel, in: Circle())
                        .frame(width: 28, height: 28)
                        .offset(x: (track.size.width - 28) * part)
                }
                .frame(height: 30)
            }
            .frame(height: 30)
        }
    }
}

private struct Counter: View {
    let name: String
    var least = 0
    @State var number: Int

    var body: some View {
        HStack(spacing: 10) {
            Text(name)
                .style(size: 16, weight: .medium, lineHeight: 24)
                .frame(maxWidth: .infinity, alignment: .leading)
            HStack(spacing: 0) {
                StepButton(sign: "minus", name: "Minus") { number = max(number - 1, least) }
                Text(String(number))
                    .style(size: 20, weight: .bold, lineHeight: 26)
                    .minimumScaleFactor(0.5)
                    .frame(width: 48)
                StepButton(sign: "plus", name: "Plus") { number += 1 }
            }
        }
        .foregroundStyle(textColor)
        .lineLimit(1)
        .frame(minHeight: 48)
    }
}

private struct StepButton: View {
    let sign: String
    let name: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Image(systemName: sign)
                .font(.system(size: 22, weight: .semibold))
                .foregroundStyle(onPrimary)
                .frame(width: 44, height: 44)
                .background(primary, in: Circle())
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityLabel(name)
    }
}

private struct Choice: View {
    let words: [String]
    @State var pickedIndex = 0

    var body: some View {
        WrappingRow(spacing: 8) {
            ForEach(words.indices, id: \.self) { index in
                let isPicked = index == pickedIndex
                Button { pickedIndex = index } label: {
                    Text(words[index])
                        .style(size: 13, weight: .bold, lineHeight: 18)
                        .foregroundStyle(isPicked ? onPrimary : textColor)
                        .lineLimit(1)
                        .padding(.horizontal, 16)
                        .frame(minHeight: 40)
                        .background(isPicked ? primary : fillColor, in: chipCorners)
                        .overlay { if !isPicked { chipCorners.strokeBorder(textColor, lineWidth: 1.5) } }
                }
                .buttonStyle(SmallerWhilePressed())
                .accessibilityAddTraits(isPicked ? .isSelected : [])
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

private struct Loader: View {
    let text: String

    var body: some View {
        VStack(spacing: 14) {
            TimelineView(.animation) { timeline in
                let seconds = timeline.date.timeIntervalSinceReferenceDate
                let turn = seconds.truncatingRemainder(dividingBy: 1.4) / 1.4
                HStack(spacing: 10) {
                    ForEach(0..<3, id: \.self) { index in
                        let angle = 2 * .pi * (turn - 0.15 * Double(index))
                        let jump = max(sin(angle), 0)
                        Circle()
                            .fill(primary)
                            .frame(width: 18, height: 18)
                            .offset(y: -10 * jump)
                    }
                }
                .frame(height: 34)
            }
            Text(text)
                .style(size: 15, weight: .bold, lineHeight: 20)
                .foregroundStyle(textColor)
                .multilineTextAlignment(.center)
                .lineLimit(2)
        }
        .frame(maxWidth: .infinity)
    }
}

private struct MainButton: View {
    let text: String
    var height: CGFloat = 52
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(text)
                .style(size: 16, weight: .bold, lineHeight: 22)
                .foregroundStyle(onPrimary)
                .lineLimit(1)
                .padding(.horizontal, 14)
                .frame(maxWidth: .infinity, minHeight: height)
                .background(primary, in: buttonCorners)
        }
        .buttonStyle(SmallerWhilePressed())
    }
}

private struct NavigationRow: View {
    let items: [(icon: String, name: String)]
    var height: CGFloat = 68
    @State var pickedIndex = 0

    var body: some View {
        HStack(spacing: 0) {
            ForEach(items.indices, id: \.self) { index in
                let item = items[index]
                let isPicked = index == pickedIndex
                Button { pickedIndex = index } label: {
                    HStack(spacing: 6) {
                        Text(item.icon)
                            .style(size: 21, lineHeight: 25)
                        if isPicked {
                            Text(item.name)
                                .style(size: 13, weight: .bold, lineHeight: 18)
                        }
                    }
                    .foregroundStyle(isPicked ? onPrimary : textColor)
                    .lineLimit(1)
                    .padding(.horizontal, isPicked ? 16 : 0)
                    .frame(maxWidth: isPicked ? nil : .infinity, minHeight: 50)
                    .background(isPicked ? primary : Color.clear, in: Capsule(style: .circular))
                }
                .buttonStyle(SmallerWhilePressed())
                .layoutPriority(isPicked ? 1 : 0)
                .accessibilityLabel(item.name.isEmpty ? item.icon : item.name)
                .accessibilityAddTraits(isPicked ? .isSelected : [])
            }
        }
        .padding(.horizontal, 8)
        .frame(minHeight: height)
        .background(fillColor, in: Capsule(style: .circular))
    }
}

private struct TextStyle: ViewModifier {
    @ScaledMetric var size: CGFloat
    @ScaledMetric var lineHeight: CGFloat
    let weight: Font.Weight

    init(size: CGFloat, lineHeight: CGFloat, weight: Font.Weight) {
        let growsLike: Font.TextStyle = size < 24 ? .body : .largeTitle
        _size = ScaledMetric(wrappedValue: size, relativeTo: growsLike)
        _lineHeight = ScaledMetric(wrappedValue: lineHeight, relativeTo: growsLike)
        self.weight = weight
    }

    func body(content: Content) -> some View {
        let extra = lineHeight - size * 1.193
        content
            .font(.system(size: size, weight: weight))
            .lineSpacing(extra)
            .fixedSize(horizontal: false, vertical: true)
            .padding(.vertical, extra / 2)
    }
}

private extension View {
    func style(size: CGFloat, weight: Font.Weight = .regular, lineHeight: CGFloat) -> some View {
        modifier(TextStyle(size: size, lineHeight: lineHeight, weight: weight))
    }
}

private extension Color {
    init(hex: UInt32, opacity: Double = 1) {
        self.init(
            .sRGB,
            red: Double(hex >> 16 & 0xFF) / 255,
            green: Double(hex >> 8 & 0xFF) / 255,
            blue: Double(hex & 0xFF) / 255,
            opacity: opacity
        )
    }
}

#Preview {
    PlayfulView()
}
