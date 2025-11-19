package com.example.cmppokemon.platform

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.example.cmppokemon.database.PokemonDatabase

actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(
            schema = PokemonDatabase.Schema,
            context = context,
            name = "pokemon.db"
        )
    }
}
