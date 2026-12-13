# Security policy

Origin Agent handles personal context, so security is a Ring 0 concern.

## Reporting

Please report vulnerabilities privately through GitHub Security Advisories
("Security" → "Report a vulnerability") in this repository. Do not open a public
issue for a suspected vulnerability.

## Ground rules for contributors

- Never commit API keys, server secrets, keystores or `.env` files.
- Client code carries only public identifiers (endpoint and project ID).
- Server-side credentials stay server-side and are read from the environment.
- Every tool, integration and update path must remain permissioned, auditable
  and reversible.
- Treat prompt injection and malicious integrations as first-class threats.
