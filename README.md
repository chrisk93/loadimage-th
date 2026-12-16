# Captura de Foto — Prueba Técnica Android

Aplicación Android nativa, escrita en **Kotlin** con **Jetpack Compose**, que permite:

- Tomar una fotografía con la cámara del dispositivo.
- Asignarle un **nombre** y una **descripción** y guardar la **ruta de la imagen** en una base de datos local **Room**.
- Consultar el **listado de fotos** guardadas y ver el detalle de cada una (solo lectura).
- Consultar la **temperatura actual** de Bogotá desde un servicio REST (Open-Meteo) con **Retrofit**.

---

## Tabla de contenido

1. [Capturas y demo](#capturas-y-demo)
2. [Funcionalidades](#funcionalidades)
3. [Arquitectura](#arquitectura)
4. [Organización del proyecto](#organización-del-proyecto)
5. [Navegación](#navegación)
6. [Capa de datos](#capa-de-datos)
7. [Dependencias](#dependencias)
8. [Requisitos y ejecución](#requisitos-y-ejecución)
9. [Pruebas](#pruebas)
10. [Decisiones técnicas](#decisiones-técnicas)
11. [Fuera de alcance](#fuera-de-alcance)
12. [Documentación adicional](#documentación-adicional)

---

## Capturas y demo

| Pantalla principal | Cámara del sistema | Formulario de nueva foto |
|:---:|:---:|:---:|
| <img src="docs/screenshots/home.png" alt="Pantalla principal" width="250"/> | <img src="docs/screenshots/camera.png" alt="Vista de cámara" width="250"/> | <img src="docs/screenshots/photo_form.png" alt="Formulario de nueva foto" width="250"/> |

**Video de la funcionalidad:** [docs/screenshots/demo.mp4](docs/screenshots/demo.mp4)

---

## Funcionalidades

| Pantalla                                 | Descripción |
|------------------------------------------|-------------|
| **Principal** (`HomeScreen`)             | Tres botones: **Tomar foto**, **Listado de fotos** y **Leer REST**. |
| **Captura de foto**                      | Abre la cámara nativa del sistema, que muestra su vista previa para aceptar o repetir la foto. Si se acepta, navega al formulario; si se cancela, se borra el archivo temporal y se permanece en la pantalla principal. |
| **Formulario** (`PhotoFormScreen`)       | Muestra la foto capturada, dos campos (nombre y descripción) y el botón **Aceptar**, que guarda el registro en Room y vuelve a la pantalla principal. Si se sale sin guardar, la imagen se elimina para no dejar archivos huérfanos. |
| **Listado de fotos** (`PhotoListScreen`) | Lista los nombres de las fotos guardadas (las más recientes primero). Al tocar un elemento se abre el detalle: la misma pantalla del formulario en modo **solo lectura** (sin botón Aceptar). Si el nombre está vacío se muestra `empty`. |
| **Estado del tiempo** (`WeatherScreen`)  | Muestra la temperatura actual (`current_weather.temperature`) obtenida de Open-Meteo. Maneja los estados de carga, éxito y error, con un botón **Reintentar**. |

---

## Arquitectura

El proyecto usa **MVVM** (Model–View–ViewModel) con flujo de datos unidireccional, en una sola Activity con Navigation Compose.

```
┌────────────────┐   eventos    ┌──────────────┐   llamadas   ┌──────────────┐
│  Composable    │ ───────────► │  ViewModel   │ ───────────► │  Repository  │
│  (View, UI)    │              │  (estado)    │              │  (datos)     │
└────────────────┘ ◄─────────── └──────────────┘ ◄─────────── └──────┬───────┘
                     StateFlow                     Flow/suspend      │
                                                                     ▼
                                              Room · Retrofit · Archivos (filesDir)
```

### Capas

- **UI (View):** Composables de Jetpack Compose sin lógica de negocio. Observan el estado del ViewModel (`StateFlow` → `collectAsState`) y le envían eventos.
- **ViewModel:** guarda el estado de cada pantalla y ejecuta las acciones con corrutinas (`viewModelScope`). No depende de Navigation ni de `Context`, por lo que se puede probar con pruebas unitarias en la JVM. Los argumentos de ruta (`imagePath`, `photoId`) llegan como parámetros de su factory.
- **Data (Model):** repositorios concretos que encapsulan las fuentes de datos:
  - `PhotoRepository` → Room (`PhotoDao`) + archivos de imagen (`PhotoFileStorage`).
  - `WeatherRepository` → Retrofit (`WeatherApi`).

### Inyección de dependencias

DI **manual** con un `AppContainer`, creado en la clase `Application` (`PhotoApp`). Expone la base de datos, el almacenamiento de archivos y los repositorios, todos inicializados de forma perezosa (`by lazy`). Cada ViewModel se crea con `viewModelFactory { initializer { ... } }`, que obtiene el contenedor mediante `APPLICATION_KEY`.

> Se eligió DI manual en lugar de Hilt porque la app es pequeña y tiene pocas dependencias.

---

## Organización del proyecto

Proyecto de un solo módulo (`:app`), paquete `com.thomas`:

```
app/src/main/java/com/thomas
├── PhotoApp.kt                    # Application: crea el AppContainer
├── AppContainer.kt                # DI manual (Room, Retrofit, repositorios)
├── MainActivity.kt                # Única Activity: Theme + Scaffold + AppNavHost
├── data
│   ├── local
│   │   ├── PhotoEntity.kt         # Entidad Room (tabla "photos")
│   │   ├── PhotoDao.kt            # insert, getAll (Flow), getById
│   │   └── AppDatabase.kt         # Base de datos Room (versión 1)
│   ├── remote
│   │   ├── WeatherApi.kt          # Interfaz Retrofit + creación del cliente
│   │   └── WeatherResponse.kt     # DTO (current_weather.temperature)
│   ├── PhotoFileStorage.kt        # Crea y borra archivos de imagen (java.io)
│   ├── PhotoRepository.kt
│   └── WeatherRepository.kt
└── ui
    ├── navigation/AppNavHost.kt   # Rutas type-safe + NavHost
    ├── home/                      # HomeScreen, HomeViewModel
    ├── photo/                     # PhotoFormScreen, PhotoFormViewModel, PhotoDetailViewModel
    ├── photos/                    # PhotoListScreen, PhotoListViewModel
    ├── weather/                   # WeatherScreen, WeatherViewModel
    └── theme/                     # Color.kt, Theme.kt, Type.kt

app/src/test/java/com/thomas       # Pruebas unitarias (JVM)
├── data/                          # PhotoFileStorageTest, PhotoRepositoryTest, remote/WeatherApiTest
├── ui/                            # Pruebas de cada ViewModel
└── testutil/                      # FakePhotoDao, MainDispatcherRule

docs
└── screenshots/                   # Capturas y video de la app
```

---

## Navegación

Se usa **una sola Activity** (`MainActivity`) y **Navigation Compose** con rutas type-safe (`@Serializable`). Cada "Activity" de los requerimientos es una pantalla del `NavHost`:

| Ruta                           | Pantalla                       | RF    |
|--------------------------------|--------------------------------|-------|
| `Home`                         | HomeScreen                     | RF-01 |
| `PhotoForm(imagePath: String)` | PhotoFormScreen (edición)      | RF-03 |
| `PhotoList`                    | PhotoListScreen                | RF-04 |
| `PhotoDetail(photoId: Long)`   | PhotoFormScreen (solo lectura) | RF-04 |
| `Weather`                      | WeatherScreen                  | RF-05 |

```
Home ──[Tomar foto]──► Cámara del sistema ──aceptar──► PhotoForm ──[Aceptar]──► Home
                              └──cancelar──► Home (se borra el archivo)
Home ──[Listado de fotos]──► PhotoList ──[item]──► PhotoDetail
Home ──[Leer REST]──► Weather
```

---

## Capa de datos

### Room — tabla `photos`

| Campo         | Tipo   | Notas                       |
|---------------|--------|-----------------------------|
| `id`          | Long   | Clave primaria autogenerada |
| `name`        | String | Nombre de la foto           |
| `description` | String | Descripción corta           |
| `imagePath`   | String | Ruta absoluta del archivo   |

### Imágenes

- Se guardan en el almacenamiento **privado** de la app: `filesDir/photos/photo_<timestamp>.jpg`. En Room solo se guarda la ruta.
- La cámara recibe la `Uri` del archivo mediante un `FileProvider` (`${applicationId}.fileprovider`, configurado en `res/xml/file_paths.xml`).
- La ruta de la foto pendiente se guarda en `SavedStateHandle`, porque el sistema puede cerrar el proceso mientras la cámara está abierta.

### API REST — Open-Meteo

- Base URL: `https://api.open-meteo.com/`
- Endpoint (fijo, tal como lo define el SPEC):

```
GET v1/forecast?latitude=4.7110&longitude=-74.0721&current_weather=true
    &daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max
    &timezone=America%2FBogota
```

- Solo se modela `current_weather.temperature`; el resto del JSON se ignora (`ignoreUnknownKeys = true`).

### Permisos

| Permiso    | Motivo |
|------------|--------|
| `INTERNET` | Consumo del servicio del clima. |

No se declara `CAMERA`: la foto se toma con la app de cámara del sistema (`ACTION_IMAGE_CAPTURE`), y declararlo sin concederlo hace fallar ese intent. Tampoco se necesitan permisos de almacenamiento.

---

## Dependencias

Las versiones se gestionan en `gradle/libs.versions.toml` (version catalog).

### Librerías de la app

| Librería | Versión | Uso |
|----------|---------|-----|
| Jetpack Compose BOM (`ui`, `material3`, `ui-tooling`) | 2026.02.01 | Interfaz de usuario |
| `androidx.activity:activity-compose` | 1.13.0 | Integración de Compose con la Activity y `ActivityResultContracts.TakePicture` |
| `androidx.core:core-ktx` | 1.19.0 | Extensiones de Kotlin y `FileProvider` |
| `androidx.lifecycle:lifecycle-runtime-ktx` / `lifecycle-viewmodel-compose` | 2.11.1 | ViewModel, `viewModelScope`, `SavedStateHandle` |
| `androidx.navigation:navigation-compose` | 2.10.2 | Navegación entre pantallas (rutas type-safe) |
| `androidx.room:room-runtime` / `room-ktx` / `room-compiler` (KSP) | 2.8.4 | Base de datos local |
| `com.squareup.retrofit2:retrofit` | 3.0.0 | Cliente HTTP |
| `com.squareup.retrofit2:converter-kotlinx-serialization` | 3.0.0 | Convertidor JSON para Retrofit |
| `org.jetbrains.kotlinx:kotlinx-serialization-json` | 1.9.0 | Serialización JSON y rutas de navegación |
| `io.coil-kt.coil3:coil-compose` | 3.3.0 | Carga de la imagen desde archivo (`AsyncImage`) |

### Librerías de pruebas

| Librería | Versión | Uso |
|----------|---------|-----|
| `junit:junit` | 4.13.2 | Pruebas unitarias |
| `org.jetbrains.kotlinx:kotlinx-coroutines-test` | 1.10.2 | Pruebas de corrutinas y ViewModels |
| `com.squareup.okhttp3:mockwebserver` | 4.12.0 | Simular el servicio REST |
| `androidx.test.ext:junit`, `espresso-core`, `compose ui-test-junit4` | 1.3.0 / 3.7.0 / BOM | Pruebas instrumentadas (plantilla) |

### Plugins de Gradle

- `com.android.application`
- `org.jetbrains.kotlin.plugin.compose`
- `org.jetbrains.kotlin.plugin.serialization`
- `com.google.devtools.ksp`

---

## Requisitos y ejecución

### Requisitos

- Android Studio reciente, compatible con AGP 9.2.
- JDK 21 (Gradle lo descarga automáticamente con el *toolchain resolver* si no está instalado).
- Android SDK con la API 37.
- Emulador o dispositivo con Android 7.0 (API 24) o superior, con una **app de cámara** y **conexión a internet**.

### Compilar e instalar

```bash
# Compilar el APK de debug
./gradlew assembleDebug

# Instalar en un dispositivo/emulador conectado
./gradlew installDebug
```

El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`.

También se puede abrir la carpeta del proyecto en Android Studio y ejecutar la configuración **app**.

---

## Pruebas

Pruebas unitarias en la JVM (`app/src/test`), con JUnit 4, `kotlinx-coroutines-test` y MockWebServer:

```bash
./gradlew testDebugUnitTest
```


| Clase de prueba | Qué valida |
|-----------------|------------|
| `PhotoFileStorageTest` | Creación del directorio y de archivos con nombres únicos; borrado de archivos. |
| `PhotoRepositoryTest` | Guardado y lectura con un DAO falso; guardado con campos vacíos; `getById`; borrado de la imagen. |
| `WeatherApiTest` | URL exacta del SPEC, parseo de la respuesta (`13.9`), error HTTP 500 y JSON sin `current_weather`. |
| `HomeViewModelTest` | Preparación del archivo de la foto y resultado de la cámara (aceptar / cancelar). |
| `PhotoFormViewModelTest` | Edición de campos, guardado en Room, que un doble clic en Aceptar inserte una sola vez y borrado de la imagen si se sale sin guardar. |
| `PhotoDetailViewModelTest` | Carga de la foto por `id` y estado vacío para un `id` inexistente. |
| `PhotoListViewModelTest` | Listado vacío y actualización tras insertar (más recientes primero). |
| `WeatherViewModelTest` | Transiciones `Loading → Success` y `Loading → Error`. |
