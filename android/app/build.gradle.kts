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

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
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
}

// --- Rust build integration ---

val rustProjectDir = layout.projectDirectory.dir("../../crates/jni-bridge")
val jniLibsDir = file("src/main/jniLibs")
val uniffiOutDir = file("build/generated/source/uniffi/main/java")

// Task: Build Rust .so for arm64-v8a via cargo-ndk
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

// Task: Generate UniFFI Kotlin bindings from the built .so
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

// Wire into the build: generate bindings before Kotlin compile
project.afterEvaluate {
    tasks.matching { it.name == "compileDebugKotlin" || it.name == "compileDebugKotlinAndroid" }.configureEach {
        dependsOn("generateUniFFIBindings")
    }
}

// Also wire jniLibs merge to depend on Rust build
tasks.matching { it.name.matches(Regex("merge.*JniLibFolders")) }.configureEach {
    dependsOn("buildRustAndroid")
}
