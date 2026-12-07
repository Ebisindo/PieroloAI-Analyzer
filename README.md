# PieroloAI Analyzer

Institutional SMC/ICT multi-timeframe Forex chart analysis platform.

## Product objective

Analyze D1, H4, H1 and M15 chart screenshots as one connected market context. The four primary timeframes are D1, H4, H1 and M15; H1 is a first-class input, not an optional add-on. The engine prioritizes evidence-backed market structure, liquidity, dealing ranges, Premium/Discount positioning, Lower High / Higher Low confirmation, and disciplined BUY / SELL / WAIT / NO TRADE decisions.

## Current status

Repository foundation is being established. See docs/PRODUCT_SPEC.md, docs/ARCHITECTURE.md, docs/ARCHITECTURE_BLUEPRINT.md, and docs/ROADMAP.md for the product, architecture, mechanism directory and engineering direction.

## Core principles

- No fabricated prices, structure, liquidity events, or live-market claims.
- Deterministic calculations for dealing ranges, equilibrium, position percentages, risk, and reward.
- AI interpretation must be separated from validated calculations and execution rules.
- No trade is a valid and preferred outcome when evidence is insufficient.
- Uploaded chart images are treated as untrusted input and validated before processing.

## Planned stack

- Web: Next.js, React, TypeScript, Tailwind CSS.
- API / analysis services: Python, FastAPI, Pydantic.
- Data: PostgreSQL, Prisma (web application data layer).
- Testing: Vitest, Pytest, Playwright.

Technology versions and deployment choices will be finalized in implementation pull requests.

## Disclaimer

PieroloAI Analyzer is an analytical and educational tool, not a broker, investment adviser, or automated execution service. Outputs are uncertain interpretations of chart evidence, not guarantees of market outcomes. Users remain responsible for independent verification and trading decisions.
