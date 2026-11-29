# Frequently Asked Questions (FAQ)

## General & Architecture

### 1. What is the Enterprise Command Center?
The Enterprise Command Center is a high-performance Backend-for-Frontend (BFF) and API Aggregator built with Apache Camel 4.23 and Spring Boot 4. It integrates disparate enterprise microservices into a unified pipeline spanning client order intake, automated billing & settlement, freight shipping, and real-time financial telemetry.

### 2. How do the 5 dashboard panes communicate?
The main command grid (`/` or `index.html`) embeds modular views via iframes. Each departmental view interacts with Apache Camel REST endpoints (`/camel/orders/*`, `/camel/api/*`, `/camel/health/*`) using asynchronous JSON fetch requests and WebSocket event listeners.

---

## Authentication & Security

### 3. What are the default administrator credentials?
There is no static default password. When booting in standalone/local mode without `ADMIN_PASSWORD` (or with the legacy value `admin123`), the application generates a strong random password on every start-up and prints it once in the log:
* **Username**: `admin` (or `ADMIN_USERNAME`)
* **Password**: see the `Using generated admin password for user 'admin': ...` WARN log line

The `prod` profile refuses to start without an explicit, non-default `ADMIN_USERNAME` and `ADMIN_PASSWORD`:
```bash
export ADMIN_USERNAME="your-custom-admin"
export ADMIN_PASSWORD="your-secure-password"
```

### 4. What browser security headers are enforced?
All responses include:
* `Content-Security-Policy`: Restricts scripts, fonts, and connections (`connect-src 'self'`) to trusted origins.
* `X-Frame-Options: SAMEORIGIN`: Allows legitimate same-origin iframe embedding in `index.html` while preventing clickjacking.
* `X-Content-Type-Options: nosniff`: Prevents MIME-sniffing attacks.
* `Strict-Transport-Security (HSTS)`: Enforces HTTPS in production deployments.

State-changing API calls (`POST`/`PUT`/`PATCH`/`DELETE` under `/camel/`) must also send `X-Requested-With: XMLHttpRequest`. This blocks cross-site request forgery that would otherwise ride on browser-cached HTTP Basic credentials; requests without it receive `403`. Live WebSocket telemetry is served on the same port (`8080`) at `/ws/aggregated-updates` behind Spring Security HTTP Basic authentication and same-origin `Origin` header validation (blocking Cross-Site WebSocket Hijacking).

---

## Operations & Data Lifecycle

### 5. How does the order lifecycle work?
Orders progress through three distinct transactional states:
1. **`PENDING`**: Created via the CRM gateway (`/entry.html`) or seeded on startup. Awaits invoice settlement.
2. **`BILLED`**: Authorized and settled in the Billing department (`/billing.html`). Awaits warehouse dispatch.
3. **`SHIPPED`**: Handed off to freight carriers in Shipping (`/shipping.html`). Increments completed counters and finalized SLA metrics.

### 6. How are financial metrics (MRR, ARR, LTV/CAC) calculated?
`WorkOrderService` computes metrics live on every state change:
* **Total Pipeline Revenue**: Sum of all active contract values.
* **MRR (Monthly Recurring Revenue)**: Calculated based on recurring contract baseline.
* **ARR (Annual Recurring Revenue)**: `MRR * 12`.
* **Unit Economics**: `LTV / CAC` ratio tracking customer acquisition payback efficiency.

---

## Troubleshooting & Diagnostics

### 7. Why do I see a 401 Unauthorized error?
Ensure your request includes HTTP Basic Authentication headers or that your browser session is authenticated. Use your `ADMIN_USERNAME` / `ADMIN_PASSWORD`, or the generated password printed in the start-up log when `ADMIN_PASSWORD` is unset.

### 8. Can I run the application without external Redis or Kafka?
Yes. The application defaults to resilient local fallbacks (`Caffeine` cache and in-memory test drivers) when `REDIS_HEALTH_ENABLED=false` and `BUCKET4J_ENABLED=false`.

### 9. How do I inspect the Design System tokens and components?
Visit **`/design-system.html`** in your browser. It includes interactive color palette swatches, typography scales, atomic button states, status badges, and a live dark/light mode toggle.

### 10. How are architectural changes governed and verified?
The project uses the **ADR Gatekeeper** system (`scripts/adr_gatekeeper.py`) to automatically evaluate changes against Architectural Significance Requirements (ASRs). Pull requests touching critical configurations, framework baselines, or security components trigger CI gate checks ensuring an accompanying ADR is provided in `docs/adr/`. Developers can run `python3 scripts/adr_gatekeeper.py --scan-staged` locally or use the pre-commit hook.
