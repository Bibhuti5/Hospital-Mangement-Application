#!/usr/bin/env python3
import json
import time
from pathlib import Path

import jwt

PRIVATE_KEY_PATH = Path('secrets/dev-private.pem')
PUBLIC_KEY_PATH = Path('secrets/dev-public.pem')
OUTPUT = Path('scripts/token.jwt')

if not PRIVATE_KEY_PATH.exists():
    raise SystemExit(f"Missing {PRIVATE_KEY_PATH}. Create RSA key pair and place here.")

now = int(time.time())
payload = {
    "iss": "dev-local",
    "aud": "hospital-platform",
    "sub": "developer",
    "scope": "api",
    "iat": now,
    "exp": now + 3600,
}

with open(PRIVATE_KEY_PATH, 'rb') as f:
    private_key = f.read()

token = jwt.encode(payload, private_key, algorithm='RS256')
OUTPUT.write_text(token)
print(token)