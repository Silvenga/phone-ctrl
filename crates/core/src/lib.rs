/// phone-ctrl core library — policy engine stub.
/// This will eventually contain: policy fetching, time-based scheduling,
/// package list diffing. For now, just a greeting to prove the bridge works.

/// Returns a greeting string. Called from Kotlin via UniFFI to prove
/// the Rust↔Kotlin bridge is wired correctly.
pub fn get_greeting() -> String {
    log::info!("get_greeting() called from Rust core");
    "Hello from phone-ctrl Rust core!".to_string()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn when_get_greeting_called_then_returns_nonempty_string() {
        let greeting = get_greeting();
        assert!(!greeting.is_empty());
        assert!(greeting.contains("phone-ctrl"));
    }
}
