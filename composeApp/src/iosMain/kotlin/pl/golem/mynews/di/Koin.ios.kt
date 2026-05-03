package pl.golem.mynews.di

import org.koin.core.module.Module
import org.koin.dsl.module
import pl.golem.mynews.IosShareManager
import pl.golem.mynews.ShareManager
import pl.golem.mynews.database.DatabaseDriver
import pl.golem.mynews.database.NativeSqlDriver

actual val platformModule: Module = module {
    single<DatabaseDriver> { NativeSqlDriver() }

    single<ShareManager> { IosShareManager() }
}