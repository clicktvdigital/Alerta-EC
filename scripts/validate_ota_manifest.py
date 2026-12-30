#!/usr/bin/env python3
"""Valida un version.json de OTA sin descargar ni publicar artefactos."""

from __future__ import annotations

import argparse
import hashlib
import json
import re
import sys
from pathlib import Path
from urllib.parse import urlparse


PUBLIC_ROOT = "https://clicktvdigital.github.io/Alerta-EC/"
SHA256_RE = re.compile(r"[0-9a-f]{64}")
SEMVER_RE = re.compile(r"(?:0|[1-9]\d*)\.(?:0|[1-9]\d*)\.(?:0|[1-9]\d*)")
COMMIT_RE = re.compile(r"[0-9a-f]{7,40}")
EXPECTED_FILES = {
    "celular": "alertaec-phone-arm64-v8a.apk",
    "celular-v7": "alertaec-phone-armeabi-v7a.apk",
    "tv": "alertaec-tv-fhd-armeabi-v7a.apk",
    "tvbox": "alertaec-tvbox-hd-armeabi-v7a.apk",
}


def _positive_int(value: object) -> bool:
    return isinstance(value, int) and not isinstance(value, bool) and value > 0


def _official_url(value: object, suffix: str) -> bool:
    if not isinstance(value, str):
        return False
    parsed = urlparse(value)
    return (
        parsed.scheme == "https"
        and parsed.netloc == "clicktvdigital.github.io"
        and parsed.query == ""
        and parsed.fragment == ""
        and parsed.path.startswith(f"/Alerta-EC/{suffix}")
    )


def _sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for block in iter(lambda: handle.read(1 << 20), b""):
            digest.update(block)
    return digest.hexdigest()


def validate_manifest(manifest: object, apk_root: Path | None = None) -> list[str]:
    """Return release-blocking errors; never performs network or filesystem writes."""
    errors: list[str] = []
    if not isinstance(manifest, dict):
        return ["el manifiesto debe ser un objeto JSON"]

    version = manifest.get("version")
    if not isinstance(version, str) or not SEMVER_RE.fullmatch(version):
        errors.append("version debe ser SemVer MAJOR.MINOR.PATCH")

    version_code = manifest.get("version_code")
    if not _positive_int(version_code):
        errors.append("version_code debe ser un entero positivo")

    minimum = manifest.get("min_version_code")
    if not _positive_int(minimum):
        errors.append("min_version_code debe ser explícito y positivo")
    elif _positive_int(version_code) and minimum > version_code:
        errors.append("min_version_code no puede superar version_code")

    commit = manifest.get("commit")
    if not isinstance(commit, str) or not COMMIT_RE.fullmatch(commit):
        errors.append("commit debe ser un SHA hexadecimal de al menos 7 caracteres")

    certificate = manifest.get("certificate_sha256")
    if not isinstance(certificate, str) or not SHA256_RE.fullmatch(certificate):
        errors.append("certificate_sha256 debe ser un SHA-256 hexadecimal en minúsculas")

    profiles = manifest.get("perfiles")
    if not isinstance(profiles, list):
        return errors + ["perfiles debe ser una lista"]

    by_profile: dict[str, dict[str, object]] = {}
    for index, item in enumerate(profiles):
        if not isinstance(item, dict):
            errors.append(f"perfil[{index}] debe ser un objeto")
            continue
        name = item.get("perfil")
        if not isinstance(name, str) or name in by_profile:
            errors.append(f"perfil[{index}] tiene un identificador ausente o duplicado")
            continue
        by_profile[name] = item
        expected_file = EXPECTED_FILES.get(name)
        if expected_file is None:
            errors.append(f"perfil {name!r} no está en la matriz autorizada")
            continue
        if item.get("archivo") != expected_file:
            errors.append(f"perfil {name!r} no usa el archivo ABI autorizado")
        if not _official_url(item.get("pagina"), f"{name}/"):
            errors.append(f"perfil {name!r} tiene una página fuera del origen oficial")
        if not _official_url(item.get("apk"), "apk/"):
            errors.append(f"perfil {name!r} tiene una APK fuera del origen oficial")
        apk_url = item.get("apk")
        if not isinstance(apk_url, str) or Path(urlparse(apk_url).path).name != expected_file:
            errors.append(f"perfil {name!r} no enlaza el APK esperado")
        digest = item.get("sha256")
        if not isinstance(digest, str) or not SHA256_RE.fullmatch(digest):
            errors.append(f"perfil {name!r} tiene un SHA-256 inválido")
        size = item.get("bytes")
        if not _positive_int(size):
            errors.append(f"perfil {name!r} tiene bytes inválidos")

        if apk_root is not None:
            apk = (apk_root / expected_file).resolve()
            root = apk_root.resolve()
            if root not in apk.parents:
                errors.append(f"perfil {name!r} escapa del directorio APK local")
            elif not apk.is_file():
                errors.append(f"perfil {name!r} no tiene APK local verificable")
            else:
                if _positive_int(size) and apk.stat().st_size != size:
                    errors.append(f"perfil {name!r} no coincide en tamaño con la APK local")
                if isinstance(digest, str) and SHA256_RE.fullmatch(digest) and _sha256(apk) != digest:
                    errors.append(f"perfil {name!r} no coincide en SHA-256 con la APK local")

    if set(by_profile) != set(EXPECTED_FILES):
        errors.append("perfiles no coincide exactamente con celular, celular-v7, tv y tvbox")
    arm32 = [by_profile[name].get("sha256") for name in ("celular-v7", "tv", "tvbox") if name in by_profile]
    if len(arm32) == 3 and len(set(arm32)) != 1:
        errors.append("los tres perfiles armeabi-v7a no comparten el mismo SHA-256")
    return errors


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("manifest", type=Path)
    parser.add_argument("--apk-root", type=Path, help="verifica hashes y tamaños contra APKs locales")
    args = parser.parse_args()
    try:
        manifest = json.loads(args.manifest.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as error:
        print(f"BLOQUEADA: no se pudo leer el manifiesto ({error})")
        return 2
    errors = validate_manifest(manifest, args.apk_root)
    if errors:
        print("MANIFIESTO OTA: RECHAZADO")
        for error in errors:
            print(f"- {error}")
        return 1
    print("MANIFIESTO OTA: APROBADO (estructura, origen, perfiles, SHA-256 y tamaños)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
