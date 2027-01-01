#!/usr/bin/env python3
"""Regenera port/patches desde dos árboles de trabajo, sin modificarlos.
Uso: python3 -I regen_patches.py <repo furniture modificado> <repo framework modificado>"""
import pathlib, re, shutil, subprocess, sys, tempfile

OUT = pathlib.Path(__file__).resolve().parent / 'patches'

def git(cwd, *args):
    return subprocess.run(['git', '-c', 'core.autocrlf=false', '-C', str(cwd), *args],
                          check=True, capture_output=True).stdout

def allowed(p):
    if p.startswith(('libs/', 'fabric/run/', 'fabric/src/generated/')):
        return False
    if '/assets/' in p:
        return False  # los assets nunca van en el parche; los adapta convert_data.py
    if '/data/' in p and '/resources/' in p:
        return False
    return p.endswith(('.java', '.gradle', '.properties', '.json', '.accesswidener'))

# Quita lo que solo existe para probar dentro del contenedor
def clean(path, t):
    if path.endswith('FurnitureMod.java') and 'furniture.audit' in t:
        t, n = re.subn(r'\n[^\n]*SERVER_STARTED\.register\(s -> \{\r?\n[^\n]*furniture\.audit[\s\S]*?\n        \}\); \}\);(?=\r?\n)', '', t)
        assert n == 1, 'no pude quitar el gancho de prueba de FurnitureMod'
    if path.endswith('.java'):
        probe = r'if\(System\.currentTimeMillis\(\)%1000<30\) Constants\.LOG\.info\("TEST.*?\);'
        t = re.sub(r'\r?\n\r?\n[ \t]*' + probe + r'(?=\r?\n)', '', t)
        t = re.sub(r' ?' + probe, '', t)
    if path.endswith('.gradle'):
        t = '\n'.join(l for l in t.split('\n')
                      if not any(k in l for k in ('name == "runServer"', 'loom.runs.client', '-Xmaxerrs')))
        t = t.replace('// JEI maven is unreachable here: JEI integration is left out of this build',
                      '// La integración con JEI y CraftTweaker queda fuera de este port')
        t = re.sub(r"maven \{ url = 'https://maven-central\.storage-download\.googleapis\.com/maven2/';[^\n]*",
                   'mavenCentral()', t)
    for bad in ('"TEST', 'furniture.audit', 'storage-download.googleapis', 'vec4(areaAlpha, length', 'fragColor = vec4(1.0, 0.0', 'fract(textureUV'):
        assert bad not in t, f'queda código de prueba en {path}: {bad}'
    return t

def make(src, ref, out):
    src = pathlib.Path(src).resolve()
    base = git(src, 'rev-parse', ref).decode().strip()
    changed = git(src, 'diff', '--no-renames', '--name-only', base).decode().split('\n')
    changed += git(src, 'ls-files', '--others', '--exclude-standard').decode().split('\n')
    with tempfile.TemporaryDirectory() as tmp:
        tmp = pathlib.Path(tmp) / 'r'
        subprocess.run(['git', 'clone', '-q', '--shared', '--no-checkout', str(src), str(tmp)], check=True)
        git(tmp, 'checkout', '-q', base)
        paths = []
        for p in filter(None, sorted(set(changed))):
            if not allowed(p):
                continue
            f = src / p
            if f.exists():
                (tmp / p).parent.mkdir(parents=True, exist_ok=True)
                data = clean(p, f.read_bytes().decode('utf-8'))
                (tmp / p).write_bytes(data.encode('utf-8'))
            elif (tmp / p).exists():
                (tmp / p).unlink()
            paths.append(p)
        git(tmp, 'add', '-A')
        patch = git(tmp, 'diff', '--cached', '--no-renames', '--ignore-space-at-eol', base)
    (OUT / out).write_bytes(patch)
    print(f'{out}: {patch.count(b"diff --git")} archivos, base {base}')
    return base

if __name__ == '__main__':
    f = make(sys.argv[1], 'origin/26.2', 'furniture-26.3.patch')
    w = make(sys.argv[2], 'HEAD', 'framework-fabric-26.3.patch')
    (OUT / 'bases.env').write_text(f'FURNITURE_BASE={f}\nFRAMEWORK_BASE={w}\n')
