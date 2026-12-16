# Origin Agent v0.0.1 — Foundation Architecture

This document describes the v0.0.1 foundation reset.

## Goals

- Provide a clean, buildable Android-first baseline.
- Align structure with the Origin Agent Blueprint capability boundaries.
- Keep the foundation modular, local-first, and replaceable.
- Make **Explore** a first-class module.

## What is included

### Android app (`/app`)
- Kotlin + Jetpack Compose + Material 3.
- Adaptive light/dark theme (Origin brand palette).
- Navigation shell with module entry points: Interact, Explore, Spaces, Projects, Settings (and secondary screens for Library, Model Hub, Customize).
- No Lucide. Material Symbols/icons via Material icon set.

### Rust core (`/core/origin-core`)
- Small shared-core seed with stable module IDs and a serializable registry.
- Test-covered.

## Module boundaries (v0.0.1)

| Module | Role | v0.0.1 state |
|---|---|---|
| Origin Interaction | Primary agent surface | UI placeholder |
| Origin Explore | Unified discovery/management | UI module (first-class) |
| Origin Spaces | Context/ownership boundaries | UI placeholder |
| Origin Projects | Sustained work environments | UI placeholder |
| Origin Library | Knowledge/reusable resources | UI placeholder |
| Origin Model Hub | Model/runtime management | UI placeholder |
| Origin Customize | Personalization | UI placeholder |
| Origin Settings | Preferences/controls | UI placeholder |

## Principles applied

- **Modular & replaceable**: modules are separated by package/route boundaries; core IDs live in Rust.
- **Local-first**: no mandatory cloud dependencies.
- **Android-first**: minSdk 26 (Android 8.0+), targetSdk 35.
- **Trust & clarity**: no secrets in repo; transparent placeholders.

## Next (post-foundation)

- Ring 0: real data contracts, Origin Data, observability, trust/permissions model.
- Ring 1: functional Interaction, local model/runtime integration, real Explorer/Library/Projects.
- Ring 2+: adaptive/proactive intelligence, workflows, skills, extensions, connect.
