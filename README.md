<div align="center">

# 🏃 CHASKI — Guía turística de Puno

**App Android para descubrir rutas, sabores y experiencias del altiplano peruano.**

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?logo=android&logoColor=white)

</div>

---

## 📖 Descripción

**Chaski** (del quechua *chasqui*, el mensajero del Tahuantinsuyo) es una aplicación móvil que funciona como guía turística de la región **Puno, Perú**. El usuario se registra y llega a una pantalla de inicio que le sugiere un destino turístico y le da acceso rápido a las secciones de la app.

Proyecto desarrollado en la **Escuela Profesional de Ingeniería de Sistemas** de la **Universidad Nacional del Altiplano (UNA Puno)**.

## ✨ Pantallas

| Pantalla | Qué hace |
|---|---|
| **Bienvenida** | Presenta la app sobre una foto de Llachón con el lema *"Tu guía inteligente por Puno"* y dos opciones: **Registrarse** o **Ya tengo cuenta → Iniciar sesión**. |
| **Registro** | Formulario con nombre completo, edad, correo electrónico (opcional), contraseña y el interruptor *"¿Es tu primera visita a Puno?"*. El botón **Continuar** solo se activa si hay nombre y la contraseña tiene 6 caracteres o más. |
| **Inicio** | Sobre una foto de la Isla Taquile muestra un **destino sugerido** elegido al azar y cuatro accesos: *Viajar — Rutas turísticas*, *Puno ciudad — Comer y salir*, *Recomendación rápida* y *Explorar todos los lugares de la región*. |

### 📍 Destinos incluidos

| Destino | Ubicación | Descripción |
|---|---|---|
| Isla Taquile | Amantaní, Puno | Isla quechua famosa por su textilería, Patrimonio Cultural Inmaterial UNESCO. |
| Islas Flotantes de los Uros | Puno | Islas artificiales de totora habitadas por la etnia Uros. |
| Catedral de Puno | Puno | Catedral de 1757 construida sobre el antiguo sitio ceremonial *Supay Kancha*. |
| Llachón | Capachica, Puno | Comunidad quechua pionera en turismo vivencial: miradores, kayak y textilería. |

## 🧭 Navegación

```mermaid
flowchart LR
    A[Bienvenida] -->|Registrarse / Iniciar sesión| B[Registro]
    B -->|Continuar| C[Inicio]
```

- Al pulsar **Continuar** en Registro, la pantalla de Bienvenida se quita de la pila de navegación, de modo que el botón *Atrás* no vuelve a ella.
- Las rutas se definen como objetos `@Serializable` en `Rutas.kt` (navegación con tipos seguros).
- `AppNav.kt` incluye una barra de navegación inferior con seis pestañas (*Inicio, Rutas, Explorar, Comida, Mi viaje, Árbol*), que se oculta en Bienvenida, Registro e Inicio.

## 🛠️ Tecnologías

| Área | Herramienta |
|---|---|
| Lenguaje | Kotlin 2.2 |
| Interfaz | Jetpack Compose + Material 3 |
| Navegación | Navigation Compose con rutas tipadas (`kotlinx.serialization`) |
| Maquetación | ConstraintLayout para Compose (pantalla de Inicio) |
| Íconos | Material Icons Extended |
| Compilación | Gradle 9.5 (Kotlin DSL) + Version Catalog (`libs.versions.toml`) |

## 📂 Estructura del proyecto

```
app/src/main/
├── java/com/example/chaski/
│   ├── MainActivity.kt      # Punto de entrada: aplica el tema y carga AppNav
│   ├── AppNav.kt            # NavHost, pestañas y barra de navegación inferior
│   ├── Rutas.kt             # Objetos @Serializable que definen cada ruta
│   ├── Destinos.kt          # Modelo Destino y lista de lugares turísticos
│   ├── Pantallas.kt         # BienvenidaScreen y RegistroScreen
│   ├── InicioScreen.kt      # Pantalla principal con destino sugerido y accesos rápidos
│   └── ui/theme/            # Colores, tipografía y tema de la app
└── res/drawable/            # Fotos de los destinos
```

## 🎨 Paleta de colores

| Color | Hex | Uso |
|---|---|---|
| ![](https://img.shields.io/badge/-630ED4?style=flat-square&color=630ED4) Primario | `#630ED4` | Título y botón *Continuar* del Registro |
| ![](https://img.shields.io/badge/-7C3AED?style=flat-square&color=7C3AED) Contenedor primario | `#7C3AED` | Botón *Registrarse*, botón *Viajar* e ícono del logo |
| ![](https://img.shields.io/badge/-FE932C?style=flat-square&color=FE932C) Secundario | `#FE932C` | Botón *Recomendación rápida* |
| ![](https://img.shields.io/badge/-FFDCC3?style=flat-square&color=FFDCC3) Secundario claro | `#FFDCC3` | Ícono de ubicación del destino sugerido |
| ![](https://img.shields.io/badge/-F8F9FF?style=flat-square&color=F8F9FF) Fondo | `#F8F9FF` | Fondo y superficies del tema |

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

- El registro es local: valida los campos del formulario, pero no guarda ni envía los datos a ningún servidor.
- Las secciones *Rutas, Explorar, Comida, Mi viaje* y *Árbol* ya están definidas en la navegación, pero sus pantallas todavía no están implementadas.

---

<div align="center">

Hecho con 💜 en Puno, Perú · Universidad Nacional del Altiplano · 2026

</div>
