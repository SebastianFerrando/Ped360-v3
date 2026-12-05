#!/usr/bin/env bash
# Construye las imagenes de a una (para no agotar la memoria) y levanta todo.
set -euo pipefail
cd "$(dirname "$0")/../.."
[ -f .env ] || { echo "Falta .env (copia .env.example)"; exit 1; }
for servicio in catalog orders notifications rabbit-admin bff frontend; do
  echo "=== Construyendo $servicio"
  docker compose build "$servicio"
done
docker compose up -d
docker compose ps
