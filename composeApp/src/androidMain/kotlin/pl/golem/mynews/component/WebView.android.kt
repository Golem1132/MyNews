package pl.golem.mynews.component

import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
actual fun WebView(modifier: Modifier, url: String, action: (Int) -> Unit) {
    val client = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?
        ): Boolean {
            return false
        }

        override fun onReceivedError(
            view: WebView?,
            request: WebResourceRequest?,
            error: WebResourceError?
        ) {
            if (error != null) {
                when (error.errorCode) {
                    WebViewClient.ERROR_CONNECT -> action(0)
                    WebViewClient.ERROR_TIMEOUT -> action(1)
                    WebViewClient.ERROR_HOST_LOOKUP -> action(2)
                }
            }
        }

    }

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webViewClient = client
                loadUrl(url)
            }
        }
    )

}