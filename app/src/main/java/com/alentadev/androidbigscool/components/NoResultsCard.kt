package com.alentadev.androidbigscool.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alentadev.androidbigscool.ui.theme.AndroidBigSchoolTheme

/**
 * Componente que muestra un mensaje cuando no se encuentran resultados al buscar/filtrar.
 *
 * @param searchQuery La búsqueda actual que no arrojó resultados
 * @param onClearSearch Callback al presionar el botón de limpiar búsqueda
 * @param modifier Modificador externo
 */
@Composable
fun NoResultsCard(
    onClearSearch: () -> Unit,
    modifier: Modifier = Modifier,
    searchQuery: String = ""
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
            Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icono de búsqueda personalizado
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFF3E0)) // Naranja muy suave
                    .drawBehind {
                        val centerX = size.width / 2
                        val centerY = size.height / 2

                        // Círculo de la lupa
                        drawCircle(
                            color = Color(0xFFFF9800), // Naranja
                            radius = 20f,
                            center = Offset(centerX - 5f, centerY - 5f),
                            style = Stroke(width = 3f)
                        )

                        // Mango de la lupa
                        drawLine(
                            color = Color(0xFFFF9800),
                            start = Offset(centerX + 10f, centerY + 10f),
                            end = Offset(centerX + 20f, centerY + 20f),
                            strokeWidth = 3f
                        )
                    }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Título
            Text(
                text = "¡Ay Caramba!",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Descripción
            Text(
                text = if (searchQuery.isNotBlank()) {
                    "Parece que nadie de Springfield coincide con tu búsqueda. Prueba con otros filtros, ¡no te rindas!"
                } else {
                    "No hay personajes que coincidan con los filtros seleccionados. ¡Prueba con otros filtros!"
                },
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = Color(0xFF666666),
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Botón de limpiar búsqueda
            Button(
                onClick = onClearSearch,
                modifier = Modifier.height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFDD835) // Amarillo Simpson
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text(
                    text = "Limpiar búsqueda",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color.Black
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NoResultsCardPreview() {
    AndroidBigSchoolTheme {
        Column {
            NoResultsCard(
                onClearSearch = {},
                searchQuery = "Homer"
            )

            Spacer(modifier = Modifier.height(16.dp))

            NoResultsCard(
                onClearSearch = {},
                searchQuery = ""
            )
        }
    }
}

