import Shared
import SwiftUI
import WidgetKit

@main
struct MotifApp: App {
    init() {
        MotifApplication_iosKt.startMotif(phoneWidgets: HomeWidgets())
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

final class HomeWidgets: ApiPhoneWidgets {
    func reload() {
        WidgetCenter.shared.reloadTimelines(ofKind: "motif")
    }

    func findPicked(answer: @escaping ([KotlinLong]?) -> Void) {
        answer([])
    }
}
