"""Adornos (trims) de armadura y de arma: patrones, relieves luminosos, paletas y plantillas."""
import math, item_art as art
from PIL import Image
# id, es, en, color de la plantilla, efecto por pieza (es, en)
ARMOR = [
 ('labyrinth', 'Laberinto', 'Labyrinth', 'd8b060', '+1 de armadura por pieza', '+1 armor per piece'),
 ('constellation', 'Constelación', 'Constellation', '90a8ff', '+4% de poder de habilidades por pieza', '+4% ability power per piece'),
 ('scales', 'Escamas', 'Scales', '60d080', '+1 de dureza por pieza', '+1 toughness per piece'),
 ('tempest', 'Tempestad', 'Tempest', '7fe0ff', '+3% de velocidad por pieza', '+3% speed per piece'),
 ('runes', 'Runas', 'Runes', 'c070ff', 'Habilidades un 4% más rápidas por pieza', 'Abilities 4% faster per piece'),
 ('thorns', 'Zarzas', 'Thorns', 'ff5070', 'Devuelve 1,5 de daño por pieza', 'Returns 1.5 damage per piece'),
 ('sunburst', 'Solar', 'Sunburst', 'ffc040', '+3% de daño por pieza', '+3% damage per piece'),
 ('abyss', 'Abismo', 'Abyss', '9050e0', '+1,5 de vida por pieza', '+1.5 health per piece'),
 ('gears', 'Engranajes', 'Gears', 'd89050', '+4% de velocidad de ataque por pieza', '+4% attack speed per piece'),
 ('laurel', 'Laurel', 'Laurel', '80e060', 'Cura lentamente; más con cada pieza', 'Heals slowly; more with each piece')]
WEAPON = [
 ('fang', 'Colmillo', 'Fang', 'ff4050', 'Los golpes hacen sangrar', 'Blows cause bleeding'),
 ('flame', 'Llama', 'Flame', 'ff8a20', 'Los golpes prenden y queman más', 'Blows ignite and burn harder'),
 ('rime', 'Escarcha', 'Rime', 'a8ecff', 'Los golpes congelan y ralentizan', 'Blows freeze and slow'),
 ('arc', 'Arco Voltaico', 'Arc', '7fe0ff', 'La descarga salta a tres enemigos', 'Lightning jumps to three foes'),
 ('siphon', 'Sifón', 'Siphon', 'e03070', 'Recuperas parte del daño', 'You recover part of the damage'),
 ('gravity', 'Gravedad', 'Gravity', '9050ff', 'Atrae a los enemigos cercanos al golpeado', 'Pulls nearby foes to the target'),
 ('echo', 'Eco', 'Echo', '30e0d0', 'El golpe se repite medio segundo después', 'The blow repeats half a second later'),
 ('arcane', 'Arcano', 'Arcane', 'd8a0ff', 'Habilidad más fuerte y más rápida', 'Stronger, faster ability')]
KEY = ['####', '#...', '#.##', '###.']; SC = ['#..#', '#..#', '.##.']; EYE = ['.##.', '#oo#', '.##.', '....']
def H(a, b, c=0): return ((a * 73856093) ^ (b * 19349663) ^ (c * 83492791)) >> 3 & 1023
def pat(k, x, y, w, h):
    """Brillo 0-3 del patrón en una cara de w x h (0 = nada)."""
    dx = x - (w - 1) / 2; ax = abs(dx)
    if k == 'labyrinth': return (3 if y % 6 == 0 else 2) if y % 6 < 4 and KEY[y % 6][x % 4] == '#' else 0
    if k == 'constellation': v = (x * 3 + y * 5) % 13; return 3 if v == 0 else 1 if v in (3, 10, 5, 8) else 0
    if k == 'scales': return 2 + (y % 3 == 2) if SC[y % 3][(x + 2 * (y // 3 % 2)) % 4] == '#' else 0
    if k == 'tempest': return 3 if x % 4 == abs(y % 6 - 3) else 1 if (x + 1) % 4 == abs(y % 6 - 3) and y % 2 else 0
    if k == 'runes': cx, cy = x // 4, y // 4; return 3 if x % 4 < 3 and y % 4 < 3 and (x % 4 == 1 and H(cx, cy) & 1 or H(cx * 5 + x % 4, cy * 7 + y % 4, 3) % 5 < 2) else 0
    if k == 'thorns': v = 1 + (y // 2) % 2; return 2 if x % 4 == v else 3 if y % 3 == 0 and x % 4 == (v + 1) % 4 else 0
    if k == 'sunburst': dy = y - min(3, h / 3); r = math.hypot(dx, dy); return 3 if r < 1.6 else 2 if r > 2.4 and round(math.atan2(dy, dx) * 6 / math.pi) % 2 == 0 else 0
    if k == 'abyss': c = EYE[y % 4][(x + 2 * (y // 4 % 2)) % 4]; return {'#': 2, 'o': 3, '.': 0}[c]
    if k == 'gears': X, Y = x % 6 - 2.5, y % 6 - 2.5; r = math.hypot(X, Y); return 2 if 1.4 < r < 2.6 else 3 if r >= 2.6 and abs(abs(X) - abs(Y)) > 1.9 else 0
    if k == 'laurel': return 1 if ax <= .5 else 3 if ax < 4 and int(ax) == (y % 4) else 0
SHADE = {1: 96, 2: 160, 3: 224}
def entity(k, legs):
    layer = art.armor_layer('bone', 'b8ab84', 'b6ff4a', legs); im = Image.new('L', (64, 32), 0); al = Image.new('L', (64, 32), 0)
    for u, v, w, h, d in ([(16, 16, 8, 12, 4), (0, 16, 4, 12, 4)] if legs else [(0, 0, 8, 8, 8), (16, 16, 8, 12, 4), (40, 16, 4, 12, 4), (0, 16, 4, 12, 4)]):
        for fx, fy, fw, fh in ((d, 0, w, d), (0, d, d, h), (d, d, w, h), (d + w, d, d, h), (2 * d + w, d, w, h)):
            for y in range(fh):
                for x in range(fw):
                    p = (u + fx + x, v + fy + y); s = pat(k, x, y, fw, fh)
                    if s and layer.getpixel(p)[3]: im.putpixel(p, SHADE[s]); al.putpixel(p, 255)
    return Image.merge('RGBA', (im, im, im, al))
def palette(c):
    r, g, b = (int(c[i:i + 2], 16) for i in (0, 2, 4)); im = Image.new('RGB', (8, 1))
    for i in range(8):
        f = 1.25 - i * .15; hi = max(0, .45 - i * .2); im.putpixel((i, 0), tuple(min(255, int(v * f + (255 - v) * hi)) for v in (r, g, b)))
    return im
# ------------------------------------------------ relieve de las armas
def wpat(k, a, u, edge, inner):
    """a = avance hacia la punta, u = distancia firmada al eje; edge/inner = posición en la silueta."""
    if k == 'fang': return 3 if edge and a % 6 < 3 else 2 if inner and u == 0 and a % 6 in (3, 4) else 0
    if k == 'flame': v = 1.6 * math.sin(a * .55); return 0 if not inner else 3 if abs(u - v) < .8 else 2 if abs(u + v) < .6 and a % 3 else 0
    if k == 'rime': return 0 if not inner else 3 if a % 8 in (0, 1) else 2 if u == 0 or abs(u) == a % 8 - 1 and a % 8 < 5 else 0
    if k == 'arc': return 0 if not inner else 3 if u == abs(a % 8 - 4) - 2 else 0
    if k == 'siphon': v = 2 * math.sin(a * .8); return 0 if not inner else 3 if abs(u - v) < .7 else 2 if abs(u + v) < .7 else 0
    if k == 'gravity': return 0 if not inner else 3 if a % 9 in (3, 4, 5) and abs(u) <= 1 and not (a % 9 == 4 and u == 0) else 1 if u == 0 and a % 9 in (0, 8) else 0
    if k == 'echo': return 0 if not (inner or edge) else {0: 3, 3: 2, 5: 1}.get((a + abs(u)) % 10, 0)
    if k == 'arcane': return 3 if inner and abs(u) <= 1 and a % 5 < 4 and (H(a // 5, a % 5, u + 5) % 5 < 3) else 0
def relief(sil, k):
    """Cajas luminosas que sobresalen del arma siguiendo su silueta (imagen RGBA cuadrada)."""
    n = sil.width; s = 16 / n; on = lambda x, y: 0 <= x < n and 0 <= y < n and sil.getpixel((x, y))[3] > 100
    S = {(x, y) for x in range(n) for y in range(n) if on(x, y)}; inn = {(x, y) for x, y in S if all((x + i, y + j) in S for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)))}; lo = min(x + n - 1 - y for x, y in S); hi = max(x + n - 1 - y for x, y in S)
    for cut, loose in ((.36, 0), (.2, 0), (0, 1)):
        M = {}
        for x, y in S:
            a = x + n - 1 - y
            if a < lo + (hi - lo) * cut: continue
            v = wpat(k, a // 2 if n > 16 else a, round((x + y - n + 1) / 2), (x, y) not in inn, loose or (x, y) in inn)
            if v: M[x, y] = v
        if len(M) >= (14 if n > 16 else 6): break
    E = []
    for y in range(n):
        x = 0
        while x < n:
            v = M.get((x, y)); e = x + 1
            if not v: x = e; continue
            while M.get((e, y)) == v: e += 1
            uv = [(3 - v) * 4 + 1, 1, (3 - v) * 4 + 2, 2]; f = {'uv': uv, 'texture': '#0', 'tintindex': 0}
            E.append({'from': [x * s, 16 - (y + 1) * s, 7.3], 'to': [e * s, 16 - y * s, 8.7], 'light_emission': 11, 'faces': {q: f for q in ('north', 'south', 'east', 'west', 'up', 'down')}}); x = e
    return {'parent': 'potz:item/trim_base', 'elements': E}
def band(k):
    """Cenefa en relieve alrededor de un yelmo 3D."""
    E = []; A = [(0, 14)]
    for s in range(14):
        for r in range(4):
            v = pat(k, s, r, 14, 4)
            if not v: continue
            uv = [(3 - v) * 4 + 1, 1, (3 - v) * 4 + 2, 2]; F = {q: {'uv': uv, 'texture': '#0', 'tintindex': 0} for q in ('north', 'south', 'east', 'west', 'up', 'down')}; y0 = 14 - (r + 1) * .75; y1 = y0 + .75; a = s + 1
            for f, t in (((a, y0, .1), (a + 1, y1, .5)), ((a, y0, 15.3), (a + 1, y1, 15.7)), ((.1, y0, a), (.7, y1, a + 1)), ((15.3, y0, a), (15.9, y1, a + 1))): E.append({'from': list(f), 'to': list(t), 'light_emission': 8, 'faces': F})
    return {'textures': {'0': 'potz:item/trim_shade', 'particle': 'potz:item/trim_shade'}, 'elements': E}
def shade():
    im = Image.new('RGBA', (16, 16), (255, 255, 255, 255))
    for x in range(16):
        for y in range(16): v = (255, 205, 150, 255)[x // 4]; im.putpixel((x, y), (v, v, v, 255))
    return im
def piece_mask(imgs):
    n = imgs[0].width; im = Image.new('RGBA', (n, n), (0, 0, 0, 0)); on = lambda x, y: 0 <= x < n and 0 <= y < n and all(i.getpixel((x, y))[3] > 100 for i in imgs); m = max(1, n // 16)
    for y in range(n):
        for x in range(n):
            if all(on(x + i, y + j) for i, j in ((0, 0), (m, 0), (-m, 0), (0, m), (0, -m))) and int(abs(x - (n - 1) / 2) + y) // m % 5 == 0: im.putpixel((x, y), (255, 255, 255, 255))
    return im
def template(k, c, weapon):
    """Plantilla: losa de piedra (armadura) o punta de lanza (arma) con el patrón encendido."""
    im = Image.new('RGBA', (32, 32), (0, 0, 0, 0)); R = art.ramp('4a4658' if weapon else '6a6470'); G = art.ramp(c)
    ins = (lambda x, y: abs(x - 15.5) <= min(9.5, (y - 1) * .75) and 2 <= y <= 24 or abs(x - 15.5) < 4 and y <= 30 and y > 24) if weapon else (lambda x, y: 3 <= x <= 28 and 2 <= y <= 29 and not (x in (3, 28) and y in (2, 29)) and H(x, y) % 19 != 0 or 5 <= x <= 26 and 4 <= y <= 27)
    for y in range(32):
        for x in range(32):
            if not ins(x, y): continue
            e = not ins(x - 1, y) or not ins(x, y - 1); d = not ins(x + 1, y) or not ins(x, y + 1); col = R[-1] if e and not d else R[0] if d else R[len(R) // 2 - (H(x // 2, y // 2, 9) % 5 == 0)]
            if weapon: v = wpat(k, 31 - y, round((x - 15.5) / 1.6), False, 5 < y < 24 and ins(x - 2, y) and ins(x + 2, y)) or (wpat(k, 31 - y, 0, True, False) if 5 < y < 24 and (not ins(x - 2, y) or not ins(x + 2, y)) else 0)
            else: v = pat(k, (x - 8) // 2, (y - 6) // 2, 8, 10) if 8 <= x < 24 and 6 <= y < 26 else 0
            if v: col = G[min(len(G) - 1, len(G) - 4 + v)]
            im.putpixel((x, y), tuple(col[:3]) + (255,))
    return im
SW = ['.............###', '............####', '...........#####', '..........#####.', '.........#####..', '........#####...', '..##...#####....', '..###.#####.....', '...#######......', '...######.......', '....####........', '...######.......', '..###.####......', '####....##......', '###.............', '###.............']
AX = ['................', '.........##.....', '........####....', '.......#####....', '......#######...', '......#######...', '.......#######..', '........######..', '.......###.##...', '......###.......', '.....###........', '....###.........', '...###..........', '..###...........', '..##............', '................']
VANILLA = [f'{m}_{k}' for m in ('wooden', 'stone', 'copper', 'iron', 'golden', 'diamond', 'netherite') for k in ('sword', 'axe')]
def silhouette(rows):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c == '#': im.putpixel((x, y), (255, 255, 255, 255))
    return im
