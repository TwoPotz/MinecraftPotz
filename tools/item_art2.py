"""Arte de la expansion: 43 formas de arma, esencias, proyectiles, cuerno y cascos 3D."""
import math
from PIL import Image
from modelkit import ramp, Mat, paint_face
from item_art import rngof, outline, armor_item, auto
pi = math.pi; TAU = 2 * pi
class Pad:
    """Lienzo con primitivas que se sombrean solas (luz arriba a la izquierda)."""
    def __init__(s, name, N=32): s.N = N; s.img = Image.new('RGBA', (N, N), (0, 0, 0, 0)); s.r = rngof(name)
    def fill(s, test, R, flat=None):
        for y in range(s.N):
            for x in range(s.N):
                k = test(x + .5, y + .5)
                if k is None or k is False: continue
                k = (2 if k is True else 2 + k * 1.7) + s.r.uniform(-.4, .4) if flat is None else flat; s.img.putpixel((x, y), R[max(0, min(4, int(round(k))))] + (255,))
        return s
    def seg(s, a, b, w0, R, w1=None, flat=None):
        w1 = w0 if w1 is None else w1; dx, dy = b[0] - a[0], b[1] - a[1]; L = math.hypot(dx, dy) or 1e-6
        def t(x, y):
            u = max(0, min(1, ((x - a[0]) * dx + (y - a[1]) * dy) / L / L)); px, py = x - a[0] - dx * u, y - a[1] - dy * u; w = w0 + (w1 - w0) * u
            return -(px + py) / max(w, .7) * .7 if math.hypot(px, py) <= w else None
        return s.fill(t, R, flat)
    def disc(s, c, r, R, flat=None): return s.fill(lambda x, y: -((x - c[0]) + (y - c[1])) / r * .7 if math.hypot(x - c[0], y - c[1]) <= r else None, R, flat)
    def ring(s, c, r, w, R, a0=0, a1=TAU, taper=0):
        def t(x, y):
            d = math.hypot(x - c[0], y - c[1]); a = (math.atan2(y - c[1], x - c[0]) - a0) % TAU
            if a > a1 - a0: return None
            ww = w * (1 - taper * a / (a1 - a0)); q = d - r
            return (q / max(ww, .7) if (x + y) < c[0] + c[1] else -q / max(ww, .7)) if abs(q) <= ww else None
        return s.fill(t, R)
    def poly(s, P, R, flat=None):
        cx, cy = sum(p[0] for p in P) / len(P), sum(p[1] for p in P) / len(P); m = max(math.hypot(p[0] - cx, p[1] - cy) for p in P)
        def t(x, y):
            i = False; j = len(P) - 1
            for k in range(len(P)):
                (x1, y1), (x2, y2) = P[k], P[j]
                if (y1 > y) != (y2 > y) and x < (x2 - x1) * (y - y1) / (y2 - y1) + x1: i = not i
                j = k
            return -((x - cx) + (y - cy)) / m if i else None
        return s.fill(t, R, flat)
    def curve(s, f, n, w, R, w1=None):
        P = [f(i / n) for i in range(n + 1)]; w1 = w if w1 is None else w1
        for i in range(n): s.seg(P[i], P[i + 1], w + (w1 - w) * i / n, R)
        return s
    def star(s, c, r, R, n=5, inner=.45, rot=-pi / 2): return s.poly([(c[0] + math.cos(rot + k * pi / n) * r * (1 if k % 2 == 0 else inner), c[1] + math.sin(rot + k * pi / n) * r * (1 if k % 2 == 0 else inner)) for k in range(2 * n)], R)
    def dot(s, x, y, R, k=4): (0 <= int(x) < s.N and 0 <= int(y) < s.N) and s.img.putpixel((int(x), int(y)), R[k] + (255,)); return s
    def done(s): return outline(s.img)
def P(t, s=0): return (3.5 + 25 * t + s * .707, 28.5 - 25 * t + s * .707)
HEAD = dict(ember_wand='flame', honey_wand='hive', gear_wand='cog', tide_wand='wave', jade_wand='eye', porcelain_wand='heart', star_wand='star', blood_wand='drop', crimson_baton='baton', sun_wand='sun', delphic_tripod='tripod', queen_scepter='crown')
def arm(name, kind, blade, hilt, gem):
    p = Pad(name); B, H, G = ramp(blade), ramp(hilt), ramp(gem); c = P(.8)
    def shaft(a=.02, b=.75, w=1.2, R=H): p.seg(P(a), P(b), w, R)
    def grip(a=.02, b=.22): p.seg(P(a), P(b), 1.4, H); p.disc(P(a), 1.9, G)
    if kind in ('wand', 'staff'):
        h = HEAD.get(name, 'star'); shaft(.02 if kind == 'staff' else .12, .72, 1.3 if kind == 'staff' else 1); p.disc(P(.02 if kind == 'staff' else .12), 1.8, B); p.seg(P(.58), P(.64), 1.9, B)
        if h == 'flame': p.poly([P(.62, -3), P(.8, -6), P(.84, -3), P(1.06, -1), P(.9, 3), P(.82, 5.5), P(.64, 3)], G); p.disc(P(.76), 2.2, ramp('fff0a0'), 4)
        if h == 'hive': [p.ring(P(.78 + a, b), 2.7, .9, B) for a, b in ((0, 0), (.11, -3.4), (.11, 3.4), (-.07, -4), (-.07, 4))]; p.disc(P(.78), 1.8, G); p.disc(P(.62, 5.5), 1.2, G)
        if h == 'cog': [p.seg(c, (c[0] + math.cos(a) * 7, c[1] + math.sin(a) * 7), 1.2, B) for a in [k * TAU / 8 for k in range(8)]]; p.disc(c, 5.2, B).disc(c, 2.6, H).disc(c, 1.5, G)
        if h == 'wave': p.curve(lambda u: (c[0] + math.cos(u * 8) * 6.6 * (1 - u), c[1] + math.sin(u * 8) * 6.6 * (1 - u)), 40, 1.7, B, .8); p.disc(c, 1.6, G); [p.disc(P(.98, s), 1, G) for s in (-4, 4)]
        if h == 'eye': p.poly([P(.6), P(.82, -7), P(1.04), P(.82, 7)], B).poly([P(.7), P(.82, -4), P(.94), P(.82, 4)], ramp('f0ecd0')).disc(c, 1.9, G); p.dot(*c, ramp('101010'), 0)
        if h == 'heart': p.disc(P(.86, -3), 3.6, G).disc(P(.86, 3), 3.6, G).poly([P(.84, -6.4), P(.84, 6.4), P(.62)], G); p.seg(P(.94, -.5), P(.78, .6), .6, B).seg(P(.78, .6), P(.7, -1), .6, B)
        if h == 'star': p.star(c, 8, B, 5, .45, -pi / 4).star(c, 4.5, G, 5, .45, -pi / 4); [p.dot(*P(a, s), G) for a, s in ((1.02, -6), (.6, 7), (.55, -7))]
        if h == 'drop': p.poly([P(1.08), P(.86, -4), P(.72, -4.4), P(.62), P(.72, 4.4), P(.86, 4)], B).disc(P(.75), 2, G); [p.seg(P(t), P(t + .05, s), .8, B, .3) for t, s in ((.3, 3.4), (.4, -3.4), (.5, 3.4))]
        if h == 'baton': p.seg(P(.3), P(1.05), 1.1, B, .5); p.disc(P(.28), 2.6, G).disc(P(.2), 1.7, H); [p.curve(lambda u: P(.55 + .4 * u, s * math.sin(u * 3) * 5), 12, .5, G) for s in (-1, 1)]
        if h == 'sun': [p.seg(P(.78), (P(.78)[0] + math.cos(a) * 8.4, P(.78)[1] + math.sin(a) * 8.4), 1.5, B, .3) for a in [k * TAU / 12 for k in range(12)]]; p.disc(P(.78), 4.8, B).disc(P(.78), 3, G)
        if h == 'tripod': [p.curve(lambda u: P(.55 + .32 * u, s * math.sin(u * 1.57) * 6), 12, .9, B) for s in (-1, 0, 1)]; p.seg(P(.86, -6), P(.86, 6), 1.6, B); [p.disc(P(.95 + .05 * (k % 2), k * 2.4 - 3.6), 1.6, G) for k in range(4)]
        if h == 'crown': p.poly([P(.62, -4), P(.92, -7.5), P(.8, -3), P(1.02, 0), P(.8, 3), P(.92, 7.5), P(.62, 4)], B); [p.disc(P(t, s), 1.4, G) for t, s in ((.94, -7), (1.03, 0), (.94, 7))]; p.seg(P(.64, -4), P(.64, 4), 1, G)
    elif kind == 'quill': p.seg(P(.0), P(.3), .7, H); p.poly([P(.22), P(.4, -4.4), P(.8, -5.4), P(1.08, -1), P(.98, 2.4), P(.6, 4.6), P(.32, 3)], B); p.seg(P(.2), P(1.0), .7, G); [p.seg(P(t), P(t + .1, s * 5), .35, ramp(hilt), None, 1) for t in (.42, .6, .76) for s in (-1, 1)]; p.disc(P(0), 1.1, G)
    elif kind == 'caduceus': shaft(.0, .84, 1); p.disc(P(.9), 2.8, G); [p.curve(lambda u: P(.12 + .62 * u, s * math.sin(u * 9.4) * 3.6), 40, 1, R, .8) for s, R in ((1, B), (-1, ramp('e0f0c0')))]; [p.poly([P(.72), P(.82, s * 5), P(1.0, s * 9), P(.78, s * 9.4), P(.66, s * 6)], ramp('f4f4f0')) for s in (-1, 1)]
    elif kind == 'fan':
        o = P(.12); A = [-1.45 + k * .19 for k in range(8)]
        for k, a in enumerate([-1.52 + j * .205 for j in range(8)]): p.poly([o, (o[0] + math.cos(a - .1) * 25, o[1] + math.sin(a - .1) * 25), (o[0] + math.cos(a + .1) * 26, o[1] + math.sin(a + .1) * 26)], B if k % 2 else ramp(gem)); p.seg(o, (o[0] + math.cos(a) * 15, o[1] + math.sin(a) * 15), .4, H, None, 1)
        p.ring(o, 19, .8, H, -1.6 % TAU, (-1.6 % TAU) + 1.65); p.disc(o, 2, H)
    elif kind == 'fork': shaft(.0, .5, 1.4); p.disc(P(.0), 1.8, G); p.ring(P(.62), 4.6, 1.4, B, 0, TAU); p.fill(lambda x, y: None, B); p.seg(P(.62, -4.6), P(1.06, -4.6), 1.5, B).seg(P(.62, 4.6), P(1.06, 4.6), 1.5, B); [p.ring(P(.95), r, .5, G, -1.2 % TAU, (-1.2 % TAU) + .9) for r in (2.4,)]; p.disc(P(.62), 1.6, G)
    elif kind == 'lantern':
        p.curve(lambda u: (6 + 14 * u, 27 - 24 * math.sin(u * 1.75)), 24, 1.1, H); x, y = 20.5, 17; p.seg((20, 4), (20.5, 9), .5, H); p.poly([(x - 5, y - 4), (x, y - 9), (x + 5, y - 4)], B).poly([(x - 5.5, y - 4), (x + 5.5, y - 4), (x + 4.5, y + 8), (x - 4.5, y + 8)], H).poly([(x - 3.6, y - 2.6), (x + 3.6, y - 2.6), (x + 3, y + 6.4), (x - 3, y + 6.4)], G); p.disc((x, y + 2), 1.8, ramp('ffffe0'), 4).seg((x - 5, y + 8.6), (x + 5, y + 8.6), 1, B)
    elif kind == 'anchor': shaft(.1, .9, 1.7, B); p.ring(P(.94), 2.8, 1, B); p.seg(P(.74, -5), P(.74, 5), 1.2, H); o = P(.36); p.ring(o, 9.4, 1.8, B, .25 * pi, 1.25 * pi); [p.poly([P(.36 + .1, s * 9.4), P(.32, s * 6), P(.26, s * 12)], B) for s in (-1, 1)]; p.disc(P(.12), 2, G)
    elif kind == 'mushroom': p.curve(lambda u: P(.02 + .68 * u, 1.6 * math.sin(u * 5)), 20, 1.7, H, 1.3); cc = P(.72); p.fill(lambda x, y: (lambda a, b: -(b * .12) + a * .08 if a > -1 and (a / 8.) ** 2 + (b / 9.5) ** 2 <= 1 else None)((x - cc[0]) * .707 - (y - cc[1]) * .707, (x - cc[0]) * .707 + (y - cc[1]) * .707), B); [p.disc(P(t, s), q, G) for t, s, q in ((.85, -4, 1.7), (.93, 1, 1.4), (.8, 5, 1.6), (.78, .5, 1.2))]; p.seg(P(.7, -8), P(.7, 8), .9, ramp('e8dcc0'))
    elif kind == 'spear':
        shaft(.0, .7, 1.1)
        if name == 'clock_hand': p.ring(P(.62), 3.2, 1, B); p.poly([P(.7, -2), P(.84, -4.6), P(1.08), P(.84, 4.6), P(.7, 2)], B); p.disc(P(.62), 1.4, G).disc(P(.02), 2, G); p.seg(P(.4, -3), P(.4, 3), .8, B)
        elif name == 'quetzal_spear': p.poly([P(.64, -2), P(.82, -3.4), P(1.08), P(.82, 3.4), P(.64, 2)], B); [p.poly([P(.6), P(.5 - .08 * k, s * (4 + k)), P(.38 - .08 * k, s * (6 + k)), P(.44, s * 1)], ramp(q)) for s in (-1, 1) for k, q in ((1, hilt), (0, gem))]; p.disc(P(.62), 1.8, G)
        else: [p.poly([P(.6, s), P(.72, s * 6), P(.92, s * 8), P(.8, s * 3)], G) for s in (-1, 1)]; p.poly([P(.62, -2.4), P(.8, -4), P(1.1), P(.8, 4), P(.62, 2.4)], B); p.seg(P(.66), P(1.0), .8, ramp('fffbe0'), None, 4)
    elif kind == 'scythe': shaft(.0, .86, 1.2); p.curve(lambda u: P(.84 + .18 * math.sin(u * 2.6) - .32 * u * u, -1 + 14 * u), 26, 2.9, B, .4); p.curve(lambda u: P(.88 + .18 * math.sin(u * 2.6) - .3 * u * u, 13.5 * u), 24, .6, G); p.disc(P(.84), 2.2, G); p.poly([P(.84, -1), P(.9, -5), P(.76, -4)], B)
    elif kind == 'rapier': grip(.02, .16); p.ring(P(.2), 4, 1.1, B if name != 'stinger' else H); p.seg(P(.2, -4), P(.2, 4), 1, G); p.seg(P(.2), P(1.08), 1.5 if name == 'stinger' else 1.1, B, .3); name == 'stinger' and [p.seg(P(t, -1.6), P(t + .03, 1.6), .7, H) for t in (.36, .5, .64)]
    elif kind == 'cross': p.seg(P(.0), P(1), 1.6, B).seg(P(.72, -10), P(.72, 10), 1.6, B).seg(P(.4, -7), P(.4, 7), 1.4, B); [p.seg(P(t, s), (P(t, s)[0] + .5, P(t, s)[1] + 9), .4, G) for t, s in ((.72, 9.5), (.72, -9.5), (.4, 7), (.98, 0))]; p.disc(P(.72), 2, H).disc(P(.4), 1.8, H)
    elif kind == 'whip':
        grip(.0, .26); p.seg(P(.24), P(.3), 2, B)
        if name == 'cerberus_chain': [p.curve(lambda u: (P(.3)[0] + (18 - 3 * k) * u + 2 * math.sin(u * 6 + k), P(.3)[1] - (4 + 8 * k) * u - 2 * math.sin(u * 5)), 16, .9, B).disc((P(.3)[0] + 18 - 3 * k + 2 * math.sin(6 + k), P(.3)[1] - (4 + 8 * k) - 2 * math.sin(5)), 2.6, R) for k, R in ((0, G), (1, ramp('40e0d8')), (2, ramp('b45cff')))]
        else: p.curve(lambda u: (P(.3)[0] + 19 * u - 3 * math.sin(u * 5), P(.3)[1] - 20 * u + 6 * math.sin(u * 7)), 44, 1.6, B, .6); [p.dot(P(.3)[0] + 19 * u - 3 * math.sin(u * 5), P(.3)[1] - 20 * u + 6 * math.sin(u * 7), G) for u in (.15, .3, .45, .6, .75, .9, 1)]
    elif kind == 'great': grip(.0, .2); p.seg(P(.22, -4), P(.22, 4), 1.5, H); p.poly([P(.24, -3), P(.5, -5.6), P(.8, -5), P(1.1, 3), P(.8, 4.4), P(.5, 3.6), P(.24, 3)], B); [p.poly([P(t, 3.4), P(t + .05, 6.6), P(t + .1, 3.4)], ramp('fff0d0')) for t in (.34, .48, .62, .76)]; p.curve(lambda u: P(.3 + .66 * u, -1.6 + 1.6 * u * u), 14, .7, G)
    elif kind == 'orb':
        cc = (16, 15); p.disc(cc, 8.4, B)
        if name == 'astrolabe': [p.ring(cc, r, .9, B if r != 9 else H) for r in (12.4, 9)]; p.disc(cc, 5, H).disc(cc, 2.4, G); [p.disc((16 + math.cos(a) * r, 15 + math.sin(a) * r), 1.6, R) for a, r, R in ((.6, 12.4, G), (2.6, 9, ramp('ffd060')), (4.4, 12.4, ramp('ff7050')))]
        elif name == 'nebula_orb': p.curve(lambda u: (16 + math.cos(u * 11) * 7.6 * u, 15 + math.sin(u * 11) * 7.6 * u), 50, .9, G, .6); p.disc(cc, 2, ramp('ffffff'), 4); p.ring(cc, 11.5, .8, H, .4, 3.4); p.ring(cc, 11.5, .8, H, 3.6, 6.5); [p.dot(x, y, G) for x, y in ((3, 4), (28, 6), (27, 27), (5, 26))]
        else: [p.fill(lambda x, y: True if math.hypot(x - 16, y - 15) < 8 and math.sin(x * .8) + math.cos(y * .9 + x * .3) > .7 else None, ramp('6aa050'))]; p.ring(cc, 10.6, 1, H, -.9 % TAU, (-.9 % TAU) + 3.2); p.seg((16, 25), (16, 29), 1.3, H).seg((10, 29.5), (22, 29.5), 1.3, H); p.disc((13, 12), 1.4, G)
    elif kind == 'sword':
        grip(.02, .2)
        if name == 'mirror_blade': p.seg(P(.22, -6), P(.22, 6), 1.2, H); p.poly([P(.24, -3), P(.86, -3.6), P(1.08), P(.86, 3.6), P(.24, 3)], B); p.seg(P(.34, -1.6), P(.9, -1.6), .8, ramp('ffffff'), None, 4).seg(P(.5, 1.6), P(.8, 1.6), .5, ramp('ffffff'), None, 4)
        else: p.disc(P(.22), 3, H); p.poly([P(.24, -2.4), P(.4, -3.4), P(.55, -2.6), P(.82, -4.4), P(1.08), P(.82, 4.4), P(.55, 2.6), P(.4, 3.4), P(.24, 2.4)], B); p.seg(P(.28), P(.92), .7, G)
    elif kind == 'tome':
        if name == 'sphinx_tablet': p.poly([(7, 5), (17, 3), (26, 7), (25, 28), (8, 29)], B); [p.seg((11, y), (22 - y % 4, y), .5, H, None, 1) for y in (18, 21, 24)]; p.disc((16.5, 11), 4.6, H).disc((16.5, 11), 2.4, G)
        else: p.poly([(5, 6), (24, 4), (27, 26), (8, 29)], ramp('e8e4d8')).poly([(4, 5), (22, 3), (25, 25), (7, 28)], B); p.seg((5, 6), (8, 27), 1, H); p.star((14.5, 15), 5, G, 4, .3); [p.dot(x, y, H) for x, y in ((8, 8), (20, 6), (22, 23), (10, 25))]
    elif kind == 'hammer':
        shaft(.0, .84, 1.4); p.disc(P(0), 1.9, G)
        if name == 'organ_pipe': [p.seg(P(.62 + .05 * k, s), P(1.02 - .05 * abs(k - 2), s), 1.7, B).disc(P(1.02 - .05 * abs(k - 2), s), 1.3, G) for k, s in enumerate((-7, -3.5, 0, 3.5, 7))]; p.seg(P(.66, -8), P(.66, 8), 1.2, H)
        elif name == 'mammoth_maul': p.seg(P(.78, -4), P(.78, 4), 4.2, H); [p.curve(lambda u: P(.78 + .16 * u * u, s * (4 + 8 * u)), 14, 2, B, .5) for s in (-1, 1)]; p.disc(P(.78), 2.2, G)
        else: p.poly([P(.62, -9), P(.96, -9), P(.96, 9), P(.62, 9)], B); [p.seg(P(.62, s), P(.96, s), .9, H) for s in (-6, 6)]; p.disc(P(.79), 2.6, G)
    elif kind == 'mask':
        hood = {'faceless_mask': 0, 'idol_mask': 1, 'gorgon_head': 2}[name]
        if hood == 2: [p.curve(lambda u: (16 + math.cos(a) * (6 + 8 * u) + 1.6 * math.sin(u * 7 + a * 3), 14 + math.sin(a) * (6 + 8 * u) + 1.6 * math.cos(u * 7)), 14, 1.4, H, .8).disc((16 + math.cos(a) * 14 + 1.6 * math.sin(7 + a * 3), 14 + math.sin(a) * 14 + 1.6 * math.cos(7)), 1.5, ramp('80c060')) for a in (2.6, 3.2, 3.8, 4.4, 5.0, 5.6, 6.2, .5)]
        if hood == 1: p.poly([(6, 9), (9, 2), (13, 7), (16, 1), (19, 7), (23, 2), (26, 9)], H).poly([(6, 7), (26, 7), (25, 26), (18, 30), (14, 30), (7, 26)], B)
        else: p.fill(lambda x, y: -((x - 16) + (y - 16)) / 16 if ((x - 16) / 8.6) ** 2 + ((y - 16) / (12 if hood == 0 else 10)) ** 2 <= 1 else None, B)
        if hood == 0: p.seg((11, 14), (13.5, 14.5), .6, H, None, 0).seg((18.5, 14.5), (21, 14), .6, H, None, 0); p.curve(lambda u: (20 - u, 16 + 8 * u), 8, .5, G)
        else: [p.disc((x, 14), 2.6 if hood == 1 else 2, G).dot(x, 14, ramp('101010'), 0) for x in (12, 20)]; p.seg((11.5, 22), (20.5, 22), 1.2, ramp('402020'), None, 1); [p.dot(x, 22, ramp('f0f0e0')) for x in (12, 15, 18, 20)]; p.seg((16, 14), (16, 19), .8, B, None, 1)
    elif kind == 'katana': grip(.0, .26); p.seg(P(.28, -3.4), P(.28, 3.4), 1.1, G); p.curve(lambda u: P(.3 + .78 * u, 3.4 * math.sin(u * 2.6) * -1), 26, 1.7, B, 1); p.curve(lambda u: P(.32 + .7 * u, 1 - 3.4 * math.sin(u * 2.6)), 24, .4, G)
    elif kind == 'rod': shaft(.0, .5, 1.5); p.curve(lambda u: (P(.5)[0] + 12 * u, P(.5)[1] - 13 * math.sin(u * 1.7)), 16, 1.1, B, .7); x, y = P(.5)[0] + 12, P(.5)[1] - 13 * math.sin(1.7); p.seg((x, y), (x, y + 12), .3, G); p.disc((x, y + 14), 3, G).disc((x, y + 14), 1.4, ramp('ffffff'), 4); p.disc(P(.3), 2.6, B); p.seg(P(.3), P(.3, 4), .7, H)
    elif kind == 'trident': shaft(.0, .68, 1.2); p.curve(lambda u: P(.68 + .1 * (2 * u - 1) ** 2, -7 + 14 * u), 16, 1.2, B); [p.seg(P(.68 + (.08 if s else 0), s), P(1.0 + (0 if s else .08), s), 1.3, B, .5) for s in (-7, 0, 7)]; [p.poly([P(t, s - 2), P(t + .1, s), P(t, s + 2)], B) for t, s in ((.92, -7), (1.0, 0), (.92, 7))]; p.disc(P(.68), 2, G); name == 'coral_trident' and [p.disc(P(t, s), 1.2, B) for t, s in ((.5, 2.4), (.42, -2.4), (.34, 2))]
    elif kind == 'axe':
        shaft(.0, .96, 1.3); p.disc(P(0), 1.8, G); two = name == 'labrys'
        for s in ((-1, 1) if two else (1,)): p.poly([P(.66, s), P(.52, s * 9), P(.62, s * 11.5), P(.82, s * 12.6), P(1.0, s * 11), P(1.04, s * 8), P(.88, s)], B if name != 'last_verdict' else B); p.curve(lambda u: P(.53 + .5 * u, s * (9 + 3.6 * math.sin(u * pi))), 14, .7, G if name != 'labrys' else ramp('fff0c0'))
        if name == 'geode_axe': [p.poly([P(t, 4), P(t + .05, 7), P(t + .1, 4)], G) for t in (.62, .74, .84)]; p.poly([P(.7, -1), P(.78, -7), P(.86, -1)], G)
        if name == 'last_verdict': p.poly([P(.7, -1), P(.76, -6), P(.84, -1)], H); p.curve(lambda u: P(.55 + .3 * u, 6 + 3 * u), 6, .7, G)
        if two: p.disc(P(.77), 2, G)
    elif kind == 'horn':
        if name == 'train_whistle': p.seg((6, 22), (20, 12), 3.4, B).seg((18, 13), (27, 7), 2.2, H); p.disc((10, 12), 3.4, B).seg((10, 12), (12, 17), 1.6, B); [p.seg((9 + 5 * k, 24 - 3.6 * k), (7 + 5 * k, 20 - 3.6 * k), .6, G) for k in range(3)]; [p.disc((24 + k, 3 + k % 2), 1.2, ramp('c0c0c8')) for k in range(3)]
        else: p.curve(lambda u: (5 + 21 * u, 9 + 16 * math.sin(u * 2.2) - 10 * u), 34, 1.2, B, 4.6); [p.curve(lambda v: (5 + 21 * u - 1.5 + 3 * v, 9 + 16 * math.sin(u * 2.2) - 10 * u - 3 * u - 1 + (6 * u + 2) * v), 5, .6, G) for u in (.35, .6, .82)]; p.disc((26, 9 + 16 * math.sin(2.2) - 10), 3, H)
    elif kind == 'skullstaff':
        shaft(.0, .6, 1.3); cc = P(.78); p.disc(cc, 6, B).poly([P(.7, 1), P(.62, 8), P(.74, 10), P(.88, 6)], B); [p.disc(P(.84, s), 1.5, G) for s in (-2.6, 2.2)]; [p.curve(lambda u: P(.9 + .16 * u, s * (4 + 5 * math.sin(u * 2))), 10, 1.3, H, .4) for s in (-1, 1)]; [p.dot(*P(.68, s), ramp('201810'), 0) for s in (4, 6, 8)]; name == 'chimera_staff' and p.curve(lambda u: P(.5 - .3 * u, 4 * math.sin(u * 7)), 20, 1, ramp('60a040'))
    elif kind == 'shears': [p.ring(P(.14, s * 5), 3.2, 1.2, H).seg(P(.24, s * 4), P(.5, 0), 1.3, H).poly([P(.48, -s * .5), P(.7, -s * 5), P(1.06, -s * 6.4), P(.74, -s * 1)], B) for s in (-1, 1)]; p.disc(P(.5), 1.8, G)
    elif kind == 'gauntlet': p.poly([(9, 20), (22, 20), (24, 30), (8, 30)], H).poly([(8, 10), (23, 10), (23, 21), (9, 21)], B); [p.seg((9.6 + 4 * k, 11), (9.6 + 4 * k, 4 + abs(k - 1.4)), 1.8, B) for k in range(4)]; p.seg((23, 17), (27, 11), 1.9, B); p.disc((15.5, 15.5), 3, G); p.seg((8, 21), (23, 21), .9, G)
    elif kind == 'key': shaft(.26, 1.0, 1.5, B); p.ring(P(.16), 5, 1.5, B); p.disc(P(.16), 2.2, G); [p.seg(P(t, 0), P(t, l), 1.4, B) for t, l in ((.96, 6), (.84, 4.4), (.72, 6))]; p.disc(P(.38), 2.2, H)
    elif kind == 'compass': [p.seg((16, 5), (16 + s * 9, 28), 1.8, B, .7) for s in (-1, 1)]; p.ring((16, 20), 7, .8, G, .5, 2.64); p.disc((16, 5), 3.4, H).disc((16, 5), 1.5, G); p.seg((11, 18), (21, 18), .8, H)
    elif kind == 'drum': p.poly([(5, 10), (27, 10), (24, 28), (8, 28)], B); p.fill(lambda x, y: .4 if ((x - 16) / 11.5) ** 2 + ((y - 10) / 4.6) ** 2 <= 1 else None, ramp('c0e0e0')); p.fill(lambda x, y: True if ((x - 16) / 6) ** 2 + ((y - 10) / 2.4) ** 2 <= 1 else None, G); [p.seg((6 + 5 * k, 14), (8.5 + 4 * k, 27), .5, H) for k in range(5)]; p.seg((25, 2), (19, 8), 1, H).disc((19, 8), 1.7, ramp('f0f0f0'))
    elif kind == 'dagger': grip(.08, .3); p.ring(P(.34), 3.4, 1.1, H); p.poly([P(.4, -2), P(.96), P(.4, 2)], B); p.poly([P(.62, -1), P(.72, -2.4), P(.74, 2)], G); [p.dot(*P(t, s), G) for t, s in ((.9, 5), (.7, -6), (1.02, -3), (.55, 6))]
    elif kind == 'club': p.seg(P(.0), P(.9), 1.4, B, 5); [p.poly([P(t, s * (1 + 4 * t) - 1), P(t + .05, s * (4.6 + 5 * t)), P(t + .1, s * (1 + 4 * t))], G) for t in (.5, .66, .82) for s in (-1, 1)]; p.seg(P(.02), P(.16), 1.7, H)
    elif kind == 'claw': p.poly([(4, 22), (14, 30), (20, 24), (9, 16)], H); [p.curve(lambda u: (8 + 4.4 * k + 13 * math.sin(u * 1.6), 18 + 4 * k - 15 * u), 16, 1.8, B, .4) for k in range(3)]; p.disc((11, 23), 2.2, G)
    elif kind == 'oar': shaft(.0, .72, 1.2); p.poly([P(.62, -1.4), P(.74, -4.8), P(1.04, -4.4), P(1.1), P(1.04, 4.4), P(.74, 4.8), P(.62, 1.4)], B); p.seg(P(.72), P(1.04), .7, G); p.seg(P(.0, -2.6), P(.0, 2.6), 1.2, H); p.disc(P(.6), 1.5, G)
    elif kind == 'wingfeather': [p.curve(lambda u: (5 + 21 * u, 28 - (6 + 7 * k) * u - 9 * math.sin(u * 1.6) * (.4 + .2 * k)), 18, 1.1, B if k < 3 else H, 2.2 - .2 * k) for k in range(4)]; p.curve(lambda u: (5 + 21 * u, 28 - 26 * math.sin(u * 1.5)), 18, 1.5, G, .8); p.disc((5, 28), 2, H)
    elif kind == 'lyre': [p.curve(lambda u: (16 + s * (3 + 8 * math.sin(u * 2.5)), 27 - 22 * u), 20, 1.9, B, 1.2) for s in (-1, 1)]; p.seg((9, 8), (23, 8), 1.2, B); [p.seg((x, 8), (x, 24), .3, G) for x in (12, 14.7, 17.3, 20)]; p.poly([(9, 23), (23, 23), (20, 30), (12, 30)], H); p.disc((16, 26), 1.6, G)
    elif kind == 'box': p.poly([(5, 15), (27, 15), (25, 29), (7, 29)], B).poly([(5, 14), (8, 5), (27, 3), (27, 11)], H); p.fill(lambda x, y: True if 13 < y < 16 and 6 < x < 26 else None, G, 4); [p.curve(lambda u: (16 + s * 5 * u + 2 * math.sin(u * 8), 14 - 12 * u), 10, .8, G, .3) for s in (-1.4, 0, 1.4)]; p.seg((6, 20), (26, 20), .8, H); p.disc((16, 21), 2.2, H).disc((16, 21), 1, G)
    elif kind == 'bolt': p.poly([(26, 1), (12, 13), (17, 15), (3, 31), (22, 17), (16, 15)], B).seg((24, 4), (15, 14), .9, ramp('ffffff'), None, 4).seg((17, 17), (7, 27), .8, ramp('ffffff'), None, 4); [p.dot(x, y, G) for x, y in ((8, 10), (26, 14), (24, 24), (6, 20))]
    elif kind == 'spindle': shaft(.0, 1.02, .9); p.fill(lambda x, y: (lambda a, s: -s / 5 if abs(a) < 9 and abs(s) < 5.4 * math.cos(a / 9 * 1.4) else None)((x - 16) * .707 - (y - 16) * .707, (x - 16) * .707 + (y - 16) * .707), B); [p.seg(P(.5 + t, -4), P(.56 + t, 4), .4, G) for t in (-.16, -.06, .04, .14)]; p.disc(P(.2), 2.4, H); p.curve(lambda u: (P(.75, 3)[0] + 5 * u, P(.75, 3)[1] + 9 * u + 2 * math.sin(u * 6)), 10, .4, G)
    elif kind == 'bow': o = (25, 26); p.ring((23, 25), 18, 1.6, B, pi * .98, pi * 1.52); a, b = (23 - 18, 25 + 1), (23 + 1, 25 - 18); p.seg(a, b, .35, ramp('e8e8e0'), None, 4); p.disc((23 - 12.7, 25 - 12.7), 2.4, G); [p.curve(lambda u: (q[0] + d[0] * u, q[1] + d[1] * u), 5, 1.3, H, .6) for q, d in ((a, (-2, 3)), (b, (3, -2)))]; p.seg((8, 24 - 14), (24, 26), .5, H).poly([(5, 7), (11, 9), (7, 13)], G)
    # armas contra jefes: una silueta por arma
    elif kind == 'pike': shaft(.0, .74, 1.1); p.poly([P(.7, -1.8), P(.8, -2.6), P(1.1), P(.8, 2.6), P(.7, 1.8)], B); [p.curve(lambda u: P(.66 + .16 * u * u, s * (1 + 6.5 * u)), 10, 1.3, B, .4) for s in (-1, 1)]; p.disc(P(.66), 1.7, G).disc(P(0), 1.6, B); [p.poly([P(.6 - .09 * k, 1), P(.56 - .09 * k, 6 - k), P(.5 - .09 * k, 1)], G) for k in range(3)]
    elif kind == 'chains':
        for s in (-1, 1): p.ring((16 + s * 8, 23), 5.2, 1.7, B); p.seg((16 + s * 8, 17), (16 + s * 8, 19.4), 1.9, H); p.disc((16 + s * 8, 28.2), 1.4, G)
        [p.ring((9 + 14 * u, 15 - 10 * math.sin(u * pi)), 2.1, .8, B if k % 2 else H) for k, u in enumerate((0, .16, .33, .5, .67, .84, 1))]; p.disc((16, 5), 2, G)
    elif kind == 'breaker': shaft(.0, .84, 1.5); p.disc(P(0), 2, G); p.poly([P(.62, -8), P(.98, -8), P(.98, 4), P(.62, 4)], B); p.poly([P(.66, 4), P(.94, 4), P(.8, 11)], H); [p.poly([P(t, -8), P(t + .05, -11), P(t + .1, -8)], B) for t in (.63, .75, .87)]; p.ring(P(.8, -2), 3, .9, H).disc(P(.8, -2), 1.8, G); p.seg(P(.62, 3), P(.98, 3), .8, G)
    elif kind == 'aegis': p.seg(P(.4), P(1.08), 2, B, .4); p.seg(P(.5), P(1.0), .5, ramp('ffffff'), None, 4); p.disc((12, 20), 9.4, H).ring((12, 20), 8.8, 1.2, B).disc((12, 20), 3.2, B).disc((12, 20), 1.7, G); [p.seg((12 + math.cos(a) * 4.4, 20 + math.sin(a) * 4.4), (12 + math.cos(a) * 7, 20 + math.sin(a) * 7), .6, G) for a in [k * TAU / 8 for k in range(8)]]
    elif kind == 'kris': grip(.04, .26); p.seg(P(.3, -5), P(.3, 5), 1.3, H); p.curve(lambda u: P(.32 + .74 * u, 2.4 * math.sin(u * 13) * (1 - u * .7)), 40, 2.3, B, .5); p.curve(lambda u: P(.36 + .56 * u, 2.4 * math.sin(u * .76 * 13 + .6) * (1 - u * .7)), 30, .5, G); [p.disc(P(.3, s), 1.4, G) for s in (-5, 5)]
    elif kind == 'banner': p.seg((6, 30), (10, 2), 1.2, H); p.seg((8, 5), (27, 8), 1, H); p.poly([(10, 7), (26, 9), (25, 24), (21, 20), (17, 25), (13, 20), (8, 23)], B); p.curve(lambda u: (17.5 + math.cos(u * 8) * 4.6 * (1 - u), 14.5 + math.sin(u * 8) * 4.6 * (1 - u)), 30, 1, G, .5); p.disc((10, 2.5), 2, G); p.seg((9, 21), (24.4, 22), .5, G)
    elif kind == 'bastion': shaft(.0, .62, 1.3); p.disc(P(.0), 1.8, G); cc = P(.8); p.poly([(cc[0] + math.cos(k * TAU / 6 - .785) * 8.4, cc[1] + math.sin(k * TAU / 6 - .785) * 8.4) for k in range(6)], B).poly([(cc[0] + math.cos(k * TAU / 6 - .785) * 5.6, cc[1] + math.sin(k * TAU / 6 - .785) * 5.6) for k in range(6)], H).poly([(cc[0] + math.cos(k * TAU / 6 - .785) * 3.8, cc[1] + math.sin(k * TAU / 6 - .785) * 3.8) for k in range(6)], G); p.seg(P(.5, -3.5), P(.5, 3.5), 1, B)
    elif kind == 'arbalest': p.seg(P(.0), P(.86), 2, H, 1.5); p.curve(lambda u: P(.84 - .3 * (2 * u - 1) ** 2, -12 + 24 * u), 24, 1.6, B); p.seg(P(.54, -12), P(.34), .35, ramp('e8e8e0'), None, 4).seg(P(.54, 12), P(.34), .35, ramp('e8e8e0'), None, 4); p.seg(P(.34), P(1.0), .7, G); p.poly([P(.95, -2), P(1.1), P(.95, 2)], G); p.seg(P(.2), P(.14, 5), 1, H); p.disc(P(.62), 1.6, B)
    elif kind == 'hourglass': p.poly([(9, 6), (23, 6), (17.4, 16), (23, 26), (9, 26), (14.6, 16)], B).poly([(12, 10), (20, 10), (16, 15.4)], G).poly([(16, 19), (21, 25.4), (11, 25.4)], G); p.seg((16, 14), (16, 22), .4, G); p.seg((7.5, 5), (24.5, 5), 1.7, H).seg((7.5, 27), (24.5, 27), 1.7, H); [p.seg((x, 6), (x, 26), .7, H) for x in (7.6, 24.4)]; [p.dot(x, y, G) for x, y in ((3, 8), (29, 12), (4, 22), (28, 24))]
    elif kind == 'warscythe': shaft(.0, .84, 1.3); p.fill(lambda x, y: ((x - 18) + (y - 13)) / -12 if math.hypot(x - 18, y - 13) <= 11 and math.hypot(x - 14.4, y - 16.6) > 9.6 else None, B); p.ring((14.4, 16.6), 10.2, .5, G, -1.9 % TAU, (-1.9 % TAU) + 2.2); p.disc(P(.8), 2.2, G); [p.seg(P(t, -1.8), P(t, 1.8), .6, G) for t in (.2, .3)]; p.disc(P(.0), 1.8, B)
    elif kind == 'flail': p.seg(P(-.02), P(.34), 1.6, H); p.disc(P(-.02), 1.8, G).disc(P(.34), 1.8, B); [p.disc((12 + 9 * u - 5 * math.sin(u * pi), 20 - 10 * u - 5 * math.sin(u * pi)), 1.1, ramp('c8c8d0')) for u in (.12, .3, .48, .66)]; cc = (23, 11); [p.seg(cc, (cc[0] + math.cos(a) * 8, cc[1] + math.sin(a) * 8), 1.5, B, .3) for a in [k * TAU / 10 for k in range(10)]]; p.disc(cc, 5, B).disc(cc, 2.7, G)
    elif kind == 'gong': [p.seg((x, 3), (x, 30), 1.2, H) for x in (4, 28)]; p.seg((2.5, 4), (29.5, 4), 1.4, H); [p.seg((x, 4), (x, 9), .4, G) for x in (11, 21)]; p.disc((16, 17), 9.4, B).ring((16, 17), 7.2, .7, G).disc((16, 17), 3.2, H).disc((16, 17), 1.7, G)
    else: raise KeyError(kind)
    return p.done()

def horn():
    p = Pad('horde_horn', 16); B, G = ramp('e0d4b0'), ramp('d8a02c'); p.curve(lambda u: (2 + 11 * u, 4 + 9 * math.sin(u * 2.3) - 5 * u), 24, .6, B, 2.6); [p.disc((2 + 11 * u, 4 + 9 * math.sin(u * 2.3) - 5 * u), 1.6 * u + .4, G) for u in (.4, .72)]; p.disc((13, 4 + 9 * math.sin(2.3) - 5), 1.5, ramp('b01020')); return p.done()
def essence(name, shape, c, g):
    p = Pad(name, 16); B, G = ramp(c), ramp(g); o = (8, 8)
    if shape == 'candle': p.poly([(5, 6), (11, 6), (12, 14), (4, 14)], B).seg((5, 7), (5, 11), .8, B, None, 4).seg((10.5, 7), (11, 13), .8, B, None, 4).poly([(8, 1), (10, 4), (8, 6), (6, 4)], G)
    if shape == 'drop': p.disc((8, 9.5), 4.6, B).poly([(8, 1), (4, 8), (12, 8)], B).disc((9.5, 11), 1.7, G).dot(6, 8, ramp('ffffff'))
    if shape == 'gear': [p.seg(o, (8 + math.cos(k * TAU / 8) * 6.2, 8 + math.sin(k * TAU / 8) * 6.2), 1, B) for k in range(8)]; p.disc(o, 4.6, B).disc(o, 1.9, G)
    if shape == 'disc': p.disc(o, 6.2, B).ring(o, 4.4, .7, ramp(g)).poly([(8, 5), (9.6, 9.6), (8, 11), (6.4, 9.6)], G)
    if shape == 'coral': [p.curve(lambda u: (8 + dx * u, 14 - h * u), 8, 1.4, B, .9) for dx, h in ((0, 11), (-5, 8), (5, 9), (-2, 12), (3, 6))]; [p.disc(q, 1.2, G) for q in ((8, 3), (3, 6), (13, 5), (6, 2))]
    if shape == 'gem': p.poly([(4, 2), (12, 2), (15, 7), (8, 15), (1, 7)], B).poly([(5, 3), (11, 3), (12.5, 6.5), (3.5, 6.5)], B, 4).seg((8, 7), (8, 13), .5, G)
    if shape == 'shardp': p.poly([(2, 5), (9, 1), (14, 6), (10, 14), (4, 12)], B); p.curve(lambda u: (4 + 7 * u, 9 - 4 * math.sin(u * 3)), 8, .6, G); p.disc((9, 10), 1.2, G)
    if shape == 'feather': p.curve(lambda u: (2 + 11 * u, 14 - 11 * u), 14, 1.3, B, 2.8); p.seg((1, 15), (13, 3), .4, G); [p.dot(x, y, ramp('102030'), 0) for x, y in ((8, 12), (11, 9), (4, 7))]
    if shape == 'star': p.star(o, 7.4, B, 5).star(o, 4, G, 5); [p.dot(x, y, G) for x, y in ((2, 2), (14, 3), (13, 14))]
    if shape == 'sun': [p.seg(o, (8 + math.cos(k * TAU / 8) * 7, 8 + math.sin(k * TAU / 8) * 7), .9, B, .3) for k in range(8)]; p.disc(o, 4.2, B).disc(o, 2.4, G)
    if shape == 'eye': p.poly([(1, 8), (5, 4), (11, 4), (15, 8), (11, 12), (5, 12)], B).disc(o, 3.2, G).seg((8, 6.4), (8, 9.6), .7, ramp('181820')).dot(6, 6, ramp('ffffff'))
    if shape == 'cross': p.disc(o, 6.6, B).seg((8, 4.6), (8, 11.4), 1.3, G).seg((4.6, 8), (11.4, 8), 1.3, G)
    if shape == 'blade': p.poly([(13, 1), (14.5, 3), (7, 11), (5, 9)], B).seg((3.4, 8.4), (7.6, 12.6), .9, G).seg((5, 11), (2.4, 13.6), .9, G, None, 1)
    if shape == 'plate': p.poly([(2, 3), (8, 1), (14, 3), (13, 10), (8, 15), (3, 10)], B).poly([(8, 4), (10.6, 7.5), (8, 11), (5.4, 7.5)], G)
    if shape == 'fang': p.curve(lambda u: (4 + 8 * u * u, 3 + 11 * u), 14, 2.7, ramp('e8e0c8'), .4); p.seg((2, 4), (7.4, 2.4), 1.5, B).disc((4.6, 3.4), 1, G)
    if shape == 'echo': [p.ring(o, r, .8, R) for r, R in ((6.6, B), (4.2, G))]; p.disc(o, 2.3, B).disc(o, 1.1, G)
    return p.done()
def bolt(name, c, k):
    p = Pad('bolt' + name, 16); B = ramp(c); o = (8, 8); W = ramp('ffffff')
    if k == 'star': p.star(o, 7, B, 5).disc(o, 1.8, W, 4)
    if k == 'shard': p.poly([(2, 14), (5, 6), (14, 2), (10, 11)], B).seg((4, 12), (12, 4), .5, W, None, 4)
    if k == 'orb': p.disc(o, 5, B).disc((6.5, 6.5), 1.4, W, 4)
    if k == 'note': p.disc((5.5, 12), 2.6, B).seg((7.6, 12), (7.6, 2.5), .8, B).poly([(7, 2), (13, 5), (12, 9), (8, 6)], B)
    if k == 'sun': [p.seg(o, (8 + math.cos(a * TAU / 8) * 7.4, 8 + math.sin(a * TAU / 8) * 7.4), 1.1, B, .4) for a in range(8)]; p.disc(o, 4.4, B).disc(o, 2.2, W, 4)
    if k == 'rock': p.poly([(3, 4), (9, 2), (14, 6), (12, 13), (5, 14), (2, 9)], B); p.seg((6, 5), (8, 9), .5, B, None, 0)
    if k == 'coin': p.disc(o, 5.8, B).ring(o, 4, .6, B).seg((8, 5.5), (8, 10.5), .9, W, None, 4)
    if k == 'ring': p.ring(o, 5, 1.3, B).ring(o, 2.4, .8, W)
    if k == 'gear': [p.seg(o, (8 + math.cos(a * TAU / 8) * 6.6, 8 + math.sin(a * TAU / 8) * 6.6), 1.1, B) for a in range(8)]; p.disc(o, 4.8, B).disc(o, 1.8, ramp('303038'))
    return p.done()
# ------------------------------------------------------------ cascos 3D (se ven puestos en la cabeza)
def B_(f, t, m, rot=None): return (f, t, m, rot)
def shell(open_face=True):
    """Casco base de 14 px alrededor de la cabeza (cabeza = 1.6..14.4)."""
    return [B_((.8, 13.6, .8), (15.2, 15.4, 15.2), 'b'), B_((.6, 6, 1), (1.8, 14, 15.2), 'b'), B_((14.2, 6, 1), (15.4, 14, 15.2), 'b'), B_((1, 5, 14.2), (15, 14, 15.4), 'b'), B_((.8, 11, .4), (15.2, 14, 1.6), 'b'), B_((.4, 10.4, .2), (15.6, 11.4, 15.6), 'd'), B_((7, 11.6, 0), (9, 13.4, 1), 'g')]
def ornament(k):
    r = lambda o, ax, a: {'origin': list(o), 'axis': ax, 'angle': a}; L = []
    if k == 'flame': L += [B_((5.5, 15.4, 5.5), (10.5, 20, 10.5), 'b'), B_((7.6, 20, 7.6), (8.4, 22, 8.4), 'd'), B_((6.8, 21.5, 6.8), (9.2, 25, 9.2), 'g'), B_((7.4, 25, 7.4), (8.6, 27.5, 8.6), 'g')] + [B_((x, 13, z), (x + 1.6, 16 + h, z + 1.6), 'l') for x, z, h in ((2, 2, 0), (12, 3, .6), (3, 12, .3), (12, 12, .2))]
    if k == 'antennae': L += [B_((3.5, 15, 3), (4.5, 23, 4), 'd', r((4, 15, 3.5), 'x', -22.5)), B_((11.5, 15, 3), (12.5, 23, 4), 'd', r((12, 15, 3.5), 'x', -22.5)), B_((3, 21, -2.2), (5, 23, -.2), 'g'), B_((11, 21, -2.2), (13, 23, -.2), 'g'), B_((1, 8, 0), (5, 12, 1.4), 'g'), B_((11, 8, 0), (15, 12, 1.4), 'g')]
    if k == 'tophat': L += [B_((-1.5, 15, -1.5), (17.5, 16, 17.5), 'd'), B_((3, 16, 3), (13, 25, 13), 'd'), B_((2.7, 16.5, 2.7), (13.3, 18.5, 13.3), 'b'), B_((9.5, 15.6, 1.4), (13, 20, 2.8), 'g'), B_((1, 8, -.4), (6, 12.4, .8), 'l'), B_((2, 9, -.6), (5, 11.6, .9), 'g')]
    if k == 'hood': L += [B_((-.2, 3, -.6), (1.4, 16, 16.2), 'd'), B_((14.6, 3, -.6), (16.2, 16, 16.2), 'd'), B_((0, 2, 14.6), (16, 16, 16.4), 'd'), B_((0, 14.6, -.8), (16, 16.6, 16.2), 'd'), B_((3, 15, 13), (13, 18, 19), 'd', r((8, 15, 14), 'x', 22.5)), B_((2.6, 7.6, 1), (5.6, 9, 1.5), 'g'), B_((10.4, 7.6, 1), (13.4, 9, 1.5), 'g')]
    if k == 'crest': L += [B_((7, 15, -1), (9, 17, 17), 'l'), B_((6.6, 16.6, -2), (9.4, 21.5, 15), 'g'), B_((6.6, 12, 14.6), (9.4, 21.5, 18.4), 'g'), B_((6.6, 4, 16), (9.4, 13, 19), 'g'), B_((7.2, 6, -.4), (8.8, 12, 1), 'b'), B_((.4, 2, .2), (4, 9, 1.4), 'b'), B_((12, 2, .2), (15.6, 9, 1.4), 'b')]
    if k == 'branches': L += [B_((2, 15, 6), (4, 24, 8), 'b', r((3, 15, 7), 'z', 22.5)), B_((12, 15, 6), (14, 24, 8), 'b', r((13, 15, 7), 'z', -22.5)), B_((-3, 21, 6), (-1, 27, 8), 'b'), B_((17, 21, 6), (19, 27, 8), 'b'), B_((6, 15, 9), (7.6, 21, 10.6), 'b'), B_((8.6, 15, 4), (10.2, 23, 5.6), 'b'), B_((-3.4, 26, 5.6), (-.6, 28, 8.4), 'g'), B_((16.6, 26, 5.6), (19.4, 28, 8.4), 'g'), B_((8.2, 22, 3.6), (10.6, 24, 6), 'g')]
    if k == 'mask': L += [B_((1.4, 2, -.6), (14.6, 11, .8), 'b'), B_((3, 7, -1), (6, 9, 0), 'g'), B_((10, 7, -1), (13, 9, 0), 'g'), B_((7, 4.4, -2), (9, 9, -.4), 'l'), B_((4, 3, -1), (12, 4, 0), 'd'), B_((0, 14, -1), (16, 18, 1.4), 'l'), B_((2, 18, -1), (4.4, 22, 1.4), 'g'), B_((6.8, 18, -1), (9.2, 25, 1.4), 'g'), B_((11.6, 18, -1), (14, 22, 1.4), 'g'), B_((-2, 5, 6), (.8, 11, 10), 'l'), B_((15.2, 5, 6), (18, 11, 10), 'l')]
    if k == 'bow': L += [B_((1.5, 15, 7), (7, 20.5, 9.5), 'g', r((8, 16, 8), 'z', 22.5)), B_((9, 15, 7), (14.5, 20.5, 9.5), 'g', r((8, 16, 8), 'z', -22.5)), B_((6.8, 15.2, 6.4), (9.2, 18, 10), 'l'), B_((.2, 1, 5), (1.6, 12, 14), 'l'), B_((14.4, 1, 5), (15.8, 12, 14), 'l'), B_((3, 5, .6), (5, 6.4, 1.2), 'g'), B_((11, 5, .6), (13, 6.4, 1.2), 'g')]
    if k == 'wings': L += [B_((-1, 9 + 2.4 * j, 6), (.8, 11 + 2.4 * j, 14 + 3 * j), 'b' if j % 2 else 'l', r((0, 10, 6), 'x', 22.5)) for j in range(4)] + [B_((15.2, 9 + 2.4 * j, 6), (17, 11 + 2.4 * j, 14 + 3 * j), 'b' if j % 2 else 'l', r((16, 10, 6), 'x', 22.5)) for j in range(4)] + [B_((6.5, 10, -2.6), (9.5, 12.6, .6), 'g'), B_((7.2, 9, -4), (8.8, 11.4, -2), 'g')]
    if k == 'wizard': L += [B_((-3, 14.6, -3), (19, 15.8, 19), 'b'), B_((2, 15.8, 2), (14, 20, 14), 'b'), B_((3.6, 20, 4), (12.4, 24, 13), 'b'), B_((5.4, 24, 7), (10.6, 28, 13), 'b'), B_((6.6, 27, 10), (9.4, 30, 17), 'b'), B_((1.8, 16, 1.8), (14.2, 17.6, 14.2), 'l'), B_((6.4, 15.8, 1), (9.6, 19, 2.4), 'g'), B_((7, 27, 16.4), (9, 29, 18.4), 'g')]
    if k == 'horns': L += [B_((-3, 12, 5), (1, 15, 8.4), 'd'), B_((-5, 12.4, 5.2), (-2.4, 20, 8), 'd'), B_((-4.4, 19, 4), (-2.6, 25, 6.4), 'g'), B_((15, 12, 5), (19, 15, 8.4), 'd'), B_((18.4, 12.4, 5.2), (21, 20, 8), 'd'), B_((18.6, 19, 4), (20.4, 25, 6.4), 'g'), B_((2, 5, -.2), (6, 9.6, 1), 'b'), B_((10, 5, -.2), (14, 9.6, 1), 'b'), B_((7.2, 14, -.6), (8.8, 20, 2), 'g')]
    if k == 'halo': L += [B_((7, 18, 16), (9, 30, 17), 'l'), B_((1, 21, 16.2), (15, 27, 16.8), 'b'), B_((4, 18, 16.1), (12, 30, 16.9), 'b'), B_((5.4, 21.4, 15.6), (10.6, 26.6, 17.2), 'g')] + [B_((7.2, 28, 16.2), (8.8, 32, 16.8), 'g', r((8, 24, 16.5), 'z', a)) for a in (-45, -22.5, 0, 22.5, 45)] + [B_((-1.4, 23.4, 16.2), (2, 24.6, 16.8), 'g'), B_((14, 23.4, 16.2), (17.4, 24.6, 16.8), 'g'), B_((6, 13, 15), (10, 22, 16.4), 'l')]
    if k == 'antlers': L += [B_((2, 15, 7), (4, 22, 9), 'b', r((3, 15, 8), 'z', 22.5)), B_((12, 15, 7), (14, 22, 9), 'b', r((13, 15, 8), 'z', -22.5))] + [B_((x, y, z), (x + 1.4, y + h, z + 1.4), 'g' if h < 5 else 'b') for x, y, z, h in ((-2, 20, 7.2, 9), (16.6, 20, 7.2, 9), (-5, 24, 7.2, 5), (19.6, 24, 7.2, 5), (1, 21, 4, 4), (13.6, 21, 4, 4), (-2, 29, 7.2, 3), (16.6, 29, 7.2, 3))] + [B_((-5, 23.4, 7.2), (-1, 24.8, 8.6), 'b'), B_((17, 23.4, 7.2), (21, 24.8, 8.6), 'b'), B_((2.6, 6.8, .4), (6, 8.6, 1), 'g'), B_((10, 6.8, .4), (13.4, 8.6, 1), 'g')]
    if k == 'watcher': L += [B_((4.6, 14.6, -1.6), (11.4, 20.4, .6), 'd'), B_((5.6, 15.6, -2.4), (10.4, 19.4, -1.4), 'g'), B_((7.4, 15.2, -2.8), (8.6, 19.8, -2.2), 'd'), B_((3.4, 20, -2.4), (12.6, 21.4, 2.4), 'b')] + [B_((x, 8, 2), (x + 2, 13, 12), 'l') for x in (-1, 15)] + [B_((x, 9, -1.6), (x + 2, 12, 2), 'g') for x in (-1, 15)] + [B_((7, 15, 2), (9, 18.6 - j * 1.2, 5 + j * 4), 'l') for j in range(3)]
    if k == 'laurel': L += [B_((-.4, 3, 3), (1, 14, 15.4), 'b'), B_((15, 3, 3), (16.4, 14, 15.4), 'b'), B_((1, 1, 14.4), (15, 14, 16), 'b'), B_((7, 14.6, -1.2), (9, 21, .4), 'g'), B_((5, 16.8, -1.2), (11, 18.8, .4), 'g')] + [B_((x, 13.4 + j, 1 + 3.4 * j), (x + 1.6, 16.6 + j, 4 + 3.4 * j), 'g' if j % 2 else 'l', r((8, 14, 2 + 3.4 * j), 'x', -22.5)) for j in range(4) for x in (-1.4, 15.8)]
    if k == 'fencer': L += [B_((1.4 + 2.4 * j, 1.6, -.4), (2.2 + 2.4 * j, 11, .6), 'l') for j in range(6)] + [B_((1, y, -.7), (15, y + .8, .4), 'd') for y in (2, 5, 8)] + [B_((6.8, 15, 1), (9.2, 17, 15), 'l'), B_((7, 16, 11), (9, 22, 14), 'g', r((8, 16, 12), 'x', 22.5)), B_((6.6, 18, 14), (9.4, 21.6, 19), 'g'), B_((6.8, 10, 18), (9.2, 20, 21), 'g'), B_((7.2, 3, 19.4), (8.8, 11, 21.4), 'g')]
    if k == 'tower': L += [B_((0, 1.4, -.8), (16, 6, .8), 'b'), B_((0, 9, -.8), (16, 14, .8), 'b'), B_((7, 1, -1.6), (9, 14.6, -.4), 'l'), B_((-.4, 1.4, 0), (1, 14, 16), 'b'), B_((15, 1.4, 0), (16.4, 14, 16), 'b'), B_((0, 1.4, 15), (16, 14, 16.6), 'b'), B_((2.4, 6.6, -.2), (6.4, 8.4, .6), 'g'), B_((9.6, 6.6, -.2), (13.6, 8.4, .6), 'g'), B_((-.8, 14.4, -.8), (16.8, 16.4, 16.8), 'd')] + [B_((x, 16.4, z), (x + 3.4, 19.6, z + 3.4), 'b') for x in (-.8, 6.3, 13.4) for z in (-.8, 6.3, 13.4) if (x, z) != (6.3, 6.3)] + [B_((6, 16, 6), (10, 21, 10), 'g')]
    if k == 'trophy': L += [B_((3, 14.6, -5), (13, 19, 6), 'l'), B_((4.4, 13.4, -8), (11.6, 17, -4), 'l'), B_((4, 16.4, -5.4), (6.4, 18.2, -4.6), 'g'), B_((9.6, 16.4, -5.4), (12, 18.2, -4.6), 'g')] + [B_((x, 10.4, z), (x + 1.2, 13.8, z + 1.2), 'l') for x in (4.6, 10.2) for z in (-7.8, -5)] + [B_((-.8, 3, 5), (1, 16, 16.6), 'd'), B_((15, 3, 5), (16.8, 16, 16.6), 'd'), B_((-.4, 0, 14.6), (16.4, 16.4, 17), 'd'), B_((2, 18, 3), (5, 24, 5.4), 'd', r((3, 18, 4), 'z', 22.5)), B_((11, 18, 3), (14, 24, 5.4), 'd', r((13, 18, 4), 'z', -22.5)), B_((2, 15, 6), (14, 17.6, 17), 'd')]
    return L
QUAD = dict(b=(0, 0), d=(8, 0), g=(0, 8), l=(8, 8))
def helm_texture(name, base, gem):
    img = Image.new('RGBA', (32, 32)); r = rngof(name + 'h'); BR, GR = ramp(base), ramp(gem); dk = tuple(max(0, int(c * .55)) for c in BR[2]); hx = '%02x%02x%02x'
    for k, (qx, qy) in QUAD.items():
        m = Mat({'b': base, 'g': gem, 'd': hx % dk, 'l': hx % BR[4]}[k], 'metal', gem); [img.putpixel((qx * 2 + x, qy * 2 + y), c + (255,)) for (x, y), (c, _) in paint_face(m, r, 'front', 16, 16).items()]
    return img
def helm_model(name, k):
    E = []
    for f, t, m, rot in shell() + ornament(k):
        w, h, d = (min(8, max(.5, (t[i] - f[i]) / 2)) for i in range(3)); qx, qy = QUAD[m]; uv = lambda a, b: [qx, qy, qx + a, qy + b]; e = {'from': [round(v, 3) for v in f], 'to': [round(v, 3) for v in t], 'faces': {s: {'uv': uv(*z), 'texture': '#0'} for s, z in dict(north=(w, h), south=(w, h), east=(d, h), west=(d, h), up=(w, d), down=(w, d)).items()}}
        if rot: e['rotation'] = rot
        if m == 'g': e['light_emission'] = 10
        E.append(e)
    return {'texture_size': [32, 32], 'textures': {'0': f'potz:item/helm_{name}', 'particle': f'potz:item/helm_{name}'}, 'elements': E, 'display': {'head': {'rotation': [0, 0, 0], 'translation': [0, 0, 0], 'scale': [1, 1, 1]}}}
def helm_icon(name, base, gem, k):
    im = armor_item(name + 'helmet', 'helmet', base, gem); big = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); big.paste(im, (0, 2)); p = Pad(name + 'ic', 16); B, G = ramp(base), ramp(gem); D = ramp(base)
    if k == 'flame': p.seg((8, 6), (8, 4), 1.4, B).poly([(8, 0), (10, 3), (6, 3)], G)
    if k == 'antennae': p.seg((5, 6), (3, 1), .6, B).seg((11, 6), (13, 1), .6, B).disc((3, 1), 1.2, G).disc((13, 1), 1.2, G)
    if k == 'tophat': p.poly([(4, 0), (12, 0), (12, 6), (4, 6)], ramp('403024')).seg((2, 6.5), (14, 6.5), .8, ramp('403024')).seg((4, 5), (12, 5), .6, G)
    if k == 'hood': p.poly([(8, 1), (13, 5), (13, 7), (3, 7), (3, 5)], B)
    if k == 'crest': p.ring((8, 7), 5.6, 1.4, G, pi, TAU)
    if k == 'branches': [p.seg((8 + s * 3, 6), (8 + s * 6, 1), .8, B).disc((8 + s * 6, 1), 1, G) for s in (-1, 1)]; p.seg((8, 6), (8, 2), .8, B)
    if k == 'mask': [p.poly([(x - 1.4, 6), (x, 0 if x == 8 else 2), (x + 1.4, 6)], G) for x in (4, 8, 12)]
    if k == 'bow': p.poly([(8, 4), (3, 1), (3, 7)], G).poly([(8, 4), (13, 1), (13, 7)], G).disc((8, 4), 1.2, B)
    if k == 'wings': [p.poly([(8 + s * 4, 8), (8 + s * 8, 1), (8 + s * 5, 3)], B) for s in (-1, 1)]; p.disc((8, 5), 1.2, G)
    if k == 'wizard': p.poly([(3, 6), (9, 0), (12, 1), (13, 6)], B).seg((0, 6.5), (16, 6.5), .8, B).disc((8, 5), 1, G)
    if k == 'horns': [p.curve(lambda u: (8 + s * (4 + 3 * math.sin(u * 2.4)), 7 - 6 * u), 8, 1.3, ramp('403038'), .5) for s in (-1, 1)]
    if k == 'watcher': p.poly([(3, 4), (8, 1), (13, 4), (8, 7)], B).disc((8, 4), 1.9, G).dot(8, 4, ramp('181820'), 0)
    if k == 'laurel': [p.seg((8 + s * (6 - j), 7 - 1.7 * j), (8 + s * (7.4 - j), 5 - 1.7 * j), .8, G) for s in (-1, 1) for j in range(4)]; p.seg((8, 2), (8, 6), .8, G).seg((6, 4), (10, 4), .8, G)
    if k == 'fencer': p.seg((8, 5), (8, 1), 1, B).curve(lambda u: (8 + 7 * u, 2 - 2 * math.sin(u * 3) + 7 * u * u), 10, 1.4, G, .7)
    if k == 'tower': p.poly([(2, 6), (2, 1), (5, 1), (5, 3), (6.5, 3), (6.5, 1), (9.5, 1), (9.5, 3), (11, 3), (11, 1), (14, 1), (14, 6)], B).disc((8, 5), 1.2, G)
    if k == 'trophy': p.poly([(2, 0), (6, 3), (10, 3), (14, 0), (13, 6), (10, 8), (6, 8), (3, 6)], ramp('e8e0c8')).disc((5.6, 5), .9, G).disc((10.4, 5), .9, G)
    if k == 'halo': p.ring((8, 5), 4.6, .8, G); [p.seg((8 + math.cos(a) * 5, 5 + math.sin(a) * 5), (8 + math.cos(a) * 7, 5 + math.sin(a) * 7), .4, G) for a in (3.6, 4.2, 4.7, 5.2, 5.8)]
    if k == 'antlers': [p.seg((8 + s * 3, 6), (8 + s * 5, 1), .7, B).seg((8 + s * 4, 3), (8 + s * 7, 2), .5, G) for s in (-1, 1)]
    o = p.done(); o.alpha_composite(big); return o
if __name__ == '__main__':
    import sys; from arsenal import ARMS, SETS, NEWBOLTS
    def sheet(ims, cols, z, out): g = Image.new('RGBA', (cols * 36 * z, -(-len(ims) // cols) * 36 * z), (90, 96, 110, 255)); [g.alpha_composite(i.resize((32 * z, 32 * z), 0), ((k % cols) * 36 * z + 4, (k // cols) * 36 * z + 4)) for k, i in enumerate(ims)]; g.save(out)
    sheet([arm(a['id'], a['kind'], a['blade'], a['hilt'], a['gem']) for a in ARMS], 13, 3, sys.argv[1] + '/arms.png')
    sheet([essence(s[0], *s[2:5]) for s in SETS] + [helm_icon(s[0], s[3], s[4], s[11]) for s in SETS] + [bolt(*b) for b in NEWBOLTS] + [horn()], 13, 3, sys.argv[1] + '/small.png')
