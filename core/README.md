# Origin Core

Ring 0 foundation for Origin Agent: shared contracts, identity boundaries,
permissions, data architecture and device compatibility rules.

Rust-first here does not mean Rust everywhere. This crate stays dependency-free
and portable, and is consumed by the Android experience through a thin boundary.

```bash
cargo test --manifest-path core/Cargo.toml
cargo clippy --manifest-path core/Cargo.toml --all-targets -- -D warnings
```

Current contracts:

- Product constants (`APP_NAME`, `BLUEPRINT_VERSION`)
- Device baseline (`MIN_ANDROID_API` 26, `BASELINE_RAM_MB` 4096)
- `Ring` delivery order (0–3)
- `AccessMode` (Guest / Membership)
- `Processing` (Local / Cloud) for honest UI indicators
