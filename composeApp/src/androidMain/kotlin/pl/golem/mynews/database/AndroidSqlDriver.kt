package pl.golem.mynews.database

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import pl.golem.mynews.sqldelight.MyNews

class AndroidSqlDriver(
    private val context: Context
): DatabaseDriver {
    override fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(MyNews.Schema, context, "MyNews.db")
    }
}
