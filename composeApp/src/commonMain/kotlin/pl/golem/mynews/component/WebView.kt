package pl.golem.mynews.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun WebView(modifier: Modifier, url: String, action: (Int) -> Unit)