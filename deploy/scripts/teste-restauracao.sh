#!/usr/bin/env bash
# Uso: sudo bash teste-restauracao.sh -> restaura o ultimo dump em banco DE TESTE e compara contagens. Nao toca na producao.
set -euo pipefail
DUMP="$(ls -1t /var/backups/academia/academia_db-*.dump | head -1)"
echo "Dump usado: $DUMP"
PG() { runuser -u postgres -- "$@"; }
PG psql -q -c "DROP DATABASE IF EXISTS academia_restore_test;"
PG psql -q -c "CREATE DATABASE academia_restore_test;"
PG pg_restore --no-owner -d academia_restore_test "$DUMP"
printf "%-14s %10s %10s\n" tabela producao restaurado
for t in alunos professores planos matriculas; do
  a=$(PG psql -d academia_db -Atc "SELECT count(*) FROM $t")
  b=$(PG psql -d academia_restore_test -Atc "SELECT count(*) FROM $t")
  printf "%-14s %10s %10s\n" "$t" "$a" "$b"
done
PG psql -q -c "DROP DATABASE academia_restore_test;"
echo "Banco de teste removido."
