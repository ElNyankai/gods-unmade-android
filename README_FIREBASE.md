# Ranking global Android

La pantalla Top Global escucha la colección `leaderboard` del proyecto Firebase
`gods-unmade`. Usa el registro Android `com.sixseven.godsunmade` con FirebaseOptions;
no necesita el plugin de Google Services ni una clave privada de administrador.

Menor `timeMs` gana, desempates por ID, primeros 100. El reloj muestra
`HH:MM:SS.cc`, igual que Unity y web. Al dejar de observar la pantalla se retira el
listener. Sin conexión, la caché se identifica como resultados guardados.

Con JDK 25 y Android SDK 37.0 disponibles:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

APK de pruebas: `app/build/outputs/apk/debug/app-debug.apk`.
Instalar en Android 10 o superior, abrir Top Global y comprobar con Internet.
Las pruebas unitarias y la compilación no sustituyen la prueba en un teléfono real.

Unity es el emisor de resultados. El contrato y las reglas están en `Firebase/`
de `Gaelito243/Gods-Unmade`. Cualquier descarga pública del juego puede registrar
resultados mediante una sesión anónima automática, sin autorización manual de PCs.
No hace falta iniciar sesión en la app para leer el ranking.
