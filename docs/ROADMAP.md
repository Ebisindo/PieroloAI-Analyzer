# Delivery Roadmap

## Phase 0 — Repository foundation

- [x] Initialize repository documentation and workspace structure.
- [x] Establish development branch.
- [x] Add initial Next.js interface scaffold.
- [x] Add FastAPI health service.
- [x] Add CI, linting and test baselines.

## Phase 1 — Domain model and deterministic calculations

- [ ] Define typed contracts for screenshots, observations, ranges, POIs and decisions.
- [x] Implement validated dealing-range calculations.
- [x] Implement Premium / Equilibrium / Discount classification and tolerance.
- [x] Implement stop, target and risk/reward calculations.
- [x] Add initial unit and API tests; expand with property-based coverage.

## Phase 2 — Chart ingestion

- [ ] Enable D1, H4 and M15 upload controls.
- [ ] Validate image signatures, MIME types, size and dimensions.
- [ ] Verify instrument and timeframe consistency.
- [ ] Add private artifact storage and retention policy.

## Phase 3 — AI observation pipeline

- [ ] Define strict structured output schema.
- [ ] Integrate multimodal model through server-side adapter.
- [ ] Attach provenance and confidence to every observation.
- [ ] Add low-confidence and unreadable-chart handling.
- [ ] Add user correction / confirmation workflow.

## Phase 4 — Institutional analysis engine

- [ ] Daily bias and Draw on Liquidity assessment.
- [ ] H4 dealing range, POI and retracement model.
- [ ] M15 Lower High / Higher Low and MSS/CHoCH confirmation.
- [ ] Multi-timeframe confluence and conflict handling.
- [ ] Exactly-one-decision output policy.

## Phase 5 — Reports and product readiness

- [ ] Trade plan and risk visualization.
- [ ] Analysis history and exportable reports.
- [ ] Authentication, authorization and audit trail.
- [ ] Accessibility, responsive UX and security review.
- [ ] Staging deployment, independent review and release checklist.

## Release gates

No trade can be labeled confirmed unless required structural, location and execution evidence is present. No numerical level can be shown as factual unless derived from validated input. A release requires passing unit, API, UI, security and end-to-end checks appropriate to its scope.
