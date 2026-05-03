package pl.golem.mynews.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import pl.golem.mynews.sqldelight.MyNews

class NativeSqlDriver : DatabaseDriver {
    override fun createDriver(): SqlDriver {
        return NativeSqliteDriver(MyNews.Schema, "MyNews.db")
    }
}
