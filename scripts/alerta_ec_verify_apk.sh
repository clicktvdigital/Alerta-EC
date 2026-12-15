#!/usr/bin/env bash
set -Eeuo pipefail

# Verifica un APK ya existente. No firma, instala ni modifica keystores.
APK="${1:?Uso: $0 APK [certificado_sha256] [version_code] [version_name] [package]}"
EXPECTED_CERT="${2:-}"
EXPECTED_CODE="${3:-}"
EXPECTED_VERSION="${4:-}"
EXPECTED_PACKAGE="${5:-com.clicktvdigital.alertaec}"
[[ -s "$APK" ]] || { echo "FALLIDA: APK inexistente o vacío" >&2; exit 1; }
command -v apksigner >/dev/null || { echo "BLOQUEADA: falta apksigner" >&2; exit 2; }
command -v aapt >/dev/null || { echo "BLOQUEADA: falta aapt" >&2; exit 2; }
apksigner verify --verbose "$APK" >/dev/null
cert="$(apksigner verify --print-certs "$APK" | sed -n 's/.*certificate SHA-256 digest: //p' | head -n 1 | tr -d ':[:space:]' | tr '[:upper:]' '[:lower:]')"
line="$(aapt dump badging "$APK" | sed -n '1p')"
printf '%s\n' "$line" | grep -F "package: name='$EXPECTED_PACKAGE'" >/dev/null
code="$(printf '%s\n' "$line" | sed -n "s/.*versionCode='\([^']*\)'.*/\1/p")"
version="$(printf '%s\n' "$line" | sed -n "s/.*versionName='\([^']*\)'.*/\1/p")"
[[ -z "$EXPECTED_CERT" || "$cert" == "${EXPECTED_CERT,,}" ]] || { echo "FALLIDA: certificado no coincide" >&2; exit 1; }
[[ -z "$EXPECTED_CODE" || "$code" == "$EXPECTED_CODE" ]] || { echo "FALLIDA: versionCode no coincide" >&2; exit 1; }
[[ -z "$EXPECTED_VERSION" || "$version" == "$EXPECTED_VERSION" ]] || { echo "FALLIDA: versionName no coincide" >&2; exit 1; }
echo "APROBADA: APK=$APK"
echo "applicationId=$EXPECTED_PACKAGE"
echo "versionName=$version"
echo "versionCode=$code"
echo "certificateSha256=$cert"
sha256sum "$APK"
