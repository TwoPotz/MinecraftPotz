"""Pasada comun de acabado de los 50 reinos: borde con motivo, desgaste del suelo, coberturas bajas, faroles e hitos en el horizonte."""
import math
import numpy as np
C = 75; L_, SL, ER = 'lantern[hanging=false]', 'soul_lantern[hanging=false]', 'end_rod[facing=up]'
# reino: (cobertura, materiales, remate, luz del remate, motivo del borde, bloque de luz, hito)
T = dict(
 inverted_graveyard=('lapida', ('stone_bricks', 'mossy_stone_bricks'), 'chiseled_stone_bricks', SL, 'moss_block', 'verdant_froglight', 'cruz'),
 crimson_loom=('carrete', ('white_wool', 'white_concrete'), 'dark_oak_planks', L_, 'red_wool', 'shroomlight', 'aguja'),
 eclipse_hourglass=('muro', ('cut_sandstone', 'smooth_sandstone'), 'chiseled_sandstone', L_, 'orange_terracotta', 'ochre_froglight', 'arco'),
 frozen_tsunami=('cristal', ('packed_ice', 'blue_ice'), 'snow_block', SL, 'snow_block', 'sea_lantern', 'aguja'),
 drowned_bloom=('roca', ('moss_block', 'mossy_cobblestone'), 'pink_concrete', L_, 'pink_terracotta', 'pearlescent_froglight', 'arco'),
 hurricane_eye=('pilar', ('quartz_bricks', 'calcite'), 'waxed_oxidized_copper', SL, 'waxed_oxidized_cut_copper', 'sea_lantern', 'columna'),
 titan_palm=('cristal', ('obsidian', 'polished_blackstone'), 'crying_obsidian', SL, 'crying_obsidian', 'pearlescent_froglight', 'monolito'),
 star_forge=('caja', ('polished_blackstone_bricks', 'polished_basalt[axis=y]'), 'chiseled_polished_blackstone', L_, 'red_nether_bricks', 'shroomlight', 'columna'),
 shattered_choir=('cristal', ('blue_stained_glass', 'magenta_stained_glass'), 'bone_block', ER, 'bone_block', 'pearlescent_froglight', 'arco'),
 devourer_eye=('costilla', ('black_concrete', 'obsidian'), 'purple_concrete', ER, 'crying_obsidian', 'pearlescent_froglight', 'aguja'),
 moth_moon=('roca', ('calcite', 'white_terracotta'), 'bone_block', ER, 'orange_terracotta', 'ochre_froglight', 'aguja'),
 bottle_sea=('caja', ('spruce_planks', 'dark_oak_planks'), 'spruce_log[axis=y]', L_, 'dark_oak_log[axis=y]', 'sea_lantern', 'columna'),
 spore_cosmos=('seta', ('red_mushroom_block', 'pink_terracotta'), 'mushroom_stem', ER, 'crimson_nylium', 'shroomlight', 'aguja'),
 inside_the_watch=('caja', ('waxed_cut_copper', 'waxed_copper_block'), 'waxed_exposed_copper', L_, 'waxed_cut_copper', 'shroomlight', 'monolito'),
 endless_harvest=('caja', ('hay_block[axis=y]', 'hay_block[axis=x]'), 'carved_pumpkin[facing=north]', L_, 'packed_mud', 'ochre_froglight', 'cruz'),
 amber_heart=('cristal', ('honeycomb_block', 'orange_terracotta'), 'orange_stained_glass', L_, 'brown_terracotta', 'ochre_froglight', 'aguja'),
 last_act=('caja', ('dark_oak_planks', 'red_terracotta'), 'red_wool', L_, 'red_wool', 'ochre_froglight', 'arco'),
 inverted_river=('muro', ('prismarine_bricks', 'dark_prismarine'), 'prismarine', SL, 'cyan_terracotta', 'sea_lantern', 'arco'),
 worm_gullet=('costilla', ('bone_block', 'bone_block'), 'nether_wart_block', L_, 'nether_wart_block', 'shroomlight', 'aguja'),
 orrery=('pilar', ('polished_deepslate', 'deepslate_tiles'), 'waxed_cut_copper', ER, 'waxed_cut_copper', 'pearlescent_froglight', 'monolito'),
 hall_of_mirrors=('cristal', ('light_blue_stained_glass', 'white_stained_glass'), 'light_gray_concrete', ER, 'light_gray_concrete', 'sea_lantern', 'monolito'),
 paper_storm=('caja', ('white_wool', 'white_concrete'), 'black_concrete', L_, 'gray_concrete', 'pearlescent_froglight', 'monolito'),
 aurora_tundra=('roca', ('snow_block', 'packed_ice'), 'blue_ice', SL, 'packed_ice', 'verdant_froglight', 'aguja'),
 jade_canopy=('muro', ('dark_prismarine', 'waxed_oxidized_cut_copper'), 'red_terracotta', L_, 'red_terracotta', 'verdant_froglight', 'columna'),
 sky_of_feathers=('pilar', ('smooth_sandstone', 'cut_sandstone'), 'red_terracotta', L_, 'cyan_terracotta', 'ochre_froglight', 'columna'),
 sakura_void=('roca', ('andesite', 'mossy_cobblestone'), 'moss_block', L_, 'pink_terracotta', 'pearlescent_froglight', 'arco'),
 midnight_trench=('roca', ('dark_prismarine', 'deepslate'), 'prismarine_bricks', SL, 'prismarine_bricks', 'sea_lantern', 'aguja'),
 reef_dome=('coral', ('pink_concrete', 'pink_terracotta'), 'smooth_sandstone', SL, 'orange_terracotta', 'sea_lantern', 'columna'),
 prism=('cristal', ('purple_stained_glass', 'light_blue_stained_glass'), 'purpur_block', ER, 'purpur_block', 'pearlescent_froglight', 'aguja'),
 the_scaffold=('caja', ('spruce_planks', 'dark_oak_planks'), 'polished_deepslate', L_, 'red_terracotta', 'shroomlight', 'cruz'),
 infected_vein=('roca', ('nether_wart_block', 'red_terracotta'), 'green_terracotta', SL, 'green_terracotta', 'verdant_froglight', 'aguja'),
 marble_crowd=('pilar', ('smooth_quartz', 'quartz_bricks'), 'chiseled_quartz_block', L_, 'cut_sandstone', 'ochre_froglight', 'columna'),
 whale_fall=('costilla', ('bone_block', 'calcite'), 'light_blue_terracotta', SL, 'light_blue_terracotta', 'sea_lantern', 'arco'),
 lullaby=('cubos', ('pink_concrete', 'light_blue_concrete'), 'yellow_concrete', L_, 'light_blue_concrete', 'pearlescent_froglight', 'monolito'),
 dragon_sky=('muro', ('deepslate_bricks', 'cracked_deepslate_bricks'), 'bone_block', SL, 'bone_block', 'ochre_froglight', 'columna'),
 curtain_call=('cristal', ('nether_wart_block', 'black_terracotta'), 'red_concrete', L_, 'black_terracotta', 'shroomlight', 'arco'),
 upside_garden=('seta', ('warped_wart_block', 'warped_nylium'), 'warped_stem[axis=y]', SL, 'orange_terracotta', 'shroomlight', 'aguja'),
 volcano_choir=('basalto', ('basalt[axis=y]', 'polished_basalt[axis=y]'), 'shroomlight', L_, 'orange_terracotta', 'shroomlight', 'aguja'),
 blood_moon=('lapida', ('polished_blackstone_bricks', 'red_nether_bricks'), 'chiseled_polished_blackstone', L_, 'red_nether_bricks', 'shroomlight', 'aguja'),
 sea_of_gold=('muro', ('polished_blackstone_bricks', 'cracked_polished_blackstone_bricks'), 'chiseled_polished_blackstone', L_, 'polished_blackstone', 'ochre_froglight', 'columna'),
 endless_rail=('caja', ('dark_oak_planks', 'polished_deepslate'), 'iron_bars', L_, 'red_terracotta', 'ochre_froglight', 'columna'),
 hall_of_doors=('muro', ('polished_deepslate', 'deepslate_bricks'), 'crying_obsidian', SL, 'crying_obsidian', 'pearlescent_froglight', 'arco'),
 nebula=('cristal', ('purple_stained_glass', 'pink_stained_glass'), 'purpur_block', ER, 'purpur_block', 'pearlescent_froglight', 'monolito'),
 non_euclid=('cubos', ('smooth_quartz', 'black_concrete'), 'sea_lantern', ER, 'gray_concrete', 'sea_lantern', 'monolito'),
 field_of_faces=('roca', ('calcite', 'smooth_quartz'), 'gray_concrete', SL, 'gray_concrete', 'sea_lantern', 'columna'),
 checkmate=('pilar', ('smooth_quartz', 'polished_blackstone'), 'chiseled_quartz_block', L_, 'polished_blackstone', 'sea_lantern', 'columna'),
 heartbeat=('costilla', ('deepslate', 'cobbled_deepslate'), 'sculk', SL, 'cyan_terracotta', 'verdant_froglight', 'aguja'),
 last_second=('cubos', ('white_concrete', 'light_gray_concrete'), 'red_concrete', ER, 'red_concrete', 'ochre_froglight', 'monolito'),
 corona=('basalto', ('polished_blackstone', 'blackstone'), 'shroomlight', L_, 'orange_concrete', 'shroomlight', 'aguja'),
 blueprint=('cubos', ('blue_concrete', 'light_blue_concrete'), 'white_concrete', ER, 'white_concrete', 'sea_lantern', 'monolito'))
# version gastada de cada material del suelo: el mosaico se sigue leyendo
WORN = dict(stone_bricks='cracked_stone_bricks', cut_sandstone='sandstone', smooth_sandstone='sandstone', packed_ice='blue_ice', smooth_quartz='calcite', calcite='diorite', polished_blackstone='blackstone', polished_blackstone_bricks='cracked_polished_blackstone_bricks', obsidian='blackstone', polished_deepslate='cobbled_deepslate', deepslate_bricks='cracked_deepslate_bricks', deepslate='cobbled_deepslate', prismarine_bricks='prismarine', dark_prismarine='prismarine_bricks', spruce_planks='stripped_spruce_wood', dark_oak_planks='dark_oak_wood', warped_planks='warped_hyphae', snow_block='packed_ice', coarse_dirt='rooted_dirt', hay_block='packed_mud', moss_block='mossy_cobblestone', sand='sandstone', red_nether_bricks='nether_bricks', nether_wart_block='red_terracotta', red_mushroom_block='red_terracotta', sculk='deepslate', bone_block='calcite', purpur_block='purple_terracotta', iron_block='light_gray_concrete', white_wool='white_concrete', red_wool='red_concrete', lapis_block='blue_terracotta',
 **{f'{k}_concrete': f'{k}_terracotta' for k in ('purple', 'magenta', 'pink', 'yellow', 'orange', 'blue', 'red', 'cyan', 'brown', 'green')}, white_concrete='calcite', black_concrete='blackstone', gray_concrete='cobbled_deepslate', light_gray_concrete='andesite')
def alto(k, t, r, s):
    """Perfil de altura de una cobertura: t a lo largo, r hacia el centro, s variante. Siempre convexa y sin rincones."""
    if k == 'muro': return np.where((np.abs(r) <= 1) & (np.abs(t) <= 3.2), np.clip(np.round(2.2 - s * t * .55), 1, 3), 0)
    if k == 'pilar': return np.where(t * t + r * r <= 2.6, 3, np.where((np.abs(r) <= 1) & (s * t > 0) & (np.abs(t) <= 4), 1, 0))
    if k == 'cristal': return np.round(np.maximum.reduce([3.6 - 1.7 * np.hypot(t, r), 2.7 - 1.6 * np.hypot(t - 2 * s, r), 2 - 1.5 * np.hypot(t + 1.8 * s, r)]))
    if k in ('caja', 'cubos'): return np.where((np.abs(r) <= 1) & (np.abs(t) <= 2.2), np.where(s * t > .4, 1, 2 + (k == 'cubos')), 0)
    if k == 'lapida': return np.where((np.abs(r) <= .6) & (np.abs(t) <= 1.6), np.where(np.abs(t) < .6, 3, 2), np.where((np.abs(r) <= 1.2) & (np.abs(t) <= 2.4), 1, 0))
    if k == 'costilla': return np.where((np.abs(r) <= .8) & (np.abs(t) <= 3.4), np.where(np.round(t).astype(int) % 2 == 0, 3, 1), 0)
    if k == 'basalto': return np.where(t * t / 9 + r * r / 2.6 <= 1, 1 + (np.abs(np.round(t * 5 + r * 3 + s)).astype(int) * 7 % 3), 0)
    if k == 'carrete': return np.where((np.abs(r) <= 1.2) & (np.abs(t) <= 2.4), np.where(np.abs(t) > 1.5, 3, 2), 0)
    return np.round(3 * np.sqrt(np.clip(1 - t * t / 8.4 - r * r / 3.8, 0, 1)))
def hito(b, k, x, z, y, h, m, tr, li):
    """Silueta alta y lejana. Solo ocupa huecos."""
    e = 'empty'
    if k == 'aguja': b.cone(x, z, 5, y, h, m, 1.15, only=e); b.cone(x + 5, z + 2, 3, y, h * .55, m, 1.1, only=e); b.box(x, y + h - 2, z, x, y + h + 1, z, li)
    elif k == 'columna':
        b.cyl(x, z, 5, y, y + 2, tr, only=e); b.cyl(x, z, 3, y + 3, y + h - 4, m, only=e); b.cyl(x, z, 4, y + h - 3, y + h - 2, tr, only=e); b.cyl(x, z, 1, y + h - 1, y + h, li, only=e)
        for q in range(y + 9, y + h - 6, 9): b.cyl(x, z, 4, q, q, tr, only=e)
    elif k == 'arco':
        a = math.atan2(z - C, x - C); X, Z = np.ogrid[:b.W, :b.D]; t = -(X - x) * math.sin(a) + (Z - z) * math.cos(a); r = (X - x) * math.cos(a) + (Z - z) * math.sin(a); t, r = t[:, None, :], np.abs(r)[:, None, :]
        d = np.where(b.Y < y + h - 9, np.abs(t), np.hypot(t, b.Y - (y + h - 9))); f = (r <= 1.8) & (b.Y >= y) & (b.Y <= y + h + 1); roto = (t > 3) & (b.Y > y + h * .72) & (t + (b.Y % 3) < 9)
        b.set(f & (d <= 9.4) & (d >= 6.6) & ~roto, m, e); b.set(f & (d <= 6.6) & (d >= 6) & (r <= .8) & ~roto, tr, e); b.box(x, y + h - 5, z, x, y + h - 4, z, li, e)
    elif k == 'cruz':
        b.box(x - 1, y, z - 1, x + 1, y + h, z + 1, m, e); s = abs(x - C) < abs(z - C); q = y + int(h * .7)
        b.box(x - 7 * s - 1, q, z - 7 * (not s) - 1, x + 7 * s + 1, q + 2, z + 7 * (not s) + 1, m, e)
        for v in (-1, 1): b.box(x + 7 * v * s, q - 2, z + 7 * v * (not s), x + 7 * v * s, q - 1, z + 7 * v * (not s), li, e)
    else:
        y += h // 4; w = 3
        for i in range(h): c = w - (i < 3) * (3 - i) - (i > h - 4) * (i - h + 4); b.box(x - c, y + i, z - max(0, c - 1), x + c, y + i, z + max(0, c - 1), tr if i % 11 == 5 else m, e)
        b.box(x, y - 3, z, x, y - 1, z, li, e); b.box(x, y + h, z, x, y + h + 1, z, li, e)
# ---- detalle a mano de los cinco suelos mas sosos: mosaico propio y utileria en el borde
def _seg(U, V, x0, y0, x1, y1): t = np.clip(((U - x0) * (x1 - x0) + (V - y0) * (y1 - y0)) / ((x1 - x0) ** 2 + (y1 - y0) ** 2), 0, 1); return np.hypot(U - x0 - t * (x1 - x0), V - y0 - t * (y1 - y0))
def d_cementerio(b, P, U, V, R, A):
    """Losas de tumba en corona y una calavera de hueso en el centro."""
    n = 14; q = ((A - math.pi / 2) * n / (2 * math.pi) + .5) % 1 - .5; w = np.abs(q * 2 * math.pi / n * R); P((R > 11) & (R < 19.4) & (w < 2.4), 'deepslate_tiles'); P((R > 12) & (R < 18.4) & (w < 1.5), 'polished_andesite'); P((R > 12.6) & (R < 17.8) & (w < .5), 'chiseled_deepslate'); P((np.abs(R - 16.2) < .6) & (w < 1.5), 'chiseled_deepslate')
    P(R <= 9.4, 'polished_deepslate'); P(R <= 8.4, 'deepslate_tiles'); u = np.abs(U); P(np.hypot(U / 6.2, (V - 1.5) / 5.2) <= 1, 'bone_block'); P((u <= 3.4) & (V >= -6.4) & (V < -2), 'bone_block'); P(np.hypot((u - 2.7) / 1.7, (V - .8) / 1.8) <= 1, 'black_concrete'); P((u < .6 ) & (V > -2.6) & (V < -.8), 'black_concrete'); P((V > -6.6) & (V < -4) & (u % 2 > .5) & (u < 3.4), 'black_concrete')
    for v in range(-170, 171, 6):  # verja del camposanto, rota a trechos
        a = math.radians(v + 90); x, z = round(C + math.cos(a) * 25.4), round(C + math.sin(a) * 25.4); post = v % 24 == 0
        if (v * 7) % 11 < 2 or b.a[x, b.g - 1, z] <= 1: continue
        b.box(x, b.g, z, x, b.g + (3 if post else 1), z, 'polished_blackstone_bricks' if post else 'iron_bars', 'empty')
def d_tsunami(b, P, U, V, R, A):
    """Olas en escama: abanicos de nieve y hielo que avanzan hacia la entrada."""
    r = 6.
    for i in range(8, -9, -1):
        cy = i * 3.; cx = np.round((U - (i % 2) * r) / (2 * r)) * 2 * r + (i % 2) * r; d = np.hypot(U - cx, V - cy); m = (d <= r + .2) & (V >= cy - 3) & (R <= 20.6); k = np.clip(r + .2 - d, 0, 9)
        P(m, 'packed_ice'); P(m & (k < 1), 'snow_block'); P(m & (k >= 2) & (k < 3), 'light_blue_concrete'); P(m & (k >= 4), 'blue_ice')
def d_palma(b, P, U, V, R, A):
    """Huella dactilar, lineas de la vida y un ojo de amatista."""
    w = np.hypot(U * 1.12, V + 2.4 * np.sin(U * .18)) + .7 * np.sin(A * 3); P((w % 3 < 1) & (R > 6) & (R < 20), 'polished_deepslate')
    for d in (np.abs(np.hypot(U - 19, V + 6) - 15), np.abs(V - 9 - 3.2 * np.sin(U * .16)), np.abs(V - 2 + .32 * U - 2 * np.sin(U * .2)) + 9 * (R < 7)): P((d < .75) & (R < 20.5), 'crying_obsidian')
    P(R <= 7.4, 'obsidian'); P((R <= 7.4) & (R > 6.5), 'purple_concrete'); e = np.abs(V) - 3.6 * (1 - (U / 6.4) ** 2); P((e < .4) & (np.abs(U) < 6.4), 'calcite'); P(np.hypot(U, V) < 3.2, 'amethyst_block'); P((np.abs(U) < 1) & (np.abs(V) < 2.6), 'black_concrete')
def d_cubierta(b, P, U, V, R, A):
    """Rosa de los vientos taraceada en la cubierta y canones por las bandas."""
    P((R <= 18.4) & (R > 17.4), 'stripped_oak_wood'); P((R <= 11.4) & (R > 10.5), 'waxed_oxidized_cut_copper')
    for n, off, L, c1, c2 in ((4, math.pi / 4, 12.5, 'light_blue_concrete', 'blue_terracotta'), (4, 0, 17, 'white_concrete', 'red_terracotta')):
        q = ((A - off) * n / (2 * math.pi) + .5) % 1 - .5; t = q * 2 * math.pi / n; x, y = R * np.cos(t), R * np.sin(t); m = np.abs(y) <= (L - x) * .27 ; m &= np.abs(y) <= x * 1.02 + .3; P(m & (y >= 0), c1); P(m & (y < 0), c2)
    P(R <= 2.6, 'waxed_cut_copper'); P(R <= 1.3, 'sea_lantern')
    for s in (-1, 1):
        for z in (-8, 1, 10):
            x = int(math.sqrt(23.4 ** 2 - z * z)) + 1; g = b.g; xs = sorted((C + s * x, C + s * (x + 5))); b.box(xs[0], g, C + z, xs[1], g + 1, C + z + 1, 'polished_blackstone'); b.box(C + s * (x + 5), g, C + z, C + s * (x + 5), g + 1, C + z + 1, 'chiseled_polished_blackstone'); xa = sorted((C + s * x, C + s * (x + 1))); b.box(xa[0], g - 1, C + z - 1, xa[1], g, C + z + 2, 'dark_oak_planks')
def d_coliseo(b, P, U, V, R, A):
    """Greca romana, espadas cruzadas y estandartes en el podio."""
    K = np.array([[int(c) for c in r] for r in ('100000', '101110', '101010', '100010', '111110')]); n = 17; q = ((A / (2 * math.pi) + .25) % 1) * n; j = np.clip((q % 1 * 6).astype(int), 0, 5); i = np.clip(((R - 14.6) / 1.0).astype(int), 0, 4); band = (R >= 14.6) & (R < 19.6); P(band, 'smooth_sandstone'); P(band & (K[i, j] > 0), 'red_terracotta'); P((R >= 13.6) & (R < 14.6), 'brown_terracotta')
    P(np.sin(U * .7 + 1) * np.sin(V * .6) + .5 * np.sin(U * 1.3 + V) > 1.05, 'red_sandstone')
    for s in (-1, 1): f = _seg(U, V, -7.5 * s, 8, 6.5 * s, -7); P(f < 1.1, 'gray_concrete'); P(f < .55, 'light_gray_concrete'); P(_seg(U, V, 1.6 * s, -5.6, 6.6 * s, -1.2) < .8, 'brown_terracotta'); P(_seg(U, V, 5 * s, -5.4, 7.6 * s, -8.2) < .8, 'dark_oak_wood')
    for i in range(18):
        a = (i + .5) * math.pi / 9
        if math.sin(a) < -.9: continue
        for t in (-1, 0, 1): x, z = round(C + math.cos(a) * 25 - math.sin(a) * t), round(C + math.sin(a) * 25 + math.cos(a) * t); b.box(x, b.g + 1 + (t == 0) * -1, z, x, b.g + 6, z, 'red_wool' if t else 'yellow_wool' if i % 2 else 'white_wool', 'empty')
DETALLE = dict(inverted_graveyard=d_cementerio, frozen_tsunami=d_tsunami, titan_palm=d_palma, bottle_sea=d_cubierta, marble_crowd=d_coliseo)
def polish(b):
    """Se llama al cerrar cada reino. No toca la altura del suelo, ni la zona sellada, ni el altar."""
    kind, m, tr, lamp, motif, li, far = T[b.name]; g = b.g; rng = np.random.default_rng(7000 + sum(map(ord, b.name))); mat = [(m[0], 3), (m[1], 2)] if m[0] != m[1] else m[0]
    U, V = np.mgrid[-C:b.W - C, -C:b.D - C].astype(float); R, A = np.hypot(U, V), np.arctan2(V, U); fl = b.a[:, g - 1, :]; seal = (np.abs(U) <= 5) & (np.abs(V) <= 5) | (np.abs(U) <= 6) & (np.abs(V + 17) <= 4); free = (R <= 22.3) & ~seal & (fl > 1)
    if b.name in DETALLE:
        ok = (R <= 22) & (fl > 1); ok[C, C - 21] = False
        def P(q, mt): fl[np.broadcast_to(q, R.shape) & ok] = b.id(mt)
        DETALLE[b.name](b, P, U, V, R, A)
        for i in range(12): b.put(round(C + math.cos(i * math.pi / 6 + .26) * 15), g - 1, round(C + math.sin(i * math.pi / 6 + .26) * 15), li)
    # desgaste a manchas: cada bloque pasa a su version gastada
    n = np.sin(U * .43 + rng.random() * 6) * np.sin(V * .39 + rng.random() * 6) + .5 * np.sin(U * .9 - V * .7 + rng.random() * 6); w = free & (n > .45) & (rng.random(R.shape) < .5)
    # grietas quebradas que salen del centro
    for i in range(5):
        a = rng.random() * 6.283; r = 7.
        while r < 21: x, z = round(C + math.cos(a) * r), round(C + math.sin(a) * r); w[x, z] = free[x, z]; r += .8; a += (rng.random() - .5) * .22
    for i, nm in enumerate(list(b.pal)):
        q = WORN.get(nm.split('[')[0])
        if q: fl[w & (fl == i)] = b.id(q)
    # borde: anillo doble con dientes del motivo y luces embutidas
    k = 32; ph = ((A + math.pi) * k / (2 * math.pi)) % 1; fl[free & (R > 21.3)] = b.id(motif); fl[free & (R > 19.8) & (R <= 21.3) & (np.abs(ph - .5) < .2)] = b.id(motif)
    # farolas sobre el borde exterior, fuera del ruedo
    for i in range(16):
        a = (i + .5) * math.pi / 8; x, z = round(C + math.cos(a) * 23.4), round(C + math.sin(a) * 23.4)
        if math.sin(a) < -.95 or fl[x, z] <= 1 or (b.a[x, g:g + 4, z] > 1).any(): continue
        h = 2 if i % 2 else 1; b.box(x, g, z, x, g + h - 1, z, m[0]); b.put(x, g + h, z, tr if i % 2 and tr != 'iron_bars' else m[1]); b.put(x, g + h + 1, z, lamp)
    # coberturas bajas: radio 14-16, nunca delante de la entrada
    n = 5 + int(rng.random() * 2); a0 = math.pi / 2 + (rng.random() - .5) * .3
    for i in range(n):
        a = a0 + (i - (n - 1) / 2) * (4.3 / (n - 1)); r0 = 14.6 + rng.random() * 1.4; cx, cz = C + math.cos(a) * r0, C + math.sin(a) * r0; s = -1 if rng.random() < .5 else 1
        t = -(U + C - cx) * math.sin(a) + (V + C - cz) * math.cos(a); r = (U + C - cx) * math.cos(a) + (V + C - cz) * math.sin(a); h = np.where((np.abs(t) < 5) & (np.abs(r) < 3.5) & (R > 11.5) & (R < 18.5) & (np.abs(U) > (V < 0) * 4.5) & (fl > 1), alto(kind, t, r, s), 0).astype(int)
        col = h[:, None, :]; b.set((b.Y >= g) & (b.Y < g + col), mat); top = np.argwhere(h == h.max())
        if h.max() <= 0: continue
        x, z = top[np.argmin(np.hypot(top[:, 0] - cx, top[:, 1] - cz))]; y = g + int(h.max()); b.set((b.Y == g + col - 1) & (col >= 2) & (np.abs(np.round(t))[:, None, :] % 2 == 0), tr) if tr != 'iron_bars' else None
        if i % 2 == 0: b.put(x, y, z, lamp)
    # hitos: los sitios mas despejados del horizonte
    H = min(b.H - g - 6, 46); best = []
    for i in range(24):
        a = i * math.pi / 12 + .13; r = 60 + i % 3 * 3; x, z = round(C + math.cos(a) * r), round(C + math.sin(a) * r)
        if math.sin(a) < -.97: continue
        best.append((float((b.a[max(0, x - 6):x + 7, g:g + H, max(0, z - 6):z + 7] > 1).mean()), i, x, z))
    use = []
    for o, i, x, z in sorted(best):
        if o < .04 and len(use) < 5 and all(min((i - j) % 24, (j - i) % 24) >= 4 for j in use): use.append(i); y = max(1, g - 26 + i % 4 * 5); hito(b, far, x, z, y, g - y + 16 + (i * 7) % max(1, H - 18), mat, tr if tr not in ('iron_bars', 'carved_pumpkin[facing=north]') else m[1], li)
    return b
