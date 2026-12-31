"""Texturas de objetos, armaduras y bloques."""
import math, random, hashlib
from PIL import Image
from modelkit import ramp, hexc, mul, mix, Mat, paint_face
def rngof(n): return random.Random(int(hashlib.md5(n.encode()).hexdigest()[:8], 16))
def outline(img, k=.35):
    o = img.copy(); W, H = img.size
    for y in range(H):
        for x in range(W):
            if img.getpixel((x, y))[3]: continue
            nb = [img.getpixel((x + a, y + b)) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= x + a < W and 0 <= y + b < H]
            nb = [q for q in nb if q[3]]
            if nb: o.putpixel((x, y), mul(nb[0][:3], k) + (255,))
    return o
def field(name, N, fn):
    """fn(t,s,rng) -> color|None; t: 0 (empunadura, abajo-izq) .. 1 (punta); s: desplazamiento lateral en px."""
    img = Image.new('RGBA', (N, N), (0, 0, 0, 0)); r = rngof(name); L = N * math.sqrt(2)
    for y in range(N):
        for x in range(N):
            px, py = x + .5, N - y - .5
            c = fn((px + py) / math.sqrt(2) / L, (px - py) / math.sqrt(2) * -1, r)
            if c: img.putpixel((x, y), c + (255,))
    return outline(img)
def shade(R, s, w, r):
    k = 2 + (s / max(.6, w)) * 1.6 + r.uniform(-.45, .45); return R[max(0, min(4, int(round(k))))]
def weapon(name, kind, blade, hilt, gem):
    B, H, G = ramp(blade), ramp(hilt), ramp(gem)
    def grip(t, s, r, a, b, w=1.05):
        if a <= t < b and abs(s) < w: return H[1 if int(t * 45) % 2 else 2] if s < .2 else H[3]
    def sword(t, s, r, bw=2.4, wavy=0, tip=.95):
        g = grip(t, s, r, .07, .25)
        if g: return g
        if .03 <= t < .08 and abs(s) < 1.8: return G[3]
        if .25 <= t < .30 and abs(s) < 5.2: return G[4] if abs(s) < 1.2 else H[3 if s > 0 else 2]
        if .30 <= t < tip:
            w = bw + (math.sin(t * 42) * wavy)
            if t > tip - .13: w *= (tip - t) / .13
            if abs(s) < w: return G[3] if abs(s) < .55 and t < tip - .2 else shade(B, s, w, r)
    def fn(t, s, r):
        if kind == 'sword': return sword(t, s, r)
        if kind == 'dagger': return sword(t * 1.35, s, r, 2.1, .5)
        if kind == 'great': return sword(t, s, r, 4.0, .7, .98)
        if kind == 'legend': return sword(t, s, r, 3.6, 1.3, .99)
        if kind in ('staff', 'spear', 'hammer', 'scythe'):
            top = {'staff': .74, 'spear': .7, 'hammer': .72, 'scythe': .86}[kind]
            if kind == 'staff':
                d = math.hypot((t - .82) * 45, s)
                if d < 4.1: return G[4 if (s + (t - .82) * 45) > 1.8 else 3 if d < 2.8 else 2]
                if d < 6.2 and t < .86 and d > 4.8: return B[3 if s > 0 else 2]
            if kind == 'spear' and .68 <= t < .98:
                w = 3.4 * min(1, (t - .66) / .06) * min(1, (.98 - t) / .2)
                if abs(s) < w: return G[4] if abs(s) < .6 else shade(B, s, w, r)
            if kind == 'hammer' and .66 <= t < .90 and abs(s) < 8.2: return G[3] if abs(s) < 1.6 and .73 < t < .83 else H[3] if 5.4 < abs(s) < 6.6 else shade(B, (t - .78) * 30, 4, r)
            if kind == 'scythe':
                a, b = (t - .56) * 45, s + 3.0
                d1 = math.hypot(a, b); d2 = math.hypot(a + 3.6, b + 1.2)
                if d1 < 15.5 and d2 > 13.6 and a > 1 and s > -4 + 0: return G[3] if d1 > 14.6 else shade(B, d1 - 13.5, 2, r)
            return grip(t, s, r, .04, top, 1.15)
    return field(name, 32, fn)

def shape(name, rows, pal):
    """rows: 16 cadenas; pal: caracter -> color"""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r.ljust(16)):
            if ch in pal: img.putpixel((x, y), pal[ch] + (255,))
    return img
def auto(name, inside, R, gem=None, spark=0):
    """Rellena una silueta con luz arriba-izquierda."""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); r = rngof(name)
    for y in range(16):
        for x in range(16):
            v = inside(x - 7.5, y - 7.5)
            if v:
                k = 2.2 - (x + y - 15) / 7 + r.uniform(-.5, .5); c = R[max(0, min(4, int(round(k))))]
                if v is not True: c = v
                if spark and r.random() < spark: c = (gem or R)[4]
                img.putpixel((x, y), c + (255,))
    return outline(img)
ESS = dict(bone=lambda x, y: (abs(x + y) < 2.3 and abs(x - y) < 9) or math.hypot(abs(x - y) / 1.41 - 6.2, 0) < 1.6 and abs(x + y) < 5.2 and abs(abs(x + y) - 3) < 2.0,
           shard=lambda x, y: abs(x * .9 + y * .35) < 3.6 - abs(y) * .38 or (abs(x - 3.5) < 1.6 - abs(y - 3) * .4) or (abs(x + 4) < 1.6 - abs(y - 2) * .4),
           orb=lambda x, y: math.hypot(x, y) < 5.6, ember=lambda x, y: math.hypot(x, max(0, y - 1.5)) < 4.8 and (y > -1 or abs(x - math.sin(y) * 1.2) < (y + 7) * .75),
           frag=lambda x, y: abs(x) + abs(y) * .8 < 6 and not (x > 1 and y < -2.5))
def ingot(name, base, gem):
    f = lambda x, y: abs(y - 1 + x * .35) < 3.6 and abs(x - y * .2) < 6.6
    img = auto(name, f, ramp(base)); G = ramp(gem)
    for x, y in ((5, 9), (7, 8), (9, 7), (11, 6)): img.putpixel((x, y), G[3] + (255,))
    return img
def sigil(name, base, i):
    R = ramp(base); K = ramp('d8a02c'); r = random.Random(i * 77 + 5); pat = {(x, y) for x in range(3) for y in range(6) if r.random() < .5}
    def f(x, y):
        d = math.hypot(x, y)
        if d > 7: return None
        if d > 5.4: return K[max(0, min(4, int(2.6 - (x + y) / 5)))]
        gx, gy = int(abs(x)), int(y + 3)
        return R[4] if (gx, gy) in pat and abs(x) < 3 and 0 <= gy < 6 else R[1 if d > 4 else 0]
    return auto(name, f, R)
def bolt(name, base, kind):
    R = ramp(base)
    if kind == 'web': f = lambda x, y: math.hypot(x, y) < 6 and (abs(x) < .8 or abs(y) < .8 or abs(abs(x) - abs(y)) < .8 or 3 < math.hypot(x, y) < 4 or math.hypot(x, y) > 5.2)
    elif kind == 'star': f = lambda x, y: abs(x) * abs(y) < 4 and math.hypot(x, y) < 7
    elif kind == 'shard': f = lambda x, y: abs(x + y) < 3 - abs(x - y) * .2
    else: f = lambda x, y: math.hypot(x, y) < 4.8
    img = auto(name, f, R); [img.putpixel((x, y), (255, 255, 255, 255)) for x in (7, 8) for y in (7, 8)]; return img
def egg(name, a, b):
    A, B = ramp(a), ramp(b); r = rngof(name); sp = [(r.uniform(-5, 5), r.uniform(-6, 6), r.uniform(1, 2)) for _ in range(6)]
    def f(x, y):
        w = 5.3 - max(0, -y) * .38 - max(0, y - 4) * .8
        if abs(x) > w or abs(y) > 7: return None
        return B[3] if any(math.hypot(x - p, y - q) < s for p, q, s in sp) else True
    return auto(name, f, A)
def book():
    P, G = ramp('5a2a80'), ramp('d8a02c')
    def f(x, y):
        if abs(x) > 5.6 or abs(y) > 6.6: return None
        if x > 4.4 and abs(y) < 6: return (232, 220, 190)
        if abs(x) > 3.6 and abs(y) > 4.6 or math.hypot(x, y) < 2.6 and math.hypot(x, y) > 1.2: return G[3]
        return True if math.hypot(x, y) > 1.2 else (200, 110, 255)
    return auto('book', f, P)
def compass():
    P, G = ramp('30303c'), ramp('d8a02c')
    def f(x, y):
        d = math.hypot(x, y)
        if d > 7: return None
        if d > 5.4: return G[max(0, min(4, int(2.6 - (x + y) / 5)))]
        if abs(x - y * -.6) < 1.1 and d < 4.6: return (190, 90, 255) if y < 0 else (230, 230, 240)
        return P[1]
    return auto('compass', f, P)
def flask():
    R = ramp('e0304a')
    def f(x, y):
        if -7 <= y < -5: return (120, 80, 50) if abs(x) < 1.6 else None
        if -5 <= y < -1.5: return (205, 225, 235) if abs(x) < 1.7 else None
        d = math.hypot(x, y - 2.2)
        if d > 5.2: return None
        return (205, 225, 235) if d > 4.2 or y < .2 else True
    return auto('flask', f, R, spark=.12)
def core():
    R = ramp('b45cff'); K = ramp('3a3b48')
    def f(x, y):
        m = max(abs(x), abs(y))
        if m > 6.6 or abs(x) + abs(y) > 10.5: return None
        return True if abs(x) + abs(y) < 5 else K[2 if (int(x) + int(y)) % 3 else 3] if m < 5.6 else K[1]
    return auto('core', f, R)
ARMOR = dict(helmet=["", "", "", "    aabbbccc", "   aabbbbbccc", "   abbbbbbbcc", "   abbgggbbcc", "   abcddddcbc", "   abd    dbc", "   ab      bc", "   ad      dc"],
  chestplate=["", "  aab    bcc", " aabbb  bbccc", " abbbbddbbbcc", " abbbbbbbbbcc", " dabbbggbbbcd", "   abbggbbc", "   abbbbbbc", "   abbbbbbc", "   abbddbbc", "   abbbbbbc", "   dabbbbcd", "    dddddd"],
  leggings=["", "   aabbbbcc", "   abbggbbc", "   abbbbbbc", "   abbddbbc", "   abb  bbc", "   abb  bbc", "   abb  bbc", "   agb  bgc", "   abb  bbc", "   abb  bbc", "   abb  bbc", "   ddd  ddd"],
  boots=["", "", "", "", "   aab  bcc", "   abb  bbc", "   agb  bgc", "   abb  bbc", "  aabb  bbcc", " aabbb  bbbcc", " abbbb  bbbbc", " ddddd  ddddd"])
def armor_item(name, kind, base, gem):
    R, G = ramp(base), ramp(gem); r = rngof(name); img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(ARMOR[kind]):
        for x, ch in enumerate(row):
            if ch == ' ': continue
            k = dict(a=4, b=2, c=1, d=0, g=0)[ch] + (1 if ch == 'b' and r.random() < .4 else 0)
            img.putpixel((x + 1, y + 1), (G[3] if ch == 'g' else R[k]) + (255,))
    return outline(img)
# dibujo propio de la capa de cuerpo: (parte, cara, x, y, color, gema, sombra) -> color, o None para dejar hueco. Partes: 0 yelmo, 16 torso, 40 brazo, 1 pierna
def _sentry(p, f, x, y, c, G, D):
    if p == 16 and f == 'front': return (20, 24, 32) if abs(x - 3.5) < 1 and 3 <= y <= 5 else G[4 if y == 4 else 3] if abs(x - 3.5) * .8 + abs(y - 4) < 2.9 else D[1] if y == 8 else c
    if p == 16 and f == 'back': return D[1] if (x + y) % 5 == 0 else c
    return G[3] if p == 40 and f != 'top' and y == 2 and x % 2 else D[1] if p == 1 and y == 9 else c
def _medic(p, f, x, y, c, G, D):
    if p == 16 and f in ('front', 'back'): return G[3 if y < 5 else 2] if (3 <= x <= 4 and 2 <= y <= 7) or (1 <= x <= 6 and 4 <= y <= 5) else G[1] if y == 10 else c
    return G[2] if p == 40 and y in (4, 10) or p == 1 and y == 7 else D[2] if p == 40 and y == 3 else c
def _duelist(p, f, x, y, c, G, D):
    if p == 16 and f in ('front', 'back'): u = x if f == 'front' else 7 - x; return G[3 if u - y == -1 else 2] if -2 <= u - y <= 0 else G[1] if y == 9 else D[0] if u in (1, 6) and y % 3 == 1 else c
    return G[2] if p == 40 and f != 'top' and y in (0, 1, 9) else None if p == 40 and y == 4 else D[0] if p == 1 and y % 3 == 0 else c
def _bulwark(p, f, x, y, c, G, D):
    if p == 16 and f in ('front', 'back'): return G[4] if 3 <= x <= 4 and 4 <= y <= 6 else G[2] if abs(x - 3.5) < 2.6 and 3 <= y <= 7 and (x in (1, 6) or y in (3, 7)) else D[0] if y in (2, 8) else c
    return D[0] if p == 40 and f != 'top' and y % 3 == 2 else G[3] if p == 40 and f == 'top' and x in (1, 2) else D[0] if p == 1 and y == 8 else c
def _hunter(p, f, x, y, c, G, D):
    if p == 16 and f == 'front': return (232, 224, 200) if y in (2, 3) and x % 2 == 0 or y == 2 else (110, 74, 44) if x - y in (-3, -4) or y == 9 else c
    if p == 16 and f == 'back': return (110, 74, 44) if y < 8 and (x * 3 + y * 5) % 7 < 4 else (78, 52, 32) if y < 8 else c
    return (110, 74, 44) if p == 40 and f != 'top' and y < 3 and (x + y) % 3 else G[3] if p == 40 and f in ('front', 'right') and x + y in (10, 12) else (78, 52, 32) if p == 1 and y in (7, 10) else c
STYLE = dict(sentry=_sentry, medic=_medic, duelist=_duelist, bulwark=_bulwark, hunter=_hunter)
def armor_layer(name, base, gem, legs):
    """Capa 64x32 con el UV clasico del bipedo."""
    img = Image.new('RGBA', (64, 32), (0, 0, 0, 0)); r = rngof(name); mat = Mat(base, 'metal', gem); G = ramp(gem); st = STYLE.get(name)
    def cube(u, v, w, h, d, keep, deco=None):
        for face, (fx, fy, fw, fh) in dict(top=(d, 0, w, d), bottom=(d + w, 0, w, d), right=(0, d, d, h), front=(d, d, w, h), left=(d + w, d, d, h), back=(2 * d + w, d, w, h)).items():
            for (x, y), (c, g) in paint_face(mat, r, face, fw, fh).items():
                if not keep(face, x, y): continue
                if st and (not legs or v and u): c = st({(0, 0): 0, (0, 16): 1}.get((u, v), u), face, x, y, c, G, ramp(base))
                elif deco and deco(face, x, y): c = G[3]
                if not c: continue
                img.putpixel((u + fx + x, v + fy + y), c + (255,))
    if legs:
        cube(16, 16, 8, 12, 4, lambda f, x, y: f not in ('top', 'bottom') and y > 6, lambda f, x, y: f == 'front' and y == 8 and x in (3, 4))
        cube(0, 16, 4, 12, 4, lambda f, x, y: f not in ('bottom',) and (f == 'top' or y < 9), lambda f, x, y: f == 'front' and y == 5 and x in (1, 2))
    else:
        cube(0, 0, 8, 8, 8, lambda f, x, y: f != 'bottom' and not (f == 'front' and y > 3 and 0 < x < 7 and not (x in (3, 4) and y < 6)) and not (f in ('left', 'right') and y > 6), lambda f, x, y: f == 'front' and x in (3, 4) and y in (1, 2) or f == 'top' and x in (3, 4))
        cube(16, 16, 8, 12, 4, lambda f, x, y: f != 'bottom' and y < 11, lambda f, x, y: f == 'front' and (abs(x - 3.5) + abs(y - 4) < 2.2 or y == 9))
        cube(40, 16, 4, 12, 4, lambda f, x, y: f == 'top' or f != 'bottom' and (y < 5 or 7 < y < 11), lambda f, x, y: f != 'top' and y in (4, 8))
        cube(0, 16, 4, 12, 4, lambda f, x, y: f == 'bottom' or f != 'top' and y > 6, lambda f, x, y: f == 'front' and y == 7)
    return img
def altar(side, active):
    r = rngof('altar' + side); K = Mat('3a3b48', 'stone'); G = ramp('b45cff' if active else '55506a'); img = Image.new('RGBA', (16, 16))
    for (x, y), (c, _) in paint_face(K, r, 'front', 16, 16).items():
        if side == 'top':
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 2.3: c = G[4]
            elif 4.6 < d < 5.7 or (abs(x - 7.5) < 1 or abs(y - 7.5) < 1) and d < 6: c = G[3 if d < 5 else 2]
            elif max(abs(x - 7.5), abs(y - 7.5)) > 6.8: c = ramp('d8a02c')[2]
        elif side == 'side':
            if y < 2 or y > 13: c = ramp('d8a02c')[3 if y in (0, 14) else 1]
            elif abs(abs(x - 7.5) - (y - 8) * .5) < .8 or 6 <= x <= 9 and 7 <= y <= 9: c = G[3]
        img.putpixel((x, y), c + (255,))
    return img
