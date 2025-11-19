package com.example.cmppokemon.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.with
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.cmppokemon.di.AppGraph
import com.example.cmppokemon.domain.model.Pokemon
import com.example.cmppokemon.ui.theme.PokemonTheme

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun PokemonApp() {
    PokemonTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            var selected by remember { mutableStateOf<Pokemon?>(null) }
            AnimatedContent(
                targetState = selected,
                transitionSpec = {
                    if (targetState == null) {
                        slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(600)) + fadeIn() with
                            slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(600)) + fadeOut()
                    } else {
                        slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(600)) + fadeIn() with
                            slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(600)) + fadeOut()
                    }
                },
                label = "navigation"
            ) { focus ->
                Box(modifier = Modifier.fillMaxSize()) {
                    if (focus == null) {
                        PokemonListRoute(onSelect = { selected = it })
                    } else {
                        PokemonDetailRoute(pokemon = focus, onBack = { selected = null })
                    }
                }
            }
        }
    }
}

@Composable
private fun PokemonListRoute(onSelect: (Pokemon) -> Unit) {
    val viewModel = remember { AppGraph.listViewModel() }
    DisposableEffect(Unit) {
        onDispose { viewModel.clear() }
    }
    PokemonListScreen(stateFlow = viewModel.state, onSearch = viewModel::onQueryChange, onTypeFilter = viewModel::onTypeSelected, onSortChange = viewModel::onSortChange, onSelect = onSelect, onRefresh = viewModel::refresh)
}

@Composable
private fun PokemonDetailRoute(pokemon: Pokemon, onBack: () -> Unit) {
    val viewModel = remember(pokemon.id) { AppGraph.detailViewModel(pokemon.id) }
    DisposableEffect(pokemon.id) {
        onDispose { viewModel.clear() }
    }
    PokemonDetailScreen(stateFlow = viewModel.state, onRefresh = viewModel::refresh, onBack = onBack, placeholder = pokemon)
}
