# riszercz-wizyt

Provider-independent availability observer. Initial offline prototype; no real portal access or booking.

## Modules
- observer-api: shared contracts and DTOs
- observer-core: comparison and observation orchestration
- observer-provider-mock: scripted synthetic results
- observer-app: composition root and temporary in-memory persistence
- observer-integration-tests: initial offline tests

Java 21 / Maven. Run `mvn verify` from repository root.

The demo performs two synthetic observations and prints a day-state change. It does not schedule polling, persist across restarts or send notifications. No live provider is enabled.

Requirements remain in REQUIREMENTS.md; research in RESEARCH.md. Detailed proposed requirements are not marked verified.

## Initial test mapping
REQ-1: mockImplementsSharedContract (partial; reusable suite and architecture checks pending).
REQ-3: apiRejectsInvalidScopeAndDuplicateTerms, failureAndPartialNeverImplyRemoval (partial).
REQ-5: publicationWithoutAvailableTerms, newAndUnchangedTerms, failureAndPartialNeverImplyRemoval (partial).
REQ-2, 4, 6–10: full acceptance tests pending. No claim of requirement completion.
