package pl.golem.mynews.database

import app.cash.sqldelight.db.SqlDriver

interface DatabaseDriver {
    fun createDriver(): SqlDriver
}