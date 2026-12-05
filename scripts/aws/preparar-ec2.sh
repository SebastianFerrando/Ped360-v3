#!/usr/bin/env bash
# Ejecutar UNA vez en la EC2 (Ubuntu 24.04): sudo bash scripts/aws/preparar-ec2.sh
set -euo pipefail
apt-get update
apt-get install -y docker.io docker-compose-v2 docker-buildx unzip postgresql-client curl
systemctl enable --now docker
usermod -aG docker ubuntu
if [ ! -f /swapfile ]; then
  fallocate -l 4G /swapfile
  chmod 600 /swapfile
  mkswap /swapfile
  swapon /swapfile
  echo '/swapfile none swap sw 0 0' >> /etc/fstab
fi
echo "Listo. Cierra la sesion SSH y vuelve a entrar para usar docker sin sudo."
