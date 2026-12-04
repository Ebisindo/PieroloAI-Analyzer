from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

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


@app.get("/", include_in_schema=False)
async def root() -> dict[str, str]:
    return {"service": "PieroloAI Analysis API", "docs": "/docs"}
