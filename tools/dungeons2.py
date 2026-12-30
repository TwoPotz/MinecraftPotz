"""Ruinas 10-29. Cada una es una silueta que se reconoce de lejos y su sala de jefe es distinta."""
import sys
from dkit import *

def lantern_abbey():
    b = begin('lantern_abbey', 91, 92, 91, 6); g = 6; c = 45; S = [('stone_bricks', 5), ('mossy_stone_bricks', 2), ('andesite', 1)]; K = [('polished_blackstone', 3), ('polished_deepslate', 1)]; R = [('dark_oak_planks', 4), ('dark_oak_log', 1)]
    b.box(8, 2, 8, 82, 5, 82, S); b.clear(4, 0, 86, 86); road(b, c - 5, c + 5, 10, 'cobblestone')
    # claustro
    b.box(10, g, 10, 80, g + 9, 80, S); b.box(12, g, 12, 78, g + 9, 78, AIR); b.box(12, g + 9, 12, 78, g + 9, 78, R); b.box(20, g, 20, 70, g + 9, 70, S); b.box(21, g, 21, 69, g + 40, 69, AIR); b.box(21, g - 1, 21, 69, g - 1, 69, [('grass_block', 5), ('moss_block', 2)])
    for q in range(24, 68, 6):
        for w in (20, 70): b.arch(q, 2, g, 4, w, w); b.arch(q, 2, g, 4, w, w, AIR, 'x')
    for q in range(16, 78, 8):
        for w in (16, 74): b.put(q, g + 8, w, 'lantern[hanging=true]'); b.put(w, g + 8, q, 'lantern[hanging=true]')
    for i in range(6): b.box(9 + i, g + 10 + i, 9 + i, 81 - i, g + 10 + i, 81 - i, R); b.box(10 + i, g + 10 + i, 10 + i, 80 - i, g + 10 + i, 80 - i, AIR); b.box(21 - i, g + 10 + i, 21 - i, 69 + i, g + 10 + i, 69 + i, R); b.box(22 - i, g + 10 + i, 22 - i, 68 + i, g + 10 + i, 68 + i, AIR)
    b.box(16, g + 9, 16, 74, g + 9, 74, R, 'solid'); b.arch(c, 4, g, 7, 8, 13); 
    for x in (10, 80):
        for z in (10, 80): spire(b, x, z, 6, 3, g + 22, S, R, 14, 'yellow_stained_glass'); fence_gap(b, x + (4 if x < c else -4), g, z + (4 if z < c else -4), 2)
    # el farol
    y0 = g + 16; b.cyl(c, c, 15, y0 - 3, y0 - 1, K); b.cyl(c, c, 16, y0 - 1, y0 - 1, 'gold_block', 15); b.cyl(c, c, 14, y0, y0 + 30, 'yellow_stained_glass', 13); b.cyl(c, c, 13, y0, y0 + 30, AIR)
    ringof(b, c, c, 14, 8, lambda i, x, z: (b.box(x - 1, g - 1, z - 1, x + 1, y0 + 31, z + 1, K), b.box(x, y0 + 32, z, x, y0 + 36, z, K)), pi / 8)
    for y in (y0 + 10, y0 + 20, y0 + 30): b.cyl(c, c, 15, y, y, K, 13)
    b.cone(c, c, 18, y0 + 31, 14, K, 1.2); torus(b, c, y0 + 50, c, 6, 1, 'gold_block', 'z'); b.ell(c, y0 + 21, c, 6, 9, 6, [('shroomlight', 4), ('ochre_froglight', 2)]); b.cone(c, c, 3, y0 + 28, 6, 'ochre_froglight'); b.box(c, y0 + 29, c, c, y0 + 32, c, K)
    b.cyl(c, c, 4, g, y0 - 3, S); b.spiral(c, c, 20, g, y0 - 1, R, 5, 3.4, None, -pi / 2 - .2); b.box(c - 3, y0 - 1, c - 21, c + 3, y0 - 1, c - 13, K); b.box(c - 2, y0, c - 18, c + 2, y0 + 5, c - 12, AIR)
    stage(b, c, c, y0, K); sp(b, (30, g, 30), (60, g, 60), (15, g, c), (75, g, c), (c, g, 75)); ch(b, (14, g, 76, 'n'), (76, g, 76, 'n'), (c + 7, y0, c + 7, 'n'), (c - 7, y0, c + 7, 'n')); b.start = (c, g, 2); return b

def sunken_galleon():
    b = begin('sunken_galleon', 61, 96, 111, 14); g = 14; c = 30; P = [('spruce_planks', 5), ('dark_oak_planks', 3), ('stripped_spruce_wood', 1)]; H = [('dark_oak_planks', 5), ('dark_oak_wood', 1), ('mossy_cobblestone', 1)]; SA = [('white_wool', 4), ('light_gray_wool', 1)]
    b.clear(2, 0, 58, 110); b.box(6, g - 5, 4, 54, g - 1, 108, [('sand', 4), ('gravel', 1)]); 
    zz = b.Z; t = np.clip((zz - 14) / 88., 0, 1); half = 15 * np.sin(np.clip(t * 1.25 + .12, 0, 1) * pi / 2) ** .8; hull = np.where(t < .75, half, 15 - (t - .75) * 10)
    deck = g + 10; yy = np.clip((b.Y - 1) / (deck - 1.), 0, 1); w = hull * (.35 + .65 * yy ** .55); inn = (np.abs(b.X - c) <= w) & (zz >= 14) & (zz <= 102) & (b.Y >= 1)
    b.set(inn & (b.Y <= deck + 3), H); ins = (np.abs(b.X - c) <= w - 1.6) & (zz >= 17) & (zz <= 100); b.set(ins & (b.Y >= 3) & (b.Y < deck), AIR); b.set(ins & (b.Y > deck), AIR); b.set(ins & (b.Y == g - 1), P); b.set(ins & (b.Y == deck), P); b.set(inn & (b.Y == deck - 3), 'gold_block', 'solid') ; b.set(ins & (b.Y >= deck - 4) & (b.Y < deck), AIR)
    # castillo de popa y proa
    b.box(c - 13, deck + 1, 80, c + 13, deck + 11, 102, H); b.box(c - 11, deck + 1, 82, c + 11, deck + 9, 100, AIR); b.box(c - 13, deck + 10, 80, c + 13, deck + 10, 103, P); battlement(b, c - 13, 80, c + 13, 103, deck + 11, 'dark_oak_fence')
    for x in range(c - 10, c + 11, 5): b.box(x - 1, deck + 3, 102, x + 1, deck + 7, 103, 'yellow_stained_glass'); b.box(x - 1, deck + 3, 101, x + 1, deck + 7, 101, AIR)
    b.arch(c, 3, deck + 1, 5, 79, 82); line(b, (c, deck + 2, 16), (c, deck + 16, 1), 1.2, 'dark_oak_wood')
    for z, h in ((34, 52), (62, 60)):
        curve(b, lambda u: (c + 5 * u * u, 3 + (deck + h) * u, z), 130, 1.5, 'dark_oak_wood')
        for k, (yq, wq) in enumerate(((18, 20), (34, 15), (47, 10))):
            if yq > h - 6: continue
            y = deck + yq; line(b, (c - wq + 1, y + 10, z), (c + wq + 1, y + 10, z), .8, 'dark_oak_wood'); m = (b.X >= c - wq + 2) & (b.X <= c + wq) & (b.Y >= y - 2 + (np.abs(b.X - c) * .15)) & (b.Y <= y + 9) & (np.abs(b.Z - z + 2 + np.sin((b.Y - y + 2) / 11. * pi) * 4) < .8); hole = np.sin(b.X * 1.1 + k) + np.sin(b.Y * .9 + z) > 1.2; b.set(m & ~hole, SA)
    for z in range(26, 78, 8):
        for s in (-1, 1): x = int(hull[0, 0, z]) * s + c; b.box(x - 1, g + 2, z, x + 1, g + 3, z, 'polished_deepslate'); b.box(min(x, x - s * 3), g + 1, z - 1, max(x, x - s * 3), g + 1, z + 1, P)
    # brecha de entrada en la amura y escala al combes
    b.box(c - 4, g, 6, c + 4, g + 5, 24, AIR); b.box(c - 5, g - 1, 4, c + 5, g - 1, 24, P); b.stair(c - 2, c + 2, g, 30, 's', deck - g + 1, 'spruce_stairs', 'spruce_planks', 5); b.box(c - 2, deck, 30, c + 2, deck, 39, AIR); b.stair(c - 2, c + 2, g, 30, 's', deck - g + 1, 'spruce_stairs', 'spruce_planks', 4)
    # bodega del almirante bajo la popa: sala del trono
    for i in range(6): b.put(c - 9 + i * 4 - 1, deck + 8, 84, 'soul_lantern[hanging=true]')
    b.cyl(c, 92, 9, deck, deck, 'dark_prismarine', 8); stage(b, c, 93, deck + 1, [('prismarine_bricks', 2), ('dark_prismarine', 1)]); sp(b, (c - 8, g, 50), (c + 8, g, 66), (c, g, 90), (c - 9, deck + 1, 60), (c + 9, deck + 1, 48)); ch(b, (c - 6, g, 96, 'n'), (c + 6, g, 96, 'n'), (c - 9, deck + 1, 99, 'n'), (c + 9, deck + 1, 99, 'n'))
    for i in range(20): x, z = 8 + i * 7 % 46, 8 + i * 13 % 96; b.put(x, g, z, 'sea_pickle[pickles=3,waterlogged=false]' if 0 else 'dead_brain_coral_block', 'keep') if abs(x - c) > 17 else None
    b.start = (c, g, 5); return b

def mushroom_court():
    b = begin('mushroom_court', 95, 86, 95, 18); g = 18; c = 47; M = [('mycelium', 5), ('podzol', 2), ('moss_block', 1)]; ST = [('mushroom_stem', 1)]; RD = [('red_mushroom_block', 12), ('white_concrete', 1)]; BR = [('brown_mushroom_block', 1)]
    pad(b, c, c, 44, M, 5); road(b, c - 4, c + 4, 10, M)
    def shroom(x, z, h, r, cap, thick=2.2): b.cyl(x, z, max(1, r * .22), g - 2, g + h, ST); b.ell(x, g + h, z, r, r * .62, r, cap, 2, g + h); b.set(((b.X - x) ** 2 + (b.Z - z) ** 2 <= (r - 1) ** 2) & (b.Y == g + h), 'mushroom_stem'); [b.put(*(lambda q: (q[0], g + h - 1, q[1]))(pol(x, z, r * .6, k * 1.05)), 'shroomlight') for k in range(6)]
    ringof(b, c, c, 36, 9, lambda i, x, z: shroom(x, z, 16 + i * 7 % 17, 8 + i % 3 * 2, RD if i % 2 else BR) if abs(x - c) > 10 or z > 20 else None, .25)
    # la seta madre: sala interior dentro del tronco y corte bajo el sombrero
    b.cyl(c, c, 15, g - 1, g + 34, ST); b.cyl(c, c, 13, g, g + 33, AIR); b.cyl(c, c, 13, g - 1, g - 1, 'crimson_nylium'); b.ell(c, g + 36, c, 40, 28, 40, RD, 3, g + 36); b.cyl(c, c, 38, g + 36, g + 36, ST); b.cyl(c, c, 13, g + 36, g + 36, 'crimson_nylium')
    for i in range(14): a = i * .449; x, z = pol(c, c, 26, a); b.box(x, g + 33 - i % 4, z, x, g + 35, z, 'mushroom_stem'); b.put(x, g + 32 - i % 4, z, 'shroomlight')
    for i in range(5): a = i * 1.257 + .5; ball(b, c + cos(a) * 36, g + 46, c + sin(a) * 36, 5, 'white_concrete', None)
    b.ell(c, g + 36, c, 37, 25, 37, AIR, None, g + 37)
    b.arch(c, 4, g, 7, c - 17, c - 12); b.spiral(c, c, 12, g, g + 36, BR, 4, 2.4)
    # corte: tronos de seta y altar bajo la cupula
    b.set(((b.X - c) ** 2 + (b.Z - c) ** 2 > 14 ** 2) & ((b.X - c) ** 2 + (b.Z - c) ** 2 <= 36 ** 2) & (b.Y == g + 36), M); ringof(b, c, c + 0, 30, 12, lambda i, x, z: (b.box(x, g + 37, z, x, g + 41 + i % 3, z, 'mushroom_stem'), b.cyl(x, z, 3, g + 42 + i % 3, g + 42 + i % 3, 'red_mushroom_block'), b.put(x, g + 41 + i % 3, z, 'shroomlight') if 0 else b.put(x + 1, g + 41 + i % 3, z, 'shroomlight')))
    stage(b, c, c + 23, g + 37, 'red_mushroom_block'); sp(b, (c + 6, g, c), (c - 25, g, c + 4), (c + 25, g, c + 8), (c - 24, g + 37, c - 4), (c + 24, g + 37, c - 4)); ch(b, (c, g, c + 5, 'n'), (c - 3, g + 37, c + 32, 'n'), (c + 3, g + 37, c + 32, 'n'), (c - 20, g, c + 25, 'n')); b.start = (c, g, 3); return b

def clockwork_mill():
    b = begin('clockwork_mill', 87, 104, 87, 24); g = 24; c = 43; S = [('stone_bricks', 5), ('cobblestone', 1), ('polished_andesite', 2)]; W = [('oak_planks', 3), ('spruce_planks', 2)]; CU = [('waxed_cut_copper', 3), ('waxed_copper_block', 2)]
    pad(b, c, c, 40, [('grass_block', 4), ('coarse_dirt', 1)], 3); road(b, c - 4, c + 4, 26, 'cobblestone')
    # cuerpo conico del molino
    for y in range(0, 47): r = 17 - y * .12; b.cyl(c, c, r, g + y, g + y, S if y < 14 else 'white_terracotta' if y % 12 else 'dark_oak_planks'); b.cyl(c, c, r - 2, g + y, g + y, AIR)
    b.cone(c, c, 15, g + 47, 18, CU, .9); [b.box(c + dx, g + 18, c + dz, c + dx, g + 22, c + dz, 'yellow_stained_glass') for dx, dz in ((15, 0), (-15, 0), (0, 15))]
    # toda la finca es un engranaje, con piezas del reloj asomando de la tierra
    R0, A0 = polar_(b, c, c); b.set((R0 > 38.5) & (R0 <= 42.4) & ((R0 <= 40.4) | (np.sin(A0 * 30) > 0)) & (b.Y >= g - 3) & (b.Y <= g - 1) & (np.abs(b.X - c) > 4), CU); b.set((np.abs(R0 - 36.6) < .7) & (b.Y == g - 1) & (np.abs(b.X - c) > 4), 'polished_andesite')
    def cog_(x, y, z, r, ax, m, th=1):
        u, v, w = ((b.X - x, b.Y - y, b.Z - z) if ax == 'z' else (b.Z - z, b.Y - y, b.X - x)); q = np.hypot(u, v); a = np.arctan2(v, u); b.set((q <= r + 1.7 * (np.sin(a * int(r * 1.5)) > 0)) & (np.abs(w) <= th) & ((q > r * .72) | (q < r * .24) | (np.abs(np.sin(a * 3)) < .24)) & (b.Y >= g - 2), m)
    for x, z, r, ax, m in ((c - 28, c + 4, 13, 'x', CU), (c + 27, c + 10, 11, 'z', 'gold_block'), (c + 24, c - 18, 7, 'x', 'waxed_oxidized_cut_copper'), (c - 20, c + 26, 9, 'z', 'waxed_oxidized_cut_copper'), (c - 24, c - 20, 6, 'z', 'gold_block')): cog_(x, g + r * .35, z, r, ax, m)
    # esfera del reloj sobre la puerta, corredor de tejas y chimeneas de vapor
    hz0 = c - 17; rr0 = np.hypot(b.X - c, b.Y - g - 22); face = (b.Z >= hz0 - 2) & (b.Z <= hz0 + 2); b.set(face & (rr0 <= 8.3), 'gold_block'); b.set(face & (rr0 <= 7) & (b.Z <= hz0 - 1), 'white_concrete'); b.set((b.Z == hz0 - 2) & (rr0 <= 6.6) & (rr0 > 4.9) & (np.abs(np.sin(np.arctan2(b.Y - g - 22, b.X - c) * 6)) < .2), 'black_concrete'); b.box(c, g + 22, hz0 - 2, c, g + 26, hz0 - 2, 'black_concrete'); line(b, (c, g + 22, hz0 - 2), (c + 3, g + 20, hz0 - 2), .3, 'red_concrete')
    b.cyl(c, c, 19, g + 14, g + 14, W, 14); b.set((np.abs(R0 - 19) < .8) & (b.Y == g + 15), 'dark_oak_fence'); ringof(b, c, c, 17.5, 14, lambda i, x, z: line(b, (x, g + 13, z), pol(c, c, 15, i * TAU / 14)[0:1] + (g + 9,) + pol(c, c, 15, i * TAU / 14)[1:], .4, 'dark_oak_wood'))
    for s, h in ((-1, 30), (1, 24)): b.cyl(c + s * 19, c + 8, 2, g, g + h, CU); b.cyl(c + s * 19, c + 8, 3, g + h, g + h + 1, 'waxed_oxidized_cut_copper', 1); curve(b, lambda u: (c + s * (19 - 7 * u), g + 6 + 3 * sin(u * 3), c + 8 - 2 * u), 14, 1.2, CU, 'empty'); [ball(b, c + s * (19 + k * 1.2), g + h + 4 + k * 5, c + 8 + k * 2, 1.6 + k * .5, 'white_wool', 'empty') for k in range(4)]
    b.cyl(c, c, 14.2, g, g + 13, AIR) if 0 else None
    # aspas gigantes en la fachada
    hy, hz = g + 42, c - 17; line(b, (c, hy, c - 6), (c, hy, hz - 3), 2, 'dark_oak_wood'); ball(b, c, hy, hz - 3, 3.4, 'gold_block')
    for i in range(4):
        a = .5 + i * pi / 2; d = (cos(a), sin(a)); line(b, (c, hy, hz - 3), (c + d[0] * 38, hy + d[1] * 38, hz - 3), 1, 'dark_oak_wood')
        for k in range(6, 38, 1):
            for w in range(1, 8):
                if k % 5 == 0 or w == 7: x, y = c + d[0] * k - d[1] * w, hy + d[1] * k + d[0] * w; b.put(round(x), round(y), hz - 3, 'stripped_oak_wood')
                elif (k * 7 + w) % 11: x, y = c + d[0] * k - d[1] * w, hy + d[1] * k + d[0] * w; b.put(round(x), round(y), hz - 3, 'white_wool', 'empty')
    b.arch(c, 3, g, 5, c - 20, c - 13); b.cyl(c, c, 14, g - 1, g - 1, W)
    def gear(x, y, z, r, axis, m='waxed_copper_block', th=1):
        q = dict(y=lambda: (b.X - x, b.Z - z, b.Y - y), z=lambda: (b.X - x, b.Y - y, b.Z - z), x=lambda: (b.Z - z, b.Y - y, b.X - x))[axis](); R = np.sqrt(q[0] ** 2 + q[1] ** 2); A = np.arctan2(q[1], q[0]); tooth = r - 1.5 + 1.8 * (np.sin(A * max(6, int(r * 1.6))) > 0)
        b.set((R <= tooth) & (np.abs(q[2]) < th * .5 + .1) & ((R > r * .62) | (R < r * .22) | (np.abs(np.sin(A * 2)) < .2)), m)
    gear(c + 6, g + 30, c + 2, 8, 'y'); gear(c - 6, g + 34, c - 2, 7, 'y', 'gold_block'); b.box(c, g + 26, c, c, g + 46, c, 'dark_oak_wood')
    # sotano: la maquinaria, un reloj por suelo
    below(b, c, c, 32, 21, [('deepslate_bricks', 3), ('polished_deepslate', 1)], [('polished_andesite', 1)]); R, A = polar_(b, c, c); b.set((R <= 29) & (b.Y == 1) & (np.abs(np.sin(A * 6)) < .08) & (R > 20), 'gold_block'); b.set((np.abs(R - 28) < .6) & (b.Y == 1) | (np.abs(R - 19) < .5) & (b.Y == 1), 'waxed_copper_block'); line(b, (c, 1, c), (c + 14, 1, c - 9), .6, 'gold_block'); line(b, (c, 1, c), (c - 6, 1, c + 17), .6, 'gold_block')
    for i in range(6): a = i * 1.047 + .5; x, z = pol(c, c, 27, a); gear(x, 11, z, 7, 'z' if abs(cos(a)) < .6 else 'x', 'gold_block' if i % 2 else 'waxed_copper_block', 2)
    ringof(b, c, c, 24, 8, lambda i, x, z: (b.box(x, 2, z, x, 20, z, 'waxed_copper_block'), b.put(x, 6, z, 'shroomlight')), .39)
    b.cyl(c, c, 5, g - 5, g - 1, AIR) if 0 else None; down(b, c - 2, c + 2, c + 20 + 8, 'deepslate_brick_stairs', 'deepslate_bricks'); b.box(c - 3, g - 1, c + 4, c + 3, g - 1, c + 6, W)
    stage(b, c, c - 6, 2, 'waxed_copper_block'); sp(b, (c - 8, g, c + 4), (c + 9, g, c), (c - 20, 2, c + 6), (c + 20, 2, c + 6), (c, 2, c - 22)); ch(b, (c + 11, g, c + 3, 'w'), (c - 4, 2, c - 25, 's'), (c + 4, 2, c - 25, 's'), (c - 11, g, c - 3, 'e')); b.start = (c, g, 3); return b

def scarecrow_fields():
    b = begin('scarecrow_fields', 97, 100, 97, 20); g = 20; c = 48; HY = [('hay_block', 6), ('stripped_oak_wood', 1)]; CL = [('brown_wool', 3), ('red_terracotta', 1), ('brown_terracotta', 2)]
    b.box(4, g - 3, 4, 92, g - 1, 92, [('farmland', 1)] if 0 else [('coarse_dirt', 3), ('podzol', 1)]); b.clear(1, 0, 95, 95); road(b, c - 4, c + 4, 6, 'dirt_path')
    # laberinto de trigo gigante
    rng = b.rng; n = 11; seen = {(5, 0)}; st = [(5, 0)]; walls = {}; 
    b.box(4, g, 4, 92, g + 5, 92, [('hay_block', 1)]); cell = 8
    def cx(i): return 8 + i * cell
    def dig(x0, z0, x1, z1): b.box(min(x0, x1) - 2, g, min(z0, z1) - 2, max(x0, x1) + 2, g + 5, max(z0, z1) + 2, AIR); b.box(min(x0, x1) - 2, g - 1, min(z0, z1) - 2, max(x0, x1) + 2, g - 1, max(z0, z1) + 2, 'dirt_path')
    while st:
        i, j = st[-1]; opt = [(i + a, j + e) for a, e in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= i + a < n and 0 <= j + e < n and (i + a, j + e) not in seen]
        if not opt: st.pop(); continue
        k = opt[int(rng.integers(len(opt)))]; dig(cx(i), cx(j), cx(k[0]), cx(k[1])); seen.add(k); st.append(k)
    b.box(c - 2, g, 2, c + 2, g + 5, 9, AIR); b.box(c - 2, g - 1, 2, c + 2, g - 1, 9, 'dirt_path')
    b.cyl(c, c, 16, g, g + 6, AIR); b.cyl(c, c, 16, g - 1, g - 1, 'dirt_path')
    # el espantapajaros
    b.cyl(c, c + 6, 3, g - 3, g + 66, 'dark_oak_wood'); b.box(c - 38, g + 48, c + 5, c + 38, g + 51, c + 8, 'dark_oak_wood'); q = (np.abs(b.X - c) <= 11 - np.abs(b.Y - g - 38) * .12) & (np.abs(b.Z - c - 6) <= 7); b.set(q & (b.Y >= g + 26) & (b.Y <= g + 54), CL)
    b.set((np.abs(b.X - c) <= 38) & (np.abs(b.X - c) > 9) & (b.Y >= g + 45 - (np.abs(b.X - c) % 7) * .5) & (b.Y <= g + 53) & (np.abs(b.Z - c - 6) <= 4), CL); [line(b, (c + s * 38, g + 49 + k, c + 6), (c + s * 46, g + 44 + k * 3, c + 3 + k * 2), .8, 'hay_block') for s in (-1, 1) for k in range(3)]
    b.ell(c, g + 64, c + 6, 11, 11, 10, [('jack_o_lantern[facing=north]', 0.0001), ('orange_terracotta', 3), ('orange_wool', 2)]); [b.set((np.abs(np.abs(b.X - c) - 5) + np.abs(b.Y - g - 66) <= 2.4) & (b.Z <= c + 1) & (b.Z >= c - 5), 'shroomlight', 'solid')]; b.set((np.abs(b.X - c) <= 7) & (np.abs(b.Y - g - 59 + np.abs(b.X - c) % 3 * .8 - np.abs(b.X - c) * .3) <= 1) & (b.Z <= c + 2), 'shroomlight', 'solid')
    b.cyl(c, c + 6, 19, g + 72, g + 73, HY); b.cone(c, c + 6, 10, g + 73, 17, HY, .7); [curve(b, lambda u: (c + x + 4 * sin(u * 3), g + 26 - 14 * u, c + 6 + z), 16, lambda u: 1.6 - u, CL) for x, z in ((-8, -4), (-3, -5), (4, -5), (9, -3), (-6, 5), (6, 5))]
    # cuervos
    for i in range(7): a = i * .9; x, y, z = c - 30 + i * 10, g + 55 + i % 3, c + 6; ball(b, x, y, z, 1.6, 'black_wool'); line(b, (x - 3, y + 2, z), (x + 3, y + 2, z), .5, 'black_wool')
    # bodega de grano: trilladora
    below(b, c, c + 4, 30, 17, [('dark_oak_planks', 3), ('packed_mud', 2)], [('hay_block', 2), ('packed_mud', 3)], False); pillars(b, range(c - 22, c + 23, 11), (c - 16, c + 24), 2, 16, 'dark_oak_wood', 'dark_oak_planks', 'lantern'); down(b, c - 3, c + 3, c - 14 + 22, 'dark_oak_stairs', 'dark_oak_planks') if 0 else None
    for s in (-1, 1): curve(b, lambda u: (c + s * 14 + sin(u * 2.6) * 11 * s, 4 + 11 * u, c + 30), 40, 1, 'iron_block'); 
    b.stair(c - 3, c + 3, 2, c + 11, 'n', g - 2, 'dark_oak_stairs', 'dark_oak_planks', 5); stage(b, c, c + 22, 2, 'hay_block'); sp(b, (16, g, 40), (80, g, 40), (24, g, 80), (72, g, 80), (c - 20, 2, c + 4), (c + 20, 2, c + 4)); ch(b, (8, g, 88, 'n'), (88, g, 88, 'n'), (c - 4, 2, c + 32, 'n'), (c + 4, 2, c + 32, 'n'))
    for x, z in ((16, 40), (80, 40), (24, 80), (72, 80), (8, 88), (88, 88)): b.box(x - 1, g, z - 1, x + 1, g + 2, z + 1, AIR, 'solid') if 0 else None
    b.start = (c, g, 3); return b

def amber_palace():
    b = begin('amber_palace', 97, 88, 97, 8); g = 8; c = 48; HO = [('honeycomb_block', 4), ('orange_terracotta', 1), ('waxed_cut_copper', 1)]; HN = [('honey_block', 1)]; GL = [('orange_stained_glass', 3), ('yellow_stained_glass', 2)]
    def hexm(x, z, r): dx, dz = np.abs(b.X - x), np.abs(b.Z - z); return (dz <= r * .866) & (dx * .866 + dz * .5 <= r * .866)
    pad(b, c, c, 45, [('grass_block', 3), ('moss_block', 1)], 3); road(b, c - 4, c + 4, 14, 'honeycomb_block')
    for x, z, r, h in ((c, c, 22, 48), (c - 31, c - 6, 11, 26), (c + 31, c - 6, 11, 30), (c - 24, c + 26, 13, 34), (c + 24, c + 26, 13, 22), (c, c + 34, 9, 18)):
        b.set(hexm(x, z, r) & (b.Y >= g - 2) & (b.Y <= g + h), HO); b.set(hexm(x, z, r - 2) & (b.Y >= g) & (b.Y <= g + h - 1), AIR); b.set(hexm(x, z, r) & ~hexm(x, z, r - 1.4) & (b.Y >= g + 4) & (b.Y <= g + h - 3) & ((b.Y - g) % 9 > 1) & ((np.abs(b.X - x) % 6 > 1) | (np.abs(b.X - x) > r - 2)), GL)
        for k in range(int(r)): b.set(hexm(x, z, r + 1 - k) & (b.Y == g + h + k // 2 * 1 + k % 2) & (b.Y > g + h - 1), HO if k % 3 else 'gold_block')
        for i in range(8): X, Z = pol(x, z, r * .6, i * .785 + r); b.box(X, g + h - 3 - i * 3 % 7, Z, X, g + h - 1, Z, 'honey_block')
    # celdas de panal en relieve, larvas a contraluz y goterones de miel
    def comb(x, z, r, h, k0):
        dx, dz = b.X - x, b.Z - z; T = np.arctan2(dz, dx); f = np.round((T - pi / 6 * 3) / (pi / 3)) * (pi / 3) + pi / 6 * 3; s = -np.sin(f) * dx + np.cos(f) * dz; v = b.Y - g - 3.; best = [np.full(b.a.shape, 99.), np.full(b.a.shape, 99.)]; idx = np.zeros(b.a.shape, np.int32); m = hexm(x, z, r) & ~hexm(x, z, r - 1.6) & (b.Y >= g) & (b.Y <= g + h - 1)
        S_ = np.broadcast_to(s, b.a.shape)[m] if s.shape != b.a.shape else s[m]; V_ = np.broadcast_to(v, b.a.shape)[m]; P_ = [(i * 7 + (j % 2) * 3.5, j * 6) for i in range(-3, 4) for j in range(0, 10)]; D_ = np.stack([np.hypot(S_ - p, V_ - q) for p, q in P_]); n = D_.argmin(0); o = np.sort(D_, 0); e = o[1] - o[0]; F_ = np.broadcast_to(np.round((T - pi / 2) / (pi / 3)), b.a.shape)[m].astype(int); key = (n * 7 + F_ * 5 + k0) % 9
        ids = {q: b.id(q) for q in ('honeycomb_block', 'orange_stained_glass', 'yellow_stained_glass', 'brown_stained_glass', 'shroomlight', 'gold_block')}; out = np.where(e < 1.7, ids['honeycomb_block'], np.where(key < 4, ids['orange_stained_glass'], np.where(key < 7, ids['yellow_stained_glass'], ids['brown_stained_glass']))); out = np.where((key == 8) & (o[0] < 1.5), ids['shroomlight'], out); out = np.where((key == 2) & (o[0] < 1.2), ids['gold_block'], out); b.a[m] = out
    for i, (x, z, r, h) in enumerate(((c, c, 22, 48), (c - 31, c - 6, 11, 26), (c + 31, c - 6, 11, 30), (c - 24, c + 26, 13, 34), (c + 24, c + 26, 13, 22), (c, c + 34, 9, 18))):
        comb(x, z, r, h, i); ringof(b, x, z, r, max(8, int(r * 1.1)), lambda k, X, Z: (b.box(X, g + h - 4 - (k * 5 + i) % 11, Z, X, g + h + 1, Z, 'honey_block'), b.put(X, g + h - 5 - (k * 5 + i) % 11, Z, 'ochre_froglight') if k % 3 == 0 else None), .2)
    # la emperatriz posada sobre su torre: alas de cristal, antenas y ojos
    for s in (-1, 1):
        for y0, tx, ty, tz, w in ((g + 58, 45, 21, 8, 9.5), (g + 56, 38, -3, 26, 7)):
            L = math.hypot(tx - 7, ty); ux, uy = (tx - 7) / L, ty / L; px, py = np.abs(b.X - c) - 7, b.Y - y0; t = (px * ux + py * uy) / L; q = np.abs(-px * uy + py * ux); W_ = w * np.sin(np.clip(t, 0, 1) * pi) ** .55 * (.55 + .6 * np.clip(t, 0, 1)); z_ = c + 4 + tz * np.clip(t, 0, 1); near = ((b.X - c) * s > 0) & (t >= 0) & (t <= 1) & (np.abs(b.Z - z_) < .8); b.set(near & (q <= W_), 'white_stained_glass', 'empty'); b.set(near & ((q > W_ - 1) & (q <= W_) | (q < .6) | (np.abs((t * 5 + q * .12) % 1 - .5) < .07)) & (q <= W_), 'orange_terracotta')
        curve(b, lambda u: (c + s * (3 + 9 * u), g + 62 + 13 * sin(u * 2), c - 10 - 8 * u), 24, .7, 'black_concrete'); ball(b, c + s * 12, g + 74, c - 18, 1.6, 'gold_block') if 0 else None; b.ell(c + s * 5, g + 61, c - 13, 3, 4.4, 3, 'black_concrete'); b.put(c + s * 6, g + 63, c - 16, 'shroomlight')
        [curve(b, lambda u: (c + s * (12 + 9 * sin(u * 2.2)), g + 54 - 22 * u, c - 12 + k * 11), 26, lambda u: 1.7 - .9 * u, 'black_concrete') for k in range(3)]
    b.ell(c, g + 57, c, 10, 7, 11, [('orange_terracotta', 3), ('brown_wool', 2)]); b.ell(c, g + 60, c - 10, 6.4, 6, 5, 'black_terracotta'); b.set((((b.X - c) / 9.) ** 2 + ((b.Y - g - 55) / 7.) ** 2 + ((b.Z - c - 15) / 13.) ** 2 <= 1), 'gold_block'); b.set((((b.X - c) / 9.2) ** 2 + ((b.Y - g - 55) / 7.2) ** 2 + ((b.Z - c - 15) / 13.2) ** 2 <= 1) & (b.Z % 5 < 2), 'black_concrete')
    b.arch(c, 3, g, 6, c - 24, c - 16, AIR)
    for x, z in ((c - 22, c - 4), (c + 22, c - 4)): b.box(min(x - 4, x + 4), g, z - 2, max(x - 4, x + 4), g + 5, z + 2, AIR); b.box(x - 4, g - 1, z - 3, x + 4, g - 1, z + 3, HO)
    line(b, (c - 12, g, c + 13), (c - 20, g, c + 20), 0, AIR); [b.box(x - 2, g, z - 2, x + 2, g + 4, z + 2, AIR) for k in range(12) for s in (-1, 1) for x, z in ((round(c + s * (9 + k * 1.1)), round(c + 12 + k)),)]; b.box(c - 2, g, c + 17, c + 2, g + 5, c + 28, AIR); b.box(c - 26, g - 1, c + 8, c + 26, g - 1, c + 30, HO, 'empty')
    # camara real: panal concentrico con pozo de miel
    R, _ = polar_(b, c, c); b.set(hexm(c, c, 20) & (b.Y == g - 1), 'waxed_cut_copper'); [b.set(hexm(c, c, r) & ~hexm(c, c, r - .9) & (b.Y == g - 1), 'gold_block') for r in (6, 11, 16)]
    for i in range(6): x, z = pol(c, c, 16, i * pi / 3 + pi / 6); b.box(x, g, z, x, g + 46, z, 'gold_block'); ball(b, x, g + 14, z, 2.2, 'shroomlight')
    b.ell(c, g + 38, c, 7, 9, 7, [('honeycomb_block', 3), ('shroomlight', 1)]); stage(b, c, c + 8, g, 'gold_block'); sp(b, (c - 31, g, c - 6), (c + 31, g, c - 6), (c - 22, g, c + 26), (c + 22, g, c + 26), (c - 12, g, c)); ch(b, (c - 36, g, c - 6, 'e'), (c + 36, g, c - 6, 'w'), (c, g, c + 38, 'n'), (c - 26, g, c + 32, 'n')); b.start = (c, g, 3); return b

def puppet_theater():
    b = begin('puppet_theater', 83, 100, 103, 8); g = 8; c = 41; W = [('dark_oak_planks', 4), ('spruce_planks', 1)]; RD = [('red_wool', 4), ('red_concrete', 1)]; BR = [('bricks', 4), ('red_terracotta', 1)]
    b.box(5, g - 3, 6, 77, g - 1, 100, BR); b.clear(2, 0, 80, 102); road(b, c - 6, c + 6, 10, 'red_carpet' if 0 else 'polished_granite')
    b.room(8, g - 1, 12, 74, g + 34, 98, BR, W); b.gable(8, 74, 12, 98, g + 34, [('dark_oak_planks', 3), ('dark_oak_log', 1)], 1, 1)
    # fachada con marquesina y mascaras de comedia y tragedia
    b.box(18, g, 8, 64, g + 26, 14, BR); b.box(20, g, 11, 62, g + 24, 14, AIR); b.arch(c, 5, g, 8, 7, 14); b.box(16, g + 11, 5, 66, g + 12, 12, 'gold_block')
    for x, m in ((27, 1), (55, -1)):
        b.set((((b.X - x) / 7.) ** 2 + ((b.Y - g - 20) / 8.) ** 2 <= 1) & (b.Z >= 6) & (b.Z <= 7), 'white_concrete'); b.set((np.abs(np.abs(b.X - x) - 3) <= 1) & (np.abs(b.Y - g - 22) <= 1) & (b.Z == 6), 'black_concrete'); b.set((np.abs(b.X - x) <= 4) & (np.abs(b.Y - g - 16 - m * (np.abs(b.X - x) ** 2) * .22 + m * 1) <= .8) & (b.Z == 6), 'red_concrete')
    for x in (18, 64): b.box(x - 2, g, 8, x + 2, g + 40, 14, BR); b.cone(x, 11, 5, g + 40, 12, 'gold_block')
    # costados: pilastras, carteles de funciones pasadas y cornisa dorada
    for s in (-1, 1):
        xw = c + s * 33; o = lambda d: (min(xw, xw + s * d), max(xw, xw + s * d))
        for k, z in enumerate(range(16, 98, 11)):
            x0, x1 = o(2); b.box(x0, g, z - 1, x1, g + 33, z + 1, 'dark_oak_wood'); b.box(x0 - (s < 0), g + 30, z - 2, x1 + (s > 0), g + 32, z + 2, 'gold_block'); b.box(x0, g, z - 2, x1, g + 2, z + 2, 'polished_granite')
            if z > 90: continue
            m = ('blue_terracotta', 'yellow_terracotta', 'purple_terracotta', 'cyan_terracotta')[k % 4]; x0, x1 = o(1); b.box(x0, g + 8, z + 3, x1, g + 24, z + 8, 'gold_block'); xo = xw + s; b.box(xo, g + 9, z + 4, xo, g + 23, z + 7, m); b.box(xo, g + 18, z + 5, xo, g + 20, z + 6, 'white_concrete'); b.put(xo, g + 19, z + 5, 'black_concrete'); b.box(xo, g + 12, z + 5, xo, g + 17, z + 6, 'red_concrete' if k % 2 else 'black_concrete'); [b.box(xo, g + 21, zz_, xo, g + 24, zz_, 'white_concrete') for zz_ in (z + 4, z + 7)]
        x0, x1 = o(2); b.box(x0, g + 33, 12, x1, g + 34, 98, 'gold_block')
    for z in range(16, 98, 6): b.cone(c, z, 1.4, g + 67, 5, 'gold_block')
    # la marioneta colosal que cuelga sobre la marquesina, atada a las manos del tejado
    py = g + 50; b.ell(c, py - 13, 9, 7, 9, 3, 'purple_wool'); b.set((np.abs(b.X - c) <= 7) & (b.Y >= py - 22) & (b.Y <= py - 4) & (b.Z >= 5) & (b.Z <= 13) & ((b.X - c + b.Y) % 6 < 3), 'yellow_wool', 'solid'); ball(b, c, py, 9, 6, 'birch_planks')
    [ball(b, c + s * 2.4, py + 1.4, 4, 1.2, 'black_concrete') for s in (-1, 1)]; b.box(c - 3, py - 3, 3, c + 3, py - 3, 4, 'red_concrete'); [b.put(c + s * 3, py - 2, 4, 'red_concrete') for s in (-1, 1)]; ball(b, c, py - .6, 3, .9, 'red_wool')
    for s in (-1, 1):
        curve(b, lambda u: (c + s * (3 + 10 * u), py + 4 + 9 * sin(u * 2.4), 9), 24, lambda u: 2.8 - 1.4 * u, 'purple_wool' if s < 0 else 'yellow_wool'); ball(b, c + s * 13, py + 8, 9, 1.5, 'gold_block'); e = (c + s * 17, py - 1, 7); line(b, (c + s * 6, py - 7, 9), e, 1.7, 'yellow_wool' if s < 0 else 'purple_wool'); ball(b, *e, 2, 'birch_planks'); line(b, e, (c + s * 21, g + 62, 53), .3, 'red_wool', 'empty')
        k_ = (c + s * 5, py - 27, 5); line(b, (c + s * 4, py - 21, 9), k_, 1.8, 'yellow_wool' if s > 0 else 'purple_wool'); ball(b, k_[0], k_[1] - 1, k_[2] - 1, 1.6, 'black_concrete')
    [ball(b, c, py - 9 - k * 4, 6, .9, 'red_wool') for k in range(3)]
    # patio de butacas
    for z in range(24, 58, 4):
        for x in list(range(14, c - 4, 1)) + list(range(c + 5, 69, 1)): b.put(x, g, z, 'crimson_stairs[facing=south]' if x % 7 else AIR); 
    b.box(c - 3, g, 15, c + 3, g, 60, 'red_carpet')
    for s, x in ((1, 9), (-1, 73)):
        for y in (g + 10, g + 20): b.box(min(x, x + s * 5), y, 20, max(x, x + s * 5), y, 60, W); b.box(x + s * 5, y + 1, 20, x + s * 5, y + 1, 60, 'gold_block')
    # escenario, telon y las dos manos
    b.box(9, g, 62, 73, g + 3, 97, W); b.box(14, g + 4, 62, 68, g + 30, 62, AIR); 
    for x in range(9, 74): h = 5 + abs(x - c) * .75; b.box(x, int(g + 32 - h), 63 + (x % 3 == 0), x, g + 33, 63 + (x % 3 == 0), RD)
    for x in (9, 10, 11, 12, 70, 71, 72, 73): b.box(x, g + 4, 63 + x % 2, x, g + 33, 64 + x % 2, RD)
    b.stair(c - 4, c + 4, g, 58, 's', 4, 'dark_oak_stairs', None, 5)
    for s in (-1, 1):
        x0 = c + s * 21; b.ell(x0, g + 62, 60, 11, 6, 8, 'white_concrete'); b.box(x0 - 8, g + 66, 54, x0 + 8, g + 76, 68, [('black_wool', 1)]); b.box(x0 - 9, g + 66, 53, x0 + 9, g + 67, 69, 'white_wool')
        for k in range(4): xx = x0 - 8 + k * 5; curve(b, lambda u: (xx, g + 60 - 9 * u, 55 - 4 * sin(u * 2.6)), 20, 1.6, 'white_concrete'); line(b, (xx, g + 50, 53), (c + (xx - c) * .4, g + 34, 60 + k), .4, 'red_wool')
        curve(b, lambda u: (x0 - s * 11 - s * 4 * u, g + 61 - 6 * u, 60), 14, 1.6, 'white_concrete')
    # el publico: los que perdieron, sentados, y los que cuelgan de la tramoya
    for z in range(24, 58, 4):
        for x in list(range(15, c - 5)) + list(range(c + 6, 68)):
            if x % 7 and (x * 5 + z * 3) % 11 < 3: b.put(x, g + 1, z, ['white_terracotta', 'birch_planks', 'bone_block'][(x + z) % 3]); b.put(x, g + 2, z, 'carved_pumpkin[facing=south]' if (x + z) % 5 == 0 else ['white_concrete', 'birch_planks'][x % 2])
    [b.box(9, g + 33, z, 73, g + 33, z + 1, 'dark_oak_wood') for z in range(20, 60, 8)]
    for i in range(12):
        x, z, h = 17 + i * 23 % 50, 20 + i % 5 * 8, 9 + i * 5 % 8; y = g + 33 - h; m = ['red_wool', 'blue_wool', 'yellow_wool', 'green_wool'][i % 4]; [b.box(x + d, y, z, x + d, g + 32, z, 'white_stained_glass_pane') for d in (-2, 2)]; b.box(x - 1, y - 4, z, x + 1, y - 1, z, m); b.box(x - 1, y, z, x + 1, y + 1, z, 'birch_planks'); [b.box(x + d, y - 2, z, x + d, y, z, m) for d in (-2, 2)]; [b.box(x + d, y - 7, z, x + d, y - 5, z, 'black_wool') for d in (-1, 1)]
    ringof(b, c, 40, 9, 12, lambda i, x, z: (b.box(x, g + 25, z, x, g + 26, z, 'shroomlight'), line(b, (x, g + 27, z), (c, g + 31, 40), .4, 'gold_block'))); line(b, (c, g + 31, 40), (c, g + 40, 40), .5, 'gold_block')
    for k, (z, m) in enumerate(((70, 'blue_terracotta'), (78, 'purple_terracotta'), (86, 'black_terracotta'))):
        for x in range(9, 74): h = 6 + max(0, abs(x - c) - 17 + k * 3) * 1.6 + (x % 5 == 0) * 2; abs(x - c) > 18 - k * 3 and x not in (17, 18, 19, 63, 64, 65) and b.box(x, g + 4, z, x, int(g + 4 + min(26, h)), z, m)
    # decorado: bosque de carton y luna
    for x in range(16, 68, 8): b.cone(x, 94, 4, g + 4, 14 + x % 5, 'green_terracotta'); 
    b.set((((b.X - c) ** 2 + (b.Y - g - 24) ** 2) <= 60) & (b.Z == 95), 'ochre_froglight'); [b.put(x, g + 3, 63, 'shroomlight') for x in range(13, 70, 4)]
    stage(b, c, 82, g + 4, 'dark_oak_planks'); sp(b, (20, g, 30), (62, g, 30), (20, g, 50), (62, g, 50), (18, g + 4, 80), (64, g + 4, 80)); ch(b, (12, g, 20, 's'), (70, g, 20, 's'), (14, g + 4, 90, 'n'), (68, g + 4, 90, 'n')); b.start = (c, g, 2); return b

def broken_aqueduct():
    b = begin('broken_aqueduct', 107, 74, 67, 20); g = 20; S = [('stone_bricks', 5), ('mossy_stone_bricks', 3), ('cracked_stone_bricks', 1), ('andesite', 2)]; c = 53; z0 = 34
    b.box(2, g - 4, 24, 104, g - 1, 60, S); b.clear(0, 0, 106, 66); road(b, c - 4, c + 4, 26, S)
    # tres pisos de arcos
    for k, (y, h, w) in enumerate(((0, 20, 6), (20, 14, 5), (34, 10, 4))):
        b.box(2, g + y, z0 - 6 + k, 104, g + y + h, z0 + 6 - k, S); step = 14 if k < 2 else 7
        for x in range(4 + step // 2, 104, step): b.arch(x, (step // 2) - 2, g + y, h - (9 if k < 2 else 6), z0 - 7, z0 + 7)
        b.box(1, g + y + h, z0 - 7 + k, 105, g + y + h, z0 + 7 - k, 'chiseled_stone_bricks')
    b.box(2, g + 45, z0 - 3, 104, g + 47, z0 + 3, S); b.box(2, g + 46, z0 - 1, 104, g + 47, z0 + 1, 'light_blue_stained_glass')
    # rotura central: el agua cae hacia arriba
    d = np.sqrt((b.X - c) ** 2 + ((b.Y - g - 46) * .8) ** 2); jag = 3 * np.sin(b.X * 1.3 + b.Y * .7) + 2 * np.sin(b.Z * 2 + b.Y); b.set((d + jag < 21) & (b.Y >= g + 17), AIR, 'solid')
    curve(b, lambda u: (c - 24 + 48 * u + 0, g + 44 + 14 * sin(u * pi), z0), 90, 2.3, [('light_blue_stained_glass', 3), ('blue_stained_glass', 1), ('sea_lantern', .3)])
    for i in range(16): x, y, z = c - 18 + i * 13 % 37, g + 24 + i * 7 % 28, z0 - 5 + i * 5 % 11; ball(b, x, y, z, 1 + i % 3 * .6, S)
    for i in range(24): x = 4 + i * 4.3; b.box(int(x), g + 19 - i % 5, z0 - 8, int(x), g + 19, z0 - 8, 'moss_block', 'empty')
    # cisterna: bosque de columnas en agua luminosa, camara de la reina
    b.room(6, 1, 6, 100, 16, 62, S, 'dark_prismarine'); 
    for x in range(14, 98, 12):
        for z in range(14, 60, 12):
            if abs(x - c) < 10 and z > 20: continue
            b.box(x, 2, z, x + 1, 15, z + 1, 'prismarine_bricks'); b.box(x - 1, 14, z - 1, x + 2, 15, z + 2, S); b.box(x - 1, 2, z - 1, x + 2, 2, z + 2, S)
    for x in range(10, 98, 6): b.put(x, 1, 10, 'sea_lantern'); b.put(x, 1, 58, 'sea_lantern')
    b.box(c - 7, 1, 30, c + 7, 1, 58, 'prismarine_bricks'); [curve(b, lambda u: (c + s * (22 + 10 * sin(u * 7)), 6 + 4 * sin(u * 11), 12 + 44 * u), 90, lambda u: 2.4 - 1.4 * u, [('dark_prismarine', 3), ('verdant_froglight', .5)], 'empty') for s in (-1, 1)]
    b.stair(c - 3, c + 3, 2, 30, 'n', g - 2, 'stone_brick_stairs', 'stone_bricks', 5); b.box(c - 3, g - 1, 8, c + 3, g - 1, 11, S); b.box(c - 4, g, 13, c - 4, g + 1, 30, 'stone_brick_wall'); b.box(c + 4, g, 13, c + 4, g + 1, 30, 'stone_brick_wall'); b.box(c - 4, g, 31, c + 4, g + 1, 31, 'stone_brick_wall') 
    stage(b, c, 48, 2, 'prismarine_bricks'); sp(b, (12, g, z0), (94, g, z0), (20, 2, 32), (86, 2, 32), (30, 2, 54)); ch(b, (9, 2, 58, 'n'), (97, 2, 58, 'n'), (c - 8, 2, 59, 'n'), (c + 8, 2, 59, 'n')); b.start = (c, g, 3); return b

def worm_maw():
    b = begin('worm_maw', 85, 82, 111, 10); g = 10; c = 42; SK = [('smooth_sandstone', 3), ('sandstone', 3), ('packed_mud', 1), ('terracotta', 1)]; FL = [('red_terracotta', 3), ('nether_wart_block', 2), ('crimson_nylium', 1)]
    b.set(((b.X - c) ** 2 / 40. ** 2 + (b.Z - 55) ** 2 / 54. ** 2 <= 1) & (b.Y < g) & (b.Y >= g - 4), [('sand', 5), ('sandstone', 2)]); b.clear(3, 0, 81, 109)
    f = lambda u: (c + 13 * sin(u * 3.2) * (1 if u > .15 else u / .15), g + 13 + 10 * sin(max(0, u - .3) * 2.6), 14 + 74 * u); rr = lambda u: 17 - 3 * u - (1.6 if int(u * 26) % 2 else 0)
    curve(b, f, 150, rr, SK)
    for i in range(17): x, y, z = f((i + .3) / 17); [line(b, (x + sin(a) * 12, y + cos(a) * 12, z), (x + sin(a) * (20 + 3 * (a == 0)), y + cos(a) * (20 + 3 * (a == 0)), z + 5), lambda u=0: 1, 'bone_block') if 0 else curve(b, lambda u: (x + sin(a) * (13 + 8 * u), y + cos(a) * (13 + 8 * u), z + 5 * u * u), 14, lambda u: 1.9 - 1.7 * u, [('bone_block', 4), ('red_terracotta', 1)]) for a in (-.75, 0, .75)]
    # lomos que rompen la duna y la caravana que no llego
    for (x0, z0, r, w) in ((15, 74, 11, 5), (12, 46, 8, 4), (70, 48, 9, 4.4)):
        for i in range(60): u = i / 59; ball(b, x0 + 3 * sin(u * 3), g - 3 + r * 1.5 * sin(u * pi), z0 + (u - .5) * r * 2.6, w - 1.2 * ((u * 9) % 1 > .72), [('brown_terracotta', 3), ('packed_mud', 2)] if (u * 9) % 1 > .72 else [('smooth_sandstone', 3), ('sandstone', 2)])
    for i in range(16): a = i * 2.4; x, z = c + cos(a) * (24 + i % 4 * 3), 56 + sin(a) * (32 + i % 5 * 4); b.set((((b.X - x) / 7.) ** 2 + ((b.Z - z) / 4.) ** 2 + ((b.Y - g + 1) / 3.6) ** 2 <= 1) & (b.Y >= g), 'sand', 'empty')
    b.box(66, g, 20, 72, g + 2, 26, 'spruce_planks'); b.box(67, g + 1, 21, 71, g + 2, 25, AIR); [torus(b, x, g + 2, z, 2.6, .5, 'dark_oak_wood', 'x') for x in (65, 73) for z in (21, 26)]; [curve(b, lambda u: (69 + 4 * cos(u * pi), g + 2 + 6 * sin(u * pi), z), 20, .6, 'white_wool' if z % 4 else 'dark_oak_wood') for z in (20, 22, 25)]
    curve(b, f, 150, lambda u: rr(u) - 3, FL); 
    # cabeza erguida con las cuatro mandibulas
    for i in range(4):
        a = pi / 4 + i * pi / 2; curve(b, lambda u: (c + cos(a) * (13 + 13 * sin(u * 2.3)), g + 13 + sin(a) * (13 + 13 * sin(u * 2.3)), 16 - 14 * u), 40, lambda u: 6 - 4.6 * u, SK, 'empty' if 0 else None)
        for k in range(4): u = .25 + k * .2; r = 13 + 13 * sin(u * 2.3) - 4; line(b, (c + cos(a) * r, g + 13 + sin(a) * r, 16 - 14 * u), (c + cos(a) * (r - 6), g + 13 + sin(a) * (r - 6), 13 - 14 * u), .8, 'bone_block')
    curve(b, f, 170, lambda u: rr(u) - 5, AIR)
    # corona de colmillos en la garganta, tres filas que se cierran
    for k in range(3): [curve(b, lambda u: (c + cos(a) * (13.5 - k * .6 - 5.2 * u), g + 13 + sin(a) * (13.5 - k * .6 - 5.2 * u), 13 + k * 5 - 2.4 * u), 10, lambda u: 1.4 - 1.2 * u, 'bone_block') for a in np.arange(k * .2, TAU, TAU / 14) if sin(a) > -.55]
    # anillos del gusano: cada celda de piel toma el color del segmento mas cercano
    ps = np.array([f(i / 239) for i in range(240)]); q = np.argwhere(np.isin(b.a, [b.id(n) for n, _ in SK]) & (b.Y >= g) & (np.abs(b.X - c) < 34)); near = np.concatenate([((h[:, None, :] - ps[None]) ** 2).sum(2).argmin(1) for h in np.array_split(q, max(1, len(q) // 4000))]); ph = (near / 239. * 15) % 1; low = q[:, 1] < ps[near][:, 1] - 7; d = np.sqrt(((q - ps[near]) ** 2).sum(1)); pick = lambda ms: np.array([b.id(m) for m in ms])[b.rng.integers(len(ms), size=len(q))]
    col_ = np.where(ph > .74, pick(['brown_terracotta', 'packed_mud', 'brown_terracotta']), np.where(ph > .6, pick(['terracotta', 'orange_terracotta', 'packed_mud']), np.where(low, pick(['white_terracotta', 'smooth_sandstone']), pick(['smooth_sandstone', 'smooth_sandstone', 'sandstone', 'cut_sandstone'])))); ok = d < 19; b.a[tuple(q[ok].T)] = col_[ok]
    # suelo transitable de lengua dentro del cuerpo
    m = b.a == b.id(AIR); b.box(c - 7, 0, 0, c + 7, g - 1, 16, [('sand', 1), ('sandstone', 1)]); b.box(c - 5, g, 0, c + 5, g + 14, 20, AIR); b.box(c - 5, g - 1, 0, c + 5, g - 1, 24, 'red_terracotta')
    pts = [f(i / 60) for i in range(61)]
    FY = [int(max(g - 1, y - 8) if i > 12 else g - 1 + (pts[13][1] - 7 - g) * i / 13) for i, (x, y, z) in enumerate(pts)]
    for i, (x, y, z) in enumerate(pts):
        fy = FY[i]; mm = (np.abs(b.X - x) <= 8.5) & (np.abs(b.Z - z) <= 1) & (b.Y <= fy) & (b.Y >= fy - 6) & (b.a <= 1); b.set(mm, FL); b.set((np.abs(b.X - x) <= 5) & (np.abs(b.Z - z) <= 1) & (b.Y > fy) & (b.Y <= fy + 7), AIR)
        if i % 6 == 3:
            for s in (-1, 1): curve(b, lambda u: (x + s * 11 * cos(u * 1.5), y - 7 + 18 * sin(u * 1.5), z), 26, .8, 'bone_block')
            b.put(round(x), int(y + 8), round(z), 'shroomlight')
    # estomago: sala del jefe
    x, y, z = pts[-1]; Y = int(y) - 8; ex = round(x); b.ell(x, Y + 14, 88, 21, 19, 20, SK); b.ell(x, Y + 14, 88, 18, 16, 17, FL); b.ell(x, Y + 14, 88, 16.5, 14.5, 15.5, AIR); b.set(((b.X - x) ** 2 + (b.Z - 88) ** 2 <= 16 ** 2) & (b.Y <= Y) & (b.Y >= Y - 3), FL); b.set(((b.X - x) ** 2 + (b.Z - 88) ** 2 <= 15 ** 2) & (b.Y > Y) & (b.Y <= Y + 4), AIR); b.box(ex - 5, Y + 1, 72, ex + 5, Y + 8, 78, AIR)
    b.cyl(ex, 88, 21, 1, Y - 8, SK, 17, 'keep') ; b.cyl(ex, 88, 18, g - 6, Y - 3, SK); ringof(b, ex, 88, 14, 8, lambda i, X, Z: b.box(X, Y + 1, Z, X, Y + 3 + i % 3, Z, 'bone_block') if Z > 80 else None, .4); ringof(b, ex, 88, 11, 6, lambda i, X, Z: b.put(X, Y, Z, 'shroomlight'))
    stage(b, ex, 90, Y + 1, 'nether_wart_block'); q = [pts[k] for k in (14, 28, 44)]; fl = lambda p: FY[pts.index(p)] + 1
    sp(b, (q[0][0] - 4, fl(q[0]), q[0][2]), (q[1][0] + 4, fl(q[1]), q[1][2]), (q[2][0] - 4, fl(q[2]), q[2][2]), (ex - 11, Y + 1, 86), (ex + 11, Y + 1, 86)); ch(b, (q[1][0] - 4, fl(q[1]), q[1][2], 's'), (ex - 5, Y + 1, 100, 'n'), (ex + 5, Y + 1, 100, 'n'), (q[0][0] + 4, fl(q[0]), q[0][2], 's')); b.start = (c, g, 1); return b

def star_dome():
    b = begin('star_dome', 95, 82, 95, 26); g = 26; c = 47; S = [('smooth_quartz', 3), ('quartz_bricks', 3), ('calcite', 1)]; BL = [('blue_concrete', 4), ('lapis_block', 2)]; K = [('polished_blackstone', 1)]
    pad(b, c, c, 43, [('polished_andesite', 3), ('stone_bricks', 1)], 4); road(b, c - 5, c + 5, 14, 'quartz_bricks'); R, A = polar_(b, c, c)
    b.cyl(c, c, 30, g, g + 12, S); b.cyl(c, c, 28, g, g + 12, AIR); b.cyl(c, c, 31, g + 12, g + 13, 'gold_block', 27); b.ell(c, g + 13, c, 30, 30, 30, [('waxed_oxidized_copper', 4), ('waxed_oxidized_cut_copper', 3)], 2, g + 13); b.cyl(c, c, 28, g - 1, g - 1, BL)
    b.set((np.abs(b.X - c) <= 5) & (b.Y >= g + 16) & (b.Z < c + 6) & (R <= 33) & (b.Y < g + 50), AIR, 'solid')
    # telescopio que apunta al suelo
    line(b, (c, g + 38, c + 8), (c, g + 14, c - 14), 5.2, [('gold_block', 1), ('waxed_copper_block', 2)]); line(b, (c, g + 52, c + 20), (c, g + 36, c + 6), 3.4, 'gold_block'); line(b, (c, g + 15, c - 13), (c, g + 11, c - 17), 6.2, 'gold_block'); ball(b, c, g + 10, c - 18, 4.4, 'light_blue_stained_glass'); ball(b, c, g + 10, c - 18, 2, 'sea_lantern')
    for s in (-1, 1): line(b, (c + s * 6, g + 28, c), (c + s * 14, g, c + 6), 1.3, 'waxed_copper_block')
    # columnas exteriores con planetas
    ringof(b, c, c, 39, 8, lambda i, x, z: (b.cyl(x, z, 2, g, g + 14, S), b.cyl(x, z, 3, g + 14, g + 15, 'gold_block'), ball(b, x, g + 20, z, 3 + i % 3, (('magma_block', 'packed_ice', 'moss_block', 'gold_block', 'amethyst_block', 'red_terracotta', 'end_stone', 'prismarine')[i]))), pi / 8)
    b.arch(c, 4, g, 7, c - 33, c - 26)
    for i in range(40): a = i * 2.4; r = 3 + (i * 7) % 24; x, z = pol(c, c, r, a); b.put(x, g - 1, z, 'sea_lantern' if i % 3 == 0 else 'gold_block')
    # la estrella enterrada
    below(b, c, c, 38, 22, [('polished_blackstone_bricks', 3), ('blackstone', 1)], [('black_concrete', 5), ('blue_concrete', 1)]); [b.put(*(lambda q: (q[0], 1, q[1]))(pol(c, c, 4 + i * 5 % 31, i * 2.4)), 'pearlescent_froglight') for i in range(60)]
    ball(b, c, 14, c + 14, 6, [('ochre_froglight', 3), ('shroomlight', 1)]); torus(b, c, 14, c + 14, 11, .8, 'gold_block', 'z'); torus(b, c, 14, c + 14, 11, .8, 'gold_block', 'x'); torus(b, c, 14, c + 14, 10, .7, 'waxed_copper_block', 'y')
    for i in range(8): a = i * .785 + .39; x, z = pol(c, c, 32, a); b.box(x - 1, 2, z - 1, x + 1, 21, z + 1, K); b.put(x, 8, z, 'sea_lantern')
    down(b, c - 3, c + 3, c + 8, 'polished_blackstone_brick_stairs', 'polished_blackstone_bricks'); b.box(c - 3, g - 1, c - 18, c + 3, g - 1, c - 16, BL)
    stage(b, c, c + 26, 2, 'gold_block'); sp(b, (c - 20, g, c + 8), (c + 20, g, c + 8), (c - 24, 2, c), (c + 24, 2, c), (c, g, c + 22)); ch(b, (c - 24, g, c + 10, 'e'), (c + 24, g, c + 10, 'w'), (c - 5, 2, c + 34, 'n'), (c + 5, 2, c + 34, 'n')); b.start = (c, g, 3); return b

def glass_pyramid():
    b = begin('glass_pyramid', 97, 78, 97, 24); g = 24; c = 48; GL = [('light_blue_stained_glass', 3), ('glass', 5), ('white_stained_glass', 2)]; F = [('smooth_quartz', 3), ('calcite', 1)]
    b.box(3, g - 4, 3, 93, g - 1, 93, F); b.clear(1, 0, 95, 95)
    # facetas triangulares con degradado del azul al blanco; la cuspide se ha desprendido
    SH = ['blue_stained_glass', 'light_blue_stained_glass', 'cyan_stained_glass', 'light_blue_stained_glass', 'white_stained_glass', 'glass']
    for i in range(25):
        r = 44 - i; y = g + i; L = SH[min(5, i // 5)]; N = SH[min(5, i // 5 + 1)]; f = (i % 5) / 5.; b.box(c - r, y, c - r, c + r, y, c + r, [(L, 1.02 - f), (N, .02 + f)]); b.box(c - r + 1, y, c - r + 1, c + r - 1, y, c + r - 1, AIR)
        for q in range(-r, r + 1):
            if (q + i) % 12 == 0 or (q - i) % 12 == 0 or abs(q) == r or i == 0: [b.put(x, y, z, 'iron_block' if (q + i) % 24 else 'white_concrete') for x, z in ((c + q, c - r), (c + q, c + r), (c - r, c + q), (c + r, c + q))]
            elif (q + i) // 12 % 3 == 0 and (q - i) // 12 % 2 == 0: [b.put(x, y, z, 'white_stained_glass') for x, z in ((c + q, c - r), (c - r, c + q))]
    b.box(c - 20, g + 25, c - 20, c + 20, g + 25, c + 20, 'smooth_quartz'); b.box(c - 18, g + 25, c - 18, c + 18, g + 25, c + 18, AIR)
    # el diamante: la cuspide y su reflejo flotan en el hueco con un haz de luz
    Q = np.maximum(np.abs(b.X - c), np.abs(b.Z - c)); Yd = np.abs(b.Y - g - 36.); dm = 16 - Q - Yd; b.set((dm >= 0) & (dm < 1), [('white_stained_glass', 2), ('glass', 1)]); b.set((dm >= 0) & (dm < 1) & (b.Y < g + 36), [('blue_stained_glass', 2), ('light_blue_stained_glass', 2)]); b.set((dm >= 0) & (dm < 1) & (np.abs(np.abs(b.X - c) - np.abs(b.Z - c)) < 1) | (dm >= 0) & (Yd < 1) & (dm < 1), 'iron_block'); b.set((dm >= 1) & (dm < 2) & (Yd % 6 < 1), 'white_concrete'); b.set((6 - Q - Yd) >= 0, 'sea_lantern'); b.box(c, g + 4, c, c, g + 20, c, 'end_rod[facing=up]')
    for i in range(18): a = i * 2.4; x, z = c + cos(a) * (18 + i % 4 * 5), c + sin(a) * (18 + i % 4 * 5); y = g + 32 + i * 7 % 18; k = 1.4 + i % 3; b.set((np.abs(b.X - x) / k + np.abs(b.Y - y) / (k * 2.1) + np.abs(b.Z - z) / k <= 1), SH[i % 5], 'empty')
    b.box(c - 5, g, 2, c + 5, g + 9, 14, 'iron_block'); b.box(c - 4, g, 2, c + 4, g + 8, 14, AIR)
    # galerias de espejos: pared interior escalonada
    for r in (32, 22):
        for q in range(-r, r + 1):
            for x, z in ((c + q, c - r), (c + q, c + r), (c - r, c + q), (c + r, c + q)):
                if (q + r) % 8 in (3, 4, 5): continue
                b.box(x, g, z, x, g + (9 if r == 32 else 17), z, 'tinted_glass' if (q + r) % 8 in (0,) else 'light_blue_stained_glass'); b.put(x, g + (10 if r == 32 else 18), z, 'iron_block')
    b.box(3, g - 1, 3, 93, g - 1, 93, F); [b.box(c - 44 + k, g - 1, c - 44 + k, c + 44 - k, g - 1, c + 44 - k, m) for k, m in ((12, 'light_gray_concrete'), (13, F), (22, 'light_gray_concrete'), (23, F))]
    # galeria: cada estatua blanca tiene enfrente, tras el cristal, su doble negra
    def twin(x, z, m, y=g, h=1): b.box(x - 1, y, z - 1, x + 1, y, z + 1, 'smooth_quartz'); [b.box(x + d, y + 1, z, x + d, y + 4 * h, z, m) for d in (-1, 1)]; b.box(x - 1, y + 4 * h + 1, z, x + 1, y + 7 * h, z, m); b.box(x - 2, y + 7 * h, z, x + 2, y + 7 * h, z, m); [b.box(x + d, y + 4 * h, z, x + d, y + 7 * h, z, m) for d in (-2, 2)]; b.put(x, y + 7 * h + 1, z, m); b.put(x, y + 7 * h + 2, z, 'sea_lantern'); b.box(x + 3, y + 3, z, x + 3, y + 9 * h, z, 'iron_block')
    for d in (-24, -12, 12, 24): [twin(c + d, c + e * 27, 'smooth_quartz' if e < 0 else 'black_concrete') for e in (-1, 1)]; [twin(c + e * 36, c + d, 'smooth_quartz' if e < 0 else 'black_concrete') for e in (-1, 1)]
    # camara invertida: la misma piramide hacia abajo
    for i in range(22): r = 31 - i; b.box(c - r - 1, g - 2 - i, c - r - 1, c + r + 1, g - 2 - i, c + r + 1, F); b.box(c - r, g - 2 - i, c - r, c + r, g - 2 - i, c + r, GL)
    for i in range(1, 22): r = 28 if i < 21 else 28; b.box(c - 20, g - 1 - i, c - 20, c + 20, g - 1 - i, c + 20, AIR) if i > 2 else None
    b.box(c - 24, 0, c - 24, c + 24, 1, c + 24, 'smooth_quartz'); b.box(c - 24, 2, c - 24, c + 24, g - 5, c + 24, 'light_blue_stained_glass'); b.box(c - 23, 2, c - 23, c + 23, g - 5, c + 23, AIR); b.box(c - 26, 1, c - 26, c + 26, g - 4, c + 26, F, 'empty'); b.box(c - 23, 2, c - 23, c + 23, g - 5, c + 23, AIR)
    for x in range(-20, 21, 8):
        for z in (-23, 23): b.box(c + x - 1, 3, c + z, c + x + 1, 15, c + z, 'white_stained_glass'); b.put(c + x + 3, 9, c + z, 'sea_lantern'); b.put(c + z, 9, c + x + 3, 'sea_lantern')
    down(b, c - 3, c + 3, c + 4, 'smooth_quartz_stairs', 'smooth_quartz'); 
    for x, z in ((-12, 10), (12, 10), (-12, 20), (12, 20)): b.box(c + x - 2, 2, c + z, c + x + 2, 10, c + z, 'light_blue_stained_glass'); b.box(c + x - 3, 2, c + z, c + x - 3, 11, c + z, 'iron_block'); b.box(c + x + 3, 2, c + z, c + x + 3, 11, c + z, 'iron_block')
    stage(b, c, c + 15, 2, 'smooth_quartz'); sp(b, (c - 27, g, c), (c + 27, g, c), (c, g, c + 27), (c - 16, 2, c - 8), (c + 16, 2, c - 8)); ch(b, (c - 38, g, c, 'e'), (c + 38, g, c, 'w'), (c - 4, 2, c + 21, 'n'), (c + 4, 2, c + 21, 'n')); b.start = (c, g, 1); return b

def frozen_library():
    b = begin('frozen_library', 77, 82, 107, 8); g = 8; c = 38; S = [('stone_bricks', 3), ('packed_ice', 2), ('polished_andesite', 2), ('snow_block', 1)]; W = [('spruce_planks', 3), ('dark_oak_planks', 1)]; BK = 'bookshelf'
    b.box(4, g - 4, 8, 72, g - 1, 104, S); b.clear(1, 0, 75, 106); road(b, c - 5, c + 5, 12, 'stone_bricks')
    b.room(7, g - 1, 16, 69, g + 30, 102, S, W); 
    for i in range(32):
        a = i * pi / 31; x = c - cos(a) * 31; y = g + 30 + sin(a) * 20; b.box(round(x), round(y) - 1, 16, round(x), round(y), 102, 'packed_ice' if i % 4 else 'blue_ice')
    m = ((b.X - c) / 31.) ** 2 + ((b.Y - g - 30) / 20.) ** 2 <= 1; b.set(m & (b.Y >= g + 30) & ((b.Z == 16) | (b.Z == 102)), S); b.set((((b.X - c) / 29.6) ** 2 + ((b.Y - g - 30) / 18.6) ** 2 <= 1) & (b.Y >= g + 29) & (b.Z > 16) & (b.Z < 102), AIR); b.set((((b.X - c) / 14.) ** 2 + ((b.Y - g - 30) / 14.) ** 2 <= 1) & ((b.Z == 16) | (b.Z == 102)), 'light_blue_stained_glass')
    # contrafuertes: pilas de libros colosales, ventanales y carambanos
    BKC = ('blue_terracotta', 'red_terracotta', 'green_terracotta', 'purple_terracotta', 'brown_terracotta')
    for s in (-1, 1):
        for i, z in enumerate(range(20, 102, 10)):
            y = g; k = 0
            while y < g + 20 + i * 7 % 9: t = 2 + (i + k * 3) % 3; d = (k * 5 + i) % 3; x0, x1 = sorted((c + s * 31, c + s * (35 + d % 2))); z0, z1 = z - 1 - d // 2, z + 3 + d % 2; m = BKC[(i * 2 + k) % 5]; b.box(x0, y, z0, x1, y + t, z1, m); xo = c + s * (35 + d % 2); b.box(xo, y + 1, z0, xo, y + t - 1, z1, 'white_concrete'); b.box(x0, y + 1, z0, x1, y + t - 1, z0, 'white_concrete') if k % 2 else None; y += t + 1; k += 1
            b.box(min(c + s * 31, c + s * 35), y, z - 1, max(c + s * 31, c + s * 35), y, z + 3, 'snow_block')
            for w in range(z + 5, min(z + 9, 101)): b.box(c + s * 31, g + 6, w, c + s * 31, g + 22 + (w in (z + 6, z + 7)) * 2, w, 'light_blue_stained_glass'); b.put(c + s * 30, g + 5, w, 'sea_lantern')
    # el tejado es un libro abierto boca abajo: lomo dorado, tapas y cantos de pagina
    D3 = np.abs(b.X - c); ry = g + 62 - D3 * .62 - 5 * np.sin(np.clip(D3 / 37., 0, 1) * pi); zc = (b.Z >= 11) & (b.Z <= 106); b.set(zc & (D3 <= 37) & (b.Y >= ry) & (b.Y < ry + 2.2), 'blue_terracotta'); b.set((b.Z >= 13) & (b.Z <= 104) & (D3 <= 35) & (b.Y < ry) & (b.Y >= ry - 3.4), [('white_concrete', 4), ('light_gray_concrete', 1)]); b.set((b.Z >= 13) & (b.Z <= 104) & (D3 <= 35) & (np.abs(b.Y - ry + 2) < .5), 'light_gray_concrete')
    b.set(zc & (b.Y >= ry + 1) & (b.Y < ry + 2.2) & ((np.abs(D3 - 32) < 1) | (np.abs(b.Z - 16) < 1) & (D3 < 33) & (D3 > 5) | (np.abs(b.Z - 101) < 1) & (D3 < 33) & (D3 > 5)), 'gold_block', 'solid'); b.set((((D3 / 4.5) ** 2 + ((b.Y - g - 62) / 3.) ** 2) <= 1) & zc, 'blue_concrete'); [b.set((((D3 / 5.4) ** 2 + ((b.Y - g - 62) / 4.) ** 2) <= 1) & (b.Z >= z) & (b.Z <= z + 2), 'gold_block') for z in (13, 36, 58, 80, 102)]
    for s in (-1, 1): r = np.hypot(b.X - c - s * 18, b.Z - 59); b.set((b.Y >= ry + 1) & (b.Y < ry + 2.2) & ((np.abs(r - 11) < 1) | (np.abs(r - 7) < .7) | (r < 3) | (r < 11) & (np.abs(np.sin(np.arctan2(b.Z - 59, b.X - c - s * 18) * 3)) < .12)), 'gold_block', 'solid')
    [b.box(c + s * (36 - i % 2), int(g + 36 - 3 - (i * 5 % 7)), z, c + s * (36 - i % 2), g + 38, z, 'packed_ice', 'empty') for s in (-1, 1) for i, z in enumerate(range(13, 105, 3))]; b.box(c - 2, g + 26, 7, c + 2, g + 62, 7, 'red_wool'); [b.box(c - 2 + k, g + 25 - k, 7, c + 2 - k, g + 25 - k, 7, 'red_wool') for k in range(3)] if 0 else [b.box(c + d, g + 23 + abs(d), 7, c + d, g + 26, 7, 'red_wool') for d in (-2, -1, 1, 2)]
    snow = (b.Y >= ry + 2.2) & (b.Y < ry + 3.2) & zc & (D3 <= 37) & (np.sin(b.X * .31 + np.sin(b.Z * .5)) + np.sin(b.Z * .23 + b.X * .1) + .8 * np.sin(b.X * .9 + b.Z * .7) - .035 * (37 - D3) > .75); b.set(snow, 'snow_block', 'empty')
    # portico: dos libros abiertos como puerta
    for s in (-1, 1):
        x0 = c + s * 6; b.box(min(x0, x0 + s * 18), g, 9, max(x0, x0 + s * 18), g + 26, 15, 'blue_terracotta'); b.box(min(x0, x0 + s * 17), g + 1, 8, max(x0, x0 + s * 17), g + 25, 13, 'white_concrete'); [b.box(min(x0 + s * 2, x0 + s * 15), y, 8, max(x0 + s * 2, x0 + s * 15), y, 8, 'light_gray_concrete') for y in range(g + 5, g + 24, 3)]
    b.box(c - 5, g, 8, c + 5, g + 13, 18, AIR); b.box(c - 5, g + 14, 9, c + 5, g + 26, 15, 'gold_block')
    # estanterias colosales con pasillos
    for z in range(24, 72, 8):
        for s in (-1, 1): x0, x1 = sorted((c + s * 8, c + s * 26)); b.box(x0, g, z, x1, g + 21, z + 2, BK); b.box(x0, g + 7, z, x1, g + 7, z + 2, 'spruce_planks'); b.box(x0, g + 14, z, x1, g + 14, z + 2, 'spruce_planks'); b.box(x0, g + 22, z, x1, g + 22, z + 2, 'snow_block'); b.box(c + s * 8, g, z, c + s * 8, g + 24, z + 2, 'dark_oak_log'); b.put(c + s * 7, g + 9, z + 1, 'soul_wall_torch[facing=' + ('west' if s < 0 else 'east') + ']') if 0 else None
        b.put(c, g + 26, z, 'soul_lantern[hanging=true]') if 0 else line(b, (c, g + 28, z), (c, g + 48, z), .4, 'iron_chain', 'empty'); ball(b, c, g + 27, z, 2, 'sea_lantern')
    for i in range(40): x, y, z = c - 24 + i * 11 % 49, g + 25 + i * 5 % 14, 22 + i * 17 % 74; b.box(x, y, z, x + 1, y, z + 1, 'white_wool', 'empty')
    # libros en vuelo bajo la boveda y el tintero volcado del que huyo la tinta
    for i in range(16):
        x, y, z = c - 22 + i * 17 % 45, g + 26 + i * 7 % 12, 24 + i * 29 % 62; m = BKC[i % 5]; [b.box(min(x, x + s * 3), y + 1, z, max(x, x + s * 3), y + 1, z + 3, 'white_concrete', 'empty') or b.box(min(x + s * 3, x + s * 4), y + 2, z, max(x + s * 3, x + s * 4), y + 2, z + 3, 'white_concrete', 'empty') or b.box(min(x, x + s * 4), y + (0), z, max(x, x + s * 4), y, z + 3, m, 'empty') for s in (-1, 1)]
    ink = (np.abs(b.X - c - 3.5 * np.sin(b.Z * .16)) < 1.6 + 1.1 * np.sin(b.Z * .5)) & (b.Z >= 20) & (b.Z <= 80) & (b.Y == g - 1); b.set(ink, 'black_concrete'); b.cyl(c + 17, 79, 5, g, g + 8, 'light_blue_stained_glass', 4); b.cyl(c + 17, 79, 4, g, g + 5, 'black_concrete'); b.cyl(c + 17, 79, 6, g + 9, g + 9, 'gold_block', 3); curve(b, lambda u: (c + 17 + 9 * u, g + 6 + 20 * u, 79 + 2 * u), 40, lambda u: .5 + 2.6 * sin(u * 2.8) * (u > .25), 'white_wool', 'empty')
    # sala de lectura helada
    b.set((b.Y == g - 1) & (((b.X - c) ** 2 + (b.Z - 87) ** 2) <= 169), 'blue_ice'); b.cyl(c, 87, 13, g - 1, g - 1, 'gold_block', 12); [b.box(x, g, 100, x + 3, g + 25, 101, BK) for x in range(10, 66, 5)]; b.ell(c, g + 30, 88, 8, 8, 8, 'ice'); ball(b, c, g + 30, 88, 4, 'sea_lantern'); [b.cone(x, 97, 3, g, 10 + x % 6, 'packed_ice') for x in (12, 20, 56, 64)]
    stage(b, c, 88, g, 'packed_ice'); sp(b, (12, g, 37), (64, g, 37), (12, g, 61), (64, g, 61), (18, g, 80), (58, g, 80)); ch(b, (10, g, 29, 'e'), (66, g, 53, 'w'), (c - 4, g, 98, 'n'), (c + 4, g, 98, 'n')); b.start = (c, g, 3); return b

def mammoth_graveyard():
    b = begin('mammoth_graveyard', 109, 72, 109, 22); g = 22; c = 54; SN = [('snow_block', 5), ('packed_ice', 1), ('gravel', 1)]; BO = [('bone_block', 5), ('calcite', 1)]; I = [('packed_ice', 3), ('blue_ice', 2)]
    pad(b, c, c, 51, SN, 4); road(b, c - 6, c + 6, 10, SN)
    # avenida de colmillos
    for z in range(8, 44, 9):
        for s in (-1, 1): curve(b, lambda u: (c + s * (17 - 14 * sin(u * 1.75) * u), g - 2 + 30 * sin(u * 1.7), z + 3 * u), 60, lambda u: 2.8 - 2 * u, BO)
    # esqueleto titanico: columna, costillas y craneo
    curve(b, lambda u: (c, g + 38 - 14 * u * u, 50 + 46 * u), 60, 3, BO); 
    for z in range(54, 96, 7):
        k = (z - 50) / 46; r = 24 - 9 * k; [curve(b, lambda u: (c + s * r * sin(u * 2.5) * 1.05, g + 38 - 14 * k * k - 42 * (1 - cos(u * 1.75)) / 1.2 * (1 - .3 * k), z), 60, lambda u: 2.2 - 1.2 * u, BO) for s in (-1, 1)]
    b.ell(c, g + 32, 42, 13, 12, 12, BO); b.ell(c, g + 24, 34, 9, 7, 8, BO); [(ball(b, c + s * 7, g + 34, 33, 3.6, 'black_concrete'), ball(b, c + s * 7, g + 34, 34, 1.6, 'verdant_froglight')) for s in (-1, 1)]
    [curve(b, lambda u: (c + s * (8 + 16 * sin(u * 2.4)), g + 22 - 16 * sin(u * 2) + 18 * u * u, 32 - 20 * u), 80, lambda u: 3 - 2 * u, BO) for s in (-1, 1)]; [line(b, (c + sx * 16, g - 1, z), (c + sx * 10, g + 28, z - 4), 2, BO) for sx in (-1, 1) for z in (58, 92)]
    for i in range(12): x, z = pol(c, c, 44, i * .524 + .2); b.cone(x, z, 4, g - 1, 8 + i * 5 % 13, I, 1) if abs(x - c) > 9 or z > 20 else None
    # cueva glaciar bajo las costillas
    below(b, c, 66, 36, 18, I, [('snow_block', 2), ('blue_ice', 2), ('packed_ice', 2)]); ringof(b, c, 66, 28, 14, lambda i, x, z: (b.cone(x, z, 3, 2, 6 + i % 4 * 2, I), b.set(((b.X - x) ** 2 + (b.Z - z) ** 2 <= (np.clip((b.Y - 8) / 9., 0, 1) * 3) ** 2) & (b.Y > 8) & (b.Y < 18), I)) if z > 60 or abs(x - c) > 9 else None)
    for i in range(5): a = i * .7 + .15; x, z = c + cos(a) * 33, 66 + sin(a) * 33; ball(b, x, 8, z, 4, 'light_blue_stained_glass'); ball(b, x, 8, z, 2.4, 'brown_wool'); [line(b, (x, 6, z), (x - cos(a) * 6, 10, z - sin(a) * 6), .7, 'bone_block')]
    ringof(b, c, 66, 18, 8, lambda i, x, z: b.put(x, 1, z, 'sea_lantern')); down(b, c - 3, c + 3, 60, 'stone_brick_stairs', 'packed_ice'); stage(b, c, 80, 2, 'packed_ice'); sp(b, (c - 28, g, 40), (c + 28, g, 40), (c - 18, 2, 66), (c + 18, 2, 66), (c, g, 84)); ch(b, (c - 5, g, 92, 'n'), (c + 5, g, 92, 'n'), (c - 4, 2, 95, 'n'), (c + 4, 2, 95, 'n')); b.start = (c, g, 3); return b

def jade_head():
    b = begin('jade_head', 85, 96, 97, 8); g = 8; c = 42; J = [('prismarine_bricks', 3), ('mossy_stone_bricks', 3), ('waxed_oxidized_cut_copper', 2), ('mossy_cobblestone', 1)]; D_ = [('dark_prismarine', 2), ('mossy_cobblestone', 1)]; G_ = 'gold_block'
    b.box(4, g - 4, 10, 80, g - 1, 94, J); b.clear(1, 0, 83, 96); road(b, c - 7, c + 7, 14, 'mossy_stone_bricks')
    q = ((np.abs(b.X - c) / 33.) ** 3.2 + (np.abs(b.Y - g - 28) / 42.) ** 3.2 + (np.abs(b.Z - 58) / 34.) ** 3.2); b.set((q <= 1) & (b.Y >= g), J); b.set((q <= .72) & (b.Y >= g), AIR)
    zf = 25
    # rostro: cejas, ojos, nariz, boca abierta
    for s in (-1, 1):
        b.box(min(c + s * 6, c + s * 24), g + 46, zf - 4, max(c + s * 6, c + s * 24), g + 50, zf + 4, D_); b.box(min(c + s * 8, c + s * 22), g + 36, zf - 2, max(c + s * 8, c + s * 22), g + 45, zf + 6, D_); b.box(min(c + s * 10, c + s * 20), g + 38, zf - 3, max(c + s * 10, c + s * 20), g + 43, zf + 6, 'ochre_froglight'); b.box(min(c + s * 13, c + s * 17), g + 38, zf - 4, max(c + s * 13, c + s * 17), g + 43, zf - 3, 'emerald_block')
        b.box(min(c + s * 33, c + s * 38), g + 18, 44, max(c + s * 33, c + s * 38), g + 44, 62, J); b.cyl(c + s * 37, 53, 4, g + 6, g + 17, G_)
    b.cone(c, zf, 8, g + 26, 26, J, .7); b.box(c - 16, g + 4, zf - 5, c + 16, g + 22, zf + 6, D_); b.box(c - 13, g, zf - 8, c + 13, g + 18, zf + 10, AIR); b.box(c - 13, g - 1, 10, c + 13, g - 1, zf + 12, 'red_terracotta')
    for i in range(7): x = c - 12 + i * 4; b.box(x - 1, g + 13, zf - 5, x + 1, g + 18, zf - 3, 'bone_block') if x != c else b.box(x - 1, g + 14, zf - 5, x + 1, g + 18, zf - 3, G_); (b.box(x - 1, g, zf - 5, x + 1, g + 2, zf - 3, 'bone_block') if abs(x - c) > 6 else None)
    # abanico colosal de plumas, zigurat sobre la frente y selva que lo reclama
    for i in range(15):
        a = pi * (.06 + i * .0629); Lf = 29 + 4 * sin(i * pi / 14); m1, m2 = (('red_terracotta', 'gold_block'), ('cyan_terracotta', 'emerald_block'), ('yellow_terracotta', 'red_terracotta'))[i % 3]
        t = ((b.X - c) * cos(a) + (b.Y - g - 54) * sin(a)) / Lf; w = np.abs(-(b.X - c) * sin(a) + (b.Y - g - 54) * cos(a)); zz_ = 27 + i % 2; m = (t > .2) & (t <= 1) & (np.abs(b.Z - zz_) < 1) & (b.Y > g + 52); W_ = 3.6 * np.sin(np.clip((t - .1) / .95, 0, 1) * pi) ** .5; b.set(m & (w <= W_), m1); b.set(m & (w <= W_ * .5) & (t > .74), m2); b.set(m & (w < .6) & (t < .9), 'dark_prismarine')
    [b.box(c - r_, g + 66 + k * 3, 54 - r_, c + r_, g + 68 + k * 3, 54 + r_ + 4, J) or b.box(c - r_, g + 68 + k * 3, 54 - r_, c + r_, g + 68 + k * 3, 54 + r_ + 4, D_) for k, r_ in enumerate((19, 14, 9))]; b.box(c - 5, g + 75, 50, c + 5, g + 81, 62, J); b.box(c - 3, g + 75, 48, c + 3, g + 79, 60, AIR); b.box(c - 6, g + 82, 49, c + 6, g + 83, 63, G_); b.put(c, g + 77, 58, 'verdant_froglight')
    for x, z, h in ((c - 22, 44, 10), (c + 20, 74, 12), (c - 20, 74, 13), (c + 22, 48, 9)): tree(b, x, g + 63, z, h, 'jungle_wood', [('jungle_leaves', 3), ('azalea_leaves', 1)], 4, 5, 2)
    skin = (q <= 1.35) & (q > 1); [b.box(x, y1 - L, z, x, y1, z, [('jungle_leaves', 2), ('moss_block', 1)], 'empty') for k in range(60) for a in (k * .1047,) if sin(a) > -.78 for x, z, L, y1 in ((round(c + cos(a) * 34.5), round(58 + sin(a) * 35.5), 6 + k * 17 % 27, g + 61),)]
    [b.set((np.abs((b.X - c) - s0 * (b.Y - g - 30) * .5 - o0 - 2 * np.sin(b.Y * .5)) < .8) & (b.Z < 58) & (q <= 1) & (q > .8) & (b.Y > g + 8) & (b.Y < y9), m, 'solid') for s0, o0, y9, m in ((1, -22, g + 58, 'moss_block'), (-1.2, 19, g + 44, 'black_concrete'))]
    # mascara de jade pulido y banda frontal con glifos
    [b.box(c - 24 + k * 8, g + 53, zf - 3, c - 19 + k * 8, g + 58, zf + 6, G_) or b.box(c - 23 + k * 8, g + 54, zf - 4, c - 20 + k * 8, g + 57, zf + 6, 'emerald_block' if k % 2 else 'red_terracotta') for k in range(6)]
    # tocado
    b.set((q > .9) & (q <= 1.22) & (b.Y >= g + 50) & (b.Y <= g + 52) & (b.Z > 30), G_); b.set((q > 1) & (q <= 1.14) & (b.Y == g + 51) & (b.Z > 30) & ((b.X + b.Z) % 6 < 3), 'emerald_block')
    # interior: craneo-templo con cascada de lianas
    b.box(c - 26, g - 1, 32, c + 26, g - 1, 84, [('mossy_stone_bricks', 3), ('moss_block', 1)]); pillars(b, (c - 16, c + 16), range(40, 80, 9), g, g + 26, 'prismarine', J, 'lantern')
    for i in range(26): x, z = c - 22 + i * 7 % 45, 36 + i * 13 % 46; b.box(x, g + 34 + i % 7, z, x, g + 52, z, 'azalea_leaves', 'empty')
    ball(b, c, g + 40, 62, 6, 'emerald_block'); ball(b, c, g + 40, 62, 4, 'verdant_froglight'); [line(b, (c + dx, g + 40, 62 + dz), (c + dx * 4, g + 60, 62 + dz * 4), .6, G_) for dx, dz in ((5, 0), (-5, 0), (0, 5), (0, -5))]
    b.box(c - 8, g - 1, 60, c + 8, g - 1, 80, G_); b.box(c - 7, g - 1, 61, c + 7, g - 1, 79, 'dark_prismarine'); stage(b, c, 70, g, 'emerald_block'); sp(b, (c - 21, g, 44), (c + 21, g, 44), (c - 21, g, 66), (c + 21, g, 66), (c, g, 40)); ch(b, (c - 6, g, 82, 'n'), (c + 6, g, 82, 'n'), (c - 23, g, 76, 'e'), (c + 23, g, 76, 'w')); b.start = (c, g, 3); return b

def serpent_temple():
    b = begin('serpent_temple', 99, 84, 99, 10); g = 10; c = 49; S = [('stone_bricks', 3), ('mossy_stone_bricks', 4), ('mossy_cobblestone', 2)]; SC = [('waxed_oxidized_copper', 3), ('waxed_oxidized_cut_copper', 3), ('prismarine', 1)]; F = [('red_wool', 2), ('orange_terracotta', 1)]
    pad(b, c, c, 47, [('grass_block', 2), ('moss_block', 2), ('mossy_cobblestone', 1)], 4)
    # piramide escalonada maya
    for i in range(8): r = 32 - i * 3; b.box(c - r, g + i * 4, c - r, c + r, g + i * 4 + 3, c + r, S); b.box(c - r - 1, g + i * 4 + 3, c - r - 1, c + r + 1, g + i * 4 + 3, c + r + 1, 'chiseled_stone_bricks')
    top = g + 32; n = 32
    for i in range(n): z = c - 42 + i; b.box(c - 6, g, z, c + 6, g + i, z, S); b.box(c - 5, g + i, z, c + 5, g + i, z, 'stone_brick_stairs[facing=south]'); b.box(c - 5, g + i + 1, z, c + 5, g + i + 6, z, AIR); b.box(c - 7, g, z, c - 6, g + i + 1, z, 'mossy_cobblestone'); b.box(c + 6, g, z, c + 7, g + i + 1, z, 'mossy_cobblestone')
    # la serpiente enroscada que baja hasta la entrada
    def P(u): a = -pi / 2 + .55 + u * TAU * 2.25; r = 40 - 21 * u; return (c + cos(a) * r, g + 3 + 34 * u + 2 * sin(u * 30), c + sin(a) * r)
    st = [(b.X >= c - 5) & (b.X <= c + 5) & (b.Z < c - 8)]
    curve(b, P, 620, lambda u: 4.2 - 1.6 * u, SC); [curve(b, lambda u: (P(u)[0], P(u)[1] + 4.2 - 1.6 * u, P(u)[2]), 620, .9, F)]
    for i in range(n): z = c - 42 + i; b.box(c - 5, g + i + 1, z, c + 5, g + i + 6, z, AIR)
    b.box(c - 5, g, 2, c + 5, g + 6, c - 43, AIR); h = P(0); hx, hy, hz = h; b.ell(hx, g + 7, hz - 4, 6, 5, 9, SC); b.ell(hx, g + 4, hz - 9, 4, 2.4, 7, 'red_terracotta'); [ball(b, hx + s * 4.6, g + 9, hz - 7, 1.5, 'ochre_froglight') for s in (-1, 1)]; [curve(b, lambda u: (hx + cos(a) * 11 * u, g + 7 + sin(a) * 13 * u, hz + 4), 16, 1.2, F if i % 2 else 'yellow_wool', 'empty') for i, a in enumerate(np.linspace(-.3, pi + .3, 9))]
    # templo superior: sala del jefe abierta al cielo
    b.box(c - 11, top - 1, c - 11, c + 11, top - 1, c + 11, 'gold_block'); b.box(c - 10, top - 1, c - 10, c + 10, top - 1, c + 10, S); b.box(c - 11, top, c - 9, c + 11, top + 16, c + 11, S); b.box(c - 9, top, c - 7, c + 9, top + 20, c + 9, AIR); b.box(c - 11, top + 14, c - 9, c + 11, top + 16, c + 11, 'red_terracotta', 'solid'); 
    for x in (c - 6, c, c + 6): b.arch(x, 2, top, 7, c - 10, c - 6)
    for z in (c - 2, c + 5): b.arch(z, 2, top + 2, 6, c - 12, c + 12, AIR, 'x')
    [b.cone(c + sx * 10, c + (10 if sz > 0 else -8), 2, top + 17, 9, 'gold_block') for sx in (-1, 1) for sz in (-1, 1)]; stage(b, c, c + 4, top, 'gold_block')
    # camara interior bajo la piramide
    b.room(c - 18, g - 1, c - 12, c + 18, g + 13, c + 20, S, 'mossy_stone_bricks'); b.box(c - 34, g, c + 2, c - 17, g + 5, c + 6, AIR); b.box(c + 17, g, c + 2, c + 34, g + 5, c + 6, AIR); [b.put(x, g - 1, z, 'ochre_froglight') for x in range(c - 15, c + 16, 6) for z in range(c - 9, c + 19, 6)]
    b.box(c - 45, g, c + 2, c - 32, g + 5, c + 6, AIR); b.box(c + 32, g, c + 2, c + 45, g + 5, c + 6, AIR)
    sp(b, (c - 12, g, c), (c + 12, g, c), (c, g, c + 12), (c - 7, top, c + 7), (c + 7, top, c + 7)); ch(b, (c - 16, g, c + 18, 'n'), (c + 16, g, c + 18, 'n'), (c, g, c - 9, 's'), (c - 4, top, c + 8, 'n')); b.start = (c, g, 3); return b

def blade_pagoda():
    b = begin('blade_pagoda', 95, 104, 95, 10); g = 10; c = 47; R_ = [('red_terracotta', 3), ('mangrove_planks', 2)]; T = [('deepslate_tiles', 4), ('polished_deepslate', 1)]; W = [('white_terracotta', 1), ('calcite', 2)]
    pad(b, c, c, 45, [('grass_block', 3), ('moss_block', 1), ('gravel', 1)], 4); road(b, c - 4, c + 4, 24, [('gravel', 2), ('polished_andesite', 1)])
    # torii
    for z in (8, 17): [b.box(c + s * 8 - 1, g, z - 1, c + s * 8 + 1, g + 13, z + 1, 'red_concrete') for s in (-1, 1)]; b.box(c - 13, g + 14, z - 1, c + 13, g + 15, z + 1, 'red_concrete'); b.box(c - 14, g + 16, z - 2, c + 14, g + 16, z + 2, 'black_concrete'); b.box(c - 9, g + 10, z, c + 9, g + 11, z, 'red_concrete')
    # espadas clavadas en el jardin
    for i in range(26):
        x, z = pol(c, c, 28 + i * 7 % 15, i * .2417 * TAU / 1.6 + .4)
        if abs(x - c) < 8 and z < 40: continue
        h = 7 + i * 5 % 10; b.box(x, g, z, x, g + h, z, 'iron_block'); b.box(x - 1, g, z, x + 1, g + h - 4, z, 'polished_andesite') if i % 3 == 0 else None; b.box(x - 2, g + h, z, x + 2, g + h, z, 'gold_block'); b.box(x, g + h + 1, z, x, g + h + 3, z, 'red_wool')
    # cinco pisos con aleros curvos
    y = g; r = 19
    for k in range(5):
        h = 12 if k == 0 else 9; b.box(c - r, y - 1, c - r, c + r, y + h, c + r, W); b.box(c - r + 1, y, c - r + 1, c + r - 1, y + h - 1, c + r - 1, AIR); b.box(c - r, y - 1, c - r, c + r, y - 1, c + r, 'dark_oak_planks')
        for q in range(-r, r + 1, 6 if r > 12 else 5): [b.box(c + a, y, c + d, c + a, y + h, c + d, R_) for a, d in ((q, -r), (q, r), (-r, q), (r, q))]
        e = r + 7
        for i in range(e - r + 4):
            rr = e - i; ry = y + h + 1 + (0 if i > 2 else 0) + i // 2; b.box(c - rr, ry, c - rr, c + rr, ry, c + rr, T); b.box(c - rr + 2, ry, c - rr + 2, c + rr - 2, ry, c + rr - 2, AIR) if rr - 2 > r else None
        for sx in (-1, 1):
            for sz in (-1, 1): line(b, (c + sx * (e - 1), y + h + 1, c + sz * (e - 1)), (c + sx * (e + 3), y + h + 5, c + sz * (e + 3)), .8, T); b.put(c + sx * (e - 1), y + h, c + sz * (e - 1), 'lantern[hanging=true]')
        if k < 4: b.box(c - r + 1, y + h + 1, c - r + 1, c + r - 1, y + h + 4, c + r - 1, AIR)
        nr = r - 2; ny = y + h + 4
        # tramo de escalera interior alternando lado
        s = 1 if k % 2 == 0 else -1; x0 = c + s * (r - 4); b.box(c - r + 1, y + h + 1, c - r + 1, c + r - 1, ny - 1, c + r - 1, AIR); b.box(c - nr, y + h, c - nr, c + nr, ny, c + nr, W); b.box(c - nr + 1, y + h, c - nr + 1, c + nr - 1, ny, c + nr - 1, AIR); 
        b.n_ = getattr(b, 'n_', []); b.n_.append((k, y, ny, r, s)); y, r = ny, nr
    b.cone(c, c, r + 5, y - 2, 12, T, .8); b.box(c, y + 6, c, c, y + 26, c, 'gold_block'); [b.cyl(c, c, 3 - i * .4, y + 11 + i * 2, y + 11 + i * 2, 'gold_block') for i in range(6)]
    floors = b.n_; tops = [f[1] for f in floors]
    for k, y0, y1, rk, s in floors[:-1]: b.box(c - rk + 1, y1 - 1, c - rk + 1, c + rk - 1, y1 - 1, c + rk - 1, 'dark_oak_planks', 'empty'); nn = y1 - y0; zs = c + (nn // 2 if s > 0 else -(nn // 2)); xq = c + s * (rk - 5); b.stair(xq - 1, xq + 1, y0, zs, 'n' if s > 0 else 's', nn, 'dark_oak_stairs', 'dark_oak_planks', 5)
    b.arch(c, 3, g, 6, c - 20, c - 17)
    yb = tops[4]; b.box(c - 10, yb, c - 10, c + 10, yb + 7, c + 10, AIR); b.box(c - 11, yb - 1, c - 11, c + 11, yb - 1, c + 11, 'black_concrete'); b.box(c - 9, yb - 1, c - 9, c + 9, yb - 1, c + 9, 'red_concrete'); b.box(c - 9, yb - 1, c - 6, c - 7, yb - 1, c + 6, AIR); b.stair(c - 9, c - 7, tops[3], c - 6, 's', yb - tops[3], 'dark_oak_stairs', 'dark_oak_planks', 5); stage(b, c - 2, c + 3, yb, 'gold_block')
    sp(b, (c - 12, g, c + 8), (c + 12, g, c - 10), (c - 10, tops[1], c + 9), (c + 9, tops[2], c + 8), (c - 7, tops[3], c + 7)); ch(b, (c, g, c + 16, 'n'), (c, tops[1], c + 14, 'n'), (c, tops[2], c + 12, 'n'), (c - 8, yb, c + 8, 'n')); b.start = (c, g, 2); return b

def abyss_lighthouse():
    b = begin('abyss_lighthouse', 87, 116, 87, 26); g = 26; c = 43; S = [('deepslate_tiles', 3), ('dark_prismarine', 2), ('polished_deepslate', 2)]; W = [('prismarine_bricks', 3), ('prismarine', 1)]
    R, A = polar_(b, c, c); b.set((R <= 38 + 3 * np.sin(A * 5)) & (b.Y < g) & (b.Y >= g - 5), [('cobbled_deepslate', 3), ('gravel', 1), ('mossy_cobblestone', 1)]); b.clearc(c, c, 42); road(b, c - 4, c + 4, 12, 'cobbled_deepslate')
    for i in range(22): x, z = pol(c, c, 26 + i * 5 % 11, i * 1.1 + .6); ball(b, x, g, z, 2 + i % 4 * .7, 'cobbled_deepslate') if abs(x - c) > 8 or z > 40 else None
    for y in range(64): r = 14 - y * .08; band = (y // 9) % 2; b.cyl(c, c, r, g + y, g + y, W if band else S); b.cyl(c, c, r - 2, g + y, g + y, AIR)
    top = g + 64; b.cyl(c, c, 13, top - 1, top, 'polished_deepslate'); torus(b, c, top + 1, c, 12, .6, 'iron_bars'); b.cyl(c, c, 9, top + 1, top + 13, 'light_blue_stained_glass', 8); [b.box(x, top + 1, z, x, top + 14, z, 'iron_block') for x, z in (pol(c, c, 9, i * .785) for i in range(8))]; b.cone(c, c, 12, top + 14, 11, S, 1.1); ball(b, c, top + 7, c, 4, 'sea_lantern')
    # tentaculo que estrangula el faro
    curve(b, lambda u: (c + cos(u * 17) * (20 - 6 * u - 4 * sin(u * pi)), g - 3 + 66 * u, c + sin(u * 17) * (20 - 6 * u - 4 * sin(u * pi))), 520, lambda u: 3.6 - 2.4 * u, [('black_concrete', 3), ('gray_concrete', 1), ('cyan_terracotta', 1)], 'empty'); [ball(b, c + cos(u * 17) * (22 - 6 * u - 4 * sin(u * pi)), g - 4 + 66 * u, c + sin(u * 17) * (22 - 6 * u - 4 * sin(u * pi)), .8, 'pearlescent_froglight') for u in np.linspace(.05, .9, 40)]
    b.arch(c, 3, g, 6, 24, c - 9); b.box(c - 3, g, 10, c + 3, g + 7, 28, AIR); b.cyl(c, c, 12, g - 1, g - 1, W); b.spiral(c, c, 10, g, g + 40, 'dark_prismarine', 3, 1.7, 'polished_deepslate'); b.cyl(c, c, 10, g + 41, g + 41, 'polished_deepslate') if 0 else None
    # fosa inundada con campana de cristal
    below(b, c, c, 38, 22, [('dark_prismarine', 2), ('black_concrete', 1), ('deepslate_tiles', 2)], [('black_concrete', 3), ('dark_prismarine', 1)]); b.set((R > 24) & (R <= 36) & (b.Y >= 2) & (b.Y <= 20) , 'blue_stained_glass'); b.set((R > 25) & (R <= 36) & (b.Y >= 2) & (b.Y <= 20), 'water'); [(line(b, (*pol(c, c, 30, i * .52),)[0:1] + (3,) + pol(c, c, 30, i * .52)[1:], pol(c, c, 30, i * .52)[:1] + (8 + i % 5 * 2,) + pol(c, c, 30, i * .52)[1:], .8, 'sea_lantern' if i % 2 else 'dark_prismarine')) for i in range(12)]
    b.set((R <= 24) & (b.Y >= 2) & (b.Y <= 21), AIR); ringof(b, c, c, 21, 10, lambda i, x, z: b.put(x, 1, z, 'sea_lantern')); down(b, c - 2, c + 2, c + 12, 'dark_prismarine_stairs', 'dark_prismarine'); b.box(c - 10, g, c - 10, c + 10, g + 3, c - 6, AIR)
    stage(b, c, c + 17, 2, 'dark_prismarine'); sp(b, (c + 6, g, c + 8), (c - 26, g, c + 10), (c + 27, g, c + 8), (c - 17, 2, c), (c + 17, 2, c)); ch(b, (c - 7, g, c + 7, 'e'), (c + 30, g, c, 'w'), (c - 9, 2, c + 20, 'n'), (c + 9, 2, c + 20, 'n')); b.start = (c, g, 3); return b

def coral_citadel():
    b = begin('coral_citadel', 99, 82, 99, 8); g = 8; c = 49; PK = [('pink_terracotta', 1), ('brain_coral_block', 4)]; RD = [('fire_coral_block', 1)]; YL = [('horn_coral_block', 1)]; PU = [('bubble_coral_block', 1)]; BL = [('tube_coral_block', 1)]; PR = [('prismarine_bricks', 3), ('prismarine', 2)]
    pad(b, c, c, 47, [('sand', 4), ('sandstone', 1), ('dead_brain_coral_block', 1)], 4); road(b, c - 5, c + 5, 14, 'prismarine_bricks')
    # muralla de abanicos
    R, A = polar_(b, c, c); h = 13 + 6 * np.abs(np.sin(A * 7)); b.set((R <= 41) & (R > 38) & (b.Y >= g) & (b.Y <= g + h), PR); 
    for i in range(14):
        a = i * TAU / 14 + .22; x, z = pol(c, c, 40, a); m = (PK, RD, YL, PU, BL)[i % 5]
        if abs(x - c) < 8 and z < c: continue
        for k in range(7): t = (k - 3) * .33; tx, tz = -sin(a), cos(a); line(b, (x, g + 8, z), (x + tx * sin(t) * 13, g + 10 + cos(t) * 20, z + tz * sin(t) * 13), .9, m, 'empty' if 0 else None)
    b.arch(c, 5, g, 9, 5, 14); [spire(b, c + s * 10, 10, 4, g - 1, g + 24, PR, RD, 10, 'cyan_stained_glass') for s in (-1, 1)]
    # palacio: cinco torres de coral y cupula de burbuja
    for i in range(5): a = i * TAU / 5 - pi / 2 + .628; x, z = pol(c, c, 26, a); m = (PK, RD, YL, PU, BL)[i]; H = 34 + i * 9 % 17; b.cyl(x, z, 6, g - 1, g + H, m); b.cyl(x, z, 4, g, g + H - 1, AIR); b.cone(x, z, 9, g + H, 5, m, .5); b.cone(x, z, 5, g + H + 4, 14, m, 1); [b.box(x + dx, y, z + dz, x + dx, y + 2, z + dz, 'sea_lantern') for y in range(g + 8, g + H - 4, 9) for dx, dz in ((6, 0), (-6, 0), (0, 6), (0, -6))]
    b.ell(c, g, c, 27, 34, 27, 'cyan_stained_glass', 1.6, g); b.set((R <= 28) & (((A * 5 / pi) % 2 - 1) ** 2 < .012) & (np.abs(np.sqrt((R / 27) ** 2 + ((b.Y - g) / 34.) ** 2) - .97) < .05) & (b.Y >= g), 'prismarine_bricks'); b.cyl(c, c, 25, g - 1, g - 1, PR); b.arch(c, 4, g, 7, c - 29, c - 21)
    for i in range(5): a = i * TAU / 5 - pi / 2 + .628; [b.box(*(lambda q: (q[0] - 1, g, q[1] - 1, q[0] + 1, g + 3, q[1] + 1))(pol(c, c, r, a)), AIR) for r in range(18, 27)]
    for i in range(14): a = i * 2.4; x, z = pol(c, c, 8 + i % 4 * 4, a); (tree(b, x, g - 1, z, 7 + i % 5 * 2, (PK, RD, YL, PU, BL)[i % 5], (PK, RD, YL, PU, BL)[i % 5], 2, 3) if abs(x - c) > 6 or z > c + 14 else None)
    b.cyl(c, c + 6, 9, g, g + 20, AIR); ball(b, c, g + 24, c, 4, 'sea_lantern'); b.box(c - 4, g, c - 28, c + 4, g + 8, c + 6, AIR); b.cyl(c, c + 6, 8, g - 1, g - 1, 'sea_lantern', 7); stage(b, c, c + 7, g, 'prismarine_bricks'); T5 = [pol(c, c, 27, i * TAU / 5 - pi / 2 + .628) for i in range(5)]
    sp(b, *[(x, g, z) for x, z in T5[:4]], (c - 9, g, c - 8)); x, z = T5[4]; ch(b, (x, g, z, 's'), (c - 18, g, c + 8, 'e'), (c + 18, g, c + 8, 'w'), (c, g, c + 20, 'n')); b.start = (c, g, 3); return b

def geode_rift():
    b = begin('geode_rift', 101, 84, 101, 14); g = 14; c = 50; ST = [('stone', 5), ('andesite', 2), ('tuff', 2), ('cobblestone', 1)]; CA = [('calcite', 3), ('smooth_basalt', 1)]; AM = [('amethyst_block', 5), ('purple_stained_glass', 1), ('magenta_stained_glass', 1)]
    pad(b, c, c, 48, ST, 5); road(b, c - 4, c + 4, 12, 'gravel'); R, A = polar_(b, c, c); n = 3 * np.sin(A * 5 + b.Y * .1) + 2 * np.sin(A * 11 - b.Y * .2)
    H = 58; q = (R + n) / 45. + ((b.Y - g) / H) ** 1.5; b.set((q <= 1) & (b.Y >= g - 1), ST); inner = ((b.X - c) / 32.) ** 2 + ((b.Y - g - 18) / 32.) ** 2 + ((b.Z - c) / 32.) ** 2
    b.set((inner <= 1.16) & (b.Y >= g - 6), 'smooth_basalt'); b.set((inner <= 1.02) & (b.Y >= g - 5), CA); b.set((inner <= .9) & (b.Y >= g - 4), AM); b.set((inner <= .74) & (b.Y >= g), AIR)
    # la grieta que la parte de arriba abajo
    crack = np.abs(b.X - c - 5 * np.sin(b.Y * .11) - 2 * np.sin(b.Z * .3)) < 3.2 + (b.Y - g) * .17; b.set(crack & (b.Y >= g) & (R < 50) & (inner > .74) & ((b.Z < c) | (b.Y > g + 20)), AIR, 'solid')
    b.set(crack & (b.Y == g - 1) & (b.Z < c - 20), 'gravel')
    for i in range(34):
        a, e = i * 2.4, (i * .37) % 1.35 - .1; d = np.array([cos(a) * cos(e), sin(e), sin(a) * cos(e)]); p = np.array([c, g + 18, c]) + d * 29; 
        if p[1] < g + 3 or (p[2] < c - 12 and abs(p[0] - c) < 9): continue
        L = 6 + i * 5 % 9; line(b, tuple(p), tuple(p - d * L), 1.6 if i % 3 else 2.3, [('amethyst_block', 2), ('magenta_stained_glass', 2), ('pearlescent_froglight', .5)])
    b.set((R <= 26) & (b.Y == g - 1), AM); b.cyl(c, c, 27, g - 4, g - 1, AM); ringof(b, c, c, 24, 7, lambda i, x, z: (b.cone(x, z, 3, g, 8 + i % 3 * 5, [('amethyst_block', 2), ('purple_stained_glass', 1)]), b.put(x, g + 2, z, 'pearlescent_froglight')) if z > c - 15 else None, .3)
    ringof(b, c, c, 14, 8, lambda i, x, z: b.put(x, g - 1, z, 'pearlescent_froglight')); b.box(c - 3, g, c - 34, c + 3, g + 9, c - 14, AIR)
    # cristales gigantes que asoman del monte
    for i in range(9): a = i * .698 + .35; x, z = c + cos(a) * 30, c + sin(a) * 30; line(b, (x, g + 14, z), (x + cos(a) * 14, g + 36 + i * 7 % 12, z + sin(a) * 14), lambda u=0: 2 if 0 else 2.6 if 0 else 2.4, AM) if False else curve(b, lambda u: (x + cos(a) * 14 * u, g + 12 + (24 + i * 7 % 12) * u, z + sin(a) * 14 * u), 50, lambda u: 3.2 - 2.4 * u, AM)
    stage(b, c, c + 9, g, 'amethyst_block'); sp(b, (c - 17, g, c - 4), (c + 17, g, c - 4), (c - 15, g, c + 13), (c + 15, g, c + 13)); ch(b, (c - 20, g, c + 4, 'e'), (c + 20, g, c + 4, 'w'), (c - 3, g, c + 21, 'n'), (c + 3, g, c + 21, 'n')); b.start = (c, g, 2); return b

def gallows_hill():
    b = begin('gallows_hill', 91, 108, 91, 20); g = 20; c = 45; S = [('cobbled_deepslate', 4), ('deepslate_bricks', 3), ('blackstone', 1)]; W = [('dark_oak_planks', 4), ('dark_oak_wood', 2)]
    R, A = polar_(b, c, c); pad(b, c, c, 43, [('coarse_dirt', 3), ('podzol', 2), ('gravel', 1)], 4); road(b, c - 4, c + 4, 10, 'gravel'); hill = 16 * np.clip(1 - (R - 17) / 25., 0, 1); b.set((b.Y >= g) & (b.Y < g + hill), [('coarse_dirt', 3), ('podzol', 2), ('dead_bush', 0.0001)]); top = g + 16
    for i in range(16): z = c - 34 + i; b.box(c - 4, g + i, z, c + 4, g + i, z, 'deepslate_brick_stairs[facing=south]'); b.box(c - 4, g + i + 1, z, c + 4, g + i + 5, z, AIR); b.box(c - 5, g, z, c + 5, g + i - 1, z, S) if i else None
    b.box(c - 4, top, c - 18, c + 4, top + 4, c - 14, AIR); b.cyl(c, c, 18, top - 3, top - 1, S)
    # guillotina colosal
    for s in (-1, 1): b.box(c + s * 14 - 2, top, c + 4, c + s * 14 + 2, top + 58, c + 9, W); b.box(c + s * 14 - 3, top + 58, c + 3, c + s * 14 + 3, top + 62, c + 10, 'gold_block'); b.box(c + s * 11, top, c + 6, c + s * 11, top + 56, c + 7, 'iron_block'); line(b, (c + s * 14, top + 30, c + 9), (c + s * 14, top, c + 20), 1.2, W)
    b.box(c - 16, top + 54, c + 4, c + 16, top + 58, c + 9, W); m = (np.abs(b.X - c) <= 10) & (b.Z >= c + 6) & (b.Z <= c + 7) & (b.Y >= top + 28 + (b.X - c + 10) * .7) & (b.Y <= top + 48); b.set(m, 'iron_block'); b.set(m & (b.Y <= top + 30 + (b.X - c + 10) * .7), 'red_concrete'); line(b, (c, top + 48, c + 6), (c, top + 54, c + 6), .5, 'polished_deepslate')
    b.box(c - 9, top, c + 3, c + 9, top + 5, c + 10, W); b.set(((b.X - c) ** 2 + (b.Y - top - 4) ** 2 <= 9) & (b.Z >= c + 3) & (b.Z <= c + 10), AIR); b.box(c - 9, top, c + 11, c + 9, top + 1, c + 12, 'red_terracotta')
    # horcas y cuervos
    for i, (dx, dz) in enumerate(((-30, -14), (31, -12), (-32, 14), (30, 18), (0, 36), (-16, 32), (17, 31))): x, z = c + dx, c + dz; y0 = int(g + max(0, 16 * (1 - (math.hypot(dx, dz) - 17) / 25.))) - 1; b.box(x, y0, z, x, y0 + 14, z, 'dark_oak_log'); b.box(x, y0 + 14, z, x + 6, y0 + 14, z, 'dark_oak_planks'); b.box(x + 5, y0 + 11, z, x + 5, y0 + 13, z, 'iron_chain'); b.box(x + 4, y0 + 7, z - 1, x + 6, y0 + 10, z + 1, 'iron_bars'); b.put(x + 5, y0 + 8, z, 'bone_block')
    # sotano: el cadalso y las mil cabezas
    below(b, c, c + 4, 32, 26, S, [('red_terracotta', 1), ('polished_deepslate', 4)], False); b.box(c - 20, 27, c - 16, c + 20, top - 4, c + 18, S, 'solid')
    for x in range(c - 29, c + 30, 4):
        for y in range(5, 22, 5): b.put(x, y, c + 35, 'skeleton_skull[rotation=0]') if 0 else (b.box(x, y, c + 35, x + 1, y + 1, c + 35, 'bone_block'), b.put(x, y, c + 34, 'soul_lantern[hanging=false]') if (x + y) % 3 == 0 and 0 else None)
    pillars(b, (c - 20, c + 20), range(c - 18, c + 30, 11), 2, 25, 'polished_deepslate', S, 'soul_lantern'); 
    for i in range(6): line(b, (c - 25 + i * 10, 26, c + 24), (c - 25 + i * 10, 15 + i % 3 * 3, c + 24), .4, 'iron_chain'); b.box(c - 27 + i * 10, 11 + i % 3 * 3, c + 24, c - 23 + i * 10, 14 + i % 3 * 3, c + 24, 'iron_block')
    n = top - 2; b.stair(c - 3, c + 3, 2, c + 16, 'n', n, 'deepslate_brick_stairs', 'deepslate_bricks', 5) if 0 else None
    b.stair(c + 6, c + 11, 2, c + 14 + 0, 'n', 24, 'deepslate_brick_stairs', 'deepslate_bricks', 5); b.stair(c + 6, c + 11, 26, c - 10, 'n', top - 26, 'deepslate_brick_stairs', 'deepslate_bricks', 5) if top > 26 else None
    stage(b, c, c + 26, 2, 'red_terracotta'); sp(b, (c - 12, top, c - 4), (c + 13, top, c - 8), (c - 24, 2, c), (c + 24, 2, c + 18), (c - 10, 2, c - 20)); ch(b, (c - 13, top, c + 14, 'n'), (c - 5, 2, c + 33, 'n'), (c + 5, 2, c + 33, 'n'), (c - 28, 2, c + 30, 'e')); b.start = (c, g, 2); return b

FIRST = [lantern_abbey, sunken_galleon, mushroom_court, clockwork_mill, scarecrow_fields, amber_palace, puppet_theater, broken_aqueduct, worm_maw, star_dome, glass_pyramid, frozen_library, mammoth_graveyard, jade_head, serpent_temple, blade_pagoda, abyss_lighthouse, coral_citadel, geode_rift, gallows_hill]
if __name__ == '__main__': review(FIRST, sys.argv)
