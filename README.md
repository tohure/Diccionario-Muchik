# Diccionario Muchik

> Enciclopedia digital multiplataforma de la lengua Muchik (Yunga) — léxico, gramática, sistema numérico, quiz interactivo e historia de la lengua costera del antiguo Perú.

[![CI](https://github.com/tohure/Diccionario-Muchik/actions/workflows/ci.yml/badge.svg)](https://github.com/tohure/Diccionario-Muchik/actions/workflows/ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4?logo=jetpackcompose&logoColor=white)
![AGP](https://img.shields.io/badge/AGP-9.5.3-3DDC84?logo=android&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-9.9.3-02303A?logo=gradle&logoColor=white)
![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android&logoColor=white)
![iOS](https://img.shields.io/badge/iOS-15%2B-000000?logo=apple&logoColor=white)
![Desktop](https://img.shields.io/badge/Desktop-JVM%2021-007396?logo=openjdk&logoColor=white)
![Web](https://img.shields.io/badge/Web-WASM-654FF0?logo=webassembly&logoColor=white)
![Koin](https://img.shields.io/badge/Koin-4.2.2-F97316?logoColor=white)
![Room](https://img.shields.io/badge/Room-3.0.3-green?logo=sqlite&logoColor=white)
![Ktor](https://img.shields.io/badge/Ktor-3.6.2-0095D5?logo=ktor&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-yellow)

---

## Funcionalidades

- **Diccionario interactivo**: búsqueda instantánea en Muchik o Español (FTS5 en plataformas nativas), filtro por categorías, gráfico de distribución semántica y alternancia entre vista de **Tarjetas** y **Lista**.
- **Significado e historia**: contexto histórico y cultural de la lengua Muchik.
- **Gramática Muchik**: derivación, saludos (*regla del peño*), posposiciones espaciales, conjugación verbal, sintaxis, posesión inalienable y evolución fonética.
- **Sistema numérico Moche**: prefijos base de 10 en 10, clasificadores numerales y ejemplos prácticos.
- **Quiz de vocabulario**: práctica interactiva de términos con puntaje en tiempo real.
- **Sincronización offline-first**: actualización remota contra Supabase sobre la base local en Room 3.
- **UI adaptativa y Material 3 Expressive**: navegación responsiva (drawer en móvil y rail en pantallas anchas `> 600dp`), soporte *edge-to-edge* y animaciones expresivas.

---

## Plataformas

| Plataforma | Estado | Datos |
|------------|--------|-------|
| Android (API 24+, compileSdk 37.2, target 37) | ✅ | Room 3 + sync con Supabase |
| iOS (15+) | ✅ | Room 3 + sync con Supabase |
| Desktop (JVM 21) | ✅ | Room 3 + sync con Supabase |
| Web (WASM) | ✅ | Corpus estático en memoria (sin sync) |

---

## Stack tecnológico

| Capa | Tecnología |
|------|------------|
| UI | Compose Multiplatform 1.13.0 + Material 3 Expressive (`material3` 1.13.0) |
| Lenguaje y Build | Kotlin 2.5.0, Gradle 9.9.3, AGP 9.5.3, KSP 2.3.12 |
| Arquitectura | Clean Architecture + MVVM |
| DI | Koin 4.2.2 |
| Navegación | Navigation Compose 2.10.0 |
| Base de datos local | Room 3.0.3 Multiplatform (FTS5 + SQLite Bundled 2.7.1) y DataStore 1.3.0 |
| Red y serialización | Ktor 3.6.2 + `kotlinx-serialization` 1.13.0 |
| Backend | Supabase (PostgreSQL REST, configurado vía BuildKonfig 0.24.1) |
| Calidad y testing | ktlint 15.0.1, `kotlin-test`, `kotlinx-coroutines-test` 1.11.0, Android Journeys (E2E agéntico) |
| Fuente emoji (Web) | NotoColorEmoji (COLR/CPAL vía Compose Resources) |

> ⚠️ `org.jetbrains.compose.material3` sigue su propio esquema de versiones. Al actualizar Compose Multiplatform,
> verifica también `compose-material3` en `gradle/libs.versions.toml` según la tabla *Libraries* del
> [CHANGELOG de Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform/blob/master/CHANGELOG.md).
> Una versión desalineada puede compilar y fallar en runtime con `AbstractMethodError`.

---

## Estructura del proyecto

```
├── androidApp/              # Shell Android — inicializa Koin y llama App()
│   └── src/journeysTest/    # Pruebas E2E agénticas con Android Journeys (.journey.xml)
├── iosApp/                  # Proyecto Xcode (iOS 15+)
├── desktopApp/              # Shell Desktop (JVM 21)
├── webApp/                  # Shell Web (WASM)
├── shared/                  # 99% del código — UI + lógica + datos
│   └── src/
│       ├── commonMain/      # Compose UI, features, Clean Architecture, Koin, Room 3
│       ├── commonTest/      # Pruebas unitarias compartidas
│       ├── androidMain/     # Ruta de BD, DataStore y engine OkHttp
│       ├── iosMain/         # Ruta de BD, DataStore y engine Darwin
│       ├── jvmMain/         # Ruta de BD (~/.muchik), DataStore y engine CIO
│       └── wasmJsMain/      # Repositorio en memoria, sync desactivado, fuente emoji
├── .github/workflows/       # Pipeline CI (ktlint, jvmTest, compile Android & iOS)
├── .githooks/               # Hook pre-commit (ktlintCheck)
└── specs/                   # Especificaciones y planes de implementación
```

---

## Configuración y ejecución local

### Configuración inicial (opcional)
- **Git hooks** (ejecuta `ktlintCheck` antes de cada commit):
  ```bash
  ./gradlew setupGitHooks
  ```
- **Sync con Supabase** (opcional; sin variables usa el corpus embebido): define `SUPABASE_URL` y `SUPABASE_PUBLISHABLE_KEY` como variables de entorno o en `local.properties`.

### Android
```bash
./gradlew :androidApp:installDebug
```

### Desktop (JVM)
```bash
./gradlew :desktopApp:run
```

### Web (WASM)
```bash
./gradlew :webApp:wasmJsBrowserDevelopmentRun
```

### iOS
Abre `iosApp/iosApp.xcodeproj` en Xcode, o verifica el framework compartido con:
```bash
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
```

### Build completo
```bash
./gradlew clean build
```

---

## Testing y verificación antes de un PR

Todo el código compartido vive en `shared`, así que un cambio puede romper una plataforma aunque las otras compilen.
Verifica cada objetivo antes de abrir un PR:

```bash
./gradlew ktlintCheck :shared:jvmTest
./gradlew :androidApp:assembleDebug
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
./gradlew :webApp:wasmJsBrowserDevelopmentExecutableDistribution
./gradlew :desktopApp:jar
```

### Pruebas E2E agénticas (Android Journeys)
Los flujos críticos de usuario en lenguaje natural viven en `androidApp/src/journeysTest/` (por ejemplo, `my_first_journey.journey.xml`).
Se ejecutan contra un emulador o dispositivo conectado desde **Android Studio** (Agent / Journeys) o mediante `android` CLI + `adb`.

### Notas de build
- Si Web falla con *"Lock file was changed"* después de actualizar dependencias, ejecuta
  `./gradlew kotlinWasmUpgradeYarnLock` y versiona `kotlin-js-store/`.
- El build `release` de Android usa R8 (`isMinifyEnabled = true`, `isShrinkResources = true`).

---

## Sobre la lengua Muchik

El **Muchik** (también llamado Yunga o Mochica) fue la lengua de los pueblos que habitaron
la costa norte del Perú durante siglos. Clasificada como lengua aislada, se extinguió como
lengua materna a principios del siglo XX. Este proyecto busca digitalizar y preservar su
corpus léxico documentado.

---

## Licencia

Distribuido bajo licencia **MIT**.
