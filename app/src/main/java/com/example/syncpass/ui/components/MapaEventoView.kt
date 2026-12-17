package com.example.syncpass.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@SuppressLint("MissingPermission")
@Composable
fun MapaEventoView(
    tituloEvento: String,
    latitudEvento: Double,
    longitudEvento: Double,
    radioPermitidoMetros: Float = 150f,
    onUbicacionEvaluada: (estaCerca: Boolean, distanciaMetros: Float?) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    remember {
        Configuration.getInstance().userAgentValue = "SyncPassDuoc/1.0 (elrandom989@gmail.com)"
        true
    }

    var permisoConcedido by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        permisoConcedido = concedido
    }

    LaunchedEffect(Unit) {
        if (!permisoConcedido) {
            pedirPermiso.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    LaunchedEffect(permisoConcedido, latitudEvento, longitudEvento) {
        if (permisoConcedido) {
            val fusedLocation = LocationServices.getFusedLocationProviderClient(context)
            fusedLocation.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { ubicacion ->
                    if (ubicacion != null) {
                        val resultado = FloatArray(1)
                        Location.distanceBetween(
                            ubicacion.latitude,
                            ubicacion.longitude,
                            latitudEvento,
                            longitudEvento,
                            resultado
                        )
                        val distancia = resultado[0]
                        onUbicacionEvaluada(distancia <= radioPermitidoMetros, distancia)
                    } else {
                        onUbicacionEvaluada(false, null)
                    }
                }
                .addOnFailureListener {
                    onUbicacionEvaluada(false, null)
                }
        }
    }

    val mapView = remember(context, latitudEvento, longitudEvento) {
        val puntoEvento = GeoPoint(latitudEvento, longitudEvento)
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(16.5)
            controller.setCenter(puntoEvento)

            val circulo = Polygon(this).apply {
                points = Polygon.pointsAsCircle(puntoEvento, radioPermitidoMetros.toDouble())
                fillPaint.color = Color.argb(50, 33, 150, 243)
                outlinePaint.color = Color.rgb(25, 118, 210)
                outlinePaint.strokeWidth = 3f
            }
            overlays.add(circulo)

            val marcador = Marker(this).apply {
                position = puntoEvento
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = tituloEvento
                snippet = "Zona de asistencia"
            }
            overlays.add(marcador)
        }
    }

    DisposableEffect(mapView, permisoConcedido) {
        var miUbicacionOverlay: MyLocationNewOverlay? = null
        if (permisoConcedido) {
            miUbicacionOverlay = MyLocationNewOverlay(GpsMyLocationProvider(context), mapView).apply {
                enableMyLocation()
            }
            mapView.overlays.add(miUbicacionOverlay)
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        mapView.onResume()

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            miUbicacionOverlay?.disableMyLocation()
            mapView.onPause()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(16.dp))
        )

        if (!permisoConcedido) {
            Button(
                onClick = { pedirPermiso.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Permitir ubicación para validar asistencia")
            }
        }
    }
}