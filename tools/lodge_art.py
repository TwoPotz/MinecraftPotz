"""Cielo del Refugio del cazador: estrellas, nebulosa, destellos, sello y horizonte. Lo llama generate.py."""
import math
import numpy as np
from PIL import Image, ImageDraw, ImageFilter
def _img(v, a=None):
    """Brillo en blanco y negro para mezcla aditiva."""
    v = (np.clip(v, 0, 1) * 255).astype('uint8'); return Image.fromarray(np.dstack([v, v, v, v if a is None else a]), 'RGBA')
def _grid(n): q = (np.arange(n) + .5) / n * 2 - 1; return np.meshgrid(q, q)
def _noise(n, seed):
    """Ruido fractal que casa por los bordes."""
    r = np.random.default_rng(seed); out = np.zeros((n, n)); amp = 1
    for f in (3, 6, 12, 24, 48):
        g = r.random((f, f)); q = np.arange(n) * f / n; i = q.astype(int); t = q - i; t = t * t * (3 - 2 * t); j = (i + 1) % f
        a = g[np.ix_(i, i)] * (1 - t)[None] + g[np.ix_(i, j)] * t[None]; b = g[np.ix_(j, i)] * (1 - t)[None] + g[np.ix_(j, j)] * t[None]; out += amp * (a * (1 - t)[:, None] + b * t[:, None]); amp *= .55
    return (out - out.min()) / (out.max() - out.min())
def at2(a, c, k): return c + math.cos(a) * k, c + math.sin(a) * k
def build(P, J, base):
    meta = {'texture': {'blur': True, 'clamp': False}}
    def put(name, im): P(base + name + '.png', im); J(base + name + '.png.mcmeta', meta)
    X, Y = _grid(64); R = np.hypot(X, Y); put('glow', _img(np.clip(1 - R, 0, 1) ** 2.2))
    X, Y = _grid(128); R = np.hypot(X, Y); ray = lambda u, v: np.clip(1 - np.abs(u), 0, 1) ** 2.4 * np.exp(-(v * 34) ** 2); d = math.sqrt(.5)
    put('flare', _img(ray(X, Y) + ray(Y, X) + .45 * ray((X + Y) * d * 2, (X - Y) * d) + .45 * ray((X - Y) * d * 2, (X + Y) * d) + np.exp(-(R * 11) ** 2) + .35 * np.clip(1 - R, 0, 1) ** 4))
    put('nebula', _img(np.clip((_noise(256, 7) - .3) * 1.5, 0, 1) ** 1.5 * (.35 + .65 * _noise(256, 19))))
    r = np.random.default_rng(3); v = np.zeros((256, 256)); q = np.arange(256)
    for i in range(210):
        x, y = r.random(2) * 256; s = .55 + r.random() ** 5 * 1.1; dx = np.abs(q - x); dy = np.abs(q - y); dx = np.minimum(dx, 256 - dx); dy = np.minimum(dy, 256 - dy); v += (.25 + .75 * r.random() ** 2) * np.exp(-(dx[None] ** 2 + dy[:, None] ** 2) / (s * s))
    put('stars', _img(v * 1.8))
    # sello: aros, marcas y ocho puntas entrelazadas
    n = 1024; im = Image.new('L', (n, n)); D = ImageDraw.Draw(im); c = n / 2; at = lambda a, k: (c + math.cos(a) * k, c + math.sin(a) * k); circ = lambda k, w, ink=255: D.ellipse((c - k, c - k, c + k, c + k), outline=ink, width=w)
    circ(500, 7); circ(478, 3, 170); circ(396, 5); circ(300, 3, 190)
    for i in range(72): a = i * math.tau / 72; D.line((*at(a, 484 if i % 6 else 470), *at(a, 498)), fill=200, width=4)
    for s in (0, 1): p = [at(math.tau * (i * 3 + s * .0) / 8 - math.pi / 2, 394) for i in range(9)]; D.line(p, fill=210, width=5, joint='curve')
    for i in range(24):
        a = i * math.tau / 24 + math.tau / 48; u = lambda k, o: at(a + o, k); r_ = np.random.default_rng(100 + i); pts = [u(414 + 46 * r_.random(), (r_.random() - .5) * .11) for _ in range(3)]; D.line((*u(412, 0), *u(464, 0)), fill=235, width=6); [D.line((*u(420 + 30 * j / 2, 0), *q_), fill=235, width=6) for j, q_ in enumerate(pts[:2 + i % 2])]
    for i in range(4): a = i * math.pi / 2; D.polygon([at(a, 511), at(a + .035, 488), at(a, 462), at(a - .035, 488)], fill=255)
    s = im.resize((128, 128), Image.LANCZOS); put('mark', _img(np.asarray(s) / 255. * 1.5))
    im = im.resize((512, 512), Image.LANCZOS); v = np.asarray(im) / 255.; put('seal', _img(v + .35 * np.asarray(im.filter(ImageFilter.GaussianBlur(5))) / 255.))
    # estrella de dificultad: llena con dos caras por punta, y su hueco
    n = 512; c = n / 2; tip = [at2(math.tau * i / 10 - math.pi / 2, c, 236 if i % 2 == 0 else 100) for i in range(10)]
    im = Image.new('RGBA', (n, n)); D = ImageDraw.Draw(im); D.polygon(tip, fill=(20, 12, 24, 255)); inn = [at2(math.tau * i / 10 - math.pi / 2, c, 206 if i % 2 == 0 else 86) for i in range(10)]
    for i in range(10): D.polygon([(c, c), inn[i], inn[(i + 1) % 10]], fill=((255,) * 3 if i % 2 else (196,) * 3) + (255,))
    put('star', im.resize((64, 64), Image.LANCZOS)); im = Image.new('RGBA', (n, n)); D = ImageDraw.Draw(im); D.polygon(tip, fill=(255, 255, 255, 255)); D.polygon(inn, fill=(40, 34, 50, 255)); put('star_rim', im.resize((64, 64), Image.LANCZOS))
    # marcas del bestiario: vencido y visto
    def disc(ink): im = Image.new('RGBA', (n, n)); D = ImageDraw.Draw(im); D.ellipse((16, 16, 496, 496), fill=(14, 10, 20, 255)); D.ellipse((56, 56, 456, 456), fill=ink); return im, D
    im, D = disc((46, 168, 74, 255)); D.line([(150, 262), (228, 342), (368, 172)], fill=(255, 255, 255, 255), width=66, joint='curve'); [D.ellipse((x - 33, y - 33, x + 33, y + 33), fill=(255, 255, 255, 255)) for x, y in ((150, 262), (368, 172))]; put('done', im.resize((64, 64), Image.LANCZOS))
    im, D = disc((44, 118, 200, 255)); D.polygon([(96 + i * 10, 256 - math.sin(i / 32 * math.pi) * 116) for i in range(33)] + [(416 - i * 10, 256 + math.sin(i / 32 * math.pi) * 116) for i in range(33)], fill=(255, 255, 255, 255)); D.ellipse((192, 192, 320, 320), fill=(16, 30, 60, 255)); put('seen', im.resize((64, 64), Image.LANCZOS))
    # horizonte: montañas con ruinas
    def ridge(seed, h, ruins):
        r = np.random.default_rng(seed); w = 1024; x = np.arange(w); y = np.zeros(w)
        for f, a in ((2, .5), (5, .32), (11, .2), (23, .1), (53, .05)): p = r.random() * f; q = (x / w * f + p) % 1; y += a * (1 - 2 * np.abs(q - .5)) * (.6 + .8 * r.random())
        y = (y - y.min()) / (y.max() - y.min()); im = Image.new('L', (w, 256)); D = ImageDraw.Draw(im); top = 250 - y * h; D.polygon([(0, 256), *zip(x.tolist(), top.tolist()), (w, 256)], fill=255)
        for i in range(ruins):
            p = int((i + .2 + r.random() * .6) * w / ruins); b = top[max(0, min(w - 1, p))] + 8; k = 16 + r.random() * 26; kind = i % 3
            if kind == 0: [D.rectangle((p + j * 11, b - k * (1 if j % 3 else .6), p + j * 11 + 4, b + 30), fill=255) for j in range(5)]; D.rectangle((p + 9, b - k - 4, p + 40, b - k), fill=255)
            elif kind == 1: D.rectangle((p, b - k * 1.8, p + 15, b + 40), fill=255); [D.rectangle((p - 2 + j * 7, b - k * 1.8 - 5, p + 2 + j * 7, b - k * 1.8), fill=255) for j in range(3)]
            else: D.rectangle((p, b - k, p + 6, b + 40), fill=255); D.rectangle((p + 26, b - k, p + 32, b + 40), fill=255); D.arc((p, b - k - 16, p + 32, b - k + 16), 180, 300, fill=255, width=6)
        a = np.asarray(im.resize((512, 128), Image.LANCZOS)); g = np.linspace(.55, 1, 128)[:, None] * np.ones((1, 512)); return Image.fromarray(np.dstack([(g * 255).astype('uint8')] * 3 + [a]), 'RGBA')
    put('far', ridge(5, 150, 0)); put('near', ridge(12, 90, 7))
