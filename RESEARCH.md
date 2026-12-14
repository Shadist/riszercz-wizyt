# Research — E1: availability discovery

## Scope and evidence

Research performed on 2026-12-11 using normal, manually operated patient portal searches. This is a research record, not an approved requirements baseline or a claim that automated access is permitted. The product goal is provider-independent availability observation, publication-pattern analysis and optional notifications; automated booking is outside this research scope. REQ-1 in REQUIREMENTS.md governs the API/implementation boundary.

Evidence labels: OBSERVED = reported manual observation in the research conversation; HYPOTHESIS = interpretation requiring verification; UNKNOWN = not established. Historical HAR findings below are transcribed from the research conversation, not independently revalidated in this commit. No raw HARs, credentials, cookies, tokens, patient identifiers or individual appointment/doctor records are retained here.

## E1.01 — First provider

LUX MED Patient Portal is the first investigated provider, not the domain model. Provider-specific routes, IDs, response codes and mappings must remain inside its adapter. Public login entry: https://portalpacjenta.luxmed.pl/PatientPortal/NewPortal/Page/Account/Login

Observed region: provider ID 17, Katowice – Gliwice – Tychy.
Observed service mappings: 4436 = orthopedic consultation; 4614 = urology consultation. These are provider-local identifiers, not shared API identifiers.

## E1.02 — Availability search

OBSERVED: GET /PatientPortal/NewPortal/terms/index returns JSON with success, correlationId, pMode and termsForService.

Observed query fields:
- searchPlace.id, searchPlace.name, searchPlace.type (17, regional label, 0)
- serviceVariantId (4436 or 4614), languageId (10)
- searchDateFrom, searchDateTo, searchDatePreset (observed presets 4 and 9)
- processId (UUID), nextSearch, searchByMedicalSpecialist
- serviceVariantSource (observed 2 or 0), locationReplaced, delocalized
- pnmExecutionId (UUID, observed in one search)

UNKNOWN: required versus optional parameters, supported search windows and whether the endpoint may be accessed outside the normal browser flow. No direct replay is authorized by this document.

Response structure observed:
- termsForService.serviceVariantId
- termsForService.additionalData: preparation and availability flags, including telemedicine/facility availability and previous/next availability information
- termsForService.termsForDays[]: day, correlationId, terms[]
- termsForService.termsInfoForDays[]: day, termsStatus, message, isLimitedDay, isLastDayWithLoadedTerms, isMoreTermsThanCounter, termsCounter (termsNumber and partialTermsCounters)

A response may contain day-status information beyond the date range of the detailed term list. Preserve this distinction rather than assuming an empty list means no published schedule.

Observed term fields: dateTimeFrom, dateTimeTo, doctor object, clinicId, clinic, clinicGroupId, clinicGroup, roomId, serviceId, scheduleId, isImpediment, impedimentText, isAdditional, isTelemedicine, isInfectionTreatmentCenter, partOfDay, priority. No individual term values are retained.

UNKNOWN: uniqueness/stability of scheduleId, timezone semantics, pagination, complete flag semantics and whether all returned terms are bookable for the requested criteria. A candidate identity may need multiple fields; do not assume scheduleId alone is sufficient.

## E1.03 — Day status mapping

| Provider status | Observed meaning (English paraphrase) |
| --- | --- |
| 0 | Availability may exist under other facilities, doctors or times; inspect actual terms and criteria. |
| 1 | UNKNOWN |
| 2 | Service not provided on that day. |
| 3 | All available appointments booked; cancellations may appear. |
| 4 | Schedule not yet published; message can suggest searching again in N days. |
| 5 | Released portion already booked; further terms are released progressively. |

These mappings describe provider messages, not universal status semantics. Unknown values must remain unknown rather than being classified as empty or unavailable.

## E1.04 — Publication snapshots, 2026-12-11

| Service | Appointment dates | Observed day status |
| --- | --- | --- |
| Orthopedics | Dec 11–12 | 3 |
| Orthopedics | Dec 13 | 2 |
| Orthopedics | Dec 14 | 5 |
| Orthopedics | Dec 15–24 | 4 (suggested retry in 1–10 days) |
| Urology | Dec 11 | 0; one actual term returned |
| Urology | Dec 12–13 | 2 |
| Urology | Dec 14–16 | 3 |
| Urology | Dec 17–18 | 5 |
| Urology | Dec 19 | 2 |
| Urology | Dec 20–24 | 4 (suggested retry in 1–5 days) |

HYPOTHESIS: observed messages suggest a roughly three-day publication lead for orthopedics and an eight-day lead for urology (relative to suggested retry dates), potentially with progressive release. These are service/region-specific hypotheses from one snapshot, not verified schedules or exact release hours.

Track all day-state transitions, including 4 to 5 or 3 when no free term is observed. A new term can also reflect a cancellation, not a fresh schedule release. With polling, a transition is bounded by the last successful observation and the first changed observation; the exact publication instant is unknown.

## E1.05 — Search workflow

Reported full-search HAR observation, 2026-12-11, approximately 15:23 local time. Nine requests, all reported HTTP 200. Paths below are relative to /PatientPortal/NewPortal except external analytics.

| Relative observed order | Method | Endpoint | Observed / inferred role |
| --- | --- | --- | --- |
| 1 | GET | /terms/ShowCaptcha | Boolean response; CAPTCHA control |
| 2 | GET | /infoback/index | isInQueue, canBeAddedToQueue, daysInQueue; queue-related |
| 3–4 | POST / OPTIONS | Medallia /api/web/events | External analytics |
| 5 | GET | /terms/getevents | events, dataAvailableFrom, isEndOfList; semantics unknown |
| 6 | GET | /terms/index | Availability JSON |
| 7 | GET | /security/getforgerytoken | Token response; likely CSRF protection |
| 8 | GET | /alternatives/v2 | id, alternatives; alternative suggestions |
| 9 | POST | /AvailabilityLog/Save | Empty body; likely search telemetry |

Reported order is not a dependency graph; several requests overlap. Do not assume any security check is optional or bypassable.

AvailabilityLog/Save observed fields: processId, correlationId, searchParameters (cityId, serviceVariantId, referralTypeId, searchDateFrom/To, facilityIds, doctorIds, languageId, partsOfDay, timeRange), searchResult (allTermsCount, additionalTermsCount). Empty response and local UI changes suggest telemetry and possible client-side filtering, but neither exclusive telemetry purpose nor local caching is proven. Measure fresh successful searches, not cached UI state.

## E1.06 — Authentication and session

OBSERVED:
- Normal login: POST /PatientPortal/Account/LogIn with login and password JSON fields.
- Response uses the spelling succeded; additional fields errorMessage, showCannotLogin, returnUrl, token, errorCode.
- Failed login sample: succeded=false, errorCode=2, token=null, invalid-login/password message.
- Successful login sample: succeded=true with token; observed JWT lifetime (exp minus iat) 600 seconds. This does not establish total HTTP session lifetime.
- Availability HAR was reported to include Cookie and no Authorization: Bearer header. This suggests cookie-based session authentication; exact required credentials and JWT relationship remain unknown.
- Refresh endpoint: GET /PatientPortal/NewPortal/Token/Refresh.
- At about 15:50 local time, following a search at about 15:23 and a period of inactivity, refresh returned HTTP 401.
- A second refresh returned 401 after another idle period; exact elapsed time was not recorded.
- No successful refresh observed. The intended five-minute activity experiment was not completed.

UNKNOWN: inactivity timeout versus absolute lifetime, successful refresh conditions, whether regular normal activity maintains session, precise session expiration signaling, MFA/CAPTCHA frequency.

Proposed safe behavior (not approved requirements): use normal authorized session flow, recognize session failures separately from empty availability, stop on authentication failure requiring user action, CAPTCHA, MFA or access restrictions; no repeated uncontrolled login attempts or evasion. Do not store authentication artifacts in source, logs or fixtures.

## E1.07 — Open hypotheses

| ID | Hypothesis | State |
| --- | --- | --- |
| H-004 | Portal retains fetched terms client-side | Unverified |
| H-005 | Some filters operate locally | Unverified |
| H-006 | AvailabilityLog/Save is exclusively telemetry | Plausible, unverified |
| H-007 | Session expires after inactivity | Supported by two idle failures; exact cause unverified |
| H-008 | Publication lead differs by service | Suggested by one snapshot |
| H-009 | Regular normal activity permits successful refresh | Untested |

## E1.08 — Proposed E2 and research campaign

The observer is a standalone product. Initial proposed campaign: two services, 96 hours, five-minute interval if permitted (1,152 cycles / 2,304 service searches nominally; excludes login, ancillary requests, failures). No automated reservation. Notification channels such as email, SMS or Telegram are candidates, not selected requirements.

Store observation time, provider-independent search scope, normalized day states, availability changes and observation outcome. Distinguish an unavailable term from failed/authentication-blocked searches. Deduplicate notifications and avoid unnecessary personal/health information in messages. Keep provider-specific mapping within implementation under REQ-1.

Potential implementation choices discussed: Java 21, Maven modules, Playwright, Jackson, SQLite, JUnit 5, Docker. Not a finalized technology baseline. Local/offline fixtures and contract tests can be prepared before live access is approved.

Blocking live research: verify provider terms and permission for automated access and suitable request frequency. No such permission or rate limit has been established. Do not deploy or run live polling until this is resolved. No attempt to bypass CAPTCHA, CSRF, MFA or access controls.

Next design step: approve observer functional requirements; define provider-neutral API and DTO contracts; build offline tests and mock provider; then test session lifecycle and run a permitted observation campaign.
