package com.example.syncpass.ui.screens.detalle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import java.time.ZoneId
import java.time.format.DateTimeFormatter

import com.example.syncpass.data.local.entity.EventoEntity
import java.time.Instant

import androidx.compose.ui.draw.clip
import com.example.syncpass.ui.components.MapaOsm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.syncpass.ui.components.MapaEventoView

@Composable
fun DetalleScreen(
    evento: EventoEntity,
    puedeTomarAsistencia: Boolean,
    puedeAsistir: Boolean,
    onVolver: () -> Unit,
    onTomarAsistencia: () -> Unit,
    onAsistir: () -> Unit
) {
    val fechaHora = Instant.ofEpochMilli(evento.fechaHoraMillis).atZone(ZoneId.systemDefault())
    val fecha = fechaHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm"))

    val progreso = if (evento.maxCupos > 0) {
        (evento.cantInscritos.toFloat() / evento.maxCupos).coerceIn(0f, 1f)
    } else {
        0f
    }
    var estaCerca by remember { mutableStateOf(false) }
    var distancia by remember { mutableStateOf<Float?>(null) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onVolver) { Text("← Eventos") }

        Text(
            text = evento.titulo,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DatoEvento("Fecha y hora", fecha)
                DatoEvento("Lugar", evento.lugar)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Inscritos", fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${evento.cantInscritos} de ${evento.maxCupos}", fontWeight = FontWeight.Bold
                    )
                }
                LinearProgressIndicator(
                    progress = { progreso },
                    modifier = Modifier.fillMaxWidth().height(12.dp)
                )
            }
        }

        if (evento.latitud != null && evento.longitud != null) {
            MapaEventoView(
                tituloEvento = evento.titulo,
                latitudEvento = evento.latitud,
                longitudEvento = evento.longitud,
                onUbicacionEvaluada = { cerca, metros ->
                    estaCerca = cerca
                    distancia = metros
                }
            )
            val d = distancia
            Text(
                when {
                    d == null -> "Obteniendo tu ubicación..."
                    estaCerca -> "Estás en la zona del evento"
                    else -> "Estás a ${d.toInt()} m del evento (máximo 150 m)"
                }
            )
        }

        Spacer(Modifier.weight(1f))

        if (puedeAsistir) {
            Button(
                onClick = onAsistir,
                enabled = estaCerca || evento.latitud == null,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("Asistir al evento", fontWeight = FontWeight.Bold)

            }
        }

        if (puedeTomarAsistencia) {
            Button(
                onClick = onTomarAsistencia,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("Tomar asistencia", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DatoEvento(titulo: String, valor: String) {
    Column {
        Text(titulo, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, fontWeight = FontWeight.Bold)
    }
}