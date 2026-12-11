package com.example.geoguide.data.remote

import com.example.geoguide.data.model.PokemonDetail
import com.example.geoguide.data.model.PokemonListResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    // GET https://pokeapi.co/api/v2/pokemon?limit=50&offset=0
    @GET("pokemon")
    suspend fun getPokemonList(
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0
    ): PokemonListResponse

    // GET https://pokeapi.co/api/v2/pokemon/1
    @GET("pokemon/{id}")
    suspend fun getPokemonDetail(
        @Path("id") id: Int
    ): PokemonDetail

    // GET https://pokeapi.co/api/v2/pokemon/bulbasaur
    @GET("pokemon/{name}")
    suspend fun getPokemonByName(
        @Path("name") name: String
    ): PokemonDetail
}