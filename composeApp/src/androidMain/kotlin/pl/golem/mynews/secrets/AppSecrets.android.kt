package pl.golem.mynews.secrets

import pl.golem.mynews.BuildConfig

actual object AppSecrets {
    actual val apiSecret: String
        get() = BuildConfig.apiSecret
    actual val apiKey: String
        get() = BuildConfig.apiKey
}