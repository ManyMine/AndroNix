#!/usr/bin/env bash
set -euo pipefail
URL="https://sourceforge.net/projects/android-x86/files/Release%208.1/android-x86_64-8.1-r6.iso/download"
OUT="${1:-android-x86_64-8.1-r6.iso}"
EXPECTED="c008d02f1001d6d3104a985d410b7538521646b0"

command -v curl >/dev/null || { echo "Instale curl primeiro."; exit 1; }
command -v sha1sum >/dev/null || { echo "Instale coreutils (sha1sum)."; exit 1; }

echo "Baixando Android-x86 Oreo 8.1-r6 x86_64..."
curl -L --fail --retry 3 "$URL" -o "$OUT"
ACTUAL="$(sha1sum "$OUT" | awk '{print $1}')"
if [[ "$ACTUAL" != "$EXPECTED" ]]; then
  echo "ERRO: SHA-1 não confere."
  echo "Esperado: $EXPECTED"
  echo "Obtido:   $ACTUAL"
  exit 2
fi
echo "ISO validada: $OUT"
