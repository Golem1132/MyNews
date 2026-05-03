package pl.golem.mynews.data

import kotlinx.serialization.Serializable

@Serializable
data class MyNewsResponse(
    val articles: List<Article>
)
