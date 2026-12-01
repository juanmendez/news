import java.io.FileInputStream
import java.util.*
import com.android.build.api.dsl.LibraryExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.library")
    id("kotlin-android")
    id("org.jetbrains.kotlin.android")
    id("kotlin-parcelize")
    id("com.google.devtools.ksp")
}

extensions.configure<LibraryExtension> {
    namespace = "com.example.news.data"
    compileSdk =  Config.Sdk.target

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        minSdk = Config.Sdk.min

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")

        // API key is saved in local.properties, not pushed to github
        val localProperties = Properties().apply {
            load(FileInputStream(rootProject.file("local.properties")))
        }

        // API key is saved in local.properties, not pushed to github
        buildConfigField(
            "String",
            "API_KEY",
            localProperties.getProperty("apiKey")
        )

        javaCompileOptions {
            annotationProcessorOptions {
                arguments += mapOf(
                    "room.schemaLocation" to "$projectDir/schemas",
                    "room.incremental" to "true"
                )
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    ksp {
        arg("room.schemaLocation", "$projectDir/schemas")
        arg("room.incremental", "true")
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {

    implementation(AndroidX.androidXCore)
    implementation(AndroidX.appCompat)
    implementation(Compose.material)

    // Retrofit
    implementation(Retrofit.core)
    implementation(Retrofit.gson)

    // Okhttp
    implementation(OkHttp.core)

    // Stetho
    implementation(Stetho.core)
    implementation(Stetho.okHttp)

    // Work
    implementation(Work.ktx)
    androidTestImplementation(Work.testing)

    // Room
    api(Room.runtime)
    ksp(Room.compiler)

    // optional - Kotlin Extensions and Coroutines support for Room
    implementation(Room.ktx)

    testImplementation(Junit.test)
    // For mocking objects for tests
    testImplementation(Mockito.core)
    // For InstantTaskExecutorRule, used to test LiveData
    testImplementation(AndroidArchTest.core)
    // For testing coroutines
    testImplementation(AndroidArchTest.coroutinesTest)
    testImplementation(OkHttp.testing)
    // optional - Test helpers
    testImplementation(Room.testing)

    androidTestImplementation(Junit.uiTest)
    androidTestImplementation(Espresso.core)
    androidTestImplementation(Junit.uiTestExt)
}