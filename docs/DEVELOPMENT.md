# Local Development

## Prerequisites

- Node.js 22 or compatible LTS release
- pnpm 10
- Python 3.11+

## Web application

From the repository root:

```bash
corepack enable
pnpm install
pnpm dev
```

Open http://localhost:3000.

## Analysis API

```bash
cd services/analysis-api
python -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
uvicorn app.main:app --reload --host 127.0.0.1 --port 8000
```

Health check: http://127.0.0.1:8000/health
Interactive API documentation: http://127.0.0.1:8000/docs

## Verification

From repository root:

```bash
pnpm --filter @pierolo/web lint
pnpm --filter @pierolo/web typecheck
pnpm --filter @pierolo/web build
```

For the API:

```bash
cd services/analysis-api
pytest -q
```

The initial dashboard is a visual scaffold only. Uploading images, calling AI models and generating trade decisions are not implemented in this foundation milestone.
