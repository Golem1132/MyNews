package pl.golem.mynews

import platform.UIKit.UIViewController

interface NativeViewFactory {

    fun createNativeWebView(url: String, action: (Int) -> Unit): UIViewController

}