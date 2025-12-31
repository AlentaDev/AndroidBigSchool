package com.alentadev.androidbigscool.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(characters.size) { index ->
            val character = characters[index]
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
            if (index >= characters.size - 3 && !isLoadingMore) {
                LaunchedEffect(Unit) {
                    onLoadMore()
                }
            }
        }

        // Mostrar indicador de carga al final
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
            onLoadMore = {}
        )
    }
}

