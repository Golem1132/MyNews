package pl.golem.mynews.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import pl.golem.mynews.Article
import pl.golem.mynews.SavedArticle

@Serializable
data class Article(
    val id: String,
    val title: String,
    val description: String,
    val content: String,
    val url: String,
    val image: String,
    val publishedAt: String,
    val lang: String,
    val source: Source
) {
    fun toDbArticle() = Article(id, title, description, content, url, image, publishedAt, lang,
        Json.encodeToString(source))

    fun toSavedArticle() = SavedArticle(id, title, description, content, url, image, publishedAt, lang, Json.encodeToString(source))
}
