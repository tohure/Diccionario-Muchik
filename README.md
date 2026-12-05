# Diccionario Muchik

> Enciclopedia digital de la lengua Muchik (Yunga) — léxico, gramática e historia de la lengua costera del antiguo Perú.

[![CI](https://github.com/tohure/Diccionario-Muchik/actions/workflows/ci.yml/badge.svg)](https://github.com/tohure/Diccionario-Muchik/actions/workflows/ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.12.2-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android&logoColor=white)
![iOS](https://img.shields.io/badge/iOS-15%2B-000000?logo=apple&logoColor=white)
![Desktop](https://img.shields.io/badge/Desktop-JVM%2021-007396?logo=openjdk&logoColor=white)
![Web](https://img.shields.io/badge/Web-WASM-654FF0?logo=webassembly&logoColor=white)
![Koin](https://img.shields.io/badge/Koin-4.2.2-F97316?logoColor=white)
![Room](https://img.shields.io/badge/Room-3.0.3-green?logo=sqlite&logoColor=white)
![Ktor](https://img.shields.io/badge/Ktor-3.6.1-0095D5?logo=ktor&logoColor=white)
![AGP](https://img.shields.io/badge/AGP-9.5.1-3DDC84?logo=android&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-yellow)

---

## Plataformas

| Plataforma | Estado | Datos |
|------------|--------|-------|
| Android (API 24+, target 37) | ✅ | Room + sync con Supabase |
| iOS (15+) | ✅ | Room + sync con Supabase |
| Desktop (JVM 21) | ✅ | Room + sync con Supabase |
| Web (WASM) | ✅ | Corpus estático en memoria (sin sync) |

---

## Stack tecnológico

| Capa | Tecnología |
|------|------------|
| UI | Compose Multiplatform 1.12.2 + Material 3 Expressive (`material3` 1.12.0-alpha03) |
| Arquitectura | Clean Architecture + MVVM |
| DI | Koin 4.2.2 |
| Navegación | Navigation Compose 2.10.0 |
| Base de datos local | Room 3 Multiplatform (FTS5 para búsqueda por prefijos) |
| Red | Ktor 3.6.1 |
| Backend | Supabase (PostgreSQL REST) |
| Fuente emoji (Web) | NotoColorEmoji (COLR/CPAL vía Compose Resources) |

> ⚠️ `org.jetbrains.compose.material3` usa su propio esquema de versiones. Al subir Compose Multiplatform,
> actualiza también `compose-material3` en `gradle/libs.versions.toml` según la tabla *Libraries* del
> [CHANGELOG de Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform/blob/master/CHANGELOG.md).
> Una versión desalineada compila, pero la app crashea en runtime con `AbstractMethodError`.

---

## Estructura del proyecto

```
├── androidApp/          # Shell Android — inicializa Koin y llama App()
├── iosApp/              # Proyecto Xcode
├── desktopApp/          # Shell Desktop (JVM)
├── webApp/              # Shell Web (WASM)
├── shared/              # 99% del código — UI + lógica + datos
│   └── src/
│       ├── commonMain/  # Compose UI, Clean Architecture, Koin, Room
│       │                #   core/di/DataModule.kt: bindings comunes de Room + sync
│       ├── androidMain/ # Ruta de la BD, DataStore y engine OkHttp
│       ├── iosMain/     # Ruta de la BD, DataStore y engine Darwin
│       ├── jvmMain/     # Ruta de la BD (~/.muchik), DataStore y engine CIO
│       └── wasmJsMain/  # Repositorio en memoria, sync desactivado, fuente emoji
└── specs/               # Especificaciones y plan de implementación
```

---

## Ejecución local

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

## Verificación antes de un PR

Todo el código vive en `shared`, así que un cambio puede romper una plataforma aunque las otras compilen.
Verifica cada una por separado:

```bash
./gradlew :androidApp:assembleDebug
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
./gradlew :webApp:wasmJsBrowserDevelopmentExecutableDistribution
./gradlew :desktopApp:jar
./gradlew ktlintCheck :shared:jvmTest
```

- Si Web falla con *"Lock file was changed"* después de actualizar dependencias, ejecuta
  `./gradlew kotlinWasmUpgradeYarnLock` y versiona `kotlin-js-store/`.
- El build `release` de Android usa R8 (minify + shrink resources).

Las mejoras identificadas y aún no implementadas están en [PENDIENTES.md](PENDIENTES.md).

---

## Sobre la lengua Muchik

El **Muchik** (también llamado Yunga o Mochica) fue la lengua de los pueblos que habitaron
la costa norte del Perú durante siglos. Clasificada como lengua aislada, se extinguió como
lengua materna a principios del siglo XX. Este proyecto busca digitalizar y preservar su
corpus léxico documentado.

---

## Licencia

MIT License — ver [LICENSE](LICENSE) para detalles.
