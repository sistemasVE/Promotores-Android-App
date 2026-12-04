plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // Genera los serializadores de los DTO de la API en compilacion.
    alias(libs.plugins.kotlin.serialization)
    // Consume el perfil base que genera :baselineprofile.
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "mx.valeexpress.promotores"
    // 37.2 y no 36: las versiones estables de Compose y core-ktx de hoy piden
    // compilar contra 37.1 o posterior. Esto no cambia en que telefonos corre
    // la app, eso lo decide minSdk.
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "mx.valeexpress.promotores"
        // 26 deja fuera a Android 7 y anteriores. El promotor trabaja con
        // WhatsApp, que desde 2025 tampoco corre por debajo de esa version.
        minSdk = 26
        targetSdk = 37
        // Sube solo con cada commit de main: asi cada APK que se instala por
        // cable dice que version es (Ajustes > Apps > Promotores) y dos
        // entregas nunca tienen el mismo numero. Sin git (un zip del codigo)
        // queda en 1.
        val commits = runCatching {
            providers.exec {
                commandLine("git", "rev-list", "--count", "HEAD")
                isIgnoreExitValue = true
            }.standardOutput.asText.get().trim().toIntOrNull()
        }.getOrNull() ?: 1
        versionCode = commits
        versionName = "0.1.$commits"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // El nombre bajo el icono vive aqui y no en strings.xml: la variante
        // de pruebas lo cambia, y un recurso repetido en strings.xml y en el
        // build no se sabe cual gana sin leer las reglas de fusion.
        resValue("string", "app_name", "Promotores VE")
    }

    // La clave de publicacion NO esta en el repo. Se lee de las propiedades de
    // Gradle del usuario (~/.gradle/gradle.properties):
    //   promotores.firma.archivo=C:/ruta/promotores-release.jks
    //   promotores.firma.alias=promotores
    //   promotores.firma.clave=...
    // Sin ellas el release se firma con la clave de debug, para que cualquiera
    // pueda compilar y medir; ese APK no se reparte a los promotores.
    val archivoDeFirma = providers.gradleProperty("promotores.firma.archivo").orNull
    val claveDeFirma = providers.gradleProperty("promotores.firma.clave").orNull
    val firmaDePublicacion = if (archivoDeFirma != null && claveDeFirma != null) {
        signingConfigs.create("publicacion") {
            storeFile = file(archivoDeFirma)
            storePassword = claveDeFirma
            keyAlias = providers.gradleProperty("promotores.firma.alias").getOrElse("promotores")
            keyPassword = claveDeFirma
        }
    } else {
        logger.warn("Sin promotores.firma.*: el release se firma con la clave de debug y no sirve para repartir.")
        null
    }

    // EL ORIGEN DEL BACKEND SE FIJA EN EL BUILD, no se elige en la app. Es la
    // leccion de Coordinadores: un APK que apunta al ambiente equivocado no
    // falla, entra y trabaja... en el ambiente equivocado. Por eso debug y
    // pruebas van a staging y solo release toca produccion: si alguien se
    // equivoca de variante, el error es el inofensivo.
    val staging = "\"https://api.staging.valeexpress.mx\""
    val produccion = "\"https://api.valeexpress.mx\""

    buildTypes {
        // BURO_SIMULADO: la consulta de buro sigue siendo la simulacion del
        // diseno (termina en un "Aprobado" inventado). Solo debug la ensena,
        // para las pruebas de recorrido; en pruebas y produccion el boton no
        // aparece hasta conectarla a /api/legal/*.
        debug {
            buildConfigField("String", "API_BASE_URL", staging)
            buildConfigField("boolean", "BURO_SIMULADO", "true")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = firmaDePublicacion ?: signingConfigs.getByName("debug")
            buildConfigField("String", "API_BASE_URL", produccion)
            buildConfigField("boolean", "BURO_SIMULADO", "false")
        }
        // EL APK PARA PROBAR CONTRA STAGING: un release de verdad (R8, perfil
        // base, sin depurador), solo cambia el origen y el id. El de debug no
        // sirve para juzgar la app: arranca seis veces mas lento.
        //
        // `.pruebas` en el id para que conviva en el telefono con la de
        // produccion, y otro nombre bajo el icono para no confundirlas.
        //
        // La firma es la de release: la de publicacion si esta en esta PC, si
        // no la de debug. Un APK sin firmar no se instala.
        create("pruebas") {
            initWith(getByName("release"))
            applicationIdSuffix = ".pruebas"
            versionNameSuffix = "-pruebas"
            buildConfigField("String", "API_BASE_URL", staging)
            resValue("string", "app_name", "Promotores VE pruebas")
            signingConfig = firmaDePublicacion ?: signingConfigs.getByName("debug")
            // Las librerias solo publican debug y release: esta toma la de release.
            matchingFallbacks += listOf("release")
        }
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

    buildFeatures {
        compose = true
        // Desde AGP 8 no se activa solo, y sin el los buildConfigField de
        // arriba se ignoran en silencio.
        buildConfig = true
        resValues = true
    }

    testOptions {
        // Las pruebas de la JVM tocan android.util.Log de paso (la bitacora de
        // red): que devuelva 0 en vez de lanzar "Method not mocked".
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)

    val composeBom = platform(libs.compose.bom)
    implementation(composeBom)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)

    implementation(libs.camera.core)
    implementation(libs.camera.camera2)
    implementation(libs.camera.lifecycle)
    implementation(libs.camera.compose)
    implementation(libs.coil.compose)
    debugImplementation(libs.compose.ui.tooling)

    // La API de ValeExpress: Retrofit + OkHttp + kotlinx.serialization, y el
    // token en DataStore. Lo mismo que Coordinadores.
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.datastore.preferences)

    // Instala el perfil base en el primer arranque aunque el APK no llegue
    // por Play (por cable o por MDM no hay perfiles de la nube).
    implementation(libs.androidx.profileinstaller)
    baselineProfile(project(":baselineprofile"))

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)

    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}
