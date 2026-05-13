package pl.golem.mynews.screen.user

import kotlinx.serialization.json.Json
import pl.golem.mynews.SavedArticleQueries
import pl.golem.mynews.data.Article

class UserRepository(
    private val savedArticleQueries: SavedArticleQueries
) {

    fun remove(article: Article) { savedArticleQueries.remove(article.id) }

    fun add(article: Article) {
        savedArticleQueries.insert(article.toSavedArticle())
    }

    fun isSaved(article: Article) = savedArticleQueries.exists(article.id)

    fun getSavedPaged() = savedArticleQueries.getAll(mapper = {
        id, title, description, content, url, image, publishedAt, lang, source ->
        Article(
            id,
            title ?: "",
            description ?: "",
            content ?: "",
            url ?: "",
            image ?: "",
            publishedAt ?: "",
            lang ?: "",
            Json.decodeFromString(source ?: "")
        )
    }).executeAsList()
}