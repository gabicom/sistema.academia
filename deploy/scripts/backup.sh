#!/usr/bin/env bash
# Uso: sudo bash backup.sh  -> dump do banco + tar das configuracoes (SEM o arquivo de segredos).
set -euo pipefail
DEST=/var/backups/academia
TS="$(date +%Y%m%d-%H%M%S)"
mkdir -p "$DEST"

runuser -u postgres -- pg_dump -Fc academia_db > "$DEST/academia_db-$TS.dump"
tar -czf "$DEST/config-$TS.tar.gz" \
  /etc/nginx/sites-available/academia \
  /etc/systemd/system/academia.service \
  /opt/academia/deploy \
  /opt/academia/VERSION
( cd "$DEST" && sha256sum "academia_db-$TS.dump" "config-$TS.tar.gz" > "SHA256-$TS.txt" )
chown -R "${SUDO_USER:-root}":"${SUDO_USER:-root}" "$DEST"
ls -lh "$DEST"
echo
echo "Copie PARA FORA da EC2 (no computador do integrante):"
echo "  scp -i ~/chaves/proex.pem 'ubuntu@IP_PUBLICO:/var/backups/academia/*-$TS*' ./backup/"
