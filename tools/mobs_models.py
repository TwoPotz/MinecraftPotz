"""Modelos de las 34 criaturas. -Y es arriba, el suelo esta en y=24, el frente mira a -Z."""
import math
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

# ---------- piezas de escultura (rediseños) ----------
def art(rows, pal, at=None):
    """Dibuja un rostro o emblema con texto, centrado en la cara. pal: letra -> (color, brilla) o color."""
    def f(px, w, h):
        x0, y0 = at or ((w - len(rows[0])) // 2, (h - len(rows)) // 2)
        for y, r in enumerate(rows):
            for x, ch in enumerate(r):
                if ch in pal: c = pal[ch]; px(x0 + x, y0 + y, *(c if isinstance(c, tuple) else (c, False)))
    return f
def titan(n, hip, chest, waist, leg, arm, armL, CH, WA, AR, LE, legx=None, lean=0, spread=6, greave=None, foot=None, fore=None):
    """Cuerpo colosal: todo cuelga de 'body' (pivote en la cadera), asi el torso arrastra cabeza, brazos y alas."""
    m = Model(n); (cw, ch, cd), (ww, wh, wd) = chest, waist; m.top = wh + ch
    m.part('body', (0, hip, 0), (lean, 0, 0)).box('body', (-ww / 2, -wh, -wd / 2), (ww, wh + 1, wd), WA).box('body', (-cw / 2, -wh - ch, -cd / 2), (cw, ch, cd), CH)
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * (cw / 2 + arm / 2 - .5), 2.5 - m.top, 0), (-lean, 0, -s * spread), 'body').box(a, (-arm / 2, -2, -arm / 2), (arm, armL, arm), AR)
    lx = legx or leg / 2 + .5; h = 24 - hip; g = h // 2 + 1
    for l, s in (('right_leg', -1), ('left_leg', 1)):
        m.part(l, (s * lx, hip, 0)).box(l, (-leg / 2, 0, -leg / 2), (leg, h, leg), LE)
        if greave: m.box(l, (-leg / 2 - .5, h - g, -leg / 2 - .5), (leg + 1, g - 1, leg + 1), greave)
        if foot: m.box(l, (-leg / 2 - .5, h - 3, -leg / 2 - 2.5), (leg + 1, 3, leg + 3), foot)
    if fore:  # codos y rodillas articulados
        fw, FM = fore; k = armL // 2; e = h // 2; m.hand = armL - 2 - k
        for t, s in (('right_', -1), ('left_', 1)):
            a, l, f, n = t + 'arm', t + 'leg', t + 'forearm', t + 'shin'; m.parts[a]['cubes'] = []; m.box(a, (-arm / 2, -2, -arm / 2), (arm, k + 3, arm), AR); m.part(f, (0, k, 0), (-14, 0, 0), a).box(f, (-fw / 2, 0, -fw / 2), (fw, m.hand, fw), FM)
            m.parts[l]['cubes'] = []; m.box(l, (-leg / 2, 0, -leg / 2), (leg, e + 1, leg), LE); m.part(n, (0, e, 0), parent=l).box(n, (-leg / 2 + .5, 0, -leg / 2 + .5), (leg - 1, h - e, leg - 1), LE)
            if greave: m.box(n, (-leg / 2 - .5, 0, -leg / 2 - .5), (leg + 1, h - e - 1, leg + 1), greave)
            if foot: m.box(n, (-leg / 2 - .5, h - e - 3, -leg / 2 - 2.5), (leg + 1, 3, leg + 3), foot)
    return m
def curl(m, nm, part, pivot, rot, mat, segs, bend=(0, 0, 0)):
    """Cadena curva hacia arriba (cuernos, cuellos, zarcillos). segs: [(grosor, largo)]; devuelve la ultima pieza."""
    prev, piv, r = part, pivot, rot
    for i, (w, l) in enumerate(segs):
        k = f'{nm}{i}'; m.part(k, piv, r, prev).box(k, (-w / 2, -l, -w / 2), (w, l, w), mat[min(i, len(mat) - 1)] if isinstance(mat, list) else mat); prev, piv, r = k, (0, -l + w * .3, 0), bend
    return prev
def pair(m, nm, part, pivot, rot, mat, segs, bend=(0, 0, 0)):
    """curl() simetrico; las medidas son las del lado izquierdo (x+)."""
    for s, t in ((-1, 'r'), (1, 'l')): curl(m, nm + t, part, (s * pivot[0], *pivot[1:]), (rot[0], s * rot[1], s * rot[2]), mat, segs, (bend[0], s * bend[1], s * bend[2]))
    return m
def limbs(m, mat, tip, n=8, x=5, y=14, z=2.5, up=(10, 40), mid=(9, 55), w=2, fan=27):
    """Patas de artropodo de tres tramos: femur sube, tibia baja, punta clavada en el suelo."""
    import math
    per = n // 2; A, B = math.radians(up[1]), math.radians(mid[1])
    for i in range(per):
        q = i - (per - 1) / 2
        for s, k in ((-1, 2 * i), (1, 2 * i + 1)):
            L = f'leg{k}'; drop = 24 - y + up[0] * math.sin(A) - mid[0] * math.sin(B); h = max(1, round(drop)); X = lambda a, l: a if s > 0 else -a - l
            m.part(L, (s * x, y, q * z), (0, s * -q * fan, 0)); m.part(L + 'u', (0, 0, 0), (0, 0, -s * up[1]), L).box(L + 'u', (X(-1, up[0] + 1), -w / 2 - .5, -w / 2), (up[0] + 1, w + 1, w), mat)
            m.part(L + 'm', (s * up[0], 0, 0), (0, 0, s * (up[1] + mid[1])), L + 'u').box(L + 'm', (X(-1, mid[0] + 1), -w / 2, -w / 2), (mid[0] + 1, w, w), mat)
            m.part(L + 't', (s * mid[0], 0, 0), (0, 0, -s * mid[1]), L + 'm').box(L + 't', (-w / 2 + .5, drop - h, -w / 2 + .5), (max(1, w - 1), h, max(1, w - 1)), tip)
    return m
def batwing(m, mat, bone, a=12, b=14, h=14, y=2, z=2, x=2, part='body', up=30, fold=45, claw=None, nm='wing', back=22):
    """Ala de murcielago con dos paños, falanges y garfio."""
    for s, t in ((-1, 'r'), (1, 'l')):
        n = f'{nm}_{t}'; X = lambda o, w: o if s > 0 else -o - w
        m.part(n, (s * x, y, z), (0, -s * back, -s * up), part).box(n, (X(0, a), -1, -1), (a, 2, 2), bone).box(n, (X(0, a), 1, -.5), (a, h, 1), mat)
        m.part(n + '2', (s * a, 0, 0), (0, s * 14, s * fold), n).box(n + '2', (X(-1, b), -1, -.8), (b, 2, 1), bone).box(n + '2', (X(0, b), 1, -.3), (b, h - 2, 1), mat).box(n + '2', (X(-.5, 1), 0, -.9), (1, h + 2, 1), bone).box(n + '2', (X(b * .55, 1), 0, -.9), (1, h, 1), bone).box(n + '2', (X(-1, 2), -5, -1), (2, 5, 2), claw or bone)
    return m
def plumes(m, mat, bone, a=10, L=14, y=2, z=2, x=2, part='body', up=30, back=22, nm='wing', tip=5, tipmat=None):
    """Ala de plumas en abanico."""
    for s, t in ((-1, 'r'), (1, 'l')):
        n = f'{nm}_{t}'; X = lambda o, w: o if s > 0 else -o - w; k = a // 3
        m.part(n, (s * x, y, z), (0, -s * back, -s * up), part).box(n, (X(0, a), -1.5, -1), (a, 3, 2), bone)
        for i in range(k): m.box(n, (X(i * 3, 3), 1, -.6 + i % 2 * .4), (3, L - (k - 1 - i) * 2, 1), mat)
        m.box(n, (X(1, a - 1), .5, -1.1), (a - 1, max(3, L // 3), 1), tipmat or bone)
        m.part(n + '2', (s * a, 0, 0), (0, s * 10, s * (up - 14)), n).box(n + '2', (X(-1, 6), -1.5, -.9), (6, 3, 2), bone)
        for i in range(tip): r = i / (tip - 1); q = f'{n}p{i}'; m.part(q, (s * (1 + r * 4), 0, -.5 + i % 2 * .35), (0, 0, -s * (6 + r * 82)), n + '2').box(q, (-1.5, 0, 0), (3, L + 3 - abs(i - 2), 1), mat)
    return m
def aureole(m, part, pivot, r, mat, n=12, s=(3, 1), rays=None, L=5, tilt=0, nm='aura'):
    """Disco solar vertical: aro facetado y rayos opcionales."""
    import math
    m.part(nm, pivot, (tilt, 0, 0), part); w = max(2, round(2 * math.pi * r / n + .6))
    for i in range(n):
        m.part(f'{nm}{i}', (0, 0, 0), (0, 0, i * 360 / n), nm).box(f'{nm}{i}', (-w / 2, -r - s[0] / 2, 0), (w, s[0], s[1]), mat)
        if rays and i % 2 == 0: m.box(f'{nm}{i}', (-1, -r - s[0] / 2 - L, 0), (2, L, s[1]), rays)
    return m
def tail(m, part, pivot, mat, segs, rot=20, bend=0, h=None):
    """tail0..2 animadas. segs: [(ancho, alto, largo)]"""
    prev, piv, r = part, pivot, rot
    for i, (w, hh, l) in enumerate(segs): k = f'tail{i}'; m.part(k, piv, (r, 0, 0), prev).box(k, (-w / 2, -hh / 2, 0), (w, hh, l), mat[min(i, len(mat) - 1)] if isinstance(mat, list) else mat); prev, piv, r = k, (0, 0, l - 1), bend
    return m
def fangs(m, part, x, y, z, w, n, mat, h=2, skip=()):
    for i in range(n):
        if i not in skip: m.box(part, (x - w / 2 + i * (w - 1) / max(1, n - 1), y, z), (1, h + (1 if i in (0, n - 1) else 0), 1), mat)
    return m
def canine(n, F, D, face, claw, y=13):
    """Bestia lobuna: pecho profundo, lomo caido, patas digitigradas y fauces abiertas."""
    m = Model(n); m.part('body', (0, y, 0)).box('body', (-4.5, -6, -9), (9, 9, 9), F).box('body', (-3, -5, -1), (6, 6, 9), F).box('body', (-3.5, -5.5, 5), (7, 7, 5), F)
    m.part('head', (0, y - 5, -8)).box('head', (-3.5, -4, -6), (7, 6, 7), F, face=face).box('head', (-2, -1.5, -11), (4, 3, 6), D).box('head', (-1, -2, -11.4), (2, 1, 1), Mat('14100f'))
    fangs(m, 'head', 0, 1, -10.8, 4, 3, claw, 1, (1,)); m.part('jaw', (0, 1.5, -4), (16, 0, 0), 'head').box('jaw', (-1.5, 0, -6), (3, 1, 7), D); fangs(m, 'jaw', 0, -1, -5.8, 3, 2, claw, 1)
    for s, t in ((-1, 'r'), (1, 'l')): m.part('ear' + t, (s * 2.5, -3.5, -1), (-18, 0, s * 14), 'head').box('ear' + t, (-1, -5, -1), (2, 5, 1), D)
    h = 24 - y
    for i, (x, z) in enumerate(((-3, -6), (3, -6), (-2.5, 7), (2.5, 7))):
        k, b = f'leg{i}', i > 1; m.part(k, (x, y, z)); m.part(k + 'a', (0, 0, 0), (-22 if b else 12, 0, 0), k).box(k + 'a', (-1.5, -2, -2 - b), (3, h // 2 + 2, 4 + b), F)
        m.part(k + 'b', (0, h / 2 - .5, -h * .2 if b else h * .1), (34 if b else -12, 0, 0), k).box(k + 'b', (-1, 0, -1), (2, h // 2, 2), D).box(k, (-1.5, h - 2, -3), (3, 2, 5), D)
        for q in (-1.5, .5): m.box(k, (q, h - 1, -4), (1, 1, 1), claw)
    return m
def sickle(m, part, pivot, blade, edge, segs=((4, 8), (3, 7), (2, 6)), nm='sic'):
    """Hoja de guadaña curva en tres tramos."""
    prev, piv = part, pivot
    for i, (h, l) in enumerate(segs): k = f'{nm}{i}'; m.part(k, piv, (24 if i else 78, 0, 0), prev).box(k, (-.5, -h / 2, -l), (1, h, l + 1), blade).box(k, (-.5, h / 2 - .3, -l), (1, 1, l + 1), edge); prev, piv = k, (0, 0, -l + .5)
    return m
def Gl(c): return Mat(c, 'crystal', glow=True)
def Fl(tip, core): return Mat(tip, 'flame', core)

BONE = Mat('d9cfae', 'bone'); RIBS = Mat('d0c5a2', 'ribs'); OLD = Mat('a89a78', 'bone')
IRON = Mat('7d8390', 'metal', 'b8c4d8'); DARK = Mat('3a3b48', 'metal', '7a7f98'); GOLD = Mat('d8a02c', 'gold', '7a1f2e')
WOOD = Mat('6b4a2c', 'wood', '3f7a34'); ICE = Mat('8fd4f2', 'crystal'); ICEG = Mat('a8ecff', 'crystal', glow=True)
FROST = Mat('5f87ad', 'metal', 'cdf3ff'); LAVA = Mat('3b2420', 'lava', 'ff8a1e'); VOID = Mat('241536', 'void', 'c05cff')
VOIDG = Mat('b45cff', 'crystal', glow=True); STORM = Mat('5a6478', 'rune', '7fe0ff'); STORMG = Mat('9be8ff', 'crystal', glow=True)
SOUL = Mat('2a3a40', 'rune', '45f0e0'); SOULG = Mat('56f5e6', 'crystal', glow=True); OBS = Mat('2c2440', 'crackstone', 'a24dff')

def crypt_stalker():
    B, D, SK, g = Mat('9a9676', 'wrap'), Mat('6c684e', 'wrap'), Mat('4c4a3a', 'skin'), 'b6ff4a'; T = Mat('b8b08a', 'tatter')
    m = titan('crypt_stalker', 13, (9, 8, 5), (6, 5, 4), 3, 3, 13, B, SK, B, D, lean=24, foot=SK)
    m.box('body', (-3.5, -4, -2.3), (7, 2, 5), B).box('body', (-5, -14, -1), (10, 3, 5), D)
    for i in range(4): m.box('body', (-.5, -12 + i * 3, 2.2), (1, 2, 3 - i // 2), BONE)
    m.part('head', (0, -12, -2), (-20, 0, 0), 'body').box('head', (-4, -7, -6), (8, 7, 7), B, face=art(['.dddddd.', 'dd......', '.kkkk.dd', '.kggk...', '.kkkkddd', 'd.......', '..kkkkk.'], {'d': '6c684e', 'k': '14120c', 'g': (g, True)})).box('head', (-4.5, -7.5, -3), (9, 2, 5), D)
    m.part('jaw', (0, -.5, 0), (14, 0, 0), 'head').box('jaw', (-3, 0, -5.5), (6, 2, 6), SK); fangs(m, 'jaw', 0, -1, -5.7, 6, 4, BONE, 1); fangs(m, 'head', 0, -.5, -6.1, 6, 4, BONE, 1)
    for a in ('right_arm', 'left_arm'):
        m.box(a, (-2, 2, -2), (4, 3, 4), D).box(a, (-2, 8, -2), (4, 4, 4), SK); [m.box(a, (x, 11, -2), (1, 5, 1), BONE) for x in (-2, -.5, 1)]
    for i, (x, y, l) in enumerate(((-4, -10, 13), (4, -12, 16), (0, -5, 11))): m.part(f'tent{i}', (x, y, 3), (18, 0, 0), 'body').box(f'tent{i}', (-1, 0, 0), (2, l, 1), T)
    return m
def bone_reaver():
    C, T, g = Mat('6a2438', 'cloth', 'd8a040'), Mat('4a1c30', 'tatter'), 'ff4030'; IR = Mat('4a4a58', 'plate', 'a0a4b8')
    m = titan('bone_reaver', 13, (9, 8, 5), (3, 6, 3), 2, 2, 14, RIBS, BONE, BONE, BONE, legx=2, lean=10); m.box('body', (-3, -1, -2), (6, 2, 4), OLD).box('body', (-1.5, -11, -2.2), (3, 4, 3), Gl(g)); m.part('skirt', (0, 0, 0), parent='body').box('skirt', (-4, 0, -2.5), (8, 8, 5), T); [m.part(f'sp{i}', (0, -12 + i * 3, 2), (62, 0, 0), 'body').box(f'sp{i}', (-.5, 0, -.5), (1, 4 - i, 1), OLD) for i in range(3)]
    m.part('head', (0, -14, -1.5), (-6, 0, 0), 'body').box('head', (-3.5, -8, -4), (7, 7, 7), BONE, face=art(['.......', '.b...b.', 'bbb.bbb', 'bgb.bgb', '.bb.bb.', '...b...', 'wbwbwbw'], {'b': '140c10', 'g': (g, True), 'w': 'f4ecd0'})).box('head', (-4.5, -9.5, -4), (9, 2, 8), C).box('head', (-4.5, -8, -2.5), (1, 9, 6), C).box('head', (3.5, -8, -2.5), (1, 9, 6), C).box('head', (-4.5, -8, 2.5), (9, 10, 2), C); m.part('jaw', (0, -1.5, 1), (12, 0, 0), 'head').box('jaw', (-3, 0, -4.5), (6, 2, 5), BONE, face=art(['bwbwbw'], {'b': '140c10', 'w': 'f4ecd0'}, (0, 0)))
    pair(m, 'horn', 'head', (3.5, -8, -1), (-10, 0, 60), OLD, [(2, 5), (2, 4), (1, 4)], (10, 0, -38))
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.box(a, (-2.5 + s * .5, -3.5, -2.5), (5, 4, 5), IR).box(a, (-.5 + s * 1.5, -7, -.5), (1, 4, 1), OLD).box(a, (-1.5, 6, -1.5), (3, 4, 3), IR)
    cape(m, T, 20, 11, 2.6, -13); m.parts['cape']['parent'] = 'body'; m.part('weapon', (0, 11, 0), (-46, 0, 0), 'right_arm').box('weapon', (-.5, -.5, -18), (1, 1, 30), WOOD).box('weapon', (-1, -1.5, -20), (2, 3, 4), BONE); return sickle(m, 'weapon', (0, 0, -18), IRON, Gl(g), ((3, 7), (3, 6), (2, 5)))
def grave_brute():
    F, S, g = Mat('66794e', 'skin'), Mat('8a8c90', 'stone', 'c8ccd0'), 'ffd23a'; D, W, T = Mat('46543a', 'skin'), Mat('4a3424', 'tatter'), Mat('e0d8b0', 'bone'); MO = Mat('5f8a3a', 'moss', '88b050')
    m = titan('grave_brute', 12, (18, 11, 11), (13, 7, 9), 5, 6, 17, F, F, F, D, legx=3.8, lean=12, foot=D)
    m.box('body', (-7, -2, -5), (14, 5, 10), W, .2).box('body', (-1.5, -2, -5.7), (3, 3, 1), IRON); [m.box('body', (-6 + i * 3, -9 + i, -5.7), (1, 3, 1), Mat('2c3424')) for i in range(5)]
    m.part('grave', (0, -14, 5), (-8, 0, 8), 'body').box('grave', (-6, -11, 0), (12, 14, 4), S, paint={'back': art(['...bb...', '...bb...', '.bbbbbb.', '...bb...', '...bb...', '........', '.bb.b.bb'], {'b': '3c3e44'})}).box('grave', (-4, -13, 0), (8, 2, 4), S).box('grave', (-6.5, 0, -.5), (13, 2, 5), MO)
    for x, h in ((-9, 8), (8, 10), (5, 6)): m.box('body', (x, -17 - h, 3), (1, h, 1), DARK).box('body', (x - .5, -18 - h, 2.5), (2, 2, 2), IRON)
    m.part('head', (0, -14, -5), (-12, 0, 0), 'body').box('head', (-4, -7, -6), (8, 8, 7), F, face=art(['........', 'dddddddd', 'kkk..kkk', 'kgk..kgk', '..d..d..', '...kk...', '........', '........'], {'d': '46543a', 'k': '14180e', 'g': (g, True)})).box('head', (-4.5, -6.5, -6.6), (9, 2, 3), D)
    m.part('jaw', parent='head').box('jaw', (-4.5, -1, -7), (9, 4, 7), D); fangs(m, 'jaw', 0, -3, -7.2, 8, 4, T, 2)
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.box(a, (-4, 9, -4), (8, 9, 8), D).box(a, (-3.5, 6, -3.5), (7, 2, 7), IRON if s > 0 else W).box(a, (-3.5 + s, -4, -4), (7, 5, 8), MO)
    m.part('weapon', (0, 15, -2), (-20, 0, 0), 'right_arm').box('weapon', (-1, -1, -10), (2, 2, 14), WOOD).box('weapon', (-1.5, -6, -22), (3, 12, 13), S).box('weapon', (-2, -4, -23), (4, 8, 3), S).box('weapon', (-1.9, 3, -21), (4, 3, 8), MO); return m
def plague_rat():
    F, D, SK, g = Mat('5a5040', 'fur'), Mat('3c342c', 'fur'), Mat('b88080', 'skin'), 'c8ff30'; P, T = Gl('9ae020'), Mat('f0e8c0', 'bone')
    m = Model('plague_rat'); m.part('body', (0, 20, 0), (-6, 0, 0)).box('body', (-3, -4, -6), (6, 6, 7), F).box('body', (-3.5, -5.5, -1), (7, 8, 8), F); [m.box('body', (x, -6.5, z), (w, 2, w), P) for x, z, w in ((-3, 0, 2), (0, 2, 3), (-2, 4, 2))]; [m.part(f'q{i}', (x, -5, z), (-46, 0, x * 8), 'body').box(f'q{i}', (-.5, -3, -.5), (1, 3, 1), D) for i, (x, z) in enumerate(((-2, -3), (1, -4), (2, 5), (-3, 6)))]
    m.part('head', (0, 18, -5)).box('head', (-2.5, -3, -5), (5, 5, 5), F, face=art(['.....', 'kk.kk', 'gk.kg', '.....', '.....'], {'g': (g, True), 'k': '18140e'})).box('head', (-1.5, -1, -8), (3, 3, 3), SK, face=art(['.k.'], {'k': '301818'}, (0, 0))).box('head', (-.5, 2, -7.8), (1, 2, 1), T); m.part('jaw', (0, 1.5, -4), (14, 0, 0), 'head').box('jaw', (-1, 0, -3), (2, 1, 4), SK)
    for s in (-1, 1): m.part(f'er{s}', (s * 2, -2.5, -1), (-14, s * -20, s * 34), 'head').box(f'er{s}', (-1.5, -5, 0), (3, 5, 1), SK).box(f'er{s}', (-2, -4, 0), (4, 3, 1), SK, .05); m.box('head', (s * 2.5 - (0 if s > 0 else 3), .5, -7), (3, 1, 1), T, -.35)
    for i, (x, z) in enumerate(((-2.5, -4), (2.5, -4), (-3, 5), (3, 5))): m.part(f'leg{i}', (x, 21, z)).box(f'leg{i}', (-1, -1, -1), (2, 3, 2 + i // 2), F).box(f'leg{i}', (-1, 2, -2.5), (2, 1, 4), SK)
    return tail(m, 'body', (0, 0, 6), SK, [(2, 2, 6), (1, 1, 6), (1, 1, 6)], 10, 12)
def weaver():
    K, L, g = Mat('3b2b50', 'chitin', 'd04060'), Mat('5e4478', 'chitin'), 'ff3050'; G, T, FU = Gl(g), Mat('d8c8e8', 'bone'), Mat('46305e', 'fur')
    m = Model('weaver'); m.part('body', (0, 15, 0)).box('body', (-4, -3, -4), (8, 6, 8), K)
    m.part('abdomen', (0, 14, 3), (24, 0, 0)).box('abdomen', (-6, -6, 1), (12, 10, 12), FU, paint={'top': art(['.kkkkkk.', 'kwwkkwwk', 'kwgkkgwk', '.kwkkwk.', '..kkkk..', '.kwkwkw.'], {'k': '201430', 'w': 'e8dcf4', 'g': (g, True)})}).box('abdomen', (-4, -4, 12.5), (8, 7, 3), L).box('abdomen', (-1, -1, 15), (2, 2, 3), T)
    for x, z in ((-6, 3), (5, 3), (-6, 8), (5, 8)): m.box('abdomen', (x, -8, z), (1, 3, 1), G)
    limbs(m, L, T, 8, 4, 15, 1.8, (9, 46), (9, 46), 2, 27)
    m.part('head', (0, 14.5, -4)).box('head', (-4, -3.5, -6), (8, 7, 7), K, face=art(['g..gg..g', '........', '.gg..gg.', '.gg..gg.', '...gg...', '........', '........'], {'g': (g, True)})).box('head', (-4.5, -4.5, -4), (9, 2, 5), FU)
    for s, t in ((-1, 'r'), (1, 'l')): m.part('fang' + t, (s * 2, 3, -5.5), (-22, 0, -s * 8), 'head').box('fang' + t, (-1, -1, -1.5), (2, 3, 3), L).box('fang' + t, (-.5, 2, -1), (1, 4, 1), T); m.part('palp' + t, (s * 4, 2, -5), (-55, 0, s * -10), 'head').box('palp' + t, (-.5, 0, -.5), (1, 6, 1), L)
    return m
def broodling():
    K, S, g = Mat('6a4a5e', 'chitin', 'ff8098'), Mat('c88a9a', 'skin'), 'ff6080'; m = Model('broodling'); m.part('body', (0, 21, 0)).box('body', (-2, -1.5, -2), (4, 3, 4), K)
    m.part('abdomen', (0, 20.5, 1.5), (28, 0, 0)).box('abdomen', (-3, -3, 0), (6, 5, 6), Mat('b86a80', 'rune', 'ffc0c8')).box('abdomen', (-2, -4, 1), (4, 1, 4), Gl('ff90a0'))
    limbs(m, K, Mat('f0c0cc', 'bone'), 8, 2, 21, 1, (5, 48), (5, 42), 1, 28)
    m.part('head', (0, 20.5, -2)).box('head', (-3, -3, -4), (6, 5, 4), S, face=art(['g....g', 'gg..gg', 'kg..gk', '..kk..', '.w..w.'], {'g': (g, True), 'k': '200810', 'w': 'ffffff'})); return m
def dire_wolf():
    F, D, N, T = Mat('5a5f70', 'fur'), Mat('343743', 'fur'), Mat('8a92a6', 'fur'), Mat('ece6d4', 'bone')
    m = canine('dire_wolf', F, D, art(['.......', 'dd...dd', 'kgd.dgk', '.kk.kk.', 'w.....w', 'ww...ww'], {'d': '23252e', 'k': '14151c', 'g': ('ffb020', True), 'w': 'b8c0d0'}), T)
    m.box('body', (-5.5, -8, -9.5), (11, 10, 7), N).box('body', (-4, -10, -8), (8, 3, 9), D).box('body', (-3.5, 2, -9), (7, 3, 5), N)
    for i, (z, h) in enumerate(((-6, 5), (-3, 5), (0, 4), (3, 3))): m.part(f'man{i}', (0, -8 + i * .8, z), (-38, 0, 0), 'body').box(f'man{i}', (-2, -h, 0), (4, h, 2), D)
    m.box('head', (-4.5, -4.5, -1), (9, 8, 3), N); return tail(m, 'body', (0, -4, 9), [F, N, D], [(3, 3, 5), (5, 5, 6), (3, 3, 4)], -28, 12)
def thorn_ent():
    W, D, L = Mat('6b4a2c', 'wood', '4f8a34'), Mat('4a3220', 'wood', '6aa040'), Mat('3f7a34', 'moss', '8cc858'); g = 'a8ff50'; FL, SH = Mat('e070a0', 'moss', 'ffc0e0'), Mat('d88a40', 'moss', 'ffd090')
    m = titan('thorn_ent', 11, (15, 12, 10), (9, 6, 8), 5, 5, 15, W, D, W, D, legx=4.5, lean=6)
    m.box('body', (-3, -14, -5.6), (6, 7, 1), D, face=art(['.kkkk.', 'kkggkk', 'kgyygk', 'kgyygk', 'kkggkk', '.kkkk.'], {'k': '1a0f08', 'g': (g, True), 'y': ('f4ffc0', True)})).box('body', (-9, -20, -4), (18, 4, 9), L).box('body', (-7, -3, -4.6), (14, 3, 9), L)
    m.part('head', (0, -17, -4), (-6, 0, 0), 'body').box('head', (-4, -8, -5), (8, 10, 7), W, face=art(['........', 'dd....dd', '.dd..dd.', 'kkk..kkk', 'kggk.ggk', '.kk..kk.', '...dd...', '.kkkkkk.', 'kk.kk.kk', '.kkkkkk.'], {'d': '3a2614', 'k': '1a0f08', 'g': (g, True)})).box('head', (-4.5, 1, -6), (9, 4, 4), L).box('head', (-3, 5, -5.5), (6, 3, 2), L).box('head', (-1, 8, -5), (2, 3, 1), L).box('head', (-1, -4, -7), (2, 4, 3), D)
    pair(m, 'bra', 'head', (3, -7, -1), (-6, 0, 38), [W, W, D], [(3, 7), (2, 6), (1, 5)], (0, 0, -28)); pair(m, 'brc', 'head', (2, -7, 1), (-30, 0, 10), [W, D], [(2, 6), (1, 5)], (0, 0, 20))
    for s, t in ((-1, 'r'), (1, 'l')): curl(m, 'tw' + t, f'bra{t}0', (0, -4, 0), (0, 0, s * 62), [D], [(1, 6)]); m.box(f'bra{t}1', (-3.5, -7, -3), (7, 4, 6), L).box(f'bra{t}2', (-2, -6, -2), (4, 3, 4), L).box(f'tw{t}0', (-1.5, -7, -1.5), (3, 3, 3), FL)
    for a, s in (('right_arm', -1), ('left_arm', 1)):
        m.box(a, (-3 + s, -4, -4), (7, 5, 8), L).box(a, (-3.5, 7, -3.5), (7, 9, 7), D).box(a, (-3.5, 8, -3.5), (7, 2, 7), L, .15)
        for i, x in enumerate((-3, -.5, 2)): m.part(f'fin{s}{i}', (x, 15, -1), (-14, 0, (1 - i) * 10), a).box(f'fin{s}{i}', (-.5, 0, -1), (2, 6, 2), W)
        curl(m, f'th{s}', a, (s * 3, 6, 0), (0, 0, s * 60), [Mat('c8b080', 'bone')], [(1, 5)])
    for l, s in (('right_leg', -1), ('left_leg', 1)):
        for i, (r, q) in enumerate(((-62, 0), (0, 62), (40, 40))): m.part(f'ro{s}{i}', (0, 7.5, 0), (r, 0, -s * q), l).box(f'ro{s}{i}', (-1.5, 0, -1.5), (3, 7, 3), D)
    return m.box('body', (5, -13, -6), (5, 1, 3), SH).box('body', (6, -9, -6), (4, 1, 3), SH)
def sand_wraith():
    R, W, P, g = Mat('d0a868', 'fade', '8a5a30'), Mat('e4cc94', 'wrap'), Mat('6a2e8a', 'cloth', 'e8c050'), 'ffe060'; S = Mat('d8bc80', 'fade', 'b08848'); AU = Mat('d8a02c', 'plate', 'fff0a0')
    m = Model('sand_wraith'); m.part('body', (0, 9, 0), (6, 0, 0)).box('body', (-4, -11, -2.5), (8, 9, 5), W).box('body', (-3, -3, -2), (6, 4, 4), R).box('body', (-6, -12, -3.5), (12, 4, 7), P).box('body', (-1, -9, -3), (2, 3, 1), Gl(g))
    m.part('skirt', (0, 0, 0), parent='body').box('skirt', (-3.5, 0, -3), (7, 5, 6), S); m.part('skirt2', (0, 4, 0), (0, 22, 0), 'skirt').box('skirt2', (-5, 0, -5), (10, 3, 10), S).box('skirt2', (-3.5, 3, -3.5), (7, 3, 7), S).box('skirt2', (-2, 6, -2), (4, 3, 4), S).box('skirt2', (-1, 9, -1), (2, 2, 2), S)
    m.part('head', (0, -11, -1), (-6, 0, 0), 'body').box('head', (-3.5, -8, -4), (7, 8, 7), Mat('1c1210'), face=art(['.......', '.......', 'gg...gg', '.gg.gg.', '.......', '..g.g..', '.g.g.g.', '.......'], {'g': (g, True)})).box('head', (-4.5, -9, -4.5), (9, 3, 9), W).box('head', (-4.5, -6, -3.5), (2, 7, 7), W).box('head', (2.5, -6, -3.5), (2, 7, 7), W).box('head', (-4.5, -8, 2), (9, 10, 3), W).box('head', (-5, -7, -5), (10, 1, 10), P).box('head', (-1, -9.5, -5.4), (2, 3, 1), Gl('c060ff')); [m.part(f'tent{i}', (x, -4, 4.5), (34, 0, -x * 10), 'head').box(f'tent{i}', (-1.5, 0, 0), (3, 13 + i * 2, 1), P) for i, x in enumerate((-2, 2))]
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 5.5, -9.5, 0), (-26, 0, -s * 14), 'body').box(a, (-1.5, -1.5, -1.5), (3, 9, 3), W).box(a, (-2, 4, -2), (4, 3, 4), AU).box(a, (-2.5, 7, -2.5), (5, 5, 5), S); [m.box(a, (x, 11, z), (1, 4, 1), S) for x, z in ((-2, -2), (0, -2.5), (1.5, -1))]
    m.part('orbit', (0, 17, 0)); [m.part(f'shard{i}', (round((7 + i % 2 * 3) * math.cos(i * 1.257), 1), 4 - i * 2.4, round((7 + i % 2 * 3) * math.sin(i * 1.257), 1)), parent='orbit').box(f'shard{i}', (-1, -1, -1), (2 + i % 2, 2, 2), Mat('d8bc80', 'stone')) for i in range(5)]; return m
def scarab():
    C, K, g = Mat('167a80', 'plate', 'e8c040'), Mat('1c2834', 'chitin', 'e8c040'), 'ffc020'; AU, G = Mat('d8a02c', 'plate', 'fff0a0'), Gl('ffd040')
    m = Model('scarab'); m.part('body', (0, 18, 0)).box('body', (-6, -4, -6), (12, 6, 5), C).box('body', (-7, -3, -5), (14, 4, 3), AU)
    m.part('abdomen', (0, 17, -1)).box('abdomen', (-6, -4, 0), (12, 7, 13), K).box('abdomen', (-1, -7, 1), (2, 5, 11), G)
    for s, t in ((-1, 'r'), (1, 'l')): m.part('ely' + t, (s * .8, -6, 0), (4, s * 6, s * 14), 'abdomen').box('ely' + t, (0 if s > 0 else -7, 0, 0), (7, 7, 14), C).box('ely' + t, (0 if s > 0 else -5, -2, 2), (5, 2, 10), Mat('20a0a0', 'plate', 'ffe070')).box('ely' + t, (1 if s > 0 else -4, -2.5, 5), (3, 1, 3), G)
    limbs(m, K, AU, 6, 6, 18, 3.6, (6, 38), (6, 48), 2, 30)
    m.part('head', (0, 18, -6)).box('head', (-4, -3, -5), (8, 5, 5), K, face=art(['.cccccc.', 'gg.cc.gg', 'gg....gg', '..k..k..', '...kk...'], {'c': 'e8c040', 'g': (g, True), 'k': '0a0c10'})).box('head', (-5, -1, -5.5), (10, 1, 3), AU)
    pair(m, 'mnd', 'head', (3, 1, -5), (80, 0, 28), [AU], [(2, 4), (1, 4)], (0, 0, -45)); curl(m, 'horn', 'head', (0, -2, -3), (58, 0, 0), [AU, AU, K], [(3, 5), (2, 5), (2, 2)], (-26, 0, 0)); pair(m, 'hrn', 'horn2', (0, -1, 0), (0, 0, 50), [AU], [(1, 5)]); return m
def frost_knight():
    P, D, I, F = Mat('4a78a8', 'plate', 'd8f6ff'), Mat('23344e', 'metal', '9fdcff'), Mat('8fd4f2', 'crystal'), Mat('e8f2fa', 'fur')
    m = titan('frost_knight', 12, (10, 8, 6), (7, 5, 5), 4, 4, 12, P, D, D, D, greave=P, foot=P); m.box('body', (-6, -14.5, -4), (12, 4, 8), F).box('body', (-1, -9, -3.6), (2, 4, 1), ICEG)
    m.part('skirt', (0, -1, 0), parent='body').box('skirt', (-5, 0, -3), (10, 3, 6), P).box('skirt', (-3, 2, -3.2), (6, 7, 1), Mat('2a4a7a', 'cloth', 'a8ecff'))
    m.part('head', (0, -13, -.5), parent='body').box('head', (-4, -8, -4), (8, 8, 8), P, face=art(['..cccc..', 'c..cc..c', 'kkkkkkkk', 'kgggkggg', 'kkkkkkkk', '.k.kk.k.', '.k.kk.k.', 'c..kk..c'], {'c': 'd8f6ff', 'k': '0c1420', 'g': ('b8f6ff', True)})).box('head', (-1, -3, -5.4), (2, 4, 2), P).box('head', (-.5, -11, -4.5), (1, 4, 8), ICEG)
    pair(m, 'ant', 'head', (3.5, -6, 0), (-10, 0, 58), [I, I, ICEG], [(2, 5), (2, 5), (1, 3)], (0, 0, -40))
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.box(a, (-3 + s, -4, -3.5), (6, 5, 7), P).box(a, (-2.5, 5, -2.5), (5, 5, 5), P); curl(m, f'ic{s}', a, (s * 2, -3, 0), (0, 0, s * 38), [I, ICEG], [(2, 5), (1, 3)], (0, 0, -20))
    m.part('cape', (0, -12, 3.5), (8, 0, 0), 'body').box('cape', (-6, 0, 0), (12, 22, 1), Mat('28466e', 'fade', 'c8f0ff'))
    m.part('shield', (3, 7, -3), (0, -14, 0), 'left_arm').box('shield', (-5, -9, -1), (10, 13, 1), P, face=art(['...ww...', 'w..ww..w', '.w.ww.w.', '..wwww..', 'wwwwwwww', '..wwww..', '.w.ww.w.', 'w..ww..w', '...ww...'], {'w': ('c8f8ff', True)})).box('shield', (-4, 4, -1), (8, 3, 1), P).box('shield', (-2, 7, -1), (4, 3, 1), P).box('shield', (-1, -11, -1.5), (2, 3, 2), ICEG)
    m.part('weapon', (0, 9, 0), (-30, 0, 0), 'right_arm').box('weapon', (-.5, -1, -3), (1, 2, 8), D).box('weapon', (-1, -4, -4), (2, 8, 1), P).box('weapon', (-.5, -2, -20), (1, 4, 16), ICEG).box('weapon', (-1, -1, -18), (2, 2, 14), I).box('weapon', (-.5, -1, -22), (1, 2, 2), ICEG); return m
def frost_shade():
    R, I, SK, g = Mat('b8dcf0', 'fade', '4a88c8'), Mat('8fd4f2', 'crystal'), Mat('e4f4fc', 'crystal'), '3070ff'; T = Mat('d8eefa', 'tatter')
    m = Model('frost_shade'); m.part('body', (0, 6, 0), (6, 0, 0)).box('body', (-3.5, -9, -2), (7, 8, 4), SK, face=art(['.k...k.', '..kkk..', '.k.g.k.', '..ggg..', '.k.g.k.', '..kkk..'], {'k': '6aa8d0', 'g': (g, True)})).box('body', (-2, -2, -1.5), (4, 4, 3), I); m.part('skirt', (0, 0, 0), parent='body').box('skirt', (-4, 0, -3), (8, 7, 6), R); m.part('skirt2', (0, 6, .5), (10, 0, 0), 'skirt').box('skirt2', (-5, 0, -3.5), (10, 9, 7), T)
    m.part('head', (0, -9, -.5), (-4, 0, 0), 'body').box('head', (-3.5, -8, -4), (7, 8, 7), SK, face=art(['.......', 'd.....d', 'kkd.dkk', 'kgk.kgk', 'kgk.kgk', '.k...k.', '..kkk..', '..kkk..'], {'d': '5a98c8', 'k': '143058', 'g': ('50a0ff', True)})).box('head', (-4, -8, -1), (8, 11, 5), R)
    for i in range(7): r = -72 + i * 24; m.part(f'ic{i}', (r / 24, -7, 0), (-14, 0, r), 'head').box(f'ic{i}', (-1, -11 + abs(i - 3) * 1.5, -1), (2, 11 - int(abs(i - 3) * 1.5), 2), ICEG if i % 2 else I)
    [m.part(f'tent{i}', (x, 1, 3), (28, 0, -x * 8), 'head').box(f'tent{i}', (-1.5, 0, 0), (3, 15, 1), R) for i, x in enumerate((-2.5, 0, 2.5))]
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 4.5, -7.5, 0), (-34, 0, -s * 16), 'body').box(a, (-1, -1, -1), (2, 13, 2), SK).box(a, (-2, -2, -2), (4, 4, 4), I).box(a, (-1.5, 5, 0), (3, 11, 1), T); [m.box(a, (x, 11, -1), (1, 5, 1), I) for x in (-1.5, .5)]; m.part(f'sl{s}', (s, -1, 0), (0, 0, s * 52), a).box(f'sl{s}', (-1, -7, -1), (2, 7, 2), ICEG)
    m.part('orbit', (0, 4, 0)); [m.part(f'shard{i}', (round(12 * math.cos(i * 1.257), 1), i % 2 * 6 - 3, round(12 * math.sin(i * 1.257), 1)), parent='orbit').box(f'shard{i}', (-1, -3, -1), (2, 6, 2), ICEG).box(f'shard{i}', (-2, -1, -.5), (4, 1, 1), I) for i in range(5)]; return m
def bog_lurker():
    S, B, O, T = Mat('46582e', 'scale'), Mat('8a945a', 'scale'), Mat('2f3e1e', 'chitin', '7aa83c'), Mat('e8e4c4', 'bone'); g = 'ffe030'
    m = Model('bog_lurker'); m.part('body', (0, 18, 0)).box('body', (-6, -5, -10), (12, 7, 20), S).box('body', (-5, 1, -9), (10, 2, 18), B).box('body', (-4, -7, -6), (8, 2, 13), Mat('3c5a22', 'moss', '7aa83c'))
    for i, z in enumerate((-8, -4, 0, 4, 8)):
        for s in (-1, 1): m.part(f'sc{i}{s}', (s * 3.5, -5, z), (-24, 0, s * 18), 'body').box(f'sc{i}{s}', (-1, -4 + i // 3, -1), (2, 4, 3), O)
    m.box('body', (-1, -11, 1), (2, 5, 2), Mat('d8ceb0')).box('body', (-3, -13, -1), (6, 3, 6), Mat('a8502c', 'moss', 'f0d0a0')).box('body', (2, -10, 6), (1, 4, 1), Mat('d8ceb0')).box('body', (1, -11, 5), (3, 2, 3), Gl('c8ff60'))
    for i, (x, z) in enumerate(((-6, -7), (6, -7), (-6, 7), (6, 7))): s = -1 if x < 0 else 1; m.part(f'leg{i}', (x, 18, z)); m.part(f'leg{i}u', (0, 0, 0), (0, 0, -s * 40), f'leg{i}').box(f'leg{i}u', (-2, -2, -2), (4, 6, 4), S); m.box(f'leg{i}', (s * 3 - 1.5, 2, -1.5), (3, 4, 3), S).box(f'leg{i}', (s * 3 - 2.5, 4, -4), (5, 2, 5), O); [m.box(f'leg{i}', (s * 3 - 2.5 + q * 2, 5, -5), (1, 1, 1), T) for q in range(3)]
    m.part('head', (0, 16, -9)).box('head', (-5, -3, -7), (10, 5, 8), S).box('head', (-3.5, -2, -16), (7, 3, 9), S).box('head', (-3.5, -3, -16.5), (7, 2, 3), O)
    for s in (-1, 1): m.box('head', (s * 3 - 1.5, -6, -6), (3, 4, 4), O, face=art(['kkk', 'gkg', 'gkg', 'kkk'], {'g': (g, True), 'k': '12180a'}))
    [m.box('head', (x, 1, -15.5 + i * 2), (1, 2, 1), T) for i in range(5) for x in (-3.7, 2.7)]
    m.part('jaw', (0, 2, -1), (17, 0, 0), 'head').box('jaw', (-4, 0, -14), (8, 2, 14), B).box('jaw', (-2.5, -.5, -13), (5, 1, 11), Mat('b85060')); [m.box('jaw', (x, -2, -13.5 + i * 3), (1, 2, 1), T) for i in range(4) for x in (-4, 3)]
    tail(m, 'body', (0, -2, 9), S, [(8, 6, 8), (5, 5, 8), (3, 4, 8)], -8, 3); [m.box(k, (-.5, -h - 2.5, 1), (1, h, 6), O) for k, h in (('tail0', 3), ('tail1', 4), ('tail2', 4))]; return m
def bog_witch():
    C, D, SK, g = Mat('4a3866', 'cloth', '9ac030'), Mat('2e2444', 'tatter', '9ac030'), Mat('86a052', 'skin'), 'ff50d0'; HR, W, GL = Mat('c0c8a0', 'fur'), Mat('5a4028', 'wood', '6aa030'), Gl('a0f030')
    m = Model('bog_witch'); m.part('body', (0, 9, 0), (16, 0, 0)).box('body', (-4, -10, -3), (8, 11, 6), C).box('body', (-4, -11, 0), (8, 7, 5), D).box('body', (-5, -11, -3.5), (10, 3, 7), Mat('5a7a30', 'moss', '9ac030')); [m.box('body', (x, -5, -4), (2, 4, 2), Gl(c)) for x, c in ((-3, 'ff50d0'), (1, '50d0ff'))]; m.box('body', (-4.5, -2, -3.5), (9, 2, 7), W)
    m.part('skirt', (0, 0, 0), (-16, 0, 0), 'body').box('skirt', (-5, 0, -4), (10, 8, 8), C); m.part('skirt2', (0, 7, 0), parent='skirt').box('skirt2', (-6, 0, -5), (12, 8, 10), D)
    m.part('head', (0, -10, -2), (-14, 0, 0), 'body').box('head', (-3.5, -7, -4), (7, 7, 7), SK, face=art(['.......', 'dd...dd', 'kkd.dkk', 'gk...kg', '.......', '.kkkkk.', '.kwkwk.'], {'d': '5a7a30', 'k': '1a1c0c', 'g': (g, True), 'w': 'e8e0a0'})).box('head', (-1, -5, -7), (2, 2, 4), SK).box('head', (-.5, -3.5, -7.5), (1, 2, 2), SK).box('head', (-4, -6, -1), (8, 12, 5), HR).box('head', (-8, -7.5, -8), (16, 1, 16), Mat('2e2444', 'cloth', '9ac030'))
    curl(m, 'hat', 'head', (0, -7, 0), (-6, 0, 0), Mat('2e2444', 'cloth', '9ac030'), [(9, 4), (7, 4), (5, 5), (3, 5), (2, 4)], (-14, 0, 12)); m.box('hat0', (-5, -2, -5), (10, 1, 10), GL).box('hat4', (-1, -6, -1), (2, 2, 2), GL).box('head', (-6, -10, -5), (3, 3, 3), Mat('d05040', 'moss', 'f0e0c0'))
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 5, -8.5, 0), (-34, 0, -s * 12), 'body').box(a, (-2, -2, -2), (4, 8, 4), C).box(a, (-2.5, 5, -2.5), (5, 4, 6), D).box(a, (-1, 6, -1), (2, 6, 2), SK); [m.box(a, (x, 11, -1), (1, 3, 1), SK) for x in (-1.2, .4)]
    m.part('weapon', (0, 11, 0), (-26, 0, 0), 'right_arm').box('weapon', (-.5, -.5, -14), (1, 1, 30), W); [m.part(f'tw{i}', (0, 0, -14), (r, q, 0), 'weapon').box(f'tw{i}', (-.5, -.5, -8), (1, 1, 8), W) for i, (r, q) in enumerate(((28, 0), (-28, 0), (0, 28), (0, -28)))]; m.box('weapon', (-2, -2, -20), (4, 4, 4), GL)
    m.part('cauldron', (0, 13, 0), (16, 0, 0), 'left_arm').box('cauldron', (-2.5, 1, -2.5), (5, 5, 5), DARK).box('cauldron', (-3, 0, -3), (6, 1, 6), IRON).box('cauldron', (-2, -.6, -2), (4, 1, 4), GL).box('cauldron', (-1, -3, 0), (1, 2, 1), GL); return m
def storm_harpy():
    F, L, SK, AU = Mat('3f62b0', 'feather', 'c8f4ff'), Mat('e4f4ff', 'feather', '5a8ae0'), Mat('c4a4a0', 'skin'), Mat('e0a030', 'metal', 'ffe080'); g = '60f0ff'
    m = titan('storm_harpy', 12, (7, 6, 5), (5, 6, 4), 3, 2, 11, L, SK, SK, F, legx=2.2, lean=10); m.box('body', (-3, -3, -2.5), (6, 4, 5), F, .2).box('body', (-4.5, -13, -3), (9, 3, 6), L)
    m.part('head', (0, -12, -1), (-10, 0, 0), 'body').box('head', (-3.5, -7, -4), (7, 7, 7), SK, face=art(['fffffff', 'ff.f.ff', 'bb...bb', 'ggb.bgg', '.gb.bg.', '..k.k..', '.k...k.'], {'f': '2a4488', 'b': '101428', 'g': (g, True), 'k': '6a2840'})).box('head', (-1, -4, -6), (2, 2, 3), AU).box('head', (-.5, -2, -6), (1, 2, 1), AU).box('head', (-4, -7.5, -2), (8, 10, 6), F)
    for i, (x, l, r, q) in enumerate(((0, 11, -46, 0), (-2, 10, -52, -22), (2, 10, -52, 22), (-3, 8, -40, -46), (3, 8, -40, 46))): m.part(f'cr{i}', (x, -7, -1), (r, 0, q), 'head').box(f'cr{i}', (-1.5, -l, 0), (3, l, 1), L if i % 2 else F)
    for a in ('right_arm', 'left_arm'): m.box(a, (-2, -2.5, -2), (4, 5, 4), F); [m.box(a, (x, 8, -1.5), (1, 4, 1), AU) for x in (-1.5, .5)]
    plumes(m, F, Mat('2a4488', 'fur'), 9, 13, -10, 2, 2, 'body', 26, 20, tip=5, tipmat=L)
    for l in ('right_leg', 'left_leg'): m.parts[l]['cubes'] = []; m.box(l, (-2, -1, -2), (4, 6, 4), F).box(l, (-.5, 5, 0), (1, 6, 1), AU).box(l, (-1.5, 10, -1), (3, 2, 2), AU); [m.box(l, (x, 11, -4), (1, 1, 4), AU) for x in (-2, -.5, 1)]; m.box(l, (-.5, 11, 1), (1, 1, 3), AU)
    for i, r in enumerate((-24, 0, 24)): k = f'tf{i}'; m.part(k, (r / 12, -1, 2), (52, 0, -r), 'body').box(k, (-1.5, 0, 0), (3, 12, 1), F if i == 1 else L)
    return m
def storm_golem():
    S, D, C = Mat('66718a', 'crackstone', '7fe0ff'), Mat('3e465c', 'stone', '7fe0ff'), Mat('56607c', 'fade', '2a3044'); CU, G = Mat('b8743a', 'plate', 'f0c080'), STORMG
    m = Model('storm_golem'); m.part('body', (0, 11, 0)).box('body', (-5, -4, -4), (10, 4, 8), D).box('body', (-2, -8, -2), (4, 5, 4), G).box('body', (-10, -20, -6), (20, 13, 12), S).box('body', (-5, -18, -7), (10, 9, 2), CU, face=art(['..wwww..', '.wggggw.', 'wggwwggw', 'wggwwggw', '.wggggw.', '..wwww..'], {'w': ('ffffff', True), 'g': ('60c8ff', True)}))
    m.part('cloud', (0, -20, 1), parent='body')
    for x, y, z, w, h, d in ((-11, -5, -5, 9, 6, 9), (2, -6, -4, 10, 7, 9), (-5, -8, 0, 9, 8, 7), (-13, -2, -2, 6, 5, 7), (8, -3, -3, 6, 5, 7)): m.box('cloud', (x, y, z), (w, h, d), C)
    m.part('head', (0, -18, -6), parent='body').box('head', (-4, -7, -4), (8, 7, 7), D, face=art(['........', 'cccccccc', 'kkkkkkkk', 'kgwkkwgk', 'kkkkkkkk', '.g.gg.g.', '..g..g..'], {'c': 'b8743a', 'k': '0c121e', 'g': ('7fe0ff', True), 'w': ('ffffff', True)})).box('head', (-5, -8, -4.5), (10, 2, 8), CU)
    for s in (-1, 1): m.part(f'coil{s}', (s * 6.5, -22, 3), (-14, 0, s * 16), 'body').box(f'coil{s}', (-1, -13, -1), (2, 13, 2), D); [m.box(f'coil{s}', (-2, y, -2), (4, 1, 4), CU) for y in (-6, -8, -10)]; m.box(f'coil{s}', (-2, -16, -2), (4, 4, 4), G)
    for a, s in (('right_arm', -1), ('left_arm', 1)): f = a[:-3] + 'forearm'; m.part(a, (s * 13, -16, 0), (0, 0, -s * 5), 'body').box(a, (-3.5, -3, -4), (7, 8, 8), S).box(a, (-1.5, 5, -1.5), (3, 4, 3), G); m.part(f, (0, 8, 0), (-8, 0, 0), a).box(f, (-4.5, 0, -5), (9, 11, 10), S).box(f, (-5, 3, -5.5), (10, 2, 11), CU).box(f, (-3.5, 11, -4), (7, 3, 8), D)
    for l, s in (('right_leg', -1), ('left_leg', 1)): m.part(l, (s * 4, 11, 0)).box(l, (-2, 0, -2), (4, 5, 4), G).box(l, (-3.5, 3, -4), (7, 10, 8), S)
    return m
def deep_crawler():
    S, U, T, g = Mat('1c4450', 'plate', '40e8c0'), Mat('5a8a94', 'scale'), Mat('e0f0e8', 'bone'), '40ffd0'; GL, D = Gl(g), Mat('12303a', 'chitin', g)
    m = Model('deep_crawler'); m.part('head', (0, 17, -13), (-6, 0, 0)).box('head', (-5, -5, -8), (10, 8, 9), S, face=art(['..........', 'g..g..g..g', '.g.gkkg.g.', '..kkkkkk..', '.kgkgkgkk.', 'kkkkkkkkkk', '.kwkwwkwk.', '..kkkkkk..'], {'g': (g, True), 'k': '06181c', 'w': 'e0f0e8'})).box('head', (-4, -7, -6), (8, 3, 7), D)
    pair(m, 'mnd', 'head', (4, 1, -7), (84, 0, 40), [S, T, T], [(3, 5), (2, 5), (1, 4)], (0, 0, -44)); pair(m, 'ant', 'head', (3, -6, -6), (50, 0, 24), [D, D, GL], [(1, 7), (1, 7), (2, 2)], (-34, 0, 8)); prev = None
    for i, (w, h) in enumerate(((11, 8), (12, 9), (11, 8), (10, 7), (8, 6), (6, 5))):
        k = f'seg{i}'; m.part(k, (0, 18, -13) if i == 0 else (0, 0, 6), (0, (0, 10, -14, 12, -12, 10)[i], 0), prev).box(k, (-w / 2, 4 - h, 0), (w, h - 1, 6), U).box(k, (-w / 2 - 1, 2 - h, .5), (w + 2, 4, 6), S).box(k, (-1, 1 - h, 1.5), (2, 1, 4), GL); prev = k
        for s in (-1, 1): m.part(f'lg{i}{s}', (s * w / 2, 2, 3), (0, 0, -s * 24), k).box(f'lg{i}{s}', (0 if s > 0 else -5, -1, -1), (5, 2, 2), D); m.part(f'lh{i}{s}', (s * 5, 0, 0), (0, 0, s * 38), f'lg{i}{s}').box(f'lh{i}{s}', (-.5, -1, -.5), (1, 6, 1), T)
    m.part('tail0', (0, 0, 5), (34, 0, 0), prev).box('tail0', (-2, -2, 0), (4, 4, 6), S); m.part('tail1', (0, 0, 5), (36, 0, 0), 'tail0').box('tail1', (-1.5, -1.5, 0), (3, 3, 6), S); m.part('sting', (0, 0, 5), (50, 0, 0), 'tail1').box('sting', (-2, -2, 0), (4, 4, 4), D).box('sting', (-1, -1, 4), (2, 2, 6), GL); return m
def crystal_sentinel():
    C, V, G, R = Mat('c86ae0', 'crystal'), Mat('8a3ac0', 'crystal'), Mat('f0a0ff', 'crystal', glow=True), Mat('5a5070', 'plate', 'f0a0ff')
    m = Model('crystal_sentinel'); m.part('body', (0, 9, 0)).box('body', (-3, 3, -3), (6, 6, 6), V).box('body', (-2, 8, -2), (4, 5, 4), C).box('body', (-1, 12, -1), (2, 3, 2), G); [m.part(f'dn{i}', (x, 4, z), (z * 5, 0, -x * 5), 'body').box(f'dn{i}', (-1.5, 0, -1.5), (3, 8 + i % 2 * 2, 3), C if i % 2 else V) for i, (x, z) in enumerate(((-4, 0), (4, 0), (0, 4), (0, -4)))]
    m.part('head', (0, 8, 0)).box('head', (-5, -6, -5), (10, 10, 10), R, face=art(['..pppppp..', '.p......p.', 'p..kkkk..p', 'p.kggggk.p', 'pkggwwggkp', 'pkgwkkwgkp', 'pkggwwggkp', 'p.kggggk.p', '.p.kkkk.p.', '..pppppp..'], {'p': 'c86ae0', 'k': '1a0c28', 'g': ('f080ff', True), 'w': ('ffffff', True)}))
    for i, (x, z, h, rx, rz) in enumerate(((0, 0, 13, 0, 0), (-3, -1, 9, 6, -22), (3, -1, 10, 6, 22), (-1, 3, 9, -24, -8), (2, 3, 7, -26, 16), (-4.5, 1, 6, 0, -52), (4.5, 1, 6, 0, 52))): m.part(f'up{i}', (x, -5, z), (rx, 0, rz), 'head').box(f'up{i}', (-1.5, -h, -1.5), (3, h, 3), (G, C, V)[i % 3])
    m.part('orbit', (0, 9, 0)); [m.part(f'shard{i}', (round(12 * math.cos(i * 1.047 + .5), 1), i % 2 * 5 - 2, round(12 * math.sin(i * 1.047 + .5), 1)), parent='orbit').box(f'shard{i}', (-1.5, -3, -1.5), (3, 7, 3), C).box(f'shard{i}', (-.5, -6, -.5), (1, 3, 1), G).box(f'shard{i}', (-.5, 4, -.5), (1, 3, 1), G) for i in range(6)]; return m
def ember_hound():
    F, D, BN = Mat('2e1c1a', 'lava', 'ff7010'), Mat('1c1214', 'chitin', 'ff7010'), Mat('d8c8a8', 'bone'); FL, H = Fl('d83008', 'ffd050'), Gl('ff8a18')
    m = canine('ember_hound', F, D, art(['wwwwwww', 'wkkwkkw', 'kgkwkgk', 'wkkwkkw', '.wwkww.', '.w.k.w.'], {'w': 'd8c8a8', 'k': '180c0a', 'g': ('ffc040', True)}), Mat('fff0d0', 'bone'))
    m.parts['head']['cubes'][1]['mat'] = BN; m.box('head', (-3, -5, -5.5), (6, 1, 6), BN)
    for z in (-8, -5, -2): m.box('body', (-5, -4, z), (10, 6, 1), H)
    for i, (z, h) in enumerate(((-8, 8), (-4, 9), (0, 7), (4, 5))): m.part(f'fm{i}', (0, -6 + i * .5, z), (-24, 0, 0), 'body').box(f'fm{i}', (-2.5 + i * .5, -h, -1), (5 - i, h, 4), FL)
    for t in 'rl': m.parts['ear' + t]['cubes'] = []
    pair(m, 'horn', 'head', (2.5, -4, -1), (-55, 0, 30), [D, D, H], [(2, 5), (2, 4), (1, 3)], (38, 0, 0))
    return tail(m, 'body', (0, -4, 9), [D, D, D], [(2, 2, 6), (2, 2, 6), (2, 2, 3)], 22, 10).box('tail2', (-2, -6, 2), (4, 7, 4), FL)
def magma_brute():
    R, S, B = Mat('3a2622', 'lava', 'ff8a1e'), Mat('54382e', 'crackstone', 'ffb030'), Mat('26191a', 'stone', 'ff8a1e'); FL, H = Fl('d83008', 'ffd050'), Gl('ffa020')
    m = Model('magma_brute'); m.part('body', (0, 12, 1), (20, 0, 0)).box('body', (-6, -6, -4), (12, 8, 8), R).box('body', (-11, -19, -6), (22, 14, 13), R).box('body', (-6, -14, -6.6), (12, 6, 1), B, face=art(['.oo..yy..oo.', 'oyyooyyooyyo', '.oyyyyyyyyo.', '..oooyyooo..'], {'o': ('ff7010', True), 'y': ('ffd860', True)}))
    m.part('cone', (0, -18, 2), (-26, 0, 0), 'body').box('cone', (-8, -4, -5), (16, 5, 12), B).box('cone', (-6, -8, -4), (12, 4, 10), R).box('cone', (-4.5, -11, -2.5), (9, 3, 7), B).box('cone', (-3, -11.5, -1), (6, 2, 4), H).box('cone', (-3, -19, -1), (6, 8, 4), FL)
    for x, z, h in ((-4, -4.6, 6), (2, -4.6, 9), (-7, 0, 5)): m.box('cone', (x, -9, z), (2, h, 1), H)
    m.part('head', (0, -14, -6), (-22, 0, 0), 'body').box('head', (-5, -7, -7), (10, 8, 8), S, face=art(['kkkkkkkkkk', 'kkkk..kkkk', 'kyyykkyyyk', '.kyykkyyk.', '..oo..oo..', '....kk....', 'k.kk..kk.k', 'kkkkkkkkkk'], {'d': '120c0e', 'k': '120a08', 'y': ('fff080', True), 'o': ('ff8a18', True)})); m.part('jaw', parent='head').box('jaw', (-5.5, 0, -8), (11, 4, 8), R).box('jaw', (-4, -.5, -7.6), (8, 1, 6), H); fangs(m, 'jaw', 0, -2, -8.2, 10, 5, BONE, 2)
    pair(m, 'horn', 'head', (3.5, -5, -2), (0, 0, 75), [B, B, B, H], [(3, 5), (3, 5), (2, 4), (1, 3)], (22, 0, -30))
    for a, s in (('right_arm', -1), ('left_arm', 1)): f = a[:-3] + 'forearm'; m.part(a, (s * 13, -15, 0), (-26, 0, -s * 6), 'body').box(a, (-3.5, -3, -3.5), (7, 12, 7), S).box(a, (-4.5 + s, -5, -4.5), (9, 6, 9), B); m.part(f, (0, 9, 0), parent=a).box(f, (-5, 0, -5), (10, 12, 10), R).box(f, (-4, 10.5, -5.5), (8, 3, 4), H)
    for l, s in (('right_leg', -1), ('left_leg', 1)): m.part(l, (s * 4.5, 12, 1)).box(l, (-3, 0, -3), (6, 12, 6), S).box(l, (-3.5, 8, -4.5), (7, 4, 8), B)
    return m
def soul_reaper():
    R, D, g = Mat('22343c', 'fade', '1f8a88'), Mat('141e26', 'cloth', '45f0e0'), '50fff0'; B, T, BL = BONE, Mat('1a2a32', 'tatter'), Mat('b8d8dc', 'metal', '50fff0')
    m = Model('soul_reaper'); m.part('body', (0, 9, 0), (8, 0, 0)).box('body', (-1.5, -5, -1), (3, 6, 3), B).box('body', (-4, -12, -2.5), (8, 7, 5), RIBS, face=art(['.gggg.', '..gg..', '..gg..'], {'g': (g, True)})).box('body', (-6, -13, -3), (12, 4, 7), D).box('body', (-5.5, -10, 1.5), (11, 11, 2), T)
    m.part('skirt', (0, -1, 0), parent='body').box('skirt', (-4, 0, -3), (8, 8, 6), R); m.part('skirt2', (0, 6, .5), (12, 0, 0), 'skirt').box('skirt2', (-5, 0, -3.5), (10, 9, 7), T)
    m.part('head', (0, -12, -1), (-8, 0, 0), 'body').box('head', (-3.5, -8, -4), (7, 8, 7), B, face=art(['.......', '.......', '.bb.bb.', '.bg.gb.', '.bb.bb.', '...b...', '.......', 'wbwbwbw'], {'b': '0c1014', 'g': (g, True), 'w': 'f0e8d0'})).box('head', (-5, -9.5, -5), (10, 2, 9), D).box('head', (-5, -8, -4.5), (2, 9, 8), D).box('head', (3, -8, -4.5), (2, 9, 8), D).box('head', (-4.5, -9, 2), (9, 11, 3), D).box('head', (-2, -11, 0), (4, 3, 7), D)
    pair(m, 'horn', 'head', (4, -9, -2), (-20, 0, 50), [B, B, SOULG], [(2, 6), (2, 5), (1, 4)], (0, 0, -48))
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 6, -10, 0), (-22, 0, -s * 10), 'body').box(a, (-1, 0, -1), (2, 14, 2), B).box(a, (-2.5, -2, -2.5), (5, 9, 5), D).box(a, (-2.5, 6, -2), (5, 6, 5), T); [m.box(a, (x, 13, -1.5), (1, 3, 1), B) for x in (-1.5, .5)]
    for i, (x, r) in enumerate(((-5, 26), (5, -26), (0, 0))): m.part(f'tent{i}', (x, -12, 4), (26, 0, r), 'body').box(f'tent{i}', (-2.5, 0, 0), (5, 22 - abs(x), 1), R)
    m.part('weapon', (0, 13, 0), (-48, 0, 0), 'right_arm').box('weapon', (-.5, -.5, -22), (1, 1, 34), WOOD).box('weapon', (-1, -1.5, -24), (2, 3, 4), B); sickle(m, 'weapon', (0, 0, -22), BL, SOULG)
    m.part('lantern', (0, 15, -.5), (22, 0, 0), 'left_arm').box('lantern', (-.5, 0, -.5), (1, 3, 1), IRON).box('lantern', (-2, 3, -2), (4, 1, 4), DARK).box('lantern', (-1.5, 4, -1.5), (3, 4, 3), SOULG).box('lantern', (-2, 8, -2), (4, 1, 4), DARK); return m
def hell_knight():
    H, K, g = Mat('6a1c22', 'plate', 'ffb040'), Mat('2a2028', 'plate', 'c85020'), 'ffb020'; E, F, D = Gl('ff7a18'), Fl('d83008', 'ffe070'), Mat('1e181e', 'metal', 'ff7a18')
    m = titan('hell_knight', 13, (12, 9, 7), (8, 6, 6), 5, 5, 15, H, K, D, D, legx=3, greave=H, foot=K); m.box('body', (-3, -13, -4), (6, 5, 1), K, face=art(['.g..g.', 'gg..gg', '.gggg.', 'g.gg.g', '..gg..'], {'g': (g, True)})).box('body', (-5, -2, -3.6), (10, 3, 7), H); [m.box('body', (x, -5, -3.4), (1, 3, 1), E) for x in (-3, -.5, 2)]; m.part('skirt', (0, 0, 0), parent='body'); [m.box('skirt', (x, 0, -3.8), (3, 7, 8), H) for x in (-6, 3)]; m.box('skirt', (-2, 1, -3.6), (4, 9, 1), Mat('8a2018', 'tatter', 'ffb040'))
    m.part('head', (0, -15, -1), parent='body').box('head', (-4, -8, -4), (8, 9, 8), K, face=art(['c......c', '.c....c.', '..c..c..', 'kk....kk', 'kgkkkkgk', '.kgkkgk.', '..k..k..', 'ckckckck', '.c.cc.c.'], {'c': 'ffb040', 'k': '100808', 'g': (g, True)})).box('head', (-1, -9.5, -5), (2, 6, 9), H).box('head', (-3, -13, -1), (6, 5, 4), F).box('head', (-1.5, -16, 2), (3, 8, 5), F); pair(m, 'horn', 'head', (4, -6, -1), (14, 0, 80), [K, BONE, BONE, E], [(3, 5), (3, 6), (2, 5), (1, 3)], (10, 0, -40))
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.box(a, (-4 + s, -4, -4), (8, 5, 8), H).box(a, (-3 + s, 1, -3.5), (6, 2, 7), K).box(a, (-3, 6, -3), (6, 5, 6), K); [m.part(f'sk{s}{i}', (s * (1 + i * 2), -3, 0), (0, 0, s * (12 + i * 26)), a).box(f'sk{s}{i}', (-1, -7 + i, -1), (2, 7 - i, 2), BONE) for i in range(3)]
    cape(m, Mat('5a1418', 'fade', 'ff7a20'), 24, 14, 4, -15); m.parts['cape']['parent'] = 'body'; m.part('weapon', (0, 12, 0), (-32, 0, 0), 'right_arm').box('weapon', (-1, -1, -3), (2, 2, 9), D).box('weapon', (-1.5, -5, -5), (3, 10, 2), H).box('weapon', (-1, -3, -26), (2, 6, 21), K).box('weapon', (-1.5, -1, -28), (3, 2, 23), E); [m.box('weapon', (-1, y, z), (2, 2, 3), K) for y, z in ((-5, -10), (3, -14), (-5, -18), (3, -22))]; return m
def void_walker():
    K, H = Mat('24163a', 'void', 'b858ff'), Mat('2e1c4c', 'fade', 'b050e8'); T, C = Mat('ead8f8', 'bone'), Mat('1a1030', 'chitin', 'c05cff')
    m = Model('void_walker'); m.part('body', (0, 2, 0), (5, 0, 0)).box('body', (-2.5, -5, -1.5), (5, 6, 3), C).box('body', (-4, -15, -2.5), (8, 10, 5), K, face=art(['kk....kk', 'kpp..ppk', '..kppk..', 'kpp..ppk', '..pwwp..', 'kpp..ppk', '..pppp..', 'kp....pk'], {'k': '0c0618', 'p': ('a040f0', True), 'w': ('ffffff', True)})).box('body', (-5.5, -16, -3), (11, 3, 6), C)
    m.part('head', (0, -15, -1), parent='body').box('head', (-3, -11, -4), (6, 11, 7), C, face=art(['..pp..', '.pwwp.', '..pp..', 'p.pp.p', 'wp..pw', '.p..p.', '..pp..', '.kppk.', '.kppk.', '.kppk.', '..pp..'], {'p': ('c060ff', True), 'w': ('ffffff', True), 'k': '0a0414'})).box('head', (-4, -10, -2), (8, 5, 6), K); m.part('jaw', (0, -1, 0), parent='head').box('jaw', (-2, 0, -4), (4, 3, 5), C)
    for i, (x, h, r) in enumerate(((-3, 6, -26), (-1.2, 9, -9), (1.2, 9, 9), (3, 6, 26))): m.part(f'cw{i}', (x, -10, 1), (-16, 0, r), 'head').box(f'cw{i}', (-1, -h, -1), (2, h, 2), VOIDG if i in (1, 2) else T)
    for a, s in (('right_arm', -1), ('left_arm', 1)):
        f = a[:-3] + 'forearm'; m.part(a, (s * 5.5, -14, 0), (-4, 0, -s * 7), 'body').box(a, (-1, -1, -1), (2, 13, 2), C).box(a, (-2, -2, -2), (4, 4, 4), K); m.part(f, (0, 11, 0), (-14, 0, 0), a).box(f, (-1.5, 0, -1.5), (3, 14, 3), H); [m.box(f, (x, 13, z), (1, 7, 1), VOIDG) for x, z in ((-1.5, -1.5), (.5, -1.5), (-.5, .5))]; curl(m, f'el{s}', a, (0, 11, 1), (-125, 0, 0), [T], [(1, 5)])
    for l, s in (('right_leg', -1), ('left_leg', 1)): h = l[:-3] + 'shin'; m.part(l, (s * 2, 2, 0)).box(l, (-1.5, 0, -1.5), (3, 12, 3), K); m.part(h, (0, 11, 0), parent=l).box(h, (-1, 0, -1), (2, 11, 2), H).box(h, (-1.5, 9, -3), (3, 2, 5), C)
    m.part('cape', (0, -15, 2.5), (10, 0, 0), 'body').box('cape', (-4, 0, 0), (8, 26, 1), Mat('3a1c60', 'tatter')); return orbiters(m, VOIDG, 3, 10, -8, (2, 4, 2))
def void_eye():
    E, V, g = Mat('e0c8ec', 'eye', 'b040ff'), Mat('2a1840', 'void', 'c05cff'), 'ff80ff'; L, T = Mat('3a2058', 'plate', 'b058f0'), Mat('ead8f8', 'bone')
    m = Model('void_eye'); m.part('head', (0, 3, 0)).box('head', (-7, -7, -7), (14, 14, 14), E, face=art(['r..r......r..r', '.rr..pppp..rr.', '...ppppppppr..', '..ppvvvvvvpp..', '.rpvvgkkgvvpr.', '.ppvgkkkkgvpp.', 'rppvgkwkkgvppr', '.ppvgkkkkgvpp.', '.ppvgkkkkgvpp.', '.rpvvgkkgvvpr.', '..ppvvvvvvpp..', '..rppppppppr..', '.r...pppp...r.', 'r..r......r..r'], {'r': 'b04880', 'p': ('8020d0', True), 'v': ('c060ff', True), 'g': ('ffb0ff', True), 'k': '08030e', 'w': ('ffffff', True)}))
    m.part('lid', (0, -5, 1), (-14, 0, 0), 'head').box('lid', (-8, -4, -9), (16, 6, 16), V).box('lid', (-8.5, 0, -10), (17, 2, 3), L); m.part('jaw', (0, 6, 2), (10, 0, 0), 'head').box('jaw', (-8, -1, -9), (16, 4, 14), V); fangs(m, 'jaw', 0, -3, -9.6, 14, 6, T, 2); fangs(m, 'lid', 0, 2, -9.8, 14, 6, T, 2)
    for i, (x, z, rx, rz, h) in enumerate(((-6, -4, 16, -34, 8), (0, -5, 14, 0, 10), (6, -4, 16, 34, 8), (-4, 3, -20, -22, 11), (4, 3, -20, 22, 11))): k = curl(m, f'st{i}x', 'lid', (x, -3, z), (rx, 0, rz), V, [(2, h // 2), (2, h // 2)], (10 if rx > 0 else -14, 0, rz * .3)); m.part(f'se{i}', (0, -h / 2, 0), (-rx, 0, 0), k).box(f'se{i}', (-1.5, -3, -1.5), (3, 3, 3), E, face=art(['vvv', 'vkv', 'vvv'], {'v': ('d070ff', True), 'k': '08030e'}))
    for i, (x, z) in enumerate(((-5, -3), (3, -4), (-4, 4), (5, 3), (0, 1))): m.part(f'tent{i}', (x, 9, z), parent='head').box(f'tent{i}', (-1.5, -1, -1.5), (3, 5, 3), V); m.part(f'tu{i}', (0, 4, 0), (14 - i * 7, 0, i * 6 - 12), f'tent{i}').box(f'tu{i}', (-1, 0, -1), (2, 4 + i % 3, 2), V).box(f'tu{i}', (-.5, 4 + i % 3, -.5), (1, 2, 1), VOIDG)
    m.part('orbit', (0, 2, 0)); [m.part(f'shard{i}', (round(16 * math.cos(i * 1.257), 1), i % 2 * 8 - 4, round(16 * math.sin(i * 1.257), 1)), parent='orbit').box(f'shard{i}', (-1, -2.5, -1), (2, 5, 2), VOIDG) for i in range(5)]; return m
# --------------------------------------------------------------- jefes
def crypt_warden():
    A, S, g = Mat('5e5a4c', 'plate', '9aa060'), Mat('74786c', 'stone'), 'b6ff4a'; G = Gl(g); T = Mat('46512e', 'tatter')
    m = titan('crypt_warden', 11, (13, 9, 7), (4, 6, 4), 4, 4, 14, RIBS, BONE, BONE, BONE, legx=4, lean=8, greave=A, foot=A)
    m.box('body', (-3, -7, -3.5), (6, 4, 6), G).box('body', (-7, -15.5, -4), (7, 6, 8), A).box('body', (-6, -2, -3.5), (12, 3, 7), A).box('body', (-1.5, -2, -4), (3, 3, 1), G)
    m.part('skirt', (0, 1, 0), parent='body').box('skirt', (-6, 0, -4), (12, 9, 8), T).box('skirt', (-2, 0, -4.6), (4, 11, 1), Mat('2c3420', 'cloth', g))
    m.part('head', (0, -14, -3), (-8, 0, 0), 'body').box('head', (-5, -9, -5), (10, 9, 9), BONE, face=art(['..........', '.bb....bb.', 'bbbb..bbbb', 'bbgb..bgbb', 'bbgg..ggbb', '.bb.bb.bb.', '....bb....', 'b.b.b.b.b.', 'wbwbwbwbwb'], {'b': '120d10', 'g': (g, True), 'w': 'efe6c8'})).box('head', (-5.5, -11, -5.5), (11, 3, 10), Mat('6a5a30', 'plate', 'c8b060')).box('head', (-1, -15, -6), (2, 5, 1), G)
    for x, h in ((-5.5, 4), (-3, 2), (2, 2), (4.5, 3)): m.box('head', (x, -11 - h, -5.5), (1, h, 1), OLD)
    m.part('jaw', (0, 0, 2), parent='head').box('jaw', (-4, -.5, -6.5), (8, 3, 7), BONE, face=art(['wbwbwbwb', '........', '........'], {'b': '120d10', 'w': 'efe6c8'}))
    SK = art(['.bb.bb.', '.gb.bg.', '...b...', '.b.b.b.'], {'b': '120d10', 'g': (g, True)})
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.box(a, (-3.5 + s, -5, -3.5), (7, 6, 7), OLD, face=SK).box(a, (-3 + s, 1, -3), (6, 2, 6), A).box(a, (-.5 + s * 3, -9, -.5), (1, 4, 1), BONE).box(a, (-2.5, 7, -2.5), (5, 5, 5), A)
    m.part('coffin', (0, -15, 4), (4, 0, 14), 'body'); W = Mat('4a3322', 'wood', '6a4a2c')
    m.box('coffin', (-4, -9, 0), (8, 3, 5), W).box('coffin', (-6, -6, 0), (12, 9, 5), W).box('coffin', (-5, 3, 0), (10, 13, 5), W).box('coffin', (-1, -6, 4.5), (2, 17, 1), G).box('coffin', (-4, -2, 4.5), (8, 2, 1), G).box('coffin', (-6.5, -7, -.5), (13, 2, 6), A).box('coffin', (-5.5, 9, -.5), (11, 2, 6), A)
    m.part('weapon', (0, 11, 0), (-20, 0, 0), 'right_arm').box('weapon', (-1, -1, -14), (2, 2, 20), WOOD).box('weapon', (-5, -8, -19), (10, 14, 6), S, face=art(['..gggg..', '...gg...', '.gggggg.', '.gggggg.', '...gg...', '...gg...', '...gg...'], {'g': (g, True)})).box('weapon', (-4, -10, -18.5), (8, 2, 5), S).box('weapon', (-5.5, 1, -19.5), (11, 2, 7), A)
    m.part('lantern', (0, 12, 0), parent='left_arm').box('lantern', (-.5, 0, -.5), (1, 3, 1), IRON).box('lantern', (-2.5, 3, -2.5), (5, 1, 5), A).box('lantern', (-1.5, 4, -1.5), (3, 4, 3), G).box('lantern', (-2.5, 8, -2.5), (5, 1, 5), A)
    return m
def weaver_queen():
    K, H, g = Mat('3a2046', 'chitin', 'ff3060'), Mat('522c60', 'chitin', 'ff80a0'), 'ff3060'; G, W = Gl(g), Mat('e4dcec', 'tatter'); SK = Mat('d6bccc', 'skin')
    m = Model('weaver_queen'); m.part('body', (0, 12, 0)).box('body', (-6, -4, -6), (12, 8, 12), H)
    m.part('abdomen', (0, 10, 5), (22, 0, 0)).box('abdomen', (-9, -8, 1), (18, 15, 17), K, paint={'back': art(['gggggg', '.gggg.', '..gg..', '.gggg.', 'gggggg'], {'g': (g, True)})}).box('abdomen', (-7, -11, 3), (14, 3, 12), H, paint={'top': art(['.gg....gg.', 'gggg..gggg', '.gggggggg.', '...gggg...', '.gg.gg.gg.', '....gg....'], {'g': (g, True)})}).box('abdomen', (-6, -6, 18), (12, 10, 4), H).box('abdomen', (-1.5, -2, 21), (3, 3, 4), W)
    for z in (4, 8, 12): m.box('abdomen', (-1, -16 + z // 4, z), (2, 6, 2), G)
    limbs(m, K, Mat('d8b0c8', 'bone'), 8, 6, 12, 2.5, (13, 48), (13, 50), 2, 25)
    m.part('torso', (0, -3, -3), (6, 0, 0), 'body').box('torso', (-3, -7, -2.5), (6, 8, 5), K).box('torso', (-5, -13, -3.5), (10, 7, 7), H, face=art(['g........g', '.gg....gg.', '...g..g...', '..gg..gg..', '....gg....'], {'g': (g, True)})).box('torso', (-6, -14, -3), (12, 3, 6), W)
    m.part('head', (0, -13, -1), (-6, 0, 0), 'torso').box('head', (-4, -9, -5), (8, 9, 8), SK, face=art(['.g....g.', '..g..g..', 'gg....gg', 'bgg..ggb', '..b..b..', '...bb...', '.bwbbwb.', '..w..w..'], {'g': (g, True), 'b': '2a0818', 'w': 'ffffff'})).box('head', (-5, -10, -3), (10, 17, 8), W).box('head', (-4.5, -10, -5.5), (9, 2, 3), GOLD).box('head', (-1, -8, -5.6), (2, 2, 1), G)
    pair(m, 'cr', 'head', (3, -9, -2), (10, 0, 25), [K, K, G], [(2, 7), (1, 6), (1, 3)], (0, 0, -40)); pair(m, 'cs', 'head', (4, -8, 0), (-10, 0, 55), [K, K, G], [(2, 6), (1, 6), (1, 3)], (0, 0, -40)); m.box('head', (-.5, -16, -4), (1, 7, 1), G)
    for a, s in (('right_arm', -1), ('left_arm', 1)):
        m.part(a, (s * 6, -11, 0), (-25, 0, -s * 14), 'torso').box(a, (-1.5, -2, -1.5), (3, 11, 3), H).box(a, (-2, -3, -2), (4, 3, 4), K)
        f = a[:-3] + 'forearm'; m.part(f, (0, 8, 0), (-65, 0, s * 10), a).box(f, (-1, 0, -1), (2, 9, 2), K).box(f, (-.5, 8, -2.5), (1, 12, 4), Mat('ecdfe8', 'metal', g)).box(f, (-.6, 8, -3), (1, 11, 1), G)
    aureole(m, 'torso', (0, -15, 5), 12, Mat('e4dcec', 'bone'), 12, (1, 1), G, 5); return m
def crimson_pharaoh():
    C, N, B = Mat('9c1c2c', 'cloth', 'e8b030'), Mat('dca832', 'gold', '1c3f8a'), Mat('c8b088', 'wrap'); R = Gl('ff4030'); AU = Mat('d8a02c', 'plate', 'ffe080'); F = Mat('1f4a8a', 'feather', 'e8b030')
    m = titan('crimson_pharaoh', 12, (10, 9, 6), (7, 6, 5), 4, 3, 14, C, B, B, B, foot=AU)
    m.box('body', (-6, -16, -4), (12, 3, 8), AU).box('body', (-5, -13, -3.6), (10, 3, 1), F).box('body', (-1.5, -13, -4.5), (3, 4, 2), R)
    m.part('skirt', (0, -2, 0), parent='body').box('skirt', (-5.5, 0, -3.5), (11, 9, 7), C).box('skirt', (-6, 0, -4), (12, 2, 8), AU).box('skirt', (-2, 2, -4.4), (4, 11, 1), N)
    m.part('skirt2', (0, 7, 0), parent='skirt').box('skirt2', (-6.5, 0, -4.5), (13, 5, 9), Mat('6e1020', 'tatter', 'e8b030'))
    m.part('head', (0, -15, -1), parent='body').box('head', (-4, -9, -4), (8, 9, 8), Mat('e2b038', 'metal', 'fff0a0'), face=art(['yyyyyyyy', 'bbbyybbb', 'yyyyyyyy', 'bkkyykkb', 'krrkkrrk', 'yykyykyy', 'yyyyyyyy', 'yykkkkyy', 'yyyyyyyy'], {'b': '1c3f8a', 'k': '1a0c10', 'r': ('ff3020', True)})).box('head', (-1, -1, -5), (2, 6, 2), Mat('1c3f8a', 'metal', 'e8b030'))
    m.box('head', (-5, -11, -4.5), (10, 3, 9), N).box('head', (-6.5, -9, -2), (13, 10, 6), N).box('head', (-6, 0, -3.5), (3, 7, 3), N).box('head', (3, 0, -3.5), (3, 7, 3), N)
    curl(m, 'cobra', 'head', (0, -10, -4), (35, 0, 0), [AU, AU, R], [(2, 4), (3, 4), (1, 2)], (-35, 0, 0)); aureole(m, 'head', (0, -7, 5.5), 10, AU, 12, (3, 1), R, 5)
    for a, s in (('right_arm', -1), ('left_arm', 1)):
        for i, (l, r) in enumerate(((11, 70), (10, 46), (8, 22))): k = f'fal{s}{i}'; m.part(k, (0, -2, (i - 1) * 1.6), (0, 0, -s * r), a).box(k, (-2, 0, -.5), (4, l, 1), F)
        m.box(a, (-2.5, -3.5, -2.5), (5, 4, 5), AU).box(a, (-2, 7, -2), (4, 4, 4), AU)
    m.part('tent0', (-1, 10, 1), parent='right_arm').box('tent0', (-1, 0, 0), (2, 8, 1), Mat('d8c49c', 'tatter')); m.part('tent1', (1, 9, 1), parent='left_arm').box('tent1', (-1, 0, 0), (2, 10, 1), Mat('d8c49c', 'tatter'))
    cape(m, Mat('7a1424', 'cloth', 'e8b030'), 24, 15, 3.5, -15); m.parts['cape']['parent'] = 'body'
    m.part('weapon', (0, 11, 0), (-55, 0, 0), 'right_arm').box('weapon', (-.5, -.5, -20), (1, 1, 30), AU).box('weapon', (-2.5, -3, -26), (5, 6, 6), R).box('weapon', (-1, -5, -25), (2, 3, 4), AU).box('weapon', (-1, 2, -25), (2, 3, 4), AU).box('weapon', (-1, -6, -30), (2, 2, 7), AU).box('weapon', (-1, 4, -30), (2, 2, 7), AU)
    m.part('orbit', (0, 6, 0))
    for i in range(3): import math; q = i * 2.094; m.part(f'shard{i}', (round(15 * math.cos(q), 1), 0, round(15 * math.sin(q), 1)), parent='orbit').box(f'shard{i}', (-2, -4, -.5), (4, 7, 1), AU, face=art(['.rr.', 'r..r', '.rr.', '.r..', '.rr.'], {'r': ('ff5030', True)}))
    return m
def glacial_king():
    P, F, I = Mat('2f5a94', 'plate', 'cdf3ff'), Mat('eaf4fc', 'fur'), Mat('8fd4f2', 'crystal'); D = Mat('24446e', 'metal', 'a8ecff')
    m = titan('glacial_king', 13, (14, 10, 8), (10, 6, 6), 5, 5, 14, P, D, D, D, legx=3.5, greave=P, foot=P)
    m.box('body', (-9, -18, -5.5), (18, 5, 11), F).box('body', (-6, -14, -6.2), (12, 3, 2), F).box('body', (-6, -2, -3.5), (12, 3, 7), Mat('b8c8d8', 'plate', '4a7ab8')).box('body', (-1.5, -2.5, -4.2), (3, 4, 1), ICEG)
    m.part('skirt', (0, 0, 0), parent='body').box('skirt', (-6.5, 0, -4), (4, 9, 8), P).box('skirt', (2.5, 0, -4), (4, 9, 8), P).box('skirt', (-2.5, 0, -3.8), (5, 10, 1), Mat('1c3458', 'cloth', 'a8ecff'))
    m.part('head', (0, -17, -2), parent='body').box('head', (-4, -8, -5), (8, 9, 8), Mat('86b4d4', 'skin'), face=art(['........', 'dddddddd', 'wddddddw', 'kggkkggk', '.kk..kk.', '...dd...', 'wwwwwwww', 'wwkkkkww', 'wwwwwwww'], {'d': '4a78a4', 'w': 'f4faff', 'k': '142840', 'g': ('d8ffff', True)}))
    m.box('head', (-5, -1, -6.5), (10, 6, 4), F).box('head', (-3.5, 5, -6), (7, 5, 3), F).box('head', (-2, 10, -5.5), (1, 4, 1), I).box('head', (0, 10, -5.8), (2, 6, 2), I).box('head', (-5, -8, -1), (10, 10, 5), F).box('head', (-4.5, -11, -5.5), (9, 3, 9), Mat('b8c8d8', 'plate', '4a7ab8')).box('head', (-1, -18, -5.8), (2, 8, 2), ICEG)
    pair(m, 'ant', 'head', (4, -10, -2), (0, 0, 40), [I, I, ICEG], [(3, 7), (2, 7), (1, 5)], (-8, 0, -30));
    for s, t in ((-1, 'r'), (1, 'l')): curl(m, 'pt' + t, f'ant{t}0', (0, -5, 0), (0, 0, s * 55), [I, ICEG], [(2, 5), (1, 3)], (0, 0, -s * 35)); curl(m, 'pu' + t, f'ant{t}1', (0, -4, 0), (20, 0, s * 50), [ICEG], [(1, 5)])
    for a, s in (('right_arm', -1), ('left_arm', 1)):
        m.box(a, (-3.5 + s, -4, -4.5), (7, 6, 9), P).box(a, (-3, 6, -3), (6, 6, 6), P)
        for i, (r, l, z) in enumerate(((20, 9, -2), (45, 11, 1), (68, 7, -1))): k = f'ice{s}{i}'; m.part(k, (s * 2, -2, z), (0, 0, s * r), a).box(k, (-1.5, -l, -1.5), (3, l, 3), I if i % 2 else ICEG)
    m.part('cape', (0, -16, 4.5), (8, 0, 0), 'body').box('cape', (-9, 0, 0), (18, 28, 1), Mat('1e3a68', 'fade', 'bfeaff'))
    m.part('weapon', (0, 11, 0), (-28, 0, 0), 'right_arm').box('weapon', (-1, -1, -4), (2, 2, 11), D).box('weapon', (-1.5, -6, -6), (3, 12, 2), P).box('weapon', (-1, -3, -26), (2, 6, 20), I).box('weapon', (-1.5, -1, -28), (3, 2, 22), ICEG).box('weapon', (-1, -2, -30), (2, 3, 4), I).box('weapon', (-1, -5, -14), (2, 3, 4), I).box('weapon', (-1, 2, -20), (2, 3, 4), I)
    return m
def mire_mother():
    S, B, O = Mat('46552c', 'scale'), Mat('7e8a4a', 'scale'), Mat('32401f', 'moss', '7aa83c'); g = 'd4ff40'; G, V, T = Gl('9ae030'), Mat('3c5a22', 'tatter'), Mat('e8e0b8', 'bone')
    m = Model('mire_mother'); m.part('body', (0, 15, 0)).box('body', (-10, -9, -12), (20, 12, 24), S).box('body', (-8, 2, -10), (16, 3, 20), B).box('body', (-8.5, -13, -7), (17, 5, 18), O).box('body', (-5, -15, -2), (10, 3, 10), O)
    for s in (-1, 1): m.part(f'vine{s}', (s * 10, -8, 0), (0, 0, -s * 8), 'body').box(f'vine{s}', (-.5, 0, -10), (1, 12, 20), V)
    for x, z, r, h in ((-6, -3, 3, 5), (4, 3, 4, 7), (-3, 7, 3, 4)): m.box('body', (x, -13 - h, z), (2, h + 1, 2), Mat('d8ceb0')).box('body', (x + 1 - r, -15 - h, z + 1 - r), (2 * r, 3, 2 * r), Mat('8a3a5a', 'moss', 'f0c0d0'))
    for x, z in ((3, -5), (6, -3), (5, -7), (-7, 4), (-5, 1)): m.box('body', (x, -15, z), (3, 3, 3), G)
    for i, (x, z) in enumerate(((-9, -8), (9, -8), (-9, 8), (9, 8))): m.part(f'leg{i}', (x, 13, z)).box(f'leg{i}', (-3, -2, -3), (6, 13, 6), S).box(f'leg{i}', (-4, 8, -5), (8, 3, 8), B); [m.box(f'leg{i}', (q, 9, -7), (2, 2, 2), T) for q in (-4, -1, 2)]
    tail(m, 'body', (0, -4, 11), [S, S, B], [(9, 8, 10), (6, 6, 10), (4, 4, 8)], 8, -8); m.box('tail0', (-1, -7, 2), (2, 4, 7), G).box('tail1', (-.5, -6, 1), (1, 4, 8), V)
    def hd(nm, up, w, crest):
        m.part(nm, (0, -7, 0), (-20 if crest else -35, 0, 0), up).box(nm, (-w / 2, -4, -8), (w, 6, 10), S, face=art(['g......g', 'gg....gg', '.k....k.'] if w == 8 else ['g....g', 'gg..gg'], {'g': (g, True), 'k': '101804'})).box(nm, (-w / 2 + 1, -2, -14), (w - 2, 4, 7), B, face=art(['k..k'], {'k': '101804'})).box(nm, (-w / 2 - .5, -5, -8.5), (3, 2, 6), O).box(nm, (w / 2 - 2.5, -5, -8.5), (3, 2, 6), O)
        fangs(m, nm, 0, 2, -14.2, w - 2, 4, T, 2); j = 'jaw' if crest else nm + 'j'; m.part(j, (0, 2, 0), (18, 0, 0), nm).box(j, (-w / 2 + .5, 0, -13), (w - 1, 2, 13), B).box(j, (-w / 2 + 1.5, -.5, -12), (w - 3, 1, 10), Mat('b04060')); fangs(m, j, 0, -2, -13.2, w - 1, 4, T, 2)
        m.part(nm + 'fr', (0, 0, 1.5), (-15, 0, 0), nm).box(nm + 'fr', (-w, -8, 0), (2 * w, 11, 1), Mat('8a9a3a', 'membrane', g))
    curl(m, 'nk', 'body', (0, -7, -9), (32, 0, 0), S, [(7, 8), (6, 8), (6, 8)], (-14, 0, 0)); m.box('nk1', (-2, -7, -4), (4, 7, 2), G); hd('head', 'nk2', 8, True)
    for s, t, n in ((-1, 'r', 'headr'), (1, 'l', 'headl')): curl(m, 'nk' + t, 'body', (s * 7, -7, -8), (38, 0, s * 42), S, [(5, 8), (5, 8), (4, 7)], (-12, 0, -s * 20)); hd(n, f'nk{t}2', 6, False)
    pair(m, 'root', 'head', (3, -4, -1), (-25, 0, 30), Mat('5a4a30', 'wood', '7aa83c'), [(2, 5), (2, 5), (1, 4)], (25, 0, -30)); return m
def storm_lord():
    P, K, g = Mat('3c4e80', 'plate', '9fdcff'), Mat('2a3352', 'metal', '7fe0ff'), '9be8ff'; F, C = Mat('4464b0', 'feather', 'dff4ff'), Mat('4a5478', 'fade', '1c2036')
    m = titan('storm_lord', 9, (13, 9, 7), (8, 6, 5), 4, 4, 14, P, K, K, K); [m.order.remove(l) or m.parts.pop(l) for l in ('right_leg', 'left_leg')]
    m.box('body', (-2, -13, -4.4), (4, 5, 1), STORMG).box('body', (-5, -1, -3.5), (10, 3, 7), Mat('c8d4ec', 'plate', '5078c0')).box('body', (-7, -16, -4), (14, 3, 8), Mat('c8d4ec', 'plate', '5078c0'))
    m.part('skirt', (0, 2, 0), parent='body').box('skirt', (-6, 0, -5), (12, 5, 10), C).box('skirt', (-8, 2, -3), (5, 5, 7), C).box('skirt', (3, 1, -4), (5, 5, 7), C).box('skirt', (-3, 3, -7), (6, 5, 5), C).box('skirt', (-4, 2, 3), (7, 6, 5), C)
    m.part('skirt2', (0, 5, 0), parent='skirt').box('skirt2', (-4.5, 0, -4), (9, 4, 8), C).box('skirt2', (-3, 4, -2), (6, 3, 5), C).box('skirt2', (-1.5, 6, 0), (3, 2, 3), C)
    for i, (x, z, r) in enumerate(((-5, -4, 14), (4, -5, -10), (6, 3, -20))): k = f'bolt{i}'; m.part(k, (x, 5, z), (0, 0, r), 'skirt').box(k, (0, 0, 0), (1, 4, 1), STORMG).box(k, (1, 3, 0), (1, 4, 1), STORMG)
    m.part('head', (0, -15, -1), parent='body').box('head', (-4, -9, -4.5), (8, 9, 8), P, face=art(['..n..n..', '.n.nn.n.', 'n......n', 'ggk..kgg', 'kggkkggk', '.kk..kk.', '..kkkk..', '.k.kk.k.', '...kk...'], {'g': ('ffffff', True), 'k': '0c1020', 'n': 'dff4ff'})).box('head', (-1.5, -6, -7), (3, 3, 3), Mat('e8c048', 'plate', 'fff0a0')).box('head', (-1, -3, -6.5), (2, 2, 2), Mat('e8c048', 'metal')).box('head', (-1, -13, -5), (2, 5, 9), F)
    for s in (-1, 1):
        for i, (l, r) in enumerate(((9, 28), (11, 48), (8, 70))): k = f'crest{s}{i}'; m.part(k, (s * 4, -6, i), (-12, 0, s * r), 'head').box(k, (-1.5, -l, 0), (3, l, 1), Mat('dff4ff', 'feather', '4464b0'))
    m.part('drums', (0, -15, 7), parent='body'); T = art(['.www.', 'w.w.w', 'wwwww', 'w.w.w', '.www.'], {'w': (g, True)})
    for i in range(7): r = -96 + i * 32; k = f'dr{i}'; m.part(k, (0, 0, 0), (0, 0, r), 'drums').box(k, (-4, -16, .5), (8, 1, 1), Mat('e8c048', 'metal')).box(k, (-2.5, -19, -1), (5, 5, 3), Mat('8a2838', 'wood', 'e8c048'), face=T)
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.box(a, (-3 + s, -4, -3.5), (6, 6, 7), P).box(a, (-2.5, 7, -2.5), (5, 5, 5), P).box(a, (-.5 + s * 2, -9, -.5), (1, 5, 1), STORMG).box(a, (-.5 + s * 3, -11, -.5), (1, 4, 1), STORMG)
    plumes(m, F, K, 12, 16, -12, 4, 3, 'body', 18, 25, tip=5, tipmat=Mat('dff4ff', 'feather', '4464b0'))
    m.part('weapon', (0, 11, 0), (-35, 0, 0), 'right_arm').box('weapon', (-.5, -.5, -18), (1, 1, 30), Mat('e8c048', 'metal')).box('weapon', (-1, -4, -20), (2, 8, 2), P)
    for y in (-4, -.5, 3): m.box('weapon', (-.5, y, -28 if y == -.5 else -25), (1, 1, 9 if y == -.5 else 6), STORMG)
    m.box('left_arm', (-2.5, 12, -2.5), (5, 5, 5), STORMG); return m
def obsidian_colossus():
    R, G = Mat('3c3258', 'crackstone', 'a24dff'), Gl('b868ff'); O = Mat('2a2240', 'crackstone', 'c070ff'); P = Mat('4a3e70', 'crystal')
    m = Model('obsidian_colossus'); m.part('body', (0, 11, 0), (6, 0, 0)).box('body', (-6, -4, -4), (12, 5, 8), O).box('body', (-2.5, -9, -2), (5, 6, 5), G).box('body', (-12, -23, -6), (11, 15, 12), O).box('body', (1, -22, -6), (11, 14, 12), R).box('body', (-1.5, -21, -4), (3, 12, 9), G).box('body', (-7, -10, -5), (14, 3, 9), R)
    for i, (x, y, z, rx, rz, w, h) in enumerate(((-9, -22, 2, -12, -28, 5, 15), (-4, -22, 4, -25, -8, 4, 18), (3, -21, 4, -28, 12, 4, 13), (8, -21, 2, -10, 30, 5, 11), (-11, -20, -1, 5, -55, 3, 9), (11, -19, 0, 0, 58, 3, 10))): m.part(f'sp{i}', (x, y, z), (rx, 0, rz), 'body').box(f'sp{i}', (-w / 2, -h, -w / 2), (w, h, w), P if i % 2 else G).box(f'sp{i}', (-w / 2 - .5, -h // 2, -w / 2 - .5), (w + 1, h // 2, w + 1), O)
    m.part('head', (0, -20, -6), (-6, 0, 0), 'body').box('head', (-4, -6, -6), (8, 9, 7), O, face=art(['kk....kk', 'kkk..kkk', 'gggkkggg', '.gwggwg.', '..gkkg..', '...gg...', 'g.kggk.g', '.g.gg.g.', '...gg...'], {'k': '0c0818', 'g': ('c070ff', True), 'w': ('ffffff', True)})).box('head', (-5, -8, -7), (10, 3, 5), R).box('head', (-1.5, -13, -6), (3, 6, 3), G)
    m.part('right_arm', (-13, -18, 0), (-6, 0, 6), 'body').box('right_arm', (-8, -5, -5), (9, 12, 10), R).box('right_arm', (-6, 7, -3), (5, 4, 6), G).box('right_arm', (-10, 10, -6), (12, 14, 12), O)
    for x in (-10, -6, -2): m.box('right_arm', (x, 20, -8), (3, 5, 3), G)
    m.box('right_arm', (-12, 9, -3), (3, 9, 6), P).box('right_arm', (-9, -9, -2), (4, 5, 4), G)
    m.part('left_arm', (13, -17, 0), (-14, 0, -8), 'body').box('left_arm', (-1, -3, -3), (6, 9, 6), O).box('left_arm', (0, 6, -2), (4, 3, 4), G).box('left_arm', (-1.5, 9, -4), (7, 7, 8), R).box('left_arm', (.5, 16, -4), (3, 11, 7), P).box('left_arm', (1, 27, -3), (2, 4, 4), G).box('left_arm', (1.5, 12, -6), (1, 13, 3), G)
    for l, s in (('right_leg', -1), ('left_leg', 1)): m.part(l, (s * 5, 11, 0)).box(l, (-3, 0, -3), (6, 6, 6), O).box(l, (-2, 5, -2), (4, 2, 4), G).box(l, (-4, 7, -5), (8, 6, 9), R)
    m.part('crown', (0, -7.6, -4), (-10, 0, 0), 'head')
    for i in range(5): r = -48 + i * 24; h = 9 - abs(i - 2) * 2; m.part(f'crown{i}', (r / 12, 0, i % 2 * .4), (0, 0, r), 'crown').box(f'crown{i}', (-1, -h, -1), (2, h, 2), P if i % 2 else G)
    m.part('orbit', (0, 0, 0))
    for i, (x, y, z, w) in enumerate(((-17, -14, 6, 3), (16, -10, -8, 4), (10, -16, 13, 3), (-14, -4, -13, 2))): m.part(f'shard{i}', (x, y, z), parent='orbit').box(f'shard{i}', (-w / 2, -w / 2, -w / 2), (w, w + 1, w), R if i % 2 else G)
    return m
def forge_lord():
    P, SK, BR = Mat('3e3a44', 'plate', 'c88a3a'), Mat('4a2a24', 'lava', 'ff9a28'), Mat('8a4a26', 'plate', 'f0b050'); F, H = Fl('d83a10', 'ffd860'), Gl('ff9a20')
    m = Model('forge_lord'); GR = art(['kkkkkkkkkkkk', 'kyyoyyyoyyyk', 'kkkkkkkkkkkk', 'koyyyoyyyoyk', 'kkkkkkkkkkkk', 'kyyoyyyoyyyk', 'kkkkkkkkkkkk', '.kkkkkkkkkk.'], {'k': '140e12', 'y': ('ffd050', True), 'o': ('ff7a18', True)})
    m.part('body', (0, 10, 0)).box('body', (-9, -12, -7), (18, 13, 13), P, face=GR).box('body', (-10, -3, -8), (20, 2, 15), BR).box('body', (-12, -22, -6), (24, 11, 12), SK).box('body', (-13, -23, -5), (26, 4, 11), P).box('body', (-3, -20, -7), (6, 6, 1), BR, face=art(['.kk.', 'kook', 'kook', '.kk.'], {'k': '140e12', 'o': ('ffb040', True)}))
    m.part('skirt', (0, 1, 0), parent='body').box('skirt', (-7, 0, -7), (14, 9, 1), Mat('6a3420', 'tatter', 'c88a3a')).box('skirt', (-10, 0, -5), (3, 7, 10), P).box('skirt', (7, 0, -5), (3, 7, 10), P)
    for i, (x, h, r) in enumerate(((-7, 13, -12), (5, 17, 10))): k = f'chim{i}'; m.part(k, (x, -21, 4), (-14, 0, r), 'body').box(k, (-2.5, -h, -2.5), (5, h, 5), P).box(k, (-3.5, -h - 2, -3.5), (7, 3, 7), BR).box(k, (-2.5, -h - 9, -2.5), (5, 7, 5), F)
    m.part('head', (0, -20, -5), parent='body').box('head', (-4.5, -8, -6), (9, 9, 8), P, face=art(['ccccccccc', 'c.......c', 'kkk...kkk', 'yyyk.kyyy', 'kyykkkyyk', '.kk.k.kk.', 'c..kkk..c', '.k.k.k.k.', '.k.k.k.k.'], {'c': 'c88a3a', 'k': '140e12', 'y': ('ffe060', True)})).box('head', (-5, -10, -6.5), (10, 3, 9), BR).box('head', (-1, -12, -7), (2, 6, 9), BR).box('head', (-4, 0, -8), (8, 9, 3), F).box('head', (-5, -1, -6), (2, 7, 4), F).box('head', (3, -1, -6), (2, 7, 4), F)
    pair(m, 'ram', 'head', (4, -7, -2), (0, 0, 80), [Mat('d8c8a0', 'bone'), Mat('c0a878', 'bone'), Mat('8a6a48', 'bone'), H], [(4, 6), (4, 6), (3, 6), (2, 4)], (10, 0, 62))
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 13, -18, 0), (0, 0, -s * 5), 'body').box(a, (-3.5 + s, -2, -3.5), (7, 13, 7), SK).box(a, (-5 + s * 2, -6, -5), (10, 7, 10), P).box(a, (-1 + s * 3, -10, -1), (2, 4, 2), H).box(a, (-4.5 + s, 10, -4.5), (9, 9, 9), BR).box(a, (-3 + s, 18, -4), (6, 4, 8), SK)
    m.part('weapon', (-1, 20, 0), (-24, 0, 0), 'right_arm').box('weapon', (-1, -1, -18), (2, 2, 26), Mat('5a3a2a', 'wood', 'c88a3a')).box('weapon', (-5, -9, -27), (10, 18, 10), Mat('3b2420', 'lava', 'ffb030')).box('weapon', (-5.5, -11, -27.5), (11, 4, 11), P).box('weapon', (-5.5, 7, -27.5), (11, 4, 11), P)
    m.part('chain', (1, 21, -1), parent='left_arm'); [m.box('chain', (-1 + i % 2 * .5, i * 2, -.5 - i % 2 * .5), (2 - i % 2, 2, 1 + i % 2), IRON) for i in range(2)]; m.box('chain', (-2.5, 4, -3.5), (5, 3, 7), H)
    for l, s in (('right_leg', -1), ('left_leg', 1)): m.part(l, (s * 5, 10, 0)).box(l, (-3.5, 0, -3.5), (7, 9, 7), SK).box(l, (-4, 6, -4), (8, 6, 8), P).box(l, (-4.5, 11, -6), (9, 3, 10), BR)
    return m
def archlich():
    R, D, g = Mat('4c1a5c', 'fade', '123f48'), Mat('2e1038', 'cloth', 'e8b030'), '45fff0'; G, AU, B = SOULG, Mat('d8a02c', 'plate', 'fff0a0'), BONE
    m = Model('archlich'); m.part('body', (0, 9, 0)).box('body', (-3, -7, -2), (6, 8, 4), B).box('body', (-5, -14, -3), (10, 8, 6), RIBS, face=art(['..gggg..', '.gGGGGg.', '..gGGg..', '...gg...'], {'g': (g, True), 'G': ('e0ffff', True)})).box('body', (-8, -15.5, -4), (5, 12, 8), D).box('body', (3, -15.5, -4), (5, 12, 8), D).box('body', (-8.5, -16, -4.5), (17, 2, 9), AU)
    m.part('skirt', (0, -3, 0), parent='body').box('skirt', (-5.5, 0, -4), (11, 7, 8), D).box('skirt', (-6, 0, -4.5), (12, 2, 9), AU).box('skirt', (-1.5, 2, -5), (3, 12, 1), Mat('2a6a70', 'rune', g)); m.part('skirt2', (0, 7, 0), parent='skirt').box('skirt2', (-7, 0, -5.5), (14, 6, 11), R).box('skirt2', (-8, 5, -6.5), (16, 6, 13), Mat('3a1448', 'tatter'))
    m.part('collar', (0, -15, 2), (-14, 0, 0), 'body').box('collar', (-7, -9, 0), (14, 10, 1), D).box('collar', (-8, -11, -.2), (3, 12, 1), AU).box('collar', (5, -11, -.2), (3, 12, 1), AU)
    m.part('head', (0, -15, -1), parent='body').box('head', (-4, -9, -5), (8, 8, 8), B, face=art(['........', 'bb.bb.bb', 'bbb..bbb', 'bGgbbgGb', 'bbb..bbb', '...bb...', '..b..b..', 'wbwbwbwb'], {'b': '120c18', 'g': (g, True), 'G': ('ffffff', True), 'w': 'f0e8d0'})).box('head', (-4.5, -11, -5.5), (9, 3, 9), AU).box('head', (-1, -16, -6), (2, 7, 2), G)
    m.part('jaw', (0, -1.5, 1), (10, 0, 0), 'head').box('jaw', (-3, 0, -6), (6, 3, 6), B, face=art(['bwbwbw'], {'b': '120c18', 'w': 'f0e8d0'}, (0, 0)))
    pair(m, 'cr', 'head', (4, -10, -3), (10, 0, 12), [AU, AU, G], [(2, 5), (1, 4), (1, 2)], (-8, 0, 6)); pair(m, 'cq', 'head', (4, -10, 2), (-15, 0, 28), [AU, AU, G], [(2, 6), (1, 5), (1, 2)], (6, 0, -12))
    for i, (y, z, l) in enumerate(((62, 5, 10), (84, 0, 9), (108, -5, 8))): pair(m, f'rib{i}', 'body', (3, -13 + i * 4, 3.5), (0, -20, y), [B, B, B, G], [(2, l), (2, l), (1, l - 1), (1, 3)], (0, 0, -42))
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.part(a, (s * 7.5, -13, 0), (-18, 0, -s * 14), 'body').box(a, (-1, 0, -1), (2, 15, 2), B).box(a, (-2.5, -2, -2.5), (5, 8, 5), D).box(a, (-3, 6, -3), (6, 6, 7), Mat('5a2070', 'tatter', 'e8b030')).box(a, (-1.5, 14, -1.5), (3, 2, 3), B)
    m.part('weapon', (0, 14, 0), (-52, 0, 0), 'right_arm').box('weapon', (-.5, -.5, -18), (1, 1, 32), AU).box('weapon', (-2.5, -2.5, -23), (5, 5, 5), B, face=art(['g...g', 'bb.bb', '..b..', 'b.b.b'], {'g': (g, True), 'b': '120c18'})).box('weapon', (-2, -2, -29), (4, 4, 6), G).box('weapon', (-1, -6, -25), (2, 4, 1), AU).box('weapon', (-1, 2, -25), (2, 4, 1), AU)
    m.part('tome', (0, 17, -4), (38, 0, 0), 'left_arm')
    for s in (-1, 1): m.part(f'page{s}', (0, 0, 0), (0, 0, -s * 14), 'tome').box(f'page{s}', (0 if s > 0 else -6, 0, -4), (6, 1, 8), Mat('e8e0c0', 'cloth'), paint={'top': art(['.ggg.', '.g.g.', '.ggg.', '..g..', '.ggg.'], {'g': (g, True)})}).box(f'page{s}', (0 if s > 0 else -7, 1, -4.5), (7, 1, 9), AU)
    m.part('orbit', (0, 4, 0)); import math
    for i in range(4): q = i * 1.571 + .6; m.part(f'shard{i}', (round(15 * math.cos(q), 1), -6 + i % 2 * 8, round(15 * math.sin(q), 1)), parent='orbit').box(f'shard{i}', (-1.5, -3, -1.5), (3, 5, 3), Fl('1a7a90', 'c0fff8'))
    return m
def void_devourer():
    K, H, g = Mat('2c1a44', 'void', 'b050ff'), Mat('4a2a6c', 'fade', 'c050e0'), 'ff60d0'; G, T, C = Gl('ff70dc'), Mat('f0e6f8', 'bone'), Mat('1a0e2a', 'chitin', 'c05cff')
    m = Model('void_devourer'); MAW = art(['..kkkkkkkkkkkk..', '.kkkkkkkkkkkkkk.', 'kkkppppppppppkkk', 'kkppmmmmmmmmppkk', 'kkpmmwwwwwwmmpkk', 'kkpmwwwwwwwwmpkk', 'kkpmwwwwwwwwmpkk', 'kkpmmwwwwwwmmpkk', 'kkppmmmmmmmmppkk', 'kkkppppppppppkkk', '.kkkkkkkkkkkkkk.', '..kkkkkkkkkkkk..'], {'k': '08030e', 'p': ('5a1a8a', True), 'm': ('d040d0', True), 'w': ('ffd0ff', True)})
    m.part('body', (0, 9, 0), (6, 0, 0)).box('body', (-6, -5, -4), (12, 6, 8), C).box('body', (-10, -21, -6), (20, 17, 12), K, face=MAW).box('body', (-11, -22, -5), (22, 4, 12), C)
    for i in range(6): x = -8 + i * 2.7; h = (3, 5, 6, 6, 5, 3)[i]; m.box('body', (x, -20, -7.4), (2, h, 2), T).box('body', (x + .8, -5 - h + 1, -7.4), (2, h, 2), T)
    for s in (-1, 1): m.box('body', (s * 9 - 1, -16, -7), (2, 9, 2), C); curl(m, f'spine{s}', 'body', (s * 4, -21, 5), (-40, 0, s * 14), [C, G], [(3, 7), (2, 6)], (-20, 0, 0))
    m.part('head', (0, -21, -5), (-6, 0, 0), 'body').box('head', (-4.5, -8, -6), (9, 8, 8), C, face=art(['...ggg...', '..gwwwg..', '..gwkwg..', '...gwg...', 'g...g...g', '.g..g..g.', '..g...g..'], {'g': (g, True), 'w': ('ffffff', True), 'k': '08030e'})).box('head', (-5.5, -9, -4), (11, 3, 7), K); m.part('jaw', (0, -1, 0), parent='head').box('jaw', (-4, 0, -6), (8, 3, 6), C); fangs(m, 'jaw', 0, -2, -6.3, 7, 4, T, 2)
    pair(m, 'horn', 'head', (4, -7, 0), (-10, 0, 62), [C, T, T, G], [(4, 7), (3, 8), (2, 7), (1, 4)], (8, 0, -34)); pair(m, 'hornb', 'head', (2, -8, -3), (15, 0, 14), [C, G], [(2, 5), (1, 4)], (-20, 0, 0))
    for a, s in (('right_arm', -1), ('left_arm', 1)):
        m.part(a, (s * 12, -18, 0), (-8, 0, -s * 9), 'body').box(a, (-3 + s, -3, -3), (6, 13, 6), K).box(a, (-4 + s, -5, -4), (8, 6, 8), C).box(a, (-1 + s * 4, -10, -1), (2, 6, 2), G); f = a[:-3] + 'forearm'; m.part(f, (s, 9, 0), (-24, 0, 0), a).box(f, (-3.5, 0, -3.5), (7, 13, 7), H)
        for x in (-3.5, -.5, 2.5): m.box(f, (x, 12, -3), (1, 6, 2), T)
        m.box(f, (-.5, 2, 3), (1, 8, 4), G)
    for t, s in ((0, -1), (1, 1)): m.part(f'tent{t}', (s * 8, -6, -5), (-70, 0, -s * 30), 'body').box(f'tent{t}', (-1, 0, -1), (2, 8, 2), H).box(f'tent{t}', (-1.5, 8, -1.5), (3, 4, 3), T)
    batwing(m, Mat('6a30a8', 'membrane', g), C, 15, 18, 20, -18, 6, 4, 'body', 34, 50, T)
    for l, s in (('right_leg', -1), ('left_leg', 1)): m.part(l, (s * 5, 9, 0)); m.part(l + 't', (0, 0, 0), (-28, 0, 0), l).box(l + 't', (-3, -1, -3), (6, 9, 6), K); m.part(l + 's', (0, 6.5, -3.5), (48, 0, 0), l).box(l + 's', (-2, 0, -2), (4, 7, 4), H); m.box(l, (-3.5, 12, -5), (7, 3, 7), C); [m.box(l, (x, 13, -7), (1, 2, 3), T) for x in (-3.5, -.5, 2.5)]
    tail(m, 'body', (0, -2, 3), [K, H, H], [(6, 6, 12), (5, 5, 11), (3, 3, 9)], -28, 12); m.box('tail2', (-3.5, -.5, 7), (7, 1, 7), G).box('tail2', (-.5, -3.5, 7), (1, 7, 6), G)
    aureole(m, 'body', (0, -26, 7), 15, C, 14, (3, 1), G, 7); m.part('crown', (0, -8.5, -2), (-10, 0, 0), 'head')
    for i in range(5): r = -50 + i * 25; h = 10 - abs(i - 2) * 2; k = f'crown{i}'; m.part(k, (r / 13, 0, i % 2 * .4), (0, 0, r), 'crown').box(k, (-1, -h, -1), (2, h, 2), G if i % 2 else T)
    E = art(['.gggg.', 'gwkkwg', '.gggg.'], {'g': (g, True), 'w': ('ffffff', True), 'k': '08030e'}, (1, 1))
    for a, s in (('right_arm', -1), ('left_arm', 1)): m.box(a, (-5 + s * 2.3, -6.4, -4.7), (10, 4, 9), C, face=E); curl(m, 'spk' + a[0], a, (s * 5, -5, 1), (-12, 0, s * 48), [C, T], [(3, 6), (2, 6)], (0, 0, -s * 24))
    for i, (x, y, rx, ry) in enumerate(((6, -14, 128, 34), (7, -7, 104, 58))):
        for j, s in enumerate((-1, 1)):
            k = f'tent{2 + i * 2 + j}'; m.part(k, (s * x, y, 5), (rx, s * ry, 0), 'body').box(k, (-1.5, 0, -1.5), (3, 10, 3), K); m.part(k + 'x1', (0, 9.5, 0), (-24, 0, 0), k).box(k + 'x1', (-1, 0, -1), (2, 9, 2), H); m.part(k + 'x2', (0, 8.6, 0), (-30, 0, 0), k + 'x1').box(k + 'x2', (-.5, 0, -.5), (1, 6, 1), G)
    return orbiters(m, VOIDG, 6, 24, -6, (3, 6, 3))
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
