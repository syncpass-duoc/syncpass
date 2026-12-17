package com.example.syncpass.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import com.example.syncpass.data.local.entity.EventoEntity
import com.example.syncpass.ui.components.EventoCard
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    titulo: String,
    eventos: List<EventoEntity>,
    puedeCrearEvento: Boolean,
    onCrearEvento: () -> Unit,
    onEventoClick: (Int) -> Unit,
    cargandoEventos: Boolean,
    errorEventos: String?,
    onReintentar: () -> Unit,
    onVerMiQr: (() -> Unit)? = null,
    onCerrarSesion: (() -> Unit)? = null
) {
    val zona = ZoneId.systemDefault()
    val hoy = LocalDate.now(zona)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        if (onCerrarSesion != null) {
            TextButton(onClick = onCerrarSesion, modifier = Modifier.align(Alignment.End)) {
                Text("Cerrar sesión")
            }
        }
        Text(
            text = titulo,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        if (puedeCrearEvento) {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onCrearEvento,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("Crear evento", fontWeight = FontWeight.Bold)
            }
        }

        if (onVerMiQr != null) {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onVerMiQr,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("Mi código QR", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(16.dp))

        if (cargandoEventos) {
            Text("Cargando eventos...", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
        }

        errorEventos?.let { mensaje ->
            Text(mensaje, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = onReintentar, enabled = !cargandoEventos) { Text("Reintentar") }
            Spacer(Modifier.height(12.dp))
        }

        if (!cargandoEventos && eventos.isEmpty() && errorEventos == null) {
            Text("Aún no hay eventos")
        }

        eventos.forEach { evento ->
            val fechaHora = Instant.ofEpochMilli(evento.fechaHoraMillis).atZone(zona)

            EventoCard(
                titulo = evento.titulo,
                lugar = evento.lugar,
                fecha = fechaHora.format(DateTimeFormatter.ofPattern("dd/MM")),
                hora = fechaHora.format(DateTimeFormatter.ofPattern("HH:mm")),
                cantInscritos = evento.cantInscritos,
                maxCupos = evento.maxCupos,
                esHoy = fechaHora.toLocalDate() == hoy,
                modifier = Modifier.clickable { onEventoClick(evento.id) }
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}
