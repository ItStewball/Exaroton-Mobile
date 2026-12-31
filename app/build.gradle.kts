import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.stewball.exarotonmobile"
    compileSdk {
        version = release(37)
    }

    buildFeatures{
        buildConfig = true
    }

    defaultConfig {
        // load from properties file
        val keystoreFile = project.rootProject.file("apikeys.properties")
        val properties = Properties()
        properties.load(keystoreFile.inputStream())

        //return empty key if something fails
        val apiKey = properties.getProperty("API_KEY") ?: ""
        val serverId = properties.getProperty("SERVER_ID") ?: ""

        buildConfigField(
            type = "String",
            name = "API_KEY",
            value = apiKey
        )

        buildConfigField(
            type = "String",
            name = "SERVER_ID",
            value = serverId
        )

        applicationId = "com.stewball.exarotonmobile"
        minSdk = 33
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    implementation(libs.sdp.android)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
}