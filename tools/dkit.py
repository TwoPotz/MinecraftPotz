"""Ayudas comunes para las construcciones de la expansion."""
import glob, os
from voxkit import *
import voxkit as V
import dungeons as D
from dungeons import spire, battlement, pillars, dais
from realms import ball, curve, line, chain, stamp, flip_state
import ruins as RU
SITE = {r['id']: (10 + i, r) for i, r in enumerate(RU.RUINS)}; SITE.update({m['id']: (50 + i, m) for i, m in enumerate(RU.MYTHS)})
TAU = 2 * math.pi; cos, sin, pi = math.cos, math.sin, math.pi
JAR = '/tmp/claude-0/s/553330659291/scratchpad/mcjar/assets/minecraft/'
def avgcol(n):
    """Color medio de la textura vanilla: solo para los renders de revision."""
    for t in (n, n + '_top', n + '_side', n.replace('_wood', '_log'), n.replace('_hyphae', '_stem'), n.replace('_block', ''), n + '_front', n + '_block', n + 's', n.replace('waxed_', ''), n.replace('_carpet', '_wool'), n.replace('smooth_', '') + '_bottom', n.replace('smooth_', '') + '_top', n + '_0', n + '_still', n.replace('infested_', '')):
        p = JAR + f'textures/block/{t}.png'
        if os.path.exists(p):
            a = np.array(Image.open(p).convert('RGBA')).reshape(-1, 4).astype(float); a = a[a[:, 3] > 60]
            if len(a): return ''.join('%02x' % int(v) for v in a[:, :3].mean(0))
def learn(b):
    """Completa la tabla de color y devuelve los bloques que no existen."""
    bad = []
    for n in b.pal[2:]:
        if n[0] == '!': continue
        k = n.split('[')[0]
        if os.path.isdir(JAR) and not os.path.exists(JAR + f'blockstates/{k}.json'): bad.append(k)
        if V.color(n) == (255, 0, 200):
            r = k
            for s in ('_stairs', '_slab', '_wall', '_fence', '_trapdoor'):
                if r.endswith(s): r = r[:-len(s)]; r = r if avgcol(r) else r + 's' if avgcol(r + 's') else r + '_planks'
            c = avgcol(r); V.COL[k] = c or 'ff00c8'
    return bad
def begin(name, W, H, D_, g):
    n, s = SITE[name]; b = B(name, W, H, D_, g, 100 + n); b.n, b.mobs, b.t, b.k = n, s['mobs'], s['tier'] + 1, 0; return b
def sp(b, *pts):
    for x, y, z in pts: b.spawner(round(x), y, round(z), b.mobs[b.k % len(b.mobs)]); b.k += 1
def ch(b, *pts):
    for x, y, z, f in pts: b.chest(round(x), y, round(z), f, b.t)
def stage(b, cx, cz, y, mats): dais(b, cx, cz, y, mats, b.n)
def pad(b, cx, cz, r, mats, d=4, extra=2): b.cyl(cx, cz, r, b.g - d, b.g - 1, mats); b.clearc(cx, cz, r + extra)
def road(b, x0, x1, z1, mats): b.box(x0, b.g - 2, 0, x1, b.g - 1, z1, mats); b.clear(x0 - 1, 0, x1 + 1, z1)
def below(b, cx, cz, r, h, wall, fl, round_=True):
    """Sala subterranea: suelo en y=1, primer nivel libre y=2, techo en h."""
    if round_: b.cyl(cx, cz, r, 0, h + 1, wall); b.cyl(cx, cz, r - 2, 2, h - 1, AIR); b.cyl(cx, cz, r - 2, 1, 1, fl)
    else: b.room(cx - r, 1, cz - r, cx + r, h, cz + r, wall, fl)
def down(b, x0, x1, z, st, base, d='n', y=2):
    """Escalera recta desde y (abajo) hasta la superficie, subiendo hacia d; z = coordenada del primer peldano."""
    b.stair(x0, x1, y, z, d, b.g - y, st, base, 5)
def pol(cx, cz, r, a): return round(cx + cos(a) * r), round(cz + sin(a) * r)
def ringof(b, cx, cz, r, n, f, a0=0):
    for i in range(n): x, z = pol(cx, cz, r, a0 + i * TAU / n); f(i, x, z)
def torus(b, cx, cy, cz, R, r, mat, axis='y', only=None, a0=0, a1=TAU):
    n = int(R * abs(a1 - a0) * 1.5) + 4; f = dict(y=lambda a: (cx + cos(a) * R, cy, cz + sin(a) * R), z=lambda a: (cx + cos(a) * R, cy + sin(a) * R, cz), x=lambda a: (cx, cy + sin(a) * R, cz + cos(a) * R))[axis]
    curve(b, lambda u: f(a0 + (a1 - a0) * u), n, r, mat, only)
def polar_(b, cx, cz): return np.sqrt((b.X - cx) ** 2 + (b.Z - cz) ** 2), np.arctan2(b.Z - cz, b.X - cx)
def tree(b, x, y, z, h, trunk, leaf, r=5, br=5, drop=0):
    line(b, (x, y, z), (x + h * .1, y + h, z + h * .06), lambda u=0: 1, trunk) if False else curve(b, lambda u: (x + sin(u * 2) * h * .12, y + h * u, z), int(h * 1.5), lambda u: 1.9 - 1.1 * u, trunk)
    for i in range(br):
        a = i * TAU / br + h; q = (x + sin(1.6) * h * .12 + cos(a) * r, y + h * (.75 + i % 3 * .12), z + sin(a) * r); line(b, (x + sin(1.4) * h * .12, y + h * .65, z), q, .7, trunk); b.ell(q[0], q[1], q[2], r * .8, r * .5, r * .8, leaf, only='empty')
        for k in range(drop): line(b, (q[0] + k * 2 - drop, q[1], q[2] + k), (q[0] + k * 2 - drop, q[1] - 3 - (k * 3 + i) % 5, q[2] + k), .4, leaf, 'empty')
def fence_gap(b, x, y, z, w=1, h=3): b.box(x - w, y, z - w, x + w, y + h, z + w, AIR)
def review(fs, argv, s=2):
    """python3 modulo.py <salida> [nombres]: rutas, bloques inexistentes y renders."""
    out = argv[1]; os.makedirs(out, exist_ok=True); ok = True
    for f in fs:
        if argv[2:] and f.__name__ not in argv[2:]: continue
        try: b = f()
        except Exception as e: import traceback; print(f.__name__, 'ERROR', traceback.format_exc()[-500:]); continue
        bad = learn(b); 
        try: cnt, miss = b.reach()
        except AssertionError as e: cnt, miss = str(e), ['INICIO']
        print(b.name, b.a.shape, int((b.a > 1).sum()), cnt, 'SIN ACCESO:' if miss else 'ok', miss[:8], 'NO EXISTE' if bad else '', bad, flush=True); render(b, f'{out}/{b.name}.png', s=s); render(b, f'{out}/{b.name}_cut.png', 'x', s=s)
