# Roadmap

Origin Agent ships in rings. Each ring is only built on foundations that are
already delivered, and a feature is only called delivered when it builds, works
offline and is covered by tests where practical. This file sequences the next
work; [rings.md](rings.md) records the current state.

## v1.1.0 — Real models, background automation and the hosted network (shipped)

This release closes the gap between “the runtime exists” and “a person can use
it from a screen”:

- **On-device models that actually download and answer.** A curated catalogue of
  six public models (LFM2.5 230M/350M, Qwen3 0.6B, Qwen2.5 0.5B, Qwen3.5 0.8B
  and Qwen2.5 1.5B) pulls weights directly from the model's public source,
  resumes a partial file, verifies the published SHA-256 and only then installs
  it in app-private storage. A search covers the public Hugging Face LiteRT and
  GGUF catalogues, shows each repository's real files and recommends the one
  that fits the phone. A custom `.task`/`.litertlm`/`.gguf` URL can be added
  with an optional checksum. `.litertlm` runs through LiteRT-LM, `.task`
  through MediaPipe, and `.gguf` through the bundled QVAC runtime on Android 9+
  arm64; prompts and ranked memory stay local. If a runtime cannot load a file,
  the Agent says why and falls back instead of pretending.
- **A personalisation screen.** Display name, pronouns, tone, response length,
  context and boundaries are written by the person, stored on-device, added to
  every prompt and can be cleared. Nothing is inferred in the background.
- **An Explorer.** Create, rename and delete folders, filter by folder or
  Unfiled, and move any Library item. Deleting a folder never deletes its items.
- **Background automation.** A dedicated Automation screen creates and edits
  automations; WorkManager schedules enabled daily/weekly jobs as unique work,
  surviving process death and reboot. Each run writes a brief to the Library,
  updates run history and notifies when permission is granted. On-open
  automations are run on demand.
- **A hosted public directory.** `origin_network/agents` in Appwrite lists
  published agents and accepts publish, save-locally and remove actions. The
  directory is public; writes are limited to the owning anonymous session.
- **Live pairing.** A ten-minute Appwrite relay carries an AES-GCM encrypted
  handoff between two devices. Only a SHA-256 hash of the code is stored, so the
  service cannot read the code or the payload. The receiving device applies the
  handoff and closes the session.
- **Version 1.1.0** (`versionCode` 8), with tests covering the catalogue
  invariants, prompt composition, personalisation, pairing encryption and
  automation briefs.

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

## Next — hardening the surfaces that now exist

1. **Extension hardening.** Per-endpoint permission prompts, request/response
   previews and a local audit log for MCP/UTCP calls.
2. **Automation controls.** Per-automation network/local policy, a quiet-hours
   window and a visible "next due" that accounts for WorkManager deferral.
   - Done when an automation can be paused by policy without losing its history
     and the UI distinguishes "scheduled" from "actually ran".
3. **On-device model quality.** A device compatibility report for LiteRT-LM,
   MediaPipe and QVAC backends (CPU/GPU), a storage preflight that names the
   exact bytes needed, and runtime selection when more than one model is
   installed.
   - Done when a device that cannot load a model is told before a 1.6 GB
     download, and every failure has a readable reason.
4. **Hosted directory stewardship.** Reporting a listing, editing a published
   entry in place, and a bounded page for browsing beyond the newest 60 agents.

## Then — Ring 3's ecosystem

5. **Distributable SDK.** Publish the card, envelope and snapshot contract as a
   small Kotlin/TypeScript package with conformance fixtures.
6. **Conformance surface.** Expose the `Conformance` report as a dedicated view
   with the reason behind every failed check.
7. **Authenticated peer identity.** Bind a hosted directory listing to a durable
   account identity, not only an anonymous session, so a peer can be verified
   across reinstalls.
   - Done when a published agent can prove continuity without exposing the
     person's local content.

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
