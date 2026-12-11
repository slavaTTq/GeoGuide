package com.example.geoguide.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.geoguide.data.local.FavoritePokemon
import com.example.geoguide.data.model.PokemonDetail
import com.example.geoguide.data.model.PokemonSummary
import com.example.geoguide.data.repository.PokemonRepository
import kotlinx.coroutines.launch

class PokemonViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PokemonRepository(application)

    private val _pokemonList = MutableLiveData<List<PokemonSummary>>()
    val pokemonList: LiveData<List<PokemonSummary>> = _pokemonList

    private val _selectedPokemon = MutableLiveData<PokemonDetail?>()
    val selectedPokemon: LiveData<PokemonDetail?> = _selectedPokemon

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    val favorites: LiveData<List<FavoritePokemon>> = repository.getAllFavorites()

    init {
        loadPokemonList()
    }

    fun loadPokemonList() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.getPokemonList()

            result.onSuccess { response ->
                _pokemonList.value = response.results
            }.onFailure { exception ->
                _error.value = exception.message ?: "Неизвестная ошибка"
            }

            _isLoading.value = false
        }
    }

    fun loadPokemonDetail(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.getPokemonDetail(id)

            result.onSuccess { pokemon ->
                _selectedPokemon.value = pokemon
            }.onFailure { exception ->
                _error.value = exception.message ?: "Неизвестная ошибка"
            }

            _isLoading.value = false
        }
    }

    fun addToFavorites(pokemon: FavoritePokemon) {
        viewModelScope.launch {
            repository.addFavorite(pokemon)
        }
    }

    fun removeFromFavorites(id: Int) {
        viewModelScope.launch {
            repository.removeFavorite(id)
        }
    }

    suspend fun checkIfFavorite(id: Int): Boolean {
        return repository.isFavorite(id)
    }
}