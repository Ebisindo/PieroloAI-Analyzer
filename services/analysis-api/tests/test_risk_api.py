from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def test_risk_reward_endpoint_calculates_buy_ratio() -> None:
    response = client.post(
        "/v1/calculations/risk-reward",
        json={
            "direction": "BUY",
            "entry": "1.1000",
            "stop_loss": "1.0950",
            "take_profit": "1.1150",
        },
    )
    assert response.status_code == 200
    body = response.json()
    assert body["risk_distance"] == "0.0050"
    assert body["reward_distance"] == "0.0150"
    assert body["risk_reward"] == "3"


def test_risk_reward_endpoint_rejects_invalid_sell_stop() -> None:
    response = client.post(
        "/v1/calculations/risk-reward",
        json={
            "direction": "SELL",
            "entry": "1.1000",
            "stop_loss": "1.0950",
            "take_profit": "1.0800",
        },
    )
    assert response.status_code == 422
