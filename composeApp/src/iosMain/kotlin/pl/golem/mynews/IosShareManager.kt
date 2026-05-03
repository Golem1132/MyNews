package pl.golem.mynews

import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.popoverPresentationController

class IosShareManager: ShareManager {

    override fun share(text: String) {
        val window = UIApplication.sharedApplication.keyWindow
        val rootViewController = window?.rootViewController
        val activityViewController = UIActivityViewController(
            activityItems = listOf(text),
            applicationActivities = null
        )
        activityViewController.popoverPresentationController?.sourceView = rootViewController?.view

        rootViewController?.presentViewController(
            activityViewController,
            true,
            null
        )
    }
}