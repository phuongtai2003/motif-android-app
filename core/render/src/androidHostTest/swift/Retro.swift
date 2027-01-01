import SwiftUI

private let pageColor = Color(hex: 0xDDF5E8)
private let panelColor = Color(hex: 0x21382E)
private let textColor = Color(hex: 0x21382E)
private let quietText = Color(hex: 0x546C60)
private let lineColor = textColor.opacity(0.18)
private let trackColor = textColor.opacity(0.14)
private let primary = Color(hex: 0x6DBB9A)
private let onPrimary = Color(hex: 0x111111)
private let primaryText = Color(hex: 0x457661)
private let accent = Color(hex: 0xFFC9A3)
private let onAccent = Color(hex: 0x111111)
private let corners = RoundedRectangle(cornerRadius: 8, style: .circular)
private let pressMotion = Animation.spring(response: 0.28, dampingFraction: 0.45)
private let textColorOnPanel = Color(hex: 0xF5F5F5)
private let quietTextOnPanel = Color(hex: 0xB0B8B4)
private let lineColorOnPanel = textColorOnPanel.opacity(0.18)
private let trackColorOnPanel = textColorOnPanel.opacity(0.14)

struct RetroView: View {
    var body: some View {
        GeometryReader { page in
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    VStack(alignment: .leading, spacing: 17) {
                        Title(text: "Garden radio")
                        Caption(text: "Channel 7")
                    }
                    VStack(alignment: .leading, spacing: 17) {
                        Picture(emoji: "📻", size: 116)
                        HStack(spacing: 12) {
                            BigValue(value: "98.4", size: 40)
                            BigValue(value: "7", caption: "Songs left", size: 40)
                        }
                        Panel {
                            TitleOnPanel(text: "On air")
                            BigValueOnPanel(value: "21:30", caption: "Until midnight", size: 68)
                            ParagraphOnPanel(text: "We only play songs that rain can sing along to.")
                        }
                        Paragraph(text: "Send us yours before nine.")
                        Panel {
                            VStack(spacing: 0) {
                                Item(emoji: "🎺", title: "Brass hour", detail: "With Wilma", value: "21:30")
                                Line()
                                Item(emoji: "🎻", title: "Slow strings", detail: "With Otto", value: "22:15")
                            }
                        }
                        TwoSides(firstName: "Rain", first: "12", secondName: "Sun", second: "3", size: 40)
                        Panel {
                            CenteredLines(
                                first: "We left the light on",
                                large: "and danced",
                                last: "the neighbors sang along"
                            )
                        }
                        VStack(spacing: 0) {
                            CheckItem(text: "Water the radio", isDone: true)
                            CheckItem(text: "Feed the antenna", isDone: false)
                        }
                        Panel {
                            VStack(spacing: 0) {
                                HeaderRow(cells: ["Song", "Time"])
                                CellRow(cells: ["Puddle", "3:20"])
                                Line()
                                CellRow(cells: ["Umbrella", "2:58"])
                            }
                        }
                        Tags(words: ["Rain", "Brass"])
                        VStack(spacing: 8) {
                            Message(text: "Play the puddle song!", isMine: false, maxWidth: 250)
                            Message(text: "After the news.", isMine: true, maxWidth: 250)
                        }
                        Curve(numbers: [3, 7, 2, 8, 5], height: 96)
                        Player(percent: 46, now: "1:32", length: "3:20")
                        Panel {
                            PlayerOnPanel(percent: 0, now: "0:00", length: "4:10")
                        }
                        Counter(name: "Volume", number: 3)
                        Panel {
                            CounterOnPanel(name: "Bass", least: -2, number: -2)
                        }
                        KeyRow(keys: ["1", "2", "3"], height: 50)
                        Field(hint: "Name of your song")
                        Panel {
                            FieldOnPanel(hint: "Who is it for?")
                            MainButtonOnPanel(text: "Play it next") {}
                        }
                        HStack(spacing: 12) {
                            MainButton(text: "Call the studio") {}
                            SecondButton(text: "Not now", height: 52) {}
                        }
                        Loader(text: "Tuning in")
                    }
                    .padding(.vertical, 17)
                    Spacer(minLength: 0)
                    NavigationRow(items: [("📻", "Radio"), ("🎺", "Songs"), ("👤", "Me")])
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
            .overlay { corners.strokeBorder(textColorOnPanel, lineWidth: 2) }
    }
}

private struct Title: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 30, weight: .bold, lineHeight: 36)
            .tracking(-0.4)
            .foregroundStyle(primaryText)
            .lineLimit(3)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}

private struct Caption: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 11.5, weight: .bold, lineHeight: 18)
            .tracking(1.1)
            .textCase(.uppercase)
            .foregroundStyle(quietText)
            .lineLimit(2)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}

private struct Picture: View {
    let emoji: String
    let size: CGFloat

    var body: some View {
        Text(emoji)
            .font(.system(size: size * 0.72))
            .frame(height: size)
            .frame(maxWidth: .infinity)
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
                    .foregroundStyle(quietText)
                    .multilineTextAlignment(isCentered ? .center : .leading)
                    .lineLimit(2)
            }
        }
        .frame(maxWidth: .infinity, alignment: isCentered ? .center : .leading)
    }
}

private struct TitleOnPanel: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 30, weight: .bold, lineHeight: 36)
            .tracking(-0.4)
            .foregroundStyle(primary)
            .lineLimit(3)
            .frame(maxWidth: .infinity, alignment: .leading)
    }
}

private struct BigValueOnPanel: View {
    let value: String
    var caption = ""
    let size: CGFloat
    var isCentered = false

    var body: some View {
        VStack(alignment: isCentered ? .center : .leading, spacing: 4) {
            Text(value)
                .style(size: size, weight: .bold, lineHeight: size * 1.18)
                .tracking(size * -0.022)
                .foregroundStyle(textColorOnPanel)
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

private struct ParagraphOnPanel: View {
    let text: String

    var body: some View {
        Text(text)
            .style(size: 16, lineHeight: 24)
            .foregroundStyle(textColorOnPanel)
            .lineLimit(6)
            .padding(.vertical, 4)
            .padding(.leading, 18)
            .background(alignment: .leading) { Capsule(style: .circular).fill(accent).frame(width: 4) }
            .frame(maxWidth: .infinity, alignment: .leading)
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
                    .foregroundStyle(textColorOnPanel)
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
                    .foregroundStyle(textColorOnPanel)
                    .multilineTextAlignment(.trailing)
                    .lineLimit(2)
            }
        }
        .padding(.vertical, 10)
    }
}

private struct Line: View {
    var body: some View {
        lineColorOnPanel.frame(height: 1)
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
                .foregroundStyle(quietText)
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
            Text(large)
                .style(size: 26, weight: .bold, lineHeight: 34)
                .foregroundStyle(primary)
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
            .foregroundStyle(quietTextOnPanel)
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
                shape.strokeBorder(textColor, lineWidth: 2)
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
                    .foregroundStyle(quietTextOnPanel)
                    .multilineTextAlignment(isAtEnd ? .trailing : .leading)
                    .lineLimit(2)
                    .frame(maxWidth: .infinity, alignment: isAtEnd ? .trailing : .leading)
            }
        }
        .padding(.vertical, 9)
        .padding(.bottom, 1.5)
        .overlay(alignment: .bottom) { textColorOnPanel.opacity(0.5).frame(height: 1.5) }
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
                    .foregroundStyle(textColorOnPanel)
                    .multilineTextAlignment(isAtEnd ? .trailing : .leading)
                    .lineLimit(2)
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
                    .foregroundStyle(onAccent)
                    .lineLimit(1)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 7)
                    .background(accent, in: corners)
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

private struct Curve: View {
    let numbers: [CGFloat]
    let height: CGFloat

    var body: some View {
        Canvas { context, size in
            let points = pointsOf(numbers, in: size)
            for (from, to) in zip(points, points.dropFirst()) {
                var line = Path()
                line.move(to: from)
                line.addLine(to: to)
                context.stroke(line, with: .color(lineColor), style: StrokeStyle(lineWidth: 2, lineCap: .round))
            }
            for point in points {
                let dot = CGRect(x: point.x - 7, y: point.y - 7, width: 14, height: 14)
                context.fill(Path(ellipseIn: dot), with: .color(primary))
            }
        }
        .frame(height: height)
    }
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

private struct Player: View {
    let percent: Int
    let now: String
    let length: String

    var body: some View {
        HStack(spacing: 14) {
            PlayButton()
            VStack(spacing: 0) {
                GeometryReader { track in
                    Capsule(style: .circular)
                        .fill(primary)
                        .frame(width: track.size.width * max(CGFloat(percent) / 100, 0.02))
                }
                .frame(height: 8)
                .background(trackColor, in: Capsule(style: .circular))
                .padding(.vertical, 13)
                HStack {
                    Text(now).style(size: 13, lineHeight: 18)
                    Spacer()
                    Text(length).style(size: 13, lineHeight: 18)
                }
                .foregroundStyle(quietText)
                .lineLimit(1)
            }
        }
        .frame(minHeight: 64)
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

private struct PlayerOnPanel: View {
    let percent: Int
    let now: String
    let length: String

    var body: some View {
        HStack(spacing: 14) {
            PlayButton()
            VStack(spacing: 0) {
                GeometryReader { track in
                    Capsule(style: .circular)
                        .fill(primary)
                        .frame(width: track.size.width * max(CGFloat(percent) / 100, 0.02))
                }
                .frame(height: 8)
                .background(trackColorOnPanel, in: Capsule(style: .circular))
                .padding(.vertical, 13)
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
            .overlay { corners.strokeBorder(textColor, lineWidth: 2) }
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
                .foregroundStyle(textColor)
                .frame(width: 44, height: 44)
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityLabel(name)
    }
}

private struct CounterOnPanel: View {
    let name: String
    var least = 0
    @State var number: Int

    var body: some View {
        HStack(spacing: 10) {
            Text(name)
                .style(size: 16, weight: .medium, lineHeight: 24)
                .frame(maxWidth: .infinity, alignment: .leading)
            HStack(spacing: 0) {
                StepButtonOnPanel(sign: "minus", name: "Minus") { number = max(number - 1, least) }
                Text(String(number))
                    .style(size: 20, weight: .bold, lineHeight: 26)
                    .minimumScaleFactor(0.5)
                    .frame(width: 48)
                StepButtonOnPanel(sign: "plus", name: "Plus") { number += 1 }
            }
            .overlay { corners.strokeBorder(textColorOnPanel, lineWidth: 2) }
        }
        .foregroundStyle(textColorOnPanel)
        .lineLimit(1)
        .frame(minHeight: 48)
    }
}

private struct StepButtonOnPanel: View {
    let sign: String
    let name: String
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Image(systemName: sign)
                .font(.system(size: 22, weight: .semibold))
                .foregroundStyle(textColorOnPanel)
                .frame(width: 44, height: 44)
        }
        .buttonStyle(SmallerWhilePressed())
        .accessibilityLabel(name)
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
                .foregroundStyle(onAccent)
                .multilineTextAlignment(.center)
                .lineLimit(2)
                .padding(.horizontal, 6)
                .frame(maxWidth: .infinity, minHeight: height)
                .background(accent, in: Capsule(style: .circular))
                .overlay { Capsule(style: .circular).strokeBorder(textColor, lineWidth: 2) }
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
            .foregroundStyle(quietText)
            .lineLimit(1)
            .padding(.horizontal, 18)
            .frame(maxWidth: .infinity, minHeight: height, alignment: .leading)
            .overlay { corners.strokeBorder(textColor, lineWidth: 2) }
    }
}

private struct FieldOnPanel: View {
    let hint: String
    var height: CGFloat = 52

    var body: some View {
        Text(hint)
            .style(size: 16, lineHeight: 24)
            .foregroundStyle(quietTextOnPanel)
            .lineLimit(1)
            .padding(.horizontal, 18)
            .frame(maxWidth: .infinity, minHeight: height, alignment: .leading)
            .overlay { corners.strokeBorder(textColorOnPanel, lineWidth: 2) }
    }
}

private struct MainButtonOnPanel: View {
    let text: String
    var height: CGFloat = 52
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(text)
                .style(size: 16, weight: .bold, lineHeight: 22)
                .foregroundStyle(textColorOnPanel)
                .lineLimit(1)
                .padding(.horizontal, 14)
                .frame(maxWidth: .infinity, minHeight: height)
                .overlay { corners.strokeBorder(textColorOnPanel, lineWidth: 2) }
        }
        .buttonStyle(SmallerWhilePressed())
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
                .foregroundStyle(textColor)
                .lineLimit(1)
                .padding(.horizontal, 14)
                .frame(maxWidth: .infinity, minHeight: height)
                .overlay { corners.strokeBorder(textColor, lineWidth: 2) }
        }
        .buttonStyle(SmallerWhilePressed())
    }
}

private struct SecondButton: View {
    let text: String
    var height: CGFloat = 34
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Text(text)
                .style(size: 15, weight: .bold, lineHeight: 22)
                .underline()
                .foregroundStyle(textColor)
                .lineLimit(1)
                .padding(.horizontal, 14)
                .frame(maxWidth: .infinity, minHeight: height)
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
                Canvas { context, size in
                    let wave = wavePath(
                        from: CGPoint(x: 7, y: size.height / 2),
                        width: size.width - 14,
                        waveLength: 44,
                        waveHeight: 9,
                        turn: turn
                    )
                    let line = StrokeStyle(lineWidth: 7, lineCap: .round, lineJoin: .round)
                    context.stroke(wave, with: .color(primary), style: line)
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
                        Capsule(style: .circular)
                            .fill(isPicked ? primary : Color.clear)
                            .frame(width: 36, height: 4)
                        Text(item.icon)
                            .style(size: 19, lineHeight: 23)
                            .frame(minHeight: 32)
                        Text(item.name)
                            .style(size: 12, weight: isPicked ? .bold : .medium, lineHeight: 18)
                    }
                    .foregroundStyle(textColor)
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
            .font(.system(size: size, weight: weight, design: .monospaced))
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
    RetroView()
}
