package com.alentadev.androidbigscool.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Componente de barra de búsqueda reutilizable con estilo de "píldora".
 *
 * @param query El texto actual que se muestra en la barra.
 * @param onQueryChange Callback que se ejecuta cuando el texto cambia.
 * @param modifier Modificador para ajustar diseño externo (márgenes, ancho).
 * @param placeholder El texto de ayuda que aparece cuando está vacío.
 * @param onSearchAction Callback que se ejecuta al pulsar el botón de buscar en el teclado.
 */
@Composable
fun AppSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Buscar en Springfield...",
    onSearchAction: () -> Unit = {}
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .heightIn(min = 56.dp),

        // Forma completamente redondeada (Píldora)
        shape = CircleShape,

        // Configuración de colores para quitar la línea inferior (underline)
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = Color.Transparent, // Quita la línea sin foco
        ),

        // Icono de la lupa a la izquierda
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Buscar",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },

        // Texto de ayuda
        placeholder = {
            Text(
                text = placeholder,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },

        // Configuración del teclado
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = {
                onSearchAction()
                // Opcional: Ocultar teclado aquí si se desea
            }
        )
    )
}

// --- Preview para ver cómo queda ---
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun AppSearchBarPreview() {
    var searchText: String by remember { mutableStateOf("") }
    AppSearchBar(
        query = searchText,
        onQueryChange = {},
        modifier = Modifier.padding(16.dp)
    )
}
