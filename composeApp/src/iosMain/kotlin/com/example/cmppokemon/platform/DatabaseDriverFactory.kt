package com.example.cmppokemon.platform

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.example.cmppokemon.database.PokemonDatabase

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        return NativeSqliteDriver(
            schema = PokemonDatabase.Schema,
            name = "pokemon.db"
        )
    }
}
