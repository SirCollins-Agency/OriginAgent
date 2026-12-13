//! Origin Core — the Ring 0 foundation of Origin Agent.
//!
//! This crate holds contracts shared by every Origin surface. It deliberately
//! has no dependencies: it must stay portable, auditable and cheap to build on
//! constrained devices.
//!
//! The Android application consumes the same contracts through the Kotlin
//! layer; keep the two in sync when a contract changes.

#![forbid(unsafe_code)]

/// Product name used in diagnostics and UI copy.
pub const APP_NAME: &str = "Origin Agent";

/// Version of the product blueprint this foundation implements.
pub const BLUEPRINT_VERSION: &str = "0.1.0";

/// Lowest Android API level supported by the product (Android 8.0).
pub const MIN_ANDROID_API: u32 = 26;

/// Reference device memory baseline in mebibytes (4 GB).
pub const BASELINE_RAM_MB: u32 = 4_096;

/// The four development rings defined by the blueprint.
///
/// Each ring is validated before the complexity of the next is allowed to
/// compromise the foundation.
#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash, PartialOrd, Ord)]
pub enum Ring {
    /// Trust and foundation: contracts, identity, permissions, data, recovery.
    Foundation,
    /// Essential intelligence: interaction, models, memory, Spaces, Folders.
    Essential,
    /// Autonomous intelligence: planning, skills, MCP/UTCP, automation.
    Autonomous,
    /// Universal ecosystem: A2A, SDKs, cross-device continuity, deployments.
    Universal,
}

impl Ring {
    /// One-based ring number, matching the blueprint's Ring 0–3 naming.
    #[must_use]
    pub const fn number(self) -> u8 {
        match self {
            Self::Foundation => 0,
            Self::Essential => 1,
            Self::Autonomous => 2,
            Self::Universal => 3,
        }
    }

    /// Every ring in delivery order.
    #[must_use]
    pub const fn delivery_order() -> [Self; 4] {
        [
            Self::Foundation,
            Self::Essential,
            Self::Autonomous,
            Self::Universal,
        ]
    }
}

/// How a person reaches the product.
///
/// Access mode is independent of `OneOrigin` membership, Royal recognition and
/// commercial subscriptions.
#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash)]
pub enum AccessMode {
    /// Useful without registration. Never a deliberately crippled trial.
    Guest,
    /// Expanded, recommended experience for eligible `OneOrigin` participants.
    Membership,
}

/// Where a unit of work is processed, so the UI can be honest about it.
#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash)]
pub enum Processing {
    /// On the device.
    Local,
    /// Off the device, with explicit authorization.
    Cloud,
}

/// Minimum facts needed to judge baseline compatibility.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct DeviceProfile {
    /// Reported Android API level.
    pub android_api: u32,
    /// Total device memory in mebibytes.
    pub ram_mb: u32,
}

impl DeviceProfile {
    /// Whether the device meets the Android 8.0 / 4 GB reference baseline.
    ///
    /// Meeting the baseline is a floor, not a guarantee of optimized
    /// performance: the blueprint requires representative device testing.
    #[must_use]
    pub const fn meets_baseline(self) -> bool {
        self.android_api >= MIN_ANDROID_API && self.ram_mb >= BASELINE_RAM_MB
    }

    /// Fraction of the reference memory budget this device provides, capped at
    /// 1.0. Useful for choosing smaller local models on constrained hardware.
    #[must_use]
    pub fn memory_fraction(self) -> f32 {
        #[allow(clippy::cast_precision_loss)]
        let fraction = self.ram_mb as f32 / BASELINE_RAM_MB as f32;
        if fraction > 1.0 { 1.0 } else { fraction }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn baseline_is_android_eight_with_four_gigabytes() {
        assert_eq!(MIN_ANDROID_API, 26);
        assert_eq!(BASELINE_RAM_MB, 4_096);
    }

    #[test]
    fn rings_are_ordered() {
        let rings = Ring::delivery_order();
        assert_eq!(rings.map(Ring::number), [0, 1, 2, 3]);
        assert!(rings[0] < rings[3]);
    }

    #[test]
    fn reference_device_meets_baseline() {
        let device = DeviceProfile {
            android_api: 26,
            ram_mb: 4_096,
        };
        assert!(device.meets_baseline());
        assert!((device.memory_fraction() - 1.0).abs() < f32::EPSILON);
    }

    #[test]
    fn older_or_smaller_devices_do_not_meet_baseline() {
        let old = DeviceProfile {
            android_api: 25,
            ram_mb: 8_192,
        };
        let small = DeviceProfile {
            android_api: 34,
            ram_mb: 2_048,
        };
        assert!(!old.meets_baseline());
        assert!(!small.meets_baseline());
        assert!((small.memory_fraction() - 0.5).abs() < f32::EPSILON);
    }
}
