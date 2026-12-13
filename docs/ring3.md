# Ring 3 — Universal Ecosystem

Ring 3 is the interoperability ring: an agent that can describe itself, exchange
messages with other agents, carry its context between devices and join an
ecosystem. This repository implements the **transport-neutral foundations** of
that ring plus a structured **local agent directory**. A hosted relay, a hosted
public directory and distributable SDK packages are deliberately not faked; they
are the next milestone on top of the same contracts.

Everything below lives in
`app/src/main/java/io/originlabs/originagent/core/Ring3.kt` and
`EcosystemRepository.kt`, and is exercised by
`app/src/test/java/io/originlabs/originagent/core/Ring3Test.kt`. The directory
adds `DirectoryEntry`/`DirectoryRepository` in `EcosystemExt.kt` and the
**Directory** tab in `SystemsScreen.kt`.

## What ships

| Contract | Type | Purpose |
| --- | --- | --- |
| Agent card | `AgentCard` | A2A-shaped discovery document: identity, skills, modes, capabilities, provider. |
| Message envelope | `A2AEnvelope` | One JSON-RPC 2.0 `message/send` request with a text part. |
| Pairing token | `PairingToken` / `PairingTokens` | Short-lived, grouped transfer factor with a fingerprint. |
| Device identity | `DeviceIdentity` | Stable id and display name for one installation. |
| Linked device | `LinkedDevice` | A peer that has exchanged a handoff package. |
| Handoff package | `ContinuityPackage` | Schema- and token-checked, self-describing snapshot transfer. |

## Agent card

Schema id: `origin-agent/a2a-card/1`. Protocol version: `0.3.0`. Transport:
`JSONRPC`. The endpoint is `local://origin-agent/a2a` in this build — the card
tells the truth about reachability rather than advertising a server that does
not exist.

```json
{
  "schema": "origin-agent/a2a-card/1",
  "name": "Origin Agent",
  "description": "A local-first personal agent with 3 memories and 2 Spaces on Pixel.",
  "url": "local://origin-agent/a2a",
  "version": "1.0.0",
  "protocolVersion": "0.3.0",
  "preferredTransport": "JSONRPC",
  "defaultInputModes": ["text/plain"],
  "defaultOutputModes": ["text/plain"],
  "capabilities": { "streaming": false, "pushNotifications": false },
  "skills": [
    {
      "id": "memory.capture",
      "name": "Memory capture",
      "description": "Keep a durable, searchable memory on this device.",
      "tags": ["memory", "local"],
      "examples": ["remember the launch is Friday"]
    }
  ],
  "provider": { "organization": "OriginLabs", "url": "https://originlabs.dev" },
  "securitySchemes": {}
}
```

Four skills ship: local conversation, memory capture, Spaces and cross-device
handoff. Streaming and push notifications are declared `false` because there is
no transport for them yet.

## Message envelope

A JSON-RPC 2.0 request, small enough to travel over a clipboard, a QR code or a
future socket without a new protocol:

```json
{
  "jsonrpc": "2.0",
  "id": "0e3d…",
  "method": "message/send",
  "params": {
    "message": {
      "messageId": "0e3d…",
      "role": "user",
      "parts": [{ "kind": "text", "text": "remember the launch is Friday" }],
      "metadata": {
        "from": "device-uuid",
        "to": "peer-uuid",
        "createdAt": 1765000000000
      }
    }
  }
}
```

`A2AEnvelope.decode` rejects anything that is not JSON-RPC 2.0 or not
`message/send`, so a malformed document fails closed.

## Pairing tokens

- Six digits, grouped as `123 456`.
- Ten-minute TTL (`Ecosystem.PAIRING_TTL_MS`).
- Verification normalises digits, so `123456`, `123 456` and `12-34-56` match.
- Only a non-reversible SHA-256 **fingerprint** is displayed after issuance.
- A token is a possession factor for a transfer, not a password. It is embedded
  in the handoff package and checked by the receiving device.

## Cross-device handoff

Schema id: `origin-agent/handoff/1`.

```json
{
  "schema": "origin-agent/handoff/1",
  "exportedAt": 1765000000000,
  "device": {
    "id": "device-uuid",
    "name": "Studio phone",
    "platform": "Android",
    "appVersion": "1.0.0",
    "ring": 3
  },
  "agentCard": { "…": "see above" },
  "handoffToken": { "code": "123 456", "issuedAt": 0, "expiresAt": 0 },
  "payload": {
    "schema": "origin-agent/0.3",
    "messages": [],
    "memories": [],
    "spaces": []
  }
}
```

The import path is intentionally strict:

1. Parse the document and require the handoff schema.
2. Reject an expired or malformed transfer token.
3. Reject a package whose device id is this device.
4. Apply the snapshot through `SnapshotCodec`.
5. Register the sender in the local registry and increment the handoff count.

The same snapshot codec powers JSON backup and restore, so the two paths cannot
drift apart.

The token check is structural — well-formed and unexpired — and is not a
cryptographic proof that the sender is who the card claims. A future relay
milestone adds authenticated pairing on top of the same document.

## Device registry

Stored in `SharedPreferences("origin_ecosystem")`, separate from user content so
it survives a workspace restore. It records the stable device id, a display
name, the pairing token, up to 12 linked devices and the handoff count. Nothing
in this layer touches the network.

## Local agent directory

The **Directory** tab in Systems is a structured, editable list stored on the
device: name, URL or local address, transport (`JSONRPC`, `HTTP+JSON`, `UTCP`,
`LOCAL`) and skills. Entries can be added, edited, removed and exported in the
snapshot. One entry is marked as self and is always rebuilt from the live agent
card, so a restored snapshot never imports another device's identity.

This is a local registry, not a discovery service. It ships and works offline;
a shared, hosted directory does not.

## Honest boundary

Not in this build:

- a hosted relay or live pairing;
- a hosted public directory (the shipped directory is local to the device);
- distributable SDK packages;
- certified A2A interoperability with third-party agents.

Those are the next Ring 3 milestone. The point of this milestone is that the
contracts and the local directory are real, tested and usable today, and that
the UI says so plainly.
