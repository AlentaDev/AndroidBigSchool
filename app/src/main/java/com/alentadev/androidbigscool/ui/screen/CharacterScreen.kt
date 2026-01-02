package com.alentadev.androidbigscool.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alentadev.androidbigscool.components.AppSearchBar
import com.alentadev.androidbigscool.components.CharacterListItem
import com.alentadev.androidbigscool.components.CharacterQuoteToast
import com.alentadev.androidbigscool.components.GenderFilterChips
import com.alentadev.androidbigscool.components.NoConnectionErrorCard
import com.alentadev.androidbigscool.components.NoResultsCard
import com.alentadev.androidbigscool.components.SimpsonsToolbar
import com.alentadev.androidbigscool.domain.model.Character as CharacterModel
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
    var filtersVisible by remember { mutableStateOf(true) }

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
        topBar = {
            SimpsonsToolbar(
                onSearchClick = { filtersVisible = !filtersVisible }
            )
        },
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
                    uiState.value.isLoading && uiState.value.characters.isEmpty() -> "loading"
                    uiState.value.characters.isNotEmpty() || (uiState.value.errorMessage != null && uiState.value.characters.isEmpty()) -> "success"
                    else -> "empty"
                },
                label = "character_screen_state"
            ) { state ->
                when (state) {
                    "loading" -> LoadingState()
                    "success" -> SuccessState(
                        characters = uiState.value.characters,
                        isLoadingMore = uiState.value.isLoadingMore,
                        searchQuery = uiState.value.searchQuery,
                        selectedGender = uiState.value.selectedGender,
                        onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
                        onGenderSelected = { viewModel.onGenderSelected(it) },
                        onLoadMore = { viewModel.loadMoreCharacters() },
                        errorMessage = uiState.value.errorMessage,
                        onRetry = {
                            if (uiState.value.characters.isEmpty()) {
                                viewModel.loadCharacters()
                            } else {
                                viewModel.retryLoadMore()
                            }
                        },
                        filtersVisible = filtersVisible,
                        onFiltersVisibilityChange = { filtersVisible = it }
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
private fun SuccessState(
    characters: List<CharacterModel>,
    isLoadingMore: Boolean,
    searchQuery: String,
    selectedGender: Gender?,
    onSearchQueryChange: (String) -> Unit,
    onGenderSelected: (Gender?) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    filtersVisible: Boolean = true,
    onFiltersVisibilityChange: (Boolean) -> Unit = {}
) {
    var selectedCharacter by remember { mutableStateOf<CharacterModel?>(null) }
    val listState = rememberLazyListState()

    // Variable para trackear el último índice conocido
    var lastKnownIndex by remember { mutableIntStateOf(0) }

    // Detectar dirección del scroll
    LaunchedEffect(listState) {
        snapshotFlow {
            listState.isScrollInProgress to listState.firstVisibleItemIndex
        }.collect { (isScrolling, currentIndex) ->
            if (!isScrolling) return@collect

            // Detectar dirección comparando índices
            when {
                // Scrolling hacia abajo (índice aumenta)
                currentIndex > lastKnownIndex && filtersVisible -> {
                    onFiltersVisibilityChange(false)
                }
                // Scrolling hacia arriba (índice disminuye)
                currentIndex < lastKnownIndex && !filtersVisible -> {
                    onFiltersVisibilityChange(true)
                }
                // Si llegamos al top (índice 0), siempre mostrar
                currentIndex == 0 && !filtersVisible -> {
                    onFiltersVisibilityChange(true)
                }
            }

            lastKnownIndex = currentIndex
        }
    }

    val filteredCharacters = remember(characters, searchQuery, selectedGender) {
        var result = characters

        if (selectedGender != null) {
            result = result.filter { it.gender == selectedGender }
        }

        if (searchQuery.isNotBlank()) {
            val query = searchQuery.trim()
            result = result.filter { it.name.contains(query, ignoreCase = true) }
        }

        result
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Filtros con animación de visibilidad
            AnimatedVisibility(
                visible = filtersVisible,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
            ) {
                Column(
                    modifier = Modifier.animateContentSize(animationSpec = tween(300))
                ) {
                    AppSearchBar(
                        query = searchQuery,
                        onQueryChange = onSearchQueryChange,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        placeholder = "Buscar por nombre..."
                    )

                    GenderFilterChips(
                        selectedGender = selectedGender,
                        onGenderSelected = onGenderSelected
                    )
                }
            }

            // Si hay personajes filtrados o hay error inicial, mostrar la lista
            if (filteredCharacters.isNotEmpty() || (errorMessage != null && searchQuery.isBlank() && selectedGender == null)) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Si no hay personajes pero hay error inicial, mostrar el card al inicio
                    if (filteredCharacters.isEmpty() && errorMessage != null) {
                        item {
                            NoConnectionErrorCard(
                                onRetry = onRetry
                            )
                        }
                    }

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

                        val isNearEndOfFiltered = index >= filteredCharacters.size - 3
                        val isNearEndOfAll = characters.isNotEmpty() &&
                                           character.id >= characters[characters.size - 3].id

                        if ((isNearEndOfFiltered || isNearEndOfAll) && !isLoadingMore) {
                            LaunchedEffect(Unit) {
                                onLoadMore()
                            }
                        }
                    }

                    // Mostrar card de error al final si hay personajes y hay error durante paginación
                    if (filteredCharacters.isNotEmpty() && errorMessage != null) {
                        item {
                            NoConnectionErrorCard(
                                onRetry = onRetry
                            )
                        }
                    }

                    if (isLoadingMore && errorMessage == null) {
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
            } else if (filteredCharacters.isEmpty()) {
                // Mostrar card bonito cuando hay búsqueda o filtro activo sin resultados
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    NoResultsCard(
                        onClearSearch = {
                            onSearchQueryChange("")
                            onGenderSelected(null)
                        },
                        searchQuery = searchQuery
                    )
                }
            }
        }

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
private fun CharacterScreenSuccessPreview() {
    AndroidBigSchoolTheme {
        SuccessState(
            characters = listOf(
                CharacterModel(
                    id = 1,
                    name = "Homer Simpson",
                    occupation = "Inspector de Seguridad Nuclear",
                    age = 39,
                    gender = Gender.MALE,
                    birthdate = null,
                    status = "Alive",
                    portraitUrl = "https://cdn.thesimpsonsapi.com/500/character/1.webp",
                    phrases = listOf("D'oh!")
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

