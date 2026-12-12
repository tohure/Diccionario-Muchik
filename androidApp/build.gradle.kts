import com.android.build.api.dsl.AgpTestSuiteInputParameters
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
    }
}
dependencies {
    implementation(projects.shared)

    implementation(libs.androidx.activity.compose)
    implementation(libs.koin.android)

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
}

android {
    namespace = "dev.tohure.muchik_dictionary"
    compileSdk {
        version =
            release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
    }

    // WORKAROUND: el plugin `com.android.kotlin.multiplatform.library` (experimental de Google) no
    // engacha automáticamente con el pipeline de recursos de Compose Multiplatform (JetBrains).
    // CMP genera los assets en jvmMain con el namespace requerido por el Android Runtime, pero
    // no los copia al APK en este setup. Se elimina cuando alguno de los dos plugins resuelva
    // la integración nativa
    sourceSets.getByName("main").assets.srcDir(
        "${project(
            ":shared"
        ).layout.buildDirectory.get()}/generated/compose/resourceGenerator/assembledResources/jvmMain"
    )

    defaultConfig {
        applicationId = "dev.tohure.muchik_dictionary"
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
        targetSdk =
            libs.versions.android.targetSdk
                .get()
                .toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            // R8: optimiza bytecode (inlining, eliminación de código muerto) y reduce el APK.
            // Las librerías (Room, Ktor, kotlinx.serialization, Koin) traen sus propias consumer rules.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    // Journeys: suite de tests E2E en lenguaje natural (src/journeysTest/*.journey.xml).
    testOptions {
        customSuites {
            create("journeysTest") {
                assets {}
                targets {
                    create("default") {}
                }
                useJunitEngine {
                    inputs += listOf(AgpTestSuiteInputParameters.TESTED_APKS)
                    includeEngines += listOf("journeys-test-engine")
                    enginesDependencies(libs.junit.platform.launcher)
                    enginesDependencies(libs.junit.platform.engine)
                    enginesDependencies(libs.journeys.junit.engine)
                }
                targetVariants += listOf("debug")
            }
        }
    }
}

// Toda tarea que lee los assets de CMP (merge*Assets y las de lint, incluida lintVital del
// release) debe depender de assembleJvmMainResources; si no, Gradle no garantiza el orden en un
// clean build y la validación de dependencias implícitas falla. matching + configureEach también
// alcanza a las tareas que AGP registra de forma lazy después de la configuración.
// La ruta como String se resuelve de forma lazy: :shared puede no estar configurado todavía.
tasks
    .matching { task ->
        (task.name.startsWith("merge") && task.name.endsWith("Assets")) ||
            task.name.contains("Lint", ignoreCase = true)
    }.configureEach { dependsOn(":shared:assembleJvmMainResources") }

// Android Studio pasa el journey a ejecutar (JOURNEYS_FILTER) y el token de Gemini como variables
// de entorno. Con configuration cache, Gradle reutiliza el entorno capturado en la primera
// ejecución: el filtro queda congelado y, si ese journey se renombra o elimina, la suite no
// descubre ningún test. Excluir estas tareas obliga a leer el entorno actual en cada ejecución.
tasks
    .matching { task -> task.name.contains("JourneysTest") }
    .configureEach {
        notCompatibleWithConfigurationCache("Journeys lee JOURNEYS_FILTER y el token de Gemini del entorno")
    }
