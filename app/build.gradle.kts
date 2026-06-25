plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
    id("androidx.navigation.safeargs.kotlin")
    id("com.google.android.libraries.mapsplatform.secrets-gradle-plugin")
    id("kotlinx-serialization")
    id("kotlin-parcelize")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.barkbattle"
    compileSdk = 36

    defaultConfig {

        applicationId = "com.example.barkbattle"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        setProperty("archivesBaseName", "BarkBettle_vn${versionName}vc${versionCode}")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile =
                file("D:/UNiversityData/FYPcode/jdk/jdkbettle.jks")
            storePassword = "jdkbettle"
            keyAlias = "key0"
            keyPassword = "jdkbettle"
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isCrunchPngs = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            //google map API key in "-----"

            resValue("string", "map_api_key", "")

            signingConfig = signingConfigs.getByName("release")

        }

        getByName("debug") {
            isMinifyEnabled = false
            isShrinkResources = false
            isDebuggable = true
            //google map API key in "-----"
            resValue("string", "map_api_key", "")

            proguardFiles(
                getDefaultProguardFile("proguard-android.txt"),
                "proguard-rules.pro"
            )
        }

    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        viewBinding = true
    }
    buildTypes.all { isCrunchPngs = false }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    //implementation(project(":OpenCV"))
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation(libs.sdp.android)
    implementation(libs.ssp.android)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler.v261)
    implementation(libs.androidx.room.ktx)
    annotationProcessor(libs.room.compiler)

    implementation(libs.play.services.location)
    implementation(libs.play.services.maps)
    implementation(libs.glide)

    implementation(libs.retrofit)
    implementation(libs.converter.gson)

    implementation(libs.okhttp)
    implementation(libs.lottie)
    implementation(libs.firebase.database)
    implementation(libs.firebase.storage)

    implementation(libs.android.image.cropper)

    // implementation("com.squareup.okhttp3:logging-interceptor:5.3.2")

}