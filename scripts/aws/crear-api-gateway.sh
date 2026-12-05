#!/usr/bin/env bash
# Ejecutar en AWS CloudShell: bash crear-api-gateway.sh <IP_ELASTICA_EC2>
set -euo pipefail
IP="${1:?Uso: bash crear-api-gateway.sh <IP_ELASTICA_EC2>}"
export AWS_PAGER=""
TENANT="${TENANT:-76d549dd-1b81-4a0d-97d5-09040b6180c4}"
API_APP="${API_APP:-17ee25a4-2f2f-44f0-b467-5133a1e81e24}"
ISSUER="${ISSUER:-https://login.microsoftonline.com/$TENANT/v2.0}"

API_ID=$(aws apigatewayv2 create-api --name pedidos360-api --protocol-type HTTP \
  --cors-configuration '{"AllowOrigins":["http://localhost:4200"],"AllowMethods":["GET","POST","PUT","PATCH","DELETE","OPTIONS"],"AllowHeaders":["authorization","content-type"]}' \
  --query ApiId --output text)

AUTH_ID=$(aws apigatewayv2 create-authorizer --api-id "$API_ID" --name entra-jwt --authorizer-type JWT \
  --identity-source '$request.header.Authorization' \
  --jwt-configuration "{\"Issuer\":\"$ISSUER\",\"Audience\":[\"$API_APP\",\"api://$API_APP\"]}" \
  --query AuthorizerId --output text)

integracion() {
  aws apigatewayv2 create-integration --api-id "$API_ID" --integration-type HTTP_PROXY \
    --integration-method ANY --payload-format-version 1.0 --integration-uri "$1" \
    --query IntegrationId --output text
}

BACK=$(integracion "http://$IP:8082/api/{proxy}")
for metodo in GET POST PUT PATCH DELETE; do
  aws apigatewayv2 create-route --api-id "$API_ID" --route-key "$metodo /api/{proxy+}" \
    --target "integrations/$BACK" --authorization-type JWT --authorizer-id "$AUTH_ID" >/dev/null
done

RAIZ=$(integracion "http://$IP:80/")
RESTO=$(integracion "http://$IP:80/{proxy}")
aws apigatewayv2 create-route --api-id "$API_ID" --route-key "GET /" --target "integrations/$RAIZ" >/dev/null
aws apigatewayv2 create-route --api-id "$API_ID" --route-key 'GET /{proxy+}' --target "integrations/$RESTO" >/dev/null
aws apigatewayv2 create-stage --api-id "$API_ID" --stage-name '$default' --auto-deploy >/dev/null

URL=$(aws apigatewayv2 get-api --api-id "$API_ID" --query ApiEndpoint --output text)
echo
echo "URL de la aplicacion: $URL"
echo "1) En la EC2, .env: FRONTEND_ALLOWED_ORIGINS=$URL,http://localhost:4200  y luego: docker compose up -d bff"
echo "2) En Entra ID (app SPA) agrega la Redirect URI: $URL"
