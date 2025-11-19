package com.example.cmppokemon.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PokemonListResponseDto(
    val results: List<PokemonEntryDto>
)

@Serializable
data class PokemonEntryDto(
    val name: String,
    val url: String
)

@Serializable
data class PokemonDetailDto(
    val id: Int,
    val name: String,
    @SerialName("base_experience") val baseExperience: Int? = 0,
    val height: Int,
    val weight: Int,
    val abilities: List<AbilitySlotDto>,
    val types: List<TypeSlotDto>,
    val stats: List<StatSlotDto>,
    val sprites: SpritesDto
)

@Serializable
data class AbilitySlotDto(
    val ability: NamedResourceDto
)

@Serializable
data class TypeSlotDto(
    val type: NamedResourceDto
)

@Serializable
data class StatSlotDto(
    @SerialName("base_stat") val baseStat: Int,
    val stat: NamedResourceDto
)

@Serializable
data class NamedResourceDto(
    val name: String,
    val url: String
)

@Serializable
data class SpritesDto(
    @SerialName("front_default") val frontDefault: String? = null,
    val other: OtherSpritesDto? = null
)

@Serializable
data class OtherSpritesDto(
    val home: HomeSpritesDto? = null,
    @SerialName("official-artwork") val officialArtwork: OfficialArtworkDto? = null
)

@Serializable
data class HomeSpritesDto(
    @SerialName("front_default") val frontDefault: String? = null
)

@Serializable
data class OfficialArtworkDto(
    @SerialName("front_default") val frontDefault: String? = null
)
