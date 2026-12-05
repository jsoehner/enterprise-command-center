# Enterprise Command Center (REST API Aggregator)

[![Security Governance & CI](https://github.com/jsoehner/enterprise-command-center/actions/workflows/security-governance.yml/badge.svg)](https://github.com/jsoehner/enterprise-command-center/actions/workflows/security-governance.yml)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Apache Camel](https://img.shields.io/badge/Apache%20Camel-4.23.0-orange.svg)](https://camel.apache.org/)
[![Java](https://img.shields.io/badge/Java-25%2B-blue.svg)](https://www.oracle.com/java/)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Build Verification](https://img.shields.io/badge/Build%20Verification-2026--11--20%20PASS-brightgreen.svg)](docs/BUILD_VERIFICATION.md)

A high-performance **Enterprise Command Center** and **REST API Aggregator** built with Apache Camel 4.23, Spring Boot 4, Jackson 3, and a defense-in-depth security posture.

This platform unifies downstream microservices, real-time business telemetry, automated billing & settlement, freight logistics fulfillment, and circuit-breaker resilience into an interactive, high-density command interface.

---

## 🚀 Key Features

* **Real-Time Executive Intelligence**: Live tracking of Monthly Recurring Revenue (MRR), Annual Recurring Revenue (ARR), Contract Pipeline Value, and SaaS unit economics (LTV/CAC ratio, Gross Margin %, Payback period).
* **Client Intake & Order Entry (CRM Gateway)**: Instantaneous work order creation and pipeline dispatching via Camel REST DSL.
* **Billing & Accounts Receivable**: Automated invoice generation, real-time settlement authorizations, and dunning state management.
* **Shipping & Logistics Fulfillment**: Freight carrier dispatch triggers, tracking manifest generation, and completion tracking.
* **Microservice Resilience & Telemetry**: Resilience4j circuit breakers, timeout isolation, and live service health monitoring.
* **Comprehensive Design System**: WCAG 2.1 Level AA compliant atomic component architecture with slate tokens, glassmorphic cards, and light/dark theme switching.
* **Post-Quantum Security Roadmap**: Architectural strategy for hybrid ML-KEM-768 key encapsulation and Merkle Tree Certificates (MTCs).

---

## 🛠 Tech Stack

| Domain | Technology |
| :--- | :--- |
| **Framework** | Spring Boot 4.2.0 |
| **Integration Engine** | Apache Camel 4.23.0 (REST DSL & EIP Aggregator with Jackson 3) |
| **Database** | PostgreSQL (Prod) & In-Memory H2 (Dev / Test) |
| **Caching & Rate Limiting** | Bucket4j 8.10.1, Caffeine Cache & Redis |
| **Event Streaming** | Apache Kafka 4.4.0 |
| **Resilience & SLA** | Resilience4j Circuit Breakers & Micrometer Actuator |
| **Security & Auth** | Spring Security 7.2.0-M2, HTTP Basic Auth, CSP & HSTS |
| **Frontend Architecture** | Vanilla HTML5, CSS Design Tokens, WebSockets, Vanilla JS |
| **CI/CD & Security** | GitHub Actions (Node 24, Commit SHA Pinning), Gitleaks, Trivy Config & Image Scans, OWASP 13.0.0 |
| **Containerization** | 3-stage digest-pinned Dockerfile (Temurin JDK 25 + custom `jlink` JRE + Chainguard `glibc-dynamic` distroless non-root) |

---

## 📋 Interactive Views & Dashboards

The web interface is modular and accessible at the following endpoints:

| View | Path | Description |
| :--- | :--- | :--- |
| **Executive Command Grid** | `/` (`index.html`) | 5-pane high-density multi-view dashboard optimized for 80% screen zoom. |
| **Executive Dashboard** | `/dashboard-view.html` | Real-time MRR/ARR metrics, aggregated customer stream, and Kafka activity log. |
| **Order Intake & CRM** | `/entry.html` | Client organization intake and enterprise work order dispatching. |
| **Billing & Accounts Receivable** | `/billing.html` | Interactive invoice settlement and payment processing board. |
| **Shipping & Logistics** | `/shipping.html` | Freight carrier dispatch and fulfillment manifest management. |
| **Queue & Telemetry** | `/queue.html` | 3-stage visual order counters and financial velocity tracking. |
| **Resilience Status** | `/status.html` | Microservice health checks and circuit breaker SLA telemetry. |
| **Design System Showcase** | `/design-system.html` | Interactive design token swatches, component sandboxes, and theme switcher. |

---

## 🚀 Quick Start

### 1. Run with Docker (Recommended)
```bash
# Clone the repository
git clone https://github.com/jsoehner/enterprise-command-center.git
cd enterprise-command-center

# Start the hardened container (ADMIN_PASSWORD is required; admin123 is rejected)
ADMIN_PASSWORD='change-me-strong-password' ./docker-run.sh
```
`docker-run.sh` binds port `8080` to `127.0.0.1` (`BIND_HOST`) and enforces `--read-only`, `--tmpfs /tmp:rw,noexec,nosuid,size=64m`, `--cap-drop=ALL`, `no-new-privileges`, non-root UID `65532`, and memory/CPU/PID limits. The image runs a stripped Java 25 LTS `jlink` JRE (`68.1 MB`) on Chainguard `glibc-dynamic` (`16.25 MB`) for a `388 MB` total disk footprint (`172 MB` compressed), with zero shell binaries and a built-in Java `HEALTHCHECK`.

Open your browser at **`http://127.0.0.1:8080`** and sign in with `ADMIN_USERNAME` (default `admin`) and your `ADMIN_PASSWORD`.

### 2. Local Maven Development
```bash
# Run unit & integration tests
mvn test

# Start the Spring Boot application
mvn spring-boot:run
```

---

## 🛡 Security & Architecture

### Architectural Decision Records (ADRs)
All architectural decisions are documented under [`docs/adr/`](docs/adr/):
* **[ADR 0001: Production Security Hardening](docs/adr/0001-production-security-hardening.md)** — Environment variable secrets, PostgreSQL profile, and browser security headers.
* **[ADR 0002: Post-Quantum Cryptography Roadmap](docs/adr/0002-post-quantum-crypto-ml-kem-merkle-trees.md)** — *(Superseded by ADR 0010)* Strategic roadmap for ML-KEM-768 and Merkle Tree Certificates.
* **[ADR 0003: Enterprise Command Center Architecture](docs/adr/0003-enterprise-business-command-center-architecture.md)** — Unified multi-department business lifecycle pipeline and financial intelligence.
* **[ADR 0004: GitHub Actions Node 24 & SHA Pinning](docs/adr/0004-github-actions-node24-sha-pinning.md)** — CI/CD automation strategy with Node 24 runtime support and immutable 40-character SHA security pinning.
* **[ADR 0005: Java 25 Runtime & CI Secrets Modernization](docs/adr/0005-java-25-runtime-and-ci-secrets-modernization.md)** — Java 25 runtime baseline, SpotBugs SAST, and resilient GitHub Actions container publishing.
* **[ADR 0006: Dependency Security Hardening](docs/adr/0006-dependency-security-hardening.md)** — Identification and mitigation of known vulnerabilities in the dependency tree.
* **[ADR 0007: Docker Deployment with Env Injection](docs/adr/0007-docker-deployment-with-env-injection.md)** — Container lifecycle management and secure environment variable injection.
* **[ADR 0008: Spring Security with BCrypt & H2 Init](docs/adr/0008-spring-security-h2-init.md)** — BCrypt password hashing and zero-config in-memory database seeding.
* **[ADR 0009: ADR Gatekeeper & Architecture Governance](docs/adr/0009-adr-gatekeeper-and-architecture-governance.md)** — Automated ASR significance analysis, CI/CD PR gatekeeping, pre-commit hook, and JSON decision registry.
* **[ADR 0010: Post-Quantum Cryptography Implementation](docs/adr/0010-post-quantum-cryptography-ml-kem-implementation.md)** — NIST FIPS 203 ML-KEM-768 key encapsulation with Bouncy Castle 1.85 and Camel REST telemetry.
* **[ADR 0011: Repository Hygiene & Git Governance](docs/adr/0011-repository-hygiene-and-git-governance.md)** — Multi-ecosystem .gitignore architecture, artifact sanitization, and knowledge archiving.
* **[ADR 0012: Trivy Action Supply Chain Remediation](docs/adr/0012-trivy-action-supply-chain-remediation-and-sha-pinning.md)** — Remediation of Trivy Action dependency and SHA pinning to clean release v0.36.0.
* **[ADR 0013: User Entity Instantiation Hardening](docs/adr/0013-auth-entity-instantiation-and-resilience-ui-rebalancing.md)** — User entity instantiation hardening under Java 25 and telemetry layout rebalancing.
* **[ADR 0014: Security Scan Vulnerability Remediation & SCA Suppression Governance](docs/adr/0014-security-scan-vulnerability-remediation-and-sca-suppression-governance.md)** — OWASP Dependency-Check suppression governance, non-exploitable CVE auditing, and CI notification idempotency.
* **[ADR 0015: Automated SBOM & CBOM Supply Chain Governance](docs/adr/0015-automated-sbom-cbom-supply-chain-governance.md)** — Dual-engine Software & Cryptographic Bill of Materials generation, AST code analysis, and continuous cryptographic compliance.
* **[ADR 0016: Automated Nightly Dependency Updates & Unattended Auto-Merge](docs/adr/0016-automated-nightly-dependency-updates-and-unattended-auto-merge.md)** — PAT-authenticated pull request creation, reviewer decoupling, and unattended auto-merging for scheduled dependency updates.
* **[ADR 0017: Dependency Lifecycle Governance & Spring Boot 4 Milestone Evaluation](docs/adr/0017-dependency-lifecycle-governance-and-spring-boot-4-milestone-evaluation.md)** — Dependency lifecycle orchestration, safe baseline hardening, and isolated Spring Boot 4 / Spring Security 7 milestone migration testing.
* **[ADR 0018: Spring Boot 4 Jackson 3 Alignment & Container Vulnerability Remediation](docs/adr/0018-spring-boot-4-jackson-3-alignment-and-container-vulnerability-remediation.md)** — Alignment with Spring Boot 4's Jackson 3 architecture, Camel Jackson 3 starter migration, and container vulnerability remediation.
* **[ADR 0019: Security Defect Remediation: WebSocket Isolation, CSRF Mitigation & Pipeline Resilience](docs/adr/0019-security-defect-remediation-websocket-csrf-and-pipeline-resilience.md)** — Loopback WebSocket binding, stateless API sessions, Order ID regex alignment, and SCA-gated CI merges.
* **[ADR 0020: Jackson 2 BOM Alignment & Spring Data Redis Serialization](docs/adr/0020-jackson-2-bom-alignment-and-spring-data-redis-serialization.md)** — Transitive Jackson 2 alignment for OpenAPI and Spring Data Redis serialization.
* **[ADR 0021: Centralized NVD Cache Distribution & Offline SCA Verification](docs/adr/0021-centralized-nvd-cache-distribution-and-offline-sca-verification.md)** — Centralized NVD H2 cache restoration via `jsoehner/nvd-cache` and offline OWASP Dependency-Check execution.
* **[ADR 0022: Docker Container Hardening & Minimal jlink Distroless Base](docs/adr/0022-docker-container-hardening-and-minimal-jlink-distroless-base.md)** — Digest-pinned Chainguard `glibc-dynamic` base, custom Java 25 `jlink` JRE, layered Spring Boot packaging, distroless `ContainerHealthCheck`, and hardened runtime flags.
* **[ADR 0023: GitHub Actions Consolidation, Maven 429 Resilience & SCA Remediation](docs/adr/0023-github-actions-consolidation-maven-429-resilience-and-sca-suppression.md)** — Workflow pruning (11 to 8) via `security-governance.yml`, GCS Maven Central mirror with HTTP 429 retries, and `httpcore5:5.5` false-positive suppression.
* **[ADR 0024: Authenticated Spring WebSocket Migration & CSWSH Remediation](docs/adr/0024-authenticated-spring-websocket-and-cswsh-remediation.md)** — Migrated live telemetry from unauthenticated Vert.x port `8081` to authenticated, same-origin-validated Spring WebSocket (`/ws/aggregated-updates`) on port `8080` with `connect-src 'self'` CSP.

See the complete index in [docs/adr/README.md](docs/adr/README.md).

---

## 🔐 SBOM, CBOM & PQC Governance

This repository integrates the [`jsoehner/jsi-bom-actions`](https://github.com/jsoehner/jsi-bom-actions) GitHub Action ([`.github/workflows/sbom-cbom.yml`](.github/workflows/sbom-cbom.yml)) for automated Software Bill of Materials (SBOM), Cryptographic Bill of Materials (CBOM), and Post-Quantum Cryptography (PQC) readiness auditing.

- **Latest Audit Report:** [`docs/security/CRYPTOGRAPHIC_AUDIT.md`](docs/security/CRYPTOGRAPHIC_AUDIT.md)
- **Learn More:** [jsoehner/jsi-bom-actions](https://github.com/jsoehner/jsi-bom-actions)

---

## 📖 Developer Documentation & Knowledge Base

- **[Developer Guide](docs/DEVELOPER_GUIDE.md)** — Local setup, Docker workflow, testing, and ADR governance commands.
- **[Frequently Asked Questions (FAQ)](docs/FAQ.md)** — Common questions regarding authentication, rate limiting, and design customization.
- **[Lessons Learned](docs/lessons-learned/)** — Architectural and operational insights on dependency automation and code cleanup.

---

## 🤝 Contributing

1. Fork the repository.
2. Create your feature branch (`git checkout -b feat/your-feature-name`).
3. Verify test suite and ADR gatekeeper (`mvn clean test && python3 scripts/adr_gatekeeper.py --verify`).
4. Commit your changes following conventional commits (`git commit -m 'feat: Add your feature'`).
5. Push to the branch (`git push origin feat/your-feature-name`).
6. Open a Pull Request.

---
*Built with ❤️, Apache Camel, and Spring Boot.*

---

## 🛡️ Security & Cryptographic Posture
This project tracks Software & Cryptographic Bill of Materials (SBOM & CBOM), full-stack security assessments, and Post-Quantum Cryptography (PQC) readiness. See the latest [Security Assessment & Remediation Report](docs/security/SECURITY_AUDIT_2026-11-29.md) and [Cryptographic Audit & PQC Migration Report](docs/security/CRYPTOGRAPHIC_AUDIT.md).
