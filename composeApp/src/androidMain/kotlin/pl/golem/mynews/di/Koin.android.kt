package pl.golem.mynews.di

import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module
import pl.golem.mynews.AndroidShareManager
import pl.golem.mynews.ShareManager
import pl.golem.mynews.database.AndroidSqlDriver
import pl.golem.mynews.database.DatabaseDriver

actual val platformModule: Module = module {
    single<DatabaseDriver> { AndroidSqlDriver(androidContext()) }

    single<ShareManager> { AndroidShareManager(get()) }
}