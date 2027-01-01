import SwiftUI
import UIKit

private let scale: CGFloat = 2
private let gapBetweenHalves: CGFloat = 40
private let namesAtLargestTextSize = ["Glass", "Playful"]

@main
final class Pictures: UIResponder, UIApplicationDelegate {
    var window: UIWindow?

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions options: [UIApplication.LaunchOptionsKey: Any]?
    ) -> Bool {
        let window = UIWindow(frame: UIScreen.main.bounds)
        window.overrideUserInterfaceStyle = .light
        window.rootViewController = UIViewController()
        window.makeKeyAndVisible()
        self.window = window
        Task { @MainActor in
            for design in designs {
                let app = pictureOfApp(design.name)
                let swiftUi = await picture(of: design.view, size: app.size)
                save(app, beside: swiftUi, as: design.name)
                if namesAtLargestTextSize.contains(design.name) {
                    let size = CGSize(width: app.size.width, height: app.size.height * 2)
                    let large = await picture(of: AnyView(design.view.dynamicTypeSize(.accessibility2)), size: size)
                    save(app, beside: large, as: design.name + "-large")
                }
            }
            exit(0)
        }
        return true
    }

    private func pictureOfApp(_ name: String) -> UIImage {
        if let picture = picture(inFile: name) { return picture }
        let both = picture(inFile: name + ".both")!
        let half = CGSize(width: (both.size.width - gapBetweenHalves) / 2, height: both.size.height)
        return draw(size: half) { both.draw(at: .zero) }
    }

    private func picture(inFile name: String) -> UIImage? {
        guard let path = Bundle.main.path(forResource: name, ofType: "png"),
              let data = FileManager.default.contents(atPath: path)
        else { return nil }
        return UIImage(data: data, scale: scale)
    }

    private func picture(of view: AnyView, size: CGSize) async -> UIImage {
        let host = UIHostingController(rootView: view)
        host.safeAreaRegions = []
        host.view.frame = CGRect(origin: .zero, size: size)
        window?.rootViewController?.view.addSubview(host.view)
        host.view.layoutIfNeeded()
        try? await Task.sleep(for: .seconds(1))
        let picture = draw(size: size) {
            _ = host.view.drawHierarchy(in: CGRect(origin: .zero, size: size), afterScreenUpdates: true)
        }
        host.view.removeFromSuperview()
        return picture
    }

    private func save(_ app: UIImage, beside swiftUi: UIImage, as name: String) {
        let size = CGSize(
            width: app.size.width + gapBetweenHalves + swiftUi.size.width,
            height: max(app.size.height, swiftUi.size.height)
        )
        let both = draw(size: size) {
            UIColor.white.setFill()
            UIRectFill(CGRect(origin: .zero, size: size))
            app.draw(at: .zero)
            swiftUi.draw(at: CGPoint(x: app.size.width + gapBetweenHalves, y: 0))
        }
        try! both.pngData()!.write(to: URL.documentsDirectory.appending(path: name + ".png"))
    }

    private func draw(size: CGSize, actions: () -> Void) -> UIImage {
        let format = UIGraphicsImageRendererFormat()
        format.scale = scale
        return UIGraphicsImageRenderer(size: size, format: format).image { _ in actions() }
    }
}
