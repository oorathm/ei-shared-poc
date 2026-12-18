# ei2-shared

Shared **libraries** for multi-repo Gen2. Not a Cloud Run / GKE service.

Modules: `pdx`, `http`, `validation`, `ledger`, `status`, `resilience`, **`flow`**.

`shared-flow` owns the cross-DSP orchestration loop:

- `EntityFlow` / `EntityPort` / `EntityPayload` / `InMemoryEntityStore` — CRUD with optional `beforeMutate` hook
- `PollingFlow` / `PollingPort` / `InMemoryPollingQueue` — former Camunda timer jobs
- `FlowEndpointSupport` — shared HTTP response helpers

DSP platforms depend on these JARs and only supply payload keys, ports/adapters, and overrides.

```bash
mvn -DskipTests install
```

Consumers (ingress + platforms) import this BOM at `0.1.0-SNAPSHOT` (local) or a released version from Artifact Registry.
