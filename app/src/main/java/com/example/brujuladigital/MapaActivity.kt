package com.example.brujuladigital

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.OnMapReadyCallback

class MapaActivity : FragmentActivity(), OnMapReadyCallback {
    private lateinit var mapView: MapView
    private lateinit var txtUbicacion: TextView
    private lateinit var btnActualizarUbicacion: Button
    private var mapa: MapLibreMap? = null
    private var estiloListo = false

    // TODO EJ02: declarar el cliente de ubicación, permisos y estado de la solicitud.
    // TODO EJ03: conservar las coordenadas y la precisión de la última ubicación.
    // TODO EJ04: declarar los marcadores.

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)
        setContentView(R.layout.activity_mapa)
        mapView = findViewById(R.id.mapView)
        txtUbicacion = findViewById(R.id.txtUbicacion)
        btnActualizarUbicacion = findViewById(R.id.btnActualizarUbicacion)
        mapView.onCreate(savedInstanceState)
        mapView.getMapAsync(this)
        // TODO EJ02-EJ03: inicializar el cliente y gestionar el botón de actualización.
        // TODO EJ05-EJ06: incorporar los eventos de destinos y centrado.
    }

    override fun onMapReady(mapaRecibido: MapLibreMap) {
        mapa = mapaRecibido
        estiloListo = false
        mapaRecibido.setStyle("https://tiles.openfreemap.org/styles/liberty") {
            if (mapa === mapaRecibido && !isFinishing && !isDestroyed) {
                estiloListo = true
                mapaRecibido.moveCamera(
                    CameraUpdateFactory.newLatLngZoom(LatLng(42.3367, -7.8641), 13.0)
                )
                // TODO EJ04: representar la posición cuando el estilo esté listo.
            }
        }
    }

    // TODO EJ02: comprobar y solicitar permisos de ubicación.
    // TODO EJ03: obtener una ubicación puntual y gestionar errores y cancelación.
    // TODO EJ04: representar la ubicación mediante un marcador y mover la cámara.
    // TODO EJ05: seleccionar un destino fijo y mostrarlo en el mapa.
    // TODO EJ06: volver a centrar la cámara en la última ubicación sin solicitar otra.

    override fun onStart() { super.onStart(); mapView.onStart() }
    override fun onResume() { super.onResume(); mapView.onResume() }
    override fun onPause() { mapView.onPause(); super.onPause() }
    override fun onStop() {
        // TODO EJ03: cancelar la solicitud pendiente.
        mapView.onStop()
        super.onStop()
    }
    override fun onLowMemory() { super.onLowMemory(); mapView.onLowMemory() }
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView.onSaveInstanceState(outState)
    }
    override fun onDestroy() {
        estiloListo = false
        mapa = null
        mapView.onDestroy()
        super.onDestroy()
    }
}
