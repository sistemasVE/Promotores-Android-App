plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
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

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = firmaDePublicacion ?: signingConfigs.getByName("debug")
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

    // Instala el perfil base en el primer arranque aunque el APK no llegue
    // por Play (por cable o por MDM no hay perfiles de la nube).
    implementation(libs.androidx.profileinstaller)
    baselineProfile(project(":baselineprofile"))

    testImplementation(libs.junit)

    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}
