//! phone-ctrl JNI bridge — UniFFI-exposed API for Android.
//! This crate compiles to libphonectrl.so and generates Kotlin bindings.

use std::sync::OnceLock;

static SERVER_URL: OnceLock<String> = OnceLock::new();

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

/// Sets the server URL (stored in-memory; Kotlin side persists it via DataStore).
#[uniffi::export]
pub fn set_server_url(url: String) {
    let _ = SERVER_URL.set(url.clone());
    log::info!("Server URL set to: {}", url);
}

/// Returns the currently configured server URL, if set.
#[uniffi::export]
pub fn get_server_url() -> Option<String> {
    SERVER_URL.get().cloned()
}
