"""Las 56 criaturas comunes de la expansion. Un modelo propio por criatura."""
import math
from modelkit import Model, Mat
from mobs_models import (eyes, skull, multi, visor, emblem, humanoid as humanoid_, brute, quad, arthro, wraith, horns, pauldrons, crown, cape, weapon, orbiters,
                         BONE, RIBS, OLD, IRON, DARK, GOLD, WOOD, ICE, ICEG, LAVA, VOID, VOIDG, SOULG)
def G(c): return Mat(c, 'crystal', glow=True)
def M(c, s='skin', a=None): return Mat(c, s, a)
def humanoid(n, skin, body, limb, face, legs=None, thin=False, aw=4):
    """Humanoide con pecho, cintura, cadera y puntera: rompe el tronco de una sola caja."""
    m = humanoid_(n, skin, body, limb, face, legs, thin, aw); m.parts['body']['cubes'] = []; w = 2 if thin else 4
    m.box('body', (-4, 0, -2), (8, 6, 4), body, .25).box('body', (-3.5, 6, -1.5), (7, 4, 3), body).box('body', (-4, 9, -2), (8, 3, 4), legs or limb, .1)
    for l in ('right_leg', 'left_leg'): m.box(l, (-w / 2, 10, -w / 2 - 1.6), (w, 2, 2), legs or limb, .15)
    return m
def wings(m, mat, bone, w=16, h=14, z=2, y=2, part='body', tip=None):
    """Alas en dos tramos (wing_r2/wing_l2) con dedos oseos: se pliegan y tienen contorno."""
    a = w // 2; b_ = w - a
    for s, nm in ((-1, 'wing_r'), (1, 'wing_l')):
        X = lambda x, k: x if s > 0 else -x - k
        m.part(nm, (s * 2, y, z), (0, s * -20, s * -14), part).box(nm, (X(0, a), -1, 0), (a, 2, 2), bone).box(nm, (X(0, a), 1, .5), (a, h, 1), mat)
        m.part(nm + '2', (s * a, 0, 0), (0, s * -18, s * 26), nm).box(nm + '2', (X(-.5, b_), -1, 0), (b_, 2, 1), bone).box(nm + '2', (X(0, b_), 1, .4), (b_, max(3, h * 4 // 5), 1), mat).box(nm + '2', (X(b_ - 1, 3), -2, 0), (3, 1, 1), bone)
        m.box(nm + '2', (X(0, 1), 0, -.3), (1, h * 4 // 5 + 2, 1), bone).box(nm + '2', (X(b_ // 2, 1), 0, -.3), (1, h * 3 // 5, 1), bone)
        if tip: m.box(nm + '2', (X(b_ // 2 - 1, 4), 3, -.4), (4, 4, 1), tip)
    return m
def joints(m, elbow=4, knee=6, bend=-14):
    """Parte brazos y piernas por codo y rodilla (right_forearm, left_shin...) y recoloca lo que cuelga de la mano."""
    for lim, low, at, rot in (('right_arm', 'right_forearm', elbow, bend), ('left_arm', 'left_forearm', elbow, bend * .7), ('right_leg', 'right_shin', knee, 0), ('left_leg', 'left_shin', knee, 0)):
        P = m.parts.get(lim)
        if not P or not P['cubes'] or at is None: continue
        c = P['cubes'][0]; cx = c['o'][0] + c['s'][0] / 2; up, dn = [], []
        for q in P['cubes']:
            (x, y, z), (w, h, d) = q['o'], q['s']; k = int(round(at - y)); f = lambda o, s_: dict(q, o=o, s=s_)
            if k >= h or q['face'] and k > h / 2: up.append(q)
            elif k <= 0 or q['face']: dn.append(f((x - cx, y - at, z), (w, h, d)))
            else: up.append(f((x, y, z), (w, k, d))); dn.append(f((x - cx, y + k - at, z), (w, h - k, d)))
        if not dn: continue
        P['cubes'] = up; m.parts[low] = dict(name=low, parent=lim, pivot=[cx, at, 0], rot=[rot, 0, 0], cubes=dn); m.order.insert(m.order.index(lim) + 1, low)
        for r in m.parts.values():
            if r['parent'] == lim and r['name'] != low and r['pivot'][1] >= at - 1: r['parent'] = low; r['pivot'] = [r['pivot'][0] - cx, r['pivot'][1] - at, r['pivot'][2]]
    return m
def drops(m, part, pts, mat, w=1):
    """Colgantes: (x, y, z, largo)."""
    for x, y, z, h in pts: m.box(part, (x, y, z), (w, h, w), mat)
    return m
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
    C, E, L_ = M('a8d8ec', 'crystal'), M('3a6a98', 'metal', 'd0f4ff'), M('6aa8d0', 'crystal'); m = humanoid('glass_knight', L_, C, L_, visor('ffffff'), E); pauldrons(m, E, 6, -4, G('d8f8ff')); m.box('body', (-2, 3, -3), (4, 5, 1), G('e0ffff')).box('head', (-1, -14, -5), (2, 6, 10), G('d0f4ff')).box('head', (-5, -9, -5), (10, 3, 10), E).box('head', (-5, -3, -5), (3, 4, 6), E).box('head', (2, -3, -5), (3, 4, 6), E).box('body', (-5, 10, -3), (10, 3, 6), E).box('body', (-5, 13, -2.6), (4, 5, 5), C).box('body', (1, 13, -2.6), (4, 5, 5), C); [m.part(f'spk{k}', (x, 1, 3), (-40, 0, r), 'body').box(f'spk{k}', (-1, -h, -1), (2, h, 2), G('b8f0ff')) for k, (x, r, h) in enumerate(((-3, -34, 9), (0, -6, 13), (3, 26, 7)))]
    shield(m, M('d8f4fc', 'crystal'), G('ffffff'), 8); return weapon(m, 'sword', C, G('e0ffff'), L=15)
def ink_ghoul():
    """Un folio en blanco por cara, la tinta que lo escribia por cuerpo y la pluma clavada en la espalda."""
    I, D, PG = M('20203a', 'skin', '5a5ad0'), M('12121e', 'tatter', '4040a0'), M('ece4d0'); GL = G('7a70ff')
    def f(px, w, h):
        for x, y in ((1, 3), (2, 3), (1, 4), (2, 4), (5, 3), (6, 3), (5, 4), (6, 4), (1, 5), (1, 6), (6, 5), (6, 6), (6, 7), (3, 6), (4, 6), (3, 7)): px(x, y, '14142a')
        px(2, 3, 'a090ff', True); px(5, 3, 'a090ff', True)
        for x in range(1, 7): px(x, 1, 'a8a090' if x % 3 else 'ece4d0')
    m = humanoid('ink_ghoul', I, D, I, None, thin=False, aw=3); m.parts['head']['cubes'] = []; m.box('head', (-4, -8, -3), (8, 8, 7), I).box('head', (-4, -8.5, -4.2), (8, 9, 1), PG, face=f).box('head', (-5, -10, -3), (10, 3, 8), M('12121e')).box('head', (3, -6, -3), (2, 9, 3), I).box('head', (-5, -6, 0), (2, 6, 3), I)
    m.box('body', (-5, -1, -3), (10, 4, 6), I); drops(m, 'body', ((-4, 6, -3, 5), (1, 4, -3, 7), (3, 6, 2, 4), (-2, 8, 2, 5)), I, 2)
    m.part('skirt', (0, 11, 0)).box('skirt', (-5, 0, -4), (10, 9, 8), D).box('skirt', (-7, 11.5, -6), (14, 1, 12), I); m.part('quill', (3, 3, 3), (-38, 0, 32)).box('quill', (-.5, -3, 0), (1, 6, 1), M('d8c890', 'bone')).box('quill', (-2, -19, 0), (4, 16, 1), M('f4f0ff', 'fur', '5a5ad0'))
    for a in ('right_arm', 'left_arm'): m.box(a, (-3.5 if a[0] == 'r' else -1.5, 7, -2.5), (5, 6, 5), I); drops(m, a, ((-3, 13, -2, 4), (-1, 13, -2, 5), (1, 13, -1, 3)) if a[0] == 'r' else ((-1, 13, -2, 5), (1, 13, -2, 4), (2.5, 13, -1, 3)), GL)
    m.part('orbit', (0, 5, 0)); [m.part(f'shard{k}', (13 * math.cos(k * 1.571), (k * 5) % 7 - 3, 13 * math.sin(k * 1.571)), (20, k * 70, 15), 'orbit').box(f'shard{k}', (-2, -3, 0), (4, 6, 1), PG, face=lambda px, w, h: [px(x, y, '2a2a50') for y in (1, 3) for x in range(w - 1)]) for k in range(4)]; return m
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
    """Patas de cabra de verdad, flauta doble, odre al hombro y corona de vid."""
    F, S, H = M('6a4428', 'fur'), M('c89870'), M('2a2020', 'stone'); m = humanoid('satyr', S, S, S, eyes('ffd040', size=1, mouth='6a3018', brow='5a3418'), F, aw=3)
    m.box('head', (-3, -1, -5), (6, 5, 3), F).box('head', (-1.5, 4, -4.5), (3, 3, 2), F).box('head', (-4.5, -9, -3), (9, 5, 8), F).box('head', (-1, -4, -5.5), (2, 3, 2), S).box('head', (-7, -6, -1), (3, 2, 1), S).box('head', (4, -6, -1), (3, 2, 1), S).box('head', (-5, -8.5, -4.6), (10, 2, 3), M('4a8a30', 'moss', '9040a0')); drops(m, 'head', ((-5, -6.5, -4, 3), (4, -6.5, -4, 2)), M('8030a0'), 2)
    horns(m, M('d0b890', 'bone'), x=3, y=-7, up=8, w=3); m.box('body', (-4.5, 8, -3), (9, 5, 6), F).box('body', (-5, 0, -2.6), (3, 11, 5), M('7a3a78', 'cloth', 'f0d060'))
    m.part('skin', (4, 6, 2), (0, 0, -18), 'body').box('skin', (-1, 0, -1), (4, 7, 4), M('8a5030', 'skin')).box('skin', (0, -2, 0), (2, 2, 2), M('d8a030', 'gold'))
    for l in ('right_leg', 'left_leg'): m.parts[l]['cubes'] = []; m.box(l, (-2.5, -1, -3), (5, 7, 6), F).box(l, (-1.5, 6, 0), (3, 4, 3), F).box(l, (-1.5, 9, -1.5), (3, 2, 4), F).box(l, (-2, 10, -3), (4, 2, 4), H)
    m.part('weapon', (0, 9, -2), (0, 0, 0), 'right_arm')
    for i in range(6): m.box('weapon', (-2 + i * 1.2, -3, -2), (1, 10 - i, 1), GOLD if i % 2 else M('d8b070', 'wood'))
    m.box('weapon', (-2.5, -1, -2.6), (8, 1, 2), M('8a2020', 'cloth')); m.part('tail0', (0, 10, 3), (50, 0, 0)).box('tail0', (-1, 0, 0), (2, 2, 4), F).box('tail0', (-1.5, -.5, 3), (3, 3, 4), M('8a5c38', 'fur')); return m
def dryad():
    B = M('8a6a48', 'wood', '60b050'); L = M('5a9a48', 'moss', 'ffb0d0'); m = humanoid('dryad', M('b8c890'), B, B, eyes('ffb0e0', size=2, mouth='7a8a50'), thin=True); m.box('head', (-5, -10, -3), (10, 12, 8), L).box('head', (-4, -12, -4), (8, 3, 8), L)
    for i, (x, y) in enumerate(((-6, -12), (-2, -14), (3, -13), (5, -9))): m.box('head', (x, y, -5), (3, 3, 3), G('ffb0d8'))
    m.part('skirt', (0, 9, 0)).box('skirt', (-6, 0, -5), (12, 9, 10), M('5a9a48', 'tatter', 'ffb0d0')); horns(m, WOOD, x=3, y=-9, up=8); return weapon(m, 'staff', WOOD, G('ff90d0'), y=10, L=9)
def spartoi():
    m = humanoid('spartoi', BONE, RIBS, BONE, skull('ff3020'), thin=True); B = M('8a4a28', 'metal', 'd8a040'); m.box('head', (-4.5, -9, -4.5), (9, 5, 9), B).box('head', (-1, -14, -5), (2, 5, 11), M('a03020', 'fur')).box('body', (-5, 0, -3), (10, 6, 6), B).box('body', (-4, 11, -3), (8, 5, 6), M('7a2818', 'tatter'))
    shield(m, B, BONE, 6, 1, 1); return weapon(m, 'sword', B, M('d8d0b8', 'bone'), x=0, L=10)
def petrified():
    """Quedo en piedra a medio cubrirse: capa volada, grietas con brillo venenoso y un brazo partido."""
    S, D, C = M('a4a49a', 'crackstone', '90c040'), M('84847c', 'stone', '6a7a50'), M('b4b4aa', 'cloth', '8a8a80')
    def f(px, w, h):
        for x, y in ((1, 3), (2, 3), (5, 3), (6, 3), (1, 4), (2, 4), (5, 4), (6, 4), (3, 6), (4, 6), (3, 7), (4, 7), (2, 6), (5, 6)): px(x, y, '1c1e1a')
        px(2, 4, 'b8ff50', True); px(5, 4, 'b8ff50', True); px(6, 1, '1c1e1a'); px(5, 2, '1c1e1a')
    m = humanoid('petrified', M('b0b0a6', 'stone'), C, S, f, D); m.box('head', (-4.5, -9.5, -4.5), (9, 4, 9), D).box('head', (-1, -13, -5), (2, 5, 8), D).box('head', (-5, -6, -4.5), (2, 6, 5), D).box('body', (-4.5, 9, -3), (9, 6, 6), C).box('body', (-5, -1.5, -3), (5, 5, 6), D)
    m.box('body', (2, 4, -2.8), (3, 5, 1), M('60804a', 'moss')).box('left_leg', (-2.5, 8, -2.5), (5, 2, 5), M('60804a', 'moss')); m.part('cape', (0, 0, 2), (38, 14, 0)).box('cape', (-5, 0, 0), (10, 8, 1), C).box('cape', (-4, 8, 0), (8, 6, 1), M('9a9a90', 'tatter'))
    P = m.parts['right_arm']; P['cubes'] = P['cubes'][:1]; P['rot'] = [0, 0, 8]; m.box('right_arm', (-3.5, -3, -2.5), (5, 5, 5), D); m.parts['left_arm']['rot'] = [-42, 20, -14]; shield(m, D, G('90d040'), 7); [m.box('body', (x, -4, z), (1, 3, 1), D) for x, z in ((-3, 1), (-1, 2))]
    weapon(m, 'sword', S, D, L=7); m.box('weapon', (-.5, -.5, -15), (1, 1, 2), D); m.part('snake', (-3.5, -6, -4.5), (0, 0, 0), 'head').box('snake', (0, 0, -1), (1, 1, 3), M('60a040', 'scale')); return m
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
    """Ventosa abierta con tres coronas de dientes y bolsas de sangre a la vista."""
    A, B, GB = M('4a1c34', 'skin', '803048'), M('7a2c46', 'skin'), G('ff3048'); f = lambda px, w, h: [px(x, y, 'ffe8d8' if (x + y) % 2 and r > 6 or 5 < r <= 6 and x % 2 else '5a0c20' if r > 7 else '180408') for x in range(w) for y in range(h) for r in (((x - 5.5) ** 2 + (y - 4.5) ** 2) / 2.2,) if r < 14]
    m = serpent('giant_leech', A, B, f, hs=(12, 10, 5), w=11, segs=6, L=6, y=18, dw=1); m.box('head', (-7, -7, -7), (14, 3, 3), B).box('head', (-7, 2, -7), (14, 3, 3), B).box('head', (-7, -4, -7), (3, 6, 3), B).box('head', (4, -4, -7), (3, 6, 3), B)
    for x, y in ((-5, -5), (4, -5), (-5, 2), (4, 2), (-1, -5), (0, 2)): m.box('head', (x, y, -8), (1, 2, 2), BONE)
    for i in range(6): q = max(2, 11 - i); m.box(f'seg{i}', (-q / 2 - .5, -q / 2 + (11 - q) * .12 - .5, 2), (q + 1, q + 1, 2), B); i < 5 and m.box(f'seg{i}', (-q / 2 + 1 + i % 2 * 2, -q / 2 - 2, 3), (3, 3, 3), GB)
    m.box('seg5', (-4, 1, 5), (8, 2, 5), B); [m.box('head', (x, -9, -3 + abs(x) // 3), (1, 3, 1), GB) for x in (-4, -1, 2, 4)]; return m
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
    S = M('747a86', 'stone'); m = brute('gargoyle', S, M('585e6c', 'crackstone', 'ff8040'), eyes('ff8040', size=2, mouth='d0d0d0', brow='404448'), hw=8); m.parts['body']['pivot'] = [0, 14, 0]; horns(m, M('50545c', 'stone'), x=4, y=-6, up=6); wings(m, M('5a5e66', 'membrane'), S, 20, 18, z=5, y=-20)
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
    m = centaurb('centaur', M('7a4a28', 'fur'), M('d0a080'), M('d0a080'), eyes('60a040', size=1, brow='4a2c18', mouth='804830'), M('4a2c18', 'fur')); m.box('torso', (-4.5, -13, -3.5), (3, 13, 6), M('6a4a28')).box('head', (-4.5, -7, -4.5), (9, 1, 9), M('60a040', 'moss'))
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
        for i in range(3): m.box(w, (s * (2.5 + i * 2.6) - 1, 5, .2), (2, 5 + i, 1), I); m.box(w + '2', (s * (2 + i * 2.8) - 1, 4, .2), (2, 9 - i, 1), I)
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

# ---- segundo pase de diseño: rostro, asimetria, utiles y brillo de cada criatura
SPEC = {}
def detail(**kw):
    def d(f): SPEC[f.__name__[2:]] = (f, kw); return f
    return d
H_, W_, B_, NO = dict(elbow=4, knee=6), dict(elbow=4, knee=None), dict(elbow=10, knee=7), dict(elbow=None, knee=None)
@detail(**NO)
def d_lantern_moth(m):
    F = M('f0dcb0', 'fur'); m.box('body', (-4, -4, -5), (8, 7, 4), F).box('head', (-4.5, -2, -4.5), (3, 3, 3), G('ffb030')).box('head', (1.5, -2, -4.5), (3, 3, 3), G('ffb030'))
    for s, w in ((-1, 'wing_r'), (1, 'wing_l')): m.box(w + '2', (s * 4 - 2, 3, -.5), (4, 4, 1), M('5a2a18')).box(w + '2', (s * 4 - 1, 4, -.9), (2, 2, 1), G('ffe080')).box(w, (s * 4 - 2, 5, 0), (4, 6, 1), M('a86a30', 'membrane'))
    for i in range(3):
        for s in (-1, 1): m.box('body', (s * 2.5 - .5, 3, -3 + i * 2), (1, 5, 1), M('6a5030'))
@detail(**W_)
def d_candle_monk(m):
    X, F = M('f4ead0'), G('ff9030'); drops(m, 'head', ((-5, -8, -5.4, 5), (-3, -8, -5.4, 3), (3, -8, -5.4, 6), (4.4, -8, -2, 7), (-5.6, -8, 1, 8)), X); m.box('head', (-3, -1, -5), (6, 4, 2), X).box('head', (-2, 3, -5), (3, 3, 1), X)
    for x, h in ((-6, 5), (-3.5, 3), (3, 6), (5, 4)): m.box('body', (x, -h - 1, -1), (2, h + 1, 2), X).box('body', (x + .5, -h - 3, -.5), (1, 2, 1), F)
    m.box('body', (-5, -1, -3.5), (10, 3, 7), X).box('body', (-4.2, 9, -3.6), (9, 2, 7), M('d8b070', 'wrap')).box('body', (3, 11, -4), (1, 7, 1), M('d8b070', 'wrap')); m.part('tome', (0, 11, -3), (-35, 0, 0), 'left_arm').box('tome', (-3, 0, -5), (7, 1, 6), M('5a1a18', 'cloth', 'ffd060')).box('tome', (-2.5, -.6, -4.5), (6, 1, 5), M('f0e4c0'))
@detail(**H_)
def d_drowned_sailor(m):
    N, K = M('28303c', 'cloth', 'd8c060'), M('3a7a48', 'moss', '70c060'); m.box('head', (-7, -12, -6), (2, 5, 10), N).box('head', (5, -12, -6), (2, 5, 10), N).box('head', (-5, -12, 4), (10, 5, 2), N).box('head', (-1, -11, -6), (2, 2, 1), GOLD); drops(m, 'head', ((-4, -1, -4.4, 5), (-2, -1, -4.6, 7), (0, -1, -4.4, 4), (2, -1, -4.6, 6)), K); drops(m, 'body', ((-4, 1, -3, 9), (3, 6, -3, 8), (-3, 2, 2, 11)), K)
    m.box('body', (-5, 8, -3), (10, 2, 6), M('5a3a20')).box('body', (-1, 8, -3.5), (3, 2, 1), GOLD).box('body', (-6, -1, -3), (4, 2, 6), GOLD); m.parts['left_leg']['cubes'] = []; m.box('left_leg', (-2, 0, -2), (4, 5, 4), M('2a3040', 'tatter')).box('left_leg', (-1, 5, -1), (2, 7, 2), WOOD).box('left_leg', (-1.5, 5, -1.5), (3, 1, 3), IRON)
    m.part('lamp', (1, 10, -1), parent='left_arm').box('lamp', (-.5, 0, -.5), (1, 2, 1), IRON).box('lamp', (-2, 2, -2), (4, 1, 4), IRON).box('lamp', (-1.5, 3, -1.5), (3, 4, 3), G('70ffe0')).box('lamp', (-2, 7, -2), (4, 1, 4), IRON)
@detail(**NO)
def d_cannon_crab(m):
    C, Y = M('d86038', 'chitin'), M('e8dcc0', 'bone')
    for s in (-1, 1): m.part(f'stalk{s}', (s * 5, -1, 0), (12, 0, s * 34), 'head').box(f'stalk{s}', (-.5, -5, -.5), (1, 5, 1), C).box(f'stalk{s}', (-1, -7, -1), (2, 2, 2), G('ffe040'))
    m.box('left_arm', (-2, -5, -13), (7, 3, 8), C); [m.box('left_arm', (-1.5 + i * 2, 0, -13), (1, 2, 1), Y) for i in range(3)]; [m.box('body', (x, -5, z), (2, 2, 2), Y) for x, z in ((-7, 2), (5, -3), (6, 1), (-6, -4))]; m.part('fuse', (0, -9, 7), (25, 0, 0), 'gun').box('fuse', (-.5, -5, 0), (1, 5, 1), M('c8b080', 'wrap')).box('fuse', (-1, -7, -.5), (2, 2, 2), G('fff0a0')); m.box('gun', (-4.5, -7.5, -3), (9, 9, 2), IRON).box('gun', (-4.5, -7.5, 4), (9, 9, 2), IRON)
@detail(elbow=3, knee=3)
def d_myconid(m):
    m.box('head', (-8, -5, -8), (16, 1, 16), M('ffb8a0', 'ribs')); [m.box('head', (x, -5.6, z), (2, 2, 2), G('ff9070')) for x, z in ((-7, -7), (5, -7), (-7, 5), (5, 5), (0, -8))]; m.box('body', (-4.5, 2, -4.4), (9, 2, 8), M('6a4428')).box('body', (3, 2, -5.4), (4, 5, 3), M('8a5a30', 'cloth', 'e0b060')).box('head', (-1, -2, -5), (2, 2, 1), M('e8d0b0'))
    m.part('weapon', (0, 7, 0), parent='right_arm').box('weapon', (-.5, -.5, -9), (1, 1, 16), WOOD).box('weapon', (-1, -5, -10), (2, 5, 2), M('f0e4cc')).box('weapon', (-3, -7, -12), (6, 2, 6), M('9040b0')).box('weapon', (-2, -5.4, -11), (4, 1, 4), G('d080ff'))
@detail(**H_)
def d_tin_soldier(m):
    m.box('head', (-3, -2, -5), (6, 2, 1), M('3a2418', 'fur')).box('head', (-4, -3, -5), (2, 1, 1), M('3a2418', 'fur')).box('head', (2, -3, -5), (2, 1, 1), M('3a2418', 'fur')).box('head', (2, -22, -3), (2, 7, 2), M('f0f0f0', 'fur', 'c03040')).box('head', (-4.6, -9, -6), (9, 1, 3), M('14161c')); pauldrons(m, GOLD, 5, -3); drops(m, 'right_arm', ((-3, 2, -2, 2), (-1, 2, -2, 2)), GOLD); drops(m, 'left_arm', ((0, 2, -2, 2), (2, 2, -2, 2)), GOLD)
    m.box('body', (-4.5, 8, -2.6), (9, 2, 5), M('f0f0f0')); [m.box(l, (-2.4, 7, -2.4), (5, 5, 5), M('14161c', 'metal', '505868')) for l in ('right_leg', 'left_leg')]; m.box('orbit', (-5, -4, 3.5), (3, 7, 1), GOLD).box('orbit', (2, -4, 3.5), (3, 7, 1), GOLD); m.box('body', (1, 2, -3), (2, 3, 1), G('ffe080'))
@detail(**H_)
def d_scarecrow(m):
    K, S = M('181820', 'fur'), M('d8b050', 'wrap'); m.part('crow', (8, 1, 3), (0, -30, 0)).box('crow', (-1.5, -4, -2), (3, 3, 5), K).box('crow', (-1, -6, -4), (2, 3, 3), K).box('crow', (-.5, -5, -6), (1, 1, 2), GOLD).box('crow', (-1, -3, 3), (2, 1, 3), K)
    for x, y, h in ((-4, 11, 5), (-1, 12, 4), (2, 11, 6)): m.box('body', (x, y, -2.6), (2, h, 1), S)
    m.box('head', (-2, -14.5, -4.5), (3, 3, 1), M('a02828', 'cloth')).box('body', (-3, 3, -2.8), (3, 3, 1), M('a02828', 'cloth')).box('body', (1, 7, -2.6), (3, 3, 1), M('4a6a40', 'cloth')); [m.box('head', (x, -3, z), (1, 4, 1), S) for x, z in ((-5, -2), (4, 0), (-5, 2), (4, -3))]
    [m.box(l, (-2 + i * 1.4, 9, -2.2 + i), (1, 3, 1), S) for l in ('right_leg', 'left_leg') for i in range(3)]; m.box('body', (-5, -1.4, -3), (10, 2, 6), S)
@detail(elbow=3, knee=None)
def d_pumpkin_imp(m):
    L = M('4a9030', 'moss'); m.part('vine', (2, -11, 1), (-30, 0, 35), 'head').box('vine', (-.5, -7, -.5), (1, 7, 1), L).box('vine', (-.5, -8, -.5), (4, 1, 1), L).box('vine', (2.5, -8, -.5), (1, 3, 1), L); m.box('body', (-5, -1, -4.5), (10, 1, 9), L); [m.box('head', (x, -8.6, z), (1, 8, 2), M('a84c08')) for x in (-5.5, 4.5) for z in (-3, 1)]
    m.part('weapon', (0, 6, -2), parent='right_arm').box('weapon', (-1, -5, -1), (2, 5, 2), M('f4ead0')).box('weapon', (-.5, -7, -.5), (1, 2, 1), G('ffb040')); m.box('left_arm', (-1, 7, -3), (1, 2, 1), BONE).box('left_arm', (1, 7, -3), (1, 2, 1), BONE); m.box('body', (-4, 1, 1), (8, 6, 2), M('6a2a50', 'tatter'))
@detail(**NO)
def d_amber_wasp(m):
    K, A = M('2a1a10', 'chitin'), G('ffb020'); m.box('head', (-4.5, -4, -5.5), (3, 4, 4), M('d05818', 'crystal')).box('head', (1.5, -4, -5.5), (3, 4, 4), M('d05818', 'crystal')).box('head', (-3, -8, -8), (1, 1, 4), K).box('head', (2, -8, -8), (1, 1, 4), K).box('body', (-4, -4, -3), (8, 5, 5), M('f0c860', 'fur'))
    m.box('abdomen', (-2, -5, 1), (4, 2, 3), A).box('abdomen', (-2, -5, 7), (4, 2, 3), A).box('abdomen', (-1, -1, 14), (2, 2, 3), K); [m.box('body', (s * 3 - .5, 8, -3 + i * 2 - 1), (1, 3, 1), A) for i in range(3) for s in (-1, 1)]
@detail(**H_)
def d_marionette(m):
    J, H = GOLD, M('5a2818', 'fur'); [m.box(p, o, (3, 2, 3), J) for p, o in (('right_arm', (-1.5, -2.6, -1.5)), ('left_arm', (-1, -2.6, -1.5)), ('right_leg', (-1.5, 5, -1.5)), ('left_leg', (-1.5, 5, -1.5)))]; m.box('head', (-6, -7, -1), (2, 9, 3), H).box('head', (4, -7, -1), (2, 9, 3), H).box('head', (-6, 2, -1), (2, 2, 3), M('a02040')).box('head', (4, 2, -1), (2, 2, 3), M('a02040'))
    m.box('head', (-2.5, -1.2, -4.4), (5, 3, 1), M('c09870', 'wood')).box('body', (-4.4, 0, -2.6), (9, 2, 5), M('f0e0d0', 'cloth')).box('body', (-1, 3, -2.8), (2, 5, 1), GOLD).box('cross', (-1, -3, -1), (2, 3, 2), G('ff80a0')); [m.box(l, (-1.5, 9, -2.5), (3, 3, 4), M('a02040', 'metal')) for l in ('right_leg', 'left_leg')]; weapon(m, 'sword', GOLD, M('d8dce8', 'metal'), x=0, y=9, L=8)
@detail(**H_)
def d_jester(m):
    P, Y = M('7030a0', 'cloth', 'f0d030'), M('f0d030', 'cloth', '7030a0'); [m.box('body', (x, -1.6 + (i % 2), -4), (2, 2, 8), P if i % 2 else M('f4f0f0')) for i, x in enumerate(range(-6, 6, 2))]; m.box('head', (-1, -4, -5.5), (2, 2, 2), M('e02040')); m.box('body', (0, 3, -2.7), (4, 6, 1), Y).box('body', (-4, 9, -2.8), (8, 1, 5), GOLD)
    m.part('puppet', (1, 10, 0), (0, 0, 0), 'left_arm').box('puppet', (-2, 0, -2), (4, 4, 4), M('f4f0f0'), face=lambda px, w, h: [px(0, 1, 'ff2040', True), px(3, 1, 'ff2040', True), px(1, 3, '200010'), px(2, 3, '200010')]).box('puppet', (-2.5, -2, -2.5), (5, 2, 5), P).box('puppet', (-3, 4, -1), (1, 2, 1), GOLD).box('puppet', (2, 4, -1), (1, 2, 1), GOLD); m.box('right_leg', (-1, 10, -6), (2, 2, 3), Y).box('left_leg', (-1, 10, -6), (2, 2, 3), Y).box('right_leg', (-1, 8.5, -6.5), (2, 2, 2), GOLD).box('left_leg', (-1, 8.5, -6.5), (2, 2, 2), GOLD)
    m.box('weapon', (-1, -4, -15), (2, 7, 2), G('ff60c0')); m.part('capc', (0, -8, 2), (-55, 0, 0), 'head').box('capc', (-2, -7, -2), (4, 7, 4), Y).box('capc', (-1, -9, -1), (2, 2, 2), GOLD)
@detail(**NO)
def d_sand_worm(m):
    for i, w in enumerate((18, 16, 14)):
        for s in (-1, 1): m.box(f'n{i}', (s * (w / 2 + 1) - .5, -7, -1), (1, 5, 3), BONE); m.box(f'n{i}', (s * 4 - 1, -8, w / 2), (2, 4, 3), BONE)
    m.box('head', (-3, -3, -9), (6, 6, 2), G('ff7030')); [m.box('head', (x, -8, 0), (2, 3, 2), M('7a5a30', 'bone')) for x in (-5, -1, 3)]; [m.box('head', (x, -7, -5), (2, 2, 2), G('ffb040')) for x in (-6, 4)]
@detail(**W_)
def d_star_acolyte(m):
    E, N = G('ffe880'), M('283068', 'cloth', 'ffe880'); m.part('crown', (0, -6, 5), parent='head')
    for i in range(8): L = 5 if i % 2 else 8; m.part(f'ray{i}', (0, 0, 0), (0, 0, i * 45), 'crown').box(f'ray{i}', (-.5, -5 - L, 0), (1, L, 1), E if i % 2 == 0 else GOLD)
    m.box('head', (-4, -1, -4.6), (8, 2, 1), N).box('body', (-6, -1.4, -4), (12, 3, 8), M('1a2048', 'cloth', 'ffe880')).box('body', (-2, 4, -3.6), (4, 14, 1), M('e8e0f0', 'cloth', 'ffe880')); [m.box(a, (-3.5 if a[0] == 'r' else -1.5, 4, -2.5), (5, 5, 6), N) for a in ('right_arm', 'left_arm')]; m.part('astro', (1, 13, -2), (0, 25, 0), 'left_arm').box('astro', (-3, -3, 0), (6, 6, 1), GOLD).box('astro', (-1, -1, -.6), (2, 2, 2), E); m.box('weapon', (-4, -.5, -14), (8, 1, 1), GOLD).box('weapon', (-.5, -4, -14), (1, 8, 1), GOLD)
@detail(**H_)
def d_glass_knight(m): pass
@detail(**H_)
def d_ink_ghoul(m): pass
@detail(**NO)
def d_ice_mammoth(m):
    F, D = M('5a4a3c', 'fur'), M('7a6450', 'tatter'); [m.part(f'fr{s}', (s * 10, -8, 0), (0, 0, s * -7), 'body').box(f'fr{s}', (-.5, 0, -13), (1, 12, 26), D) for s in (-1, 1)]; [m.box(f'leg{i}', (-3.6, 9, -3.6), (7, 3, 7), F) or m.box(f'leg{i}', (-3 + k * 2.2, 13, -4), (2, 2, 1), BONE) for i in range(4) for k in range(3)]; m.box('head', (-6, -8.4, -10.8), (12, 3, 2), F).box('head', (-3, -16, -6), (6, 4, 6), M('7a6450', 'fur')); drops(m, 'head', ((-6, 5, -8, 4), (5, 5, -8, 5), (-4, 6, -5, 6), (3, 6, -5, 4)), G('a8ecff'))
    m.box('body', (-9, -26, -2), (3, 12, 2), M('c8b890', 'wood')).box('body', (-.5, -27, -8), (2, 9, 2), G('a8ecff'))
@detail(**B_)
def d_jade_guardian(m):
    E, R = G('50ff90'), M('b03828', 'fur'); [m.part(f'pl{i}', (x, -11, -3), (-15, 0, r), 'head').box(f'pl{i}', (-1, -h, 0), (2, h, 1), c) for i, (x, r, h, c) in enumerate(((-6, -50, 9, R), (-4, -30, 11, M('2060a0', 'fur')), (4, 30, 11, M('2060a0', 'fur')), (6, 50, 9, R)))]; m.box('body', (-3, -18, -7.6), (6, 6, 2), GOLD).box('body', (-1.5, -16.5, -8), (3, 3, 1), E).box('body', (-6.5, -4, -4.6), (13, 3, 9), GOLD).box('body', (-3, -1, -5), (6, 9, 1), M('b03828', 'cloth', 'f0d050'))
    m.box('right_arm', (-9, -5, -4), (9, 5, 8), M('2a7a50', 'moss', '80c050')).box('left_arm', (0, -5, -4), (8, 4, 8), GOLD); weapon(m, 'staff', WOOD, M('2a9058', 'stone'), x=-3, y=18, L=11); m.box('weapon', (-2.5, -4, -22), (5, 8, 9), M('2a9058', 'stone')); [m.box('weapon', (s * 3 - .5, -2, -20 + k * 3), (1, 4, 2), M('181820', 'crystal')) for s in (-1, 1) for k in range(2)]
@detail(elbow=None, knee=6)
def d_plumed_raptor(m):
    C = [M(c, 'fur') for c in ('ff6040', 'ffd040', '40e0c0')]; T = M('20907a', 'scale'); m.part('tail2', (0, 0, 7), (0, 0, 0), 'tail1').box('tail2', (-.5, -1, 0), (1, 1, 5), T); [m.part(f'fan{i}', (0, 0, 2), (0, r, 0), 'tail2').box(f'fan{i}', (-1.5, -.5, 0), (3, 1, 10), C[i % 3]) for i, r in enumerate((-50, -25, 0, 25, 50))]
    for a, s in (('right_arm', -1), ('left_arm', 1)): [m.box(a, (s * 1 - .5, 1 + i, 1 + i), (1, 2, 8 - i), C[i % 3]) for i in range(3)]
    m.box('head', (-3.2, -4.6, -4), (2, 1, 3), C[0]).box('head', (1.2, -4.6, -4), (2, 1, 3), C[0]).box('body', (-3, 3, -5), (6, 2, 10), M('e8d8a0', 'scale')).box('right_leg', (-1.8, 9, -4), (1, 2, 3), BONE).box('left_leg', (.8, 9, -4), (1, 2, 3), BONE); [m.box('head', (-1.5 + i * 2, -.4, -10.2), (1, 2, 1), BONE) for i in range(2)]
@detail(**H_)
def d_ronin(m):
    R, K = M('a02838', 'chitin', 'f0d060'), M('282838', 'cloth', 'e0304a'); m.parts['body']['cubes'] = [c for c in m.parts['body']['cubes'] if c['s'] != (10, 8, 6)]; [m.box('body', (x, 11, z), (4, 7, 2), R) for x in (-5, 1) for z in (-3.4, 1.4)]; m.box('body', (-5, 1, -2.8), (10, 5, 1), R); m.part('banner', (-3, 0, 3), (-6, 0, -4), 'body').box('banner', (-.5, -20, 0), (1, 26, 1), WOOD).box('banner', (0, -20, 0), (7, 1, 1), WOOD).box('banner', (.5, -19, .2), (6, 14, 1), M('c02038', 'cloth', 'f0d060'), face=lambda px, w, h: [px(x, y, 'fff0d0') for x, y in ((2, 3), (3, 3), (1, 4), (4, 4), (1, 5), (4, 5), (2, 6), (3, 6), (2, 9), (3, 9), (2, 10), (3, 11))])
    m.box('head', (-3, -2.6, -5.2), (6, 3, 1), M('c02038', 'metal', 'f0f0f0')).box('body', (3.5, 7, -7), (1, 1, 4), M('f0d060', 'wrap')); m.box('left_arm', (-1.6, 4, -2.5), (5, 5, 5), R).box('weapon', (-.6, -.5, -21), (1, 1, 17), G('ff6080'))
@detail(**B_)
def d_yeti(m):
    F, I = M('f4f8fc', 'fur'), G('a8ecff'); [m.box(a, (x + i * 2, 21, -6), (1, 3, 2), M('30507a', 'bone')) for a, x in (('right_arm', -6), ('left_arm', 1)) for i in range(3)]; drops(m, 'head', ((-4, 1, -6.6, 4), (-2, 1, -6.6, 6), (0, 1, -6.6, 7), (2, 1, -6.6, 5), (4, 1, -6.4, 3)), F); drops(m, 'right_arm', ((-6, 10, -4.4, 4), (-3, 10, -4.4, 6)), I); drops(m, 'left_arm', ((1, 10, -4.4, 6), (4, 10, -4.4, 3)), I)
    m.box('body', (-8, -24, -1), (7, 4, 7), F).box('body', (2, -25, 0), (6, 5, 6), F).box('body', (-7, -3, -5), (14, 5, 10), M('d4dce8', 'tatter')).box('head', (-2, -3.4, -7), (4, 2, 2), M('30507a')); [m.box('body', (x, -27, z), (2, 6, 2), I) for x, z in ((-6, 3), (4, 4), (0, 5))]; [m.box(l, (-3.5, 10, -4.5), (7, 4, 8), M('7090b8')) for l in ('right_leg', 'left_leg')]
@detail(**NO)
def d_snapper_plant(m):
    P = M('c060d0', 'fur', 'ffd0ff'); [m.part(f'pet{i}', (0, -4, 0), (0, 0, a), 'head').box(f'pet{i}', (-3, -13, 0), (6, 7, 1), P) for i, a in enumerate((-60, -20, 20, 60))]; [m.box('n0', (s * 2.5 - .5, y, -1), (2, 1, 1), BONE) for y, s in ((-10, -1), (-7, 1), (-4, -1))]; m.box('jaw', (-3, -3, -7), (6, 3, 6), G('a0ff40')); m.box('head', (-7, -8, -12), (3, 1, 3), M('d8f0a0')).box('head', (4, -8, -4), (4, 1, 4), M('d8f0a0'))
@detail(**H_)
def d_hoplite(m):
    B, R = M('c08838', 'gold', '8a5a20'), M('c02828', 'fur'); m.box('head', (-5, -5, -5), (3, 6, 5), B).box('head', (2, -5, -5), (3, 6, 5), B).box('head', (-1, -16, -7), (2, 3, 12), R); [m.box('body', (x, 13, z), (2, 5, 1), M('8a3020', 'cloth', 'e0b050')) for x in (-5, -2, 1, 3) for z in (-3, 2)]; m.box('body', (-3, 2, -2.9), (2, 3, 1), M('e0b050', 'gold')).box('body', (1, 2, -2.9), (2, 3, 1), M('e0b050', 'gold')); pauldrons(m, B, 5, -3); m.box('right_arm', (-3.4, 5, -2.5), (5, 4, 5), B); [m.box('shield', (1, y, z), (1, 2, 2), M('f0d890')) for y, z in ((-6, -1), (-4, -3), (-4, 1), (-2, -5), (-2, 3))]
@detail(**H_)
def d_satyr(m): pass
@detail(**H_)
def d_dryad(m):
    L, F = M('5a9a48', 'moss', 'ffb0d0'), G('ffb0d8'); [m.part(f'br{k}', (s * 6, -17, -1), (0, 0, s * r), 'head').box(f'br{k}', (-.5, -6, -.5), (1, 6, 1), WOOD).box(f'br{k}', (-2, -8, -2), (4, 3, 4), L) for k, (s, r) in enumerate(((-1, 25), (1, 45)))]; m.box('head', (-5, -4, 3), (10, 14, 2), M('4a8a3c', 'tatter', 'ffb0d0')); [m.box('head', (x, y, 5), (2, 2, 1), F) for x, y in ((-4, 0), (1, 4), (3, -3))]; m.box('body', (-4, 0, -2.8), (8, 4, 1), L).box('body', (-1, 5, -2.8), (2, 2, 1), F)
    m.parts['left_arm']['cubes'].append(dict(o=(-1.5, 2, -1.5), s=(3, 2, 3), mat=L, inflate=0, face=None)); [m.box(l, (-2, 10, -3), (4, 2, 5), WOOD) or m.box(l, (-3, 11, 0), (6, 1, 1), WOOD) for l in ('right_leg', 'left_leg')]; m.part('bird', (1.5, -3, 0), (0, -20, 0), 'left_arm').box('bird', (-1, -3, -2), (2, 2, 4), M('40a0e0', 'fur')).box('bird', (-.5, -3, -3), (1, 1, 1), GOLD)
@detail(**H_)
def d_spartoi(m):
    B = M('8a4a28', 'metal', 'd8a040'); m.box('head', (-4.6, -4, -4.6), (2, 5, 4), B).box('head', (2.6, -4, -4.6), (2, 5, 4), B); cape(m, M('8a2818', 'tatter'), 15, 8); [m.box(l, (-2, 6, -2), (4, 4, 4), B) for l in ('right_leg', 'left_leg')]; [m.part(f'arw{k}', (x, y, 0), (r, 20, 0), 'body').box(f'arw{k}', (-.5, -.5, -9), (1, 1, 8), WOOD).box(f'arw{k}', (-1, -1, -11), (2, 2, 3), M('f0f0f0', 'fur')) for k, (x, y, r) in enumerate(((2, 3, 20), (-2, 7, -10)))]; m.box('body', (-1, 1, -3.6), (2, 2, 1), G('ff5030')); m.box('right_arm', (-2, -3, -2), (4, 3, 4), B)
@detail(**H_)
def d_petrified(m): pass
# ---- nivel 2
@detail(**H_)
def d_deep_diver(m):
    B, L = M('b07838', 'metal', '604020'), M('404048', 'metal', '8a90a0'); [m.box('head', (x, y, -7.5), (1, 1, 1), GOLD) for x in (-5, 4) for y in (-9, -2)]; m.box('head', (-7, -1, -6), (14, 2, 12), B).box('body', (-7, 0, -4.6), (3, 5, 9), B).box('body', (4, 0, -4.6), (3, 5, 9), B).box('body', (-2, 4, -3), (4, 4, 1), L).box('body', (-4.5, 1, 3), (3, 11, 4), L).box('body', (1.5, 1, 3), (3, 11, 4), B); [m.box('body', (x, -1, 4), (1, 2, 2), G('50e0ff')) for x in (-3.5, 2.5)]
    m.box('left_arm', (-2, 4, -3), (6, 3, 6), L).box('left_arm', (0, 13, -4), (2, 3, 3), G('ffe080')); [m.box(l, (-3, 8, -4), (6, 4, 7), L) for l in ('right_leg', 'left_leg')]; m.box('weapon', (-1.5, -1, -4), (3, 3, 8), B).box('weapon', (-2.5, -.5, -19), (1, 1, 4), IRON).box('weapon', (1.5, -.5, -19), (1, 1, 4), IRON); drops(m, 'body', ((5, 5, -3, 5), (-6, 5, 1, 7)), M('3a7a48', 'moss'))
@detail(**NO)
def d_storm_jelly(m):
    [m.box('body', (x, y, z), s, G('f0ffff')) for x, y, z, s in ((-9.4, -8, -4, (1, 5, 1)), (-9.4, -4, -4, (1, 1, 4)), (-9.4, -4, -1, (1, 4, 1)), (8.4, -8, 2, (1, 4, 1)), (8.4, -5, 0, (1, 1, 3)), (8.4, -5, -1, (1, 5, 1)))]; m.box('body', (-3, -14, -3), (6, 3, 6), G('90a0ff')); [m.part(f'fr{i}', (x, 0, z), (r, 0, r2), 'body').box(f'fr{i}', (-4 if x == 0 else -.5, 0, -.5 if x == 0 else -4), (8, 6, 1) if x == 0 else (1, 6, 8), M('c0a0ff', 'tatter', '90f0ff')) for i, (x, z, r, r2) in enumerate(((0, -9, -18, 0), (0, 9, 18, 0), (-9, 0, 0, 18), (9, 0, 0, -18)))]
@detail(**NO)
def d_geode_beetle(m):
    m.box('head', (-1.5, -8, -7), (3, 6, 3), G('e090ff')).box('head', (-1, -11, -8), (2, 4, 2), G('ffd0ff')); [m.box('head', (s * 3.5 - 1, 0, -11), (2, 2, 5), M('b070e0', 'crystal')) for s in (-1, 1)]; m.box('abdomen', (-.5, -6, 0), (1, 1, 14), G('ff90ff')).box('abdomen', (-8.5, 1, 2), (17, 2, 11), M('3a3450', 'chitin'))
@detail(**H_)
def d_headsman(m):
    B, R = M('201818', 'cloth'), M('c8b080', 'wrap'); m.box('head', (-5, -2, -5), (10, 4, 10), B).box('body', (-6, 0, -4.5), (3, 10, 1), M('6a4a2a')).box('body', (-5, 13, -4.2), (10, 7, 1), M('5a2020', 'cloth', '901818')); [m.box('body', (x, 12, -5.4), (3, 3, 3), BONE, face=lambda px, w, h: [px(0, 1, '180c10'), px(2, 1, '180c10'), px(1, 2, '180c10')]) for x in (-6, 3.5)]; m.part('noose', (4, 10, 4), (8, 0, -10), 'body').box('noose', (-.5, 0, 0), (1, 5, 1), R).box('noose', (-2, 5, 0), (4, 1, 1), R).box('noose', (-2, 6, 0), (1, 4, 1), R).box('noose', (1, 6, 0), (1, 4, 1), R).box('noose', (-2, 10, 0), (4, 1, 1), R)
    m.box('weapon', (-.5, -9, -22), (1, 19, 2), M('b01818', 'metal')).box('weapon', (-1, -1.5, -18), (2, 3, 9), DARK).box('weapon', (-.5, 8, -16), (1, 3, 3), M('b0b8c0', 'metal')); m.box('head', (-3, -4, -4.4), (1, 1, 1), G('ff5040')).box('head', (2, -4, -4.4), (1, 1, 1), G('ff5040'))
@detail(**W_)
def d_plague_medic(m):
    K, E = M('1c201c', 'cloth', '90d040'), G('a0ff50'); m.box('head', (-4, -6, -5), (3, 3, 1), GOLD).box('head', (1, -6, -5), (3, 3, 1), GOLD).box('head', (-3.4, -5.4, -5.4), (2, 2, 1), E).box('head', (1.4, -5.4, -5.4), (2, 2, 1), E).box('body', (-6, -2, -4.4), (12, 4, 9), M('2c342c', 'tatter', '90d040')); cape(m, M('141814', 'tatter', '4a6a20'), 20, 12, 4); [m.box('body', (-4 + i * 1.2, 2 + i * 1.2, -4), (2, 2, 1), M('6a4a2a')) for i in range(6)]
    m.part('censer', (1, 13, -1), parent='left_arm').box('censer', (-.5, 0, -.5), (1, 5, 1), IRON).box('censer', (-2, 5, -2), (4, 4, 4), GOLD).box('censer', (-1.5, 4, -1.5), (3, 1, 3), E); m.box('weapon', (-3, -2.6, -12), (6, 1, 6), BONE).box('weapon', (-1, -4, -10), (2, 2, 2), E)
@detail(**NO)
def d_giant_leech(m): pass
@detail(**H_)
def d_gladiator(m):
    A, R = M('a87840', 'gold', '603818'), M('8a2020', 'cloth', 'e0b050'); m.box('left_arm', (-2, -8, -3.5), (7, 4, 7), A).box('left_arm', (3, -10, -1), (1, 4, 2), IRON).box('body', (-4.5, -.5, -2.7), (3, 10, 5), M('6a4020')).box('body', (-5, 8, -3), (10, 2, 6), M('6a4020')).box('body', (-2, 7.5, -3.6), (4, 3, 1), GOLD).box('body', (-2, 11, -3.6), (4, 7, 1), R); m.box('head', (-5, -8, -5), (10, 3, 10), A).box('head', (-1, -17, -4), (2, 4, 10), M('d03030', 'fur')); [m.box('body', (x, 3, -2.8), (1, 3, 1), M('7a3020')) for x in (0, 2)]; m.box('right_arm', (-4, 5, -2.7), (6, 4, 5), M('d8c8a0', 'wrap'))
@detail(elbow=3, knee=None)
def d_porcelain_doll(m):
    P = M('e8c060', 'fur'); [m.box('head', (x, 2, -2), (3, 6, 4), P) or m.box('head', (x, 8, -2), (3, 2, 4), M('c04070')) for x in (-7, 4)]; m.box('head', (1, -8, -5.4), (1, 3, 1), M('301828')).box('head', (2, -6, -5.4), (1, 4, 1), M('301828')).box('head', (3, -9.6, -5.5), (2, 3, 1), M('180818')); m.box('body', (-2, 1, -2.6), (4, 4, 1), M('fff0f0', 'cloth')).box('body', (-1, 1, -3.2), (2, 2, 1), G('ff80b0')); m.part('key', (0, 3, 2), parent='body').box('key', (-.5, -.5, 0), (1, 1, 4), GOLD).box('key', (-3, -1.5, 3), (6, 3, 1), GOLD); m.box('weapon', (-1.4, -2, -9), (1, 5, 4), M('c02030', 'metal')); m.box('left_arm', (-1.5, 6, -4), (3, 4, 3), M('8a5a38', 'fur')).box('left_arm', (-1.5, 4, -3.5), (3, 2, 2), M('8a5a38', 'fur'))
@detail(**B_)
def d_gargoyle(m):
    S, L = M('8a909c', 'stone'), M('5a7a48', 'moss', '80a058'); m.box('head', (-4.5, -8, -7), (9, 3, 6), S).box('head', (-3, 1, -8), (1, 3, 1), BONE).box('head', (2, 1, -8), (1, 3, 1), BONE).box('body', (-8, -20, -6.8), (7, 8, 1), S).box('body', (1, -20, -6.8), (7, 8, 1), S).box('body', (-2, -13, -7), (4, 4, 1), G('ff7030')).box('body', (-9.5, -23, -4), (8, 2, 8), L).box('left_arm', (0, -4, -3.5), (7, 3, 7), L); [m.box(a, (x + i * 2.4, 20, -6), (2, 3, 3), M('3a3e48', 'stone')) for a, x in (('right_arm', -7), ('left_arm', -.5)) for i in range(3)]; [m.box(l, (-3 + i * 2.2, 12, -5), (2, 2, 3), M('3a3e48', 'stone')) for l in ('right_leg', 'left_leg') for i in range(3)]; [m.box('body', (-1, -24 + i * 5, 5), (2, 4, 2), S) for i in range(4)]
@detail(**NO)
def d_chest_mimic(m):
    m.part('eye', (2, -5, -7), (-10, 8, 0), 'head').box('eye', (-2, -5, -2), (5, 5, 5), M('f4e8d0', 'eye', 'ffb020')); [m.box('body', (x, -10, -7.6), (2, 10, 1), DARK) for x in (-6, 4)]; [m.box('head', (x, -5.6, -14.4), (2, 6, 15), DARK) for x in (-6, 4)]; [m.part(f'tent{i}', (s * 7, -4, z), (0, 0, s * -38), 'body').box(f'tent{i}', (-1, 0, -1), (2, 6, 2), M('a01838')).box(f'tent{i}', (-1.5, 6, -2.5), (3, 1, 4), M('d03058')) for i, (s, z) in enumerate(((-1, -3), (1, -3), (-1, 4), (1, 4)))]; m.box('body', (-1, -12, -3), (3, 2, 3), G('60ffb0')).box('body', (-6, -13, 0), (2, 3, 2), G('ff5060'))
@detail(**NO)
def d_centaur(m):
    H, D, BR = M('4a2c18', 'fur'), M('e8dcc8', 'fur'), M('b07838', 'metal', '6a3018'); [m.box(f'leg{i}', (-2.5, 6, -2.5), (5, 5, 5), D) for i in range(4)]; m.box('body', (-5, -9.6, -4), (10, 6, 9), M('8a2828', 'cloth', 'e0b050')).box('body', (-5.4, -4, -10.6), (11, 4, 4), BR); m.box('head', (-3, -1, -4.8), (6, 4, 2), H).box('head', (-5, -5, 1), (10, 12, 4), H).box('head', (-6, -4, -1), (2, 3, 1), M('d0a080')).box('head', (4, -4, -1), (2, 3, 1), M('d0a080')); m.box('torso', (-5, -14, -4), (5, 5, 7), BR).box('torso', (-1, -9, -4), (2, 2, 1), G('80ff60')); m.box('right_arm', (-2.5, 5, -2.5), (5, 5, 5), M('6a4a28', 'wrap')).box('left_arm', (-2.5, 5, -2.5), (5, 5, 5), M('6a4a28', 'wrap')); m.box('weapon', (-1, -11, -1), (2, 2, 3), GOLD).box('weapon', (-1, 9, -1), (2, 2, 3), GOLD)
    m.part('tail1', (0, 0, 11), (20, 0, 0), 'tail0').box('tail1', (-2, -1.5, 0), (4, 4, 6), H); m.part('arr', (0, 10, 0), parent='right_arm').box('arr', (-.5, 0, -8), (1, 1, 12), WOOD).box('arr', (-1, -.5, -10), (2, 2, 2), G('a0ff80'))
@detail(**H_)
def d_empusa(m):
    F = G('ff7020'); m.box('head', (-5, -5, -3), (2, 9, 4), M('ff5020', 'tatter')).box('head', (3, -5, -3), (2, 7, 4), M('ff5020', 'tatter')).box('head', (-1, -16, 0), (2, 6, 2), F).box('head', (-2, -2, -5), (1, 3, 1), BONE).box('head', (1, -2, -5), (1, 3, 1), BONE).box('body', (-4.4, 0, -2.7), (9, 2, 5), GOLD).box('body', (-1, 2, -3), (2, 3, 1), F); m.box('left_leg', (-2, 0, -2.6), (4, 5, 5), M('6a4a38', 'fur')).box('left_leg', (-1.8, 5, 0), (4, 5, 3), M('6a4a38', 'fur')); [m.box('right_leg', (-3, y, -3), (6, 1, 6), GOLD) for y in (2, 6)]; m.part('tail0', (0, 11, 3), (40, 0, 0)).box('tail0', (-1, 0, 0), (2, 2, 6), M('901828')); m.part('tail1', (0, 0, 6), (-35, 0, 0), 'tail0').box('tail1', (-1, 0, 0), (1, 1, 6), M('901828')).box('tail1', (-2, -.5, 5), (3, 2, 3), F); m.box('left_arm', (-1, 11, -2), (3, 3, 3), F)
@detail(elbow=4, knee=None)
def d_siren(m):
    T, H = M('70e0e0', 'membrane'), M('ff90b8', 'fur'); m.part('crown', (0, -8, 0), parent='head'); [m.part(f'co{i}', (x, -1, 0), (0, 0, r), 'crown').box(f'co{i}', (-.5, -h, -3), (1, h, 1), M('ff6070', 'bone')).box(f'co{i}', (-1, -h - 1, -3.5), (2, 2, 2), G('60f0ff')) for i, (x, r, h) in enumerate(((-3, -20, 4), (0, 0, 6), (3, 20, 4)))]; m.box('head', (-5, 8, 2), (4, 7, 3), H).box('head', (2, 9, 2), (3, 5, 3), H).box('body', (-1, 1, -3.4), (2, 2, 1), G('60f0ff')); [m.box('tail0', (s * 4 - .5, 0, -1), (1, 5, 5), T) for s in (-1, 1)]; m.box('body', (-4.5, 9, -3), (9, 2, 6), GOLD).box('tail2', (-1, 2, 2), (1, 5, 4), T); [m.box(a, (-2 if a[0] == 'r' else -1.6, 4, -2), (4, 2, 4), GOLD) for a in ('right_arm', 'left_arm')]
@detail(**NO)
def d_stymphalian(m):
    I, G_ = M('d0d8e0', 'metal'), G('ff5030'); [m.part(f'cr{i}', (0, -6, 1), (r, 0, 0), 'head').box(f'cr{i}', (-.5, -6, 0), (1, 6, 2), I if i % 2 else M('c03028', 'fur')) for i, r in enumerate((-20, -50, -80))]; m.box('head', (-1.5, -5, -7), (3, 1, 4), B_BEAK).box('head', (-.5, -2, -11), (1, 3, 1), I).box('body', (-3.6, 0, -5.4), (7, 4, 2), I).box('body', (-1, -1, -6), (2, 2, 1), G_); [m.part(f'tf{i}', (0, -3, 7), (0, r, 0), 'body').box(f'tf{i}', (-1, 0, 0), (2, 1, 12), I) for i, r in enumerate((-32, -12, 12, 32))]; [m.box(l, (-1.5, 6.5, -3 + 0), (1, 2, 2), DARK) or m.box(l, (.5, 6.5, -3), (1, 2, 2), DARK) for l in ('right_leg', 'left_leg')]
B_BEAK = M('9aa4b0', 'metal')
# ---- nivel 3
@detail(**NO)
def d_bone_wyvern(m):
    E = G('60ff80'); m.box('head', (-4.5, -5.6, -5), (9, 2, 6), BONE).box('head', (-1, -7, -14), (2, 3, 2), OLD); [m.box('head', (x, 2, -9 - k * 2.4), (1, 2, 1), BONE) for x in (-3, 2) for k in range(3)]; [m.box('neckc', (-.5, -11 + i * 4, 2), (1, 2, 3), OLD) for i in range(3)]; m.part('tail2', (0, 0, 11), (-12, 0, 0), 'tail1').box('tail2', (-1, -1, 0), (2, 2, 8), BONE).box('tail2', (-4, -.5, 6), (8, 1, 4), OLD).box('tail2', (-1, -1, 9), (2, 2, 4), E); [m.box(f'leg{i}', (-2, 8, -4), (4, 2, 3), OLD) for i in range(4)]; [m.box(w, (s * 5 - .5, -5, 0), (1, 5, 2), OLD) for w, s in (('wing_r2', -1), ('wing_l2', 1))]
@detail(**NO)
def d_blood_bat(m):
    m.box('head', (-3, 0, -4.5), (1, 3, 1), BONE).box('head', (2, 0, -4.5), (1, 3, 1), BONE).box('body', (-4, -1, -2.6), (8, 4, 6), M('6a1c28', 'fur')); [m.box('body', (x, 8, 0), (1, 4, 1), M('804050')) or m.box('body', (x - .5, 12, -1.5), (2, 1, 3), BONE) for x in (-2, 1)]; [m.box('head', (x, -10, -1.4), (1, 4, 1), G('ff5060')) for x in (-4, 3)]; [m.box(w, (s * 3 - .5, 3, -.2), (1, 7, 1), G('ff3040')) for w, s in (('wing_r2', -1), ('wing_l2', 1))]; m.box('body', (-1.5, 6, -3.4), (3, 4, 2), G('ff2038'))
@detail(**W_)
def d_crimson_mage(m):
    R, E = M('700818', 'cloth', 'ffb080'), G('ff4060'); m.part('collar', (0, 0, 3), (18, 0, 0), 'body').box('collar', (-7, -8, 0), (14, 9, 1), M('a01028', 'cloth', 'ffb080')); [m.part(f'co{s}', (s * 7, 0, 2), (0, s * 30, s * 12), 'body').box(f'co{s}', (-.5, -7, -4), (1, 8, 5), M('a01028', 'cloth', 'ffb080')) for s in (-1, 1)]; m.box('body', (-2, 3, -3.6), (4, 15, 1), M('30060c', 'cloth', 'ffb080')).box('body', (-1, 4, -4.2), (2, 3, 1), E); [m.box(a, (-3.6 if a[0] == 'r' else -1.6, 4, -2.6), (5, 5, 7), R) for a in ('right_arm', 'left_arm')]; m.part('tome', (1, 13, -3), (-40, 0, 0), 'left_arm').box('tome', (-4, 0, -4), (8, 1, 6), DARK).box('tome', (-3.5, -.7, -3.5), (7, 1, 5), M('f0dcc8'), face=None).box('tome', (-1, -1.2, -2), (2, 1, 2), E); drops(m, 'weapon', ((-2, 3, -3, 3), (1, 3, -4, 5)), M('a00c20'))
@detail(elbow=9, knee=10)
def d_warped_stalker(m):
    S, O = M('1a8a80', 'moss', '40ffd8'), G('ff9838'); [m.box('head', (x, -6.4, z), (2, 1, 2), O) for x, z in ((-6, -6), (4, -6), (-6, 4), (4, 4))]; [m.part(f'spk{i}', (x, 3, 2), (-50, 0, r), 'body').box(f'spk{i}', (-1, -h, -1), (2, h, 2), M('0c6a68', 'wood', 'ff9838')) for i, (x, r, h) in enumerate(((-3, -35, 9), (0, 0, 12), (3, 35, 8)))]; m.box('body', (-1, 4, -3.4), (2, 5, 1), O).box('right_arm', (-2, 5, -2), (4, 4, 4), S).box('left_arm', (-1.6, 9, -2), (3, 3, 4), S); [m.box(a, (-2 + k * 1.5, 22, -2), (1, 4, 1), M('0c6a68', 'wood')) for a in ('right_arm', 'left_arm') for k in range(3)]; [m.box(l, (-2, 17, -3), (4, 2, 5), S) for l in ('right_leg', 'left_leg')]
@detail(**B_)
def d_basalt_giant(m):
    K, E = M('4a4a54', 'stone'), G('ff7020'); m.box('head', (-5, -9, -7), (10, 3, 7), K).box('head', (-4, 0, -7), (8, 4, 5), K); [m.box('right_arm', (x, -3 - h, z), (3, h + 3, 3), K) for x, z, h in ((-7, -2, 5), (-4, 0, 8), (-6, 1, 3))]; m.box('left_arm', (0, -5, -4), (7, 5, 8), K); [m.box(a, (x, 21, -4 + k * 3), (8, 2, 2), M('26262c', 'stone')) for a, x in (('right_arm', -8), ('left_arm', 0)) for k in range(3)]; m.box('body', (-.5, -12, -5.4), (1, 8, 1), E); [m.box(l, (-3.6, 9, -4), (7, 5, 7), K) for l in ('right_leg', 'left_leg')]; m.box('head', (-3, .6, -7.4), (6, 1, 1), E)
@detail(**B_)
def d_gilded_brute(m):
    R = M('8a2020', 'cloth', 'f0d050'); m.box('body', (-3, 3, -5.8), (6, 9, 1), R).box('body', (-3, 3, 5), (6, 9, 1), R).box('body', (-2, -21, -8), (4, 5, 2), G('ff4060')); [m.box('head', (x, -13 - (abs(x + .5) < 2) * 2, -6), (1, 4 + (abs(x + .5) < 2) * 2, 1), GOLD) for x in (-5, -1, 0, 4)]; m.box('head', (-1, -5, -8.4), (2, 1, 1), M('301010')).box('head', (4.6, -2, -3), (1, 3, 1), GOLD); m.box('right_arm', (-9, -6, -4.5), (10, 5, 9), GOLD).box('right_arm', (-6, -10, -1), (2, 4, 2), BONE).box('left_arm', (0, -4, -3.4), (7, 4, 7), M('6a3828', 'fur')); [m.box('body', (x, -1, -5.6), (3, 3, 1), G('60ffb0') if x == -1 else GOLD) for x in (-6, -1, 4)]; [m.box(l, (-3.4, 10, -3.8), (7, 4, 7), GOLD) for l in ('right_leg', 'left_leg')]; m.box('weapon', (-3.6, -2, -20), (7, 4, 7), M('8a2020', 'metal'))
@detail(elbow=5, knee=None)
def d_fire_djinn(m):
    E = G('ffd040'); m.box('head', (-1, -19, -3), (3, 7, 1), M('8030c0', 'fur', '40ffff')).box('head', (-6, -4, -1), (2, 4, 2), GOLD).box('head', (4, -4, -1), (2, 4, 2), GOLD).box('body', (-2, 3, -3.6), (4, 3, 1), G('40ffff')); [m.part(f'fl{i}', (x, 0, 3), (-28, 0, r), 'body').box(f'fl{i}', (-1.5, -h, 0), (3, h, 2), G('ff8020')) for i, (x, r, h) in enumerate(((-5, -28, 8), (0, 0, 11), (5, 28, 8)))]; m.part('lamp', (0, 12, -2), (0, 0, 0), 'left_arm').box('lamp', (-3, 0, -2), (6, 3, 5), GOLD).box('lamp', (-1, -2, -1), (2, 2, 2), GOLD).box('lamp', (-1, 1, -5), (2, 1, 3), GOLD).box('lamp', (-1, -2, -6), (2, 3, 2), E); m.box('right_arm', (-2.5, 10, -3), (5, 3, 6), E)
@detail(**NO)
def d_lava_serpent(m):
    E, K = G('ffb030'), M('201418', 'stone'); [m.part(f'fri{s}', (s * 5, -2, -2), (0, s * 40, 0), 'head').box(f'fri{s}', (0 if s > 0 else -7, -6, 0), (7, 11, 1), M('a02c10', 'membrane', 'ffb030')).box(f'fri{s}', (0 if s > 0 else -8, -7, 0), (8, 1, 1), K) for s in (-1, 1)]; [m.box(f'seg{i}', (s * (5.5 - i / 2) - 1, -1, 2), (2, 2, 3), K) for i in range(5) for s in (-1, 1)]; m.box('seg5', (-3, -1, 7), (6, 2, 4), E).box('seg5', (-1, -1, 11), (2, 2, 4), E); [m.box('jaw', (x, -2, -10), (1, 2, 1), BONE) for x in (-4, 3)]; m.box('head', (-2, -7, -8), (4, 2, 7), K)
@detail(**H_)
def d_gate_sentry(m):
    A, E, V = M('302860', 'metal', '70a0ff'), G('70a0ff'), Mat('8050ff', 'void', 'd0c0ff', glow=True); m.box('head', (-4, -14, 0), (8, 4, 1), V).box('head', (-7, -12, -1.5), (1, 5, 3), E).box('head', (6, -12, -1.5), (1, 5, 3), E).box('body', (-5, 9, -3), (10, 3, 6), A); [m.box('body', (x, 12, -3), (4, 8, 1), A) for x in (-5, 1)]; shield(m, M('302860', 'rune', '70a0ff'), E, 9, 1, 2); m.box('shield', (.8, -5, -3), (1, 10, 5), V); [m.box(l, (-2.6, 6, -2.8), (5, 6, 5), A) for l in ('right_leg', 'left_leg')]; m.box('weapon', (-.5, -5, -21), (1, 10, 2), E); m.box('body', (-4.4, 1, -2.8), (3, 2, 1), E).box('body', (1.4, 1, -2.8), (3, 2, 1), E)
# ---- nivel 4
@detail(elbow=8, knee=None)
def d_faceless(m):
    S, V = M('dcd4e0'), M('302040', 'tatter', 'e0b0ff'); m.box('head', (-5, -11, 0), (10, 16, 5), V).box('head', (-5, -12, -3), (10, 2, 7), V).box('head', (-.5, -10, -4.3), (1, 7, 1), M('8a7a98')).box('head', (.5, -4, -4.3), (1, 3, 1), M('8a7a98')); m.part('crown', (0, -12, 0), parent='head'); [m.box('crown', (x, -h, z), (1, h, 1), GOLD) for x, z, h in ((-4, -3, 3), (-1.5, -4, 5), (1, -4, 4), (3.4, -3, 2))]; cape(m, V, 26, 12, 2, -5); m.box('body', (-5, -1, -3), (10, 3, 6), M('7a4a90', 'fur', 'e0b0ff')); m.part('mask', (0, 5, -2.6), (0, 0, 8), 'body').box('mask', (-2.5, -3, -1), (5, 6, 1), M('f8f0f8'), face=lambda px, w, h: [px(x, 2, 'c050ff', True) for x in (1, 3)] + [px(x, 4, 'a04060') for x in (1, 2, 3)])
@detail(elbow=3, knee=None)
def d_chess_pawn(m):
    W, K, E = M('e8e8e8', 'stone'), M('24242e', 'stone'), G('ffffff'); [m.box('body', (x * 2.8 - 1.4, -3.2, -7.4), (3, 3, 1), W if x % 2 else K) for x in range(-2, 3)]; m.box('head', (-5.4, -4, -5.4), (11, 2, 11), W).box('head', (-1, -14, -1), (2, 3, 2), E).box('body', (-1, -14, -4), (2, 6, 1), E).box('body', (-4.2, -10, -4.2), (3, 4, 1), M('5a5a68', 'stone')); m.box('right_arm', (-2.5, -3, -2.5), (5, 4, 5), W).box('shield', (1, -4, -3), (1, 6, 1), E).box('weapon', (-1.5, -2, -14), (3, 4, 1), K)
@detail(**NO)
def d_chess_knight(m):
    W, E = M('e8e0c8', 'stone'), G('ffd060'); [m.box('body', (x * 4 - 2, -4.1, -10.4), (4, 4, 1), W if x % 2 else M('1c1c26', 'stone')) for x in range(-2, 3)]; [m.box('neckc', (-2, -21 + i * 4, 5 + i % 2), (4, 3, 4), W) for i in range(5)]; m.box('head', (-1, -12, -5), (2, 3, 8), W).box('head', (-1.5, -5, -9), (3, 2, 1), E).box('head', (-4, -1, -14.4), (8, 2, 2), GOLD).box('head', (-2.6, -2, -14.4), (1, 1, 1), E).box('head', (1.6, -2, -14.4), (1, 1, 1), E); m.box('neckc', (-5.5, -4, -6), (11, 5, 12), GOLD).box('neckc', (-2, -11, -5.6), (4, 5, 1), E); [m.box('neckc', (s * 5 - .5, -12, -2), (1, 6, 1), GOLD) for s in (-1, 1)]; m.part('lance', (7, -10, 0), (0, 0, 0), 'body').box('lance', (-1, -1, -18), (2, 2, 26), WOOD).box('lance', (-2, -2, -3), (4, 4, 2), GOLD).box('lance', (-.5, -.5, -26), (1, 1, 8), E)
@detail(**B_)
def d_sculk_howler(m):
    B, E = M('d8e0d0', 'bone', '30f0f0'), G('30f0f0'); [m.box('body', (s * 5 - 2, -19 + i * 3, -6.8), (4, 1, 2), B) for s in (-1, 1) for i in range(3)]; m.box('head', (-5, 1, -6.6), (10, 4, 6), M('0c4a54', 'void', '30f0f0')); [m.box('head', (x, 0, -7), (1, 3, 1), B) for x in (-4, -1, 2, 4)]; [m.box(a, (x + i * 2.5, 20, -6), (2, 4, 3), B) for a, x in (('right_arm', -7), ('left_arm', -.5)) for i in range(3)]; [m.part(f'tent{i}', (x, -21, 5), (30, 0, r), 'body').box(f'tent{i}', (-1, -h, -1), (2, h, 2), M('083840', 'void', '30f0f0')).box(f'tent{i}', (-1, -h - 2, -1), (2, 2, 2), E) for i, (x, r, h) in enumerate(((-7, -30, 7), (-2, -8, 10), (3, 14, 8), (7, 36, 5)))]
@detail(**W_)
def d_paradox(m):
    O, E = M('ffe8b0', 'gold', '6a5a90'), G('ffe8b0'); m.box('head', (-5.5, -9.6, -4.8), (11, 2, 3), O).box('head', (-5.5, -1.4, -4.8), (11, 2, 3), O).box('head', (-6, -8, -4.6), (2, 7, 3), O).box('head', (4, -8, -4.6), (2, 7, 3), O); m.part('hg', (0, 4, -4), parent='body').box('hg', (-2, -2, -1), (4, 1, 2), O).box('hg', (-1.5, -1, -.8), (3, 2, 2), M('c8e0ff', 'crystal')).box('hg', (-.5, 1, -.8), (1, 1, 2), E).box('hg', (-1.5, 2, -.8), (3, 2, 2), E).box('hg', (-2, 4, -1), (4, 1, 2), O); m.part('weapon', (-1, 12, 0), parent='right_arm').box('weapon', (-.5, -.5, -14), (1, 1, 18), O).box('weapon', (-1.5, -1.5, -11), (3, 3, 3), DARK).box('weapon', (-1, -1, -18), (2, 2, 4), E); m.part('hand2', (1, 12, 0), parent='left_arm').box('hand2', (-.5, -.5, -8), (1, 1, 10), O).box('hand2', (-1.5, -1, -10), (3, 2, 2), O); m.box('body', (-5, -1.4, -3.6), (10, 2, 7), O)
@detail(**NO)
def d_sun_fragment(m):
    K = M('4a1c10', 'lava', 'ffb030'); [m.box('head', o, s, K) for o, s in (((-8, -8, -8), (5, 5, 5)), ((3, 2, -8), (5, 6, 4)), ((-8, 3, 1), (5, 5, 7)), ((3, -8, 2), (5, 5, 6)))]; m.box('head', (-5, -4, -7.8), (4, 1, 1), M('c04000')).box('head', (1, -4, -7.8), (4, 1, 1), M('c04000')); [m.part(f'cor{i}', (0, 0, 4), (0, 0, i * 90 + 22), 'head').box(f'cor{i}', (-2.5, -11, 0), (5, 4, 1), G('ff6010')) for i in range(4)]
@detail(**NO)
def d_architect_drone(m):
    B, Y = M('3060e0', 'metal', 'c0d8ff'), M('f0b830', 'wood', '3a3a40'); m.box('head', (-4, -4, -7), (8, 8, 2), B).box('head', (-2, -2, -8), (4, 4, 1), G('90d0ff')).box('head', (-1, -1, -8.4), (2, 2, 1), M('0a1a50')).box('head', (-6, -6, -6), (3, 3, 3), GOLD).box('head', (3, -6, -6), (3, 3, 3), GOLD); m.part('weapon', (7, 0, 0), (-60, 0, 0), 'head').box('weapon', (-1, -1, -9), (2, 2, 14), Y).box('weapon', (-.5, -.5, -12), (1, 1, 3), DARK).box('weapon', (-1, -1, 5), (2, 2, 2), M('f090a0')); m.part('plan', (-9, 2, -3), (0, 24, 8), 'head').box('plan', (-3, -5, 0), (6, 9, 1), Mat('2050d0', 'skin', glow=True), face=lambda px, w, h: [px(x, y, 'd0e8ff', True) for x in range(1, 5) for y in range(2, 7) if x in (1, 4) or y in (2, 6)]).box('plan', (-3.5, -6, -.5), (7, 1, 2), GOLD).box('plan', (-3.5, 4, -.5), (7, 1, 2), GOLD)
def unfight(m):
    """Infla un pelo las cajas con caras coplanarias solapadas: evita el parpadeo (z-fighting)."""
    G0, done = {}, {}
    for p in m.order:
        q = m.parts[p]; g, o = G0.get(q['parent'], (None, (0, 0, 0))); G0[p] = (g, tuple(o[i] + q['pivot'][i] for i in range(3))) if not any(q['rot']) else (p, (0, 0, 0)); g, o = G0[p]; L = done.setdefault(g, []); out = []
        for c in q['cubes']:
            f = c['inflate']; lo, hi = [o[i] + c['o'][i] for i in range(3)], [o[i] + c['o'][i] + c['s'][i] for i in range(3)]
            def hit(f):
                for l2, h2, f2 in L:
                    for a in range(3):
                        if (abs(lo[a] - f - l2[a] + f2) < .025 or abs(hi[a] + f - h2[a] - f2) < .025) and all(min(hi[b], h2[b]) - max(lo[b], l2[b]) > .05 for b in range(3) if b != a): return True
            for k in range(14):
                if not hit(f + k * .03): f += k * .03; break
            L.append((lo, hi, f)); out.append(dict(c, inflate=round(f, 3)))
        q['cubes'] = out
    return m
FLY = {'lantern_moth', 'amber_wasp', 'storm_jelly', 'siren', 'stymphalian', 'bone_wyvern', 'blood_bat', 'fire_djinn', 'sun_fragment', 'architect_drone'}
def ground(m):
    """Apoya en y=24 la esquina mas baja del modelo (los que vuelan se quedan a su altura)."""
    if m.name in FLY: return m
    def ap(r, v):
        x, y, z = v; a, b, c = map(math.radians, r); y, z = y * math.cos(a) - z * math.sin(a), y * math.sin(a) + z * math.cos(a); x, z = x * math.cos(b) + z * math.sin(b), z * math.cos(b) - x * math.sin(b)
        return x * math.cos(c) - y * math.sin(c), x * math.sin(c) + y * math.cos(c), z
    low = -99
    for p in m.order:
        for c in m.parts[p]['cubes']:
            for k in range(8):
                v, q = [c['o'][i] + c['s'][i] * (k >> i & 1) for i in range(3)], p
                while q: P = m.parts[q]; v = [a + b for a, b in zip(ap(P['rot'], v), P['pivot'])]; q = P['parent']
                low = max(low, v[1])
    for P in m.parts.values():
        if not P['parent']: P['pivot'] = [P['pivot'][0], P['pivot'][1] - (low - 24), P['pivot'][2]]
    return m
def _finish(name, f):
    d, kw = SPEC[name]
    def g(): m = f(); d(m); return unfight(ground(joints(m, **kw)))
    g.__name__ = name; g.__doc__ = f.__doc__; return g
globals().update({k: _finish(k, globals()[k]) for k in SPEC})
COMMON = [v for k, v in list(globals().items()) if callable(v) and k in __import__('ruins').CID]
