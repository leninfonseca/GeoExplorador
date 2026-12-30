package com.example.brujuladigital

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.OnMapReadyCallback

class MapaActivity : FragmentActivity(), OnMapReadyCallback {
    private lateinit var mapView: MapView
    private lateinit var txtUbicacion: TextView
    private lateinit var btnActualizarUbicacion: Button
    private var mapa: MapLibreMap? = null

    // TODO EJ02: declarar el cliente de ubicación, permisos y estado de la solicitud.
    // TODO EJ03: conservar las coordenadas y la precisión de la última ubicación.
    // TODO EJ04: declarar los marcadores y el estado de carga del estilo.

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
        // TODO EJ01: cargar el estilo OpenFreeMap y establecer la cámara inicial.
        // TODO EJ04: representar la posición pendiente cuando el estilo esté listo.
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
    override fun onDestroy() { mapView.onDestroy(); super.onDestroy() }
}
