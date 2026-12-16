# Origin Core (Rust)

`origin-core` is the Rust shared-core foundation for Origin Agent.

## v0.0.1 scope

- Product identity constants.
- Stable module identifiers (including `Explore`).
- A small, serializable module registry for cross-platform use.
- Unit tests.

## Build & test

```bash
cargo test -p origin-core
```

## Direction

This crate is intended to grow into the shared Origin Core described in the Blueprint (contracts, data models, trust/policy primitives, runtime adapters) and to expose bindings via UniFFI where appropriate.
