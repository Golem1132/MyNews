package pl.golem.mynews.api

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.compression.ContentEncoding
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class MyNewsClient {
    val client = HttpClient() {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                }
            )
        }
        install(ContentEncoding) {
            gzip(1f)
            deflate(1f)
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 10_000L
        }
    }


}