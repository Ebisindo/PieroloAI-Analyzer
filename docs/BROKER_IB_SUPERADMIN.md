# Broker and IB Super Admin Control Plane

## Purpose

Broker records, Introducing Broker (IB) partnerships, canonical referral destinations and partner integration settings are platform-level commercial configuration. They must be managed primarily through a dedicated Super Admin Dashboard and restricted to a server-verified `isSuperAdmin` capability.

This document defines the target behavior. It does not claim the Super Admin role, dashboard, broker registry or IB integrations are already implemented.

## 1. Trust and authorization model

- Model Super Admin as a platform-level role/permission, separate from tenant roles.
- Resolve `isSuperAdmin` on the server from protected authorization records. Never trust a client boolean, editable profile field, local storage, request header or unsigned JWT claim.
- Use deny-by-default authorization for every API route, server action and mutation.
- Tenant OWNER/ADMIN, SUPPORT, MEMBER and paid subscribers do not inherit platform Super Admin.
- Require MFA, short privileged sessions, re-authentication for sensitive actions and revocable sessions.
- Bootstrap the first Super Admin through a documented, audited deployment/operations process. Never hardcode a default credential or expose self-registration for this role.
- Consider dual approval for broker activation, canonical referral URL changes and regulatory/jurisdiction disclosure changes.
- Super Admin does not bypass the account Risk Manager, grant live-trading consent or access customer broker credentials by virtue of the role.

## 2. Dashboard information architecture

Suggested protected route: `/super-admin/brokers`.

Dashboard sections:
1. Broker Registry.
2. IB Partnerships.
3. Referral Link Vault.
4. Broker Publication & Directory Preview.
5. Jurisdiction & Eligibility Rules.
6. Verification Evidence.
7. Referral Attribution & Reconciliation.
8. Partner API/Webhook Integrations.
9. Integration Health & Alerts.
10. Audit Trail and Change Reviews.

### Broker Registry

Manage broker legal/display name, official domains, supported platforms (MT4/MT5/other), asset classes, supported account types, jurisdiction availability, regulator disclosures, official documentation, broker connection methods, verification status and review dates.

### IB Partnerships

Manage partner identity, agreement reference, relationship status, effective/expiry dates, allowed regions, referral/attribution method, partner reporting facility, commission/disclosure metadata where lawful, partner contact and supporting evidence.

### Referral Link Vault

Store canonical approved referral destinations and campaign links. Enforce HTTPS and destination allowlists. Validate destination domain against the broker's approved official/partner domains. Never accept an arbitrary redirect target from a client. Keep UTM/campaign metadata separate from the canonical partner URL. Provide link validation, rotation, revocation and last-checked state.

### Publication lifecycle

Use explicit states:
- DRAFT
- UNDER_REVIEW
- APPROVED
- ACTIVE
- SUSPENDED
- EXPIRED
- ARCHIVED

Only APPROVED + ACTIVE records that pass jurisdiction eligibility may be returned by public/client directory APIs. Draft, suspended, expired and archived records must never appear as available broker recommendations.

### Verification and evidence

Record source/document reference, verifier, verification timestamp, next review date, status and notes for broker details, partnership status and jurisdiction disclosures. A broker profile or a referral link does not establish regulatory approval. If evidence expires or cannot be verified, mark the relevant claims unknown and suspend publication where material.

### Referral attribution

Track click events separately from broker-confirmed registrations. Suggested statuses:
- CLICK_RECORDED
- REGISTRATION_UNCONFIRMED
- ATTRIBUTION_CONFIRMED
- REJECTED
- DISPUTED

Only approved partner API/webhook/reporting evidence can confirm attribution. Verify webhook signatures, timestamp/replay protection, source identity and idempotency. Manual reconciliation requires reason, evidence reference and an audit event.

## 3. Permission matrix

| Capability | Super Admin | Platform Support | Tenant Owner/Admin | Client/Public |
|---|---|---|---|---|
| Create/edit broker profile | Yes | No by default | No | No |
| Create/edit IB partnership | Yes | No | No | No |
| Change canonical referral URL | Yes | No | No | No |
| Approve/publish broker | Yes / reviewer policy | No | No | No |
| Change jurisdiction policy | Yes | No | No | No |
| View private partner agreement | Scoped | No by default | No | No |
| View public active broker profiles | Yes | Yes | Yes | Public projection only |
| View own broker account connection | No by default | Scoped support process only | Tenant-scoped | Own account only |
| Override account Risk Manager | No | No | No | No |

Support permissions, if required, must be explicit, narrowly scoped and audited; they must not silently grant partner-management access.

## 4. Data and secret boundaries

Keep platform broker/IB records separate from tenant-owned connected trading accounts.

Suggested platform-scoped records:
- PlatformRole / PlatformPermission
- Broker
- BrokerVerification
- BrokerPartnership
- IBReferralConfiguration
- ReferralCampaign
- ReferralClick
- PartnerAttribution
- PartnerIntegration
- SecretReference
- PublicationReview
- JurisdictionRule
- PlatformAuditEvent

Store API keys, webhook signing secrets and private agreements in a dedicated encrypted secret/document facility. Ordinary records hold opaque references and non-sensitive metadata only. Secret values are write-only after creation; never return them to the browser, model context, logs or analytics. Provide rotate/revoke actions.

Public broker APIs must return an explicit allowlisted projection, not raw administrative records. Enforce tenant isolation on client account data and platform scope on broker/IB data.

## 5. Audit, approvals and alerting

Every privileged mutation must record actor, role, timestamp, action, target, reason, correlation ID, before/after diff (redacted), reviewer and approval state. Audit events must be append-oriented and not editable/deletable from the dashboard.

Audit events include:
- Super Admin grant/revocation and privileged session start/revoke.
- Broker create/edit/archive.
- IB partnership create/edit/activate/suspend.
- Referral URL create/change/rotate/disable.
- Jurisdiction/disclosure/evidence change.
- Publication approve/reject/activate.
- Attribution manual reconciliation.
- Partner secret rotate/revoke.
- Failed privileged access and authorization denials.

Alert on privilege changes, referral destination changes, broker activation, material disclosure changes, expired evidence, webhook signature failures and repeated denied access.

## 6. Security acceptance criteria

1. A tenant administrator cannot reach or mutate Super Admin features through UI, direct API, server action or forged request.
2. A user cannot self-assign `isSuperAdmin` by editing a profile, local state, request body or token.
3. All broker/IB write endpoints require server-verified platform permission.
4. Only approved, active and jurisdiction-eligible broker records are published to clients.
5. Referral destinations are HTTPS and restricted to verified allowed domains.
6. Partner secrets are never returned to clients or logged.
7. All sensitive actions are auditable and reason-coded.
8. High-impact changes honor configured second-person review.
9. Revoked Super Admin sessions and roles take effect promptly.
10. Super Admin status does not authorize a client's trade execution or bypass Risk Manager approval.

## 7. Implementation sequence

1. Inspect existing identity/authorization implementation; do not assume `isSuperAdmin` exists.
2. Design platform roles/permissions and secure bootstrap.
3. Add migration and server-side policy helpers.
4. Add authorization tests before exposing dashboard routes.
5. Build broker/IB data models and secret references.
6. Build Super Admin dashboard and workflows.
7. Add review, publication and audit lifecycle.
8. Add public read-only broker projection.
9. Add partner webhook verification and attribution only when an official partner integration is configured.
10. Threat-model, test tenant isolation and privilege escalation, document operations and review before release.

Keep all integrations inactive until broker partnership evidence, credentials and supported methods are verified.