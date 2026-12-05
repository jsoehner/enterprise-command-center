# Architectural Decision Records (ADRs)

This directory maintains the Architectural Decision Records (ADRs) for the **Enterprise Command Center**.

## Index

| ADR | Title | Status | Date |
| :--- | :--- | :--- | :--- |
| [0001](0001-production-security-hardening.md) | Transition to Production-Hardened Infrastructure and Security Configuration | Accepted | 2024-05-22 |
| [0002](0002-post-quantum-crypto-ml-kem-merkle-trees.md) | Roadmap and Strategy for Post-Quantum Cryptography (ML-KEM & Merkle Tree Certificates) | Superseded by ADR-0010 | 2026-08-21 |
| [0003](0003-enterprise-business-command-center-architecture.md) | Enterprise Business Command Center Architecture and Lifecycle Pipeline | Accepted | 2026-08-22 |
| [0004](0004-github-actions-node24-sha-pinning.md) | GitHub Actions Node 24 Migration and Explicit SHA Security Pinning | Accepted | 2026-08-22 |
| [0005](0005-java-25-runtime-and-ci-secrets-modernization.md) | Java 25 Runtime Migration and CI Container Publishing Resilience | Accepted | 2026-08-29 |
| [0006](0006-dependency-security-hardening.md) | Dependency Security Hardening | Proposed |  |
| [0007](0007-docker-deployment-with-env-injection.md) | 0007. Docker Deployment with Environment Variable Injection | Proposed |  |
| [0008](0008-spring-security-h2-init.md) | 0008. Spring Security with BCrypt and In-Memory H2 Initialization | Proposed |  |
| [0009](0009-adr-gatekeeper-and-architecture-governance.md) | ADR Gatekeeper and Architectural Governance Automation | Accepted | 2026-09-02 |
| [0010](0010-post-quantum-cryptography-ml-kem-implementation.md) | Post-Quantum Cryptography Implementation with Bouncy Castle ML-KEM-768 | Accepted | 2026-09-02 |
| [0011](0011-repository-hygiene-and-git-governance.md) | Repository Hygiene, Artifact Sanitization, and Git Governance Standards | Accepted | 2026-09-02 |
| [0012](0012-trivy-action-supply-chain-remediation-and-sha-pinning.md) | Remediation of Trivy Action Dependency and SHA Pinning to Clean Release v0.36.0 | Accepted | 2026-09-07 |
| [0013](0013-auth-entity-instantiation-and-resilience-ui-rebalancing.md) | User Entity Instantiation Hardening and Command Center Telemetry Layout Rebalancing | Accepted | 2026-09-11 |
| [0014](0014-security-scan-vulnerability-remediation-and-sca-suppression-governance.md) | Security Scan Vulnerability Remediation, SCA Suppression Governance, and CI Notification Idempotency | Accepted | 2026-09-15 |
| [0015](0015-automated-sbom-cbom-supply-chain-governance.md) | Automated SBOM and CBOM Supply Chain Governance and Continuous Cryptographic Auditing | Accepted | 2026-10-11 |
| [0016](0016-automated-nightly-dependency-updates-and-unattended-auto-merge.md) | Automated Nightly Dependency Updates and Unattended Auto-Merge Governance | Accepted | 2026-09-27 |
| [0017](0017-dependency-lifecycle-governance-and-spring-boot-4-milestone-evaluation.md) | Dependency Lifecycle Governance, Safe Baseline Hardening, and Spring Boot 4 Milestone Evaluation | Accepted | 2026-10-14 |
| [0018](0018-spring-boot-4-jackson-3-alignment-and-container-vulnerability-remediation.md) | Spring Boot 4 Jackson 3 Alignment and Container Vulnerability Remediation | Accepted | 2026-10-14 |
| [0019](0019-security-defect-remediation-websocket-csrf-and-pipeline-resilience.md) | Security Defect Remediation: WebSocket Isolation, CSRF Mitigation, and Automated Pipeline Resilience | Accepted | 2026-10-15 |
| [0020](0020-jackson-2-bom-alignment-and-spring-data-redis-serialization.md) | Jackson 2 BOM Alignment and Spring Data Redis Serialization Remediation | Accepted | 2026-10-15 |
| [0021](0021-centralized-nvd-cache-distribution-and-offline-sca-verification.md) | Centralized NVD Cache Distribution via jsoehner/nvd-cache and Offline SCA Verification | Accepted | 2026-10-16 |
| [0022](0022-docker-container-hardening-and-minimal-jlink-distroless-base.md) | ADR-0022: Docker Container Hardening and Minimal jlink Distroless Base | Accepted | 2026-11-27 |
| [0023](0023-github-actions-consolidation-maven-429-resilience-and-sca-suppression.md) | ADR-0023: GitHub Actions Consolidation, Maven 429 Resilience, and SCA False-Positive Remediation | Accepted | 2026-11-27 |
| [0024](0024-authenticated-spring-websocket-and-cswsh-remediation.md) | ADR-0024: Authenticated Spring WebSocket Migration and CSWSH Remediation | Accepted | 2026-11-29 |
| [0025](0025-standardized-dependabot-auto-merge-and-v1-release.md) | ADR-0025: Standardized Multi-Ecosystem Dependabot, Semver-Gated Auto-Merge, and v1.0.0 Release | Accepted | 2026-12-05 |
| ADR-0026 | [Adopt jsi-depend-manager GitHub Action](./0026-adopt-jsi-depend-manager-governance.md) | Accepted | 2026-12-05 |
