#!/usr/bin/env sh
# Prints a 48-byte random secret as URL-safe base64 (64 characters, no padding).
set -eu

if command -v openssl >/dev/null 2>&1; then
  openssl rand -base64 48 | tr '+/' '-_' | tr -d '=\n'
else
  head -c 48 /dev/urandom | base64 | tr '+/' '-_' | tr -d '=\n'
fi
echo
