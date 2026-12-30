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

## Ejecución

1. Abrir la raíz del proyecto en Android Studio y sincronizar Gradle.
2. Seleccionar un dispositivo o emulador con Google Play Services y conexión a Internet.
3. Ejecutar el módulo `app` y pulsar el botón de mapa de la brújula.
