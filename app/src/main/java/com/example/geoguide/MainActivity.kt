package com.example.geoguide

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.geoguide.data.local.FavoritePokemon
import com.example.geoguide.data.model.PokemonSummary
import com.example.geoguide.ui.screens.PokemonDetailScreen
import com.example.geoguide.ui.theme.GeoGuideTheme
import com.example.geoguide.viewmodel.PokemonViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GeoGuideTheme {
                GeoGuideApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeoGuideApp() {
    val viewModel: PokemonViewModel = viewModel()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedScreen by remember { mutableStateOf("all") }
    var selectedPokemonId by remember { mutableStateOf<Int?>(null) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "Каталог покемонов",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge
                )
                HorizontalDivider()
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.List, contentDescription = null) },
                    label = { Text("Все покемоны") },
                    selected = selectedScreen == "all",
                    onClick = {
                        selectedScreen = "all"
                        selectedPokemonId = null
                        scope.launch { drawerState.close() }
                    }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                    label = { Text("Избранное") },
                    selected = selectedScreen == "favorites",
                    onClick = {
                        selectedScreen = "favorites"
                        selectedPokemonId = null
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Каталог покемонов") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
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
                    selectedPokemonId != null -> {
                        PokemonDetailScreen(
                            pokemonId = selectedPokemonId!!,
                            viewModel = viewModel,
                            onBackClick = { selectedPokemonId = null }
                        )
                    }
                    selectedScreen == "all" -> AllPokemonScreen(viewModel) { id ->
                        selectedPokemonId = id
                    }
                    selectedScreen == "favorites" -> FavoritesScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun AllPokemonScreen(viewModel: PokemonViewModel, onPokemonClick: (Int) -> Unit) {
    val pokemonList by viewModel.pokemonList.observeAsState(emptyList())
    val isLoading by viewModel.isLoading.observeAsState(false)
    val error by viewModel.error.observeAsState()
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            error != null -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Ошибка: $error")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { viewModel.loadPokemonList() }) {
                        Text("Повторить")
                    }
                }
            }
            else -> {
                PokemonList(pokemonList, viewModel, isLandscape, onPokemonClick)
            }
        }
    }
}

@Composable
fun FavoritesScreen(viewModel: PokemonViewModel) {
    val favorites by viewModel.favorites.observeAsState(emptyList())
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (favorites.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Список избранного пуст")
        }
    } else {
        if (isLandscape) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(favorites) { pokemon ->
                    FavoriteCard(pokemon, viewModel)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(favorites) { pokemon ->
                    FavoriteCard(pokemon, viewModel)
                }
            }
        }
    }
}

@Composable
fun PokemonList(
    pokemonList: List<PokemonSummary>,
    viewModel: PokemonViewModel,
    isLandscape: Boolean,
    onPokemonClick: (Int) -> Unit
) {
    if (isLandscape) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(pokemonList) { pokemon ->
                PokemonCard(pokemon, viewModel) { id -> onPokemonClick(id) }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(pokemonList) { pokemon ->
                PokemonCard(pokemon, viewModel) { id -> onPokemonClick(id) }
            }
        }
    }
}

@Composable
fun PokemonCard(
    pokemon: PokemonSummary,
    viewModel: PokemonViewModel,
    onClick: (Int) -> Unit
) {
    var isFavorite by remember { mutableStateOf(false) }

    LaunchedEffect(pokemon.url) {
        val pokemonId = pokemon.url.split("/").filter { it.isNotEmpty() }.lastOrNull()?.toIntOrNull()
        if (pokemonId != null) {
            isFavorite = viewModel.checkIfFavorite(pokemonId)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                val pokemonId = pokemon.url.split("/").filter { it.isNotEmpty() }.lastOrNull()?.toIntOrNull()
                if (pokemonId != null) onClick(pokemonId)
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val pokemonId = pokemon.url.split("/").filter { it.isNotEmpty() }.lastOrNull()
            val imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$pokemonId.png"

            AsyncImage(
                model = imageUrl,
                contentDescription = "Pokemon ${pokemon.name}",
                modifier = Modifier.size(80.dp)
            )

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pokemon.name.capitalize(Locale.current),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "ID: #$pokemonId",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            IconButton(onClick = {
                val id = pokemonId?.toIntOrNull()
                if (id != null) {
                    if (isFavorite) {
                        viewModel.removeFromFavorites(id)
                    } else {
                        viewModel.addToFavorites(
                            FavoritePokemon(
                                id = id,
                                name = pokemon.name,
                                imageUrl = imageUrl,
                                type = "unknown"
                            )
                        )
                    }
                    isFavorite = !isFavorite
                }
            }) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun FavoriteCard(pokemon: FavoritePokemon, viewModel: PokemonViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = pokemon.imageUrl,
                contentDescription = "Pokemon ${pokemon.name}",
                modifier = Modifier.size(80.dp)
            )

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pokemon.name.capitalize(Locale.current),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "ID: #${pokemon.id}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            IconButton(onClick = {
                viewModel.removeFromFavorites(pokemon.id)
            }) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Remove from favorites",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}