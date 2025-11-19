package com.example.cmppokemon.domain.repository

import com.example.cmppokemon.domain.model.Pokemon

interface PokemonRepository {
    suspend fun getPokemons(forceRefresh: Boolean = false): List<Pokemon>
    suspend fun getPokemon(id: Int, forceRefresh: Boolean = false): Pokemon
}
