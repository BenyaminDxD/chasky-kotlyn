<div align="center">

# 🏃 CHASKI — Guía turística de Puno

**App Android para descubrir destinos, sabores y experiencias del altiplano peruano.**

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?logo=android&logoColor=white)

</div>

---

## 📖 Descripción

**Chaski** (del quechua *chasqui*, el mensajero del Tahuantinsuyo) es una aplicación móvil que funciona como guía turística de la región **Puno, Perú**. El usuario se registra, recibe un destino sugerido, conoce la gastronomía típica del altiplano y arma su propio itinerario de viaje.

Proyecto desarrollado en la **Escuela Profesional de Ingeniería de Sistemas** de la **Universidad Nacional del Altiplano (UNA Puno)**.

## ✨ Pantallas

| Pantalla | Qué hace |
|---|---|
| **Bienvenida** | Presenta la app sobre una foto del altiplano, con botones para registrarse o iniciar sesión. |
| **Registro** | Formulario con nombre, edad, correo (opcional), contraseña y el interruptor "¿Es tu primera visita a Puno?". Solo deja continuar si hay nombre y la contraseña tiene 6 caracteres o más. |
| **Inicio** | Muestra un destino sugerido al azar sobre una imagen de fondo, con accesos rápidos a las secciones de la app. |
| **Comida** | Lista de platos típicos de Puno (trucha frita, chairo, pesq'e de quinua, thimpu de carachi, api con pastel, mate de muña, entre otros) con filtros por *Platos*, *Sopas* y *Bebidas*. Con el botón ♥ se guardan los platos para probar. |
| **Mi viaje** | Itinerario personal: agregar destinos, marcarlos como visitados, ver una barra de progreso del viaje y la lista de comidas marcadas con ♥. |

### 📍 Destinos incluidos

| Destino | Ubicación |
|---|---|
| Isla Taquile | Amantaní, Puno |
| Islas Flotantes de los Uros | Puno |
| Catedral de Puno | Puno |
| Llachón | Capachica, Puno |

## 🧭 Flujo de navegación

```mermaid
flowchart LR
    A[Bienvenida] --> B[Registro]
    B --> C[Inicio]
    C --> D[Comida]
    D <--> E[Mi viaje]
```

Después del registro, la pantalla de Bienvenida se quita de la pila de navegación, de modo que el botón *Atrás* no vuelve a ella. En Comida y Mi viaje se muestra una barra de navegación inferior.

## 🛠️ Tecnologías

| Área | Herramienta |
|---|---|
| Lenguaje | Kotlin 2.2 |
| Interfaz | Jetpack Compose + Material 3 |
| Navegación | Navigation Compose con rutas tipadas (`kotlinx.serialization`) |
| Maquetación | ConstraintLayout para Compose (pantalla de Inicio) |
| Íconos | Material Icons Extended |
| Estado | `mutableStateListOf` compartido entre Comida y Mi viaje |
| Compilación | Gradle 9.5 (Kotlin DSL) + Version Catalog (`libs.versions.toml`) |

## 📂 Estructura del proyecto

```
app/src/main/
├── java/com/example/chaski/
│   ├── MainActivity.kt      # Punto de entrada: aplica el tema y carga AppNav
│   ├── AppNav.kt            # NavHost y barra de navegación inferior
│   ├── Rutas.kt             # Objetos @Serializable que definen cada ruta de navegación
│   ├── Destinos.kt          # Modelo Destino y lista de lugares turísticos
│   ├── Pantallas.kt         # BienvenidaScreen y RegistroScreen
│   ├── InicioScreen.kt      # Pantalla principal con el destino sugerido
│   ├── ComidaScreen.kt      # Gastronomía típica con filtros y favoritos
│   ├── MiViajeScreen.kt     # Itinerario personal del viajero
│   ├── ViajeEstado.kt       # Estado compartido entre Comida y Mi viaje
│   └── ui/theme/            # Colores, tipografía y tema de la app
└── res/drawable/            # Fotos de los destinos
```

## 🎨 Paleta de colores

| Color | Hex | Uso |
|---|---|---|
| ![](https://img.shields.io/badge/-630ED4?style=flat-square&color=630ED4) Primario | `#630ED4` | Títulos, botones principales |
| ![](https://img.shields.io/badge/-7C3AED?style=flat-square&color=7C3AED) Contenedor primario | `#7C3AED` | Botones, filtros seleccionados, degradados |
| ![](https://img.shields.io/badge/-FE932C?style=flat-square&color=FE932C) Secundario | `#FE932C` | Recomendaciones y barra de progreso |
| ![](https://img.shields.io/badge/-FFDCC3?style=flat-square&color=FFDCC3) Secundario claro | `#FFDCC3` | Tarjetas de progreso e íconos de comida |
| ![](https://img.shields.io/badge/-F8F9FF?style=flat-square&color=F8F9FF) Fondo | `#F8F9FF` | Fondo de las pantallas |

## 🚀 Cómo ejecutar

**Requisitos:** Android Studio (versión reciente), JDK 17 o superior y un emulador o celular con Android 7.0 (API 24) o superior.

1. Clona el repositorio:
   ```bash
   git clone https://github.com/BenyaminDxD/chasky-kotlyn.git
   ```
2. Ábrelo en Android Studio con **File → Open** y espera a que termine la sincronización de Gradle.
3. Elige un emulador o conecta tu celular con la depuración USB activada.
4. Presiona **▶ Run 'app'**.

## 📝 Notas

- Los favoritos y el itinerario se guardan en memoria, así que se reinician al cerrar la app.
- El registro es local: valida los campos del formulario, pero no envía los datos a ningún servidor.

---

<div align="center">

Hecho con 💜 en Puno, Perú · Universidad Nacional del Altiplano · 2026

</div>
