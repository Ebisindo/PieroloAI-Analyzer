# PieroloAI Analyzer — Engineering Roadmap

## Programme objective

Deliver the target multi-tenant SaaS in reviewable increments while preserving the current Next.js / TypeScript and FastAPI foundation. The roadmap is a plan; a phase is complete only when code, tests, documentation and evidence support that status.

## Phase 0 — Repository and architecture assessment
- Inventory implemented, partial, planned and unverified capabilities.
- Inspect active PRs, branch state, dependencies, migrations, CI and security.
- Identify product, architecture, regulatory and operational risks.
- Publish domain map, threat model, delivery backlog and acceptance criteria.
**Exit:** reviewed architecture/capability report, CI baseline and prioritized backlog.

## Phase 1 — SaaS identity and entitlement core
- Authentication, sessions, authorization and tenant isolation.
- User profiles, roles, tenant memberships and admin foundation.
- Database-backed FREE, PREMIUM and GOLD plan definitions.
- Subscription state machine, entitlement evaluator and usage ledger.
- Server-side enforcement, safe downgrade/expiry handling and plan administration.
**Exit:** automated tests prove tenant boundaries and that protected APIs cannot be bypassed by changing frontend state.

## Phase 2 — Billing and broker/IB foundations
- Provider-independent billing interface and verified webhook processing.
- Subscription checkout/lifecycle, invoice and reconciliation records.
- Define broker directory schema, partnership evidence model and public read-only projection.
- Keep partner configuration unavailable to tenant admins; detailed write access is delivered in Phase 2A.
- Provider-independent billing interface and verified webhook processing.
- Subscription checkout/lifecycle, invoice and reconciliation records.
- Broker catalogue, disclosures, jurisdiction metadata and admin management.
- Approved IB referral URLs and transparent click/confirmed-attribution lifecycle.
**Exit:** sandbox billing and referral flows are auditable; no fabricated partnership or payment state.

### Phase 2A — Super Admin broker and IB control plane
- Define platform-level Super Admin role/capability and secure bootstrap.
- Build protected Super Admin dashboard for broker registry, IB partnerships, referral-link vault, publication, jurisdiction rules, verification evidence, attribution reconciliation and integration health.
- Enforce deny-by-default server authorization and separate platform roles from tenant roles.
- Add MFA/privileged-session requirements, sensitive-action re-authentication, audit events and optional dual approval.
- Publish only approved, active, jurisdiction-eligible broker records to client-facing directory.
**Exit:** tenant admins/clients cannot mutate platform broker/IB data through UI or direct API; all privileged changes are audited; secrets are never exposed.

## Phase 3 — MT4/MT5 connections and instrument discovery
- Standard broker adapter contract and explicit adapter capability declarations.
- Separate MT4/MQL4 and MT5/MQL5 integration designs.
- Default ANALYSIS_ONLY connection and account verification.
- Secure connection lifecycle and read-only synchronization.
- Per-account symbol discovery and specifications.
**Exit:** simulator/approved test terminal proves identity, permissions, disconnect, stale-data handling and instrument metadata; no orders.

## Phase 4 — Risk Manager
- Account risk profiles and configurable limits.
- Deterministic sizing and exposure calculations using broker metadata.
- Risk decision API, expiring trade-bound authorization and audit.
- Account/bot/platform kill switches and protective action semantics.
**Exit:** risk test matrix passes, including fail-closed behavior for missing specs, stale data, breached limits and revoked authorization.

## Phase 5 — Evidence-led analysis
- Safe chart ingestion and private storage.
- AI observation adapter with provenance and uncertainty.
- Multi-timeframe structure, liquidity, POI and Premium/Discount evaluation.
- Deterministic trade-plan geometry and WAIT/NO TRADE precedence.
**Exit:** tests prove no unsupported level/signal is produced and every observation has evidence lineage.

## Phase 6 — Bot marketplace and demo orchestration
- Bot registry, versioning, catalogue and tier-based entitlement.
- Draft/test/review/approval/publish/deploy lifecycle.
- Strategy sandbox and demo account execution.
- Monitoring, health, pause and audit.
**Exit:** only approved bot versions run; every proposal is risk-gated; demo execution reconciles with terminal state.

## Phase 7 — Controlled execution readiness
- Idempotent order gateway and broker state reconciliation.
- Pending orders, partial fills, rejects, timeouts and disconnect semantics.
- Explicit live consent, account authorization, risk policy and operator controls.
- Independent code/security review and legal/compliance review before limited pilot.
**Exit:** demo tests and independent release checklist pass. Live mode remains disabled until separately approved.

## Phase 8 — Production readiness
- Load/security testing, threat remediation and dependency scanning.
- Observability, alerting, backups, restore drill and incident response.
- Data retention/export/deletion, support and operations runbooks.
- Jurisdiction-specific legal review and commercial disclosures.
- Release candidate CI and rollback plan.
**Exit:** signed operational, security, compliance and product acceptance.

## Global acceptance rules

- Preserve the current foundation and tests.
- Do not claim completion based on UI-only work.
- Never commit credentials or real customer account secrets.
- Do not enable live execution by default.
- No trade is described as risk-free or guaranteed.
- Each change is incremental, testable and independently reviewable.
- CI results must be tied to the exact head SHA; unknown runner failures are not code passes.
