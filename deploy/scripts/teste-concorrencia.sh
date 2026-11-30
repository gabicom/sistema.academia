#!/usr/bin/env bash
# Rodar NO COMPUTADOR do integrante (Linux/macOS/Git Bash/WSL). Uso: bash teste-concorrencia.sh http://IP_OU_DOMINIO
URL="${1:?informe a URL base}"
for alvo in "$URL/api/planos" "$URL/"; do
  echo "== 5 requisicoes simultaneas em $alvo"
  for i in 1 2 3 4 5; do
    curl --max-time 10 -s -o /dev/null -w "requisicao ${i}: HTTP %{http_code} em %{time_total}s\n" "$alvo" &
  done
  wait
done
