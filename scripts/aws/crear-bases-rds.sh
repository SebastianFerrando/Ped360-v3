#!/usr/bin/env bash
# Crea pedidosdb y catalogodb en RDS. Usa APP_DB_HOST, DB_USER y DB_PASSWORD de .env
set -euo pipefail
cd "$(dirname "$0")/../.."
valor() { grep -E "^$1=" .env | tail -1 | cut -d= -f2- | tr -d '\r'; }
HOST=$(valor APP_DB_HOST); USUARIO=$(valor DB_USER); export PGPASSWORD=$(valor DB_PASSWORD)
for db in pedidosdb catalogodb; do
  existe=$(psql "host=$HOST user=$USUARIO dbname=postgres sslmode=require" -tAc "SELECT 1 FROM pg_database WHERE datname='$db'")
  if [ "$existe" = "1" ]; then
    echo "$db ya existe"
  else
    psql "host=$HOST user=$USUARIO dbname=postgres sslmode=require" -c "CREATE DATABASE $db"
  fi
done
