package pl.golem.mynews.screen.topheadlines

import pl.golem.mynews.ArticleQueries
import pl.golem.mynews.GetAllForCategory
import pl.golem.mynews.RemoteKeys
import pl.golem.mynews.RemoteKeysQueries
import pl.golem.mynews.SavedArticleQueries
import pl.golem.mynews.api.MyNewsService
import pl.golem.mynews.api.Request
import pl.golem.mynews.data.Article
import pl.golem.mynews.data.MyNewsResponse
import kotlin.uuid.ExperimentalUuidApi

class TopHeadlinesRepository(
    private val service: MyNewsService,
    private val remoteKeysQueries: RemoteKeysQueries,
    private val articleQueries: ArticleQueries,
    private val savedArticleQueries: SavedArticleQueries
) {

    suspend fun getTopHeadlines(
        q: String,
        from: String?,
        to: String?,
        category: String,
        lang: String,
        page: Int,
        country: String
    ): Request<Int, String, MyNewsResponse> {
        return service.getTopHeadlines(
            from = from,
            to = to,
            q = q,
            category = category,
            lang = lang,
            country = country,
            page = page
        )
    }


    @OptIn(ExperimentalUuidApi::class)
    suspend fun addArticle(
        article: Article,
        category: String,
        page: Long
    ) {
        articleQueries.insertArtice(
            article.toDbArticle()
        ).await()
        remoteKeysQueries.insertRemoteKey(
            RemoteKeys(
                article.id,
                category,
                page
            )
        ).await()
    }

    suspend fun getDataForCategory(
        category: String,
        toPage: Long
    ): List<GetAllForCategory> {
        return articleQueries.getAllForCategory(
            category, toPage
        ).executeAsList()
    }


    suspend fun removeKeys(category: String) {
        remoteKeysQueries.transaction {
            remoteKeysQueries.clearKeys(category)
            articleQueries.deleteArticlesWithoutKeys()
        }
    }

    suspend fun save(article: Article) {
        savedArticleQueries.insert(article.toSavedArticle())
    }

    suspend fun remove(id: String) {
        savedArticleQueries.remove(id)
    }

    suspend fun saved(id: String) = savedArticleQueries.exists(id).executeAsOne() > 0

}