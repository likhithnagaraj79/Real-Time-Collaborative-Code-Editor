#!/usr/bin/env bash
set -e

echo "Starting CollaCode development environment..."

# Start infrastructure (postgres + redis only)
docker compose up -d postgres redis

echo "Waiting for services to be healthy..."
docker compose wait postgres redis 2>/dev/null || sleep 10

echo "Infrastructure ready."
echo ""
echo "To start the backend:  cd backend && mvn spring-boot:run"
echo "To start the frontend: cd frontend && npm run dev"
echo ""
echo "Backend:   http://localhost:8080/api"
echo "Frontend:  http://localhost:3000"
echo "Redis:     localhost:6379"
echo "Postgres:  localhost:5432"
