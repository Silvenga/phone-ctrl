import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "co.slvn.phonectrl"
    compileSdk = 36

    defaultConfig {
        applicationId = "co.slvn.phonectrl"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        getByName("release") {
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
        viewBinding = true
    }

    sourceSets {
        getByName("main") {
            jniLibs.srcDirs("src/main/jniLibs")
            kotlin.srcDirs("src/main/kotlin", "build/generated/source/uniffi/main/java")
        }
    }
}

dependencies {
    implementation(libs.jna)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.core.ktx)
    implementation(libs.lifecycle.runtime.ktx)
    implementation(libs.coroutines)
    implementation(libs.datastore.preferences)
}

// --- Rust build integration ---

val rustProjectDir = layout.projectDirectory.dir("../../crates/jni-bridge")
val jniLibsDir = file("src/main/jniLibs")
val uniffiOutDir = file("build/generated/source/uniffi/main/java")

tasks.register<Exec>("buildRustAndroid") {
    workingDir = file("../..")
    commandLine(
        "cargo", "ndk",
        "-t", "arm64-v8a",
        "-o", jniLibsDir.path,
        "build", "-p", "phonectrl-jni-bridge", "--release"
    )
    inputs.dir(rustProjectDir)
    outputs.dir(jniLibsDir)
}

tasks.register<Exec>("generateUniFFIBindings") {
    dependsOn("buildRustAndroid")
    workingDir = file("../..")
    val soFile = file("$jniLibsDir/arm64-v8a/libphonectrl.so")
    commandLine(
        "cargo", "run", "-p", "phonectrl-uniffi-bindgen", "--",
        "generate",
        "--library", soFile.path,
        "--language", "kotlin",
        "--out-dir", uniffiOutDir.path
    )
    inputs.file(soFile)
    outputs.dir(uniffiOutDir)
}

tasks.withType<KotlinCompile>().configureEach {
    dependsOn("generateUniFFIBindings")
}

tasks.matching { it.name.startsWith("merge") && it.name.endsWith("JniLibFolders") }.configureEach {
    dependsOn("buildRustAndroid")
}