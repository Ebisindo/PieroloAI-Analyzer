from decimal import Decimal
from typing import Literal

from pydantic import BaseModel, ConfigDict, Field

from app.domain.risk import TradeDirection


class RiskRewardRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")

    direction: TradeDirection
    entry: Decimal = Field(gt=0)
    stop_loss: Decimal = Field(gt=0)
    take_profit: Decimal = Field(gt=0)


class RiskRewardResponse(BaseModel):
    direction: TradeDirection
    entry: Decimal
    stop_loss: Decimal
    take_profit: Decimal
    risk_distance: Decimal
    reward_distance: Decimal
    risk_reward: Decimal
    calculation_version: Literal["1.0"] = "1.0"
