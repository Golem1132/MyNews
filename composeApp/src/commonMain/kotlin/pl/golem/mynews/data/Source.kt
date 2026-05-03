package pl.golem.mynews.data

import kotlinx.serialization.Serializable

@Serializable
data class Source(
    val id: String,
    val name: String,
    val url: String,
    val country: String? = null
)
