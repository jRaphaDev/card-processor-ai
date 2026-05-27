#!/usr/bin/env bash
# Generate TypeScript API client from OpenAPI spec
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
FRONTEND_DIR="$PROJECT_ROOT/frontend"

echo "Generating TypeScript API client from OpenAPI specs..."

# Requires: npx @openapitools/openapi-generator-cli
npx @openapitools/openapi-generator-cli generate \
  -i "$PROJECT_ROOT/specs/apis/authorization-api.yaml" \
  -g typescript-fetch \
  -o "$FRONTEND_DIR/src/shared/api/generated" \
  --additional-properties=supportsES6=true,typescriptThreePlus=true

echo "API client generated at: frontend/src/shared/api/generated/"
