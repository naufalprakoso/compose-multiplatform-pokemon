package com.example.cmppokemon.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.cmppokemon.domain.model.Pokemon
import com.example.cmppokemon.presentation.list.PokemonListState
import com.example.cmppokemon.presentation.list.SortOption
import com.example.cmppokemon.ui.components.PokemonImage
import com.example.cmppokemon.ui.components.PokemonScreenBackground
import com.example.cmppokemon.ui.theme.LocalAccentPalette
import kotlinx.coroutines.flow.StateFlow

@Composable
fun PokemonListScreen(
    stateFlow: StateFlow<PokemonListState>,
    onSearch: (String) -> Unit,
    onTypeFilter: (String?) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onSelect: (Pokemon) -> Unit,
    onRefresh: () -> Unit
) {
    val state by stateFlow.collectAsState()
    PokemonScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 48.dp, start = 20.dp, end = 20.dp, bottom = 16.dp)
        ) {
            ListHeader()
            Spacer(modifier = Modifier.height(12.dp))
            SearchBar(value = state.query, onValueChange = onSearch)
            Spacer(modifier = Modifier.height(16.dp))
            FilterSection(state = state, onTypeFilter = onTypeFilter, onSortChange = onSortChange, onReset = {
                onTypeFilter(null)
                onSearch("")
            })
            Spacer(modifier = Modifier.height(12.dp))
            AnimatedVisibility(visible = state.error != null) {
                ErrorBanner(message = state.error.orEmpty(), onRetry = onRefresh)
            }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (state.isLoading && state.visibleItems.isEmpty()) {
                    CircularProgressIndicator()
                } else {
                    LazyVerticalGrid(
                        modifier = Modifier.fillMaxSize(),
                        columns = GridCells.Adaptive(160.dp),
                        contentPadding = PaddingValues(bottom = 92.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.visibleItems) { pokemon ->
                            PokemonCard(pokemon = pokemon, onSelect = { onSelect(pokemon) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ListHeader() {
    Column {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = "Discover Pokemon", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
            Text(text = "Explore your favorite legendary creatures", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun SearchBar(value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        leadingIcon = {
            Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
        },
        placeholder = {
            Text(text = "Search Pokemon")
        },
        singleLine = true
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterSection(state: PokemonListState, onTypeFilter: (String?) -> Unit, onSortChange: (SortOption) -> Unit, onReset: () -> Unit) {
    var showDialog by remember { mutableStateOf(false) }

    // Filter Button
    OutlinedButton(
        onClick = { showDialog = true },
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(imageVector = Icons.Rounded.FilterAlt, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "Filters & Sort")
        Spacer(modifier = Modifier.weight(1f))
        if (state.selectedType != null) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.size(20.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "1",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }

    // Filter Dialog
    if (showDialog) {
        Dialog(onDismissRequest = { showDialog = false }) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Filters & Sort",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (state.selectedType != null || state.query.isNotBlank()) {
                            TextButton(onClick = {
                                onReset()
                                showDialog = false
                            }) {
                                Text(text = "Reset All")
                            }
                        }
                    }

                    // Pokemon Type Filter
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Pokemon Type",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            maxItemsInEachRow = 3,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.availableTypes.forEach { type ->
                                FilterChip(
                                    selected = state.selectedType == type,
                                    onClick = {
                                        onTypeFilter(if (state.selectedType == type) null else type)
                                    },
                                    label = { Text(type) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            }
                        }
                    }

                    // Sort Options
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Sort By",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SortChip(option = SortOption.NumberAsc, current = state.sort, onClick = onSortChange, label = "Number ↑")
                            SortChip(option = SortOption.NumberDesc, current = state.sort, onClick = onSortChange, label = "Number ↓")
                            SortChip(option = SortOption.NameAsc, current = state.sort, onClick = onSortChange, label = "Name A-Z")
                            SortChip(option = SortOption.NameDesc, current = state.sort, onClick = onSortChange, label = "Name Z-A")
                        }
                    }

                    // Apply Button
                    Button(
                        onClick = { showDialog = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Apply Filters")
                    }
                }
            }
        }
    }
}

@Composable
private fun SortChip(option: SortOption, current: SortOption, onClick: (SortOption) -> Unit, label: String) {
    AssistChip(
        onClick = { onClick(option) },
        label = { Text(text = label) },
        modifier = Modifier.fillMaxWidth(),
        leadingIcon = if (current == option) {
            {
                val pulse by animateFloatAsState(targetValue = if (current == option) 1f else 0f, label = "sortPulse")
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = pulse))
                )
            }
        } else null,
        colors = AssistChipDefaults.assistChipColors(
            containerColor = if (current == option) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            labelColor = if (current == option) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}

@Composable
private fun PokemonCard(pokemon: Pokemon, onSelect: () -> Unit) {
    val accentPalette = LocalAccentPalette.current
    val accent = remember(pokemon.types, accentPalette) {
        when {
            pokemon.types.any { it.contains("Fire", true) } -> accentPalette.fire
            pokemon.types.any { it.contains("Water", true) } -> accentPalette.water
            else -> accentPalette.grass
        }
    }
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
    ) {
        Box(
            modifier = Modifier
                .background(accent)
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "#${pokemon.id.toString().padStart(3, '0')}", style = MaterialTheme.typography.labelMedium, color = Color.White)
                Text(text = pokemon.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pokemon.types.take(2).forEach { type ->
                        Surface(color = Color.White.copy(alpha = 0.25f), shape = MaterialTheme.shapes.small) {
                            Text(text = type, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), color = Color.White, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                PokemonImage(
                    url = pokemon.imageUrl,
                    contentDescription = pokemon.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentScale = ContentScale.Fit,
                    onLoading = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(32.dp))
                        }
                    },
                    onError = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = "?", style = MaterialTheme.typography.displayLarge, color = Color.White.copy(alpha = 0.3f))
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ErrorBanner(message: String, onRetry: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = message, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onErrorContainer)
            TextButton(onClick = onRetry) {
                Text(text = "Try Again")
            }
        }
    }
}
