"""Reinos 10-49: cada sala de jefe es otro mundo. Arena r=22 centrada en (75,75), todo lo demas es horizonte."""
import sys
from dkit import *
from realms import new, finish as finish_, disc, polar, C, SZ
def R_(i, name, H, g): b = new(name, H, g, 200 + i); b.n = i; return b
def isle(b, r, d, mat, top, wob=2.5, k=5, cx=C, cz=C, y=None):
    y = b.g - 1 if y is None else y; R, A = polar_(b, cx, cz); w = r + wob * np.sin(A * k + cx) + wob * .6 * np.sin(A * (2 * k + 1)); b.set((R <= w) & (b.Y < y) & (b.Y >= y - 1 - d * np.clip(1 - R / w, 0, 1) ** .7), mat); b.set((R <= w) & (b.Y == y), top)
def around(n, r, f, a0=0, front=True):
    """Reparte n elementos; deja libre el frente (norte) si front."""
    for i in range(n):
        a = a0 + i * TAU / n
        if front and sin(a) < -.93: continue
        f(i, a, C + cos(a) * r, C + sin(a) * r)
def star(b, n, y0, y1, r0, r1, mats, size=.6):
    for i in range(n): a = i * 2.39996; r = r0 + (r1 - r0) * ((i * 7919) % 101) / 101; ball(b, C + cos(a) * r, y0 + (y1 - y0) * ((i * 6007) % 103) / 103, C + sin(a) * r, size, mats[i % len(mats)], 'empty')
def ringfloor(b, cols, w=2, r=22):
    R, _ = polar(b)
    for i, m in enumerate(cols): b.set((R <= r - i * w) & (b.Y == b.g - 1), m)

# ---- Suelos de arena: un mosaico propio por reino, legible desde el aire y siempre macizo
UU, VV = np.mgrid[-C:SZ - C, -C:SZ - C].astype(float); RR = np.sqrt(UU ** 2 + VV ** 2); AA = np.arctan2(VV, UU); PU = np.abs(UU)
def _el(cx, cy, rx, ry, t=0, u=None):
    """Elipse girada; u=|x| da simetria de espejo. Devuelve q (<1 dentro)."""
    x, y = (PU if u is None else u) - cx, VV - cy; return np.sqrt(((x * cos(t) + y * sin(t)) / rx) ** 2 + ((-x * sin(t) + y * cos(t)) / ry) ** 2)
def _seg(x0, y0, x1, y1, u=None):
    u = PU if u is None else u; dx, dy = x1 - x0, y1 - y0; t = np.clip(((u - x0) * dx + (VV - y0) * dy) / (dx * dx + dy * dy), 0, 1); return np.hypot(u - x0 - t * dx, VV - y0 - t * dy)
def _vor(n, k=1.0, r=23.):
    """Celdas de Voronoi: indice de celda, distancia al centro y al borde."""
    P = [(cos(i * 2.39996 + sin(i * 91.7 * k) * .35) * r * math.sqrt((i + .5) / n), sin(i * 2.39996 + sin(i * 91.7 * k) * .35) * r * math.sqrt((i + .5) / n)) for i in range(n)]; d = np.stack([np.hypot(UU - x, VV - y) for x, y in P]); o = np.sort(d, 0); return d.argmin(0), o[0], o[1] - o[0]
def _petal(n, r0, r1, w, a0=0):
    """n petalos entre r0 y r1: valor <1 dentro."""
    f = np.abs(((AA - a0) * n / TAU) % 1 - .5) * 2; t = np.clip((RR - r0) / (r1 - r0), 0, 1); return np.where((RR >= r0) & (RR <= r1), f / (w * np.sin(t * pi) ** .7 + 1e-3), 9)
def f_moth(P):
    P(RR < 99, [('calcite', 3), ('diorite', 1)]); P(np.abs(RR - 20.5) < 1, 'waxed_cut_copper')
    for q in (_el(10, 6, 10.5, 6.6, .55), _el(6.5, -8, 8.4, 5.2, -.75)): P(q < 1, 'brown_wool'); P(q < .86, 'orange_terracotta'); P(q < .66, 'white_terracotta')
    for x, y, r in ((11, 7.5, 3.4), (7.5, -9, 2.4)): d = np.hypot(PU - x, VV - y); P(d < r, 'black_concrete'); P(d < r - 1, 'yellow_terracotta'); P(d < r - 2, 'ochre_froglight')
    P(_el(0, -1, 1.7, 10) < 1, 'dark_oak_wood'); P(_seg(0, 9, 5, 17) < .7, 'dark_oak_wood')
def f_cap(P):
    P(RR < 99, 'red_mushroom_block'); i, d, e = _vor(26, 1.02); P(d < 1.1 + (i * 7 % 5) * .42, 'mushroom_stem'); P(RR < 8, 'crimson_nylium'); P(_petal(16, 7, 13, .5) < 1, 'pink_terracotta'); P(np.abs(RR - 7.5) < .7, 'mushroom_stem'); P(RR < 2.6, 'shroomlight')
def f_crop(P):
    P(RR < 99, [('coarse_dirt', 3), ('packed_mud', 1)]); P(((RR % 4) < 1.4) & (RR < 21), 'hay_block[axis=y]')
    for i in range(6):
        a = i * TAU / 6; d = np.hypot(UU - cos(a) * 13, VV - sin(a) * 13); P(d < 6, 'coarse_dirt'); P(np.abs(d - 5) < .8, 'hay_block[axis=y]'); P(d < 2, 'orange_concrete')
    P(RR < 5.6, 'coarse_dirt'); P(np.abs(RR - 4.5) < .8, 'hay_block[axis=y]'); P(RR < 1.6, 'shroomlight')
def f_comb(P):
    hx = np.stack([np.where(np.abs(k) < 99, np.hypot(UU - x, VV - y), 0) for k, (x, y) in enumerate([(7.5 * (i + (j % 2) * .5), 6.5 * j) for j in range(-4, 5) for i in range(-4, 5)])]); i = hx.argmin(0); o = np.sort(hx, 0); e = o[1] - o[0]; h = i * 7 % 5
    P(RR < 99, 'honeycomb_block'); [P((e > 1.3) & (h == k), m) for k, m in enumerate(('orange_terracotta', 'yellow_terracotta', 'orange_concrete', 'waxed_cut_copper', 'brown_terracotta'))]; P((o[0] < 2) & (h == 1), 'gold_block'); P((o[0] < 1.3) & (h == 2), 'shroomlight'); P(np.abs(RR - 21) < .8, 'gold_block')
def f_stage(P):
    P(RR < 99, 'dark_oak_planks'); P((np.floor((UU + 60) / 3) % 2 == 0), 'spruce_planks'); f = np.abs((AA * 8 / TAU) % 1 - .5) * 2; P(RR < 6 + 11 * f ** 1.6, 'red_terracotta'); P(RR < 4.6 + 10 * f ** 2.2, 'gold_block'); P(RR < 3.5 + 8 * f ** 3, 'dark_oak_planks'); P(np.abs(RR - 20) < .8, 'gold_block'); P(RR < 4.4, 'white_concrete'); P((np.abs(PU - 2) < 1) & (np.abs(VV - 1.2) < .8) | (np.abs(VV + 2.4 - .4 * PU) < .6) & (PU < 3), 'black_concrete')
def f_vortex(P):
    P(RR < 99, 'dark_prismarine'); s = np.sin(AA * 3 + 7 * np.log(RR + 2)); P(s > .1, 'prismarine_bricks'); P(s > .75, 'prismarine'); P(np.abs(s) < .12, 'cyan_concrete'); P(RR < 3.5, 'sea_lantern'); P(RR < 2, 'black_concrete')
def f_maw(P):
    P(RR < 99, [('red_terracotta', 3), ('nether_wart_block', 1)])
    for r0, n in ((21.5, 26), (14.5, 18), (8, 11)): f = np.abs(((AA + r0) * n / TAU) % 1 - .5) * 2; P((RR < r0) & (RR > r0 - 1.6), 'crimson_nylium'); P((RR < r0 - 1) & (RR > r0 - 5.2 * f), 'bone_block')
    P(RR < 3, 'black_concrete')
def f_shatter(P):
    i, d, e = _vor(34, 1.31); [P(i % 5 == k, m) for k, m in enumerate(('smooth_quartz', 'light_gray_concrete', 'white_concrete', 'light_blue_terracotta', 'light_blue_concrete'))]; P(e < .9, 'iron_block'); P(np.abs(np.sin(AA * 3.5 + .3 * np.sin(RR))) * RR < .9, 'gray_concrete'); P(RR < 2.5, 'white_concrete')
def f_flake(P):
    P(RR < 99, 'snow_block'); P(np.sin(RR * .5) > .7, 'packed_ice')
    for i in range(6):
        a = i * pi / 3 + pi / 6; t = UU * cos(a) + VV * sin(a); w = np.abs(-UU * sin(a) + VV * cos(a)); P((t > 0) & (w < 1) & (t < 20), 'blue_ice')
        for k, L in ((7, 4), (12, 6), (17, 3)): P((np.abs(t - k - w * .6) < .9) & (w < L), 'blue_ice')
    h = np.max([np.abs(UU * cos(k * pi / 3) + VV * sin(k * pi / 3)) for k in range(3)], 0); P(np.abs(h - 4.5) < .8, 'light_blue_concrete'); P(RR < 1.7, 'sea_lantern')
def f_jade(P):
    P(RR < 99, 'mossy_stone_bricks'); f = (np.floor((AA + pi) * 24 / TAU) % 2); P((RR < 21) & (RR > 17), 'dark_prismarine'); P((RR < 20) & (RR > 18) & (f == 0), 'waxed_oxidized_cut_copper'); g_ = _petal(8, 7, 17, .8, pi / 8); P(g_ < 1, 'gold_block'); P(g_ < .7, 'emerald_block'); P(_petal(8, 9, 17, .6, 0) < 1, 'red_terracotta')
    P(RR < 8.6, 'gold_block'); P(RR < 7.6, 'waxed_oxidized_cut_copper'); P((np.abs(PU - 3) < 1.5) & (np.abs(VV - 1.6) < 1), 'verdant_froglight'); P((np.abs(VV + 3.4) < 1.1) & (PU < 4.2), 'dark_prismarine'); P((np.abs(VV + 3.4) < .6) & (PU.astype(int) % 2 == 0) & (PU < 4), 'bone_block'); P((PU < 1) & (VV > -2) & (VV < 3), 'gold_block')
def f_feather(P):
    P(RR < 99, 'smooth_sandstone')
    for r0, r1, n, ms, a in ((10, 23, 18, ('red_terracotta', 'yellow_terracotta', 'cyan_terracotta'), 0), (4, 14, 12, ('cyan_terracotta', 'lime_terracotta', 'red_terracotta'), .1)):
        q = _petal(n, r0, r1, .95, a); k = np.floor(((AA - a) * n / TAU) % n).astype(int) % len(ms); [P((q < 1) & (k == j), m) for j, m in enumerate(ms)]; P((q < .16) & (RR < r1 - 2), 'gold_block'); P((RR > r1 - 4.5) & (q < .55), 'black_terracotta')
    P(RR < 5, 'gold_block'); P(RR < 3.6, 'red_terracotta'); P(RR < 1.7, 'shroomlight')
def f_zen(P):
    S_ = [(0, 0, 7), (-14, 8, 2.6), (13, -10, 3), (12, 12, 2), (-11, -12, 2.2)]; d = np.min([np.hypot(UU - x, VV - y) - r for x, y, r in S_], 0); P(RR < 99, 'white_concrete'); P((d % 2.6) < 1, 'light_gray_concrete')
    for x, y, r in S_[1:]: P(np.hypot(UU - x, VV - y) < r, 'andesite'); P(np.hypot(UU - x, VV - y) < r - 1.1, 'moss_block')
    P(RR < 7.4, 'white_concrete'); f = np.abs(((AA + .3) * 5 / TAU) % 1 - .5) * 2; P(RR < 7.2 * (1 - f) ** .45, 'pink_concrete'); P((f < .12) & (RR < 4.6), 'magenta_concrete'); P(RR < 1.6, 'ochre_froglight')
    for x, y, a in ((-6, 13, .4), (8, 5.5, 2), (-15, -3, 1), (4, -15, .2), (17, 1, 1.4)): P(_el(x, y, 1.9, .9, a, UU) < 1, 'pink_concrete')
def f_abyss(P):
    P(RR < 99, 'black_concrete'); i, d, e = _vor(60, 1.0); P((d < .8) & (i % 4 == 0), 'sea_lantern'); w = np.sin(AA * 9 + 1.6 * np.sin(RR * .55)); P((w > .6) & (RR > 6) & (RR < 21), 'dark_prismarine'); P((w > .9) & (RR > 7) & (RR < 20), 'cyan_concrete'); P(RR < 7.2, 'dark_prismarine'); P(RR < 6, 'cyan_terracotta'); P(RR < 4.6, 'prismarine_bricks'); P(_el(0, 0, 1.3, 4.6) < 1, 'black_concrete')
def f_shell(P):
    P(RR < 99, 'smooth_sandstone'); y = VV + 14; r = np.hypot(UU, y); a = np.arctan2(UU, y); rib = np.cos(a * 15); m = (np.abs(a) < 1.22) & (r < 29 + 1.4 * rib); P(m, 'pink_terracotta'); P(m & (rib > .2), 'pink_concrete'); P(m & (np.abs((r % 6) - 1) < .7), 'white_terracotta'); P((PU < 6 - np.abs(VV + 15) * .7) & (np.abs(VV + 15) < 3.5), 'pink_concrete'); P(np.hypot(UU, VV + 5) < 3, 'smooth_quartz'); P(np.hypot(UU, VV + 5) < 1.8, 'pearlescent_froglight'); P(RR > 21, 'dark_prismarine')
def f_kaleido(P):
    f = np.abs((AA * 6 / TAU) % 1 - .5) * TAU / 6; x, y = RR * np.cos(f), RR * np.sin(f); k = (np.floor(x / 3.4) * 3 + np.floor((x * .5 + y * .9) / 3.1) * 5 + np.floor(y / 2.6) * 2).astype(int) % 6; [P(k == j, m) for j, m in enumerate(('purple_concrete', 'amethyst_block', 'magenta_concrete', 'light_blue_concrete', 'white_concrete', 'purpur_block'))]; P(y < .7, 'smooth_quartz'); P(np.abs(x - 19.5) < .8, 'smooth_quartz'); P(RR < 2.4, 'pearlescent_froglight')
def f_scaffold(P):
    P(RR < 99, 'dark_oak_planks'); k = np.floor((UU + 90) / 3).astype(int); P(k % 3 == 0, 'spruce_planks'); P(((UU + 90) % 3 < 1) & ((VV + k * 7) % 11 < 1), 'polished_deepslate'); mm = np.maximum(PU, np.abs(VV)); P((mm < 7) & ((mm > 6) | (PU < .6)), 'polished_deepslate')
    w = 1.6 + 1.3 * np.sin(VV * .7) + .6 * np.sin(VV * 1.9); P((np.abs(UU - 1.5 * np.sin(VV * .35)) < w) & (VV > 5), 'red_concrete'); P(np.hypot(UU + 1, VV - 6) < 4.6 + np.sin(AA * 7), 'red_concrete'); P(np.hypot(UU + 1, VV - 6) < 2.4, 'red_nether_bricks'); [P(np.hypot(UU - x, VV - y) < r, 'red_concrete') for x, y, r in ((9, 9, 1.4), (-10, 12, 1.8), (6, -4, 1.1), (-8, 1, 1), (12, 2, .9), (-5, -9, 1))]; [P((np.abs(UU - x) < .6) & (np.abs(VV + 13) < 2.5), 'bone_block') for x in (-14, -12, -10, -8, 8, 10, 12, 14)]; P((np.abs((UU + 11) * .55 - (VV + 13)) < .8) & (np.abs(UU + 11) < 4.5), 'bone_block')
def f_cells(P):
    i, d, e = _vor(30, 1.17); P(RR < 99, 'red_terracotta'); P(e > 1.5, 'nether_wart_block'); P((d < 1.7) & (e > 1.5), 'red_concrete'); s = i % 6 == 2; P(s & (e > 1.5), 'lime_terracotta'); P(s & (e > 1.5) & (d > 2.6), 'green_terracotta'); P(s & (d < 1.7), 'verdant_froglight')
def f_scales(P):
    row = np.floor(VV / 3. + 40); best = np.full(UU.shape, 9.)
    for dr in (0, 1): o = 3.5 * ((row - dr) % 2); cx = np.round((UU - o) / 7) * 7 + o; d = np.hypot(UU - cx, VV - (row - dr - 40) * 3) / 4.1; best = np.where((best > 1) & (d < 1), d, best)
    P(RR < 99, 'light_blue_concrete'); P(best < .95, 'smooth_quartz'); P(best < .72, 'light_blue_terracotta'); P(best < .48, 'smooth_quartz'); P(best < .25, 'light_blue_concrete')
    t = np.clip((VV + 13) / 26, 0, 1); X_ = np.abs(UU - 2.4 * np.sin(VV * .17)); b_ = 7.4 * np.sin(np.clip(t * .9 + .05, 0, 1) * pi) ** .8 * (.35 + .65 * t); body = (X_ < b_) & (np.abs(VV) < 14); [P(m, 'blue_concrete') for m in (body, (np.abs(PU - 3.6) < 3) & (np.abs(VV + 13 + PU * .35) < 1.3), _el(8, 3, 6, 1.7, -.7) < 1)]; P(body & (X_ < b_ - 3), 'blue_terracotta'); P((X_ < 1) & body & (VV > -8), 'light_blue_concrete'); P(np.hypot(X_ - 3, VV - 9) < 1, 'white_concrete')
def f_spine(P):
    P(RR < 99, [('deepslate_bricks', 3), ('polished_deepslate', 1)]); th = AA + pi; r = 5 + 12 * th / TAU; q = RR - r; f = np.abs((th * 5.5) % 1 - .5); P((q > 0) & (q < 4.2) & (f < .17), 'bone_block'); P((q < 0) & (q > -3.4) & (f < .17), 'calcite'); P(np.abs(q) < 1.3, 'bone_block'); P(np.hypot(UU + 5, VV - 1) < 3.3, 'bone_block'); P(np.hypot(UU + 5, np.abs(VV - 1) - 1.4) < .8, 'verdant_froglight'); P(np.abs(RR - 21.4) < .6, 'polished_blackstone')
def f_rose(P):
    P(RR < 99, 'crimson_nylium'); e = 19.5 + 1.5 * np.sin(AA * 5); P(RR < e, 'red_concrete')
    for j in range(5, 0, -1):
        r1 = j * 3.7 + 1; a = ((AA + j * .9) * 5 / TAU) % 1; L = r1 * (.82 + .18 * np.sin(a * pi)) + a * 1.6; P(RR < L, 'black_terracotta'); P(RR < L - .9, 'nether_wart_block' if j % 2 else 'red_concrete'); P((RR < L - .9) & (a < .5 / max(j, 1)), 'black_terracotta')
    P(RR < 2, 'shroomlight')
def f_leaves(P):
    P(RR < 99, 'warped_nylium')
    for r0, r1, n, a, m, v in ((9, 22, 6, TAU / 12, 'warped_wart_block', 'cyan_terracotta'), (3, 21.5, 6, 0, 'warped_planks', 'orange_terracotta')):
        q = _petal(n, r0, r1, .78, a); f = (np.abs(((AA - a) * n / TAU) % 1 - .5)) * RR; P(q < 1, m); P((q < 1) & (((RR - f * .9) % 3.4) < .8), v); P((q < 1) & (f < .5), v)
    P(RR < 2.8, 'shroomlight')
def f_basalt(P):
    i, d, e = _vor(80, 1.0); P(RR < 99, 'smooth_basalt'); [P(i % 4 == k, m) for k, m in enumerate(('polished_basalt', 'smooth_basalt', 'polished_blackstone', 'basalt'))]; P((e < .75) & ((i * 13 % 7) < 5), 'orange_concrete'); P((e < .45) & (np.sin(AA * 5) > .2), 'shroomlight'); P((RR < 5.5) & (RR > 4), 'orange_concrete'); P(RR < 4, 'polished_blackstone')
def f_window(P):
    P(RR < 99, 'polished_blackstone'); q = _petal(12, 11, 20.5, .8); P(q < 1, 'red_nether_bricks'); P(q < .62, 'red_concrete'); P(np.abs(RR - 21.3) < .6, 'red_nether_bricks'); P(RR < 11, 'red_concrete'); P(RR < 1, 'red_concrete')
    P((PU < 9.6) & (VV < 3 + 1.9 * np.sin(PU * .8)) & (VV > -2.6 + 2.6 * np.abs(np.sin(PU * .68))), 'black_concrete'); P(_el(0, 0, 1.6, 3.6) < 1, 'black_concrete'); P((np.abs(PU - 1.2) < .6) & (np.abs(VV - 4) < 1.1), 'black_concrete'); P((np.abs(PU - 1) < .5) & (np.abs(VV - 2) < .5), 'shroomlight')
def f_coin(P):
    K = 'polished_blackstone'; P(RR < 99, 'gold_block'); P(np.abs(RR - 19.3) < 1.3, K); P((np.abs(RR - 19.3) < 1.1) & ((AA * 32 / TAU) % 1 < .55), 'raw_gold_block'); P((RR < 17) & (((UU + VV) % 4) < 1), 'raw_gold_block'); P(_el(0, 3, 9.4, 8.8) < 1, K); P((PU < 5.2) & (VV < -2) & (VV > -10), K); P(_el(0, 3, 8, 7.4) < 1, 'raw_gold_block'); P((PU < 4.2) & (VV < -2) & (VV > -9), 'raw_gold_block'); P(np.hypot(PU - 3.6, VV - 3) < 2.5, K); P(np.hypot(PU - 3.6, VV - 3) < 1.3, 'emerald_block'); P((PU < 1.3 - (VV + 1) * .5) & (np.abs(VV + 1.6) < 1.3), K); P((PU < 4) & (VV < -5) & (VV > -9) & ((PU + .5).astype(int) % 2 == 1), K)
def f_turntable(P):
    P(RR < 99, 'polished_deepslate'); P(np.floor(RR / 1.5) % 3 == 0, 'polished_blackstone')
    for k in range(4):
        a = k * pi / 4; t = UU * cos(a) + VV * sin(a); w = np.abs(-UU * sin(a) + VV * cos(a)); m = RR > 9; P(m & (w < 4) & ((t % 3) < 1.1), 'dark_oak_planks'); P(m & (np.abs(w - 2.6) < .6), 'iron_block')
    P(np.abs(RR - 9.5) < 1, 'waxed_cut_copper'); P(RR < 8.6, 'polished_blackstone'); P((PU < 4) & (RR < 8.6) & ((VV % 3) < 1.1), 'dark_oak_planks'); P((np.abs(PU - 2.6) < .6) & (RR < 8.6), 'iron_block'); P(np.abs(RR - 21) < .7, 'orange_concrete')
def f_keyhole(P):
    k = np.floor((AA + pi) * 12 / TAU).astype(int) % 12; f = np.abs(((AA + pi) * 12 / TAU) % 1 - .5) * TAU / 12 * RR; e = RR * .26; P(RR < 99, 'polished_deepslate'); cs = ('red_concrete', 'light_blue_concrete', 'lime_concrete', 'purple_concrete', 'orange_concrete', 'white_concrete'); P((RR > 11) & (RR < 21) & (f < e - .8), 'obsidian'); [P((RR > 12) & (RR < 20) & (f < e - 1.7) & (k % 6 == j), m) for j, m in enumerate(cs)]; P(np.abs(RR - 9.4) < .9, 'gold_block'); P(RR < 8.4, 'obsidian'); P((np.hypot(UU, VV - 2) < 3.4) | ((PU < 1.4 + (2 - VV) * .22) & (VV < 2) & (VV > -6)), 'pearlescent_froglight')
def f_galaxy(P):
    P(RR < 99, 'black_concrete'); s = np.sin(AA * 2 - 5.2 * np.log(RR + 1.5)); P(s > -.1, 'purple_concrete'); P(s > .35, 'purpur_block'); P(s > .7, 'magenta_concrete'); P(s > .93, 'pink_concrete'); i, d, e = _vor(70, 1.0); P((d < .75) & (i % 3 == 0) & (s < .2), 'pearlescent_froglight'); P(RR < 4, 'pink_concrete'); P(RR < 2.6, 'ochre_froglight')
def f_tragic(P):
    P(RR < 99, [('calcite', 3), ('diorite', 1)]); i, d, e = _vor(40, 1.21); P(e < .6, 'light_gray_concrete'); P(_el(0, 0, 15.6, 20) < 1, 'gray_concrete'); P(_el(0, 0, 14.4, 18.8) < 1, 'smooth_quartz'); P((_el(6, 4, 4.6, 2.4, -.3) < 1), 'black_concrete'); P(_seg(2, 10, 10, 7.5) < 1, 'purpur_block'); m = np.hypot(UU, VV + 13); P((m < 7) & (m > 4) & (VV > -13), 'black_concrete'); P((np.abs(PU - 6) < 1) & (VV < 2.5) & (VV > -12 + PU), 'light_blue_concrete'); P((PU < .9) & (VV < 4) & (VV > -4), 'light_gray_concrete'); P((np.abs(VV + 4) < .6) & (PU < 2.4), 'light_gray_concrete')
def f_veins(P):
    P(RR < 99, [('sculk', 5), ('deepslate', 1)]); w = np.sin(AA * 6 + 2.2 * np.sin(RR * .4)); P((np.sin(AA * 12 + 3 * np.sin(RR * .5)) > .9) & (RR > 11), 'warped_wart_block'); P(w > .86, 'cyan_terracotta')
    r0 = 15 + 5 * np.exp(-((AA - pi / 2) * 14) ** 2) - 3.6 * np.exp(-((AA - pi / 2 - .22) * 14) ** 2); P(np.abs(RR - r0) < 1, 'cyan_concrete'); h = (PU / 6) ** 2 + ((VV + 1.5 - np.sqrt(PU) * 1.9) / 5.6) ** 2; P(h < 1.25, 'deepslate'); P(h < .85, 'cyan_concrete'); P(h < .45, 'warped_wart_block'); P(h < .12, 'sea_lantern')
def f_sun(P):
    P(RR < 99, 'polished_blackstone'); f = np.abs(((AA + .16 * np.sin(RR * .55)) * 12 / TAU) % 1 - .5) * 2; P((RR > 7) & (RR < 21) & (f < 1 - (RR - 7) / 14.5), 'orange_concrete'); P((RR > 7) & (RR < 17) & (f < .8 - (RR - 7) / 12.), 'gold_block'); P(RR < 8.6, 'red_concrete'); P(RR < 7.6, 'gold_block'); P(RR < 6.4, 'black_concrete'); P((np.abs(PU - 2.8) < 1.5) & (np.abs(VV - 1.2) < .8), 'shroomlight'); P((np.abs(VV + 2.6) < .6) & (PU < 2.6), 'orange_concrete')
MOSAIC = dict(moth_moon=f_moth, spore_cosmos=f_cap, endless_harvest=f_crop, amber_heart=f_comb, last_act=f_stage, inverted_river=f_vortex, worm_gullet=f_maw, hall_of_mirrors=f_shatter, aurora_tundra=f_flake, jade_canopy=f_jade, sky_of_feathers=f_feather, sakura_void=f_zen, midnight_trench=f_abyss, reef_dome=f_shell, prism=f_kaleido, the_scaffold=f_scaffold, infected_vein=f_cells, whale_fall=f_scales, dragon_sky=f_spine, curtain_call=f_rose, upside_garden=f_leaves, volcano_choir=f_basalt, blood_moon=f_window, sea_of_gold=f_coin, endless_rail=f_turntable, hall_of_doors=f_keyhole, nebula=f_galaxy, field_of_faces=f_tragic, heartbeat=f_veins, corona=f_sun)
def finish(b, lights, n):
    """Suelo propio del reino y cierre comun de la arena."""
    if b.name in MOSAIC: ok = (RR <= 22) & (b.a[:, b.g - 1, :] > 1); MOSAIC[b.name](lambda m, mat: b.set((np.broadcast_to(m, RR.shape) & ok)[:, None, :] & (b.Y == b.g - 1), mat))
    return finish_(b, lights, n)

def moth_moon():
    b = R_(10, 'moth_moon', 140, 40); g = 40; W = [('cobweb', 1), ('white_wool', 6)]; isle(b, 30, 24, [('tuff', 3), ('calcite', 2)], [('calcite', 3), ('white_wool', 2)]); ringfloor(b, ['calcite', 'smooth_quartz', 'calcite', 'end_stone'], 6)
    # la luna-farol y miles de polillas que la orbitan
    m = (C, 96, C + 30); ball(b, *m, 20, [('ochre_froglight', 4), ('shroomlight', 1)]); [ball(b, m[0] + cos(a) * 14, m[1] + sin(a * 2.3) * 12, m[2] - 16 - abs(cos(a)) * 0, 3 + sin(a), 'end_stone') for a in (0.3, 1.7, 3.2, 4.4, 5.5)]
    def moth(x, y, z, k, a): 
        curve(b, lambda u: (x, y + (u - .5) * 4 * k, z), 8, .6 * k, 'brown_wool')
        for s in (-1, 1): [line(b, (x, y + .5 * k, z), (x + s * cos(a + q) * 5 * k, y + (2.4 - q * 5) * k, z + s * sin(a + q) * 5 * k), .7 * k, ['light_gray_wool', 'white_wool', 'orange_terracotta'][int(q * 6) % 3], 'empty') for q in (0, .16, .33, .5, .66)]
    for i in range(26): a = i * 2.4; r = 26 + i * 5 % 30; moth(m[0] + cos(a) * r, 60 + i * 37 % 66, m[2] - 12 + sin(a) * r * .8, .8 + i % 3 * .4, a)
    around(9, 29, lambda i, a, x, z: (b.box(int(x), g - 2, int(z), int(x), g + 10 + i % 3 * 3, int(z), 'polished_blackstone'), b.box(int(x) - 1, g + 11 + i % 3 * 3, int(z) - 1, int(x) + 1, g + 13 + i % 3 * 3, int(z) + 1, 'ochre_froglight'), b.cone(int(x), int(z), 2, g + 14 + i % 3 * 3, 3, 'polished_blackstone')), .2); [curve(b, lambda u: (C + cos(k) * (30 + 34 * u), g + 6 + 40 * u * u, C + sin(k) * (30 + 34 * u)), 60, .7, W) for k in (.5, 1.2, 2.1, 3, 3.9, 5.6)]
    return finish(b, 'ochre_froglight', 10)

def bottle_sea():
    b = R_(11, 'bottle_sea', 120, 36); g = 36; W = [('light_blue_stained_glass', 2), ('blue_stained_glass', 3), ('cyan_stained_glass', 1)]; R, A = polar(b)
    # botella tumbada a lo largo de z: vidrio, corcho, y el mar dentro
    q = np.sqrt((b.X - C) ** 2 + (b.Y - 58) ** 2); prof = np.where(b.Z < 112, 48, np.clip(48 - (b.Z - 112) * 1.6, 13, 48)); prof = np.where(b.Z < 14, 48 - (14 - b.Z) * 2.2, prof); inb = (b.Z >= 4) & (b.Z <= 146); b.set(inb & (q <= prof) & (q > prof - 1.5), 'glass'); b.set(inb & (q <= prof) & (q > prof - 1.5) & (np.abs(((np.arctan2(b.Y - 58, b.X - C) * 10 / TAU) % 1) - .5) < .06), 'green_stained_glass'); b.set((b.Z >= 138) & (q <= 11), [('oak_planks', 2), ('stripped_oak_wood', 2)])
    wave = 3.5 * np.sin(b.X * .13 + b.Z * .1) + 3 * np.sin(b.Z * .21); far = np.clip((R - 26) / 14., 0, 1); b.set(inb & (q < prof - 1.4) & (b.Y < g - 3 + (wave + 3) * far) & (b.Y > g - 12 + wave * .3), W); b.set(inb & (q < prof - 1.4) & (b.Y <= g - 11), 'blue_concrete')
    # la cubierta: medio barco como arena
    b.cyl(C, C, 24, g - 4, g - 1, [('spruce_planks', 4), ('dark_oak_planks', 2)]); b.cyl(C, C, 24, g - 5, g - 5, 'dark_oak_wood'); b.set((R <= 22) & (b.Y == g - 1) & (b.X % 5 == 0), 'dark_oak_planks'); [b.box(*(lambda p: (p[0], g, p[1], p[0], g + 1, p[1]))((round(C + cos(a) * 24), round(C + sin(a) * 24))), 'dark_oak_wood') for a in np.arange(0, TAU, .13) if sin(a) > -.93]
    for z, s in ((C + 25, 1),): curve(b, lambda u: (C, g + 44 * u, z), 60, 1.6, 'dark_oak_wood'); [b.set((np.abs(b.X - C) <= w) & (b.Y >= y) & (b.Y <= y + 9) & (np.abs(b.Z - z - 2 - 3 * np.sin((b.Y - y) / 9. * pi)) < .8) & (np.sin(b.X * 1.1) + np.sin(b.Y * .8) < 1.4), 'white_wool') for w, y in ((20, g + 14), (15, g + 27))]
    # tentaculo-serpiente marina que asoma y mensaje enrollado
    [curve(b, lambda u: (C + s * (36 + 6 * sin(u * 5)), g - 6 + 34 * sin(u * 2.4), C - 10 + 40 * u), 70, lambda u: 3.4 - 2 * u, [('dark_prismarine', 2), ('prismarine', 1)]) for s in (-1, 1)]; line(b, (C - 20, g + 2, 118), (C + 12, g + 6, 120), 3.5, [('white_terracotta', 1), ('calcite', 2)]); star(b, 20, 84, 100, 5, 30, ['sea_lantern']); return finish(b, 'sea_lantern', 11)

def spore_cosmos():
    b = R_(12, 'spore_cosmos', 140, 44); g = 44; ST = 'mushroom_stem'; caps = ['red_mushroom_block', 'brown_mushroom_block', 'warped_wart_block', 'pink_wool', 'purple_wool']; isle(b, 28, 26, [('mycelium', 2), ('packed_mud', 2), ('mushroom_stem', 1)], [('mycelium', 4), ('podzol', 1)], 3); ringfloor(b, ['mycelium', 'red_mushroom_block', 'mushroom_stem', 'crimson_nylium', 'mushroom_stem'], 5)
    def sh(x, y, z, h, r, cap, tilt=0): curve(b, lambda u: (x + tilt * u * u * h * .4, y + h * u, z), int(h * 1.4), lambda u: r * .22 + .4 - r * .06 * u, ST); X = x + tilt * h * .4; b.ell(X, y + h, z, r, r * .62, r, cap, max(1.6, r * .2), int(y + h)); [ball(b, X + cos(q) * r * .7, y + h + r * .42, z + sin(q) * r * .7, max(.6, r * .12), 'white_concrete') for q in np.arange(0, TAU, TAU / 6)]; [b.put(round(X + cos(q) * r * .5), int(y + h) - 1, round(z + sin(q) * r * .5), 'shroomlight') for q in np.arange(.3, TAU, TAU / 5)]
    around(11, 44, lambda i, a, x, z: (isle(b, 7 + i % 3, 9, [('mycelium', 1), ('packed_mud', 1)], 'mycelium', .8, 3, x, z, 30 + i * 13 % 50), sh(x, 31 + i * 13 % 50, z, 12 + i * 5 % 14, 9 + i % 4 * 2, caps[i % 5], .1 * (i % 3 - 1))), .2)
    around(7, 26, lambda i, a, x, z: sh(x, g - 1, z, 7 + i % 3 * 3, 4, caps[(i + 1) % 5]), .5); sh(C, 58, C + 52, 34, 30, 'red_mushroom_block')
    [curve(b, lambda u: (C + cos(k * 1.26 + u * 4) * (30 + 30 * u), 24 + 100 * u, C + sin(k * 1.26 + u * 4) * (30 + 30 * u)), 200, lambda u: .8 + .4 * sin(u * 40), [('magenta_stained_glass', 1), ('pink_stained_glass', 2), ('shroomlight', .15)], 'empty') for k in range(5)]; return finish(b, 'shroomlight', 12)

def cog(b, x, y, z, r, axis, m, th=2, teeth=None):
    p, q, w = dict(y=(b.X - x, b.Z - z, b.Y - y), z=(b.X - x, b.Y - y, b.Z - z), x=(b.Z - z, b.Y - y, b.X - x))[axis]; R = np.sqrt(p ** 2 + q ** 2); A = np.arctan2(q, p); n = teeth or max(8, int(r * 1.3)); b.set((np.abs(w) <= th * .5) & (R <= r - 2 + 2.6 * (np.sin(A * n) > 0)) & ((R > r * .72) | (R < r * .2) | (np.abs(np.sin(A * 3)) < 3. / np.maximum(R, 3))), m)
def inside_the_watch():
    b = R_(13, 'inside_the_watch', 120, 40); g = 40; G = 'gold_block'; CU = [('waxed_copper_block', 3), ('waxed_cut_copper', 2)]; R, A = polar(b); b.set((R <= 72) & (R > 69) & (b.Y >= 10) & (b.Y <= 104), CU); [b.set((R <= 73) & (R > 67) & (np.abs(b.Y - y) <= 1), G) for y in (12, 40, 72, 103)]; b.set((R <= 70) & (b.Y >= 8) & (b.Y <= 10), 'polished_blackstone')
    # esfera del reloj como arena, numerales y agujas
    disc(b, 26, g - 4, g - 1, G); ringfloor(b, ['white_concrete'], 1, 24); b.set((R > 20.5) & (R <= 21.5) & (b.Y == g - 1), 'black_concrete'); [line(b, (C + cos(k) * 16, g - 1, C + sin(k) * 16), (C + cos(k) * 19.5, g - 1, C + sin(k) * 19.5), .9, 'black_concrete') for k in np.arange(0, TAU, TAU / 12)]; line(b, (C, g - 1, C), (C + 9, g - 1, C - 7), 1, 'blue_concrete'); line(b, (C, g - 1, C), (C - 3, g - 1, C + 16), .8, 'blue_concrete'); b.cyl(C, C, 3, 11, g - 2, 'polished_deepslate')
    cog(b, C, 22, C, 40, 'y', CU, 3); cog(b, C + 52, 60, C + 10, 28, 'x', G, 3); cog(b, C - 54, 66, C, 32, 'x', CU, 3); cog(b, C + 10, 62, C + 54, 34, 'z', CU, 3); cog(b, C - 30, 84, C + 48, 20, 'z', G, 3); cog(b, C + 34, 88, C + 42, 14, 'z', 'iron_block', 2); cog(b, C, 98, C, 44, 'y', G, 3); cog(b, C + 40, 30, C - 34, 16, 'y', G, 2); cog(b, C - 40, 32, C - 30, 18, 'y', 'iron_block', 2)
    curve(b, lambda u: (C + cos(u * 44) * (4 + 20 * u), 88, C + sin(u * 44) * (4 + 20 * u)), 900, .7, 'blue_concrete'); b.cyl(C, C, 2, 86, 98, 'iron_block'); line(b, (C + 26, 86, C + 30), (C - 20, 46, C + 40), 1.4, 'iron_block'); ball(b, C - 20, 44, C + 40, 6, G); [ball(b, *q, 3, 'red_stained_glass') for q in ((C + 30, 24, C + 30), (C - 30, 24, C + 30))]; around(8, 30, lambda i, a, x, z: (b.cyl(x, z, 1.6, 11, g + 4 + i % 3 * 4, 'iron_block'), b.cyl(x, z, 2.6, g + 4 + i % 3 * 4, g + 5 + i % 3 * 4, G)), .2); return finish(b, 'shroomlight', 13)

def endless_harvest():
    b = R_(14, 'endless_harvest', 120, 26); g = 26; R, A = polar(b); h = 5 * np.sin(b.X * .07) * np.cos(b.Z * .06) + 3 * np.sin((b.X + b.Z) * .05); f = np.clip((R - 26) / 16., 0, 1); top = g - 1 + (h + 3) * f; b.set((R <= 74) & (b.Y <= top) & (b.Y >= g - 6), [('coarse_dirt', 3), ('rooted_dirt', 1)]); b.set((R <= 74) & (R > 25) & (b.Y > top) & (b.Y <= top + 1 + 2 * (np.sin(b.X * .9) > -.3)), [('hay_block', 8), ('air', 1)]); ringfloor(b, ['dirt_path', 'coarse_dirt', 'dirt_path', 'hay_block', 'coarse_dirt'], 5)
    # segadora de luna y espantapajaros en procesion
    m = (C, 84, 142); ball(b, C, 88, 150, 26, [('orange_terracotta', 3), ('ochre_froglight', 2), ('shroomlight', 1)]); curve(b, lambda u: (C + 34 - 8 * u, g + 80 * u, 118 + 6 * u), 100, 1.8, 'dark_oak_wood'); curve(b, lambda u: (C + 28 - 62 * u, g + 80 + 10 * sin(u * 2.6) - 26 * u * u, 124 - 8 * sin(u * 3)), 110, lambda u: 5 * (1 - u) + .8, 'iron_block')
    def crow(x, y, z, k): b.box(int(x), int(y), int(z), int(x), int(y + 16 * k), int(z), 'dark_oak_log'); line(b, (x - 8 * k, y + 11 * k, z), (x + 8 * k, y + 11 * k, z), .7, 'dark_oak_wood'); b.set((np.abs(b.X - x) <= 7 * k) & (np.abs(b.Z - z) <= 1) & (b.Y >= y + 9 * k - np.abs(b.X - x) * .3) & (b.Y <= y + 12 * k), 'brown_wool'); b.ell(x, y + 8 * k, z, 3 * k, 5 * k, 2 * k, 'red_wool' if int(x) % 2 else 'blue_wool'); ball(b, x, y + 16 * k, z, 2.6 * k, 'orange_terracotta'); [b.put(round(x + s * 1.3 * k), round(y + 16 * k), round(z - 2.6 * k), 'shroomlight') for s in (-1, 1)]; b.cyl(round(x), round(z), 4.2 * k, round(y + 18 * k), round(y + 18 * k), 'hay_block'); b.cone(round(x), round(z), 2.4 * k, round(y + 18 * k), 5 * k, 'hay_block')
    around(11, 31, lambda i, a, x, z: crow(x, g, z, 1 + .3 * (i % 3)), .1); around(9, 54, lambda i, a, x, z: crow(x, g + 1, z, 1.9), .3); [ball(b, C + cos(k * 2.4) * (12 + k), 58 + k * 13 % 40, C + sin(k * 2.4) * (12 + k), .7, 'black_wool') or line(b, (C + cos(k * 2.4) * (12 + k) - 2, 59 + k * 13 % 40, C + sin(k * 2.4) * (12 + k)), (C + cos(k * 2.4) * (12 + k) + 2, 59 + k * 13 % 40, C + sin(k * 2.4) * (12 + k)), .3, 'black_wool') for k in range(50)]; return finish(b, 'shroomlight', 14)

def amber_heart():
    b = R_(15, 'amber_heart', 130, 40); g = 40; HO = [('honeycomb_block', 4), ('orange_terracotta', 1)]; GL = [('orange_stained_glass', 3), ('yellow_stained_glass', 1)]; R, A = polar(b); d = np.sqrt((R / 72.) ** 2 + ((b.Y - 66) / 60.) ** 2)
    # interior de una gota de ambar: celdas hexagonales en la pared
    u = A * 24 / TAU + .5 * ((b.Y // 7) % 2); cell = (np.abs((u % 1) - .5) > .40) | (b.Y % 7 == 0); sh = (d <= 1) & (d > .955); b.set(sh, GL); b.set(sh & cell, HO); b.set(sh & ~cell & ((np.floor(u) * 7 + b.Y // 7 * 3) % 5 == 0), 'ochre_froglight')
    b.set((d < .955) & (b.Y < 14 + 3 * np.sin(b.X * .1) + 2 * np.sin(b.Z * .13)), [('honey_block', 1), ('orange_stained_glass', 5), ('yellow_stained_glass', 2)]); isle(b, 27, 20, HO, HO, 1.5, 6); dx, dz = np.abs(b.X - C), np.abs(b.Z - C); [b.set((dz <= r * .866) & (dx * .866 + dz * .5 <= r * .866) & (b.Y == g - 1), m) for r, m in ((24, 'gold_block'), (22.5, 'honeycomb_block'), (14, 'gold_block'), (13, 'orange_terracotta'), (6, 'gold_block'), (5, 'honeycomb_block'))]
    # insectos atrapados: libelula y escarabajo gigantes
    y = 92; line(b, (C, y, C + 6), (C, y + 3, C + 48), lambda q=0: 2 if 0 else 2.2 if 0 else 2, 'black_concrete') if 0 else curve(b, lambda u: (C, y + 4 * u, C + 2 + 46 * u), 60, lambda u: 3.6 - 2 * u, 'black_concrete'); ball(b, C, y, C - 2, 4.6, 'black_concrete'); [ball(b, C + s * 3.4, y + 1, C - 5, 2.4, 'red_stained_glass') for s in (-1, 1)]; [b.set((((b.X - C - s * 22) / 21.) ** 2 + ((b.Z - z - np.abs(b.X - C) * t) / 4.5) ** 2 <= 1) & (np.abs(b.Y - y - 3 - np.abs(b.X - C) * .12) < .7), 'white_stained_glass', 'empty') for s in (-1, 1) for z, t in ((C + 6, -.2), (C + 17, .2))]
    around(9, 38, lambda i, a, x, z: curve(b, lambda u: (x + cos(a) * 8 * u, 118 - (40 + i * 11 % 34) * u, z + sin(a) * 8 * u), 50, lambda u: 3 * (1 - u) + .8 + (1.6 if u > .93 else 0), [('honey_block', 1), ('orange_stained_glass', 3)], 'empty'), .1); star(b, 26, 30, 100, 28, 60, [HO, 'ochre_froglight'], 1.2); return finish(b, 'ochre_froglight', 15)

def last_act():
    b = R_(16, 'last_act', 120, 34); g = 34; W = [('dark_oak_planks', 4), ('spruce_planks', 1)]; V = [('red_wool', 4), ('red_concrete', 1)]; R, A = polar(b); disc(b, 28, g - 6, g - 1, W); b.cyl(C, C, 28, g - 6, g - 5, 'gold_block'); ringfloor(b, ['dark_oak_planks', 'spruce_planks', 'dark_oak_planks'], 8); b.set((R <= 5) & (b.Y == g - 1), 'ochre_froglight') if 0 else None
    # telon infinito que envuelve el mundo
    fold = 66 + 2.4 * np.sin(A * 60); b.set((np.abs(R - fold) < 1.3) & (b.Y >= 6) & (b.Y <= 112 - 12 * np.abs(np.sin(A * 4))), V); b.set((np.abs(R - 62 - 1.5 * np.sin(A * 60)) < 1.3) & (b.Y >= 92 + 12 * np.abs(np.cos(A * 6))) & (b.Y <= 116), V); b.set((np.abs(R - 62) < 2) & (np.abs(b.Y - 91.5 - 12 * np.abs(np.cos(A * 6))) < 1.1), 'gold_block')
    # dos manos colosales con la cruceta de hilos
    for s in (-1, 1):
        x0 = C + s * 30; b.ell(x0, 96, C + 18, 12, 6, 11, 'white_concrete'); b.box(x0 - 9, 100, C + 12, x0 + 9, 114, C + 30, 'black_wool'); b.box(x0 - 10, 100, C + 11, x0 + 10, 102, C + 31, 'white_wool')
        for k in range(4): xx = x0 - 9 + k * 6; curve(b, lambda u: (xx - s * 5 * u, 94 - 12 * u + 3 * sin(u * 3), C + 9 - 9 * sin(u * 1.9)), 36, lambda u: 2.6 - .8 * u, 'white_concrete'); line(b, (xx - s * 5, 82, C + 1), (C + s * (10 + k * 3), g + 18 + k * 3, C + 23 - k), .35, 'red_wool')
    [line(b, (C - 26, 80, C - 6 + q * 18), (C + 26, 80, C + 12 - q * 18), 1.1, 'stripped_oak_wood') for q in (0, 1)]
    # publico: butacas con mascaras
    for r in range(36, 60, 6):
        y = g - 12 + (r - 36) * .9; b.set((np.abs(R - r) < 3) & (b.Y >= y - 4) & (b.Y <= y), 'polished_blackstone'); n = int(r * .9)
        for i in range(n):
            a = i * TAU / n; 
            if sin(a) < -.97: continue
            x, z = C + cos(a) * r, C + sin(a) * r; ball(b, x, y + 4, z, 1.5, ['white_concrete', 'bone_block', 'calcite'][i % 3]); b.box(round(x), int(y) + 1, round(z), round(x), int(y) + 2, round(z), 'red_wool')
    around(12, 27, lambda i, a, x, z: b.put(round(x), g, round(z), 'shroomlight') or b.box(round(x + cos(a)), g, round(z + sin(a)), round(x + cos(a)), g + 1, round(z + sin(a)), 'gold_block')); return finish(b, 'shroomlight', 16)

def inverted_river():
    b = R_(17, 'inverted_river', 130, 36); g = 36; W = [('light_blue_stained_glass', 3), ('blue_stained_glass', 2), ('cyan_stained_glass', 1)]; S = [('stone_bricks', 3), ('mossy_stone_bricks', 3), ('prismarine_bricks', 1)]; isle(b, 28, 20, S, S); ringfloor(b, ['prismarine_bricks', 'dark_prismarine', 'prismarine_bricks', 'dark_prismarine'], 6); R, A = polar(b)
    # el rio corre por el cielo
    path = lambda u: (C + 40 * sin(u * 6), 104 + 8 * cos(u * 9), 2 + 147 * u); curve(b, path, 260, 11, W); curve(b, path, 260, 4.5, [('sea_lantern', 1), ('light_blue_stained_glass', 3)]); [line(b, (path(u)[0] + s * 13, path(u)[1] + 7, path(u)[2]), (path(u)[0] + s * 13, path(u)[1] + 15, path(u)[2]), 2, S) for u in np.linspace(.03, .97, 13) for s in (-1, 1)]; curve(b, lambda u: (path(u)[0], path(u)[1] + 13, path(u)[2]), 200, 4, S)
    # cascadas que suben y anguilas electricas
    around(8, 40, lambda i, a, x, z: (curve(b, lambda u: (x + 3 * sin(u * 9 + i), 4 + 96 * u, z + 3 * cos(u * 8 + i)), 140, lambda u: 2.6 - 1.2 * u, W, 'empty'), isle(b, 7, 8, S, 'moss_block', .6, 3, x, z, 14 + i * 5 % 20)), .3)
    for k in range(3): curve(b, lambda u: (C + cos(k * 2.1 + u * 5) * (34 + 5 * sin(u * 12)), 50 + k * 12 + 6 * sin(u * 9), C + sin(k * 2.1 + u * 5) * (34 + 5 * sin(u * 12))), 220, lambda u: 2.8 - 2.2 * u, [('dark_prismarine', 3), ('verdant_froglight', 1)], 'empty')
    around(6, 27, lambda i, a, x, z: [b.cyl(x, z, 2, g - 3, g + 8 + i * 5 % 12, S), b.cyl(x, z, 3, g + 8 + i * 5 % 12, g + 9 + i * 5 % 12, 'prismarine')], .5); return finish(b, 'sea_lantern', 17)

def worm_gullet():
    b = R_(18, 'worm_gullet', 130, 34); g = 34; M = [('red_terracotta', 3), ('nether_wart_block', 3), ('crimson_nylium', 1), ('red_concrete', 1)]; R, A = polar(b); w = 52 + 9 * np.sin(b.Y * .35) + 3 * np.sin(A * 6 + b.Y * .1); b.set((R > w) & (R <= w + 5) & (b.Y >= 2), M); b.set((R <= 60) & (b.Y <= 2), 'lava') if 0 else b.set((R <= 60) & (b.Y >= 1) & (b.Y <= 5), [('lime_stained_glass', 2), ('verdant_froglight', 1), ('green_stained_glass', 1)])
    # anillos de dientes descendiendo hacia dentro
    for y in range(20, 128, 18):
        for i in range(22): a = i * TAU / 22 + y; rr = 52 + 9 * sin(y * .35); line(b, (C + cos(a) * (rr + 2), y, C + sin(a) * (rr + 2)), (C + cos(a) * (rr - 13), y - 6, C + sin(a) * (rr - 13)), 1.3, [('bone_block', 3), ('calcite', 1)])
    # lengua-arena
    b.set((R <= 25) & (b.Y < g) & (b.Y >= g - 5 - 6 * np.clip(1 - R / 25, 0, 1)), M); [curve(b, lambda u: (C + cos(k) * (20 + 34 * u), g - 6 - 16 * u + 5 * sin(u * 3), C + sin(k) * (20 + 34 * u)), 50, lambda u: 4 + u, M) for k in (.8, 2.34, 3.93, 5.5)]; ringfloor(b, ['red_terracotta', 'nether_wart_block', 'red_terracotta', 'nether_wart_block', 'red_terracotta'], 5); around(14, 24, lambda i, a, x, z: line(b, (x, g - 2, z), (x - cos(a) * 2, g + 5 + i % 3 * 2, z - sin(a) * 2), 1.2, 'bone_block'), .2)
    d = np.sqrt((b.X - C) ** 2 + (b.Z - C) ** 2); b.set((d <= 30) & (b.Y >= 126), 'ochre_froglight'); b.set((d <= 56) & (d > 30) & (b.Y >= 124), M); [ball(b, C + cos(k * 2.4) * 46, 26 + k * 17 % 80, C + sin(k * 2.4) * 46, 2.2, [('lime_stained_glass', 2), ('verdant_froglight', 1)]) for k in range(22)]; return finish(b, 'shroomlight', 18)

def orrery():
    b = R_(19, 'orrery', 150, 50); g = 50; G = 'gold_block'; R, A = polar(b); disc(b, 25, g - 3, g - 1, 'polished_blackstone'); ringfloor(b, ['blue_concrete'], 1); b.set((R <= 25) & (R > 22) & (b.Y == g - 1), G); [b.set((np.abs(R - r) < .5) & (b.Y == g - 1), G) for r in (6, 11, 16)]; [b.put(round(C + cos(i * 2.4) * (3 + i * 7 % 18)), g - 1, round(C + sin(i * 2.4) * (3 + i * 7 % 18)), 'pearlescent_froglight') for i in range(40)]; b.cone(C, C, 9, 8, 1, G) ; b.cyl(C, C, 3, 6, g - 4, G)
    # esferas armilares y planetas en sus brazos
    [torus(b, C, 78, C, r, 1.1, m, ax) for r, m, ax in ((64, G, 'y'), (62, 'waxed_copper_block', 'z'), (62, 'waxed_copper_block', 'x'))]; sun = (C, 104, C + 34); ball(b, *sun, 13, [('ochre_froglight', 3), ('shroomlight', 2)]); [line(b, (sun[0] + cos(a) * 14, sun[1] + sin(a) * 14, sun[2]), (sun[0] + cos(a) * 19, sun[1] + sin(a) * 19, sun[2]), 1, G) for a in np.arange(0, TAU, TAU / 12)]
    P = ((30, .2, 5, 'magma_block'), (38, 1.2, 7, [('blue_concrete', 3), ('grass_block', 2), ('white_wool', 1)]), (46, 2.2, 9, [('orange_terracotta', 2), ('white_terracotta', 2)]), (52, 3.3, 8, [('end_stone', 2), ('smooth_sandstone', 1)]), (44, 4.2, 6, 'packed_ice'), (54, 5.4, 6, 'amethyst_block'), (34, 5.9, 4, 'red_terracotta'))
    for i, (r, a, s, m) in enumerate(P): x, y, z = C + cos(a) * r, 40 + i * 23 % 62, C + sin(a) * r; ball(b, x, y, z, s, m); line(b, (C, 12, C), (x, 12, z), .6, G); line(b, (x, 12, z), (x, y - s, z), .6, G); i == 3 and torus(b, x, y, z, s + 5, 1, [('smooth_sandstone', 1), ('gold_block', 1)]); [ball(b, x + cos(k) * (s + 4), y + 2, z + sin(k) * (s + 4), 1.3, 'calcite') for k in np.arange(0, TAU, 2.1)] if i in (1, 2, 5) else None
    star(b, 90, 6, 146, 50, 74, ['sea_lantern', 'pearlescent_froglight', 'end_stone'], .5); return finish(b, 'pearlescent_froglight', 19)

def hall_of_mirrors():
    b = R_(20, 'hall_of_mirrors', 110, 30); g = 30; R, A = polar(b); I = 'iron_block'; b.set((R <= 74) & (b.Y == g - 2), 'smooth_quartz'); b.set((R <= 74) & (b.Y == g - 1), 'light_blue_stained_glass'); b.set((R <= 74) & (b.Y == g - 3), 'light_gray_concrete'); ringfloor(b, ['smooth_quartz', 'light_gray_concrete', 'smooth_quartz', 'light_blue_concrete', 'smooth_quartz'], 5)
    def mirror(x, z, h, w, a, m):
        c_, s_ = -sin(a), cos(a); [b.box(round(x + c_ * q), y0, round(z + s_ * q), round(x + c_ * q), y1, round(z + s_ * q), mm) for q in np.arange(-w, w + .1, .5) for y0, y1, mm in ((g, g + h, m), (g, g, I), (g + h, g + h, I))]; [b.box(round(x + c_ * q), g, round(z + s_ * q), round(x + c_ * q), g + h + 2, round(z + s_ * q), I) for q in (-w - .6, w + .6)]
    around(12, 30, lambda i, a, x, z: mirror(x, z, 20 + i % 2 * 5, 5, a, 'light_blue_stained_glass'), .26); around(18, 46, lambda i, a, x, z: mirror(x, z, 30 + i * 7 % 12, 6, a + .3 * (i % 3 - 1), ['white_stained_glass', 'light_blue_stained_glass'][i % 2])); around(22, 62, lambda i, a, x, z: mirror(x, z, 44 + i * 11 % 20, 7, a, 'light_blue_stained_glass'))
    # reflejo exacto en el techo: todo se repite boca abajo
    a = b.a[:, g - 3:g + 34, :]; fl = a[:, ::-1, :]; H = 110; t = b.a[:, H - 37:H, :]; t[fl > 0] = fl[fl > 0]
    # doble gigante hecho de cristal, mirando
    x, z, y = C, C + 40, g; [b.cyl(x + s * 3, z, 2, y, y + 14, 'white_stained_glass') for s in (-1, 1)]; b.ell(x, y + 21, z, 6, 9, 4, 'white_stained_glass'); ball(b, x, y + 34, z, 4, 'white_stained_glass'); [curve(b, lambda u: (x + s * (6 + 5 * sin(u * 2)), y + 27 - 12 * u, z - 6 * u), 24, 1.6, 'white_stained_glass') for s in (-1, 1)]; line(b, (x + 10, y + 14, z - 6), (x + 10, y + 34, z - 14), .8, I); [b.put(x + s, y + 35, z - 4, 'sea_lantern') for s in (-1, 1)]; return finish(b, 'sea_lantern', 20)

def paper_storm():
    b = R_(21, 'paper_storm', 130, 46); g = 46; P = [('white_concrete', 3), ('white_wool', 2), ('calcite', 1)]; R, A = polar(b)
    # arena: libro abierto flotando
    b.box(C - 30, g - 5, C - 26, C + 30, g - 4, C + 26, 'blue_terracotta'); b.box(C - 28, g - 3, C - 24, C + 28, g - 1, C + 24, P); b.box(C, g - 5, C - 26, C, g - 1, C + 26, 'light_gray_concrete'); [b.box(C + s * 4 if s > 0 else C - 24, g - 1, z, C + 24 if s > 0 else C - 4, g - 1, z, 'gray_concrete') for s in (-1, 1) for z in range(C - 18, C + 20, 4)]; [b.put(x, g - 1, z, 'white_concrete') for x in range(C - 24, C + 25, 5) for z in range(C - 18, C + 20, 4)]
    # vortice de paginas
    for i in range(520):
        u = (i * 617 % 520) / 520; a = i * 2.39996; r = 31 + 38 * abs(sin(u * 2.4)); y = 4 + 122 * u; x, z = C + cos(a) * r, C + sin(a) * r; t = i % 3
        if t == 0: b.box(round(x) - 1, round(y), round(z) - 1, round(x) + 1, round(y), round(z) + 1, P)
        elif t == 1: b.box(round(x), round(y) - 1, round(z) - 1, round(x), round(y) + 2, round(z) + 1, P)
        else: b.box(round(x) - 1, round(y) - 1, round(z), round(x) + 1, round(y) + 2, round(z), P)
    # libros colosales a la deriva y pluma con tintero
    def book(x, y, z, k, m, ax): b.box(x - 6 * k, y, z - 8 * k, x + 6 * k, y + 4 * k, z + 8 * k, m); b.box(x - 5 * k, y + 1, z - 8 * k - (0 if ax else 1), x + 6 * k + 1, y + 4 * k - 1, z + 8 * k + (0 if ax else 1), P)
    [book(round(C + cos(a) * 52), y, round(C + sin(a) * 52), k, m, i % 2) for i, (a, y, k, m) in enumerate(((.3, 60, 1, 'red_terracotta'), (1.1, 24, 2, 'green_terracotta'), (2.1, 74, 2, 'blue_terracotta'), (2.9, 30, 1, 'purple_terracotta'), (3.7, 86, 1, 'brown_terracotta'), (5.5, 40, 1, 'red_terracotta'), (5.9, 96, 2, 'black_concrete')))]; curve(b, lambda u: (C - 16 + 40 * u, g + 6 + 62 * u, C + 40 + 6 * sin(u * 3)), 110, .9, 'light_gray_wool'); [line(b, (C - 16 + 40 * u, g + 6 + 62 * u, C + 40), (C - 16 + 40 * u - 9 * sin(u * 3), g + 12 + 62 * u + 5, C + 41), .7, P) for u in np.linspace(.3, 1, 28)]; [line(b, (C - 16 + 40 * u, g + 6 + 62 * u, C + 40), (C - 16 + 40 * u + 10 * sin(u * 3), g + 8 + 62 * u, C + 41), .7, P) for u in np.linspace(.3, 1, 28)]; b.cyl(C - 18, C + 40, 6, g - 8, g + 3, 'light_blue_stained_glass'); b.cyl(C - 18, C + 40, 5, g - 7, g, 'black_concrete'); return finish(b, 'sea_lantern', 21)

def aurora_tundra():
    b = R_(22, 'aurora_tundra', 140, 30); g = 30; R, A = polar(b); SN = [('snow_block', 5), ('packed_ice', 1)]; I = [('packed_ice', 3), ('blue_ice', 2)]; f = np.clip((R - 25) / 30., 0, 1); h = g - 1 + f * (9 + 9 * np.sin(A * 4 + 1) + 5 * np.sin(A * 9)); b.set((R <= 74) & (b.Y <= h) & (b.Y >= g - 8), SN); ringfloor(b, ['packed_ice', 'snow_block', 'blue_ice', 'snow_block'], 6)
    # cortinas de aurora
    for k, (m1, m2, r0) in enumerate((('lime_stained_glass', 'verdant_froglight', 50), ('cyan_stained_glass', 'sea_lantern', 58), ('magenta_stained_glass', 'pearlescent_froglight', 42))):
        for i in range(330): a = .1 + i / 330 * 3.0 + k * .02; r = r0 + 7 * sin(a * 7 + k * 2); x, z = round(C + cos(a) * r), round(C + sin(a) * r); y0 = 84 + k * 6 + 6 * sin(a * 5 + k); L = 20 + 8 * sin(a * 11); b.box(x, int(y0), z, x, int(y0 + L), z, m1, 'empty'); b.put(x, int(y0), z, m2)
    # manada de mamuts congelada
    def mam(x, z, k, d): b.ell(x, g + 9 * k, z, 5 * k, 5 * k, 8 * k, [('brown_terracotta', 3), ('brown_wool', 2), ('snow_block', 1)]); b.ell(x, g + 13 * k, z - 8 * k, 4 * k, 5 * k, 4 * k, [('brown_wool', 3), ('snow_block', 1)]); [b.cyl(x + s * 3 * k, z + q * 5 * k, 1.6 * k, g - 4, g + int(7 * k), 'brown_terracotta') for s in (-1, 1) for q in (-1, 1)]; curve(b, lambda u: (x, g + 12 * k - 11 * k * u, z - 11 * k - 3 * k * sin(u * 3)), 24, lambda u: (1.5 - .8 * u) * k, 'brown_wool'); [curve(b, lambda u: (x + s * (2.4 + 2 * sin(u * 3)) * k, g + 9 * k - 5 * k * sin(u * 3) + 3 * k * u, z - 11 * k - 8 * k * u), 26, lambda u: (1 - .7 * u) * k, 'bone_block') for s in (-1, 1)]
    [mam(C + dx, C + dz, k, 1) for dx, dz, k in ((-42, 8, 1.6), (42, 14, 1.9), (-20, 46, 1.4), (24, 48, 1.2), (0, 60, 2.2))]; around(13, 29, lambda i, a, x, z: b.cone(x, z, 3 + i % 2, g - 1, 8 + i * 5 % 14, I, 1), .15); star(b, 60, 70, 136, 30, 74, ['sea_lantern'], .4); return finish(b, 'sea_lantern', 22)

def jade_canopy():
    b = R_(23, 'jade_canopy', 140, 40); g = 40; T = [('mossy_cobblestone', 2), ('jungle_wood', 3), ('moss_block', 1)]; L = [('jungle_leaves', 5), ('azalea_leaves', 2), ('flowering_azalea_leaves', 1)]; J = [('prismarine_bricks', 3), ('waxed_oxidized_cut_copper', 2), ('mossy_stone_bricks', 2)]; isle(b, 27, 24, J, J); ringfloor(b, ['mossy_stone_bricks', 'dark_prismarine', 'emerald_block', 'dark_prismarine', 'mossy_stone_bricks', 'gold_block'], 4); R, A = polar(b)
    # troncos como rascacielos y bóveda
    around(8, 58, lambda i, a, x, z: (b.cyl(x, z, 6.5, 0, 122, T), [curve(b, lambda u: (x + cos(q) * (6 + 14 * u), 4 + 16 * (1 - u) ** 2, z + sin(q) * (6 + 14 * u)), 24, lambda u: 3 - 1.6 * u, T) for q in np.arange(i, i + TAU, 1.6)]), .39); d = b.Y - 124 - 5 * np.sin(b.X * .12) * np.cos(b.Z * .11); b.set((R <= 74) & (d >= 0) & (np.sin(b.X * .6) + np.sin(b.Z * .55 + b.Y) < 1.5) & ~((R < 13)), L)
    for i in range(80): a = i * 2.4; r = 26 + i * 13 % 46; h = 20 + i * 17 % 60; x, z = round(C + cos(a) * r), round(C + sin(a) * r); b.box(x, 124 - h, z, x, 124, z, ['jungle_leaves', 'moss_block', 'azalea_leaves'][i % 3], 'empty'); i % 5 == 0 and b.put(x, 123 - h, z, 'verdant_froglight')
    # idolos rotos
    def face(x, y, z, k): b.box(int(x - 7 * k), int(y), int(z - 5 * k), int(x + 7 * k), int(y + 18 * k), int(z + 5 * k), J); zz = int(z - 5 * k) - 1; [b.box(int(x + s * 4 * k - k), int(y + 10 * k), zz, int(x + s * 4 * k + k), int(y + 12 * k), zz + 1, 'verdant_froglight') for s in (-1, 1)]; b.box(int(x - k), int(y + 6 * k), zz - 1, int(x + k), int(y + 11 * k), zz + 1, J); b.box(int(x - 5 * k), int(y + 2 * k), zz, int(x + 5 * k), int(y + 4 * k), zz + 1, 'dark_prismarine'); b.box(int(x - 8 * k), int(y + 16 * k), zz, int(x + 8 * k), int(y + 18 * k), int(z + 5 * k) + 1, 'gold_block')
    face(C, 46, C + 46, 2.2); face(C - 46, 40, C + 20, 1.2); face(C + 46, 52, C + 18, 1.3); isle(b, 20, 22, [('stone', 2), ('mossy_cobblestone', 2)], 'moss_block', 1, 4, C, C + 46, 45); [isle(b, 12, 14, [('stone', 1), ('mossy_cobblestone', 2)], 'moss_block', 1, 4, C + s * 46, C + 19, y) for s, y in ((-1, 39), (1, 51))]
    around(10, 25, lambda i, a, x, z: b.box(round(x), g, round(z), round(x), g + 2 + i % 4 * 2, round(z), 'prismarine_wall' if 0 else 'dark_prismarine'), .3); return finish(b, 'verdant_froglight', 23)

def sky_of_feathers():
    b = R_(24, 'sky_of_feathers', 140, 60); g = 60; S = [('smooth_sandstone', 2), ('cut_sandstone', 1), ('red_terracotta', 1)]; CL = [('white_wool', 3), ('snow_block', 2), ('pink_wool', .4)]; isle(b, 27, 10, CL, S); ringfloor(b, ['red_terracotta', 'gold_block', 'cyan_terracotta', 'gold_block', 'smooth_sandstone', 'red_terracotta'], 4); R, A = polar(b)
    [ball(b, C + cos(a) * (22 + i % 3 * 3), g - 6 - i % 4 * 2, C + sin(a) * (22 + i % 3 * 3), 6 + i % 3, CL, 'empty') for i, a in enumerate(np.arange(0, TAU, .35))]
    # la serpiente celeste rodea el mundo
    f = lambda u: (C + cos(.9 + u * 9.6) * (56 - 6 * u), 26 + 84 * u + 7 * sin(u * 20), C + sin(.9 + u * 9.6) * (56 - 6 * u)); curve(b, f, 800, lambda u: 4.8 if u < .9 else 4, [('waxed_oxidized_copper', 3), ('prismarine', 1), ('waxed_oxidized_cut_copper', 2)]); [curve(b, lambda u: (f(u)[0], f(u)[1] + 5, f(u)[2]), 800, .8, ['red_wool', 'orange_wool'][0])]
    for k in range(90): u = k / 90; x, y, z = f(u); a = .9 + u * 9.6; line(b, (x, y + 4, z), (x + cos(a) * 9, y + 10 + 3 * sin(k), z + sin(a) * 9), .8, ['red_concrete', 'yellow_concrete', 'lime_concrete', 'light_blue_concrete'][k % 4], 'empty')
    x, y, z = f(1); ball(b, x, y, z, 7, 'waxed_oxidized_copper'); 
    # islas-nube con piramides y plumas que caen
    around(7, 48, lambda i, a, X, Z: ([ball(b, X + cos(q) * 6, 20 + i * 17 % 70, Z + sin(q) * 6, 5, CL, 'empty') for q in np.arange(0, TAU, 1.1)], b.pyr(round(X), round(Z), 6, 25 + i * 17 % 70, 6, 1, S), b.box(round(X), 31 + i * 17 % 70, round(Z), round(X), 32 + i * 17 % 70, round(Z), 'gold_block')), .4); [curve(b, lambda u: (C + cos(k * 2.4) * (26 + k) + 3 * u, 30 + k * 23 % 100 + 7 * u, C + sin(k * 2.4) * (26 + k)), 9, lambda u: .9 - .5 * u, ['red_wool', 'lime_wool', 'yellow_wool', 'light_blue_wool'][k % 4], 'empty') for k in range(40)]
    ball(b, C, 122, C + 58, 13, [('ochre_froglight', 4), ('shroomlight', 1)]); return finish(b, 'ochre_froglight', 24)

def sakura_void():
    b = R_(25, 'sakura_void', 140, 44); g = 44; LF = [('cherry_leaves', 7), ('pink_wool', 1)]; TW = [('cherry_wood', 4), ('stripped_cherry_wood', 1)]; isle(b, 29, 26, [('stone', 2), ('polished_andesite', 1), ('dirt', 1)], [('grass_block', 3), ('moss_block', 1)]); ringfloor(b, ['gravel', 'white_concrete', 'gravel', 'white_concrete', 'gravel', 'red_concrete'], 3.6); R, A = polar(b); b.set((R <= 4) & (b.Y == g - 1), 'red_concrete')
    # un solo cerezo inmenso detras; sus ramas cubren el vacio
    curve(b, lambda u: (C + 8 * sin(u * 4), 4 + 84 * u, C + 44 - 6 * sin(u * 3)), 160, lambda u: 10 - 5 * u, TW)
    for i in range(12):
        a = i * TAU / 12; e = (C + cos(a) * (40 + i % 3 * 8), 96 + i * 7 % 22, C + 26 + sin(a) * (34 + i % 2 * 8)); curve(b, lambda u: (C + (e[0] - C) * u, 84 + (e[1] - 84) * sin(u * 1.57), C + 40 + (e[2] - C - 40) * u), 90, lambda u: 3.6 - 2.6 * u, TW); b.ell(e[0], e[1] + 2, e[2], 15, 7, 14, LF, only='empty'); [b.box(round(e[0] + cos(q) * 9), int(e[1]) - 12 - int(q * 5) % 9, round(e[2] + sin(q) * 9), round(e[0] + cos(q) * 9), int(e[1]), round(e[2] + sin(q) * 9), 'cherry_leaves', 'empty') for q in np.arange(0, TAU, .7)]
    [curve(b, lambda u: (C + cos(a) * (8 + 40 * u), 8 + 22 * u + 8 * sin(u * 6), C + 44 + sin(a) * (8 + 26 * u)), 60, lambda u: 3.4 - 2.6 * u, TW) for a in (.2, 1.3, 2.4, 3.3, 4.2, 5.4)]
    # espadas titanicas clavadas en el vacio y linternas flotantes
    around(8, 40, lambda i, a, x, z: (b.set((np.abs(b.X - x) <= 2) & (np.abs(b.Z - z) <= .6) & (b.Y >= 8 + i * 5 % 12) & (b.Y <= 52 + i * 9 % 20), 'iron_block', 'empty'), b.box(int(x) - 5, 53 + i * 9 % 20, int(z) - 1, int(x) + 5, 54 + i * 9 % 20, int(z) + 1, 'gold_block'), b.box(int(x) - 1, 55 + i * 9 % 20, int(z), int(x) + 1, 64 + i * 9 % 20, int(z), 'red_wool')) if sin(a) < .75 else None, .2); [b.box(x, y, z, x + 1, y + 2, z + 1, 'shroomlight') or b.box(x, y + 3, z, x + 1, y + 3, z + 1, 'dark_oak_planks') for x, y, z in ((round(C + cos(k * 2.4) * (28 + k)), 34 + k * 19 % 60, round(C + sin(k * 2.4) * (28 + k))) for k in range(26))]
    for s in (-1, 1): b.box(C + s * 10 - 1, g, C + 25, C + s * 10 + 1, g + 16, C + 27, 'red_concrete')
    b.box(C - 15, g + 17, C + 25, C + 15, g + 18, C + 27, 'red_concrete'); b.box(C - 16, g + 19, C + 24, C + 16, g + 19, C + 28, 'black_concrete'); b.box(C - 10, g + 12, C + 26, C + 10, g + 13, C + 26, 'red_concrete'); return finish(b, 'pearlescent_froglight', 25)

def midnight_trench():
    b = R_(26, 'midnight_trench', 130, 30); g = 30; R, A = polar(b); K = [('cobbled_deepslate', 3), ('deepslate', 3), ('dark_prismarine', 1)]; w = 46 + 9 * np.sin(A * 3 + b.Y * .05) + 5 * np.sin(A * 8 - b.Y * .09) + (b.Y - 30) * .14; b.set((R > w) & (R <= w + 6) & (b.Y >= 2), K); b.set((R <= 62) & (b.Y <= g - 2) & (b.Y >= g - 5) & (R > 20), [('gravel', 2), ('deepslate', 2), ('sand', 1)]); disc(b, 27, g - 6, g - 1, K); ringfloor(b, ['dark_prismarine', 'black_concrete', 'dark_prismarine', 'black_concrete'], 6)
    # fauces del rape como horizonte: senuelo, dientes, ojos ciegos
    z = C + 50; b.ell(C, 62, z + 8, 38, 34, 18, [('black_concrete', 3), ('gray_concrete', 1), ('deepslate', 2)]); b.ell(C, 52, z - 4, 27, 17, 14, 'air'); b.ell(C, 52, z + 5, 26, 16, 8, 'red_terracotta'); [line(b, (C + x, 52 + s * 16 * sqrt_(1 - (x / 28.) ** 2), z - 7), (C + x * .92, 52 + s * 3 + (x % 7) * .3, z - 10), 1.3, 'bone_block') for x in range(-24, 25, 6) for s in (-1, 1)]; [ball(b, C + s * 20, 78, z - 8, 4, 'white_stained_glass') or ball(b, C + s * 20, 78, z - 9, 2.2, 'sea_lantern') for s in (-1, 1)]
    curve(b, lambda u: (C, 92 + 14 * sin(u * 3) - 6 * u, z - 2 - 38 * u), 70, 1.2, 'gray_concrete'); ball(b, C, 80, z - 40, 5, [('sea_lantern', 1)]); torus(b, C, 80, z - 40, 7, .7, 'light_blue_stained_glass')
    # chimeneas, medusas y nieve marina
    around(9, 36, lambda i, a, x, zz: (b.cone(x, zz, 5, g - 4, 14 + i * 7 % 16, K, .6), ball(b, x, g + 9 + i * 7 % 16, zz, 1.6, 'magma_block')) if sin(a) < .8 else None, .3); [(b.ell(x, y, zz, 4, 3, 4, 'cyan_stained_glass', 1.4, y, 'empty'), [b.box(round(x + cos(q) * 2.4), y - 9 - int(q), round(zz + sin(q) * 2.4), round(x + cos(q) * 2.4), y - 1, round(zz + sin(q) * 2.4), 'light_blue_stained_glass', 'empty') for q in np.arange(0, TAU, 1.3)], ball(b, x, y + 1, zz, 1, 'sea_lantern')) for x, y, zz in ((C + cos(k * 1.9) * (30 + k), 56 + k * 17 % 60, C + sin(k * 1.9) * (30 + k) * .7 - 8) for k in range(12))]; star(b, 70, 34, 124, 24, 50, ['white_concrete', 'sea_lantern'], .3); return finish(b, 'sea_lantern', 26)
def sqrt_(v): return math.sqrt(max(0, v))

def reef_dome():
    b = R_(27, 'reef_dome', 120, 30); g = 30; R, A = polar(b); CO = ['brain_coral_block', 'fire_coral_block', 'horn_coral_block', 'bubble_coral_block', 'tube_coral_block']; W = [('light_blue_stained_glass', 3), ('cyan_stained_glass', 2), ('blue_stained_glass', 1)]; b.set((R <= 72) & (b.Y < g - 1 + 5 * np.clip((R - 26) / 20., 0, 1) * np.abs(np.sin(A * 5) + .4 * np.sin(R * .3))) & (b.Y >= g - 6), [('sand', 4), ('sandstone', 1)]); d = np.sqrt((R / 72.) ** 2 + ((b.Y - g + 4) / 82.) ** 2); b.set((d <= 1) & (d > .97) & (b.Y >= g - 4), W); ringfloor(b, ['prismarine_bricks', 'sandstone', 'brain_coral_block', 'sandstone', 'prismarine_bricks'], 5)
    # corales gigantes: ramificados, abanicos y cerebros
    def branch(x, y, z, L, dx, dy, dz, r, m, n): e = (x + dx * L, y + dy * L, z + dz * L); line(b, (x, y, z), e, r, m); [branch(*e, L * .68, dx * .5 + cos(q) * .6, .75, dz * .5 + sin(q) * .6, r * .68, m, n - 1) for q in (n, n + 2.1, n + 4.2)] if n else ball(b, *e, r + .8, m)
    around(10, 42, lambda i, a, x, z: branch(x, g - 1, z, 13 + i * 5 % 9, 0, 1, 0, 2.6, CO[i % 5], 3) if i % 2 == 0 else b.ell(x, g, z, 9, 10 + i % 3 * 3, 9, CO[(i + 2) % 5]), .1); around(8, 58, lambda i, a, x, z: branch(x, g, z, 20, 0, 1, 0, 3.4, CO[(i + 1) % 5], 3), .3); [curve(b, lambda u: (C + cos(q) * 30, g + 26 * u, C + sin(q) * 30 + 5 * sin(u * 7 + q)), 40, 1, 'lime_concrete' if int(q * 9) % 2 else 'green_terracotta') for q in np.arange(-.2, 3.4, .27)]
    # ballena-manta y bancos de peces
    b.ell(C, 92, C + 16, 26, 5, 17, [('blue_concrete', 3), ('cyan_terracotta', 1)]); curve(b, lambda u: (C, 92, C + 30 + 28 * u), 40, lambda u: 2.4 - 1.8 * u, 'blue_concrete'); [ball(b, C + cos(k * .5) * (24 + k * .4), 56 + 12 * sin(k * .31), C + sin(k * .5) * (24 + k * .4), 1, ['orange_concrete', 'yellow_concrete', 'magenta_concrete'][k // 16 % 3], 'empty') for k in range(64)]; star(b, 40, 40, 100, 30, 62, ['sea_lantern', 'white_stained_glass'], .8); return finish(b, 'sea_lantern', 27)

def prism():
    b = R_(28, 'prism', 140, 44); g = 44; R, A = polar(b); AM = [('amethyst_block', 4), ('purple_stained_glass', 1), ('magenta_stained_glass', 1)]; isle(b, 27, 30, [('calcite', 2), ('smooth_basalt', 2), ('amethyst_block', 2)], AM); ringfloor(b, ['amethyst_block', 'calcite', 'amethyst_block', 'purple_concrete', 'amethyst_block'], 5)
    def crystal(x, y, z, dx, dy, dz, L, r, m): curve(b, lambda u: (x + dx * L * u, y + dy * L * u, z + dz * L * u), int(L * 1.6), lambda u: r * (1 if u < .7 else (1 - u) / .3 + .15), m)
    # prisma triangular colosal con un haz blanco que sale en arcoiris
    pz = C + 46; m = (np.abs(b.X - C) <= (102 - b.Y) * .58) & (b.Y >= 62) & (b.Y <= 102) & (b.Z >= pz - 6) & (b.Z <= pz + 6); b.set(m, 'white_stained_glass'); inn = (np.abs(b.X - C) <= (102 - b.Y) * .58 - 2) & (b.Y >= 64) & (b.Y <= 99) & (b.Z >= pz - 4) & (b.Z <= pz + 4); b.set(inn, 'light_blue_stained_glass'); line(b, (2, 66, pz), (C - 8, 80, pz), 1.4, 'sea_lantern'); [line(b, (C + 8, 82 - i * .5, pz), (149, 104 - i * 9, pz - 14), 1.5, q) for i, q in enumerate(('red_stained_glass', 'orange_stained_glass', 'yellow_stained_glass', 'lime_stained_glass', 'light_blue_stained_glass', 'blue_stained_glass', 'purple_stained_glass'))]
    MM = [AM, [('magenta_stained_glass', 2), ('amethyst_block', 2)], [('light_blue_stained_glass', 2), ('pearlescent_froglight', 1)], [('pink_stained_glass', 2), ('white_stained_glass', 1)]]
    around(12, 28, lambda i, a, x, z: crystal(x, g - 3, z, cos(a) * .4, .9, sin(a) * .4, 12 + i * 7 % 16, 2.4, MM[i % 4]), .13); around(14, 60, lambda i, a, x, z: crystal(x + cos(a) * 8, 4 + i * 17 % 40, z + sin(a) * 8, -cos(a) * .5, .8, -sin(a) * .5, 40 + i * 11 % 26, 4.5, MM[(i + 1) % 4]), .2); around(12, 56, lambda i, a, x, z: crystal(x, 138, z, -cos(a) * .3, -.95, -sin(a) * .3, 26 + i * 7 % 22, 4, MM[i % 4]) if sin(a) < .5 else None, .4)
    star(b, 60, 20, 130, 30, 66, ['pearlescent_froglight', 'magenta_stained_glass', 'amethyst_block'], .8); return finish(b, 'pearlescent_froglight', 28)

def the_scaffold():
    b = R_(29, 'the_scaffold', 130, 40); g = 40; W = [('dark_oak_planks', 4), ('dark_oak_wood', 2)]; R, A = polar(b); disc(b, 26, g - 3, g - 1, W); ringfloor(b, ['dark_oak_planks', 'red_terracotta', 'dark_oak_planks', 'spruce_planks'], 6); [b.cyl(C + cos(a) * 24, C + sin(a) * 24, 1.6, 0, g - 4, W) for a in np.arange(.2, TAU, TAU / 10)]; [line(b, (C + cos(a) * 24, 4, C + sin(a) * 24), (C + cos(a + .63) * 24, g - 6, C + sin(a + .63) * 24), .7, W) for a in np.arange(.2, TAU, TAU / 10)]
    # bosque de guillotinas
    def guil(x, z, y, h, w, k): [b.box(int(x + s * w) - 1, y, int(z) - 1, int(x + s * w) + 1, y + h, int(z) + 1, W) for s in (-1, 1)]; b.box(int(x - w) - 2, y + h, int(z) - 1, int(x + w) + 2, y + h + 2, int(z) + 1, W); yb = y + int(h * k); b.set((np.abs(b.X - x) <= w - 1) & (np.abs(b.Z - z) < .8) & (b.Y >= yb + (b.X - x + w) * .6) & (b.Y <= yb + w * 1.6), 'iron_block'); b.set((np.abs(b.X - x) <= w - 1) & (np.abs(b.Z - z) < .8) & (np.abs(b.Y - yb - (b.X - x + w) * .6) < 1.2), 'red_concrete')
    guil(C, C + 40, 10, 100, 24, .62); around(9, 48, lambda i, a, x, z: guil(x, z, 2, 50 + i * 13 % 40, 7, .3 + .06 * (i * 5 % 9)) if sin(a) < .7 else None, .1)
    # multitud encapuchada abajo con antorchas
    b.set((R <= 70) & (b.Y <= 1), 'coarse_dirt'); [(b.cone(round(C + cos(k * 2.4) * (28 + k * .19)), round(C + sin(k * 2.4) * (28 + k * .19)), 1.6, 2, 6, ['black_wool', 'gray_wool', 'brown_wool'][k % 3], .6), k % 4 == 0 and b.box(round(C + cos(k * 2.4) * (28 + k * .19)) + 2, 2, round(C + sin(k * 2.4) * (28 + k * .19)), round(C + cos(k * 2.4) * (28 + k * .19)) + 2, 8, round(C + sin(k * 2.4) * (28 + k * .19)), 'dark_oak_log') or k % 4 == 0 and b.put(round(C + cos(k * 2.4) * (28 + k * .19)) + 2, 9, round(C + sin(k * 2.4) * (28 + k * .19)), 'shroomlight')) for k in range(200)]
    # el tribunal: siete jueces colosales con peluca, inclinados sobre la arena
    for i in range(7):
        a = -.35 + i * (pi + .7) / 6; x, z = C + cos(a) * 63, C + sin(a) * 63; n_ = (-cos(a), -sin(a)); t_ = (-n_[1], n_[0]); h = 62 + i * 5 % 9
        curve(b, lambda u: (x, 2 + (h - 14) * u, z), 60, lambda u: 11 - 4.5 * u, [('black_wool', 5), ('black_concrete', 2), ('gray_wool', 1)]); hx, hz = x + n_[0] * 4, z + n_[1] * 4; ball(b, hx, h, hz, 6, 'gray_terracotta'); ball(b, hx + n_[0] * 3.4, h - .5, hz + n_[1] * 3.4, 4.2, 'black_concrete')
        for s in (-1, 1):
            [ball(b, hx + t_[0] * s * 5.6 - n_[0], h + 4 - k * 3, hz + t_[1] * s * 5.6 - n_[1], 2.6, 'white_wool') for k in range(6)]; ball(b, hx + n_[0] * 7.2 + t_[0] * s * 2, h + .5, hz + n_[1] * 7.2 + t_[1] * s * 2, 1, 'shroomlight')
            line(b, (x + t_[0] * s * 8, h - 16, z + t_[1] * s * 8), (x + n_[0] * 15 + t_[0] * s * 5, h - 25, z + n_[1] * 15 + t_[1] * s * 5), 2.6, 'black_wool'); ball(b, x + n_[0] * 16 + t_[0] * s * 5, h - 25, z + n_[1] * 16 + t_[1] * s * 5, 1.8, 'bone_block')
        [ball(b, hx - n_[0] * q, h + 6 - abs(q), hz - n_[1] * q, 3, 'white_wool') for q in (-2, 0, 2)]; ball(b, hx + n_[0] * 4, h - 6, hz + n_[1] * 4, 1.6, 'red_wool')
        if i % 2: line(b, (x + n_[0] * 16 - t_[0] * 5, h - 25, z + n_[1] * 16 - t_[1] * 5), (x + n_[0] * 16 - t_[0] * 5, h - 13, z + n_[1] * 16 - t_[1] * 5), .8, 'stripped_oak_wood'); ball(b, x + n_[0] * 16 - t_[0] * 5, h - 12, z + n_[1] * 16 - t_[1] * 5, 3, 'dark_oak_wood')
    [chain(b, (C + cos(a) * 34, 129, C + sin(a) * 34), (C + cos(a) * 34, 74 + int(a * 7) % 20, C + sin(a) * 34), 'polished_deepslate', 1.3) or b.box(int(C + cos(a) * 34) - 2, 66 + int(a * 7) % 20, int(C + sin(a) * 34) - 2, int(C + cos(a) * 34) + 2, 72 + int(a * 7) % 20, int(C + sin(a) * 34) + 2, 'iron_bars') for a in (.4, 1.1, 2.1, 2.8, 3.6, 5.8)]; return finish(b, 'shroomlight', 29)

def infected_vein():
    b = R_(30, 'infected_vein', 120, 40); g = 40; M = [('red_concrete', 3), ('red_terracotta', 2), ('red_nether_bricks', 2)]; bx = lambda z: C + 10 * np.sin(z * .045); by = 54; q = np.sqrt((b.X - bx(b.Z) + 10 * math.sin(C * .045)) ** 2 + ((b.Y - by)) ** 2); w = 48 + 3 * np.sin(b.Z * .25) + 1.5 * np.sin(np.arctan2(b.Y - by, b.X - C) * 9); b.set((q > w) & (q <= w + 4), M); b.set((q > w - .8) & (q <= w) & (np.sin(b.Z * .3 + np.arctan2(b.Y - by, b.X - C) * 5) > .8), 'magenta_terracotta'); R, A = polar(b)
    # plasma, globulos rojos, virus con espiculas, placa de grasa
    b.set((q < w) & (b.Y < 18 + 2 * np.sin(b.X * .2) + 2 * np.sin(b.Z * .17)), [('red_stained_glass', 4), ('red_wool', 1)]); isle(b, 28, 18, [('red_nether_bricks', 2), ('nether_wart_block', 3)], [('nether_wart_block', 1)]); ringfloor(b, ['nether_wart_block', 'red_terracotta', 'nether_wart_block', 'red_terracotta', 'crimson_nylium'], 5)
    def cell(x, y, z, r, ax): d = {'x': (b.Y - y, b.Z - z, b.X - x), 'y': (b.X - x, b.Z - z, b.Y - y), 'z': (b.X - x, b.Y - y, b.Z - z)}[ax]; rr = np.sqrt(d[0] ** 2 + d[1] ** 2); b.set((rr <= r) & (np.abs(d[2]) <= 1 + 1.8 * np.sin(np.clip(rr / r, 0, 1) * 2.6)), [('red_concrete', 3), ('red_wool', 2)], 'empty')
    [cell(C + cos(k * 2.4) * (24 + k), 28 + k * 17 % 56, 6 + k * 31 % 138, 5 + k % 3, 'xyz'[k % 3]) for k in range(22)]
    def virus(x, y, z, r, m1, m2): ball(b, x, y, z, r, m1); [(line(b, (x, y, z), (x + r * 1.6 * sin(p) * cos(t), y + r * 1.6 * cos(p), z + r * 1.6 * sin(p) * sin(t)), .5, m2), ball(b, x + r * 1.7 * sin(p) * cos(t), y + r * 1.7 * cos(p), z + r * 1.7 * sin(p) * sin(t), 1.1, m2)) for p in (.2, .9, 1.57, 2.3, 2.9) for t in np.arange(p, TAU + p, 1.05 if .5 < p < 2.6 else 3)]
    virus(C, 78, C + 46, 12, [('lime_concrete', 3), ('green_concrete', 1)], 'verdant_froglight'); virus(C - 34, 62, C + 24, 6, 'lime_concrete', 'verdant_froglight'); virus(C + 35, 66, C + 10, 7, 'purple_concrete', 'pearlescent_froglight'); virus(C - 30, 74, C - 26, 5, 'yellow_concrete', 'ochre_froglight'); virus(C + 28, 48, C + 52, 6, 'lime_concrete', 'verdant_froglight'); around(12, 26, lambda i, a, x, z: ball(b, x, g, z, 1.6 + i % 3, [('lime_stained_glass', 2), ('verdant_froglight', 1)]), .15); return finish(b, 'shroomlight', 30)

def marble_crowd():
    b = R_(31, 'marble_crowd', 120, 26); g = 26; R, A = polar(b); S = [('smooth_quartz', 3), ('calcite', 2), ('quartz_bricks', 1)]; disc(b, 26, g - 6, g - 1, 'smooth_sandstone'); b.set((R <= 25) & (b.Y == g - 1), [('sand', 3), ('smooth_sandstone', 1)]); b.cyl(C, C, 22.5, g - 1, g - 1, 'gold_block', 21.4)
    # graderio infinito de estatuas, cada una distinta
    for k in range(13):
        r = 28 + k * 3.6; y = g + 5 + k * 4; b.set((R >= r - 1.8) & (R <= r + 2) & (b.Y >= y - 9) & (b.Y <= y), S); n = int(r * TAU / 3.4)
        for i in range(n):
            a = i * TAU / n + k * .1; x, z = round(C + cos(a) * r), round(C + sin(a) * r); h = 3 + (i * 7 + k) % 2; m = ('polished_diorite', 'white_concrete', 'light_gray_concrete')[(i * 5 + k) % 3]; b.box(x, y + 1, z, x, y + h, z, m); (i * 11 + k * 3) % 4 == 0 and b.box(x, y + h + 1, z, x, y + h + 2, z, m); (i * 13 + k) % 37 == 0 and b.put(x, y + h, z, 'ochre_froglight')
    b.set((R >= 26) & (R <= 27.6) & (b.Y >= g - 2) & (b.Y <= g + 6), S); b.set((R >= 25.6) & (R <= 27.8) & (b.Y == g + 7), 'gold_block'); b.box(C - 4, g, C - 32, C + 4, g + 8, C - 24, 'air'); b.box(C - 4, g, C - 31, C + 4, g + 8, C - 30, 'iron_bars')
    # el pulgar imperial
    x, z = C, C + 60; b.cyl(x, z, 11, 40, 78, S); b.ell(x, 88, z - 2, 14, 10, 11, S); [b.ell(x - 12 + 0 * k, 82 + k * 4, z - 10 + k, 5, 3, 7, S) for k in range(4)]; curve(b, lambda u: (x + 8 - 2 * u, 94 + 22 * u, z - 4), 30, lambda u: 5 - u, S); b.cyl(x, z, 13, 72, 76, 'gold_block'); [spire(b, round(C + cos(a) * 71), round(C + sin(a) * 71), 3, 60, 100, S, 'gold_block', 10) for a in np.arange(.4, TAU, .8) if abs(cos(a)) > .35]; return finish(b, 'ochre_froglight', 31)

def whale_fall():
    b = R_(32, 'whale_fall', 150, 60); g = 60; CL = [('white_wool', 4), ('snow_block', 2), ('light_blue_stained_glass', .5)]; B_ = [('bone_block', 4), ('calcite', 1)]; R, A = polar(b); isle(b, 26, 12, [('light_blue_terracotta', 2), ('blue_concrete', 1)], 'smooth_quartz', 1); ringfloor(b, ['calcite', 'light_blue_concrete', 'calcite', 'light_blue_concrete', 'smooth_quartz'], 5); [ball(b, C + cos(a) * 26, g - 7 - i % 3 * 2, C + sin(a) * 26, 6 + i % 3, CL, 'empty') for i, a in enumerate(np.arange(0, TAU, .4))]
    # ballena titanica nadando por encima, mitad carne mitad esqueleto
    y = 112; f = lambda u: (C + 10 * sin(u * 3), y + 5 * sin(u * 4), 12 + 124 * u); rr = lambda u: 17 * sin(min(1, u * 1.5 + .12) * pi / 2) * (1 - max(0, u - .3) / .75) ** .8 + 1; 
    for i in range(170):
        u = i / 169; x, yy, z = f(u); r = rr(u)
        if u < .5: b.set(((b.X - x) ** 2 / r ** 2 + (b.Y - yy) ** 2 / (r * .82) ** 2 <= 1) & (np.abs(b.Z - z) <= .8) , [('blue_concrete', 3), ('light_blue_terracotta', 2), ('blue_terracotta', 1)]); b.set(((b.X - x) ** 2 / r ** 2 + (b.Y - yy) ** 2 / (r * .82) ** 2 <= 1) & (np.abs(b.Z - z) <= .8) & (b.Y < yy - r * .4), 'white_concrete' if i % 4 < 2 else 'light_gray_concrete')
        else: ball(b, x, yy + r * .5, z, 2, B_); i % 5 == 0 and [curve(b, lambda t: (x + s * r * sin(t * 2.7), yy + r * .6 - r * .75 * (1 - cos(t * 2.7)), z), 40, .9, B_) for s in (-1, 1)]
    x, yy, z = f(1); [line(b, (x, yy, z), (x + s * 22, yy + 5, z + 8), 2, B_) for s in (-1, 1)]; [curve(b, lambda u: (C + s * (14 + 28 * u), y - 6 - 12 * u * u, 44 + 16 * u), 50, lambda u: 4 - 2.6 * u, [('blue_concrete', 1)]) for s in (-1, 1)]; [ball(b, C + s * 14, y - 2, 26, 2.6, 'black_concrete') or ball(b, C + s * 16, y - 2, 25, 1.2, 'sea_lantern') for s in (-1, 1)]
    # restos caidos: costillas en la arena, nubes e islotes
    around(9, 25, lambda i, a, x, z: curve(b, lambda u: (x - cos(a) * 9 * u * u, g - 4 + 22 * u, z - sin(a) * 9 * u * u), 36, lambda u: 1.8 - 1.2 * u, B_), .3); [ball(b, C + cos(k * 2.4) * (38 + k * .7), 8 + k * 29 % 84, C + sin(k * 2.4) * (38 + k * .7), 4 + k % 4, CL, 'empty') for k in range(44)]; chain(b, (C + 30, 0, C + 30), (C + 8, 100, C + 10), 'polished_deepslate', 2.6); return finish(b, 'sea_lantern', 32)

def lullaby():
    b = R_(33, 'lullaby', 130, 40); g = 40; R, A = polar(b); PK = [('pink_wool', 3), ('white_wool', 2)]; b.cyl(C, C, 27, g - 5, g - 1, 'gold_block'); ringfloor(b, ['white_concrete'], 1, 25); b.set((R <= 24) & (b.Y == g - 1) & (np.abs(((A * 12 / TAU) % 1) - .5) < .25), 'pink_concrete'); b.cyl(C, C, 5, g - 1, g - 1, 'gold_block'); b.cone(C, C, 24, 2, 1, 'gold_block'); b.cyl(C, C, 7, 2, g - 6, 'gold_block'); b.set((R <= 13 - np.abs(b.Y - 20) * .5) & (np.abs(b.Y - 20) < 18), PK)
    # movil de cuna: luna, estrellas, ovejas, colgando de un aro
    torus(b, C, 122, C, 46, 1.8, 'pink_wool'); torus(b, C, 122, C, 24, 1.4, 'white_wool'); [line(b, (C, 126, C), (C + cos(a) * 46, 122, C + sin(a) * 46), .8, 'gold_block') for a in np.arange(0, TAU, TAU / 8)]
    def moon(x, y, z): ball(b, x, y, z, 9, 'ochre_froglight'); ball(b, x + 5, y + 2, z - 2, 7.5, 'air')
    def st(x, y, z, r): q = np.arctan2(b.Y - y, b.X - x); d = np.sqrt((b.X - x) ** 2 + (b.Y - y) ** 2); b.set((np.abs(b.Z - z) <= 1.4) & (d <= r * (.5 + .5 * np.abs(np.cos((q - pi / 2) * 2.5)) ** 1.5)), 'yellow_concrete'); b.set((np.abs(b.Z - z) <= .5) & (d <= r * .4), 'ochre_froglight')
    def sheep(x, y, z): b.ell(x, y, z, 6, 4.6, 4.6, 'white_wool'); ball(b, x - 6, y + 2, z, 2.6, 'black_wool'); [b.box(int(x + p), int(y - 8), int(z + q), int(x + p), int(y - 4), int(z + q), 'black_wool') for p in (-3, 3) for q in (-2, 2)]
    for i, a in enumerate(np.arange(.2, TAU, TAU / 9)): x, z = C + cos(a) * 45, C + sin(a) * 45; y = 62 + i * 23 % 34; line(b, (x, y, z), (x, 121, z), .35, 'white_wool'); (moon, lambda *q: st(*q, 8), sheep)[i % 3](x, y, z)
    # juguetes colosales alrededor: cubos de letras, peonza y tambor
    for i, a in enumerate((.5, 1.3, 2.0, 2.7, 3.5, 5.9)): x, z = round(C + cos(a) * 54), round(C + sin(a) * 54); m = ('light_blue_concrete', 'pink_concrete', 'yellow_concrete', 'lime_concrete')[i % 4]; y = 6 + i * 9 % 22; b.box(x - 8, y, z - 8, x + 8, y + 16, z + 8, 'white_concrete'); b.box(x - 6, y + 2, z - 9, x + 6, y + 14, z + 9, m); b.box(x - 9, y + 2, z - 6, x + 9, y + 14, z + 6, m); b.box(x - 1, y + 4, z - 9, x + 1, y + 12, z + 9, 'white_concrete')
    around(12, 26, lambda i, a, x, z: (b.box(round(x), g, round(z), round(x), g + 5, round(z), 'gold_block'), ball(b, x, g + 7, z, 1.6, ['pearlescent_froglight', 'pink_concrete'][i % 2])), .1); star(b, 40, 10, 116, 28, 66, ['pearlescent_froglight', 'yellow_concrete'], .6); return finish(b, 'pearlescent_froglight', 33)

def dragon_sky():
    b = R_(34, 'dragon_sky', 150, 50); g = 50; B_ = [('bone_block', 5), ('calcite', 1)]; ST = [('deepslate', 3), ('cobbled_deepslate', 2), ('soul_soil', 1)]; isle(b, 29, 34, ST, [('soul_soil', 2), ('cobbled_deepslate', 2)], 3); ringfloor(b, ['deepslate_bricks', 'polished_deepslate', 'deepslate_bricks', 'bone_block', 'deepslate_bricks'], 5); R, A = polar(b)
    def drag(cx, cy, cz, k, h, m):
        ch, sh = cos(h), sin(h); T = lambda x, y, z: (cx + (x * ch - z * sh) * k, cy + y * k, cz + (x * sh + z * ch) * k); curve(b, lambda u: T(6 * sin(u * 6), 4 * sin(u * 5), -26 + 60 * u), int(120 * k), lambda u: (3.6 - 2.8 * abs(u - .35) * 1.5) * k * .7 + .3, m); ball(b, *T(0, 2, -29), 3.4 * k, m); line(b, T(0, 1, -31), T(0, 0, -37), 1.8 * k, m); [line(b, T(s * 1.5, 4, -28), T(s * 4, 8, -22), .7 * k, m) for s in (-1, 1)]
        for s in (-1, 1): curve(b, lambda u: T(s * 34 * u, 4 + 12 * sin(u * 2.6), -8 + 6 * u * u), int(70 * k), lambda u: (1.6 - .9 * u) * k, m); [line(b, T(s * 34 * u, 4 + 12 * sin(u * 2.6), -8 + 6 * u * u), T(s * 34 * u * .8, -2 + 6 * sin(u * 2), 18 - 8 * u), .6 * k, m) for u in (.3, .5, .7, .9, 1)]
        [b.put(*[round(v) for v in T(s * 1.8, 3, -31.5)], 'verdant_froglight') for s in (-1, 1)]
    drag(C, 118, C + 34, 1.7, 0, B_); drag(C - 50, 84, C + 4, .8, .7, B_); drag(C + 50, 72, C + 10, .9, -.8, B_); drag(C - 30, 104, C - 40, .6, 2.4, B_)
    # agujas de hueso, calaveras y fuego verde
    around(10, 42, lambda i, a, x, z: (isle(b, 6 + i % 3 * 2, 14 + i * 5 % 12, ST, 'soul_soil', .8, 3, x, z, 26 + i * 11 % 40), curve(b, lambda u: (x + 5 * u * u * cos(a), 26 + i * 11 % 40 + 24 * u, z + 5 * u * u * sin(a)), 40, lambda u: 2.4 - 1.8 * u, B_)), .3); around(10, 27, lambda i, a, x, z: (curve(b, lambda u: (x - cos(a) * 5 * u * u, g - 3 + 15 * u, z - sin(a) * 5 * u * u), 26, lambda u: 1.7 - 1.2 * u, B_), b.put(round(x + 2), g, round(z), 'verdant_froglight')), .15); star(b, 70, 12, 146, 40, 74, ['verdant_froglight', 'sea_lantern'], .4); return finish(b, 'verdant_froglight', 34)

def curtain_call():
    b = R_(35, 'curtain_call', 120, 34); g = 34; M = [('nether_wart_block', 3), ('crimson_hyphae', 2), ('red_concrete', 1)]; R, A = polar(b); isle(b, 28, 18, M, M); ringfloor(b, ['crimson_nylium', 'nether_wart_block', 'crimson_planks', 'nether_wart_block', 'gold_block'], 5)
    # telon de carne con pliegues que laten y mil bocas
    w = 60 + 4 * np.sin(A * 34) + 3 * np.sin(b.Y * .12 + A * 5); b.set((np.abs(R - w) < 2.2) & (b.Y >= 4) & (b.Y <= 116), M); b.set((np.abs(R - w + 2.4) < .8) & (np.sin(A * 17 + b.Y * .06) > .86) & (b.Y >= 4) & (b.Y <= 116), 'magenta_terracotta')
    def mouth(a, y, k, r=54): x, z = C + cos(a) * r, C + sin(a) * r; tx, tz = -sin(a), cos(a); p = (b.X - x) * tx + (b.Z - z) * tz; dp = (b.X - x) * cos(a) + (b.Z - z) * sin(a); e = (p / (9 * k)) ** 2 + ((b.Y - y) / (6 * k)) ** 2; b.set((e <= 1) & (np.abs(dp) <= 4 * k), 'red_concrete'); b.set((e <= .62) & (np.abs(dp) <= 4.6 * k), 'black_concrete'); b.set((e <= .72) & (e > .32) & (np.abs(dp) <= 4.8 * k) & (p.round() % 3 != 0), 'bone_block')
    mouth(pi / 2, 74, 2.6, 52); [mouth(a, y, k) for a, y, k in ((.3, 54, 1.2), (.75, 88, 1), (2.4, 92, 1.1), (2.85, 50, 1.3), (3.6, 80, 1), (5.8, 74, 1.1), (.05, 96, .8), (3.2, 106, .8), (5.2, 50, .9), (4.2, 48, .9))]
    # palcos-costilla y arana de colmillos
    for y in (g + 14, g + 32): b.set((np.abs(R - 47) < 3) & (b.Y >= y - 1) & (b.Y <= y) & (np.sin(A * 9) > -.4) & (b.Z > C - 40), 'red_nether_bricks'); b.set((np.abs(R - 44.4) < .7) & (b.Y >= y) & (b.Y <= y + 1) & (np.sin(A * 9) > -.4) & (b.Z > C - 40), 'gold_block')
    around(18, 48, lambda i, a, x, z: [ball(b, x, g + 16 + q * 18, z, 1.7, 'bone_block') for q in (0, 1)], .1); torus(b, C, 92, C, 13, 1.2, 'gold_block'); torus(b, C, 98, C, 8, 1, 'gold_block'); [line(b, (C + cos(a) * 13, 92, C + sin(a) * 13), (C + cos(a) * 13, 84, C + sin(a) * 13), .8, 'bone_block') or ball(b, C + cos(a) * 13, 94, C + sin(a) * 13, 1.3, 'shroomlight') for a in np.arange(0, TAU, TAU / 10)]; line(b, (C, 98, C), (C, 119, C), 1, 'nether_wart_block'); return finish(b, 'shroomlight', 35)

def upside_garden():
    b = R_(36, 'upside_garden', 140, 46); g = 46; H = 'warped_hyphae'; L = [('warped_wart_block', 5), ('shroomlight', .3)]; N = [('warped_nylium', 4), ('warped_wart_block', 1)]; isle(b, 28, 24, [('blackstone', 1), ('warped_hyphae', 1), ('netherrack', 2)], N); ringfloor(b, ['warped_nylium', 'warped_planks', 'warped_nylium', 'warped_planks', 'warped_nylium'], 5); R, A = polar(b)
    # el jardin cuelga del cielo: suelo invertido, setos, arboles, fuente y cascada que cae hacia arriba
    top = 132 - 5 * np.sin(A * 5) * np.clip(R / 60, 0, 1); b.set((R <= 72) & (b.Y >= top), [('netherrack', 2), ('blackstone', 1), ('warped_nylium', 1)]); b.set((R <= 72) & (b.Y >= top - 1) & (b.Y < top), N); [b.set((np.abs(R - r) < 1.4) & (b.Y >= 120) & (b.Y < 131) & (np.sin(A * 3 + r) > -.8), L) for r in (20, 30, 40)]
    for i in range(16):
        a = i * TAU / 16; r = 50 if i % 2 else 26; x, z = C + cos(a) * r, C + sin(a) * r; h = 26 + i * 7 % 22; curve(b, lambda u: (x + 4 * sin(u * 3), 130 - h * u, z), int(h * 1.5), lambda u: 2.4 - u, H); b.ell(x, 130 - h, z, 9, 6, 9, L, 2, 0); [b.box(round(x + cos(q) * 7), int(130 - h) - 0, round(z + sin(q) * 7), round(x + cos(q) * 7), int(130 - h) + 4 + int(q * 7) % 8, round(z + sin(q) * 7), 'warped_wart_block', 'empty') for q in np.arange(0, TAU, .9)]
    b.cyl(C, C, 10, 124, 130, 'polished_blackstone_bricks'); b.cyl(C, C, 8, 122, 126, 'cyan_stained_glass'); curve(b, lambda u: (C + 2 * sin(u * 9), 122 - 54 * u, C + 2 * cos(u * 9)), 80, lambda u: 2.6 - 2 * u, [('cyan_stained_glass', 3), ('sea_lantern', 1)], 'empty')
    # tijeras abiertas en el horizonte y enredaderas
    [line(b, (C, 78, C + 56), (C + s * 34, 120, C + 58), 3.4, 'iron_block') or line(b, (C, 78, C + 56), (C + s * 20, 48, C + 56), 2.4, 'red_nether_bricks') or torus(b, C + s * 24, 40, C + 56, 9, 2.2, 'red_nether_bricks', 'z') for s in (-1, 1)]; ball(b, C, 78, C + 55, 4, 'gold_block'); around(16, 34, lambda i, a, x, z: curve(b, lambda u: (x + 5 * sin(u * 7 + i), 8 + (30 + i * 7 % 40) * u, z + 5 * cos(u * 6 + i)), 60, .8, 'twisting_vines_plant' if 0 else 'warped_wart_block', 'empty'), .1); around(8, 27, lambda i, a, x, z: tree(b, x, g - 1, z, 9 + i % 3 * 3, H, 'warped_wart_block', 3, 4), .4); return finish(b, 'shroomlight', 36)

def volcano_choir():
    b = R_(37, 'volcano_choir', 130, 34); g = 34; K = [('blackstone', 3), ('basalt', 3), ('smooth_basalt', 2), ('magma_block', .25)]; R, A = polar(b); b.set((R <= 72) & (b.Y >= 6) & (b.Y <= 9), [('lava', 1)]); b.set((R <= 72) & (b.Y <= 5) & (b.Y >= 4), 'blackstone'); b.set((R <= 73) & (R > 70) & (b.Y >= 4) & (b.Y <= 13), K); isle(b, 27, 27, K, K); ringfloor(b, ['polished_basalt', 'smooth_basalt', 'gilded_blackstone', 'smooth_basalt', 'polished_basalt'], 5)
    # volcanes-cantores: cada uno con boca, ojos de brasa y columna de humo
    for i, (a, s) in enumerate(((.15, .9), (.75, 1.1), (1.57, 1.6), (2.4, 1.1), (3.0, .9), (3.7, .7), (5.7, .7))):
        x, z = C + cos(a) * (56 - 3 * s), C + sin(a) * (56 - 3 * s); h = 44 * s; d = np.sqrt((b.X - x) ** 2 + (b.Z - z) ** 2); r = 17 * s; b.set((d <= r * (1 - (b.Y - 5) / h * .66) + 1.2 * np.sin(np.arctan2(b.Z - z, b.X - x) * 7)) & (b.Y >= 5) & (b.Y <= 5 + h), K); b.set((d <= r * .3) & (b.Y >= h - 3) & (b.Y <= 5 + h), [('magma_block', 1), ('shroomlight', 1)])
        fx, fz = -cos(a), -sin(a); tx, tz = sin(a), -cos(a); q = lambda y: r * (1 - (y - 5) / h * .66); yb = 5 + h * .55; yo = 5 + h * .32; [ball(b, x + fx * q(yb) + tx * s2 * 4 * s, yb, z + fz * q(yb) + tz * s2 * 4 * s, 2.4 * s, 'shroomlight') for s2 in (-1, 1)]; [ball(b, x + fx * q(yo + v) + tx * p, yo + v, z + fz * q(yo + v) + tz * p, 1.6 * s, 'magma_block') for p in np.arange(-3 * s, 3.1 * s, 1.5) for v in np.arange(-4 * s, 4.1 * s, 2)]; [ball(b, x + 3 * sin(k), min(126, 8 + h + k * 5), z + 3 * cos(k * 1.3), 3 * s + k * .6, [('gray_wool', 2), ('black_wool', 2), ('gray_concrete', 1)], 'empty') for k in range(9)]
        curve(b, lambda u: (x + fx * (r * (.3 + .75 * u)) + tx * 2 * sin(u * 8), 5 + h * (1 - u) ** 1.0, z + fz * (r * (.3 + .75 * u)) + tz * 2 * sin(u * 8)), 50, 1.3 * s, 'magma_block')
    around(14, 27, lambda i, a, x, z: (b.cyl(x, z, 1.8, g - 8, g + 5 + i * 7 % 15, [('polished_basalt', 1)]), b.cyl(x, z, .9, g + 5 + i * 7 % 15, g + 5 + i * 7 % 15, 'magma_block')), .1); star(b, 50, 40, 120, 28, 60, ['magma_block', 'shroomlight'], .5); return finish(b, 'shroomlight', 37)

def blood_moon():
    b = R_(38, 'blood_moon', 140, 44); g = 44; S = [('polished_blackstone_bricks', 4), ('deepslate_bricks', 2), ('cracked_polished_blackstone_bricks', 1)]; R, A = polar(b); disc(b, 27, 0, g - 1, S); b.set((R <= 27) & (b.Y < g - 6) & (b.Y >= 0) & (R > 22 + 3 * np.sin(b.Y * .2)), 'air'); ringfloor(b, ['polished_blackstone', 'red_nether_bricks', 'polished_blackstone', 'red_concrete', 'polished_blackstone'], 5); b.set((R >= 25) & (R <= 27.3) & (b.Y >= g) & (b.Y <= g + 1 + 2 * (np.sin(A * 26) > 0)) & (b.Z > C - 24), S)
    # luna de sangre enorme con crateres y silueta de murcielago
    m = (C, 90, 150); ball(b, *m, 38, [('red_concrete', 4), ('red_terracotta', 2), ('shroomlight', 1), ('red_nether_bricks', 1)]); [ball(b, C + dx, 90 + dy, 150 - sqrt_(38 ** 2 - dx * dx - dy * dy), r, 'red_nether_bricks') for dx, dy, r in ((-16, 12, 6), (12, 18, 4), (18, -8, 7), (-8, -18, 5), (-22, -8, 4))]; [curve(b, lambda u: (C + s * 26 * u, 92 + 9 * sin(u * 2.8), 104), 40, 2.6, 'black_concrete') for s in (-1, 1)]; [line(b, (C + s * 26 * u, 92 + 9 * sin(u * 2.8), 104), (C + s * 22 * u, 88 + 4 * sin(u * 9), 104), 1, 'black_concrete') for s in (-1, 1) for u in np.linspace(.1, 1, 20)]; ball(b, C, 92, 104, 4, 'black_concrete'); [b.cone(C + s * 2, 104, 1.5, 95, 4, 'black_concrete') for s in (-1, 1)]
    # ciudad gotica de agujas a contraluz
    around(15, 50, lambda i, a, x, z: spire(b, round(x), round(z), 4 + i % 3, 0, 34 + i * 17 % 46, S, [('deepslate_tiles', 1)], 18 + i % 4 * 4, 'red_stained_glass', False) if sin(a) < .82 else None, .1); around(13, 66, lambda i, a, x, z: spire(b, round(x), round(z), 5, 0, 20 + i * 23 % 60, 'black_concrete', 'black_concrete', 20, 'shroomlight', False) if sin(a) < .7 else None, .3)
    [ball(b, C + cos(k * 2.4) * (24 + k * .6), 66 + k * 23 % 60, C + sin(k * 2.4) * (24 + k * .6), .9, 'black_wool') or line(b, (C + cos(k * 2.4) * (24 + k * .6) - 3, 68 + k * 23 % 60, C + sin(k * 2.4) * (24 + k * .6)), (C + cos(k * 2.4) * (24 + k * .6) + 3, 68 + k * 23 % 60, C + sin(k * 2.4) * (24 + k * .6)), .4, 'black_wool') for k in range(44)]; around(8, 24.5, lambda i, a, x, z: b.box(round(x), g, round(z), round(x), g + 5, round(z), 'polished_blackstone') or b.put(round(x), g + 6, round(z), 'shroomlight'), .39); return finish(b, 'shroomlight', 38)

def sea_of_gold():
    b = R_(39, 'sea_of_gold', 120, 30); g = 30; G = [('gold_block', 6), ('raw_gold_block', 2), ('ochre_froglight', .15)]; R, A = polar(b); f = np.clip((R - 25) / 14., 0, 1); wv = (7 * np.sin(b.X * .11 + .6 * np.sin(b.Z * .07)) + 6 * np.sin(b.Z * .13 + b.X * .05)) * f; b.set((R <= 74) & (b.Y <= g - 2 + wv) & (b.Y >= g - 14 + wv * .5), G); disc(b, 25, g - 4, g - 1, 'gold_block'); ringfloor(b, ['gilded_blackstone', 'gold_block', 'polished_blackstone', 'gold_block', 'emerald_block'], 5)
    # monedas gigantes de canto y tumbadas
    def coin(x, y, z, r, ax): p, q, w = dict(y=(b.X - x, b.Z - z, b.Y - y), z=(b.X - x, b.Y - y, b.Z - z), x=(b.Z - z, b.Y - y, b.X - x))[ax]; d = np.sqrt(p ** 2 + q ** 2); b.set((d <= r) & (np.abs(w) <= 1.4), 'gold_block'); b.set((d <= r * .8) & (d > r * .68) & (np.abs(w) <= 1.6), 'raw_gold_block'); b.set((np.abs(p) + np.abs(q) <= r * .4) & (np.abs(w) <= 1.7), 'ochre_froglight')
    [coin(C + cos(a) * r0, g + y, C + sin(a) * r0, r, ax) for a, r0, y, r, ax in ((.3, 40, 8, 11, 'x'), (1.1, 48, 12, 14, 'z'), (1.9, 46, 8, 11, 'z'), (2.7, 42, 14, 13, 'x'), (3.5, 50, 6, 9, 'x'), (5.8, 46, 10, 12, 'x'), (5.2, 52, 4, 9, 'z'))]; [coin(C + cos(k * 2.4) * (26 + k), 64 + k * 13 % 46, C + sin(k * 2.4) * (26 + k), 3 + k % 3, 'xyz'[k % 3]) for k in range(26)]
    # mano titanica que emerge del oro y deja caer una lluvia
    x, z = C, C + 56; curve(b, lambda u: (x, g - 8 + 40 * u, z), 50, lambda u: 9 - 2 * u, 'gold_block'); b.ell(x, g + 40, z - 2, 14, 10, 8, 'gold_block'); [curve(b, lambda u: (x - 12 + k * 8, g + 46 + 24 * sin(u * 1.4), z - 4 - 10 * u * u), 44, lambda u: 3.6 - 1.2 * u, 'gold_block') for k in range(4)]; curve(b, lambda u: (x + 12 + 9 * sin(u * 1.5), g + 36 + 16 * u, z - 6 * u), 34, 3.2, 'gold_block'); b.cyl(x, z, 10, g + 24, g + 27, 'emerald_block')
    around(9, 27, lambda i, a, X, Z: (b.cone(X, Z, 4, g - 2, 6 + i % 3 * 2, G, .8), ball(b, X, g + 5 + i % 3 * 2, Z, 1, ['emerald_block', 'diamond_block', 'redstone_block'][i % 3])), .2); return finish(b, 'ochre_froglight', 39)

def endless_rail():
    b = R_(40, 'endless_rail', 120, 40); g = 40; K = [('polished_blackstone_bricks', 3), ('blackstone', 2), ('polished_deepslate', 1)]; R, A = polar(b); disc(b, 27, g - 5, g - 1, K); ringfloor(b, ['polished_deepslate', 'polished_blackstone', 'polished_deepslate', 'polished_blackstone'], 6); [b.box(C - 23, g - 1, C + s * 5, C + 23, g - 1, C + s * 5, 'iron_block') for s in (-1, 1)]; [b.box(x, g - 1, C - 7, x, g - 1, C + 7, 'crimson_planks') for x in range(C - 21, C + 22, 6)]; [b.box(C - 23, g - 1, C + s * 5, C + 23, g - 1, C + s * 5, 'iron_block') for s in (-1, 1)]
    # vias retorcidas en el vacio: helice, bucle y rizo
    def rail(f, n, w=3.4):
        P = [np.array(f(i / (n - 1)), float) for i in range(n)]
        for i in range(n - 1):
            d = P[i + 1] - P[i]; s = np.array([-d[2], 0, d[0]]); L = np.linalg.norm(s); s = s / L if L > .05 else np.array([1., 0, 0]); [ball(b, *(P[i] + s * w * q), .5, 'iron_block') for q in (-1, 1)]; i % 5 == 0 and line(b, tuple(P[i] - s * (w + 1.4)), tuple(P[i] + s * (w + 1.4)), .4, 'crimson_planks')
    rail(lambda u: (C + cos(u * 14) * (40 + 18 * u), 6 + 104 * u, C + sin(u * 14) * (40 + 18 * u)), 1000); rail(lambda u: (4 + 142 * u, 70 + 24 * sin(u * TAU), C + 48 + 10 * sin(u * 9)), 300); rail(lambda u: (C + 60 * cos(u * TAU), 24 + 10 * sin(u * 3 * TAU), C + 60 * sin(u * TAU)), 600)
    # trenes fantasma en las vias
    def train(f, u0, n, du):
        for k in range(n):
            x, y, z = f(u0 + k * du); y += 4; b.box(int(x) - 4, int(y) - 2, int(z) - 4, int(x) + 4, int(y) + 5, int(z) + 4, 'polished_deepslate' if k == 0 else 'red_nether_bricks'); b.box(int(x) - 5, int(y) + 6, int(z) - 5, int(x) + 5, int(y) + 6, int(z) + 5, 'polished_blackstone'); [b.box(int(x) + p, int(y), int(z) + q, int(x) + p + (0 if abs(p) == 4 else 2), int(y) + 2, int(z) + q + (2 if abs(p) == 4 else 0), 'shroomlight') for p, q in ((-4, -2), (4, -2), (-2, -4), (-2, 4))]
            if k == 0: b.cyl(round(x), round(z), 1.6, int(y) + 6, int(y) + 12, 'gold_block'); [ball(b, x + 2 * j, y + 14 + j * 2, z + j, 2 + j * .5, [('gray_wool', 1), ('black_wool', 1)], 'empty') for j in range(6)]
    train(lambda u: (4 + 142 * u, 70 + 24 * sin(u * TAU), C + 48 + 10 * sin(u * 9)), .72, 4, -.075); train(lambda u: (C + cos(u * 14) * (40 + 18 * u), 6 + 104 * u, C + sin(u * 14) * (40 + 18 * u)), .8, 4, -.018); train(lambda u: (C + 60 * cos(u * TAU), 24 + 10 * sin(u * 3 * TAU), C + 60 * sin(u * TAU)), .05, 4, .034)
    around(8, 26, lambda i, a, x, z: b.box(round(x), g, round(z), round(x), g + 9, round(z), 'polished_deepslate') or b.box(round(x) - 1, g + 10, round(z) - 1, round(x) + 1, g + 11, round(z) + 1, ['red_stained_glass', 'shroomlight'][i % 2]), .39); [ball(b, C + cos(k * 2.4) * 34, 10 + k * 9 % 100, C + sin(k * 2.4) * 34, .6, 'magma_block', 'empty') for k in range(40)]; return finish(b, 'shroomlight', 40)

def hall_of_doors():
    b = R_(41, 'hall_of_doors', 140, 50); g = 50; O = [('obsidian', 3), ('crying_obsidian', 1)]; R, A = polar(b); isle(b, 27, 22, [('deepslate_tiles', 2), ('obsidian', 2)], 'polished_deepslate'); ringfloor(b, ['polished_blackstone', 'deepslate_tiles', 'crying_obsidian', 'deepslate_tiles', 'polished_blackstone'], 5)
    V = [('purple_stained_glass', 'pearlescent_froglight'), ('light_blue_stained_glass', 'sea_lantern'), ('orange_stained_glass', 'shroomlight'), ('lime_stained_glass', 'verdant_froglight'), ('red_stained_glass', 'shroomlight'), ('white_stained_glass', 'sea_lantern'), ('yellow_stained_glass', 'ochre_froglight')]; FR = [O, 'gold_block', 'quartz_bricks', 'dark_oak_wood', 'red_nether_bricks', 'waxed_oxidized_copper', 'polished_blackstone_bricks', 'end_stone_bricks']
    def door(x, y, z, k, ax, i):
        w, h = int(4 * k), int(9 * k); fr = FR[i % 8]; v = V[i % 7]; bx = (lambda p0, y0, p1, y1, q, m: b.box(int(x) + p0, int(y) + y0, int(z) - q, int(x) + p1, int(y) + y1, int(z) + q, m)) if ax == 'z' else (lambda p0, y0, p1, y1, q, m: b.box(int(x) - q, int(y) + y0, int(z) + p0, int(x) + q, int(y) + y1, int(z) + p1, m)); t = max(1, int(k)); bx(-w - t, -t, w + t, h + t, max(1, int(k * .7)), fr); bx(-w, 0, w, h, max(1, int(k * .7)), 'air'); bx(-w, 0, w, h, 0, v[0]); bx(-1, h // 2 - 1, 1, h // 2 + 1, 0, v[1])
    door(C, 40, C + 58, 6.5, 'z', 0); i = 0
    for r, n, ys in ((44, 11, (26, 60, 92)), (62, 14, (14, 46, 78, 108))):
        for j in range(n):
            a = j * TAU / n + r * .1; x, z = C + cos(a) * r, C + sin(a) * r
            if (abs(x - C) < 34 and z > C + 20) or (abs(x - C) < 12 and z < C): continue
            for y in ys: door(x, y + (j * 13 % 15), z, 1.2 + (i * 7 % 5) * .35, 'x' if abs(cos(a)) > .7 else 'z', i); i += 1
    [b.box(round(C + cos(q) * (28 + k * 2.6)) - 1, g - 1 + k, round(C + sin(q) * (28 + k * 2.6)) - 1, round(C + cos(q) * (28 + k * 2.6)) + 1, g - 1 + k, round(C + sin(q) * (28 + k * 2.6)) + 1, 'polished_deepslate') for q in (.4, 1.2, 1.95, 2.75, 5.9, 3.5) for k in range(9)]; star(b, 60, 8, 134, 30, 72, ['pearlescent_froglight', 'crying_obsidian'], .6); return finish(b, 'pearlescent_froglight', 41)

def nebula():
    b = R_(42, 'nebula', 150, 60); g = 60; CL = [[('pink_stained_glass', 4), ('magenta_stained_glass', 3), ('pearlescent_froglight', .15)], [('purple_stained_glass', 4), ('blue_stained_glass', 2), ('sea_lantern', .1)], [('light_blue_stained_glass', 3), ('cyan_stained_glass', 2), ('sea_lantern', .1)]]; R, A = polar(b); isle(b, 26, 20, [('end_stone', 3), ('purpur_block', 1)], 'purpur_block', 1.5); ringfloor(b, ['purpur_block', 'end_stone_bricks', 'purpur_block', 'magenta_concrete', 'purpur_block'], 5)
    # galaxia espiral con nucleo y manta colosal recortada contra ella
    for arm in range(4):
        for i in range(90): u = i / 89; a = arm * TAU / 4 + u * 3.6; r = 9 + 62 * u; ball(b, C + cos(a) * r, 116 + 8 * sin(u * 6 + arm), C + sin(a) * r, 5 - 3 * u + 1.2 * sin(i * 2.3), CL[arm % 3], 'empty')
    ball(b, C, 116, C, 11, [('ochre_froglight', 2), ('pearlescent_froglight', 3)]); [ball(b, C + cos(k * 2.4) * (40 + k * .5), 8 + k * 31 % 80, C + sin(k * 2.4) * (40 + k * .5), 5 + k % 4 * 1.5, CL[k % 3], 'empty') for k in range(34)]
    y = 74; z0 = C + 44; b.set((np.abs(b.X - C) <= 40) & (np.abs(b.Z - z0) <= (17 - np.abs(b.X - C) * .4)) & (np.abs(b.Y - y - np.abs(b.X - C) ** 1.3 * .13) <= 3.4 - np.abs(b.X - C) * .06), [('purple_concrete', 3), ('magenta_concrete', 1), ('black_concrete', 2)]); curve(b, lambda u: (C, y - 2 * u, z0 + 14 + 16 * u), 30, 1.2, 'purple_concrete'); [ball(b, C + s * 5, y + 2, z0 - 17, 1.8, 'pearlescent_froglight') or curve(b, lambda u: (C + s * (4 + 3 * u), y - 1, z0 - 17 - 8 * u), 12, .9, 'purple_concrete') for s in (-1, 1)]; [b.put(round(C + s * (6 + q * 5)), round(y + 4 + (6 + q * 5) ** 1.3 * .13 - q * .3), round(z0 - 3 + q % 3), 'sea_lantern') for s in (-1, 1) for q in range(6)]
    around(7, 40, lambda i, a, x, z: (ball(b, x, 34 + i * 13 % 40, z, 4 + i % 3, [('end_stone', 2), ('purpur_block', 1)]), torus(b, x, 34 + i * 13 % 40, z, 8 + i % 3, .7, 'pearlescent_froglight')) if sin(a) < .7 else None, .2); star(b, 130, 6, 146, 28, 74, ['sea_lantern', 'pearlescent_froglight', 'ochre_froglight'], .4); return finish(b, 'pearlescent_froglight', 42)

def non_euclid():
    b = R_(43, 'non_euclid', 140, 54); g = 54; W = 'smooth_quartz'; Q = 'quartz_bricks'; K = 'black_concrete'; R, A = polar(b); disc(b, 26, g - 3, g - 1, W); [b.set((R <= 25) & (((b.X - C + 100) // 4 + (b.Z - C + 100) // 4) % 2 == 0) & (b.Y == g - 1), K)]; b.cone(C, C, 26, 20, 1, W); [b.box(C - 25 + k, g - 4 - k, C - 25 + k, C + 25 - k, g - 4 - k, C + 25 - k, [W, K][k % 2]) for k in range(24)]
    # triangulo de Penrose, cubo hiperbolico y escaleras en las seis direcciones
    z = C + 54; v = [(C - 34, 62), (C + 34, 62), (C, 121)]; 
    for i in range(3): p, q = v[i], v[(i + 1) % 3]; [line(b, (p[0], p[1], z + d), (q[0], q[1], z + d * -1), 3.2, m) for d, m in ((-5, W), (0, 'light_gray_concrete'), (5, K))]
    def fst(x, y, z, n, w, d, up, m):
        for i in range(n): X, Z = x + d[0] * i * 2, z + d[1] * i * 2; Y = y + up * i * 2; px, pz = (abs(d[1]) * w, abs(d[0]) * w); b.box(min(X, X + d[0]) - px, Y, min(Z, Z + d[1]) - pz, max(X, X + d[0]) + px, Y + 1, max(Z, Z + d[1]) + pz, m if i % 2 else K)
    fst(16, 14, 24, 20, 3, (0, 1), 1, W); fst(134, 120, 24, 24, 3, (0, 1), -1, Q); fst(24, 100, 30, 18, 3, (1, 0), 1, W); fst(130, 24, 40, 14, 3, (-1, 0), 1, Q); fst(20, 60, 60, 14, 3, (0, 1), 1, Q); fst(132, 40, 100, 16, 3, (0, -1), 1, W); fst(40, 112, 20, 20, 3, (0, 1), 0, W); fst(108, 118, 60, 14, 3, (0, 1), -1, K if 0 else Q)
    def cube(x, y, z, r, m): [b.box(x + a * r - 1, y + c * r - 1, z - r, x + a * r + 1, y + c * r + 1, z + r, m) or b.box(x + a * r - 1, y - r, z + c * r - 1, x + a * r + 1, y + r, z + c * r + 1, m) or b.box(x - r, y + a * r - 1, z + c * r - 1, x + r, y + a * r + 1, z + c * r + 1, m) for a in (-1, 1) for c in (-1, 1)]
    [(cube(x, y, z_, 12, W), cube(x, y, z_, 5, K), [line(b, (x + p * 5, y + q * 5, z_ + s * 5), (x + p * 12, y + q * 12, z_ + s * 12), .6, 'light_gray_concrete') for p in (-1, 1) for q in (-1, 1) for s in (-1, 1)], ball(b, x, y, z_, 2, 'sea_lantern')) for x, y, z_ in ((26, 88, C + 30), (125, 80, C + 20), (30, 34, C - 24), (120, 52, C - 30))]; [b.box(*(lambda x, y, z_: (x, y, z_, x + 2, y + 2, z_ + 2))(round(C + cos(k * 2.4) * (34 + k * .5)), 10 + k * 29 % 120, round(C + sin(k * 2.4) * (34 + k * .5))), [W, K][k % 2]) for k in range(60)]; return finish(b, 'sea_lantern', 43)

def field_of_faces():
    b = R_(44, 'field_of_faces', 130, 30); g = 30; W = [('white_concrete', 3), ('calcite', 2), ('smooth_quartz', 1)]; R, A = polar(b); h = g - 1 + np.clip((R - 24) / 20., 0, 1) * (5 + 5 * np.sin(b.X * .09) * np.sin(b.Z * .08)); b.set((R <= 74) & (b.Y <= h) & (b.Y >= g - 5), [('light_gray_concrete', 2), ('calcite', 2), ('white_wool', 1)]); ringfloor(b, ['smooth_quartz', 'light_gray_concrete', 'smooth_quartz', 'purpur_block', 'smooth_quartz'], 5)
    # mascaras colosales semienterradas; una sin rasgos preside
    def face(x, y, z, k, a, kind):
        dx, dz = -cos(a), -sin(a); tx, tz = -dz, dx; p = (b.X - x) * tx + (b.Z - z) * tz; q = (b.X - x) * dx + (b.Z - z) * dz; e = (p / (9 * k)) ** 2 + ((b.Y - y) / (13 * k)) ** 2; dep = 5 * k * np.sqrt(np.clip(1 - e, 0, 1)); b.set((e <= 1) & (q <= dep) & (q >= dep - 2.6 * k), W)
        if kind: sf = (q <= dep + .8) & (q >= dep - 1.6 * k); [b.set(sf & (((p - s * 3.6 * k) / (2 * k)) ** 2 + ((b.Y - y - 3 * k) / ((1.1 if kind % 2 else 2) * k)) ** 2 <= 1), 'black_concrete') for s in (-1, 1)]; b.set(sf & (np.abs(p) <= 3.6 * k) & (np.abs(b.Y - y + 6 * k - (p / k) ** 2 * (.16 if kind == 1 else -.16 if kind == 2 else 0)) <= (.8 if kind < 3 else 2.4) * k), 'black_concrete'); b.set((q <= dep + 1.6 * k) & (q >= dep - 1) & (np.abs(p) <= .9 * k) & (b.Y >= y - 2.5 * k) & (b.Y <= y + 2.5 * k), W); b.set((q <= dep) & (q >= dep - 1) & (np.abs(p + 3.6 * k) < .7) & (b.Y < y + 1 * k) & (b.Y > y - 7 * k) & (kind == 2), 'light_blue_concrete')
    face(C, 72, C + 56, 3.4, pi / 2, 0); around(11, 44, lambda i, a, x, z: face(x, g + 9 + i * 5 % 9, z, 1.1 + i % 3 * .3, a, 1 + i % 3) if sin(a) < .8 else None, .1); around(13, 63, lambda i, a, x, z: face(x, g + 26 + i * 11 % 26, z, 1.9, a, 1 + (i + 1) % 3) if sin(a) < .55 else None, .25)
    [face(C + cos(k * 2.4) * (30 + k), 84 + k * 11 % 36, C + sin(k * 2.4) * (30 + k), .55, k * 2.4, 1 + k % 3) for k in range(20)]; b.set((((b.X - C) / 24.) ** 2 + ((b.Y - 118) / 5.) ** 2 <= 1) & (np.abs(b.Z - C - 48) < 3) & (np.sin(b.X * .8) > .1), 'gold_block'); star(b, 40, 40, 124, 28, 66, ['pearlescent_froglight'], .5); return finish(b, 'pearlescent_froglight', 44)

def checkmate():
    b = R_(45, 'checkmate', 130, 34); g = 34; W = [('smooth_quartz', 3), ('white_concrete', 1)]; K = [('polished_blackstone', 3), ('black_concrete', 2)]; R, A = polar(b); s = 6; chk = ((b.X - C + 303) // s + (b.Z - C + 303) // s) % 2 == 0; th = 3 + 10 * np.clip((R - 24) / 50., 0, 1); fl = (b.Y < g) & (b.Y >= g - th) & ((R <= 26) | (np.sin(b.X // s * 7.3 + b.Z // s * 3.1) > -.2 - 0 * R)); b.set(fl & (R <= 73) & chk, W); b.set(fl & (R <= 73) & ~chk, K); drop = (np.sin(b.X // s * 5.1 + b.Z // s * 9.7) > .3) & (R > 34); b.set(drop & (b.Y >= g - 2) & (b.Y < g + 40), 'air')
    # piezas titanicas en dos filas enfrentadas
    base = [6, 6, 5, 4, 4.4, 3.2, 2.8, 2.5, 2.4, 2.2]
    def lathe(x, z, prof, m, k, y0): [b.cyl(x, z, prof[min(len(prof) - 1, int(y / k))] * k, y0 + y, y0 + y, m) for y in range(int(len(prof) * k))]; return y0 + int(len(prof) * k)
    def king(x, z, k, m): y = lathe(x, z, base + [2.6 - q * .05 for q in range(10)] + [4, 2.6, 3, 3.4, 3.8, 4], m, k, g - 6); b.box(int(x - k), y, int(z - k), int(x + k), int(y + 9 * k), int(z + k), 'gold_block'); b.box(int(x - 3 * k), int(y + 4 * k), int(z - k), int(x + 3 * k), int(y + 6 * k), int(z + k), 'gold_block')
    def queen(x, z, k, m): y = lathe(x, z, base + [2.5 - q * .05 for q in range(9)] + [3.6, 2.4, 3, 3.6, 4.2], m, k, g - 6); [b.cone(x + cos(q) * 3.4 * k, z + sin(q) * 3.4 * k, 1.1 * k, y, 4 * k, 'gold_block') for q in np.arange(0, TAU, TAU / 8)]; ball(b, x, y + 2 * k, z, 2 * k, m)
    def rook(x, z, k, m): y = lathe(x, z, base + [3] * 7 + [4.4, 4.6, 4.6], m, k, g - 6); [b.cyl(x + cos(q) * 3.6 * k, z + sin(q) * 3.6 * k, 1.1 * k, y, y + int(2 * k), m) for q in np.arange(0, TAU, TAU / 6)]
    def bishop(x, z, k, m): y = lathe(x, z, base + [2.2] * 7 + [3.8, 2], m, k, g - 6); b.ell(x, y + 5 * k, z, 3.2 * k, 6 * k, 3.2 * k, m); ball(b, x, y + 12 * k, z, 1.2 * k, 'gold_block')
    def pawn(x, z, k, m): y = lathe(x, z, base + [2, 3.6, 2], m, k, g - 4); ball(b, x, y + 2.6 * k, z, 3.4 * k, m)
    king(C, C + 54, 2.3, K); queen(C - 26, C + 46, 1.9, K); rook(C + 28, C + 46, 1.9, K); bishop(C - 46, C + 28, 1.6, K); rook(C + 48, C + 24, 1.6, K); [pawn(C + x, C + z, 1.3, K) for x, z in ((-38, 8), (38, 6))]; [pawn(C + x, C + z, 1.3, W) for x, z in ((-34, -20), (34, -22))]; bishop(C - 48, C - 34, 1.5, W); queen(C + 48, C - 36, 1.6, W); king(C - 24, C - 56, 1.5, W); rook(C + 24, C - 56, 1.4, W)
    # mano que baja a mover
    b.ell(C + 4, 118, C + 20, 14, 6, 11, 'light_gray_concrete'); [curve(b, lambda u: (C - 6 + q * 7, 116 - 16 * u, C + 12 - 7 * sin(u * 2.4)), 30, lambda u: 2.9 - u, 'light_gray_concrete') for q in range(4)]; b.box(C - 8, 122, C + 14, C + 16, 129, C + 28, 'white_wool'); return finish(b, 'sea_lantern', 45)

def heartbeat():
    b = R_(46, 'heartbeat', 130, 36); g = 36; SK = [('sculk', 6), ('deepslate', 1)]; D_ = [('deepslate_tiles', 3), ('cracked_deepslate_tiles', 1)]; CY = [('cyan_stained_glass', 2), ('sea_lantern', 1)]; R, A = polar(b); w = 60 + 5 * np.sin(A * 5 + b.Y * .06) + 3 * np.sin(b.Y * .3 + A * 11); b.set((R > w) & (R <= w + 5) & (b.Y >= 2), SK); isle(b, 28, 24, SK, SK, 3, 6); ringfloor(b, ['deepslate_tiles', 'sculk', 'deepslate_tiles', 'sculk', 'deepslate_tiles'], 5)
    # corazon titanico suspendido con venas luminosas a las paredes; costillas como jaula
    y, z = 88, C + 30; b.set((((b.X - C) / 19.) ** 2 + ((b.Y - y + 4) / 23.) ** 2 + ((b.Z - z) / 16.) ** 2 <= 1), [('sculk', 3), ('warped_wart_block', 2), ('cyan_terracotta', 1)]); [ball(b, C + s * 11, y + 13, z, 12, [('sculk', 3), ('warped_wart_block', 2)]) for s in (-1, 1)]; d = np.sqrt(((b.X - C) / 20.) ** 2 + ((b.Y - y - 1) / 25.) ** 2 + ((b.Z - z) / 17.) ** 2); b.set((np.abs(np.sin(b.X * .22 + b.Y * .17) + np.sin(b.Y * .21 - b.Z * .25)) < .13) & (d < 1.25), CY, 'solid')
    for i in range(12): a = i * TAU / 12 + .2; e = (C + cos(a) * 62, 20 + i * 19 % 90, C + sin(a) * 62); f = lambda u: (C + (e[0] - C) * u + 4 * sin(u * 9 + i), y + (e[1] - y) * u + 6 * sin(u * 5 + i), z + (e[2] - z) * u); curve(b, f, 120, lambda u: 2.8 - 1.2 * u + 1.4 * sin(u * 3), SK, 'empty'); [ball(b, *[q + (1.6 if j == 1 else 0) for j, q in enumerate(f(u))], 1.4, CY) for u in np.linspace(.15, .95, 9)]
    [curve(b, lambda u: (C + s * 50 * cos(u * 1.4) ** .5 if u < 1 else C, 14 + 96 * sin(u * 1.57), C - 34 + q * 15), 130, lambda u: 2.6 - u, 'bone_block') for s in (-1, 1) for q in range(7)]; around(11, 27, lambda i, a, x, z_: (curve(b, lambda u: (x + 2 * sin(u * 5), g - 4 + (10 + i * 5 % 9) * u, z_), 24, lambda u: 1.8 - u, SK), ball(b, x, g + 7 + i * 5 % 9, z_, 1.2, 'sea_lantern')), .2); b.set((R <= 60) & (b.Y >= 1) & (b.Y <= 3), [('sculk', 4), ('cyan_stained_glass', 1), ('sea_lantern', .1)]); return finish(b, 'sea_lantern', 46)

def last_second():
    b = R_(47, 'last_second', 150, 50); g = 50; S = [('end_stone_bricks', 2), ('smooth_sandstone', 2), ('calcite', 1)]; G = 'gold_block'; K = 'black_concrete'; R, A = polar(b); disc(b, 26, g - 4, g - 1, G); ringfloor(b, ['white_concrete'], 1, 24.5); [line(b, (C + cos(a) * 18.5, g - 1, C + sin(a) * 18.5), (C + cos(a) * 22, g - 1, C + sin(a) * 22), 1, K) for a in np.arange(0, TAU, TAU / 12)]; line(b, (C, g - 1, C), (C, g - 1, C + 16), .9, K); line(b, (C, g - 1, C), (C - 1, g - 1, C + 11), 1.2, K); line(b, (C, g - 1, C), (C + 2, g - 1, C + 19), .4, 'red_concrete')
    # explosion congelada: anillos de escombro saliendo de un reloj roto en el horizonte
    m = (C, 92, C + 56); q = np.sqrt((b.X - m[0]) ** 2 + (b.Y - m[1]) ** 2); crack = (np.abs((b.X - C) * .5 + (b.Y - 92) - 5 * np.sin(b.X * .4)) < 2.5) | (np.abs((b.X - C) - (b.Y - 92) * .6 + 4 * np.sin(b.Y * .5)) < 2); b.set((q <= 34) & (np.abs(b.Z - m[2]) <= 2) & ~crack, 'white_concrete'); b.set((q <= 37) & (q > 33) & (np.abs(b.Z - m[2]) <= 3) & ~crack, G); [line(b, (C + cos(a) * 26, 92 + sin(a) * 26, m[2] - 3), (C + cos(a) * 31, 92 + sin(a) * 31, m[2] - 3), 1.2, K) for a in np.arange(0, TAU, TAU / 12)]; line(b, (C, 92, m[2] - 4), (C, 122, m[2] - 4), 1.3, K); line(b, (C, 92, m[2] - 4), (C - 4, 112, m[2] - 4), 1.8, K); ball(b, C, 92, m[2] - 4, 3, G)
    for i in range(240):
        a = i * 2.39996; r = 27 + (i * 7919 % 97) / 97 * 45; y = 8 + (i * 6151 % 101) / 101 * 134
        if sin(a) > .5 and r > 40 and 50 < y < 134: continue
        x, z = C + cos(a) * r, C + sin(a) * r; k = i % 5; (ball(b, x, y, z, 1 + i % 3 * .8, S) if k < 2 else b.box(int(x) - 2, int(y), int(z) - 1, int(x) + 2, int(y) + 1, int(z) + 1, S) if k == 2 else b.box(int(x) - 1, int(y) - 3, int(z) - 1, int(x) + 1, int(y) + 3, int(z) + 1, 'quartz_pillar') if k == 3 else cog(b, x, y, z, 3 + i % 3, 'xyz'[i % 3], G, 1) if i % 2 == 0 else None)
    around(4, 45, lambda i, a, x, z: (cog(b, x, 70 + i * 17 % 40, z, 13, 'x', 'waxed_copper_block', 3)), .1) if 0 else None; [curve(b, lambda u: (C + cos(a) * (30 + 30 * u), g - 8 + 10 * u + 3 * sin(u * 9), C + sin(a) * (30 + 30 * u)), 60, 1, [('ochre_froglight', 1), ('smooth_sandstone', 2)], 'empty') for a in np.arange(.3, TAU, .9)]; return finish(b, 'ochre_froglight', 47)

def corona():
    b = R_(48, 'corona', 140, 40); g = 40; F = [('shroomlight', 3), ('ochre_froglight', 2), ('magma_block', 2), ('orange_concrete', 1)]; GL = [('orange_stained_glass', 3), ('yellow_stained_glass', 2), ('red_stained_glass', 1)]; K = [('blackstone', 3), ('polished_blackstone', 2), ('gilded_blackstone', 1)]; R, A = polar(b); h = 14 + 4 * np.sin(b.X * .12 + np.sin(b.Z * .1) * 2) + 3 * np.sin(b.Z * .16); b.set((R <= 74) & (b.Y <= h) & (b.Y >= h - 4), F); isle(b, 27, 14, K, K); ringfloor(b, ['polished_blackstone', 'gold_block', 'polished_blackstone', 'gold_block', 'polished_blackstone', 'ochre_froglight'], 4)
    # prominencias solares: arcos de plasma de lado a lado
    for i in range(9): a = i * TAU / 9 + .2; w = .5 + i % 3 * .25; p, q = (C + cos(a) * 52, C + sin(a) * 52), (C + cos(a + w) * 58, C + sin(a + w) * 58); H = 40 + i * 13 % 50; [curve(b, lambda u: (p[0] + (q[0] - p[0]) * u - cos(a) * 12 * sin(u * pi), 12 + H * sin(u * pi), p[1] + (q[1] - p[1]) * u - sin(a) * 12 * sin(u * pi)), 160, r, m, 'empty') for r, m in ((1.6, F), (3, GL))]
    # el sol muerto: esfera negra agrietada con corona
    m = (C, 92, C + 50); ball(b, *m, 22, K); d = np.sqrt((b.X - m[0]) ** 2 + (b.Y - m[1]) ** 2 + (b.Z - m[2]) ** 2); b.set((d <= 22.4) & (d > 19) & (np.abs(np.sin(b.X * .3 + b.Y * .2) * np.sin(b.Y * .33 - b.X * .22) + .2 * np.sin(b.Z * .5)) < .12), F, 'solid'); ang = np.arctan2(b.Y - m[1], b.X - m[0]); dd = np.sqrt((b.X - m[0]) ** 2 + (b.Y - m[1]) ** 2); b.set((np.abs(b.Z - m[2]) < 1.2) & (dd > 24) & (dd <= 28 + 13 * np.abs(np.sin(ang * 8 + .5 * np.sin(ang * 3))) ** 2.2), [('ochre_froglight', 2), ('yellow_stained_glass', 3), ('orange_stained_glass', 2)]); [chain(b, (C + s * 20, 86, C + 46), (C + s * 62, 40 + (s + 1) * 12, C + 20), 'polished_blackstone', 2) for s in (-1, 1)]
    around(10, 27, lambda i, a, x, z: curve(b, lambda u: (x - cos(a) * 4 * u * u, g - 3 + (12 + i % 2 * 8) * u, z - sin(a) * 4 * u * u), 28, lambda u: 2 - 1.6 * u, 'gold_block'), .31); star(b, 60, 22, 136, 28, 70, ['shroomlight', 'ochre_froglight'], .6); return finish(b, 'ochre_froglight', 48)

def blueprint():
    b = R_(49, 'blueprint', 150, 50); g = 50; BL = [('blue_concrete', 5), ('lapis_block', 1)]; LB = 'light_blue_concrete'; W = 'white_concrete'; R, A = polar(b); grid = ((b.X - C) % 6 == 0) | ((b.Z - C) % 6 == 0); b.set((R <= 74) & (b.Y == 18), BL); b.set((R <= 74) & (b.Y == 18) & grid, LB); disc(b, 26, g - 4, g - 1, BL); b.set((R <= 26) & (b.Y == g - 1) & grid, LB); b.cyl(C, C, 26, g - 4, g - 1, W, 25); b.cyl(C, C, 22, g - 1, g - 1, W, 21.4); b.cyl(C, C, 11, g - 1, g - 1, W, 10.4); [line(b, (C, g - 1, C), (C + cos(a) * 21, g - 1, C + sin(a) * 21), .4, W) for a in (pi / 4, 3 * pi / 4, 5 * pi / 4, 7 * pi / 4)]
    # las ruinas dibujadas en alambre blanco: piramide, torre, cupula, barco, portal
    def wire(pts, edges, m=W, r=.5): [line(b, pts[i], pts[j], r, m) for i, j in edges]
    def pyr(x, y, z, r, h): P = [(x - r, y, z - r), (x + r, y, z - r), (x + r, y, z + r), (x - r, y, z + r), (x, y + h, z)]; wire(P, ((0, 1), (1, 2), (2, 3), (3, 0), (0, 4), (1, 4), (2, 4), (3, 4))); [wire([(x - r * k, y + h * (1 - k), z - r * k), (x + r * k, y + h * (1 - k), z - r * k), (x + r * k, y + h * (1 - k), z + r * k), (x - r * k, y + h * (1 - k), z + r * k)], ((0, 1), (1, 2), (2, 3), (3, 0)), 'light_blue_stained_glass') for k in (.75, .5, .25)]
    def tower(x, y, z, r, h): [torus(b, x, y + k, z, r, .5, W if k % 12 == 0 else 'light_blue_stained_glass') for k in range(0, h + 1, 6)]; [line(b, (x + cos(a) * r, y, z + sin(a) * r), (x + cos(a) * r, y + h, z + sin(a) * r), .5, W) for a in np.arange(0, TAU, TAU / 6)]; [line(b, (x + cos(a) * (r + 2), y + h, z + sin(a) * (r + 2)), (x, y + h + r * 2, z), .5, W) for a in np.arange(0, TAU, TAU / 6)]
    def dome(x, y, z, r): [torus(b, x, y, z, r, .5, W, ax, a1=pi) if ax != 'y' else torus(b, x, y, z, r, .5, W) for ax in 'xyz']; [torus(b, x, y + r * sin(k), z, r * cos(k), .4, 'light_blue_stained_glass') for k in (.4, .8, 1.15)]
    pyr(C - 48, 20, C + 22, 15, 26); tower(C + 46, 20, C + 30, 8, 60); dome(C + 50, 20, C - 14, 15); tower(C - 50, 20, C - 22, 6, 42); pyr(C + 26, 86, C - 34, 9, 18); dome(C - 36, 84, C - 4, 10); wire([(C - 20, 60, C + 56), (C + 20, 60, C + 56), (C + 20, 116, C + 56), (C - 20, 116, C + 56), (C - 14, 66, C + 56), (C + 14, 66, C + 56), (C + 14, 110, C + 56), (C - 14, 110, C + 56)], ((0, 1), (1, 2), (2, 3), (3, 0), (4, 5), (5, 6), (6, 7), (7, 4)), W, 1.2); b.box(C - 13, 67, C + 56, C + 13, 109, C + 56, 'light_blue_stained_glass')
    # compas y regla del tamano de montanas
    [curve(b, lambda u: (C + s * 44 * u, 144 - 90 * u, C + 40 + 8 * u), 160, lambda u: 3 - 2.2 * u, 'iron_block') for s in (-1, 1)]; ball(b, C, 144, C + 40, 6, 'gold_block'); [b.box(3, 30 + k, 20 + k // 2, 5, 32 + k, 24 + k // 2, 'oak_planks' if k % 6 else 'black_concrete') for k in range(96)]; [b.box(*(lambda x, y, z: (x, y, z, x + 1 + k % 3, y + 1 + k % 3, z + 1 + k % 3))(round(C + cos(k * 2.4) * (28 + k * .6)), 28 + k * 37 % 110, round(C + sin(k * 2.4) * (28 + k * .6))), [LB, W, 'light_blue_stained_glass'][k % 3], 'empty') for k in range(64)]; return finish(b, 'sea_lantern', 49)

NEW = [moth_moon, bottle_sea, spore_cosmos, inside_the_watch, endless_harvest, amber_heart, last_act, inverted_river, worm_gullet, orrery, hall_of_mirrors, paper_storm, aurora_tundra, jade_canopy, sky_of_feathers, sakura_void, midnight_trench, reef_dome, prism, the_scaffold, infected_vein, marble_crowd, whale_fall, lullaby, dragon_sky, curtain_call, upside_garden, volcano_choir, blood_moon, sea_of_gold, endless_rail, hall_of_doors, nebula, non_euclid, field_of_faces, checkmate, heartbeat, last_second, corona, blueprint]
def check(b):
    q = (np.sqrt((b.X - C) ** 2 + (b.Z - C) ** 2) <= 21)[:, 0, :]; fl = b.a[:, b.g - 1, :]; free = (b.a[:, b.g:b.g + 9, :] > 1) & np.broadcast_to(q[:, None, :], (SZ, 9, SZ)); free[C, 0, C - 21] = False; return bool((fl[q] > 1).all()), int(free.sum())
if __name__ == '__main__':
    out = sys.argv[1]; os.makedirs(out, exist_ok=True)
    for f in NEW:
        if sys.argv[2:] and f.__name__ not in sys.argv[2:]: continue
        try: b = f(); assert b.name == f.__name__
        except Exception: import traceback; print(f.__name__, 'ERROR', traceback.format_exc()[-600:]); continue
        bad = learn(b); s, l = check(b); print(b.name, b.a.shape, int((b.a > 1).sum()), 'ok' if s and not l else ('MAL', s, l), 'NO EXISTE' if bad else '', bad, flush=True); render(b, f'{out}/{b.name}.png', s=2)
