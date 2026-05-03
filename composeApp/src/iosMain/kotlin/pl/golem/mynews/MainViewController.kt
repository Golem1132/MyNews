package pl.golem.mynews

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.window.ComposeUIViewController
import pl.golem.mynews.di.initializeKoin

val LocalNativeViewFactory = staticCompositionLocalOf<NativeViewFactory> {
    error("Error while creating NativeViewFactory")
}

fun MainViewController(
    nativeViewFactory: NativeViewFactory
) = ComposeUIViewController(
    configure = {
        initializeKoin()
    }
) {
    CompositionLocalProvider(LocalNativeViewFactory provides nativeViewFactory) {
        App()
    }
}