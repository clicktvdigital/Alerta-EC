#!/usr/bin/env python3
"""Genera el sitio de descargas directas de ALERTA EC (GitHub Pages).

Uso: python3 -I scripts/build_download_site.py <carpeta_salida> <version> <commit> [version_code]

La carpeta de salida debe contener ya apk/ con los 4 perfiles. Cada perfil tiene una
página corta (p. ej. /celular/) con metadatos Open Graph para la vista previa de WhatsApp
y redes, que inicia la descarga de su APK automáticamente.
"""
import base64
import hashlib
import html
import json
import os
import re
import shutil
import sys
from pathlib import Path

BASE_URL = "https://clicktvdigital.github.io/Alerta-EC"
SUPABASE_URL = "https://bnnpdwrduktchmgbwlha.supabase.co"
WEB_IPHONE_DIR = Path(__file__).resolve().parent.parent / "docs" / "web-iphone"

PROFILES = [
    ("celular", "alertaec-phone-arm64-v8a.apk", "Celular (recomendado)",
     "Para la mayoría de celulares Android modernos (64 bits, arm64-v8a)."),
    ("celular-v7", "alertaec-phone-armeabi-v7a.apk", "Celular antiguo",
     "Para celulares Android de 32 bits (armeabi-v7a) o de gama de entrada."),
    ("tv", "alertaec-tv-fhd-armeabi-v7a.apk", "Smart TV Full HD",
     "Para televisores Android TV / Google TV 1080p (armeabi-v7a)."),
    ("tvbox", "alertaec-tvbox-hd-armeabi-v7a.apk", "TV Box HD",
     "Para TV Box Android 720p y equipos con poca memoria (armeabi-v7a)."),
]

# El contrato OTA no permite publicar un manifiesto sin mínimo explícito. 135 es
# la primera versión instalada de producción que este canal debe poder actualizar.
MIN_SUPPORTED_VERSION_CODE = 135

def clean_version(value: object) -> str:
    text = "" if value is None else str(value).strip()
    text = text.removeprefix("v")
    if not re.fullmatch(r"(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)", text):
        raise ValueError("La versión debe ser SemVer MAJOR.MINOR.PATCH; no se permite usar una versión predeterminada.")
    return text


def clean_commit(value: object) -> str:
    text = "" if value is None else str(value).strip()
    if not re.fullmatch(r"[0-9a-fA-F]{40}", text):
        raise ValueError("El commit debe ser un SHA completo de 40 caracteres hexadecimales.")
    return text.lower()


def validate_build_metadata(version_value: object, commit_value: object, version_code_value: object) -> tuple[str, str, int]:
    version = clean_version(version_value)
    commit = clean_commit(commit_value)
    raw_code = "" if version_code_value is None else str(version_code_value).strip()
    if not re.fullmatch(r"[1-9]\d*", raw_code):
        raise ValueError("versionCode debe ser un entero positivo y explícito.")
    return version, commit, int(raw_code)

STYLE = """
:root{color-scheme:dark;--bg:#07131f;--card:#0e1e2d;--card2:#122538;--line:#1e3a52;--txt:#ecf4fa;--mut:#a9bfd1;--accent:#00e5ff;--mint:#3ce8c6}
*{box-sizing:border-box}
body{margin:0;font-family:system-ui,-apple-system,Segoe UI,Roboto,sans-serif;background:radial-gradient(circle at top,#0d253a 0%,var(--bg) 55%);color:var(--txt)}
main{max-width:720px;margin:0 auto;padding:24px 16px 56px}
img.hero{width:100%;border-radius:16px;display:block;border:1px solid var(--line)}
h1{font-size:1.55rem;margin:20px 0 6px;letter-spacing:-.01em}
h2{font-size:1.15rem;margin:0 0 10px;display:flex;align-items:center;gap:8px}
p{line-height:1.55;color:var(--mut);margin:0 0 12px}
a.btn{display:flex;align-items:center;justify-content:center;gap:8px;text-align:center;margin:12px 0 6px;padding:14px 16px;border-radius:12px;border:1.5px solid var(--accent);background:rgba(0,229,255,.1);color:var(--txt);text-decoration:none;font-weight:700;font-size:1.02rem;transition:all .15s ease}
a.btn:hover{background:rgba(0,229,255,.22);box-shadow:0 0 16px rgba(0,229,255,.35)}
.card{background:var(--card);border:1px solid var(--line);border-radius:14px;padding:16px;margin:14px 0}
.card h2{font-size:1.12rem;margin:0 0 4px}
small{color:#7f97aa;word-break:break-word;display:block;margin-top:6px}
ul,ol{color:var(--mut);line-height:1.6;padding-left:20px;margin:8px 0}
.grid-2{display:grid;grid-template-columns:repeat(auto-fit,minmax(220px,1fr));gap:10px;margin-top:10px}
.share-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(145px,1fr));gap:10px;margin-top:10px}
.action-btn{display:flex;align-items:center;gap:9px;width:100%;padding:11px 13px;border-radius:11px;border:1px solid #284863;background:var(--card2);color:var(--txt);text-decoration:none;font:600 .92rem/1.2 system-ui,-apple-system,Segoe UI,Roboto,sans-serif;cursor:pointer;text-align:left;transition:border-color .15s ease,transform .12s ease}
.action-btn:hover{border-color:var(--accent);transform:translateY(-1px)}
.action-btn svg{width:19px;height:19px;flex:0 0 19px}
.pay-card{display:flex;align-items:center;justify-content:space-between;gap:10px;padding:12px 14px;border-radius:12px;border:1px solid #26445e;background:var(--card2);text-decoration:none;color:var(--txt);transition:border-color .15s ease}
.pay-card:hover{border-color:var(--mint)}
.pay-left{display:flex;align-items:center;gap:11px;min-width:0}
.pay-left svg{width:24px;height:24px;flex:0 0 24px}
.pay-title{font-weight:700;font-size:.95rem;display:block}
.pay-sub{font-size:.8rem;color:var(--mut);display:block;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.badge{font-size:.75rem;padding:4px 8px;border-radius:999px;background:rgba(0,229,255,.12);color:var(--accent);border:1px solid rgba(0,229,255,.35);white-space:nowrap}
.adb-box{background:#060e16;border:1px solid #213d56;border-radius:12px;padding:12px;margin-top:10px;overflow-x:auto}
.adb-box pre{margin:0;font-family:ui-monospace,SFMono-Regular,Menlo,Consolas,monospace;font-size:.84rem;line-height:1.55;color:#bceeff;white-space:pre}
.adb-toolbar{display:flex;flex-wrap:wrap;align-items:center;gap:10px;margin-top:10px}
.copy-btn{display:inline-flex;align-items:center;gap:7px;padding:9px 14px;border-radius:10px;border:1px solid var(--accent);background:rgba(0,229,255,.14);color:var(--txt);font:600 .88rem system-ui,-apple-system,Segoe UI,Roboto,sans-serif;cursor:pointer}
.copy-btn:hover{background:rgba(0,229,255,.25)}
.status-ok{color:var(--mint);font-size:.86rem;font-weight:600}
"""


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for block in iter(lambda: handle.read(1 << 20), b""):
            digest.update(block)
    return digest.hexdigest()


def is_public_supabase_key(value: str) -> bool:
    """Igual que AlertaEcCommunity.isPublicKey: solo anon JWT o sb_publishable_, nunca service_role/sb_secret_."""
    if not value or value.startswith("sb_secret_"):
        return False
    if value.startswith("sb_publishable_"):
        return True
    parts = value.split(".")
    if len(parts) != 3:
        return False
    try:
        payload = json.loads(base64.urlsafe_b64decode(parts[1] + "=" * (-len(parts[1]) % 4)))
    except (ValueError, TypeError):
        return False
    return isinstance(payload, dict) and payload.get("role") == "anon"


def build_web_iphone(out: Path, version: str) -> bool:
    """Copia la Web App para iPhone (PWA) en <out>/iphone/ con la versión y la clave pública de Supabase."""
    if not (WEB_IPHONE_DIR / "index.html").is_file():
        return False
    dest = out / "iphone"
    if dest.exists():
        shutil.rmtree(dest)
    shutil.copytree(WEB_IPHONE_DIR, dest)
    for name in ("index.html", "service-worker.js"):
        target = dest / name
        target.write_text(target.read_text(encoding="utf-8").replace("__ALERTAEC_VERSION__", version), encoding="utf-8")
    key = os.environ.get("ALERTAEC_SUPABASE_ANON_KEY", "").strip()
    if not is_public_supabase_key(key):
        if key:
            print("AVISO: la clave de Supabase no es pública (anon/publishable); la Web App queda sin reportes.")
        key = ""
    config = {"version": version, "supabaseUrl": SUPABASE_URL if key else "", "supabaseKey": key}
    (dest / "config.js").write_text(
        "window.ALERTA_EC_CONFIG = " + json.dumps(config, ensure_ascii=False) + ";\n", encoding="utf-8"
    )
    print(f"Web App iPhone: {dest} (comunidad {'activa' if key else 'sin clave'})")
    return True


def head(title: str, description: str, url: str, extra: str = "") -> str:
    t, d = html.escape(title), html.escape(description)
    return f"""<!DOCTYPE html>
<html lang="es"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>{t}</title>
<meta name="description" content="{d}">
<meta property="og:type" content="website">
<meta property="og:site_name" content="ALERTA EC">
<meta property="og:title" content="{t}">
<meta property="og:description" content="{d}">
<meta property="og:url" content="{url}">
<meta property="og:image" content="{BASE_URL}/og-alertaec.jpg">
<meta property="og:image:width" content="1200">
<meta property="og:image:height" content="630">
<meta property="og:locale" content="es_EC">
<meta name="twitter:card" content="summary_large_image">
<meta name="robots" content="noindex">
{extra}<style>{STYLE}  .share{{display:flex;flex-wrap:wrap;gap:10px;margin-top:8px}}.share a,.share button{{font:inherit;font-size:.92rem;font-weight:600;color:#e6eaed;background:#11161b;border:1px solid #222a31;border-radius:10px;padding:9px 14px;text-decoration:none;cursor:pointer}}.share a:hover,.share button:hover{{box-shadow:0 0 0 3px #00f5ff;outline:none}}.share .ok{{color:#54e0c7;font-size:.9rem;align-self:center}}.support-box{{margin-top:28px;padding:18px;background:#11161b;border:1px solid #222a31;border-radius:14px}}.support-box ul{{margin:10px 0 0;padding-left:20px}}.support-box li{{margin-bottom:6px}}
</style></head><body><main>
"""


STEPS = """<ol>
<li>Si Android lo pide, permite «Instalar apps desconocidas» para tu navegador o WhatsApp.</li>
<li>Abre el archivo descargado y toca «Instalar» (o «Actualizar» si ya tienes ALERTA EC).</li>
<li>Al abrirla, concede ubicación y notificaciones para recibir alertas de tu zona.</li>
</ol>"""


def main() -> None:
    if len(sys.argv) != 5:
        raise SystemExit("Uso: build_download_site.py <carpeta_salida> <version_semver> <commit_sha_completo> <version_code_positivo>")
    out = Path(sys.argv[1])
    try:
        version, full_commit, version_code = validate_build_metadata(sys.argv[2], sys.argv[3], sys.argv[4])
    except ValueError as error:
        raise SystemExit(str(error)) from error
    commit = full_commit[:9]
    out.mkdir(parents=True, exist_ok=True)
    notes_file = Path(__file__).resolve().parent.parent / "docs" / "descargas" / "novedades.txt"
    notes = [line.strip() for line in notes_file.read_text(encoding="utf-8").splitlines() if line.strip()] \
        if notes_file.is_file() else []
    news = ("<h2>Novedades de esta versión</h2><ul>" +
            "".join(f"<li>{html.escape(n)}</li>" for n in notes) + "</ul>") if notes else ""
    apk_dir = out / "apk"
    manifest = {
        "version": version,
        "version_code": version_code,
        "commit": commit,
        "release_notes": notes,
        "min_version_code": MIN_SUPPORTED_VERSION_CODE,
        "certificate_sha256": "06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e",
        "perfiles": [],
    }
    sums = []
    for slug, filename, label, about in PROFILES:
        apk = apk_dir / filename
        if not apk.is_file() or apk.stat().st_size < 1_000_000:
            raise SystemExit(f"Falta o está vacío: {apk}")
        digest = sha256(apk)
        size_mb = apk.stat().st_size / 1_048_576
        sums.append(f"{digest}  {filename}")
        page_url = f"{BASE_URL}/{slug}/"
        apk_url = f"{BASE_URL}/apk/{filename}"
        manifest["perfiles"].append(
            {"perfil": slug, "archivo": filename, "pagina": page_url, "apk": apk_url,
             "sha256": digest, "bytes": apk.stat().st_size}
        )
        title = f"Descargar ALERTA EC {version} · {label}"
        description = f"{about} Alertas de clima, lluvia y riesgos de Ecuador. APK {size_mb:.0f} MB."
        # Se descarga sola al abrir el enlace; el botón queda por si el navegador la bloquea.
        refresh = f'<meta http-equiv="refresh" content="1;url=../apk/{filename}">\n'
        body = head(title, description, page_url, refresh) + f"""
<img class="hero" src="../og-alertaec.jpg" alt="ALERTA EC">
<h1>ALERTA EC · {html.escape(label)}</h1>
<p>{html.escape(about)} La descarga empieza sola en un momento.</p>
{news}
<a class="btn" href="../apk/{filename}" download>⬇ Descargar APK ({size_mb:.0f} MB)</a>
{STEPS}
<p><small>Versión {html.escape(version)} · commit {html.escape(commit)}<br>SHA-256: {digest}</small></p>
<p><a href="../">¿Otro equipo? Ver las 4 versiones</a></p>
</main>


<style id="click-neon-ui">a[href],button,.support-box a,.support-box li a,#extra-landing a,#landing-extra a,.share a,.share button,.btn{{display:inline-flex !important;align-items:center !important;justify-content:center !important;gap:6px !important;background:#111820 !important;color:#eef3f7 !important;border:1px solid #00f5ff !important;border-radius:12px !important;padding:9px 14px !important;margin:4px 6px 4px 0 !important;text-decoration:none !important;font-weight:600 !important;font-size:.92rem !important;box-shadow:0 0 8px rgba(0,245,255,.25) !important;cursor:pointer !important}}a[href]:hover,button:hover,.support-box a:hover,.support-box li a:hover,#extra-landing a:hover,#landing-extra a:hover,.share a:hover,.share button:hover,.btn:hover{{border-color:#54e0c7 !important;box-shadow:0 0 14px rgba(0,245,255,.55) !important}}.support-box ul,#extra-landing ul,#landing-extra ul,.share{{display:flex !important;flex-wrap:wrap !important;gap:8px !important;padding-left:0 !important;list-style:none !important}}pre,code{{max-width:100% !important;white-space:pre-wrap !important;word-break:break-word !important}}</style>
</body></html>
"""
        (out / slug).mkdir(parents=True, exist_ok=True)
        (out / slug / "index.html").write_text(body, encoding="utf-8")

    cards = "".join(
        f'<div class="card"><h2>{html.escape(label)}</h2><p>{html.escape(about)}</p>'
        f'<a class="btn" href="{slug}/">Descargar</a><small>{BASE_URL}/{slug}/</small></div>'
        for slug, _, label, about in PROFILES
    )
    if build_web_iphone(out, version):
        cards += (
            '<div class="card"><h2>iPhone · Web App oficial</h2><p>Para iPhone y iPad: clima, índice de riesgo de lluvia, '
            'mapa y reportes de la comunidad desde Safari. Se instala con Compartir → «Agregar a inicio».</p>'
            f'<a class="btn" href="iphone/">Abrir en iPhone</a><small>{BASE_URL}/iphone/</small></div>'
        )
    index = head(
        f"ALERTA EC {version} · Descargas",
        "Descarga ALERTA EC para celular, Smart TV o TV Box, o úsala en iPhone. Alertas de clima y riesgos de Ecuador.",
        f"{BASE_URL}/",
    ) + f"""
<img class="hero" src="og-alertaec.jpg" alt="ALERTA EC">
<h1>Descargar ALERTA EC {html.escape(version)}</h1>
<p>Elige tu equipo. Si no sabes cuál, usa «Celular (recomendado)». En iPhone, abre la Web App.</p>
{cards}
{news}
{STEPS}
<section class="card" id="compartir-app">
  <h2>
    <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2"><circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/><path d="M8.59 13.51l6.83 3.98M15.41 6.51l-6.82 3.98"/></svg>
    Compartir y acceso rápido
  </h2>
  <p>Envía la descarga directa de ALERTA EC o ábrela en Obtainium o Web App para iPhone.</p>
  <div class="share-grid">
    <a class="action-btn" href="https://api.whatsapp.com/send?text=Descarga%20ALERTA%20EC%20para%20Ecuador%3A%20https%3A%2F%2Fclicktvdigital.github.io%2FAlerta-EC%2F" target="_blank" rel="noopener">
      <svg viewBox="0 0 24 24" fill="#25D366"><path d="M12 2a10 10 0 0 0-8.66 15l-1.2 4.38 4.5-1.18A10 10 0 1 0 12 2zm5.2 14.1c-.22.62-1.3 1.18-1.8 1.25-.46.07-1.05.1-1.7-.1-.4-.13-.9-.3-1.54-.58-2.7-1.17-4.47-3.9-4.6-4.08-.14-.18-1.1-1.46-1.1-2.78 0-1.32.7-1.97.94-2.24.25-.27.54-.34.72-.34h.52c.17 0 .4-.06.62.48.23.56.78 1.9.85 2.04.07.14.11.3.02.48-.09.18-.13.3-.26.45-.13.16-.27.35-.39.47-.13.13-.26.27-.11.53.14.26.64 1.06 1.38 1.72.95.84 1.75 1.1 2 1.23.25.12.4.1.55-.06.15-.16.63-.73.8-.98.17-.25.34-.21.57-.13.23.09 1.48.7 1.74.82.25.13.42.19.48.3.06.1.06.62-.16 1.24z"/></svg>
      <span>WhatsApp</span>
    </a>
    <a class="action-btn" href="https://t.me/share/url?url=https%3A%2F%2Fclicktvdigital.github.io%2FAlerta-EC%2F&text=ALERTA%20EC%20Ecuador" target="_blank" rel="noopener">
      <svg viewBox="0 0 24 24" fill="#29B6F6"><path d="M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20zm4.64 6.86-1.55 7.3c-.11.52-.42.65-.86.4l-2.38-1.75-1.15 1.11c-.13.13-.23.23-.48.23l.17-2.42 4.41-3.98c.19-.17-.04-.27-.3-.1l-5.45 3.43-2.35-.73c-.51-.16-.52-.51.11-.76l9.18-3.54c.42-.16.8.1.67.74z"/></svg>
      <span>Telegram</span>
    </a>
    <a class="action-btn" href="https://www.facebook.com/sharer/sharer.php?u=https%3A%2F%2Fclicktvdigital.github.io%2FAlerta-EC%2F" target="_blank" rel="noopener">
      <svg viewBox="0 0 24 24" fill="#1877F2"><path d="M12 2a10 10 0 1 0 1.56 19.88v-7.03h-2.34V12h2.34V9.79c0-2.32 1.38-3.6 3.5-3.6 1.01 0 2.07.18 2.07.18v2.28h-1.17c-1.15 0-1.51.71-1.51 1.45V12h2.57l-.41 2.85h-2.16v7.03A10 10 0 0 0 12 2z"/></svg>
      <span>Facebook</span>
    </a>
    <a class="action-btn" href="https://twitter.com/intent/tweet?url=https%3A%2F%2Fclicktvdigital.github.io%2FAlerta-EC%2F&text=ALERTA%20EC%20Ecuador" target="_blank" rel="noopener">
      <svg viewBox="0 0 24 24" fill="#e8f1f8"><path d="M18.24 2.25h3.3l-7.22 8.25 8.5 11.25h-6.66l-5.21-6.82-5.97 6.82H1.68l7.73-8.83L1.25 2.25h6.83l4.71 6.23 5.45-6.23zm-1.16 17.52h1.83L7.08 4.13H5.12l11.96 15.64z"/></svg>
      <span>X</span>
    </a>
    <button type="button" class="action-btn" onclick="navigator.clipboard.writeText('https://clicktvdigital.github.io/Alerta-EC/').then(()=>{{document.getElementById('ok-link').textContent='¡Enlace copiado!'}})">
      <svg viewBox="0 0 24 24" fill="none" stroke="#00e5ff" stroke-width="2"><rect x="9" y="9" width="13" height="13" rx="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/></svg>
      <span>Copiar enlace</span>
    </button>
    <a class="action-btn" href="obtainium://add/https://github.com/clicktvdigital/Alerta-EC">
      <svg viewBox="0 0 24 24" fill="none" stroke="#3ce8c6" stroke-width="2"><path d="M12 3v12m0 0-4-4m4 4 4-4"/><path d="M4 17v2a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-2"/></svg>
      <span>Obtainium</span>
    </a>
  </div>
  <div class="adb-toolbar"><span class="status-ok" id="ok-link"></span></div>
</section>

<section class="card" id="instalar-adb">
  <h2>
    <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="#00e5ff" stroke-width="2"><polyline points="4 17 10 11 4 5"/><line x1="12" y1="19" x2="20" y2="19"/></svg>
    Instalar o actualizar por ADB
  </h2>
  <p>Ideal para Smart TV, TV Box o instalación desde PC/Termux por red local. Copia el bloque completo con un toque:</p>
  <div class="adb-box">
    <pre id="adb-cmd-block">adb connect 192.168.100.11:5555
adb -s 192.168.100.11:5555 install -r alertaec-tv-fhd-armeabi-v7a.apk</pre>
  </div>
  <div class="adb-toolbar">
    <button type="button" class="copy-btn" onclick="const t=document.getElementById('adb-cmd-block').innerText;navigator.clipboard.writeText(t).then(()=>{{document.getElementById('ok-adb').textContent='¡Código ADB copiado!'}})">
      <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2"><rect x="9" y="9" width="13" height="13" rx="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/></svg>
      <span>Copiar código ADB</span>
    </button>
    <span class="status-ok" id="ok-adb"></span>
  </div>
</section>

<section class="card" id="pagos-apoyo">
  <h2>
    <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="#3ce8c6" stroke-width="2"><rect x="2" y="5" width="20" height="14" rx="2"/><line x1="2" y1="10" x2="22" y2="10"/></svg>
    Apoyar ALERTA EC — CLICK TV DIGITAL
  </h2>
  <p>Elige tu método de pago o apoyo directo con los canales oficiales de CLICK TV DIGITAL:</p>
  <div class="grid-2">
    <a class="pay-card" href="https://www.paypal.com/ncp/payment/9XTVG6H4YU6JY" target="_blank" rel="noopener noreferrer">
      <span class="pay-left">
        <svg viewBox="0 0 24 24" fill="#0070BA"><path d="M7.08 21.5H4.4a.6.6 0 0 1-.59-.7L6.3 5.2a.7.7 0 0 1 .69-.58h5.74c2.38 0 4.02 1.12 3.74 3.52-.23 1.98-1.45 3.45-3.44 3.85-.47.1-.98.14-1.54.14H9.12l-.96 6.08a.7.7 0 0 1-.69.58h-.39zm10.6-12.1c-.18 2.42-1.76 4.46-4.49 4.96-.52.1-1.08.14-1.7.14h-1.4l-.82 5.2h2.28a.65.65 0 0 0 .64-.54l.56-3.54a.65.65 0 0 1 .64-.54h1.18c2.65 0 4.47-1.26 4.74-3.82.15-1.44-.44-2.55-1.63-3.12z"/></svg>
        <span><span class="pay-title">PayPal</span><span class="pay-sub">Aporte en línea seguro</span></span>
      </span>
      <span class="badge">Abrir</span>
    </a>

    <a class="pay-card" href="https://ppls.me/izAAuu8fptGHF6uZBV9L4Q" target="_blank" rel="noopener noreferrer">
      <span class="pay-left">
        <svg viewBox="0 0 24 24" fill="#FF6B00"><rect x="3" y="4" width="18" height="16" rx="4"/><path d="M8 12h8M12 8v8" stroke="#fff" stroke-width="2.2" stroke-linecap="round"/></svg>
        <span><span class="pay-title">PayPhone</span><span class="pay-sub">Pago rápido desde Ecuador</span></span>
      </span>
      <span class="badge">Abrir</span>
    </a>

    <a class="pay-card" href="https://pagar.deuna.app/H92p/person?id=v1e_WT373U4AKPZ46YWW" target="_blank" rel="noopener noreferrer">
      <span class="pay-left">
        <svg viewBox="0 0 24 24" fill="#FFD100"><rect x="3" y="3" width="18" height="18" rx="4"/><circle cx="12" cy="12" r="4.5" fill="#111820"/></svg>
        <span><span class="pay-title">Banco Pichincha</span><span class="pay-sub">Transferencia / enlace directo</span></span>
      </span>
      <span class="badge">Abrir</span>
    </a>

    <a class="pay-card" href="https://pagar.deuna.app/H92p/person/payment?id=858a7565a7fa5e9bc2302b7836e1fdf2d8635300" target="_blank" rel="noopener noreferrer">
      <span class="pay-left">
        <svg viewBox="0 0 24 24" fill="#E91E63"><rect x="3" y="3" width="18" height="18" rx="5"/><path d="M8 12.5 11 15.5 16.5 9" stroke="#fff" stroke-width="2.2" fill="none" stroke-linecap="round" stroke-linejoin="round"/></svg>
        <span><span class="pay-title">Deuna · Pichincha</span><span class="pay-sub">Pago QR / enlace Deuna</span></span>
      </span>
      <span class="badge">Abrir</span>
    </a>

    <a class="pay-card" href="https://app.binance.com/uni-qr/RMqefYgh" target="_blank" rel="noopener noreferrer">
      <span class="pay-left">
        <svg viewBox="0 0 24 24" fill="#F3BA2F"><path d="M12 3 8.5 6.5 12 10l3.5-3.5L12 3zm-5 5L3.5 11.5 7 15l3.5-3.5L7 8zm10 0-3.5 3.5L17 15l3.5-3.5L17 8zM12 14l-3.5 3.5L12 21l3.5-3.5L12 14z"/></svg>
        <span><span class="pay-title">Binance Pay</span><span class="pay-sub">Aporte con cripto / saldo</span></span>
      </span>
      <span class="badge">Abrir</span>
    </a>

    <a class="pay-card" href="https://github.com/sponsors/clicktvdigital" target="_blank" rel="noopener noreferrer">
      <span class="pay-left">
        <svg viewBox="0 0 24 24" fill="#EA4AAA"><path d="M12 21s-7.5-4.7-9.5-9.4C1 8.1 3.2 5 6.5 5c2 0 3.7 1 4.5 2.4C11.8 6 13.5 5 15.5 5 18.8 5 21 8.1 21.5 11.6 19.5 16.3 12 21 12 21z"/></svg>
        <span><span class="pay-title">GitHub Sponsors</span><span class="pay-sub">@clicktvdigital</span></span>
      </span>
      <span class="badge">Abrir</span>
    </a>

    <a class="pay-card" href="https://www.patreon.com/clicktvdigital" target="_blank" rel="noopener noreferrer">
      <span class="pay-left">
        <svg viewBox="0 0 24 24" fill="#FF424D"><circle cx="14.5" cy="9.5" r="5.5"/><rect x="4" y="4" width="3" height="16"/></svg>
        <span><span class="pay-title">Patreon</span><span class="pay-sub">Apoyo recurrente mensual</span></span>
      </span>
      <span class="badge">Abrir</span>
    </a>
  </div>
</section>
</main></body></html>
"""
    (out / "index.html").write_text(index, encoding="utf-8")
    (apk_dir / "SHA256SUMS.txt").write_text("\n".join(sums) + "\n", encoding="utf-8")
    (out / "version.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2), encoding="utf-8")
    (out / ".nojekyll").write_text("", encoding="utf-8")
    print(json.dumps(manifest, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
