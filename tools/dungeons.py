"""Las 10 mazmorras. Entrada por z=0 (norte). Rojo=generador, naranja=cofre, magenta=altar en los renders."""
import math, sys, os
from voxkit import *

def spire(b, cx, cz, r, y0, y1, wall, roof, rh, win=None, inner=True, crown=None):
    b.cyl(cx, cz, r, y0, y1, wall)
    if inner: b.cyl(cx, cz, r - 1, y0 + 1, y1 - 1, AIR)
    b.cyl(cx, cz, r + 1, y1 - 1, y1, crown or wall); b.cone(cx, cz, r + 1, y1 + 1, rh, roof, curve=1.15)
    if win:
        for y in range(y0 + 5, y1 - 4, 8):
            for dx, dz in ((r, 0), (-r, 0), (0, r), (0, -r)): b.box(cx + dx, y, cz + dz, cx + dx, y + 2, cz + dz, win)
def battlement(b, x0, z0, x1, z1, y, mat):
    for x in range(x0, x1 + 1):
        if x % 2 == 0: b.put(x, y, z0, mat); b.put(x, y, z1, mat)
    for z in range(z0, z1 + 1):
        if z % 2 == 0: b.put(x0, y, z, mat); b.put(x1, y, z, mat)
def pillars(b, xs, zs, y0, y1, shaft, cap, light=None):
    for x in xs:
        for z in zs:
            b.box(x - 1, y0, z - 1, x + 1, y0, z + 1, cap); b.box(x, y0, z, x, y1, z, shaft); b.box(x - 1, y1, z - 1, x + 1, y1, z + 1, cap); b.box(x - 1, y0 + 1, z, x + 1, y0 + 1, z, shaft); b.box(x, y0 + 1, z - 1, x, y0 + 1, z + 1, shaft)
            if light: b.put(x + 1, y1 - 1, z, f'{light}[hanging=true]'); b.put(x - 1, y1 - 1, z, f'{light}[hanging=true]')
def dais(b, cx, cz, y, mats, n):
    """Tarima de altar escalonada con y = primer nivel libre."""
    for i, r in enumerate((4, 3, 2)): b.cyl(cx, cz, r, y + i, y + i, mats)
    b.altar(cx, y + 3, cz, n)

def forgotten_crypt():
    b = B('forgotten_crypt', 73, 100, 85, 28); g = 28; S = [('stone_bricks', 6), ('mossy_stone_bricks', 3), ('cracked_stone_bricks', 2), ('cobblestone', 1)]; T = [('deepslate_tiles', 5), ('deepslate_bricks', 2)]; c = 36
    b.box(4, g - 3, 6, 68, g - 1, 80, S); b.box(6, g, 14, 66, g + 1, 78, S); b.clear(2, 0, 70, 84)
    b.box(30, g - 2, 0, 42, g - 1, 13, [('cobblestone', 3), ('mossy_cobblestone', 2), ('andesite', 1)]); b.stair(31, 41, g, 12, 's', 2, 'stone_brick_stairs', None); f = g + 2
    # cementerio
    for x in list(range(9, 28, 5)) + list(range(46, 65, 5)):
        for z in (18, 24): b.box(x, f, z, x + 1, f + 1, z, S); b.put(x, f + 2, z, 'mossy_stone_brick_wall'); b.box(x, f - 1, z + 1, x + 1, f - 1, z + 3, [('podzol', 1), ('coarse_dirt', 1)])
    # torres de la plaza
    for x in (10, 62):
        for z in (18 + 14, 72): spire(b, x, z, 5, f - 2, f + 28, S, T, 16, 'iron_bars'); b.box(x - 1, f, z - 5, x + 1, f + 3, z - 4, AIR)
    # nave
    b.room(20, f - 1, 30, 52, f + 20, 78, S, [('polished_andesite', 3), ('stone_bricks', 1)]); b.gable(20, 52, 30, 78, f + 20, T, 1, 2)
    for z in range(36, 78, 7):
        for x, d in ((18, -1), (54, 1)): b.box(x - 1, f - 2, z, x + 1, f + 13, z + 1, S); b.box(x - (0 if d > 0 else 1), f + 14, z, x + (1 if d > 0 else 0), f + 17, z + 1, S); b.put(x, f + 18, z, 'stone_brick_wall')
        for x in (20, 52): b.arch(z + 4, 1, f + 5, 8, x, x, 'red_stained_glass', 'x')
    # fachada con campanario
    b.box(28, f - 1, 24, 44, f + 46, 34, S); b.box(30, f, 26, 42, f + 44, 33, AIR); b.arch(c, 3, f, 6, 22, 35); b.arch(c, 4, f + 14, 9, 24, 24, 'red_stained_glass')
    for y in (f + 11, f + 28, f + 44): b.box(27, y, 23, 45, y, 35, T)
    b.box(30, f + 11, 26, 42, f + 11, 33, S)
    for z in (24, 34): b.arch(c, 3, f + 32, 6, z, z, AIR)
    for x in (28, 44): b.arch(29, 2, f + 32, 6, x, x, AIR, 'x')
    b.box(35, f + 38, 28, 37, f + 40, 30, 'gold_block'); b.cone(c, 29, 10, f + 47, 26, T, 1.1)
    for x in (28, 44):
        for z in (24, 34): b.box(x, f + 47, z, x, f + 53, z, S); b.put(x, f + 54, z, 'soul_lantern[hanging=false]')
    pillars(b, (27, 45), range(38, 76, 7), f, f + 18, 'polished_andesite', S, 'soul_lantern'); b.box(34, f, 35, 38, f, 48, 'red_carpet')
    b.spawner(24, f, 42, 'crypt_stalker'); b.spawner(48, f, 42, 'plague_rat'); b.spawner(24, f, 66, 'bone_reaver'); b.spawner(48, f, 66, 'crypt_stalker')
    b.chest(22, f, 76, 'n', 1); b.chest(50, f, 76, 'n', 1); b.chest(10, f, 73, 'n', 1); b.chest(62, f, 73, 'n', 1)
    # cripta inferior
    b.room(8, 1, 10, 64, 24, 80, S, [('polished_deepslate', 3), ('deepslate_tiles', 2)], T)
    for z in range(14, 78, 8):
        for i in range(5): b.box(9, 23 - i, z, 9 + 5 - i, 23 - i, z + 1, S); b.box(63 - 5 + i, 23 - i, z, 63, 23 - i, z + 1, S)
    pillars(b, (16, 27, 45, 56), range(18, 70, 10), 2, 23, 'polished_deepslate', S, 'soul_lantern')
    for z in range(23, 70, 10):
        for x in (10, 62): b.box(x, 2, z - 1, x, 3, z + 2, 'polished_andesite'); b.box(x, 4, z - 1, x, 4, z + 2, 'stone_brick_slab')
    b.stair(33, 39, 2, 76, 'n', f - 2, 'stone_brick_stairs', S, 5)
    b.spawner(12, 2, 46, 'bone_reaver'); b.spawner(60, 2, 46, 'crypt_stalker'); b.spawner(36, 2, 40, 'grave_brute')
    dais(b, c, 22, 2, S, 0); b.box(33, 2, 11, 39, 12, 11, T); b.box(35, 3, 12, 37, 5, 12, S); b.chest(31, 2, 12, 's', 1); b.chest(41, 2, 12, 's', 1); b.start = (36, g, 2); return b

def weaver_hive():
    b = B('weaver_hive', 85, 80, 85, 20); g = 20; c = 42; M = [('purple_wool', 1), ('dark_oak_wood', 4), ('mycelium', 2), ('white_wool', 1)]; I = [('white_wool', 3), ('bone_block', 1), ('mycelium', 1)]
    b.clearc(c, c, 40); b.cyl(c, c, 38, g - 4, g - 1, [('mycelium', 3), ('podzol', 2), ('coarse_dirt', 1)])
    # patas gigantes
    for i in range(8):
        a = math.pi / 8 + i * math.pi / 4
        for t in range(0, 101):
            u = t / 100; r = 16 + u * 23; y = g + 24 + math.sin(u * math.pi * .93) * 28 - u * 24; w = 2.6 - u * 1.5
            x, z = c + math.cos(a) * r, c + math.sin(a) * r; b.set((b.X - x) ** 2 + (b.Y - y) ** 2 + (b.Z - z) ** 2 <= w * w, [('dark_oak_wood', 4), ('purple_wool', 1)])
    # capullo
    b.ell(c, g + 24, c, 24, 36, 24, M, 2.5, g - 1); b.cyl(c, c, 22, g - 1, g - 1, I)
    for y in range(g + 6, g + 54, 8):
        for i in range(10): b.ell(c + math.cos(i * .628 + y) * 22, y, c + math.sin(i * .628 + y) * 22, 2.4, 3, 2.4, 'cobweb', only='empty')
    # tunel de entrada: fauces
    m = (((b.X - c) / 8.) ** 2 + ((b.Y - g) / 12.) ** 2 <= 1) & (b.Z >= 9) & (b.Z <= 24) & (b.Y >= g); b.set(m, M); b.set((((b.X - c) / 5.) ** 2 + ((b.Y - g) / 9.) ** 2 <= 1) & (b.Z >= 9) & (b.Z <= 26) & (b.Y >= g), AIR)
    for x, h in ((-4, 4), (-2, 2), (2, 2), (4, 4)): b.box(c + x, g + 8 - h, 8, c + x, g + 8, 9, 'bone_block')
    for x in (-7, 7):
        for k in range(3): b.box(c + x, g + 12 + k * 3, 14 + k * 3, c + x + 1, g + 13 + k * 3, 15 + k * 3, 'red_stained_glass')
    # anillos interiores: espiral ascendente a la camara de la reina
    top = g + 32; b.spiral(c, c, 20, g, top, [('dark_oak_planks', 3), ('white_wool', 1)], 4, 3.2)
    q = lambda r: (b.X - c) ** 2 + (b.Z - c) ** 2 <= r * r
    inside = ((b.X - c) / 22.) ** 2 + ((b.Y - g - 24) / 34.) ** 2 + ((b.Z - c) / 22.) ** 2 <= 1
    b.set(inside & (b.Y == top) & ((b.X - c) ** 2 + (b.Z - c) ** 2 <= 16.2 ** 2), I); b.set((b.Y == top) & (b.a == b.id(AIR)) & inside & ((b.X - c) ** 2 + (b.Z - c) ** 2 <= 23 ** 2) & (b.Z < c - 3) & (b.X < c), I)
    b.cyl(c, c, 4, g, top - 1, [('dark_oak_wood', 3), ('purple_wool', 1)]); 
    for i in range(9):
        a = i * .7 + .3; r = 10 + i % 3 * 2; x, z = round(c + math.cos(a) * r), round(c + math.sin(a) * r); h = 3 + i % 3; b.ell(x, g + h - 1, z, 2.6, h, 2.6, [('white_wool', 3), ('cobweb', 1)]); b.put(x, g + 1, z, 'shroomlight')
    for i, m2 in enumerate(('weaver', 'broodling', 'weaver', 'broodling')): a = i * math.pi / 2 + .8; b.box(round(c + math.cos(a) * 13), g, round(c + math.sin(a) * 13), round(c + math.cos(a) * 13), g + 2, round(c + math.sin(a) * 13), AIR); b.spawner(round(c + math.cos(a) * 13), g, round(c + math.sin(a) * 13), m2)
    b.chest(c, g, c + 6, 's', 1); b.chest(c - 6, g, c, 'w', 1); b.chest(c + 6, g, c, 'e', 2)
    for i in range(12): a = i * math.pi / 6; b.put(round(c + math.cos(a) * 14), top + 1, round(c + math.sin(a) * 14), 'shroomlight') if i % 2 == 0 else b.box(round(c + math.cos(a) * 15), top + 1, round(c + math.sin(a) * 15), round(c + math.cos(a) * 15), top + 6, round(c + math.sin(a) * 15), 'bone_block')
    dais(b, c, c, top + 1, I, 1); b.spawner(c + 10, top + 1, c + 2, 'broodling'); b.spawner(c - 10, top + 1, c + 4, 'broodling'); b.chest(c, top + 1, c + 11, 'n', 2); b.chest(c + 3, top + 1, c + 11, 'n', 2); b.start = (c, g, 5); return b

def buried_temple():
    b = B('buried_temple', 97, 90, 105, 26); g = 26; c = 48; cz = 60; S = [('sandstone', 4), ('smooth_sandstone', 2), ('cut_sandstone', 3)]; G = 'gold_block'
    b.box(3, g - 3, 2, 93, g - 1, 102, S); b.clear(3, 0, 93, 104)
    # ziggurat de 5 niveles
    for i in range(6):
        r = 40 - i * 6; y = g + i * 7; b.box(c - r, y, cz - r, c + r, y + 6, cz + r, S); b.box(c - r, y + 6, cz - r, c + r, y + 6, cz + r, 'chiseled_sandstone'); b.box(c - r - 1, y + 5, cz - r - 1, c + r + 1, y + 5, cz + r + 1, 'orange_terracotta', 'empty')
        for x in range(-r + 3, r - 1, 5):
            if abs(x) > 8: b.box(c + x, y + 1, cz - r, c + x, y + 3, cz - r, 'lapis_block' if i % 2 else 'cut_red_sandstone')
        for q in (-r, r):
            for w in (-r, r): b.box(c + q, y + 7, cz + w, c + q, y + 9, cz + w, 'cut_red_sandstone'); b.put(c + q, y + 10, cz + w, G)
    top = g + 42
    # gran escalinata
    b.box(c - 7, g, 13, c + 7, g + 41, 55, AIR); 
    for i in range(42): z = 14 + i; b.box(c - 7, g, z, c + 7, g + i, z, S); b.box(c - 5, g + i, z, c + 5, g + i, z, 'smooth_sandstone_stairs[facing=south]'); b.box(c - 7, g + i, z, c - 6, g + i + 1, z, 'cut_red_sandstone'); b.box(c + 6, g + i, z, c + 7, g + i + 1, z, 'cut_red_sandstone')
    # templo superior
    b.box(c - 10, top, cz - 5, c + 10, top + 12, cz + 9, S); b.box(c - 8, top, cz - 3, c + 8, top + 10, cz + 7, AIR); b.box(c - 11, top + 12, cz - 6, c + 11, top + 13, cz + 10, 'cut_red_sandstone'); b.pyr(c, cz + 2, 9, top + 14, 9, 1, G)
    b.arch(c, 2, top, 5, cz - 6, cz - 3); 
    for x in (-8, -5, 5, 8): b.box(c + x, top, cz - 6, c + x, top + 11, cz - 6, 'chiseled_sandstone')
    b.box(c - 7, top, cz - 5, c + 7, top, cz - 5, AIR, 'keep')
    # obeliscos y esfinges
    for x in (12, 84):
        for z in (10,): b.box(x - 2, g, z - 2, x + 2, g + 2, z + 2, S); b.box(x - 1, g + 3, z - 1, x + 1, g + 30, z + 1, [('cut_sandstone', 5), ('lapis_block', 1)]); b.pyr(x, z, 1, g + 31, 2, 1, G, 2)
    for x in (28, 68):
        b.box(x - 3, g, 6, x + 3, g + 4, 17, S); b.box(x - 3, g, 2, x - 2, g + 1, 5, S); b.box(x + 2, g, 2, x + 3, g + 1, 5, S); b.box(x - 2, g + 5, 6, x + 2, g + 10, 10, 'smooth_sandstone'); b.box(x - 3, g + 5, 8, x + 3, g + 11, 11, [('gold_block', 1), ('lapis_block', 1)]); b.put(x - 1, g + 8, 6, 'black_concrete'); b.put(x + 1, g + 8, 6, 'black_concrete')
    # descenso interior: pozo con escalera alrededor
    # galeria: escalera recta desde el templo superior hacia el sur y luego vuelta
    y = top - 1; b.box(c - 8, top - 1, cz - 3, c + 8, top - 1, cz + 7, 'cut_red_sandstone')
    def down(x0, x1, y, z, d, n):
        dz = 1 if d == 's' else -1
        up = 'n' if d == 's' else 's'
        for i in range(n):
            Z = z + dz * i; Y = y - i; b.box(x0, Y + 1, Z, x1, Y + 5, Z, AIR); b.box(x0, Y, Z, x1, Y, Z, f'smooth_sandstone_stairs[facing={STEP[up][2]}]')
        return y - n
    y = down(c + 4, c + 7, top - 1, cz - 2, 's', 16); z = cz + 14; b.box(c - 7, y + 1, z, c + 7, y + 6, z + 5, AIR); b.box(c - 7, y, z, c + 7, y, z + 5, 'cut_red_sandstone'); b.chest(c - 6, y + 1, z + 5, 'n', 2); b.spawner(c, y + 1, z + 4, 'scarab')
    y = down(c - 7, c - 4, y, z - 1, 'n', 26); z = z - 1 - 26; b.box(c - 7, y + 1, z - 5, c + 7, y + 6, z, AIR); b.box(c - 7, y, z - 5, c + 7, y, z, 'cut_red_sandstone'); b.chest(c - 6, y + 1, z - 5, 's', 2); b.spawner(c, y + 1, z - 4, 'sand_wraith')
    n = y - 3; y2 = down(c + 4, c + 7, y, z + 1, 's', n) if n > 0 else y; z = z + 1 + n
    # sala del trono subterranea
    F = 3; b.box(14, 1, 24, 82, 1 + 24, 100, S, None); b.box(16, F, 26, 80, 22, 98, AIR); b.box(16, F - 1, 26, 80, F - 1, 98, [('smooth_sandstone', 4), ('cut_red_sandstone', 1)]); b.box(16, 23, 26, 80, 23, 98, 'cut_red_sandstone')
    zz = 0
    # rehacer el tramo final que atraviesa la sala
    y = down(c + 4, c + 7, y, z - n, 's', y - (F - 1)); 
    for i in range(0, 20): Z = z - 1 - i; Y = F + i; b.box(c + 4, F, Z, c + 7, min(Y - 1, 24), Z, S, 'empty') if Y > F else None
    pillars(b, (24, 36, 60, 72), range(32, 98, 11), F, 22, [('cut_red_sandstone', 1), ('chiseled_sandstone', 1)], 'gold_block', 'lantern')
    for x in (18, 78):
        for z in range(34, 96, 12): b.box(x - 1, F, z - 1, x + 1, F + 1, z + 1, S); b.box(x, F + 2, z, x, F + 6, z, 'lapis_block'); b.put(x, F + 7, z, G)
    b.box(47, F, 86, 49, F, 90, 'red_carpet'); dais(b, c, 84, F, 'gold_block', 2); b.box(c - 6, F, 93, c + 6, F + 12, 97, S); b.box(c - 4, F + 1, 93, c + 4, F + 9, 93, G); b.box(c - 2, F + 2, 93, c + 2, F + 7, 93, 'red_concrete')
    for x, zz, m in ((20, 40, 'scarab'), (76, 40, 'sand_wraith'), (30, 60, 'bone_reaver'), (66, 60, 'scarab')): b.spawner(x, F, zz, m)
    for x in (18, 20, 76, 78): b.chest(x, F, 97, 'n', 2)
    b.start = (48, g, 4); return b

def frost_citadel():
    b = B('frost_citadel', 95, 110, 95, 16); g = 16; c = 47; S = [('packed_ice', 5), ('blue_ice', 2), ('snow_block', 1)]; W = [('snow_block', 2), ('packed_ice', 5), ('light_blue_stained_glass', 1)]; R = [('blue_ice', 3), ('packed_ice', 1)]; K = [('deepslate_tiles', 1), ('polished_deepslate', 2)]
    b.cyl(c, c, 45, g - 5, g - 1, [('snow_block', 2), ('packed_ice', 3)]); b.clearc(c, c, 46); f = g
    # muralla
    b.box(12, g - 1, 12, 82, g + 15, 82, S); b.box(16, g, 16, 78, g + 15, 78, AIR); battlement(b, 12, 12, 82, 82, g + 16, S); battlement(b, 16, 16, 78, 78, g + 16, S)
    b.box(16, g - 1, 16, 78, g - 1, 78, K)
    for x in (13, 81):
        for z in (13, 81): spire(b, x, z, 7, g - 3, g + 34, S, R, 26, 'light_blue_stained_glass')
    # puerta
    b.box(34, g - 1, 7, 60, g + 25, 18, S); battlement(b, 34, 7, 60, 18, g + 26, S)
    for x in (35, 59): spire(b, x, 9, 4, g - 2, g + 32, S, R, 18, 'light_blue_stained_glass', False)
    b.arch(c, 4, g, 9, 5, 19); b.box(43, g + 13, 7, 51, g + 13, 7, 'light_blue_stained_glass', 'solid')
    # torreon central
    b.box(26, g - 1, 32, 68, g + 34, 74, S); b.box(28, g, 34, 66, g + 32, 72, AIR); b.box(28, g - 1, 34, 66, g - 1, 72, K); battlement(b, 26, 32, 68, 74, g + 35, S)
    for x in (26, 68):
        for z in (32, 74): spire(b, x, z, 6, g - 1, g + 48, S, R, 30, 'light_blue_stained_glass', False)
    b.cyl(c, 53, 13, g + 33, g + 58, S); b.cyl(c, 53, 11, g + 34, g + 56, AIR); b.cyl(c, 53, 15, g + 57, g + 58, S); b.cone(c, 53, 15, g + 59, 34, R, 1.2)
    for i in range(12): a = i * math.pi / 6; b.box(round(c + math.cos(a) * 12.5), g + 40, round(53 + math.sin(a) * 12.5), round(c + math.cos(a) * 12.5), g + 50, round(53 + math.sin(a) * 12.5), 'light_blue_stained_glass')
    b.arch(c, 4, g, 10, 31, 34)
    for z in range(38, 72, 6):
        for x in (26, 68): b.arch(z, 1, g + 10, 14, x, x + (1 if x < c else 0) - (0), 'light_blue_stained_glass', 'x'); b.arch(z, 1, g + 10, 14, x - (1 if x > c else 0), x, 'light_blue_stained_glass', 'x')
    # sala hipostila y subida al salon del rey
    pillars(b, (34, 60), range(38, 70, 8), g, g + 20, 'blue_ice', 'snow_block', 'soul_lantern'); b.box(28, g + 21, 34, 66, g + 21, 72, S)
    b.stair(43, 51, g, 44, 's', 22, 'polished_deepslate_stairs', S, 6); b.box(43, g + 22, 44, 51, g + 27, 66, AIR); b.box(43, g + 21, 66, 51, g + 21, 66, S)
    b.box(28, g + 21, 34, 42, g + 21, 72, K); b.box(52, g + 21, 34, 66, g + 21, 72, K); b.box(28, g + 21, 34, 66, g + 21, 43, K)
    b.box(28, g + 33, 34, 66, g + 34, 72, S); b.cyl(c, 53, 11, g + 33, g + 34, AIR)
    # trono al norte del piso alto
    b.cyl(c, 38, 3, g + 22, g + 22, 'blue_ice'); b.altar(c, g + 23, 38, 3); b.box(44, g + 22, 34, 50, g + 30, 34, 'blue_ice'); b.box(46, g + 22, 35, 48, g + 23, 35, 'snow_block')
    for x in (30, 64):
        for z in (36, 48, 60, 70): b.cone(x, z, 1.4, g + 22, 7, 'packed_ice'); b.put(x + (2 if x < c else -2), g + 22, z, 'sea_lantern')
    for x, y, z, m in ((22, g, 24, 'dire_wolf'), (72, g, 24, 'dire_wolf'), (31, g, 42, 'frost_knight'), (63, g, 42, 'frost_shade'), (31, g, 62, 'frost_shade'), (63, g, 62, 'frost_knight'), (36, g + 22, 58, 'frost_knight'), (58, g + 22, 58, 'frost_shade')): b.spawner(x, y, z, m)
    for x, y, z, d in ((29, g, 71, 'n'), (65, g, 71, 'n'), (47, g, 71, 'n'), (29, g + 22, 71, 'n'), (65, g + 22, 71, 'n'), (20, g, 77, 'n')): b.chest(x, y, z, d, 2)
    b.start = (c, g, 3); return b

def mire_sanctum():
    b = B('mire_sanctum', 95, 90, 95, 24); g = 24; c = 47; S = [('mud_bricks', 5), ('mossy_cobblestone', 2), ('packed_mud', 2), ('mossy_stone_bricks', 2)]; L = [('mangrove_leaves[persistent=true]', 5), ('azalea_leaves[persistent=true]', 2), ('flowering_azalea_leaves[persistent=true]', 1)]; T = [('mangrove_wood', 5), ('muddy_mangrove_roots', 1), ('moss_block', 1)]
    b.cyl(c, c, 45, g - 5, g - 1, [('mud', 3), ('packed_mud', 2), ('moss_block', 2)]); b.clearc(c, c, 46)
    # anillo de monolitos con dinteles
    for i in range(16):
        a = i * math.pi / 8 + math.pi / 16; x, z = round(c + math.cos(a) * 39), round(c + math.sin(a) * 39); h = 14 + (i * 7 % 5); b.box(x - 1, g - 2, z - 1, x + 1, g + h, z + 1, S); b.box(x - 2, g + h, z - 2, x + 2, g + h + 1, z + 2, [('moss_block', 2), ('mud_bricks', 1)]); b.put(x, g + h + 2, z, 'verdant_froglight')
    # templo escalonado
    for i in range(5): r = 30 - i * 4; b.cyl(c, c, r, g + i * 4, g + i * 4 + 3, S); b.cyl(c, c, r, g + i * 4 + 3, g + i * 4 + 3, [('moss_block', 3), ('mud_bricks', 1)], r - 3)
    top = g + 20
    # escalinatas norte
    for i in range(20): z = 14 + i; b.box(c - 5, g, z, c + 5, g + i, z, S); b.box(c - 4, g + i + 1, z, c + 4, g + i + 5, z, AIR); b.box(c - 4, g + i, z, c + 4, g + i, z, 'mud_brick_stairs[facing=south]'); b.box(c - 5, g + i + 1, z, c - 5, g + i + 1, z, S); b.box(c + 5, g + i + 1, z, c + 5, g + i + 1, z, S)
    # arbol colosal
    b.set(((b.X - c) ** 2 + (b.Z - c) ** 2 <= (6.5 + 9 * np.exp(-(b.Y - top) / 5.)) ** 2) & (b.Y >= top) & (b.Y <= top + 28), T)
    for i in range(9):
        a = i * 2 * math.pi / 9 + .2
        for t in range(50): u = t / 49; r = 4 + u * 20; y = top + 20 + u * 12 + math.sin(u * 3) * 3; w = 2.8 - u * 1.5; b.set((b.X - c - math.cos(a) * r) ** 2 + (b.Y - y) ** 2 + (b.Z - c - math.sin(a) * r) ** 2 <= w * w, T)
        b.ell(c + math.cos(a) * 23, top + 33, c + math.sin(a) * 23, 11, 6, 11, L, only='empty')
        for k in range(4): x, z = round(c + math.cos(a + k * .16) * (25 + k)), round(c + math.sin(a + k * .16) * (25 + k)); b.box(x, top + 18 - k * 4, z, x, top + 28, z, L, 'empty')
    b.ell(c, top + 38, c, 20, 8, 20, L, only='empty'); b.box(0, top + 14, 0, 94, 89, 94, AIR, 'keep')
    # interior del tronco y bajada en espiral
    b.cyl(c, c, 5, top, top + 12, AIR); b.arch(c, 2, top, 4, 30, c - 3); b.cyl(c, c, 5, top + 13, top + 13, 'shroomlight')
    b.cyl(c, c, 5, 3, top - 1, AIR); b.cyl(c, c, 6, 3, top - 1, S, 5); 
    # camara inferior
    F = 3; b.cyl(c, c, 41, 1, 20, S); b.cyl(c, c, 39, F, 17, AIR); b.cyl(c, c, 39, F - 1, F - 1, [('mud_bricks', 3), ('packed_mud', 2), ('moss_block', 2)]); b.cyl(c, c, 34, F - 1, F - 1, 'water', 29)
    for i in range(8): a = i * math.pi / 4; b.box(round(c + math.cos(a) * 31.5) - 3, F - 1, round(c + math.sin(a) * 31.5) - 3, round(c + math.cos(a) * 31.5) + 3, F - 1, round(c + math.sin(a) * 31.5) + 3, S)
    b.cyl(c, c, 6, F, top - 1, S, 5); b.cyl(c, c, 5, F, top - 1, AIR); b.cyl(c, c, 6, F - 1, F - 1, S); b.spiral(c, c, 5, F, top - 1, 'mud_bricks', 3, 1.0, 'mangrove_wood', -math.pi / 2 - .45)
    da = (np.arctan2(b.Z - c, b.X - c) + math.pi / 2 + .5) % (2 * math.pi); b.set((da < 1.6) & ((b.X - c) ** 2 + (b.Z - c) ** 2 <= 30) & (b.Y == top - 1), 'mud_bricks')
    b.arch(c, 2, F, 4, c + 4, c + 7) ; b.arch(c, 2, F, 4, c - 7, c - 4)
    for i in range(12):
        a = i * math.pi / 6 + .26; x, z = round(c + math.cos(a) * 24), round(c + math.sin(a) * 24); b.box(x - 1, F, z - 1, x + 1, 18, z + 1, T); b.put(x, F + 5, z - 2, 'verdant_froglight'); b.put(x, F + 5, z + 2, 'verdant_froglight')
    dais(b, c, c + 21, F, 'moss_block', 4)
    for x, z, m in ((c - 16, c - 6, 'bog_lurker'), (c + 16, c - 6, 'bog_witch'), (c, c - 18, 'bog_lurker'), (c - 14, c + 16, 'plague_rat'), (c + 14, c + 16, 'thorn_ent')): b.spawner(x, F, z, m)
    for x, z, d in ((c - 37, c, 'e'), (c + 37, c, 'w'), (c - 3, c + 37, 'n'), (c + 3, c + 37, 'n'), (c, c - 37, 's')): b.chest(x, F, z, d, 2)
    b.chest(c - 6, F, c + 37, 'n', 2); b.start = (c, g, 9); return b

def storm_spire():
    b = B('storm_spire', 85, 140, 85, 14); g = 14; c = 42; S = [('polished_andesite', 3), ('tuff_bricks', 3), ('stone_bricks', 3), ('andesite', 1)]; K = [('waxed_oxidized_cut_copper', 3), ('waxed_weathered_cut_copper', 1)]; Q = 'light_blue_stained_glass'
    b.cyl(c, c, 40, g - 6, g - 1, S); b.clearc(c, c, 41)
    # contrafuertes radiales y torres satelite
    for i in range(6):
        a = i * math.pi / 3; ca, sa = math.cos(a), math.sin(a)
        for t in range(14, 34):
            h = int(46 - (t - 14) * 1.7); x, z = c + ca * t, c + sa * t; m = ((b.X - x) ** 2 + (b.Z - z) ** 2 <= 2.2) & (b.Y <= g + h) & (b.Y >= g + h - 5); b.set(m, S)
        x, z = round(c + ca * 34), round(c + sa * 34); spire(b, x, z, 4, g - 2, g + 24 + (i % 2) * 6, S, K, 14, Q); b.put(x, g + 40 + (i % 2) * 6, z, 'lightning_rod')
    # torre principal
    TOP = g + 84; b.cyl(c, c, 16, g - 4, g + 30, S); b.cyl(c, c, 14, g + 30, TOP, S); b.cyl(c, c, 12, g, TOP - 1, AIR); b.cyl(c, c, 12, g - 1, g - 1, 'polished_andesite')
    for y in (g + 14, g + 30, g + 46, g + 62): b.cyl(c, c, 18 if y < g + 31 else 16, y, y + 1, K, 13); b.cyl(c, c, 12, y, y, S)
    for y0 in (g + 3, g + 19, g + 35, g + 51, g + 67):
        for i in range(12):
            a = i * math.pi / 6 + math.pi / 12
            for r in (12.6, 13.4, 14.2, 15, 16): 
                if y0 > g + 30 and r > 14.3: continue
                b.box(round(c + math.cos(a) * r), y0, round(c + math.sin(a) * r), round(c + math.cos(a) * r), y0 + 6, round(c + math.sin(a) * r), Q, 'solid')
    # corona: arena abierta
    for i in range(9): b.cyl(c, c, 14 + i, TOP - 8 + i, TOP - 8 + i, S if i % 3 else K, 12)
    b.cyl(c, c, 22, TOP, TOP, S); b.cyl(c, c, 19, TOP, TOP, 'polished_andesite'); b.cyl(c, c, 8, TOP, TOP, K, 7); b.cyl(c, c, 22, TOP + 1, TOP + 2, K, 21)
    for i in range(8):
        a = i * math.pi / 4 + math.pi / 8
        for t in range(30): u = t / 29; r = 22 - u * u * 13; x, y, z = c + math.cos(a) * r, TOP + u * 28, c + math.sin(a) * r; b.set((b.X - x) ** 2 + (b.Y - y) ** 2 + (b.Z - z) ** 2 <= (2.1 - u) ** 2 + .3, K)
        b.put(round(c + math.cos(a) * 9), TOP + 30, round(c + math.sin(a) * 9), 'lightning_rod')
    b.cyl(c, c, 9, TOP + 27, TOP + 28, K, 7); b.box(c, TOP + 20, c, c, TOP + 28, c, 'sea_lantern'); b.ell(c, TOP + 20, c, 3.4, 5, 3.4, [('light_blue_stained_glass', 3), ('sea_lantern', 1)])
    # acceso
    b.arch(c, 3, g, 7, 24, 32); b.box(c - 5, g, 24, c - 4, g + 12, 26, K); b.box(c + 4, g, 24, c + 5, g + 12, 26, K); b.arch(c, 3, g, 7, 22, 32)
    b.spiral(c, c, 11, g, TOP, S, 3, 2.2)
    b.cyl(c, c, 3, g, TOP - 1, 'tuff_bricks'); b.cyl(c, c, 3, TOP, TOP, 'polished_andesite')
    for k, y in enumerate((g, g + 15, g + 31, g + 47, g + 63)):
        ms = ('storm_harpy', 'storm_golem', 'storm_harpy', 'frost_shade', 'storm_golem')[k]
        for q, (x, z) in enumerate(((c + 5, c), (c - 5, c))):
            b.box(x, y, z, x, y + 1, z, AIR); b.put(x, y - 1, z, 'polished_andesite'); (b.spawner(x, y, z, ms) if q == 0 else b.chest(x, y, z, 'w', 3))
        b.put(c, y + 4, c - 4, 'sea_lantern'); b.put(c, y + 4, c + 4, 'sea_lantern')
    b.cyl(c, c, 2, TOP + 1, TOP + 1, K); b.altar(c, TOP + 2, c, 5); b.start = (c, g, 17); return b

def obsidian_mines():
    b = B('obsidian_mines', 101, 105, 101, 58); g = 58; c = 50; S = [('deepslate_bricks', 5), ('deepslate_tiles', 3), ('cracked_deepslate_bricks', 1), ('cobbled_deepslate', 1)]; O = [('obsidian', 6), ('crying_obsidian', 1)]; A = [('amethyst_block', 3), ('purple_stained_glass', 1)]
    b.box(0, g - 3, 0, 100, g - 1, 100, S); b.clear(0, 0, 100, 100)
    # foso escalonado (ziggurat invertido)
    n = 7
    for i in range(n): r = 47 - i * 4; y0 = g - 7 * (i + 1); b.box(c - r - 2, y0 - 2, c - r - 2, c + r + 2, y0 + 6 if i else g - 1, c + r + 2, S, 'keep'); b.box(c - r, y0, c - r, c + r, g + 5, c + r, AIR)
    for i in range(n):
        r = 47 - i * 4; y0 = g - 7 * (i + 1); r2 = 47 - (i + 1) * 4 if i < n - 1 else 0; b.box(c - r - 1, y0 - 1, c - r - 1, c + r + 1, y0 - 1, c + r + 1, S, 'solid')
    F = g - 49
    for i in range(n - 1, -1, -1): r = 47 - i * 4; y0 = g - 7 * (i + 1); b.box(c - r, y0, c - r, c + r, y0, c + r, AIR, 'empty')
    b.box(c - 25, F - 3, c - 25, c + 25, F - 1, c + 25, S); b.box(c - 23, F - 1, c - 23, c + 23, F - 1, c + 23, [('polished_deepslate', 4), ('obsidian', 1)])
    # franjas de luz y vetas
    for i in range(n):
        r = 48 - i * 4; y = g - 7 * (i + 1) + 5
        for k in range(-r + 2, r, 6):
            for x, z in ((c + k, c - r), (c + k, c + r), (c - r, c + k), (c + r, c + k)): b.box(x, y - 2, z, x, y, z, 'crying_obsidian' if (k // 6 + i) % 3 else 'amethyst_block', 'solid')
        for x in (-1, 1):
            for z in (-1, 1): b.put(c + x * (r - 1), g - 7 * (i + 1), c + z * (r - 1), 'soul_lantern[hanging=false]')
    # rampa norte recta: 7 tramos
    b.box(c - 6, F, 3, c + 6, g + 3, c - 20, AIR)
    for i in range(n):
        r = 47 - i * 4; y0 = g - 7 * (i + 1)
        # tramos en zigzag pegados al muro norte del nivel
        z0 = c - r; xs = c - 12 if i % 2 == 0 else c + 12; d = 1 if i % 2 == 0 else -1
        for k in range(7): b.box(xs + d * k, y0, z0, xs + d * k, y0 + 6 - k, z0 + 2, S); b.box(xs + d * k, y0 + 6 - k, z0, xs + d * k, y0 + 6 - k, z0 + 2, f"deepslate_brick_stairs[facing={'west' if d > 0 else 'east'}]"); b.box(xs + d * k, y0 + 7 - k, z0, xs + d * k, y0 + 11, z0 + 2, AIR)
    # restaurar suelos del corte frontal
    for i in range(n - 1):
        r = 47 - i * 4; r2 = r - 4; y0 = g - 7 * (i + 1); b.box(c - 6, y0 - 7, c - r, c + 6, y0 - 1, c - r2 - 1, S)
    b.box(c - 6, g - 8, 0, c + 6, g - 1, 2, S)
    # monolitos del borde
    for x, z, h in ((4, 4, 30), (96, 4, 24), (4, 96, 26), (96, 96, 34), (50, 98, 28), (2, 50, 20), (98, 50, 22)): b.cone(x, z, 4, g - 2, h, O, .8); b.cone(x + 2, z + 1 if z < 90 else z - 2, 2.4, g - 2, h // 2, A, .8)
    # puente superior y torre central flotante encadenada
    H0 = F + 22; b.box(c - 9, F, c - 9, c + 9, F + 40, c + 9, O); b.box(c - 7, F, c - 7, c + 7, F + 38, c + 7, AIR)
    for y in (F + 12, F + 26, F + 40): b.box(c - 11, y, c - 11, c + 11, y + 1, c + 11, S); 
    b.box(c - 7, F + 12, c - 7, c + 7, F + 13, c + 7, AIR); b.box(c - 7, F + 26, c - 7, c + 7, F + 27, c + 7, AIR); b.pyr(c, c, 9, F + 42, 5, 1, O, 3)
    for x in (-9, 9):
        for z in (-9, 9): b.box(c + x - 1, F, c + z - 1, c + x + 1, F + 48, c + z + 1, S); b.cone(c + x, c + z, 2, F + 49, 12, A, .8)
    for y in (F + 4, F + 17, F + 31): 
        for k in (-4, 0, 4):
            for s2 in (-9, 9): b.box(c + k, y, c + s2 - (1 if s2 > 0 else 0), c + k, y + 5, c + s2 + (1 if s2 < 0 else 0), 'purple_stained_glass'); b.box(c + s2 - (1 if s2 > 0 else 0), y, c + k, c + s2 + (1 if s2 < 0 else 0), y + 5, c + k, 'purple_stained_glass')
    for s2, ax in ((-10, 'z'), (8, 'z')): b.arch(c, 3, F, 7, c + s2, c + s2 + 2)
    for s2 in (-10, 8): b.arch(c, 3, F, 7, c + s2, c + s2 + 2, AIR, 'x')
    b.box(c - 11, F, c - 11, c + 11, F + 10, c + 11, AIR)
    for x in (-9, 9):
        for z in (-9, 9): b.box(c + x - 1, F, c + z - 1, c + x + 1, F + 11, c + z + 1, S); b.box(c + x - 2, F, c + z - 2, c + x + 2, F + 1, c + z + 2, S)
    b.box(c - 7, F + 11, c - 7, c + 7, F + 11, c + 7, S); b.box(c - 2, F + 11, c - 2, c + 2, F + 11, c + 2, 'sea_lantern')
    dais(b, c, c, F, O, 6)
    for x in (-15, 15):
        for z in (-15, 15): b.cone(c + x, c + z, 2.4, F, 12, A, .8)
    for x, z, m in ((-18, 0, 'deep_crawler'), (18, 0, 'crystal_sentinel'), (0, 18, 'deep_crawler'), (0, -17, 'grave_brute')): b.spawner(c + x, F, c + z, m)
    b.spawner(c - 30, g - 28, c, 'crystal_sentinel'); b.spawner(c + 30, g - 28, c, 'deep_crawler')
    for x, z, d in ((-22, -22, 's'), (22, -22, 's'), (-22, 22, 'n'), (22, 22, 'n')): b.chest(c + x, F, c + z, d, 3)
    b.start = (c, g, 1); return b

def infernal_forge():
    b = B('infernal_forge', 95, 78, 95, 12); g = 12; c = 47; S = [('polished_blackstone_bricks', 6), ('cracked_polished_blackstone_bricks', 2), ('gilded_blackstone', 1)]; N = [('nether_bricks', 3), ('red_nether_bricks', 1)]; M = [('magma_block', 1), ('blackstone', 4), ('basalt', 2)]
    b.cyl(c, c, 46, 2, g - 1, M); b.cyl(c, c, 46, 0, 1, 'blackstone'); b.clearc(c, c, 47); b.cyl(c, c, 41, g - 2, g - 1, 'lava', 35); b.box(c - 5, g - 3, 0, c + 5, g - 1, 16, S)
    b.box(14, g - 1, 14, 80, g - 1, 80, S)
    # cuerpo principal en talud
    for i in range(6): b.box(16 + i, g + i * 5, 18 + i, 78 - i, g + i * 5 + 4, 78 - i, S if i % 2 == 0 else N)
    b.box(22, g, 24, 72, g + 27, 72, AIR); b.box(22, g - 1, 24, 72, g - 1, 72, [('polished_blackstone', 4), ('gilded_blackstone', 1)]); battlement(b, 21, 23, 73, 73, g + 30, S)
    # chimeneas
    for x, z in ((20, 24), (74, 24), (20, 72), (74, 72)):
        b.cyl(x, z, 7, g - 1, g + 40, N); b.cone(x, z, 7, g + 41, 0.01 + 1, N); b.cyl(x, z, 5, g + 36, g + 44, 'magma_block'); b.cyl(x, z, 6, g + 41, g + 52, S, 4); b.cyl(x, z, 4, g + 41, g + 49, AIR); b.cyl(x, z, 4, g + 48, g + 49, 'lava')
        for y in (g + 12, g + 24, g + 36): b.cyl(x, z, 8, y, y + 1, S, 6)
    # yunque titanico sobre el techo
    b.box(38, g + 30, 42, 56, g + 33, 60, 'polished_basalt'); b.box(42, g + 34, 46, 52, g + 39, 56, 'polished_basalt'); b.box(33, g + 40, 42, 61, g + 47, 60, S); b.box(27, g + 43, 47, 32, g + 47, 55, S); b.box(62, g + 43, 49, 68, g + 46, 53, S); b.box(37, g + 48, 45, 57, g + 48, 57, 'magma_block')
    # fauces de entrada
    b.box(34, g, 12, 60, g + 26, 26, S); b.box(34, g + 27, 11, 60, g + 28, 26, N); b.arch(c, 6, g, 8, 10, 27); battlement(b, 34, 12, 60, 26, g + 29, S)
    for x in range(-5, 6, 2): b.box(c + x, g + 13 - abs(x) // 3, 11, c + x, g + 16, 12, 'bone_block')
    for x in (38, 55): b.box(x, g + 18, 11, x + 2, g + 21, 12, 'shroomlight')
    for s2 in (-1, 1):
        for t in range(18): b.box(c + s2 * (11 + t // 2), g + 24 + t, 14, c + s2 * (12 + t // 2), g + 25 + t, 16, 'bone_block')
    # interior: naves, canales de lava, puente
    pillars(b, (30, 64), range(32, 70, 9), g, g + 27, 'polished_basalt', S, 'lantern')
    b.box(35, g - 2, 28, 37, g - 1, 68, 'lava'); b.box(57, g - 2, 28, 59, g - 1, 68, 'lava')
    for z in (30, 38, 46, 54, 62): b.box(35, g - 1, z, 37, g - 1, z + 3, S); b.box(57, g - 1, z, 59, g - 1, z + 3, S)
    for x in (25, 69):
        for z in (36, 50, 64): b.box(x - 1, g, z - 1, x + 1, g, z + 1, 'polished_basalt'); b.box(x, g + 1, z, x, g + 1, z, 'anvil[facing=north]')
    for z in (72,): b.box(40, g, 70, 54, g + 20, 73, N); b.box(43, g + 1, 70, 51, g + 14, 70, 'magma_block'); b.box(45, g + 3, 70, 49, g + 12, 70, 'shroomlight')
    dais(b, c, 56, g, 'gilded_blackstone', 7)
    for x, z, m in ((27, 30, 'ember_hound'), (67, 30, 'ember_hound'), (27, 56, 'magma_brute'), (67, 56, 'hell_knight'), (c, 38, 'hell_knight')): b.spawner(x, g, z, m)
    for x, z, d in ((31, 71, 'n'), (33, 71, 'n'), (61, 71, 'n'), (63, 71, 'n'), (23, 42, 'e'), (71, 42, 'w')): b.chest(x, g, z, d, 4)
    b.start = (c, g, 3); return b

def soul_cathedral():
    b = B('soul_cathedral', 81, 92, 115, 10); g = 10; c = 40; S = [('polished_blackstone_bricks', 5), ('deepslate_tiles', 3), ('cracked_polished_blackstone_bricks', 1)]; T = [('deepslate_tiles', 1)]; Q = 'cyan_stained_glass'; W = [('bone_block', 1)]
    b.box(2, 2, 0, 78, g - 1, 113, [('soul_soil', 3), ('blackstone', 2), ('soul_sand', 1)]); b.box(0, 0, 0, 80, 1, 114, 'blackstone'); b.clear(0, 0, 80, 114); b.box(c - 5, g - 1, 0, c + 5, g - 1, 12, S)
    b.box(14, g - 1, 10, 66, g - 1, 108, S)
    # nave central alta + laterales
    b.box(18, g, 14, 62, g + 20, 98, S); b.box(20, g, 16, 60, g + 18, 96, AIR); b.box(27, g, 14, 53, g + 42, 98, S); b.box(29, g, 16, 51, g + 41, 96, AIR); b.gable(27, 53, 14, 98, g + 42, T, 1, 1)
    b.box(20, g, 16, 60, g + 18, 96, AIR); b.box(27, g + 19, 16, 28, g + 20, 96, S); b.box(52, g + 19, 16, 53, g + 20, 96, S)
    for i in range(9):  # techos laterales
        b.box(17 + i, g + 20 + i // 2, 14, 17 + i, g + 20 + i // 2, 98, T); b.box(63 - i, g + 20 + i // 2, 14, 63 - i, g + 20 + i // 2, 98, T)
    # arbotantes y vidrieras
    for z in range(20, 98, 9):
        for s2 in (-1, 1):
            x = c + s2 * 30; b.box(x - 1, g - 1, z, x + 1, g + 26, z + 1, S); b.cone(x, z, 1.8, g + 27, 9, T)
            for t in range(17): b.box(x - s2 * t, g + 22 + t - (t * t) // 60, z, x - s2 * t, g + 24 + t - (t * t) // 60, z + 1, S, 'empty') if x - s2 * t < 27 or x - s2 * t > 53 else None
        for x in (18, 19, 61, 62): b.arch(z + 5, 2, g + 4, 8, x, x, Q, 'x')
        for x in (27, 28, 52, 53): b.arch(z + 5, 2, g + 25, 8, x, x, Q, 'x')
        for x in (28, 52): b.box(x - 1, g, z, x + 1, g + 18, z + 1, 'polished_blackstone'); b.box(x - 1, g, z - 1, x + 1, g, z + 2, S)
        for x in (24, 56): b.put(x, g + 18, z, 'iron_chain'); b.put(x, g + 17, z, 'soul_lantern[hanging=true]')
        for y in range(g + 31, g + 42): b.put(c, y, z, 'iron_chain')
        b.box(c - 1, g + 30, z, c + 1, g + 30, z, 'bone_block'); b.put(c - 1, g + 29, z, 'soul_lantern[hanging=true]'); b.put(c + 1, g + 29, z, 'soul_lantern[hanging=true]')
        b.box(29, g + 38, z, 32, g + 41, z, S); b.box(48, g + 38, z, 51, g + 41, z, S)
    # torres gemelas
    for x in (20, 60):
        b.box(x - 7, g - 1, 8, x + 7, g + 54, 22, S); b.box(x - 5, g, 10, x + 5, g + 52, 20, AIR); b.cone(x, 15, 9, g + 55, 25, T, 1.05)
        for y in (g + 18, g + 36, g + 54): b.box(x - 8, y, 7, x + 8, y, 23, T)
        b.box(x - 5, g + 18, 10, x + 5, g + 18, 20, S); 
        for y, h in ((g + 22, 8), (g + 40, 8)):
            for z in (8, 22): b.arch(x, 2, y, h, z, z, Q)
            for q in (x - 7, x + 7): b.arch(15, 2, y, h, q, q, Q, 'x')
        for q in (x - 7, x + 7):
            for z in (8, 22): b.box(q, g + 55, z, q, g + 62, z, S); b.put(q, g + 63, z, 'soul_lantern[hanging=false]')
        b.arch(15 + 0, 2, g, 5, x + (5 if x < c else -7), x + (7 if x < c else -5), AIR, 'x')
    # fachada: portal y roseton
    b.box(27, g - 1, 9, 53, g + 44, 15, S); b.gable(27, 53, 9, 15, g + 45, S, 1, 0); b.arch(c, 5, g, 9, 7, 17); b.box(28, g, 10, 52, g + 7, 14, AIR) 
    d = np.sqrt((b.X - c) ** 2 + (b.Y - g - 31) ** 2); m = (d <= 9.4) & (b.Z >= 9) & (b.Z <= 15); b.set(m, Q); ang = np.arctan2(b.Y - g - 31, b.X - c); b.set(m & (((np.abs(((ang * 8 / math.pi) % 2) - 1) < .13) & (d > 2)) | (np.abs(d - 5) < .5) | (d > 8.6)), W); b.set((d <= 2) & (b.Z >= 9) & (b.Z <= 15), 'sea_lantern')
    # crucero y abside: la arena
    b.cyl(c, 92, 22, g - 1, g + 24, S); b.cyl(c, 92, 20, g, g + 22, AIR); b.box(29, g, 60, 51, g + 41, 92, AIR); b.cyl(c, 92, 13, g + 23, g + 48, S); b.cyl(c, 92, 11, g + 22, g + 46, AIR); b.cone(c, 92, 15, g + 49, 30, T, 1.15); b.cyl(c, 92, 20, g - 1, g - 1, [('polished_blackstone', 3), ('soul_soil', 1)])
    for i in range(12):
        a = i * math.pi / 6 + .13
        for r in (11.8, 12.6, 13.3): b.box(round(c + math.cos(a) * r), g + 28, round(92 + math.sin(a) * r), round(c + math.cos(a) * r), g + 42, round(92 + math.sin(a) * r), Q, 'solid')
        for r in (20.8, 21.6, 22.3): b.box(round(c + math.cos(a) * r), g + 5, round(92 + math.sin(a) * r), round(c + math.cos(a) * r), g + 16, round(92 + math.sin(a) * r), Q, 'solid') if round(92 + math.sin(a) * r) > 96 else None
        if math.sin(a) > -.2: x, z = round(c + math.cos(a) * 17), round(92 + math.sin(a) * 17); b.box(x, g, z, x, g + 21, z, 'bone_block'); b.put(x, g, z, S)
    b.box(38, g, 18, 42, g, 82, 'purple_carpet')
    for z in range(26, 78, 5):
        for s2 in (-1, 1): b.box(c + s2 * 5, g, z, c + s2 * 9, g, z, 'dark_oak_stairs[facing=north]') if s2 > 0 else b.box(c - 9, g, z, c - 5, g, z, 'dark_oak_stairs[facing=north]')
    dais(b, c, 92, g, S, 8)
    for x, z, m in ((23, 32, 'soul_reaper'), (57, 32, 'hell_knight'), (23, 60, 'bone_reaver'), (57, 60, 'soul_reaper'), (c, 72, 'soul_reaper'), (20, 15, 'crypt_stalker'), (60, 15, 'hell_knight')): b.spawner(x, g, z, m)
    for x, z, d in ((22, 95 - 15, 'n'), (58, 80, 'n'), (16, 18, 'n'), (64, 18, 'n'), (37, 110, 'n'), (43, 110, 'n')): b.chest(x, g, z, d, 4)
    b.start = (c, g, 2); return b

def void_throne():
    b = B('void_throne', 113, 125, 125, 48); g = 48; c = 56; S = [('obsidian', 5), ('crying_obsidian', 1), ('black_concrete', 2)]; P = [('purpur_block', 4), ('purpur_pillar', 1)]; E = [('end_stone', 4), ('end_stone_bricks', 1)]; V = [('purple_stained_glass', 2), ('magenta_stained_glass', 1), ('amethyst_block', 1)]; cz = 74
    # isla flotante
    r = np.sqrt((b.X - c) ** 2 + (b.Z - cz) ** 2); ang = np.arctan2(b.Z - cz, b.X - c); wob = 3 * np.sin(ang * 5) + 2 * np.sin(ang * 9 + 1); depth = 42 * np.clip(1 - r / (46 + wob), 0, 1) ** .7
    b.set((r <= 46 + wob) & (b.Y < g) & (b.Y >= g - 3 - depth), E); b.set((r <= 44 + wob) & (b.Y == g - 1), [('end_stone_bricks', 3), ('obsidian', 1)])
    for x, z, h in ((30, 60, 20), (78, 90, 26), (56, 74, 45), (44, 98, 22), (74, 58, 18)): b.set(((b.X - x) ** 2 + (b.Z - z) ** 2 <= (np.clip((b.Y - (g - 2 - h)) / h, 0, 1) * 6) ** 2) & (b.Y < g - 2) & (b.Y >= g - 2 - h), S)
    # puente procesional
    b.box(c - 5, g - 2, 0, c + 5, g - 1, 40, P); b.cyl(c, 7, 7, g - 6, g - 1, E)
    for z in range(4, 34, 6):
        for s2 in (-5, 5): b.box(c + s2, g, z, c + s2, g + 5, z, 'purpur_pillar'); b.put(c + s2, g + 6, z, 'end_rod')
        b.box(c - 1, g - 5, z, c + 1, g - 3, z + 1, S)
    # anillo titanico
    R = np.sqrt((b.X - c) ** 2 + (b.Y - g - 34) ** 2)
    b.set((R <= 40) & (R >= 35) & (np.abs(b.Z - 100) <= 3), S); b.set((R <= 38.5) & (R >= 36.5) & (np.abs(b.Z - 100) <= 4), V)
    for i in range(12): a = i * math.pi / 6; b.ell(c + math.cos(a) * 41, g + 34 + math.sin(a) * 41, 100, 3, 3, 3, V)
    # murallas y agujas
    for i in range(10):
        a = math.pi * (i / 9.0) * 1.7 - math.pi * .35; x, z = round(c + math.cos(a) * 38), round(cz + math.sin(a) * 38); h = 24 + (i * 5 % 4) * 7; b.cone(x, z, 5, g - 3, h + 14, S, .75); b.cone(x, z, 3, g + h // 2, h, V, .6, only='empty'); 
    # fortaleza del trono
    b.box(26, g, 44, 86, g + 22, 104, S); b.box(29, g, 47, 83, g + 60, 101, AIR); b.box(29, g - 1, 47, 83, g - 1, 101, [('polished_blackstone', 4), ('purpur_block', 1), ('obsidian', 1)])
    b.set((R <= 40) & (R >= 35) & (np.abs(b.Z - 100) <= 3) & (b.Y >= g), S); battlement(b, 26, 44, 86, 104, g + 23, S)
    for z in range(50, 102, 8):
        for x in (26, 27, 28, 84, 85, 86): b.arch(z, 2, g + 5, 8, x, x, V, 'x')
    for x in (26, 86):
        for z in (44, 104): b.box(x - 4, g - 1, z - 4, x + 4, g + 44, z + 4, S); b.cone(x, z, 6, g + 45, 22, V, .9); b.box(x - 5, g + 30, z - 5, x + 5, g + 31, z + 5, P); b.box(x - 5, g + 43, z - 5, x + 5, g + 44, z + 5, P)
    # portico
    b.box(40, g, 38, 72, g + 36, 48, S); b.arch(c, 6, g, 14, 36, 49); b.box(38, g + 34, 36, 74, g + 36, 50, P); b.pyr(c, 43, 5, g + 37, 5, 1, V, 3)
    for x in (42, 70): b.box(x - 1, g + 4, 37, x + 1, g + 28, 37, V)
    # interior: columnata, gradas y trono
    for x in (36, 76):
        for z in range(52, 98, 9): b.box(x - 1, g, z - 1, x + 1, g + 28, z + 1, 'purpur_pillar'); b.box(x - 2, g, z - 2, x + 2, g, z + 2, S); b.box(x - 2, g + 28, z - 2, x + 2, g + 29, z + 2, P); b.cone(x, z, 1.6, g + 30, 8, V)
    b.cyl(c, 74, 17, g - 1, g - 1, P, 15); b.cyl(c, 74, 9, g - 1, g - 1, 'crying_obsidian', 8); dais(b, c, 74, g, 'crying_obsidian', 9)
    for i in range(8): b.box(c - 12 + i, g + i, 90 + i, c + 12 - i, g + i, 101, P)
    b.stair(c - 3, c + 3, g, 90, 's', 8, 'purpur_stairs', 'purpur_block', 5); b.box(c - 4, g + 8, 99, c + 4, g + 9, 101, S); b.box(c - 4, g + 10, 101, c + 4, g + 26, 101, S); b.box(c - 2, g + 12, 100, c + 2, g + 22, 100, V); b.box(c - 5, g + 10, 99, c - 4, g + 12, 101, S); b.box(c + 4, g + 10, 99, c + 5, g + 12, 101, S)
    for x, z, m in ((32, 54, 'void_walker'), (80, 54, 'void_eye'), (32, 82, 'void_eye'), (80, 82, 'void_walker'), (c, 53, 'hell_knight')): b.spawner(x, g, z, m)
    for x, z, d in ((30, 100, 'n'), (33, 100, 'n'), (82, 100, 'n'), (79, 100, 'n'), (30, 48, 's'), (82, 48, 's')): b.chest(x, g, z, d, 5)
    b.start = (c, g, 5); return b

ALL = [forgotten_crypt, weaver_hive, buried_temple, frost_citadel, mire_sanctum, storm_spire, obsidian_mines, infernal_forge, soul_cathedral, void_throne]
if __name__ == '__main__':
    out = sys.argv[1]; sel = sys.argv[2:]; os.makedirs(out, exist_ok=True)
    for f in ALL:
        if sel and f.__name__ not in sel: continue
        b = f(); cnt, miss = b.reach(); print(b.name, b.a.shape, int((b.a > 1).sum()), cnt, 'SIN ACCESO:' if miss else 'ok', miss, flush=True); print('   color?', [n for n in b.pal[2:] if color(n) == (255, 0, 200)]) if any(color(n) == (255, 0, 200) for n in b.pal[2:]) else None
        render(b, f'{out}/{b.name}.png'); render(b, f'{out}/{b.name}_cut.png', 'x')
