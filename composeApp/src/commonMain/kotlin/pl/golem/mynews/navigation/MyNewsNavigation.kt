package pl.golem.mynews.navigation

import kotlinx.serialization.Serializable

@Serializable
data object TopHeadlinesRoute

@Serializable
data class WebViewRoute(val url: String)


@Serializable
data object UserRoute