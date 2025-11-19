package com.example.cmppokemon.data.cache

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.example.cmppokemon.database.PokemonDatabase
import com.example.cmppokemon.domain.model.Pokemon
import com.example.cmppokemon.domain.model.PokemonStat
import io.ktor.util.date.getTimeMillis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class PokemonCache(private val database: PokemonDatabase) {
    private val queries = database.pokemonQueries
    private val ttlMillis = 6 * 60 * 60 * 1000L

    suspend fun readList(): PokemonCachePayload? = withContext(Dispatchers.Default) {
        try {
            val pokemonEntities = queries.getAllPokemon().executeAsList()
            if (pokemonEntities.isEmpty()) return@withContext null

            // Get the most recent cache timestamp from the first Pokemon
            val timestamp = pokemonEntities.maxOfOrNull { it.cachedAt } ?: return@withContext null

            if (!isValidTimestamp(timestamp)) {
                return@withContext null
            }

            val pokemons = pokemonEntities.map { entity ->
                val types = queries.getTypesByPokemonId(entity.id).executeAsList()
                val stats = queries.getStatsByPokemonId(entity.id).executeAsList()
                    .map { stat -> PokemonStat(stat.label, stat.value_.toInt()) }
                val abilities = queries.getAbilitiesByPokemonId(entity.id).executeAsList()

                Pokemon(
                    id = entity.id.toInt(),
                    name = entity.name,
                    imageUrl = entity.imageUrl,
                    height = entity.height.toInt(),
                    weight = entity.weight.toInt(),
                    baseExperience = entity.baseExperience.toInt(),
                    types = types,
                    stats = stats,
                    abilities = abilities
                )
            }

            PokemonCachePayload(timestamp, pokemons)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveList(items: List<Pokemon>) = withContext(Dispatchers.Default) {
        try {
            val currentTime = getTimeMillis()

            queries.transaction {
                queries.deleteAllPokemon()

                items.forEach { pokemon ->
                    queries.insertPokemon(
                        id = pokemon.id.toLong(),
                        name = pokemon.name,
                        imageUrl = pokemon.imageUrl,
                        height = pokemon.height.toLong(),
                        weight = pokemon.weight.toLong(),
                        baseExperience = pokemon.baseExperience.toLong(),
                        cachedAt = currentTime
                    )

                    pokemon.types.forEach { type ->
                        queries.insertType(pokemon.id.toLong(), type)
                    }

                    pokemon.stats.forEach { stat ->
                        queries.insertStat(pokemon.id.toLong(), stat.label, stat.value.toLong())
                    }

                    pokemon.abilities.forEach { ability ->
                        queries.insertAbility(pokemon.id.toLong(), ability)
                    }
                }
            }
        } catch (e: Exception) {
            // Ignore errors during save
        }
    }

    suspend fun readDetail(id: Int): Pokemon? = withContext(Dispatchers.Default) {
        try {
            val entity = queries.getPokemonById(id.toLong()).executeAsOneOrNull() ?: return@withContext null

            val types = queries.getTypesByPokemonId(id.toLong()).executeAsList()
            val stats = queries.getStatsByPokemonId(id.toLong()).executeAsList()
                .map { stat -> PokemonStat(stat.label, stat.value_.toInt()) }
            val abilities = queries.getAbilitiesByPokemonId(id.toLong()).executeAsList()

            Pokemon(
                id = entity.id.toInt(),
                name = entity.name,
                imageUrl = entity.imageUrl,
                height = entity.height.toInt(),
                weight = entity.weight.toInt(),
                baseExperience = entity.baseExperience.toInt(),
                types = types,
                stats = stats,
                abilities = abilities
            )
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveDetail(pokemon: Pokemon) = withContext(Dispatchers.Default) {
        try {
            val currentTime = getTimeMillis()

            queries.transaction {
                queries.deleteTypesByPokemonId(pokemon.id.toLong())
                queries.deleteStatsByPokemonId(pokemon.id.toLong())
                queries.deleteAbilitiesByPokemonId(pokemon.id.toLong())

                queries.insertPokemon(
                    id = pokemon.id.toLong(),
                    name = pokemon.name,
                    imageUrl = pokemon.imageUrl,
                    height = pokemon.height.toLong(),
                    weight = pokemon.weight.toLong(),
                    baseExperience = pokemon.baseExperience.toLong(),
                    cachedAt = currentTime
                )

                pokemon.types.forEach { type ->
                    queries.insertType(pokemon.id.toLong(), type)
                }

                pokemon.stats.forEach { stat ->
                    queries.insertStat(pokemon.id.toLong(), stat.label, stat.value.toLong())
                }

                pokemon.abilities.forEach { ability ->
                    queries.insertAbility(pokemon.id.toLong(), ability)
                }
            }
        } catch (e: Exception) {
            // Ignore errors during save
        }
    }

    fun isValid(payload: PokemonCachePayload?): Boolean {
        if (payload == null) return false
        return isValidTimestamp(payload.timestamp)
    }

    private fun isValidTimestamp(timestamp: Long): Boolean {
        return getTimeMillis() - timestamp < ttlMillis
    }
}

data class PokemonCachePayload(
    val timestamp: Long,
    val items: List<Pokemon>
)
