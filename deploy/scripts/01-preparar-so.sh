#!/usr/bin/env bash
# Executar na EC2 como usuario "ubuntu". Prepara SO, pacotes, usuario de servico e diretorios.
set -euo pipefail
sudo apt-get update
sudo DEBIAN_FRONTEND=noninteractive apt-get upgrade -y
sudo DEBIAN_FRONTEND=noninteractive apt-get install -y \
  nginx git curl postgresql openjdk-17-jdk-headless maven unattended-upgrades

# Swap de 1 GB (instancias pequenas: JVM + PostgreSQL + build do Maven)
if ! swapon --show | grep -q .; then
  sudo fallocate -l 1G /swapfile
  sudo chmod 600 /swapfile
  sudo mkswap /swapfile
  sudo swapon /swapfile
  echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab >/dev/null
fi

# Usuario sem login que executa a aplicacao (nao roda como root)
id academia &>/dev/null || sudo useradd --system --home /opt/academia --shell /usr/sbin/nologin academia
sudo mkdir -p /opt/academia /etc/academia /var/backups/academia
sudo chown academia:academia /opt/academia
sudo chown root:academia /etc/academia && sudo chmod 750 /etc/academia

sudo systemctl enable --now nginx postgresql
echo "== Pronto. Java: $(java -version 2>&1 | head -1)"
