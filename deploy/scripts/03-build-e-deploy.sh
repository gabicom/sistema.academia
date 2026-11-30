#!/usr/bin/env bash
# Executar na raiz do repositorio clonado na EC2:  bash deploy/scripts/03-build-e-deploy.sh
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$ROOT"

echo "== Build (Maven)"
mvn -q -DskipTests clean package
JAR="$(ls target/academia-*.jar | grep -v '\.original$' | head -1)"

echo "== Instalando $JAR em /opt/academia/app.jar"
sudo install -o academia -g academia -m 640 "$JAR" /opt/academia/app.jar
{ echo "build=$(date -Is)"; echo "commit=$(git rev-parse --short HEAD 2>/dev/null || echo sem-git)"; } | sudo tee /opt/academia/VERSION >/dev/null
sudo rm -rf /opt/academia/deploy && sudo cp -r deploy /opt/academia/deploy   # copia dos scripts/configs p/ backup

echo "== Instalando e habilitando servico systemd"
sudo install -m 644 deploy/systemd/academia.service /etc/systemd/system/academia.service
sudo systemctl daemon-reload
sudo systemctl enable --now academia
sudo systemctl restart academia

echo "== Aguardando a aplicacao responder em 127.0.0.1:8080 (ate 90 s)"
for i in $(seq 1 45); do
  if curl -fs -o /dev/null http://127.0.0.1:8080/api/planos; then echo "OK em ~$((i*2)) s"; break; fi
  sleep 2
done
systemctl --no-pager status academia | head -12
curl -i -s http://127.0.0.1:8080/api/planos | head -5
