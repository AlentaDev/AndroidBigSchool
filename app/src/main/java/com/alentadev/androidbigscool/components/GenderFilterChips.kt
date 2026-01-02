package com.alentadev.androidbigscool.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alentadev.androidbigscool.domain.model.Gender

/**
 * Composable que muestra chips de filtrado por género.
 *
 * @param selectedGender El género seleccionado actualmente (null para "Todos")
 * @param onGenderSelected Callback que se ejecuta cuando se selecciona un género
 * @param modifier Modificador externo
 */
@Composable
fun GenderFilterChips(
    selectedGender: Gender?,
    onGenderSelected: (Gender?) -> Unit,
    modifier: Modifier = Modifier
) {
    // Color Simpson (amarillo)
    val simpsonYellow = Color(0xFFFDD835)

    Row(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Chip "Todos"
        GenderChip(
            label = "Todos",
            isSelected = selectedGender == null,
            onClick = { onGenderSelected(null) },
            selectedColor = simpsonYellow
        )

        // Chip "Hombre"
        GenderChip(
            label = "Hombre",
            isSelected = selectedGender == Gender.MALE,
            onClick = { onGenderSelected(Gender.MALE) },
            selectedColor = simpsonYellow
        )

        // Chip "Mujer"
        GenderChip(
            label = "Mujer",
            isSelected = selectedGender == Gender.FEMALE,
            onClick = { onGenderSelected(Gender.FEMALE) },
            selectedColor = simpsonYellow
        )

        // Chip "Desconocido"
        GenderChip(
            label = "Desconocido",
            isSelected = selectedGender == Gender.UNKNOWN,
            onClick = { onGenderSelected(Gender.UNKNOWN) },
            selectedColor = simpsonYellow
        )
    }
}

/**
 * Chip individual de filtro.
 *
 * @param label El texto del chip
 * @param isSelected Si está seleccionado
 * @param onClick Callback al hacer click
 * @param selectedColor Color cuando está seleccionado
 */
@Composable
private fun GenderChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    selectedColor: Color = Color(0xFFFDD835)
) {
    // Fondo: amarillo si está seleccionado, blanco de las surface si no
    val backgroundColor = if (isSelected) {
        selectedColor
    } else {
        MaterialTheme.colorScheme.surface
    }

    // Elevación: más reducida que las cards cuando está seleccionada
    val elevation = if (isSelected) 8.dp else 0.dp

    val textColor = Color.Black

    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        color = backgroundColor,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = elevation
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}

