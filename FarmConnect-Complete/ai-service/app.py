import os
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

import httpx
import pandas as pd
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from sklearn.linear_model import LinearRegression

BASE_DIR = Path(__file__).resolve().parent
DATA_FILE = BASE_DIR / "data" / "crop_prices.csv"

# Optional official data.gov.in AGMARKNET API configuration
DATA_GOV_API_KEY = os.getenv("DATA_GOV_API_KEY", "").strip()
DATA_GOV_RESOURCE_ID = os.getenv(
    "DATA_GOV_RESOURCE_ID", "9ef84268-d588-465a-a308-a864a43d0070"
).strip()
DATA_GOV_BASE_URL = f"https://api.data.gov.in/resource/{DATA_GOV_RESOURCE_ID}"

# data.gov.in can be slow; allow override with DATA_GOV_TIMEOUT (seconds)
try:
    DATA_GOV_TIMEOUT = float(os.getenv("DATA_GOV_TIMEOUT", "30"))
except ValueError:
    DATA_GOV_TIMEOUT = 30.0
LIVE_RETRIES = 2  # total attempts per request on timeout/network error

# Map FarmConnect crop names (lower-case) to AGMARKNET commodity names.
# Several candidates can be listed; the first one that returns records is used.
CROP_TO_AGMARKNET: dict[str, list[str]] = {
    "tomato": ["Tomato"],
    "onion": ["Onion"],
    "potato": ["Potato"],
    "carrot": ["Carrot"],
    "rice": ["Rice"],
    "cabbage": ["Cabbage"],
    "banana": ["Banana"],
    "mango": ["Mango"],
    "wheat": ["Wheat"],
    "maize": ["Maize"],
    "beans": ["Beans"],
    "chilli": ["Dry Chillies", "Green Chilli", "Chilli Red"],
}

app = FastAPI(title="FarmConnect Crop Price Prediction API", version="1.2.0")


class PredictionRequest(BaseModel):
    cropName: str = Field(min_length=1, max_length=80)
    state: str | None = Field(default=None, max_length=80)
    market: str | None = Field(default=None, max_length=120)


def load_prices() -> pd.DataFrame:
    if not DATA_FILE.exists():
        raise RuntimeError(f"Historical dataset not found: {DATA_FILE}")
    frame = pd.read_csv(DATA_FILE)
    required = {"crop_name", "observed_on", "price_per_kg"}
    if not required.issubset(frame.columns):
        raise RuntimeError("Dataset must contain crop_name, observed_on and price_per_kg columns")
    frame["observed_on"] = pd.to_datetime(frame["observed_on"], errors="coerce")
    frame["price_per_kg"] = pd.to_numeric(frame["price_per_kg"], errors="coerce")
    frame = frame.dropna(subset=["crop_name", "observed_on", "price_per_kg"])
    return frame.sort_values("observed_on")


def _parse_arrival_date(raw_date: Any) -> str:
    if not raw_date:
        return datetime.now(timezone.utc).date().isoformat()
    text = str(raw_date).strip()
    for fmt in ("%d/%m/%Y", "%Y-%m-%d", "%d-%m-%Y"):
        try:
            return datetime.strptime(text, fmt).date().isoformat()
        except ValueError:
            continue
    return datetime.now(timezone.utc).date().isoformat()


def _fallback(message: str) -> dict[str, Any]:
    return {
        "available": False,
        "mode": "HISTORICAL_FALLBACK",
        "statusMessage": message,
        "records": [],
    }


def _query_agmarknet(
    client: httpx.Client, commodity: str, state: str | None, market: str | None
) -> list[dict[str, Any]]:
    """One call to data.gov.in, retried on timeout/network errors. Raises on final failure."""
    params: dict[str, Any] = {
        "api-key": DATA_GOV_API_KEY,
        "format": "json",
        "limit": 50,
        "filters[commodity]": commodity,
    }
    if state and state.strip():
        params["filters[state]"] = state.strip()
    if market and market.strip():
        params["filters[market]"] = market.strip()

    last_exc: Exception | None = None
    for _ in range(LIVE_RETRIES):
        try:
            resp = client.get(DATA_GOV_BASE_URL, params=params)
            resp.raise_for_status()
            return resp.json().get("records") or []
        except (httpx.TimeoutException, httpx.TransportError) as exc:
            last_exc = exc  # retry
        except httpx.HTTPStatusError:
            raise  # bad key / bad request: retrying will not help
    assert last_exc is not None
    raise last_exc


def fetch_live_agmarknet_prices(
    crop_name: str, state: str | None = None, market: str | None = None
) -> dict[str, Any]:
    """
    Fetches live daily mandi records from data.gov.in (AGMARKNET) when DATA_GOV_API_KEY is set.
    Converts Rs/Quintal (100 kg) to Rs/kg so units match FarmConnect listings.
    Falls back cleanly if API key is missing, network fails, or no records are returned.
    If the chosen state has no arrivals, it retries across all of India and says so.
    """
    name = crop_name.strip()
    candidates = CROP_TO_AGMARKNET.get(name.casefold(), [name])
    if not DATA_GOV_API_KEY:
        return _fallback(
            "Live AGMARKNET feed not configured (set DATA_GOV_API_KEY for live mandi sync); "
            "using historical dataset."
        )

    raw_records: list[dict[str, Any]] = []
    commodity = candidates[0]
    widened = False
    try:
        with httpx.Client(
            timeout=httpx.Timeout(DATA_GOV_TIMEOUT, connect=10.0),
            headers={"User-Agent": "FarmConnect/1.2", "Accept": "application/json"},
        ) as client:
            for commodity in candidates:
                raw_records = _query_agmarknet(client, commodity, state, market)
                if raw_records:
                    break
            # Nothing for that state/market: widen to all India
            if not raw_records and ((state and state.strip()) or (market and market.strip())):
                for commodity in candidates:
                    raw_records = _query_agmarknet(client, commodity, None, None)
                    if raw_records:
                        widened = True
                        break
    except httpx.HTTPStatusError as exc:
        code = exc.response.status_code
        hint = " (check that your API key is valid)" if code in (401, 403) else ""
        return _fallback(f"Live AGMARKNET API returned HTTP {code}{hint}; using historical dataset.")
    except Exception as exc:
        return _fallback(
            f"Live AGMARKNET API unreachable ({type(exc).__name__}); using historical dataset."
        )

    cleaned: list[dict[str, Any]] = []
    for r in raw_records:
        try:
            min_q = float(r.get("min_price") or 0)
            max_q = float(r.get("max_price") or 0)
            modal_q = float(r.get("modal_price") or 0)
        except (TypeError, ValueError):
            continue
        if modal_q <= 0 or (min_q > 0 and max_q > 0 and min_q > max_q):
            continue
        cleaned.append(
            {
                "market": str(r.get("market") or "Unknown Mandi").strip(),
                "district": str(r.get("district") or "").strip(),
                "state": str(r.get("state") or "").strip(),
                "variety": str(r.get("variety") or "FAQ").strip(),
                "arrivalDate": _parse_arrival_date(r.get("arrival_date")),
                "minPricePerKg": round(min_q / 100.0, 2),
                "modalPricePerKg": round(modal_q / 100.0, 2),
                "maxPricePerKg": round(max_q / 100.0, 2),
            }
        )

    if not cleaned:
        return _fallback(
            f"No live mandi arrivals reported today for {commodity}; using historical dataset."
        )

    # Deduplicate by (market, arrivalDate, variety)
    seen = set()
    unique_records = []
    for item in cleaned:
        key = (item["market"], item["arrivalDate"], item["variety"])
        if key not in seen:
            seen.add(key)
            unique_records.append(item)

    avg_modal = round(
        sum(x["modalPricePerKg"] for x in unique_records) / len(unique_records), 2
    )
    message = (
        f"Live mandi rates fetched from AGMARKNET (data.gov.in) across "
        f"{len(unique_records)} market entries."
    )
    if widened:
        message = (
            f"No arrivals found for the selected state/market; showing all-India rates. {message}"
        )
    return {
        "available": True,
        "mode": "LIVE_AGMARKNET",
        "statusMessage": message,
        "averageModalPricePerKg": avg_modal,
        "latestArrivalDate": max(x["arrivalDate"] for x in unique_records),
        "records": unique_records[:8],
    }


@app.get("/health")
def health() -> dict[str, Any]:
    return {
        "status": "ok",
        "service": "farmconnect-ai",
        "liveFeedConfigured": bool(DATA_GOV_API_KEY),
    }


@app.get("/crops")
def crops() -> list[str]:
    try:
        frame = load_prices()
    except Exception as exc:
        raise HTTPException(status_code=500, detail=str(exc)) from exc
    return sorted(frame["crop_name"].dropna().astype(str).unique().tolist())


@app.post("/predict")
def predict(request: PredictionRequest) -> dict[str, Any]:
    try:
        frame = load_prices()
    except Exception as exc:
        raise HTTPException(status_code=500, detail=str(exc)) from exc

    selected = frame[
        frame["crop_name"].str.casefold() == request.cropName.strip().casefold()
    ].copy()
    if selected.empty:
        raise HTTPException(
            status_code=404, detail=f"No historical price data for crop: {request.cropName}"
        )

    live_feed = fetch_live_agmarknet_prices(
        request.cropName, state=request.state, market=request.market
    )

    selected = selected.sort_values("observed_on").reset_index(drop=True)

    # If live AGMARKNET average modal price is available, append it as the latest observation for forecasting
    if live_feed["available"] and live_feed.get("averageModalPricePerKg"):
        latest_dt = pd.to_datetime(live_feed["latestArrivalDate"])
        if latest_dt > selected.iloc[-1]["observed_on"]:
            new_row = pd.DataFrame(
                [
                    {
                        "crop_name": selected.iloc[0]["crop_name"],
                        "market_name": "AGMARKNET Live Average",
                        "market_location": request.state or "India",
                        "price_per_kg": live_feed["averageModalPricePerKg"],
                        "observed_on": latest_dt,
                        "source": "AGMARKNET Live Feed",
                    }
                ]
            )
            selected = pd.concat([selected, new_row], ignore_index=True)

    if len(selected) < 2:
        raise HTTPException(
            status_code=422, detail="At least two historical price records are required"
        )

    selected["time_index"] = range(len(selected))
    model = LinearRegression()
    model.fit(selected[["time_index"]], selected["price_per_kg"])
    predicted = float(model.predict(pd.DataFrame({"time_index": [len(selected)]}))[0])
    predicted = max(0.0, predicted)

    last_historical_price = round(float(selected.iloc[-1]["price_per_kg"]), 2)
    live_modal = (
        live_feed["averageModalPricePerKg"]
        if live_feed["available"]
        else last_historical_price
    )

    if live_feed["available"]:
        source = "AGMARKNET Live Mandi Feed (data.gov.in)"
    elif DATA_GOV_API_KEY:
        source = "Historical market dataset (live feed unavailable right now)"
    else:
        source = "Historical market dataset (configure DATA_GOV_API_KEY for live mandi rates)"

    return {
        "cropName": str(selected.iloc[0]["crop_name"]),
        "currentPrice": last_historical_price,
        "liveModalPrice": live_modal,
        "predictedPrice": round(predicted, 2),
        "method": "Linear Regression on historical + live market prices"
        if live_feed["available"]
        else "Linear Regression on historical dataset",
        "dataPoints": int(len(selected)),
        "lastObservedOn": selected.iloc[-1]["observed_on"].date().isoformat(),
        "source": source,
        "liveData": live_feed,
        "disclaimer": "An estimate only, not a guaranteed market price",
    }