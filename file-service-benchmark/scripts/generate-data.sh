#!/usr/bin/env bash
set -euo pipefail

lines="${1:-10000}"
out="${2:-data.txt}"

: > "$out"
for i in $(seq 1 "$lines"); do
  printf 'linha-%05d;nome=registro-%05d;valor=%d\n' "$i" "$i" "$((i * 7))" >> "$out"
done

echo "Arquivo gerado: $out ($lines linhas)"
