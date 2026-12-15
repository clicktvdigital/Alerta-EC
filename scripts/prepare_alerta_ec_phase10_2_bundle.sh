#!/usr/bin/env bash
set -euo pipefail

# Prepara un paquete reproducible del árbol local para una ejecución CI aislada.
# No hace git add/commit/push y excluye credenciales, keystores y artefactos.

repo_dir="$(git rev-parse --show-toplevel)"
out_dir="${1:-$repo_dir/build/alerta-ec-phase10-2-bundle}"
mkdir -p "$out_dir"

manifest="$out_dir/files.txt"
archive="$out_dir/alerta-ec-phase10-2-local-tree.tar.gz"

git -C "$repo_dir" ls-files --cached --others --exclude-standard \
  | awk '
      $0 !~ /^build\// &&
      $0 !~ /^\.gradle\// &&
      $0 != "docs/validation/ALERTA_EC_PHASE10_2_REPORT.md" &&
      $0 !~ /(^|\/)local\.properties$/ &&
      $0 !~ /(^|\/)([^\/]+\.(jks|keystore|p12|pem|key))$/ &&
      $0 !~ /(^|\/)(\.env|google-services\.json)$/
    ' \
  | LC_ALL=C sort -u > "$manifest"

test -s "$manifest"

# Rechaza material de clave privada aunque tenga una extensión inesperada.
if xargs -r -d '\n' rg -Il --no-messages \
    'BEGIN (RSA|EC|OPENSSH|PRIVATE) KEY|-----BEGIN .*PRIVATE KEY-----' \
    < "$manifest" | grep -q .; then
  echo "ERROR: se detectó material de clave privada en el conjunto a transferir" >&2
  exit 1
fi

rm -f "$archive"
tar -czf "$archive" -C "$repo_dir" -T "$manifest"
sha256sum "$archive" > "$out_dir/SHA256SUMS"

printf 'BUNDLE=%s\nFILES=%s\n' "$archive" "$(wc -l < "$manifest")"
cat "$out_dir/SHA256SUMS"
