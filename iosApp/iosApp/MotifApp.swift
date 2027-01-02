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
        WidgetCenter.shared.reloadTimelines(ofKind: widgetKindIdentifier)
    }

    func findPicked(answer: @escaping ([KotlinLong]?) -> Void) {
        WidgetCenter.shared.getCurrentConfigurations { result in
            guard case .success(let widgets) = result else {
                answer(nil)
                return
            }
            let picked = widgets.compactMap { widget -> KotlinLong? in
                guard widget.kind == widgetKindIdentifier,
                      let design = widget.widgetConfigurationIntent(of: PickDesign.self)?.design,
                      let widgetId = design.widgetId
                else { return nil }
                return KotlinLong(value: Int64(widgetId))
            }
            answer(picked)
        }
    }
}
