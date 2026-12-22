#!/usr/bin/env bash
set -euo pipefail
ISO="${ISO:-android-x86_64-8.1-r6.iso}"
RAM="${RAM:-4096}"
CPUS="${CPUS:-2}"
DISK="${DISK:-android-data.qcow2}"

command -v qemu-system-x86_64 >/dev/null || {
  echo "QEMU não encontrado. Instale qemu-system-x86 (Debian/Ubuntu: sudo apt install qemu-system-x86)."
  exit 1
}
[[ -f "$ISO" ]] || { echo "ISO não encontrada: $ISO"; echo "Execute ./scripts/download-iso.sh"; exit 1; }

if ! command -v qemu-img >/dev/null; then
  echo "qemu-img não encontrado. Instale o pacote qemu-utils."
  exit 1
fi
[[ -f "$DISK" ]] || qemu-img create -f qcow2 "$DISK" 16G

ACCEL=()
if [[ -e /dev/kvm && -r /dev/kvm && -w /dev/kvm ]]; then
  ACCEL=(-enable-kvm -cpu host)
else
  ACCEL=(-cpu qemu64)
  echo "KVM indisponível; usando emulação por software (mais lenta)."
fi

exec qemu-system-x86_64 \
  "${ACCEL[@]}" \
  -m "$RAM" -smp "$CPUS" \
  -machine q35 \
  -boot order=d \
  -cdrom "$ISO" \
  -drive "file=$DISK,if=virtio,format=qcow2" \
  -device virtio-vga \
  -display gtk,gl=off \
  -device ich9-intel-hda -device hda-duplex \
  -device virtio-net-pci,netdev=n0 \
  -netdev user,id=n0 \
  -usb -device usb-tablet
