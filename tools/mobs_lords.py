"""Los 40 jefes nuevos y los 20 guardianes griegos."""
import math
from mobs_new import *
from mobs_new import G, M, serpent, feet, shield, legs2, centaurb
MAR = M('e8e4dc', 'stone', 'c0b8a8')
def ring(m, mat, n, r, y, s, tilt=0, rot=True, part='orbit', parent=None):
    m.part(part, (0, y, 0), (tilt, 0, 0), parent)
    for i in range(n): a = i * 2 * math.pi / n; m.part(f'{"shard" if part == "orbit" else part}{i}', (round(r * math.cos(a), 1), 0, round(r * math.sin(a), 1)), (0, 90 - math.degrees(a) if rot else 0, 0), part).box(f'{"shard" if part == "orbit" else part}{i}', (-s[0] / 2, -s[1] / 2, -s[2] / 2), s, mat)
    return m
def halo(m, mat, r=8, y=-6, z=5, part='head', w=1):
    """Aro vertical detras de la cabeza."""
    for i in range(12): a = i * math.pi / 6; m.part(f'halo{i}', (round(r * math.cos(a), 1), round(y + r * math.sin(a), 1), z), (0, 0, i * 30), part).box(f'halo{i}', (-w, -r * .28, 0), (w * 2, max(2, int(r * .56)), 1), mat)
    return m
def stripe(cols, st='cloth'): return [M(c, st) for c in cols]
def gown(m, mat, trim, y=11, tiers=3, w=8, h=4):
    m.part('skirt', (0, y, 0))
    for i in range(tiers): q = w + i * 3; m.box('skirt', (-q / 2, i * h, -q / 2 + 1), (q, h, q - 2), mat).box('skirt', (-q / 2 - .5, i * h + h - 1, -q / 2 + .5), (q + 1, 1, q - 1), trim)
    return m
# ---------------------------------------------------------------- jefes de ruina
def moth_abbot():
    R = M('5a4838', 'cloth', 'ffc860'); m = wraith('moth_abbot', R, M('d8c0a0', 'fur'), multi('ffd060', [(0, 2), (1, 2), (0, 3), (1, 3), (6, 2), (7, 2), (6, 3), (7, 3), (1, 1), (6, 1)]), R); m.box('body', (-6, -2, -5), (12, 5, 10), M('f0e0c0', 'fur')).box('body', (-1, 4, -4), (2, 8, 1), GOLD)
    for s in (-1, 1): m.part(f'ant{s}', (s * 2, -9, -4), (-20, 0, s * 30), 'head').box(f'ant{s}', (-.5, -12, 0), (1, 12, 1), GOLD).box(f'ant{s}', (-2.5, -11, 0), (5, 1, 1), GOLD).box(f'ant{s}', (-2, -8, 0), (4, 1, 1), GOLD)
    wings(m, M('c09050', 'membrane', 'ffc860'), M('8a6a40', 'fur'), 24, 20, z=4, y=0)
    for w, s in (('wing_r', -1), ('wing_l', 1)): m.box(w, (s * 14 - 3, 5, -.5), (6, 6, 2), G('ffc860')).box(w, (s * 14 - 1.5, 6.5, -1), (3, 3, 3), M('201408'))
    m.part('weapon', (-1, 12, -1), parent='right_arm').box('weapon', (-.5, -.5, -14), (1, 1, 22), WOOD).box('weapon', (-2.5, 1, -16), (5, 7, 5), DARK).box('weapon', (-2, 2, -16.5), (4, 5, 6), G('ffd060')); return m
def drowned_admiral():
    N, S = M('20304a', 'cloth', 'e0c060'), M('4a7870', 'scale'); m = humanoid('drowned_admiral', S, N, N, eyes('80fff0', size=2, mouth='c8e0d0'), M('28303c', 'tatter')); m.box('head', (-7, -11, -4), (14, 4, 8), M('182030', 'cloth', 'e0c060')).box('head', (-4, -14, -3), (8, 3, 6), M('182030', 'cloth', 'e0c060')).box('head', (-1, -12, -5), (2, 3, 1), GOLD)
    for i, x in enumerate((-3, -1, 1, 2)): m.part(f'tent{i}', (x, -2, -4), parent='head').box(f'tent{i}', (-.5, 0, -1), (1, 7 - i % 2 * 2, 1), M('d07080'))
    m.box('right_arm', (-5, -4, -3), (6, 3, 6), GOLD).box('left_arm', (-1, -4, -3), (6, 3, 6), GOLD).box('body', (-1, 0, -3), (2, 11, 1), GOLD).box('body', (-5, 10, -3), (10, 3, 6), M('6a3a20')); cape(m, N, 20, 12)
    m.box('left_arm', (-1.5, 9, -2.5), (5, 5, 5), M('c85030', 'chitin')).box('left_arm', (-2, 14, -4), (3, 6, 4), M('d86038', 'chitin')).box('left_arm', (2, 14, -4), (2, 6, 4), M('d86038', 'chitin'))
    m.part('weapon', (-1, 9, 0), parent='right_arm').box('weapon', (-1.5, -2, -4), (3, 4, 2), GOLD).box('weapon', (-.5, -1, -3), (1, 2, 6), DARK).box('weapon', (-.5, -2, -16), (1, 3, 12), M('a0b0a8', 'metal')).box('weapon', (-.5, -4, -22), (1, 3, 8), M('a0b0a8', 'metal')); return m
def spore_king():
    S, C = M('ece0c8'), M('a02838'); m = brute('spore_king', S, M('d8c8a8'), eyes('ff6050', size=2, mouth='602028'), S, hw=9); m.box('head', (-13, -15, -14), (26, 7, 24), C).box('head', (-9, -20, -10), (18, 5, 16), C).box('head', (-5, -23, -6), (10, 3, 9), C).box('head', (-12, -8, -13), (24, 1, 22), M('f8d0c0'))
    for x, y, z in ((-10, -14, -14.6), (0, -13, -14.6), (7, -15, -14.6), (-6, -19, -10.6), (3, -18, -10.6)): m.box('head', (x, y, z), (4, 4, 1), G('ffe0d0'))
    for i in range(5): m.box('head', (-6 + i * 2.8, -27, -4), (1, 5, 1), GOLD)
    m.box('body', (-10, -25, 3), (8, 5, 8), M('d87050')).box('body', (3, -27, 2), (7, 4, 7), M('d8a050')).box('body', (-8, 0, -6), (16, 7, 12), M('c8b890', 'tatter')); return m
def clockmaker():
    R = M('4a3a58', 'cloth', 'ffd870'); m = humanoid('clockmaker', M('e8c8b0'), R, R, None, DARK, aw=3); m.parts['head']['cubes'][0]['face'] = lambda px, w, h: [px(5, 3, 'ffd870', True), px(6, 3, 'ffd870', True), px(5, 4, 'ffd870', True), px(6, 4, 'ffd870', True), px(2, 4, '301828'), px(3, 6, 'a04050'), px(4, 6, 'a04050')] + [px(x, 2, '504030') for x in (5, 6)] + [px(4, y, '504030') for y in (3, 4)]
    m.box('head', (-4.5, -9, -4.5), (9, 4, 9), M('c8c8d0', 'fur')).box('head', (-4, -13, 0), (8, 5, 6), M('c8c8d0', 'fur')).box('head', (0, -6, -6), (4, 4, 2), GOLD); gown(m, R, GOLD, 10, 3)
    m.part('orbit', (0, 4, 6), (0, 0, 0), 'body').box('orbit', (-6, -6, 0), (12, 12, 1), M('f0e8d0'), ).box('orbit', (-1, -7, .5), (2, 14, 1), GOLD).box('orbit', (-7, -1, .5), (14, 2, 1), GOLD)
    m.part('weapon', (-1, 9, 0), parent='right_arm').box('weapon', (-.5, -.5, -18), (1, 1, 22), DARK).box('weapon', (-2.5, -.5, -14), (5, 1, 4), GOLD).box('weapon', (-1.5, -.5, -22), (3, 1, 5), GOLD); m.box('left_arm', (-1.5, 8, -2), (4, 5, 4), GOLD); return m
def harvest_king():
    S = M('b08030', 'wrap'); m = humanoid('harvest_king', M('e07818', 'wood'), M('5a3018', 'tatter', 'ff9030'), M('6a3820', 'tatter'), lambda px, w, h: [px(x, y, 'ffe060', True) for x, y in ((2, 4), (3, 4), (3, 3), (6, 3), (6, 4), (7, 4), (1, 6), (2, 7), (3, 6), (4, 7), (5, 7), (6, 6), (7, 7), (8, 6))], M('3a2818', 'tatter')); m.parts['head']['cubes'][0].update(o=(-5, -10, -5), s=(10, 10, 10))
    for i, (x, z, h) in enumerate(((-5, -5, 5), (-2, -5, 7), (1, -5, 7), (4, -5, 5), (-5, 3, 6), (4, 3, 6))): m.box('head', (x, -10 - h, z), (1, h, 1), WOOD)
    m.box('head', (-1.5, -13, -1.5), (3, 3, 3), M('3a7028', 'wood')); pauldrons(m, S, 8, -5); m.box('body', (-6, -2, -4), (12, 4, 8), S).box('body', (-5, 12, -3), (10, 9, 6), M('8a4a20', 'tatter')); cape(m, M('6a2010', 'tatter'), 22, 14)
    for a in ('right_arm', 'left_arm'):
        for i in range(3): m.box(a, (-2.5 + i * 1.7, 10, -1), (1, 8, 1), WOOD)
    return weapon(m, 'scythe', WOOD, M('d8dce4', 'metal', 'ff9030'), L=20)
def honey_empress():
    Y, K = M('e0a020', 'chitin'), M('2a1a10', 'chitin'); m = Model('honey_empress'); m.part('body', (0, 8, 0)).box('body', (-4, -4, -4), (8, 9, 8), M('f0d080', 'fur')).box('body', (-3, -10, -3), (6, 7, 5), Y).box('body', (-5, -11, -4), (10, 4, 7), M('fff0c0', 'fur'))
    m.part('abdomen', (0, 11, 2), (45, 0, 0))
    for i, (w, mt) in enumerate(((10, Y), (13, K), (13, Y), (11, K), (8, Y), (5, K))): m.box('abdomen', (-w / 2, -w / 2, i * 4), (w, w, 4), mt)
    m.box('abdomen', (-1, -1, 24), (2, 2, 7), G('ff5030')); m.part('head', (0, -3, -1)).box('head', (-4, -8, -4), (8, 8, 7), Y, face=multi('3a1408', [(0, 3), (0, 4), (1, 3), (1, 4), (1, 5), (6, 3), (6, 4), (6, 5), (7, 3), (7, 4)])); crown(m, GOLD, G('ff5030'), k=6)
    for s in (-1, 1): m.part(f'ant{s}', (s * 2, -8, -3), (25, 0, s * 25), 'head').box(f'ant{s}', (-.5, -9, 0), (1, 9, 1), K)
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 5, 0, 0)).box(a, (-1, -1, -1), (2, 14, 2), K)
    for i in range(2):
        for s in (-1, 1): m.part(f'l{i}{s}', (s * 4, 9 + i * 2, 0), (0, 0, s * -25)).box(f'l{i}{s}', (-1, 0, -1), (2, 11, 2), K)
    weapon(m, 'spear', GOLD, G('ffb020'), x=0, y=13, L=13); return wings(m, M('fff4d0', 'membrane'), K, 24, 11, z=3, y=-8)
def puppeteer():
    R = M('5a1a2a', 'cloth', 'f0d8b0'); m = humanoid('puppeteer', M('f4ece4'), R, M('181018', 'cloth'), eyes('ff5070', size=1, tall=2, mouth='201018', brow='201018'), M('181018', 'cloth'), aw=3); m.box('head', (-4.5, -18, -4.5), (9, 10, 9), M('181018', 'cloth')).box('head', (-7, -9, -7), (14, 1, 14), M('181018', 'cloth')).box('head', (-4.6, -11, -4.6), (9, 2, 9), M('ff5070')).box('body', (-1, 0, -3), (2, 4, 1), M('ff5070')); m.box('body', (-5, 11, 1), (10, 10, 2), R)
    for i, (x, y) in enumerate(((-16, -10), (16, -10), (-19, 6), (19, 6))):
        s = 1 if x > 0 else -1; m.part(f'big{i}', (x, y, 2), (0, 0, s * 12)).box(f'big{i}', (-3, -2, -2), (6, 5, 4), M('f4ece4'))
        for f in range(4): m.box(f'big{i}', (-3 + f * 1.7, 3, -1), (1, 5, 1), M('f4ece4')); m.box(f'big{i}', (-3 + f * 1.7, 8, -.5), (1, 9, 1), G('ff5070')) if f % 2 == 0 else None
        m.box(f'big{i}', (-3.5, -5, -2.5), (7, 3, 5), R)
    m.part('weapon', (-1, 10, -1), parent='right_arm').box('weapon', (-6, 0, -1), (12, 1, 2), WOOD).box('weapon', (-1, 0, -6), (2, 1, 12), WOOD); return m
def eel_queen():
    m = serpent('eel_queen', M('205a6a', 'skin', '60e0a0'), M('184858', 'rune', 'a0ff60'), eyes('d0ff80', size=2, y=.3), hs=(11, 9, 14), w=11, segs=6, L=9, y=16, fin=M('60e0a0', 'membrane'), jaw=M('184858')); crown(m, GOLD, G('a0ff60'), y=-5, r=5, k=5)
    for i in range(5): m.box('head', (-5 + i * 2.2, 3, -14.5), (1, 4, 1), G('e0ffd0'))
    for s in (-1, 1): m.part(f'fin{s}', (s * 5, 0, -2), (0, s * 35, 0), 'head').box(f'fin{s}', (0 if s > 0 else -9, -5, 0), (9, 10, 1), M('60e0a0', 'membrane'))
    return orbiters(m, G('a0ff60'), 4, 14, 10, (1, 7, 1))
def dune_worm():
    m = Model('dune_worm'); A, B, R = M('b08850', 'chitin', '6a4828'), M('8a6438', 'scale'), M('a02020'); m.part('body', (0, 24, 4)); prev = 'body'; hs = (9, 11, 11, 10)
    for i, (w, r) in enumerate(((22, -14), (20, 4), (18, 14), (17, 18))): m.part(f'n{i}', (0, 0 if i == 0 else -hs[i - 1] + 1, 0), (r, 0, 0), prev).box(f'n{i}', (-w / 2, -hs[i], -w / 2), (w, hs[i], w), A if i % 2 == 0 else B).box(f'n{i}', (-w / 2 - 1, -hs[i], -w / 2 - 1), (w + 2, 3, w + 2), A).box(f'n{i}', (-1.5, -hs[i] + 1, w / 2), (3, 3, 5), BONE); prev = f'n{i}'
    m.part('head', (0, -12, -2)).box('head', (-9, -9, -9), (18, 18, 10), B).box('head', (-8, -8, -10), (16, 16, 1), R, face=lambda px, w, h: [px(x, y, 'f0e0c0' if (x + y) % 2 else '300808', False) for x in range(w) for y in range(h) if (int(((x - 7.5) ** 2 + (y - 7.5) ** 2) ** .5)) in (7, 5)] + [px(x, y, 'ff7040', True) for x in range(6, 10) for y in range(6, 10)])
    for a, (x, y, rx, ry) in enumerate(((0, -9, 40, 0), (0, 9, -40, 0), (-9, 0, 0, 40), (9, 0, 0, -40))): m.part(f'fang{a}', (x, y, -9), (rx, ry, 0), 'head').box(f'fang{a}', (-5, -2 if a < 2 else -5, -11), (10, 4, 11) if a < 2 else (4, 10, 11), A).box(f'fang{a}', (-3, -1, -15), (2, 2, 5), BONE).box(f'fang{a}', (1, -1, -15), (2, 2, 5), BONE)
    return m
def astronomer():
    R = M('20285a', 'cloth', 'ffe890'); m = wraith('astronomer', R, M('c8b8c0'), None, R); m.box('head', (-4.5, -6, -4.5), (9, 3, 9), M('f0f0f0', 'wrap')).box('head', (-1, -5, -5), (2, 1, 1), G('ffe890')).box('head', (-3, -1, -5), (6, 8, 3), M('e8e8f0', 'fur')).box('head', (-4, -14, -3), (8, 5, 7), R).box('head', (-3, -19, -1), (6, 5, 5), R).box('head', (-2, -24, 1), (4, 5, 4), R).box('head', (-1.5, -26, 1.5), (3, 3, 3), G('ffe890')); cape(m, M('101438', 'cloth', 'ffe890'), 20, 14, 3)
    m.part('weapon', (-1, 11, 0), parent='right_arm').box('weapon', (-1.5, -1.5, -8), (3, 3, 12), GOLD).box('weapon', (-2, -2, -15), (4, 4, 8), M('283068', 'metal')).box('weapon', (-1.5, -1.5, -16), (3, 3, 1), G('c0d0ff'))
    m.part('orbit', (0, 2, 0), (12, 0, 0))
    for i, (r, s, c) in enumerate(((11, 3, 'c0a080'), (14, 5, '4080d0'), (17, 4, 'e06030'), (20, 6, 'e0c080'), (13, 2, 'c0e0ff'))): a = i * 1.257; m.part(f'shard{i}', (round(r * math.cos(a), 1), 0, round(r * math.sin(a), 1)), parent='orbit').box(f'shard{i}', (-s / 2, -s / 2, -s / 2), (s, s, s), M(c, 'crackstone', 'ffffff')); 
    m.box('shard3', (-5, -.5, -5), (10, 1, 10), G('ffe890')); return m
def mirror_twin():
    C = M('c0e8f0', 'crystal'); m = humanoid('mirror_twin', C, M('80a0b0', 'crystal'), C, lambda px, w, h: [px(x, y, '304860') for x in range(8) for y in (0, 1)] + [px(1, 4, 'ffffff'), px(2, 4, '3050a0'), px(5, 4, '3050a0'), px(6, 4, 'ffffff')] + [px(x, 6, '304050') for x in (2, 3, 4, 5)] + [px(7 - i, i, 'ffffff', True) for i in range(8)], M('405a78', 'crystal'))
    m.part('orbit', (0, 8, 0))
    for i in range(4): a = i * 1.571 + .8; m.part(f'shard{i}', (round(13 * math.cos(a), 1), 0, round(13 * math.sin(a), 1)), (0, 90 - math.degrees(a), 0), 'orbit').box(f'shard{i}', (-4, -8, 0), (8, 16, 1), M('e0f8ff', 'crystal')).box(f'shard{i}', (-5, -9, .2), (10, 1, 1), GOLD).box(f'shard{i}', (-5, 8, .2), (10, 1, 1), GOLD)
    return weapon(m, 'sword', M('304860', 'metal'), G('ffffff'), L=16)
def frozen_librarian():
    R = M('38547a', 'cloth', 'f0f0ff'); m = humanoid('frozen_librarian', M('b8d0e8'), R, R, eyes('e0f8ff', size=2, mouth='6080a0'), M('28405a'), aw=3); m.box('head', (-4.5, -9, -4.5), (9, 4, 9), M('e8f4ff', 'fur')).box('head', (-3, -13, 0), (6, 5, 6), M('e8f4ff', 'fur')).box('head', (-4.5, -5, -5), (3, 3, 1), GOLD).box('head', (1.5, -5, -5), (3, 3, 1), GOLD); gown(m, R, M('f0f0ff', 'fur'), 10, 3); m.box('body', (-5, -2, -3), (10, 4, 6), M('f0f0ff', 'fur'))
    m.part('orbit', (0, 2, 0))
    for i in range(5): a = i * 1.257; m.part(f'shard{i}', (round(14 * math.cos(a), 1), 0, round(14 * math.sin(a), 1)), (15, 90 - math.degrees(a), 10), 'orbit').box(f'shard{i}', (-3, -4, -1), (6, 8, 2), M(('7a2030', '305a40', '3a4a80', '6a4a20', '503060')[i], 'cloth', 'e0c060')).box(f'shard{i}', (-2, -3.5, -1.4), (5, 7, 2), M('f0ecd8'))
    m.part('weapon', (0, 9, -1), parent='right_arm').box('weapon', (-.5, -1, -8), (1, 2, 9), M('2a3a5a')).box('weapon', (-.5, -3, -22), (1, 6, 14), M('f0f4ff', 'fur')); return m
def ancient_mammoth():
    F, D = M('5a4636', 'fur'), M('3e3026', 'fur'); m = quad('ancient_mammoth', F, D, eyes('c0ffff', size=2, y=.4), L=32, W=22, H=20, leg=13, hs=(16, 16, 11), tail=8); m.box('body', (-9, -28, -16), (18, 9, 16), F).box('body', (-11.5, -7, -15), (23, 13, 30), M('6a5644', 'tatter'))
    m.box('head', (-6, -16, -9), (12, 7, 9), F).box('head', (-15, -8, -3), (7, 12, 2), D).box('head', (8, -8, -3), (7, 12, 2), D).box('head', (-9, -10, -12), (18, 3, 1), GOLD).box('head', (-2, -9, -13), (4, 5, 1), G('80ffd0'))
    m.part('tent0', (0, 2, -11), (-15, 0, 0), 'head').box('tent0', (-3.5, 0, -3), (7, 9, 6), D); m.part('tent1', (0, 8, 0), (-12, 0, 0), 'tent0').box('tent1', (-2.5, 0, -2), (5, 9, 5), D); m.part('tent2', (0, 8, 0), (-25, 0, 0), 'tent1').box('tent2', (-2, 0, -1), (4, 6, 4), D)
    for s in (-1, 1):
        for q, yy in ((0, 3), (1, -1)): m.part(f'tusk{s}{q}', (s * (6 + q * 2), yy, -10), (-40 - q * 15, s * (-10 + q * 40), 0), 'head').box(f'tusk{s}{q}', (-2, 0, -2), (4, 14, 4), M('e8dcc0', 'bone')); m.part(f'tuskb{s}{q}', (0, 13, -1), (-55, 0, 0), f'tusk{s}{q}').box(f'tuskb{s}{q}', (-1.5, 0, -1), (3, 12, 3), G('c0ffff'))
    for x, z, h in ((-6, -10, 9), (0, -5, 14), (-4, 1, 11), (4, 2, 9), (-2, 9, 8), (6, 9, 6)): m.box('body', (x, -19 - h, z), (4, h, 4), ICEG if h > 9 else ICE)
    return m
def jade_idol():
    J, L = M('2a8a5a', 'stone', 'e8d060'), M('3aa870', 'crackstone', 'f0e070'); m = Model('jade_idol'); m.part('body', (0, 24, 0)).box('body', (-9, -8, -7), (18, 8, 14), J).box('body', (-11, -4, -10), (22, 4, 18), GOLD)
    m.part('head', (0, 15, 0)).box('head', (-12, -26, -11), (24, 26, 22), L, face=lambda px, w, h: [px(x, y, '0c3820') for x in range(2, 22) for y in (5, 11)] + [px(x, y, '0c3820') for x in (2, 9, 14, 21) for y in range(5, 12)] + [px(x, y, 'f8ffb0', True) for x in list(range(4, 8)) + list(range(16, 20)) for y in range(7, 10)] + [px(x, y, 'd8b040') for x in range(10, 14) for y in range(6, 16)] + [px(x, y, '0c2818') for x in range(4, 20) for y in range(18, 24)] + [px(x, y, 'f0e8c8') for x in range(4, 20) if x % 3 for y in (18, 19, 22, 23)])
    m.box('head', (-14, -31, -13), (28, 6, 26), GOLD).box('head', (-9, -38, -8), (18, 7, 12), J).box('head', (-3, -45, -6), (6, 7, 5), G('50ff90')).box('head', (-15, -16, -4), (3, 10, 6), GOLD).box('head', (12, -16, -4), (3, 10, 6), GOLD).box('head', (-2, -20, -13), (4, 10, 2), GOLD)
    for i, x in enumerate((-13, -9, 6, 10)): m.box('head', (x, -40, -4), (3, 9, 1), M(('e04030', '30b0c0', '30b0c0', 'e04030')[i], 'fur'))
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 19, 6, -4)).box(a, (-4, -4, -4), (8, 14, 8), J).box(a, (-5, 7, -5), (10, 7, 10), GOLD)
    return m
def plumed_serpent():
    m = serpent('plumed_serpent', M('208a7a', 'scale', 'ffd040'), M('30b090', 'scale'), eyes('ffe040', size=2, y=.3), hs=(12, 10, 14), w=11, segs=6, L=9, y=12, fin=M('ff5040', 'fur'), jaw=M('f0d8a0')); 
    for i in range(9): a = (i - 4) * 24; m.part(f'plume{i}', (0, -2, 1), (-25, 0, a), 'head').box(f'plume{i}', (-2, -20 + abs(i - 4), 0), (4, 15, 1), M(('ff5040', 'ffd040', '40ffc0')[i % 3], 'fur')).box(f'plume{i}', (-1, -22 + abs(i - 4), .2), (2, 3, 1), G('fff0a0'))
    m.box('head', (-2, -8, -11), (4, 3, 4), G('ff5040')); wings(m, M('ff5040', 'membrane'), M('ffd040', 'fur'), 26, 12, z=2, y=-2, part='seg1')
    m.box('jaw', (-1, -1, -18), (1, 1, 7), M('ff3050')).box('jaw', (1, -1, -18), (1, 1, 7), M('ff3050')); m.box('seg5', (-6, -1, 5), (12, 2, 10), M('ff5040', 'fur')); return m
def oni_general():
    R, A = M('a02020'), M('282030', 'metal', 'f0d060'); m = humanoid('oni_general', R, A, R, eyes('ffe040', size=2, mouth='fff0d0', brow='500808'), A, aw=5); horns(m, M('f0e0b0', 'bone'), x=3, y=-8, up=9, w=3); m.box('head', (-5, -9, 1), (10, 12, 5), M('f0f0f0', 'fur')).box('head', (-2, 0, -5), (1, 3, 1), BONE).box('head', (2, 0, -5), (1, 3, 1), BONE); pauldrons(m, A, 9, -5, None)
    m.box('body', (-5, 9, -3), (10, 3, 6), GOLD); 
    for x in (-5, -1, 3): m.box('body', (x, 12, -4), (3, 8, 8), M('a02020', 'chitin', 'f0d060'))
    for i in range(5): m.part(f'blade{i}', (0, 4, 4), (0, 0, -60 + i * 30), 'body').box(f'blade{i}', (-1, -24, 0), (2, 18, 1), M('d8dce8', 'metal')).box(f'blade{i}', (-1, -6, 0), (2, 5, 1), M('f0d060', 'wrap'))
    m.part('weapon', (-1, 9, 0), parent='right_arm').box('weapon', (-.5, -1, -3), (1, 2, 10), M('f0d060', 'wrap')).box('weapon', (-2, -2, -4), (4, 4, 1), GOLD).box('weapon', (-.5, -2, -27), (1, 3, 23), M('f0f0f8', 'metal', 'ff80a0')); return m
def lantern_angler():
    S = M('142832', 'skin', '204050'); m = Model('lantern_angler'); m.part('body', (0, 12, 4)).box('body', (-10, -10, -2), (20, 20, 16), S).box('body', (-7, -7, 14), (14, 14, 9), S).box('body', (-1, -16, 0), (2, 7, 14), M('30606a', 'membrane'))
    m.part('head', (0, 11, 2)).box('head', (-12, -12, -14), (24, 13, 15), S, face=lambda px, w, h: [px(x, y, 'c0ffff', True) for x in (3, 4, 19, 20) for y in (4, 5)] + [px(x, 7, '081014') for x in range(2, 22)]); m.part('jaw', (0, 1, 0), (22, 0, 0), 'head').box('jaw', (-13, 0, -17), (26, 7, 17), S).box('jaw', (-11, -1, -15), (22, 1, 14), M('701828'))
    for i in range(8): h = 5 + i * 3 % 5; m.box('head', (-11 + i * 3, 0, -13.5), (1, h, 1), G('d8f8f0')); m.box('jaw', (-12 + i * 3.2, -h, -16.5), (1, h, 1), G('d8f8f0'))
    m.part('tent0', (0, -12, -6), (35, 0, 0), 'head').box('tent0', (-1, -14, -1), (2, 14, 2), S); m.part('tent1', (0, -13, 0), (70, 0, 0), 'tent0').box('tent1', (-.5, -12, -.5), (1, 12, 1), S).box('tent1', (-3, -17, -3), (6, 6, 6), G('70ffff'))
    m.part('tail0', (0, 12, 25)).box('tail0', (-1, -9, 0), (2, 18, 10), M('30606a', 'membrane'))
    for w, s in (('wing_r', -1), ('wing_l', 1)): m.part(w, (s * 10, 4, 4), (0, s * -30, 0), 'body').box(w, (-10 if s < 0 else 0, -3, 0), (10, 8, 1), M('30606a', 'membrane'))
    return m
def coral_matriarch():
    P, T = M('e05a7a', 'moss', 'ffb0c0'), M('50e0d0', 'crystal'); m = Model('coral_matriarch'); m.part('head', (0, -4, 0)).box('head', (-4, -8, -4), (8, 8, 8), M('f0c0c8'), face=eyes('50ffe8', size=2, tall=2, y=.35, mouth='a03050')); m.part('body', (0, -4, 0)).box('body', (-4, 0, -3), (8, 11, 6), M('f0c0c8')).box('body', (-5, 1, -4), (10, 4, 8), P)
    for i, (x, h, r) in enumerate(((-4, 9, -30), (-2, 13, -12), (0, 11, 4), (2, 14, 14), (4, 9, 32))): m.part(f'cor{i}', (x, -8, 0), (0, 0, r), 'head').box(f'cor{i}', (-1, -h, -1), (2, h, 2), P).box(f'cor{i}', (1, -h + 3, -1), (3, 2, 2), P).box(f'cor{i}', (3, -h, -1), (2, 4, 2), P).box(f'cor{i}', (-1, -h - 2, -1), (2, 2, 2), G('ff80b0'))
    gown(m, P, T, 7, 4, 10, 4)
    for i in range(5): a = i * 1.257; m.part(f'tent{i}', (round(9 * math.cos(a), 1), 18, round(9 * math.sin(a), 1)), (math.sin(a) * 60, 0, -math.cos(a) * 60)).box(f'tent{i}', (-1.5, 0, -1.5), (3, 10, 3), M('c04a90')).box(f'tent{i}', (-1, 10, -1), (2, 6, 2), G('50f0e0'))
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 5.5, -2, 0)).box(a, (-1.5, -2, -1.5), (3, 12, 3), M('f0c0c8')).box(a, (-2.5, 4, -2.5), (5, 5, 5), P)
    return weapon(m, 'spear', P, T, y=10, L=16)
def geode_dragon():
    S, C = M('5a4870', 'crackstone', 'e090ff'), G('f0a0ff'); m = quad('geode_dragon', S, M('6a5480', 'stone', 'b080e0'), eyes('ffd0ff', size=2, y=.3), L=26, W=14, H=12, leg=11, hs=(10, 9, 10), snout=(8, 3, 9), tail=26, tailm=S, neck=9); m.part('neckc', (0, 7, -10), (32, 0, 0)).box('neckc', (-3.5, -14, -4), (7, 17, 8), S); horns(m, C, x=4, y=-5, up=9, w=3)
    for i, z in enumerate(range(-11, 12, 4)): h = (6, 10, 13, 11, 8, 5)[i]; m.box('body', (-2 + i % 2 * 2 - 1, -12 - h, z), (4, h, 3), C); m.box('body', (3 if i % 2 else -6, -12 - h // 2, z), (3, h // 2, 3), M('b070e0', 'crystal'))
    m.part('tail2', (0, 0, 12), (10, 0, 0), 'tail1').box('tail2', (-3, -3, 0), (6, 6, 6), C); return wings(m, M('b080e0', 'crystal'), S, 30, 18, z=-6, y=-10)
def headless_executioner():
    m = humanoid('headless_executioner', M('3a2a2a'), M('4a2c26', 'skin'), M('b08870'), None, M('2a2020', 'tatter'), aw=6); m.parts['head']['cubes'] = []; m.box('head', (-2, -2, -2), (4, 2, 4), M('801018')).box('head', (-1, -5, -1), (2, 3, 2), G('ff3030')).box('body', (-7, -2, -4), (14, 14, 8), M('3a2828', 'cloth', 'c02020')).box('body', (-6, 11, -4), (12, 4, 8), M('6a4a2a')).box('body', (-6, 15, -4), (12, 8, 8), M('3a1818', 'tatter')); pauldrons(m, DARK, 9, -6, IRON)
    m.part('lost', (3, 12, -4), (0, 20, 0), 'left_arm').box('lost', (-3, 0, -3), (7, 7, 7), M('c0a090'), face=eyes('ff4040', size=1, tall=2, mouth='601010')).box('lost', (-3.5, -1, -3.5), (8, 3, 8), M('302020', 'fur'))
    m.part('weapon', (-2, 10, 0), parent='right_arm').box('weapon', (-1, -1, -22), (2, 2, 34), WOOD).box('weapon', (-.5, -12, -23), (1, 12, 11), M('a8b0b8', 'metal')).box('weapon', (-.6, -14, -25), (1, 3, 15), M('f0f4f8', 'metal', 'c02020')).box('weapon', (-.5, 1, -21), (1, 5, 6), M('a8b0b8', 'metal')); return m
def plague_doctor():
    K = M('20241c', 'cloth', 'a0e040'); m = wraith('plague_doctor', K, M('d8d0b8', 'cloth'), eyes('c0ff60', size=2, tall=2, y=.3), K); m.box('head', (-2, -5, -10), (4, 4, 6), M('d8d0b8', 'bone')).box('head', (-1.5, -4, -15), (3, 3, 5), M('c0b898', 'bone')).box('head', (-1, -2, -18), (2, 2, 3), M('b0a888', 'bone')).box('head', (-9, -11, -9), (18, 1, 18), K).box('head', (-5, -20, -5), (10, 9, 10), K).box('head', (-5.5, -13, -5.5), (11, 2, 11), M('a0e040')); cape(m, K, 21, 16, 3); m.box('body', (-6, -2, -5), (12, 5, 10), M('2c3226', 'fur'))
    for x in (-4, -1, 2): m.box('body', (x, 6, -4.5), (2, 4, 2), G('a0ff40'))
    m.part('orbit', (0, 6, 0))
    for i in range(5): a = i * 1.257; m.part(f'shard{i}', (round(13 * math.cos(a), 1), 0, round(13 * math.sin(a), 1)), parent='orbit').box(f'shard{i}', (-1.5, -2, -1.5), (3, 4, 3), G(('a0ff40', 'ff60a0', '60c0ff', 'ffb040', 'c070ff')[i])).box(f'shard{i}', (-.5, -4, -.5), (1, 2, 1), WOOD)
    m.part('weapon', (-1, 11, 0), parent='right_arm').box('weapon', (-.5, -.5, -16), (1, 1, 24), DARK).box('weapon', (-.5, -5, -18), (1, 6, 3), IRON).box('weapon', (-2, 2, -18), (4, 5, 4), GOLD).box('weapon', (-1.5, 3, -18.5), (3, 3, 5), G('a0ff40')); return m
def gladiator_champion():
    S, A = M('a87048'), M('c89840', 'gold', '702020'); m = humanoid('gladiator_champion', A, S, S, visor('ff3020', .45), S, aw=5); m.box('head', (-1.5, -16, -6), (3, 8, 15), M('e02020', 'fur')).box('head', (-6, -5, -6), (12, 1, 12), A).box('body', (-5, -1, -3), (10, 9, 6), A).box('body', (-2, 2, -4), (4, 4, 1), G('ff4030')).box('body', (-5, 11, -3), (10, 7, 6), M('8a2020', 'wrap')); pauldrons(m, A, 8, -5, IRON); cape(m, M('c01818', 'cloth', 'ffd060'), 22, 14)
    for l in ('right_leg', 'left_leg'): m.box(l, (-2.5, 5, -2.5), (5, 7, 5), A)
    shield(m, A, G('ff4030'), 9, 2); return weapon(m, 'sword', A, M('e8ecf0', 'metal'), L=17)
def sky_whale():
    B, W = M('5a7ab0', 'skin', '90b8e8'), M('e8f0fc'); m = Model('sky_whale'); m.part('body', (0, 8, 0)).box('body', (-12, -10, -14), (24, 14, 28), B).box('body', (-11, 4, -14), (22, 5, 26), W).box('body', (-9, -8, 14), (18, 13, 10), B)
    m.part('head', (0, 6, -14)).box('head', (-11, -7, -12), (22, 11, 12), B, face=eyes('ffffff', size=2, y=.7, gap=.02)); m.part('jaw', (0, 4, 0), (6, 0, 0), 'head').box('jaw', (-10, 0, -11), (20, 6, 11), W)
    m.part('tail0', (0, 5, 23), (-8, 0, 0)).box('tail0', (-6, -5, 0), (12, 10, 12), B); m.part('tail1', (0, 0, 11), (-10, 0, 0), 'tail0').box('tail1', (-3, -3, 0), (6, 6, 9), B); m.part('tail2', (0, 0, 8), (-10, 0, 0), 'tail1').box('tail2', (-15, -1, 0), (30, 2, 9), B)
    for w, s in (('wing_r', -1), ('wing_l', 1)): m.part(w, (s * 11, 6, -6), (0, s * -15, 0), 'body').box(w, (-24 if s < 0 else 0, -1, 0), (24, 2, 11), B).box(w, (-24 if s < 0 else 0, 1, 1), (24, 1, 9), W)
    m.box('body', (-6, -16, -6), (12, 6, 12), M('7aa060', 'moss')).box('body', (-3, -25, -3), (6, 9, 6), MAR).box('body', (-4, -27, -4), (8, 2, 8), GOLD).box('body', (3, -19, 2), (3, 3, 3), M('c0c8d0', 'stone'))
    for i in range(3): m.box('body', (-12.5, -4, -8 + i * 7), (25, 2, 2), G('b0d8ff'))
    return m
def porcelain_dancer():
    P, D = M('f8f0ee'), M('f0a0c0', 'cloth', 'ffffff'); m = humanoid('porcelain_dancer', P, D, P, lambda px, w, h: [px(x, y, c) for x, y, c in ((1, 4, '101020'), (2, 4, '3060a0'), (5, 4, '3060a0'), (6, 4, '101020'), (0, 5, 'ffa0b0'), (7, 5, 'ffa0b0'), (3, 6, 'd03060'), (4, 6, 'd03060'))] + [px(5 + (i % 2), i, '705060') for i in range(4)] + [px(2, 5, '80c0ff', True), px(2, 6, '80c0ff', True)], P, thin=True); m.box('head', (-4.5, -9, -4.5), (9, 3, 9), M('5a3040', 'fur')).box('head', (-2.5, -13, -1), (5, 5, 5), M('5a3040', 'fur')); crown(m, GOLD, G('ffb0d0'), y=-8, r=4, k=3)
    m.part('skirt', (0, 10, 0)); [m.box('skirt', (-w / 2, i * 1.5, -w / 2), (w, 2, w), D) for i, w in enumerate((12, 20, 26, 22))]; m.box('body', (-4.5, 9, -2.5), (9, 2, 5), GOLD); m.parts['left_arm']['rot'] = [0, 0, -120]; feet(m, D)
    m.part('key', (0, 4, 2), parent='body').box('key', (-1, -1, 0), (2, 2, 5), GOLD).box('key', (-5, -3, 5), (4, 6, 1), GOLD).box('key', (1, -3, 5), (4, 6, 1), GOLD); m.part('weapon', (-1, 9, 0), parent='right_arm')
    for i in range(5): m.part(f'fan{i}', (0, 0, 0), (-50 + i * 25, 0, 0), 'weapon').box(f'fan{i}', (-.5, -1, -13), (1, 3, 13), M('ffe0ec', 'membrane') if i % 2 else M('e06090', 'metal'))
    return m
def bone_dragon():
    m = quad('bone_dragon', RIBS, BONE, eyes('60ff90', size=2, y=.35), L=30, W=14, H=13, leg=13, hs=(12, 9, 11), snout=(8, 4, 11), tail=30, tailm=BONE, neck=13, headm=BONE)
    for i in range(3): m.part(f'neckc{i}', (0, 9 - i * 6, -12 - i * 2), (25, 0, 0)).box(f'neckc{i}', (-3, -6, -3), (6, 8, 6), BONE).box(f'neckc{i}', (-1, -5, 3), (2, 3, 4), OLD)
    horns(m, OLD, x=5, y=-5, up=12, w=3, out=5); m.box('body', (-4, -10, -11), (8, 8, 22), G('50ff80')).box('jaw', (-3, -1, -9), (6, 1, 8), G('50ff80'))
    for z in range(-13, 14, 5): m.box('body', (-1.5, -19, z), (3, 6, 3), OLD)
    for i in range(4): m.box('head', (-4 + i * 2.3, 4, -21), (1, 3, 1), BONE)
    m.part('tail2', (0, 0, 14), (10, 0, 0), 'tail1').box('tail2', (-1, -1, 0), (2, 2, 14), BONE).box('tail2', (-5, -1, 11), (10, 2, 6), OLD); wings(m, M('70806a', 'tatter'), BONE, 38, 26, z=-8, y=-11)
    for w, s in (('wing_r', -1), ('wing_l', 1)):
        for i in range(3): m.box(w, (s * (12 + i * 12) - 1, 0, -.5), (2, 18, 2), BONE)
    return m
def crimson_diva():
    R = M('a01030', 'cloth', 'ffc0a0'); m = humanoid('crimson_diva', M('f0d8d0'), R, M('f0d8d0'), eyes('ff3050', size=2, mouth='a00020'), M('600818'), thin=True); m.box('head', (-5, -14, -5), (10, 7, 11), M('300810', 'fur')).box('head', (-4, -19, -3), (8, 5, 8), M('300810', 'fur')).box('head', (-5, -7, 2), (10, 14, 4), M('300810', 'tatter')); crown(m, GOLD, G('ff4060'), y=-13, r=5, k=5); gown(m, R, GOLD, 9, 4, 9, 4); halo(m, M('ff4060', 'metal'), 12, -4, 7); m.box('body', (-5, -1, -3), (10, 4, 6), M('f0f0e8', 'fur'))
    for a in ('right_arm', 'left_arm'): m.box(a, (-2, 4, -2), (4, 7, 4), M('600818', 'cloth'))
    return weapon(m, 'staff', GOLD, G('ff4060'), x=0, y=10, L=9)
def warped_gardener():
    T, O = M('107a78', 'wood', '40ffd8'), M('ff9a40', 'wood'); m = humanoid('warped_gardener', T, M('3a5a30', 'cloth', 'ff9a40'), T, eyes('ffb050', size=2, mouth='ffb050'), T, aw=3); m.box('head', (-9, -10, -9), (18, 2, 18), M('b08a50', 'wrap')).box('head', (-5, -14, -5), (10, 4, 10), M('b08a50', 'wrap')).box('body', (-5, 3, -3), (10, 14, 6), M('604028', 'cloth')).box('body', (-3, 6, -4), (6, 5, 1), M('705030'))
    for i, (x, c) in enumerate(((-6, 'ff9a40'), (-2, '30ffd0'), (3, 'ff60a0'))): m.box('head', (x, -16, -5), (4, 4, 4), G(c))
    for i, s in enumerate((-1, 1, -1, 1)): m.part(f'vine{i}', (s * 3, 3 + i * 2, 3), (-30, 0, s * -(40 + i * 15)), 'body').box(f'vine{i}', (-1, -16, 0), (2, 16, 2), O).box(f'vine{i}', (-2, -20, -1), (4, 4, 4), M('1a8a80', 'moss', 'ff9a40'))
    m.part('weapon', (-1, 10, 0), parent='right_arm').box('weapon', (-3, -.5, -3), (2, 1, 8), M('5a2a50')).box('weapon', (2, -.5, -3), (2, 1, 8), M('5a2a50')).box('weapon', (-1, -.5, -4), (3, 1, 3), IRON); [m.part(f'cut{s}', (0, 0, -4), (0, s * 12, 0), 'weapon').box(f'cut{s}', (-1, -.5, -18), (2, 1, 18), M('c0e8e0', 'metal')) for s in (-1, 1)]; return m
def basalt_organist():
    K = M('3a3a44', 'lava', 'ff8030'); m = wraith('basalt_organist', K, M('5a5a66', 'stone'), eyes('ffa040', size=2, mouth='ff8030'), M('2a2a32', 'cloth', 'ff8030'), M('5a5a66', 'stone'))
    for i in range(9): h = (12, 18, 24, 30, 34, 30, 24, 18, 12)[i]; m.box('body', (-13.5 + i * 3, 4 - h, 4 + abs(i - 4) * -.3), (3, h, 3), M('4a4a56', 'stone') if i % 2 else M('5a5a68', 'metal')).box('body', (-13 + i * 3, 3.5 - h, 4.5 + abs(i - 4) * -.3), (2, 1, 2), G('ff8030')) 
    m.box('body', (-9, 6, -7), (18, 2, 4), M('f0f0e8')).box('body', (-9, 5.5, -5), (18, 2, 2), M('181818')); pauldrons(m, K, 7, -5, G('ff9040')); return m
def vampire_count():
    K = M('181018', 'cloth', 'e01030'); m = humanoid('vampire_count', M('d8d0d4'), M('301020', 'cloth', 'e01030'), K, eyes('ff2030', size=2, mouth='ffffff', brow='181018'), K, aw=3); m.box('head', (-4.5, -9, -4.5), (9, 3, 10), M('100c14', 'fur')).box('head', (-1, -6, -5), (2, 2, 1), M('100c14', 'fur')).box('head', (-6, -7, -1), (2, 5, 2), M('d8d0d4')).box('head', (4, -7, -1), (2, 5, 2), M('d8d0d4')); m.part('collar', (0, 0, 2), (-15, 0, 0)).box('collar', (-8, -10, 0), (16, 11, 1), M('a01028', 'cloth')); m.box('body', (-2, 0, -3), (4, 6, 1), M('f0f0f0')).box('body', (-1, 1, -3.5), (2, 2, 1), G('ff2040'))
    wings(m, M('401020', 'membrane', 'e01030'), K, 22, 22, z=3, y=0); m.part('weapon', (-1, 9, 0), parent='right_arm').box('weapon', (-1.5, -1.5, -3), (3, 3, 1), GOLD).box('weapon', (-.5, -.5, -2), (1, 1, 5), K).box('weapon', (-.5, -.5, -24), (1, 1, 21), M('e8ecf4', 'metal')); return m
def gilded_tyrant():
    P = M('e0b030', 'gold', '702010'); m = brute('gilded_tyrant', P, M('c89828', 'metal', 'fff0a0'), eyes('ff3020', size=2, mouth='fff0d0'), M('d8a030', 'metal'), hw=10); crown(m, GOLD, G('ff3040'), y=-6, r=5, k=7); m.box('body', (-12, -25, -8), (24, 6, 15), M('801828', 'fur')).box('body', (-7, -8, -7), (14, 9, 12), M('e8c050', 'metal')).box('body', (-3, -18, -7), (6, 6, 1), G('ff3040'))
    for i in range(4): m.box('body', (-7 + i * 4, 1, -5), (3, 9, 10), M('801828', 'cloth', 'ffd840'))
    for i, (x, z) in enumerate(((-8, 5), (-3, 6), (2, 5), (6, 6))): m.box('body', (x, -26 - i % 2 * 3, z), (4, 10, 4), GOLD)
    m.box('head', (-5, -1, -8), (2, 5, 2), BONE).box('head', (3, -1, -8), (2, 5, 2), BONE); 
    for a, x in (('right_arm', -8), ('left_arm', -2)): m.box(a, (x, 12, -5), (10, 9, 10), GOLD); m.box(a, (x + 3, 20, -4), (4, 2, 8), G('40ff80' if a[0] == 'l' else '40a0ff'))
    return m
def ash_conductor():
    K, C = M('2a2a30', 'metal', 'ff7030'), M('38303a', 'cloth', 'ff7030'); m = humanoid('ash_conductor', M('1a1618', 'lava', 'ff7030'), C, C, eyes('ff9040', size=2, tall=2, mouth='ff6020'), M('28242c', 'cloth'), aw=5); m.box('head', (-5, -12, -5), (10, 4, 10), M('20202a', 'cloth', 'ff7030')).box('head', (-5, -9, -8), (10, 1, 4), K).box('head', (-2, -11, -6), (4, 2, 1), GOLD); cape(m, M('28242c', 'tatter'), 21, 12); m.box('body', (-5, 11, -3), (10, 9, 6), C)
    m.box('body', (-6, -2, 2), (12, 13, 8), K).box('body', (-4, 1, 10), (8, 7, 1), G('ff7030')).box('body', (-5, -13, 4), (4, 11, 4), K).box('body', (-6, -16, 3), (6, 3, 6), IRON).box('body', (2, -8, 5), (3, 6, 3), K)
    for i in range(4): m.box('body', (-1, i * 3, -3), (2, 1, 1), GOLD)
    m.part('weapon', (-1, 10, 0), parent='right_arm').box('weapon', (-1, -1, -14), (2, 2, 18), WOOD).box('weapon', (-4, -1, -24), (8, 3, 10), M('707078', 'metal')).box('weapon', (-3, -2, -22), (6, 1, 7), G('ff7030')); m.part('lamp', (1, 10, 0), parent='left_arm').box('lamp', (-2, 0, -2), (4, 6, 4), DARK).box('lamp', (-1.5, 1, -2.5), (3, 4, 5), G('ff4020')); return m
def gate_titan():
    A = M('1a1030', 'rune', '60a0ff'); m = brute('gate_titan', A, M('2a2048', 'crackstone', '60a0ff'), lambda px, w, h: [px(x, y, 'a0d0ff', True) for x in range(1, w - 1) for y in (3, 4)], A, hw=10); m.box('head', (-7, -14, -5), (3, 15, 6), M('302860', 'stone')).box('head', (4, -14, -5), (3, 15, 6), M('302860', 'stone')).box('head', (-7, -17, -5), (14, 3, 6), M('302860', 'stone')).box('head', (-4, -14, -2), (8, 7, 1), G('80b0ff')); m.box('body', (-7, -20, -7), (14, 14, 1), M('302860', 'stone')).box('body', (-5, -18, -7.6), (10, 10, 1), G('70a8ff')).box('body', (-1, -18, -8), (2, 10, 1), A)
    for a, x in (('right_arm', -10), ('left_arm', -1)): m.box(a, (x, -7, -6), (11, 7, 12), M('302860', 'stone'))
    m.part('weapon', (-3, 17, 0), parent='right_arm').box('weapon', (-1, -1, -24), (2, 2, 32), DARK).box('weapon', (-1, -6, -30), (2, 12, 7), GOLD).box('weapon', (-1, 1, -20), (2, 6, 2), GOLD).box('weapon', (-1, 1, -16), (2, 4, 2), GOLD); return m
def nebula_manta():
    V = M('302070', 'void', 'ff90e0'); m = Model('nebula_manta'); m.part('body', (0, 14, 0)).box('body', (-9, -4, -12), (18, 7, 26), V).box('body', (-6, -6, -8), (12, 2, 18), M('5030a0', 'crystal')).box('body', (-3, -7, -4), (6, 2, 8), G('ff90f0')); m.part('head', (0, 13, -12)).box('head', (-7, -3, -6), (14, 6, 6), V, face=eyes('ffd0ff', size=2, y=.4, gap=.05))
    for i, s in enumerate((-1, 1)): m.part(f'tent{i}', (s * 6, 0, -5), (-80, 0, s * 10), 'head').box(f'tent{i}', (-1, 0, -1), (2, 10, 2), M('5030a0'))
    for w, s in (('wing_r', -1), ('wing_l', 1)):
        for j, (x, L, z0) in enumerate(((0, 24, -11), (12, 18, -8), (24, 10, -4))): m.part(w if j == 0 else f'{w}{j}', (s * 8, 13, 0) if j == 0 else (s * 12, 0, 0), (0, 0, 0 if j == 0 else s * -6), None if j == 0 else (w if j == 1 else f'{w}1')).box(w if j == 0 else f'{w}{j}', (-13 if s < 0 else 0, -2 + j * .5, z0), (13, 4 - j, L), V).box(w if j == 0 else f'{w}{j}', (-13 if s < 0 else 0, -2.4 + j * .5, z0), (13, 1, 2), G('ff90f0'))
    m.part('tail0', (0, 14, 13)).box('tail0', (-2, -1.5, 0), (4, 3, 14), V); m.part('tail1', (0, 0, 13), parent='tail0').box('tail1', (-1, -1, 0), (2, 2, 14), V); m.part('tail2', (0, 0, 13), parent='tail1').box('tail2', (-2, -2, 0), (4, 4, 6), G('90a0ff')); return orbiters(m, G('fff0ff'), 6, 18, 8, (2, 2, 2))
def geometer():
    W, B, K = M('f0f0f0', 'metal', '3040ff'), G('6080ff'), M('101018', 'metal'); m = Model('geometer'); m.part('head', (0, 0, 0)).box('head', (-4, -8, -4), (8, 8, 8), W, face=lambda px, w, h: [px(x, y, '101018') for x in range(8) for y in range(8) if x + y in (3, 4) or x - y in (0, -1) and y > 4] + [px(x, y, '6080ff', True) for x in (3, 4) for y in (3, 4)]); m.part('tilt', (0, -4, 0), (35, 45, 0), 'head').box('tilt', (-7, -.5, -7), (14, 1, 14), K)
    m.part('body', (0, 0, 0)).box('body', (-3, 0, -3), (6, 6, 6), K).box('body', (-5, 6, -5), (10, 3, 10), W).box('body', (-2, 9, -2), (4, 4, 4), B); m.part('skirt', (0, 13, 0)).box('skirt', (-4, 0, -4), (8, 3, 8), K).box('skirt', (-3, 3, -3), (6, 3, 6), W).box('skirt', (-1.5, 6, -1.5), (3, 5, 3), B)
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 6, 2, 0)).box(a, (-1.5, -2, -1.5), (3, 6, 3), W).box(a, (-1, 5, -1), (2, 6, 2), K).box(a, (-2, 11, -2), (4, 4, 4), B)
    m.part('orbit', (0, 6, 0), (18, 0, 8))
    for i in range(6): a = i * math.pi / 3; m.part(f'shard{i}', (round(14 * math.cos(a), 1), 0, round(14 * math.sin(a), 1)), (45 * (i % 3), 90 - i * 60, 45 * (i % 2)), 'orbit').box(f'shard{i}', *(((-2, -2, -2), (4, 4, 4), W), ((-4, -.5, -.5), (8, 1, 1), K), ((-3, -3, 0), (6, 6, 1), B))[i % 3])
    return m
def faceless_queen():
    P, D = M('e0d4e8'), M('402050', 'cloth', 'e0b0ff'); m = humanoid('faceless_queen', P, D, P, None, D, thin=True); m.box('head', (-5, -10, -2), (10, 18, 7), M('18101c', 'fur')).box('head', (-4.5, -9.5, -4.5), (9, 3, 9), M('18101c', 'fur')); crown(m, M('c0b0d0', 'metal'), G('e0b0ff'), y=-9, r=5, k=8); gown(m, D, M('e0b0ff', 'metal'), 9, 4, 9, 4)
    F = [eyes('301030', size=1, mouth='a04060'), eyes('301030', size=2, mouth='703050'), eyes('4060a0', size=1, tall=2), eyes('803020', size=1, mouth='402020'), eyes('208040', size=2), eyes('301030', size=1, tall=2, mouth='a02040')]; m.part('orbit', (0, 0, 0))
    for i in range(6): a = i * math.pi / 3; m.part(f'shard{i}', (round(16 * math.cos(a), 1), -4 + i % 2 * 9, round(16 * math.sin(a), 1)), (0, 90 - i * 60 + 180, 0), 'orbit').box(f'shard{i}', (-4, -5, 0), (8, 10, 1), M('f8f0f8'), face=F[i])
    for a in ('right_arm', 'left_arm'):
        for i in range(3): m.box(a, (-1.5 + i, 10, -1), (1, 6, 1), P)
    return m
def black_king():
    K, W = M('1c1c26', 'stone'), M('e8e8e8', 'stone'); m = Model('black_king'); m.part('body', (0, 24, 0)).box('body', (-12, -4, -12), (24, 4, 24), K).box('body', (-10, -7, -10), (20, 3, 20), GOLD).box('body', (-8, -13, -8), (16, 6, 16), K).box('body', (-6, -27, -6), (12, 14, 12), K).box('body', (-7, -18, -7), (14, 1, 14), GOLD).box('body', (-9, -30, -9), (18, 3, 18), GOLD)
    m.part('head', (0, -6, 0)).box('head', (-6, -10, -6), (12, 10, 12), K, face=eyes('ffffff', size=2, tall=2, y=.4, mouth='d0b050')).box('head', (-8, -14, -8), (16, 4, 16), GOLD).box('head', (-1.5, -24, -1.5), (3, 10, 3), W).box('head', (-5, -21, -1.5), (10, 3, 3), W); [m.box('head', (x, -18, z), (3, 4, 3), GOLD) for x, z in ((-8, -8), (5, -8), (-8, 5), (5, 5))]
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 11, -2, 0)).box(a, (-3, -3, -3), (6, 14, 6), K).box(a, (-4, 9, -4), (8, 5, 8), GOLD)
    cape(m, M('e8e8e8', 'cloth', 'd0b050'), 26, 20, 9, -4); return weapon(m, 'sword', GOLD, W, y=12, L=26)
def echo_heart():
    S = M('06303a', 'void', '30ffff'); m = Model('echo_heart'); m.part('body', (0, 10, 0)).box('body', (-10, -12, -7), (20, 16, 14), S).box('body', (-7, 4, -6), (14, 6, 12), S).box('body', (-4, 10, -4), (8, 5, 8), S).box('body', (-11, -16, -6), (9, 6, 11), S).box('body', (2, -16, -6), (9, 6, 11), S)
    m.part('head', (0, 6, -6)).box('head', (-5, -5, -3), (10, 10, 4), G('40ffff'), face=lambda px, w, h: [px(x, y, '021418') for x in range(10) for y in range(10) if abs(x - 4.5) + abs(y - 4.5) > 6] + [px(4, y, '021418') for y in range(3, 7)] + [px(5, y, '021418') for y in range(3, 7)])
    for i, (x, y, z, rx, rz) in enumerate(((-7, -16, 0, 0, -20), (0, -14, 2, -10, 0), (7, -16, 0, 0, 20))): m.part(f'vein{i}', (x, y, z), (rx, 0, rz), 'body').box(f'vein{i}', (-2.5, -12, -2.5), (5, 12, 5), S).box(f'vein{i}', (-1.5, -13, -1.5), (3, 1, 3), G('30ffff'))
    for i in range(5): a = i * 1.257 + .6; m.part(f'tent{i}', (round(7 * math.cos(a), 1), 18, round(6 * math.sin(a), 1)), (math.sin(a) * 50, 0, -math.cos(a) * 50)).box(f'tent{i}', (-1.5, 0, -1.5), (3, 13, 3), S).box(f'tent{i}', (-1, 13, -1), (2, 3, 2), G('30ffff'))
    for s in (-1, 1): m.part(f'ear{s}', (s * 10, -10, 0), (0, 0, s * 50), 'body').box(f'ear{s}', (-5, -14, 0), (10, 14, 1), M('d8e8d8', 'bone', '30ffff'))
    return ring(m, M('0c4a54', 'void', '30ffff'), 6, 17, 4, (3, 5, 3))
def chronophage():
    K = M('4a4060', 'metal', 'ffe0a0'); m = Model('chronophage'); m.part('body', (0, 8, 0)).box('body', (-7, -10, -4), (14, 14, 8), K).box('body', (-6, -9, -5), (12, 12, 1), M('f8f0d8'), face=lambda px, w, h: [px(int(5.5 + 5 * math.cos(i * .5236) + .5), int(5.5 + 5 * math.sin(i * .5236) + .5), '302040') for i in range(12)] + [px(6, y, 'c02040') for y in range(2, 7)] + [px(x, 6, '302040') for x in range(6, 10)]).box('body', (-5, 4, -3), (10, 5, 6), K)
    m.part('head', (0, -2, -2)).box('head', (-4, -8, -6), (8, 7, 9), M('2a2438', 'chitin', 'ffe0a0'), face=eyes('ffe0a0', size=2, y=.3)).box('head', (-5, -9, 0), (10, 3, 5), GOLD); m.part('jaw', (0, -1, 0), (20, 0, 0), 'head').box('jaw', (-3.5, 0, -7), (7, 2, 8), M('2a2438', 'chitin')); [m.box('head', (-3 + i * 2, -1, -6), (1, 3, 1), GOLD) for i in range(4)]
    for i in range(4):
        for s in (-1, 1): m.part(f'leg{i * 2 + (s > 0)}', (s * 6, 10, -2 + i * 1.6), (0, s * (30 - i * 20), s * -35)).box(f'leg{i * 2 + (s > 0)}', (0 if s > 0 else -14, -1, -1), (14, 2, 2), GOLD); m.part(f'legb{i}{s}', (s * 14, 0, 0), (0, 0, s * 50), f'leg{i * 2 + (s > 0)}').box(f'legb{i}{s}', (-1, 0, -.5), (2, 20, 1), M('d0c0a0', 'metal'))
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 8, 0, -2)).box(a, (-1.5, -1, -1.5), (3, 11, 3), K).box(a, (-.5, 8, -20), (1, 2, 20), M('f0e8d0', 'metal')).box(a, (-.5, 6, -20), (1, 6, 3), GOLD)
    return ring(m, GOLD, 6, 17, -2, (3, 3, 1), 20)
def dead_sun():
    m = Model('dead_sun'); C = Mat('3a1c0c', 'lava', 'ffc020'); H = G('ffb020'); m.part('head', (0, 6, 0)).box('head', (-12, -12, -12), (24, 24, 24), C, face=lambda px, w, h: [px(x, y, 'fff8c0', True) for x in list(range(4, 9)) + list(range(15, 20)) for y in range(8, 12) if not (y == 8 and x in (4, 19))] + [px(x, y, '200a04') for x in range(5, 19) for y in range(15, 20)] + [px(x, y, 'ffd040', True) for x in range(6, 18, 2) for y in (15, 16, 18, 19)])
    m.box('head', (-9, -15, -9), (18, 30, 18), C).box('head', (-15, -9, -9), (30, 18, 18), C).box('head', (-9, -9, 10), (18, 18, 5), C)
    for i in range(12): L = 14 if i % 2 else 9; m.part(f'ray{i}', (0, 0, 6), (0, 0, i * 30), 'head').box(f'ray{i}', (-2, -17 - L, 0), (4, L, 2), H if i % 2 else G('ff7010'))
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 24, 8, -6)).box(a, (-4, 0, -4), (8, 8, 8), C); [m.box(a, (-4 + i * 3, 8, -3), (2, 6, 2), H) for i in range(3)]
    return ring(m, M('8a4a18', 'crackstone', 'ffd040'), 6, 26, 6, (5, 5, 5), 15, False)
def architect():
    W, B, K = M('f0f4ff', 'metal', '2050d0'), G('60a0ff'), M('2050d0', 'cloth', 'ffffff'); m = humanoid('architect', W, W, W, lambda px, w, h: [px(x, y, '2050d0') for x in range(8) for y in (0, 7)] + [px(x, y, '2050d0') for x in (0, 7) for y in range(8)] + [px(x, y, '80c0ff', True) for x, y in ((3, 2), (4, 2), (2, 3), (5, 3), (3, 3), (4, 3), (3, 4), (4, 4))] + [px(x, 6, '2050d0') for x in range(2, 6)], W, aw=4)
    halo(m, G('80b8ff'), 13, -5, 6); m.box('head', (-1, -14, -1), (2, 6, 2), B).box('head', (-5, -10, -5), (10, 2, 10), M('d0b060', 'metal')); gown(m, K, W, 10, 4, 10, 4); cape(m, K, 24, 18, 3); pauldrons(m, M('d0b060', 'metal'), 8, -5, B); m.box('body', (-3, 2, -3), (6, 6, 1), B)
    for i, s in enumerate((-1, 1)): m.part(f'arm{i}', (s * 6, 4, 3), (-70, s * 40, 0), 'body').box(f'arm{i}', (-1.5, 0, -1.5), (3, 16, 3), W).box(f'arm{i}', (-3, 15, -3), (6, 3, 6), M('d0b060', 'metal')).box(f'arm{i}', (-.5, 18, -.5), (1, 10, 1), B)
    m.part('weapon', (-1, 10, 0), parent='right_arm').box('weapon', (-1, -1, -20), (2, 2, 30), M('d0b060', 'metal')).box('weapon', (-2.5, -.5, -34), (5, 1, 16), M('ffffff', 'fur')).box('weapon', (-.5, -.5, -40), (1, 1, 7), B)
    m.part('orbit', (0, 2, 0), (10, 0, 0))
    for i in range(6): a = i * math.pi / 3; m.part(f'shard{i}', (round(22 * math.cos(a), 1), 0, round(22 * math.sin(a), 1)), (0, 90 - i * 60, 0), 'orbit').box(f'shard{i}', (-4, -5, 0), (8, 10, 1), M('2050d0', 'rune', 'c0e0ff')).box(f'shard{i}', (-4.5, -5.5, .2), (9, 1, 1), W).box(f'shard{i}', (-4.5, 4.5, .2), (9, 1, 1), W)
    return m
# ---------------------------------------------------------------- guardianes griegos
def minotaur():
    F, S = M('5a3820', 'fur'), M('8a5a38'); m = brute('minotaur', S, S, eyes('ff5030', size=2), F, hw=9, belly=M('6a3a20', 'wrap')); m.box('head', (-3, -2, -11), (6, 5, 6), M('c09878')).box('head', (-1.5, 2, -12), (3, 2, 1), GOLD).box('head', (-6, -9, -5), (12, 4, 9), F).box('body', (-9, -24, -2), (18, 6, 9), F)
    for s in (-1, 1): m.part(f'h{s}', (s * 5, -6, -2), (0, 0, s * 80), 'head').box(f'h{s}', (-2, -8, -2), (4, 8, 4), M('e8dcb8', 'bone')); m.part(f'hh{s}', (0, -7, 0), (-20, 0, s * -65), f'h{s}').box(f'hh{s}', (-1.5, -10, -1.5), (3, 10, 3), M('f0e8d0', 'bone'))
    for l in ('right_leg', 'left_leg'): m.box(l, (-3.5, 0, -3.5), (7, 9, 7), F).box(l, (-3.5, 11, -4), (7, 3, 7), M('201814', 'stone'))
    m.part('weapon', (-3, 17, 0), parent='right_arm').box('weapon', (-1, -1, -20), (2, 2, 34), WOOD).box('weapon', (-.5, -10, -21), (1, 8, 10), M('c08838', 'metal')).box('weapon', (-.5, 2, -21), (1, 8, 10), M('c08838', 'metal')).box('weapon', (-.6, -12, -23), (1, 2, 14), M('f0e0b0', 'metal')).box('weapon', (-.6, 10, -23), (1, 2, 14), M('f0e0b0', 'metal')); return m
def medusa():
    S, D = M('6aa85a', 'scale'), M('d8c080', 'cloth', '3a5a30'); m = humanoid('medusa', M('9ac880', 'scale'), D, M('9ac880', 'scale'), eyes('ffff60', size=2, tall=2, y=.35, mouth='f0f0d0'), S); del m.parts['right_leg'], m.parts['left_leg']; m.order = [o for o in m.order if 'leg' not in o]
    for i in range(9): a = i * 40; r = math.radians(a); m.part(f'snake{i}', (round(3 * math.sin(r), 1), -8, round(-3 * math.cos(r) + 1, 1)), (math.cos(r) * 45, 0, math.sin(r) * 55), 'head').box(f'snake{i}', (-1, -7, -1), (2, 7, 2), S); m.part(f'snh{i}', (0, -7, 0), (math.cos(r) * 60, 0, math.sin(r) * 30), f'snake{i}').box(f'snh{i}', (-1.5, -5, -1.5), (3, 5, 3), M('8ad060', 'scale')).box(f'snh{i}', (-.5, -6, -.5), (1, 1, 1), G('ff4040'))
    m.part('tail0', (0, 11, 0), (10, 0, 0)).box('tail0', (-4.5, -1, -3), (9, 13, 7), S); m.part('tail1', (0, 10, 2), (5, 0, 0)).box('tail1', (-4, 6, 0), (8, 7, 12), S); m.part('tail2', (0, 21, 13), (0, 35, 0)).box('tail2', (-3, -3, 0), (6, 6, 13), S).box('tail2', (-1.5, -1, 12), (3, 3, 8), GOLD); m.box('body', (-5, 9, -3), (10, 3, 6), GOLD)
    m.part('weapon', (1, 10, 0), parent='left_arm').box('weapon', (-.5, -4, -2), (1, 8, 2), GOLD).box('weapon', (-.5, -12, 0), (1, 9, 1), GOLD).box('weapon', (-.5, 3, 0), (1, 9, 1), GOLD).box('weapon', (-.5, -11, 1), (1, 22, 1), M('ffffff')); return m
def hydra():
    S, B = M('2a5a4a', 'scale', '90ff50'), M('90b070', 'scale'); m = quad('hydra', S, S, eyes('d0ff40', size=2, y=.25), L=26, W=20, H=13, leg=8, hs=(9, 7, 10), snout=(7, 3, 6), tail=24, tailm=S, neck=16)
    m.part('nk', (0, 8, -10), (15, 0, 0)).box('nk', (-3.5, -20, -3), (7, 22, 7), S)
    for i, (x, h, rz, rx, nm) in enumerate(((-7, 16, -32, 20, 'headr'), (7, 16, 32, 20, 'headl'), (-4, 22, -16, 5, 'tent0'), (4, 22, 16, 5, 'tent1'))): m.part(f'nk{i}', (x, 8, -7 + (i > 1) * 5), (rx, 0, rz)).box(f'nk{i}', (-2.5, -h, -2.5), (5, h, 5), S); m.part(nm, (0, -h + 1, 0), (-rx - 5, 0, -rz * .6), f'nk{i}').box(nm, (-3.5, -4, -8), (7, 6, 9), S, face=eyes('d0ff40', y=.25)).box(nm, (-2.5, -1, -13), (5, 3, 5), B).box(nm, (-.5, -7, -5), (1, 3, 6), G('90ff50'))
    for z in range(-10, 11, 5): m.box('body', (-1.5, -17, z), (3, 4, 3), G('90ff50'))
    m.box('body', (-8, -1, -12), (16, 2, 24), B); return m
def cyclops():
    S = M('b08868'); m = brute('cyclops', S, S, lambda px, w, h: [px(x, y, 'f8f8f0') for x in range(3, 8) for y in range(2, 5)] + [px(x, y, 'ff9020', True) for x in (4, 5, 6) for y in (2, 3, 4)] + [px(5, 3, '100804')] + [px(x, 1, '503820') for x in range(2, 9)] + [px(x, 7, 'f0e8d0' if x % 2 else '301008') for x in range(2, 9)], S, hw=11, belly=M('8a6a40', 'fur')); m.box('head', (-1, -12, -4), (2, 5, 2), BONE).box('head', (-7, -4, -3), (2, 4, 3), S).box('head', (5, -4, -3), (2, 4, 3), S).box('body', (-8, -3, -6), (16, 10, 12), M('d8c8a8', 'fur')).box('body', (-9.5, -21, -6.5), (6, 14, 12), M('d8c8a8', 'fur'))
    m.part('weapon', (-3, 17, 0), parent='right_arm').box('weapon', (-1.5, -1.5, -10), (3, 3, 18), WOOD).box('weapon', (-3, -3, -24), (6, 6, 15), WOOD); [m.box('weapon', (x, y, z), (2, 2, 2), IRON) for x, y, z in ((-5, -1, -22), (3, -1, -17), (-1, -5, -14), (-1, 3, -20))]; return m
def python():
    m = serpent('python', M('6a7a3a', 'scale', 'c080ff'), M('8a944a', 'scale'), eyes('e0a0ff', size=2, y=.3), hs=(13, 8, 14), w=14, segs=6, L=8, y=17, jaw=M('d8d0a0', 'scale')); m.box('head', (-4, -8, -8), (8, 3, 6), M('8a944a', 'scale')).box('head', (-1.5, -9, -6), (3, 4, 3), G('d080ff')).box('jaw', (-.5, -1, -20), (1, 1, 8), M('ff4060'))
    for s in (-1, 1): m.part(f'hood{s}', (s * 5, -1, 0), (0, s * -20, 0), 'head').box(f'hood{s}', (0 if s > 0 else -9, -7, 0), (9, 13, 2), M('8a944a', 'membrane', 'c080ff')); m.box('head', (s * 4 - .5, 2, -13.5), (1, 5, 1), BONE)
    return orbiters(m, G('c080ff'), 5, 15, 6, (2, 4, 2))
def charon():
    K = M('20242c', 'tatter', '60c0a0'); m = wraith('charon', K, BONE, skull('60ffc0'), M('181c22', 'cloth'), BONE); m.box('head', (-2, -1, -5), (4, 9, 2), M('c0c8c8', 'tatter')).box('body', (-4, 9, -4), (8, 1, 8), M('8a7a50', 'wrap')).box('body', (2, 9, -5), (3, 4, 2), M('6a5030')); m.part('lamp', (1, 12, -2), parent='left_arm').box('lamp', (-2, 0, -2), (4, 6, 4), DARK).box('lamp', (-1.5, 1, -2.5), (3, 4, 5), G('50ffb0'))
    m.part('boat', (0, 24, 0)).box('boat', (-8, -4, -14), (16, 3, 28), M('4a4438', 'wood')).box('boat', (-9, -7, -14), (2, 4, 28), M('4a4438', 'wood')).box('boat', (7, -7, -14), (2, 4, 28), M('4a4438', 'wood')).box('boat', (-2, -14, -17), (4, 12, 4), M('4a4438', 'wood')).box('boat', (-2, -12, 13), (4, 9, 4), M('4a4438', 'wood')).box('boat', (-6, -5, -11), (12, 1, 22), G('40a088'))
    m.part('weapon', (-1, 11, 0), (25, 0, 0), 'right_arm').box('weapon', (-.5, -.5, -26), (1, 1, 36), WOOD).box('weapon', (-.5, -3, -36), (1, 6, 11), M('5a5444', 'wood')); return m
def icarus():
    S, B = M('d8b090'), M('c08030', 'gold', '804818'); m = humanoid('icarus', S, S, S, eyes('ffb030', size=2, mouth='701818'), S, aw=3); m.box('head', (-4.5, -9, -4.5), (9, 4, 9), M('d8b050', 'fur')).box('body', (-5, 8, -3), (10, 9, 6), M('f0e8d8', 'tatter', 'c08030')).box('body', (-4.5, 0, -2.5), (9, 2, 5), B).box('body', (-2, 3, -3), (4, 4, 1), G('ff7020')); [m.box(l, (-2.5, 6, -2.5), (5, 3, 5), B) for l in ('right_leg', 'left_leg')]; wings(m, B, B, 26, 4, z=3, y=0)
    for w, s in (('wing_r', -1), ('wing_l', 1)):
        for i in range(8): m.box(w, (s * (4 + i * 3) - 1, 4, -.3), (3, 8 + i * 2 if i < 6 else 26 - i * 1, 1), M('f0e0b8', 'fur') if i % 3 else G('ff9020'))
    halo(m, G('ffb040'), 7, -5, 5); return weapon(m, 'sword', B, G('ff9020'), L=13)
def parthenope():
    T = M('3a8aa0', 'scale', 'ffd0e0'); m = siren(); m.name = 'parthenope'; m.__init__('parthenope'); b = siren(); m.parts, m.order = b.parts, b.order
    for p in m.parts.values():
        for c in p['cubes']: c.pop('uv', None)
    crown(m, GOLD, G('60ffff'), y=-9, r=5, k=7); wings(m, M('b0f0ff', 'membrane', 'ffd0e0'), M('f0f8ff', 'fur'), 24, 16, z=3, y=1); m.box('tail0', (-5, 0, -3.5), (10, 2, 8), GOLD).box('body', (-1, 3, -4), (2, 3, 1), G('ff90c0')); return orbiters(m, G('b0ffff'), 5, 14, 2, (2, 2, 2))
def pandora():
    D = M('e0c0c8', 'cloth', '8040c0'); m = humanoid('pandora', M('e8c8b0'), D, M('e8c8b0'), eyes('d070ff', size=2, mouth='703050'), D, thin=True); m.box('head', (-5, -9, -3), (10, 14, 8), M('4a2030', 'fur')).box('head', (-4.6, -7, -4.6), (9, 1, 9), GOLD); gown(m, D, GOLD, 10, 3, 9, 4); m.part('weapon', (1, 10, -4), parent='body').box('weapon', (-6, -3, -6), (10, 7, 8), M('c89838', 'gold', '703060')).box('weapon', (-5, -3.5, -5), (8, 1, 6), G('d070ff')); m.part('lid', (-1, -3, 2), (55, 0, 0), 'weapon').box('lid', (-5, -3, -8), (10, 3, 8), M('c89838', 'gold', '703060'))
    m.parts['right_arm']['rot'] = [-50, -15, 0]; m.parts['left_arm']['rot'] = [-50, 15, 0]; m.part('orbit', (0, -2, -2))
    for i, c in enumerate(('ff4040', '60ff60', '60a0ff', 'ffb030', 'c040ff', '202020')): a = i * math.pi / 3; m.part(f'shard{i}', (round(13 * math.cos(a), 1), 0, round(13 * math.sin(a), 1)), (0, 90 - i * 60, 0), 'orbit').box(f'shard{i}', (-2.5, -3, -1), (5, 5, 3), G(c) if i < 5 else M(c)).box(f'shard{i}', (-1, 2, 0), (2, 5, 1), M(c, 'tatter'))
    return m
def zeus_echo():
    S, R = M('e8e8f4', 'rune', '80d0ff'), M('f8f8ff', 'cloth', 'ffe060'); m = humanoid('zeus_echo', S, R, S, eyes('ffffff', size=2, tall=2, y=.35, brow='ffffff'), R, aw=5); m.box('head', (-4.5, -9, -4.5), (9, 4, 10), M('ffffff', 'fur')).box('head', (-5, -2, -5.5), (10, 9, 4), M('ffffff', 'fur')).box('head', (-5, -8, -5), (10, 2, 10), M('d8b040', 'moss', 'fff080')); m.box('body', (-5, -1, -3), (6, 13, 6), R).box('body', (-5, 11, -3), (10, 9, 6), R); halo(m, G('ffe060'), 13, -4, 6); cape(m, M('6080c0', 'cloth', 'ffe060'), 22, 16)
    m.part('skirt', (0, 18, 0)).box('skirt', (-11, 0, -9), (22, 5, 18), M('d0d8e8', 'fur')).box('skirt', (-8, -3, -6), (16, 4, 13), M('e8ecf4', 'fur')).box('skirt', (-7, 4, -5), (14, 3, 11), M('a0acc4', 'fur'))
    m.part('weapon', (-1, 11, 0), parent='right_arm').box('weapon', (-1, -2, -6), (2, 4, 14), G('fff080')).box('weapon', (-1, 1, -14), (2, 4, 10), G('fff080')).box('weapon', (-1, -2, -24), (2, 4, 12), G('fff080')).box('weapon', (-1, -1, -30), (2, 2, 6), G('ffffff')); return orbiters(m, STORMG_, 4, 16, 0, (1, 8, 1))
STORMG_ = G('80d0ff')
def cerberus():
    F, D = M('3a2424', 'lava', 'ff5030'), M('281818', 'fur'); m = quad('cerberus', F, D, eyes('ffb030', y=.35, size=2), L=24, W=14, H=12, leg=12, hs=(9, 8, 8), snout=(6, 3, 7), tail=16, tailm=D, neck=4); m.box('body', (-8, -14, -13), (16, 14, 11), D)
    for s, nm in ((-1, 'headr'), (1, 'headl')): m.part(nm, (s * 8, 1, -10), (0, s * -28, s * 8)).box(nm, (-4, -5, -8), (8, 8, 8), D, face=eyes('ffb030', y=.35, size=2)).box(nm, (-2.5, -1, -14), (5, 3, 6), F).box(nm, (-2.5, 2, -13), (5, 1, 6), G('ff6030')).box(nm, (-4, -9, -3), (2, 4, 2), D).box(nm, (2, -9, -3), (2, 4, 2), D).box(nm, (-4.5, -1, -2), (9, 5, 3), IRON)
    m.box('head', (-4, -9, -4), (2, 4, 2), D).box('head', (2, -9, -4), (2, 4, 2), D).box('head', (-5, -1, -1), (10, 5, 3), IRON)
    for z in range(-10, 11, 4): m.box('body', (-1, -16, z), (2, 4, 3), G('ff6020'))
    m.part('tail2', (0, 0, 7), (25, 0, 0), 'tail1').box('tail2', (-2, -2, 0), (4, 4, 6), M('4a7a30', 'scale'), ); return m
def nemean_lion():
    F, N = M('d8a840', 'fur'), M('a06020', 'fur'); m = quad('nemean_lion', F, F, eyes('fff0a0', y=.35, size=2, mouth='f8f0e0'), L=24, W=12, H=11, leg=11, hs=(9, 8, 7), snout=(6, 4, 4), tail=18, tailm=F, neck=2); m.box('head', (-8, -11, -4), (16, 16, 6), N).box('head', (-10, -8, -1), (20, 12, 7), N).box('head', (-6, -13, -2), (12, 3, 6), N).box('body', (-7, -12, -13), (14, 13, 9), N).box('body', (-6.5, -11.5, -4), (13, 3, 15), M('fff0b0', 'gold', 'a06020')).box('head', (-5, -8, -6), (2, 3, 1), F).box('head', (3, -8, -6), (2, 3, 1), F)
    m.part('tail2', (0, 0, 9), (10, 0, 0), 'tail1').box('tail2', (-2, -2, 0), (4, 4, 6), N); [m.box(f'leg{i}', (-2.5, 9, -4), (5, 3, 6), F) or m.box(f'leg{i}', (-2, 11, -5), (4, 1, 2), G('fff8d0')) for i in range(4)]; return m
def talos():
    B, D = M('b87838', 'metal', 'ff9040'), M('8a5020', 'metal'); m = brute('talos', B, D, visor('ffb040', .4), B, hw=9); m.box('head', (-1.5, -14, -8), (3, 8, 14), M('803010', 'fur')).box('head', (-6, -8, -7), (12, 2, 9), GOLD).box('body', (-10, -23, -7), (20, 3, 13), GOLD).box('body', (-3, -18, -7), (6, 7, 1), G('ff8020')).box('body', (-7, -2, -5), (14, 7, 10), M('6a3a18', 'wrap'))
    for a, x in (('right_arm', -8), ('left_arm', -1)): m.box(a, (x, -6, -5), (9, 7, 10), GOLD).box(a, (x + 1, 5, -4), (7, 1, 8), G('ff9040'))
    for l in ('right_leg', 'left_leg'): m.box(l, (-4, 6, -4), (8, 8, 8), B).box(l, (-3.5, 4, -3.5), (7, 1, 7), G('ff9040'))
    return weapon(m, 'hammer', DARK, M('c88040', 'crackstone', 'ff9040'), x=-3, y=17, L=17)
def arachne():
    K, H = M('4a3050', 'chitin', 'ff70a0'), M('302038', 'fur'); m = arthro('arachne', K, H, multi('ff70a0', [(1, 2), (3, 1), (6, 1), (8, 2)]), ab=(16, 13, 17), th=(9, 8, 8), hd=(8, 5, 4), span=20, y=13, abm=M('5a3a68', 'rune', 'ff70a0'))
    m.part('torso', (0, -2, 0), parent='head').box('torso', (-4, -13, -4), (8, 13, 5), M('d8b8c8')).box('torso', (-4.5, -6, -4.5), (9, 6, 6), M('803058', 'cloth', 'ffc0d8')).box('torso', (-4, -21, -5), (8, 8, 8), M('d8b8c8'), face=eyes('ff70a0', size=1, mouth='602040')).box('torso', (-5, -22, -3), (10, 14, 8), M('201020', 'fur')).box('torso', (-3, -17, -5.4), (1, 1, 1), G('ff70a0')).box('torso', (2, -17, -5.4), (1, 1, 1), G('ff70a0'))
    for i, (s, y, r) in enumerate(((-1, -12, 30), (1, -12, 30), (-1, -8, 60), (1, -8, 60))): m.part(f'wv{i}', (s * 4.5, y, -2), (-r, s * -20, 0), 'torso').box(f'wv{i}', (-1, 0, -1), (2, 12, 2), M('d8b8c8')).box(f'wv{i}', (-.5, 11, -5), (1, 1, 10), G('f0f0ff'))
    for z in (3, 8, 13): m.box('abdomen', (-1, -12, z), (2, 5, 2), G('ff70a0'))
    return m
def odysseus_shade():
    A, C = M('4a4a6a', 'metal', 'd0b060'), M('3a5a8a', 'tatter', 'd0b060'); m = humanoid('odysseus_shade', A, A, M('7080a0'), visor('a0d0ff', .4), M('7080a0')); m.box('head', (-1, -15, -6), (2, 7, 14), M('3060a0', 'fur')).box('head', (-1, -8, 6), (2, 10, 2), M('3060a0', 'fur')).box('body', (-5, 10, -3), (10, 7, 6), M('d0b060', 'wrap')); pauldrons(m, A, 6, -4); cape(m, C, 21, 13); [m.box(l, (-2.5, 5, -2.5), (5, 6, 5), A) for l in ('right_leg', 'left_leg')]; shield(m, A, G('d0b060'), 9, 1)
    m.part('bow', (-5, 0, 4), (0, 0, 40), 'body').box('bow', (0, -12, 0), (1, 26, 2), M('b08850', 'wood')).box('bow', (3, -10, 0), (1, 22, 1), M('ffffff')); return weapon(m, 'spear', M('b08850', 'wood'), G('a0d0ff'), L=22)
def atlas():
    S = M('8a8a98', 'stone', '80c0ff'); m = brute('atlas', S, M('9a9aa8', 'stone'), eyes('a0e0ff', size=2, mouth='404050', brow='505060'), S, hw=8, belly=M('e0d8c8', 'cloth')); m.box('head', (-3, 0, -8), (6, 7, 4), M('b0b0bc', 'stone')).box('body', (-7, -2, -5), (14, 9, 10), M('e0d8c8', 'cloth', 'd0b060'))
    m.part('globe', (0, -40, 0)).box('globe', (-12, -12, -12), (24, 24, 24), M('2050a0', 'moss', '50a050')).box('globe', (-9, -14, -9), (18, 28, 18), M('e8f4ff', 'moss', 'a0d0ff')).box('globe', (-15, -1, -15), (30, 2, 30), GOLD)
    for a in ('right_arm', 'left_arm'): m.parts[a]['rot'] = [-172, 0, 10 if a[0] == 'r' else -10]
    return m
def chiron():
    m = centaurb('chiron', M('7a5030', 'fur'), M('d8a888'), M('d8a888'), eyes('80ff80', size=1, brow='c0c0b8', mouth='805040'), M('c8c8c0', 'fur'), W=11, H=10, L=22, leg=12); m.box('head', (-3, -1, -5), (6, 8, 3), M('c8c8c0', 'fur')).box('head', (-5, -8, -5), (10, 2, 10), M('60a040', 'moss', 'a0e060')).box('torso', (-4.5, -13, -3.5), (9, 4, 6), M('4a7a40', 'cloth', 'd0b060')).box('body', (-6, -11, -4), (12, 7, 12), M('4a7a40', 'cloth', 'd0b060')); m.part('cape', (0, -4, -5), (15, 0, 0)).box('cape', (-6, 0, 0), (12, 14, 1), M('4a7a40', 'cloth', 'd0b060'))
    m.part('weapon', (1, 10, -1), parent='left_arm').box('weapon', (-.5, -5, -3), (1, 10, 2), WOOD).box('weapon', (-.5, -13, -1), (1, 9, 2), WOOD).box('weapon', (-.5, 4, -1), (1, 9, 2), WOOD).box('weapon', (-.5, -12, 1), (1, 24, 1), G('90ff80')).box('weapon', (-.5, 0, -12), (1, 1, 14), GOLD); m.box('torso', (1, -16, 2), (4, 13, 3), M('6a4a28')).box('torso', (1, -19, 2), (4, 3, 3), G('90ff80')); return m
def chimera():
    F, N = M('c08040', 'fur'), M('7a4020', 'fur'); m = quad('chimera', F, F, eyes('ff9030', y=.35, size=2, mouth='f8f0e0'), L=26, W=14, H=12, leg=11, hs=(9, 8, 7), snout=(6, 4, 4), tail=0, neck=2); m.box('head', (-8, -11, -4), (16, 16, 6), N).box('head', (-10, -8, -1), (20, 12, 6), N)
    m.part('headl', (3, -1, -5), (0, -15, 8)).box('headl', (-2.5, -12, -2), (5, 13, 5), M('d8d0c0', 'fur')).box('headl', (-3, -16, -7), (6, 6, 9), M('d8d0c0', 'fur'), face=eyes('f0e040', y=.3)).box('headl', (-1, -10, -7), (2, 4, 2), M('d8d0c0', 'fur')); [m.part(f'gh{s}', (s * 2, -16, 0), (-40, 0, s * 15), 'headl').box(f'gh{s}', (-1, -9, -1), (2, 9, 2), M('504840', 'bone')) for s in (-1, 1)]
    G_ = M('4a8a30', 'scale', '60e040'); m.part('tail0', (0, 4, 12), (55, 0, 0)).box('tail0', (-2.5, -2.5, 0), (5, 5, 12), G_); m.part('tail1', (0, 0, 11), (45, 0, 0), 'tail0').box('tail1', (-2, -2, 0), (4, 4, 11), G_); m.part('headr', (0, 0, 10), (-100, 180, 0), 'tail1').box('headr', (-3, -3, -8), (6, 5, 9), G_, face=eyes('ffff40', y=.3)).box('headr', (-2, 1, -8), (1, 3, 1), BONE).box('headr', (1, 1, -8), (1, 3, 1), BONE)
    return wings(m, M('8a4030', 'membrane'), N, 22, 14, z=-3, y=-10)
def sphinx():
    S, L = M('d8b878', 'stone'), M('3858b8', 'cloth', 'f0d060'); m = quad('sphinx', S, S, eyes('80c0ff', size=2, tall=2, y=.4, mouth='805828'), L=28, W=14, H=12, leg=11, hs=(9, 10, 8), tail=18, tailm=S, neck=9, headm=M('e8c898')); m.box('head', (-7, -9, -7), (14, 15, 7), M('d8a828', 'gold', '3050b0')).box('head', (-6, -9, -9), (12, 3, 10), M('d8a828', 'gold', '3050b0')).box('head', (-1, -12, -10), (2, 5, 2), G('60a0ff')).box('head', (-1.5, 4, -9), (3, 5, 2), M('3050b0', 'wrap')); m.part('neckc', (0, 5, -11)).box('neckc', (-4, -7, -4), (8, 12, 8), S); m.box('body', (-7.5, -13, -14.5), (15, 6, 7), GOLD).box('body', (-4, -10, -15), (8, 8, 1), M('3050b0', 'wrap'))
    wings(m, L, GOLD, 28, 16, z=-4, y=-10); [m.box(f'leg{i}', (-3, 9, -6), (6, 3, 8), S) for i in range(4)]; return m
def scylla():
    S, T = M('b0d8d0'), M('1a5a7a', 'scale', '60ffd0'); m = Model('scylla'); m.part('head', (0, -10, 0)).box('head', (-4, -8, -4), (8, 8, 8), S, face=eyes('60ffd0', size=2, mouth='204050')).box('head', (-5, -9, -3), (10, 16, 8), M('104050', 'fur')); crown(m, M('60d0c0', 'crystal'), G('60ffd0'), y=-8, k=7); m.part('body', (0, -10, 0)).box('body', (-4, 0, -2), (8, 13, 5), S).box('body', (-4.5, 2, -3), (9, 4, 7), M('d0b060', 'scale')).box('body', (-8, 12, -7), (16, 10, 14), T).box('body', (-11, 20, -10), (22, 14, 20), T)
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 5.5, -8, 0)).box(a, (-1.5, -2, -1.5), (3, 13, 3), S)
    for i in range(6):
        a = math.radians(-75 + i * 30); x, z = 9 * math.sin(a), -8 * math.cos(a); nm = ('headr', 'headl', 'tent0', 'tent1', 'tent2', 'tent3')[i]
        m.part(f'nk{i}', (round(x, 1), 9, round(z, 1)), (35, math.degrees(-a), 0)).box(f'nk{i}', (-2, -10 - i % 2 * 4, -2), (4, 11 + i % 2 * 4, 4), T); m.part(nm, (0, -9 - i % 2 * 4, 0), (-25, 0, 0), f'nk{i}').box(nm, (-3, -4, -7), (6, 5, 8), T, face=eyes('ffe060', y=.3)).box(nm, (-2, 1, -7), (4, 1, 6), M('d8f0e8')).box(nm, (-2.5, 0, -7.4), (1, 3, 1), BONE).box(nm, (1.5, 0, -7.4), (1, 3, 1), BONE)
    for i in range(4): a = i * 1.571 + .785; m.part(f'ten{i}', (round(10 * math.cos(a), 1), 20, round(9 * math.sin(a), 1)), (math.sin(a) * 65, 0, -math.cos(a) * 65)).box(f'ten{i}', (-2, 0, -2), (4, 14, 4), T)
    m.part('weapon', (0, 10, 0), parent='right_arm').box('weapon', (-.5, -.5, -20), (1, 1, 32), GOLD).box('weapon', (-4, -.5, -21), (8, 1, 1), GOLD); [m.box('weapon', (x, -.5, -29), (1, 1, 9), G('60ffd0')) for x in (-4, -.5, 3)]; return m
import ruins as _r
_ids = [r['boss'] for r in _r.RUINS + _r.MYTHS]
LORDS = [globals()[i] for i in _ids]
