#!/usr/bin/env sh
# Creates .env (root) and frontend/.env.local from their templates without overwriting
# existing files, and fills JWT_SECRET plus the change-me passwords with random values.
set -eu

ROOT=$(CDPATH='' cd -- "$(dirname -- "$0")/.." && pwd -P)
SCRIPTS="$ROOT/scripts"

if [ -f "$ROOT/.env" ]; then
  echo ".env already exists; leaving it unchanged."
else
  cp "$ROOT/.env.example" "$ROOT/.env"
  for key in DB_PASSWORD REDIS_PASSWORD GRAFANA_ADMIN_PASSWORD JWT_SECRET; do
    value=$("$SCRIPTS/generate-secret.sh")
    # Generated values are URL-safe base64 ([A-Za-z0-9_-]), so they are safe in sed.
    sed -i.bak "s|^$key=.*|$key=$value|" "$ROOT/.env"
  done
  rm -f "$ROOT/.env.bak"
  echo "Created .env with generated secrets."
fi

if [ -f "$ROOT/frontend/.env.local" ]; then
  echo "frontend/.env.local already exists; leaving it unchanged."
else
  cp "$ROOT/frontend/.env.example" "$ROOT/frontend/.env.local"
  echo "Created frontend/.env.local."
fi
