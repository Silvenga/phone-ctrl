use serde::{Deserialize, Serialize};

/// Policy received from the server. Stub for now — will grow.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
pub struct Policy {
    pub suspended_packages: Vec<String>,
    pub active_from: String,
    pub active_until: String,
}

impl Default for Policy {
    fn default() -> Self {
        Self {
            suspended_packages: Vec::new(),
            active_from: "22:00".to_string(),
            active_until: "06:00".to_string(),
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn when_policy_serialized_then_deserializes_back_then_should_match() {
        let policy = Policy::default();
        let json = serde_json::to_string(&policy).unwrap();
        let back: Policy = serde_json::from_str(&json).unwrap();
        assert_eq!(policy, back);
    }
}
