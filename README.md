# new-ai-assistant-2026

A Bitcoin price prediction platform that combines a Spring Boot backend, Python ML services (LSTM + Prophet), and a React dashboard. The whole stack runs locally with one `docker-compose up`.

## Stack

| Layer         | Tech                                                  |
| ------------- | ----------------------------------------------------- |
| Frontend      | React 18, Recharts, Material-UI                       |
| Backend       | Java 17, Spring Boot 3.2, Spring Data JPA, Scheduler  |
| ML service    | Python 3.9+, TensorFlow/Keras, Prophet, Flask         |
| Data          | PostgreSQL 15, Redis 7                                |
| Monitoring    | Prometheus, Grafana                                   |
| Orchestration | Docker Compose                                        |

## Repository layout

```
backend/       Spring Boot API (REST endpoints, scheduling, persistence)
ai-model/      Python ML service (training, inference, Flask API)
frontend/      React dashboard
database/      Postgres init scripts and Redis config
monitoring/    Prometheus configuration
docker-compose.yml
.env.example
```

## Getting started

Prerequisites: Docker Desktop, ~8 GB RAM, ~20 GB free disk.

```bash
cp .env.example .env       # fill in API keys (Binance, etc.)
docker-compose up -d
docker-compose logs -f     # wait until services become healthy (~2–3 min)
```

Once running:

| Service     | URL                                   |
| ----------- | ------------------------------------- |
| Frontend    | http://localhost:3000                 |
| Backend API | http://localhost:8080                 |
| Swagger UI  | http://localhost:8080/swagger-ui.html |
| Grafana     | http://localhost:3001 (admin/admin)   |
| Prometheus  | http://localhost:9090                 |

See [GETTING_STARTED.md](./GETTING_STARTED.md) for a more detailed walkthrough.

## Running components individually

```bash
# Backend
cd backend && mvn spring-boot:run

# ML service
cd ai-model
python -m venv venv && source venv/bin/activate
pip install -r requirements.txt
python api/prediction_api.py

# Frontend
cd frontend && npm install && npm start
```

## Key endpoints

```http
GET  /api/v1/predictions/latest        # most recent prediction
POST /api/v1/predictions/generate      # generate a new prediction
GET  /api/v1/data/historical           # historical price data
GET  /api/v1/indicators/latest         # RSI, MACD, Bollinger Bands, …
```

Full reference: `http://localhost:8080/swagger-ui.html`.

## Data pipeline

Scheduled jobs in the backend drive the loop:

1. Hourly — fetch latest prices from exchanges.
2. +5 min — recompute technical indicators.
3. +10 min — generate new predictions via the ML service.
4. Weekly (Sun 02:00) — retrain models.

## Tests

```bash
cd backend && mvn test         # backend unit tests
cd backend && mvn verify       # + integration tests
cd ai-model && pytest tests/   # ML service tests
```

## Configuration

| File                                         | Purpose                    |
| -------------------------------------------- | -------------------------- |
| `.env`                                       | Secrets and runtime config |
| `backend/src/main/resources/application.yml` | Spring Boot configuration  |
| `ai-model/config.yaml`                       | Model hyperparameters      |
| `frontend/.env`                              | Frontend env vars          |
| `docker-compose.yml`                         | Container orchestration    |

## Troubleshooting

```bash
# Reset everything
docker-compose down -v && docker-compose up -d --build

# Inspect a single service
docker-compose logs -f backend
docker-compose restart python-api
```

## License

For educational use.
