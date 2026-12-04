# Architecture

## Repository layout

- apps/web: Next.js user interface and authenticated product experience.
- services/analysis-api: Python/FastAPI analysis boundary and image processing.
- packages/shared (future): shared contracts and generated API types.
- docs: product, architecture, security and delivery documentation.

## Logical architecture

Browser → Next.js web application → authenticated server/API boundary → Analysis API → image validation and preprocessing → multimodal observation adapter → schema validation → deterministic market calculation engine → decision rules → persisted analysis/report.

## Separation of responsibilities

### Vision / AI adapter

Extract candidate observations from screenshots: symbol, timeframe, visible price, candle landmarks, possible swing points, liquidity pools, POIs and structural events. Each observation must include a source image reference, coordinates or region when possible, confidence, and an uncertainty note. The model must not directly invent final calculated values.

### Deterministic domain engine

Owns range validation, equilibrium, price-position percentage, zone classification, stop distance, target distance and R-multiple calculations. Functions must be pure, unit-tested and reject invalid inputs.

### Decision engine

Applies explicit rules to validated observations and calculations. It returns one primary decision and machine-readable reasons. It must distinguish missing evidence from evidence against a setup.

### Presentation layer

Displays source screenshots, extracted evidence, range levels, uncertainty and decision rationale. It must visually distinguish observed facts, model interpretations and user-confirmed corrections.

## Initial service boundaries

- GET /health: operational health check.
- GET /health: implemented service health check.
- POST /v1/calculations/dealing-range: implemented deterministic Premium / Equilibrium / Discount calculation.
- POST /v1/calculations/risk-reward: implemented directional stop-loss / take-profit geometry validation.
- POST /v1/analyses: create analysis session (planned).
- POST /v1/analyses/{id}/charts: upload chart screenshots (planned).
- POST /v1/analyses/{id}/run: execute analysis pipeline (planned).
- GET /v1/analyses/{id}: retrieve report (planned).

## Data design (planned)

Analysis: id, owner_id, instrument, status, created_at, updated_at.
ChartArtifact: id, analysis_id, timeframe, storage_key, sha256, mime_type, width, height, uploaded_at.
Observation: id, analysis_id, timeframe, kind, value_json, confidence, evidence_region, provenance.
DealingRange: id, analysis_id, timeframe, high, low, equilibrium, current_price, position_percent, zone, swing_point_evidence.
Decision: id, analysis_id, outcome, rationale, confidence_score, invalidation, created_at.
TradePlan: id, decision_id, direction, entry_low, entry_high, stop_loss, targets_json, risk_reward_json.

## Security and privacy

- Validate image bytes, content type, dimensions and upload size.
- Store uploaded images in private object storage; do not expose public bucket URLs.
- Authorize every analysis and artifact lookup by owner.
- Apply request size limits, rate limits and retention/deletion controls.
- Keep secrets in deployment secret stores; commit only safe .env.example placeholders.
- Avoid logging chart images, credentials, or sensitive user data.
- Configure production CORS with explicit trusted origins.

## Deployment shape

Deploy Next.js and FastAPI independently. Use managed PostgreSQL and private object storage. Add background jobs only when analysis latency and throughput require them. Pin dependencies through lockfiles and run CI checks before merge.
