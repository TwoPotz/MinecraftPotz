"""Las 56 criaturas comunes de la expansion. Un modelo propio por criatura."""
import math
from modelkit import Model, Mat
from mobs_models import (eyes, skull, multi, visor, emblem, humanoid, brute, quad, arthro, wraith, horns, pauldrons, crown, cape, weapon, wings, orbiters,
                         BONE, RIBS, OLD, IRON, DARK, GOLD, WOOD, ICE, ICEG, LAVA, VOID, VOIDG, SOULG)
def G(c): return Mat(c, 'crystal', glow=True)
def M(c, s='skin', a=None): return Mat(c, s, a)
def serpent(n, mat, alt, face, hs=(8, 7, 9), w=8, segs=6, L=7, y=19, fin=None, headm=None, dw=1, jaw=None):
    m = Model(n); m.part('head', (0, y, -segs * L / 2 + 2)).box('head', (-hs[0] / 2, -hs[1] / 2 - 1, -hs[2]), hs, headm or mat, face=face)
    if jaw: m.part('jaw', (0, hs[1] / 2 - 1, -1), (12, 0, 0), 'head').box('jaw', (-hs[0] / 2 + .5, 0, -hs[2] + 1), (hs[0] - 1, 2, hs[2] - 1), jaw)
    prev = None
    for i in range(segs):
        q = max(2, w - i * dw); m.part(f'seg{i}', (0, y if i == 0 else 0, -segs * L / 2 + 1 if i == 0 else L - .5), (0, 0, 0), prev).box(f'seg{i}', (-q / 2, -q / 2 + (w - q) * .12, 0), (q, q, L), mat if i % 2 == 0 else alt)
        if fin and i < segs - 1: m.box(f'seg{i}', (-.5, -q / 2 - 3, 1), (1, 3, L - 2), fin)
        prev = f'seg{i}'
    return m
def feet(m, mat, legs=('right_leg', 'left_leg')):
    for l in legs: m.box(l, (-2.5, 9, -3.5), (5, 3, 6), mat)
    return m
def shield(m, mat, em=None, r=7, th=1, x=3):
    m.part('shield', (x, 6, -2), (0, 0, 0), 'left_arm').box('shield', (0, -r, -r + 2), (th, 2 * r, 2 * r - 4), mat).box('shield', (0, -r + 2, -r), (th, 2 * r - 4, 2 * r), mat)
    if em: m.box('shield', (th, -2, -2), (1, 4, 4), em)
    return m
def legs2(m, mat, y=12, x=2, w=3, h=12, foot=None):
    for l, s in (('right_leg', -1), ('left_leg', 1)):
        m.part(l, (s * x, y, 0)).box(l, (-w / 2, 0, -w / 2), (w, h, w), mat)
        if foot: m.box(l, (-w / 2 - .5, h - 2, -w / 2 - 2), (w + 1, 2, w + 2), foot)
    return m
def centaurb(n, horse, skin, tors, face, hair=None, W=9, H=9, L=20, leg=11):
    m = quad(n, horse, horse, None, L=L, W=W, H=H, leg=leg, hs=(2, 2, 2), tail=0); top = 24 - leg - H
    m.order.remove('head'); del m.parts['head']
    m.part('torso', (0, top + 3, -L / 2 + 3)).box('torso', (-4, -13, -3), (8, 14, 5), tors)
    m.part('head', (0, top - 10, -L / 2 + 2.5)).box('head', (-4, -8, -4), (8, 8, 8), skin, face=face)
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 5.5, top - 8, -L / 2 + 2.5)).box(a, (-2, -2, -2), (4, 12, 4), skin)
    m.part('tail0', (0, top + 1, L / 2 - 1), (55, 0, 0)).box('tail0', (-1.5, -1, 0), (3, 3, 12), hair or horse)
    if hair: m.box('head', (-4.5, -9, -1), (9, 9, 6), hair)
    for i in range(4): m.box(f'leg{i}', (-2, leg - 1, -2), (4, 2, 4), M('2a2220', 'stone'))
    return m

# ---- nivel 0
def lantern_moth():
    m = Model('lantern_moth'); F = M('8a7050', 'fur'); m.part('body', (0, 16, 0)).box('body', (-3, -3, -4), (6, 6, 8), F).box('body', (-2, -2, 4), (4, 4, 7), M('d8b078', 'fur')).box('body', (-3, 3, 5), (6, 7, 6), DARK).box('body', (-2, 4, 6), (4, 5, 4), G('ffd060'))
    m.part('head', (0, 15, -4)).box('head', (-3, -3, -4), (6, 5, 4), F, face=multi('ffe080', [(0, 1), (0, 2), (1, 1), (5, 1), (5, 2), (4, 1)]))
    for s in (-1, 1): m.part(f'ant{s}', (s * 1.5, -3, -3), (-30, s * -20, s * 20), 'head').box(f'ant{s}', (-.5, -6, 0), (1, 6, 1), GOLD).box(f'ant{s}', (-1.5, -6, 0), (3, 1, 1), GOLD)
    return wings(m, M('c8a060', 'membrane', 'ffd060'), F, 16, 13, z=-1, y=-4)
def candle_monk():
    m = wraith('candle_monk', M('7a5038', 'cloth', 'ffb040'), M('f0e4c0'), eyes('ff7a18', size=1, mouth='6a4020'), M('7a5038', 'cloth', 'ffb040'), M('f0e4c0'))
    m.box('head', (-2, -16, -2), (4, 7, 4), M('f4ead0')).box('head', (-.5, -20, -.5), (1, 4, 1), G('ff9030')).box('head', (-3, -10, -3), (6, 2, 6), M('f4ead0')).box('body', (-1, 1, -4), (2, 6, 1), GOLD)
    for a in ('right_arm', 'left_arm'): m.box(a, (-2, 13, -1), (2, 4, 2), M('f4ead0')).box(a, (-1.5, 17, -.5), (1, 2, 1), G('ff9030'))
    return m
def drowned_sailor():
    m = humanoid('drowned_sailor', M('5a8078', 'scale'), M('3a4a6a', 'tatter', 'd8c060'), M('4a6a70', 'cloth'), eyes('90fff0', size=2, mouth='c8e0d0'), M('2a3040', 'tatter'))
    m.box('head', (-5, -10, -5), (10, 3, 10), M('28303c', 'cloth', 'd8c060')).box('head', (-6, -8, -7), (12, 1, 4), M('28303c')).box('body', (2, 3, -3), (3, 4, 1), M('4a8a50', 'moss')).box('left_arm', (-1, -3, -2.5), (4, 2, 5), M('c0a890', 'bone'))
    m.part('weapon', (-1, 10, 0), parent='right_arm').box('weapon', (-.5, -1, -12), (1, 2, 14), IRON).box('weapon', (-5, -1, -13), (10, 2, 2), IRON).box('weapon', (-6, -1, -11), (2, 2, 4), IRON).box('weapon', (4, -1, -11), (2, 2, 4), IRON); return m
def cannon_crab():
    m = arthro('cannon_crab', M('c85030', 'chitin', 'ffd0a0'), M('a03c24', 'chitin'), eyes('ffe040', size=1, y=.2), legs=6, ab=(14, 5, 8), th=(16, 6, 9), hd=(8, 4, 2), span=9, y=17, fang=False)
    for s, a in ((-1, 'right_arm'), (1, 'left_arm')): m.part(a, (s * 8, 17, -5), (0, s * 20, 0)).box(a, (-2, -2, -5), (4, 4, 6), M('a03c24', 'chitin')).box(a, (-3, -4, -12), (6, 4, 7), M('d86038', 'chitin')).box(a, (-3, 1, -11), (6, 2, 6), M('d86038', 'chitin'))
    m.part('gun', (0, 13, 1), (-18, 0, 0)).box('gun', (-4, -7, -10), (8, 8, 18), DARK).box('gun', (-5, -8, -12), (10, 10, 3), IRON).box('gun', (-3, -6, -13), (6, 6, 1), G('ff6020')).box('gun', (-1, -9, 6), (2, 3, 2), G('ff9040')); return m
def myconid():
    m = Model('myconid'); S = M('f0e4cc'); C = M('c03838', 'skin')
    m.part('body', (0, 14, 0)).box('body', (-4, -8, -3), (8, 12, 7), S).box('body', (-5, 1, -4), (10, 4, 9), M('d8c8a8'))
    m.part('head', (0, 6, 0)).box('head', (-4, -6, -4), (8, 6, 8), S, face=eyes('ff6050', size=1, tall=2, y=.3)).box('head', (-9, -11, -9), (18, 6, 18), C).box('head', (-6, -14, -6), (12, 3, 12), C)
    for x, z in ((-6, -9.5), (2, -9.5)): m.box('head', (x, -9, z), (3, 3, 1), M('fff4e0'))
    for x, z in ((-5, -4), (2, 2), (-2, 4)): m.box('head', (x, -14.6, z), (3, 1, 3), M('fff4e0'))
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 5, 8, 0)).box(a, (-1.5, -1, -1.5), (3, 9, 3), S)
    m.part('little', (6, -4, 2), (0, 0, 25), 'body').box('little', (-1, -4, -1), (2, 4, 2), S).box('little', (-3, -6, -3), (6, 2, 6), M('e07040')); return legs2(m, S, 18, 2.5, 4, 6)
def tin_soldier():
    R = M('b02830', 'metal', 'f0d060'); m = humanoid('tin_soldier', M('e8c0a0', 'metal'), R, R, eyes('203040', size=1, tall=2, mouth='602020'), M('283048', 'metal'), aw=3)
    m.box('head', (-4.5, -17, -4.5), (9, 10, 9), M('20242c', 'fur')).box('head', (-1, -14, -5.5), (2, 3, 1), GOLD).box('body', (-4.5, 1, -2.5), (9, 1, 5), M('f0f0f0')).box('body', (-1, 0, -3), (2, 10, 1), GOLD)
    m.part('orbit', (0, 5, 4), (0, 0, 0), 'body').box('orbit', (-1, -1, -1), (2, 2, 5), GOLD).box('orbit', (-4, -2, 3), (8, 4, 1), GOLD)
    m.part('weapon', (-1, 8, 0), parent='right_arm').box('weapon', (-1, -1, -5), (2, 3, 12), WOOD).box('weapon', (-.5, -1, -15), (1, 1, 12), IRON).box('weapon', (-.5, -2, -20), (1, 1, 7), M('d8e0e8', 'metal')); return m
def scarecrow():
    S = M('c8a050', 'wrap'); m = humanoid('scarecrow', M('d0a860', 'wrap'), M('6a4428', 'tatter', '4a7030'), M('7a3828', 'tatter'), None, M('4a4a60', 'tatter'), aw=3)
    m.parts['head']['cubes'][0]['face'] = lambda px, w, h: [px(x, y, '1a0c04') for x, y in ((1, 3), (2, 2), (5, 2), (6, 3), (1, 5), (2, 6), (3, 5), (4, 6), (5, 5), (6, 6))] + [px(2, 3, 'ff8020', True), px(5, 3, 'ff8020', True)]
    m.box('head', (-7, -9, -7), (14, 1, 14), M('5a4028', 'wrap')).box('head', (-4, -14, -4), (8, 5, 8), M('5a4028', 'wrap')).box('head', (-1, -17, -1), (4, 3, 4), M('5a4028', 'wrap')).box('head', (-4, -1, -4.5), (8, 2, 9), S)
    for a in ('right_arm', 'left_arm'):
        for i in range(3): m.box(a, (-2 + i * 1.3, 9, -1), (1, 6, 1), S)
    m.part('perch', (0, 0, 3)).box('perch', (-1, -4, 0), (2, 28, 2), WOOD).box('perch', (-12, 2, 0), (24, 2, 2), WOOD); return weapon(m, 'scythe', WOOD, M('b0b4bc', 'metal'), L=13)
def pumpkin_imp():
    m = Model('pumpkin_imp'); O = M('e07818', 'wood', 'ffa040')
    m.part('body', (0, 15, 0)).box('body', (-2.5, 0, -2), (5, 5, 4), M('3a7028', 'moss', '60a040'))
    def f(px, w, h):
        for x, y in ((2, 3), (2, 4), (3, 4), (7, 3), (7, 4), (6, 4), (1, 6), (2, 7), (3, 6), (4, 7), (5, 6), (6, 7), (7, 6), (8, 6)): px(x, y, 'ffe060', True)
    m.part('head', (0, 15, 0)).box('head', (-5, -9, -5), (10, 9, 10), O, face=f).box('head', (-1, -12, -1), (2, 3, 2), M('3a7028', 'wood')).box('head', (1, -11, -1), (4, 1, 3), M('4a9030', 'moss'))
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 3, 16, 0)).box(a, (-1, 0, -1), (2, 6, 2), M('3a7028', 'wood')).box(a, (-1.5, 5, -2), (3, 2, 3), M('4a9030', 'moss'))
    return legs2(m, M('3a7028', 'wood'), 20, 1.5, 2, 4)
def amber_wasp():
    m = Model('amber_wasp'); Y = M('f0a818', 'chitin'); K = M('2a1a10', 'chitin'); m.part('body', (0, 16, 0)).box('body', (-3, -3, -4), (6, 6, 7), M('b06810', 'fur'))
    m.part('abdomen', (0, 16, 3), (25, 0, 0))
    for i, (w, mt) in enumerate(((7, Y), (8, K), (7, Y), (5, K), (3, Y))): m.box('abdomen', (-w / 2, -w / 2, i * 3), (w, w, 3), mt)
    m.box('abdomen', (-.5, -.5, 15), (1, 1, 5), G('ff5030')); m.part('head', (0, 16, -4)).box('head', (-3.5, -4, -5), (7, 7, 5), Y, face=multi('401808', [(0, 1), (0, 2), (1, 1), (1, 2), (0, 3), (6, 1), (6, 2), (5, 1), (5, 2), (6, 3)]))
    m.box('head', (-2, 2, -7), (1, 3, 2), K).box('head', (1, 2, -7), (1, 3, 2), K).box('head', (-2, -8, -5), (1, 4, 1), K).box('head', (1, -8, -5), (1, 4, 1), K)
    for i in range(3):
        for s in (-1, 1): m.box('body', (s * 3 - .5, 2, -3 + i * 2), (1, 6, 1), K)
    return wings(m, M('fff0c0', 'membrane'), K, 14, 7, z=-1, y=-4)
def marionette():
    W = M('d8b890', 'wood', 'a07850'); m = humanoid('marionette', W, M('a02040', 'cloth', 'f0d060'), W, eyes('18101a', size=1, tall=2, mouth='802030'), thin=True)
    m.box('head', (-4.5, -9.5, -4.5), (9, 3, 9), M('5a2818', 'fur')).box('head', (-.5, -4, -6), (1, 1, 2), M('d04040')); S = M('f0f0f8', glow=False) if False else M('f0f0f8')
    m.box('right_arm', (-1.5, 4, -1.5), (3, 1, 3), DARK).box('left_arm', (-1, 4, -1.5), (3, 1, 3), DARK).box('body', (-5, 10, -3), (10, 5, 6), M('f0e0d0', 'cloth', 'a02040'))
    m.part('cross', (0, -24, 0)).box('cross', (-8, 0, -1), (16, 1, 2), WOOD).box('cross', (-1, 0, -6), (2, 1, 12), WOOD)
    for x, h in ((-7, 23), (6, 23), (-1, 8)): m.box('cross', (x + .5, 1, 0), (1, h, 1), S)
    return m
def jester():
    P, Y = M('7030a0', 'cloth', 'f0d030'), M('f0d030', 'cloth', '7030a0'); m = humanoid('jester', M('f4f0f0'), P, Y, eyes('d02040', size=1, tall=2, mouth='d02040'), P, aw=3)
    m.box('right_leg', (-2, 6, -2), (4, 6, 4), Y).box('body', (-5, -1, -3), (10, 3, 6), Y); feet(m, P)
    for s, c in ((-1, P), (1, Y)): m.part(f'cap{s}', (s * 3, -7, 0), (0, 0, s * 35), 'head').box(f'cap{s}', (-2.5, -7, -2.5), (5, 8, 5), c); m.part(f'capb{s}', (0, -7, 0), (0, 0, s * 60), f'cap{s}').box(f'capb{s}', (-1.5, -6, -1.5), (3, 6, 3), c).box(f'capb{s}', (-1, -8, -1), (2, 2, 2), GOLD)
    m.box('head', (-4.5, -8.5, -4.5), (9, 3, 9), P); return weapon(m, 'sword', GOLD, M('d0d8e0', 'metal'), L=6)
# ---- nivel 1
def sand_worm():
    m = Model('sand_worm'); A, B, R = M('c0985a', 'chitin', '7a5a30'), M('a07840', 'scale'), M('c03028')
    m.part('body', (0, 24, 2)); prev = 'body'
    for i, (w, h, r) in enumerate(((18, 8, -8), (16, 10, 6), (14, 10, 12))): m.part(f'n{i}', (0, 0 if i == 0 else -(8, 10, 10)[i - 1] + 1, 0), (r, 0, 0), prev).box(f'n{i}', (-w / 2, -h, -w / 2), (w, h, w), A if i % 2 == 0 else B).box(f'n{i}', (-w / 2 - 1, -h, -w / 2 - 1), (w + 2, 3, w + 2), A); prev = f'n{i}'
    m.part('head', (0, -4, -2)).box('head', (-6, -6, -7), (12, 12, 8), B).box('head', (-5, -5, -8), (10, 10, 1), R, face=lambda px, w, h: [px(x, y, 'f0e8d0' if (x + y) % 2 else '200808') for x in range(w) for y in range(h) if x in (0, w - 1) or y in (0, h - 1)] + [px(x, y, '1a0406') for x in range(3, 7) for y in range(3, 7)])
    for a, (x, y, rx, ry) in enumerate(((0, -6, 35, 0), (0, 6, -35, 0), (-6, 0, 0, 35), (6, 0, 0, -35))): m.part(f'fang{a}', (x, y, -7), (rx, ry, 0), 'head').box(f'fang{a}', (-3, -3, -8), (6, 6, 8) if a > 1 else (6, 5, 8), A).box(f'fang{a}', (-1, -1, -11), (2, 2, 3), BONE)
    return m
def star_acolyte():
    m = wraith('star_acolyte', M('283068', 'cloth', 'ffe880'), M('c8b0d8'), eyes('fff0a0', size=2), M('283068', 'cloth', 'ffe880')); m.box('head', (-3, -15, -2), (6, 6, 6), M('283068', 'cloth')).box('head', (-1, -20, 0), (3, 5, 3), M('283068', 'cloth')).box('body', (-1, 2, -4), (2, 2, 1), G('ffe880'))
    weapon(m, 'staff', GOLD, G('ffe880'), y=11, L=9); return orbiters(m, G('fff0a0'), 5, 12, -4, (2, 2, 2))
def glass_knight():
    C = M('b8e0e8', 'crystal'); m = humanoid('glass_knight', C, C, C, visor('ffffff')); pauldrons(m, C, 6, -4, G('d8f8ff')); m.box('body', (-2, 3, -3), (4, 5, 1), G('e0ffff')).box('head', (-1, -13, -4), (2, 5, 8), G('d0f4ff')).box('body', (-5, 11, -3), (10, 5, 6), C)
    shield(m, M('d8f4fc', 'crystal'), G('ffffff'), 8); return weapon(m, 'sword', C, G('e0ffff'), L=15)
def ink_ghoul():
    I = M('14141c'); m = humanoid('ink_ghoul', I, M('1c1c28', 'tatter'), I, eyes('a0a0ff', size=2, mouth='6060c0'), aw=3); m.part('drip', (0, 12, 0)).box('drip', (-5, 0, -4), (10, 4, 8), M('0c0c14', 'tatter'))
    m.box('head', (-5, -9, -5), (10, 4, 10), M('0c0c14')).box('head', (-4.5, -5, -4.5), (2, 5, 2), I).box('head', (3, -5, -3), (2, 7, 2), I).box('head', (-1, 0, -4.5), (2, 3, 1), I)
    for a in ('right_arm', 'left_arm'): m.box(a, (-2.5, 8, -2.5), (4, 7, 4), M('0c0c14', 'tatter')).box(a, (-1, 14, -1), (1, 4, 1), G('6060d0'))
    return orbiters(m, I, 4, 9, 14, (2, 2, 2))
def ice_mammoth():
    F = M('5a4a3c', 'fur'); m = quad('ice_mammoth', F, M('4a3c30', 'fur'), eyes('a0f0ff', size=1, y=.4), L=30, W=20, H=18, leg=14, hs=(14, 14, 10), tail=8); m.box('body', (-8, -25, -14), (16, 8, 14), F).box('body', (-10.5, -6, -14), (21, 10, 28), M('6a5846', 'tatter'))
    m.box('head', (-5, -13, -8), (10, 5, 8), F).box('head', (-12, -6, -3), (5, 9, 2), F).box('head', (7, -6, -3), (5, 9, 2), F)
    m.part('tent0', (0, 2, -10), (-12, 0, 0), 'head').box('tent0', (-3, 0, -3), (6, 9, 5), F); m.part('tent1', (0, 8, 0), (-10, 0, 0), 'tent0').box('tent1', (-2, 0, -2), (4, 10, 4), F)
    for s in (-1, 1): m.part(f'tusk{s}', (s * 5, 3, -9), (-35, s * -12, 0), 'head').box(f'tusk{s}', (-1.5, 0, -2), (3, 12, 3), M('e8e0c8', 'bone')); m.part(f'tuskb{s}', (0, 11, -1), (-60, 0, 0), f'tusk{s}').box(f'tuskb{s}', (-1, 0, -1), (2, 10, 2), M('c0f0ff', 'crystal'))
    for x, z, h in ((-4, -6, 7), (1, 0, 9), (-2, 7, 6), (4, 8, 5)): m.box('body', (x, -18 - h, z), (3, h, 3), ICEG)
    return m
def jade_guardian():
    J = M('30a068', 'crackstone', 'f0e060'); m = brute('jade_guardian', J, M('3ab070', 'stone', 'd8f080'), None, M('2a9058', 'stone'), hw=12)
    m.parts['head']['cubes'][0]['face'] = lambda px, w, h: [px(x, y, '103820') for x in range(1, 11) for y in (1, 3)] + [px(x, 2, 'f0ff90', True) for x in (2, 3, 8, 9)] + [px(x, 5, '103820') for x in range(2, 10)] + [px(x, 6, 'e8e0c0') for x in range(3, 9)]
    m.box('head', (-7, -12, -7), (14, 5, 9), GOLD).box('head', (-2, -17, -7), (4, 5, 3), G('50ff90')).box('head', (-9, -6, -4), (2, 6, 3), GOLD).box('head', (7, -6, -4), (2, 6, 3), GOLD).box('body', (-10, -23, -7), (20, 3, 13), GOLD); return m
def plumed_raptor():
    T, F = M('20907a', 'scale'), M('ff6040', 'membrane'); m = Model('plumed_raptor'); m.part('body', (0, 10, 0), (0, 0, 0)).box('body', (-3.5, -4, -6), (7, 8, 13), T).box('body', (-.5, -8, -5), (1, 4, 11), M('ff6040', 'fur'))
    m.part('neck', (0, 7, -5), (-25, 0, 0)).box('neck', (-2, -9, -2), (4, 10, 5), T); m.part('head', (0, -1, -8)).box('head', (-3, -4, -5), (6, 6, 7), T, face=eyes('ffe040', y=.25)).box('head', (-2, -2, -10), (4, 3, 5), T); m.part('jaw', (0, 1, -4), parent='head').box('jaw', (-1.5, 0, -6), (3, 1, 6), BONE)
    for i, r in enumerate((-60, -40, -20)): m.part(f'crest{i}', (0, -4, 1), (r, 0, 0), 'head').box(f'crest{i}', (-1, -8, 0), (2, 8, 1), M(('ff6040', 'ffd040', '40e0c0')[i], 'fur'))
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 4, 9, -4)).box(a, (-1, 0, -1), (2, 6, 2), T).box(a, (0, 0, 0), (1, 7, 6), F).box(a, (-1, 6, -2), (2, 1, 3), BONE)
    legs2(m, T, 12, 3, 3, 12, M('d8a030')); m.part('tail0', (0, 8, 6), (5, 0, 0)).box('tail0', (-2, -2, 0), (4, 4, 9), T); m.part('tail1', (0, 0, 8), (5, 0, 0), 'tail0').box('tail1', (-1, -1, 0), (2, 2, 8), T).box('tail1', (-4, -1, 4), (8, 1, 7), F); return m
def ronin():
    K = M('282838', 'cloth', 'e0304a'); m = humanoid('ronin', M('d8b090'), K, K, eyes('ff4060', size=1, brow='181018'), M('383848', 'cloth')); m.box('head', (-8, -9, -8), (16, 2, 16), M('c8a860', 'wrap')).box('head', (-5, -11, -5), (10, 2, 10), M('c8a860', 'wrap')).box('head', (-2, -13, -2), (4, 2, 4), M('c8a860', 'wrap')).box('head', (-4.5, -3, -4.5), (9, 4, 9), M('b02038', 'cloth'))
    m.box('body', (-5, 9, -3), (10, 2, 6), M('e0304a')).box('body', (-5, 11, -3), (10, 8, 6), K).box('body', (4, 8, -4), (1, 2, 16), M('181820', 'metal', 'e0304a')); m.part('cape', (3, -1, 4), (0, 0, -20)).box('cape', (-1, 0, 0), (3, 12, 1), M('e0304a', 'tatter')); pauldrons(m, M('a02838', 'chitin'), 5, -3)
    m.part('weapon', (-1, 9, 0), parent='right_arm').box('weapon', (-.5, -1, -2), (1, 2, 7), M('e0304a', 'wrap')).box('weapon', (-1, -1.5, -3), (2, 3, 1), GOLD).box('weapon', (-.5, -1, -21), (1, 2, 18), M('e8ecf4', 'metal')); return m
def yeti():
    F = M('e4ecf4', 'fur'); m = brute('yeti', F, F, eyes('3080ff', size=2, mouth='f8f8ff', brow='c0ccd8'), M('7090b8'), hw=9); m.box('head', (-6, -10, -5), (12, 6, 8), F).box('head', (-6, -4, -4), (2, 7, 6), F).box('head', (4, -4, -4), (2, 7, 6), F); horns(m, M('5080b0', 'bone'), x=5, y=-7, up=5)
    for a in ('right_arm', 'left_arm'): m.box(a, (-7 if a[0] == 'r' else 0, 20, -5), (7, 3, 9), M('7090b8'))
    m.box('body', (-3, -21, -7), (6, 8, 1), M('9ab0cc')); return m
def snapper_plant():
    m = Model('snapper_plant'); S = M('3a8a30', 'wood', '60b040'); R = M('d03050'); L = M('4a9a38', 'moss', '80d050')
    m.part('body', (0, 24, 0)).box('body', (-6, -4, -6), (12, 4, 12), M('5a4028', 'moss', '4a9a38')); m.part('n0', (0, -3, 0), (12, 0, 0), 'body').box('n0', (-2.5, -12, -2.5), (5, 12, 5), S); m.part('n1', (0, -11, 0), (-25, 0, 0), 'n0').box('n1', (-2, -10, -2), (4, 11, 4), S)
    m.part('head', (0, 3, -1)).box('head', (-9, -7, -14), (18, 6, 16), L).box('head', (-8, -1, -13), (16, 1, 14), R); m.part('jaw', (0, 1, 1), (24, 0, 0), 'head').box('jaw', (-9, 0, -14), (18, 5, 15), L).box('jaw', (-8, -1, -13), (16, 1, 13), R).box('jaw', (-1.5, -2, -16), (3, 1, 14), M('ff80a0'))
    for i in range(6): m.box('head', (-8.5 + i * 3, -1, -15), (1, 5, 1), BONE); m.box('jaw', (-7 + i * 3, -4, -14.5), (1, 5, 1), BONE)
    for x in (-6, 3): m.box('head', (x, -9, -8), (3, 2, 3), G('ffe040'))
    for i in range(5): a = i * 72; m.part(f'leaf{i}', (0, -2, 0), (0, a, 0), 'body').box(f'leaf{i}', (-3, 0, 4), (6, 1, 12), L)
    return m
def hoplite():
    B = M('c08838', 'gold', '8a5a20'); m = humanoid('hoplite', B, B, M('c8987a'), visor('fff0c0', .4), M('c8987a')); m.box('head', (-1, -14, -6), (2, 6, 13), M('c02828', 'fur')).box('head', (-1, -8, 5), (2, 8, 2), M('c02828', 'fur')); cape(m, M('b02020', 'tatter')); m.box('body', (-5, 10, -3), (10, 6, 6), M('8a3020', 'wrap'))
    for l in ('right_leg', 'left_leg'): m.box(l, (-2.5, 5, -2.5), (5, 6, 5), B)
    shield(m, B, M('c02828'), 9, 1); return weapon(m, 'spear', WOOD, IRON, L=20)
def satyr():
    F, S = M('6a4428', 'fur'), M('c89870'); m = humanoid('satyr', S, S, S, eyes('ffd040', size=1, mouth='6a3018', brow='5a3418'), F, aw=3); horns(m, M('d0b890', 'bone'), x=3, y=-7, up=5); m.box('head', (-3, -1, -5), (6, 5, 3), F).box('head', (-4.5, -9, -3), (9, 5, 8), F).box('body', (-5, 8, -3), (10, 6, 6), F)
    for l in ('right_leg', 'left_leg'): m.box(l, (-2.5, 0, -2.5), (5, 7, 6), F).box(l, (-2.5, 10, -3), (5, 2, 5), M('2a2020', 'stone'))
    m.part('weapon', (0, 9, -2), (0, 0, 0), 'right_arm')
    for i in range(5): m.box('weapon', (-1 + i * 1.5, -2, -2), (1, 9 - i, 1), GOLD)
    m.part('tail0', (0, 11, 2), (30, 0, 0)).box('tail0', (-1, 0, 0), (2, 2, 5), F); return m
def dryad():
    B = M('8a6a48', 'wood', '60b050'); L = M('5a9a48', 'moss', 'ffb0d0'); m = humanoid('dryad', M('b8c890'), B, B, eyes('ffb0e0', size=2, mouth='7a8a50'), thin=True); m.box('head', (-5, -10, -3), (10, 12, 8), L).box('head', (-4, -12, -4), (8, 3, 8), L)
    for i, (x, y) in enumerate(((-6, -12), (-2, -14), (3, -13), (5, -9))): m.box('head', (x, y, -5), (3, 3, 3), G('ffb0d8'))
    m.part('skirt', (0, 9, 0)).box('skirt', (-6, 0, -5), (12, 9, 10), M('5a9a48', 'tatter', 'ffb0d0')); horns(m, WOOD, x=3, y=-9, up=8); return weapon(m, 'staff', WOOD, G('ff90d0'), y=10, L=9)
def spartoi():
    m = humanoid('spartoi', BONE, RIBS, BONE, skull('ff3020'), thin=True); B = M('8a4a28', 'metal', 'd8a040'); m.box('head', (-4.5, -9, -4.5), (9, 5, 9), B).box('head', (-1, -14, -5), (2, 5, 11), M('a03020', 'fur')).box('body', (-5, 0, -3), (10, 6, 6), B).box('body', (-4, 11, -3), (8, 5, 6), M('7a2818', 'tatter'))
    shield(m, B, BONE, 6, 1, 1); return weapon(m, 'sword', B, M('d8d0b8', 'bone'), x=0, L=10)
def petrified():
    S = M('a4a49a', 'stone'); D = M('8a8a82', 'stone', '6a7a50'); m = humanoid('petrified', S, S, S, eyes('303030', size=2, tall=2, mouth='202020', dark='505050'), D); m.box('body', (-5, 9, -3), (10, 7, 6), M('b0b0a6', 'cloth')).box('body', (-5, -1, -3), (4, 12, 6), M('b0b0a6', 'cloth')).box('head', (-4.5, -9, -4.5), (9, 3, 9), D).box('body', (2, 4, -3), (3, 5, 1), M('60804a', 'moss')).box('left_leg', (-2.5, 8, -2.5), (5, 2, 5), M('60804a', 'moss'))
    m.parts['left_arm']['rot'] = [-60, 0, 0]; shield(m, D, None, 6); return weapon(m, 'sword', S, D, L=9)
# ---- nivel 2
def deep_diver():
    B = M('b07838', 'metal', '604020'); C = M('5a4a38', 'cloth'); m = humanoid('deep_diver', B, C, C, None); m.parts['head']['cubes'] = []; m.box('head', (-6, -11, -6), (12, 12, 12), B).box('head', (-4, -8, -7), (8, 7, 1), G('50e0ff'), face=lambda px, w, h: [px(x, y, '7a5028') for x in range(w) for y in range(h) if x in (0, w - 1, 3) or y in (0, h - 1, 3)])
    m.box('head', (-8, -7, -2), (2, 5, 5), B).box('head', (6, -7, -2), (2, 5, 5), B).box('head', (-2, -13, -2), (4, 2, 4), B).box('body', (-6, -1, -4), (12, 4, 8), B).box('body', (-3, 2, 2), (6, 9, 5), IRON).box('body', (-5, 9, -3), (10, 3, 6), M('404048', 'metal'))
    feet(m, M('404048', 'metal')); m.box('left_arm', (-1.5, 8, -2.5), (5, 5, 5), B); m.part('tent0', (0, -11, 5), (-50, 0, 0), 'head').box('tent0', (-1, -14, -1), (2, 14, 2), M('303038')); return weapon(m, 'spear', IRON, G('50e0ff'), L=17)
def storm_jelly():
    m = Model('storm_jelly'); J = M('7060d0', 'crystal'); m.part('body', (0, 6, 0)).box('body', (-9, -9, -9), (18, 8, 18), J).box('body', (-7, -12, -7), (14, 3, 14), J).box('body', (-10, -2, -10), (20, 3, 20), M('9080f0', 'tatter', '90f0ff')).box('body', (-4, -6, -4), (8, 7, 8), G('b0f8ff'))
    m.part('head', (0, 0, -9), parent='body').box('head', (-4, -6, -1), (8, 4, 1), J, face=eyes('e0ffff', size=2, y=.4))
    for i, (x, z, h) in enumerate(((-6, -6, 14), (5, -6, 16), (-6, 5, 17), (5, 5, 13), (0, 0, 20))): m.part(f'tent{i}', (x, 1, z), parent='body').box(f'tent{i}', (-1, 0, -1), (2, h, 2) if i < 4 else (3, h, 3), M('90a0ff', 'membrane') if i < 4 else J).box(f'tent{i}', (-1, h, -1), (2, 3, 2), G('90f0ff'))
    return m
def geode_beetle():
    m = arthro('geode_beetle', M('504868', 'stone', '8070a0'), M('3a3450', 'chitin'), eyes('f0a0ff', size=1), legs=6, ab=(16, 9, 14), th=(12, 7, 5), hd=(9, 6, 6), span=10, y=16, fang=True, abm=M('5a5070', 'crackstone', 'e090ff'))
    for x, z, h in ((-6, 2, 5), (-2, 1, 8), (3, 3, 7), (-4, 7, 9), (1, 8, 11), (5, 9, 6), (-1, 12, 6)): m.box('abdomen', (x, -5 - h, z), (3, h, 3), G('e090ff') if h > 6 else M('b070e0', 'crystal'))
    return m
def headsman():
    m = humanoid('headsman', M('30242a', 'cloth'), M('5a3a2a', 'skin'), M('c09078'), eyes('ff3030', size=1, y=.5), M('282020', 'cloth'), aw=5); m.box('head', (-4.5, -9, -4.5), (9, 5, 9), M('201818', 'cloth')).box('head', (-2, -14, -1), (4, 5, 4), M('201818', 'cloth')).box('body', (-6, -1, -4), (12, 11, 8), M('3a2828', 'cloth')).box('body', (-5, 10, -4), (10, 3, 8), M('6a4a2a')).box('body', (-1, 10, -5), (2, 2, 1), GOLD); pauldrons(m, DARK, 6, -4, IRON)
    for a in ('right_arm', 'left_arm'): m.box(a, (-4 if a[0] == 'r' else -1.5, 5, -3), (6, 4, 6), DARK)
    m.part('weapon', (-1, 10, 0), parent='right_arm').box('weapon', (-.5, -.5, -16), (1, 1, 26), WOOD).box('weapon', (-.5, -7, -17), (1, 15, 7), M('b0b8c0', 'metal')).box('weapon', (-.6, -8, -20), (1, 17, 3), M('e0e8f0', 'metal', 'c02020')); return m
def plague_medic():
    K = M('1c201c', 'cloth', '90d040'); m = wraith('plague_medic', K, M('d8d0b8', 'cloth'), eyes('b0ff50', size=2, y=.35), K); m.box('head', (-1.5, -5, -11), (3, 3, 7), M('d8d0b8', 'bone')).box('head', (-1, -3, -13), (2, 2, 3), M('b0a890', 'bone')).box('head', (-7, -10, -7), (14, 1, 14), K).box('head', (-4, -16, -4), (8, 6, 8), K).box('head', (-4.5, -12, -4.5), (9, 2, 9), M('90d040'))
    for x in (-3, 0, 2): m.box('body', (x, 6, -4), (2, 3, 1), G('90ff40'))
    weapon(m, 'staff', WOOD, G('90ff40'), y=11, L=7); m.box('body', (3, 5, -2), (4, 7, 5), M('5a3a20', 'cloth')); return m
def giant_leech():
    return serpent('giant_leech', M('502030', 'skin', '803048'), M('682838'), lambda px, w, h: [px(x, y, 'ffe0d0' if (x + y) % 2 else '300810') for x in range(w) for y in range(h) if (x - 4.5) ** 2 + (y - 3.5) ** 2 < 13] + [px(x, y, '180408') for x in (4, 5) for y in (3, 4)], hs=(10, 8, 6), w=11, segs=5, L=6, y=20, dw=1)
def gladiator():
    S, A = M('b07850'), M('a87840', 'gold', '603818'); m = humanoid('gladiator', A, S, S, visor('ff8040'), S, aw=5); m.box('head', (-1, -13, -5), (2, 5, 12), M('d03030', 'fur')).box('head', (-6, -6, -6), (12, 1, 11), A).box('body', (-4.5, 9, -2.5), (9, 3, 5), A).box('body', (-5, 12, -3), (10, 5, 6), M('8a2020', 'cloth')).box('left_arm', (-2, -4, -3), (6, 13, 6), A)
    for l in ('right_leg', 'left_leg'): m.box(l, (-2.5, 6, -2.5), (5, 5, 5), A)
    m.part('net', (2, 10, 0), parent='left_arm').box('net', (-2, 0, -4), (4, 8, 8), M('c8c0a0', 'tatter')); weapon(m, 'spear', WOOD, IRON, L=15); m.box('weapon', (-3, -.5, -20), (1, 1, 6), IRON).box('weapon', (2, -.5, -20), (1, 1, 6), IRON).box('weapon', (-3, -.5, -15), (6, 1, 1), IRON); return m
def porcelain_doll():
    P = M('f6eeea'); D = M('c04070', 'cloth', 'fff0f0'); m = Model('porcelain_doll'); m.part('head', (0, 8, 0)).box('head', (-5, -10, -5), (10, 10, 10), P, face=lambda px, w, h: [px(x, y, '2060c0' if y > 4 else '101020') for x in (2, 3, 6, 7) for y in (4, 5, 6)] + [px(1, 7, 'ff90a0'), px(8, 7, 'ff90a0'), px(4, 8, 'c02040'), px(5, 8, 'c02040')] + [px(7 - i // 2, i, '604050') for i in range(4)])
    m.box('head', (-6, -11, -4), (12, 13, 10), M('e8c060', 'fur')).box('head', (-6, -13, -2), (5, 4, 3), D).box('head', (1, -13, -2), (5, 4, 3), D).box('head', (-1, -12, -2), (2, 2, 3), GOLD)
    m.part('body', (0, 8, 0)).box('body', (-3, 0, -2), (6, 7, 4), D); m.part('skirt', (0, 6, 0), parent='body').box('skirt', (-5, 0, -4), (10, 4, 8), D).box('skirt', (-6, 3, -5), (12, 4, 10), D)
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 4, 9, 0)).box(a, (-1.5, -1, -1.5), (3, 3, 3), D).box(a, (-1, 2, -1), (2, 6, 2), P)
    weapon(m, 'sword', M('604050'), M('f0f0f8', 'metal'), x=0, y=7, L=7); return legs2(m, P, 17, 1.7, 2, 7, M('301020'))
def gargoyle():
    S = M('686c74', 'stone'); m = brute('gargoyle', S, M('5a5e66', 'stone'), eyes('ff8040', size=2, mouth='d0d0d0', brow='404448'), hw=8); m.parts['body']['pivot'] = [0, 14, 0]; horns(m, M('50545c', 'stone'), x=4, y=-6, up=6); wings(m, M('5a5e66', 'membrane'), S, 20, 18, z=5, y=-20)
    m.box('head', (-3, -2, -9), (6, 3, 3), S).box('head', (-7, -7, -3), (3, 4, 1), S).box('head', (4, -7, -3), (3, 4, 1), S)
    m.part('tail0', (0, 14, 3), (30, 0, 0)).box('tail0', (-1.5, -1.5, 0), (3, 3, 9), S); m.part('tail1', (0, 0, 8), (-30, 0, 0), 'tail0').box('tail1', (-1, -1, 0), (2, 2, 9), S).box('tail1', (-2, -1, 8), (4, 2, 4), S); return m
def chest_mimic():
    m = Model('chest_mimic'); W = M('8a5a28', 'wood', '6a4018'); m.part('body', (0, 24, 0)).box('body', (-7, -10, -7), (14, 10, 14), W).box('body', (-7.5, -3, -7.5), (15, 1, 15), DARK).box('body', (-6, -10.5, -6), (12, 1, 12), M('7a1020'))
    m.part('head', (0, 14, 7), (-28, 0, 0)).box('head', (-7, -5, -14), (14, 5, 14), W, face=eyes('ffe040', size=2, y=.4)).box('head', (-1, -2, -15), (2, 4, 1), GOLD)
    for i in range(5): m.box('head', (-6.5 + i * 3, 0, -14.5), (1, 3, 1), BONE); m.box('body', (-5 + i * 3 - 1, -13, -7), (1, 3, 1), BONE)
    m.part('jaw', (0, -11, 0), (6, 0, 0), 'body').box('jaw', (-2, 0, -14), (4, 1, 14), M('e03050')).box('jaw', (-1.5, 0, -20), (3, 1, 6), M('ff5070'))
    for i, (x, z) in enumerate(((-6, -6), (4, -6), (-6, 4), (4, 4))): m.part(f'leg{i}', (x + 1, 23, z + 1)).box(f'leg{i}', (-1.5, 0, -2.5), (3, 1, 4), M('7a1020'))
    m.box('body', (3, -12, 0), (3, 2, 3), GOLD).box('body', (-5, -12, 2), (3, 2, 3), GOLD); return m
def centaur():
    m = centaurb('centaur', M('8a5830', 'fur'), M('d0a080'), M('d0a080'), eyes('60a040', size=1, brow='4a2c18', mouth='804830'), M('4a2c18', 'fur')); m.box('torso', (-4.5, -13, -3.5), (3, 13, 6), M('6a4a28')).box('head', (-4.5, -7, -4.5), (9, 1, 9), M('60a040', 'moss'))
    m.part('weapon', (1, 10, 0), parent='left_arm').box('weapon', (-.5, -4, -2), (1, 8, 2), WOOD).box('weapon', (-.5, -10, 0), (1, 7, 1), WOOD).box('weapon', (-.5, 3, 0), (1, 7, 1), WOOD).box('weapon', (-.5, -9, 1), (1, 18, 1), M('f0f0f0')); m.box('torso', (2, -14, 2), (3, 10, 3), M('6a4a28')).box('torso', (2, -17, 2), (3, 3, 3), M('e0d0a0', 'fur')); return m
def empusa():
    m = humanoid('empusa', M('d8a8b0'), M('902840', 'cloth', 'ffb040'), M('d8a8b0'), eyes('ffb040', size=2, mouth='a01020'), M('d8a8b0'), aw=3); m.box('head', (-5, -10, -4), (10, 4, 9), G('ff7020')).box('head', (-5, -7, 1), (10, 12, 4), M('ff5020', 'tatter')).box('head', (-3, -14, -2), (2, 5, 3), G('ff9030')).box('head', (1, -13, 0), (2, 4, 3), G('ff9030'))
    m.parts['right_leg']['cubes'] = []; m.box('right_leg', (-2.5, 0, -2.5), (5, 12, 5), M('c88830', 'gold', '7a4a18')); m.box('left_leg', (-2.5, 8, -3), (5, 4, 6), M('4a3830', 'stone')); m.part('skirt', (0, 10, 0)).box('skirt', (-5, 0, -4), (10, 5, 8), M('902840', 'tatter', 'ffb040'))
    for a in ('right_arm', 'left_arm'): m.box(a, (-2, 10, -2), (1, 4, 1), DARK).box(a, (0, 10, -2), (1, 4, 1), DARK)
    wings(m, M('701830', 'membrane'), M('501020'), 12, 10); return m
def siren():
    T = M('40a0b0', 'scale'); m = Model('siren'); m.part('head', (0, 2, 0)).box('head', (-4, -8, -4), (8, 8, 8), M('e8d0d8'), face=eyes('60f0ff', size=2, mouth='ff80a0')).box('head', (-5, -9, -3), (10, 9, 8), M('ff90b8', 'fur')).box('head', (-5, 0, 1), (10, 10, 4), M('ff90b8', 'tatter')).box('head', (-6, -10, -4), (3, 3, 3), G('ffc0d8')).box('head', (-7, -4, -1), (2, 5, 3), M('40a0b0', 'membrane')).box('head', (5, -4, -1), (2, 5, 3), M('40a0b0', 'membrane'))
    m.part('body', (0, 2, 0)).box('body', (-4, 0, -2), (8, 9, 4), M('e8d0d8')).box('body', (-4.5, 2, -3), (9, 3, 6), M('ffc060', 'scale'))
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 5, 4, 0)).box(a, (-1.5, -2, -1.5), (3, 11, 3), M('e8d0d8')).box(a, (-.5, 3, 1), (1, 6, 4), M('40a0b0', 'membrane'))
    m.part('tail0', (0, 11, 0), (12, 0, 0)).box('tail0', (-4, -1, -2.5), (8, 7, 6), T); m.part('tail1', (0, 5, 0), (35, 0, 0), 'tail0').box('tail1', (-3, 0, -2), (6, 7, 5), T); m.part('tail2', (0, 6, 0), (35, 0, 0), 'tail1').box('tail2', (-2, 0, -1), (4, 6, 3), T).box('tail2', (-7, 5, 0), (14, 6, 1), M('70e0e0', 'membrane'))
    m.part('weapon', (0, 8, -2), parent='left_arm').box('weapon', (-3, -4, -1), (6, 6, 1), GOLD).box('weapon', (-4, -9, -1), (1, 6, 1), GOLD).box('weapon', (3, -9, -1), (1, 6, 1), GOLD).box('weapon', (-2, -9, -1), (1, 6, 1), M('ffffff')).box('weapon', (1, -9, -1), (1, 6, 1), M('ffffff')); return m
def stymphalian():
    B, I = M('b07030', 'metal', '6a4018'), M('d0d8e0', 'metal'); m = Model('stymphalian'); m.part('body', (0, 13, 0), (20, 0, 0)).box('body', (-3.5, -4, -5), (7, 8, 12), B).box('body', (-3, -6, 5), (6, 2, 9), I); m.part('head', (0, 9, -5)).box('head', (-2, -6, -3), (4, 7, 4), B, face=eyes('ff4030', gap=.01, y=.3)).box('head', (-1, -4, -10), (2, 3, 7), I).box('head', (-1, -10, -2), (1, 4, 4), M('c03028', 'fur'))
    for i in range(3): m.box('body', (-3 + i * 2.5, -5, 13), (1, 1, 6), I)
    legs2(m, M('8a5020', 'metal'), 16, 2, 1, 8, I); wings(m, B, B, 18, 5, z=-3, y=-4)
    for w, s in (('wing_r', -1), ('wing_l', 1)):
        for i in range(6): m.box(w, (s * (4 + i * 2.6) - .5, 5, 0), (2, 6 + i, 1), I)
    return m
# ---- nivel 3
def bone_wyvern():
    m = quad('bone_wyvern', RIBS, BONE, eyes('60ff80', size=2, y=.3), L=22, W=10, H=9, leg=10, hs=(8, 7, 9), snout=(6, 2, 7), tail=24, tailm=BONE, neck=8); m.part('neckc', (0, 8, -9), (35, 0, 0)).box('neckc', (-2, -12, -2), (4, 14, 4), BONE); horns(m, OLD, x=3, y=-4, up=7)
    for z in range(-9, 10, 4): m.box('body', (-1, -13, z), (2, 4, 2), OLD)
    m.box('body', (-3, -7, -8), (6, 5, 14), G('50ff70')); return wings(m, M('8a9a70', 'tatter'), BONE, 28, 20, z=-6, y=-8)
def blood_bat():
    m = Model('blood_bat'); F = M('3a1018', 'fur'); m.part('body', (0, 14, 0)).box('body', (-3, 0, -2), (6, 8, 5), F).box('body', (-2, 2, -3), (4, 4, 1), G('ff3040')); m.part('head', (0, 14, 0)).box('head', (-4, -6, -4), (8, 6, 7), F, face=eyes('ff4040', size=2, mouth='fff0f0')).box('head', (-5, -11, -1), (3, 6, 1), M('602030')).box('head', (2, -11, -1), (3, 6, 1), M('602030')).box('head', (-1, -3, -5), (2, 2, 1), M('804050')); return wings(m, M('701828', 'membrane'), F, 16, 12, z=1, y=0)
def crimson_mage():
    R = M('700818', 'cloth', 'ffb080'); m = wraith('crimson_mage', R, M('e8d0c8'), eyes('ff3040', size=2), R); m.box('body', (-5, -2, -4), (10, 3, 8), GOLD).box('head', (-6, -2, -5), (12, 5, 10), M('901020', 'cloth')); cape(m, M('500410', 'tatter'), 19, 12, 3); horns(m, M('301018', 'bone'), x=4, y=-9, up=6)
    m.part('weapon', (-1, 13, -2), parent='right_arm').box('weapon', (-3, -3, -5), (6, 6, 6), G('ff2040')); return orbiters(m, G('ff4060'), 5, 12, 4, (2, 5, 2))
def warped_stalker():
    W, S = M('0c6a68', 'wood', 'ff9838'), M('1a8a80', 'moss', '40ffd8'); m = Model('warped_stalker'); m.part('head', (0, -8, 0)).box('head', (-4, -7, -4), (8, 7, 8), W, face=eyes('ffb050', size=2, mouth='ffb050')).box('head', (-7, -10, -7), (14, 4, 14), S).box('head', (-5, -13, -5), (10, 3, 10), S)
    m.part('body', (0, -8, 0)).box('body', (-3.5, 0, -2), (7, 13, 4), W).box('body', (-4, 3, -3), (8, 3, 6), S)
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 5, -6, 0)).box(a, (-1, -1, -1), (2, 20, 2), W).box(a, (-2, 17, -2), (4, 5, 4), G('ff9838'))
    legs2(m, W, 5, 2, 2, 19); m.part('tent0', (-5, -7, -5), parent='head').box('tent0', (0, 0, 0), (1, 9, 1), M('ff9838', 'wood')); m.part('tent1', (5, -7, 4), parent='head').box('tent1', (0, 0, 0), (1, 11, 1), M('ff9838', 'wood')); return m
def basalt_giant():
    K = M('404048', 'lava', 'ff7020'); m = brute('basalt_giant', K, M('34343c', 'stone', 'ff7020'), eyes('ffa040', size=2, mouth='ff8030'), hw=8)
    for i, (x, h, z) in enumerate(((-9, 9, -3), (-6, 13, 0), (-3, 8, 2), (2, 10, 2), (5, 14, -1), (8, 7, -4))): m.box('body', (x, -22 - h, z), (3, h, 4), M('4a4a54', 'stone'))
    m.box('body', (-3, -19, -7), (6, 7, 1), G('ff7020')); 
    for a, x in (('right_arm', -8), ('left_arm', 0)): m.box(a, (x, 14, -5), (8, 8, 10), K)
    return m
def gilded_brute():
    P = M('d89080'); m = brute('gilded_brute', M('8a4030', 'cloth', 'e8b830'), P, eyes('ffffff', size=2, mouth='f0e8d0'), P, hw=11); m.box('head', (-3, -3, -8), (6, 4, 2), M('e8a090')).box('head', (-5, 0, -8), (1, 4, 1), BONE).box('head', (4, 0, -8), (1, 4, 1), BONE).box('head', (-9, -7, -3), (4, 7, 2), P).box('head', (5, -7, -3), (4, 7, 2), P).box('head', (-6, -10, -7), (12, 4, 9), GOLD).box('body', (-10, -24, -7), (20, 9, 13), GOLD).box('body', (-7, -2, -5), (14, 5, 10), GOLD)
    for a, x in (('right_arm', -7.5), ('left_arm', -1.5)): m.box(a, (x, 8, -4.5), (9, 5, 9), GOLD)
    return weapon(m, 'hammer', DARK, GOLD, x=-3, y=18, L=14)
def fire_djinn():
    R = M('e04010', 'skin'); m = Model('fire_djinn'); m.part('head', (0, -4, 0)).box('head', (-4, -8, -4), (8, 8, 8), R, face=eyes('fff080', size=2, mouth='ffe080', brow='601008')).box('head', (-5, -12, -5), (10, 5, 10), M('f0d060', 'wrap')).box('head', (-1, -11, -6), (2, 3, 1), G('40ffff')).box('head', (-2, 0, -5), (4, 5, 2), G('ff8020'))
    m.part('body', (0, -4, 0)).box('body', (-6, 0, -3), (12, 10, 6), R).box('body', (-6.5, -1, -3.5), (4, 9, 7), M('6020a0', 'cloth', 'f0d060')).box('body', (2.5, -1, -3.5), (4, 9, 7), M('6020a0', 'cloth', 'f0d060')).box('body', (-5, 9, -3.5), (10, 3, 7), GOLD)
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 8, -2, 0)).box(a, (-2.5, -2, -2.5), (5, 13, 5), R).box(a, (-3, 6, -3), (6, 3, 6), GOLD)
    m.part('skirt', (0, 8, 0)).box('skirt', (-4, 0, -3), (8, 6, 6), G('ff7020')); m.part('skirt2', (0, 5, 0), (15, 0, 0), 'skirt').box('skirt2', (-3, 0, -2), (6, 6, 4), G('ff9030')); m.part('tail0', (0, 6, 0), (20, 0, 0), 'skirt2').box('tail0', (-1.5, 0, -1), (3, 5, 2), G('ffd040')); return orbiters(m, G('ffb030'), 4, 13, 2, (3, 3, 3))
def lava_serpent():
    m = serpent('lava_serpent', LAVA, M('502018', 'lava', 'ffb030'), eyes('ffe060', size=2, y=.3), hs=(11, 8, 12), w=11, segs=6, L=8, y=17, fin=G('ff7a18'), jaw=M('2c1410', 'lava', 'ff7a18')); horns(m, M('201418'), x=4, y=-4, up=7)
    for i in range(4): m.box('head', (-4.5 + i * 2.7, 3, -12), (1, 3, 1), BONE)
    return m
def gate_sentry():
    A = M('201840', 'rune', '70a0ff'); m = humanoid('gate_sentry', A, A, A, None); m.parts['head']['cubes'] = []; m.box('head', (-4, -10, -4), (8, 10, 8), A, face=lambda px, w, h: [px(x, y, 'a0c8ff', True) for x in (3, 4) for y in range(2, 9)] + [px(x, 4, 'a0c8ff', True) for x in range(1, 7)]).box('head', (-6, -14, -1), (2, 12, 2), A).box('head', (4, -14, -1), (2, 12, 2), A).box('head', (-6, -16, -1), (12, 2, 2), A)
    pauldrons(m, M('302860', 'metal', '70a0ff'), 7, -5, G('70a0ff')); cape(m, M('201040', 'tatter'), 22, 12); m.box('body', (-2, 3, -3), (4, 4, 1), G('90b8ff')); return weapon(m, 'spear', DARK, G('70a0ff'), L=20)
# ---- nivel 4
def faceless():
    S = M('dcd4e0'); m = Model('faceless'); m.part('head', (0, -6, 0)).box('head', (-4, -10, -4), (8, 10, 8), S); m.part('body', (0, -6, 0)).box('body', (-4, 0, -2), (8, 12, 4), M('503060', 'cloth', 'e0b0ff')); m.part('skirt', (0, 12, 0), parent='body').box('skirt', (-5, 0, -3), (10, 14, 7), M('503060', 'tatter', 'e0b0ff'))
    for a, s in (('right_arm', -1), ('left_arm', 1)):
        m.part(a, (s * 5, -4, 0)).box(a, (-1.5, -1, -1.5), (3, 17, 3), M('503060', 'cloth')).box(a, (-2, 15, -2), (4, 3, 4), S)
        for i in range(3): m.box(a, (-2 + i * 1.5, 18, -2), (1, 6, 1), S)
    legs2(m, M('302040'), 10, 2, 3, 14); m.part('orbit', (0, -8, 0))
    for i in range(4): a = i * 1.571; m.part(f'shard{i}', (round(12 * math.cos(a), 1), 0, round(12 * math.sin(a), 1)), (0, 90 - i * 90, 0), 'orbit').box(f'shard{i}', (-3, -4, 0), (6, 8, 1), M('f8f0f8'), face=(eyes('201020', size=1, mouth='a04060'), eyes('201020', size=2), eyes('4060a0', size=1, tall=2, mouth='201020'), eyes('a02040', size=1, mouth='f0f0f0'))[i])
    return m
def _chess(n, base, ac): return Model(n), M(base, 'stone'), G(ac)
def chess_pawn():
    m, B, E = _chess('chess_pawn', '24242e', 'ffffff'); W = M('e8e8e8', 'stone'); m.part('body', (0, 24, 0)).box('body', (-7, -3, -7), (14, 3, 14), B).box('body', (-5, -6, -5), (10, 3, 10), W).box('body', (-3.5, -17, -3.5), (7, 11, 7), B).box('body', (-6, -19, -6), (12, 2, 12), W)
    m.part('head', (0, 5, 0)).box('head', (-5, -9, -5), (10, 9, 10), B, face=eyes('ffffff', size=2, y=.4)).box('head', (-3, -11, -3), (6, 2, 6), B)
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 6, 9, 0)).box(a, (-1.5, -1, -1.5), (3, 9, 3), B)
    shield(m, W, B, 5, 1, 2); return weapon(m, 'spear', B, W, x=0, y=8, L=13)
def chess_knight():
    m, B, E = _chess('chess_knight', '1c1c26', 'd0b050'); K = M('2c2c3a', 'stone'); m.part('body', (0, 24, 0)).box('body', (-10, -4, -10), (20, 4, 20), B).box('body', (-8, -7, -8), (16, 3, 16), GOLD).box('body', (-6, -14, -6), (12, 7, 12), B)
    m.part('neckc', (0, 11, 2), (12, 0, 0)).box('neckc', (-5, -15, -5), (10, 17, 11), K).box('neckc', (-1.5, -19, 4), (3, 20, 4), GOLD); m.part('head', (0, -4, -2)).box('head', (-4.5, -6, -7), (9, 9, 10), K, face=eyes('ffd060', size=1, tall=2, y=.2)).box('head', (-3.5, -3, -14), (7, 6, 8), B).box('head', (-4, -11, 0), (3, 5, 3), K).box('head', (1, -11, 0), (3, 5, 3), K).box('head', (-5, -4, -9), (10, 1, 12), GOLD); m.part('jaw', (0, 3, -6), (10, 0, 0), 'head').box('jaw', (-3, 0, -7), (6, 2, 8), K); return m
def sculk_howler():
    S = M('083840', 'void', '30f0f0'); m = brute('sculk_howler', S, M('0c4a54', 'void', '30f0f0'), None, S, hw=12); m.parts['head']['cubes'][0]['face'] = lambda px, w, h: [px(x, y, '021014') for x in range(2, 10) for y in range(2, 8)] + [px(x, y, '40ffff', True) for x in range(4, 8) for y in range(4, 7)] + [px(x, y, 'd8f0e8') for x in range(2, 10, 2) for y in (2, 7)]
    for s, a in ((-1, -30), (1, 30)): m.part(f'ear{s}', (s * 6, -6, -3), (0, 0, a), 'head').box(f'ear{s}', (-4, -11, 0), (8, 12, 1), M('d8e0d0', 'bone', '30f0f0')); 
    m.box('body', (-4, -20, -7), (8, 9, 1), G('30f0f0'))
    for i in range(4): m.box('body', (-8 + i * 4.6, -25, 0), (2, 5, 2), M('d8e0d0', 'bone'))
    return m
def paradox():
    P = M('6a5a90', 'void', 'ffe8b0'); m = wraith('paradox', M('4a4070', 'cloth', 'ffe8b0'), P, None, M('4a4070', 'cloth', 'ffe8b0'), G('ffe8b0')); m.parts['head']['cubes'][0]['face'] = lambda px, w, h: [px(x, y, 'fff0d0', True) for x in range(8) for y in range(8) if 8 < (x - 3.5) ** 2 + (y - 3.5) ** 2 < 15] + [px(3, 3, 'ff8040', True), px(3, 2, 'ff8040', True), px(4, 3, 'ff8040', True), px(5, 4, 'ff8040', True)]
    m.part('ghost', (9, 1, 8), (0, 20, 0)).box('ghost', (-3, -7, -3), (6, 6, 6), M('a898d0', 'membrane')).box('ghost', (-3, 0, -2), (6, 16, 4), M('a898d0', 'tatter')); m.part('ghostb', (-9, 1, 8), (0, -20, 0)).box('ghostb', (-3, -7, -3), (6, 6, 6), M('a898d0', 'membrane')).box('ghostb', (-3, 0, -2), (6, 16, 4), M('a898d0', 'tatter')); m.part('orbit', (0, 6, 0), (15, 0, 0))
    for i in range(6): a = i * math.pi / 3; m.part(f'shard{i}', (round(13 * math.cos(a), 1), 0, round(13 * math.sin(a), 1)), parent='orbit').box(f'shard{i}', (-1.5, -1.5, -.5), (3, 3, 1), GOLD)
    return m
def sun_fragment():
    m = Model('sun_fragment'); m.part('head', (0, 12, 0)).box('head', (-7, -7, -7), (14, 14, 14), Mat('ffb020', 'lava', 'fff0a0', glow=True), face=eyes('ffffff', size=2, tall=3, y=.35, dark='c04000', mouth='ffffff')).box('head', (-5, -5, -8), (10, 10, 16), Mat('ffc840', 'crystal', glow=True), inflate=-.4).box('head', (-8, -5, -5), (16, 10, 10), Mat('ffc840', 'crystal', glow=True), inflate=-.4); m.parts['head']['cubes'].pop(1); m.box('head', (-5, -8, -5), (10, 16, 10), G('ffc840'))
    for i in range(8): m.part(f'ray{i}', (0, 0, 3), (0, 0, i * 45), 'head').box(f'ray{i}', (-1.5, -17 if i % 2 else -14, 0), (3, 7, 1), G('fff0a0' if i % 2 else 'ff9020'))
    return orbiters(m, G('ff8020'), 5, 16, 12, (2, 2, 2))
def architect_drone():
    W, B = M('f0f4ff', 'metal', '3060e0'), G('60a0ff'); m = Model('architect_drone'); m.part('head', (0, 10, 0)).box('head', (-5, -5, -5), (10, 10, 10), W, face=lambda px, w, h: [px(x, y, '3060e0') for x in range(2, 8) for y in range(2, 8) if x in (2, 7) or y in (2, 7)] + [px(x, y, '80c0ff', True) for x in (4, 5) for y in (4, 5)]).box('head', (-6, -1, -6), (12, 2, 12), M('3060e0', 'metal')).box('head', (-1, -9, -1), (2, 4, 2), B)
    for i, (x, z) in enumerate(((-6, 0), (6, 0), (0, 6))): m.part(f'tent{i}', (x, 4, z), (0, 0, x * -3), 'head').box(f'tent{i}', (-1, 0, -1), (2, 12, 2), W).box(f'tent{i}', (-.5, 12, -.5), (1, 5, 1), B)
    m.part('orbit', (0, 10, 0), (0, 0, 20))
    for i in range(4): a = i * 1.571; m.part(f'shard{i}', (round(12 * math.cos(a), 1), 0, round(12 * math.sin(a), 1)), (0, i * 90, 0), 'orbit').box(f'shard{i}', (-.5, -1, -6), (1, 2, 12), M('3060e0', 'metal'))
    return m
COMMON = [v for k, v in list(globals().items()) if callable(v) and k in __import__('ruins').CID]
