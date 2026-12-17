package com.example.syncpass.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import androidx.compose.ui.draw.clipToBounds

@Composable
fun MapaOsm(
    modifier: Modifier = Modifier,
    latitud: Double? = null,
    longitud: Double? = null,
    editable: Boolean = false,
    onElegir: (Double, Double) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val alElegir = rememberUpdatedState(onElegir)

    val mapView = remember(latitud, longitud, editable) {
        Configuration.getInstance().userAgentValue = "SyncPassDuoc/1.0 (elrandom989@gmail.com)"
        val tienePunto = latitud != null && longitud != null
        val inicio = if (tienePunto) GeoPoint(latitud!!, longitud!!) else GeoPoint(-33.45, -70.65)

        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(if (tienePunto) 16.0 else 11.0)
            controller.setCenter(inicio)
            // Evita que el scroll de la pantalla le robe el arrastre al mapa
            setOnTouchListener { v, _ -> v.parent.requestDisallowInterceptTouchEvent(true); false }

            val marcador = Marker(this).apply {
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                position = inicio
                isEnabled = tienePunto
            }

            if (editable) {
                overlays.add(0, MapEventsOverlay(object : MapEventsReceiver {
                    override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                        marcador.position = p
                        marcador.isEnabled = true
                        this@apply.invalidate()
                        alElegir.value(p.latitude, p.longitude)
                        return true
                    }
                    override fun longPressHelper(p: GeoPoint) = false
                }))
            }
            overlays.add(marcador)
        }
    }

    DisposableEffect(mapView, lifecycleOwner) {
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
            mapView.onPause()
            mapView.onDetach()
        }
    }

    AndroidView(factory = { mapView }, modifier = modifier.clipToBounds())
}