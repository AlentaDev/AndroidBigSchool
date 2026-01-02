package com.alentadev.androidbigscool.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alentadev.androidbigscool.components.AppSearchBar
import com.alentadev.androidbigscool.components.CharacterListItem
import com.alentadev.androidbigscool.components.CharacterQuoteToast
import com.alentadev.androidbigscool.components.GenderFilterChips
import com.alentadev.androidbigscool.domain.model.Character
import com.alentadev.androidbigscool.domain.model.Gender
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
            Crossfade(
                targetState = when {
                    uiState.value.isLoading -> "loading"
                    uiState.value.errorMessage != null -> "error"
                    uiState.value.characters.isNotEmpty() -> "success"
                    else -> "empty"
                },
                label = "character_screen_state"
            ) { state ->
                when (state) {
                    "loading" -> LoadingState()
                    "error" -> ErrorState(
                        message = uiState.value.errorMessage!!,
                        onRetry = { viewModel.loadCharacters() }
                    )
                    "success" -> SuccessState(
                        characters = uiState.value.characters,
                        isLoadingMore = uiState.value.isLoadingMore,
                        searchQuery = uiState.value.searchQuery,
                        selectedGender = uiState.value.selectedGender,
                        onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
                        onGenderSelected = { viewModel.onGenderSelected(it) },
                        onLoadMore = { viewModel.loadMoreCharacters() }
                    )
                    else -> Text("No hay datos disponibles")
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
    selectedGender: Gender?,
    onSearchQueryChange: (String) -> Unit,
    onGenderSelected: (Gender?) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Estado para el personaje seleccionado
    var selectedCharacter by remember { mutableStateOf<Character?>(null) }

    // Estado del scroll para mantener la posición
    val listState = rememberLazyListState()

    // Filtrar personajes según búsqueda y género
    val filteredCharacters = remember(characters, searchQuery, selectedGender) {
        var result = characters

        // Aplicar filtro de género
        if (selectedGender != null) {
            result = result.filter { character ->
                character.gender == selectedGender
            }
        }

        // Aplicar filtro de búsqueda
        if (searchQuery.isNotBlank()) {
            val query = searchQuery.trim()
            result = result.filter { character ->
                character.name.contains(query, ignoreCase = true)
            }
        }

        result
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .animateContentSize(animationSpec = tween(300))
        ) {
            // Barra de búsqueda al principio
            AppSearchBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = "Buscar por nombre..."
            )

            // Chips de filtro por género
            GenderFilterChips(
                selectedGender = selectedGender,
                onGenderSelected = onGenderSelected
            )

            // Lista de personajes filtrados o mensaje de no resultados
            if (filteredCharacters.isEmpty()) {
                // Mensaje cuando no hay resultados
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    val message = when {
                        searchQuery.isNotBlank() -> "No se encontraron personajes con \"$searchQuery\""
                        selectedGender != null -> {
                            val genderText = when (selectedGender) {
                                Gender.MALE -> "hombres"
                                Gender.FEMALE -> "mujeres"
                                Gender.UNKNOWN -> "género desconocido"
                            }
                            if (isLoadingMore) {
                                "Buscando más $genderText..."
                            } else {
                                "No se encontraron personajes: $genderText"
                            }
                        }
                        else -> "No hay personajes disponibles"
                    }

                    Text(
                        text = message,
                        style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    state = listState,  // Mantener estado del scroll
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        count = filteredCharacters.size,
                        key = { index -> filteredCharacters[index].id }
                    ) { index ->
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
                            onClick = { selectedCharacter = character },
                            modifier = Modifier.animateItem()
                        )

                        // Detectar cuando estamos cerca del final de los personajes filtrados
                        // O cuando estamos cerca del final de todos los personajes cargados
                        val isNearEndOfFiltered = index >= filteredCharacters.size - 3
                        val isNearEndOfAll = characters.isNotEmpty() &&
                                           character.id >= characters[characters.size - 3].id

                        if ((isNearEndOfFiltered || isNearEndOfAll) && !isLoadingMore) {
                            LaunchedEffect(Unit) {
                                onLoadMore()
                            }
                        }
                    }

                    // Mostrar indicador de carga al final cuando está cargando más páginas
                    if (isLoadingMore) {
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

        // AnimatedVisibility para el Toast con frase aleatoria
        AnimatedVisibility(
            visible = selectedCharacter != null,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            selectedCharacter?.let { character ->
                CharacterQuoteToast(
                    character = character,
                    modifier = Modifier
                )
            }
        }

        // Cerrar Toast después de 3 segundos
        if (selectedCharacter != null) {
            LaunchedEffect(selectedCharacter) {
                kotlinx.coroutines.delay(3000)
                selectedCharacter = null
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
                    gender = Gender.MALE,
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
                    gender = Gender.FEMALE,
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
                    gender = Gender.MALE,
                    birthdate = null,
                    status = "Alive",
                    portraitUrl = "https://cdn.thesimpsonsapi.com/500/character/3.webp",
                    phrases = listOf("Ay, caramba!")
                )
            ),
            isLoadingMore = false,
            searchQuery = "",
            selectedGender = null,
            onSearchQueryChange = {},
            onGenderSelected = {},
            onLoadMore = {}
        )
    }
}

