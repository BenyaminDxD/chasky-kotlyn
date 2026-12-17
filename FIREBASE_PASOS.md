# Registro y login con Firebase (Chaski)

## Qué cambió en el código

| Archivo | Qué hace |
|---|---|
| `Cuenta.kt` (nuevo) | Todo lo de Firebase: `registrar`, `iniciarSesion`, `recuperarClave`, `cerrarSesion`, `leerNombre` y los errores en español |
| `Pantallas.kt` | `RegistroScreen` ahora pide Nombre, Apellidos, Edad (opcional), Correo, Contraseña y Repetir contraseña. Nuevo `LoginScreen` con "¿Olvidaste tu contraseña?" |
| `Rutas.kt` | Nueva ruta `Login` |
| `AppNav.kt` | Si ya hay sesión abre directo en Inicio; si no, en Bienvenida. Al entrar borra Bienvenida/Login/Registro del historial. `cerrarSesion()` vuelve a Bienvenida |
| `MiViajeScreen.kt` | Muestra "Hola, Nombre Apellidos" y un botón para cerrar sesión (arriba a la derecha) |
| `libs.versions.toml`, `build.gradle.kts` (raíz y app) | Plugin `google-services` 4.6.0 y Firebase BoM 35.3.0 (auth + firestore) |
| `AndroidManifest.xml` | Permiso de INTERNET |

### Dónde queda cada dato
- **Correo y contraseña** → Firebase **Authentication**. La contraseña nunca la guardamos nosotros: Firebase la guarda cifrada (hash) y ni siquiera en la consola se puede ver.
- **Nombre, apellidos, correo, edad, primera visita, fecha** → **Firestore**, en `usuarios/{uid}` (el `uid` es el id que Auth le da a cada usuario).
- Favoritos, historial y plan siguen en Room (en el celular), igual que antes.

## Pasos en la consola de Firebase (una sola vez)

1. Entra a https://console.firebase.google.com con tu cuenta de Google y pulsa **Crear proyecto**. Ponle `Chaski`. Google Analytics lo puedes desactivar.
2. Dentro del proyecto pulsa el ícono de **Android** ("Agregar app").
   - **Nombre del paquete:** `com.example.chaski` (tiene que ser exacto).
   - Apodo: `Chaski`.
   - **SHA-1:** no hace falta para correo y contraseña. Solo si después quieres "Entrar con Google". Para sacarlo: en Android Studio abre la Terminal y escribe `./gradlew signingReport` (en Windows `gradlew signingReport`) y copia la línea `SHA1` de `debug`.
3. Pulsa **Registrar app** y descarga **`google-services.json`**.
4. En Android Studio cambia la vista de la izquierda de "Android" a **"Project"** y pega `google-services.json` dentro de la carpeta **`app/`** (al lado de `app/build.gradle.kts`). Los otros pasos que te muestra la consola (agregar plugins y dependencias) **ya están hechos** en el código, solo dale "Siguiente" hasta terminar.
5. En el menú de la izquierda: **Compilación → Authentication → Comenzar → Método de acceso → Correo electrónico/contraseña → Habilitar → Guardar**.
6. En el menú: **Compilación → Firestore Database → Crear base de datos**. Ubicación: `southamerica-east1 (São Paulo)` (la más cercana a Puno). Elige **modo de producción**.
7. En Firestore entra a la pestaña **Reglas**, borra lo que hay, pega esto y pulsa **Publicar**:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // cada usuario solo puede leer y escribir SU documento
    match /usuarios/{uid} {
      allow read, write: if request.auth != null && request.auth.uid == uid;
    }
  }
}
```

8. En Android Studio pulsa **Sync Now** (el elefante) y corre la app.

## Cómo probar
1. Bienvenida → **Registrarse** → llena los datos → **Crear cuenta**. Entra a Inicio.
2. En la consola: **Authentication → Users** aparece el correo. **Firestore → usuarios** aparece el documento con nombre y apellidos.
3. Ve a **Mi viaje**: arriba dice "Hola, ..." y está el botón de cerrar sesión.
4. Cierra la app y ábrela otra vez: entra directo a Inicio (Firebase recuerda la sesión).
5. Cierra sesión y entra con **Ya tengo cuenta → Iniciar sesión**.

## Errores comunes
- **`File google-services.json is missing`** → el archivo no está en `app/` (paso 4).
- **"Ese correo ya está registrado"** → ese correo ya tiene cuenta, usa Iniciar sesión.
- **"Tu cuenta se creó, pero no se guardó tu perfil: PERMISSION_DENIED"** → faltan las reglas del paso 7 o no se publicaron.
- **Nada pasa al registrarse en el emulador** → el emulador necesita una imagen con *Google Play* y tener internet.
- **"CONFIGURATION_NOT_FOUND"** → no activaste Correo/contraseña (paso 5).

> Nota: `google-services.json` no es una contraseña, se puede subir a GitHub en un proyecto del curso. Lo que protege los datos son las reglas del paso 7.
