package com.alentadev.androidbigscool.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alentadev.androidbigscool.ui.theme.AndroidBigSchoolTheme

/**
 * Toolbar personalizada con el estilo de Los Simpson.
 * Fondo azul cielo y texto blanco.
 */
@Composable
fun SimpsonsToolbar(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(Color(0xFF87CEEB)), // Azul cielo tipo Simpson
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Los Simpson",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SimpsonsToolbarPreview() {
    AndroidBigSchoolTheme {
        SimpsonsToolbar()
    }
}

