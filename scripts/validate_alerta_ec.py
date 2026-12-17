from pathlib import Path
import subprocess
import sys

root = Path(__file__).resolve().parent.parent
required = [
    root / "README.md",
    root / "docs/CONTINUAR_AQUI.md",
    root / "docs/ALERTA_EC_ESTADO.md",
    root / "scripts/sync_alerta_ec_docs.py",
    root / "app/src/main/kotlin/org/breezyweather/alertaec/AlertaEcPhenomenon.kt",
    root / "app/src/main/kotlin/org/breezyweather/alertaec/AlertaEcEvent.kt",
]

missing = [str(p.relative_to(root)) for p in required if not p.exists()]
if missing:
    print("ERROR: faltan archivos requeridos:")
    for item in missing:
        print(" -", item)
    sys.exit(1)

for name in ("README.md", "docs/CONTINUAR_AQUI.md"):
    text = (root / name).read_text(encoding="utf-8")
    if text.count("<!-- ALERTA_EC_AUTO_START -->") != 1:
        raise SystemExit("ERROR: bloque automatico incorrecto en " + name)
    if text.count("<!-- ALERTA_EC_AUTO_END -->") != 1:
        raise SystemExit("ERROR: cierre automatico incorrecto en " + name)


# API-renaming regression guard: fail before CI if any production Kotlin file still
# calls a removed EPMAPS symbol. This prevents partial refactors across call sites.
legacy_api_references = {
    "QuitoRainGauges.lastHour(": "QuitoRainGauges.lastTwoHours(",
    ".lastHourMm": ".accumulatedTwoHoursMm",
    "measuredLastHourMm": "measuredLastTwoHoursMm",
}
source_root = root / "app/src/main"
stale = []
for source in source_root.rglob("*.kt"):
    content = source.read_text(encoding="utf-8", errors="replace")
    for old, replacement in legacy_api_references.items():
        if old in content:
            stale.append(f"{source.relative_to(root)}: referencia obsoleta {old!r}; usar {replacement!r}")

if stale:
    print("ERROR: referencias Kotlin obsoletas:")
    for item in stale:
        print(" -", item)
    sys.exit(1)


# OTA release-chain guard: keep Gradle, signed assets, manifest and Pages trigger aligned.
import re

gradle_file = root / "app/build.gradle.kts"
release_file = root / ".github/workflows/alerta-ec-release.yml"
pages_file = root / ".github/workflows/alerta-ec-descargas.yml"
service_file = root / "app/src/main/kotlin/org/breezyweather/background/updater/data/ReleaseService.kt"
installer_file = root / "app/src/main/kotlin/org/breezyweather/background/updater/AppUpdateInstaller.kt"
site_builder = root / "scripts/build_download_site.py"

ota_required = [gradle_file, release_file, pages_file, service_file, installer_file, site_builder]
ota_missing = [str(p.relative_to(root)) for p in ota_required if not p.exists()]
if ota_missing:
    raise SystemExit("ERROR: faltan archivos de la cadena OTA: " + ", ".join(ota_missing))

gradle_text = gradle_file.read_text(encoding="utf-8")
package_match = re.search(r'applicationId\\s*=\\s*"([^"]+)"', gradle_text)
version_match = re.search(r'versionName\\s*=\\s*"([^"]+)"', gradle_text)
code_match = re.search(r'versionCode\\s*=\\s*(\\d+)', gradle_text)
if not package_match or package_match.group(1) != "com.clicktvdigital.alertaec":
    raise SystemExit("ERROR: applicationId de producción no coincide con ALERTA EC")
if not version_match or not re.fullmatch(r"\\d+\\.\\d+\\.\\d+", version_match.group(1)):
    raise SystemExit("ERROR: versionName debe ser MAJOR.MINOR.PATCH")
if not code_match or int(code_match.group(1)) <= 0:
    raise SystemExit("ERROR: versionCode debe ser un entero positivo")

release_text = release_file.read_text(encoding="utf-8")
pages_text = pages_file.read_text(encoding="utf-8")
service_text = service_file.read_text(encoding="utf-8")
installer_text = installer_file.read_text(encoding="utf-8")
builder_text = site_builder.read_text(encoding="utf-8")

if not re.search(r'tags:\\s*\\n\\s*- ["\\']v\\*["\\']', release_text):
    raise SystemExit("ERROR: Release estable no está conectada a tags v*")
if not re.search(r'release:\\s*\\n\\s*types:\\s*\\[published\\]', pages_text):
    raise SystemExit("ERROR: GitHub Pages no se despliega al publicar una Release")
if "workflow_dispatch:" not in pages_text or "deploy-pages" not in pages_text:
    raise SystemExit("ERROR: falta recuperación manual o despliegue de GitHub Pages")
if "version.json" not in service_text or "getJSONArray(\"perfiles\")" not in service_text:
    raise SystemExit("ERROR: el actualizador no lee el manifiesto version.json")
if "version_code" not in builder_text or "certificate_sha256" not in builder_text or "sha256" not in builder_text:
    raise SystemExit("ERROR: el generador del manifiesto no publica versión, certificado y SHA-256")
if "ALLOWED_DOWNLOAD_PREFIX = \"https://clicktvdigital.github.io/Alerta-EC/apk/\"" not in installer_text:
    raise SystemExit("ERROR: el instalador no limita las descargas al directorio APK oficial")
for required_check in ("asset.sha256", "PRODUCTION_CERTIFICATE_SHA256", "BuildConfig.VERSION_CODE"):
    if required_check not in installer_text:
        raise SystemExit("ERROR: falta la validación OTA obligatoria " + required_check)

print("VALIDACION OTA: OK (Gradle, tag Release, Pages, manifiesto, SHA-256 y certificado)")

subprocess.run(["git", "diff", "--check"], cwd=root, check=True)
print("VALIDACION ALERTA EC: OK")
