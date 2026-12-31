package com.example.brujuladigital

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.FragmentActivity
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.OnMapReadyCallback
import java.util.Locale

class MapaActivity : FragmentActivity(), OnMapReadyCallback {
    private lateinit var mapView: MapView
    private lateinit var txtUbicacion: TextView
    private lateinit var btnActualizarUbicacion: Button
    private lateinit var clienteUbicacion: FusedLocationProviderClient
    private var mapa: MapLibreMap? = null
    private var estiloListo = false
    private var ultimaUbicacion: Location? = null
    private var marcadorUbicacion: Marker? = null
    private var marcadorDestino: Marker? = null
    private var destinoElegido: Destino? = null
    private data class Destino(val nombre: String, val posicion: LatLng)

    private val destinos = listOf(
        Destino("Vigo", LatLng(42.2406, -8.7207)),
        Destino("Madrid", LatLng(40.4168, -3.7038)),
        Destino("Barcelona", LatLng(41.3874, 2.1686))
    )
    private var solicitudActual: CancellationTokenSource? = null
    private var tiempoLimite: Runnable? = null
    private val handler = Handler(Looper.getMainLooper())

    private val solicitarPermisos = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        if (tienePermisoUbicacion()) {
            obtenerUbicacion()
        } else {
            txtUbicacion.text = "Permiso de ubicación denegado. Pulsa Actualizar ubicación para volver a intentarlo."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)
        setContentView(R.layout.activity_mapa)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mapaRaiz)) { vista, insets ->
            val espacio = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            vista.setPadding(espacio.left, espacio.top, espacio.right, espacio.bottom)
            insets
        }
        mapView = findViewById(R.id.mapView)
        txtUbicacion = findViewById(R.id.txtUbicacion)
        btnActualizarUbicacion = findViewById(R.id.btnActualizarUbicacion)
        clienteUbicacion = LocationServices.getFusedLocationProviderClient(this)
        mapView.onCreate(savedInstanceState)
        mapView.getMapAsync(this)
        btnActualizarUbicacion.setOnClickListener { comprobarPermisos() }
        comprobarPermisos()
        val selector = findViewById<Spinner>(R.id.spinnerDestinos)
        selector.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_item, destinos.map { it.nombre }
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        findViewById<Button>(R.id.btnVerDestino).setOnClickListener {
            destinoElegido = destinos.getOrNull(selector.selectedItemPosition) ?: return@setOnClickListener
            if (estiloListo) {
                mostrarDestinoEnMapa()
            } else {
                Toast.makeText(this, "El mapa todavía se está cargando.", Toast.LENGTH_SHORT).show()
            }
        }
        findViewById<Button>(R.id.btnCentrarEnMi).setOnClickListener { centrarEnMi() }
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
                mostrarUbicacionEnMapa()
                mostrarDestinoEnMapa()
            }
        }
    }

    private fun tienePermisoPreciso(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    private fun tienePermisoUbicacion(): Boolean =
        tienePermisoPreciso() ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

    private fun comprobarPermisos() {
        cancelarSolicitud()
        if (tienePermisoUbicacion()) {
            obtenerUbicacion()
        } else {
            solicitarPermisos.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }
    }

    @SuppressLint("MissingPermission")
    private fun obtenerUbicacion() {
        cancelarSolicitud()
        if (!tienePermisoUbicacion() || isFinishing || isDestroyed) return

        val prioridad = if (tienePermisoPreciso()) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        val token = CancellationTokenSource()
        solicitudActual = token
        txtUbicacion.text = "Obteniendo ubicación..."

        val finDelTiempo = Runnable {
            if (solicitudActual === token) {
                cancelarSolicitud()
                txtUbicacion.text = "No se ha obtenido ubicación en 20 segundos."
            }
        }
        tiempoLimite = finDelTiempo
        handler.postDelayed(finDelTiempo, 20_000L)

        try {
            val peticion = CurrentLocationRequest.Builder()
                .setPriority(prioridad)
                .setMaxUpdateAgeMillis(0L)
                .setDurationMillis(20_000L)
                .build()

            clienteUbicacion.getCurrentLocation(peticion, token.token)
                .addOnSuccessListener(this) { ubicacion ->
                    if (solicitudActual === token) {
                        finalizarSolicitud()
                        if (ubicacion == null) {
                            txtUbicacion.text = "No se ha podido obtener la ubicación. Inténtalo de nuevo."
                        } else {
                            ultimaUbicacion = ubicacion
                            txtUbicacion.text = String.format(
                                Locale.getDefault(),
                                "Latitud: %.5f\nLongitud: %.5f\nPrecisión: %.1f m",
                                ubicacion.latitude,
                                ubicacion.longitude,
                                ubicacion.accuracy
                            )
                            mostrarUbicacionEnMapa()
                        }
                    }
                }
                .addOnFailureListener(this) {
                    if (solicitudActual === token) {
                        finalizarSolicitud()
                        txtUbicacion.text = "Error al obtener la ubicación. Inténtalo de nuevo."
                    }
                }
                .addOnCanceledListener(this) {
                    if (solicitudActual === token) {
                        finalizarSolicitud()
                        txtUbicacion.text = "Solicitud de ubicación cancelada."
                    }
                }
        } catch (_: SecurityException) {
            cancelarSolicitud()
            txtUbicacion.text = "Permiso de ubicación no disponible."
        }
    }

    private fun finalizarSolicitud() {
        tiempoLimite?.let { handler.removeCallbacks(it) }
        tiempoLimite = null
        solicitudActual = null
    }

    private fun cancelarSolicitud() {
        val token = solicitudActual
        finalizarSolicitud()
        token?.cancel()
    }

    private fun mostrarUbicacionEnMapa() {
        val mapaActual = mapa ?: return
        val ubicacion = ultimaUbicacion ?: return
        if (!estiloListo) return

        val posicion = LatLng(ubicacion.latitude, ubicacion.longitude)
        marcadorUbicacion?.let { mapaActual.removeMarker(it) }
        marcadorUbicacion = mapaActual.addMarker(
            MarkerOptions().position(posicion).title("Mi ubicación")
        )
        mapaActual.animateCamera(CameraUpdateFactory.newLatLngZoom(posicion, 16.0))
    }
    private fun mostrarDestinoEnMapa() {
        val mapaActual = mapa ?: return
        val destino = destinoElegido ?: return
        if (!estiloListo) return

        marcadorDestino?.let { mapaActual.removeMarker(it) }
        marcadorDestino = mapaActual.addMarker(
            MarkerOptions().position(destino.posicion).title(destino.nombre)
        )
        mapaActual.animateCamera(CameraUpdateFactory.newLatLngZoom(destino.posicion, 13.0))
    }

    private fun centrarEnMi() {
        val ubicacion = ultimaUbicacion
        val mapaActual = mapa
        if (ubicacion == null) {
            Toast.makeText(this, "Todavía no hay una ubicación disponible.", Toast.LENGTH_SHORT).show()
        } else if (mapaActual == null || !estiloListo) {
            Toast.makeText(this, "El mapa todavía se está cargando.", Toast.LENGTH_SHORT).show()
        } else {
            val posicion = LatLng(ubicacion.latitude, ubicacion.longitude)
            mapaActual.animateCamera(CameraUpdateFactory.newLatLngZoom(posicion, 16.0))
        }
    }

    override fun onStart() { super.onStart(); mapView.onStart() }
    override fun onResume() { super.onResume(); mapView.onResume() }
    override fun onPause() { mapView.onPause(); super.onPause() }
    override fun onStop() {
        if (solicitudActual != null) {
            txtUbicacion.text = "Solicitud cancelada. Pulsa Actualizar ubicación para volver a intentarlo."
        }
        cancelarSolicitud()
        mapView.onStop()
        super.onStop()
    }
    override fun onLowMemory() { super.onLowMemory(); mapView.onLowMemory() }
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView.onSaveInstanceState(outState)
    }
    override fun onDestroy() {
        cancelarSolicitud()
        estiloListo = false
        marcadorUbicacion = null
        marcadorDestino = null
        mapa = null
        mapView.onDestroy()
        super.onDestroy()
    }
}
