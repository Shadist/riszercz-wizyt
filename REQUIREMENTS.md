# Requirements

## REQ-1 — Provider-independent API and extensible architecture

**Status:** Approved by the project owner. Not implemented.
**Verification:** Pending implementation and contract tests.

The system must consistently separate its API (contracts and DTOs) from concrete implementations. No external provider is the architectural baseline.

### Acceptance criteria

1. Public interfaces and shared DTOs belong to an independent API module.
2. Each external provider has its own implementation of the common API. Every search accepts the same API-owned request DTO and returns an API-owned result DTO.
3. Each implementation is responsible for translating common requests into its own provider-specific protocol and mapping responses back to common DTOs.
4. The API must not depend on concrete implementations. Provider-specific identifiers, transport models and protocol details must not leak into shared contracts or business logic.
5. Monitoring, history and notification orchestration must remain independent of concrete providers. Apply the same API/implementation separation to notification and persistence integrations and any future booking capability.
6. Adding a provider must not require changes to existing provider implementations or observer business logic; provider registration/configuration may be necessary.
7. Every provider implementation must pass a shared API contract test suite. Architecture tests must verify dependency boundaries. Do not mark the requirement verified until tests pass.

### Illustrative contract (not a finalized DTO schema)

`AvailabilityProvider.search(SearchRequest): SearchResult`

Both DTOs are owned by the API, not by an external provider. The exact fields and technology choices remain to be designed.

## Observer functional requirements — proposed baseline

The observer is a standalone product. Booking is not required for completion. The following detailed acceptance criteria refine the agreed product direction; they remain proposed until explicitly approved. All requirements below are unimplemented and unverified.

### REQ-2 — Configurable read-only observation
The observer shall periodically search configured scopes using the common provider API. It shall support multiple providers and service scopes, a configurable interval and date window, and a finite campaign or continuous operation.
Acceptance: independent scopes are observed; no booking, cancellation or other appointment mutation is performed; no overlapping duplicate poll for the same scope. The proposed five-minute interval is subject to provider permission and limits.

### REQ-3 — Normalize availability and observation outcomes
Each provider shall map results to API-owned DTOs representing available terms, day publication states and search outcome.
Acceptance: unpublished, partially released, fully booked, not offered, available and unknown states can be distinguished where supported; failure, incomplete data and unknown values are never silently reported as zero availability. Provider-specific IDs and statuses remain internal to the adapter.

### REQ-4 — Record observation history
Store timestamped observations and their scope, outcome, normalized day states and relevant availability changes through a persistence API.
Acceptance: history survives application restart; successful empty observations are distinguishable from failures; no credentials or unnecessary patient data are persisted.

### REQ-5 — Detect changes and publication windows
Compare comparable successful observations for the same scope to identify new or removed terms and day-state transitions.
Acceptance: repeated unchanged snapshots produce no new change event; publication transitions can be detected even when no free terms appear; failed or incomplete observations do not imply removals. Report the interval between the last comparable observation and first changed observation rather than claiming an exact publication timestamp. Distinguish observed availability changes from proven publication events.

### REQ-6 — Notify about matching available terms
Send notifications through a provider-independent notification API when newly observed available terms match configured criteria.
Acceptance: notifications identify the relevant search scope and term timing, with a portal link where supported; unchanged terms do not repeatedly trigger notifications; deduplication survives restart; delivery failure is observable and does not erase the availability event. Email, SMS and messaging adapters are candidates; initial channel remains to be selected. Initial-snapshot and reappearance notification policies remain to be agreed.

### REQ-7 — Session lifecycle and access safeguards
Provider adapters shall handle normal authorized authentication and distinguish expired or rejected sessions from availability results.
Acceptance: stop the affected polling scope when CAPTCHA, MFA, access denial or user reauthentication is required; report the reason without exposing secrets; respect provider rules and limits; no bypass of security controls or uncontrolled login retries. Live polling must not be enabled until permitted access and request frequency have been established.

### REQ-8 — Operational status and privacy
Expose the time and outcome of the last successful observation, failures and notification delivery status; notify about persistent operational failures under a configurable policy.
Acceptance: a stale or failing observer cannot be presented as healthy; sensitive authentication material is excluded from logs, fixtures, repository and notifications; notification content minimizes health-related information.

### REQ-9 — Publication analysis
Produce a report from stored observations summarizing day-state transitions, newly observed terms and likely publication windows by search scope and local time.
Acceptance: report distinguishes observations from inferred patterns; gaps and failed searches are visible; no claim of an exact release time beyond sampling resolution.

### REQ-10 — Requirement verification
Maintain traceability from each feasible functional requirement to integration or contract tests, including architecture boundaries under REQ-1. Offline tests shall use synthetic or sanitized fixtures and mock providers.
Acceptance: each mapped test is identifiable; no requirement is marked verified before its relevant tests pass. Live provider validation is recorded separately from offline verification.

## Proposed initial campaign (configuration, not architectural constraints)
- Two search scopes (orthopedic and urology consultations in the investigated region).
- 96 hours, proposed five-minute interval subject to provider permission.
- Local execution first; hosting and notification adapter selection remain open.
- No automated booking.
