import Shared
import SwiftUI

@main
struct MotifApp: App {
    init() {
        MotifApplication_iosKt.startMotif()
    }

    var body: some Scene {
        WindowGroup {
            MotifView().ignoresSafeArea()
        }
    }
}

struct MotifView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewController_iosKt.mainViewController()
    }

    func updateUIViewController(_ viewController: UIViewController, context: Context) {}
}
