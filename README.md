# FitTrack Gym — Aplicacion Movil Android (Evaluacion Final)

**Curso:** Desarrollo de Aplicaciones Moviles 2 — IDAT (Escuela de Tecnologia)  
**Docente:** Luis Miguel Pallin Tello  
**Autor:** Jeysson Fernando Perez Rafael  

---

## 1. Descripcion del Proyecto
**FitTrack Gym** es una aplicacion Android nativa desarrollada en **Kotlin** que moderniza el control de entrenamientos personalizados de una cadena de gimnasios con sedes en Huaraz y Lima. Reemplaza el registro manual en hojas y WhatsApp por una solucion **Offline-First** con sincronizacion automatica a la nube, consumo de servicios REST, almacenamiento de evidencias fotograficas y ubicacion de sedes en Google Maps.

### Funcionalidades Implementadas
- **Autenticacion segura con Firebase Authentication:** Login, registro de cuenta, persistencia de sesion activa (`currentUser != null`), acceso restringido y cierre de sesion desde el `NavigationDrawer`.
- **CRUD completo de Entrenamientos:** Registro, busqueda, edicion, eliminacion e historial de rutinas con observaciones del entrenador.
- **Persistencia local Offline-First (Room / SQLite):** Todas las rutinas se guardan localmente primero y persisten al reiniciar la app sin conexion.
- **Sincronizacion automatica sin duplicados:** `NetworkMonitor` detecta la reconexion y `WorkManager` (`SyncWorker`) sincroniza contra Firestore usando UUID deterministico (`SetOptions.merge()`) y bandera `SyncStatus`.
- **Consumo de APIs REST (Retrofit + Coroutines + StateFlow):**
  - Catalogo de ejercicios reales desde **Wger REST API** (`https://wger.de/api/v2/exerciseinfo/`) con cache offline en Room.
  - Consulta de clima en vivo por sede mediante **Open-Meteo API** (`https://api.open-meteo.com/v1/forecast`).
- **Evidencias fotograficas en Firebase Storage:** Compresion JPEG local y carga segura a `progreso/{userId}/{entrenamientoId}.jpg`.
- **Google Maps y Formulario de Contacto:** Visualizacion de sedes con `SupportMapFragment` y registro de consultas en Cloud Firestore.

---

## 2. Arquitectura MVVM + Principios SOLID
```text
com.jeyssonperez.fittrackgym
├── data/
│   ├── firebase/        # FirebaseAuthDataSource, FirestoreDataSource, FirebaseStorageDataSource
│   ├── local/           # Room AppDatabase, Entidades (EntrenamientoEntity, EjercicioCacheEntity), DAOs
│   ├── remote/          # RetrofitClient, FitnessApiService, ClimaApiService, DTOs
│   └── repository/      # Implementaciones de repositorios (Single Source of Truth)
├── di/                  # AppContainer (Inyeccion de dependencias) y ViewModelFactory
├── domain/
│   ├── model/           # Entrenamiento, EjercicioRemoto, Usuario, UiState
│   └── repository/      # Interfaces (Inversion de Dependencias - SOLID)
├── sync/                # NetworkMonitor, SyncWorker (WorkManager), SyncScheduler
└── ui/
    ├── auth/            # LoginActivity, RegistroActivity, AuthViewModel
    ├── main/            # MainActivity (NavigationDrawer + Banner Online/Offline)
    ├── home/            # HomeFragment, HomeViewModel
    ├── entrenamientos/  # EntrenamientosFragment, EntrenamientoAdapter, EntrenamientosViewModel
    ├── ejercicios/      # EjerciciosFragment, EjercicioAdapter, EjerciciosViewModel
    ├── progreso/        # ProgresoFragment, ProgresoAdapter
    └── contacto/        # ContactosFragment (Google Maps + Firestore), ContactosViewModel
```

---

## 3. Configuracion del Entorno
- **Android Studio:** Ladybug (2024.2+) o superior
- **JDK:** 17 (incluido en Android Studio)
- **Android SDK:** `compileSdk = 35`, `targetSdk = 35`, `minSdk = 24`
- **Gradle:** 8.9 / AGP 8.7.3 / Kotlin 2.0.21

## 4. Dependencias Principales
- Material Design 3 (`material:1.12.0`), ViewBinding, SwipeRefreshLayout
- Jetpack Lifecycle ViewModel & Runtime KTX (`2.8.7`)
- Room Database + KSP (`2.6.1`)
- Retrofit + Gson + OkHttp Logging (`2.11.0` / `4.12.0`)
- WorkManager (`2.10.0`)
- Firebase BoM (`33.7.0`): `firebase-auth`, `firebase-firestore`, `firebase-storage`
- Google Maps SDK (`play-services-maps:19.0.0`)
- Glide (`4.16.0`)

---

## 5. Variables de Entorno (`local.properties`)
En la raiz del proyecto, abre o crea `local.properties` y agrega tu clave de Google Maps API:
```properties
sdk.dir=C\:\Users\TU_USUARIO\AppData\Local\Android\Sdk
MAPS_API_KEY=AIzaSyTU_CLAVE_REAL_DE_GOOGLE_CLOUD
```

---

## 6. Configuracion de Firebase
1. Ingresa a [Firebase Console](https://console.firebase.google.com/) y crea un proyecto (ej. `fittrack-gym`).
2. Registra una app Android con el paquete exacto: **`com.jeyssonperez.fittrackgym`**.
3. Descarga tu archivo `google-services.json` y reemplaza el archivo placeholder en `app/google-services.json`.
4. En **Authentication**, habilita el proveedor **Correo electronico / Contrasena**.
5. En **Cloud Firestore**, crea la base de datos y aplica las reglas de `firebase-rules/firestore.rules`.
6. En **Storage**, habilita el bucket y aplica las reglas de `firebase-rules/storage.rules`.

---

## 7. Pasos para Ejecutar el Proyecto
1. Descomprime `FitTrackGym_ProyectoFinal_IDAT.zip` y abre la carpeta en Android Studio (`File > Open`).
2. Reemplaza `app/google-services.json` y agrega `MAPS_API_KEY` en `local.properties`.
3. Haz clic en **Sync Project with Gradle Files**.
4. Conecta un celular Android con depuracion USB o inicia un emulador (API 24+).
5. Presiona **Run (Shift + F10)**.

---

## 8. Pasos para Generar APK y AAB
### Generar APK instalable (pruebas / exposicion):
1. En Android Studio: `Build > Build Bundle(s) / APK(s) > Build APK(s)`.
2. Al finalizar, clic en `locate` (`app/build/outputs/apk/debug/app-debug.apk`).

### Generar AAB / APK firmado para produccion:
1. En Android Studio: `Build > Generate Signed App Bundle or APK...`
2. Selecciona **Android App Bundle (.aab)** o **APK**.
3. Crea o selecciona tu keystore (`.jks`), elige `release` y haz clic en **Create**.
4. El archivo quedara en `app/release/app-release.aab` o `app-release.apk`.

---

## 9. Guia sugerida de Commits en GitHub (para evidencia grupal)
```bash
git init
git add .
git commit -m "feat(core): estructura MVVM + SOLID, Room y configuracion Gradle"
git commit -m "feat(auth): login, registro y persistencia de sesion con Firebase Auth"
git commit -m "feat(workouts): CRUD offline-first de entrenamientos y sincronizacion WorkManager"
git commit -m "feat(rest): consumo API Wger y clima Open-Meteo con Retrofit y cache local"
git commit -m "feat(media-maps): evidencia fotografica en Firebase Storage y sedes con Google Maps"
```
