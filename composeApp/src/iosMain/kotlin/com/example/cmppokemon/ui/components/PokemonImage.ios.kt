package com.example.cmppokemon.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import io.kamel.image.KamelImage
import io.kamel.image.asyncPainterResource

@Composable
actual fun PokemonImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier,
    contentScale: ContentScale,
    onLoading: @Composable () -> Unit,
    onError: @Composable () -> Unit
) {
    KamelImage(
        resource = asyncPainterResource(data = url),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        onLoading = { onLoading() },
        onFailure = { onError() }
    )
}
