import SwiftUI

private let pageColor = Color(hex: 0x1B1333)
private let panelColor = Color(hex: 0x2C214D, opacity: 0.2)
private let textColor = Color(hex: 0xF3EDFF)
private let lineColor = textColor.opacity(0.18)
private let trackColor = textColor.opacity(0.14)
private let primary = Color(hex: 0xC7A0FF)
private let onPrimary = Color(hex: 0x111111)
private let accent = Color(hex: 0xC2683A)
private let accentCircle = Color(hex: 0x94533F)
private let primaryCircle = Color(hex: 0x6F5897)
private let corners = RoundedRectangle(cornerRadius: 28, style: .circular)
private let markerCorners = RoundedRectangle(cornerRadius: 20, style: .circular)
private let tagCorners = RoundedRectangle(cornerRadius: 16, style: .circular)
private let headerCorners = RoundedRectangle(cornerRadius: 12, style: .circular)
private let boxCorners = RoundedRectangle(cornerRadius: 8, style: .circular)
private let progressCorners = RoundedRectangle(cornerRadius: 7, style: .circular)
private let fieldCorners = RoundedRectangle(cornerRadius: 26, style: .circular)
private let keyCorners = RoundedRectangle(cornerRadius: 24, style: .circular)
private let choiceCorners = RoundedRectangle(cornerRadius: 23, style: .circular)
private let pickedCorners = RoundedRectangle(cornerRadius: 19, style: .circular)
private let navigationCorners = RoundedRectangle(cornerRadius: 20, style: .circular)
private let pressMotion = Animation.spring(response: 0.28, dampingFraction: 0.45)
private let quietTextOnPanel = Color(hex: 0xDBD5E9)
private let primaryTextOnPanel = Color(hex: 0xDDC7FF)
private let fillColorOnPanel = Color(hex: 0x1B1333, opacity: 0.55)
private let quietOnFillOnPanel = Color(hex: 0xABA5BE)

struct GlassView: View {
    var body: some View {
        GeometryReader { page in
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    Panel(accentSize: 210, primarySize: 164) {
                        Caption(text: "Night train 482")
                        Title(text: "Sleep your way to Bergen")
                        HStack(spacing: 14) {
                            Picture(emoji: "🚂", size: 72)
                                .frame(width: 76)
                            BigValue(value: "7 h", caption: "Until Bergen", size: 40)
                        }
                        Paragraph(text: "The dining car closes at eleven. Breakfast comes to your door.")
                        TwoSides(firstName: "Oslo", first: "22:05", secondName: "Bergen", second: "06:51", size: 40)
                        CenteredLines(
                            first: "The lights go out",
                            large: "somewhere after Voss",
                            last: "and the lake is black"
                        )
                        VStack(spacing: 0) {
                            Item(emoji: "🛏️", title: "Lower berth", detail: "Coach 14", value: "32")
                            Line()
                            Item(emoji: "🧳", title: "Two bags", detail: "Under the berth")
                        }
                        VStack(spacing: 0) {
                            CheckItem(text: "Ticket", isDone: true)
                            CheckItem(text: "Passport", isDone: false)
                        }
                        VStack(spacing: 0) {
                            HeaderRow(cells: ["Coach", "Berth", "Platform"])
                            CellRow(cells: ["14", "32, lower", "19"])
                            Line()
                            CellRow(cells: ["15", "7, upper", "19"])
                        }
                        Tags(words: ["Quiet", "Window"])
                        VStack(spacing: 8) {
                            Message(text: "Are you on board?", isMine: false, maxWidth: 218)
                            Message(text: "Just found my berth.", isMine: true, maxWidth: 218)
                        }
                        Bars(numbers: [6.1, 7.4, 5.2, 8, 7.9, 6.6, 7.2], height: 110)
                        Curve(numbers: [2, 5, 4, 8, 7, 11, 9], height: 96)
                        Ring(percent: 72, caption: "Of the way to Bergen", size: 140)
                        HStack(spacing: 12) {
                            SmallRing(percent: 72, caption: "Battery", size: 84)
                            SmallRing(percent: 30, size: 108)
                        }
                        ProgressRow(percent: 20, start: "Boarding", end: "Leaves in 25 min")
                        Player(percent: 46, now: "1:32", length: "3:20")
                        Choice(words: ["Seat", "Berth", "Cabin"])
                        MonthDays(month: "October", firstColumn: 5, days: 31, picked: 14, rowHeight: 32)
                        VStack(spacing: 8) {
                            KeyRow(keys: ["1", "2", "3"], height: 50)
                            KeyRow(keys: ["Call", "0", "Delete"], height: 50)
                        }
                        Field(hint: "Write to the conductor")
                        SecondButton(text: "Change my berth") {}
                        Loader(text: "Looking for your train")
                        NavigationRow(items: [("🚂", "Trip"), ("T", "Tickets"), ("👤", "Me")])
                    }
                    Spacer(minLength: 0)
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
    var accentSize: CGFloat = 0
    var primarySize: CGFloat = 0
    @ViewBuilder let content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: 13) { content }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(20)
            .background(panelColor, in: corners)
            .background {
                circles
                    .padding(40)
                    .background(pageColor)
                    .blur(radius: 14)
                    .padding(-40)
                    .mask { corners }
                    .background(pageColor, in: corners)
            }
            .overlay { corners.strokeBorder(textColor, lineWidth: 1) }
            .background { circles }
    }

    private var circles: some View {
        Color.clear
            .overlay(alignment: .topTrailing) {
                Circle().fill(accentCircle).frame(width: accentSize, height: accentSize)
            }
            .overlay(alignment: .bottomLeading) {
                Circle().fill(primaryCircle).frame(width: primarySize, height: primarySize)
            }
            .padding(.horizontal, -24)
            .padding(.vertical, -12)
    }
}

private struct Caption: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 11.5, weight: .bold, lineHeight: 18)
            .tracking(1.1)
            .textCase(.uppercase)
            .foregroundStyle(quietTextOnPanel)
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
            .foregroundStyle(primaryTextOnPanel)
            .lineLimit(3)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}

private struct Picture: View {
    let emoji: String
    let size: CGFloat

    var body: some View {
        Text(emoji)
            .font(.system(size: size * 0.46))
            .frame(width: size, height: size)
            .background(accent, in: Flower())
            .frame(maxWidth: .infinity)
    }
}

private struct Flower: Shape {
    nonisolated func path(in rect: CGRect) -> Path {
        var path = Path()
        for degrees in stride(from: 0.0, to: 360, by: 2) {
            let angle = degrees * .pi / 180
            let radius = min(rect.width, rect.height) / 2 * (0.9 + 0.1 * cos(9 * angle))
            let point = CGPoint(x: rect.midX + radius * sin(angle), y: rect.midY - radius * cos(angle))
            if degrees == 0 { path.move(to: point) } else { path.addLine(to: point) }
        }
        path.closeSubpath()
        return path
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
                .foregroundStyle(textColor)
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

private struct Paragraph: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 16, lineHeight: 24)
            .foregroundStyle(textColor)
            .lineLimit(6)
            .padding(.vertical, 4)
            .padding(.leading, 18)
            .background(alignment: .leading) { Capsule(style: .circular).fill(accent).frame(width: 4) }
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}

private struct TwoSides: View {
    let firstName: String
    let first: String
    let secondName: String
    let second: String
    let size: CGFloat
    @ScaledMetric var height: CGFloat = 90

    var body: some View {
        HStack(spacing: 0) {
            Side(name: firstName, number: first, size: size)
            lineColor.frame(width: 1.5)
            Side(name: secondName, number: second, size: size)
        }
        .frame(height: height)
    }
}

private struct Side: View {
    let name: String
    let number: String
    let size: CGFloat

    var body: some View {
        VStack(spacing: 0) {
            Text(name)
                .style(size: 13, weight: .bold, lineHeight: 18)
                .foregroundStyle(quietTextOnPanel)
            Text(number)
                .style(size: size, weight: .bold, lineHeight: 56)
                .tracking(-0.4)
                .foregroundStyle(textColor)
                .minimumScaleFactor(0.5)
        }
        .lineLimit(1)
        .padding(.horizontal, 8)
        .frame(maxWidth: .infinity)
    }
}

private struct CenteredLines: View {
    let first: String
    let large: String
    let last: String

    var body: some View {
        VStack(spacing: 10) {
            QuietLine(text: first)
            ViewThatFits(in: .horizontal) {
                MarkedLine(text: large)
                MarkedLine(text: large, maxWidth: .infinity)
            }
            QuietLine(text: last)
        }
        .frame(maxWidth: .infinity)
    }
}

private struct MarkedLine: View {
    let text: String
    var maxWidth: CGFloat?

    var body: some View {
        Text(text)
            .style(size: 26, weight: .bold, lineHeight: 34)
            .foregroundStyle(onPrimary)
            .multilineTextAlignment(.center)
            .lineLimit(3)
            .frame(maxWidth: maxWidth)
            .padding(.horizontal, 16)
            .padding(.vertical, 8)
            .background(primary, in: markerCorners)
    }
}

private struct QuietLine: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 17, lineHeight: 26)
            .foregroundStyle(quietTextOnPanel)
            .multilineTextAlignment(.center)
            .lineLimit(2)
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
                    .frame(width: 32, height: 28)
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
        .padding(.vertical, 10)
    }
}

private struct Line: View {
    var body: some View {
        lineColor.frame(height: 1)
    }
}

private struct CheckItem: View {
    let text: String
    @State var isDone: Bool

    var body: some View {
        Button { isDone.toggle() } label: {
            HStack(spacing: 14) {
                CheckBox(isDone: isDone, shape: boxCorners)
                Text(text)
                    .style(size: 16, lineHeight: 24)
                    .foregroundStyle(textColor)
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
                shape.strokeBorder(textColor, lineWidth: 1)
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
                    .foregroundStyle(onPrimary)
                    .multilineTextAlignment(isAtEnd ? .trailing : .leading)
                    .lineLimit(2)
                    .padding(.horizontal, 8)
                    .frame(maxWidth: .infinity, alignment: isAtEnd ? .trailing : .leading)
            }
        }
        .padding(.vertical, 9)
        .background(primary, in: headerCorners)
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
                    .padding(.horizontal, 8)
                    .frame(maxWidth: .infinity, alignment: isAtEnd ? .trailing : .leading)
            }
        }
        .padding(.vertical, 9)
    }
}

private struct Tags: View {
    let words: [String]

    var body: some View {
        WrappingRow(spacing: 8) {
            ForEach(words.indices, id: \.self) { index in
                Text(words[index])
                    .style(size: 13, weight: .bold, lineHeight: 18)
                    .foregroundStyle(textColor)
                    .lineLimit(1)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 7)
                    .overlay { tagCorners.strokeBorder(textColor, lineWidth: 1) }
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

private struct Message: View {
    let text: String
    let isMine: Bool
    let maxWidth: CGFloat

    var body: some View {
        Text(text)
            .style(size: 15, lineHeight: 21)
            .foregroundStyle(textColor)
            .multilineTextAlignment(isMine ? .trailing : .leading)
            .lineLimit(4)
            .padding(.horizontal, 12)
            .padding(.vertical, 10)
            .padding(isMine ? .trailing : .leading, 4)
            .background(alignment: isMine ? .trailing : .leading) {
                Capsule(style: .circular).fill(isMine ? primary : accent).frame(width: 4)
            }
            .frame(maxWidth: maxWidth, alignment: isMine ? .trailing : .leading)
            .frame(maxWidth: .infinity, alignment: isMine ? .trailing : .leading)
    }
}

private struct Bars: View {
    let numbers: [CGFloat]
    let height: CGFloat

    var body: some View {
        let heights = heightsOf(numbers)
        HStack(spacing: 4) {
            ForEach(heights.indices, id: \.self) { index in
                Capsule(style: .circular)
                    .fill(primary)
                    .frame(height: height * heights[index])
                    .frame(width: 12, height: height, alignment: .bottom)
                    .background(trackColor, in: Capsule(style: .circular))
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
            let line = smoothPath(through: pointsOf(numbers, in: size))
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
        ZStack {
            RingLine(percent: percent, lineWidth: 10, lineCap: .round)
            VStack(spacing: 0) {
                Text(label)
                    .style(size: size * 0.22, weight: .bold, lineHeight: size * 0.26)
                    .foregroundStyle(textColor)
                    .lineLimit(1)
                    .minimumScaleFactor(0.5)
                if !caption.isEmpty {
                    Text(caption)
                        .style(size: 13, lineHeight: 16)
                        .foregroundStyle(quietTextOnPanel)
                        .multilineTextAlignment(.center)
                        .lineLimit(2)
                }
            }
            .frame(maxWidth: size * 0.62)
            .dynamicTypeSize(...DynamicTypeSize.large)
        }
        .frame(width: size, height: size)
        .frame(maxWidth: .infinity)
    }
}

private struct RingLine: View {
    let percent: Int
    let lineWidth: CGFloat
    let lineCap: CGLineCap

    var body: some View {
        let ring = Circle().inset(by: lineWidth / 2)
        ring
            .stroke(trackColor, lineWidth: lineWidth)
            .overlay {
                ring
                    .trim(to: CGFloat(percent) / 100)
                    .stroke(primary, style: StrokeStyle(lineWidth: lineWidth, lineCap: lineCap))
                    .rotationEffect(.degrees(-90))
            }
    }
}

private struct SmallRing: View {
    let percent: Int
    var caption = ""
    let size: CGFloat

    var body: some View {
        let label = "\(percent)%"
        VStack(spacing: 6) {
            ZStack {
                RingLine(percent: percent, lineWidth: 8, lineCap: .round)
                Text(label)
                    .style(size: size * 0.22, weight: .bold, lineHeight: size * 0.26)
                    .foregroundStyle(textColor)
                    .lineLimit(1)
                    .minimumScaleFactor(0.5)
                    .frame(maxWidth: size * 0.62)
            }
            .frame(width: size, height: size)
            if !caption.isEmpty {
                Text(caption)
                    .style(size: 13, lineHeight: 18)
                    .foregroundStyle(quietTextOnPanel)
                    .lineLimit(1)
            }
        }
        .frame(maxWidth: .infinity)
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
            GeometryReader { track in
                progressCorners
                    .fill(primary)
                    .frame(width: track.size.width * max(CGFloat(percent) / 100, 0.02))
            }
            .frame(height: 14)
            .background(trackColor, in: progressCorners)
        }
    }
}

private struct Player: View {
    let percent: Int
    let now: String
    let length: String

    var body: some View {
        HStack(spacing: 14) {
            PlayButton()
            VStack(spacing: 0) {
                SoundWave(percent: percent)
                HStack {
                    Text(now).style(size: 13, lineHeight: 18)
                    Spacer()
                    Text(length).style(size: 13, lineHeight: 18)
                }
                .foregroundStyle(quietTextOnPanel)
                .lineLimit(1)
            }
        }
        .frame(minHeight: 64)
    }
}

private struct SoundWave: View {
    let percent: Int
    private let heights = [6, 11, 18, 9, 14, 20, 12, 7, 16, 10, 19, 13, 8, 15, 6, 17, 11, 14, 8, 12, 18, 7, 10, 6]

    var body: some View {
        HStack(spacing: 3) {
            ForEach(heights.indices, id: \.self) { index in
                Capsule(style: .circular)
                    .fill(index * 100 < percent * heights.count ? primary : textColor.opacity(0.25))
                    .frame(height: 34 * CGFloat(heights[index]) / 20)
            }
        }
        .frame(height: 34)
    }
}

private struct PlayButton: View {
    @State private var isPlaying = false

    var body: some View {
        Button { isPlaying.toggle() } label: {
            Canvas { context, size in
                var mark = Path()
                if isPlaying {
                    mark.addRect(CGRect(x: size.width * 0.12, y: 0, width: size.width * 0.26, height: size.height))
                    mark.addRect(CGRect(x: size.width * 0.62, y: 0, width: size.width * 0.26, height: size.height))
                } else {
                    mark.move(to: CGPoint(x: size.width * 0.18, y: 0))
                    mark.addLine(to: CGPoint(x: size.width, y: size.height / 2))
                    mark.addLine(to: CGPoint(x: size.width * 0.18, y: size.height))
                    mark.closeSubpath()
                }
                context.fill(mark, with: .color(onPrimary))
            }
            .frame(width: 22, height: 22)
            .frame(width: 60, height: 60)
            .background(primary, in: Circle())
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityLabel(isPlaying ? "Pause" : "Play")
    }
}

private struct Choice: View {
    let words: [String]
    var height: CGFloat = 46
    @State var pickedIndex = 0

    var body: some View {
        HStack(spacing: 0) {
            ForEach(words.indices, id: \.self) { index in
                let isPicked = index == pickedIndex
                Button { pickedIndex = index } label: {
                    Text(words[index])
                        .style(size: 13, weight: .bold, lineHeight: 18)
                        .foregroundStyle(isPicked ? onPrimary : textColor)
                        .lineLimit(1)
                        .padding(.horizontal, 4)
                        .frame(maxWidth: .infinity, minHeight: height - 8)
                        .background(isPicked ? primary : Color.clear, in: pickedCorners)
                }
                .buttonStyle(SmallerWhilePressed())
                .accessibilityAddTraits(isPicked ? .isSelected : [])
            }
        }
        .padding(4)
        .background(fillColorOnPanel, in: choiceCorners)
        .overlay { choiceCorners.strokeBorder(textColor, lineWidth: 1) }
    }
}

private struct MonthDays: View {
    let month: String
    let firstColumn: Int
    let days: Int
    @State var picked: Int
    let rowHeight: CGFloat
    private let weekdays = ["M", "T", "W", "T", "F", "S", "S"]

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(month)
                .style(size: 20, weight: .bold, lineHeight: 26)
                .foregroundStyle(textColor)
                .lineLimit(1)
                .padding(.vertical, 2)
            HStack(spacing: 0) {
                ForEach(weekdays.indices, id: \.self) { column in
                    Text(weekdays[column])
                        .style(size: 13, lineHeight: 18)
                        .foregroundStyle(quietTextOnPanel)
                        .lineLimit(1)
                        .frame(maxWidth: .infinity)
                }
            }
            .frame(minHeight: 24, alignment: .top)
            ForEach(Array(stride(from: 1 - firstColumn, through: days, by: 7)), id: \.self) { monday in
                HStack(spacing: 3) {
                    ForEach(monday..<monday + 7, id: \.self) { day in
                        if day >= 1 && day <= days {
                            Day(number: day, isPicked: day == picked, height: rowHeight) { picked = day }
                        } else {
                            Color.clear.frame(height: rowHeight)
                        }
                    }
                }
            }
        }
    }
}

private struct Day: View {
    let number: Int
    let isPicked: Bool
    let height: CGFloat
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(String(number))
                .style(size: 14, weight: isPicked ? .bold : .regular, lineHeight: 20)
                .foregroundStyle(isPicked ? onPrimary : textColor)
                .lineLimit(1)
                .minimumScaleFactor(0.5)
                .frame(maxWidth: .infinity, minHeight: height)
                .background { if isPicked { Circle().fill(primary) } }
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityAddTraits(isPicked ? .isSelected : [])
    }
}

private struct KeyRow: View {
    let keys: [String]
    let height: CGFloat

    var body: some View {
        HStack(spacing: 8) {
            ForEach(keys.indices, id: \.self) { index in
                if keys[index].isEmpty {
                    Color.clear.frame(height: height)
                } else {
                    Key(text: keys[index], height: height)
                }
            }
        }
    }
}

private struct Key: View {
    let text: String
    let height: CGFloat

    var body: some View {
        let isLong = text.utf16.count > 3
        Button {} label: {
            Text(text)
                .style(size: isLong ? 14 : 22, weight: .bold, lineHeight: isLong ? 17 : 28)
                .foregroundStyle(textColor)
                .multilineTextAlignment(.center)
                .lineLimit(2)
                .padding(.horizontal, 6)
                .frame(maxWidth: .infinity, minHeight: height)
                .background(fillColorOnPanel, in: keyCorners)
                .overlay { keyCorners.strokeBorder(textColor, lineWidth: 1) }
        }
        .buttonStyle(SmallerWhilePressed())
    }
}

private struct Field: View {
    let hint: String
    var height: CGFloat = 52

    var body: some View {
        Text(hint)
            .style(size: 16, lineHeight: 24)
            .foregroundStyle(quietOnFillOnPanel)
            .lineLimit(1)
            .padding(.horizontal, 18)
            .frame(maxWidth: .infinity, minHeight: height, alignment: .leading)
            .background(fillColorOnPanel, in: fieldCorners)
            .overlay { fieldCorners.strokeBorder(textColor, lineWidth: 1) }
    }
}

private struct SecondButton: View {
    let text: String
    var height: CGFloat = 48
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(text)
                .style(size: 15, weight: .bold, lineHeight: 22)
                .foregroundStyle(textColor)
                .lineLimit(1)
                .padding(.horizontal, 14)
                .frame(maxWidth: .infinity, minHeight: height)
                .background(fillColorOnPanel, in: corners)
                .overlay { corners.strokeBorder(textColor, lineWidth: 1) }
        }
        .buttonStyle(SmallerWhilePressed())
    }
}

private struct Loader: View {
    let text: String

    var body: some View {
        VStack(spacing: 14) {
            TimelineView(.animation) { timeline in
                let seconds = timeline.date.timeIntervalSinceReferenceDate
                let turn = seconds.truncatingRemainder(dividingBy: 1.4) / 1.4
                let ring = Circle().inset(by: 4.5)
                ring
                    .stroke(trackColor, lineWidth: 9)
                    .overlay {
                        ring
                            .trim(to: 100 / 360)
                            .stroke(primary, style: StrokeStyle(lineWidth: 9, lineCap: .round))
                            .rotationEffect(.degrees(360 * turn - 90))
                    }
                    .frame(width: 68, height: 68)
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
                    VStack(spacing: 0) {
                        Text(item.icon)
                            .style(size: 19, lineHeight: 23)
                            .foregroundStyle(isPicked ? onPrimary : textColor)
                            .frame(minWidth: 56, minHeight: 32)
                            .background(isPicked ? primary : Color.clear, in: Capsule(style: .circular))
                        Text(item.name)
                            .style(size: 12, weight: isPicked ? .bold : .medium, lineHeight: 18)
                            .foregroundStyle(textColor)
                    }
                    .lineLimit(1)
                    .padding(.vertical, 6)
                    .frame(maxWidth: .infinity, minHeight: height)
                }
                .buttonStyle(SmallerWhilePressed())
                .accessibilityLabel(item.name.isEmpty ? item.icon : item.name)
                .accessibilityAddTraits(isPicked ? .isSelected : [])
            }
        }
        .padding(.horizontal, 4)
        .background(fillColorOnPanel, in: navigationCorners)
        .overlay { navigationCorners.strokeBorder(textColor, lineWidth: 1) }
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
    GlassView()
}
