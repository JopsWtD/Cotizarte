#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../backend"
if [[ -f .env ]]; then
  set -a
  source .env
  set +a
fi
: "${DB_URL:?Falta DB_URL}" "${DB_USERNAME:?Falta DB_USERNAME}" "${DB_PASSWORD:?Falta DB_PASSWORD}" "${JWT_SECRET:?Falta JWT_SECRET}"
[[ ${#JWT_SECRET} -ge 32 ]] || { echo 'JWT_SECRET requiere al menos 32 caracteres' >&2; exit 1; }
if [[ $# -eq 0 ]]; then set -- spring-boot:run; fi
exec mvn "$@"
