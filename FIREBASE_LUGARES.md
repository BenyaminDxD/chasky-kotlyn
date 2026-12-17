# Lugares y Comida en Firestore (ya no en el código)

## Qué cambió
- Antes: los 99 lugares estaban escritos en `LugaresMotor.kt` y `LugaresCatalogo.kt`.
- Ahora: viven en **Firestore**, colección `lugares` (un documento por lugar, el id es la clave: `sillustani`, `uros`, ...).
- Las **fotos siguen en `res/drawable`**. Firestore solo guarda el nombre de la foto (campo `foto`, ej. `isla_taquile`). Así no se necesita Firebase Storage (que pide el plan Blaze de pago).

## Archivos
| Archivo | Qué hace |
|---|---|
| `LugaresFirebase.kt` (nuevo) | `object Lugares`: escucha la colección `lugares`, convierte cada documento en `LugarMotor` y lo guarda en `Lugares.lista` (un `mutableStateOf`, así Compose redibuja solo). Si la colección está vacía, la llena con la semilla. |
| `assets/lugares_semilla.json` (nuevo) | Los 99 lugares en JSON. Solo se usa **la primera vez** para subirlos a Firestore. |
| `LugaresMotor.kt` | Ya no tiene datos: solo la `data class LugarMotor` (con nuevos campos `provincia`, `fotoClave`, `motor`, `orden`) y `lugaresMotor` = los 14 que tienen `motor = true`. |
| `LugaresCatalogo.kt` | **Borrado.** |
| `ExplorarDatos.kt` | `todosLosLugares`, `lugarPorClave` y `PROVINCIAS` ahora son `get()` que leen `Lugares.lista`. |
| `MainActivity.kt` | Llama a `Lugares.iniciar(this)` al abrir la app. |
| `AppNav.kt` | Al iniciar sesión llama a `Lugares.alIniciarSesion()` (por si hay que subir la semilla). |
| `ExplorarScreen.kt` | Muestra "Cargando lugares desde Firebase…" mientras llegan. |
| `ResultadoScreen.kt`, `SistemaExperto.kt` | Recalculan cuando llegan los lugares y no se caen si todavía no llegaron. |

## Pasos en Firebase Console (una sola vez)
1. Entra a https://console.firebase.google.com → tu proyecto → **Firestore Database** → pestaña **Reglas**.
2. Deja las reglas así (si ya tienes la de `usuarios`, solo agrega el bloque de `lugares`) y pulsa **Publicar**:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // perfil de cada usuario: solo él lo lee y lo escribe
    match /usuarios/{uid} {
      allow read, write: if request.auth != null && request.auth.uid == uid;
    }
    // lugares: cualquiera los lee; solo un usuario con sesión puede escribir
    match /lugares/{id} {
      allow read: if true;
      allow write: if request.auth != null;
    }
    // comida: igual que lugares
    match /comida/{id} {
      allow read: if true;
      allow write: if request.auth != null;
    }
  }
}
```

3. En Android Studio: **Sync**, ejecuta la app **con internet** e **inicia sesión**. La app ve que `lugares` está vacía y sube los 99 lugares sola (tarda 1-2 segundos).
4. Vuelve a Firestore → **Datos**: verás la colección `lugares` con 99 documentos y la colección `comida` con 21.
5. (Opcional, más seguro) Cuando ya estén subidos, en `lugares` y `comida` cambia `allow write: if request.auth != null;` por `allow write: if false;` para que solo tú los edites desde la consola.

## Cómo probarlo delante del profe
- En Firebase Console abre `lugares` → `uros` → cambia `precio` a `S/ 20 aprox.`. En la app (Explorar) el precio cambia **solo, sin reinstalar**, porque usamos `addSnapshotListener` (escucha en tiempo real).
- Pon el teléfono en modo avión y abre la app: los lugares siguen apareciendo porque Firestore guarda una **caché offline** en el teléfono.

## Para agregar un lugar nuevo
1. Pon su foto en `res/drawable` (ej. `mi_lugar.jpg`) y agrégala a `FOTOS` en `Fotos.kt`.
2. En Firestore → `lugares` → **Agregar documento**, id `mi_lugar`, con los campos:
   `nombre`, `zona`, `provincia`, `descripcion`, `precio`, `nivelPrecio` (Bajo/Mediano/Alto), `duracion`, `categorias` (array), `dificultad`, `transporte`, `consejo`, `latitud` (number), `longitud` (number), `foto` (`mi_lugar`), `motor` (false), `orden` (number, ej. 100).

## Explicación corta para el profe
"Los lugares ya no están en el código. Están en Cloud Firestore, colección `lugares`. Al abrir la app, `Lugares.iniciar()` registra un `addSnapshotListener`: Firestore manda los documentos, los convierto a `LugarMotor` y los guardo en un `mutableStateOf`, así Compose redibuja Explorar, Resultado, Mi viaje y Plan automáticamente. Firestore guarda caché offline, así que funciona sin internet. La primera vez la colección está vacía y la app la llena desde un JSON (semilla). Las fotos se quedan en drawable y Firestore solo guarda el nombre, para no usar Storage, que es de pago."

---

# Comida en Firestore

Funciona igual que los lugares, pero con la colección `comida` (21 locales).

| Archivo | Qué hace |
|---|---|
| `ComidaFirebase.kt` (nuevo) | `object ComidaNube`: escucha la colección `comida`, convierte cada documento en `LugarGastronomico` y lo guarda en `ComidaNube.lista`. Si está vacía, la llena con la semilla. |
| `assets/comida_semilla.json` (nuevo) | Los 21 locales en JSON, solo para la primera vez. |
| `ComidaDatos.kt` | Ya no tiene la lista de locales: `gastronomia` ahora es `get() = ComidaNube.lista`. Siguen aquí `CATEGORIAS_COMIDA`, `localesDe()`, la fórmula **Haversine** (`distanciaKm`), `textoDistancia()` y `abrirEnGoogleMaps()`. |
| `ComidaScreen.kt` | Muestra "Cargando locales desde Firebase…" mientras llegan. |
| `MainActivity.kt`, `AppNav.kt` | Llaman a `ComidaNube.iniciar(this)` y `ComidaNube.alIniciarSesion()`. |

Campos de cada documento (id = nombre en minúsculas con `_`, ej. `mojsa_restaurant`):
`nombre`, `categoria` (Restaurantes, Bares, Vida Nocturna, Heladerías, Pollerías o Parques), `rating` (number), `resenas` (number), `direccion`, `precio`, `tip`, `latitud` (number), `longitud` (number), `foto`, `orden` (number).

**La distancia sigue funcionando**: Firestore solo da `latitud` y `longitud` del local; el teléfono toma tu ubicación y calcula los km con Haversine en `distanciaKm()`, igual que antes.

**Para el profe:** "La comida usa el mismo patrón que los lugares: un `object` que escucha la colección `comida` con `addSnapshotListener`, guarda los datos en un `mutableStateOf` y Compose redibuja la pantalla. Firestore da las coordenadas y la app calcula la distancia con la fórmula de Haversine."
