from dataclasses import asdict

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware

from app.domain.dealing_range import calculate_dealing_range
from app.domain.risk import calculate_risk_reward
from app.schemas.dealing_range import DealingRangeRequest, DealingRangeResponse
from app.schemas.risk import RiskRewardRequest, RiskRewardResponse

app = FastAPI(
    title="PieroloAI Analysis API",
    version="0.1.0",
    description="Evidence-first multi-timeframe chart analysis service.",
)

# Restrict origins through environment configuration before public deployment.
app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:3000"],
    allow_credentials=True,
    allow_methods=["GET", "POST"],
    allow_headers=["Content-Type", "Authorization"],
)


@app.get("/health", tags=["operations"])
async def health() -> dict[str, str]:
    return {"status": "ok", "service": "pieroloai-analysis-api", "version": "0.1.0"}


@app.post(
    "/v1/calculations/dealing-range",
    response_model=DealingRangeResponse,
    tags=["calculations"],
    summary="Calculate a validated dealing-range position",
)
async def calculate_range(payload: DealingRangeRequest) -> DealingRangeResponse:
    """Calculate Premium / Equilibrium / Discount from supplied structural bounds.

    Swing-point selection is deliberately outside this endpoint. The caller
    must supply range bounds established from chart evidence.
    """
    try:
        result = calculate_dealing_range(
            range_high=payload.range_high,
            range_low=payload.range_low,
            current_price=payload.current_price,
            equilibrium_tolerance_pct=payload.equilibrium_tolerance_pct,
        )
    except ValueError as exc:
        raise HTTPException(status_code=422, detail=str(exc)) from exc
    return DealingRangeResponse(**asdict(result))


@app.post(
    "/v1/calculations/risk-reward",
    response_model=RiskRewardResponse,
    tags=["calculations"],
    summary="Validate directional stop-loss and take-profit geometry",
)
async def calculate_risk(payload: RiskRewardRequest) -> RiskRewardResponse:
    try:
        result = calculate_risk_reward(
            direction=payload.direction,
            entry=payload.entry,
            stop_loss=payload.stop_loss,
            take_profit=payload.take_profit,
        )
    except ValueError as exc:
        raise HTTPException(status_code=422, detail=str(exc)) from exc
    return RiskRewardResponse(**asdict(result))


@app.get("/", include_in_schema=False)
async def root() -> dict[str, str]:
    return {"service": "PieroloAI Analysis API", "docs": "/docs"}
