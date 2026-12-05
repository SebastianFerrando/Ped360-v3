#!/usr/bin/env bash
# Replica (HA) las colas entre los 2 nodos y limita las DLQ. Requiere rabbit-admin arriba.
set -euo pipefail
URL="${RABBIT_ADMIN_URL:-http://localhost:8084}"
curl -fsS -X POST "$URL/policies" -H 'Content-Type: application/json' -d '{"name":"pedidos-dlq","pattern":"\\.dlq$","applyTo":"queues","priority":10,"definition":{"message-ttl":604800000,"max-length":10000,"overflow":"drop-head","ha-mode":"all","ha-sync-mode":"automatic"}}'
curl -fsS -X POST "$URL/policies" -H 'Content-Type: application/json' -d '{"name":"pedidos-ha","pattern":"^cola\\.","applyTo":"queues","priority":1,"definition":{"ha-mode":"all","ha-sync-mode":"automatic"}}'
echo "Politicas aplicadas:"
curl -fsS "$URL/policies"; echo
