package com.example.syncpass.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun EventoCard(
    titulo: String,
    lugar: String,
    fecha: String,
    hora: String,
    cantInscritos: Int,
    maxCupos: Int,
    esHoy: Boolean,
    modifier: Modifier = Modifier
) {
    val cuposDisponibles = (maxCupos - cantInscritos).coerceAtLeast(0)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            if (esHoy) {
                ChipEstado(
                    texto = "HOY",
                    fondo = MaterialTheme.colorScheme.secondaryContainer
                )
                Spacer(Modifier.height(8.dp))
            }

            Text(
                text = titulo,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "$lugar * $fecha * $hora",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = when (cuposDisponibles) {
                    0 -> "No hay cupos disponibles"
                    1 -> "1 cupo disponible"
                    else -> "$cuposDisponibles cupos disponibles"
                },
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}