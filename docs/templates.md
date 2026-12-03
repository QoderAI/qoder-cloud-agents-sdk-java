# Template API

Implemented: list, retrieve, create, update, archive, clone and authenticated Agent Card retrieval. These seven operations share the same request engine and credential handling in synchronous and asynchronous clients.

## Methods

| Operation | Synchronous | Asynchronous |
| --- | --- | --- |
| List | `client.templates().list(params, options)` | `client.async().templates().list(params, options)` |
| Retrieve | `retrieve(id, options)` | `retrieve(id, options)` |
| Create | `create(params, options)` | `create(params, options)` |
| Update | `update(id, params, options)` | `update(id, params, options)` |
| Archive | `archive(id, options)` | `archive(id, options)` |
| Clone | `clone(id, params, options)` | `clone(id, params, options)` |

Every method has an overload without `RequestOptions`. Async methods return `CompletableFuture<T>`. Use `templates().withResponse()` for status, headers and request ID alongside the typed result. No Template delete operation is exposed.

## Typed configuration

```java
import com.qoder.cloudagents.forward.*;
import java.util.Arrays;
import java.util.Collections;

TemplateCreateParams params = TemplateCreateParams.builder()
    .name("Support assistant")
    .environmentId("env_example")
    .model(ModelConfig.builder()
        .id("ultimate")
        .effort("high")
        .speed("standard")
        .contextWindow(400000L)
        .build())
    .maxToolRounds(12L)
    .tools(Collections.singletonList(Tool.builder()
        .type("agent_toolset_20260401")
        .enabledTools(Arrays.asList("Read", "Bash"))
        .build()))
    .managedToolConfig(ManagedToolConfig.builder()
        .enabledTools(Collections.singletonList("schedule"))
        .schedule(ScheduleToolConfig.builder().accessScope("template").build())
        .build())
    .environmentVariables(EnvironmentVariables.of(
        Collections.singletonMap("MODE", "support")))
    .build();
```

Use values supported by the selected environment and model; the SDK does not infer platform defaults or validate account-specific limits. Use `modelId("auto")` or `model(ModelConfig.of("auto"))` to send a model string. Structured models retain their object form. `EnvironmentVariables.fromText(...)` retains the server-supported string form; `of(Map<String, String>)` sends an object.

| Template field | Java type |
| --- | --- |
| `model` | `ModelConfig`: string or object with id, effort, speed, context window |
| `tools` | `List<Tool>`, with `ToolConfig`, `PermissionPolicy` and JSON Schema |
| `managed_tool_config` | `ManagedToolConfig`, with nested `ScheduleToolConfig` |
| `mcp_servers` | `List<MCPServer>` |
| `skills` | `List<SkillBinding>` |
| `multiagent` | `MultiagentConfig`, `MultiagentEntry` (string reference, Agent, Self or Advisor) |
| `a2a` | `TemplateA2AConfig`, `TemplateA2ASkill` (Agent Card capabilities, not resource Skill bindings) |
| `vaults`, `files` | `Map<String, ResourceBinding>` |
| `github_repositories` | Request: `GitHubRepositoryConfig`; response: `GitHubRepository` |
| `environment_variables` | `EnvironmentVariables`: object or string |
| `metadata`, unknown fields | `JsonValue`, preserving arbitrary JSON and number precision |

GitHub `authorizationToken(...)` is a write-only request field. The typed response does not offer this getter. Object `toString()` omits content, but `rawJson()` and `toJsonValue().toJson()` deliberately expose the complete payload, which may contain secrets. Do not log raw configuration.

List summaries can omit detail fields. Optional typed getters return null for missing or null fields; `field("wire_name").isMissing()` and `isNull()` distinguish them. Unknown values are retained instead of rejected as closed enums.

## Schedule management tool scope

Since 0.5.0, `ManagedToolConfig.schedule(...)` accepts `ScheduleToolConfig.builder().accessScope(...)`. The `schedule` selector enables the six Schedule management capabilities as a bundle; `drive` selects Drive capabilities. Scope does not enable tools by itself: include the intended selectors in `enabledTools(...)`.

- `identity` is the server default: manage Schedules under the same Identity, including those from other Templates.
- `template` restricts Session management tools to Schedules created by the current Template. Other Templates' Schedules are excluded from listings and access by ID returns `not_found`.
- Omit `schedule` or use `.schedule(null)` for the default scope. A supplied Schedule object requires a nonempty `accessScope`. The SDK retains future strings and fields for compatibility; supported values are validated by the service.
- Identity overrides cannot broaden the Template scope. This setting does not change the console Schedule API or scheduled execution.

Read configured scope through `template.managedToolConfig().schedule().accessScope()`, checking nullable parent getters first. Missing/null response fields remain distinguishable with `field(...)`.

Contract sources: [Template creation](https://docs.qoder.com/cloud-agents/api/forward/templates/create#forward-managed-capabilities) and [natural-language Schedule management](https://docs.qoder.com/cloud-agents/natural-language-schedule-management), checked on 2026-12-03. `TemplatesTest` and `TemplateConsumerTest` cover the wire contract and packaged model; these tests do not establish live permission enforcement.

## Updates: omitted, null and empty

```java
TemplateUpdateParams update = TemplateUpdateParams.builder()
    .description("Revised instructions")
    .multiagent(null)
    .maxToolRounds(null)
    .tools(Collections.emptyList())
    .files(Collections.emptyMap())
    .build();
client.templates().update("tmpl_example", update);
```

- Unset fields are absent from JSON, so the server preserves existing values.
- Null setters send JSON null. For example, clearing `multiagent` disables it; clearing `max_tool_rounds` restores the platform default.
- Empty arrays and objects are serialized as empty containers, not omitted or converted to null.
- `omit("wire_name")` removes an earlier builder value.
- Builders snapshot supplied collections. Changing a list, map or builder later cannot mutate an already built request.

The SDK preserves these wire distinctions; each field's clearing/merge semantics remain server-defined. In particular, metadata patch semantics are handled by the service.

`managed_tool_config` is a **whole-object replacement**, not a nested merge patch. When changing scope, resend the complete `enabledTools(...)` set you intend to retain. Omitting the top-level field preserves it; top-level null, an empty object or an empty `enabled_tools` list clears enabled capabilities. Omitting/nulling only `schedule` within a supplied replacement selects the default scope and does not retain the previous scope. See [Template updates](https://docs.qoder.com/cloud-agents/api/forward/templates/update#forward-managed-capabilities).

## Headers and safe retries

```java
import com.qoder.cloudagents.core.RequestOptions;

RequestOptions options = RequestOptions.builder()
    .idempotencyKey(java.util.UUID.randomUUID().toString())
    .build();
Template created = client.templates().create(params, options);
```

Use one idempotency key for attempts of the **same operation and payload**, and a new key for each different operation. Header options are not JSON fields. Browser-capable configurations can explicitly use `header("X-Qoder-Beta", "browser-use-2026-07-14")`; the SDK does not enable Beta capabilities automatically.

Write operations use the shared safety rules: no implicit retry of connection/5xx failures without an idempotency key; 429 follows the configured retry policy; 409 is not retried. Archive sends an empty POST body.

## Pagination

```java
TemplateListResponse page = client.templates().list(
    TemplateListParams.builder().status("active").limit(20).build());

// Iterate current page only, without extra requests:
for (Template template : page.data()) {
    System.out.println(template.id());
}

// Or iterate all pages lazily; keep the owning client open:
for (Template template : page) {
    System.out.println(template.id());
}
```

`page.iterPages()` lazily iterates page objects. Iteration retains server order, filter/query overrides, headers, retry limits and timeouts; authentication is resolved for every request. A per-request total timeout applies separately to each page, not the whole iteration. Stopping iteration does not prefetch more pages.

Manual pagination:

```java
if (page.hasNextPage()) {
    TemplateListResponse next = page.getNextPage();
}
if (page.hasNextPage()) {
    java.util.concurrent.CompletableFuture<TemplateListResponse> pending =
        page.getNextPageAsync();
    // Cancel this returned future when the result is no longer needed:
    // pending.cancel(true);
}
```

Forward pagination uses `last_id` as the next `after_id`; a request using `before_id` continues with `first_id`. These two request cursors are mutually exclusive, including request-option overrides. A false `has_more`, empty data or absent cursor ends iteration. Calling next on an exhausted page raises `PaginationException`, as does a repeated cursor that would cause a loop. Async consumers use explicit page futures; no whole-result buffering or async stream API is provided.

## A2A publication and discovery

```java
TemplateA2AConfig a2a = TemplateA2AConfig.builder().enabled(true)
    .skills(Collections.singletonList(TemplateA2ASkill.builder()
        .id("summary").name("Summarize").description("Summarize supplied text")
        .build())).build();
client.templates().update("tmpl_example", TemplateUpdateParams.builder().a2a(a2a).build());
TemplateAgentCard card = client.templates().retrieveAgentCard("tmpl_example",
    TemplateAgentCardParams.builder().identityId("idn_example").a2aVersion("1.0").build());
```

A2A is separate from multiagent orchestration. Updating A2A patches supplied object fields; omitted fields and `{}` preserve configuration, `skills: []` clears capabilities, and `a2a: null` clears and disables publication. Members do not accept null. These skills describe Card capabilities, not mounted Qoder Skills.

PAT callers select runtime `identityId`; identity-bound SAT callers omit it. Card retrieval uses the same authentication and request options as other APIs and sends `A2A-Version` as a header. Version 0.3 exposes `card.url()`, while 1.0 exposes `card.supportedInterfaces()`. Read the invocation URL from the Card and pass it to a compatible A2A client; this SDK does not follow that URL or replay A2A tasks. See the [official integration guide](https://docs.qoder.com/cloud-agents/a2a-integration.md).

## Contract sources and validation boundary

Routes and baseline fields follow the pinned Go/Python/TypeScript SDK commits in [coverage](forward-api-coverage.md). Template parameters also expose `speed`, `max_tool_rounds` and Advisor configuration. Java exposes these fields without imposing new defaults.

Default verification uses mock HTTP services and an independently installed JAR. See [live testing](live-testing.md) to exercise the resource lifecycle against a selected environment.
