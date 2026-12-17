#!/usr/bin/env python3
"""Auditor autónomo determinista de ALERTA EC; no simula agentes LLM."""
from __future__ import annotations
import argparse, datetime as dt, json, os, re, subprocess, sys
from pathlib import Path

ROLES = [
 ("android-architect", "Arquitectura Android", [r"app/src/main/.+\.kt$", r"app/src/main/.+\.java$", r"(^|/)build\.gradle(\.kts)?$", r"gradle/libs\.versions\.toml$"], ["android-autonomous-auditor","systematic-debugging","writing-plans","test-driven-development","agp-9-upgrade"]),
 ("ui-ux-engineer", "Interfaz y accesibilidad", [r"app/src/main/.+/(ui|compose|view|layout).+", r"app/src/main/res/(layout|drawable|values)/.+"], ["emil-design-eng","edge-to-edge","jetpack-compose-performance"]),
 ("android-tv-specialist", "Android TV y control remoto", [r".*(tv|leanback|focus|remote|dpad).*", r"app/src/main/.+/(ui|view|compose)/.+"], ["leanback-to-compose-tv-migration","android-cli","android-profiler","android-automator"]),
 ("mobile-specialist", "Experiencia móvil", [r".*(notification|widget|permission|intent|mobile).*", r"app/src/main/AndroidManifest\.xml$", r"app/src/main/.+\.kt$"], ["android-permissions-security","android-intent-security","android-profiler","anr-audit-and-fix","android-automator"]),
 ("qa-engineer", "Calidad y pruebas", [r"app/src/test/.+", r"app/src/androidTest/.+", r"scripts/(test|validate|ci)/.+", r"\.github/workflows/.+"], ["testing-setup","test-driven-development","post-patch-validation","verification-before-completion","firebase-apk-scanner"]),
 ("weather-maps-specialist", "Meteorología y mapas", [r".*(weather|map|inamhi|location|alert|forecast).*"], ["android-autonomous-auditor","systematic-debugging","variant-analysis","android-automator"]),
 ("security-release-auditor", "Seguridad y distribución", [r"\.github/workflows/.+", r"app/src/main/AndroidManifest\.xml$", r".*build\.gradle(\.kts)?$", r"scripts/.+(release|apk|ota|sign).*"], ["agentic-actions-auditor","supply-chain-risk-auditor","codeql","semgrep","variant-analysis","sharp-edges","r8-analyzer"]),
 ("data-territorial-specialist", "Datos territoriales y calidad de fuentes", [r".*(geo|territor|dataset|shapefile|geojson|postal|parroqu|canton|provincia|elevat|osm|iedg|msp|mineduc).*", r"app/src/main/.+/(location|map|weather)/.+"], ["systematic-debugging","variant-analysis","android-autonomous-auditor"]),
 ("performance-reliability-specialist", "Rendimiento y confiabilidad", [r".*(benchmark|baselineprofile|startup|performance|profiler|memory|anr|crash|MainActivity|compose).*", r"app/src/test/.+", r"app/src/androidTest/.+"], ["android-profiler","anr-audit-and-fix","jetpack-compose-performance","r8-analyzer","post-patch-validation"]),
]
SKILL_ROOT = Path(".agents/skills")

def run(cmd, cwd, timeout=900):
    try:
        p=subprocess.run(cmd,cwd=cwd,text=True,stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=timeout)
        return {"ok":p.returncode==0,"code":p.returncode,"output":p.stdout[-12000:]}
    except FileNotFoundError:
        return {"ok":False,"code":127,"output":"Comando no instalado"}
    except subprocess.TimeoutExpired as e:
        out=e.stdout or ""
        if isinstance(out,bytes): out=out.decode("utf-8","replace")
        return {"ok":False,"code":124,"output":str(out)+"\nTiempo de espera agotado"}

def main():
    ap=argparse.ArgumentParser()
    ap.add_argument("--root",default=".")
    ap.add_argument("--no-validators",action="store_true")
    args=ap.parse_args()
    root=Path(args.root).resolve()
    os.chdir(root)
    if not (root/".git").exists() and not (root/".git").is_file():
        print("ERROR: no se detectó un repositorio Git",file=sys.stderr); return 2
    stamp=dt.datetime.now(dt.timezone.utc).strftime("%Y%m%d-%H%M%S")
    out=root/"build"/"alerta-ec-multiagent"/stamp
    out.mkdir(parents=True,exist_ok=True)
    def git(*a): return run(["git",*a],root,60)
    branch=git("branch","--show-current"); head=git("rev-parse","HEAD"); status=git("status","--short","--branch")
    (out/"git-status.txt").write_text(status["output"],encoding="utf-8")
    # Graphify se consulta antes de enumerar o leer fuentes del proyecto.
    tools={}
    if shutil_which("graphify"):
        if (root/"graphify-out/graph.json").exists():
            tools["graphify_update"]=run(["graphify","update","."],root,900)
        else:
            tools["graphify_build"]=run(["graphify","."],root,900)
        tools["graphify_query"]=run(["graphify","query","Arquitectura y flujos principales de ALERTA EC: móvil, TV, meteorología, mapas, notificaciones y OTA","--budget","3500"],root,180)
        (out/"graphify.txt").write_text(tools.get("graphify_query",{}).get("output",""),encoding="utf-8")
    else:
        tools["graphify"]={"ok":False,"code":127,"output":"No instalado; auditoría estática continúa."}
    if shutil_which("jcodemunch-mcp"):
        tools["jcodemunch_index"]=run(["jcodemunch-mcp","index",str(root)],root,900)
        tools["jcodemunch_list"]=run(["jcodemunch-mcp","list-repos"],root,120)
        if not tools["jcodemunch_list"]["ok"]:
            tools["jcodemunch_list"]=run(["jcodemunch-mcp","list"],root,120)
    else:
        tools["jcodemunch"]={"ok":False,"code":127,"output":"No instalado; auditoría estática continúa."}
    # Enumeración de rutas solo después del intento Graphify.
    ignored={".git",".gradle","build","graphify-out",".idea"}
    files=[]
    for p in root.rglob("*"):
        if not p.is_file() or any(part in ignored for part in p.relative_to(root).parts): continue
        files.append(p.relative_to(root).as_posix())
    reports=[]
    for slug,title,patterns,skills in ROLES:
        cfg=root/".claude"/"agents"/(slug+".md")
        config_present=cfg.is_file()
        declared=[]
        if config_present:
            raw=cfg.read_text(encoding="utf-8",errors="replace")
            m=re.search(r"(?ms)^skills:\s*\n((?:\s+-\s+[^\n]+\n?)+)",raw)
            if m: declared=[x.strip() for x in re.findall(r"^\s+-\s+(.+)$",m.group(1),re.M)]
        loaded=[]
        missing=[]
        for skill in (declared or skills):
            sp=SKILL_ROOT/skill/"SKILL.md"
            (loaded if sp.is_file() else missing).append(skill)
            if sp.is_file(): sp.read_text(encoding="utf-8",errors="replace")
        matched=[f for f in files if any(re.search(p,f,re.I) for p in patterns)]
        checks=[]
        checks.append(("perfil", "PASS" if config_present else "WARN", str(cfg.relative_to(root)) if config_present else "Falta definición del perfil"))
        checks.append(("skills", "PASS" if loaded else "WARN", "Leídos: "+(", ".join(loaded) if loaded else "ninguno")+(("; no encontrados: "+", ".join(missing)) if missing else "")))
        checks.append(("alcance", "PASS" if matched else "WARN", f"{len(matched)} rutas relacionadas; muestra: "+", ".join(matched[:12])))
        # Reglas concretas adicionales, siempre informadas como comprobaciones estáticas.
        if slug=="android-architect":
            required=["gradlew","app/build.gradle","app/build.gradle.kts"]
            checks.append(("build Android","PASS" if any((root/x).exists() for x in required) else "WARN","Se localizó wrapper/build Android" if any((root/x).exists() for x in required) else "No se localizó build Android esperado"))
        elif slug=="ui-ux-engineer":
            checks.append(("recursos UI","PASS" if any("/res/" in "/"+f for f in matched) or any("/compose/" in "/"+f for f in matched) else "WARN","Rutas UI detectadas: "+str(len(matched))))
        elif slug=="android-tv-specialist":
            checks.append(("rutas TV/foco","PASS" if any(re.search(r"tv|focus|dpad|leanback|remote",f,re.I) for f in matched) else "WARN","Coincidencias de TV/foco: "+str(sum(bool(re.search(r"tv|focus|dpad|leanback|remote",f,re.I)) for f in matched))))
        elif slug=="mobile-specialist":
            checks.append(("manifest/permisos","PASS" if "app/src/main/AndroidManifest.xml" in files else "WARN","Manifest principal "+("presente" if "app/src/main/AndroidManifest.xml" in files else "no localizado")))
        elif slug=="qa-engineer":
            checks.append(("pruebas","PASS" if any(f.startswith("app/src/test/") for f in files) else "WARN","Pruebas JVM "+("localizadas" if any(f.startswith("app/src/test/") for f in files) else "no localizadas")))
        elif slug=="weather-maps-specialist":
            checks.append(("meteorología/mapas","PASS" if matched else "WARN","Rutas relacionadas: "+str(len(matched))))
        elif slug=="security-release-auditor":
            wf=[f for f in files if f.startswith(".github/workflows/")]
            checks.append(("workflows","PASS" if wf else "WARN","Workflows detectados: "+str(len(wf))))
        elif slug=="data-territorial-specialist":
            docs=[f for f in matched if f.endswith((".md",".json",".csv",".geojson",".shp",".gpkg"))]
            checks.append(("fuentes y datasets","PASS" if docs else "WARN","Rutas de datos/documentación territorial: "+str(len(docs))))
        elif slug=="performance-reliability-specialist":
            tests=[f for f in files if f.startswith(("app/src/test/","app/src/androidTest/"))]
            checks.append(("evidencia de pruebas","PASS" if tests else "WARN","Archivos de pruebas localizados: "+str(len(tests))))
        verdict="PASS" if all(s=="PASS" for _,s,_ in checks) else "WARN"
        body=[f"# {title} — {slug}","",f"**Resultado:** {verdict} (auditoría estática; no es un agente LLM ni sustituye revisión humana).","",f"**Definición:** {'presente' if config_present else 'no encontrada'}",f"**Skills leídos:** {', '.join(loaded) if loaded else 'ninguno'}",f"**Skills ausentes:** {', '.join(missing) if missing else 'ninguno'}","", "## Comprobaciones"]
        for name,state,detail in checks: body.append(f"- [{state}] **{name}:** {detail}")
        body += ["","## Límite","Este perfil detecta estructura y señales estáticas. No afirma pruebas de interfaz, rendimiento, seguridad dinámica ni comportamiento físico."]
        (out/(slug+".md")).write_text("\n".join(body)+"\n",encoding="utf-8")
        reports.append({"id":slug,"title":title,"status":verdict,"skills_loaded":loaded,"skills_missing":missing,"files_matched":len(matched),"checks":[{"name":n,"status":s,"detail":d} for n,s,d in checks]})
    validations={}
    if not args.no_validators:
        for label,cmd in [
          ("validate_alerta_ec",["python3","-I","scripts/validate_alerta_ec.py"]),
          ("test_phase6",["python3","scripts/test_alerta_ec_phase6.py"]),
          ("git_diff_check",["git","diff","--check"]),
        ]:
            if label!="git_diff_check" and not (root/cmd[-1]).is_file():
                validations[label]={"ok":False,"code":2,"output":"Archivo no disponible"}
            else: validations[label]=run(cmd,root,900)
    summary={"repository":str(root),"branch":branch["output"].strip(),"head":head["output"].strip(),"git_status":status["output"],"tools":tools,"profiles":reports,"validations":validations,"generated_at_utc":stamp,"note":"Nueve perfiles de auditoría determinista; no se simularon agentes LLM."}
    (out/"informe-multiagente.json").write_text(json.dumps(summary,ensure_ascii=False,indent=2),encoding="utf-8")
    md=["# ALERTA EC — Auditoría autónoma", "",f"- Rama: `{summary['branch']}`",f"- Commit: `{summary['head']}`",f"- Evidencia: `{out.relative_to(root)}`","","## Herramientas"]
    for k,v in tools.items(): md.append(f"- **{k}:** {'PASS' if v['ok'] else 'NOT AVAILABLE / WARN'} — {v['output'][:350].replace(chr(10),' ')}")
    md += ["","## Nueve perfiles"]
    for p in reports: md.append(f"- **{p['title']} ({p['id']}):** {p['status']}; {p['files_matched']} rutas; skills leídos: {len(p['skills_loaded'])}. Informe: `{p['id']}.md`")
    md += ["","## Validaciones"]
    for k,v in validations.items(): md.append(f"- **{k}:** {'PASS' if v['ok'] else 'FAIL / NOT RUN'} (código {v['code']})")
    md += ["","## Seguridad y límites","- No se modificó código de la aplicación ni se ejecutó ADB sobre dispositivos físicos.","- No se instalaron APK, no se publicaron Releases y no se cambiaron package, firma, secretos o versionCode.","- Los nueve perfiles son auditorías deterministas; no son modelos LLM. Graphify/JCodeMunch son herramientas de análisis, no agentes.","- Para validar el teléfono, usar el APK Debug generado por GitHub Actions y la sesión ADB local autorizada."]
    (out/"informe-multiagente.md").write_text("\n".join(md)+"\n",encoding="utf-8")
    print("\n".join(md))
    print(f"\nINFORMES: {out}")
    failed=[v for v in validations.values() if not v["ok"]]
    return 1 if failed else 0

def shutil_which(cmd):
    from shutil import which
    return which(cmd) is not None

if __name__=="__main__": raise SystemExit(main())
