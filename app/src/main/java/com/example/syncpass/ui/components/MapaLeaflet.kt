package com.example.syncpass.ui.components

import android.annotation.SuppressLint
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

private fun paginaMapa(lat: Double, lng: Double, zoom: Int, editable: Boolean, conMarcador: Boolean) = """
<!DOCTYPE html><html><head>
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.css"/>
<script src="https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.js"></script>
<style>
  html,body{margin:0;width:100%;height:100%}
  #m{position:absolute;top:0;right:0;bottom:0;left:0;background:#ddd;font-family:sans-serif}
</style></head>
<body><div id="m"></div><script>
if (typeof L === 'undefined') {
  document.getElementById('m').innerText = 'No se pudo cargar el mapa. Revisa tu conexión a internet.';
} else {
  var map = L.map('m').setView([$lat, $lng], $zoom);
  L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',
    {maxZoom: 19, attribution: '&copy; OpenStreetMap'}).addTo(map);

  // Si el WebView cambia de tamaño después de cargar, Leaflet se entera
  new ResizeObserver(function() { map.invalidateSize(); }).observe(document.getElementById('m'));
  setTimeout(function() { map.invalidateSize(); }, 300);

  // Diagnóstico: tamaño real, si el CSS se aplicó y cuántos tiles hay
  setTimeout(function() {
    var c = document.getElementById('m');
    console.log('tam=' + c.clientWidth + 'x' + c.clientHeight +
      ' css=' + getComputedStyle(document.querySelector('.leaflet-pane')).position +
      ' tiles=' + document.querySelectorAll('.leaflet-tile-loaded').length);
  }, 1500);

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

    // key: si cambian las coordenadas, Compose crea un WebView nuevo con el mapa nuevo
    key(latitud, longitud, editable) {
        AndroidView(
            modifier = modifier,
            factory = { ctx ->
                WebView(ctx).apply {
                    // (quitamos setLayerType SOFTWARE: era lo que dejaba el mapa en blanco)
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = object : WebViewClient() {
                        override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                            if (request.url.path?.endsWith("favicon.ico") == true) return
                            Log.w("MapaLeaflet", "Error en ${request.url}: ${error.description}")
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onConsoleMessage(m: ConsoleMessage): Boolean {
                            Log.d("MapaLeaflet", "JS: ${m.message()} (línea ${m.lineNumber()})")
                            return true
                        }
                    }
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
}