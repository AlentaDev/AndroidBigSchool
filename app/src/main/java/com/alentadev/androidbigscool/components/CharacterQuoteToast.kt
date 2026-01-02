package com.alentadev.androidbigscool.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.alentadev.androidbigscool.domain.model.Character

/**
 * Composable que muestra un toast personalizado con la imagen del personaje,
 * su nombre y una frase aleatoria de su listado de frases.
 *
 * @param character El personaje del cual mostrar la información
 * @param modifier Modificador externo
 */
@Composable
fun CharacterQuoteToast(
    character: Character,
    modifier: Modifier = Modifier
) {
    // Seleccionar una frase aleatoria cada vez que cambia el personaje
    val randomPhrase = remember(character.id) {
        character.phrases.randomOrNull()
    }

    Card(
        modifier = modifier
            .fillMaxWidth(0.9f)
            .padding(16.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Imagen del personaje (más grande)
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(character.portraitUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "Foto de ${character.name}",
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Nombre del personaje
            Text(
                text = character.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Frase aleatoria o mensaje genérico
            Text(
                text = if (randomPhrase != null) {
                    "\"$randomPhrase\""
                } else {
                    "Este personaje no tiene frases célebres"
                },
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = if (randomPhrase != null) FontStyle.Italic else FontStyle.Normal,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

