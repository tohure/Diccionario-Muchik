# Pendientes

Mejoras identificadas pero **no implementadas todavía**, para no arriesgar la versión Android que hoy funciona.
Antes de implementar cualquiera, leer las reglas de la sección final.

---

## Mejoras de UI

Todas usan solo APIs de Compose Multiplatform en `commonMain` (funcionan igual en Android, iOS, Desktop y Web) y **solo colores de la paleta actual** (`core/design/Color.kt`).

1. **Transiciones entre secciones** — Fade + leve desplazamiento horizontal al navegar entre Diccionario, Gramática, Quiz, etc., en lugar del corte seco.
   _Dónde:_ `enterTransition` / `exitTransition` del `NavHost` en `App.kt`.

2. **Top bar que se oculta al hacer scroll** — Se esconde al bajar y reaparece al subir (`TopAppBarDefaults.enterAlwaysScrollBehavior()` + `Modifier.nestedScroll`).
   _Dónde:_ `App.kt` y `core/navigation/MuchikTopBar.kt`.
   ⚠️ Fijar `scrolledContainerColor = OffWhite`: si no, M3 aplica su color por defecto al hacer scroll y rompe la paleta.

3. **Buscador más cómodo** — Botón ✕ para limpiar el texto, acción "Buscar" del teclado que lo cierra (`ImeAction.Search` + `LocalSoftwareKeyboardController`) y ocultar el teclado al hacer scroll en los resultados.
   _Dónde:_ `SearchAndFilterRow` en `DictionaryScreen.kt`.

4. **Botón "volver arriba"** — Visible solo tras bajar varias entradas (414 en total), color `Clay`. Usar `derivedStateOf { firstVisibleItemIndex > N }` para no recomponer en cada frame de scroll.
   _Dónde:_ `DictionaryScreen.kt` (el `LazyGridState` ya está elevado en `DictionaryScreen`; basta con leerlo).

5. ~~**Transición suave entre vista Tarjetas y Lista** — `Crossfade` sobre `state.viewMode`.~~
   _Descartada:_ Tarjetas y Lista ya comparten un solo `LazyVerticalGrid`; un `Crossfade` volvería a
   componer dos grids a la vez y perdería la posición del scroll. Los ítems ya usan `animateItem()`.

6. **Quiz con respuestas animadas** — Colores de opción con `animateColorAsState`, feedback correcto/incorrecto con `AnimatedVisibility` y vibración breve con `LocalHapticFeedback` (en Web no hace nada). Mantener los verdes/rojos actuales.
   _Dónde:_ `QuizOptionButton.kt` y `QuizScreen.kt`.

7. **Contador de Números animado y accesible** — `AnimatedContent` con deslizamiento vertical según la dirección (+/−), y `contentDescription` "Restar"/"Sumar" en los botones (hoy los lectores de pantalla leen "menos"/"más").
   _Dónde:_ `NumberCounter.kt` (strings nuevos en `composeResources`).

8. **Flecha del selector de categoría animada** — Rotación animada de ▼ al abrir/cerrar el menú.
   _Dónde:_ `CategoryDropdown.kt`.

---

## Técnicos

- **El sync incremental casi nunca reporta "Ya estás al día".** `SyncApiService.fetchSince` filtra con `gte.<último updated_at>`, así que siempre vuelve a traer al menos el último registro. Cambiarlo a `gt` lo arregla, pero se perderían registros con exactamente el mismo `updated_at`. Decidir si se cambia a `gt` y se asume el riesgo, o se usa otra estrategia (p. ej. `gte` + descartar IDs ya conocidos).
- **Baseline Profiles** para Android (arranque en frío y scroll del diccionario). Requiere un módulo `:baselineprofile` nuevo.
- **Probar en un dispositivo el release firmado.** R8 (`isMinifyEnabled`/`isShrinkResources`) está activo y el `assembleRelease` compila, pero el APK aún no se ha ejecutado firmado. Verificar sync con Supabase (kotlinx.serialization), Room y Koin.
- **Room en Web.** Web usa hoy `DictionaryRepositoryImpl` en memoria y `NoOpSyncRepository`. Pendiente: Room con worker WASM para tener búsqueda FTS y sync también en Web.

---

## Fuera de alcance (decisión explícita)

- **Tema oscuro:** requeriría definir una paleta nueva. La paleta actual es parte de la identidad del proyecto (lenguas de la región Lambayeque) y no se modifica.
- **Cambios de tipografía o de formas:** son parte de la identidad visual del prototipo original.

---

## Reglas para implementar cualquier pendiente

- No cambiar la paleta. Los componentes M3 que traen colores por defecto (`scrolledContainerColor`, `surfaceContainer*`, FABs) deben recibir colores de la paleta explícitamente.
- Solo APIs de `commonMain`; nada específico de una plataforma en la UI compartida.
- Antes de dar algo por terminado, verificar **cada plataforma por separado**:

  ```bash
  ./gradlew :androidApp:assembleDebug
  ./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
  ./gradlew :webApp:wasmJsBrowserDevelopmentExecutableDistribution
  ./gradlew :desktopApp:jar
  ./gradlew ktlintCheck :shared:jvmTest
  ```
