#!/usr/bin/env bash
# Uso: sudo ./remaster-iso.sh original.iso launcher.apk bootanimation.zip saida.iso
set -euo pipefail
[[ $EUID -eq 0 && $# -eq 4 ]] || { echo "Uso: sudo $0 iso apk bootanimation saida"; exit 1; }
ISO=$(realpath "$1"); APK=$(realpath "$2"); ANIM=$(realpath "$3"); OUT=$(realpath -m "$4")
W=$(mktemp -d); trap 'umount "$W/mnt" 2>/dev/null || true; rm -rf "$W"' EXIT
mkdir "$W/mnt"; cd "$W"
xorriso -osirrox on -indev "$ISO" -extract /system.sfs system.sfs
unsquashfs -d sq system.sfs
IMG=sq/system.img
[[ -f $IMG ]] || { echo "system.img não encontrado"; exit 1; }
e2fsck -fy $IMG || [[ $? -le 1 ]]
truncate -s +128M $IMG
resize2fs $IMG
mount -o loop,rw $IMG mnt
S=mnt; [[ -d mnt/system/priv-app ]] && S=mnt/system

label() { setfattr -n security.selinux -v u:object_r:system_file:s0 "$@"; }
# Remove os launchers originais para o Oreo Ultimate ser a única tela inicial
removed=$(find $S/app $S/priv-app -mindepth 1 -maxdepth 1 \( -iname 'Launcher3*' -o -iname 'Taskbar*' \) -print)
[[ -n $removed ]] || { echo "Nenhum launcher original encontrado; abortando"; ls $S/app $S/priv-app; exit 1; }
echo "Removendo: $removed"; rm -rf $removed

D=$S/priv-app/OreoUltimate
install -d -m 755 $D
install -m 644 "$APK" $D/OreoUltimate.apk
install -m 644 "$ANIM" $S/media/bootanimation.zip
label $D $D/OreoUltimate.apk $S/media/bootanimation.zip
umount mnt
e2fsck -fy $IMG || [[ $? -le 1 ]]

mksquashfs sq new.sfs -noappend -comp gzip
rm -f "$OUT"
# "replay" preserva o boot BIOS/UEFI da ISO original
xorriso -indev "$ISO" -outdev "$OUT" -boot_image any replay -map new.sfs /system.sfs
[[ $(stat -c %s "$OUT") -gt 600000000 ]] || { echo "ISO pequena demais"; exit 1; }
echo "OK: $OUT"
