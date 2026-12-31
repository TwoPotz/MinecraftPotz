"""Jefe secreto, grifo y gente del campamento."""
from mobs_lords import *
from mobs_lords import M, G, AU, TH, art, aureole, plumes, curl, pair, tail
def origin():
    W, K, A = M('f4efe2', 'plate', 'e8b840'), M('2a2440', 'rune', 'ffe6a0'), M('e8b840', 'gold', 'fff6d0'); g = 'ffe6a0'; WG, WT = M('fbf6e8', 'feather', 'ffd060'), M('c8a0ff', 'feather', 'fff0c0'); CL = M('ece4d4', 'cloth', 'e8b840')
    m = robed('origin', 6, (16, 18, 9), W, W, M('f0e6d0', 'skin'), [(12, 5, 9, A), (16, 9, 12, CL), (21, 10, 16, M('d8cdb8', 'tatter', 'e8b840'))], 20, 14, A, 6)
    m.box('body', (-5, -15, -5.2), (10, 11, 1), K, face=art(['...gggg...', '..gwwwwg..', '.gw....wg.', '.w..gg..w.', '.w.gwwg.w.', '.w.gwwg.w.', '.w..gg..w.', '.gw....wg.', '..gwwwwg..', '...gggg...', '....gg....'], {'g': (g, True), 'w': ('ffffff', True)}))
    for s in (-1, 1): m.part(f'pad{s}', (s * 9, -17, 0), (0, 0, s * 14), 'body').box(f'pad{s}', (-5, -3, -6), (10, 5, 12), A).box(f'pad{s}', (-3, -6, -4), (6, 3, 8), W).box(f'pad{s}', (-.5, -13, -.5), (1, 8, 1), G(g))
    m.part('head', (0, -18, -1), (-4, 0, 0), 'body').box('head', (-5, -11, -5), (10, 11, 10), W, face=art(['kkkkkkkkkk', 'k........k', 'k..gggg..k', '..g.ww.g..', '.g.wwww.g.', '..g.ww.g..', '...gggg...', '..........', 'k...gg...k', 'kk..gg..kk', '.kk.gg.kk.'], {'k': 'e8b840', 'g': (g, True), 'w': ('ffffff', True)}))
    for i, h in enumerate((5, 8, 11, 8, 5)): m.box('head', (-5 + i * 2 + .1 * i, -11 - h, -5.5), (2, h, 2), A).box('head', (-4.5 + i * 2 + .1 * i, -12 - h, -5), (1, 1, 1), G('ffffff'))
    aureole(m, 'head', (0, -6, 7), 16, A, 16, (2, 1), G(g), 8); plumes(m, WG, A, 19, 28, -15, 5, 2, 'body', 42, 24, tip=8, tipmat=WT)
    for i, s in enumerate((-1, 1)): m.part(f'arm{i}', (s * 7, -8, 3), (-58, -s * 34, 0), 'body').box(f'arm{i}', (-1.5, 0, -1.5), (3, 15, 3), W).box(f'arm{i}', (-2.5, 13, -2.5), (5, 5, 5), A).box(f'arm{i}', (-3, 19, -3), (6, 6, 6), G(('ff9a40', '60c8ff')[i]))
    m.part('weapon', (0, m.hand - 1, 0), (-30, 0, 0), 'right_forearm').box('weapon', (-1, -1, -30), (2, 2, 46), A).box('weapon', (-3, -3, -34), (6, 6, 6), W).box('weapon', (-1, -7, -38), (2, 14, 6), K).box('weapon', (-.5, -2, -48), (1, 4, 14), G(g))
    return ring(m, M('f4efe2', 'rune', 'ffe080'), 7, 27, 4, (6, 9, 3), 12, True)
def griffin():
    F, D, W = M('b8803c', 'fur'), M('8a5a28', 'fur'), M('f4ecd8', 'feather', 'c89048'); B, T = M('f0b030', 'chitin'), M('6a4420', 'feather', 'e0b060'); S = M('4a2c5a', 'plate', 'e8c050')
    m = beast('griffin', 12, (11, 11, 11), (10, 9, 11), F, D, 4, M('2a2018'), B, 2); m.box('body', (-6, -9, -11.6), (12, 9, 7), W).box('body', (-5, -9.4, -2), (10, 2, 7), S)
    m.part('neck', (0, -6, -9), (24, 0, 0), 'body').box('neck', (-3.5, -9, -3.5), (7, 11, 7), W).box('neck', (-4.5, -3, -4.5), (9, 5, 9), W)
    m.part('head', (0, -8, -1), (-24, 0, 0), 'neck').box('head', (-4, -7, -6), (8, 8, 8), W, face=art(['........', '........', 'kk....kk', 'kyk..kyk', '.kk..kk.', '........', '........', '........'], {'k': '2a1808', 'y': ('ffd040', True)})).box('head', (-2, -4, -10), (4, 4, 4), B).box('head', (-1.5, -1, -10.5), (3, 3, 2), B)
    m.part('jaw', (0, 0, -5), (10, 0, 0), 'head').box('jaw', (-1.5, 0, -4), (3, 1, 4), B)
    for s in (-1, 1): m.part(f'ear{s}', (s * 3, -6, 0), (-24, 0, s * 18), 'head').box(f'ear{s}', (-1, -6, -.5), (2, 6, 1), T)
    plumes(m, W, D, 14, 20, -9, 1, 6, 'body', 38, 26, tip=6, tipmat=T); return tail(m, 'body', (0, -6, m.rear - 1), [F, F, T], [(2, 2, 8), (2, 2, 8), (5, 3, 5)], 34, 14)
def folk(n, skin, shirt, pants, hair, eye, dress=False):
    """Persona de 1.9 bloques con brazos articulados y botas."""
    SK, SH, PA, HR = M(skin), M(shirt, 'cloth', 'e0c080'), M(pants, 'cloth'), M(hair, 'fur'); BO = M('3a2618', 'plate', '8a6a3a'); m = Model(n); m.part('body', (0, 12, 0)).box('body', (-4, -12, -2.5), (8, 12, 5), SH).box('body', (-4.5, -2, -3), (9, 2, 6), BO)
    m.part('head', (0, -12, 0), parent='body').box('head', (-4, -8, -4), (8, 8, 8), SK, face=art(['........', '........', 'hh....hh', '.w e.w e'.replace(' ', ''), '........', '...ss...', '........', '........'], {'h': hair, 'w': 'ffffff', 'e': eye, 's': 'a06a50'}) if False else (lambda px, w, h: [px(x, y, c) for x, y, c in ((1, 3, hair), (2, 3, hair), (5, 3, hair), (6, 3, hair), (1, 4, 'ffffff'), (2, 4, eye), (5, 4, eye), (6, 4, 'ffffff'), (3, 6, 'a05a48'), (4, 6, 'a05a48'))])).box('head', (-4.5, -9, -4.5), (9, 3, 9), HR).box('head', (-4.5, -7, 1), (9, 8, 4), HR)
    for a, s in (('right_arm', -1), ('left_arm', 1)): f = a[:-3] + 'forearm'; m.part(a, (s * 5.5, -10.5, 0), (-4, 0, -s * 4), 'body').box(a, (-1.5, -1.5, -2), (3, 7, 4), SH); m.part(f, (0, 5, 0), (-14, 0, 0), a).box(f, (-1.4, 0, -1.8), (3, 6, 4), SK)
    for l, s in (('right_leg', -1), ('left_leg', 1)): m.part(l, (s * 2, 12, 0)).box(l, (-2, 0, -2), (4, 9, 4), PA).box(l, (-2.4, 7, -2.6), (5, 5, 5), BO)
    if dress: m.part('skirt', (0, 0, 0), parent='body').box('skirt', (-5, 0, -3.5), (10, 7, 7), SH)
    m.hand = 6; return m
def town_smith():
    m = folk('town_smith', 'b87850', '7a4028', '3a3844', '7a2814', '3a7a50'); L = M('5a3a22', 'plate', 'c89048'); m.box('body', (-3.5, -10, -3.2), (7, 10, 1), L); m.part('skirt', (0, 0, 0), parent='body').box('skirt', (-4, 0, -3.4), (8, 6, 1), L); m.box('head', (-4.7, -7, -4.8), (9, 2, 2), M('b8832c', 'plate', 'ffe090')).part('braid', (3.5, -3, 3), (12, 0, -10), 'head').box('braid', (-1.5, 0, -1.5), (3, 11, 3), M('7a2814', 'fur'))
    m.part('weapon', (0, 5, 0), (-24, 0, 0), 'right_forearm').box('weapon', (-1, -1, -9), (2, 2, 13), WOOD).box('weapon', (-2.5, -3.5, -13), (5, 7, 4), M('8a8e9c', 'metal')); return m
def town_trader():
    m = folk('town_trader', 'e0b088', '2a5a9a', '4a3a2a', '3a2a1c', '4a6a9a', True); H = M('8a6a3a', 'cloth', 'e0c050'); m.box('head', (-7, -9.5, -7), (14, 1, 14), H).box('head', (-4, -14, -4), (8, 5, 8), H).box('head', (-4.2, -11, -4.2), (8, 1, 8), M('c03030', 'cloth')); m.part('pack', (0, -11, 2.5), parent='body').box('pack', (-5, 0, 0), (10, 12, 6), M('6a4426', 'plate', 'c89048')).box('pack', (-6, -4, 1), (12, 4, 4), M('3a7a6a', 'wrap')).box('pack', (5, 3, 1), (2, 5, 3), M('c03030', 'cloth')).box('pack', (-7, 5, 1), (2, 4, 3), G('ffd060')); return m
def town_scribe():
    m = folk('town_scribe', '9a6a4a', '5a3a8a', '2a2438', 'd8d4e0', '6a4aa0', True); V = M('5a3a8a', 'cloth', 'f0d080'); m.box('skirt', (-5.5, 6, -4), (11, 5, 8), V).box('head', (-5, -9.5, -3), (10, 11, 9), V).box('head', (-5, -9.5, -5), (10, 3, 3), V).box('body', (-4.6, -12.5, -3), (9, 4, 6), M('f0d080', 'cloth')); m.part('shield', (0, 5, -2), (28, 0, 0), 'left_forearm').box('shield', (-4, -5, -2), (8, 10, 2), M('7a2030', 'plate', 'f0c050')).box('shield', (-3.5, -4.5, -2.6), (7, 9, 1), M('f4ecd0')); return m
def town_tamer():
    m = folk('town_tamer', 'c89068', '4a7a3a', '5a4630', '20181c', '8a5a20'); F = M('8a8478', 'fur'); m.box('body', (-6, -13, -3.5), (12, 5, 7), F); m.box('head', (-4.8, -10, -5), (10, 4, 10), F).part('mane', (0, -7, 3), (20, 0, 0), 'head').box('mane', (-3, 0, 0), (6, 13, 3), M('20181c', 'fur'))
    for s in (-1, 1): m.part(f'ear{s}', (s * 3, -10, -2), (0, 0, s * 14), 'head').box(f'ear{s}', (-1.5, -3, -.5), (3, 4, 1), F)
    m.part('weapon', (0, 5, 0), (-60, 0, 0), 'right_forearm').box('weapon', (-.5, -.5, -14), (1, 1, 26), WOOD).box('weapon', (-1.5, -1.5, -17), (3, 3, 3), M('e0c050', 'gold')); return m
ALLIES = [origin, griffin, town_smith, town_trader, town_scribe, town_tamer]
