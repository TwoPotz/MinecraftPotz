"""Los 10 reinos: la sala de jefe es otra dimension. Arena centrada; b.g = primer nivel libre sobre el suelo."""
import math, sys, os
from voxkit import *
import dungeons as D, acabado
SZ = 151; C = 75
def flip_state(n):
    if 'stairs[' in n: return n[:-1] + ',half=top]'
    return n.replace('hanging=false', 'hanging=TMP').replace('hanging=true', 'hanging=false').replace('hanging=TMP', 'hanging=true')
def stamp(b, src, sx, sy, sz, dx, dy, dz, flip=False, mask=None, skip=('!',)):
    """Copia una region (slices) de otra construccion."""
    a = src.a[sx, sy, sz]; mm = None if mask is None else mask[sx, sy, sz]
    if flip: a = a[:, ::-1, :]; mm = None if mm is None else mm[:, ::-1, :]
    lut = np.array([0 if (n in ('', AIR) or n[0] in skip) else b.id(flip_state(n) if flip else n) for n in src.pal], np.uint16)
    v = lut[a]
    if mm is not None: v = np.where(mm, v, 0)
    W, H, Dd = v.shape; x0, y0, z0 = max(0, dx), max(0, dy), max(0, dz); x1, y1, z1 = min(b.W, dx + W), min(b.H, dy + H), min(b.D, dz + Dd)
    if x1 <= x0 or y1 <= y0 or z1 <= z0: return
    v = v[x0 - dx:x1 - dx, y0 - dy:y1 - dy, z0 - dz:z1 - dz]; t = b.a[x0:x1, y0:y1, z0:z1]; t[v > 0] = v[v > 0]
def ball(b, x, y, z, r, mat, only=None):
    x0, x1, y0, y1, z0, z1 = [int(v) for v in (max(0, x - r - 1), min(b.W - 1, x + r + 1), max(0, y - r - 1), min(b.H - 1, y + r + 1), max(0, z - r - 1), min(b.D - 1, z + r + 1))]
    if x1 < x0 or y1 < y0 or z1 < z0: return
    X, Y, Z = np.ogrid[x0:x1 + 1, y0:y1 + 1, z0:z1 + 1]; m = (X - x) ** 2 + (Y - y) ** 2 + (Z - z) ** 2 <= r * r + .4
    t = b.a[x0:x1 + 1, y0:y1 + 1, z0:z1 + 1]
    if only == 'empty': m = m & (t <= 1)
    if isinstance(mat, str): t[m] = b.id(mat)
    else: ids = np.array([b.id(q) for q, _ in mat]); w = np.array([q for _, q in mat], float); t[m] = b.rng.choice(ids, int(m.sum()), p=w / w.sum())
def curve(b, f, n, r, mat, only=None):
    """f(u)->(x,y,z); r numero o funcion de u."""
    for i in range(n): u = i / (n - 1); ball(b, *f(u), r(u) if callable(r) else r, mat, only)
def line(b, p, q, r, mat, only=None):
    n = int(max(abs(q[i] - p[i]) for i in range(3)) * 1.4) + 2; curve(b, lambda u: tuple(p[i] + (q[i] - p[i]) * u for i in range(3)), n, r, mat, only)
def chain(b, p, q, mat, big=2.2):
    """Cadena titanica de eslabones alternos."""
    L = math.dist(p, q); n = max(2, int(L / (big * 2.6))); d = [(q[i] - p[i]) / L for i in range(3)]; up = (0, 1, 0) if abs(d[1]) < .8 else (1, 0, 0)
    s = np.cross(d, up); s = s / np.linalg.norm(s); t = np.cross(d, s)
    for k in range(n):
        c0 = [p[i] + d[i] * L * (k + .5) / n for i in range(3)]; v = s if k % 2 else t
        curve(b, lambda u: tuple(c0[i] + d[i] * math.cos(u * 6.283) * big * 1.8 + v[i] * math.sin(u * 6.283) * big for i in range(3)), 26, .75, mat)
def disc(b, r, y0, y1, mat, cx=C, cz=C, only=None): b.cyl(cx, cz, r, y0, y1, mat, only=only)
def polar(b, cx=C, cz=C): return np.sqrt((b.X - cx) ** 2 + (b.Z - cz) ** 2), np.arctan2(b.Z - cz, b.X - cx)
def new(n, H, g, seed): b = B(n, SZ, H, SZ, g, seed); b.start = (C, g, C - 17); return b
def finish(b, lights, n):
    """Despeja la arena, coloca el altar de retorno y una luz discreta en el borde."""
    b.cyl(C, C, 22, b.g, b.g + 11, AIR); b.box(C - 3, b.g, C - 23, C + 3, b.g + 6, C - 14, AIR)
    b.put(C, b.g - 1, C - 21, 'crying_obsidian'); b.altar(C, b.g, C - 21, n)
    for i in range(12): a = i * math.pi / 6 + .26; b.put(round(C + math.cos(a) * 15), b.g - 1, round(C + math.sin(a) * 15), lights)
    b.start = (C, b.g, C - 17); return acabado.polish(b)

def inverted_graveyard():
    b = new('inverted_graveyard', 150, 40, 1); g = 40; E = [('podzol', 3), ('coarse_dirt', 2), ('moss_block', 1), ('mossy_cobblestone', 1)]; S = [('stone_bricks', 3), ('mossy_stone_bricks', 3), ('cracked_stone_bricks', 1)]
    R, A = polar(b); w = 2.5 * np.sin(A * 5) + 1.5 * np.sin(A * 11)
    b.set((R <= 33 + w) & (b.Y < g) & (b.Y >= g - 2 - 30 * np.clip(1 - R / (33 + w), 0, 1) ** .7), [('deepslate_bricks', 1), ('cobbled_deepslate', 4), ('tuff', 2)]); b.set((R <= 33 + w) & (b.Y == g - 1), E); disc(b, 22, g - 1, g - 1, S); b.cyl(C, C, 22, g - 1, g - 1, 'chiseled_deepslate', 20.5); b.cyl(C, C, 9, g - 1, g - 1, 'polished_deepslate', 7.5)
    for i in range(26):
        a = i * .2417 * 1.0 * math.pi; r = 25 + i % 3 * 2; x, z = round(C + math.cos(a) * r), round(C + math.sin(a) * r)
        if z < C - 20 and abs(x - C) < 5: continue
        b.box(x, g, z, x + 1, g + 2, z, S); b.put(x, g + 3, z, 'soul_lantern[hanging=false]') if i % 4 == 0 else None
    # el cementerio de arriba: la Cripta Olvidada entera, del reves
    src = D.forgotten_crypt(); top = 148; stamp(b, src, slice(None), slice(src.g - 3, 100), slice(None), C - 36, top - (100 - src.g + 3) + 1, C - 46, True)
    b.set((R <= 56 + 2 * w) & (b.Y >= top - 2 + (R / 40)), [('cobbled_deepslate', 4), ('tuff', 2), ('coarse_dirt', 2)], 'empty'); b.set((R <= 54 + 2 * w) & (b.Y == top - 3), E, 'empty')
    for i in range(16):  # arboles muertos invertidos
        a = i * .393 + .1; r = 47 + i % 2 * 5; x, z = C + math.cos(a) * r, C + math.sin(a) * r; h = 14 + i % 4 * 5; line(b, (x, top - 3, z), (x + 2, top - 3 - h, z), 1.1, 'dark_oak_wood')
        for k in range(4): line(b, (x + 1, top - 8 - k * 3, z), (x + math.cos(k * 1.7) * 6, top - 12 - k * 3, z + math.sin(k * 1.7) * 6), .6, 'dark_oak_wood')
    # luna calavera
    m = (C, 92, 143); ball(b, *m, 13, [('bone_block', 5), ('calcite', 2)]); 
    for s in (-1, 1): ball(b, C + s * 5, 95, 131, 3.4, 'black_concrete'); ball(b, C + s * 5, 95, 130, 1.4, 'verdant_froglight')
    ball(b, C, 89, 130, 1.7, 'black_concrete')
    for x in range(-6, 7, 2): b.box(C + x, 81, 128, C + x, 85, 136, 'bone_block', 'empty'); b.box(C + x + 1, 81, 128, C + x + 1, 85, 133, 'black_concrete')
    for a in (.8, 2.4, 3.9, 5.5): chain(b, (C + math.cos(a) * 28, g, C + math.sin(a) * 28), (C + math.cos(a) * 34, top - 4, C + math.sin(a) * 34), 'polished_deepslate', 1.8)
    return finish(b, 'verdant_froglight', 0)

def crimson_loom():
    b = new('crimson_loom', 130, 45, 2); g = 45; R, A = polar(b); W = [('white_wool', 4), ('white_concrete', 2)]; K = [('black_wool', 4), ('black_concrete', 2), ('gray_wool', 1)]
    disc(b, 24, g - 2, g - 1, W); ph = (A * 16 / (2 * math.pi)) % 1
    b.set((R <= 24) & (b.Y == g - 1) & ((np.abs(ph - .5) > .47) | (np.abs((R + 1.6 * np.abs(ph - .5)) % 5) < .7)), 'red_wool'); disc(b, 3, g - 1, g - 1, 'red_concrete')
    # tela gigante exterior
    for i in range(16):
        a = i * math.pi / 8; line(b, (C + math.cos(a) * 23, g - 1, C + math.sin(a) * 23), (C + math.cos(a) * 72, g + 26 + 10 * math.sin(i * 2.1), C + math.sin(a) * 72), .9, W)
    for r, h in ((32, 5), (42, 10), (53, 16), (64, 22)):
        curve(b, lambda u: (C + math.cos(u * 6.283) * r * (1 - .06 * abs(math.sin(u * 6.283 * 8))), g + h * 1.0 - 1 + 1.5 * math.sin(u * 50), C + math.sin(u * 6.283) * r * (1 - .06 * abs(math.sin(u * 6.283 * 8)))), r * 9, .6, W)
    # la arania que mira desde arriba
    y = 104; b.ell(C, y, C + 26, 20, 14, 24, K); b.ell(C, y - 6, C - 4, 12, 9, 12, K); b.set((np.abs(b.X - C) + np.abs(b.Z - C - 26) * .6 <= 7) & (b.Y >= y - 15) & (b.Y <= y - 8), 'red_concrete', 'solid')
    for x, yy, z, r in ((-6, -10, -13, 2.6), (6, -10, -13, 2.6), (-2.5, -13, -13, 1.6), (2.5, -13, -13, 1.6), (-9, -6, -11, 1.5), (9, -6, -11, 1.5), (-3, -7, -16, 1.5), (3, -7, -16, 1.5)): ball(b, C + x, y + yy, C - 4 + z * .8, r, 'red_stained_glass'); ball(b, C + x, y + yy, C - 4 + z * .8, max(.4, r - 1.1), 'shroomlight')
    for s in (-1, 1): curve(b, lambda u: (C + s * (5 - 3 * u), y - 12 - 12 * u, C - 13 - 2 * u), 20, lambda u: 2 - 1.4 * u, 'bone_block')
    for s in (-1, 1):
        for i in range(4):
            a = -.75 + i * .5; ex, ez = C + s * 66 * math.cos(a), C + 2 + 66 * math.sin(a)
            curve(b, lambda u: (C + s * 10 + (ex - C - s * 10) * u, y - 5 + math.sin(u * math.pi * .8) * 24 - 50 * max(0, u - .55) / .45, C - 2 + (ez - C + 2) * u), 110, lambda u: 3.2 - 1.8 * u, K)
    for i in range(14):  # capullos colgantes
        a = i * 2.4; r = 32 + i % 4 * 8; x, z = C + math.cos(a) * r, C + math.sin(a) * r; h = 70 + i * 7 % 24; line(b, (x, h, z), (x, 122, z), .4, 'white_wool', 'empty'); b.ell(x, h - 5, z, 3, 6, 3, [('white_wool', 4), ('cobweb', 1)], only='empty'); ball(b, x, h - 5, z, 1, 'shroomlight')
    return finish(b, 'shroomlight', 1)

def eclipse_hourglass():
    b = new('eclipse_hourglass', 140, 32, 3); g = 32; R, A = polar(b); mid = 74; G = 'gold_block'; S = [('smooth_sandstone', 4), ('sandstone', 2), ('cut_sandstone', 1)]
    prof = 3 + 33 * np.abs(np.sin(np.clip((b.Y - mid) / 50, -1, 1) * math.pi / 2)) ** .75 * np.sqrt(np.clip(1.18 - ((b.Y - mid) / 54.) ** 6, 0, 1))
    glass = (R <= prof) & (R > prof - 1.6) & (b.Y >= 22) & (b.Y <= 126); b.set(glass, 'glass'); b.set(glass & ((np.abs(((A * 8 / math.pi) % 2) - 1) < .12) | (np.abs(b.Y - mid) < 9)), 'yellow_stained_glass')
    b.set((R <= prof - 1.4) & (b.Y >= 22) & (b.Y < g), S); disc(b, 23, g - 1, g - 1, [('cut_sandstone', 2), ('smooth_sandstone', 1)]); b.set((R <= 23) & (b.Y == g - 1) & (np.abs(((A * 12 / math.pi) % 2) - 1) < .1), G); b.cyl(C, C, 23, g - 1, g - 1, 'lapis_block', 21.7); b.cyl(C, C, 8, g - 1, g - 1, G, 7)
    for i in range(9): a = i * .7; x, z = C + math.cos(a) * 28, C + math.sin(a) * 28; b.cone(x, z, 5, g, 5 + i % 3, S, 1)
    # aberturas para salir de la vista y armazon
    for y in (20, 21, 127, 128): b.cyl(C, C, 38, y, y, G if y in (21, 127) else S)
    for i in range(8):
        a = i * math.pi / 4 + .39; x, z = C + math.cos(a) * 41, C + math.sin(a) * 41; b.cyl(x, z, 2, 16, 132, 'chiseled_sandstone'); b.box(round(x) - 3, 72, round(z) - 3, round(x) + 3, 76, round(z) + 3, G); b.pyr(round(x), round(z), 3, 133, 4, 1, G)
    b.cyl(C, C, 44, 14, 19, S); b.cyl(C, C, 44, 129, 132, S); b.cyl(C, C, 44, 16, 17, G, 43); b.cyl(C, C, 44, 130, 131, G, 43)
    # arena de arriba y la piramide invertida; el hilo de arena detenido en el tiempo
    b.set((R <= prof - 1.4) & (b.Y >= mid - 2) & (b.Y <= 92 + R * .35), S); 
    for i in range(14): b.box(C - 14 + i, 118 - i * 2, C - 14 + i, C + 14 - i, 119 - i * 2, C + 14 - i, 'cut_red_sandstone' if i % 3 == 0 else S)
    b.set((R <= 1.6 + (mid - b.Y) * .02) & (b.Y >= g + 17) & (b.Y < mid), [('sandstone', 3), ('ochre_froglight', 1)])
    for i in range(60): a = i * 2.4; ball(b, C + math.cos(a) * (2 + i * .1), g + 17 - i * .12, C + math.sin(a) * (2 + i * .1), .5, 'smooth_sandstone', 'empty') if i % 3 == 0 else None
    # sol negro
    d = np.sqrt((b.X - C) ** 2 + (b.Y - 80) ** 2); z0 = 147; b.set((d <= 24) & (b.Z >= z0) & (b.Z <= z0 + 2), 'black_concrete'); ang = np.arctan2(b.Y - 80, b.X - C); b.set((d > 24) & (d <= 28 + 9 * np.abs(np.sin(ang * 9)) ** 3) & (b.Z == z0 + 1), [('ochre_froglight', 2), ('shroomlight', 1)])
    return finish(b, 'ochre_froglight', 2)

def frozen_tsunami():
    b = new('frozen_tsunami', 110, 24, 4); g = 24; R, A = polar(b); I = [('packed_ice', 4), ('blue_ice', 3)]
    b.set((R <= 74) & (b.Y >= g - 4) & (b.Y < g), [('blue_ice', 4), ('packed_ice', 1)]); disc(b, 24, g - 1, g - 1, [('packed_ice', 1)]); b.cyl(C, C, 24, g - 1, g - 1, 'snow_block', 23); b.set((R <= 23) & (b.Y == g - 1) & (np.abs(((A * 6 / math.pi) % 2) - 1) < .06 + 0 * R), 'blue_ice'); b.set((R <= 23) & (b.Y == g - 1) & (np.abs(R - 12) < .6), 'blue_ice')
    # muralla de ola congelada que rompe hacia dentro
    for i in range(720):
        a = i * math.pi / 360; hmax = 46 + 13 * math.sin(a * 2 + .6) + 6 * math.sin(a * 5) + 2.5 * math.sin(a * 17); 
        if math.sin(a) < -.93: hmax *= .45
        ca, sa = math.cos(a), math.sin(a)
        for k in range(0, 60):
            u = k / 59; y = g + math.sin(min(1, u * 1.22) * math.pi / 2) * hmax - max(0, u - .82) * hmax * 1.1; r = 58 + 12 * (1 - u) ** 2 - 24 * u ** 3.2; th = 5.5 * (1 - u) + 1.4
            m = I if u < .74 else [('snow_block', 3), ('white_concrete', 1), ('packed_ice', 1)] if u > .86 else [('light_blue_stained_glass', 2), ('packed_ice', 2)]
            x, z = C + ca * r, C + sa * r
            if i % 2 == 0 or u > .6: ball(b, x, y, z, th * .62, m, 'empty')
        if i % 9 == 0: line(b, (C + ca * 36, g + hmax * .62, C + sa * 36), (C + ca * 34, g + hmax * .62 - 5 - i % 5, C + sa * 34), .5, 'snow_block', 'empty')
    # barco atrapado en la cresta
    cx, cy, cz = C - 6, g + 40, C + 44
    for t in range(-17, 18):
        w = 6 * math.sqrt(max(0, 1 - (t / 18) ** 2)); yy = cy + t * .42 + abs(t) * .12
        for q in range(-7, 8):
            if abs(q) <= w: b.box(round(cx + t), int(yy - 5 + abs(q) * .8), cz + q, round(cx + t), int(yy + (1 if abs(q) > w - 1.2 else -1)), cz + q, 'dark_oak_planks')
    for t in (-8, 3, 11): x = cx + t; line(b, (x, cy + t * .42, cz), (x - 9, cy + t * .42 + 24, cz - 1), .9, 'dark_oak_wood'); [b.box(int(x - 6 - k * .3), int(cy + t * .42 + 10 + k), cz - 5, int(x - 6 - k * .3), int(cy + t * .42 + 10 + k), cz + 4, 'white_wool') for k in range(9)]
    for i in range(10): a = i * .628 + .3; b.cone(C + math.cos(a) * 30, C + math.sin(a) * 30, 2.4, g, 8 + i % 3 * 4, I) if math.sin(a) > -.8 else None
    # leviatan bajo el hielo
    curve(b, lambda u: (C + 40 * math.cos(u * 5.2 + 1), g - 4 - 3, C + 34 * math.sin(u * 5.2 + 1)), 200, lambda u: 4.2 - 3 * u, [('dark_prismarine', 3), ('black_concrete', 1)], 'empty')
    return finish(b, 'sea_lantern', 3)

def drowned_bloom():
    b = new('drowned_bloom', 120, 48, 5); g = 48; R, A = polar(b)
    # tallo y raices
    b.set((R <= 6 + 16 * np.exp((b.Y - g + 1) / 7.)) & (b.Y < g) & (b.Y >= 0), [('moss_block', 3), ('mangrove_wood', 1), ('verdant_froglight', .06)])
    disc(b, 24, g - 3, g - 1, [('moss_block', 3), ('mud', 1)]); gold = (R <= 22) & (b.Y == g - 1)
    k = np.sin(A * 8 + R * .55) * np.sin(A * 8 - R * .55); b.set(gold & (k > .35), 'ochre_froglight'); b.set(gold & (k > .1) & (k <= .35), 'yellow_concrete'); b.set(gold & (k < -.55), 'pink_concrete')
    # tres coronas de petalos
    for n, r0, L, lift, off, mt in ((9, 23, 24, 34, .35, 0), (10, 24, 36, 24, 0, 1), (12, 24, 48, 8, .26, 2)):
        P = [[('pink_wool', 3), ('pink_concrete', 1)], [('magenta_wool', 3), ('pink_concrete', 1), ('magenta_concrete', 1)], [('magenta_concrete', 2), ('purple_wool', 3), ('purple_concrete', 1)]][mt]
        for i in range(n):
            a0 = i * 2 * math.pi / n + off
            if mt == 0 and math.sin(a0) < -.86: continue
            for t in range(0, L * 2):
                u = t / (L * 2 - 1); rr = r0 + math.sin(u * math.pi * (.62 if mt < 2 else .5)) * L * (.62 if mt < 1 else .85); y = g - 2 + lift * u ** (1.25 if mt < 2 else 1.9) - (5 * math.sin(u * 3.1) if mt == 2 else 0); wd = 8.5 * math.sin(min(1, u * 1.05 + .12) * math.pi) ** .6 * (1.15 if mt else .95)
                for s in range(-int(wd * 1.5), int(wd * 1.5) + 1):
                    v = s / 1.5; cup = (v / 9) ** 2 * 3.5; x = C + math.cos(a0) * (rr - cup) - math.sin(a0) * v; z = C + math.sin(a0) * (rr - cup) + math.cos(a0) * v; X, Y, Z = round(x), round(y + cup * .5), round(z)
                    if 0 <= X < SZ and 0 <= Z < SZ and 0 <= Y < b.H: b.box(X, Y, Z, X, Y + 1, Z, 'pearlescent_froglight' if s == 0 and t % 5 == 0 else 'white_concrete' if u > .93 else P)
    # estambres luminosos
    for i in range(12): a = i * math.pi / 6 + .13; h = 17 + i * 5 % 9; curve(b, lambda u: (C + math.cos(a) * (23 - 3 * math.sin(u * 3)), g + u * h, C + math.sin(a) * (23 - 3 * math.sin(u * 3))), 40, .5, 'lime_concrete') if math.sin(a) > -.8 else None; ball(b, C + math.cos(a) * 23, g + h + 1, C + math.sin(a) * 23, 2, [('ochre_froglight', 2), ('shroomlight', 1)]) if math.sin(a) > -.8 else None
    for i in range(12): a = i * .52; curve(b, lambda u: (C + math.cos(a + u * 1.5) * (10 + u * 54), 26 - 22 * u + 14 * math.sin(u * 5 + i), C + math.sin(a + u * 1.5) * (10 + u * 54)), 90, lambda u: 2.6 - 1.8 * u, [('mangrove_wood', 3), ('moss_block', 2)], 'empty')
    for i in range(26): a = i * 2.4; ball(b, C + math.cos(a) * (30 + i), 78 + (i * 17) % 38, C + math.sin(a) * (30 + i), 1.2, 'verdant_froglight', 'empty')  # esporas
    for x, z, r, h in ((18, 28, 13, 18), (130, 36, 15, 24), (126, 122, 12, 14), (22, 120, 14, 21)): b.ell(x, h, z, r, 2, r, [('moss_block', 3), ('lime_wool', 1)], only='empty'); b.cone(x, z, 4, h + 2, 9, [('pink_wool', 2), ('magenta_wool', 1)])
    return finish(b, 'pearlescent_froglight', 4)

def hurricane_eye():
    b = new('hurricane_eye', 140, 40, 6); g = 40; R, A = polar(b); W = [('white_wool', 4), ('snow_block', 2), ('light_gray_wool', 1)]; T = [('gray_wool', 3), ('light_gray_wool', 2), ('cyan_terracotta', 1)]
    for i in range(22): a = i * 2.4; r = 5 + i * .95; ball(b, C + math.cos(a) * r, g - 6 - i % 3, C + math.sin(a) * r, 6.5, W)
    b.box(0, g, 0, SZ - 1, g + 20, SZ - 1, AIR); disc(b, 24, g - 2, g - 1, [('calcite', 2), ('smooth_quartz', 3)]); b.cyl(C, C, 24, g - 1, g - 1, 'waxed_oxidized_cut_copper', 22.6)
    sp = (A * 3 + R * .32) % (2 * math.pi); b.set((R <= 22.5) & (R > 4) & (b.Y == g - 1) & (sp < .75), 'waxed_oxidized_copper'); disc(b, 3.4, g - 1, g - 1, 'waxed_oxidized_copper')
    # pared del huracan: brazos helicoidales
    for arm in range(5):
        for i in range(520):
            u = i / 519; a = arm * 1.2566 + u * 7.5; r = 38 + 32 * u ** 1.3; y = 6 + u * 124; ball(b, C + math.cos(a) * r, y + 2.5 * math.sin(i * .21), C + math.sin(a) * r, 2.2 + 1.8 * u + math.sin(i * .5) * .7, T if (i // 40) % 3 else W, 'empty')
    # escombros atrapados: casas, torres y barcos
    src = D.storm_spire(); r = np.sqrt((src.X - 42) ** 2 + (src.Z - 42) ** 2)
    stamp(b, src, slice(26, 59), slice(44, 66), slice(26, 59), C + 24, g + 34, C + 24); stamp(b, src, slice(26, 59), slice(14, 40), slice(26, 59), C - 62, g + 48, C + 12, True)
    def house(x, y, z, m, roof): b.box(x, y, z, x + 7, y + 5, z + 8, m); b.box(x + 1, y + 1, z + 1, x + 6, y + 5, z + 7, AIR); [b.box(x - 1 + k, y + 5 + k, z - 1, x + 8 - k, y + 5 + k, z + 9, roof) for k in range(5)]; b.box(x + 3, y + 1, z, x + 4, y + 2, z, AIR); b.put(x + 1, y + 2, z, 'shroomlight'); b.ell(x + 3.5, y - 2, z + 4, 5, 3, 5, [('coarse_dirt', 2), ('moss_block', 1)])
    house(24, 60, 30, 'spruce_planks', 'dark_oak_planks'); house(110, 84, 28, 'birch_planks', 'red_terracotta'); house(62, 96, 124, 'oak_planks', 'spruce_planks')
    for i in range(46): a = i * 1.9; rr = 31 + i % 7 * 3; b.box(*[int(q) for q in (C + math.cos(a) * rr, 18 + i * 2.3, C + math.sin(a) * rr) * 1], *[int(q) + 1 + i % 2 for q in (C + math.cos(a) * rr, 18 + i * 2.3, C + math.sin(a) * rr)], ('oak_log', 'cobblestone', 'grass_block', 'tuff_bricks')[i % 4], 'empty')
    # rayos congelados en el tiempo
    for a, s in ((.7, 1), (2.5, 2), (4.0, 3), (5.4, 4)):
        p = [C + math.cos(a) * 31, 136, C + math.sin(a) * 31]; r = np.random.default_rng(s)
        while p[1] > 4:
            q = [p[0] + r.uniform(-5, 5), p[1] - r.uniform(7, 12), p[2] + r.uniform(-5, 5)]; line(b, p, q, .9, [('sea_lantern', 2), ('light_blue_stained_glass', 1)])
            if r.random() < .5: line(b, q, (q[0] + r.uniform(-11, 11), q[1] - 9, q[2] + r.uniform(-11, 11)), .5, 'light_blue_stained_glass', 'empty')
            p = q
    return finish(b, 'sea_lantern', 5)

def titan_palm():
    b = new('titan_palm', 140, 52, 7); g = 52; R, A = polar(b); V = [('purple_stained_glass', 1), ('amethyst_block', 3)]; T = [('polished_blackstone', 2), ('obsidian', 4), ('crying_obsidian', .5), ('black_concrete', 2)]
    d = np.sqrt((b.X - C) ** 2 + ((b.Y - 68) * 1.06) ** 2 + (b.Z - C) ** 2); 
    b.set((d > 70) & (d <= 74), [('smooth_basalt', 3), ('calcite', 1)]); b.set((d > 67.5) & (d <= 70), [('calcite', 1), ('amethyst_block', 3)])
    r = np.random.default_rng(5)
    for i in range(95):
        th, ph = r.uniform(0, 6.283), math.acos(r.uniform(-1, 1)); n = (math.sin(ph) * math.cos(th), math.cos(ph), math.sin(ph) * math.sin(th)); L = r.uniform(9, 24)
        if n[1] > -.2 and L > 18: L = 18
        curve(b, lambda u: (C + n[0] * (69 - u * L), 68 + n[1] * (66 - u * L), C + n[2] * (69 - u * L)), 34, lambda u: 2.8 * (1 - u) + .4, V if i % 3 else [('magenta_stained_glass', 1), ('pearlescent_froglight', 1)], 'empty')
    # la mano
    b.ell(C, g - 7, C, 29, 9, 27, T); b.set((R <= 30) & (b.Y >= g) & (b.Y <= g + 6), AIR)
    curve(b, lambda u: (C, g - 10 - 40 * u, C + 12 + 14 * u), 60, lambda u: 14 - 2 * u, T)
    disc(b, 23, g - 1, g - 1, [('polished_blackstone', 3), ('obsidian', 1)])
    for f0 in ((1.5, .6), (2.4, 1.2)): curve(b, lambda u: (C + math.cos(f0[0]) * 20 - u * 34 * math.cos(f0[1] * u), g - 1, C + 12 - u * 26 * f0[1]), 60, .8, 'crying_obsidian')  # lineas de la palma
    for a, L, w, off in ((.20, 34, 5.2, 0), (.95, 46, 5.4, 0), (1.57, 51, 5.8, 0), (2.2, 47, 5.4, 0), (3.35, 30, 6.2, -.5)):
        def f(u, a=a, L=L): bend = u ** 1.5; rr = 26 + 13 * math.sin(u * math.pi * .72) - 17 * bend; return (C + math.cos(a) * rr, g - 6 + L * math.sin(u * 1.45), C + math.sin(a) * rr)
        curve(b, f, 80, lambda u: w - 1.7 * u - (.9 if abs((u * 3) % 1 - .5) > .43 else 0), T)
        for k in (.34, .67): curve(b, lambda u: tuple(np.array(f(k)) + np.array([math.cos(u * 6.283) * w * .95, 0, math.sin(u * 6.283) * w * .95])), 40, .9, 'crying_obsidian')
        ball(b, *f(1), 2.6, V)
    chain(b, (C + 34, g + 8, C + 8), (C + 58, g + 46, C + 30), 'polished_blackstone', 2.2); chain(b, (C - 34, g + 8, C + 8), (C - 58, g + 46, C + 30), 'polished_blackstone', 2.2)
    return finish(b, 'pearlescent_froglight', 6)

def star_forge():
    b = new('star_forge', 140, 74, 8); g = 74; R, A = polar(b); K = [('polished_blackstone_bricks', 4), ('gilded_blackstone', 1), ('polished_basalt', 1)]; U = [('shroomlight', 5), ('ochre_froglight', 3), ('magma_block', 1.2)]
    d = np.sqrt((b.X - C) ** 2 + (b.Y - 34) ** 2 + (b.Z - C) ** 2); b.set((d <= 29), U); n = np.sin(b.X * .31) * np.sin(b.Y * .27 + 1) * np.sin(b.Z * .29 + 2); b.set((d <= 29) & (d > 26) & (n > .35), 'magma_block'); b.set((d <= 29) & (d > 26) & (n < -.4), 'yellow_concrete')
    for a, t in ((.4, .5), (2.1, -.3), (3.9, .2), (5.2, -.6)):  # protuberancias solares
        curve(b, lambda u: (C + math.cos(a + (u - .5) * .9) * (27 + 15 * math.sin(u * math.pi)), 34 + t * 24 + 9 * math.sin(u * math.pi), C + math.sin(a + (u - .5) * .9) * (27 + 15 * math.sin(u * math.pi))), 80, 1.3, [('shroomlight', 1), ('orange_stained_glass', 1)], 'empty')
    # engranaje-arena
    teeth = np.where(np.abs(((A * 12 / math.pi) % 2) - 1) < .5, 31, 26.5); b.set((R <= teeth) & (b.Y >= g - 4) & (b.Y < g), K); b.cyl(C, C, 25, g - 1, g - 1, 'gold_block', 24); b.cyl(C, C, 11, g - 1, g - 1, 'gilded_blackstone', 9.6)
    b.set((R <= 23) & (R > 12) & (b.Y == g - 1) & (np.abs(((A * 4 / math.pi) % 2) - 1) < .16), 'magma_block')
    # esfera armilar
    for tilt, rr, mt in ((.35, 44, 'waxed_cut_copper'), (-.6, 50, 'gold_block'), (1.2, 57, 'polished_blackstone_bricks')):
        curve(b, lambda u: (C + math.cos(u * 6.283) * rr, 40 + math.sin(u * 6.283) * rr * math.sin(tilt) * .72, C + math.sin(u * 6.283) * rr * math.cos(tilt)), 760, 1.5, mt, 'empty')
        for i in range(24): u = i / 24; ball(b, C + math.cos(u * 6.283) * rr, 40 + math.sin(u * 6.283) * rr * math.sin(tilt) * .72, C + math.sin(u * 6.283) * rr * math.cos(tilt), 2.6, mt)
    b.box(C - 23, g, C - 23, C + 23, g + 14, C + 23, AIR)
    for i in range(4):
        a = i * math.pi / 2 + .785; e = (C + math.cos(a) * 70, 120, C + math.sin(a) * 70); chain(b, (C + math.cos(a) * 29, g - 1, C + math.sin(a) * 29), e, 'polished_basalt', 2.4); ball(b, *e, 7, K)
    # martillo del creador, suspendido
    b.box(C - 9, 108, C + 10, C + 9, 122, C + 34, K); b.box(C - 10, 107, C + 9, C + 10, 109, C + 35, 'gold_block'); b.box(C - 10, 121, C + 9, C + 10, 123, C + 35, 'gold_block'); b.box(C - 7, 106, C + 12, C + 7, 106, C + 32, 'magma_block'); line(b, (C, 115, C + 34), (C, 121, 149), 3.2, 'dark_oak_wood')
    for i in range(20): a = i * 2.4; rr = 36 + i; b.cone(C + math.cos(a) * rr, C + math.sin(a) * rr, 2.6, 62 + i * 13 % 50, 5, K) if i % 2 else ball(b, C + math.cos(a) * rr, 60 + i * 11 % 60, C + math.sin(a) * rr, 2, U, 'empty')
    return finish(b, 'shroomlight', 7)

def shattered_choir():
    b = new('shattered_choir', 140, 46, 9); g = 46; R, A = polar(b); L = 'polished_blackstone'; GL = ['cyan_stained_glass', 'light_blue_stained_glass', 'purple_stained_glass', 'blue_stained_glass', 'magenta_stained_glass']
    # el suelo es un roseton iluminado desde abajo
    disc(b, 25, g - 3, g - 3, 'sea_lantern'); disc(b, 25, g - 2, g - 1, 'cyan_stained_glass')
    ph = np.abs(((A * 8 / math.pi) % 2) - 1); ring = (R / 5).astype(int) % 5
    for i, gl in enumerate(GL): b.set((R <= 24) & (b.Y == g - 1) & (((ring + (ph > .5) * 2) % 5) == i), gl)
    b.set((R <= 25) & (b.Y >= g - 2) & (b.Y < g) & ((ph < .07) & (R > 4) | (np.abs((R + .4) % 5) < .75) | (R > 23.8)), 'bone_block'); disc(b, 3, g - 1, g - 1, 'sea_lantern'); b.cyl(C, C, 29, g - 4, g - 1, [('polished_blackstone_bricks', 3), ('deepslate_tiles', 2)], 25)
    # la catedral rota en fragmentos que flotan
    s = D.soul_cathedral(); cx, cz = 40, 57; an = np.arctan2(s.Z - cz, s.X - cx); hi = s.Y > 36
    cuts = [((an > -.9) & (an < .7), 26, 14, 6, False), ((an >= .7) & (an < 2.2) & ~hi, 0, 0, 34, False), ((an >= 2.2) | (an < -2.3), -28, 26, 4, False), ((an >= -2.3) & (an <= -.9) & (s.Y > 14) & hi, 2, 44, -20, False), ((an >= .7) & (an < 2.2) & hi, 0, 22, 40, False)]
    for m, dx, dy, dz, fl in cuts: stamp(b, s, slice(None), slice(9, None), slice(None), C - cx + dx, g - 6 + dy, C - cz + dz, fl, np.broadcast_to(m, s.a.shape))
    b.set((R <= 25) & (b.Y >= g) & (b.Y <= g + 30), AIR); b.box(C - 5, g, C - 27, C + 5, g + 10, C - 14, AIR)
    # helices de libros
    for k in range(2):
        for i in range(210):
            u = i / 209; a = k * math.pi + u * 11; rr = 30 + 8 * math.sin(u * 3.1); x, y, z = C + math.cos(a) * rr, 18 + u * 112, C + math.sin(a) * rr; b.box(int(x), int(y), int(z), int(x) + 1, int(y) + (2 if i % 3 else 1), int(z) + 1, 'bookshelf', 'empty')
    for i in range(16): a = i * math.pi / 8; x, z = C + math.cos(a) * 27.4, C + math.sin(a) * 27.4; (b.box(round(x), g, round(z), round(x), g + 3 + i % 3, round(z), 'bone_block'), b.put(round(x), g + 4 + i % 3, round(z), 'soul_lantern[hanging=false]')) if math.sin(a) > -.9 else None
    # organo colosal al fondo
    for i in range(-12, 13): h = 30 + 22 * abs(math.sin(i * .42)) ; x = C + i * 3; b.cyl(x, 146, 1, g - 14, g - 14 + int(h) + 24, [('waxed_oxidized_cut_copper', 1)] if i % 2 else 'gold_block')
    return finish(b, 'sea_lantern', 8)

def devourer_eye():
    b = new('devourer_eye', 150, 56, 10); g = 56; R, A = polar(b); r = np.random.default_rng(8)
    d = np.sqrt((b.X - C) ** 2 + (b.Y - (g - 26)) ** 2 + (b.Z - C) ** 2); S = [('quartz_block', 5), ('bone_block', 1), ('white_concrete', 3)]
    b.set((d <= 40) & (b.Y < g) & (b.Y >= 0), S); 
    for i in range(40):  # venas
        a = i * .157 + r.uniform(-.1, .1); amp = r.uniform(.05, .2); f = r.uniform(4, 9)
        curve(b, lambda u: (C + math.cos(a + amp * math.sin(u * f)) * 40.2 * math.cos(math.pi * .5 * (.52 - u * .95)), g - 26 + 40.2 * math.sin(math.pi * .5 * (.52 - u * .95)), C + math.sin(a + amp * math.sin(u * f)) * 40.2 * math.cos(math.pi * .5 * (.52 - u * .95))), 90, lambda u: .9 - .4 * u, 'red_concrete')
    b.set((b.Y >= g), AIR, 'solid'); n = np.sin(A * 34 + np.sin(R * .8) * 1.4) + .6 * np.sin(A * 13 - R * .3); top = b.Y == g - 1
    b.set((R <= 26) & top, 'purple_concrete'); b.set((R <= 26) & top & (n > .5), 'magenta_concrete'); b.set((R <= 26) & top & (n > 1.2), 'pearlescent_froglight'); b.set((R <= 26) & top & (n < -.8), 'black_concrete'); b.set((R <= 26) & (R > 24.6) & top, 'black_concrete'); b.set((R <= 10 + .8 * np.sin(A * 22)) & top, 'black_concrete'); b.set((R <= 11.6 + .8 * np.sin(A * 22)) & (R > 10 + .8 * np.sin(A * 22)) & top, 'pearlescent_froglight')
    # parpado-fauces: colmillos curvos
    for i in range(26):
        a = i * 2 * math.pi / 26 + .12
        if math.sin(a) < -.97: continue
        H = 34 + 10 * math.sin(i * 1.7) + 14 * max(0, math.sin(a)); curve(b, lambda u: (C + math.cos(a) * (33 + 13 * math.sin(u * 2.4) - 12 * u), g - 6 + H * u, C + math.sin(a) * (33 + 13 * math.sin(u * 2.4) - 12 * u)), 60, lambda u: 3.5 * (1 - u) + .4, [('bone_block', 4), ('calcite', 1)])
    b.set((np.abs(R - 34) < 4.4 - np.abs(b.Y - g + 5) * .7) & (np.abs(b.Y - g + 5) < 6), [('crimson_nylium', 2), ('red_nether_bricks', 2), ('nether_wart_block', 2)])
    # agujero negro con disco de acrecion
    hy = 122; hz = C + 22; curve(b, lambda u: (C + math.cos(u * 6.283) * 26, hy + math.sin(u * 6.283) * 9, hz + math.sin(u * 6.283) * 24), 500, 1.4, [('magenta_stained_glass', 2), ('pearlescent_froglight', 1)]); curve(b, lambda u: (C + math.cos(u * 6.283) * 21, hy + math.sin(u * 6.283) * 7.4, hz + math.sin(u * 6.283) * 19), 440, 1.6, [('shroomlight', 2), ('orange_stained_glass', 1)]); curve(b, lambda u: (C + math.cos(u * 6.283) * 16.5, hy + math.sin(u * 6.283) * 6, hz + math.sin(u * 6.283) * 15), 360, 1.2, 'ochre_froglight'); ball(b, C, hy, hz, 11.5, 'black_concrete')
    curve(b, lambda u: (C + math.cos(u * 6.283) * 13, hy + math.sin(u * 6.283) * 13, hz), 260, .7, 'ochre_froglight', 'empty')
    # tentaculos desde el abismo
    for i in range(9):
        a = i * .698 + .35
        if math.sin(a) < -.9: continue
        curve(b, lambda u: (C + math.cos(a + .5 * math.sin(u * 4)) * (24 + 42 * math.sin(u * 2.3)), 4 + u * (88 + i * 5 % 21) , C + math.sin(a + .5 * math.sin(u * 4)) * (24 + 42 * math.sin(u * 2.3))), 170, lambda u: 5 * (1 - u) + .8, [('black_concrete', 3), ('obsidian', 3), ('crying_obsidian', 1), ('purple_concrete', 1)], 'empty')
    # mundos devorados
    for x, y, z, rr, m in ((18, 96, 26, 7, [('grass_block', 2), ('blue_concrete', 3)]), (134, 104, 38, 9, [('netherrack', 3), ('magma_block', 1)]), (130, 78, 128, 6, [('end_stone', 3)]), (22, 112, 118, 8, [('blue_ice', 2), ('packed_ice', 2)])): ball(b, x, y, z, rr, m); ball(b, x + rr * .6, y + rr * .5, z - rr * .5, rr * .65, AIR)
    return finish(b, 'pearlescent_froglight', 9)

REALMS = [inverted_graveyard, crimson_loom, eclipse_hourglass, frozen_tsunami, drowned_bloom, hurricane_eye, titan_palm, star_forge, shattered_choir, devourer_eye]
COL.update(white_concrete='cfd5d6', black_wool='141519', gray_wool='3e4447', light_gray_wool='8e8e86', red_wool='a02722', yellow_stained_glass='e5e533', glass='c8dce4', sand='dbcfa3', pink_wool='ed8dac', pink_concrete='d5658e', magenta_wool='bd44b3', magenta_concrete='a9309f', lime_concrete='5ea818', lime_wool='70b919', yellow_concrete='f0af15', calcite='dfe0dc', smooth_quartz='ebe5de', cyan_terracotta='565b5b', spruce_planks='725430', birch_planks='c0af79', oak_planks='a2824e', red_terracotta='8f3d2e', oak_log='6d5532', waxed_cut_copper='bf6a50', orange_stained_glass='d87f33', blue_stained_glass='334cb2', bookshelf='8a6a40', red_carpet='a02722', purple_carpet='792aac', crimson_nylium='831f1f', nether_wart_block='730202', blue_concrete='2c2e8f')
if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    for f in REALMS:
        if sys.argv[2:] and f.__name__ not in sys.argv[2:]: continue
        b = f(); q = (np.sqrt((b.X - C) ** 2 + (b.Z - C) ** 2) <= 20)[:, 0, :]; fl = b.a[:, b.g - 1, :]; print(b.name, b.a.shape, int((b.a > 1).sum()), 'suelo', bool((fl[q] > 1).all()), 'libre', int((b.a[:, b.g:b.g + 9, :] > 1)[(np.broadcast_to(q[:, None, :], (SZ, 9, SZ)))].sum()), [n for n in b.pal[2:] if color(n) == (255, 0, 200)], flush=True); render(b, f'{out}/{b.name}.png', s=2)
