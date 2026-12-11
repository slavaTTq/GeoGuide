package com.example.geoguide.data.model

import com.google.gson.annotations.SerializedName

// Список покемонов (ответ от /pokemon?limit=50)
data class PokemonListResponse(
    @SerializedName("count") val count: Int,
    @SerializedName("next") val next: String?,
    @SerializedName("previous") val previous: String?,
    @SerializedName("results") val results: List<PokemonSummary>
)

data class PokemonSummary(
    @SerializedName("name") val name: String,
    @SerializedName("url") val url: String
)

// Детали покемона (ответ от /pokemon/{id})
data class PokemonDetail(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("height") val height: Int,
    @SerializedName("weight") val weight: Int,
    @SerializedName("sprites") val sprites: Sprites,
    @SerializedName("types") val types: List<TypeSlot>,
    @SerializedName("stats") val stats: List<Stat>
)

data class Sprites(
    @SerializedName("front_default") val frontDefault: String?,
    @SerializedName("other") val other: OtherSprites?
)

data class OtherSprites(
    @SerializedName("official-artwork") val officialArtwork: OfficialArtwork?
)

data class OfficialArtwork(
    @SerializedName("front_default") val frontDefault: String?
)

data class TypeSlot(
    @SerializedName("slot") val slot: Int,
    @SerializedName("type") val type: TypeInfo
)

data class TypeInfo(
    @SerializedName("name") val name: String,
    @SerializedName("url") val url: String
)

data class Stat(
    @SerializedName("base_stat") val baseStat: Int,
    @SerializedName("stat") val stat: StatInfo
)

data class StatInfo(
    @SerializedName("name") val name: String
)