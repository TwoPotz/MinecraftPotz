"""Ruinas 30-49: las grandes. Nether, End y las que no deberian poder existir."""
import sys
from dkit import *

def plague_hospital():
    b = begin('plague_hospital', 97, 84, 97, 24); g = 24; c = 48; S = [('stone_bricks', 3), ('cracked_stone_bricks', 2), ('mossy_stone_bricks', 2), ('light_gray_terracotta', 2)]; W = [('white_terracotta', 3), ('light_gray_terracotta', 2), ('calcite', 1)]; T = [('dark_oak_planks', 3), ('spruce_planks', 1)]
    b.box(5, g - 3, 10, 91, g - 1, 92, S); b.clear(2, 0, 94, 95); road(b, c - 4, c + 4, 12, 'cobblestone')
    for x0, x1, z0, z1, h in ((8, 28, 14, 88, 24), (68, 88, 14, 88, 24), (28, 68, 60, 88, 28), (36, 60, 14, 34, 34)): b.room(x0, g - 1, z0, x1, g + h, z1, W, T); b.box(x0, g + h // 2, z0, x1, g + h // 2, z1, S, 'solid'); b.gable(x0, x1, z0, z1, g + h, [('deepslate_tiles', 4), ('cracked_deepslate_tiles', 1)], 1, 1)
    for z in range(20, 86, 7):
        for x in (8, 28, 68, 88): b.box(x, g + 4, z, x, g + 9, z + 2, 'lime_stained_glass'); b.box(x, g + 15, z, x, g + 20, z + 2, 'iron_bars')
        for x in (12, 72): b.box(x, g, z, x, g, z + 2, 'white_wool'); b.put(x, g, z, 'green_wool'); b.box(x + 11, g, z, x + 11, g, z + 2, 'white_wool')
    b.arch(c, 4, g, 7, 13, 35); b.box(c - 6, g + 16, 12, c + 6, g + 28, 13, 'white_concrete'); b.box(c - 1, g + 18, 11, c + 1, g + 26, 13, 'green_concrete'); b.box(c - 4, g + 21, 11, c + 4, g + 23, 13, 'green_concrete')
    # mascara de medico colosal en la torre
    b.box(38, g + 34, 16, 58, g + 40, 32, S); b.ell(c, g + 46, 24, 11, 12, 10, [('brown_wool', 3), ('brown_terracotta', 1)]); curve(b, lambda u: (c, g + 44 - 12 * u * u, 16 - 14 * u), 40, lambda u: 5 - 4 * u, [('white_terracotta', 3), ('bone_block', 1)]); [ball(b, c + s * 6, g + 49, 16, 3.2, 'lime_stained_glass') for s in (-1, 1)]; [ball(b, c + s * 6, g + 49, 16.5, 1.8, 'verdant_froglight') for s in (-1, 1)]; b.cyl(c, 24, 15, g + 55, g + 56, 'black_wool'); b.cyl(c, 24, 8, g + 57, g + 64, 'black_wool')
    # patio con pozo de pus
    b.box(29, g - 1, 35, 67, g - 1, 59, [('grass_block', 2), ('coarse_dirt', 2), ('moss_block', 1)]); b.arch(47, 3, g, 5, 27, 29, AIR, 'x'); b.arch(47, 3, g, 5, 67, 69, AIR, 'x'); b.arch(c, 3, g, 5, 59, 61)
    ringof(b, c, 47, 9, 14, lambda i, x, z: b.box(x, g, z, x, g + 1, z, 'mossy_stone_brick_wall') if i % 7 not in (0, 6) and z > 40 and z < 54 else None)
    for x, z in ((34, 40), (62, 40), (34, 54), (62, 54)): tree(b, x, g - 1, z, 13, 'dark_oak_wood', 'cobweb', 4, 4)
    # quirofano circular subterraneo: gradas y lampara
    below(b, c, c, 36, 21, S, [('smooth_quartz', 3), ('light_gray_concrete', 1)]); R, A = polar_(b, c, c)
    for k in range(5): b.set((R >= 24 + k * 2) & (R <= 34) & (b.Y >= 2) & (b.Y <= 2 + k) & (b.Z > c - 18), W)
    b.cyl(c, c + 6, 9, 17, 18, 'iron_block'); b.cyl(c, c + 6, 8, 16, 16, 'verdant_froglight', 3); line(b, (c, 18, c + 6), (c, 21, c + 6), 1, 'iron_block')
    for i in range(6): a = .3 + i * .5; x, z = pol(c, c, 20, a); b.box(x, 2, z, x, 9, z, 'lime_stained_glass'); b.put(x, 5, z, 'verdant_froglight')
    down(b, c - 3, c + 3, 36, 'stone_brick_stairs', 'stone_bricks'); b.box(c - 4, g - 1, 11, c + 4, g - 1, 13, T); stage(b, c, c + 8, 2, 'smooth_quartz'); sp(b, (18, g, 40), (78, g, 40), (18, g, 75), (78, g, 75), (c - 17, 2, c - 6), (c + 17, 2, c - 6)); ch(b, (18, g, 86, 'n'), (78, g, 86, 'n'), (c, g, 84, 'n'), (c + 13, 2, c + 14, 'w')); b.start = (c, g, 2); return b

def iron_colosseum():
    b = begin('iron_colosseum', 125, 66, 125, 18); g = 18; c = 62; S = [('smooth_sandstone', 3), ('cut_sandstone', 3), ('sandstone', 2)]; I = [('iron_block', 1), ('polished_andesite', 3)]; R, A = polar_(b, c, c)
    b.set((R <= 60) & (b.Y < g) & (b.Y >= g - 4), S); b.clearc(c, c, 62); road(b, c - 5, c + 5, 8, 'cut_sandstone')
    for k, h in enumerate((13, 26, 38)):
        r0, r1 = 58 - k * 2, 56 - k * 2; b.set((R <= r0) & (R > 52 - k * 2) & (b.Y >= g + h - 13) & (b.Y <= g + h), S); arch = (np.abs(((A * 40 / TAU) % 1) - .5) < .28) & (b.Y >= g + h - 11) & (b.Y <= g + h - 3 - (np.abs(((A * 40 / TAU) % 1) - .5) * 9)); b.set(arch & (R <= r0 + 1) & (R > r1 - 1.2), AIR, 'solid'); b.set((R <= r0 + 1) & (R > r0 - 1) & (np.abs(b.Y - g - h) < 1), 'cut_red_sandstone')
    b.set((R <= 53) & (R > 46) & (b.Y > g + 39), AIR)
    # parte derruida
    cut = (A > .4) & (A < 1.5); b.set((R > 47) & cut & (b.Y > g + 14 + 6 * np.sin(A * 9) + 14 * np.abs(A - .95)), AIR, 'solid')
    # gradas con publico de piedra
    for k in range(9): b.set((R >= 26 + k * 3) & (R <= 53) & (b.Y >= g) & (b.Y <= g + 4 + k * 3), S)
    b.set((R > 53) & (R <= 54) & (b.Y >= g) & (b.Y <= g + 12), S); b.cyl(c, c, 25, g, g + 40, AIR); b.cyl(c, c, 25, g - 1, g - 1, [('sand', 3), ('red_sand', 1)]); b.cyl(c, c, 26, g + 5, g + 5, 'gold_block', 25)
    for k in range(9):
        for i in range(30 + k * 5):
            if (i * 7 + k * 3) % 4 == 0 and k % 2 == 0: x, z = pol(c, c, 27.5 + k * 3, i * TAU / (30 + k * 5)); b.box(x, g + 5 + k * 3, z, x, g + 6 + k * 3, z, 'polished_diorite') if (z > 14 or abs(x - c) > 8) and not (.4 < math.atan2(z - c, x - c) < 1.5 and k > 4) else None
    b.box(c - 5, g, 0, c + 5, g + 9, c - 20, AIR); [b.box(c + s * 6, g, 2, c + s * 7, g + 11, c - 24, S) for s in (-1, 1)]; b.box(c - 7, g + 10, 3, c + 7, g + 11, c - 26, S); [b.box(x, g + 7, 5, x, g + 9, 5, 'iron_bars') for x in range(c - 5, c + 6)]
    # palco imperial y espada gigante clavada
    b.box(c - 8, g + 6, c + 26, c + 8, g + 7, c + 34, 'polished_blackstone_bricks'); b.box(c - 8, g + 8, c + 26, c - 8, g + 18, c + 26, 'red_wool'); b.box(c + 8, g + 8, c + 26, c + 8, g + 18, c + 26, 'red_wool'); b.box(c - 9, g + 19, c + 25, c + 9, g + 20, c + 34, 'gold_block')
    b.set((np.abs(b.X - c + 14) <= 2) & (np.abs(b.Z - c - 14) <= 1) & (b.Y >= g - 4) & (b.Y <= g + 26), 'iron_block'); b.box(c - 21, g + 27, c + 13, c - 7, g + 28, c + 15, 'gold_block'); b.box(c - 15, g + 29, c + 13, c - 13, g + 36, c + 15, 'dark_oak_log'); ball(b, c - 14, g + 38, c + 14, 2, 'gold_block')
    # hipogeo
    below(b, c, c, 30, 14, [('stone_bricks', 3), ('polished_andesite', 1)], 'polished_andesite'); pillars(b, range(c - 18, c + 19, 9), (c - 18, c + 18), 2, 13, 'polished_deepslate', 'stone_bricks', 'lantern'); [b.box(c + s * 24, 2, z, c + s * 24, 8, z + 5, 'iron_bars') for s in (-1, 1) for z in range(c - 14, c + 12, 8)]
    b.stair(c + 10, c + 14, 2, c + 8, 'n', g - 2, 'stone_brick_stairs', 'stone_bricks', 5)
    stage(b, c, c + 6, g, 'gold_block'); sp(b, (c - 18, g, c), (c + 18, g, c - 4), (c, 2, c - 15), (c - 14, 2, c + 8), (c + 5, g, c + 20)); ch(b, (c - 20, 2, c, 'e'), (c, 2, c + 24, 'n'), (c + 24 - 3, 2, c + 14, 'w'), (c - 4, 2, c + 24, 'n')); b.start = (c, g, 2); return b

def sky_anchor():
    b = begin('sky_anchor', 93, 150, 93, 22); g = 22; c = 46; I = [('polished_deepslate', 4), ('deepslate_tiles', 2), ('iron_block', 1), ('waxed_oxidized_cut_copper', 1)]; ST = [('stone', 3), ('cobblestone', 2), ('tuff', 1)]; S = [('polished_andesite', 3), ('stone_bricks', 2)]
    R, A = polar_(b, c, c); b.set((R <= 42 + 3 * np.sin(A * 5)) & (b.Y < g + 4 * np.clip((R - 26) / 12., 0, 1) * np.abs(np.sin(A * 6))) & (b.Y >= g - 6), ST); b.clearc(c, c, 46); road(b, c - 5, c + 5, 14, S); b.box(c - 5, g, 0, c + 5, g + 9, 22, AIR)
    # ancla titanica clavada
    b.set((np.abs(b.X - c) <= 5) & (np.abs(b.Z - c - 8) <= 4) & (b.Y >= g - 3) & (b.Y <= g + 78), I); curve(b, lambda u: (c + 36 * cos(-pi * u), g + 26 + 30 * sin(-pi * u), c + 8), 190, lambda u: 5.5 - 7 * abs(u - .5) ** 1.3, I); [b.set((np.abs(b.X - c - s * 36) + np.abs(b.Y - g - 32) * .7 <= 10) & (np.abs(b.Z - c - 8) <= 2) & (b.Y >= g + 22), I) for s in (-1, 1)]
    b.box(c - 24, g + 62, c + 5, c + 24, g + 67, c + 11, I); [ball(b, c + s * 25, g + 64, c + 8, 4.5, 'waxed_oxidized_copper') for s in (-1, 1)]; torus(b, c, g + 86, c + 8, 9, 2, I, 'z'); chain(b, (c, g + 92, c + 8), (c + 4, 149, c + 2), 'polished_deepslate', 4)
    # capilla excavada en la cana del ancla
    b.box(c - 4, g + 63, c + 5, c + 4, g + 66, c + 11, 'sea_lantern', 'solid') if 0 else None
    for i in range(5): x, z = pol(c, c, 30, i * TAU / 5 + .5); spire(b, x, z, 4, g - 2, g + 17 + i * 5 % 9, S, 'waxed_oxidized_cut_copper', 9, 'light_blue_stained_glass'); d = (c - x, c - z); n = math.hypot(*d); fence_gap(b, round(x + d[0] / n * 4), g, round(z + d[1] / n * 4), 1, 2); chain(b, (x, g + 20, z), (c, g + 60, c + 8), 'iron_block', 1.2)
    # crater inferior: la sala del ancla
    below(b, c, c, 34, 19, ST, [('polished_deepslate', 3), ('deepslate_tiles', 2)]); ringof(b, c, c, 26, 10, lambda i, x, z: (b.cyl(x, z, 1.4, 2, 18, S), b.put(x, 7, z, 'sea_lantern')), .31); b.cone(c, c + 8, 5, 18, 1, I) ; b.set((np.abs(b.X - c) <= 8 - np.abs(b.Y - 19) * .5) & (np.abs(b.Z - c - 8) <= 4) & (b.Y >= 11) & (b.Y <= 21), I); [line(b, (c, 12, c + 8), (c + cos(a) * 24, 1, c + 8 + sin(a) * 22), .7, 'light_blue_stained_glass') for a in (.6, 1.4, 2.4, 3.4, 0)] if 0 else None
    down(b, c - 2, c + 2, c - 3, 'polished_andesite_stairs', 'polished_andesite'); stage(b, c, c + 12, 2, I); T = [pol(c, c, 30, i * TAU / 5 + .5) for i in range(5)]
    sp(b, (T[0][0], g, T[0][1]), (T[1][0], g, T[1][1]), (T[2][0], g, T[2][1]), (c - 18, 2, c), (c + 18, 2, c)); ch(b, (T[3][0], g, T[3][1], 'e'), (T[4][0], g, T[4][1], 's'), (c - 4, 2, c + 29, 'n'), (c + 4, 2, c + 29, 'n')); b.start = (c, g, 3); return b

def music_box():
    b = begin('music_box', 97, 90, 97, 8); g = 8; c = 48; P = [('pink_terracotta', 3), ('pink_concrete', 1)]; G = 'gold_block'; W = [('white_concrete', 3), ('smooth_quartz', 1)]; R, A = polar_(b, c, c)
    pad(b, c, c, 46, [('grass_block', 4), ('pink_petals[flower_amount=4]', 0.0001), ('moss_block', 1)], 4); road(b, c - 4, c + 4, 12, 'smooth_quartz')
    # caja abierta: cuerpo y tapa espejada
    b.box(12, g - 2, 16, 84, g + 22, 80, P); b.box(15, g, 19, 81, g + 22, 77, AIR); b.box(12, g + 21, 16, 84, g + 22, 80, G, 'solid'); b.box(12, g - 2, 16, 84, g - 1, 80, G, 'solid'); b.box(14, g - 1, 18, 82, g - 1, 78, W)
    for x in range(18, 82, 8): b.box(x, g + 3, 15, x + 3, g + 17, 15, 'magenta_terracotta'); b.box(x + 1, g + 5, 14, x + 2, g + 15, 14, G)
    for x in (12, 84):
        for z in (16, 80): b.box(x - 2, g - 2, z - 2, x + 2, g + 26, z + 2, G); ball(b, x, g + 28, z, 3, 'pearlescent_froglight')
    for i in range(54): y = g + 22 + i; z = 80 + round(i * .22); b.box(12, y, z, 84, y, z + 2, P); b.box(16, y, z, 80, y, z, 'light_blue_stained_glass') if 4 < i < 49 else b.box(12, y, z, 84, y, z, G)
    # manivela
    line(b, (84, g + 11, c), (92, g + 11, c), 2, G); line(b, (92, g + 11, c), (92, g + 24, c), 1.5, G); ball(b, 92, g + 26, c, 3, 'red_concrete')
    # bailarina
    b.cyl(c, c + 6, 4, g, g + 18, G) if 0 else None; Y = g + 23; b.cyl(c, c + 2, 14, Y - 2, Y - 1, G) if 0 else None
    y = g + 34; line(b, (c, y - 14, c + 8), (c, y + 2, c + 8), 1.4, 'pink_wool'); b.cone(c, c + 8, 13, y, 4, 'pink_wool', .6); b.cyl(c, c + 8, 14, y, y, 'white_wool'); b.ell(c, y + 9, c + 8, 4, 8, 3, 'pink_concrete'); [curve(b, lambda u: (c + s * (4 + 9 * sin(u * 2.2)), y + 14 + 14 * u, c + 8), 30, 1.1, 'white_terracotta') for s in (-1, 1)]; ball(b, c, y + 21, c + 8, 4.5, 'white_terracotta'); ball(b, c, y + 25, c + 9, 3.4, 'brown_wool'); ball(b, c, y + 29, c + 9, 2, 'brown_wool'); torus(b, c, y + 26, c + 8, 4, .5, G)
    # salon de baile
    b.arch(c, 5, g, 8, 13, 20); b.cyl(c, c + 6, 20, g - 1, g - 1, 'pink_concrete'); b.cyl(c, c + 6, 20, g - 1, g - 1, G, 19); [b.set((np.sqrt((b.X - c) ** 2 + (b.Z - c - 6) ** 2) <= 19) & (np.abs(((np.arctan2(b.Z - c - 6, b.X - c) * 8 / TAU) % 1) - .5) < .22) & (b.Y == g - 1), 'white_concrete')]
    # cilindro de puas musical y peine
    b.set((((b.Y - g - 9) ** 2 + (b.Z - 71) ** 2) <= 36) & (b.X >= 20) & (b.X <= 76), 'waxed_copper_block'); [b.put(20 + i * 5 % 56, g + 9 + round(6.6 * sin(i * 1.7)), 71 + round(6.6 * cos(i * 1.7)), G) for i in range(120)]; [b.box(x, g + 8, 60, x, g + 8, 64, 'iron_block') for x in range(21, 77, 2)]
    b.box(18, g + 20, 21, 78, g + 20, 21, 'pearlescent_froglight'); b.cyl(c, c + 8, 3, g + 14, g + 21, G); [b.box(x, g, z, x, g + 21, z, G) for x in (22, 74) for z in (30, 56)]; [b.put(x, g + 6, z + 1, 'pearlescent_froglight') for x in (22, 74) for z in (30, 56)]
    stage(b, c, c + 7, g, 'smooth_quartz'); sp(b, (26, g, 28), (70, g, 28), (26, g, 50), (70, g, 50), (c, g, 28)); ch(b, (17, g, 40, 'e'), (79, g, 40, 'w'), (17, g, 62, 'e'), (79, g, 62, 'w')); b.start = (c, g, 3); return b

def dragon_ossuary():
    b = begin('dragon_ossuary', 105, 78, 125, 14); g = 14; c = 52; B_ = [('bone_block', 6), ('calcite', 1)]; E = [('coarse_dirt', 3), ('podzol', 1), ('gravel', 1), ('soul_soil', 1)]; S = [('deepslate_bricks', 3), ('polished_deepslate', 1), ('deepslate_tiles', 1)]
    b.set(((b.X - c) / 50.) ** 2 + ((b.Z - 64) / 60.) ** 2 + 0 * b.Y <= 1.0, 'air') if 0 else None; m = (((b.X - c) / 50.) ** 2 + ((b.Z - 64) / 60.) ** 2 <= 1); b.set(m & (b.Y < g) & (b.Y >= g - 4), E); b.set(m & (b.Y >= g), AIR, 'keep'); road(b, c - 6, c + 6, 14, E)
    # craneo-puerta
    b.ell(c, g + 17, 22, 17, 12, 17, B_); b.ell(c, g + 11, 10, 11, 7, 12, B_); [line(b, (c + s * 10, g + 25, 30), (c + s * 24, g + 44, 48), 2.4, B_) for s in (-1, 1)]; [line(b, (c + s * 15, g + 18, 30), (c + s * 27, g + 24, 42), 1.8, B_) for s in (-1, 1)]
    [(ball(b, c + s * 9, g + 20, 9, 4.6, 'black_concrete'), ball(b, c + s * 9, g + 20, 7, 2, 'verdant_froglight')) for s in (-1, 1)]; [ball(b, c + s * 4, g + 14, -1, 1.6, 'black_concrete') for s in (-1, 1)]
    b.box(c - 7, g, 0, c + 7, g + 8, 44, AIR); [(b.box(c + s * x, g + 6 - k % 3, z, c + s * x, g + 9, z, 'bone_block')) for s in (-1, 1) for k, (x, z) in enumerate(((8, 6), (7, 3), (6, 1), (4, 0), (2, 0), (8, 10)))]; [b.box(min(c + s * 8, c + s * 10), g - 1, 2, max(c + s * 8, c + s * 10), g + 3, 30, B_) for s in (-1, 1)]
    # columna y costillas = nave
    spine = lambda u: (c + 9 * sin(u * 5) * u, g + 30 + 5 * sin(u * 3) - 24 * u ** 3, 34 + 86 * u); curve(b, spine, 170, lambda u: 3 - 2 * u, B_)
    for i in range(24): x, y, z = spine(i / 24); line(b, (x, y, z), (x, y + 7 - i * .2, z + 3), .9, B_)
    for i in range(11):
        u = .04 + i * .055; x, y, z = spine(u); r = 22 + 5 * sin(i * .3) - i * .6
        for s in (-1, 1): curve(b, lambda t: (x + s * r * sin(t * 2.45), y - (y - g + 2) * (1 - cos(t * 2.45)) / 1.77, z + 3 * t), 60, lambda t: 1.8 - .9 * t, B_)
    # alas plegadas
    for s in (-1, 1):
        for k in range(4): curve(b, lambda u: (c + s * (18 + 30 * sin(u * 1.5)), g + 34 + (26 - k * 9) * sin(u * 2.4) - 30 * u * (k + 1) / 4, 46 + k * 12 * u + 10 * u), 70, lambda u: 1.8 - 1.2 * u, B_)
    # nave: suelo de osario y candelas verdes
    b.set((np.abs(b.X - c) <= 12) & (b.Z >= 30) & (b.Z <= 104) & (b.Y == g - 1), S); b.set((np.abs(b.X - c) <= 2) & (b.Z >= 2) & (b.Z <= 90) & (b.Y == g - 1), 'polished_blackstone'); [b.box(c + s * 12, g, z, c + s * 12, g + 4, z, 'polished_deepslate') or b.put(c + s * 12, g + 5, z, 'soul_lantern[hanging=false]') for s in (-1, 1) for z in range(48, 100, 10)]
    for i in range(26): x, z = c + (1 if i % 2 else -1) * (15 + i * 3 % 12), 44 + i * 9 % 60; ball(b, x, g, z, 1.8 + i % 2, B_, 'empty')
    b.cyl(c, 92, 12, g - 1, g - 1, 'polished_blackstone_bricks', 11); b.box(c - 9, g, 82, c + 9, g + 9, 101, AIR); stage(b, c, 93, g, S); sp(b, (c - 9, g, 52), (c + 9, g, 52), (c - 9, g, 72), (c + 9, g, 72), (c, g, 40)); ch(b, (c - 10, g, 84, 'e'), (c + 10, g, 84, 'w'), (c - 8, g, 100, 'n'), (c + 8, g, 100, 'n')); b.start = (c, g, 3); return b

def crimson_opera():
    b = begin('crimson_opera', 101, 84, 107, 10); g = 10; c = 50; S = [('red_nether_bricks', 4), ('nether_bricks', 2), ('polished_blackstone_bricks', 1)]; G = 'gold_block'; K = [('polished_blackstone_bricks', 4), ('cracked_polished_blackstone_bricks', 1)]; V = [('red_wool', 4), ('crimson_hyphae', 1)]
    b.box(5, g - 5, 6, 95, g - 1, 104, K); b.clear(2, 0, 98, 106); road(b, c - 7, c + 7, 10, K)
    cz = 58; R, A = polar_(b, c, cz); b.cyl(c, cz, 42, g, g + 34, S); b.cyl(c, cz, 39, g, g + 34, AIR); b.box(c - 26, g, 12, c + 26, g + 30, 34, S); b.box(c - 23, g, 14, c + 23, g + 28, 36, AIR); b.ell(c, g + 34, cz, 43, 34, 43, K, 2.5, g + 34); b.set((R <= 42.5) & (b.Y >= g + 34) & (np.abs(((A * 12 / TAU) % 1) - .5) < .06) & (np.sqrt((R / 43.) ** 2 + ((b.Y - g - 34) / 34.) ** 2) > .93), G, 'solid')
    # fachada
    for x in range(c - 24, c + 25, 8): b.cyl(x, 9, 1.6, g, g + 24, 'quartz_pillar' if 0 else 'polished_basalt'); b.box(x - 2, g, 7, x + 2, g, 11, G); b.box(x - 2, g + 24, 7, x + 2, g + 25, 11, G)
    b.box(c - 28, g + 26, 6, c + 28, g + 30, 14, S); b.pyr(c, 10, 0, 0, 0, 1, S); [b.box(c - 28 + i * 2, g + 31 + i, 7, c + 28 - i * 2, g + 31 + i, 12, S) for i in range(13)]; b.box(c - 5, g, 6, c + 5, g + 11, 16, AIR); ball(b, c, g + 46, 9, 4, G); b.box(c - 1, g, 9, c + 1, g + 1, 9, AIR); [b.box(x, g, z, x, g + 25, z, AIR) for x in range(c - 5, c + 6) for z in (7, 8, 9, 10, 11)]; b.box(c - 9, g + 26, 6, c + 9, g + 30, 11, S)
    # la boca de la Diva como portal, telones de fachada y arqueria del tambor
    for q, m, d in ((1.0, 'nether_wart_block', 6), (.86, 'red_concrete', 5), (.72, AIR, 4)): b.set((((b.X - c) / (17. * q)) ** 2 + ((b.Y - g - 7) / (15. * q)) ** 2 <= 1) & (b.Z >= d) & (b.Z <= 14) & (b.Y >= g), m)
    for i in range(-5, 6): x = c + i * 2; h = int(7 + 10.6 * math.sqrt(1 - (i * 2 / 12.4) ** 2)); L = 4 if abs(i) == 3 else 2; b.box(x, g + h - L, 6, x, g + h, 7, 'bone_block')
    for s in (-1, 1):
        for k in range(9): x = c + s * (18 + k); d = 5 + k % 2; b.box(x, int(g + 26 - 24 * min(1, .35 + k * .09)), d, x, g + 26, d, V)
        b.box(min(c + s * 17, c + s * 27), g + 26, 5, max(c + s * 17, c + s * 27), g + 26, 6, G); [b.set((((b.X - c - s * 11) / 5.) ** 2 + ((b.Y - g - 36) / 1.8) ** 2 <= 1) & (b.Z == z) & (b.Y <= g + 36), m) for z, m in ((6, 'black_concrete'),)]; curve(b, lambda u: (c + s * (4 + 13 * u), g + 40 + 2.4 * sin(u * 3), 6), 18, .7, G)
    F = np.abs(((A * 24 / TAU) % 1) - .5) * 2; drum = (b.Z > 30) & (R > 40.4); b.set(drum & (R <= 44.4) & (F > .82) & (b.Y >= g) & (b.Y <= g + 33), 'polished_basalt'); b.set(drum & (R <= 44.6) & (F > .7) & ((b.Y == g) | (b.Y == g + 1) | (b.Y == g + 26)), G); b.set(drum & (R <= 45) & (b.Y >= g + 33) & (b.Y <= g + 35), S); b.set(drum & (R <= 45.4) & (b.Y == g + 34), G)
    win = drum & (R <= 42.6) & (F < .34) & (b.Y >= g + 7) & (b.Y <= g + 21 - F * 8); b.set(win, 'red_stained_glass', 'solid'); b.set((b.Z > 30) & (R > 38) & (R <= 40.4) & (F < .1) & (b.Y >= g + 9) & (b.Y <= g + 18), 'shroomlight', 'solid')
    # la garganta: anillos vivos detras del escenario y la campanilla
    for k in range(5): z = cz + 25 + k * 3; rr = 27 - k * 3.4; d = ((b.X - c) / rr) ** 2 + ((b.Y - g - 8) / rr) ** 2; b.set((d <= 1.2) & (d > .8) & (b.Z >= z) & (b.Z <= z + 1) & (b.Y >= g + 4) & (R <= 39), ['nether_wart_block', 'crimson_hyphae', 'red_concrete'][k % 3])
    curve(b, lambda u: (c, g + 32 - 12 * u, cz + 27), 20, lambda u: 1.2 + 2.2 * u ** 2, 'nether_wart_block'); ball(b, c, g + 18, cz + 27, 1.6, 'shroomlight')
    # tres anillos de palcos
    for k in range(3):
        y = g + 9 + k * 9; ring = (R > 32) & (R <= 39) & (b.Z < cz + 16) & ((np.abs(b.X - c) > 9) | (b.Z > cz)); b.set(ring & (b.Y == y), K); b.set((R > 31.4) & (R <= 32.6) & (b.Z < cz + 16) & (b.Y >= y) & (b.Y <= y + 1) & ((np.abs(b.X - c) > 9) | (b.Z > cz)), G); b.set(ring & (np.abs(((A * 24 / TAU) % 1) - .5) < .07) & (b.Y > y) & (b.Y < y + 9), V)
        for i in range(20): a = pi - .4 + i * (pi + .8) / 19; x, z = pol(c, cz, 30.6, a); b.put(x, y, z, 'shroomlight')
    # platea en herradura con ocupantes de hueso
    for r in range(12, 31, 3): b.set((np.abs(R - r) < .6) & (b.Z < cz + 2) & (np.abs(b.X - c) > 3) & (b.Y == g), 'crimson_planks'); [b.box(*(lambda q: (q[0], g + 1, q[1], q[0], g + 1 + i % 2, q[1]))(pol(c, cz, r, pi + .2 + i * .25)), 'bone_block') for i in range(12) if abs(pol(c, cz, r, pi + .2 + i * .25)[0] - c) > 3]
    b.box(c - 3, g - 1, 8, c + 3, g - 1, cz + 6, 'red_wool')
    # escenario vivo
    b.set((R <= 39) & (b.Z >= cz + 8) & (b.Y >= g) & (b.Y <= g + 3), [('crimson_nylium', 3), ('nether_wart_block', 2)]); b.stair(c - 5, c + 5, g, cz + 4, 's', 4, 'crimson_stairs', None, 5)
    for x in range(c - 36, c + 37): h = 4 + abs(x - c) * .72; b.box(x, int(g + 40 - h), cz + 9 + (x % 3 == 0), x, g + 44, cz + 9 + (x % 3 == 0), V, 'empty') if abs(x - c) < 38 else None
    [curve(b, lambda u: (c + s * (34 - 10 * sin(u * 3)), g + 4 + 28 * u, cz + 12), 40, 2, 'nether_wart_block') for s in (-1, 1)]; ball(b, c, g + 52, cz, 5, G); ringof(b, c, cz, 9, 12, lambda i, x, z: (b.box(x, g + 46, z, x, g + 48, z, 'shroomlight'), line(b, (x, g + 49, z), (c, g + 52, cz), .5, G))); line(b, (c, g + 56, cz), (c, g + 67, cz), .8, G)
    stage(b, c, cz + 22, g + 4, 'gilded_blackstone'); sp(b, (c - 22, g, 24), (c + 22, g, 24), (c - 34, g, cz), (c + 34, g, cz), (c - 20, g + 4, cz + 20), (c + 20, g + 4, cz + 20)); ch(b, (c - 35, g, cz - 8, 'e'), (c + 35, g, cz - 8, 'w'), (c - 6, g + 4, cz + 34, 'n'), (c + 6, g + 4, cz + 34, 'n')); b.start = (c, g, 3); return b

def warped_garden():
    b = begin('warped_garden', 101, 82, 101, 10); g = 10; c = 50; W = [('warped_planks', 3), ('stripped_warped_hyphae', 1)]; H = 'warped_hyphae'; L = [('warped_wart_block', 5), ('shroomlight', .15)]; N = [('warped_nylium', 5), ('warped_wart_block', 1)]; GL = [('cyan_stained_glass', 3), ('light_blue_stained_glass', 1)]
    pad(b, c, c, 48, N, 5); road(b, c - 4, c + 4, 8, W); R, A = polar_(b, c, c)
    # setos en espiral que llevan al centro
    sp_ = (R - 10 - ((A + pi) / TAU) * 11) % 11; b.set((R > 21) & (R <= 44) & (sp_ < 1.8) & (b.Y >= g) & (b.Y <= g + 6), L); [b.set((np.abs(A - q) * R < 3) & (R > 20) & (R < 46) & (b.Y >= g) & (b.Y <= g + 7), AIR) for q in (-pi / 2, .3, 2.5)]
    # invernadero
    b.ell(c, g, c, 20, 40, 20, GL, 1.5, g); b.set((R <= 21) & (np.abs(((A * 8 / TAU) % 1) - .5) < .07) & (np.abs(np.sqrt((R / 20.) ** 2 + ((b.Y - g) / 40.) ** 2) - .96) < .06) & (b.Y >= g), H); [b.set((np.abs(b.Y - g - y) < .6) & (np.abs(np.sqrt((R / 20.) ** 2 + ((b.Y - g) / 40.) ** 2) - .96) < .05), H) for y in (12, 24, 34)]; b.arch(c, 4, g, 7, c - 22, c - 15); b.cyl(c, c, 18, g - 1, g - 1, W); b.cyl(c, c, 13, g - 1, g - 1, N)
    # hongos descomunales de los que cuelga el jardin inverso
    for i in range(7):
        a = i * TAU / 7 + .2; x, z = c + cos(a) * 36, c + sin(a) * 36; h = 40 + i * 9 % 22; curve(b, lambda u: (x - cos(a) * 8 * u * u, g - 2 + h * u, z - sin(a) * 8 * u * u), 90, lambda u: 2.6 - u, H); X, Z = x - cos(a) * 8, z - sin(a) * 8; b.ell(X, g + h, Z, 12, 7, 12, L, 2, g + h); [line(b, (X + cos(k * 1.3) * 9, g + h, Z + sin(k * 1.3) * 9), (X + cos(k * 1.3) * 9, g + h - 6 - k * 5 % 11, Z + sin(k * 1.3) * 9), .5, 'warped_wart_block', 'empty') for k in range(5)]; [ball(b, X + cos(k * 1.3) * 9, g + h - 6 - k * 5 % 11, Z + sin(k * 1.3) * 9, 1, 'shroomlight') for k in range(5)]
    # tijeras de podar clavadas
    for s in (-1, 1): line(b, (c + s * 3, g + 41, c), (c + s * 15, g + 66, c), 1.8, 'iron_block'); torus(b, c + s * 18, g + 70, c, 5, 1.3, 'red_nether_bricks', 'z')
    for i in range(6): x, z = pol(c, c, 14, i * 1.047 + .52); b.cyl(x, z, 2, g, g, W); tree(b, x, g, z, 9 + i % 3 * 3, H, 'warped_wart_block', 2.4, 4) if z > c - 8 else None
    b.cyl(c, c + 3, 8, g, g + 11, AIR); ball(b, c, g + 26, c, 4, 'shroomlight'); line(b, (c, g + 30, c), (c, g + 40, c), .6, H); stage(b, c, c + 4, g, 'warped_nylium'); D3 = [pol(c, c, 33, a) for a in (.3, 2.5, 1.4, -2.4, -.75)]
    [b.box(x - 1, g, z - 1, x + 1, g + 5, z + 1, AIR) for x, z in D3]; sp(b, *[(x, g, z) for x, z in D3[:4]], (c - 11, g, c - 4)); ch(b, (D3[4][0], g, D3[4][1], 's'), (c + 9, g, c - 9, 'w'), (c - 3, g, c + 15, 'n'), (c + 3, g, c + 15, 'n')); b.start = (c, g, 2); return b

def basalt_organ():
    b = begin('basalt_organ', 105, 90, 97, 8); g = 8; c = 52; P = [('polished_basalt', 3), ('smooth_basalt', 2)]; K = [('polished_blackstone_bricks', 4), ('blackstone', 2), ('basalt', 1)]; LV = 'lava'
    b.box(4, g - 6, 6, 100, g - 1, 92, K); b.clear(1, 0, 103, 95); road(b, c - 6, c + 6, 8, K)
    # muro de tubos: alturas en arpa, bocas encendidas
    for i in range(-15, 16):
        for row in range(3):
            x = c + i * 3 + row; h = 34 + int(38 * abs(i) ** .9 / 12.) - row * 6 + (4 if i % 2 else 0); h = min(h, 78 - row * 5); z = 84 - row * 4
            if not 5 < x < 100: continue
            b.cyl(x, z, 1.7, g, g + h, P); b.cyl(x, z, .7, g + h - 2, g + h, LV if 0 else 'magma_block'); b.box(x - 1, g + 12 + row * 2, z - 2, x + 1, g + 14 + row * 2, z - 1, 'shroomlight') if row == 2 else None
    for x in range(12, 94, 1): b.box(x, g + 9, 72, x, g + 10, 74, 'gold_block') if 0 else None
    # consola: teclados colosales
    for k in range(3):
        for x in range(c - 27, c + 28): b.box(x, g + 5 + k * 4, 69 + k * 3, x, g + 5 + k * 4, 72 + k * 3, 'white_concrete' if x % 3 else 'black_concrete'); b.box(x, g, 72 + k * 3, x, g + 5 + k * 4 - 1 + (4 if k < 2 else 3), 74 + k * 3, K) if k < 3 else None
    # nave sin techo: contrafuertes de basalto en columnas hexagonales
    for z in range(12, 68, 9):
        for s in (-1, 1):
            for q in range(4): x = c + s * (30 + q * 4); h = 14 + q * 9 + (z * 7 + q * 5) % 9; b.cyl(x, z + q % 2 * 3, 2.3, g, g + h, [('basalt', 3), ('polished_basalt', 1)]); b.cyl(x, z + q % 2 * 3, 1.4, g + h, g + h, 'magma_block')
            b.box(min(c + s * 24, c + s * 26), g - 1, z - 3, max(c + s * 24, c + s * 26), g - 1, z + 3, LV); b.box(min(c + s * 23, c + s * 27), g - 2, z - 4, max(c + s * 23, c + s * 27), g - 2, z + 4, K)
    for z in (20, 38, 56): [curve(b, lambda u: (c + s * 30 * cos(u * pi / 2), g + 24 + 24 * sin(u * pi / 2), z), 60, 1.6, P) for s in (-1, 1)]; ball(b, c, g + 44, z, 3, 'shroomlight')
    b.box(c - 3, g - 1, 6, c + 3, g - 1, 60, 'polished_blackstone'); b.cyl(c, 54, 15, g - 1, g - 1, 'gilded_blackstone', 14); [b.box(x, g, z, x + 6, g, z, 'polished_blackstone_slab') for x in (c - 15, c + 9) for z in range(16, 40, 5)]
    stage(b, c, 57, g, 'polished_blackstone'); sp(b, (c - 18, g, 22), (c + 18, g, 22), (c - 18, g, 42), (c + 18, g, 42), (c - 17, g, 60)); ch(b, (c - 20, g, 66, 'n'), (c + 20, g, 66, 'n'), (c - 14, g, 66, 'n'), (c + 14, g, 66, 'n')); b.start = (c, g, 2); return b

def blood_keep():
    b = begin('blood_keep', 105, 118, 105, 22); g = 22; c = 52; S = [('polished_blackstone_bricks', 4), ('deepslate_bricks', 3), ('cracked_deepslate_bricks', 1)]; T = [('deepslate_tiles', 3), ('red_nether_bricks', 1)]; RD = 'red_stained_glass'
    pad(b, c, c, 50, [('podzol', 3), ('coarse_dirt', 2), ('red_terracotta', 1)], 4); road(b, c - 4, c + 4, 16, S)
    b.box(14, g - 3, 18, 90, g + 16, 92, S); b.box(17, g, 21, 87, g + 16, 89, AIR); b.box(17, g - 1, 21, 87, g - 1, 89, 'polished_blackstone'); battlement(b, 14, 18, 90, 92, g + 17, S); 
    for x, z, h in ((14, 18, 44), (90, 18, 36), (14, 92, 40), (90, 92, 52)): spire(b, x, z, 7, g - 3, g + h, S, T, 22, RD); fence_gap(b, x + (6 if x < c else -6), g, z + (6 if z < c else -6), 2)
    # torre del homenaje
    b.box(30, g, 40, 74, g + 40, 84, S); b.box(33, g, 43, 71, g + 38, 81, AIR); b.box(33, g + 20, 43, 71, g + 20, 81, 'dark_oak_planks') if 0 else None; battlement(b, 30, 40, 74, 84, g + 41, S); [spire(b, x, z, 4, g + 26, g + 54, S, T, 16, RD) for x in (30, 74) for z in (40, 84)]; b.cone(c, 62, 20, g + 41, 34, T, 1.2)
    b.arch(c, 4, g, 9, 38, 44); b.arch(c, 5, g + 18, 13, 39, 41, RD); [b.arch(z, 2, g + 14, 12, x, x + 2, RD, 'x') for x in (30, 72) for z in (52, 62, 72)]; b.set(((b.X - c) ** 2 + (b.Y - g - 24) ** 2 <= 90) & (b.Z >= 82) & (b.Z <= 84), RD)
    # murcielago de piedra sobre la puerta
    b.box(c - 9, g - 2, 14, c + 9, g + 24, 22, S); b.box(c - 5, g, 13, c + 5, g + 12, 23, AIR); b.arch(c, 4, g, 9, 13, 23); [curve(b, lambda u: (c + s * (4 + 26 * u), g + 30 + 14 * sin(u * 2.6), 17), 50, 1.6, 'polished_deepslate') for s in (-1, 1)]; [line(b, (c + s * (4 + 26 * u), g + 30 + 14 * sin(u * 2.6), 17), (c + s * (6 + 20 * u), g + 24 + 4 * sin(u * 6), 17), .9, 'black_concrete') for s in (-1, 1) for u in np.linspace(0, 1, 26)]; ball(b, c, g + 31, 16, 5, 'polished_deepslate'); [ball(b, c + s * 2, g + 32, 11, 1, 'shroomlight') for s in (-1, 1)]; [b.cone(c + s * 3, 16, 1.6, g + 35, 5, 'polished_deepslate') for s in (-1, 1)]
    # gran salon
    b.box(c - 2, g, 44, c + 2, g, 78, 'red_carpet'); pillars(b, (40, 64), range(48, 80, 9), g, g + 37, 'polished_blackstone', S, 'soul_lantern'); line(b, (c, g + 38, 62), (c, g + 26, 62), .5, 'iron_chain'); torus(b, c, g + 25, 62, 7, .8, 'iron_block'); ringof(b, c, 62, 7, 8, lambda i, x, z: b.put(x, g + 26, z, 'shroomlight'))
    # cripta: ataud y fuente de sangre
    below(b, c, 58, 34, 19, S, [('red_nether_bricks', 2), ('polished_blackstone', 3)], False); [b.box(x, 2, z, x + 2, 3, z + 5, 'dark_oak_planks') or b.box(x, 4, z, x + 2, 4, z + 5, 'dark_oak_slab') for x in (24, 78) for z in range(32, 86, 10)]; [b.cyl(x, z, 1.5, 2, 18, 'polished_blackstone') for x in (36, 68) for z in range(34, 90, 11)]; [b.put(x + 2, 7, z, 'shroomlight') for x in (36, 68) for z in range(34, 90, 11)]; b.cyl(c, 80, 8, 1, 1, 'red_concrete'); b.box(c - 5, 2, 88, c + 5, 14, 90, RD); b.box(c - 4, 3, 90, c + 4, 13, 90, 'shroomlight')
    b.stair(c - 3, c + 3, 2, 53, 'n', g - 2, 'polished_blackstone_brick_stairs', 'polished_blackstone_bricks', 5); b.box(c - 4, g - 1, 24, c + 4, g - 1, 33, 'polished_blackstone'); b.box(c - 4, g, 34, c - 4, g, 39, 'polished_blackstone_brick_wall'); 
    b.box(c - 3, g - 1, 54, c + 3, g - 1, 56, 'polished_blackstone'); [b.box(x, g - 1, 33, x, g + 5, 53, AIR, 'empty') for x in range(c - 3, c + 4)]; [b.box(c + s * 4, g - 1, 24, c + s * 14, g - 1, 58, 'polished_blackstone') for s in (1,)]; b.box(c - 14, g - 1, 24, c - 4, g - 1, 58, 'polished_blackstone')
    stage(b, c, 80, 2, 'gilded_blackstone'); sp(b, (22, g, 36), (82, g, 36), (38, g, 74), (66, g, 74), (28, 2, 44), (76, 2, 44)); ch(b, (c - 8, g, 79, 'n'), (c + 8, g, 79, 'n'), (30, 2, 88, 'n'), (74, 2, 88, 'n')); b.start = (c, g, 3); return b

def gold_vault():
    b = begin('gold_vault', 97, 82, 97, 10); g = 10; c = 48; G = [('gold_block', 5), ('raw_gold_block', 1)]; K = [('polished_blackstone_bricks', 3), ('gilded_blackstone', 2), ('blackstone', 1)]; NB = [('netherite_block', 1)] if 0 else [('polished_deepslate', 1)]
    b.box(4, g - 6, 8, 92, g - 1, 92, K); b.clear(1, 0, 95, 95); road(b, c - 6, c + 6, 10, K)
    b.box(8, g, 22, 88, g + 46, 90, K); b.box(12, g, 27, 84, g + 42, 86, AIR); b.box(12, g - 1, 27, 84, g - 1, 86, 'polished_blackstone'); battlement(b, 8, 22, 88, 90, g + 47, G)
    # puerta acorazada circular entreabierta
    q = np.sqrt((b.X - c) ** 2 + (b.Y - g - 17) ** 2); b.set((q <= 21) & (b.Z >= 20) & (b.Z <= 28) & (b.Y >= g), 'gold_block'); b.set((q <= 17) & (b.Z >= 19) & (b.Z <= 29) & (b.Y >= g), AIR); b.box(c - 9, g, 17, c + 9, g + 6, 30, AIR); b.box(c - 9, g - 1, 17, c + 9, g - 1, 30, 'gold_block')
    # la hoja de la puerta, girada 90
    q2 = np.sqrt((b.Z - 3 - 0) ** 2 * 0 + (b.Z - 12) ** 2 * 1.9 + (b.Y - g - 17) ** 2); b.set((q2 <= 16) & (b.X >= c + 21) & (b.X <= c + 26) & (b.Y >= g), 'polished_deepslate'); b.set((q2 <= 14) & (q2 > 11.5) & (b.X >= c + 20) & (b.X <= c + 27) & (b.Y >= g), 'gold_block'); [line(b, (c + 19, g + 17, 12), (c + 19, g + 17 + 9 * sin(a), 12 + 6 * cos(a)), .8, 'gold_block') for a in np.arange(0, TAU, TAU / 6)]
    # caja de caudales colosal: flejes, remaches, torres de monedas y dientes en la cerradura
    ext = (b.X < 9) | (b.X > 87) | (b.Z < 23) | (b.Z > 89); shell = (b.X >= 7) & (b.X <= 89) & (b.Z >= 21) & (b.Z <= 91) & ext & (b.Y >= g) & (b.Y <= g + 46) & ~((np.abs(b.X - c) < 23) & (b.Z < 30))
    side = np.where((b.X < 9) | (b.X > 87), b.Z - 26, b.X - 8); vb, hb = side % 15 < 3, (b.Y - g) % 14 < 2; b.set(shell & (vb | hb), [('polished_deepslate', 4), ('deepslate_tiles', 1)]); b.set(shell & (side % 15 == 1) & ((b.Y - g) % 7 == 0), 'gold_block'); b.set(shell & ~vb & ~hb & ((b.Y - g) % 14 > 4) & ((b.Y - g) % 14 < 11) & (side % 15 > 5) & (side % 15 < 13), 'gilded_blackstone'); b.set(shell & ((b.Y - g) % 14 == 7) & (side % 15 > 7) & (side % 15 < 11), 'raw_gold_block')
    for i, (x, z, h) in enumerate(((9, 23, 62), (87, 23, 54), (9, 89, 50), (87, 89, 58))):
        for k in range(h // 3): r = 7.2 + (k * 7 + i) % 3 * .4; ox, oz = sin(k * 1.9 + i) * .9, cos(k * 2.3 + i) * .9; m = ((b.X - x - ox) ** 2 + (b.Z - z - oz) ** 2 <= r * r) & ((b.X < 12) | (b.X > 84) | (b.Z < 26) | (b.Z > 87)); b.set(m & (b.Y >= g + k * 3) & (b.Y <= g + k * 3 + 1), 'gold_block'); b.set(m & ((b.X - x - ox) ** 2 + (b.Z - z - oz) ** 2 <= (r - 1) ** 2) & (b.Y == g + k * 3 + 2), 'raw_gold_block')
    for i in range(9): a = pi * (.12 + i * .095); x, y = c + cos(a) * 18, g + 17 + sin(a) * 18; line(b, (x, y, 20), (c + cos(a) * (12.5 - i % 2), g + 17 + sin(a) * (12.5 - i % 2), 20), lambda u=0: 1.2, 'bone_block') if False else curve(b, lambda u: (x + (c - x) * u * .36, y + (g + 17 - y) * u * .36, 20), 14, lambda u: 1.7 - 1.5 * u, 'bone_block')
    # la avalancha de monedas que desborda la azotea por el oeste y el este
    for s, z0 in ((-1, 44), (-1, 72), (1, 60)): curve(b, lambda u: (c + s * (30 + 12 * min(1, u * 2.4)), g + 48 - 47 * max(0, u - .28) / .72, z0 + 3 * sin(u * 5)), 60, lambda u: 2.6 + 2.2 * u, G, 'empty'); b.set((((b.X - c - s * 44) / 7.) ** 2 + ((b.Z - z0) / 11.) ** 2 <= 1 - np.clip((b.Y - g) / 9., 0, 1)) & (b.Y >= g) & (b.Y < g + 9) & ((b.X < 8) | (b.X > 88)), G)
    # montanas de monedas y calaveras de oro
    for x, z, r, h in ((22, 40, 11, 12), (75, 38, 10, 10), (24, 70, 13, 18), (74, 72, 13, 16), (c, 82, 9, 6)): b.cone(x, z, r, g, h, G, .8)
    [b.box(x, y, z, x + 1, y, z + 1, 'emerald_block' if (x + y) % 2 else 'diamond_block') for x, y, z in ((22, g + 11, 40), (75, g + 9, 38), (24, g + 17, 70), (74, g + 15, 72))]
    # cajas fuertes en las paredes
    for z in range(30, 84, 6):
        for y in range(g + 14, g + 40, 6): [b.box(x, y, z, x, y + 3, z + 3, 'iron_block' if (y + z) % 4 else 'gold_block') for x in (12, 84)]
    # estatua del tirano sentado en la azotea
    Y = g + 47; b.box(c - 12, Y, 46, c + 12, Y + 6, 70, G); b.box(c - 9, Y + 7, 56, c + 9, Y + 16, 68, G) ; b.ell(c, Y + 19, 58, 8, 7, 7, G); [b.cone(c + s * 7, 58, 2, Y + 22, 5, G) for s in (-1, 1)]; [b.box(c + s * 3 - 1, Y + 19, 50, c + s * 3 + 1, Y + 20, 52, 'red_stained_glass') for s in (-1, 1)]
    [(line(b, (x, g + 42, z), (x, g + 34, z), .4, 'iron_chain'), ball(b, x, g + 32, z, 2, 'shroomlight')) for x in (30, c, 66) for z in (40, 58, 76)]
    # la balanza de la usura: pesan mas las monedas que un corazon
    [b.box(c + s * 13 - 2, Y + 7, 58, c + s * 13 + 2, Y + 11, 64, G) for s in (-1, 1)]; b.cyl(c, 58, 5, Y + 20, Y + 21, 'emerald_block', 4) if 0 else [b.put(c + s * 6, Y + 13, 55, 'emerald_block') for s in (-1, 0, 1)]
    bx = lambda s: (c + s * 33, Y + (17 if s < 0 else 23)); line(b, (*bx(-1), 62), (*bx(1), 62), 1.1, 'polished_deepslate'); ball(b, c, Y + 20, 62, 3, 'emerald_block')
    for s in (-1, 1):
        x, y = bx(s); yy = Y + (5 if s < 0 else 13); [line(b, (x, y, 62), (x + dx * 6, yy, 62 + dz * 6), .4, 'iron_block') for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))]; b.cyl(x, 62, 7, yy - 1, yy - 1, 'polished_deepslate'); b.cyl(x, 62, 8, yy, yy, 'gold_block', 6)
        if s < 0: b.cone(x, 62, 7, yy, 8, G)
        else: [ball(b, x + d, yy + 4, 62, 2.2, 'red_nether_bricks') for d in (-1.6, 1.6)]; b.cone(x, 62, 1, yy, 2, 'red_nether_bricks'); ball(b, x, yy + 2, 62, 2, 'red_nether_bricks')
    # interior: columnas de lingotes, deudores convertidos en oro y la calavera que vomita el tesoro
    for x in (32, 64):
        for z in (36, 52, 68):
            for k in range(14): y = g + k * 3; q = k % 2; b.box(x - 2 - (1 - q), y, z - 2 - q, x + 2 + (1 - q), y + 2, z + 2 + q, 'gold_block' if (k + z) % 3 else 'raw_gold_block'); b.box(x - 2, y + 2, z - 2, x + 2, y + 2, z + 2, 'polished_blackstone')
            b.put(x, g + 9, z - 3, 'shroomlight'); b.put(x + (3 if x < c else -3), g + 9, z, 'shroomlight')
    def debtor(x, z, k): b.box(x - 1, g, z, x + 1, g + 1, z + 1, 'raw_gold_block'); b.box(x - 1, g + 2, z, x + 1, g + 4, z, 'gold_block'); b.put(x, g + 5, z, 'raw_gold_block'); line(b, (x - 1, g + 4, z), (x - 2, g + 6 + k % 2, z - 1), .4, 'gold_block'); line(b, (x + 1, g + 4, z), (x + 2, g + 6, z - 1), .4, 'gold_block')
    [debtor(c + s * 11, z, z) for s in (-1, 1) for z in (34, 41, 48)]
    b.ell(c, g + 24, 86, 15, 15, 6, G); b.box(c - 8, g + 7, 82, c + 8, g + 14, 86, G); b.box(c - 7, g + 4, 81, c + 7, g + 10, 86, 'red_nether_bricks'); [b.box(x, g + 9, 80, x, g + 12 - x % 2, 82, 'bone_block') for x in range(c - 7, c + 8, 2)]; [(ball(b, c + s * 6, g + 25, 81, 3.6, 'black_concrete'), ball(b, c + s * 6, g + 25, 80, 1.8, 'shroomlight')) for s in (-1, 1)]; b.cone(c, 81, 2, g + 17, 5, 'black_concrete'); [b.cone(c + x, 84, 2, g + 37 - abs(x) // 3, 6, 'gold_block') for x in (-10, -5, 0, 5, 10)]
    b.box(12, g + 42, 27, 84, g + 42, 86, 'polished_blackstone_bricks', 'solid'); [b.box(x, g + 41, 27, x + 1, g + 41, 86, 'gold_block', 'empty') for x in (24, 40, 55, 71)]
    b.cyl(c, 60, 14, g - 1, g - 1, 'gold_block', 13); b.cyl(c, 60, 6, g - 1, g - 1, 'gold_block'); stage(b, c, 62, g, 'gilded_blackstone'); sp(b, (34, g, 34), (62, g, 34), (40, g, 76), (58, g, 76), (16, g, 54), (80, g, 54)); ch(b, (14, g, 84, 'e'), (82, g, 84, 'w'), (38, g, 48, 'e'), (58, g, 48, 'w'), (36, g, 66, 'e'), (60, g, 66, 'w')); b.start = (c, g, 3); return b

def ash_train():
    b = begin('ash_train', 69, 66, 125, 14); g = 14; c = 34; K = [('polished_blackstone_bricks', 3), ('blackstone', 2), ('basalt', 1)]; I = [('polished_deepslate', 4), ('deepslate_tiles', 2)]; CU = 'waxed_copper_block'
    b.box(8, g - 5, 2, 60, g - 1, 122, K); b.clear(3, 0, 65, 124); road(b, c - 6, c + 6, 4, K)
    [b.box(c - 15, g - 1, z, c + 15, g - 1, z + 1, 'crimson_planks') for z in range(4, 122, 5)]; [b.box(c + s * 11 - 1, g, 2, c + s * 11, g, 121, 'iron_block') for s in (-1, 1)]
    f = g + 5  # suelo de los vagones
    # tres vagones: ventanas encendidas, corredor continuo
    for z0, z1 in ((8, 34), (38, 64)):
        b.box(c - 11, f - 2, z0, c + 11, f - 1, z1, I); b.box(c - 11, f, z0, c + 11, f + 14, z1, [('red_nether_bricks', 3), ('crimson_planks', 1)]); b.box(c - 9, f, z0 + 2, c + 9, f + 12, z1 - 2, AIR); b.box(c - 9, f - 1, z0 + 1, c + 9, f - 1, z1 - 1, 'crimson_planks'); [b.box(c - 11 + k, f + 15 + k // 2, z0, c + 11 - k, f + 15 + k // 2, z1, I) for k in range(8)]; [b.box(c + s * 11, f + 4, z, c + s * 11, f + 9, z + 3, 'orange_stained_glass') for s in (-1, 1) for z in range(z0 + 4, z1 - 4, 6)]; b.box(c - 11, f + 13, z0, c + 11, f + 13, z1, 'gold_block', 'solid'); b.box(c - 9, f + 13, z0 + 2, c + 9, f + 13, z1 - 2, AIR)
        [b.set((((b.Z - z) ** 2 + (b.Y - g - 2) ** 2) <= 12) & (np.abs(np.abs(b.X - c) - 11) <= 1), I) for z in (z0 + 5, z1 - 5)]; [b.box(c + s * 8, f, z, c + s * 8, f + 1, z + 1, 'red_wool') for s in (-1, 1) for z in range(z0 + 5, z1 - 4, 5)]; [b.put(c, f + 12, z, 'soul_lantern[hanging=true]') for z in range(z0 + 5, z1 - 2, 6)]
    b.box(c - 4, f - 2, 34, c + 4, f - 1, 72, I); [b.box(c + s * 5, f, 34, c + s * 5, f + 1, 38, 'iron_bars') for s in (-1, 1)]
    for z in (8, 9, 33, 34, 32, 38, 39, 40, 63, 64, 62): b.box(c - 3, f, z, c + 3, f + 6, z, AIR)
    b.stair(c - 3, c + 3, g, 3, 's', 5, 'polished_blackstone_brick_stairs', 'polished_blackstone_bricks', 5)
    # caldera: sala del jefe dentro de la locomotora
    cy = f + 12; tube = np.sqrt((b.X - c) ** 2 + (b.Y - cy) ** 2); b.set((tube <= 19) & (b.Z >= 68) & (b.Z <= 112), I); b.set((tube <= 16.5) & (b.Z >= 71) & (b.Z <= 109), AIR); b.set((tube <= 20) & (tube > 16.5) & np.isin(b.Z, (70, 82, 94, 106)), 'gold_block'); b.box(c - 14, f - 1, 71, c + 14, f - 1, 109, [('polished_blackstone', 3), ('magma_block', 1)]); b.set((tube <= 16.5) & (b.Y < f - 1) & (b.Z >= 71) & (b.Z <= 109), K); b.box(c - 3, f, 64, c + 3, f + 6, 72, AIR); b.box(c - 5, f - 2, 64, c + 5, f - 1, 72, I)
    b.set((tube <= 12) & (b.Z >= 108) & (b.Z <= 110), 'magma_block'); b.set((tube <= 14) & (tube > 12) & (b.Z >= 107) & (b.Z <= 110), 'gold_block')
    # frente: cara-calavera, quitapiedras, chimenea y humo
    b.set((tube <= 17) & (b.Z >= 113) & (b.Z <= 115), 'bone_block'); [ball(b, c + s * 7, cy + 4, 116, 4, 'black_concrete') or ball(b, c + s * 7, cy + 4, 117, 2, 'shroomlight') for s in (-1, 1)]; [b.box(x, cy - 12, 116, x + 1, cy - 6, 116, 'black_concrete') for x in range(c - 8, c + 9, 3)]; [b.box(c - 14 + k, g, 114 + k, c + 14 - k, g + 7 - k, 114 + k, 'iron_block') for k in range(7)]
    b.cyl(c, 102, 5, cy + 18, cy + 30, I); b.cyl(c, 102, 7, cy + 28, cy + 31, 'gold_block'); b.cyl(c, 102, 3, cy + 26, cy + 31, 'magma_block') if 1 else 0; [ball(b, c + 3 * sin(k), min(61, cy + 32 + k * 1.0), 98 - k * 9, 4 + k * .5, [('gray_wool', 2), ('black_wool', 1), ('light_gray_wool', 1)], 'empty') for k in range(9)]
    for s in (-1, 1): [b.set((((b.Z - z) ** 2 + (b.Y - g - 9) ** 2) <= 90) & (((b.Z - z) ** 2 + (b.Y - g - 9) ** 2) > 55) & (np.abs(b.X - c - s * 20) <= 1), 'red_nether_bricks') for z in (78, 100)]; [line(b, (c + s * 20, g + 9, z), (c + s * 20, g + 9 + 9 * sin(a), z + 9 * cos(a)), .6, 'iron_block') for z in (78, 100) for a in np.arange(0, TAU, TAU / 8)]; b.box(c + s * 22 - 0, g + 5, 76, c + s * 22, g + 7, 102, 'iron_block')
    stage(b, c, 94, f, 'polished_blackstone'); sp(b, (c + 6, f, 16), (c - 6, f, 27), (c + 6, f, 46), (c - 6, f, 57), (c - 10, f, 78), (c + 10, f, 78)); ch(b, (c - 8, f, 30, 'e'), (c + 8, f, 60, 'w'), (c - 9, f, 105, 'n'), (c + 9, f, 105, 'n')); b.start = (c, g, 1); return b

def titan_gate():
    b = begin('titan_gate', 109, 104, 97, 22); g = 22; c = 54; O = [('obsidian', 4), ('crying_obsidian', 1), ('polished_blackstone', 2)]; S = [('deepslate_bricks', 3), ('deepslate_tiles', 2), ('polished_deepslate', 1)]; V = [('purple_stained_glass', 2), ('blue_stained_glass', 2), ('magenta_stained_glass', 1)]
    b.box(3, g - 4, 8, 105, g - 1, 92, S); b.clear(0, 0, 108, 96); road(b, c - 6, c + 6, 10, S)
    # portal de 60 metros con la esquina arrancada
    zq = 58; b.box(c - 38, g - 3, zq - 5, c + 38, g + 74, zq + 5, O); b.box(c - 28, g + 6, zq - 6, c + 28, g + 64, zq + 6, AIR); [b.box(c + s * 38 - 2, g + y, zq - 6, c + s * 38 + 2, g + y + 2, zq + 6, 'gold_block') for s in (-1, 1) for y in range(6, 70, 12)]
    w = (b.X >= c - 28) & (b.X <= c + 28) & (b.Y >= g + 6) & (b.Y <= g + 64) & (b.Z == zq); d = np.sqrt((b.X - c - 24) ** 2 + (b.Y - g - 62) ** 2) + 3 * np.sin(b.X * 1.1 + b.Y) + 2 * np.sin(b.Y * 1.7); b.set(w & (d > 26) & (np.sin(b.X * .5 + b.Y * .3) + np.sin(b.Y * .4 - b.X * .2) > -.7), V); b.set((d < 22) & (np.abs(b.Z - zq) <= 7) & (b.Y >= g + 30), AIR, 'solid')
    [ball(b, c + 18 + i * 9 % 32, g + 46 + i * 11 % 34, zq - 8 + i * 5 % 17, 1.5 + i % 3, O) for i in range(14)]
    # manos de titan que abren el umbral
    for s in (-1, 1):
        for k in range(4): curve(b, lambda u: (c + s * (31 - 9 * sin(u * 2.6)), g + 20 + k * 7, zq + 8 - 16 * u), 30, 2.7, [('light_blue_terracotta', 3), ('cyan_terracotta', 2)])
        b.ell(c + s * 32, g + 31, zq + 10, 6, 16, 5, [('light_blue_terracotta', 3), ('cyan_terracotta', 2)])
    ball(b, c, g + 36, zq + 2, 9, 'black_concrete'); b.set((((b.X - c) / 8.) ** 2 + ((b.Y - g - 36) / 5.) ** 2 <= 1) & (b.Z == zq - 7), 'sea_lantern') if 1 else None; b.set((((b.X - c) / 2.) ** 2 + ((b.Y - g - 36) / 4.5) ** 2 <= 1) & (b.Z == zq - 8), 'black_concrete')
    # avenida de puertas rotas
    for z in (18, 32):
        for s in (-1, 1): x = c + s * 24; b.box(x - 6, g, z - 1, x + 6, g + 20, z + 1, O); b.box(x - 4, g, z - 1, x + 4, g + 16, z + 1, AIR); b.box(x - 4, g + 9, z, x + 4, g + 16, z, V)
    b.box(c - 28, g, zq - 4, c + 28, g + 5, zq + 4, O); b.stair(c - 6, c + 6, g, zq - 11, 's', 6, 'polished_blackstone_brick_stairs', O, 5) if 0 else [b.box(c - 6, g, zq - 11 + i, c + 6, g + i, zq - 11 + i, 'polished_blackstone') or b.box(c - 6, g + i, zq - 11 + i, c + 6, g + i, zq - 11 + i, 'polished_blackstone_stairs[facing=south]') for i in range(6)]
    # umbral inferior: donde aterrizo lo que salio
    below(b, c, zq, 34, 19, S, [('polished_blackstone', 3), ('obsidian', 1)], False); [b.box(c - 22 + i * 11 - 4, 2, 90, c - 22 + i * 11 + 4, 16, 91, O) or b.box(c - 22 + i * 11 - 3, 3, 90, c - 22 + i * 11 + 3, 14, 90, V) for i in range(5)]; pillars(b, (c - 24, c + 24), range(30, 88, 11), 2, 18, 'polished_deepslate', O, 'soul_lantern'); [b.put(c + x, 1, z, 'sea_lantern') for x in (-14, 0, 14) for z in (50, 66, 82) if x or z != 82]
    b.stair(c - 5, c + 5, 2, 44, 'n', g - 2, 'deepslate_brick_stairs', 'deepslate_bricks', 5); stage(b, c, 74, 2, O); sp(b, (c - 24, g, 40), (c + 24, g, 40), (c - 40, g, 80), (c + 40, g, 80), (c - 20, 2, 52), (c + 20, 2, 52)); ch(b, (c - 12, g, 84, 'n'), (c + 12, g, 84, 'n'), (c - 29, 2, 82, 'e'), (c + 29, 2, 82, 'w')); b.start = (c, g, 3); return b

def island(b, cx, cz, r, d, mat, top, seed=0):
    R, A = polar_(b, cx, cz); w = r * (1 + .07 * np.sin(A * 5 + seed) + .05 * np.sin(A * 9 + seed * 2)); b.set((R <= w) & (b.Y < b.g) & (b.Y >= b.g - 2 - d * np.clip(1 - R / w, 0, 1) ** .7), mat); b.set((R <= w - 1) & (b.Y == b.g - 1), top)

def nebula_nest():
    b = begin('nebula_nest', 109, 108, 109, 40); g = 40; c = 54; CL = [('pink_stained_glass', 3), ('magenta_stained_glass', 3), ('purple_stained_glass', 2), ('light_blue_stained_glass', 1)]; E = [('end_stone', 4), ('amethyst_block', 1)]; P = [('purpur_block', 3), ('purpur_pillar', 1)]
    island(b, c, c, 40, 34, E, [('end_stone_bricks', 3), ('amethyst_block', 1)]); b.box(c - 5, g - 2, 0, c + 5, g - 1, 20, P); b.clearc(c, c, 42)
    # nido trenzado con ramas de purpura
    for i in range(46): a = i * .611; r = 27 + 3 * sin(i * 2.1); h = 5 + i * 3 % 12; line(b, (c + cos(a) * r, g + h * .4, c + sin(a) * r), (c + cos(a + .8) * (r + 2), g + h, c + sin(a + .8) * (r + 2)), 1.7, P)
    b.box(c - 6, g, 0, c + 6, g + 12, c - 18, AIR)
    # nebulosa: nubes de cristal en brazos espirales alrededor de una estrella recien nacida
    for arm in range(3):
        for i in range(60): u = i / 59; a = arm * TAU / 3 + u * 4.2; r = 10 + 40 * u; ball(b, c + cos(a) * r, g + 40 + 10 * sin(u * 5 + arm) + 4 * u, c + sin(a) * r, 3.4 - 1.6 * u + sin(i * 1.9), CL, 'empty')
    ball(b, c, g + 40, c, 6.5, [('pearlescent_froglight', 3), ('ochre_froglight', 1)]); torus(b, c, g + 40, c, 11, .8, 'end_rod' if 0 else 'pearlescent_froglight')
    [ball(b, c + cos(i * 2.4) * (14 + i % 5 * 8), g + 18 + i * 7 % 44, c + sin(i * 2.4) * (14 + i % 5 * 8), .5, 'sea_lantern', 'empty') for i in range(40)]
    # huevos-estrella
    for i in range(7): x, z = pol(c, c, 18, i * TAU / 7 + .3); b.ell(x, g + 3, z, 3, 4.5, 3, [('magenta_stained_glass', 2), ('pink_stained_glass', 1)]) if abs(x - c) > 7 or z > c else None; ball(b, x, g + 3, z, 1.5, 'pearlescent_froglight') if abs(x - c) > 7 or z > c else None
    [b.put(*(lambda q: (q[0], g - 1, q[1]))(pol(c, c, 11, i * TAU / 8)), 'pearlescent_froglight') for i in range(8)]; stage(b, c, c + 4, g, 'amethyst_block'); sp(b, (c - 22, g, c - 8), (c + 22, g, c - 8), (c - 13, g, c + 20), (c + 13, g, c + 20), (c, g, c - 16)); ch(b, (c - 23, g, c + 4, 'e'), (c + 23, g, c + 4, 'w'), (c - 3, g, c + 22, 'n'), (c + 3, g, c + 22, 'n')); b.start = (c, g, 3); return b

def impossible_stair():
    b = begin('impossible_stair', 107, 112, 107, 26); g = 26; c = 53; W = [('smooth_quartz', 1)]; Q = [('quartz_bricks', 3), ('smooth_quartz', 1)]; K = 'black_concrete'
    b.box(c - 32, g - 3, c - 32, c + 32, g - 1, c + 32, Q); b.box(c - 5, g - 2, 0, c + 5, g - 1, 24, W); b.clear(c - 34, 0, c + 34, c + 34)
    for x in range(-30, 31, 10):
        for z in range(-30, 31, 10): b.box(c + x, g - 1, c + z, c + x + 4, g - 1, c + z + 4, K) if (x + z) // 10 % 2 else None
    for i in range(12): b.box(c - 30 + i * 2, g - 4 - i, c - 30 + i * 2, c + 30 - i * 2, g - 4 - i, c + 30 - i * 2, Q); b.box(c - 29 + i * 2, g - 4 - i, c - 29 + i * 2, c + 29 - i * 2, g - 4 - i, c + 29 - i * 2, K) if i % 2 else None
    # escalera de penrose: anillo cuadrado que asciende y vuelve a empezar
    def ringstair(cy, r, w, pitch, turns=1, flip=False):
        n = 0; y = cy
        for t in range(turns):
            for side in range(4):
                for k in range(-r, r - 1):
                    x, z = {0: (k, -r), 1: (r, k), 2: (-k, r), 3: (-r, -k)}[side]; yy = int(round(y)); o = {0: (0, 1), 1: (-1, 0), 2: (0, -1), 3: (1, 0)}[side]
                    for q in range(w): b.box(c + x + o[0] * q, yy - 3, c + z + o[1] * q, c + x + o[0] * q, yy, c + z + o[1] * q, W if n % 2 else Q); b.put(c + x + o[0] * (w - 1), yy, c + z + o[1] * (w - 1), K)
                    y += pitch; n += 1
        return y
    ringstair(g + 44, 40, 5, .12); ringstair(g + 30, 30, 5, .2); 
    # cubos de escher flotando con escaleras en todas las caras
    for i in range(6):
        a = i * 1.047 + .5; x, y, z = round(c + cos(a) * 42), g + 14 + i * 13 % 50, round(c + sin(a) * 42); r = 5
        b.box(x - r, y - r, z - r, x + r, y + r, z + r, Q); [b.box(x - r - 1, y + d1 * r - 0, z + d2 * r, x + r + 1, y + d1 * r, z + d2 * r, K) for d1 in (-1, 1) for d2 in (-1, 1)]; b.box(x - 2, y - 3, z - r, x + 2, y + 3, z + r, AIR); b.box(x - r, y - 3, z - 2, x + r, y + 3, z + 2, AIR); ball(b, x, y, z, 1.6, 'sea_lantern')
    # torre central: escalones reales hasta el altar flotante
    b.cyl(c, c, 13, g, g + 26, W) if 0 else None
    top = g + 26; b.box(c - 16, top - 3, c - 8, c + 16, top - 1, c + 22, Q); b.box(c - 14, top - 1, c - 6, c + 14, top - 1, c + 20, W); [b.box(c + x, top - 1, c + z, c + x + 2, top - 1, c + z + 2, K) for x in range(-14, 13, 6) for z in range(-6, 19, 6)]
    for i in range(13): b.box(c - 3, g, c - 23 + i, c + 3, g + i, c - 23 + i, Q); b.box(c - 3, g + i, c - 23 + i, c + 3, g + i, c - 23 + i, 'smooth_quartz_stairs[facing=south]')
    b.box(c - 3, g, c - 10, c + 24, g + 12, c - 4, AIR) if 0 else None; b.box(c - 3, g + 9, c - 10, c + 24, g + 12, c - 5, Q)
    for i in range(13): x = c + 24 - i; b.box(x, g + 13, c - 10, x, g + 13 + i, c - 5, 'smooth_quartz') if 0 else None
    b.box(c + 19, g + 9, c - 10, c + 24, g + 12, c + 4, Q)
    for i in range(13): z = c + 4 + i; b.box(c + 19, g + 10 + i, z, c + 24, g + 13 + i, z, Q); b.box(c + 19, g + 13 + i, z, c + 24, g + 13 + i, z, 'smooth_quartz_stairs[facing=south]'); b.box(c + 19, g + 14 + i, z, c + 24, g + 19 + i, z, AIR)
    b.box(c + 14, top - 3, c + 17, c + 24, top - 1, c + 22, Q); b.box(c - 16, top, c - 8, c + 24, top + 9, c + 22, AIR); [b.box(c + sx * 15, g, c + z, c + sx * 15 + 1, top - 3, c + z + 1, K) for sx in (-1, 1) for z in (-7, 20)]
    [b.box(c + sx * 15, top, c + z, c + sx * 15, top + 14, c + z, Q) or ball(b, c + sx * 15, top + 16, c + z, 1.7, 'sea_lantern') for sx in (-1,) for z in (-7, 21)]
    stage(b, c, c + 9, top, 'smooth_quartz'); sp(b, (c - 20, g, c - 6), (c + 26, g, c - 20), (c - 20, g, c + 16), (c - 11, top, c), (c + 9, top, c - 3)); ch(b, (c - 26, g, c + 28, 'e'), (c + 10, g, c + 28, 'n'), (c - 3, top, c + 20, 'n'), (c + 3, top, c + 20, 'n')); b.start = (c, g, 3); return b

def memory_palace():
    b = begin('memory_palace', 109, 104, 117, 30); g = 30; c = 54; W = [('calcite', 3), ('smooth_quartz', 2), ('white_concrete', 1)]; P = [('purpur_block', 3), ('light_gray_concrete', 1)]; GL = [('magenta_stained_glass', 1), ('white_stained_glass', 3)]; M = 'light_gray_concrete'
    island(b, c, 62, 50, 27, [('end_stone', 4), ('calcite', 1)], W, 1); b.box(c - 5, g - 2, 0, c + 5, g - 1, 22, W); b.clearc(c, 62, 52)
    # fachada: rostro de reina sin facciones
    zf = 30; b.box(c - 30, g, zf, c + 30, g + 34, 96, W); b.box(c - 27, g, zf + 3, c + 27, g + 32, 93, AIR)
    b.ell(c, g + 40, zf + 4, 19, 27, 12, W); b.set((((b.X - c) / 14.) ** 2 + ((b.Y - g - 40) / 21.) ** 2 <= 1) & (b.Z < zf - 5) & (b.Z > zf - 9), 'white_concrete', 'solid'); [b.set((((b.X - c - s * 7) / 4.2) ** 2 + ((b.Y - g - 44) / 1.6) ** 2 <= 1) & (b.Z < zf) & (b.Z > zf - 10), 'magenta_stained_glass' if 0 else M, 'solid') for s in (-1, 1)]
    # una grieta en lugar de boca, abierta como puerta; corona
    b.arch(c, 5, g, 9, 0 + 14, zf + 6); b.box(c - 5, g, 16, c + 5, g + 12, zf + 6, AIR); [line(b, (c + 2 * sin(k * 2), g + 14 + k * 5, zf - 8), (c + 2 * sin(k * 2 + 2), g + 19 + k * 5, zf - 8), 1, 'black_concrete') for k in range(6)]; [b.cone(c + x, zf + 4, 2.4, g + 62 - abs(x) * .5, 14 - abs(x) * .3, 'gold_block') for x in range(-15, 16, 5)]
    [curve(b, lambda u: (c + s * (17 + 10 * sin(u * 2)), g + 52 - 46 * u, zf + 6 + 3 * sin(u * 9)), 60, 2.6, [('light_gray_wool', 2), ('white_wool', 3)]) for s in (-1, 1)]
    # muros: rostros coleccionados en hornacinas; sobre la azotea, la melena de la reina
    for s in (-1, 1):
        xw = c + s * 30; b.box(min(xw, xw + s), g + 33, zf, max(xw, xw + s), g + 35, 96, P)
        for k, z in enumerate((36, 53, 62, 71, 90)):
            d = ((b.Z - z) / (4.6 if k in (0, 4) else 4.)) ** 2 + ((b.Y - g - 19) / 9.) ** 2; o = (b.X - c) * s; b.set((d <= 1.35) & (o >= 30) & (o <= 30.5), 'purpur_block', 'solid'); b.set((d <= 1) & (o >= 29) & (o <= 31), 'white_concrete')
            b.set((np.abs(np.abs(b.Z - z) - 2) <= .6) & (np.abs(b.Y - g - 21 - (k % 2)) <= .6) & (o >= 31) & (o < 32), 'black_concrete', 'solid'); md = [lambda t: g + 14 + t * t * .4, lambda t: g + 16 - t * t * .4, lambda t: g + 15][k % 3]; [b.put(round(xw + s), round(md(t)), z + t, 'black_concrete') for t in (-2, -1, 0, 1, 2)]
            [b.box(round(xw + s), g + 10 + q, z - 2, round(xw + s), g + 19 - q, z - 2, 'light_blue_concrete') for q in (0,) if k % 3 == 1]
        for z in (31, 45, 57, 67, 81, 95): b.box(min(xw, xw + s * 2), g, z - 1, max(xw, xw + s * 2), g + 36, z, 'quartz_pillar[axis=y]'); b.cone(xw + s, z, 2, g + 37, 5, P)
        for k in range(8):
            q = k / 7.; curve(b, lambda u: (c + s * (2 + 15 * q + (12 - 4 * q) * sin(u * 1.6) * (.3 + .7 * q) + 1.6 * sin(u * 11 + k)), g + 65 - 6 * q - (27 - 3 * q) * min(1, u * 1.25) ** .8 + 1.5 * sin(u * 9 + k * 2), zf + 7 + 60 * u), 110, lambda u: 2.7 - 1.3 * u, [[('light_gray_wool', 2), ('white_wool', 3)], [('purpur_block', 3), ('magenta_terracotta', 1)], [('white_wool', 3), ('pink_wool', 1)]][k % 3])
    [(b.box(c + x - 3, g + y, z, c + x + 3, g + y + 8, z, 'gold_block'), b.box(c + x - 2, g + y + 1, z, c + x + 2, g + y + 7, z, 'magenta_stained_glass')) for x, y, z in ((-19, 48, 88), (16, 53, 80), (3, 58, 95), (-7, 50, 74), (23, 46, 93))]
    # cupulas-espejo laterales
    for s in (-1, 1): [(b.cyl(c + s * 36, z, 6, g - 1, g + 24, W), b.cyl(c + s * 36, z, 4, g, g + 23, AIR), b.ell(c + s * 36, g + 25, z, 7, 9, 7, P, 1.5, g + 25)) for z in (44, 80)]; [b.box(min(c + s * 26, c + s * 34), g, z - 2, max(c + s * 26, c + s * 34), g + 5, z + 2, AIR) for z in (44, 80)]; [b.box(min(c + s * 26, c + s * 34), g - 1, z - 2, max(c + s * 26, c + s * 34), g - 1, z + 2, W) for z in (44, 80)]
    # galeria de retratos vacios
    for z in range(38, 92, 9): [b.box(c + s * 27, g + 8, z, c + s * 27, g + 18, z + 5, 'gold_block') or b.box(c + s * 27, g + 9, z + 1, c + s * 27, g + 17, z + 4, 'white_concrete' if z % 2 else 'black_concrete') for s in (-1, 1)]
    pillars(b, (c - 17, c + 17), range(38, 90, 10), g, g + 31, 'quartz_pillar[axis=y]', W, 'soul_lantern'); b.box(c - 27, g - 1, 33, c + 27, g - 1, 93, P); b.box(c - 4, g - 1, 16, c + 4, g - 1, 92, 'white_concrete')
    b.set((np.abs(b.X - c) <= 12) & (b.Z >= 44) & (b.Z <= 82) & (b.Y == g + 34), GL, 'solid'); [b.box(c - 12, g + 32, z, c + 12, g + 33, z, 'gold_block') for z in (44, 57, 70, 82)]
    [ball(b, c + (i * 13 % 37) - 18, g + 22 + i % 4 * 2, 40 + i * 7 % 48, 1.6, 'white_concrete') or b.put(c + (i * 13 % 37) - 18, g + 22 + i % 4 * 2, 38 + i * 7 % 48, 'pearlescent_froglight') for i in range(12)]
    b.cyl(c, 82, 9, g - 1, g - 1, 'gold_block', 8); stage(b, c, 83, g, 'smooth_quartz'); sp(b, (c - 36, g, 44), (c + 36, g, 44), (c - 22, g, 60), (c + 22, g, 60), (c - 11, g, 74), (c + 11, g, 74)); ch(b, (c - 36, g, 80, 'e'), (c + 36, g, 80, 'w'), (c - 6, g, 91, 'n'), (c + 6, g, 91, 'n')); b.start = (c, g, 3); return b

def chess_board():
    b = begin('chess_board', 113, 78, 113, 22); g = 22; c = 56; K = [('polished_blackstone', 3), ('black_concrete', 1)]; W = [('smooth_quartz', 3), ('white_concrete', 1)]; s = 13
    b.box(1, g - 4, 1, 111, g - 1, 111, [('dark_oak_planks', 3), ('dark_oak_wood', 1)]); b.clear(0, 0, 112, 112); b.box(3, g - 1, 3, 109, g - 1, 109, 'gold_block')
    for i in range(8):
        for j in range(8): b.box(4 + i * s, g - 1, 4 + j * s, 4 + i * s + s - 1, g - 1, 4 + j * s + s - 1, K if (i + j) % 2 else W)
    ce = lambda i, j: (4 + i * s + 6, 4 + j * s + 6)
    def lathe(x, z, prof, m, y0=g):
        for y, r in enumerate(prof): b.cyl(x, z, r, y0 + y, y0 + y, m)
    base = [5, 5, 4, 3.2, 3.6, 2.6, 2.2, 2, 2, 1.8]
    def pawn(i, j, m): x, z = ce(i, j); lathe(x, z, base + [1.8, 3, 1.6], m); ball(b, x, g + 15, z, 3.2, m)
    def rook(i, j, m): x, z = ce(i, j); lathe(x, z, base + [2.4] * 8 + [3.4, 3.8, 3.8], m); [b.cyl(*(lambda q: q)(pol(x, z, 3, k * TAU / 6)), .8, g + 21, g + 22, m) for k in range(6)]
    def bishop(i, j, m): x, z = ce(i, j); lathe(x, z, base + [1.8] * 8 + [3.2, 1.8], m); b.ell(x, g + 23, z, 2.8, 5, 2.8, m); ball(b, x, g + 29, z, 1, 'gold_block')
    def knight(i, j, m, d): x, z = ce(i, j); lathe(x, z, base, m); curve(b, lambda u: (x, g + 9 + 12 * u, z + d * (-1 + 4 * u * u)), 20, lambda u: 3 - .8 * u, m); line(b, (x, g + 20, z + d * 2), (x, g + 17, z + d * 7), 2, m); [b.box(x + q, g + 23, z + d, x + q, g + 25, z + d, m) for q in (-1, 1)]
    def queen(i, j, m): x, z = ce(i, j); lathe(x, z, base + [2.2 - k * .05 for k in range(14)] + [3.6, 2, 2.4, 3, 3.6, 4], m); [b.cone(*pol(x, z, 3.2, k * TAU / 6), 1, g + 30, 3, 'gold_block') for k in range(6)]
    # partida abandonada: piezas en pie, un rey negro inmenso y piezas caidas
    [pawn(i, j, W) for i, j in ((0, 1), (1, 1), (6, 1), (7, 2), (2, 3))]; [pawn(i, j, K) for i, j in ((0, 6), (1, 5), (5, 4), (7, 6), (6, 5))]; rook(0, 0, W); rook(7, 0, W); knight(1, 0, W, 1); bishop(5, 1, W); queen(2, 1, W) if 0 else queen(1, 3, W); rook(0, 7, K); rook(7, 7, K); bishop(2, 7, K); knight(6, 7, K, -1); queen(7, 4, K)
    x, z = ce(5, 3); [b.set((b.X - x + 0) ** 2 + (b.Z - z) ** 2 * 0 < -1, W)]; line(b, (x - 5, g + 3, z + 6), (x + 6, g + 3, z - 4), 2.4, W); ball(b, x + 8, g + 3, z - 6, 3, W)
    # rey negro: torre hueca con sala del trono a sus pies
    kx, kz = c, 4 + 6 * s + 6; prof = [12, 12, 11, 11, 10] + [9 - k * .16 for k in range(24)] + [10, 11, 8, 8, 8.5, 9, 9.5, 10, 10.5, 11]; lathe(kx, kz, prof, K); b.box(kx - 2, g + 39, kz - 1, kx + 2, g + 51, kz + 1, 'gold_block'); b.box(kx - 6, g + 44, kz - 1, kx + 6, g + 47, kz + 1, 'gold_block'); torus(b, kx, g + 30, kz, 10.6, .8, 'gold_block'); torus(b, kx, g + 5, kz, 10.6, .8, 'gold_block')
    # cripta de las piezas perdidas
    below(b, c, c + 4, 38, 18, K, 'polished_blackstone', False); [b.box(c - 36 + i * 9, 1, c - 32 + j * 9, c - 28 + i * 9, 1, c - 24 + j * 9, W) for i in range(8) for j in range(8) if (i + j) % 2]; [b.box(c + q * 30 - 2, 2, zz - 2, c + q * 30 + 2, 17, zz + 2, W if (zz // 9) % 2 else K) for q in (-1, 1) for zz in range(c - 24, c + 38, 14)]; [b.put(c + q * 27, 9, zz, 'sea_lantern') for q in (-1, 1) for zz in range(c - 24, c + 38, 14)]
    b.stair(c - 4, c + 4, 2, c - 6, 'n', g - 2, 'polished_blackstone_stairs', 'polished_blackstone', 5); stage(b, c, c + 22, 2, 'gold_block'); q = [ce(i, j) for i, j in ((2, 0), (6, 2), (0, 4), (6, 6))]
    sp(b, *[(x, g, z) for x, z in q], (c - 20, 2, c + 4), (c + 20, 2, c + 4)); ch(b, (ce(2, 5)[0], g, ce(2, 5)[1], 'n'), (ce(5, 6)[0], g, ce(5, 6)[1], 'n'), (c - 5, 2, c + 40, 'n'), (c + 5, 2, c + 40, 'n')); b.start = (c, g, 1); return b

def sculk_heart():
    b = begin('sculk_heart', 101, 86, 101, 26); g = 26; c = 50; SK = [('sculk', 6), ('cobbled_deepslate', 1)]; D_ = [('deepslate_tiles', 3), ('cracked_deepslate_tiles', 1), ('polished_deepslate', 1)]; CY = [('cyan_stained_glass', 2), ('light_blue_stained_glass', 1)]
    pad(b, c, c, 47, [('sculk', 3), ('cobbled_deepslate', 2), ('tuff', 1)], 5); road(b, c - 5, c + 5, 8, D_); R, A = polar_(b, c, c)
    # corazon colosal: dos auriculas, ventriculo, arterias
    b.set((((b.X - c) / 24.) ** 2 + ((b.Y - g - 28) / 27.) ** 2 + ((b.Z - c - 4) / 20.) ** 2 <= 1) & (b.Y >= g), [('sculk', 3), ('cyan_terracotta', 1), ('warped_wart_block', 1)]); [b.ell(c + s * 13, g + 46, c + 4, 15, 14, 14, [('sculk', 2), ('warped_wart_block', 2)]) for s in (-1, 1)]; b.set((np.abs(b.X - c - 4 * np.sin(b.Y * .15)) < 1.6) & (R < 34) & (b.Y >= g + 6) & (b.Y < g + 62), CY, 'solid')
    [curve(b, f, 60, lambda u: 5 - 1.6 * u, SK) for f in (lambda u: (c - 6 - 20 * sin(u * 2.4), g + 52 + 7 * u + 0, c + 4 + 14 * u) if 0 else (c - 8 - 26 * u * u, g + 54 + 4 * sin(u * 3), c + 4), lambda u: (c + 8 + 26 * u * u, g + 54 + 4 * sin(u * 3), c + 4), lambda u: (c, g + 52 + 6 * sin(u * 2), c + 8 + 24 * u))]
    for i in range(12):
        a = i * TAU / 12 + .26; 
        if abs(cos(a)) < .3 and sin(a) < 0: continue
        curve(b, lambda u: (c + cos(a + .4 * sin(u * 5)) * (16 + 30 * u), g + 20 * (1 - u) ** 2 - 1, c + 3 + sin(a + .4 * sin(u * 5)) * (14 + 30 * u)), 80, lambda u: 3 - 2 * u, SK); [ball(b, c + cos(a + .4 * sin(u * 5)) * (16 + 30 * u), g + 21 * (1 - u) ** 2 + 1, c + 3 + sin(a + .4 * sin(u * 5)) * (14 + 30 * u), .8, 'sea_lantern') for u in (.3, .55, .8)]
    b.ell(c, g + 26, c + 4, 20, 24, 16, AIR, None, g); b.box(c - 5, g, 0, c + 5, g + 9, c - 8, AIR); b.set((((b.X - c) / 20.) ** 2 + ((b.Z - c - 4) / 16.) ** 2 <= 1) & (b.Y == g - 1), D_)
    # ventriculo inferior con el nodulo palpitante y costillas de reforzada
    below(b, c, c, 38, 21, SK, [('sculk', 4), ('polished_deepslate', 1)]); [curve(b, lambda u: (c + cos(a) * 35 * cos(u * 1.4), 2 + 18 * sin(u * 1.5), c + sin(a) * 35 * cos(u * 1.4)), 60, 1.2, 'reinforced_deepslate' if 0 else 'polished_deepslate') for a in np.arange(.2, TAU, TAU / 14) if not (abs(cos(a)) < .35 and sin(a) < .2)]; [b.put(*(lambda q: (q[0], 1, q[1]))(pol(c, c, 8 + i % 4 * 7, i * 2.4)), 'sea_lantern') for i in range(26)]; ball(b, c, 18, c + 14, 6, CY); ball(b, c, 18, c + 14, 4, 'sea_lantern')
    down(b, c - 3, c + 3, c + 10, 'deepslate_tile_stairs', 'deepslate_tiles'); stage(b, c, c + 20, 2, 'polished_deepslate'); sp(b, (c - 13, g, c + 6), (c + 13, g, c + 6), (c - 22, 2, c - 4), (c + 22, 2, c - 4), (c - 17, 2, c + 20), (c + 17, 2, c + 20)); ch(b, (c - 6, g, c + 15, 'n'), (c + 6, g, c + 15, 'n'), (c - 5, 2, c + 32, 'n'), (c + 5, 2, c + 32, 'n')); b.start = (c, g, 3); return b

def last_minute():
    b = begin('last_minute', 107, 112, 107, 22); g = 22; c = 53; S = [('smooth_sandstone', 2), ('end_stone_bricks', 2), ('calcite', 1), ('cut_sandstone', 1)]; G = 'gold_block'; K = 'black_concrete'; R, A = polar_(b, c, c)
    pad(b, c, c, 50, [('gravel', 2), ('coarse_dirt', 2), ('sandstone', 1)], 4); road(b, c - 5, c + 5, 24, S)
    # torre del reloj cortada en rodajas que flotan, desplazadas: congelada mientras cae
    y = g
    for k, (h, dx, dz, tw) in enumerate(((18, 0, 0, 0), (12, 2, -1, 0), (11, 6, -2, 0), (12, 12, -3, 0), (11, 19, -5, 0))):
        r = 15 - k; X, Z = c + dx, c + 6 + dz; gap = 0 if k == 0 else 2 + k * 2; y0 = y + gap; b.box(X - r, y0, Z - r, X + r, y0 + h, Z + r, S); b.box(X - r + 2, y0 + (0 if k == 0 else 1), Z - r + 2, X + r - 2, y0 + h - 1, Z + r - 2, AIR); [b.box(X - r - 1, yy, Z - r - 1, X + r + 1, yy, Z + r + 1, G) or b.box(X - r + 2, yy, Z - r + 2, X + r - 2, yy, Z + r - 2, AIR) for yy in (y0 + h,)]
        [ball(b, X + (i * 7 % (2 * r)) - r, y0 - 1 - i % (gap + 1), Z + (i * 11 % (2 * r)) - r, .6 + i % 3 * .6, S, 'empty') for i in range(16 if k else 0)]
        if k == 3: [b.set((np.sqrt((b.X - X) ** 2 + (b.Y - y0 - 6) ** 2) <= 9) & (np.abs(b.Z - Z + s * (r + 1)) <= 1), 'white_concrete') or b.set((np.sqrt((b.X - X) ** 2 + (b.Y - y0 - 6) ** 2) <= 10.5) & (np.sqrt((b.X - X) ** 2 + (b.Y - y0 - 6) ** 2) > 9) & (np.abs(b.Z - Z + s * (r + 1)) <= 1), G) or line(b, (X, y0 + 6, Z - s * (r + 2)), (X, y0 + 13, Z - s * (r + 2)), .6, K) or line(b, (X, y0 + 6, Z - s * (r + 2)), (X - 1, y0 + 12, Z - s * (r + 2)), .5, K) for s in (-1, 1)]
        y = y0 + h
    b.cone(c + 24, c, 10, y + 6, 14, [('waxed_oxidized_copper', 1)], 1); [ball(b, c + 26 + i * 5 % 20, g + 30 + i * 11 % 56, c - 14 + i * 7 % 30, 1 + i % 4 * .8, S, 'empty') for i in range(24)]
    # esfera horizontal en el suelo: el reloj caido
    b.cyl(c, c, 34, g - 1, g - 1, 'white_concrete'); b.cyl(c, c, 34, g - 1, g - 1, G, 32.5); [line(b, (c + cos(a) * 28, g - 1, c + sin(a) * 28), (c + cos(a) * 31, g - 1, c + sin(a) * 31), .7, K) for a in np.arange(0, TAU, TAU / 12)]; b.box(c - 15, g - 1, c - 9, c + 15, g - 1, c + 21, S); b.arch(c, 4, g, 7, c - 11, c - 5)
    # ruinas congeladas: arcos a medio caer
    for i in range(5): a = i * 1.1 + .25; x, z = c + cos(a) * 42, c + sin(a) * 42; [b.box(int(x) + q * 5 - 1, g - 1, int(z) - 1, int(x) + q * 5 + 1, g + 8 + i * 3 % 7, int(z) + 1, S) for q in (-1, 1)]; [ball(b, x + cos(t) * 6, g + 13 + i * 3 % 7 + sin(t) * 6, z, 1.3, S) for t in np.linspace(.2, 2.9, 7)]
    # engranaje subterraneo: la camara del ultimo minuto
    below(b, c, c, 36, 18, [('polished_blackstone', 2), ('deepslate_tiles', 1)], S); b.set((R <= 34) & (b.Y == 1) & (np.abs(((A * 60 / TAU) % 1) - .5) < .12) & (R > 28), G); b.set((np.abs(R - 27) < .6) & (b.Y == 1), G); line(b, (c, 1, c), (c, 1, c + 26), .8, K); line(b, (c, 1, c), (c + 3, 1, c + 24), .5, 'red_concrete'); [b.cyl(x, z, 2, 2, 17, S) or b.put(x, 8, z + 2, 'ochre_froglight') or b.put(x + 2, 8, z, 'ochre_froglight') for x, z in (pol(c, c, 29, a) for a in np.arange(.35, TAU, TAU / 9)) if abs(x - c) > 5]
    [ball(b, c - 20 + i * 9 % 41, 8 + i * 3 % 8, c - 18 + i * 13 % 38, .8, 'smooth_sandstone', 'empty') for i in range(20)]
    down(b, c - 3, c + 3, c + 9, 'smooth_sandstone_stairs', 'smooth_sandstone'); stage(b, c, c + 18, 2, G); sp(b, (c - 9, g, c + 2), (c + 9, g, c + 16), (c - 36, g, c), (c - 20, 2, c + 2), (c + 20, 2, c + 2), (c, 2, c - 24)); ch(b, (c - 11, g, c + 18, 'n'), (c + 11, g, c + 2, 'w'), (c - 6, 2, c + 31, 'n'), (c + 6, 2, c + 31, 'n')); b.start = (c, g, 3); return b

def sun_tomb():
    b = begin('sun_tomb', 113, 92, 113, 28); g = 28; c = 56; S = [('smooth_red_sandstone', 2), ('cut_red_sandstone', 3), ('red_sandstone', 2)]; G = [('gold_block', 5), ('ochre_froglight', 1)]; SN = [('ochre_froglight', 3), ('shroomlight', 2), ('magma_block', 1)]; R, A = polar_(b, c, c)
    b.set((R <= 54) & (b.Y < g) & (b.Y >= g - 5), S); b.clearc(c, c, 55); road(b, c - 6, c + 6, 8, S)
    # rayos-obelisco en dos coronas
    for i in range(16):
        a = i * TAU / 16 + TAU / 32; h = 44 if i % 2 else 28; x, z = c + cos(a) * 44, c + sin(a) * 44; curve(b, lambda u: (x - cos(a) * 14 * u * u, g - 2 + h * u, z - sin(a) * 14 * u * u), 70, lambda u: 3.6 - 3 * u, G if i % 2 else S)
    # sol enterrado: hemisferio agrietado con llamas de cristal
    b.ell(c, g - 2, c, 30, 30, 30, S, None, g); cr = np.sin(b.X * .5 + b.Y * .3) * np.sin(b.Z * .45 - b.Y * .35) ; d = np.sqrt(R ** 2 + (b.Y - g + 2.) ** 2); b.set((d <= 30.4) & (d > 27.5) & (np.abs(cr) < .13) & (b.Y >= g), SN, 'solid'); b.set((d <= 26) & (b.Y >= g), AIR); b.set((d <= 27.5) & (d > 26) & (b.Y >= g), 'gold_block'); b.cyl(c, c, 27, g - 1, g - 1, 'gold_block'); b.cyl(c, c, 22, g - 1, g - 1, S)
    for i in range(9): a = i * TAU / 9; curve(b, lambda u: (c + cos(a + u) * (22 - 12 * u), g + 20 + 28 * u, c + sin(a + u) * (22 - 12 * u)), 36, lambda u: 2.4 - 1.9 * u, [('orange_stained_glass', 2), ('yellow_stained_glass', 2), ('shroomlight', 1)], 'empty')
    b.box(c - 9, g, 18, c + 9, g + 20, 34, S); b.box(c - 5, g, 16, c + 5, g + 9, 36, AIR); b.arch(c, 5, g, 9, 16, 36); b.box(c - 10, g + 21, 17, c + 10, g + 22, 34, 'gold_block'); q = (b.X - c) ** 2 + (b.Y - g - 28) ** 2; b.set((q <= 36) & (b.Z >= 20) & (b.Z <= 23), G)
    [b.box(*(lambda p: (p[0] - 1, g, p[1] - 1, p[0] + 1, g + 9, p[1] + 1))(pol(c, c, 19, a)), 'gold_block') for a in np.arange(.4, TAU, TAU / 8) if not (abs(cos(a)) < .3 and sin(a) < 0)]
    # camara: el nucleo encadenado
    below(b, c, c, 42, 23, S, [('smooth_red_sandstone', 4), ('gold_block', 1)]); ball(b, c, 15, c + 18, 7.5, SN); [chain(b, (c + dx * 6, 15 + dy, c + 18 + dz * 6), (c + dx * 32, 21, c + 18 + dz * 20), 'polished_blackstone', 1.3) for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (.7, 0, 1), (-.7, 0, 1))]; b.set((R <= 40) & (R > 36) & (b.Y == 1) & (b.Z > c - 20), 'magma_block'); ringof(b, c, c, 34, 12, lambda i, x, z: (b.cyl(x, z, 2, 2, 22, 'gold_block' if i % 2 else S), b.put(x, 9, z, 'shroomlight')) if abs(x - c) > 5 else None, .26); b.set((R <= 24) & (np.abs(((A * 16 / TAU) % 1) - .5) < .1) & (b.Y == 1), 'gold_block')
    down(b, c - 3, c + 3, c + 9, 'red_sandstone_stairs', 'red_sandstone'); stage(b, c, c + 24, 2, 'gold_block'); sp(b, (c - 14, g, c + 6), (c + 14, g, c + 6), (c - 24, 2, c - 4), (c + 24, 2, c - 4), (c - 14, 2, c + 24), (c + 14, 2, c + 24)); ch(b, (c - 6, g, c + 21, 'n'), (c + 6, g, c + 21, 'n'), (c - 6, 2, c + 33, 'n'), (c + 6, 2, c + 33, 'n')); b.start = (c, g, 3); return b

def architect_table():
    b = begin('architect_table', 121, 122, 121, 44); g = 44; c = 60; BL = [('blue_concrete', 5), ('lapis_block', 1)]; W = 'white_concrete'; O = [('oak_planks', 3), ('stripped_oak_wood', 1)]; I = 'iron_block'; G = 'gold_block'
    # mesa de dibujo flotante con patas, sobre ella un plano
    b.box(8, g - 5, 10, 112, g - 2, 114, O); b.box(12, g - 1, 14, 108, g - 1, 110, BL); b.clear(8, 0, 112, 114); b.box(c - 5, g - 2, 0, c + 5, g - 1, 16, O)
    for x in (16, 104):
        for z in (18, 106): [b.box(x - 4 + k // 9, g - 6 - k, z - 4 + k // 9, x + 4 - k // 9, g - 6 - k, z + 4 - k // 9, O) for k in range(34)]
    [b.box(q, g - 1, 14, q, g - 1, 110, 'light_blue_concrete') for q in range(20, 108, 8)]; [b.box(12, g - 1, q, 108, g - 1, q, 'light_blue_concrete') for q in range(22, 110, 8)]
    # el plano dibuja en planta un laberinto y levanta sus muros solo a medias
    for x0, z0, x1, z1, h in ((24, 26, 48, 26, 9), (24, 26, 24, 54, 14), (48, 26, 48, 40, 7), (24, 54, 40, 54, 11), (72, 26, 96, 26, 13), (96, 26, 96, 54, 9), (72, 26, 72, 40, 11), (80, 54, 96, 54, 6), (32, 34, 40, 34, 5), (80, 34, 88, 34, 5), (32, 34, 32, 46, 8), (88, 34, 88, 46, 8)): 
        b.box(x0, g, z0, x1, g + h, z1, 'light_blue_stained_glass'); b.box(x0, g, z0, x1, g, z1, W); [b.box(x, g, z, x, g + h + 1, z, W) for x, z in ((x0, z0), (x1, z1))]; b.box(x0, g + h, z0, x1, g + h, z1, W)
    # compas titanico
    top = (c, g + 74, 88); [line(b, top, (c + s * 34, g, 88), lambda u=0: 2 if 0 else 2.6 if 0 else 2.2, I) if 0 else curve(b, lambda u: (c + s * 34 * u, g + 74 * (1 - u), 88), 130, lambda u: 3.4 - 2.8 * u, I) for s in (-1, 1)]; ball(b, *top, 6, G); line(b, top, (c, g + 77, 88), 3, G); curve(b, lambda u: (c + 24 * cos(pi * u), g + 24 + 5 * sin(pi * u), 88), 80, 1.1, G)
    # lapiz clavado y escuadra
    line(b, (22, g, 96), (36, g + 58, 100), 4, [('yellow_concrete', 1)]); b.cone(22, 96, 4, g, 1, 'oak_planks'); line(b, (36, g + 56, 100), (38, g + 64, 100.6), 4.4, 'pink_wool'); line(b, (21, g, 96), (23, g + 6, 96.4), 1.6, 'black_concrete')
    for k in range(40): b.box(110, g + k, 60 + k, 111, g + k, 104, 'orange_stained_glass') if not (8 < k < 26 and 0) else None
    # esferas-maqueta: las ruinas en miniatura
    for i, m in enumerate(('red_mushroom_block', 'gold_block', 'waxed_oxidized_copper', 'magma_block', 'packed_ice', 'amethyst_block', 'moss_block', 'bone_block')): a = i * TAU / 8 + .2; x, y, z = c + cos(a) * 38, g + 44 + 9 * sin(i * 2.2), 58 + sin(a) * 34; ball(b, x, y, z, 5, 'light_blue_stained_glass'); ball(b, x, y, z, 3.6, AIR); b.cyl(round(x), round(z), 2.4, round(y) - 2, round(y) - 2, 'grass_block'); b.cone(round(x), round(z), 1.6, round(y) - 1, 4, m)
    # rosa de los vientos y trono de reglas
    R, A = polar_(b, c, 84); b.set((R <= 17) & (b.Y == g - 1), W); b.set((R <= 16) & (b.Y == g - 1), BL); b.set((R <= 15 * np.abs(np.cos(A * 2)) ** 3 + 1) & (b.Y == g - 1), G); [b.box(c - 14 + i * 4, g, 104, c - 13 + i * 4, int(g + 14 + (7 - abs(i - 3.5)) * 4), 106, [('oak_planks', 1)] if i % 2 else I) for i in range(8)]
    stage(b, c, 84, g, 'lapis_block'); sp(b, (36, g, 44), (84, g, 44), (28, g, 72), (92, g, 72), (c - 12, g, 100), (c + 12, g, 100)); ch(b, (36, g, 30, 's'), (84, g, 30, 's'), (c - 5, g, 102, 'n'), (c + 5, g, 102, 'n'), (c - 9, g, 102, 'n'), (c + 9, g, 102, 'n')); b.start = (c, g, 3); return b

SECOND = [plague_hospital, iron_colosseum, sky_anchor, music_box, dragon_ossuary, crimson_opera, warped_garden, basalt_organ, blood_keep, gold_vault, ash_train, titan_gate, nebula_nest, impossible_stair, memory_palace, chess_board, sculk_heart, last_minute, sun_tomb, architect_table]
if __name__ == '__main__': review(SECOND, sys.argv)
