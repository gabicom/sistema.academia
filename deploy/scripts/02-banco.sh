#!/usr/bin/env bash
# Cria banco/usuario PostgreSQL com senha aleatoria e grava /etc/academia/academia.env (640 root:academia).
set -euo pipefail
DB_NAME=academia_db
DB_USER=academia_user
ENV_FILE=/etc/academia/academia.env

if [ -f "$ENV_FILE" ]; then
  echo "ERRO: $ENV_FILE ja existe. Nao sobrescrevo (evita perder a senha em uso)."; exit 1
fi

PASS="$(openssl rand -hex 16)"
sudo -u postgres psql -v ON_ERROR_STOP=1 <<SQL
CREATE ROLE ${DB_USER} LOGIN PASSWORD '${PASS}';
CREATE DATABASE ${DB_NAME} OWNER ${DB_USER};
SQL

sudo tee "$ENV_FILE" >/dev/null <<ENVEOF
DB_URL=jdbc:postgresql://127.0.0.1:5432/${DB_NAME}
DB_USER=${DB_USER}
DB_PASSWORD=${PASS}
SERVER_ADDRESS=127.0.0.1
SERVER_PORT=8080
SHOW_SQL=false
ENVEOF
sudo chown root:academia "$ENV_FILE"
sudo chmod 640 "$ENV_FILE"
echo "== Banco criado. Arquivo de segredos: $(ls -l $ENV_FILE)"
echo "== PostgreSQL escutando em:"; sudo ss -lntp | grep 5432 || true
