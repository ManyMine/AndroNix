#!/usr/bin/env bash
set -euo pipefail
ISO="${1:-android-x86_64-8.1-r6.iso}"
DEVICE="${2:-}"

if [[ -z "$DEVICE" ]]; then
  echo "Uso: sudo $0 arquivo.iso /dev/sdX"
  echo "ATENÇÃO: o dispositivo inteiro será apagado."
  lsblk -o NAME,SIZE,MODEL,TYPE,MOUNTPOINTS
  exit 1
fi
[[ -f "$ISO" ]] || { echo "ISO não encontrada: $ISO"; exit 1; }
[[ -b "$DEVICE" ]] || { echo "Dispositivo inválido: $DEVICE"; exit 1; }
echo "ATENÇÃO: TODOS OS DADOS em $DEVICE serão apagados."
read -r -p "Digite APAGAR para continuar: " CONFIRM
[[ "$CONFIRM" == "APAGAR" ]] || exit 1
sudo umount "${DEVICE}"?* 2>/dev/null || true
sudo dd if="$ISO" of="$DEVICE" bs=4M status=progress conv=fsync
sync
echo "Pendrive gravado."
