"""Modelos de las 34 criaturas. -Y es arriba, el suelo esta en y=24, el frente mira a -Z."""
from modelkit import Model, Mat

def eyes(col, y=.45, size=1, gap=.25, mouth=None, dark='0a0610', tall=1, brow=None):
    def f(px, w, h):
        ey = int(h * y); a = int(w * (.125 if size > 1 else gap))
        for ox in (a, w - a - size):
            for i in range(size):
                for j in range(tall): px(ox + i, ey + j, col, True)
            px(ox - 1 if ox < w / 2 else ox + size, ey, dark)
            for i in range(size): px(ox + i, ey + tall, dark)
            if brow:
                for i in range(-1, size + 1): px(ox + i, ey - 1, brow)
        if mouth:
            my = min(h - 1, ey + tall + 2)
            for x in range(a, w - a):
                px(x, my, dark if (x % 2) else mouth); 
                if my + 1 < h: px(x, my + 1, mouth if (x % 2) else dark)
    return f
def skull(col):
    def f(px, w, h):
        for ox in (1, w - 3):
            for i in range(2):
                for j in range(2): px(ox + i, h // 2 - 1 + j, '0b0710')
        px(2, h // 2 - 1, col, True); px(w - 3, h // 2 - 1, col, True)
        px(w // 2, h // 2 + 1, '140c18'); px(w // 2 - 1, h // 2 + 1, '140c18')
        for x in range(1, w - 1): px(x, h - 2, '1a1016' if x % 2 else 'd8cdb0')
    return f
def multi(col, pts):
    def f(px, w, h):
        for x, y in pts: px(x, y, col, True)
    return f
def visor(col, y=.45):
    def f(px, w, h):
        r = int(h * y)
        for x in range(1, w - 1): px(x, r, col if x not in (w // 2, w // 2 - 1) else '08060c', x not in (w // 2, w // 2 - 1)); px(x, r - 1, '0c0a12'); px(x, r + 1, '0c0a12')
        for y2 in range(r + 2, h - 1):
            px(w // 2, y2, '0c0a12')
            if y2 % 2: px(w // 2 - 2, y2, '0c0a12'); px(w // 2 + 2, y2, '0c0a12')
    return f
def emblem(col):
    def f(px, w, h):
        c = w // 2
        for i in range(-2, 2):
            px(c + i, h // 3 + abs(i), col, True); px(c + i, h // 3 + 3 - abs(i) + 1, col, True)
    return f

def humanoid(n, skin, body, limb, face, legs=None, thin=False, aw=4, jaw=None):
    m = Model(n); legs = legs or limb; w = 2 if thin else 4
    m.part('head', (0, 0, 0)).box('head', (-4, -8, -4), (8, 8, 8), skin, face=face)
    m.part('body', (0, 0, 0)).box('body', (-4, 0, -2), (8, 12, 4), body)
    aw = 2 if thin else aw
    m.part('right_arm', (-5, 2, 0)).box('right_arm', (1 - aw, -2, -aw / 2), (aw, 12, aw), limb)
    m.part('left_arm', (5, 2, 0)).box('left_arm', (-1, -2, -aw / 2), (aw, 12, aw), limb)
    m.part('right_leg', (-2, 12, 0)).box('right_leg', (-w / 2, 0, -w / 2), (w, 12, w), legs)
    m.part('left_leg', (2, 12, 0)).box('left_leg', (-w / 2, 0, -w / 2), (w, 12, w), legs)
    return m
def brute(n, body, limb, face, headm=None, hw=8, belly=None):
    m = Model(n)
    m.part('body', (0, 12, 0)).box('body', (-9, -22, -6), (18, 13, 11), body).box('body', (-6, -9, -4), (12, 7, 8), belly or body)
    m.part('head', (0, -7, -5)).box('head', (-hw / 2, -7, -6), (hw, 8, 7), headm or limb, face=face)
    m.part('right_arm', (-9, -7, 0)).box('right_arm', (-6, -3, -3), (6, 13, 6), limb).box('right_arm', (-7, 10, -4), (8, 11, 8), body)
    m.part('left_arm', (9, -7, 0)).box('left_arm', (0, -3, -3), (6, 13, 6), limb).box('left_arm', (-1, 10, -4), (8, 11, 8), body)
    m.part('right_leg', (-4, 10, 0)).box('right_leg', (-3, 0, -3), (6, 14, 6), limb)
    m.part('left_leg', (4, 10, 0)).box('left_leg', (-3, 0, -3), (6, 14, 6), limb)
    return m
def quad(n, body, limb, face, L=16, W=8, H=8, leg=8, hs=(6, 6, 6), snout=None, neck=0, tail=8, tailm=None, headm=None):
    m = Model(n); top = 24 - leg
    m.part('body', (0, top, 0)).box('body', (-W / 2, -H, -L / 2), (W, H, L), body)
    m.part('head', (0, top - H + 2 - neck, -L / 2)).box('head', (-hs[0] / 2, -hs[1] / 2 - 1, -hs[2]), hs, headm or body, face=face)
    if snout:
        m.box('head', (-snout[0] / 2, 0, -hs[2] - snout[2]), (snout[0], snout[1] , snout[2]), limb)
        m.part('jaw', (0, snout[1], -hs[2] + 1), parent='head').box('jaw', (-snout[0] / 2, 0, -snout[2] - 1), (snout[0], 1, snout[2] + 1), limb)
    lw = max(2, W // 3)
    for nm, x, z in (('leg0', -1, -1), ('leg1', 1, -1), ('leg2', -1, 1), ('leg3', 1, 1)):
        m.part(nm, (x * (W / 2 - lw / 2), top - 1, z * (L / 2 - lw / 2 - 1))).box(nm, (-lw / 2, 0, -lw / 2), (lw, leg + 1, lw), limb)
    if tail:
        s = max(2, W // 4); k = tail // 2
        m.part('tail0', (0, top - H + 2, L / 2 - 1), (20, 0, 0)).box('tail0', (-s / 2, -s / 2, 0), (s, s, k), tailm or limb)
        m.part('tail1', (0, 0, k), (10, 0, 0), 'tail0').box('tail1', (-s / 2 + .5, -s / 2 + .5, 0), (max(1, s - 1), max(1, s - 1), k), tailm or limb)
    return m
def arthro(n, body, limb, face, legs=8, ab=(10, 8, 12), th=(6, 6, 6), hd=(8, 7, 7), span=15, y=15, fang=True, abm=None):
    m = Model(n)
    m.part('body', (0, y, 0)).box('body', (-th[0] / 2, -th[1] / 2, -th[2] / 2), th, body)
    m.part('abdomen', (0, y, th[2] / 2)).box('abdomen', (-ab[0] / 2, -ab[1] / 2 - 1, 0), ab, abm or body)
    m.part('head', (0, y, -th[2] / 2)).box('head', (-hd[0] / 2, -hd[1] / 2, -hd[2]), hd, body, face=face)
    if fang:
        m.box('head', (-3, hd[1] / 2 - 1, -hd[2] - 2), (2, 4, 2), limb).box('head', (1, hd[1] / 2 - 1, -hd[2] - 2), (2, 4, 2), limb)
    per = legs // 2
    for i in range(per):
        yaw = (i - (per - 1) / 2) * 26; z = (i - (per - 1) / 2) * 2
        L = span // 2 + 1
        for side, nm in ((-1, f'leg{2 * i}'), (1, f'leg{2 * i + 1}')):
            m.part(nm, (side * th[0] / 2, y, z), (0, side * -yaw, side * -28)).box(nm, (0 if side > 0 else -L, -1, -1), (L, 2, 2), limb)
            drop = 24 - y + L // 2 - 1
            m.part(nm + 'b', (side * L, 0, 0), (0, 0, side * 28), nm).box(nm + 'b', (-1, -1, -1), (2, drop, 2), limb)
    return m
def wraith(n, robe, skin, face, hood=None, arm=None):
    m = Model(n)
    m.part('head', (0, 0, 0)).box('head', (-4, -8, -4), (8, 8, 8), skin, face=face)
    if hood: m.box('head', (-5, -9, -3), (10, 10, 8), hood).box('head', (-5, -10, -5), (10, 2, 9), hood)
    m.part('body', (0, 0, 0)).box('body', (-4, 0, -3), (8, 10, 6), robe)
    m.part('skirt', (0, 10, 0)).box('skirt', (-5, 0, -4), (10, 9, 8), robe)
    m.part('skirt2', (0, 8, 1), (8, 0, 0), 'skirt').box('skirt2', (-4, 0, -3), (8, 7, 6), robe)
    m.part('right_arm', (-5, 2, 0)).box('right_arm', (-3, -2, -2), (4, 9, 4), robe).box('right_arm', (-2, 7, -1), (2, 6, 2), arm or skin)
    m.part('left_arm', (5, 2, 0)).box('left_arm', (-1, -2, -2), (4, 9, 4), robe).box('left_arm', (0, 7, -1), (2, 6, 2), arm or skin)
    return m
def horns(m, mat, x=4, y=-7, up=6, w=2, part='head', out=3, z=-1):
    for s, nm in ((-1, 'horn_r'), (1, 'horn_l')):
        m.part(nm, (s * x, y, z), (0, 0, s * 35), part).box(nm, (-w / 2, -out - 1, -w / 2), (w, out + 1, w), mat)
        m.part(nm + '2', (0, -out, 0), (-20, 0, s * -45), nm).box(nm + '2', (-w / 2 + .5, -up, -w / 2 + .5), (max(1, w - 1), up, max(1, w - 1)), mat)
    return m
def pauldrons(m, mat, sz=6, y=-4, spike=None):
    for a, s in (('right_arm', -1), ('left_arm', 1)):
        m.box(a, (-sz + 2 if s < 0 else -2, y, -sz / 2), (sz, 5, sz), mat)
        if spike: m.box(a, (-3 if s < 0 else 1, y - 4, -1), (2, 4, 2), spike)
    return m
def crown(m, mat, gem=None, y=-8, r=4, k=5):
    m.box('head', (-r - .5, y - 1, -r - .5), (2 * r + 1, 2, 2 * r + 1), mat)
    for x, z in ((-r, -r), (r - 1, -r), (-r, r - 1), (r - 1, r - 1)): m.box('head', (x, y - k, z), (1, k - 1, 1), mat)
    m.box('head', (-1, y - k - 1, -r - 1), (2, k + 1, 1), gem or mat); return m
def cape(m, mat, h=18, w=10, z=2, y=0):
    m.part('cape', (0, y, z), (6, 0, 0)).box('cape', (-w / 2, 0, 0), (w, h, 1), mat); return m
def weapon(m, kind, handle, blade, arm='right_arm', x=-1, y=9, L=16):
    """Arma sujeta en la mano, apunta hacia delante."""
    m.part('weapon', (x, y, 0), (0, 0, 0), arm)
    if kind == 'sword': m.box('weapon', (-.5, -1, -4), (1, 2, 8), handle).box('weapon', (-.5, -3, -5), (1, 6, 1), handle).box('weapon', (-.5, -1.5, -5 - L), (1, 3, L), blade)
    if kind == 'scythe': m.box('weapon', (-.5, -.5, -L), (1, 1, L + 8), handle).box('weapon', (-.5, -1, -L - 2), (1, 3, 3), blade).box('weapon', (-.5, 2, -L - 1), (1, 9, 2), blade).box('weapon', (-.5, 9, -L + 1), (1, 4, 2), blade)
    if kind == 'hammer': m.box('weapon', (-.5, -.5, -L), (1, 1, L + 6), handle).box('weapon', (-3, -5, -L - 5), (6, 10, 6), blade)
    if kind == 'spear': m.box('weapon', (-.5, -.5, -L), (1, 1, L + 12), handle).box('weapon', (-.5, -1.5, -L - 6), (1, 3, 6), blade)
    if kind == 'staff': m.box('weapon', (-.5, -.5, -L), (1, 1, L + 10), handle).box('weapon', (-2, -2, -L - 4), (4, 4, 4), blade)
    return m
def wings(m, mat, bone, w=16, h=14, z=2, y=2, part='body'):
    for s, nm in ((-1, 'wing_r'), (1, 'wing_l')):
        m.part(nm, (s * 2, y, z), (0, s * -20, 0), part).box(nm, (-w if s < 0 else 0, -1, 0), (w, 2, 1), bone).box(nm, (-w if s < 0 else 0, 1, 0), (w, h, 1), mat)
    return m
def orbiters(m, mat, n=4, r=11, y=8, s=(2, 6, 2)):
    m.part('orbit', (0, y, 0))
    import math
    for i in range(n):
        a = 2 * math.pi * i / n
        m.part(f'shard{i}', (round(math.cos(a) * r, 2), 0, round(math.sin(a) * r, 2)), (0, 0, 0), 'orbit').box(f'shard{i}', (-s[0] / 2, -s[1] / 2, -s[2] / 2), s, mat)
    return m

BONE = Mat('d9cfae', 'bone'); RIBS = Mat('d0c5a2', 'ribs'); OLD = Mat('a89a78', 'bone')
IRON = Mat('7d8390', 'metal', 'b8c4d8'); DARK = Mat('3a3b48', 'metal', '7a7f98'); GOLD = Mat('d8a02c', 'gold', '7a1f2e')
WOOD = Mat('6b4a2c', 'wood', '3f7a34'); ICE = Mat('8fd4f2', 'crystal'); ICEG = Mat('a8ecff', 'crystal', glow=True)
FROST = Mat('5f87ad', 'metal', 'cdf3ff'); LAVA = Mat('3b2420', 'lava', 'ff8a1e'); VOID = Mat('241536', 'void', 'c05cff')
VOIDG = Mat('b45cff', 'crystal', glow=True); STORM = Mat('5a6478', 'rune', '7fe0ff'); STORMG = Mat('9be8ff', 'crystal', glow=True)
SOUL = Mat('2a3a40', 'rune', '45f0e0'); SOULG = Mat('56f5e6', 'crystal', glow=True); OBS = Mat('2c2440', 'crackstone', 'a24dff')

def crypt_stalker():
    m = humanoid('crypt_stalker', Mat('8b9480', 'wrap'), Mat('6f6a58', 'wrap'), Mat('7d806a', 'wrap'), eyes('b6ff4a', mouth='d8d0b0', size=2), aw=3)
    m.part('hump', (0, 2, 2), (15, 0, 0)).box('hump', (-3, -2, 0), (6, 8, 3), Mat('5a5546', 'wrap'))
    for a, x in (('right_arm', -2), ('left_arm', -1)): m.box(a, (x, 10, -2), (1, 5, 1), BONE).box(a, (x + 2, 10, -2), (1, 5, 1), BONE)
    return m
def bone_reaver():
    m = humanoid('bone_reaver', BONE, RIBS, BONE, skull('ff4030'), thin=True)
    m.box('head', (-5, -9, -3), (10, 9, 8), Mat('3a2030', 'tatter')); cape(m, Mat('4a2438', 'tatter'), h=16)
    return weapon(horns(m, OLD, up=5), 'scythe', Mat('4a3424', 'wood'), Mat('c8ccd6', 'metal'), x=0, L=15)
def grave_brute():
    m = brute('grave_brute', Mat('5f7355', 'stone', '88a060'), Mat('71865f', 'skin'), eyes('ffd23a', mouth='e0d8b0', size=2, brow='38452f'))
    m.box('body', (-6, -26, 0), (4, 6, 3), Mat('8a8c90', 'stone')).box('body', (2, -28, -1), (5, 8, 3), Mat('8a8c90', 'stone')).box('body', (-7, -2, -5), (14, 5, 10), Mat('4a3424', 'tatter')); return m
def plague_rat():
    m = quad('plague_rat', Mat('5d5344', 'fur'), Mat('a8787a', 'skin'), eyes('c8ff30'), L=12, W=6, H=6, leg=3, hs=(5, 5, 5), snout=(3, 2, 3), tail=14)
    m.box('head', (-5, -6, -2), (3, 4, 1), Mat('a8787a')).box('head', (2, -6, -2), (3, 4, 1), Mat('a8787a')).box('body', (-2, -8, -2), (3, 2, 3), Mat('8ac020', glow=True)).box('body', (0, -7, 3), (3, 2, 2), Mat('8ac020', glow=True)); return m
def weaver():
    m = arthro('weaver', Mat('3b2f4a', 'chitin', 'd04060'), Mat('56406a', 'chitin'), multi('ff3050', [(1, 2), (3, 1), (4, 1), (6, 2), (2, 4), (5, 4)]), abm=Mat('46305a', 'scale'))
    m.box('abdomen', (-2, -6, 3), (4, 2, 6), Mat('d04060', 'chitin')); return m
def broodling():
    return arthro('broodling', Mat('6a4a5e', 'chitin', 'ff8098'), Mat('8a6076', 'chitin'), multi('ff90a0', [(1, 1), (3, 1), (0, 2), (4, 2)]), ab=(6, 5, 6), th=(3, 3, 3), hd=(5, 4, 4), span=8, y=20, fang=False)
def dire_wolf():
    m = quad('dire_wolf', Mat('4a4e5a', 'fur'), Mat('34363f', 'fur'), eyes('ffb020', y=.35, size=1), L=18, W=8, H=9, leg=10, hs=(7, 7, 6), snout=(4, 3, 5), tail=12, neck=1)
    m.box('body', (-5, -10, -8.5), (10, 11, 8), Mat('6a7080', 'fur')).box('head', (-3, -7, -3), (2, 3, 2), Mat('34363f')).box('head', (1, -7, -3), (2, 3, 2), Mat('34363f')); return m
def thorn_ent():
    m = brute('thorn_ent', Mat('6b4a2c', 'wood', '4f8a34'), Mat('5a3e26', 'wood', '4f8a34'), eyes('a8ff50', size=2, mouth='2a1a0c', brow='3a2614'))
    L = Mat('3f7a34', 'moss', '74b04a')
    m.box('head', (-6, -12, -8), (12, 6, 11), L).box('body', (-11, -25, -7), (7, 6, 12), L).box('body', (5, -24, -6), (6, 5, 10), L)
    for i, x in enumerate((-6, -1, 4)): m.box('body', (x, -20 + i * 3, 5), (1, 1, 5), Mat('c8b080'))
    return m
def sand_wraith():
    m = wraith('sand_wraith', Mat('c8a468', 'tatter'), Mat('3a2a1c'), eyes('ffe060', size=2), Mat('b08c50', 'cloth', '6e2e8a'), Mat('d8bc80', 'wrap'))
    return orbiters(m, Mat('d8bc80', 'stone'), 3, 9, 6, (2, 2, 2))
def scarab():
    m = arthro('scarab', Mat('1f5a6a', 'metal', 'e8c040'), Mat('24303a', 'chitin'), eyes('ffc020', size=1), legs=6, ab=(14, 9, 14), th=(10, 6, 4), hd=(8, 5, 5), span=9, y=17, fang=False, abm=Mat('20808a', 'metal', 'ffe070'))
    m.part('hornf', (0, -2, -5), (-35, 0, 0), 'head').box('hornf', (-1, -1, -8), (2, 2, 8), GOLD).box('hornf', (-3, -1, -10), (2, 2, 3), GOLD).box('hornf', (1, -1, -10), (2, 2, 3), GOLD); return m
def frost_knight():
    m = humanoid('frost_knight', FROST, FROST, FROST, visor('b8f6ff')); pauldrons(m, FROST, spike=ICE); cape(m, Mat('28466e', 'tatter'))
    m.box('head', (-1, -12, -5), (2, 5, 9), ICE); weapon(m, 'sword', DARK, ICEG)
    m.part('shield', (3, 6, -1), (0, 0, 0), 'left_arm').box('shield', (0, -7, -5), (1, 14, 10), FROST).box('shield', (1, -2, -2), (1, 4, 4), ICEG); return m
def frost_shade():
    m = wraith('frost_shade', Mat('9cc8e4', 'tatter'), Mat('d8f2fc', 'crystal'), eyes('2060ff', size=2, mouth='ffffff'), None, ICE)
    for x, h in ((-4, 4), (-2, 6), (0, 8), (2, 5)): m.box('head', (x, -8 - h, -1), (2, h, 2), ICE)
    return orbiters(m, ICEG, 4, 10, 8, (2, 5, 2))
def bog_lurker():
    m = quad('bog_lurker', Mat('46582e', 'scale'), Mat('5c6e3a', 'scale'), eyes('ffe030', y=.1), L=22, W=12, H=7, leg=4, hs=(10, 5, 7), snout=(8, 2, 9), tail=18, tailm=Mat('46582e', 'scale'))
    for z in (-8, -4, 0, 4, 8): m.box('body', (-4, -9, z), (2, 2, 2), Mat('2f3e1e')).box('body', (2, -9, z), (2, 2, 2), Mat('2f3e1e'))
    return m
def bog_witch():
    m = wraith('bog_witch', Mat('3e3052', 'cloth', '88b030'), Mat('7a9a4e'), eyes('ff50d0', mouth='e8e0a0'), None)
    m.box('head', (-1, -4, -6), (2, 3, 2), Mat('6a8a40')).box('head', (-7, -9, -7), (14, 1, 14), Mat('2a2038', 'cloth', '88b030')).box('head', (-4, -13, -4), (8, 4, 8), Mat('2a2038', 'cloth', '88b030')).box('head', (-2, -17, -1), (4, 4, 4), Mat('2a2038', 'cloth')).box('head', (0, -19, 1), (2, 2, 3), Mat('2a2038'))
    return weapon(m, 'staff', WOOD, Mat('90e030', 'crystal', glow=True), L=10)
def storm_harpy():
    F = Mat('4f6a9a', 'fur'); m = humanoid('storm_harpy', Mat('c8a890'), F, Mat('6a86b8', 'fur'), eyes('60f0ff', size=1, mouth='ffe080'), thin=True)
    m.box('head', (-1, -4, -6), (2, 2, 2), Mat('e0a030')).box('head', (-4, -11, -1), (8, 4, 6), F); wings(m, Mat('5a7ab4', 'membrane'), F, 18, 12)
    for l in ('right_leg', 'left_leg'): m.box(l, (-2, 11, -4), (1, 1, 4), GOLD).box(l, (1, 11, -4), (1, 1, 4), GOLD)
    m.part('tail0', (0, 11, 1), (40, 0, 0)).box('tail0', (-3, 0, 0), (6, 10, 1), Mat('5a7ab4', 'membrane')); return m
def storm_golem():
    m = brute('storm_golem', STORM, Mat('6f7a90', 'stone', '7fe0ff'), eyes('9ff4ff', size=2), hw=8)
    m.box('body', (-3, -19, -7), (6, 6, 1), STORMG); 
    for x in (-8, 5): m.box('body', (x, -30, -2), (3, 8, 3), STORMG)
    return m
def deep_crawler():
    m = Model('deep_crawler'); S = Mat('24404a', 'chitin', '30f0c0'); U = Mat('56808a', 'scale')
    m.part('head', (0, 18, -10)).box('head', (-5, -5, -8), (10, 9, 8), S, face=multi('40ffd0', [(1, 2), (3, 3), (6, 3), (8, 2), (2, 5), (7, 5)]))
    m.box('head', (-6, 1, -13), (2, 2, 7), BONE).box('head', (4, 1, -13), (2, 2, 7), BONE)
    prev = None
    for i in range(6):
        w = 10 - i; z = -10 if i == 0 else 7
        m.part(f'seg{i}', (0, 18 if i == 0 else 0, z), (0, 0, 0), prev).box(f'seg{i}', (-w / 2, -4 + i * .4, 0), (w, 8 - i // 2, 7), S if i % 2 == 0 else U)
        m.box(f'seg{i}', (-w / 2 - 4, 2, 2), (4, 1, 2), U).box(f'seg{i}', (w / 2, 2, 2), (4, 1, 2), U); prev = f'seg{i}'
    m.part('sting', (0, 0, 6), (50, 0, 0), prev).box('sting', (-1, -1, 0), (2, 2, 8), Mat('40ffd0', 'crystal', glow=True)); return m
def crystal_sentinel():
    C = Mat('c86ae0', 'crystal'); G = Mat('f0a0ff', 'crystal', glow=True); m = Model('crystal_sentinel')
    m.part('head', (0, 8, 0)).box('head', (-5, -5, -5), (10, 10, 10), Mat('5a5070', 'rune', 'f0a0ff'), face=eyes('ffd0ff', size=2, tall=2, y=.35))
    for i, (x, h, z) in enumerate(((-4, 7, -2), (-1, 11, -1), (2, 6, 0))): m.box('head', (x, -5 - h, z), (3, h, 3), C); m.box('head', (x, 5, z), (3, max(4, h - 1), 3), C)
    return orbiters(m, G, 6, 12, 8, (2, 8, 2))
def ember_hound():
    m = quad('ember_hound', LAVA, Mat('2c1c1a', 'lava', 'ff7010'), eyes('ffe040', y=.35), L=17, W=8, H=8, leg=10, hs=(7, 7, 6), snout=(4, 3, 5), tail=10, tailm=Mat('ff9020', 'crystal', glow=True), neck=1)
    F = Mat('ff8a18', 'crystal', glow=True)
    for z, h in ((-7, 5), (-3, 4), (1, 4), (5, 3)): m.box('body', (-1, -8 - h, z), (2, h, 3), F)
    return horns(m, Mat('1c1418'), x=3, y=-4, up=5)
def magma_brute():
    m = brute('magma_brute', LAVA, Mat('4a2a22', 'lava', 'ffb030'), eyes('fff080', size=2, mouth='ffb020'), Mat('2c1c1a', 'lava', 'ff7010'))
    F = Mat('ff8a18', 'crystal', glow=True); m.box('body', (-7, -27, -2), (4, 5, 4), F).box('body', (3, -28, -1), (4, 6, 4), F); return horns(m, Mat('1c1418'), x=4, y=-6)
def soul_reaper():
    m = wraith('soul_reaper', Mat('1c2a30', 'tatter'), BONE, skull('50fff0'), Mat('16222a', 'cloth', '45f0e0'), BONE); return weapon(m, 'scythe', DARK, SOULG, x=-1, y=11, L=15)
def hell_knight():
    H = Mat('5a1f24', 'metal', 'ffb040'); m = humanoid('hell_knight', H, H, H, visor('ffb020'), legs=DARK); pauldrons(m, DARK, spike=H); cape(m, Mat('8a2018', 'tatter')); horns(m, BONE, up=6)
    return weapon(m, 'sword', DARK, Mat('ff7a18', 'crystal', glow=True), L=18)
def void_walker():
    m = Model('void_walker')
    m.part('head', (0, -14, 0)).box('head', (-4, -8, -4), (8, 8, 8), VOID, face=eyes('e8a0ff', size=2, y=.5)); m.part('jaw', (0, 0, 2), parent='head').box('jaw', (-3, 0, -5), (6, 2, 6), VOID)
    m.part('body', (0, -14, 0)).box('body', (-4, 0, -2), (8, 14, 4), VOID).box('body', (-2, 4, -3), (4, 4, 1), VOIDG)
    for n, x in (('right_arm', -5), ('left_arm', 5)): m.part(n, (x, -12, 0)).box(n, (-1, -2, -1), (2, 28, 2), VOID).box(n, (-1.5, 24, -1.5), (3, 6, 3), VOIDG)
    for n, x in (('right_leg', -2), ('left_leg', 2)): m.part(n, (x, 0, 0)).box(n, (-1, 0, -1), (2, 24, 2), VOID)
    return orbiters(m, VOIDG, 3, 8, -20, (2, 2, 2))
def void_eye():
    m = Model('void_eye'); m.part('head', (0, 10, 0)).box('head', (-7, -7, -7), (14, 14, 14), Mat('d8c0e0', 'eye', 'a030ff'))
    m.box('head', (-8, -8, -6), (16, 5, 15), VOID)
    for i, (x, z) in enumerate(((-5, -3), (3, -3), (-5, 4), (3, 4), (-1, 1))): m.part(f'tent{i}', (x + 1, 7, z), parent='head').box(f'tent{i}', (-1, 0, -1), (2, 9 + i % 3 * 2, 2), VOID)
    return orbiters(m, VOIDG, 5, 14, 10, (2, 4, 2))
# --------------------------------------------------------------- jefes
def crypt_warden():
    A = Mat('6a6250', 'metal', 'b6ff4a'); m = humanoid('crypt_warden', BONE, RIBS, OLD, skull('b6ff4a')); m.box('body', (-5, -1, -3), (10, 8, 6), A)
    pauldrons(m, A, spike=BONE); crown(m, OLD, Mat('b6ff4a', 'crystal', glow=True)); cape(m, Mat('3e4a2e', 'tatter')); return weapon(m, 'hammer', DARK, Mat('7a7c80', 'rune', 'b6ff4a'), L=14)
def weaver_queen():
    m = arthro('weaver_queen', Mat('33203e', 'chitin', 'ff3060'), Mat('54305e', 'chitin'), multi('ff3060', [(1, 2), (3, 1), (6, 1), (8, 2), (2, 4), (7, 4), (4, 3), (5, 3)]), ab=(16, 13, 18), th=(9, 8, 8), hd=(10, 8, 8), span=22, y=11, abm=Mat('4a2450', 'rune', 'ff3060'))
    m.part('torso', (0, -3, -2), parent='head').box('torso', (-4, -12, -4), (8, 10, 5), Mat('54305e', 'chitin')).box('torso', (-3, -19, -5), (6, 7, 6), Mat('c8a0b8'), face=multi('ff3060', [(1, 3), (4, 3), (2, 2), (3, 2)]))
    m.box('torso', (-4, -22, -4), (1, 4, 1), GOLD).box('torso', (3, -22, -4), (1, 4, 1), GOLD).box('torso', (-1, -24, -5), (2, 5, 1), GOLD)
    for z in (3, 8, 13): m.box('abdomen', (-1, -12, z), (2, 5, 2), Mat('ff3060', 'crystal', glow=True))
    return m
def crimson_pharaoh():
    C = Mat('a01f2e', 'cloth', 'e8b030'); m = humanoid('crimson_pharaoh', Mat('c8b088', 'wrap'), C, Mat('c8b088', 'wrap'), eyes('ff3020', size=2)); m.box('head', (-5, -9, -3), (10, 9, 8), Mat('d8a02c', 'gold', '1f4a8a')).box('head', (-5, -10, -5), (10, 2, 10), Mat('d8a02c', 'gold', '1f4a8a')).box('head', (-5, 0, -4), (3, 6, 3), Mat('d8a02c', 'gold', '1f4a8a')).box('head', (2, 0, -4), (3, 6, 3), Mat('d8a02c', 'gold', '1f4a8a'))
    m.box('head', (-1, -12, -6), (2, 5, 2), GOLD).box('body', (-5, -1, -3), (10, 4, 6), GOLD).box('body', (-5, 11, -3), (10, 9, 6), C); cape(m, C, h=20); weapon(m, 'staff', GOLD, Mat('ff4030', 'crystal', glow=True), L=14)
    return orbiters(m, GOLD, 4, 13, 4, (3, 3, 3))
def glacial_king():
    m = humanoid('glacial_king', Mat('9fcbe6', 'crystal'), FROST, FROST, eyes('ffffff', size=2, mouth='d8f8ff')); m.box('head', (-4, -1, -5), (8, 7, 3), Mat('e8f6ff', 'fur')); m.box('body', (-5, -1, -3), (10, 9, 6), Mat('2f5a94', 'metal', 'cdf3ff'))
    pauldrons(m, ICE, 7, -5, ICEG); crown(m, ICEG, ICEG, k=8); cape(m, Mat('28466e', 'cloth', 'e8f6ff'), h=21, w=14); return weapon(m, 'sword', DARK, ICEG, L=20)
def mire_mother():
    S = Mat('3e5a34', 'scale'); m = quad('mire_mother', S, Mat('587046', 'scale'), eyes('ffe030', y=.2), L=24, W=16, H=12, leg=8, hs=(8, 6, 8), snout=(6, 2, 6), tail=22, tailm=S, neck=8)
    m.part('neckc', (0, 6, -9), (25, 0, 0)).box('neckc', (-3, -12, -3), (6, 14, 6), S)
    for s, n in ((-1, 'headr'), (1, 'headl')):
        m.part(n + 'n', (s * 6, 7, -8), (30, s * -35, s * 20)).box(n + 'n', (-2, -14, -2), (4, 15, 4), S)
        m.part(n, (0, -13, 0), (-30, 0, 0), n + 'n').box(n, (-3, -4, -7), (6, 5, 8), S, face=eyes('ffe030', y=.2)).box(n, (-2, -1, -11), (4, 2, 4), Mat('587046', 'scale'))
    for z in (-8, -3, 2, 7): m.box('body', (-1, -16, z), (2, 4, 3), Mat('9ae030', 'crystal', glow=True))
    m.box('body', (-8.5, -13, -10), (17, 3, 20), Mat('2f3e1e', 'moss', '6a9a3a')); return m
def storm_lord():
    m = humanoid('storm_lord', STORM, STORM, Mat('6f7a90', 'metal', '7fe0ff'), eyes('ffffff', size=2)); pauldrons(m, STORMG, 6, -4, STORMG); crown(m, IRON, STORMG, k=6); wings(m, Mat('4a68a8', 'membrane'), IRON, 22, 18)
    m.box('body', (-5, 11, -3), (10, 7, 6), Mat('2a3658', 'tatter')); weapon(m, 'spear', IRON, STORMG, L=16); return orbiters(m, STORMG, 4, 15, 6, (2, 6, 2))
def obsidian_colossus():
    m = brute('obsidian_colossus', OBS, Mat('3a3050', 'crackstone', 'a24dff'), eyes('e090ff', size=2, mouth='c060ff'), OBS)
    G = Mat('b868ff', 'crystal', glow=True); m.box('body', (-4, -20, -7), (8, 8, 1), G)
    for x, y, h in ((-10, -32, 10), (-5, -29, 7), (3, -31, 9), (8, -28, 6)): m.box('body', (x, y, 0), (3, h, 3), G)
    m.box('right_arm', (-9, 0, -2), (3, 8, 4), G).box('left_arm', (6, 0, -2), (3, 8, 4), G); return m
def forge_lord():
    K = Mat('2f2a30', 'lava', 'ff9a28'); m = brute('forge_lord', K, Mat('50302a', 'lava', 'ffc040'), visor('ffd040'), DARK); horns(m, GOLD, x=4, y=-6, up=8, w=3)
    m.box('body', (-10, -24, -7), (20, 4, 13), DARK).box('body', (-7, -3, -5), (14, 6, 10), Mat('7a3018', 'tatter'))
    for x in (-8, 4): m.box('body', (x, -31, 2), (4, 9, 4), Mat('ff8a18', 'crystal', glow=True))
    return weapon(m, 'hammer', DARK, Mat('3b2420', 'lava', 'ffb030'), x=-3, y=16, L=16)
def archlich():
    m = wraith('archlich', Mat('3a1040', 'cloth', '45f0e0'), BONE, skull('45fff0'), Mat('4a1450', 'cloth', 'e8b030'), BONE); crown(m, GOLD, SOULG, y=-10, k=6); m.box('body', (-5, -1, -4), (10, 4, 8), GOLD)
    cape(m, Mat('5a1a60', 'tatter'), h=20, w=12, z=3); weapon(m, 'staff', GOLD, SOULG, y=11, L=14); return orbiters(m, SOULG, 6, 14, 4, (2, 5, 2))
def void_devourer():
    m = brute('void_devourer', VOID, Mat('341a50', 'void', 'ff60d0'), None, VOID, hw=10); horns(m, Mat('e8d8f8', 'bone'), x=5, y=-6, up=10, w=3, out=5)
    def f(px, w, h):
        for x in (1, 2, w - 3, w - 2): px(x, 2, 'ff60d0', True); px(x, 3, 'ffffff', True)
        px(w // 2, 1, 'ff60d0', True); px(w // 2 - 1, 1, 'ff60d0', True)
        for x in range(1, w - 1): px(x, 5, 'f0e0ff' if x % 2 else '08030c'); px(x, 6, '08030c' if x % 2 else 'f0e0ff')
    m.parts['head']['cubes'][0]['face'] = f
    m.box('body', (-4, -19, -7), (8, 7, 1), Mat('ff80e0', 'crystal', glow=True)); wings(m, Mat('5a2a90', 'membrane'), VOID, 30, 24, z=5, y=-20)
    m.part('tail0', (0, 9, 4), (40, 0, 0)).box('tail0', (-3, -2, 0), (6, 5, 12), VOID); m.part('tail1', (0, 0, 11), (-15, 0, 0), 'tail0').box('tail1', (-2, -1, 0), (4, 4, 12), VOID); m.part('tail2', (0, 0, 11), (-15, 0, 0), 'tail1').box('tail2', (-2, -2, 0), (4, 5, 6), VOIDG)
    return orbiters(m, VOIDG, 6, 20, -2, (3, 7, 3))

REGULAR = [crypt_stalker, bone_reaver, grave_brute, plague_rat, weaver, broodling, dire_wolf, thorn_ent, sand_wraith, scarab, frost_knight, frost_shade, bog_lurker, bog_witch, storm_harpy, storm_golem, deep_crawler, crystal_sentinel, ember_hound, magma_brute, soul_reaper, hell_knight, void_walker, void_eye]
BOSSES = [crypt_warden, weaver_queen, crimson_pharaoh, glacial_king, mire_mother, storm_lord, obsidian_colossus, forge_lord, archlich, void_devourer]
if __name__ == '__main__':
    import sys
    from PIL import Image, ImageDraw
    from modelkit import preview
    for nm, lst in (('regular', REGULAR), ('bosses', BOSSES)):
        cols = 6 if nm == 'regular' else 5; W, H = 220, 260; rows = -(-len(lst) // cols); sh = Image.new('RGB', (W * cols, H * rows))
        for i, f in enumerate(lst):
            m = f(); img, _ = m.bake(); p = preview(m, img, W, H); ImageDraw.Draw(p).text((4, 4), f"{m.name} {m.tex}", fill=(255, 255, 255)); sh.paste(p, (i % cols * W, i // cols * H))
        sh.save(f'{sys.argv[1]}/{nm}.png')
