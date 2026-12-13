# Roadmap

Origin Agent ships in rings. Each ring is only built on foundations that are
already delivered, and a feature is only called delivered when it builds, works
offline and is covered by tests where practical. This file sequences the next
work; [rings.md](rings.md) records the current state.

## v1.0.0 — Stable workspace and intelligence systems (shipped)

The first stable release completes the private, local workspace and surfaces the
intelligence systems that were previously runtime-only:

- Markdown, plain-text and PDF intake through the system picker, with on-device
  text extraction, a 40 MB file guard and a 120k-character cap that is stated
  rather than hidden.
- A Library that separates **Memory** from **Files**, searches titles, page text
  and filenames, filters by Space and folder, pins kept material and opens a
  detail sheet.
- Files can be added directly to a Space; Space counts include them.
- A **Model Hub** that probes any OpenAI-compatible endpoint, lists the models it
  actually serves, selects one for the Agent, and searches the public Hugging
  Face GGUF catalogue. Origin local remains the always-available floor.
- **Plans and sub-agents** with visible steps, per-step results, a stop control
  and a pause before any external action.
- **Tools and skills** with declared permissions, enable/disable state and a
  visible result for every run.
- **MCP and UTCP** endpoint management with real probes, on/off state and
  removal. Secrets stay on the device.
- A dynamic **local directory** that adds, updates, removes and resyncs agents
  from the live agent card.
- Backups, handoff packages and the `origin-agent/1.0` snapshot carry folders,
  items, page counts, truncation state, plans and directory entries.

**Definition of done for the release:** `./gradlew testDebugUnitTest` and
`cargo test --manifest-path core/Cargo.toml` pass; a debug APK installs; a
Markdown, a text file and a selectable-text PDF all import and survive
export/import.

## Next — remaining Ring 1 and Ring 2 surfaces

1. **Automations editor and scheduler.** Give the persisted automation model a
   screen, then a real `WorkManager`-backed daily/weekly cadence with
   notification permission and a "last ran / next due" record.
   - Done when a scheduled automation survives a reboot and records its run
     history, and the UI states plainly that nothing runs while disabled.
2. **Personalisation screen.** Render the `PersonalizationEngine` profile:
   preferred name, working themes, Space affinities and the evidence behind each
   suggestion, each editable.
   - Done when nothing is inferred silently and every value can be cleared.
3. **Explorer and folder management.** Promote the Library's folder filters into
   a real Explorer: create, rename, move and delete folders, browse unfiled
   material, and see Spaces beside folders without conflating them.
   - Done when folder changes round-trip through the snapshot and deleting a
     folder leaves its items unfiled rather than deleting them.
4. **Extension hardening.** Per-endpoint permission prompts, request/response
   previews and a local audit log for MCP/UTCP calls.

## Then — Ring 3's ecosystem

5. **Hosted relay and live pairing.** A bring-your-own or Origin-hosted relay
   that serves the existing card/envelope contract, plus live pairing that does
   not require exporting a file. This needs real hosting and is not claimed
   today.
6. **Distributable SDK.** Publish the card, envelope and snapshot contract as a
   small Kotlin/TypeScript package with conformance fixtures.
7. **Conformance surface.** Expose the `Conformance` report as a dedicated view
   with the reason behind every failed check.

## Continuous — Ring 0 quality

- Structured, opt-in telemetry for crash and import diagnostics; no message or
  document content.
- A device test matrix covering Android 8+ and 4 GB RAM reference hardware.
- A Play Console listing and review before any store distribution; release
  signing already uses a protected keystore.
- Accessibility pass: contrast, touch targets, TalkBack labels and font scaling
  on every screen.

## How to use this roadmap

Work items are ordered by dependency, not by ambition. A later item may only
start when the acceptance criteria of the item it builds on are met. When a
milestone ships, move its row in [rings.md](rings.md) and add a changelog entry;
this file then points at the next unstarted item.
