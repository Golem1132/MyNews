package pl.golem.mynews

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import pl.golem.mynews.navigation.TopHeadlinesRoute
import pl.golem.mynews.navigation.UserRoute
import pl.golem.mynews.navigation.WebViewRoute
import pl.golem.mynews.screen.topheadlines.TopHeadlinesScreen
import pl.golem.mynews.screen.user.UserScreen
import pl.golem.mynews.screen.webview.WebViewScreen

@Composable
@Preview
fun App() {

    val backStack = remember { mutableStateListOf<Any>(TopHeadlinesRoute) }
    MaterialTheme {
        Surface {
            NavDisplay(
                backStack = backStack,
                entryProvider = { key ->
                    when (key) {
                        is TopHeadlinesRoute -> {
                            NavEntry(key) {
                                TopHeadlinesScreen(backStack)
                            }
                        }

                        is WebViewRoute -> {
                            NavEntry(
                                key,
                            ) {
                                WebViewScreen(
                                    backStack,
                                    key.url
                                )
                            }
                        }

                        is UserRoute -> {
                            NavEntry(key) {
                                UserScreen(backStack)
                            }
                        }

                        else -> NavEntry(key) {
                            Text("Empty Route")
                        }
                    }
                }
            )
        }
    }
}