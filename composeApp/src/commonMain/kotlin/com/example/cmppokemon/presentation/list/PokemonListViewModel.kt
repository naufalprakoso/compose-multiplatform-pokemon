package com.example.cmppokemon.presentation.list

import com.example.cmppokemon.domain.model.Pokemon
import com.example.cmppokemon.domain.usecase.GetPokemonListUseCase
import com.example.cmppokemon.presentation.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PokemonListViewModel(
    private val getPokemonList: GetPokemonListUseCase
) : BaseViewModel() {
    private val _state = MutableStateFlow(PokemonListState())
    val state: StateFlow<PokemonListState> = _state.asStateFlow()

    init {
        load(false)
    }

    fun refresh() {
        load(true)
    }

    fun onQueryChange(value: String) {
        _state.update {
            val updated = it.copy(query = value)
            updated.applyFilters()
        }
    }

    fun onTypeSelected(type: String?) {
        _state.update {
            val next = it.copy(selectedType = type)
            next.applyFilters()
        }
    }

    fun onSortChange(option: SortOption) {
        _state.update {
            val next = it.copy(sort = option)
            next.applyFilters()
        }
    }

    private fun load(force: Boolean) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching { getPokemonList(force) }
                .onSuccess { items ->
                    _state.update {
                        it.copy(
                            allItems = items,
                            availableTypes = extractTypes(items),
                            isLoading = false
                        ).applyFilters()
                    }
                }
                .onFailure { throwable ->
                    _state.update { it.copy(isLoading = false, error = throwable.message ?: "Terjadi kesalahan") }
                }
        }
    }

    private fun PokemonListState.applyFilters(): PokemonListState {
        val filteredByQuery = if (query.isBlank()) {
            allItems
        } else {
            allItems.filter { it.name.contains(query.trim(), ignoreCase = true) }
        }
        val filteredByType = selectedType?.let { type ->
            filteredByQuery.filter { pokemon -> pokemon.types.any { it.equals(type, true) } }
        } ?: filteredByQuery
        val sortedItems = when (sort) {
            SortOption.NumberAsc -> filteredByType.sortedBy { it.id }
            SortOption.NumberDesc -> filteredByType.sortedByDescending { it.id }
            SortOption.NameAsc -> filteredByType.sortedBy { it.name.lowercase() }
            SortOption.NameDesc -> filteredByType.sortedByDescending { it.name.lowercase() }
        }
        return copy(visibleItems = sortedItems)
    }

    private fun extractTypes(items: List<Pokemon>): List<String> {
        return items.flatMap { it.types }.map { normalizeType(it) }.distinct().sorted()
    }

    private fun normalizeType(value: String): String {
        return value.lowercase().replaceFirstChar { char -> char.titlecaseChar().toString() }
    }
}

data class PokemonListState(
    val allItems: List<Pokemon> = emptyList(),
    val visibleItems: List<Pokemon> = emptyList(),
    val availableTypes: List<String> = emptyList(),
    val query: String = "",
    val selectedType: String? = null,
    val sort: SortOption = SortOption.NumberAsc,
    val isLoading: Boolean = true,
    val error: String? = null
)

enum class SortOption {
    NumberAsc,
    NumberDesc,
    NameAsc,
    NameDesc
}
