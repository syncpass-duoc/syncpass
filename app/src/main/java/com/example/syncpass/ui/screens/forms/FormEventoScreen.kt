package com.example.syncpass.ui.screens.forms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncpass.ui.components.CampoTexto
import com.example.syncpass.ui.components.MapaOsm
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun FormEventoScreen(
    onGuardar: suspend (
        titulo: String, lugar: String, fechaHoraMillis: Long, maxCupos: Int,
        latitud: Double?, longitud: Double?
    ) -> Unit,
    onVolver: () -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var lugar by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var cupos by remember { mutableStateOf("") }
    var lat by remember { mutableStateOf<Double?>(null) }
    var lng by remember { mutableStateOf<Double?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TextButton(onClick = onVolver) { Text("← Eventos") }

            Text(
                text = "Crear evento",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            CampoTexto(titulo, { titulo = it; error = null }, "Título", "Taller: Excel básico", ImeAction.Next)
            CampoTexto(lugar, { lugar = it; error = null }, "Lugar", "Unidad Vecinal N°12", ImeAction.Next)
            CampoTexto(fecha, { fecha = it; error = null }, "Fecha", "15/12/2026", ImeAction.Next)
            CampoTexto(hora, { hora = it; error = null }, "Hora", "18:30", ImeAction.Next)
            CampoTexto(
                cupos, { cupos = it; error = null }, "Cupos máximos", "30", ImeAction.Done,
                tipoTeclado = KeyboardType.Number
            )

            Text(
                "Ubicación (toca el mapa para marcar el lugar)",
                color = MaterialTheme.colorScheme.onBackground
            )
            MapaOsm(
                modifier = Modifier.fillMaxWidth().height(260.dp),
                editable = true,
                onElegir = { a, b -> lat = a; lng = b }
            )
        }

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
        }

        Button(
            onClick = {
                val cuposNumero = cupos.toIntOrNull()
                val fechaHoraMillis = try {
                    val f = LocalDate.parse(fecha.trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    val h = LocalTime.parse(hora.trim(), DateTimeFormatter.ofPattern("HH:mm"))
                    f.atTime(h).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                } catch (e: DateTimeParseException) {
                    null
                }

                when {
                    titulo.isBlank() || lugar.isBlank() -> error = "Completa título y lugar"
                    lat == null || lng == null -> error = "Toca el mapa para marcar la ubicación del evento"
                    fechaHoraMillis == null -> error = "Fecha u hora inválida. Ejemplo: 15/12/2026 y 18:30"
                    cuposNumero == null || cuposNumero <= 0 -> error = "Los cupos deben ser un número mayor a 0"
                    guardando -> Unit
                    else -> {
                        guardando = true
                        scope.launch {
                            try {
                                onGuardar(titulo.trim(), lugar.trim(), fechaHoraMillis, cuposNumero, lat, lng)
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                error = e.message ?: "No se pudo crear el evento"
                            } finally {
                                guardando = false
                            }
                        }
                    }
                }
            },
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text(if (guardando) "Guardando..." else "Guardar evento", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}