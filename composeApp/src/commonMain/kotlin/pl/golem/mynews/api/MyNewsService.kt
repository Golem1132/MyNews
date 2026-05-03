package pl.golem.mynews.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.plugins.compression.compress
import io.ktor.client.request.get
import io.ktor.http.URLProtocol
import io.ktor.http.path
import kotlinx.io.IOException
import kotlinx.serialization.Serializable
import pl.golem.mynews.data.Article
import pl.golem.mynews.data.MyNewsResponse
import pl.golem.mynews.secrets.AppSecrets

class MyNewsService(private val client: HttpClient) {

    suspend fun getTopHeadlines(
        from: String? = null,
        to: String? = null,
        q: String = "",
        category: String,
        lang: String,
        country: String,
        max: Int = 10,
        page: Int = 1
    ): Request<Int, String, MyNewsResponse> {
        return try {

            Request.Success(client.get {
                compress("gzip")
                url {
                    protocol = URLProtocol.HTTPS
                    host = "gnews.io"
                    path("api", "v4", "top-headlines")
                    parameters.apply {
                        if (q.isBlank())
                            append("category", category)
                        append("lang", lang)
                        append("country", country)
                        if (from != null)
                            append("from", from)
                        if (to != null)
                            append("to", to)
                        if (q.isNotBlank())
                            append("q", q)
                        append("max", max.toString())
                        append("page", page.toString())
                        append("apikey", AppSecrets.apiKey)
                    }
                }
            }.body())
        } catch (e: ClientRequestException) {
            Request.Failure(e.response.status.value, e.message)
        } catch (e: ServerResponseException) {
            Request.Failure(e.response.status.value, e.message)
        } catch (e: IOException) {
            Request.Failure(0, e.message ?: "")
        } catch (e: IllegalStateException) {
            Request.Failure(0, e.message ?: "")
        }
    }

}

@Serializable
data class TestResponse(
    val totalArticles: Int,
    val articles: List<Article>
)


val text = "{\n" +
        "  \"totalArticles\": 54904,\n" +
        "  \"articles\": [\n" +
        "    {\n" +
        "      \"id\": \"b961dade95c55b7f949ccd8e0234a356\",\n" +
        "      \"title\": \"M5 chip leak reveals Apple has big gains coming in key area\",\n" +
        "      \"description\": \"Apple’s forthcoming M5 chip has seemingly leaked as part of a new iPad Pro hardware leak. Here’s what its performance looks like in testing.\",\n" +
        "      \"content\": \"Today, Apple’s as-yet-unannounced M5 iPad Pro was seemingly leaked by the same YouTuber who last year leaked the M4 MacBook Pro. Thanks to the surprise reveal, we now have benchmarks for Apple’s forthcoming M5 chip, and they point to big gains coming... [1862 chars]\",\n" +
        "      \"url\": \"https://9to5mac.com/2025/09/30/m5-chip-leak-reveals-apple-has-big-gains-coming-in-key-area/\",\n" +
        "      \"image\": \"https://i0.wp.com/9to5mac.com/wp-content/uploads/sites/6/2024/12/M5-Pro-chip-could-separate-CPU-and-GPU-in-server-grade-chips.jpg?resize=1200%2C628&quality=82&strip=all&ssl=1\",\n" +
        "      \"publishedAt\": \"2025-09-30T19:38:25Z\",\n" +
        "      \"lang\": \"en\",\n" +
        "      \"source\": {\n" +
        "        \"id\": \"92f73865e835e33ed68c11447777c939\",\n" +
        "        \"name\": \"9to5Mac\",\n" +
        "        \"url\": \"https://9to5mac.com\",\n" +
        "        \"country\": \"us\"\n" +
        "      }\n" +
        "    }\n" +
        "  ]\n" +
        "}"
