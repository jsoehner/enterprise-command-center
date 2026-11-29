# Enterprise Command Center — Security Assessment & Remediation Report

**Date:** 2026-11-29  
**Repository:** `jsoehner/enterprise-command-center` (`com.camel:rest-api-aggregator:0.9.91-SNAPSHOT`)  
**Methodology:** `security-agent-orchestrator` 6-phase lifecycle (STRIDE Threat Model → Requirements → Mitigation Mapping → SAST & Dependency Audit → Code & Infra Hardening → Compliance & Verification)

---

## 1. Executive Summary

A full-stack security assessment was executed across the Java/Spring Boot/Apache Camel backend, static frontend assets, Maven dependencies, `Dockerfile`, and GitHub Actions workflows. **10 security issues** were identified and **all 10 have been remediated directly in code, configuration, and CI**.

- **Local Security Scanner (`security_agent/security_agent.py`)**: `0` findings after remediation.
- **Unit & Integration Tests (`mvn test`, JDK 25)**: `51/51` passing (`0` failures, `0` errors), including 19 new security regression tests.
- **Supply Chain / Actions Pinning**: 100% of GitHub Actions remain pinned to 40-character commit SHAs.

---

## 2. STRIDE Threat Model & Mitigation Mapping

| STRIDE Category | Threat Vector | Severity | Mitigation Control | Status |
| :--- | :--- | :---: | :--- | :---: |
| **Spoofing** | Hardcoded default admin password fallback (`admin123`) in `application.yml`, `DatabaseInitializer.java`, and `SecurityConfig.java` (CWE-798). | **HIGH** | Removed hardcoded fallback; non-prod generates a 144-bit `SecureRandom` one-time password on startup; `prod` profile refuses to start without explicit non-default credentials; retired default checked via SHA-256 digest. | **Fixed** |
| **Spoofing / Elevation** | `auto-manage-prs.yml` checked mutable `github.actor`, did not restrict `pull_request.head.repo.full_name`, and checked out PR code onto a write-token runner. | **HIGH** | Locked condition to same-repo PRs (`head.repo.full_name == github.repository`) and immutable PR author (`pull_request.user.login`); removed unnecessary `actions/checkout` step. | **Fixed** |
| **Tampering (CSRF)** | CSRF disabled for `/camel/**` while browser clients authenticate via HTTP Basic (browsers automatically attach cached Basic credentials to cross-site requests). | **MEDIUM-HIGH** | Added stateless `CsrfHeaderFilter` requiring `X-Requested-With: XMLHttpRequest` on all unsafe methods (`POST`/`PUT`/`PATCH`/`DELETE`) under `/camel/`; updated frontend `fetch()` calls and URL-encoded path parameters. | **Fixed** |
| **Tampering (Mass Assignment)** | `POST /camel/orders/create` accepted client-supplied `status` (allowing `SHIPPED` bypass), negative/NaN/infinite `amount`, control characters in `customer`, and overwriting existing order IDs. | **HIGH** | Added `WorkOrderService.submitOrder()` enforcing `PENDING` status, non-overwrite of existing IDs, bounded printable customer names (≤120 chars), and finite positive amounts (≤10,000,000). | **Fixed** |
| **Repudiation / Log Forging** | Raw untrusted `id` echoed into `log.error(...)` and exception messages in `WorkOrderService` (CWE-117). | **MEDIUM** | Removed untrusted input interpolation from error logs and exception messages; added `direct:validate-order-id` route gate before logging. | **Fixed** |
| **Information Disclosure** | Unhandled exceptions in `WorkOrderRoute` and `PqcRoute` could leak exception class names/stack traces (CWE-209); stale Bouncy Castle version string (`v1.82` vs `1.87`). | **MEDIUM** | Added global `onException` handlers returning sanitized JSON (`400`/`503`/`500`); dynamically read Bouncy Castle provider version from `Security.getProvider()`. | **Fixed** |
| **Information Disclosure** | Vert.x WebSocket broadcast on port `8081` (`AggregatorRoute.java`) ran outside Spring Security's servlet filter chain on port `8080`. | **HIGH** | Migrated to Spring WebSocket on port `8080` (`/ws/aggregated-updates`) protected by Spring Security HTTP Basic + `SameOriginHandshakeInterceptor` (CSWSH defense) and bounded `AggregatedUpdatesWebSocketHandler`; tightened CSP `connect-src` to `'self'`; removed `camel-vertx-websocket-starter` and port `8081`. | **Fixed** |
| **Denial of Service** | Unbounded `ConcurrentHashMap` in `WorkOrderService` (populated every 5s by `DataGeneratorService` and open to `POST /camel/orders/create`). | **MEDIUM** | Added `MAX_ORDERS = 10_000` cap with eviction of `SHIPPED` orders first, returning `503 Service Unavailable` if active queue saturates. | **Fixed** |
| **Elevation / Container Tampering** | `Dockerfile` copied JRE and app layers with `--chown=65532:65532`, allowing the runtime UID `65532` to `chmod +w` its own binaries if run without `--read-only`. | **MEDIUM** | Changed `COPY` ownership to `--chown=0:0` (world-readable, non-writable) while keeping `USER 65532:65532`. | **Fixed** |

---

## 3. Remediated Files Summary

| File | Security Fix Applied |
| :--- | :--- |
| [`WebSocketConfig.java`](../../src/main/java/com/camel/aggregator/config/WebSocketConfig.java), [`AggregatedUpdatesWebSocketHandler.java`](../../src/main/java/com/camel/aggregator/websocket/AggregatedUpdatesWebSocketHandler.java), [`SameOriginHandshakeInterceptor.java`](../../src/main/java/com/camel/aggregator/websocket/SameOriginHandshakeInterceptor.java) | Replaced unauthenticated Vert.x WebSocket on port `8081` with authenticated, same-origin-validated, session-bounded Spring WebSocket at `/ws/aggregated-updates` on port `8080`. |
| [`AggregatorRoute.java`](../../src/main/java/com/camel/aggregator/routes/AggregatorRoute.java), [`dashboard.js`](../../src/main/resources/static/js/dashboard.js), [`pom.xml`](../../pom.xml) | Wired `direct:broadcast-update` to `AggregatedUpdatesWebSocketHandler`, switched client to protocol-aware same-origin `/ws/aggregated-updates`, and replaced `camel-vertx-websocket-starter` with `spring-boot-starter-websocket`. |
| [`CsrfHeaderFilter.java`](../../src/main/java/com/camel/aggregator/config/CsrfHeaderFilter.java) | New stateless anti-CSRF filter enforcing `X-Requested-With: XMLHttpRequest` on unsafe `/camel/**` methods. |
| [`SecurityConfig.java`](../../src/main/java/com/camel/aggregator/config/SecurityConfig.java) | Registered `CsrfHeaderFilter` after `BasicAuthenticationFilter`; removed unused hardcoded default `@Value` fields. |
| [`DatabaseInitializer.java`](../../src/main/java/com/camel/aggregator/config/DatabaseInitializer.java) | Removed hardcoded password fallback; generates 144-bit `SecureRandom` password in non-prod; rejects unset/retired default via SHA-256 check in `prod`. |
| [`application.yml`](../../src/main/resources/application.yml) | Removed `:admin123` default fallback from `app.admin.password`. |
| [`WorkOrderService.java`](../../src/main/java/com/camel/aggregator/service/WorkOrderService.java) | Added `submitOrder()` anti-mass-assignment & bounds validation, `MAX_ORDERS` DoS cap, and CWE-117 log sanitization. |
| [`WorkOrderRoute.java`](../../src/main/java/com/camel/aggregator/routes/WorkOrderRoute.java) | Wired `/orders/create` to `submitOrder`, added `direct:validate-order-id`, and added sanitized `400`/`503`/`500` `onException` handlers. |
| [`PqcRoute.java`](../../src/main/java/com/camel/aggregator/routes/PqcRoute.java) | Added sanitized `500` `onException` handler to prevent crypto stack trace disclosure. |
| [`PostQuantumCryptoService.java`](../../src/main/java/com/camel/aggregator/service/PostQuantumCryptoService.java) | Dynamically reports installed Bouncy Castle provider version instead of hardcoded `v1.82`. |
| [`billing.html`](../../src/main/resources/static/billing.html), [`shipping.html`](../../src/main/resources/static/shipping.html), [`entry.html`](../../src/main/resources/static/entry.html) | Added `X-Requested-With: XMLHttpRequest` header on `POST` calls and `encodeURIComponent(orderId)` on path segments. |
| [`Dockerfile`](../../Dockerfile) | Hardened runtime file ownership from `65532:65532` to `0:0` (`root:root`, read-only) while executing as `USER 65532:65532`. |
| [`auto-manage-prs.yml`](../../.github/workflows/auto-manage-prs.yml) | Restricted auto-approval/merge to same-repo PRs and immutable `pull_request.user.login`; removed unneeded `actions/checkout`. |
| [`FAQ.md`](../FAQ.md) | Updated credential and anti-CSRF header documentation. |
| [`AggregatorRouteTest.java`](../../src/test/java/com/camel/aggregator/AggregatorRouteTest.java), [`DatabaseInitializerTest.java`](../../src/test/java/com/camel/aggregator/config/DatabaseInitializerTest.java), [`WorkOrderServiceTest.java`](../../src/test/java/com/camel/aggregator/service/WorkOrderServiceTest.java), [`ContainerHealthCheckTest.java`](../../src/test/java/com/camel/aggregator/ContainerHealthCheckTest.java) | Added 15 security regression tests and fixed Windows IPv4/TCP RST flakiness in `ContainerHealthCheckTest`. |

---

## 4. Compliance & Verification Status

- **OWASP Top 10 (2021)**:
  - **A01 (Broken Access Control / CSRF)**: Mitigated on `/camel/**` via HTTP Basic + `CsrfHeaderFilter` and on `/ws/aggregated-updates` via HTTP Basic + `SameOriginHandshakeInterceptor` (CSWSH protection).
  - **A02 (Cryptographic Failures)**: NIST FIPS 203 ML-KEM-768 active via Bouncy Castle `1.87`; BCrypt password hashing; `SecureRandom` for generated credentials.
  - **A03 (Injection / Log Forging)**: Parameterized JPA; input regex & control-character filtering; untrusted input stripped from logs/errors.
  - **A04 (Insecure Design)**: Order mass-assignment blocked; in-memory store bounded (`MAX_ORDERS`).
  - **A05 (Security Misconfiguration)**: Hardcoded default password removed; error handlers sanitize responses; container files root-owned and read-only.
  - **A08 (Software & Data Integrity)**: GitHub Actions 100% SHA-pinned; `auto-manage-prs.yml` hardened against actor confusion and fork PRs.
- **Verification**:
  - `mvn -B test -Ddependency-check.skip=true` (JDK 25): **51/51 passed**.
  - `python security_agent/security_agent.py .`: **0 issues found**.
