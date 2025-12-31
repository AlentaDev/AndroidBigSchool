package com.alentadev.androidbigscool

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alentadev.androidbigscool.components.AppSearchBar
import com.alentadev.androidbigscool.components.CharacterListItem
import com.alentadev.androidbigscool.ui.theme.AndroidBigSchoolTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidBigSchoolTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HomeScreen(Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        var myQuery: String by remember { mutableStateOf("") }
        AppSearchBar(query = myQuery, onQueryChange = { newQuery ->
            myQuery = newQuery
        })

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                CharacterListItem(
                    name = "Homer Simpson",
                    role = "Inspector de seguridad nuclear amante de las rosquillas.",
                    catchPhrase = "D'oh!",
                    photoUrl = "https://cdn.thesimpsonsapi.com/500/character/1.webp",
                    affiliation = "NUCLEAR",
                    onClick = {}
                )
            }
            item {
                CharacterListItem(
                    name = "Lisa Simpson",
                    role = "Estudiante brillante y saxofonista.",
                    catchPhrase = "No como carne de animal.",
                    photoUrl = "https://cdn.thesimpsonsapi.com/500/character/4.webp",
                    affiliation = "ALUMNO",
                    onClick = {}
                )
            }
        }
    }
}