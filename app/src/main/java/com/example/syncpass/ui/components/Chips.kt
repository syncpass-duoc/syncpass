package com.example.syncpass.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ChipEstado(
    texto: String,
    fondo: Color,
    contenido: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    modifier: Modifier = Modifier
) {
    Text(
        text = texto,
        color = contenido,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .background(fondo, RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}
/*
@Composable
fun ChipConexion(sinConexion: Boolean, pendientes: Int, modifier: Modifier = Modifier) {
    if (sinConexion) {
        ChipEstado("Sin conexion $pendientes pendientes", Color(0xFFFBBF24), modifier)
    } else {
        ChipEstado("En linea todo sincronizado", Color(0xFF86EFAC), modifier)
    }

 */