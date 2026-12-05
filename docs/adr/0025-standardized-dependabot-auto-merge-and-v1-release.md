# ADR-0025: Standardized Multi-Ecosystem Dependabot, Semver-Gated Auto-Merge, and v1.0.0 Release

* **Status:** Accepted
* **Deciders:** Enterprise Command Center Architecture & Security Governance Team
* **Date:** 2026-12-05

---

## 1. Context and Problem Statement
Prior to promoting Enterprise Command Center to its first stable `1.0.0` release, a governance audit of dependency management and CI automation surfaced three gaps:

1. **Dependabot Configuration Drift & Syntax Error**: `.github/dependabot.yml` contained a YAML indentation bug (a duplicate `github-actions` block nested under `assignees`), omitted the `docker` ecosystem, lacked `minor`/`patch` update grouping, and did not configure Conventional Commit prefixes required by `commit-lint.yml`.
2. **Ungated Auto-Merge of Major Dependabot Bumps**: `.github/workflows/auto-manage-prs.yml` matched all PRs authored by `dependabot[bot]` and automatically approved and queued them for merge regardless of semantic version bump type, allowing potentially breaking `major` dependency upgrades to bypass human review.
3. **Pre-Release Versioning & Stale Documentation**: The Maven artifact version (`0.9.91-SNAPSHOT`) and GitHub Release tag (`v0.109.0`) remained on `0.x` pre-release numbering despite completing production hardening (ADR-0022, ADR-0023, ADR-0024), and `README.md` still linked to the pruned `ci.yml` workflow badge (HTTP 404).

## 2. Decision Drivers & Quality Attributes
* **Supply-Chain Security**: Enforce a 4-day supply-chain cooldown on public package registries (`maven`), pin all GitHub Actions to full 40-character commit SHAs (ADR-0004), and never auto-merge `major` dependency upgrades.
* **Operational Velocity**: Automatically approve and squash-merge passing `minor` and `patch` Dependabot updates once all required CI checks succeed, minimizing dependency drift and PR fatigue.
* **Release Maturity**: Establish stable `1.0.0` SemVer versioning with a customer-facing `CHANGELOG.md` and accurate status badges.

## 3. Considered Options
| Option | Summary | Pros | Cons / Trade-offs |
| :--- | :--- | :--- | :--- |
| **Option 1** (Selected) | Standardize `.github/dependabot.yml` across `github-actions`, `maven`, and `docker`; introduce SHA-pinned `.github/workflows/dependabot-auto-merge.yml` with semver gating; scope `auto-manage-prs.yml` to exclude Dependabot; promote to `1.0.0` | Blocks unattended major bumps, prevents PR storms via grouping + 4-day cooldown, enforces Conventional Commits, establishes stable `1.0.0` baseline | Adds one dedicated workflow (`dependabot-auto-merge.yml`) to maintain |
| **Option 2** | Keep blanket `dependabot[bot]` auto-merge in `auto-manage-prs.yml` and remain on `0.x` versioning | Zero workflow changes | Major version upgrades can auto-merge without human review; `docker` ecosystem remains uncovered |

## 4. Decision Outcome
Chosen option: **Option 1**, because it enforces strict supply-chain and semver safety gates while automating routine dependency hygiene for the `1.0.0` production release.

### Implemented Changes
1. **Standardized `.github/dependabot.yml`** (PR #207):
   - Repaired YAML structure and configured `github-actions` (daily), `maven` (weekly via `multi-ecosystem-groups` with 4-day `cooldown`), and `docker` (weekly).
   - Added `minor`/`patch` `groups` and Conventional Commit prefixes (`ci(deps)`, `chore(deps)`, `chore(docker)`), while preserving custom `ignore` rules (`spring-boot-starter-parent`, `org.apache.camel.springboot:*`).
2. **Semver-Gated Auto-Approval & Auto-Merge** (PR #207):
   - Added `.github/workflows/dependabot-auto-merge.yml` pinned to `dependabot/fetch-metadata@25dd0e34f4fe68f24cc83900b1fe3fe149efef98` (`v3.1.0`).
   - Auto-approves and queues `gh pr merge --auto --squash` strictly for `version-update:semver-minor` and `version-update:semver-patch`; comments on `version-update:semver-major` PRs for manual review.
   - Removed the blanket `dependabot[bot]` match from `.github/workflows/auto-manage-prs.yml` so Dependabot PRs are governed exclusively by `dependabot-auto-merge.yml`.
3. **Stable `1.0.0` Release & Documentation Alignment** (PR #208):
   - Bumped `pom.xml` from `0.9.91-SNAPSHOT` to `1.0.0`, added `CHANGELOG.md`, and triggered a `1.0.0` GitHub Release via `feat(release)!:` + `BREAKING CHANGE:`.
   - Updated `README.md` CI badge from `ci.yml` (404) to `security-governance.yml` (200) and aligned the Spring Boot badge to `4.2.0`.

## 5. Consequences & Trade-offs
### Positive Consequences
* **Safer Dependency Automation**: Routine `minor`/`patch` updates flow automatically after a 4-day cooldown and full CI verification, while breaking `major` updates always require explicit human review.
* **Clear Production Baseline**: `v1.0.0` establishes a stable SemVer contract with traceable release notes in `CHANGELOG.md`.

### Negative Consequences & Operational Costs
* **Manual Review for Major Bumps**: Maintainers must review and merge major dependency PRs manually, which is an intentional safety trade-off.

### Follow-on Actions & Migration Plan
- [x] Merge standardized `.github/dependabot.yml` and `.github/workflows/dependabot-auto-merge.yml` (PR #207).
- [x] Verify all post-merge `main` workflows (`Commit Lint`, `SBOM & CBOM`, `Semantic Release`, `Security Governance`, `Build and Publish Docker Container`).
- [x] Bump `pom.xml` to `1.0.0`, add `CHANGELOG.md`, fix `README.md` badge, and record ADR-0025 (PR #208).
