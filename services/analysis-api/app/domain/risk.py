from dataclasses import dataclass
from decimal import Decimal
from enum import StrEnum


class TradeDirection(StrEnum):
    BUY = "BUY"
    SELL = "SELL"


@dataclass(frozen=True, slots=True)
class RiskRewardResult:
    direction: TradeDirection
    entry: Decimal
    stop_loss: Decimal
    take_profit: Decimal
    risk_distance: Decimal
    reward_distance: Decimal
    risk_reward: Decimal


def calculate_risk_reward(
    *, direction: TradeDirection, entry: Decimal, stop_loss: Decimal, take_profit: Decimal
) -> RiskRewardResult:
    entry, stop_loss, take_profit = map(lambda value: Decimal(str(value)), (entry, stop_loss, take_profit))
    if not all(value.is_finite() for value in (entry, stop_loss, take_profit)):
        raise ValueError("Entry, stop-loss and take-profit must be finite numbers.")
    if entry <= 0 or stop_loss <= 0 or take_profit <= 0:
        raise ValueError("Entry, stop-loss and take-profit must be positive.")

    if direction == TradeDirection.BUY:
        risk = entry - stop_loss
        reward = take_profit - entry
    else:
        risk = stop_loss - entry
        reward = entry - take_profit

    if risk <= 0:
        raise ValueError("Stop-loss must be beyond entry in the loss direction.")
    if reward <= 0:
        raise ValueError("Take-profit must be beyond entry in the profit direction.")

    return RiskRewardResult(
        direction=direction,
        entry=entry,
        stop_loss=stop_loss,
        take_profit=take_profit,
        risk_distance=risk,
        reward_distance=reward,
        risk_reward=reward / risk,
    )
