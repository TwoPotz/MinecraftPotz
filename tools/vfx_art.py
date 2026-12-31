"""Atlas de los efectos visuales: 32 celdas de 256 px en blanco con alfa; el color lo pone el cliente (VfxClient)."""
import math
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
N = 256; COLS, ROWS = 8, 6
yy, xx = np.mgrid[0:N, 0:N]; U = (xx + .5) / N; V = (yy + .5) / N; X = U * 2 - 1; Y = V * 2 - 1; R = np.hypot(X, Y); A = np.arctan2(Y, X)
def fbm(seed, base=4, octaves=5, wrap=True):
    rng = np.random.default_rng(seed); out = np.zeros((N, N)); amp = 1; tot = 0
    for o in range(octaves):
        n = base << o
        if n > N: break
        g = rng.random((n, n)); g = np.pad(g, ((0, 1), (0, 1)), mode='wrap'); fx = U * n; fy = V * n; ix = fx.astype(int) % n; iy = fy.astype(int) % n; tx = fx % 1; ty = fy % 1; tx = tx * tx * (3 - 2 * tx); ty = ty * ty * (3 - 2 * ty)
        out += amp * ((g[iy, ix] * (1 - tx) + g[iy, ix + 1] * tx) * (1 - ty) + (g[iy + 1, ix] * (1 - tx) + g[iy + 1, ix + 1] * tx) * ty); tot += amp; amp *= .5
    return out / tot
def ss(a, b, x): t = np.clip((x - a) / (b - a), 0, 1); return t * t * (3 - 2 * t)
def edge(a): return a * ss(1, .9, np.maximum(abs(X), abs(Y)))
def glow(): return edge(np.clip(np.exp(-R * R * 5) - .006, 0, 1))
def flare(): return edge(np.clip(np.exp(-R * R * 26) + .75 * np.exp(-abs(X) * 46) * np.exp(-abs(Y) * 3.4) + .75 * np.exp(-abs(Y) * 46) * np.exp(-abs(X) * 3.4) + .3 * np.exp(-R * 4) * np.clip(np.cos(A * 8 + .4), 0, 1) ** 6, 0, 1))
def ring(): return np.clip(np.exp(-((R - .8) / .035) ** 2) + .45 * ss(.3, .8, R) * ss(.86, .8, R), 0, 1)
def slash():  # u: cola -> punta; v: filo exterior -> interior
    n = fbm(3, 4); streak = fbm(5, 2)[(yy * 3) % N, (xx // 5) % N]; body = np.exp(-V * 3.2) * ss(1, .55, V) * (.45 + .8 * streak); sharp = np.exp(-((V - .05) / .035) ** 2)
    return np.clip((body + sharp) * ss(0, .75, U) * ss(1, .965, U) * (.75 + .5 * n), 0, 1) * ss(0, .02, V)
def beam(): n = fbm(9, 4); c = abs(V * 2 - 1); return np.clip(np.exp(-(c * 5.5) ** 2) + .55 * np.exp(-(c * 2.1) ** 2) * (.6 + .7 * n), 0, 1) * ss(1, .8, c)
def smoke(): n = fbm(21, 4); return np.clip(ss(1, .2, R + (n - .5) * .9) * (.35 + .9 * n), 0, 1) * ss(.98, .8, R)
def fire(): n = fbm(31, 5, 6); r = abs(2 * n - 1); return np.clip(ss(1, .0, R + (n - .5) * 1.1) * (1.25 - r * 1.5) * 1.3, 0, 1) * ss(.97, .75, R)
def wisps():  # u: contorno (repite); v: 0 arriba, 1 base
    a = fbm(41, 8, 4)[(yy // 4) % N, xx]; b = fbm(43, 16, 3)[(yy // 2) % N, xx]; h = V + (a - .5) * .9; return np.clip(ss(.25, 1, h) * (.35 + 1.1 * b * b) + .8 * ss(.93, 1, V), 0, 1) * ss(0, .25, V)
def strokes(f, blur=1.2, halo=9, gain=.55, S=4):
    im = Image.new('L', (N * S, N * S), 0); f(ImageDraw.Draw(im), N * S); im = im.resize((N, N), Image.LANCZOS); a = np.asarray(im.filter(ImageFilter.GaussianBlur(blur * .5))) / 255; h = np.asarray(im.filter(ImageFilter.GaussianBlur(halo))) / 255; return np.clip(a + h * gain * 1.8, 0, 1) * ss(1, .97, np.maximum(abs(X), abs(Y)))
def crack():
    def f(d, W):
        rng = np.random.default_rng(7)
        def go(x, y, a, l, w):
            while l > 0 and w > 1:
                s = W * .035; a += rng.normal(0, .35); q = (x + math.cos(a) * s, y + math.sin(a) * s); d.line([(x, y), q], fill=255, width=int(w)); x, y = q; l -= s; w *= .9
                if rng.random() < .28: go(x, y, a + rng.choice([-1, 1]) * rng.uniform(.4, .9), l * .6, w * .7)
        for i in range(11): go(W / 2, W / 2, i * 2 * math.pi / 11 + rng.normal(0, .15), W * rng.uniform(.33, .46), W * .024)
    return strokes(f, 1, 6, .7) * ss(1, .8, R)
def shard():  # cristal con facetas; v: punta -> base
    w = np.clip(V * 1.05, 0, 1) * .92 + .02; k = X / w; ins = abs(k) < 1; f = np.where(k < -.25, .55, np.where(k < .3, 1, .75)); return np.where(ins, np.clip(f * (.62 + .3 * (1 - V)) + .35 * np.exp(-((abs(k) - .97) / .05) ** 2) + .3 * np.exp(-((k + .25) / .05) ** 2) + .25 * np.exp(-((k - .3) / .04) ** 2), 0, 1), 0) * ss(0, .02, V)
def chain():
    def f(d, W):
        for i in range(3):
            c = W * (i + .5) / 3; q = W / 3 * .52; d.ellipse([c - q * .95, W * .3, c + q * .95, W * .7], outline=255, width=W // 22)
            e = W * (i + 1) / 3; d.rounded_rectangle([e - q * .75, W * .45, e + q * .75, W * .55], W // 30, fill=230)
        d.rounded_rectangle([-W * .1, W * .45, W * .11, W * .55], W // 30, fill=230)
    return strokes(f, 1, 6, .4)
def dot(): return edge(np.clip(np.exp(-R * R * 14) * 1.5, 0, 1))
def spiral():
    r = np.clip(R, 1e-3, 1); s = .5 + .5 * np.cos(A * 3 + 9 * np.log(r + .08)); n = fbm(51, 6); return np.clip(s ** 2.2 * (.5 + n) * ss(.98, .55, R) * ss(.06, .3, R) + .8 * np.exp(-((R - .24) / .05) ** 2), 0, 1)
def foam():  # cresta arriba
    n = fbm(61, 6); top = .16 + .1 * fbm(63, 8, 3)[0][xx]; b = ss(top, top + .04, V); return np.clip(b * (.42 + .3 * (1 - V)) + b * np.exp(-((V - top - .03) / .045) ** 2) + b * .5 * (np.abs(2 * n - 1) < .1) * (1 - V * .6), 0, 1)
def petal(): k = X / (np.sin(np.clip(V, 0, 1) * math.pi) ** .7 * .55 + 1e-3); return np.where(abs(k) < 1, .72 + .28 * np.exp(-(k / .12) ** 2), 0) * ss(0, .05, V) * ss(1, .95, V)
def hexes():
    q = U * 8; r = V * 8 * 1.0; best = np.full((N, N), 9.); sec = np.full((N, N), 9.)
    for i in range(-1, 10):
        for j in range(-1, 12): d = np.hypot(q - (i + (j % 2) * .5), r - j * .8); m = d < best; sec = np.where(m, best, np.minimum(sec, d)); best = np.where(m, d, best)
    return np.clip(np.exp(-((sec - best) / .07) ** 2) + .16, 0, 1)
# ---------------------------------------------------------------- sellos
TAU = 2 * math.pi
def pt(W, r, a): return (W / 2 + math.cos(a) * r * W / 2, W / 2 + math.sin(a) * r * W / 2)
def circ(d, W, r, w, c=(0, 0), fill=None): x, y = W / 2 + c[0] * W / 2, W / 2 + c[1] * W / 2; q = r * W / 2; d.ellipse([x - q, y - q, x + q, y + q], outline=255 if w else None, width=int(w * W), fill=fill)
def poly(d, W, r, n, w, a0=-math.pi / 2, step=1):
    for i in range(n): d.line([pt(W, r, a0 + i * TAU / n), pt(W, r, a0 + (i + step) * TAU / n)], fill=255, width=int(w * W))
def runes(d, W, r, n, h, seed, w=.006):
    rng = np.random.default_rng(seed)
    for i in range(n):
        a = i * TAU / n; L = lambda u, v: pt(W, r + v * h, a + (u - .5) * h * .62 / r); g = [(0, 0), (1, 0), (0, 1), (1, 1), (.5, 0), (.5, 1), (0, .5), (1, .5), (.5, .5)]; k = rng.choice(9, 5, replace=False); d.line([L(.5 if rng.random() < .5 else 0, 0), L(.5, 1)], fill=255, width=int(w * W))
        for p, q in zip(k, k[1:]): d.line([L(*g[p]), L(*g[q])], fill=255, width=int(w * W))
def frame(d, W, seed, n=20, h=.105): circ(d, W, .97, .009); circ(d, W, .945, .003); runes(d, W, .795, n, h, seed); circ(d, W, .765, .006)
def s_arcane(d, W):
    frame(d, W, 1); poly(d, W, .75, 6, .007, step=2); poly(d, W, .4, 6, .004, a0=0, step=2); circ(d, W, .42, .005); circ(d, W, .2, .006)
    for i in range(6): x, y = math.cos(i * TAU / 6 + math.pi / 6) * .58, math.sin(i * TAU / 6 + math.pi / 6) * .58; circ(d, W, .075, .005, (x, y)); circ(d, W, .03, 0, (x, y), 255)
def s_sun(d, W):
    circ(d, W, .6, .009); circ(d, W, .55, .004); circ(d, W, .3, .008); runes(d, W, .36, 14, .14, 2)
    for i in range(24): a = i * TAU / 24; r = .96 if i % 2 == 0 else .8; d.polygon([pt(W, .63, a - .085), pt(W, r, a), pt(W, .63, a + .085)], outline=255, width=int(.006 * W), fill=110 if i % 2 == 0 else 0)
    poly(d, W, .29, 8, .004, step=3); circ(d, W, .1, 0, fill=255)
def s_clock(d, W):
    circ(d, W, .97, .012); circ(d, W, .9, .004); circ(d, W, .62, .005)
    for i in range(60): d.line([pt(W, .9 - (.1 if i % 5 == 0 else .04), i * TAU / 60), pt(W, .9, i * TAU / 60)], fill=255, width=int((.012 if i % 5 == 0 else .005) * W))
    runes(d, W, .66, 12, .12, 3, .008); d.line([pt(W, .12, 2.2), pt(W, .56, 2.2 + math.pi)], fill=255, width=int(.016 * W)); d.line([pt(W, .12, -.9), pt(W, .42, -.9 + math.pi)], fill=255, width=int(.026 * W)); circ(d, W, .05, 0, fill=255); circ(d, W, .3, .004)
def cog(d, W, r, n, w, c=(0, 0), t=.09, a0=0):
    P = []
    for i in range(n):
        for u, q in ((-.3, r), (-.2, r + t), (.2, r + t), (.3, r)): a = a0 + (i + u) * TAU / n; P.append((W / 2 + (c[0] + math.cos(a) * q) * W / 2, W / 2 + (c[1] + math.sin(a) * q) * W / 2))
    d.line(P + P[:1], fill=255, width=int(w * W), joint='curve')
def s_gear(d, W):
    cog(d, W, .87, 24, .009, t=.09); circ(d, W, .78, .005); cog(d, W, .33, 12, .008); circ(d, W, .16, .008)
    for i in range(4): a = i * TAU / 4 + .4; cog(d, W, .15, 9, .006, (math.cos(a) * .59, math.sin(a) * .59), .05); circ(d, W, .06, .005, (math.cos(a) * .59, math.sin(a) * .59))
def s_bloom(d, W):
    circ(d, W, .97, .006); circ(d, W, .93, .003)
    for ring_, n, r0, r1, wd in ((0, 12, .55, .92, .13), (1, 8, .28, .66, .2), (2, 5, .06, .34, .34)):
        for i in range(n):
            a = i * TAU / n + ring_ * .3; P = [pt(W, r0 + (r1 - r0) * t / 14, a + s * wd * math.sin(math.pi * (t / 14) ** .8)) for s, R_ in ((1, range(15)), (-1, range(14, -1, -1))) for t in R_]; d.line(P + P[:1], fill=255, width=int(.006 * W), joint='curve'); d.line([pt(W, r0, a), pt(W, r0 + (r1 - r0) * .7, a)], fill=170, width=int(.003 * W))
    circ(d, W, .06, 0, fill=255)
def s_greek(d, W):
    circ(d, W, .97, .01); circ(d, W, .72, .01)
    n = 20
    for i in range(n): L = lambda u, r: pt(W, r, (i + u) * TAU / n); d.line([L(0, .76), L(0, .92), L(.78, .92), L(.78, .81), L(.36, .81), L(.36, .865), L(.56, .865)], fill=255, width=int(.011 * W), joint='curve'); d.line([L(0, .76), L(1, .76)], fill=255, width=int(.008 * W))
    for i in range(16):
        a = i * TAU / 16; d.polygon([pt(W, .28, a - .1), pt(W, .66, a), pt(W, .28, a + .1)], outline=255, width=int(.005 * W), fill=70 if i % 2 else 0)
    circ(d, W, .26, .008); poly(d, W, .24, 3, .006); circ(d, W, .07, 0, fill=255)
def s_stars(d, W):
    circ(d, W, .97, .006); circ(d, W, .7, .003); circ(d, W, .42, .003); rng = np.random.default_rng(12)
    for i in range(72): d.line([pt(W, .93 if i % 6 else .89, i * TAU / 72), pt(W, .97, i * TAU / 72)], fill=255, width=int(.005 * W))
    P = [(rng.uniform(.12, .84), rng.uniform(0, TAU)) for _ in range(26)]; P.sort(key=lambda p: p[1])
    for i, p in enumerate(P):
        if i % 4 != 3 and i + 1 < len(P): d.line([pt(W, *p), pt(W, *P[i + 1])], fill=190, width=int(.004 * W))
        s = rng.uniform(.018, .05); x, y = pt(W, *p); s *= W / 2; d.polygon([(x - s, y), (x - s * .22, y - s * .22), (x, y - s), (x + s * .22, y - s * .22), (x + s, y), (x + s * .22, y + s * .22), (x, y + s), (x - s * .22, y + s * .22)], fill=255)
def s_bone(d, W):
    frame(d, W, 5, 16); circ(d, W, .44, .005)
    for i in range(8):
        a = i * TAU / 8; p, q = pt(W, .5, a), pt(W, .7, a); d.line([p, q], fill=255, width=int(.018 * W))
        for e, r in ((p, .5), (q, .7)):
            for s in (-.05, .05): x, y = pt(W, r, a + s / r); w = .014 * W; d.ellipse([x - w, y - w, x + w, y + w], fill=255)
    x = W / 2; k = W * .15; d.ellipse([x - k, x - k * 1.15, x + k, x + k * .7], fill=235); d.rounded_rectangle([x - k * .55, x + k * .3, x + k * .55, x + k * 1.15], int(k * .15), fill=235)
    for s in (-1, 1): d.ellipse([x + s * k * .45 - k * .27, x - k * .4, x + s * k * .45 + k * .27, x + k * .2], fill=0)
    d.polygon([(x, x + k * .2), (x - k * .13, x + k * .48), (x + k * .13, x + k * .48)], fill=0)
    for s in (-.25, 0, .25): d.line([(x + s * k, x + k * .75), (x + s * k, x + k * 1.15)], fill=0, width=int(k * .09))
def s_snow(d, W):
    circ(d, W, .97, .006); poly(d, W, .95, 6, .005, a0=0)
    for i in range(6):
        a = i * TAU / 6; d.line([pt(W, 0, a), pt(W, .9, a)], fill=255, width=int(.014 * W))
        for r, l in ((.3, .16), (.48, .24), (.66, .2), (.8, .1)):
            for s in (-1, 1): p = pt(W, r, a); d.line([p, (p[0] + math.cos(a + s * 1.047) * l * W / 2, p[1] + math.sin(a + s * 1.047) * l * W / 2)], fill=255, width=int(.009 * W))
    poly(d, W, .2, 6, .008, a0=0); poly(d, W, .5, 6, .004, a0=math.pi / 6)
def s_storm(d, W):
    frame(d, W, 9, 18); circ(d, W, .28, .006)
    for i in range(6):
        a = i * TAU / 6; L = lambda r, s: pt(W, r, a + s); d.polygon([L(.74, .1), L(.5, -.12), L(.52, .06), L(.28, -.06), L(.46, .22), L(.45, .05)], fill=235)
    poly(d, W, .27, 3, .006); poly(d, W, .27, 3, .006, a0=math.pi / 2)
def s_eye(d, W):
    frame(d, W, 13, 22); 
    for s in (1, -1): P = [(W / 2 + u * W * .36, W / 2 + s * W * .2 * (1 - u * u) ** 1) for u in np.linspace(-1, 1, 40)]; d.line(P, fill=255, width=int(.012 * W), joint='curve')
    circ(d, W, .34, .008); circ(d, W, .12, 0, fill=255)
    for i in range(28): d.line([pt(W, .17, i * TAU / 28), pt(W, .32, i * TAU / 28)], fill=200, width=int(.004 * W))
    for i in range(12): a = i * TAU / 12; d.line([pt(W, .5, a), pt(W, .7, a)], fill=255, width=int(.007 * W))
def s_web(d, W):
    n = 12
    for i in range(n): d.line([pt(W, 0, i * TAU / n), pt(W, .97, i * TAU / n)], fill=255, width=int(.006 * W))
    for r in (.16, .3, .45, .6, .77, .95):
        for i in range(n): P = [pt(W, r * (1 - .13 * math.sin(math.pi * t / 8)), (i + t / 8) * TAU / n) for t in range(9)]; d.line(P, fill=255, width=int(.006 * W), joint='curve')
def s_wave(d, W):
    circ(d, W, .97, .01); circ(d, W, .5, .005)
    for r, n, h in ((.76, 14, .11), (.58, 10, .06)):
        for i in range(n):
            P = [pt(W, r + h * math.sin(t / 12 * math.pi), (i + t / 12 * .8) * TAU / n) for t in range(13)]; d.line(P, fill=255, width=int(.01 * W), joint='curve'); x, y = pt(W, r + h * .4, (i + .62) * TAU / n); w = h * W * .2; d.arc([x - w, y - w, x + w, y + w], i * 360 / n + 90, i * 360 / n + 380, fill=255, width=int(.008 * W))
    for k in range(3): P = [pt(W, .06 + .4 * t / 40, k * TAU / 3 + t / 40 * 4) for t in range(41)]; d.line(P, fill=255, width=int(.012 * W), joint='curve')
def s_blood(d, W):
    frame(d, W, 17, 24, .09); poly(d, W, .75, 5, .009, step=2); circ(d, W, .29, .006)
    for i in range(5): a = -math.pi / 2 + i * TAU / 5 + TAU / 10; x, y = pt(W, .52, a); w = .035 * W; d.ellipse([x - w, y - w, x + w, y + w], fill=255); d.polygon([(x - w * .9, y - w * .3), (x, y - w * 2.4), (x + w * .9, y - w * .3)], fill=255)
    x = W / 2; w = .075 * W; d.ellipse([x - w, x - w * .5, x + w, x + w * 1.5], fill=255); d.polygon([(x - w * .93, x + w * .2), (x, x - w * 2), (x + w * .93, x + w * .2)], fill=255)
def s_void(d, W):
    circ(d, W, .97, .005); rng = np.random.default_rng(19)
    for k in range(9): P = [pt(W, .22 + .72 * (t / 50) ** 1.2, k * TAU / 9 + 2.4 * (t / 50)) for t in range(51)]; d.line(P, fill=255, width=int((.012 if k % 3 == 0 else .004) * W), joint='curve')
    for r in (.36, .55, .76):
        for i in range(3): a = rng.uniform(0, 360); q = r * W / 2; d.arc([W / 2 - q, W / 2 - q, W / 2 + q, W / 2 + q], a, a + rng.uniform(50, 100), fill=255, width=int(.012 * W))
    circ(d, W, .2, .02)
def s_mind(d, W):
    circ(d, W, .97, .007); circ(d, W, .8, .003); runes(d, W, .83, 26, .09, 23)
    for r in (.7, .56, .42, .28): poly(d, W, r, 4, .007, a0=r * 5); 
    circ(d, W, .1, .01)
SIGILS = [s_arcane, s_sun, s_clock, s_gear, s_bloom, s_greek, s_stars, s_bone, s_snow, s_storm, s_eye, s_web, s_wave, s_blood, s_void, s_mind]
CELLS = [glow, flare, ring, slash, beam, smoke, fire, wisps, crack, shard, chain, dot, spiral, foam, petal, hexes] + [lambda f=f: strokes(f, 1, 7, .6) * ss(1, .985, R) for f in SIGILS]
# cifras de daño, 5x7 puntos
NUMS = '01110 10001 10011 10101 11001 10001 01110|00100 01100 00100 00100 00100 00100 01110|01110 10001 00001 00110 01000 10000 11111|11110 00001 00001 01110 00001 00001 11110|00010 00110 01010 10010 11111 00010 00010|11111 10000 11110 00001 00001 10001 01110|00110 01000 10000 11110 10001 10001 01110|11111 00001 00010 00100 01000 01000 01000|01110 10001 10001 01110 10001 10001 01110|01110 10001 10001 01111 00001 00010 01100|00000 00000 00000 00000 00000 01100 01100'
def num(rows):
    im = Image.new('L', (N * 2, N * 2)); d = ImageDraw.Draw(im); q = N * 2 * .125; x0 = N - q * 2.5; y0 = N - q * 3.5
    for y, r in enumerate(rows.split()):
        for x, c in enumerate(r):
            if c == '1': d.rounded_rectangle([x0 + x * q - q * .12, y0 + y * q - q * .12, x0 + (x + 1) * q + q * .12, y0 + (y + 1) * q + q * .12], q * .28, fill=255)
    return np.asarray(im.resize((N, N), Image.LANCZOS)) / 255.0
CELLS += [lambda r=r: num(r) for r in NUMS.split('|')]
# 43: relleno de los avisos, liso y más denso hacia el borde exterior; 44: estrella de cinco puntas con contorno para la postura rota
def ramp(): return .3 + .7 * (1 - V) ** 3
def star():
    im = Image.new('L', (N * 2, N * 2)); d = ImageDraw.Draw(im); P = [(N + math.sin(i * math.pi / 5) * N * (.88 if i % 2 == 0 else .4), N - math.cos(i * math.pi / 5) * N * (.88 if i % 2 == 0 else .4)) for i in range(10)]; d.polygon(P, fill=255)
    a = np.asarray(im.resize((N, N), Image.LANCZOS)) / 255.0; b = np.asarray(im.filter(ImageFilter.GaussianBlur(N * .09)).resize((N, N), Image.LANCZOS)) / 255.0; return np.maximum(a, b * .55 * ss(1, .9, np.maximum(abs(X), abs(Y))))
CELLS += [ramp, star]
def atlas():
    im = np.full((N * ROWS, N * COLS, 4), 255, np.uint8); im[..., 3] = 0
    for i, f in enumerate(CELLS): y, x = divmod(i, COLS); a = np.nan_to_num(f()); im[y * N:(y + 1) * N, x * N:(x + 1) * N, 3] = (np.clip(a, 0, 1) * 255).round().astype(np.uint8)
    return Image.fromarray(im)
if __name__ == '__main__':
    import sys
    a = atlas(); b = Image.new('RGBA', a.size, (12, 14, 28, 255)); b.alpha_composite(a); b.convert('RGB').save(sys.argv[1])
