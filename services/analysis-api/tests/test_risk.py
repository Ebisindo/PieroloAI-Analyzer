from decimal import Decimal

import pytest

from app.domain.risk import TradeDirection, calculate_risk_reward


def test_calculates_buy_risk_reward() -> None:
    result = calculate_risk_reward(
        direction=TradeDirection.BUY,
        entry=Decimal("100"),
        stop_loss=Decimal("95"),
        take_profit=Decimal("115"),
    )
    assert result.risk_distance == Decimal("5")
    assert result.reward_distance == Decimal("15")
    assert result.risk_reward == Decimal("3")


def test_calculates_sell_risk_reward() -> None:
    result = calculate_risk_reward(
        direction=TradeDirection.SELL,
        entry=Decimal("100"),
        stop_loss=Decimal("105"),
        take_profit=Decimal("90"),
    )
    assert result.risk_reward == Decimal("2")


def test_rejects_stop_loss_on_wrong_side() -> None:
    with pytest.raises(ValueError, match="Stop-loss"):
        calculate_risk_reward(
            direction=TradeDirection.BUY,
            entry=Decimal("100"),
            stop_loss=Decimal("105"),
            take_profit=Decimal("110"),
        )
