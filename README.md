<div align="center">

# 🏃 CHASKI — Guía turística de Puno

**App Android para descubrir rutas, sabores y experiencias del altiplano peruano.**

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%2B%20Firestore-DD2C00?logo=firebase&logoColor=white)
![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?logo=android&logoColor=white)

</div>

---

## 📖 Descripción

**Chaski** (del quechua *chasqui*, el mensajero del Tahuantinsuyo) es una aplicación móvil que funciona como guía turística inteligente de la región **Puno, Perú**. El usuario crea su cuenta, cuenta qué le interesa, cuánto tiempo tiene y cuánto quiere gastar, y la app le recomienda a dónde ir y le explica por qué. También permite explorar lugares, encontrar dónde comer y armar un plan de viaje propio.

| 99 lugares turísticos | 25 fiestas y tradiciones | 21 locales de comida y ocio | 36 reglas de recomendación |
|:---:|:---:|:---:|:---:|
| en las 13 provincias de Puno | con su fecha y su pueblo | con distancia desde tu ubicación | más un árbol de decisiones |

Proyecto desarrollado en la **Escuela Profesional de Ingeniería de Sistemas** de la **Universidad Nacional del Altiplano (UNA Puno)**.

## ✨ Pantallas

| Pantalla | Qué hace |
|---|---|
| **Bienvenida** | Presenta la app y permite registrarse o iniciar sesión. Si ya hay una sesión abierta, se salta y la app entra directo a Inicio. |
| **Registro** | Crea la cuenta con nombre, apellidos, edad (opcional), correo, contraseña (mínimo 6 caracteres, escrita dos veces) y el interruptor *"¿Es tu primera visita a Puno?"*. |
| **Iniciar sesión** | Entra con correo y contraseña. Incluye *"¿Olvidaste tu contraseña?"*, que envía un correo para cambiarla. |
| **Inicio** | Muestra un **destino sugerido** al azar y cuatro accesos: rutas turísticas, comer y salir, recomendación rápida y explorar toda la región. |
| **Rutas** | Formulario de preferencias: 9 intereses, horario, presupuesto y transporte propio. |
| **Resultado** | Lugar recomendado con su porcentaje de *Coincidencia IA*, ficha de datos, las reglas que se activaron, rutas combinadas y más sugerencias. Se puede guardar, votar si fue útil y abrir la ruta en Google Maps. |
| **Explorar** | Lista de **Lugares** (filtros por provincia, interés y precio) y **Cultura viva** (fiestas, ceremonias, ferias y costumbres, con filtros por provincia e interés). |
| **Comida** | Restaurantes, bares, vida nocturna, heladerías, pollerías y parques de Puno ciudad, con calificación, distancia y botón *Cómo llegar*. |
| **Mi viaje** | Lugares favoritos, historial de consultas, acceso a *Mi plan* y *Mis lugares*, y cierre de sesión. |
| **Mi plan** | Arma una ruta con lugares, locales y sitios propios, la ordena por cercanía, calcula los kilómetros y la abre en Google Maps (hasta 10 paradas, a pie o en auto). |
| **Mis lugares** | Guarda sitios propios con categoría, ubicación (GPS o coordenadas), foto de cámara o galería y comentario. |
| **Árbol** | *Recomendación rápida*: responde unas pocas preguntas y llega a un destino, mostrando el camino que siguió. |

## 🧠 Cómo recomienda

Chaski usa dos modelos de inteligencia artificial simbólica, escritos en Kotlin y ejecutados en el propio celular:

- **Sistema experto** (`SistemaExperto.kt`): 36 reglas *SI… ENTONCES* con **encadenamiento hacia adelante** (*forward chaining*). 31 reglas recomiendan entre 14 lugares principales y 5 combinan esos resultados en rutas (arqueológica, del lago, ciudad, vivencial y colonial).
- **Árbol de decisiones** (`ArbolDecisiones.kt`): guía al usuario pregunta por pregunta hasta un destino.

Después, `Recomendador.kt` calcula un puntaje para cada lugar, descarta los que no entran en el presupuesto y elige entre los 3 mejores dando más peso al puntaje más alto. Por eso la misma consulta puede dar resultados distintos.

| Componente del puntaje | Peso |
|---|---|
| Reglas activadas | 50 % |
| Coincidencia con los intereses | 30 % |
| Popularidad (por ahora, 0) | 10 % |
| Satisfacción (por ahora, valor inicial de 4 sobre 5) | 10 % |

## 🧭 Navegación

```mermaid
flowchart LR
    A[Bienvenida] --> B[Registro]
    A --> L[Iniciar sesión]
    B --> C[Inicio]
    L --> C
    C --> R[Rutas]
    R --> S[Resultado]
    C --> E[Explorar]
    C --> F[Comida]
    C --> D[Árbol]
    R -. barra inferior .-> M[Mi viaje]
    M --> P[Mi plan]
    M --> N[Mis lugares]
    N --> O[Nuevo lugar]
```

- La barra inferior tiene seis pestañas (*Inicio, Rutas, Explorar, Comida, Mi viaje, Árbol*) y se oculta en Bienvenida, Registro, Iniciar sesión e Inicio.
- Al entrar a la app, Bienvenida, Registro e Iniciar sesión se quitan de la pila, de modo que el botón *Atrás* no vuelve a ellas.
- Las rutas son tipos `@Serializable` definidos en `Rutas.kt` (navegación con tipos seguros). `Resultado` recibe las preferencias como argumento.

## 🛠️ Tecnologías

| Área | Herramienta |
|---|---|
| Lenguaje | Kotlin 2.2 |
| Interfaz | Jetpack Compose + Material 3, ConstraintLayout y Material Icons Extended |
| Navegación | Navigation Compose con rutas tipadas (`kotlinx.serialization`) |
| Cuentas | Firebase Authentication (correo y contraseña) |
| Datos en la nube | Cloud Firestore, con actualización en tiempo real y caché sin conexión |
| Datos en el celular | Room 2.8 + KSP |
| Imágenes | Coil 3 |
| Ubicación y mapas | `LocationManager` de Android y Google Maps mediante *Intent* (sin API key) |
| Compilación | Android Gradle Plugin 9.3, Gradle 9.6 (Kotlin DSL) y Version Catalog (`libs.versions.toml`) |

## 🗄️ Dónde se guardan los datos

| Dato | Lugar |
|---|---|
| Correo y contraseña | Firebase Authentication |
| Perfil del usuario | Firestore, `usuarios/{uid}` |
| Lugares turísticos | Firestore, colección `lugares` |
| Locales de comida y ocio | Firestore, colección `comida` |
| Favoritos, historial, plan y lugares propios | Room, en el celular (`chaski.db`) |
| Cultura viva | En el código (`ExplorarDatos.kt`) |
| Fotos del catálogo | En la app (`res/drawable`) |

Si `lugares` o `comida` están vacías, la app las llena con los JSON de `assets/` cuando un usuario inicia sesión. Los datos guardados en Room no se sincronizan entre celulares.

## 📂 Estructura del proyecto

```
app/
├── google-services.json         # Configuración de Firebase
└── src/main/
    ├── assets/                  # Datos iniciales de lugares y comida (JSON)
    ├── res/drawable/            # Fotos de lugares, locales y fiestas
    └── java/com/example/chaski/
        ├── MainActivity.kt      # Punto de entrada: tema, datos de Firestore y AppNav
        ├── AppNav.kt            # NavHost y barra de navegación inferior
        ├── Rutas.kt             # Rutas @Serializable
        ├── Pantallas.kt         # Bienvenida, Registro e Iniciar sesión
        ├── Cuenta.kt            # Registro, sesión y perfil con Firebase
        ├── InicioScreen.kt      # Destino sugerido y accesos rápidos
        ├── Destinos.kt          # Destinos que se sugieren en Inicio
        ├── RutasScreen.kt       # Formulario de preferencias
        ├── Hechos.kt            # Convierte las preferencias en hechos
        ├── SistemaExperto.kt    # Motor de inferencia y las 36 reglas
        ├── Recomendador.kt      # Puntaje, presupuesto y sugerencias
        ├── ResultadoScreen.kt   # Recomendación y su explicación
        ├── ArbolDecisiones.kt   # Preguntas y destinos del árbol
        ├── ArbolScreen.kt       # Pantalla del árbol
        ├── LugaresFirebase.kt   # Lee la colección lugares
        ├── LugaresMotor.kt      # Modelo de lugar turístico
        ├── ExplorarDatos.kt     # Cultura viva y filtros
        ├── ExplorarScreen.kt    # Pantalla Explorar
        ├── ComidaFirebase.kt    # Lee la colección comida
        ├── ComidaDatos.kt       # Modelo de local y cálculo de distancia
        ├── ComidaScreen.kt      # Pantalla Comida
        ├── MiViajeDatos.kt      # Base de datos Room: favoritos e historial
        ├── MiViajeScreen.kt     # Pantalla Mi viaje
        ├── Favoritos.kt         # Botones para guardar un lugar
        ├── PlanDatos.kt         # Tablas del plan y orden por cercanía
        ├── PlanScreen.kt        # Pantalla Mi plan
        ├── MisLugaresScreen.kt  # Mis lugares y Nuevo lugar
        ├── Fotos.kt             # Relaciona cada nombre con su foto
        ├── Ubicacion.kt         # Permiso y lectura de la ubicación
        ├── GoogleMaps.kt        # Abre rutas en Google Maps
        └── ui/theme/            # Colores, tipografía y tema
```

## 🎨 Paleta de colores

| Color | Hex | Uso |
|---|---|---|
| ![](https://img.shields.io/badge/-630ED4?style=flat-square&color=630ED4) Primario | `#630ED4` | Color principal: títulos, enlaces e íconos |
| ![](https://img.shields.io/badge/-7C3AED?style=flat-square&color=7C3AED) Contenedor primario | `#7C3AED` | Botones destacados y tarjetas de recomendación |
| ![](https://img.shields.io/badge/-FE932C?style=flat-square&color=FE932C) Secundario | `#FE932C` | *Recomendación rápida*, *Mi plan* y avisos |
| ![](https://img.shields.io/badge/-FFDCC3?style=flat-square&color=FFDCC3) Secundario claro | `#FFDCC3` | Etiquetas de categoría y precio |
| ![](https://img.shields.io/badge/-F8F9FF?style=flat-square&color=F8F9FF) Fondo | `#F8F9FF` | Fondo y superficies del tema |

## 🚀 Cómo ejecutar

**Requisitos:** una versión de Android Studio compatible con Android Gradle Plugin 9.3, el SDK de Android 37, conexión a internet y un emulador o celular con Android 7.0 (API 24) o superior. Si usas un emulador, elige una imagen con Google Play.

1. Clona el repositorio:
   ```bash
   git clone https://github.com/BenyaminDxD/chasky-kotlyn.git
   ```
2. Ábrelo en Android Studio con **File → Open** y espera a que termine la sincronización de Gradle.
3. Elige un emulador o conecta tu celular con la depuración USB activada.
4. Presiona **▶ Run 'app'** y crea una cuenta.

### 🔥 Usar tu propio Firebase

El repositorio ya incluye `app/google-services.json`, que conecta la app con el proyecto de Firebase del equipo. Para usar uno propio:

1. Crea el proyecto, activa el acceso por correo y contraseña y reemplaza `app/google-services.json`: [FIREBASE_PASOS.md](FIREBASE_PASOS.md).
2. Publica las reglas de Firestore y carga los lugares y la comida: [FIREBASE_LUGARES.md](FIREBASE_LUGARES.md).

## 📝 Notas

- **Permisos:** la ubicación se usa para calcular distancias y registrar lugares propios. Si no la autorizas, la app sigue funcionando, pero sin distancias desde donde estás.
- **Sin conexión:** los lugares y la comida se ven con la última copia descargada. Para registrarse, iniciar sesión o abrir la app por primera vez se necesita internet.
- **Distancias:** se calculan en línea recta (fórmula de Haversine); el recorrido real lo da Google Maps.
- **Precios, horarios y calificaciones** son referenciales. Confírmalos antes de viajar.

---

<div align="center">

Hecho con 💜 en Puno, Perú · Universidad Nacional del Altiplano · 2026

</div>
