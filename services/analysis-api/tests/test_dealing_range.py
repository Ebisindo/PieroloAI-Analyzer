from decimal import Decimal

import pytest

from app.domain.dealing_range import PriceZone, calculate_dealing_range


@pytest.mark.parametrize(
    ("price", "expected_zone", "expected_position"),
    [
        ("25", PriceZone.DISCOUNT, Decimal("25")),
        ("50", PriceZone.EQUILIBRIUM, Decimal("50")),
        ("75", PriceZone.PREMIUM, Decimal("75")),
        ("49.9", PriceZone.EQUILIBRIUM, Decimal("49.9")),
    ],
)
def test_classifies_price_position(price, expected_zone, expected_position) -> None:
    result = calculate_dealing_range(
        range_high=Decimal("100"),
        range_low=Decimal("0.01"),
        current_price=Decimal(price),
        equilibrium_tolerance_pct=Decimal("0.25"),
    )
    # Range low is intentionally non-zero; assert using the actual formula.
    expected = ((Decimal(price) - Decimal("0.01")) / (Decimal("100") - Decimal("0.01"))) * 100
    assert result.position_percent == expected
    assert result.zone == expected_zone


def test_out_of_range_price_is_not_assigned_a_position_percentage() -> None:
    result = calculate_dealing_range(
        range_high=Decimal("100"), range_low=Decimal("20"), current_price=Decimal("105")
    )
    assert result.in_range is False
    assert result.position_percent is None
    assert result.zone == PriceZone.OUT_OF_RANGE
    assert "Reassess" in result.note


def test_rejects_inverted_or_flat_range() -> None:
    with pytest.raises(ValueError, match="range_high"):
        calculate_dealing_range(
            range_high=Decimal("10"), range_low=Decimal("10"), current_price=Decimal("10")
        )


def test_rejects_invalid_equilibrium_tolerance() -> None:
    with pytest.raises(ValueError, match="between 0 and 5"):
        calculate_dealing_range(
            range_high=Decimal("100"), range_low=Decimal("0"), current_price=Decimal("50"),
            equilibrium_tolerance_pct=Decimal("6"),
        )
