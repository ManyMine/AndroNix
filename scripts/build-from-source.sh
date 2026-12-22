#!/usr/bin/env bash
set -euo pipefail
ROOT="${ANDROID_X86_ROOT:-$PWD/android-x86-oreo}"
JOBS="${JOBS:-$(nproc)}"

for cmd in git repo; do
  command -v "$cmd" >/dev/null || { echo "Comando ausente: $cmd"; exit 1; }
done

mkdir -p "$ROOT"
cd "$ROOT"
if [[ ! -d .repo ]]; then
  repo init -u https://git.osdn.net/gitroot/android-x86/manifest \
    -b oreo-x86 -m android-x86-8.1-r6.xml
fi
repo sync --no-tags --no-clone-bundle

source build/envsetup.sh
lunch android_x86_64-userdebug
m -j"$JOBS" iso_img

echo "Procure a ISO em out/target/product/x86_64/."
