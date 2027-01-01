#!/usr/bin/env python3
"""Copia del jar original los assets/data que el repositorio no incluye.
Uso: python3 -I extract_resources.py <jar original> <repo furniture>"""
import pathlib, sys, zipfile

jar, repo = sys.argv[1], pathlib.Path(sys.argv[2])
dest = repo / 'fabric/src/generated/resources'
own = [repo / 'common/src/main/resources', repo / 'fabric/src/main/resources']
n = 0
with zipfile.ZipFile(jar) as z:
    for name in z.namelist():
        parts = pathlib.PurePosixPath(name).parts
        if name.endswith('/') or not name.startswith(('assets/', 'data/')) or '..' in parts:
            continue
        if any((r / name).exists() for r in own):
            continue
        (dest / name).parent.mkdir(parents=True, exist_ok=True)
        (dest / name).write_bytes(z.read(name))
        n += 1
if not n:
    sys.exit('El jar no contiene recursos: ¿es el de Furniture Refurbished?')
print(n, 'recursos extraídos')
