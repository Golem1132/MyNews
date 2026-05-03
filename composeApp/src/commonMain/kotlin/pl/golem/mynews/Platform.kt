package pl.golem.mynews

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform