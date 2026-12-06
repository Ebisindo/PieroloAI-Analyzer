from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def test_dealing_range_endpoint_returns_discount_position() -> None:
    response = client.post(
        "/v1/calculations/dealing-range",
        json={
            "range_high": "200",
            "range_low": "100",
            "current_price": "125",
        },
    )
    assert response.status_code == 200
    body = response.json()
    assert body["range_size"] == "100"
    assert body["equilibrium"] == "150"
    assert body["position_percent"] == "25.00"
    assert body["zone"] == "DISCOUNT"
    assert body["in_range"] is True


def test_dealing_range_endpoint_flags_out_of_range_price() -> None:
    response = client.post(
        "/v1/calculations/dealing-range",
        json={
            "range_high": "200",
            "range_low": "100",
            "current_price": "205",
        },
    )
    assert response.status_code == 200
    body = response.json()
    assert body["in_range"] is False
    assert body["position_percent"] is None
    assert body["zone"] == "OUT_OF_RANGE"


def test_dealing_range_endpoint_rejects_invalid_range() -> None:
    response = client.post(
        "/v1/calculations/dealing-range",
        json={
            "range_high": "100",
            "range_low": "100",
            "current_price": "100",
        },
    )
    assert response.status_code == 422
