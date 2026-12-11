package com.example.geoguide.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.geoguide.data.model.PokemonDetail
import com.example.geoguide.viewmodel.PokemonViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailScreen(
    pokemonId: Int,
    viewModel: PokemonViewModel,
    onBackClick: () -> Unit
) {
    val pokemon by viewModel.selectedPokemon.observeAsState()
    val isLoading by viewModel.isLoading.observeAsState(false)

    LaunchedEffect(pokemonId) {
        viewModel.loadPokemonDetail(pokemonId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Детали покемона") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                pokemon == null -> {
                    Text(
                        "Не удалось загрузить данные",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    PokemonDetailContent(pokemon!!)
                }
            }
        }
    }
}

@Composable
fun PokemonDetailContent(pokemon: PokemonDetail) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = pokemon.sprites.other?.officialArtwork?.frontDefault
                ?: pokemon.sprites.frontDefault,
            contentDescription = pokemon.name,
            modifier = Modifier.size(200.dp)
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = pokemon.name.capitalize(Locale.current),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "ID: #${pokemon.id}",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Информация", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text("Рост: ${pokemon.height / 10.0} м")
                Text("Вес: ${pokemon.weight / 10.0} кг")
                Spacer(Modifier.height(8.dp))
                Text("Типы:")
                pokemon.types.forEach { typeSlot ->
                    Text("• ${typeSlot.type.name.capitalize(Locale.current)}")
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Характеристики", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                pokemon.stats.forEach { stat ->
                    Text("${stat.stat.name}: ${stat.baseStat}")
                }
            }
        }
    }
}