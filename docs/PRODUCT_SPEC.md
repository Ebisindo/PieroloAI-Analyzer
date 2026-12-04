# PieroloAI Analyzer — Product Specification

## Product purpose

PieroloAI Analyzer converts three user-supplied chart screenshots (D1, H4 and M15 for one instrument) into a structured, evidence-backed institutional SMC/ICT analysis. It is a decision-support product, not a signal vending machine or broker execution system.

## Primary workflow

1. Create an analysis and identify the instrument.
2. Upload one D1, one H4 and one M15 screenshot.
3. Validate file type, dimensions, timeframe labels, symbol consistency and visible price context.
4. Extract chart observations with provenance and confidence labels.
5. Establish structurally meaningful dealing ranges independently on D1 and H4.
6. Calculate equilibrium and price position using deterministic functions.
7. Evaluate liquidity, structure, POIs and retracement models.
8. Validate M15 confirmation against the higher-timeframe narrative.
9. Produce exactly one primary decision: BUY SETUP, SELL SETUP, WAIT or NO TRADE.
10. Present evidence, uncertainty, invalidation and risk parameters.

## Required analytical outputs

- Instrument, screenshot timeframe, visible price and data limitations.
- Daily, H4 and M15 directional context.
- D1 and H4 range high, range low, range size, equilibrium and position percentage.
- Premium / Equilibrium / Discount classification.
- HH, HL, LH, LL, BOS, CHoCH/MSS and displacement observations.
- BSL, SSL, internal and external liquidity, with taken/untouched status.
- Order Blocks, Fair Value Gaps and other POIs with evidence and invalidation.
- Draw on Liquidity hypothesis and alternative scenario.
- Entry zone, stop, targets and R-multiple only when chart evidence supports them.
- Confidence as evidence completeness/quality, never as a claimed win probability.

## Premium / Discount calculation contract

For a validated range with high RH and low RL where RH > RL:

- Range size = RH - RL
- Equilibrium = (RH + RL) / 2
- Position percentage = ((price - RL) / (RH - RL)) * 100
- Below 50% is Discount; above 50% is Premium; exactly 50% is Equilibrium within configured tolerance.

The range must be defined from structurally meaningful swing points. The calculation service must not choose swing points to force a preferred trade. If price is outside the range, flag it and require range reassessment. D1 and H4 ranges remain independent.

## Directional models

### Bearish

A bearish context may qualify when price retraces into a validated Premium POI, forms a meaningful Lower High, and M15 confirms bearish order-flow change through displacement and MSS/CHoCH. An FVG retracement can refine entry but is not mandatory if another validated execution POI exists. A liquidity sweep is optional and must never be reported as completed unless visible evidence supports it.

### Bullish

A bullish context may qualify when price retraces into a validated Discount POI, forms a meaningful Higher Low, and M15 confirms bullish order-flow change through displacement and MSS/CHoCH. An FVG retracement can refine entry but is not mandatory if another validated execution POI exists. A liquidity sweep is optional and must never be reported as completed unless visible evidence supports it.

## Decision precedence

- BUY SETUP — CONFIRMATION ESTABLISHED
- SELL SETUP — CONFIRMATION ESTABLISHED
- WAIT — SETUP DEVELOPING
- NO TRADE — INSUFFICIENT OR CONFLICTING EVIDENCE

Only one primary decision is returned. Conflicting timeframes, missing screenshots, uncertain levels, invalid risk geometry or absent confirmation prevent an executable setup.

## Safety and integrity requirements

- Never claim live pricing unless a live market data integration is explicitly active and timestamped.
- Never fabricate exact price levels from unreadable screenshots.
- Preserve distinction between observed evidence, model interpretation and unverified hypothesis.
- Treat all uploaded files as untrusted; validate MIME type, actual file signature, size and image dimensions.
- Do not execute trades or connect to broker accounts in the initial product scope.
- Provide an educational / analytical disclaimer and encourage independent verification.
- Keep API keys server-side; never expose secrets in browser bundles or logs.

## MVP non-goals

- Broker order execution or copy trading.
- Guaranteed predictions or statistically unvalidated win-rate claims.
- Automatic news/fundamental analysis.
- Claims of institutional order flow from screenshots alone.
- Fully autonomous chart labeling without review or uncertainty disclosure.
