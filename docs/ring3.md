# Ring 3 — Universal Ecosystem

Ring 3 is the interoperability ring: an agent that can describe itself, exchange
messages with other agents, carry its context between devices and join an
ecosystem. This repository implements the transport-neutral foundations, a
structured local directory, a hosted public directory and a short-lived live
pairing relay. The hosted pieces are real Appwrite services, not a mock; they
require a connection and say so when unavailable. Distributable SDK packages are
still ahead.

Everything below lives in
`app/src/main/java/io/originlabs/originagent/core/Ring3.kt`,
`EcosystemRepository.kt`, `EcosystemExt.kt` and `Network.kt`, and is exercised by
`app/src/test/java/io/originlabs/originagent/core/Ring3Test.kt`. The **Directory**
tab in `SystemsScreen.kt` hosts both the local list and the hosted directory.

## What ships

| Contract | Type | Purpose |
| --- | --- | --- |
| Agent card | `AgentCard` | A2A-shaped discovery document: identity, skills, modes, capabilities, provider. |
| Message envelope | `A2AEnvelope` | One JSON-RPC 2.0 `message/send` request with a text part. |
| Pairing token | `PairingToken` / `PairingTokens` | Short-lived, grouped transfer factor with a fingerprint. |
| Device identity | `DeviceIdentity` | Stable id and display name for one installation. |
| Linked device | `LinkedDevice` | A peer that has exchanged a handoff package. |
| Handoff package | `ContinuityPackage` | Schema- and token-checked, self-describing snapshot transfer. |
| Hosted agent listing | `OriginNetworkRepository` | Public Appwrite directory of published agent endpoints. |
| Live pairing relay | `OriginNetworkRepository` | Ten-minute session plus encrypted handoff replies; the code is stored only as a hash. |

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
  "version": "1.1.0",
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
    "appVersion": "1.1.0",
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

This is a local registry and it works offline. It is not a discovery service by
itself; the hosted directory below is the shared half.

## Hosted public directory

The **Directory** tab also talks to a real Appwrite collection,
`origin_network/agents`. Publishing creates a document owned by the app's
anonymous Appwrite session; the document is readable by anyone using the app and
deletable only by its owner. A listing carries:

| Field | Meaning |
| --- | --- |
| `name`, `description` | What the agent is called and what it can do. |
| `url`, `transport` | Where it can be reached and how (`JSONRPC`, `HTTP+JSON`, `UTCP`, `LOCAL`). |
| `skills` | Comma-separated skill ids from the live agent card. |
| `deviceId`, `appVersion`, `platform` | Provenance for the listing. |
| `kind`, `contact`, `publishedAt` | Kind, optional contact and publication time. |

The tab lists the newest 60 listings, saves a peer to the local directory and
removes the current session's own listing. The directory is public by design:
treat everything published as visible to anyone with the app, and never put a
secret in the description or contact field. A listing is a discovery hint, not
proof that the endpoint is online or safe.

## Live pairing relay

Live pairing moves a handoff between two online devices without exporting a
file. It uses two Appwrite collections:

- `origin_network/pairing_sessions` holds `code` (a SHA-256 hash of the
  normalised ten-character code), `hostDeviceId`, `hostName`, `hostPlatform`,
  `hostUserId`, `expiresAt`, `state` and `createdAt`.
- `origin_network/pairing_replies` holds `sessionId`, `fromDeviceId`,
  `fromName`, `payload` and `createdAt`.

The host generates a code from an unambiguous alphabet, creates the session and
polls for replies every 2.5 seconds until the ten-minute TTL expires. The guest
normalises the code, finds the session by hash, derives an AES-256 key from the
code with SHA-256, encrypts the handoff JSON with AES-GCM (12-byte IV, 128-bit
tag) and posts the ciphertext. The host decrypts it, imports the snapshot only
if the schema and token checks pass, then deletes the replies and the session.

The service never receives the code in plaintext, so it cannot derive the key or
read the payload. It does see session metadata and ciphertext. A payload larger
than the relay limit is rejected with a message telling the person to use
**Create handoff** instead. If the service is unreachable, the offline handoff
path still works.

## Honest boundary

Not in this build:

- distributable SDK packages;
- certified A2A interoperability with third-party agents;
- a durable, authenticated peer identity beyond the Appwrite session that owns a
  listing;
- moderation or verification of hosted directory listings;
- guaranteed relay delivery: both devices must be online, and a session expires
  after ten minutes.

The contracts, the local directory, the hosted directory and the encrypted relay
are real, tested where they can be tested in this environment, and described
plainly in the UI. Hardware testing of the full pairing flow is still required
before it is called store-ready.
