package pl.golem.mynews.screen.webview

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import pl.golem.mynews.component.WebView
import pl.golem.mynews.helpers.WebViewError

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebViewScreen(backStack: SnapshotStateList<Any>, url: String) {
    val error = remember {
        mutableStateOf<WebViewError?>(null)
    }
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    Icon(
                        modifier = Modifier.clickable {
                            backStack.removeLastOrNull()
                        },
                        imageVector = Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = "Go back"
                    )
                },
                title = {
                    Text(url.substringAfter('.').substringBefore('/'))
                },
                actions = {
                    Icon(
                        modifier = Modifier.clickable {

                        },
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Go back"
                    )
                }
            )
        }
    ) {
        when (error.value) {
            null -> {
                WebView(
                    modifier = Modifier.fillMaxSize().padding(it),
                    url = url,
                    action = { errorId ->
                        error.value = WebViewError.entries[errorId]
                    }
                )
            }

            WebViewError.TIMEOUT -> Text(
                modifier = Modifier.padding(it),
                text = "The server is taking too long to respond."
            )

            WebViewError.CONNECTION -> Text(
                modifier = Modifier.padding(it),
                text = "No Internet Connection. Please check your settings."
            )

            WebViewError.HOST_LOOKUP -> Text(
                modifier = Modifier.padding(it),
                text = "We couldn't find the website. Please check the URL or your connection "
            )
        }
    }
}