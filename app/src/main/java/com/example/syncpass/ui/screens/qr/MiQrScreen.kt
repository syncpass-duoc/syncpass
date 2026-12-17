package com.example.syncpass.ui.screens.qr

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder

const val PREFIJO_QR = "syncpass:usuario:"

@Composable
fun MiQrScreen(
    usuarioId: Long,
    nombre: String,
    eventoId: Int,
    tituloEvento: String,
    onVolver: () -> Unit
) {
    val contenido = "${PREFIJO_QR}${eventoId}:usuario:$usuarioId"

    val qr = remember(contenido) {
        BarcodeEncoder()
            .encodeBitmap(
                contenido,
                BarcodeFormat.QR_CODE,
                800,
                800
            )
            .asImageBitmap()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(
            onClick = onVolver,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Text("← Volver")
        }

        Text(
            text = "QR de asistencia",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = tituloEvento,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = nombre,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Image(
            bitmap = qr,
            contentDescription = "QR de $nombre para $tituloEvento",
            modifier = Modifier
                .size(300.dp)
                .background(Color.White)
                .padding(12.dp)
        )

        Text(
            text = "Muéstralo a quien toma la asistencia.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}