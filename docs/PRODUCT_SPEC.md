# PieroloAI Analyzer — Product Specification

## 1. Product vision and delivery boundary

PieroloAI Analyzer is a planned multi-tenant SaaS for evidence-led institutional market analysis, subscription-governed trading intelligence, secure broker-account connectivity, bot orchestration and risk-controlled automated execution.

This is an evolution of the existing product foundation, not a replacement. Preserve the existing Next.js/React/TypeScript application, FastAPI analysis service, deterministic Premium/Equilibrium/Discount and risk/reward calculations, tests, security controls and CI workflow.

**Capability truthfulness:** the repository's current foundation is not yet a complete trading SaaS. Chart ingestion, AI vision, persistent multi-tenant SaaS, billing, broker integrations, MT4/MT5 connectivity, bots, live market data and order execution must be treated as planned until demonstrably implemented and tested. Product pages and API responses must not imply otherwise.

The long-term product has ten capability domains:
1. Evidence-led AI SMC/ICT market analysis.
2. Multi-timeframe decision support.
3. Subscription plans and server-enforced entitlements.
4. Broker discovery, approved IB referrals and onboarding.
5. Secure client-owned MT4/MT5 account connectivity.
6. Tier-categorized, versioned trading bots.
7. Broker-specific instrument discovery and eligibility.
8. Account-level deterministic risk management.
9. Auditable trade monitoring, execution and reporting.
10. Billing, administration, security and operational intelligence.

No trade is risk-free. Risk limits reduce and constrain exposure but cannot eliminate losses, slippage, gaps, outages, liquidity events or broker failure.

## 2. Primary analysis workflow

The canonical four-timeframe set is **D1 / H4 / H1 / M15**. H1 is first-class and must be included in completeness, conflict and reporting logic. See [Architecture Blueprint](ARCHITECTURE_BLUEPRINT.md) for the timeframe responsibilities, data flow and acceptance tests.

1. Create an analysis and identify the instrument.
2. Upload compatible D1, H4, H1 and M15 screenshots. These are the four primary coordinated timeframes; H1 is required as a first-class timeframe in the analysis contract, not an optional later addition.
3. Validate file signatures, MIME type, dimensions, size, timeframe labels, symbol consistency and visible price context.
4. Extract candidate observations with image provenance, coordinates/regions where possible, confidence and uncertainty.
5. Establish structurally meaningful dealing ranges independently for each timeframe.
6. Calculate equilibrium and price position using deterministic functions.
7. Evaluate structure, liquidity, POIs and retracement models.
8. Validate lower-timeframe confirmation against higher-timeframe context.
9. Produce one primary decision: BUY SETUP, SELL SETUP, WAIT or NO TRADE.
10. Present evidence, uncertainty, invalidation and risk parameters.

## 3. Required analytical outputs

- Instrument, timeframe, visible price and source limitations.
- D1, H4, H1 and M15 context, each with independent evidence, provenance, timestamp and validation state.
- Range high/low/size, equilibrium and position percentage.
- Premium / Equilibrium / Discount classification.
- HH, HL, LH, LL, BOS, CHoCH/MSS and displacement observations.
- BSL, SSL, internal/external liquidity and taken/untouched status.
- Order Blocks, FVGs, breaker/mitigation blocks and other POIs with evidence.
- Draw-on-liquidity hypothesis and alternative scenario.
- Entry zone, stop, targets and R-multiple only when adequately supported.
- Confidence as evidence completeness/quality, never a claimed win probability.

## 4. Premium / Discount calculation contract

For a validated range with high RH and low RL, where RH > RL:

- Range size = RH - RL.
- Equilibrium = (RH + RL) / 2.
- Position percentage = ((price - RL) / (RH - RL)) * 100.
- Below 50% is Discount; above 50% is Premium; the midpoint is Equilibrium subject to configured tolerance.

The range must be established from structurally meaningful swing points. The calculation service must not select swing points to force a preferred trade. When price is outside the range, flag it and require reassessment. D1, H4, H1 and M15 ranges remain independent; no timeframe may inherit another timeframe's swing points or range as if independently observed.

### Bearish candidate

- Price is in validated Premium above 50%.
- A qualifying pullback forms a meaningful Lower High.
- Bearish structural confirmation is present.
- Rejection/displacement evidence is available.
- Stop, target and risk geometry are valid.
- The account Risk Manager independently approves the proposed order before execution.

### Bullish candidate

- Price is in validated Discount below 50%.
- A qualifying pullback forms a meaningful Higher Low.
- Bullish structural confirmation is present.
- Rejection/displacement evidence is available.
- Stop, target and risk geometry are valid.
- The account Risk Manager independently approves the proposed order before execution.

Location alone is never an entry signal. Missing or conflicting evidence yields WAIT / NO TRADE.

## 5. Subscription and entitlement architecture

Implement configurable database-backed plans. Initial plan identifiers: FREE, PREMIUM and GOLD. Do not hardcode pricing, limits or entitlements in frontend logic.

### FREE
- Account/profile and read-only dashboard.
- Limited analysis credits.
- Basic D1/H4/H1/M15 analysis and range calculations.
- Limited risk/reward calculations.
- Educational insights and basic reports.
- Broker directory and approved IB links.
- Demo risk monitoring and limited demo features.
- No unrestricted live automated execution.

### PREMIUM
- Higher configurable analysis allowance.
- Advanced SMC/ICT and multi-timeframe confluence.
- Liquidity, structure and POI analysis.
- Advanced risk/reward and reports.
- Premium bot catalogue.
- Backtesting/strategy evaluation.
- Demo automation.
- MT4/MT5 connectivity where a supported adapter exists.
- Live automation only when separately enabled and all live safety gates pass.

### GOLD
- Highest configurable fair-use analysis allowance.
- Full eligible analysis suite.
- Gold bot catalogue.
- Multi-strategy and multi-account portfolio monitoring, within aggregate risk limits.
- Advanced analytics, backtesting and scheduling.
- Expanded monitoring and support entitlements.
- Live automation only after explicit authorization and all safety gates pass.

Build administrator-controlled plan management, monthly/annual billing, trials, promotions, renewals, cancellation, grace periods, expiry and future enterprise/custom plans.

Every protected API, analysis operation, bot deployment and trade request must validate identity, active subscription, entitlement, usage quota, bot eligibility, account/broker compatibility, instrument eligibility, risk approval, execution authorization and operational health on the server. Frontend hiding is not security.

A downgrade or expiry must preserve history, account visibility and configurations. Safely disable newly ineligible features and notify the user. Subscription status must never block essential monitoring, emergency stops, disabling new entries, or protective actions required to reduce existing exposure.

## 6. Broker directory and Introducing Broker (IB) partnerships

Build a broker directory with verified name/site, jurisdictions, regulator disclosures, supported platforms, MT4/MT5 availability, asset classes, account types, supported instruments (when verified), trading conditions, costs, account funding/withdrawal information, connection methods, official API capabilities, approved IB link, partnership status and last verification date.

The broker onboarding journey:
1. Client browses verified broker profiles and comparisons.
2. Selects a broker.
3. Sees material disclosures and jurisdiction eligibility.
4. Follows an administrator-configured, approved partner referral URL to the broker's official registration site.
5. Completes KYC, account approval and funding with the broker.
6. Returns to PieroloAI and connects the account through an officially supported method.
7. PieroloAI verifies account type, permissions, connectivity and available instruments.
8. Client configures and confirms risk settings before enabling any bot.

A referral click is not proof of successful registration or IB attribution. Record attribution only via approved partner reports, APIs or webhooks and label unverified statuses accurately.

Broker and IB configuration ownership is platform-level and must be performed primarily through the dedicated Super Admin Dashboard by a server-verified `isSuperAdmin` principal. This includes broker CRUD, canonical partner/referral URL management, partnership lifecycle, evidence and verification, publication, jurisdiction restrictions, attribution reconciliation and integration health. Tenant admins and clients have no mutation permission over platform broker/IB configuration. See [Broker and IB Super Admin Control Plane](BROKER_IB_SUPERADMIN.md) for the permission model, dashboard requirements, audit events and acceptance criteria. Never invent broker partnerships, licensing, regulation, API access, referral conversion or trading terms.

## 6A. Broker and IB configuration ownership — isSuperAdmin control plane

**Policy:** broker records, IB partnership configuration and the authoritative broker referral destinations are platform-level commercial integrations. Their creation, modification, approval, activation, suspension and deletion must be managed primarily through a dedicated **Super Admin Dashboard** and restricted to principals with the server-verified `isSuperAdmin` capability.

This is a platform-wide privilege, not a tenant administrator permission. A tenant owner, ordinary administrator, support agent, broker-connected client or paid subscriber must not be able to create or modify platform broker/IB partnerships, change canonical referral URLs, alter broker regulatory disclosures, enable a broker for public discovery, or view partnership secrets.

### Super Admin access model

- Implement `isSuperAdmin` as a server-side authorization capability backed by a protected role/permission record. Do not trust a client-supplied boolean, request header, local storage value, editable profile field or hidden frontend route.
- Prefer a dedicated platform role such as `PLATFORM_SUPER_ADMIN` with explicit permissions. If a materialized `isSuperAdmin` flag is used for efficient checks, it must be assigned and changed only through a separately protected server-side process and reconciled with the authoritative role record.
- Separate platform roles from tenant roles. Tenant roles (OWNER, ADMIN, MEMBER, SUPPORT where applicable) never imply platform Super Admin.
- Require strong authentication and MFA for Super Admin sessions. Apply short privileged-session lifetimes, re-authentication for sensitive actions and session/device revocation.
- Use deny-by-default authorization on every broker/IB management API and server action. UI route guards are supplementary only.
- Provide a documented, audited bootstrap process for the initial Super Admin. Do not ship a hardcoded default account, password or public registration path that grants this role.
- Support at least two-person review for high-impact changes where operationally feasible, especially activation of a new broker partnership, canonical referral URL changes, and changes to regulatory/jurisdiction disclosures.
- A Super Admin must not be able to silently erase audit evidence or bypass the independent trading Risk Manager.

### Super Admin Dashboard — Broker & IB Management

Create a protected platform administration area, for example `/super-admin/brokers`, with a broker/partnership workspace containing:

1. **Broker registry:** create, edit, archive and inspect broker profiles; legal/display name, official domain, supported terminals, supported asset classes, verified jurisdictions, regulatory disclosures and verification evidence.
2. **IB partnership registry:** partner relationship, agreement reference, status, effective dates, supported regions, attribution method, commission/disclosure metadata where legally appropriate, partner contact and review dates.
3. **Referral link vault:** canonical referral URLs, per-campaign links, UTM/campaign metadata, destination allowlists, link status, last checked timestamp and safe redirect configuration. Never accept arbitrary redirect destinations from clients.
4. **Publication controls:** DRAFT, UNDER_REVIEW, APPROVED, ACTIVE, SUSPENDED, EXPIRED and ARCHIVED states. Only approved and active records can appear in the client-facing broker directory.
5. **Jurisdiction controls:** country/region availability, restricted locations, required disclosures and effective dates. Fail closed when eligibility is unknown.
6. **Evidence and verification:** official broker documentation, partner agreement evidence, regulator-source references, last verified by/at, next review date and verification notes. Do not imply regulatory approval merely because a broker profile exists.
7. **Attribution operations:** referral click records, approved partner callback/webhook integration, conversion reconciliation, duplicate detection and explicit statuses such as CLICK_RECORDED, REGISTRATION_UNCONFIRMED, ATTRIBUTION_CONFIRMED, REJECTED and DISPUTED.
8. **Integration health:** partner API/webhook status, last successful sync, signature validation, error history and alerting. Never fabricate a working integration when only a referral URL exists.
9. **Change review:** preview before publication, change diff, optional reviewer approval, scheduled activation/expiry and rollback to a prior approved configuration.
10. **Audit and reporting:** who changed what, when, from where, reason, approval trail, before/after values and correlation ID. Audit records are append-oriented and unavailable for editing/deletion through the dashboard.

### Permission matrix

- **Platform Super Admin:** manage broker and IB records, canonical referral links, partnership lifecycle, verification, jurisdiction policy, publication and approved integrations.
- **Platform Support:** read-only or narrowly scoped operational visibility; no partner agreement, referral destination or regulatory disclosure mutation unless separately granted an explicit audited permission.
- **Tenant Owner/Admin:** no platform broker/IB configuration access. May manage only tenant-local preferences such as a personal watchlist or connected account labels.
- **Client:** browse only published, active, jurisdiction-eligible broker profiles and use approved referral links. Cannot edit broker data.
- **Unauthenticated visitor:** may see only explicitly public broker directory data; no admin or private partnership metadata.

### Data separation and secrets

- Keep platform broker/IB records separate from tenant-owned connected trading accounts.
- Store partner API keys, webhook secrets and private agreement artifacts in a dedicated encrypted secret/document facility; store only secret references and metadata in ordinary application tables.
- Never return secret values to the browser after creation. Show masked identifiers and provide rotation/revocation workflows.
- Verify webhook signatures, timestamp/replay protection and idempotency before accepting attribution events.
- Apply tenant scoping to client account data and platform scope to broker partnership records.
- Public directory APIs must return a deliberate allowlisted projection, never raw admin records.

### Required audit events and safeguards

Record at minimum: broker created/edited/archived; IB partnership created/edited/activated/suspended; referral URL created/rotated/disabled; regulatory evidence updated; jurisdiction rules changed; publication approved/rejected; attribution manually reconciled; integration secret rotated/revoked; Super Admin role granted/revoked; privileged session started/revoked.

Require a reason for sensitive changes. Alert on Super Admin role changes, referral destination changes, broker activation, regulatory/jurisdiction changes and repeated failed privileged access.

### Acceptance criteria

- A tenant admin cannot reach or mutate broker/IB management through UI, API, server action or direct HTTP request.
- A user cannot self-assign `isSuperAdmin` or elevate privileges by editing client state or JWT claims not signed by the trusted server.
- Only a server-authorized Super Admin can create or change canonical partner referral URLs and publish a broker.
- Client-facing broker directory exposes only approved, active, eligible records and safe referral destinations.
- Partnership credentials never appear in API responses, browser bundles, logs or audit payloads.
- All privileged mutations produce attributable audit events.
- Super Admin dashboard functions have authorization, validation, tests and documented operational recovery.
- Trading Risk Manager permissions remain separate; Super Admin status does not automatically authorize a client's live trading or override account risk controls.

## 7. Broker adapter contract and instrument intelligence

Define a standard broker adapter boundary with capability discovery. Depending on the official integration, it may expose account identity/type/currency, balance/equity, margin/free margin, positions, pending orders, trade history, symbols, symbol specifications, bid/ask, contract size, tick size/value, trading sessions, volume bounds/steps, stop/freeze levels, execution mode, order operations and connection health.

Different brokers and terminals may expose different capabilities. Use actual account metadata; do not assume universal values or functions. Unsupported operations must be explicitly reported as unsupported.

Maintain an instrument registry per connected account. Validate that an instrument exists, is enabled and tradable; session is open; quotes are fresh; bid/ask are valid; tick/contract/volume specifications are complete; stop-distance rules pass; currency conversion is available; bot supports the asset; and Risk Manager accepts exposure.

Handle symbol aliases only through verified mappings. Examples like EURUSD/EURUSD.a, XAUUSD/GOLD and US100/NAS100 must never be treated as interchangeable without validating contract specifications. Do not send orders for unavailable or unverified symbols.

Support forex, metals, indices, commodities/energies, equities/CFDs and crypto only where the specific connected broker account offers them.

## 8. MT4 / MT5 connectivity and authorization modes

Use separate integration adapters for MT4 and MT5, using compatible MQL4/MQL5 Expert Advisors, terminal-side agents, approved bridges or official broker APIs as available. Do not assume a universal direct HTTP/Python API works for every terminal and broker.

Account linking: select platform and broker, identify server/account, configure an approved connector, verify identity, retrieve account metadata and symbols, detect demo/live type and permissions, test a non-trading data exchange, configure Risk Manager and request explicit authorization.

Default every new account to **ANALYSIS_ONLY**.

Supported modes:
- ANALYSIS_ONLY: permitted read-only data and analysis; no orders.
- DEMO_AUTOMATION: controlled automated orders on a verified demo account.
- LIVE_AUTOMATION: separately opted-in live execution after risk configuration, informed consent, account verification, adapter approval and explicit execution authorization.

Never store broker master passwords in plaintext or expose secrets to AI models. Prefer terminal-side credentials and scoped tokens. Encrypt secrets at rest, use TLS, least privilege, rotation/revocation, access audit, disconnection and tenant isolation. Do not support withdrawals, deposits or unauthorized account setting changes. Analytical permission and execution permission must be distinct.

## 9. PieroloAI Risk Manager — mandatory control plane

The deterministic Risk Manager is the highest-priority trading safety boundary. Every bot and order must pass it; no AI model, bot, administrator UI or alternate endpoint may bypass it. Keep it independent from AI interpretation.

Per-account controls:
- Maximum risk per trade.
- Daily, weekly and monthly loss limits.
- Maximum account drawdown.
- Concurrent positions and aggregate open risk.
- Per-instrument and correlated exposure.
- Trades/day and consecutive-loss limits.
- Maximum volume.
- Minimum free margin and margin level.
- Minimum reward/risk.
- Maximum spread, slippage and order deviation.
- Permitted sessions and weekdays.
- Optional news restrictions and holding duration.
- Emergency stop conditions.

Provide conservative demo defaults; require account-specific risk configuration and confirmation before live mode. Enforce platform policy ceilings and validate settings.

Before every order calculate equity, available margin, stop distance, broker tick size/value, contract size, account-currency conversion, volume, cash risk, equity risk percentage, aggregate open risk, margin impact, spread, estimated costs, slippage allowance and reward/risk. Never assume universal pip value, lot size, leverage or contract size. Reject sizing when critical broker metadata or conversion data is unavailable.

Every proposal returns one state:
APPROVED, REJECTED, WAITING_FOR_CONFIRMATION, RISK_REVIEW_REQUIRED, ACCOUNT_LOCKED or EXECUTION_UNAVAILABLE.

Order submission requires APPROVED plus valid, unexpired authorization tied to the user, account, bot/version, instrument, order proposal and risk evaluation. Re-evaluate material market/account changes immediately before submission.

Emergency controls: pause all bots, pause one bot, stop new entries, cancel eligible pending orders, reduce exposure, close positions according to user-approved emergency policy, revoke live authorization, account kill switch and platform kill switch. Connectivity loss/stale prices must create a degraded/locked state, never imply safety. Separate new exposure from protective actions; expired subscription cannot block authorized risk-reducing actions.

## 10. Bot marketplace and governance

Create independent, versioned strategy packages with strict interfaces and server-side entitlement checks.

FREE catalogue candidates: Market Structure Observer, Basic Trend/Bias Assistant, Premium/Discount Alert, Basic Risk Monitor, Educational Demo Strategy.

PREMIUM candidates: SMC/ICT Multi-Timeframe, Liquidity Sweep, FVG, BOS/MSS, Premium Pullback/Lower-High Bearish, Discount Pullback/Higher-Low Bullish, Session Execution and Multi-Timeframe Confluence bots.

GOLD candidates: Advanced Institutional Confluence, Multi-Instrument Portfolio, Liquidity/Displacement, Adaptive Volatility Risk Control, Multi-Timeframe Execution Coordination, Portfolio Exposure Monitor and Strategy Optimization bots.

These are planned catalogue candidates; publish only implemented, validated bots. Each bot declares ID, description, version, owner, platform, entitlement, account type, asset/instrument scope, timeframe, entry/exit logic, stop/target logic, risk requirements, execution mode, backtest/validation status, permissions, health and change history.

Lifecycle: DRAFT → TESTING → REVIEWED → APPROVED → PUBLISHED → DEPLOYED → PAUSED/RETIRED. Only approved versions can be deployed.

AI may interpret evidence and propose candidates. Deterministic strategy/risk services validate calculations and constraints. A separate order gateway executes. AI output cannot directly invoke arbitrary orders, grant itself permissions, alter risk limits or change execution mode.

## 11. SaaS client and administrator experiences

Public site: Home, features, how it works, pricing, broker directory, bots, risk/security, knowledge centre, about, support and legal disclosures.

Client app: Overview, subscription/billing, chart analyzer, market intelligence, bot marketplace/configuration, broker directory, account connections, instruments/watchlists, Risk Manager, execution monitor, positions, order history, trade journal, performance analytics, notifications and security settings.

Admin console: users/tenants, roles, plans/entitlements, billing, brokers/IB partnerships, account connection health, bot approvals/publishing, risk policies, emergency operations, audit logs, system monitoring, usage/revenue analytics and support.

All admin actions require authorization and audit records. Platform-wide broker/IB configuration is restricted to the Super Admin control plane; tenant administration is not sufficient.

## 12. Billing and commercial infrastructure

Use provider-independent payment adapters. Integrate a payment provider only after verifying supported geography, capabilities and credentials. Do not hardcode an assumed gateway.

Support checkout, verified payment confirmation, signed webhooks, idempotency, payment history, invoices/receipts, renewals, cancellation, failed payments, refunds, currency configuration and reconciliation.

A frontend success page cannot activate paid entitlements. Activate only from verified provider events or an authorized audited admin grant.

## 13. Architecture and data model

Preserve the existing Next.js and FastAPI foundation. Evolve modularly; do not split into microservices without a demonstrated operational need.

Expected components: identity/auth, tenant/access control, subscription/billing, entitlement/usage ledger, broker/IB directory, broker account connection, instrument discovery, market data, AI analysis, strategy registry, bot orchestration, risk service, execution gateway, trade monitoring, notifications and audit/compliance.

Use PostgreSQL and migrations for durable relational data; use Redis/queues and object storage only where justified. Use typed API contracts and generated/shared types where practical.

Candidate entities: User, Tenant, Membership, Role, SubscriptionPlan, Subscription, Entitlement, UsageLedger, Payment, Invoice, Broker, BrokerPartnership, IBReferral, BrokerAccount, CredentialReference, AccountSnapshot, Instrument, InstrumentSpecification, Analysis, Evidence, Strategy, Bot, BotVersion, BotDeployment, RiskProfile, RiskEvaluation, TradeProposal, ExecutionAuthorization, Order, Position, TradeEvent, PerformanceSnapshot, Notification and AuditEvent.

Every user-owned record must be tenant-scoped and ownership enforced in server-side queries and, where appropriate, database policy/constraints. Define retention, export and deletion rules for sensitive records. Audit trading lifecycle transitions.

## 14. Security, privacy, compliance and operational reliability

Implement secure sessions, MFA capability, RBAC, rate limiting, CSRF controls where applicable, secure headers, strict CORS, validation, encrypted secrets, audit events, dependency/container scanning, backups, recovery, data export/deletion and incident response.

Assess jurisdiction-specific obligations for analytics, financial promotions, introducing/referral activity, broker arrangements, execution services and personal data. Obtain appropriate legal/compliance review before offering live execution. Clearly disclose trading risks; never claim guaranteed, risk-free, protected or consistently profitable returns.

Expose clear account/bot states: CONNECTED, DISCONNECTED, RECONNECTING, STALE_DATA, BROKER_UNAVAILABLE, RISK_LOCKED, EXECUTION_DISABLED, SUBSCRIPTION_RESTRICTED, BOT_PAUSED, BOT_RUNNING and ERROR_REVIEW_REQUIRED.

Add structured logs, correlation IDs, bot heartbeat, risk-decision audit trail, alerts, metrics, incident records, idempotent retries, circuit breakers, duplicate-order protection and broker/platform position reconciliation. Do not blindly retry uncertain submissions; reconcile broker state first to prevent duplicate orders.

## 15. Testing, delivery phases and release gates

Automated unit, integration, API contract, frontend, end-to-end, adapter simulation and paper-trading tests are required.

Test subscription transitions and entitlement bypass; broker/terminal authentication and disconnect; account isolation; symbol aliases and invalid specs; session/quote validity; every risk limit; stale data and kill switch; unauthorized bot deployment; duplicate/partial/rejected orders; reconciliation; webhook signatures; secret leakage and privilege escalation.

### Phased delivery

0. Repository, architecture, CI and capability assessment.
1. SaaS identity, tenant isolation, roles, plans, entitlements, usage ledger and admin foundation.
2. Billing, broker directory and IB referral administration.
3. Broker adapter contracts, secure MT4/MT5 account connection, read-only synchronization and instrument discovery.
4. Central Risk Manager, account profiles, evaluations, authorization and kill switches.
5. Chart ingestion, evidence-backed AI and multi-timeframe analysis.
6. Bot registry, tier-based marketplace, approval, testing and demo deployment.
7. Demo order gateway, reconciliation and execution monitoring; then a separately approved limited live pilot only after all controls and reviews.
8. Production security, load, recovery, compliance, documentation and release readiness.

For each phase, inspect current code, document plan and files, implement incrementally, add migrations/tests, update docs, run CI, inspect actual logs and report delivered features, files, endpoints, controls, test/CI evidence, limitations and next steps. Keep work in reviewable PRs. Do not merge failing or unreviewed changes.

Definition of done is functional, persistent and tested backend behavior with authorization, entitlement checks, error handling, audit and operational documentation—not merely completed UI screens.

## MVP non-goals and current release restrictions

- The current foundation release does not execute trades or connect broker accounts.
- No production live orders until the required phases, independent reviews and release gates are complete.
- No guaranteed predictions, unsupported win-rate claims or risk-free claims.
- No automatic fundamental/news interpretation unless separately sourced and timestamped.
- No claims of institutional order flow from screenshots alone.
- No fabricated market levels or autonomous labels without uncertainty disclosure.

**Product standard:** client subscription determines feature access; connected broker/account metadata determines actual trading capability; the deterministic PieroloAI Risk Manager has final authority over every proposed trade; and explicit user authorization is required before execution.
