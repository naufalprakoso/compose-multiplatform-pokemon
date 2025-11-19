package com.example.cmppokemon.data.remote

import com.example.cmppokemon.data.remote.dto.PokemonDetailDto
import com.example.cmppokemon.data.remote.dto.PokemonEntryDto
import com.example.cmppokemon.data.remote.dto.PokemonListResponseDto
import com.example.cmppokemon.domain.model.Pokemon
import com.example.cmppokemon.domain.model.PokemonStat
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class PokemonService(private val client: HttpClient) {
    private val baseUrl = "https://pokeapi.co/api/v2"
    private val artworkUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork"

    suspend fun fetchPokemons(limit: Int): List<Pokemon> = coroutineScope {
        val response = client.get("$baseUrl/pokemon") {
            parameter("limit", limit)
        }.body<PokemonListResponseDto>()
        val semaphore = Semaphore(6)
        response.results.map { entry ->
            async {
                semaphore.withPermit {
                    val id = entry.idFromUrl()
                    fetchPokemonDetail(id).toDomain()
                }
            }
        }.awaitAll().sortedBy { it.id }
    }

    suspend fun fetchPokemonDetailModel(id: Int): Pokemon {
        return fetchPokemonDetail(id).toDomain()
    }

    private suspend fun fetchPokemonDetail(id: Int): PokemonDetailDto {
        return client.get("$baseUrl/pokemon/$id").body()
    }

    private fun PokemonEntryDto.idFromUrl(): Int {
        return url.trimEnd('/').split("/").last().toInt()
    }

    private fun PokemonDetailDto.toDomain(): Pokemon {
        val image = sprites.other?.home?.frontDefault
            ?: sprites.other?.officialArtwork?.frontDefault
            ?: sprites.frontDefault
            ?: "$artworkUrl/$id.png"

        return Pokemon(
            id = id,
            name = formatLabel(name),
            imageUrl = image,
            height = height,
            weight = weight,
            baseExperience = baseExperience ?: 0,
            types = types.map { formatLabel(it.type.name) },
            stats = stats.map { PokemonStat(formatLabel(it.stat.name), it.baseStat) },
            abilities = abilities.map { formatLabel(it.ability.name) }
        )
    }

    private fun formatLabel(value: String): String {
        return value.split("-", " ").filter { it.isNotBlank() }.joinToString(" ") {
            it.replaceFirstChar { letter -> letter.titlecaseChar().toString() }
        }
    }
}
