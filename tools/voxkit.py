"""Kit de construccion por voxeles para las mazmorras: primitivas, exportacion, render y verificacion de rutas."""
import gzip, json, math, re, struct
from collections import deque
import numpy as np
from PIL import Image, ImageDraw
AIR = 'air'
STEP = {'n': (0, -1, 'north'), 's': (0, 1, 'south'), 'w': (-1, 0, 'west'), 'e': (1, 0, 'east')}
class B:
    def __init__(s, name, W, H, D, ground, seed=1):
        s.name, s.W, s.H, s.D, s.g = name, W, H, D, ground
        s.a = np.zeros((W, H, D), np.uint16); s.pal = ['', AIR]; s.X, s.Y, s.Z = np.ogrid[:W, :H, :D]; s.rng = np.random.default_rng(seed); s.start = None
    def id(s, n):
        if n not in s.pal: s.pal.append(n)
        return s.pal.index(n)
    def set(s, mask, mat, only=None):
        mask = np.broadcast_to(mask, s.a.shape)
        if only == 'solid': mask = mask & (s.a > 1)
        elif only == 'empty': mask = mask & (s.a <= 1)
        elif only == 'keep': mask = mask & (s.a == 0)
        if isinstance(mat, str): s.a[mask] = s.id(mat); return
        ids = np.array([s.id(m) for m, _ in mat]); w = np.array([w for _, w in mat], float)
        s.a[mask] = s.rng.choice(ids, int(mask.sum()), p=w / w.sum())
    def bm(s, x0, y0, z0, x1, y1, z1): return (s.X >= x0) & (s.X <= x1) & (s.Y >= y0) & (s.Y <= y1) & (s.Z >= z0) & (s.Z <= z1)
    def box(s, x0, y0, z0, x1, y1, z1, mat, only=None):
        x0, x1, y0, y1, z0, z1 = max(0, x0), min(s.W - 1, x1), max(0, y0), min(s.H - 1, y1), max(0, z0), min(s.D - 1, z1)
        if x1 < x0 or y1 < y0 or z1 < z0: return
        t = s.a[x0:x1 + 1, y0:y1 + 1, z0:z1 + 1]; m = np.ones(t.shape, bool)
        if only == 'solid': m = t > 1
        elif only == 'empty': m = t <= 1
        elif only == 'keep': m = t == 0
        if isinstance(mat, str): t[m] = s.id(mat); return
        ids = np.array([s.id(q) for q, _ in mat]); w = np.array([q for _, q in mat], float); t[m] = s.rng.choice(ids, int(m.sum()), p=w / w.sum())
    def put(s, x, y, z, mat, only=None): s.box(x, y, z, x, y, z, mat, only)
    def room(s, x0, y0, z0, x1, y1, z1, wall, floor=None, ceil=None):
        s.box(x0, y0, z0, x1, y1, z1, wall); s.box(x0 + 1, y0 + 1, z0 + 1, x1 - 1, y1 - 1, z1 - 1, AIR)
        if floor: s.box(x0 + 1, y0, z0 + 1, x1 - 1, y0, z1 - 1, floor)
        if ceil: s.box(x0 + 1, y1, z0 + 1, x1 - 1, y1, z1 - 1, ceil)
    def cyl(s, cx, cz, r, y0, y1, mat, inner=None, only=None):
        d = (s.X - cx) ** 2 + (s.Z - cz) ** 2; m = (d <= (r + .3) ** 2) & (s.Y >= y0) & (s.Y <= y1)
        if inner is not None: m = m & (d > (inner + .3) ** 2)
        s.set(m, mat, only)
    def cone(s, cx, cz, r, y0, h, mat, curve=1.0, hollow=False, only=None):
        t = np.clip((s.Y - y0) / h, 0, 1); rr = r * (1 - t) ** curve + .4; d = np.sqrt((s.X - cx) ** 2 + (s.Z - cz) ** 2); m = (d <= rr) & (s.Y >= y0) & (s.Y <= y0 + h)
        s.set(m, mat, only)
        if hollow: s.set((d <= rr - 1.8) & (s.Y >= y0) & (s.Y <= y0 + h - 3), AIR)
    def ell(s, cx, cy, cz, rx, ry, rz, mat, thick=None, ymin=0, only=None):
        q = lambda k: ((s.X - cx) / (rx - k)) ** 2 + ((s.Y - cy) / (ry - k)) ** 2 + ((s.Z - cz) / (rz - k)) ** 2
        s.set((q(0) <= 1) & (s.Y >= ymin), mat, only)
        if thick: s.set((q(thick) <= 1) & (s.Y >= ymin), AIR)
    def pyr(s, cx, cz, r, y0, n, step, mat, sh=1):
        """Piramide escalonada; devuelve la altura superior."""
        for i in range(n): s.box(cx - r + i * step, y0 + i * sh, cz - r + i * step, cx + r - i * step, y0 + i * sh + sh - 1, cz + r - i * step, mat)
        return y0 + n * sh
    def stair(s, x0, x1, y, z, d, n, st, base=None, head=4, along='z'):
        """n peldanos ancho x0..x1 subiendo hacia d (n/s/e/w) desde (y,z). Con d=e/w, x0..x1 es el rango en Z y z la X inicial."""
        dx, dz, f = STEP[d]
        for i in range(n):
            if dz: xa, xb, za, zb = x0, x1, z + dz * i, z + dz * i
            else: xa, xb, za, zb = z + dx * i, z + dx * i, x0, x1
            s.box(xa, y + i + 1, za, xb, y + i + head, zb, AIR); s.box(xa, y + i, za, xb, y + i, zb, f'{st}[facing={f}]')
            if base: s.box(xa, y + i - 1, za, xb, y + i - 1, zb, base)
    def spiral(s, cx, cz, r, y0, y1, mat, w=2, rate=1.35, core=None, end=None):
        k = 0; y = y0; n = max(8, int(2 * math.pi * r * 1.5)); per = n / (2 * math.pi * r) * rate
        cells = []; a0 = 0 if end is None else end - 2 * math.pi * ((y1 - y0 + 1) * per) / n
        while y <= y1:
            a = a0 + 2 * math.pi * k / n
            for q in range(w): cells.append((round(cx + math.cos(a) * (r - q)), y, round(cz + math.sin(a) * (r - q))))
            k += 1; y = y0 + int(k / per)
        for x, y, z in cells: s.box(x, y + 1, z, x, y + 3, z, AIR)
        for x, y, z in cells: s.put(x, y, z, mat)
        if core: s.box(cx, y0, cz, cx, y1, cz, core)
    def gable(s, x0, x1, z0, z1, y, mat, sh=1, over=1):
        n = (x1 - x0) // 2 + over
        for i in range(n + 1): 
            for xa in (x0 - over + i, x1 + over - i): s.box(xa, y + i * sh, z0 - over, xa, y + i * sh + sh, z1 + over, mat)
            s.box(x0 - over + i + 1, y + i * sh, z0, x1 + over - i - 1, y + i * sh + sh - 1, z0, mat); s.box(x0 - over + i + 1, y + i * sh, z1, x1 + over - i - 1, y + i * sh + sh - 1, z1, mat)
            s.box(x0 - over + i + 1, y + i * sh, z0 + 1, x1 + over - i - 1, y + i * sh + sh - 1, z1 - 1, AIR)
        return y + n * sh
    def arch(s, xc, w, y, h, z0, z1, mat=AIR, axis='z'):
        """Vano ojival centrado."""
        for i in range(-w, w + 1):
            t = h + int(round((1 - (abs(i) / (w + .6)) ** 1.6) * w * 1.3))
            if axis == 'z': s.box(xc + i, y, z0, xc + i, y + t - 1, z1, mat)
            else: s.box(z0, y, xc + i, z1, y + t - 1, xc + i, mat)
    def clear(s, x0, z0, x1, z1): s.box(x0, s.g, z0, x1, s.H - 1, z1, AIR, 'keep')
    def clearc(s, cx, cz, r): s.set(((s.X - cx) ** 2 + (s.Z - cz) ** 2 <= r * r) & (s.Y >= s.g), AIR, 'keep')
    def chest(s, x, y, z, f, tier): s.put(x, y, z, f'!chest:{tier}:{dict(n="north", s="south", e="east", w="west")[f]}'); 
    def spawner(s, x, y, z, mob): s.put(x, y, z, f'!spawner:{mob}')
    def altar(s, x, y, z, n): s.put(x, y, z, f'!altar:{n}')
    # ---- salida
    def connect(s):
        """Calcula conexiones de barrotes, vallas, cristales y muros."""
        solid = s.a > 1
        for i, n in list(enumerate(s.pal)):
            if '[' in n or not re.search(r'(_bars|_fence|_pane|_wall)$', n): continue
            wall = n.endswith('_wall')
            for x, y, z in np.argwhere(s.a == i):
                st = []
                for d, (dx, dz) in dict(north=(0, -1), south=(0, 1), west=(-1, 0), east=(1, 0)).items():
                    X, Z = x + dx, z + dz; c = 0 <= X < s.W and 0 <= Z < s.D and solid[X, y, Z] and not re.search('lantern|carpet|stairs|slab|chain|fire|rod|cobweb|water|lava|!', s.pal[s.a[X, y, Z]])
                    st.append(f"{d}={('low' if c else 'none') if wall else str(bool(c)).lower()}")
                s.a[x, y, z] = s.id(n + '[' + ','.join(st) + (',up=true' if wall else '') + ']')
    def export(s, path):
        """gzip: json de cabecera (long int) + RLE (id u16, n u16) recorriendo x,z,y."""
        f = s.a.transpose(0, 2, 1).reshape(-1); cut = np.flatnonzero(np.diff(f)) + 1; st = np.concatenate([[0], cut]); ln = np.diff(np.concatenate([st, [len(f)]])); out = bytearray()
        for v, n in zip(f[st].tolist(), ln.tolist()):
            while n > 0: k = min(n, 65535); out += struct.pack('>HH', v, k); n -= k
        used = json.dumps(dict(size=[s.W, s.H, s.D], ground=s.g, palette=s.pal)).encode()
        with open(path, 'wb') as fh: fh.write(gzip.compress(struct.pack('>I', len(used)) + used + bytes(out), 9, mtime=0))
    def reach(s):
        """BFS caminando desde el exterior. Devuelve objetivos no alcanzados."""
        nonsolid = [i for i, n in enumerate(s.pal) if n in ('', AIR) or re.search('carpet|cobweb|lantern|chain|fire|torch|roots|vine|_rod|sculk_vein|moss_carpet|ladder|water', n)]
        bad = [i for i, n in enumerate(s.pal) if 'lava' in n]
        ns = np.isin(s.a, nonsolid); lava = np.isin(s.a, bad); half = np.isin(s.a, [i for i, n in enumerate(s.pal) if re.search('slab|stairs', n)])
        ext = s.a == 0
        for y in range(s.g): ns[:, y, :] &= ~ext[:, y, :]
        def ok(x, y, z): return 0 <= x < s.W and 1 <= y < s.H - 1 and 0 <= z < s.D and ns[x, y, z] and ns[x, y + 1, z] and not ns[x, y - 1, z] and not lava[x, y - 1, z] and not lava[x, y, z]
        q = deque([s.start]); seen = {s.start}; assert ok(*s.start), ('inicio invalido', s.start)
        while q:
            x, y, z = q.popleft()
            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                X, Z = x + dx, z + dz
                if not (0 <= X < s.W and 0 <= Z < s.D): continue
                if ok(X, y + 1, Z) and y + 2 < s.H and ns[x, y + 2, z]: c = (X, y + 1, Z)
                else:
                    if not (ns[X, y, Z] and ns[X, y + 1, Z]): continue
                    Y = y
                    while Y > 1 and y - Y <= 5 and not ok(X, Y, Z): Y -= 1
                    if not ok(X, Y, Z): continue
                    c = (X, Y, Z)
                if c not in seen: seen.add(c); q.append(c)
        miss = []; cnt = dict(chest=0, spawner=0, altar=0); s.seen = seen
        for i, n in enumerate(s.pal):
            if not n.startswith('!'): continue
            for x, y, z in np.argwhere(s.a == i).tolist():
                cnt[n[1:].split(':')[0]] += 1
                if not any((x + a, y + c, z + b) in seen for a in range(-3, 4) for b in range(-3, 4) for c in range(-2, 2) if abs(a) + abs(b) <= 4): miss.append((n, x, y, z))
        return cnt, miss
COL = dict(stone_bricks='7c7b7c', cracked_stone_bricks='747374', mossy_stone_bricks='70775f', cobblestone='7f7e7f', mossy_cobblestone='6c7a5c', polished_andesite='848786', andesite='888889', tuff='6c6d66', tuff_bricks='62675f', deepslate_bricks='464647', deepslate_tiles='363637', cracked_deepslate_bricks='404041', polished_deepslate='484849', chiseled_deepslate='363636', cobbled_deepslate='4d4d50',
 sandstone='d8cb9b', smooth_sandstone='dfd6aa', cut_sandstone='d9ce9f', chiseled_sandstone='d8ca99', red_sandstone='ba631d', cut_red_sandstone='bd6520', gold_block='f6d03d', lapis_block='1e438c', orange_terracotta='a15325', packed_ice='8db4fa', blue_ice='74a7fd', snow_block='f9fefe', ice='91b7fd', prismarine='639c97', dark_prismarine='335b4b', prismarine_bricks='63ab9e', light_blue_stained_glass='6699d8', quartz_block='ebe5de', quartz_bricks='eae5dd',
 mud_bricks='896749', packed_mud='8e6a4f', mud='3c393c', mangrove_roots='4a3b26', muddy_mangrove_roots='463a30', mangrove_log='54422a', mangrove_wood='54422a', moss_block='596d2d', oak_leaves='4a7a2c', mangrove_leaves='4a7a2c', azalea_leaves='5a702c', flowering_azalea_leaves='7a6f5a', shroomlight='f09246', ochre_froglight='faf5ce', verdant_froglight='e5f4e4', pearlescent_froglight='f5f0ef', sea_lantern='acc7be', glowstone='ab8354',
 obsidian='0f0a18', crying_obsidian='200a3c', blackstone='2a2329', polished_blackstone='353038', polished_blackstone_bricks='302b32', cracked_polished_blackstone_bricks='2c262b', gilded_blackstone='5a4030', basalt='49484d', polished_basalt='58585b', smooth_basalt='48484e', magma_block='8e3f1f', nether_bricks='2c161a', red_nether_bricks='460709', chiseled_nether_bricks='2f171b', lava='ff6a10', netherrack='612626', amethyst_block='8561bf', soul_sand='513e32', soul_soil='4b392e', purpur_block='a97da9', purpur_pillar='ab7eab', end_stone='dbdf9e', end_stone_bricks='dae0a2', black_concrete='080a0f', purple_concrete='641f9c', magenta_stained_glass='b24cd8', purple_stained_glass='7f3fb2', cobweb='e4e9ea', white_wool='e9ecec', purple_wool='792aac', mycelium='6f6265', dark_oak_wood='3c2e1a', dark_oak_planks='422b14', dark_oak_log='3c2e1a', sculk='0c1d24', bone_block='d1ceb3', copper_block='c06b4f', oxidized_copper='52a284', oxidized_cut_copper='4f997e', weathered_cut_copper='6d9167', waxed_oxidized_copper='52a284', waxed_oxidized_cut_copper='4f997e', waxed_weathered_cut_copper='6d9167', lightning_rod='c06b4f', iron_block='dcdcdc', water='3f76e4', soul_lantern='70d0d8', lantern='e0a050', red_concrete='8e2020', red_stained_glass='993333', cyan_stained_glass='4c7f99', crimson_planks='653046', gray_concrete='36393d', end_rod='f0e8e0', coarse_dirt='77553b', podzol='5b3f18', grass_block='6a9a4a', chain='30343f', iron_bars='88898a', reinforced_deepslate='50534f')
def color(n):
    if n.startswith('!'): return dict(chest=(255, 160, 0), spawner=(255, 0, 0), altar=(255, 0, 255))[n[1:].split(':')[0]]
    k = n.split('[')[0]
    for t in (k, k.replace('_stairs', 's'), k.replace('_stairs', ''), k.replace('_slab', 's'), k.replace('_slab', ''), k.replace('_wall', 's'), k.replace('_wall', ''), k.replace('_stairs', '_block'), k.replace('_slab', '_block'), k.replace('_stairs', '_planks'), k.replace('_fence', '_planks'), k.replace('soul_fire', 'soul_lantern').replace('fire', 'lantern'), k.replace('smooth_quartz_stairs', 'quartz_block'), k.replace('_fence', 's')):
        if t in COL: c = COL[t]; return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))
    return (255, 0, 200)
def render(b, path, cut=None, s=3):
    a = b.a.copy()
    if cut == 'x': a[:b.W // 2] = 0
    sol = a > 1; W, H, D = a.shape; pad = np.pad(sol, 1); vis = sol & ~(pad[:-2, 1:-1, 1:-1] & pad[1:-1, 2:, 1:-1] & pad[1:-1, 1:-1, :-2])
    pts = np.argwhere(vis); pts = pts[np.lexsort((pts[:, 1], -(pts[:, 0] + pts[:, 2])))]
    im = Image.new('RGB', ((W + D) * s + 8, int((W + D) * s / 2 + H * s * 1.15) + 8), (120, 160, 210)); dr = ImageDraw.Draw(im); C = [color(n) if n and n != AIR else (0, 0, 0) for n in b.pal]
    for x, y, z in pts.tolist():
        c = C[a[x, y, z]]; f = .55 + .55 * y / H; c = tuple(int(q * f) for q in c); px = (W - x + z - 1) * s + 4; px = (x - z + D) * s + 4; py = ((W - x + D - z)) * s / 2; py = im.height - 4 - (x + z) * s / 2 - y * s * 1.15
        t = py - s * 1.15; T = tuple(min(255, int(q * 1.15)) for q in c); L = tuple(int(q * .62) for q in c); Rr = tuple(int(q * .85) for q in c)
        dr.polygon([(px - s, t - s / 2), (px, t - s), (px + s, t - s / 2), (px, t)], fill=T); dr.polygon([(px - s, t - s / 2), (px, t), (px, py), (px - s, py - s / 2)], fill=L); dr.polygon([(px + s, t - s / 2), (px, t), (px, py), (px + s, py - s / 2)], fill=Rr)
    im.save(path)
