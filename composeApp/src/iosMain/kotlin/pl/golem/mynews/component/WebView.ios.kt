package pl.golem.mynews.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitViewController
import pl.golem.mynews.LocalNativeViewFactory

@Composable
actual fun WebView(modifier: Modifier, url: String, action: (Int) -> Unit) {
    val factory = LocalNativeViewFactory.current
    UIKitViewController(
        modifier = modifier,
        factory = { factory.createNativeWebView(url, action) }
    )
}