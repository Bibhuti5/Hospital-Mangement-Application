#!/usr/bin/env bash
set -euo pipefail
TOKEN=${TOKEN:-$(cat scripts/token.jwt 2>/dev/null || echo "")}
BASE=${BASE:-http://localhost:8082}

curl -sS -X POST "$BASE/api/v1/publish" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "patientId": "pat-456",
    "patientGivenName": "Alice",
    "patientFamilyName": "Smith",
    "observationTimestamp": "2024-02-02T10:00:00Z",
    "observationCode": "8310-5",
    "observationDisplay": "Body temperature",
    "observationUnit": "C",
    "observationValue": 37.2
  }' | jq . || true