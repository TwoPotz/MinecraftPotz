"""Marcos de las placas de logro y de la barra de jefe (sprites de interfaz)."""
from PIL import Image, ImageDraw
W, H = 208, 44
# tipo: sombra, metal, luz, gema, fondo alto, fondo bajo
KIND = {'task': ('2c2434', '8d7fa8', 'e6dcff', '6fd8ff', '251e35', '15101f'), 'goal': ('3a2408', 'c98a2c', 'ffe9a0', '7ce38b', '33240f', '1a1108'), 'challenge': ('2e0618', 'c02c58', 'ffb0c4', 'ffd34a', '3a0f2a', '170613')}
def rgb(h, a=255): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,)
def mix(a, b, t): return tuple(round(x + (y - x) * t) for x, y in zip(a, b))
def gem(d, x, y, r, c, light, dark):
    for j in range(-r - 1, r + 2):
        for i in range(-r - 1, r + 2):
            m = abs(i) + abs(j)
            if m <= r + 1: d.point((x + i, y + j), dark if m == r + 1 else light if i + j < -r // 2 else mix(c, dark, .35) if i + j > r // 2 else c)
def corner(d, sx, sy, k, W, H, mid, light, dark):
    X = lambda v: v if sx > 0 else W - 1 - v
    Y = lambda v: v if sy > 0 else H - 1 - v
    for i in range(12): d.point((X(4 + i), Y(1)), light if i < 8 else mid); d.point((X(1), Y(4 + i)), light if i < 8 else mid)
    for i in range(6): d.point((X(6 + i), Y(6)), mid); d.point((X(6), Y(6 + i)), mid)
    d.point((X(12), Y(7)), mid); d.point((X(7), Y(12)), mid)
    if k == 'challenge':  # púas
        for i in range(4): d.point((X(i), Y(i)), light); d.point((X(i + 1), Y(i)), dark); d.point((X(i), Y(i + 1)), dark)
def frame(k):
    s, m, l, g, a, b = (rgb(c) for c in KIND[k]); im = Image.new('RGBA', (W, H)); d = ImageDraw.Draw(im)
    for y in range(3, H - 3): d.line((3, y, W - 4, y), mix(a, b, (y - 3) / (H - 7))[:3] + (238,))
    for x in range(6, W - 6, 4):  # trama tenue del fondo
        for y in range(6, H - 6, 4):
            if (x // 4 + y // 4) % 2: d.point((x, y), mix(a, m, .16))
    for i, c in enumerate((s, m, mix(m, s, .5), s)): d.rectangle((2 + i, 2 + i, W - 3 - i, H - 3 - i), outline=c)
    d.line((4, 3, W - 5, 3), l); d.line((3, 4, 3, H // 2), mix(m, l, .5))
    for sx in (1, -1):
        for sy in (1, -1): corner(d, sx, sy, k, W, H, m, l, s)
    d.rectangle((9, 9, 34, 34), fill=mix(b, (0, 0, 0, 255), .35), outline=s); d.rectangle((10, 10, 33, 33), outline=m); d.line((10, 10, 33, 10), l)
    for x in (W // 2,): gem(d, x, 3, 2, g, l, s); gem(d, x, H - 4, 2, g, l, s)
    if k != 'task':
        for y in (H // 2,): gem(d, 3, y, 2, g, l, s); gem(d, W - 4, y, 2, g, l, s)
    for x in range(44, W - 16): d.point((x, 19), mix(m, a, min(1, (x - 44) / (W - 70))))
    return im
def glow(k):
    """Solo el metal, casi blanco: se pinta a franjas para que el brillo recorra el marco."""
    f = frame(k); l = rgb(KIND[k][2]); im = Image.new('RGBA', (W, H)); p, q = f.load(), im.load()
    for y in range(H):
        for x in range(W):
            edge = min(x, y, W - 1 - x, H - 1 - y) <= 5 or 9 <= x <= 34 and 9 <= y <= 34 and min(x - 9, y - 9, 34 - x, 34 - y) <= 1
            if edge and p[x, y][3]: q[x, y] = mix(l, (255, 255, 255, 255), .5)[:3] + (min(255, 60 + sum(p[x, y][:3]) // 3),)
    return im
def boss():
    w, h = 206, 13; im = Image.new('RGBA', (w, h)); d = ImageDraw.Draw(im); s, m, l = rgb('17101c'), rgb('8a7448'), rgb('f0dca0')
    d.rectangle((10, 2, w - 11, 10), outline=s); d.rectangle((11, 3, w - 12, 9), outline=m); d.line((12, 3, w - 13, 3), l); d.rectangle((12, 4, w - 13, 8), fill=(0, 0, 0, 0))
    for x, f in ((6, 1), (w - 7, -1)): gem(d, x, 6, 5, rgb('5a2038'), m, s); gem(d, x, 6, 2, rgb('e04858'), rgb('ffc0b0'), l)
    return im
def build(P, base):
    for k in KIND: P(f'{base}{k}.png', frame(k)); P(f'{base}{k}_glow.png', glow(k))
    P(base + 'boss.png', boss())
if __name__ == '__main__':
    import sys; s = Image.new('RGBA', (W * 2 + 12, H * 3 + 40), (90, 120, 90, 255))
    for i, k in enumerate(KIND): s.alpha_composite(frame(k), (4, 4 + i * 48)); s.alpha_composite(glow(k), (W + 8, 4 + i * 48))
    s.alpha_composite(boss(), (4, 152)); s.resize((s.width * 3, s.height * 3), 0).save(sys.argv[1])
