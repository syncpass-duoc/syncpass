package com.example.syncpass.ui.screens.pendientes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncpass.data.local.entity.AsistenciaEntity
import com.example.syncpass.ui.theme.SyncpassTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import com.example.syncpass.ui.components.ChipEstado
@Composable
fun PendientesScreen(
    asistencias: List<AsistenciaEntity>,
    onSincronizar: () -> Unit
) {
    val zona = ZoneId.systemDefault()
    val pendientes = asistencias.count { !it.sincronizado }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Pendientes",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        if (pendientes > 0) {
            ChipEstado("$pendientes por enviar", MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.onTertiary)
        } else {
            ChipEstado("Pendiente", MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.onTertiary)
        }

        if (asistencias.isEmpty()) {
            Text(
                "Aún no hay asistencias registradas.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(asistencias) { asistencia ->
                val hora = Instant.ofEpochMilli(asistencia.timestampMillis)
                    .atZone(zona)
                    .format(DateTimeFormatter.ofPattern("dd/MM HH:mm:ss"))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(asistencia.codigoQr, fontWeight = FontWeight.Bold)
                            Text(
                                hora,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (asistencia.sincronizado) {
                            ChipEstado("$pendientes por enviar", MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.onTertiary)
                        } else {
                            ChipEstado("Pendiente", MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.onTertiary)
                        }
                    }
                }
            }
        }

        Button(
            onClick = onSincronizar,
            enabled = pendientes > 0,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp)
        ) { Text("Sincronizar ahora", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
    }
}

@Preview(showBackground = true)
@Composable
fun PendientesScreenPreview() {
    SyncpassTheme {
        PendientesScreen(
            asistencias = listOf(
                AsistenciaEntity(1, 1, "ASISTENTE-001", System.currentTimeMillis(), false),
                AsistenciaEntity(2, 1, "ASISTENTE-002", System.currentTimeMillis(), true)
            ),
            onSincronizar = {}
        )
    }
}