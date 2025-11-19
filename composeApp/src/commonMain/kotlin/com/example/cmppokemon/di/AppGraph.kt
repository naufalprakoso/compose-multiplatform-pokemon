package com.example.cmppokemon.di

import com.example.cmppokemon.data.cache.PokemonCache
import com.example.cmppokemon.data.remote.PokemonService
import com.example.cmppokemon.data.repository.PokemonRepositoryImpl
import com.example.cmppokemon.database.PokemonDatabase
import com.example.cmppokemon.domain.repository.PokemonRepository
import com.example.cmppokemon.domain.usecase.GetPokemonDetailUseCase
import com.example.cmppokemon.domain.usecase.GetPokemonListUseCase
import com.example.cmppokemon.platform.DatabaseDriverFactory
import com.example.cmppokemon.platform.platformHttpClient
import com.example.cmppokemon.presentation.detail.PokemonDetailViewModel
import com.example.cmppokemon.presentation.list.PokemonListViewModel
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object AppGraph {
    private lateinit var databaseDriverFactory: DatabaseDriverFactory

    fun initialize(databaseDriverFactory: DatabaseDriverFactory) {
        this.databaseDriverFactory = databaseDriverFactory
    }

    private val database by lazy {
        PokemonDatabase(databaseDriverFactory.createDriver())
    }

    private val client by lazy {
        platformHttpClient {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
            install(Logging) {
                level = LogLevel.NONE
            }
        }
    }

    private val cache by lazy { PokemonCache(database) }
    private val repository: PokemonRepository by lazy { PokemonRepositoryImpl(PokemonService(client), cache) }
    private val listUseCase by lazy { GetPokemonListUseCase(repository) }
    private val detailUseCase by lazy { GetPokemonDetailUseCase(repository) }

    fun listViewModel(): PokemonListViewModel = PokemonListViewModel(listUseCase)

    fun detailViewModel(id: Int): PokemonDetailViewModel = PokemonDetailViewModel(detailUseCase, id)
}
