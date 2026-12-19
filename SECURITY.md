# Security Policy

Origin Agent is local-first and least-privilege by design.

## Reporting vulnerabilities

Report security issues privately to the repository owner via GitHub Security Advisories (preferred). Do not open public issues for exploitable vulnerabilities.

## Build security

- No credentials, tokens, or signing secrets are committed.
- Release APKs are published with SHA-256 checksums (`SHA256SUMS.txt`).
- Dependency versions are pinned in `gradle/libs.versions.toml` and Rust `Cargo.toml`.
- No network permission is requested by the Android manifest in v1.0.0.
- No telemetry or analytics are collected by default.

## Trust model

Consequential actions are distinguished as `Proposed → Authorized → Executed → Verified` (with rejection/reversal states) in `origin-core`. Autonomy is proportionate to permissions, risk, and user intent. High-impact actions require explicit consent.
