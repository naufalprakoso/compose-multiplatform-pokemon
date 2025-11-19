package com.example.cmppokemon

import androidx.compose.ui.window.ComposeUIViewController
import com.example.cmppokemon.di.AppGraph
import com.example.cmppokemon.platform.DatabaseDriverFactory
import com.example.cmppokemon.ui.PokemonApp
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    AppGraph.initialize(DatabaseDriverFactory())
    return ComposeUIViewController { PokemonApp() }
}
