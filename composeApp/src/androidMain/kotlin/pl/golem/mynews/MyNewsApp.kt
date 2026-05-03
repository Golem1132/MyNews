package pl.golem.mynews

import android.app.Application
import org.koin.android.ext.koin.androidContext
import pl.golem.mynews.di.initializeKoin

class MyNewsApp: Application() {

    override fun onCreate() {
        super.onCreate()
        initializeKoin(
            config = {
                androidContext(this@MyNewsApp)
            }
        )
    }
}