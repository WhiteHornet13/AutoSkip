# Changelog

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y
[Versionado Semántico](https://semver.org/lang/es/).

## [0.1.0] - 2026-12-06

### Añadido
- Estructura multimódulo Gradle (Kotlin DSL + version catalog).
- Servicio de accesibilidad filtrado al paquete `com.google.android.youtube`.
- Detección del botón «Saltar anuncio» por ID interno (prioritario) y por texto/contentDescription exactos.
- Protección contra pulsaciones duplicadas y recuperación limitada (watchdog solo con YouTube en primer plano).
- Notificación persistente mientras AutoSkip trabaja con YouTube.
- Interfaz Jetpack Compose: inicio, activar servicio y servicio activo.
- Contador local de anuncios saltados (sesión y total).
- Versionado SemVer centralizado en `version.properties`.

### Pendiente de validación
- ID `skip_ad_button` en un dispositivo real (Fase 3).
- Pruebas en dispositivo físico con Android 10+ (Fase 7).
