# phone-ctrl

A phone lockdown app (co.slvn.phonectrl) that can be installed as Android Device Owner via ADB, reads policies from an external server, and suspends apps at scheduled times to help the user go to bed.

## Architecture

Rust core (policy engine, HTTP, scheduling) + thin Kotlin shim (DeviceAdminReceiver, DeviceAdminService, UI) connected via UniFFI-generated bindings.

## Repository Structure

```
Cargo.toml
crates/
├── models/
├── core/
├── jni-bridge/
├── api-server/
└── uniffi-bindgen/
android/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/
│   └── libs.versions.toml
└── app/
    src/
    └── main/
        ├── AndroidManifest.xml
        ├── kotlin/
        │   └── co/
        │       └── slvn/
        │           └── phonectrl/
        │               ├── MainActivity.kt
        │               ├── DeviceAdminReceiver.kt
        │               └── DeviceAdminService.kt
        └── res/
            ├── layout/
            │   └── activity_main.xml
            ├── xml/
            │   └── device_admin.xml
            └── values/
                └── strings.xml
Makefile.toml
```

## Build Commands

Use `cargo make apk-debug` to build the full APK. Use `cargo make test-all` to run tests.

## Provisioning Instructions

Install the application using ADB:
```bash
adb install -t app-debug.apk
```
The `-t` flag is required because the manifest has `testOnly=true` enabled.

Set the application as the Device Owner:
```bash
adb shell dpm set-device-owner co.slvn.phonectrl/.DeviceAdminReceiver
```
This command requires that no accounts are currently configured on the device.

To remove the active admin during development:
```bash
adb shell dpm remove-active-admin co.slvn.phonectrl/.DeviceAdminReceiver
```

To lock down the application permanently in the future, rebuild the APK without `testOnly` and run:
```bash
adb install -r app-debug.apk
```

## Key Decisions

- **minSdk 24**: Ensures compatibility with older Android devices while supporting modern APIs.
- **arm64-v8a only**: Targets modern 64-bit ARM architectures to simplify compilation and reduce APK size.
- **UniFFI bridge**: Generates safe, type-safe Kotlin bindings from Rust code automatically.
- **testOnly=true**: Enabled during development to allow easy removal of the Device Owner status.
- **XML layouts**: Uses traditional Android XML layouts instead of Jetpack Compose to keep the Kotlin shim thin and simple.
- **SharedPreferences**: Persists settings like the policy server URL locally on the device.
