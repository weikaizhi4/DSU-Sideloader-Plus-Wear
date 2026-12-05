import java.util.Properties

fun getReleaseSigningConfig(): File {
    return File(".sign/dsu_sideloader.prop")
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.aboutlibraries)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    val versionCode: Int by rootProject.extra
    val versionName: String by rootProject.extra
    val packageName: String by rootProject.extra

    namespace = packageName
    compileSdk = 37

    defaultConfig {
        this.applicationId = packageName
        this.versionCode = versionCode
        this.versionName = versionName

        minSdk = 29
        targetSdk = 33
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    /**
     * [phone] keeps the Material 3 phone UI; [wear] is the Wear OS build with the BakaSU-derived
     * Wear manager UI. Shared logic lives in src/main, phone-only screens in src/phone,
     * watch-only screens in src/wear.
     */
    flavorDimensions += "form"
    productFlavors {
        create("phone") {
            dimension = "form"
        }
        create("wear") {
            dimension = "form"
            applicationIdSuffix = ".wear"
            versionNameSuffix = "-wear"
        }
    }

    signingConfigs {
        val releaseSigningConfig = getReleaseSigningConfig()
        if (releaseSigningConfig.exists()) {
            create("release") {
                /**
                 * .sign/dsu_sideloader.prop
                 *
                 * keystore=some/path/keystore.jks
                 * keystore_pw=keystore_password
                 * alias=alias
                 * alias_pw=alias_password
                 *
                 */
                val props = Properties()
                props.load(releaseSigningConfig.inputStream())

                storeFile = File(props.getProperty("keystore"))
                storePassword = props.getProperty("keystore_pw")
                keyAlias = props.getProperty("alias")
                keyPassword = props.getProperty("alias_pw")
            }
        }
    }

    buildTypes {
        getByName("release") {
            if (getReleaseSigningConfig().exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        aidl = true
        buildConfig = true
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    lint {
        // Community translations are intentionally partial; untranslated strings fall back to values/.
        disable += "MissingTranslation"
    }
}

aboutLibraries {
    // Remove the "generated" timestamp to allow for reproducible builds
    export {
        excludeFields.add("generated")
    }
}

dependencies {
    // Logic shared by the phone and watch builds.
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.documentfile)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.compose.ui)

    implementation(libs.google.dagger.hilt.android)
    ksp(libs.google.dagger.hilt.compiler)

    implementation(libs.kotlinx.serialization.json)

    implementation(libs.libsu.core)
    implementation(libs.libsu.service)

    implementation(libs.xz)
    implementation(libs.commons.compress)

    implementation(libs.aboutlibraries.core)

    implementation(libs.shizuku.api)
    implementation(libs.shizuku.provider)

    implementation(libs.hiddenapibypass)

    compileOnly(project(":hidden-api-stub"))

    // Phone UI.
    "phoneImplementation"(libs.androidx.appcompat)
    "phoneImplementation"(libs.androidx.fragment.ktx)
    "phoneImplementation"(libs.androidx.preference.ktx)
    "phoneImplementation"(libs.androidx.navigation.compose)
    "phoneImplementation"(libs.androidx.compose.material3)
    "phoneImplementation"(libs.androidx.compose.runtime.livedata)
    "phoneImplementation"(libs.androidx.compose.material.icons.extended)
    "phoneImplementation"(libs.androidx.compose.ui.tooling.preview)
    "phoneImplementation"(libs.capsule)
    "phoneImplementation"(libs.google.android.material)

    // Wear UI. The watch build only links Wear Material 3 and the core icon set.
    "wearImplementation"(libs.androidx.wear.compose.foundation)
    "wearImplementation"(libs.androidx.wear.compose.material3)
    "wearImplementation"(libs.androidx.compose.material.icons.core)
    "wearImplementation"(libs.libsu.io)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
