import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.jetbrainsKotlinAndroid)
    id("kotlin-kapt")
    id ("kotlin-parcelize")
    id("com.google.dagger.hilt.android")
    alias(libs.plugins.compose.compiler)
    id("com.google.firebase.crashlytics")
    id("com.google.gms.google-services")

}

val signingPropertiesFile = rootProject.file("keystore.properties")
val signingProperties = Properties().apply {
    if (signingPropertiesFile.isFile) {
        signingPropertiesFile.inputStream().use { load(it) }
    }
}

val signingEnvironment = mapOf(
    "storeFile" to providers.environmentVariable("KEYSTORE_PATH").orNull,
    "storePassword" to providers.environmentVariable("KEYSTORE_PASSWORD").orNull,
    "keyAlias" to providers.environmentVariable("KEY_ALIAS").orNull,
    "keyPassword" to providers.environmentVariable("KEY_PASSWORD").orNull,
)
val useSigningEnvironment = signingEnvironment.values.any { it != null }
val configureReleaseSigning = useSigningEnvironment || signingPropertiesFile.isFile
val releaseSigning = if (useSigningEnvironment) {
    signingEnvironment
} else {
    signingEnvironment.mapValues { (property, _) -> signingProperties.getProperty(property) }
}

android {
    namespace = "com.example.lembretes"
    compileSdk = 36
    providers.gradleProperty("releaseNdkVersion").orNull?.let { ndkVersion = it }

    defaultConfig {
        applicationId = "com.andevr.lembretes"
        minSdk = 24
        targetSdk = 36
        versionCode = providers.gradleProperty("releaseVersionCode").map { value ->
            val code = value.toIntOrNull()
            require(code != null && code in 1..2_100_000_000) {
                "releaseVersionCode must be an integer between 1 and 2100000000."
            }
            code
        }.getOrElse(4)
        versionName = providers.gradleProperty("releaseVersionName").getOrElse("1.0.3")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        //noinspection WrongGradleMethod
        kapt{
            arguments {
                arg(name = "room.schemaLocation", "$projectDir/schemas")
            }
        }



    }

    signingConfigs {
        if (configureReleaseSigning) {
            val missing = releaseSigning.filterValues { it.isNullOrBlank() }.keys
            require(missing.isEmpty()) {
                "Missing release signing settings: ${missing.joinToString()}."
            }

            create("release") {
                storeFile = rootProject.file(requireNotNull(releaseSigning["storeFile"]))
                storePassword = releaseSigning["storePassword"]
                keyAlias = releaseSigning["keyAlias"]
                keyPassword = releaseSigning["keyPassword"]
            }
        }
    }

    buildTypes {
        release {
            if (configureReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            ndk {
                debugSymbolLevel = "SYMBOL_TABLE"
            }

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {

        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Jetpack Compose Integration
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.ui.text.google.fonts)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.hilt.common)
    implementation(libs.androidx.work.runtime.ktx)

    implementation(platform("com.google.firebase:firebase-bom:34.1.0"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-crashlytics-ndk")


    implementation("com.airbnb.android:lottie-compose:6.6.7")
    implementation(libs.androidx.foundation.layout)
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")
    // https://github.com/canopas/compose-intro-showcase
    implementation("com.canopas.intro-showcase-view:introshowcaseview:2.0.1")

    implementation(libs.androidx.appcompat)
    // hiltViewModel
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.jetbrains.kotlinx.datetime)

    //splahsScreen
    implementation(libs.androidx.core.splashscreen)

    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    implementation(libs.androidx.material)
    //Coil
    implementation(libs.coil.compose)

    implementation (libs.accompanist.systemuicontroller)
    implementation (libs.androidx.lifecycle.viewmodel.ktx)
    //Navigation

    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.room.runtime)
    kapt(libs.androidx.room.compiler)
    // optional - Kotlin Extensions and Coroutines support for Room
    implementation(libs.androidx.room.ktx)

    implementation(libs.hilt.android)
    kapt(libs.hilt.android.compiler)

    // Preferences DataStore
    implementation(libs.androidx.datastore.preferences)

    implementation (libs.gson)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3.android)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    //Dependências biblioteca Truth
    testImplementation (libs.truth)
    androidTestImplementation(libs.truth)
    //Kotlin-coroutineTeste
    testImplementation("app.cash.turbine:turbine:1.1.0")
    androidTestImplementation("app.cash.turbine:turbine:1.1.0")

    testImplementation (libs.kotlinx.coroutines.test)
    testImplementation("org.testng:testng:6.9.6")
    //Dependência da Biblioteca Mockito
    testImplementation (libs.mockito.core)

    // optional - Test helpers
    testImplementation(libs.androidx.room.testing)

}
kapt {
    correctErrorTypes = true
}