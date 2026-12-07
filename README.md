# PieroloAI Analyzer (Android)

Institutional SMC/ICT four-timeframe Forex chart intelligence Android application built with Kotlin, Jetpack Compose, Material 3, and Room.

## Overview

PieroloAI Analyzer evaluates D1, H4, H1, and M15 chart screenshots (with optional M5 precision refinement) as one connected market context while keeping AI interpretation strictly separated from deterministic dealing-range math, Risk Manager limits, and execution governance.

## Key Capabilities

- **Four-Timeframe Evidence Deck (`D1` / `H4` / `H1` / `M15` + optional `M5`)**: Zero-permission Android Photo Picker (`PickVisualMedia`) with untrusted image validation (MIME type, 20 MB ceiling, minimum 320×200 dimensions, and chart aspect ratio) plus per-timeframe provenance and uncertainty tracking.
- **Deterministic Risk & Range Lab**: Real-time Fibonacci dealing range calculations (Equilibrium 50% with configurable tolerance band, 61.8% / 79% Premium OTE, 38.2% / 21% Discount OTE, position percentage), Risk-to-Reward, estimated lot sizing, and Risk Manager caps under `ANALYSIS_ONLY` operating mode.
- **Execution Rule Audit**: Enforces 4-TF evidence completeness (H1 is mandatory), independent provenance, D1+H4 alignment, H1 transition, Premium/Discount discipline (non-signal gate), M15 confirmation, and Risk Manager policy limits before outputting `BUY`, `SELL`, `WAIT`, `NO TRADE`, or `INSUFFICIENT EVIDENCE`.
- **AI Interpretation Abstraction (`AiRepository`)**: Routed through a single repository interface, currently backed by `SampleAiRepository` (clearly labeled sample responses) until Firebase AI Logic is enabled.
- **Local Archive & Governance (`Room`)**: Persists completed 4-timeframe analysis audits locally on device and documents the target SaaS tiers, Broker/IB governance boundaries, and `ANALYSIS_ONLY` safety posture.

## Verification

- `gradle :app:testDebugUnitTest` passes unit tests covering dealing range classification, equilibrium tolerance, mandatory H1 enforcement, non-signal P/D discipline, and Risk Manager policy caps.
- `compile_applet` builds the debug APK cleanly.

## Disclaimer

PieroloAI Analyzer is an analytical and educational tool, not a broker, investment adviser, or automated execution service. Outputs are uncertain interpretations of chart evidence, not guarantees of market outcomes. Risk controls cannot eliminate slippage, gaps, or market losses. Users remain responsible for independent verification and trading decisions.
