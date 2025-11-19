package com.example.cmppokemon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.cmppokemon.di.AppGraph
import com.example.cmppokemon.platform.DatabaseDriverFactory
import com.example.cmppokemon.ui.PokemonApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppGraph.initialize(DatabaseDriverFactory(applicationContext))
        setContent {
            PokemonApp()
        }
    }
}
