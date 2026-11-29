# ADR-0024: Authenticated Spring WebSocket Migration and CSWSH Remediation

* **Status:** Accepted
* **Deciders:** Enterprise Command Center Architecture & Security Governance Team
* **Date:** 2026-11-29

---

## 1. Context and Problem Statement
The 2026-11-29 security assessment (`docs/security/SECURITY_AUDIT_2026-11-29.md`) identified 10 security defects, of which 9 were remediated in commit `4bae6fe`. One **HIGH**-severity architectural finding (`SEC-01`) remained open:

- **Unauthenticated Vert.x WebSocket Broadcast on Port `8081`**: `AggregatorRoute.java` instantiated a `camel-vertx-websocket` server on port `8081` (`0.0.0.0:8081` in `application-prod.yml`), completely outside Spring Security's servlet filter chain on port `8080`.
- Although [ADR-0019](0019-security-defect-remediation-websocket-csrf-and-pipeline-resilience.md) added loopback-default host binding in local development, production deployments still exposed live aggregated business telemetry to unauthenticated network clients and Cross-Site WebSocket Hijacking (CSWSH).
- Running a separate WebSocket port also forced a permissive CSP (`connect-src 'self' ws: wss:`), hardcoded `ws://` (breaking TLS `wss://`) in `dashboard.js`, and required exposing port `8081` and `-Dvertx.cacheDirBase` in `Dockerfile` and run scripts.

## 2. Decision Drivers & Quality Attributes
* **Security (Access Control & CSWSH Defense)**: Every WebSocket upgrade handshake must require Spring Security authentication and validate the HTTP `Origin` header to block browser-based CSWSH riding on cached HTTP Basic credentials.
* **Defense in Depth & DoS Resilience**: Active WebSocket sessions must be bounded (`app.websocket.max-sessions`) and send operations isolated from Camel broadcast threads (`ConcurrentWebSocketSessionDecorator`).
* **Attack Surface Reduction**: Consolidate HTTP and WebSocket traffic onto port `8080`, eliminate `camel-vertx-websocket-starter` and port `8081`, and tighten CSP `connect-src` to `'self'`.

## 3. Considered Options
| Option | Summary | Pros | Cons / Trade-offs |
| :--- | :--- | :--- | :--- |
| **Option 1** (Selected) | Migrate to Spring WebSocket (`spring-boot-starter-websocket`) at `/ws/aggregated-updates` on port `8080` with `SameOriginHandshakeInterceptor` and session-bounded `AggregatedUpdatesWebSocketHandler` | Reuses Spring Security filter chain natively, blocks CSWSH via `Origin` checks, removes Vert.x dependency & port `8081`, tightens CSP to `connect-src 'self'`, supports `wss://` automatically | Requires replacing `camel-vertx-websocket` route endpoints with a Spring bean broadcast call; single-instance in-memory session registry |
| **Option 2** | Keep Vert.x WebSocket on port `8081` and add signed short-lived tokens + custom `Origin` filter | Preserves existing Camel Vert.x endpoint URI | Maintains two HTTP servers/ports, keeps Vert.x dependency surface, duplicates auth/token lifecycle logic, and keeps wildcard `ws: wss:` in CSP |

## 4. Decision Outcome
Chosen option: **Option 1**, superseding the temporary loopback-isolation mitigation in [ADR-0019](0019-security-defect-remediation-websocket-csrf-and-pipeline-resilience.md) and closing `SEC-01` permanently.

### Implemented Changes
1. **Dependencies (`pom.xml`)**: Replaced `camel-vertx-websocket-starter` with `spring-boot-starter-websocket`.
2. **Authenticated & Origin-Validated WebSocket Server**:
   - Added `WebSocketConfig` registering `/ws/aggregated-updates` on port `8080`.
   - Added `SameOriginHandshakeInterceptor` rejecting cross-origin and `Origin: null` handshakes with `403 Forbidden` (configurable via `app.websocket.allowed-origins`).
   - Added `AggregatedUpdatesWebSocketHandler` with `ConcurrentWebSocketSessionDecorator` (5s send limit / 64 KB buffer) and `app.websocket.max-sessions` cap (default `100`).
3. **Security, Routing & Client**:
   - Explicitly required authentication on `/ws/**` and tightened CSP `connect-src` to `'self'` in `SecurityConfig.java`.
   - Routed `direct:broadcast-update` in `AggregatorRoute.java` to `AggregatedUpdatesWebSocketHandler.broadcast`.
   - Updated `dashboard.js` to connect via protocol-aware same-origin `${wsProtocol}//${window.location.host}/ws/aggregated-updates` after initial authentication with capped reconnect backoff.
4. **Container & Runtime Cleanup**: Removed port `8081` and `-Dvertx.cacheDirBase` from `Dockerfile`, `docker-run.sh`, `docker-run.ps1`, `application.yml`, and `application-prod.yml`.

## 5. Consequences & Trade-offs
### Positive Consequences
* **Full Authentication & CSWSH Protection**: Unauthenticated upgrades receive `401 Unauthorized`; cross-origin and `null`-origin upgrades receive `403 Forbidden`.
* **Smaller Runtime Footprint**: Drops Vert.x from the runtime classpath and removes the second exposed container port (`8081`).
* **TLS Compatibility**: Frontend automatically uses `wss://` behind HTTPS reverse proxies without port or protocol overrides.

### Negative Consequences & Operational Costs
* **Horizontal Scaling**: `AggregatedUpdatesWebSocketHandler` holds sessions in JVM memory; multi-replica deployments will need a shared pub/sub broker (e.g., Redis Pub/Sub or STOMP relay) to fan out broadcasts across instances.
* **Client Breaking Change**: Any external client previously connecting to `:8081/aggregated-updates` must migrate to `:8080/ws/aggregated-updates` with HTTP Basic credentials and a valid same-origin `Origin` header.

### Follow-on Actions & Verification
- [x] Migrate `pom.xml`, `AggregatorRoute.java`, `SecurityConfig.java`, and `dashboard.js` to Spring WebSocket on port `8080`.
- [x] Add 4 WebSocket security regression tests in `AggregatorRouteTest.java` (`401` unauthenticated, `403` cross-origin, `403` `Origin: null`, `101` + live JSON broadcast).
- [x] Verify `mvn -B test` (`51/51` passing), `security_agent.py` (`0` findings), and live packaged JAR smoke tests.
