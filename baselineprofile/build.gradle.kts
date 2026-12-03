// ===========================================================================
// :baselineprofile - genera el perfil base de :app y mide arranque y scroll.
//
// QUE ES: un modulo de PRUEBAS (`com.android.test`) que instala la app en el
// telefono conectado, la recorre como un promotor (Chats, una conversacion,
// Prospectos, una ficha, Visitas, Perfil) y anota que metodos se ejecutaron.
// Esa lista viaja dentro del APK y ART compila esos metodos por adelantado en
// vez de interpretarlos. Sin ella, en un telefono de gama baja cada pantalla
// nueva se traba las primeras veces.
//
// NO VA DENTRO DEL APK: solo produce el archivo que :app consume.
//
// GENERAR (telefono API 28+ conectado, sin root):
//
//   ./gradlew :app:generateReleaseBaselineProfile
//
// El resultado queda en app/src/release/generated/baselineProfiles/ y SE
// VERSIONA: cualquier build lo trae sin volver a generarlo. Hay que regenerarlo
// cuando cambie mucho la UI.
//
// MEDIR (sin perfil contra con perfil):
//
//   ./gradlew :baselineprofile:connectedBenchmarkReleaseAndroidTest \
//       -Pandroid.testInstrumentationRunnerArguments.class=mx.valeexpress.promotores.baselineprofile.MedicionDeRendimiento
// ===========================================================================
plugins {
    alias(libs.plugins.android.test)
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "mx.valeexpress.promotores.baselineprofile"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        // 28: Macrobenchmark y la captura de perfiles no funcionan por debajo.
        // No cambia el minSdk de la app (26): este modulo no se instala en los
        // telefonos de campo.
        minSdk = 28
        targetSdk = 37
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    targetProjectPath = ":app"

    // El mismo build type `pruebas` que :app: el plugin crea sus variantes de
    // captura por cada build type de la app. Las de `pruebas` abren la app
    // contra STAGING; las de `release`, contra produccion.
    buildTypes {
        create("pruebas") {
            matchingFallbacks += listOf("release")
        }
    }
}

// El telefono que este conectado. Sin dispositivos administrados por Gradle:
// bajar una imagen de emulador son varios GB que nadie pidio.
baselineProfile {
    useConnectedDevices = true
}

dependencies {
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.androidx.espresso.core)
    implementation(libs.androidx.uiautomator)
    implementation(libs.androidx.benchmark.macro.junit4)
}
