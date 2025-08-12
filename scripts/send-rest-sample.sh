#!/usr/bin/env bash
set -euo pipefail
TOKEN=${TOKEN:-$(cat scripts/token.jwt 2>/dev/null || echo "")}
BASE=${BASE:-http://localhost:8081}

curl -sS -X POST "$BASE/api/v1/ingest" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "patientId": "pat-123",
    "patientGivenName": "John",
    "patientFamilyName": "Doe",
    "observationTimestamp": "2024-01-01T12:00:00Z",
    "observationCode": "718-7",
    "observationDisplay": "Hemoglobin [Mass/volume] in Blood",
    "observationUnit": "g/dL",
    "observationValue": 13.5
  }' | jq . || true