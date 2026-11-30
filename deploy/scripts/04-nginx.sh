#!/usr/bin/env bash
# Instala a configuracao propria do Nginx, desativa o site padrao, valida e recarrega.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
sudo install -m 644 "$ROOT/deploy/nginx/academia.conf" /etc/nginx/sites-available/academia
sudo ln -sf /etc/nginx/sites-available/academia /etc/nginx/sites-enabled/academia
sudo rm -f /etc/nginx/sites-enabled/default
sudo nginx -t
sudo systemctl reload nginx
echo "== Teste local via Nginx:"; curl -I -s http://127.0.0.1/ | head -5
echo "== Habilitado no boot: nginx=$(systemctl is-enabled nginx) academia=$(systemctl is-enabled academia)"
