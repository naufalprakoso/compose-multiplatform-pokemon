package com.example.cmppokemon.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Pokemon(
    val id: Int,
    val name: String,
    val imageUrl: String,
    val height: Int,
    val weight: Int,
    val baseExperience: Int,
    val types: List<String>,
    val stats: List<PokemonStat>,
    val abilities: List<String>
)

@Serializable
data class PokemonStat(
    val label: String,
    val value: Int
)
