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

    kotlinOptions {
        jvmTarget = "21"
    }

    sourceSets {
        getByName("main") {
            jniLibs.srcDirs("src/main/jniLibs")
        }
    }
}

dependencies {
    implementation(libs.jna)
}

// --- Rust build integration ---

val rustProjectDir = layout.projectDirectory.dir("../../crates/jni-bridge")
val jniLibsDir = layout.projectDirectory.dir("src/main/jniLibs")
val uniffiOutDir = layout.buildDirectory.dir("generated/source/uniffi/main/java")

// Task: Build Rust .so for arm64-v8a via cargo-ndk
tasks.register<Exec>("buildRustAndroid") {
    workingDir = layout.projectDirectory.dir("../..").asFile
    commandLine(
        "cargo", "ndk",
        "-t", "arm64-v8a",
        "-o", jniLibsDir.get().asFile.path,
        "build", "-p", "phonectrl-jni-bridge", "--release"
    )
    // Only rebuild if Rust source changed
    inputs.dir(rustProjectDir)
    outputs.dir(jniLibsDir)
}

// Task: Generate UniFFI Kotlin bindings from the built .so
tasks.register<Exec>("generateUniFFIBindings") {
    dependsOn("buildRustAndroid")
    workingDir = layout.projectDirectory.dir("../..").asFile
    val soFile = File(jniLibsDir.get().asFile, "arm64-v8a/libphonectrl.so")
    commandLine(
        "cargo", "run", "-p", "phonectrl-uniffi-bindgen", "--",
        "generate",
        "--library", soFile.path,
        "--language", "kotlin",
        "--out-dir", uniffiOutDir.get().asFile.path
    )
    inputs.file(soFile)
    outputs.dir(uniffiOutDir)
}

// Wire into the build: generate bindings before Kotlin compile
androidComponents {
    onVariants { variant ->
        tasks.named("compile${variant.name.replaceFirstChar { it.uppercase() }}Kotlin").configure {
            dependsOn("generateUniFFIBindings")
        }
        variant.sources.kotlin?.addGeneratedSourceDirectory(
            uniffiOutDir
        )
    }
}

// Also wire jniLibs merge to depend on Rust build
tasks.matching { it.name.matches(Regex("merge.*JniLibFolders")) }.configureEach {
    dependsOn("buildRustAndroid")
}
