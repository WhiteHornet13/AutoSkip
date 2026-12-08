# AutoSkip

Aplicación Android de **uso personal** que detecta el botón «Saltar anuncio» de la app oficial de
YouTube (`com.google.android.youtube`) y lo pulsa mediante un `AccessibilityService`.
100 % local: sin permiso `INTERNET`, sin red, sin analítica, sin root.

- Kotlin · Jetpack Compose (Material 3) · Gradle Kotlin DSL · minSdk 29 (Android 10)
- Versionado semántico: `version.properties` → `MAJOR.MINOR.PATCH[-PRE]`
  (`versionCode = MAJOR*10000 + MINOR*100 + PATCH`). Para publicar: editar el fichero,
  actualizar `CHANGELOG.md` y `git tag vX.Y.Z`.

## Módulos

| Módulo | Responsabilidad |
|---|---|
| `:app` | `MainActivity`, navegación, inyección manual (`AppContainer`), versión y firma |
| `:core:common` | `AppConfig` (constantes: paquete, ID del botón, textos, tiempos) |
| `:core:data` | `AutoSkipRepository` (estado + contador local), `SystemStatusProvider` |
| `:core:ui` | Tema (colores, formas, espaciados) y componentes comunes |
| `:feature:detection` | `SkipButtonDetector`, `YouTubePackageFilter`, `SkipLabelMatcher`, `ClickGuard` |
| `:feature:service` | `AutoSkipAccessibilityService`, `AutoSkipNotification`, estado real del sistema |
| `:feature:home` | Pantallas (inicio, activar servicio, servicio activo) y `HomeViewModel` |

## Compilar e instalar

1. Abrir la carpeta en Android Studio y sincronizar Gradle (si propone actualizar AGP/Kotlin, aceptar).
2. `Build > Build APK(s)` o, con wrapper generado (`gradle wrapper --gradle-version 8.9`): `./gradlew assembleRelease`.
3. APK en `app/build/outputs/apk/<variante>/`. Sin `keystore.properties` el release se firma con la clave de debug (válido para uso personal).
4. Instalar, abrir AutoSkip y seguir la pantalla «Activar el servicio».
   En Android 13+ con instalación fuera de Play Store: Info de la app › ⋮ › **Permitir ajustes restringidos**.

Comprobar que no hay red: `aapt2 dump permissions app-release.apk` no debe listar `INTERNET`.

## Decisiones de diseño

- **Eventos, no escaneo**: el servicio solo recibe eventos de YouTube (filtro en el XML) y cada evento
  provoca una búsqueda nativa puntual (`findAccessibilityNodeInfosByViewId/Text`), con intervalo mínimo de 200 ms.
- **Recuperación limitada**: Android no avisa cuando el usuario sale de una app filtrada, así que mientras
  YouTube está en primer plano hay UN único tick programado cada 4 s que comprueba que sigue activo y reintenta
  la detección. Se cancela al salir de YouTube. Es la única excepción a «sin temporizadores».
- **Seguridad del clic**: ID primero; si no, texto/contentDescription con coincidencia *exacta* (no basta con
  contener «Saltar»); nodo visible, habilitado, de YouTube y pulsable (o con ancestro pulsable); anti-duplicados 1,5 s.
- **UI honesta**: el interruptor y los estados salen del estado real del sistema; «Servicio activo» solo se muestra si procede.
- Nombre visible: **AutoSkip** (los textos de YouTube se refieren solo a la app objetivo).

## Estado por fases

| Fase | Estado |
|---|---|
| 1 Proyecto y estructura | Hecha (sin compilar aún) |
| 2 Servicio de accesibilidad | Implementada, sin probar |
| 3 Validar ID real del botón | **Pendiente**: `skip_ad_button` viene de tus instrucciones y no está verificado |
| 4 Detección por eventos + `ACTION_CLICK` | Implementada, sin probar |
| 5 Notificaciones y activación automática | Implementada, sin probar |
| 6 Interfaz Compose | Implementada (con `@Preview`), sin revisar visualmente |
| 7 Pruebas en dispositivo físico | **Pendiente** |
| 8 APK final | Pendiente de compilar |

### Validar el ID (Fase 3)
Con YouTube mostrando el botón: `adb shell uiautomator dump /sdcard/ui.xml && adb pull /sdcard/ui.xml`
y buscar `resource-id` / `text` del botón. Si difiere, cambiar `AppConfig.SKIP_BUTTON_VIEW_ID`.

## Limitaciones conocidas
- Android 14+ permite descartar notificaciones «en curso» de servicios que no son *foreground*.
- El contador cuenta `performAction(ACTION_CLICK) == true`; YouTube no confirma el salto de otro modo.
- Si YouTube cambia su interfaz, el método por texto actúa como respaldo, pero puede requerir ajustes.
