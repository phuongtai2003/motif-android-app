import Shared
import SwiftUI

@main
struct MotifApp: App {
    var body: some Scene {
        WindowGroup {
            Text(SharedCodeProofKt.sharedCodeProof())
        }
    }
}
