import UIKit
import SwiftUI
import ComposeApp

class IosNativeViewFactory: NativeViewFactory {
    static var shared = IosNativeViewFactory()
    func createNativeWebView(url: String, action: @escaping (KotlinInt) -> Void) -> UIViewController {
        let view = IosWebView(url: url, action: action)
        return UIHostingController(rootView: view)
    }
}

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController(nativeViewFactory: IosNativeViewFactory.shared)
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea()
    }
}



