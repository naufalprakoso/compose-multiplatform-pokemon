package com.example.cmppokemon.domain.usecase

import com.example.cmppokemon.domain.model.Pokemon
import com.example.cmppokemon.domain.repository.PokemonRepository

class GetPokemonListUseCase(private val repository: PokemonRepository) {
    suspend operator fun invoke(forceRefresh: Boolean): List<Pokemon> {
        return repository.getPokemons(forceRefresh)
    }
}
