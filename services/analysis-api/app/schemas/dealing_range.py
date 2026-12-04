from decimal import Decimal
from typing import Literal

from pydantic import BaseModel, ConfigDict, Field, model_validator

from app.domain.dealing_range import PriceZone


class DealingRangeRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")

    range_high: Decimal = Field(gt=0, description="Validated structural dealing-range high")
    range_low: Decimal = Field(gt=0, description="Validated structural dealing-range low")
    current_price: Decimal = Field(gt=0)
    equilibrium_tolerance_pct: Decimal = Field(default=Decimal("0.25"), ge=0, le=5)

    @model_validator(mode="after")
    def validate_range(self) -> "DealingRangeRequest":
        if self.range_high <= self.range_low:
            raise ValueError("range_high must be greater than range_low")
        return self


class DealingRangeResponse(BaseModel):
    range_high: Decimal
    range_low: Decimal
    range_size: Decimal
    equilibrium: Decimal
    current_price: Decimal
    in_range: bool
    position_percent: Decimal | None
    zone: PriceZone
    tolerance_percentage_points: Decimal
    note: str | None = None
    calculation_version: Literal["1.0"] = "1.0"
