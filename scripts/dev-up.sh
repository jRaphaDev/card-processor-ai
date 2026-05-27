#!/usr/bin/env bash
# Start local development infrastructure
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

echo "Starting local infrastructure (Postgres, Kafka/Redpanda, Redis)..."
docker compose -f "$PROJECT_ROOT/docker-compose.yml" up -d

echo "Waiting for services to be healthy..."
docker compose -f "$PROJECT_ROOT/docker-compose.yml" ps

echo ""
echo "Infrastructure is up!"
echo "  PostgreSQL: localhost:5432 (cardprocessor/cardprocessor_dev)"
echo "  Kafka:      localhost:19092"
echo "  Redis:      localhost:6379"
echo ""
echo "To start Quarkus in dev mode:"
echo "  cd backend && mvn quarkus:dev -pl platform-app"
