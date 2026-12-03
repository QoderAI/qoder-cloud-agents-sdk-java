# Changelog

## [Unreleased]

## [0.5.0]

### Added

- Add typed Forward `ManagedToolConfig.schedule` and `ScheduleToolConfig.accessScope` for Identity- or Template-scoped Schedule management tools. Preserve unknown fields and omitted/null schedule configuration; Template managed-capability updates remain whole-object replacements.
- Add offline contracts and packaged-consumer checks for Schedule tool scope and direct Managed SA Key Bearer authentication, including rejection without PAT fallback.

### Documentation

- Document Managed SA Key direct calls separately from optional SAT exchange and Forward authentication, and reconcile Forward coverage to 147 HTTP operations including A2A Agent Card discovery.

## [0.4.0]

### Added

- Add Forward Session creation `autoTitle`, Session update `config.multiagent`, Template A2A configuration and authenticated `retrieveAgentCard` discovery for A2A 0.3 and 1.0.
- Add typed Forward OSS storage requests and masked response credentials. Credential omission on update preserves saved credentials; mounting requires the OSS Beta header and server-side authorization.
- Add Managed Thread `eventDeltas` selectors that survive reconnects, OAuth refresh `resource`, expiry and redacted refresh accessors, and top-level MCP `Tool.permissionPolicy` for the default governing unlisted tools.

### Breaking changes

- Forward `SessionUpdateParams.config` now uses `SessionUpdateConfig`, separate from the creation `SessionConfig`. `MultiagentEntry` now implements `JsonSerializable` rather than extending `JsonObject`, so it can preserve string references as well as objects.

### Migration

- Use `SessionUpdateConfig.builder()` for Session update model/environment variables and multiagent settings. Continue using `SessionConfig.builder()` for creation; multiagent is update-only. Replace any `JsonObject` variable holding a `MultiagentEntry` with `MultiagentEntry` or `JsonSerializable`.

### Fixed

- Cancel active Skill and File downloads before releasing their response bodies, and defer body closure until in-flight reads exit. Closing a client during a blocked download read now raises the SDK abort error instead of an Okio `Unbalanced enter/exit` exception.
- Preserve Forward multiagent string references when decoding a Template or Session override; typed roster access no longer rejects valid string entries.
- Send the required `scope: by_schedule_ids` in Forward `schedules().archiveMany(...)`. Earlier releases sent only `schedule_ids`, so every batch archive request was rejected with HTTP 400 `invalid_request`; existing calls work without code changes.

## [0.3.0]

### Added

- Bind a Managed Session to a BYOC MCP tunnel with `tunnel_id` at creation. On Forward, set the tunnel on a Template for its sessions to inherit. Managed Deployments also accept and return the binding. Template and Deployment updates can replace or clear it.

- Add Forward Session budget builders/getters with decimal-string limits and preserved omission/null clearing, Session model overrides and typed approval evaluation details.
- Add `startupScript()` and builder setters to Forward/Managed Environment configurations. Scripts run on sandbox start/resume; self-hosted execution is controlled by the external worker.

### Fixed

- Read event-level `evaluatedPermission()` as a string in Forward and Managed.
- Stop Forward/Managed Thread resumable streams after `session.thread_status_terminated` in synchronous and asynchronous clients. Idle events keep the subscription open, and Session streams continue after a child Thread ends.

### Breaking changes

- `SessionEvent.evaluatedPermission()` returns `String` instead of `Map<String, JsonValue>` in both layers.

### Migration

- Compare `event.evaluatedPermission()` to `"allow"`, `"ask"` or `"deny"`; optional Forward automatic decision details are under `event.evaluation().evaluatedPermission()`.
- Set `budget(SessionBudget.builder().type("limit").maxCreditCost("100.00").build())` to limit Credits. Omit the setter to keep the default/current limit; `budget(null)` clears it.
- Use `SessionConfig.builder().model(ModelConfig.of("ultimate"))` to override the model. Omit on create to inherit; `.model(null)` on update restores inheritance. `field(...)` distinguishes absent and null responses.

### Changed

- Remove resource-specific sections and inventories from the README to keep it focused on SDK setup and shared client behavior.

## [0.2.0] - 2026-10-29

Bring Forward additions and Managed API support together in one Java 8 compatible release.

### Added

- Add `ManagedClient` / `AsyncManagedClient` and 107 documented Managed operations: Agents and versions, Deployments and Runs, Sessions/Threads/events/resources, Environments/self-hosted Work, Files, Skills/Versions, Vaults/Credentials/OAuth, Memory Stores, Models and Dreams.
- Add typed Managed budget and Credits, Agent runtime patches, versioned multiagent references, OSS storage, repository resources and exact Session provenance markers. Preserve null/omitted values and unknown response fields; retain POST search filters and opaque cursors.
- Add Managed independent JAR examples, opt-in CN/Global PAT/SA integration groups, official-response contract fixtures and API coverage documentation.
- Add typed synchronous/asynchronous Forward resource Search for Environments, Files, Skills and Vaults, retaining body filters, Identity query scope and Beta selectors across cursor pages.
- Add Forward Dream create/list/retrieve/cancel/archive, Channel Pairing list/retrieve/update, and Decision create/retrieve/list with typed input, output and precise score values.
- Add Identity auto-memory configuration, independent mount access and pagination, Schedule file resources, optional Run input snapshots, and Credits accessors for Session events.
- Mark typed Session creation with `__qca_sdk_created`, `__qca_sdk_language` and the actual package version; preserve custom metadata and reject conflicting reserved values before HTTP.
- Add Forward Webhook endpoint creation, listing, retrieval, partial update, deletion, enable/disable and synthetic test delivery.
- Add raw-body webhook signature verification with HMAC-SHA256, multiple v1 signatures and a 300-second timestamp window; include receiver examples and offline contracts.
- Public Java 8 HTTP transport and per-attempt interceptor contracts for custom networking and tracing, without exposing OkHttp types. Cancellation reaches downstream transport futures; SSE bodies remain streaming. Storage downloads use the transport without API credentials or interceptors. WebSockets and SA Key exchange retain their existing transports.
- Synchronous/asynchronous `request(ApiRequest, RequestOptions)` for additional JSON endpoints, reusing authentication, retries, cancellation and response metadata with relative path segments.
- Synchronous/asynchronous `withOptions(...)` to derive independently closeable clients while retaining resolved authentication and unspecified settings. Caller-supplied credentials and transports remain caller-owned.

### Fixed

- Use a plain-text greeting in Schedule/Batch live checks so model identifier-protection refusals do not obscure API verification; retain exact reply, ownership and terminal-state assertions.
- Serialize text Outcome rubrics with the documented `content` field. Keep `text()` and `Builder.text(...)` as deprecated aliases for content.
- Add typed image `file_id`, Memory Store creation-mount `access`, Schedule/Run `initial_events_version` and Pairing `created_at` / `updated_at` fields. Missing versions remain unknown rather than becoming zero.

### Migration

- Prefer `OutcomeRubric.content()` / `Builder.content(...)`; raw JSON callers must replace the old rubric `text` key with `content`.
- Typed Session creation now adds three metadata entries. Do not use different values/types for these exact reserved keys, and allow for them within the service metadata limit. Other metadata, including future prefixed keys, remains unchanged.

### Removed

- Remove the deprecated Managed `skills().update(...)` API and `managed.SkillUpdateParams` before the 0.2.0 release, including asynchronous and `withResponse()` variants. Use `skills().versions().create(...)` for Skill content updates; it does not replace Skill metadata updates. Forward Skill APIs are unchanged.

## [0.1.0] - 2026-10-21

First stable release of the Java SDK for the Forward API, using `com.qoder.sdk:qoder-cloud-agents-sdk:0.1.0`.

### Features

- Java 8 compatible synchronous and asynchronous clients, checked on Java 8, 11, 17, 21 and 25.
- Shared PAT, static SAT and custom credentials, plus `ServiceAccountCredential` for automatic SA Key exchange, SAT caching and refresh. Forward administrator/Identity SAT issuance and revocation use explicit per-call SA Keys.
- Typed Forward resource APIs for Models, Templates, Identities and configuration, Sessions and Threads, Memory Stores, Environments, Files, Skills, Vaults and Credentials, Schedules, Batches, Channels and Pairing, Usage and Drive.
- Session/Thread SSE subscriptions with cancellation and explicit resumption; Realtime conversations with text/PCM audio, typed events, acknowledged close and History.
- Shared request options, timeouts, retries, pagination, response metadata and typed errors, with resource-lifecycle examples and API guides. Managed API support is planned for a future release and is not included in 0.1.0.

### Changed

- Promote the RC's API and runtime behavior without implementation changes; update installation, example and maintenance documentation for Maven Central consumption.

### Migration

- From `0.1.0-rc.1`, change only the dependency version to `0.1.0`.
- From the earlier internal `com.qoder:qca-sdk:0.1.0-SNAPSHOT`, use `com.qoder.sdk:qoder-cloud-agents-sdk:0.1.0`. Java imports remain under `com.qoder.cloudagents`.

## [0.1.0-rc.1] - 2026-10-21

First public release candidate for installation and integration testing ahead of `0.1.0`.

### Changed

- Use `com.qoder.sdk:qoder-cloud-agents-sdk` as the Maven coordinates. Java packages remain under `com.qoder.cloudagents`.

### Fixed

- Repeated default header settings now replace earlier values case-insensitively, while per-request headers retain precedence.
- Realtime handshake and connection failures now retain the underlying exception through `RealtimeException.getCause()` for diagnostics.
- Resumable SSE subscriptions honor valid `Retry-After` and `retry-after-ms` response headers after HTTP retries are exhausted, while cancellation and total deadlines still interrupt reconnect waits.
- Closing an active event subscription records cancellation before releasing its reader, preventing a race that could incorrectly report successful completion.

### Validation

- Manual Maven Central release workflow with source/CI checks, verified artifact digests, signing, retained deployment recovery, public package verification and matching GitHub Release notes. Publishing uses repository Actions secrets and proceeds after preflight without a separate environment approval.
- Disposable-key signing checks verify the release bundle without uploading it to Maven Central.
- Accept documented assistant-message projections in Realtime Work History while still checking Work IDs, terminal events and pagination.
- Complete Schedule/Batch execution, Usage pagination/filtering, Identity SAT permissions/revocation and Realtime Work/History acceptance in CN and Global.
- JDK 8/11/17/21/25 compatibility CI, package-content and Java 8 bytecode checks, and retained test reports and candidate checksums.
- Opt-in packaged-JAR live checks for CN/Global PAT/SA, isolated resources, Session/Thread SSE and Realtime text/PCM/History, with cleanup and redacted diagnostics.
- Correct file download examples to use `session_resource`, verify Skill ZIP contents after server-side wrapping, and validate the documented Realtime close outcomes plus persisted History.

### Added

- Realtime conversation creation with required idempotency keys and separate History cursor pagination.
- Shared PAT/SA WebSocket authentication, validated voice.ready gating, typed text/PCM/transcript/Work events, bounded queues, cancellable asynchronous operations, stage timeouts and acknowledged graceful close.
- Text/raw-PCM and History examples consuming the installed JAR, without audio device dependencies or automatic input replay.

- Session and Thread SSE subscriptions with Java 8 iteration, asynchronous opening, ordered callbacks, cancellation, response metadata and explicit Last-Event-ID resumption.
- Bounded incremental SSE parsing, shared PAT/SA authentication on reconnect, subscription-wide deadlines and an independent packaged streaming example.

- Java 8 compatible Maven foundation for Forward, with synchronous and asynchronous clients sharing authentication and HTTP behavior.
- PAT, static SAT, custom credentials and explicit `ServiceAccountCredential` with lazy exchange, shared refresh and expiry handling.
- Model listing, response metadata, unknown JSON fields, timeout/retry overrides and cancellation.
- Template create, update, retrieve, list, archive and clone with synchronous/asynchronous methods and structured model, tool, MCP, Skill, managed-tool, multi-agent and resource configuration.
- Immutable request builders preserving omitted/null/empty values, and lazy Template cursor pagination with cancellation, retained request options and repeated-cursor detection.
- A Template lifecycle example with archive cleanup and independent packaged-consumer verification.
- Identity CRUD, administrator ensure, statistics, associated Template listing, clear, enable and disable, with synchronous/asynchronous methods and response metadata.
- Identity Config listing, retrieval, upsert and effective configuration retrieval; typed sparse overrides, partial model settings and null-based inheritance restoration.
- Shared cursor pagination for Templates, Identities and Identity Configs, preserving nested resource paths and filters.
- An isolated Identity configuration example with clear-before-delete cleanup and independent JAR consumer tests.
- Identity Memory Store mount/list/detach, preserving server order and separating detach from Store deletion.
- Session create/list/retrieve/update/archive/cancel, event send/history, file attachment and Thread retrieval/archive/history, with synchronous/asynchronous response access.
- Typed Session configuration, content blocks, outcome rubrics, usage and Thread statistics; unknown events and exact JSON numbers remain available.
- A Session lifecycle example with optional shared Memory Store mounting and independent JAR consumer tests for cleanup and failure recovery.
- Memory Store CRUD/archive, Memory CRUD and Version list/retrieve/redact, with synchronous/asynchronous methods, response metadata and cursor pagination.
- Typed Store creation mounts, immutable metadata replacement, optimistic Memory updates with content hashes, and distinct missing/empty/redacted content states.
- An isolated Memory Store lifecycle example that cleans only its own Store and test data, with packaged-consumer tests covering success and failure recovery.
- Environment CRUD/archive with typed cloud/self-hosted configuration, package lists and setup scripts.
- File metadata/list/delete, multipart byte/path/stream uploads, signed download grants and owned streaming downloads with isolated storage requests.
- Page-token pagination, optional Identity scope queries, upload replay/ownership rules and download timeout/cancellation through body reads.
- An isolated Environment/File example with content comparison and packaged-consumer cleanup tests.
- Offline contract/authentication/transport tests, independent JAR consumer example and Java compatibility CI matrix.
- Skill and immutable Skill Version APIs with repeated multipart files, legacy compatibility and owned direct ZIP downloads.
- Vault and Credential APIs with typed secret creation/rotation parameters, redacted response models and metadata merge patches; credential rotation always disables automatic retries.
- Skill/Vault page-token pagination and owner-scope queries, plus an isolated packaged-consumer example that verifies downloaded ZIP members and exact SKILL.md contents and cleans up its own resources.

- Schedule and Schedule Run APIs with manual/automatic trigger configuration, merge patches, explicit bounded archive, source metadata and cursor pagination.
- Batch and Batch Task APIs with idle-window control, queue reasons, exact decimal usage, structured task errors and separate output/error URL grants.
- Opt-in Schedule execution and Batch submission examples with installed-JAR consumer checks and recovery-safe input retention.

- Baseline Channel CRUD, cursor listing, message-scope Pairing/revocation and QR authorization with synchronous/asynchronous clients and typed configuration.
- Current Channel credential fields, code-or-ID pairing selectors, scope details and QR error states; separate request-only credentials from response models.
- Disabled Channel lifecycle and explicit QR/Pairing UI helpers, with packaged-consumer checks that keep authorization secrets out of default output.

- Hourly Identity/Template Usage aggregation with precise decimals, multiple-ID filters and cursor pagination.
- Forward admin/Identity SAT issuance and revocation with isolated per-call SA Key authentication, disabled retries and safe default object output.
- Drive listing, upload/download URL grants, entry deletion and clearing, preserving server order, opaque page tokens, path encoding and legacy response compatibility.
- Usage, Token management and Drive round-trip examples with installed-JAR consumer checks, scoped cleanup and storage credential isolation.
- HTTP error request ID fallback from top-level and nested error bodies when response headers omit it.

This release candidate is available from Maven Central. See the [maintenance guide](docs/maintaining.md) for checks and delivery boundaries.
