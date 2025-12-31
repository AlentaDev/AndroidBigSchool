package com.alentadev.androidbigscool.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alentadev.androidbigscool.components.AppSearchBar
import com.alentadev.androidbigscool.components.CharacterListItem
import com.alentadev.androidbigscool.domain.model.Character
import com.alentadev.androidbigscool.presentation.state.CharacterUiEvent
import com.alentadev.androidbigscool.presentation.viewmodel.CharacterViewModel
import com.alentadev.androidbigscool.presentation.viewmodel.CharacterViewModelFactory
import com.alentadev.androidbigscool.ui.theme.AndroidBigSchoolTheme

@Composable
fun CharacterScreen(
    viewModelFactory: CharacterViewModelFactory,
    modifier: Modifier = Modifier
) {
    val viewModel: CharacterViewModel = viewModel(factory = viewModelFactory)
    val uiState = viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is CharacterUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.value.isLoading -> {
                    LoadingState()
                }
                uiState.value.errorMessage != null -> {
                    ErrorState(
                        message = uiState.value.errorMessage!!,
                        onRetry = { viewModel.loadCharacters() }
                    )
                }
                uiState.value.characters.isNotEmpty() -> {
                    SuccessState(
                        characters = uiState.value.characters,
                        isLoadingMore = uiState.value.isLoadingMore,
                        searchQuery = uiState.value.searchQuery,
                        onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
                        onLoadMore = { viewModel.loadMoreCharacters() }
                    )
                }
                else -> {
                    Text("No hay datos disponibles")
                }
            }
        }
    }
}

@Composable
private fun LoadingState() {
    CircularProgressIndicator()
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = message)
        Button(
            onClick = onRetry,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Reintentar")
        }
    }
}

@Composable
private fun SuccessState(
    characters: List<Character>,
    isLoadingMore: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Filtrar personajes según el query de búsqueda (solo por nombre)
    val filteredCharacters = remember(characters, searchQuery) {
        if (searchQuery.isBlank()) {
            characters
        } else {
            val query = searchQuery.trim()
            characters.filter { character ->
                character.name.contains(query, ignoreCase = true)
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Barra de búsqueda al principio
        AppSearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = "Buscar por nombre..."
        )

        // Lista de personajes filtrados
        if (filteredCharacters.isEmpty() && searchQuery.isNotBlank()) {
            // Mensaje cuando no hay resultados de búsqueda
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No se encontraron personajes con \"$searchQuery\"",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredCharacters.size) { index ->
                    val character = filteredCharacters[index]
                    val name = character.name
                    val role = character.occupation ?: "Sin ocupación"
                    val photoUrl = character.portraitUrl ?: ""
                    val catchPhrase = character.phrases.firstOrNull() ?: "Sin frases"

                    CharacterListItem(
                        name = name,
                        role = role,
                        photoUrl = photoUrl,
                        catchPhrase = catchPhrase,
                        affiliation = null,
                        onClick = {}
                    )

                    // Detectar cuando estamos cerca del final (últimos 3 items)
                    // Solo cargar más si no estamos filtrando
                    if (searchQuery.isBlank() &&
                        index >= characters.size - 3 &&
                        !isLoadingMore) {
                        LaunchedEffect(Unit) {
                            onLoadMore()
                        }
                    }
                }

                // Mostrar indicador de carga al final (solo si no estamos filtrando)
                if (isLoadingMore && searchQuery.isBlank()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CharacterScreenLoadingPreview() {
    AndroidBigSchoolTheme {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            LoadingState()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CharacterScreenErrorPreview() {
    AndroidBigSchoolTheme {
        ErrorState(
            message = "Sin conexión a internet",
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CharacterScreenSuccessPreview() {
    AndroidBigSchoolTheme {
        SuccessState(
            characters = listOf(
                Character(
                    id = 1,
                    name = "Homer Simpson",
                    occupation = "Inspector de Seguridad Nuclear",
                    age = 39,
                    gender = "Male",
                    birthdate = null,
                    status = "Alive",
                    portraitUrl = "https://cdn.thesimpsonsapi.com/500/character/1.webp",
                    phrases = listOf("D'oh!")
                ),
                Character(
                    id = 2,
                    name = "Marge Simpson",
                    occupation = "Ama de casa",
                    age = 36,
                    gender = "Female",
                    birthdate = null,
                    status = "Alive",
                    portraitUrl = "https://cdn.thesimpsonsapi.com/500/character/2.webp",
                    phrases = listOf("Hmmm...")
                ),
                Character(
                    id = 3,
                    name = "Bart Simpson",
                    occupation = "Estudiante",
                    age = 10,
                    gender = "Male",
                    birthdate = null,
                    status = "Alive",
                    portraitUrl = "https://cdn.thesimpsonsapi.com/500/character/3.webp",
                    phrases = listOf("Ay, caramba!")
                )
            ),
            isLoadingMore = false,
            searchQuery = "",
            onSearchQueryChange = {},
            onLoadMore = {}
        )
    }
}

