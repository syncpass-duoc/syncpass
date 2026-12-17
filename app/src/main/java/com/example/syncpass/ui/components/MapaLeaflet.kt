package com.example.syncpass.ui.components

import android.annotation.SuppressLint
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

private fun paginaMapa(lat: Double, lng: Double, zoom: Int, editable: Boolean, conMarcador: Boolean) = """
<!DOCTYPE html><html><head>
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<style>html,body,#m{height:100%;margin:0}</style></head>
<body><div id="m"></div><script>
var map = L.map('m').setView([$lat, $lng], $zoom);
L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',
  {maxZoom: 19, attribution: '&copy; OpenStreetMap'}).addTo(map);
var marcador = null;
function poner(a, b) {
  if (marcador) { marcador.setLatLng([a, b]); } else { marcador = L.marker([a, b]).addTo(map); }
}
if ($conMarcador) { poner($lat, $lng); }
if ($editable) {
  map.on('click', function(e) {
    var p = e.latlng.wrap();
    poner(p.lat, p.lng);
    Android.elegir(+p.lat.toFixed(6), +p.lng.toFixed(6));
  });
}
</script></body></html>"""

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun MapaLeaflet(
    modifier: Modifier = Modifier,
    latitud: Double? = null,
    longitud: Double? = null,
    editable: Boolean = false,
    onElegir: (Double, Double) -> Unit = { _, _ -> }
) {
    val alElegir = rememberUpdatedState(onElegir)
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                webViewClient = WebViewClient()
                setOnTouchListener { v, _ -> v.parent.requestDisallowInterceptTouchEvent(true); false }
                addJavascriptInterface(object {
                    @JavascriptInterface
                    fun elegir(lat: Double, lng: Double) { post { alElegir.value(lat, lng) } }
                }, "Android")
                val tiene = latitud != null && longitud != null
                loadDataWithBaseURL(
                    "https://localhost/",
                    paginaMapa(latitud ?: -33.45, longitud ?: -70.65, if (tiene) 15 else 11, editable, tiene),
                    "text/html", "utf-8", null
                )
            }
        },
        onRelease = { it.destroy() }
    )
}