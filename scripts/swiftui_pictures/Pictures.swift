import SwiftUI
import UIKit

private let scale: CGFloat = 2
private let sliceHeight: CGFloat = 500
private let gapBetweenHalves: CGFloat = 40
private let namesAtLargestTextSize = ["Glass", "Playful"]

@main
final class Pictures: UIResponder, UIApplicationDelegate, UIWindowSceneDelegate {
    var window: UIWindow?

    func application(
        _ application: UIApplication,
        configurationForConnecting session: UISceneSession,
        options: UIScene.ConnectionOptions
    ) -> UISceneConfiguration {
        let configuration = UISceneConfiguration(name: nil, sessionRole: session.role)
        configuration.delegateClass = Pictures.self
        return configuration
    }

    func scene(_ scene: UIScene, willConnectTo session: UISceneSession, options: UIScene.ConnectionOptions) {
        let window = UIWindow(windowScene: scene as! UIWindowScene)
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
        let host = UIHostingController(rootView: withoutBlurredEdge(view))
        host.safeAreaRegions = []
        host.view.frame = CGRect(origin: .zero, size: size)
        let slice = UIView(frame: CGRect(x: 0, y: 0, width: size.width, height: sliceHeight))
        slice.addSubview(host.view)
        window?.rootViewController?.view.addSubview(slice)
        host.view.layoutIfNeeded()
        try? await Task.sleep(for: .seconds(1))
        let picture = draw(size: size) {
            for top in stride(from: 0, to: size.height, by: sliceHeight) {
                host.view.frame.origin.y = -top
                _ = slice.drawHierarchy(in: slice.bounds.offsetBy(dx: 0, dy: top), afterScreenUpdates: true)
            }
        }
        slice.removeFromSuperview()
        return picture
    }

    private func withoutBlurredEdge(_ view: AnyView) -> AnyView {
        guard #available(iOS 26, *) else { return view }
        return AnyView(view.scrollEdgeEffectHidden())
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
