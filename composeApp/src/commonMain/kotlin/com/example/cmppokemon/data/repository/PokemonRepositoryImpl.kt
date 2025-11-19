package com.example.cmppokemon.data.repository

import com.example.cmppokemon.data.cache.PokemonCache
import com.example.cmppokemon.data.remote.PokemonService
import com.example.cmppokemon.domain.model.Pokemon
import com.example.cmppokemon.domain.repository.PokemonRepository

class PokemonRepositoryImpl(
    private val service: PokemonService,
    private val cache: PokemonCache
) : PokemonRepository {
    override suspend fun getPokemons(forceRefresh: Boolean): List<Pokemon> {
        if (!forceRefresh) {
            val cached = cache.readList()
            if (cached != null && cache.isValid(cached)) {
                return cached.items
            }
        }
        val remote = service.fetchPokemons(151)
        cache.saveList(remote)
        remote.forEach { cache.saveDetail(it) }
        return remote
    }

    override suspend fun getPokemon(id: Int, forceRefresh: Boolean): Pokemon {
        if (!forceRefresh) {
            val cached = cache.readDetail(id)
            if (cached != null) return cached
        }
        val remote = service.fetchPokemonDetailModel(id)
        cache.saveDetail(remote)
        return remote
    }
}
