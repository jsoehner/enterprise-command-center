# Changelog

All notable changes to **Enterprise Command Center** are documented in this file.

This project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-05

First stable production release of Enterprise Command Center.

### ✨ New Features
* **Hardened Minimal Container Image**: Shipped a minimal, distroless Java 25 runtime container built with `jlink`, significantly reducing image footprint and runtime attack surface.
* **Automated Multi-Ecosystem Dependency Governance**: Enabled standardized Dependabot coverage across Java (Maven), Docker, and GitHub Actions with supply-chain cooldown windows and semver-gated minor/patch auto-approval.

### 🔧 Improvements
* **Streamlined Build & Release Reliability**: Improved dependency resolution resilience and removed redundant CI workflows for faster, more predictable builds and releases.
* **Updated Operations Documentation**: Refreshed container runbooks and security posture documentation to reflect the hardened 1.0 production runtime.

### 🔒 Security
* **Authenticated Real-Time Messaging**: Migrated WebSocket endpoints to authenticated Spring WebSocket over the primary application port, ensuring all real-time connections enforce application authentication.
* **Defense-in-Depth Application Hardening**: Strengthened authentication, CSRF protection, order input validation, and non-root container file ownership across the stack.
* **Continuous Supply-Chain Assurance**: Kept core framework, messaging, networking, and cryptography dependencies up to date alongside automated SBOM/CBOM auditing.

### ⚠️ Breaking Changes
* **Stable 1.0 Versioning Milestone**: Graduated Enterprise Command Center from `0.x` pre-release versions (`0.9.91-SNAPSHOT` / `v0.109.0`) to stable `1.0.0`.
* **WebSocket Endpoint Consolidation**: Clients connecting to real-time WebSocket streams must now authenticate through the primary application endpoint on port 8080.
