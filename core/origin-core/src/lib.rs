//! Origin Core - foundational shared logic for Origin Agent.
//!
//! This crate is the seed of the Rust shared core described in the Blueprint.
//! It is intentionally small in v0.0.1: it defines stable, testable primitives
//! that can grow into the full Origin Core (identity, contracts, data models,
//! policy evaluation, runtime orchestration adapters) without locking the
//! product into a single platform or backend.

use serde::{Deserialize, Serialize};

/// Semantic version of the core crate.
pub const CORE_VERSION: &str = env!("CARGO_PKG_VERSION");

/// Product identity constants.
pub const PRODUCT_NAME: &str = "Origin Agent";
pub const PRODUCT_TAGLINE: &str = "One Agent. An Evolving Intelligence Ecosystem.";
pub const PRODUCT_IDENTITY: &str = "The Universal Adaptive Agent";

/// High-level module identifiers. These mirror the Blueprint's capability
/// boundaries and are used as stable keys across platforms.
#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash, Serialize, Deserialize)]
#[serde(rename_all = "snake_case")]
pub enum ModuleId {
    Interaction,
    Explore,
    Spaces,
    Projects,
    Library,
    ModelHub,
    Customize,
    Settings,
    Core,
    Trust,
    Memory,
    Runtime,
}

impl ModuleId {
    pub fn as_str(&self) -> &'static str {
        match self {
            ModuleId::Interaction => "interaction",
            ModuleId::Explore => "explore",
            ModuleId::Spaces => "spaces",
            ModuleId::Projects => "projects",
            ModuleId::Library => "library",
            ModuleId::ModelHub => "model_hub",
            ModuleId::Customize => "customize",
            ModuleId::Settings => "settings",
            ModuleId::Core => "core",
            ModuleId::Trust => "trust",
            ModuleId::Memory => "memory",
            ModuleId::Runtime => "runtime",
        }
    }
}

/// A minimal descriptor for a module/capability.
#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
pub struct ModuleDescriptor {
    pub id: ModuleId,
    pub name: String,
    pub description: String,
    pub available: bool,
}

/// Returns the v0.0.1 foundation module registry.
pub fn foundation_modules() -> Vec<ModuleDescriptor> {
    vec![
        ModuleDescriptor {
            id: ModuleId::Interaction,
            name: "Origin Interaction".to_string(),
            description: "Primary agent conversation and action surface.".to_string(),
            available: true,
        },
        ModuleDescriptor {
            id: ModuleId::Explore,
            name: "Origin Explore".to_string(),
            description: "Unified discovery and management across resources.".to_string(),
            available: true,
        },
        ModuleDescriptor {
            id: ModuleId::Spaces,
            name: "Origin Spaces".to_string(),
            description: "Contexts, ownership, and collaboration boundaries.".to_string(),
            available: true,
        },
        ModuleDescriptor {
            id: ModuleId::Projects,
            name: "Origin Projects".to_string(),
            description: "Sustained work environments.".to_string(),
            available: true,
        },
        ModuleDescriptor {
            id: ModuleId::Library,
            name: "Origin Library".to_string(),
            description: "Knowledge and reusable resources.".to_string(),
            available: true,
        },
        ModuleDescriptor {
            id: ModuleId::ModelHub,
            name: "Origin Model Hub".to_string(),
            description: "Model discovery, selection, and management.".to_string(),
            available: false,
        },
        ModuleDescriptor {
            id: ModuleId::Customize,
            name: "Origin Customize".to_string(),
            description: "Personalization and experience configuration.".to_string(),
            available: false,
        },
        ModuleDescriptor {
            id: ModuleId::Settings,
            name: "Origin Settings".to_string(),
            description: "System preferences, permissions, and controls.".to_string(),
            available: true,
        },
    ]
}

/// Returns a JSON summary useful for diagnostics and cross-platform bindings.
pub fn core_info_json() -> String {
    let info = serde_json::json!({
        "product": PRODUCT_NAME,
        "tagline": PRODUCT_TAGLINE,
        "identity": PRODUCT_IDENTITY,
        "core_version": CORE_VERSION,
        "modules": foundation_modules(),
    });
    info.to_string()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn version_is_semver_like() {
        assert_eq!(CORE_VERSION, "0.0.1");
    }

    #[test]
    fn foundation_modules_include_explore() {
        let modules = foundation_modules();
        assert!(modules.iter().any(|m| m.id == ModuleId::Explore && m.available));
    }

    #[test]
    fn core_info_json_contains_product_name() {
        let json = core_info_json();
        assert!(json.contains("Origin Agent"));
        assert!(json.contains("explore"));
    }

    #[test]
    fn module_id_round_trips_as_str() {
        assert_eq!(ModuleId::ModelHub.as_str(), "model_hub");
        assert_eq!(ModuleId::Interaction.as_str(), "interaction");
    }
}
