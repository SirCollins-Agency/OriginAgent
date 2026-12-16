# Fastlane Integration (Origin Agent)

Fastlane is used to standardize Android build/test/release lanes.

Reference: https://docs.fastlane.tools/

## Lanes

- `fastlane android test` — run unit tests
- `fastlane android debug` — assemble debug APK
- `fastlane android release` — assemble release APK
- `fastlane android core_test` — run Rust core tests
- `fastlane android ship tag:v0.0.1` — build release artifacts

## CI/Release

GitHub Actions remains the source of truth for automated CI and tagged releases. Fastlane provides local/maintainer parity and can be invoked from CI as needed.
