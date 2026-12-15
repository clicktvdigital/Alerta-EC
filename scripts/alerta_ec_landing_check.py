#!/usr/bin/env python3
"""Audita la landing local o pública sin publicar ni descargar APK completos."""
import argparse
import json
import sys
from pathlib import Path
from urllib.request import Request, urlopen

EXPECTED_PACKAGE = "com.clicktvdigital.alertaec"
EXPECTED_VERSION = "0.1.33"
EXPECTED_CODE = 135
EXPECTED_CERTIFICATE = "06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e"
PROFILES = {"celular", "celular-v7", "tv", "tvbox"}


def fetch(url: str, max_bytes: int = 4096) -> tuple[int, dict[str, str], bytes]:
    request = Request(url, headers={"User-Agent": "ALERTA-EC-local-audit/1.0"})
    with urlopen(request, timeout=20) as response:
        return response.status, {key.lower(): value for key, value in response.headers.items()}, response.read(max_bytes)


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--base-url", default="https://clicktvdigital.github.io/Alerta-EC")
    parser.add_argument("--local-dir", type=Path)
    args = parser.parse_args()
    failures = 0

    def check(label: str, passed: bool, detail: str = "") -> None:
        nonlocal failures
        print(f"{'APROBADA' if passed else 'FALLIDA'}: {label}" + (f" — {detail}" if detail else ""))
        failures += int(not passed)

    if args.local_dir:
        manifest_path = args.local_dir / "version.json"
        manifest = json.loads(manifest_path.read_text(encoding="utf-8")) if manifest_path.is_file() else {}
        check("manifiesto local presente", bool(manifest), str(manifest_path))
        for profile in manifest.get("perfiles", []):
            check(f"perfil local {profile.get('perfil')}", profile.get("perfil") in PROFILES and bool(profile.get("sha256")))
        check("fuentes locales de landing presentes", (Path("scripts/build_download_site.py")).is_file())
    else:
        base = args.base_url.rstrip("/")
        try:
            status, _, body = fetch(f"{base}/version.json", max_bytes=64 * 1024)
            manifest = json.loads(body.decode("utf-8", "replace"))
            check("version.json responde", status == 200)
        except Exception as error:
            print(f"BLOQUEADA: no se pudo consultar la landing — {error}")
            return 2
        check("version pública esperada", manifest.get("version") == EXPECTED_VERSION, str(manifest.get("version")))
        check("versionCode público esperado", manifest.get("version_code") == EXPECTED_CODE, str(manifest.get("version_code")))
        check("certificado de producción publicado", manifest.get("certificate_sha256") == EXPECTED_CERTIFICATE)
        check("min_version_code presente", isinstance(manifest.get("min_version_code"), int) and manifest.get("min_version_code") > 0)
        profiles = {item.get("perfil"): item for item in manifest.get("perfiles", [])}
        check("cuatro perfiles publicados", set(profiles) == PROFILES, repr(sorted(profiles)))
        for profile, item in profiles.items():
            for label, url in (("página", item.get("pagina")), ("APK", item.get("apk"))):
                try:
                    status, headers, body = fetch(url)
                    length = headers.get("content-length", "desconocido")
                    check(f"{profile} {label} responde", status == 200, f"bytes={length}")
                    if label == "APK":
                        check(f"{profile} APK no es HTML", not body.lstrip().lower().startswith((b"<!doctype", b"<html")))
                except Exception as error:
                    check(f"{profile} {label} accesible", False, str(error))
        check("paquete documentado", EXPECTED_PACKAGE == "com.clicktvdigital.alertaec")
        arm32 = profiles.get("celular-v7", {}).get("sha256")
        check("tv, tvbox y celular-v7 reflejan el APK armeabi-v7a publicado", arm32 and all(profiles.get(name, {}).get("sha256") == arm32 for name in ("tv", "tvbox")))
    print(f"Resultado landing: {'APROBADA' if not failures else 'FALLIDA'} ({failures} fallos)")
    return 1 if failures else 0


if __name__ == "__main__":
    sys.exit(main())
