//! Origin Agent shared core — stable contracts for Ring 0–3.
//! Provider-independent, local-first, and replaceable by design.

use std::collections::BTreeMap;

/// Stable module identifier used across surfaces and persistence adapters.
#[derive(Clone, Copy, Debug, PartialEq, Eq, PartialOrd, Ord)]
pub enum ModuleId {
    Interaction,
    Explore,
    Spaces,
    Projects,
    Library,
    Files,
    Folders,
    Models,
    Connect,
    Skills,
    Workflow,
    Media,
    Remote,
    Customize,
    Trust,
    Updates,
    Settings,
    About,
    Floating, // Ring 3: OFIS
}

impl ModuleId {
    pub const ALL: [ModuleId; 19] = [
        ModuleId::Interaction,
        ModuleId::Explore,
        ModuleId::Spaces,
        ModuleId::Projects,
        ModuleId::Library,
        ModuleId::Files,
        ModuleId::Folders,
        ModuleId::Models,
        ModuleId::Connect,
        ModuleId::Skills,
        ModuleId::Workflow,
        ModuleId::Media,
        ModuleId::Remote,
        ModuleId::Customize,
        ModuleId::Trust,
        ModuleId::Updates,
        ModuleId::Settings,
        ModuleId::About,
        ModuleId::Floating,
    ];

    pub fn as_str(self) -> &'static str {
        match self {
            ModuleId::Interaction => "interaction",
            ModuleId::Explore => "explore",
            ModuleId::Spaces => "spaces",
            ModuleId::Projects => "projects",
            ModuleId::Library => "library",
            ModuleId::Files => "files",
            ModuleId::Folders => "folders",
            ModuleId::Models => "models",
            ModuleId::Connect => "connect",
            ModuleId::Skills => "skills",
            ModuleId::Workflow => "workflow",
            ModuleId::Media => "media",
            ModuleId::Remote => "remote",
            ModuleId::Customize => "customize",
            ModuleId::Trust => "trust",
            ModuleId::Updates => "updates",
            ModuleId::Settings => "settings",
            ModuleId::About => "about",
            ModuleId::Floating => "floating",
        }
    }

    pub fn ring(self) -> u8 {
        match self {
            ModuleId::Trust | ModuleId::Settings | ModuleId::About | ModuleId::Interaction => 0,
            ModuleId::Explore
            | ModuleId::Spaces
            | ModuleId::Projects
            | ModuleId::Library
            | ModuleId::Files
            | ModuleId::Folders
            | ModuleId::Customize => 1,
            ModuleId::Models
            | ModuleId::Connect
            | ModuleId::Skills
            | ModuleId::Workflow
            | ModuleId::Media
            | ModuleId::Remote
            | ModuleId::Updates => 2,
            ModuleId::Floating => 3,
        }
    }
}

/// Capability lifecycle for trust-aware execution.
#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum ActionState {
    Proposed,
    Authorized,
    Executed,
    Verified,
    Rejected,
    Reversed,
}

/// Least-privilege permission scope.
#[derive(Clone, Copy, Debug, PartialEq, Eq, PartialOrd, Ord)]
pub enum Permission {
    LocalStorageRead,
    LocalStorageWrite,
    Network,
    ModelInference,
    AccessibilityObserve,
    AccessibilityAct,
    ExternalService,
    OverlayDisplay, // Ring 3: floating UI
    Microphone,     // Ring 3: voice (explicit opt-in)
}

/// Device-aware capability tier (not RAM alone).
#[derive(Clone, Copy, Debug, PartialEq, Eq, PartialOrd, Ord)]
pub enum CapabilityTier {
    Minimal,
    Standard,
    Enhanced,
}

/// Compute profile used by Model Hub compatibility assessment.
#[derive(Clone, Debug, PartialEq, Eq)]
pub struct DeviceProfile {
    pub tier: CapabilityTier,
    pub ram_gb: u8,
    pub storage_free_gb: u32,
    pub accelerator: Option<String>,
}

impl DeviceProfile {
    pub fn can_run(&self, req: &ModelRequirement) -> Compatibility {
        if req.min_ram_gb > self.ram_gb || req.min_storage_gb > self.storage_free_gb {
            return Compatibility::Incompatible("insufficient memory or storage".into());
        }
        if req.requires_accelerator && self.accelerator.is_none() {
            return Compatibility::Incompatible("required accelerator unavailable".into());
        }
        match (self.tier, req.tier) {
            (CapabilityTier::Minimal, CapabilityTier::Standard | CapabilityTier::Enhanced) => {
                Compatibility::Degraded("device tier below model target".into())
            }
            (CapabilityTier::Standard, CapabilityTier::Enhanced) => {
                Compatibility::Degraded("enhanced model may run slowly".into())
            }
            _ => Compatibility::Compatible,
        }
    }
}

#[derive(Clone, Debug, PartialEq, Eq)]
pub struct ModelRequirement {
    pub min_ram_gb: u8,
    pub min_storage_gb: u32,
    pub tier: CapabilityTier,
    pub requires_accelerator: bool,
}

#[derive(Clone, Debug, PartialEq, Eq)]
pub enum Compatibility {
    Compatible,
    Degraded(String),
    Incompatible(String),
}

/// Model/runtime registry entry. Availability never implies compatibility.
#[derive(Clone, Debug, PartialEq, Eq)]
pub struct ModelDescriptor {
    pub id: String,
    pub name: String,
    pub format: String,      // e.g. GGUF, SafeTensors, ONNX, LiteRT
    pub runtime: String,     // e.g. llamatik/llama.cpp, mnn, onnxruntime, litert
    pub capabilities: Vec<String>,
    pub requirement: ModelRequirement,
    pub source: Option<String>,
    pub version: Option<String>,
}

/// Auditable action record distinguished by state.
#[derive(Clone, Debug, PartialEq, Eq)]
pub struct ActionRecord {
    pub id: String,
    pub module: ModuleId,
    pub state: ActionState,
    pub permissions: Vec<Permission>,
    pub summary: String,
}

// ---------- Ring 3: OFIS (Origin Floating Interface System) ----------

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum FloatingSurfaceKind {
    Bubble,
    QuickActions,
    MiniAgent,
    SmartNotification,
    Voice,
    ContextualTool,
}

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum FloatingVisibility {
    Hidden,
    Docked,
    Expanded,
    Minimized,
}

#[derive(Clone, Debug, PartialEq, Eq)]
pub struct FloatingSurfaceState {
    pub kind: FloatingSurfaceKind,
    pub visibility: FloatingVisibility,
    pub x: i32,
    pub y: i32,
    pub snap_edge: Option<String>,
}

impl FloatingSurfaceState {
    pub fn bubble_default() -> Self {
        Self {
            kind: FloatingSurfaceKind::Bubble,
            visibility: FloatingVisibility::Docked,
            x: 24,
            y: 240,
            snap_edge: Some("right".into()),
        }
    }
}

/// Ring 3: A2A/remote agent presence contract (research-ready, local-first).
#[derive(Clone, Debug, PartialEq, Eq)]
pub struct AgentPresence {
    pub agent_id: String,
    pub name: String,
    pub local: bool,
    pub capabilities: Vec<String>,
    pub trust: String, // e.g. local, paired, remote-verified
}

/// In-memory registry demonstrating stable, replaceable contracts.
#[derive(Default)]
pub struct Registry {
    actions: BTreeMap<String, ActionRecord>,
    models: BTreeMap<String, ModelDescriptor>,
    agents: BTreeMap<String, AgentPresence>,
}

impl Registry {
    pub fn new() -> Self {
        Self::default()
    }

    pub fn record(&mut self, action: ActionRecord) {
        self.actions.insert(action.id.clone(), action);
    }

    pub fn transition(&mut self, id: &str, state: ActionState) -> Option<ActionRecord> {
        let record = self.actions.get_mut(id)?;
        record.state = state;
        Some(record.clone())
    }

    pub fn action(&self, id: &str) -> Option<&ActionRecord> {
        self.actions.get(id)
    }

    pub fn register_model(&mut self, model: ModelDescriptor) {
        self.models.insert(model.id.clone(), model);
    }

    pub fn model(&self, id: &str) -> Option<&ModelDescriptor> {
        self.models.get(id)
    }

    pub fn recommend(&self, profile: &DeviceProfile) -> Vec<&ModelDescriptor> {
        let mut out: Vec<_> = self
            .models
            .values()
            .filter(|m| {
                matches!(
                    profile.can_run(&m.requirement),
                    Compatibility::Compatible | Compatibility::Degraded(_)
                )
            })
            .collect();
        out.sort_by(|a, b| a.id.cmp(&b.id));
        out
    }

    pub fn register_agent(&mut self, agent: AgentPresence) {
        self.agents.insert(agent.agent_id.clone(), agent);
    }

    pub fn agents(&self) -> Vec<&AgentPresence> {
        self.agents.values().collect()
    }
}

pub fn version() -> &'static str {
    "2.0.1"
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn module_contracts_are_stable() {
        assert_eq!(ModuleId::ALL.len(), 19);
        assert_eq!(ModuleId::Trust.as_str(), "trust");
        assert_eq!(ModuleId::Trust.ring(), 0);
        assert_eq!(ModuleId::Models.ring(), 2);
        assert_eq!(ModuleId::Floating.ring(), 3);
    }

    #[test]
    fn action_lifecycle_is_distinguishable() {
        let mut r = Registry::new();
        r.record(ActionRecord {
            id: "a1".into(),
            module: ModuleId::Files,
            state: ActionState::Proposed,
            permissions: vec![Permission::LocalStorageRead],
            summary: "read a document".into(),
        });
        assert_eq!(r.action("a1").unwrap().state, ActionState::Proposed);
        r.transition("a1", ActionState::Authorized);
        r.transition("a1", ActionState::Executed);
        r.transition("a1", ActionState::Verified);
        assert_eq!(r.action("a1").unwrap().state, ActionState::Verified);
    }

    #[test]
    fn model_compatibility_is_device_aware() {
        let mut r = Registry::new();
        r.register_model(ModelDescriptor {
            id: "tiny-gguf".into(),
            name: "Tiny".into(),
            format: "GGUF".into(),
            runtime: "llamatik/llama.cpp".into(),
            capabilities: vec!["text".into()],
            requirement: ModelRequirement {
                min_ram_gb: 2,
                min_storage_gb: 1,
                tier: CapabilityTier::Minimal,
                requires_accelerator: false,
            },
            source: Some("huggingface".into()),
            version: Some("1".into()),
        });
        let weak = DeviceProfile { tier: CapabilityTier::Minimal, ram_gb: 4, storage_free_gb: 10, accelerator: None };
        let strong = DeviceProfile { tier: CapabilityTier::Enhanced, ram_gb: 12, storage_free_gb: 64, accelerator: Some("NPU".into()) };
        assert_eq!(r.recommend(&weak).len(), 1);
        assert_eq!(r.recommend(&strong).len(), 1);
    }

    #[test]
    fn ofis_defaults_are_non_intrusive() {
        let b = FloatingSurfaceState::bubble_default();
        assert_eq!(b.kind, FloatingSurfaceKind::Bubble);
        assert_eq!(b.visibility, FloatingVisibility::Docked);
        assert_eq!(b.snap_edge.as_deref(), Some("right"));
    }

    #[test]
    fn agent_presence_registry() {
        let mut r = Registry::new();
        r.register_agent(AgentPresence { agent_id: "local".into(), name: "Origin".into(), local: true, capabilities: vec!["chat".into()], trust: "local".into() });
        assert_eq!(r.agents().len(), 1);
        assert!(r.agents()[0].local);
    }
}
