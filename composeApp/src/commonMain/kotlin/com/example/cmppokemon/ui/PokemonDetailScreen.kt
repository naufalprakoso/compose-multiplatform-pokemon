package com.example.cmppokemon.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.cmppokemon.domain.model.Pokemon
import com.example.cmppokemon.presentation.detail.PokemonDetailState
import com.example.cmppokemon.ui.components.PokemonImage
import com.example.cmppokemon.ui.components.PokemonScreenBackground
import com.example.cmppokemon.ui.theme.LocalAccentPalette
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToInt

@Composable
fun PokemonDetailScreen(stateFlow: StateFlow<PokemonDetailState>, onRefresh: () -> Unit, onBack: () -> Unit, placeholder: Pokemon? = null) {
    val state by stateFlow.collectAsState()
    val scroll = rememberScrollState()
    val contentPokemon = state.pokemon ?: placeholder
    PokemonScreenBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text(text = contentPokemon?.name ?: "Detail", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.weight(1f))
                if (state.error != null) {
                    TextButton(onClick = onRefresh) {
                        Text(text = "Try Again")
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(start = 20.dp, end = 20.dp, bottom = 24.dp)
            ) {
                contentPokemon?.let { pokemon ->
                    HeroSection(pokemon = pokemon)
                    Spacer(modifier = Modifier.height(18.dp))
                    StatsSection(pokemon = pokemon)
                    Spacer(modifier = Modifier.height(18.dp))
                    AbilitySection(pokemon = pokemon)
                }
            }
        }
        AnimatedVisibility(visible = state.isLoading, enter = fadeIn(), exit = fadeOut()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                androidx.compose.material3.CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun HeroSection(pokemon: Pokemon) {
    val accent = when {
        pokemon.types.any { it.contains("Fire", true) } -> LocalAccentPalette.current.fire
        pokemon.types.any { it.contains("Water", true) } -> LocalAccentPalette.current.water
        else -> LocalAccentPalette.current.grass
    }
    Surface(shape = MaterialTheme.shapes.extraLarge, tonalElevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.background(accent).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = "#${pokemon.id.toString().padStart(3, '0')}", color = Color.White, style = MaterialTheme.typography.labelLarge)
            Text(text = pokemon.name, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pokemon.types.forEach { type ->
                    Surface(color = Color.White.copy(alpha = 0.2f), shape = MaterialTheme.shapes.small) {
                        Text(text = type, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), color = Color.White)
                    }
                }
            }
            PokemonImage(
                url = pokemon.imageUrl,
                contentDescription = pokemon.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentScale = ContentScale.Fit,
                onLoading = {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        androidx.compose.material3.CircularProgressIndicator(color = Color.White, modifier = Modifier.padding(16.dp))
                    }
                },
                onError = {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "?", style = MaterialTheme.typography.displayLarge, color = Color.White.copy(alpha = 0.3f))
                    }
                }
            )
            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                val heightValue = (((pokemon.height / 10f) * 10).roundToInt() / 10f)
                val weightValue = (((pokemon.weight / 10f) * 10).roundToInt() / 10f)
                DetailBadge(title = "Height", value = "$heightValue m")
                DetailBadge(title = "Weight", value = "$weightValue kg")
                DetailBadge(title = "Exp", value = "${pokemon.baseExperience}")
            }
        }
    }
}

@Composable
private fun DetailBadge(title: String, value: String) {
    ElevatedCard {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun StatsSection(pokemon: Pokemon) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = "Stats", style = MaterialTheme.typography.titleMedium)
        pokemon.stats.forEach { stat ->
            val progress by animateFloatAsState(targetValue = (stat.value.coerceIn(0, 200)) / 200f, label = "statProgress")
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(text = stat.label)
                    Text(text = stat.value.toString(), fontWeight = FontWeight.SemiBold)
                }
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp), trackColor = MaterialTheme.colorScheme.surfaceVariant)
            }
        }
    }
}

@Composable
private fun AbilitySection(pokemon: Pokemon) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = "Abilities", style = MaterialTheme.typography.titleMedium)
        pokemon.abilities.chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                rowItems.forEach { ability ->
                    Surface(shape = MaterialTheme.shapes.medium, tonalElevation = 2.dp, modifier = Modifier.weight(1f, fill = true)) {
                        Text(text = ability, modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp), textAlign = TextAlign.Center)
                    }
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
