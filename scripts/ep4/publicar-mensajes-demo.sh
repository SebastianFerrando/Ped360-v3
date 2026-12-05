#!/usr/bin/env bash
# Publica N mensajes en las 3 colas. Uso: bash scripts/ep4/publicar-mensajes-demo.sh [N] [true=forzar DLQ]
set -euo pipefail
cd "$(dirname "$0")/../.."
N="${1:-5}"; FALLAR="${2:-false}"
valor() { grep -E "^$1=" .env | tail -1 | cut -d= -f2- | tr -d '\r'; }
AUTH="$(valor RABBITMQ_USER):$(valor RABBITMQ_PASSWORD)"
publicar() { # exchange routingKey id
  curl -fsS -u "$AUTH" -X POST "http://localhost:15672/api/exchanges/%2F/$1/publish" \
    -H 'Content-Type: application/json' \
    -d "{\"properties\":{\"content_type\":\"application/json\"},\"routing_key\":\"$2\",\"payload_encoding\":\"string\",\"payload\":\"{\\\"pedidoId\\\":$3,\\\"estado\\\":\\\"CREADO\\\",\\\"mensaje\\\":\\\"demo\\\",\\\"forzarFalloParaDlq\\\":$FALLAR}\"}" >/dev/null
}
for i in $(seq 1 "$N"); do
  publicar pedidos.direct pedido.cocina "$i"
  publicar pedidos.direct pedido.factura "$i"
  publicar pedidos.topic pedido.notificacion.creado "$i"
done
echo "Publicados $N mensajes por cola (forzarFallo=$FALLAR)"
