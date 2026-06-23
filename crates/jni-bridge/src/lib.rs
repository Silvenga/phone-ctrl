/// phone-ctrl JNI bridge — UniFFI-exposed API for Android.
/// This crate compiles to libphonectrl.so and generates Kotlin bindings.

uniffi::setup_scaffolding!();

/// Initialize logging for Android. Call this from Kotlin on app start.
/// Uses android_logger (logcat) — zero Kotlin-side setup needed.
#[uniffi::export]
pub fn init_logging() {
    android_logger::init_once(
        android_logger::Config::default()
            .with_max_level(log::LevelFilter::Info)
            .with_tag("phonectrl"),
    );
    log::info!("phone-ctrl logging initialized");
}

/// Returns a greeting from the Rust core. Proves the bridge works.
#[uniffi::export]
pub fn get_greeting() -> String {
    phonectrl_core::get_greeting()
}

/// Sets the server URL (stored in-memory for now; will be persisted by Kotlin side).
#[uniffi::export]
pub fn set_server_url(url: String) {
    log::info!("Server URL set to: {}", url);
}
