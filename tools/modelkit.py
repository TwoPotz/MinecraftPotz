"""Kit de modelado: cajas estilo Minecraft + empaquetado UV + pintado procedural."""
import random, math, hashlib
from PIL import Image

def hexc(s): return tuple(int(s[i:i+2], 16) for i in (0, 2, 4))
def mix(a, b, t): return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))
def mul(c, k): return tuple(max(0, min(255, int(round(v * k)))) for v in c)

def ramp(base, accent=None):
    """5 tonos con cambio de matiz: sombras frias, luces calidas."""
    b = hexc(base) if isinstance(base, str) else base
    return [mix(mul(b, .42), (20, 10, 50), .25), mix(mul(b, .66), (30, 20, 60), .12), b,
            mix(mul(b, 1.18), (255, 240, 200), .08), mix(mul(b, 1.35), (255, 250, 225), .2)]

class Mat:
    def __init__(self, base, style='skin', accent=None, glow=False, pal=None):
        self.pal = [ramp(c) for c in pal] if pal else None
        self.r = ramp(base); self.style = style
        self.a = ramp(accent) if accent else self.r
        self.acc = hexc(accent) if accent else self.r[4]
        self.glow = glow

def vnoise(rng, w, h, cell):
    gw, gh = w // cell + 3, h // cell + 3
    g = [[rng.random() for _ in range(gw)] for _ in range(gh)]
    def f(x, y):
        fx, fy = x / cell, y / cell
        ix, iy = int(fx), int(fy); tx, ty = fx - ix, fy - iy
        a = g[iy][ix] * (1 - tx) + g[iy][ix + 1] * tx
        b = g[iy + 1][ix] * (1 - tx) + g[iy + 1][ix + 1] * tx
        return a * (1 - ty) + b * ty
    return f

def paint_face(mat, rng, face, w, h):
    """Devuelve (color, emisivo) por pixel de una cara."""
    n = vnoise(rng, w, h, 3); s = mat.style
    base = {'top': 3.0, 'bottom': 1.0, 'front': 2.3, 'back': 1.9, 'left': 2.0, 'right': 2.0}[face]
    out = {}
    crack = None
    if s in ('lava', 'void', 'rune', 'crackstone'):
        crack = set()
        for _ in range(max(1, w * h // 34)):
            x, y = rng.randrange(w), rng.randrange(h)
            for _ in range(rng.randint(3, 3 + max(w, h) // 2)):
                crack.add((x, y))
                dx, dy = rng.choice([(1, 0), (0, 1), (-1, 0), (0, 1), (1, 1)])
                x = max(0, min(w - 1, x + dx)); y = max(0, min(h - 1, y + dy))
    for y in range(h):
        for x in range(w):
            t = base + (n(x, y) - .5) * 1.7 - (y / max(1, h - 1) - .4) * (.9 if face not in ('top', 'bottom') else 0)
            edge = x in (0, w - 1) or y in (0, h - 1)
            c = None; g = False
            if s == 'metal':
                t = base + (n(x, y) - .5) * .8
                if y == 0: t += 1.1
                if x == 0: t += .5
                if y == h - 1 or x == w - 1: t -= 1.1
                if h >= 6 and y == h // 2: t -= .8
                if h >= 6 and w >= 5 and y == h // 2 - 1 and x in (1, w - 2): c = mat.a[3]
            elif s == 'bone':
                t = base + .3 + (n(x, y) - .5) * 1.5
                if rng.random() < .07: t -= 1.3
                if edge: t -= .5
            elif s == 'ribs':
                if y % 3 == 2 or (x in (0, w - 1) and w > 4 and rng.random() < .5): c = mix(mat.r[0], (0, 0, 0), .4)
                elif w > 4 and abs(x - (w - 1) / 2) < 1: t += .8
            elif s == 'fur':
                t += ((x * 7 + y * 3 + int(n(x, y) * 5)) % 4 - 1.5) * .45
                if face in ('left', 'right', 'front', 'back') and y > h * .65: t += .7
            elif s == 'scale':
                k = (x + (y // 2 % 2) * 2) % 4
                t += {0: -1, 1: .3, 2: .7, 3: .2}[k] * (.9 if y % 2 else .5)
            elif s == 'chitin':
                if y % 4 == 3: t -= 1.3
                if y % 4 == 0: t += .8
                if x == w // 2 and w > 5: t -= .7
                if rng.random() < .03: c = mat.a[3]
            elif s == 'cloth':
                t += (-.8 if (x + int(n(x, y) * 2)) % 3 == 0 else .15)
                if y == h - 1 and h > 5: c = mat.a[2]
                if y == h - 2 and h > 9 and x % 2: c = mat.a[1]
            elif s == 'tatter':
                t += (-.8 if x % 3 == 0 else .2) - y / h * 1.2
                if h > 5 and face not in ('top', 'bottom') and y > h - 2 - int(n(x, 1) * h * .45): c = 'none'
            elif s == 'stone':
                t = base + (n(x, y) - .5) * 2.2
                by = y % 5; off = (y // 5 % 2) * 3
                if by == 4 or (x + off) % 7 == 6: t -= 1.1
                elif by == 0: t += .5
            elif s == 'wood':
                t += (-1 if (x + int(n(x, y // 3) * 3)) % 4 == 0 else .3)
                if rng.random() < .05: c = mat.a[2]
            elif s == 'moss':
                if n(x, y) > .55 or y < 2 and rng.random() < .7: c = mat.a[int(1 + n(x, y) * 2.9)]
            elif s == 'crystal':
                d = (x + y) % 6
                t = base + (1.6 if d == 0 else .8 if d == 1 else -.4 if d > 3 else .2) + (n(x, y) - .5)
                if edge: t += .8
            elif s == 'eye':
                cx, cy = (w - 1) / 2, (h - 1) / 2; d = math.hypot(x - cx, y - cy) / (min(w, h) / 2)
                if face == 'front':
                    if d < .28: c = (8, 4, 12)
                    elif d < .62: c = mat.a[3 if d < .45 else 2]; g = True
                    else: c = mix(mat.r[3], mat.a[2], max(0, n(x, y) - .4))
                elif rng.random() < .13: c = mat.a[2]
            elif s == 'gold':
                t = base + .4 + (n(x, y) - .5) * .7 + (1 if (x + y) % 5 == 0 else 0)
                if y % 4 == 3: c = mat.a[2]
            elif s == 'wrap':
                t += (-1.3 if (y + (x // 5)) % 3 == 2 else .3)
            elif s in ('lava', 'void', 'rune', 'crackstone'):
                t = base - .3 + (n(x, y) - .5) * 1.8
                if edge: t -= .4
                if (x, y) in crack: c = mat.a[4 if rng.random() < .35 else 3 if rng.random() < .6 else 2]; g = True
            elif s == 'membrane':
                t += (1.2 if x % 5 == 0 else -.2) - .3
                if h > 6 and y > h - 2 - (x * 3 % 5): c = 'none'
            elif s == 'plate':  # placa con ribete, remaches y brillo diagonal
                side = face not in ('top', 'bottom')
                t = base + .1 + (n(x, y) - .5) * .8 - (y / max(1, h - 1) - .5) * (1.5 if side else 0)
                if w >= 5 and h >= 5:
                    if edge: c = mat.a[3 if y == 0 or x == 0 else 1 if y == h - 1 else 2]
                    elif x == 1 or y == 1: t -= 1.2
                    elif (x + y) % max(7, w) in (1, 2): t += .9
                    if (x, y) in ((2, 2), (w - 3, 2), (2, h - 3), (w - 3, h - 3)) and w > 7 and h > 7: c = mat.a[4]
                elif y == 0: t += 1
                elif y == h - 1: t -= 1
            elif s == 'feather':  # hileras de plumas, puntas del acento
                row, k = divmod(y + (x // 3 % 2) * 2, 5); q = x % 3
                t += {0: .9, 1: .4, 2: 0, 3: -.3, 4: -1.3}[k] + (.5 if q == 1 else -.4)
                if y > h * .62 and k < 4: c = mat.a[max(0, min(4, int(round(t))))]
                if h > 6 and face not in ('top', 'bottom') and y > h - 2 - (x * 5 % 4): c = 'none'
            elif s == 'flame':  # llama: base = punta, acento = corazon
                if face in ('top', 'bottom'): c = mat.a[2] if face == 'bottom' else 'none'
                else:
                    f = y / max(1, h - 1); q = min(1, max(0, f * 1.35 - .25 + (n(x, y) - .5) * .7)); c = mix(mat.r[2], mat.a[3], q)
                    if h > 3 and y < n(x, 1) * h * .6 - .4: c = 'none'
                g = True
            elif s == 'fade':  # degradado vertical de la base al acento
                q = min(1, max(0, (y / max(1, h - 1) - .35) * 1.6 + (n(x, y) - .5) * .5)) if face not in ('top', 'bottom') else (1 if face == 'bottom' else 0)
                if edge: t -= .4
                ti = max(0, min(4, int(round(t)))); c = mix(mat.r[ti], mat.a[ti], q)
            elif s == 'glass':  # vidriera emplomada
                if crack is None: crack = [(rng.uniform(0, w), rng.uniform(0, h), rng.choice(mat.pal)) for _ in range(max(2, w * h // 11))]
                ds = sorted((math.hypot(x + .5 - a, y + .5 - b), i) for i, (a, b, _) in enumerate(crack))
                if edge and w > 3 and h > 3 or ds[1][0] - ds[0][0] < .55: c = mat.r[1]
                else: c = crack[ds[0][1]][2][3 if n(x, y) > .5 else 2 if n(x, y) > .3 else 4]; g = True
            else:
                if edge: t -= .35
            if c is None:
                ti = max(0, min(4, int(round(t)))); c = mat.r[ti]
                j = rng.uniform(.97, 1.03); c = mul(c, j)
            if mat.glow and c != 'none': g = True
            out[x, y] = (None if c == 'none' else c, g)
    return out

class Model:
    def __init__(self, name, size=128):
        self.name, self.size = name, size
        self.parts = {}; self.order = []
        self.rng = random.Random(int(hashlib.md5(name.encode()).hexdigest()[:8], 16))
    def part(self, name, pivot=(0, 0, 0), rot=(0, 0, 0), parent=None):
        self.parts[name] = dict(name=name, parent=parent, pivot=list(pivot), rot=list(rot), cubes=[]); self.order.append(name)
        return self
    def box(self, part, o, s, mat, inflate=0, face=None, paint=None):
        """paint: {'top'|'back'|...: funcion} para pintar otras caras. face: funcion(px, w, h) que pinta la cara frontal; px(x,y,color,glow)"""
        self.parts[part]['cubes'].append(dict(o=o, s=s, mat=mat, inflate=inflate, face=face, paint=dict(paint or {}))); return self
    def pack(self):
        cubes = [c for p in self.order for c in self.parts[p]['cubes']]
        cubes.sort(key=lambda c: (-(c['s'][1] + c['s'][2]), -(c['s'][0] + c['s'][2])))
        for size in ((64, 64), (128, 64), (128, 128), (256, 128), (256, 256)):
            x = y = rowh = 0; ok = True
            for c in cubes:
                w, h, d = c['s']; bw, bh = 2 * (w + d), h + d
                if bw > size[0]: ok = False; break
                if x + bw > size[0]: x = 0; y += rowh; rowh = 0
                if y + bh > size[1]: ok = False; break
                c['uv'] = (x, y); x += bw; rowh = max(rowh, bh)
            if ok: self.tex = size; return
        raise RuntimeError('atlas lleno: ' + self.name)
    def bake(self):
        self.pack()
        img = Image.new('RGBA', self.tex, (0, 0, 0, 0)); glow = Image.new('RGBA', self.tex, (0, 0, 0, 0))
        for p in self.order:
            for c in self.parts[p]['cubes']:
                u, v = c['uv']; w, h, d = c['s']
                rects = dict(top=(d, 0, w, d), bottom=(d + w, 0, w, d), right=(0, d, d, h), front=(d, d, w, h),
                             left=(d + w, d, d, h), back=(2 * d + w, d, w, h))
                for face, (fx, fy, fw, fh) in rects.items():
                    if fw <= 0 or fh <= 0: continue
                    for (x, y), (col, g) in paint_face(c['mat'], self.rng, face, fw, fh).items():
                        if col is None: continue
                        img.putpixel((u + fx + x, v + fy + y), col + (255,))
                        if g: glow.putpixel((u + fx + x, v + fy + y), col + (255,))
                for side, fn in [('front', c['face'])] * bool(c['face']) + list((c.get('paint') or {}).items()):
                    fx, fy, fw, fh = rects[side]
                    def px(x, y, col, g=False):
                        if 0 <= x < fw and 0 <= y < fh:
                            if isinstance(col, str): col = hexc(col)
                            q = (u + fx + x, v + fy + y); img.putpixel(q, col + (255,))
                            glow.putpixel(q, col + (255,) if g else (0, 0, 0, 0))
                    fn(px, fw, fh)
        return img, glow
    def json(self):
        return dict(texture=list(self.tex), parts=[dict(name=p, parent=self.parts[p]['parent'], pivot=self.parts[p]['pivot'],
            rot=[round(math.radians(r), 5) for r in self.parts[p]['rot']],
            cubes=[dict(uv=list(c['uv']), origin=list(c['o']), size=list(c['s']), inflate=c['inflate']) for c in self.parts[p]['cubes']])
            for p in self.order])

# ---------- vista previa por software ----------
def preview(model, img, W=220, H=260, yaw=28, pitch=14, bg=(58, 62, 74)):
    import numpy as np
    def R(rx, ry, rz):
        cx, sx, cy, sy, cz, sz = math.cos(rx), math.sin(rx), math.cos(ry), math.sin(ry), math.cos(rz), math.sin(rz)
        X = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]]); Y = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]); Z = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
        return Z @ Y @ X
    view = R(math.radians(-pitch), 0, 0) @ R(0, math.radians(yaw), 0)
    mats = {}; quads = []; tex = np.array(img)
    for p in model.order:
        P = model.parts[p]; M = np.eye(4); M[:3, :3] = R(*[math.radians(a) for a in P['rot']]); M[:3, 3] = P['pivot']
        if P['parent']: M = mats[P['parent']] @ M
        mats[p] = M
        for c in P['cubes']:
            i = c['inflate']; (x, y, z), (w, h, d) = c['o'], c['s']; u, v = c['uv']
            x0, y0, z0, x1, y1, z1 = x - i, y - i, z - i, x + w + i, y + h + i, z + d + i
            F = [((x0, y0, z0), (x1, y0, z0), (x0, y1, z0), (u + d, v + d, w, h), 1.0), ((x1, y0, z1), (x0, y0, z1), (x1, y1, z1), (u + 2 * d + w, v + d, w, h), .7),
                 ((x0, y0, z1), (x0, y0, z0), (x0, y1, z1), (u, v + d, d, h), .8), ((x1, y0, z0), (x1, y0, z1), (x1, y1, z0), (u + d + w, v + d, d, h), .8),
                 ((x0, y0, z1), (x1, y0, z1), (x0, y0, z0), (u + d, v, w, d), 1.1), ((x0, y1, z1), (x1, y1, z1), (x0, y1, z0), (u + d + w, v, w, d), .5)]
            for a, b, e, r, l in F:
                quads.append([view @ (M @ np.array([*q, 1]))[:3] for q in (a, b, e)] + [r, l])
    pts = np.array([q for Q in quads for q in (Q[0], Q[1], Q[2], Q[1] + Q[2] - Q[0])])
    mn, mx = pts.min(0), pts.max(0); sc = min((W - 16) / (mx[0] - mn[0]), (H - 16) / (mx[1] - mn[1]))
    off = np.array([W / 2 - sc * (mn[0] + mx[0]) / 2, H / 2 - sc * (mn[1] + mx[1]) / 2])
    out = np.zeros((H, W, 3), np.uint8); out[:] = bg; zb = np.full((H, W), 1e9)
    for a, b, e, (tu, tv, tw, th), l in quads:
        if tw <= 0 or th <= 0: continue
        A, B, E = [q[:2] * sc + off for q in (a, b, e)]; U, V = B - A, E - A; det = U[0] * V[1] - U[1] * V[0]
        if abs(det) < 1e-6: continue
        C = np.array([A, B, E, B + E - A]); lx, ly = np.floor(C.min(0)).astype(int); hx, hy = np.ceil(C.max(0)).astype(int)
        lx, ly = max(0, lx), max(0, ly); hx, hy = min(W - 1, hx), min(H - 1, hy)
        yy, xx = np.mgrid[ly:hy + 1, lx:hx + 1]; dx, dy = xx + .5 - A[0], yy + .5 - A[1]
        s = (dx * V[1] - dy * V[0]) / det; t = (dy * U[0] - dx * U[1]) / det
        m = (s >= 0) & (s < 1) & (t >= 0) & (t < 1); z = a[2] + s * (b - a)[2] + t * (e - a)[2]
        ti = np.clip(tu + (s * tw), 0, tex.shape[1] - 1).astype(int); tj = np.clip(tv + (t * th), 0, tex.shape[0] - 1).astype(int)
        col = tex[tj, ti]; m &= (z < zb[ly:hy + 1, lx:hx + 1]) & (col[..., 3] > 100)
        zb[ly:hy + 1, lx:hx + 1][m] = z[m]; out[ly:hy + 1, lx:hx + 1][m] = np.clip(col[..., :3][m] * l, 0, 255)
    return Image.fromarray(out)

def desolapa(m, paso=.12):
    """Hincha un pelo las cajas que comparten plano con otra de la misma pieza: evita el parpadeo de caras."""
    for p in m.parts.values():
        hechas = []
        for c in p['cubes']:
            for _ in range(6):
                f = c['inflate']; a = [v - f for v in c['o']]; b = [v + s + f for v, s in zip(c['o'], c['s'])]; choca = False
                for x, y in hechas:
                    for k in range(3):
                        u, w = (k + 1) % 3, (k + 2) % 3
                        if (abs(a[k] - x[k]) < .05 or abs(b[k] - y[k]) < .05) and min(b[u], y[u]) - max(a[u], x[u]) > .3 and min(b[w], y[w]) - max(a[w], x[w]) > .3: choca = True
                if not choca: break
                c['inflate'] = round(f + paso, 3)
            f = c['inflate']; hechas.append(([v - f for v in c['o']], [v + s + f for v, s in zip(c['o'], c['s'])]))
    return m
