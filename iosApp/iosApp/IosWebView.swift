//
//  IosWebView.swift
//  iosApp
//
//  Created by Adam Hałas on 19/04/2026.
//

import SwiftUI
import WebKit
import ComposeApp

struct IosWebView: UIViewRepresentable {
    let url: String
    let action: (KotlinInt) -> Void
    
    func makeCoordinator() -> Coordinator {
        Coordinator(self)
    }
    func makeUIView(context: Context) -> some UIView {
        let webView = WKWebView()
        webView.navigationDelegate = context.coordinator
        let request = URLRequest(url: URL(string: url)!)
        webView.load(request)
        
        return webView
    }
    
    func updateUIView(_ uiView: UIViewType, context: Context) {

    }
    
    class Coordinator: NSObject, WKNavigationDelegate {
        var parent: IosWebView

        init(_ parent: IosWebView) {
            self.parent = parent
        }

        // Called if the webview fails to start the load (e.g. no internet)
        func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) {
            let nsError = error as NSError
            switch nsError.code {
                case NSURLErrorNotConnectedToInternet: parent.action(0)
                case NSURLErrorTimedOut: parent.action(1)
                case NSURLErrorCannotFindHost: parent.action(2)
                default: parent.action(2)
            }
        }

        // Called if the webview fails during the load
        func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) {
            let nsError = error as NSError
            switch nsError.code {
                case NSURLErrorNotConnectedToInternet: parent.action(0)
                case NSURLErrorTimedOut: parent.action(1)
                case NSURLErrorCannotFindHost: parent.action(2)
                default: parent.action(2)
            }
        }
    }
}

#Preview {
    IosWebView(url: "") { _ in
        
    }
}
