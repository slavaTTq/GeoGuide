package com.example.geoguide.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.example.geoguide.data.local.AppDatabase
import com.example.geoguide.data.local.FavoritePokemon
import com.example.geoguide.data.model.PokemonDetail
import com.example.geoguide.data.model.PokemonListResponse
import com.example.geoguide.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PokemonRepository(context: Context) {
    private val apiService = RetrofitClient.apiService
    private val dao = AppDatabase.getDatabase(context).favoritePokemonDao()

    suspend fun getPokemonList(): Result<PokemonListResponse> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getPokemonList()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPokemonDetail(id: Int): Result<PokemonDetail> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getPokemonDetail(id)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getAllFavorites(): LiveData<List<FavoritePokemon>> = dao.getAllFavorites()

    suspend fun addFavorite(pokemon: FavoritePokemon) = withContext(Dispatchers.IO) {
        dao.insertFavorite(pokemon)
    }

    suspend fun removeFavorite(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteFavoriteById(id)
    }

    suspend fun isFavorite(id: Int): Boolean = withContext(Dispatchers.IO) {
        dao.isFavorite(id)
    }
}