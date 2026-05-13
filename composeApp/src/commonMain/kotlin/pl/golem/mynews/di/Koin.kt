package pl.golem.mynews.di

import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pl.golem.mynews.api.MyNewsClient
import pl.golem.mynews.api.MyNewsService
import pl.golem.mynews.database.DatabaseDriver
import pl.golem.mynews.screen.topheadlines.TopHeadlinesRepository
import pl.golem.mynews.screen.topheadlines.TopHeadlinesViewModel
import pl.golem.mynews.screen.user.UserRepository
import pl.golem.mynews.screen.user.UserViewModel
import pl.golem.mynews.sqldelight.MyNews

expect val platformModule: Module

val sharedModule = module {
    single {
        MyNewsClient()
    }

    single {
        get<DatabaseDriver>().createDriver()
    }

    single {
        MyNews(
            get()
        )
    }


    single {
        MyNewsService(get<MyNewsClient>().client)
    }

    single {
        get<MyNews>().articleQueries
    }

    single {
        get<MyNews>().remoteKeysQueries
    }

    single {
        get<MyNews>().savedArticleQueries
    }

    single {
        TopHeadlinesRepository(get(), get(), get(), get())
    }

    single {
        UserRepository(get())
    }

    viewModel { _ ->
        TopHeadlinesViewModel(get())
    }

    viewModel {
        UserViewModel(get())
    }
}

fun initializeKoin(config: (KoinApplication.() -> Unit)? = null) {
    startKoin {
        config?.invoke(this)
        modules(platformModule, sharedModule)
    }

}