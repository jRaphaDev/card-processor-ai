#!/usr/bin/env bash
# Stop local development infrastructure
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

echo "Stopping local infrastructure..."
docker compose -f "$PROJECT_ROOT/docker-compose.yml" down

echo "Infrastructure stopped."
