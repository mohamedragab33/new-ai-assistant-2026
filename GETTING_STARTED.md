# Getting Started with Bitcoin AI Prediction System

## 🚀 Quick Start Guide

This guide will help you get the Bitcoin AI Price Prediction System up and running.

### Prerequisites

- Docker Desktop installed and running
- 8GB RAM minimum (16GB recommended)
- 20GB free disk space
- Internet connection (for data fetching)

### Step 1: Clone or Navigate to Project

```bash
cd /Users/mohamed.elkazzaz/bitcoin-ai-prediction
```

### Step 2: Configure Environment

```bash
# Copy the example environment file
cp .env.example .env

# Edit .env and add your API keys (optional for basic functionality)
nano .env
```

**Important**: Change these values in `.env`:
- `POSTGRES_PASSWORD` - Set a strong password
- `BINANCE_API_KEY` - (Optional) For live data
- `BINANCE_SECRET_KEY` - (Optional) For live data

### Step 3: Start All Services

```bash
# Make sure you're in the project root
cd /Users/mohamed.elkazzaz/bitcoin-ai-prediction

# Start all services with Docker Compose
docker-compose up -d

# Wait 2-3 minutes for all services to start
docker-compose logs -f
```

### Step 4: Verify Services are Running

```bash
# Check service status
docker-compose ps

# Test backend API
curl http://localhost:8080/api/v1/health

# Test Python ML API
curl http://localhost:5000/health
```

### Step 5: Access the Application

Open your browser and navigate to:

- **Frontend Dashboard**: http://localhost:3000
- **Backend API Docs**: http://localhost:8080/swagger-ui.html
- **Grafana Monitoring**: http://localhost:3001 (admin/admin)
- **Prometheus**: http://localhost:9090

### Step 6: Initial Data Population

The system will automatically fetch Bitcoin price data. To manually trigger:

```bash
# Fetch historical data
curl -X GET "http://localhost:8080/api/v1/data/historical?limit=200"

# Generate a prediction
curl -X POST "http://localhost:8080/api/v1/predictions/generate" \
  -H "Content-Type: application/json" \
  -d '{"symbol":"BTCUSDT","horizon":"1h"}'
```

## 📊 Using the Dashboard

1. Open http://localhost:3000
2. View real-time Bitcoin price
3. See AI predictions for next hour
4. Monitor confidence scores
5. View historical price charts

## 🔧 Troubleshooting

### Services Won't Start

```bash
# Stop all services
docker-compose down

# Remove volumes and start fresh
docker-compose down -v
docker-compose up -d
```

### Database Connection Issues

```bash
# Check PostgreSQL logs
docker-compose logs postgres

# Restart PostgreSQL
docker-compose restart postgres
```

### Python API Not Responding

```bash
# Check Python API logs
docker-compose logs python-api

# Restart Python API
docker-compose restart python-api
```

### Frontend Not Loading

```bash
# Check frontend logs
docker-compose logs frontend

# Rebuild frontend
docker-compose up -d --build frontend
```

## 📝 Common Commands

```bash
# View logs for all services
docker-compose logs -f

# View logs for specific service
docker-compose logs -f backend

# Restart a service
docker-compose restart backend

# Stop all services
docker-compose down

# Stop and remove all data
docker-compose down -v

# Rebuild and restart
docker-compose up -d --build
```

## 🎯 Next Steps

1. **Train ML Models**: The system uses basic models initially. Train custom models:
   ```bash
   cd ai-model
   python training/train_lstm.py
   ```

2. **Configure Monitoring**: Access Grafana at http://localhost:3001
   - Default login: admin/admin
   - Add Bitcoin prediction dashboards
   - Set up alerts

3. **Customize Settings**: Edit `application.yml` for backend configuration

4. **Add More Features**: Extend the system with:
   - Multiple cryptocurrency support
   - Trading signals
   - Sentiment analysis
   - Custom indicators

## 🆘 Getting Help

- Check logs: `docker-compose logs -f`
- View service health: http://localhost:8080/actuator/health
- Check database: `docker exec -it bitcoin-postgres psql -U bitcoin_user -d bitcoin_db`

## 🔐 Security Notes

- Change default passwords in `.env`
- Use strong passwords for production
- Enable HTTPS in production
- Implement rate limiting for APIs
- Regular security updates

---

**Enjoy your Bitcoin AI Prediction System!** 🚀📈
