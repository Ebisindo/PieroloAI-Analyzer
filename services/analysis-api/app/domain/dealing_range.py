from dataclasses import dataclass
from decimal import Decimal
from enum import StrEnum


class PriceZone(StrEnum):
    PREMIUM = "PREMIUM"
    EQUILIBRIUM = "EQUILIBRIUM"
    DISCOUNT = "DISCOUNT"
    OUT_OF_RANGE = "OUT_OF_RANGE"


@dataclass(frozen=True, slots=True)
class DealingRangeResult:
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


def calculate_dealing_range(
    *,
    range_high: Decimal,
    range_low: Decimal,
    current_price: Decimal,
    equilibrium_tolerance_pct: Decimal = Decimal("0.25"),
) -> DealingRangeResult:
    """Calculate position in a structurally validated range.

    The caller is responsible for supplying swing points validated from chart
    evidence. This function deliberately does not infer or select swing points.
    Prices outside the range are not assigned Premium/Discount percentages.
    """
    high = Decimal(str(range_high))
    low = Decimal(str(range_low))
    price = Decimal(str(current_price))
    tolerance = Decimal(str(equilibrium_tolerance_pct))

    if not all(value.is_finite() for value in (high, low, price, tolerance)):
        raise ValueError("All dealing-range inputs must be finite numbers.")
    if high <= low:
        raise ValueError("range_high must be greater than range_low.")
    if tolerance < 0 or tolerance > 5:
        raise ValueError("equilibrium_tolerance_pct must be between 0 and 5.")

    size = high - low
    equilibrium = (high + low) / Decimal("2")
    in_range = low <= price <= high

    if not in_range:
        return DealingRangeResult(
            range_high=high,
            range_low=low,
            range_size=size,
            equilibrium=equilibrium,
            current_price=price,
            in_range=False,
            position_percent=None,
            zone=PriceZone.OUT_OF_RANGE,
            tolerance_percentage_points=tolerance,
            note="Current price is outside the supplied dealing range. Reassess the structural range; no Premium/Discount percentage is assigned.",
        )

    position = ((price - low) / size) * Decimal("100")
    distance_from_equilibrium = abs(position - Decimal("50"))

    if distance_from_equilibrium <= tolerance:
        zone = PriceZone.EQUILIBRIUM
    elif position > Decimal("50"):
        zone = PriceZone.PREMIUM
    else:
        zone = PriceZone.DISCOUNT

    return DealingRangeResult(
        range_high=high,
        range_low=low,
        range_size=size,
        equilibrium=equilibrium,
        current_price=price,
        in_range=True,
        position_percent=position,
        zone=zone,
        tolerance_percentage_points=tolerance,
    )
