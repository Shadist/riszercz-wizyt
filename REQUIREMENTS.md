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
