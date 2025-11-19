package com.example.cmppokemon.presentation.detail

import com.example.cmppokemon.domain.model.Pokemon
import com.example.cmppokemon.domain.usecase.GetPokemonDetailUseCase
import com.example.cmppokemon.presentation.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PokemonDetailViewModel(
    private val getPokemonDetail: GetPokemonDetailUseCase,
    private val pokemonId: Int
) : BaseViewModel() {
    private val _state = MutableStateFlow(PokemonDetailState())
    val state: StateFlow<PokemonDetailState> = _state.asStateFlow()

    init {
        load(false)
    }

    fun refresh() {
        load(true)
    }

    private fun load(force: Boolean) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching { getPokemonDetail(pokemonId, force) }
                .onSuccess { pokemon ->
                    _state.update { it.copy(isLoading = false, pokemon = pokemon) }
                }
                .onFailure { throwable ->
                    _state.update { it.copy(isLoading = false, error = throwable.message ?: "Terjadi kesalahan") }
                }
        }
    }
}

data class PokemonDetailState(
    val pokemon: Pokemon? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)
