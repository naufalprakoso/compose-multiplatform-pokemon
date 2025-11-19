package com.example.cmppokemon.domain.usecase

import com.example.cmppokemon.domain.model.Pokemon
import com.example.cmppokemon.domain.repository.PokemonRepository

class GetPokemonDetailUseCase(private val repository: PokemonRepository) {
    suspend operator fun invoke(id: Int, forceRefresh: Boolean): Pokemon {
        return repository.getPokemon(id, forceRefresh)
    }
}
