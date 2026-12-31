# GeoExplorador

Práctica de Programación Multimedia y Dispositivos Móviles de 2.º DAM, desarrollada en Kotlin con Android Studio y MapLibre.

## Proyecto base

Se utiliza como punto de partida el [proyecto de clase facilitado por el docente](https://github.com/meleiro/DAM-PMDM2026-EC1), que incluye la brújula digital y la navegación a la pantalla de mapa.

## Entorno

- Android Studio con SDK 37.
- Emulador con Google Play Services y conexión a Internet.
- Gradle Wrapper incluido en el proyecto.

## Funcionalidades

- Brújula digital y navegación a la pantalla del mapa.
- Visualización de cartografía de OpenFreeMap mediante MapLibre.
- Cámara inicial centrada en Ourense (42.3367, -7.8641), con nivel de zoom 13.
- Carga del mapa independiente del permiso de ubicación.
- Gestión de permisos de ubicación precisa y aproximada, con reintento desde el botón de actualización.
- Medición puntual con latitud, longitud y precisión, límite de 20 segundos y cancelación de solicitudes previas.
- Marcador de ubicación actualizado sin duplicados y centrado automático con zoom 16 cuando se dispone de ubicación y estilo.
- Exploración de Vigo, Madrid y Barcelona mediante un selector y un marcador de destino independiente.
- Centrado en la última ubicación conocida sin solicitar una nueva medición.
