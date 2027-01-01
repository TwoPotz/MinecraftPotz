"""Un tema en bucle por jefe, sintetizado: percusión, bajo en ostinato, cuerdas o coro, metales y una melodía propia. El color del jefe
decide escala e instrumentos; el peligro, el tempo y la densidad. La cola de cada nota da la vuelta al principio: el bucle no se oye."""
import json, os, subprocess, sys, zlib, colorsys
from concurrent.futures import ProcessPoolExecutor
import numpy as np
SR = 32000; OUT = os.path.join(os.path.dirname(__file__), '../src/client/resources/assets/potz/'); TAU = 2 * np.pi
SCALES = dict(phry=[0, 1, 3, 5, 7, 8, 10], harm=[0, 2, 3, 5, 7, 8, 11], aeol=[0, 2, 3, 5, 7, 8, 10], dori=[0, 2, 3, 5, 7, 9, 10], hija=[0, 1, 4, 5, 7, 8, 10], lyd=[0, 2, 4, 6, 7, 9, 11])
PROG = [[0, 5, 3, 4], [0, 0, 5, 6], [0, 3, 0, 4], [0, 6, 5, 4], [0, 2, 5, 4], [0, 5, 6, 0]]
f = lambda m: 440 * 2 ** ((m - 69) / 12)
def env(n, a, r, hold=1.):
    t = np.arange(n) / SR; e = np.minimum(1, t / a); k = int(n * hold); e[k:] *= np.exp(-(t[k:] - t[min(k, n - 1)]) / r); return e
def low(x, c):
    """Paso bajo suave, por FFT."""
    X = np.fft.rfft(x); w = np.fft.rfftfreq(len(x), 1 / SR); return np.fft.irfft(X / (1 + (w / c) ** 4), len(x))
def saw(m, n, det=(0,)): t = np.arange(n) / SR; return sum(2 * ((t * f(m + d) + i * .37) % 1) - 1 for i, d in enumerate(det)) / len(det)
def strings(m, n, r): return low(saw(m, n, (-.07, 0, .08)), 1500) * env(n, .12, .35, .75) * .8
def choir(m, n, r):
    t = np.arange(n) / SR; v = TAU * f(m) * t + .22 * np.sin(TAU * 5.1 * t); return sum(a * np.sin(k * v + k) for k, a in ((1, .8), (2, .5), (3, .35), (4, .12), (5, .1))) * env(n, .2, .4, .7) * .5
def brass(m, n, r): t = np.arange(n) / SR; x = saw(m, n, (-.05, .05)); return (low(x, 900) + low(x, 2600) * np.exp(-t * 5)) * env(n, .03, .22, .6) * .7
def bell(m, n, r): t = np.arange(n) / SR; w = TAU * f(m) * t; return np.sin(w + 2.2 * np.exp(-t * 4) * np.sin(3.5 * w)) * np.exp(-t * 2.6) * .6
def pluck(m, n, r): t = np.arange(n) / SR; w = TAU * f(m) * t; return sum(np.sin(k * w) / k ** 1.3 * np.exp(-t * (2.4 + 1.6 * k)) for k in range(1, 8)) * .75
def drum(r, hz=62, n=int(.6 * SR)): t = np.arange(n) / SR; return np.sin(TAU * (hz * t + 38 * (1 - np.exp(-t * 22)) / 22)) * np.exp(-t * 7) + low(r.normal(size=n), 900) * np.exp(-t * 40) * .8
def tick(r, n=int(.12 * SR)): t = np.arange(n) / SR; x = r.normal(size=n); return (x - low(x, 5000)) * np.exp(-t * 55) * .35
def theme(a):
    id, color, danger = a; r = np.random.default_rng(zlib.crc32(id.encode())); h, l, s = colorsys.rgb_to_hls(*(int(color[i:i + 2], 16) / 255 for i in (0, 2, 4)))
    warm, cold, green = h < .12 or h > .93, .45 < h < .68, .18 < h < .45; grey = s < .25
    sc = SCALES[r.choice(['phry', 'hija', 'harm'] if warm else ['aeol', 'lyd', 'dori'] if cold else ['dori', 'phry', 'aeol'] if green else ['harm', 'aeol', 'hija'])]
    pad, lead = (strings, brass) if warm else (choir, bell) if cold else (strings, pluck) if green else (choir, strings if grey else brass)
    if r.random() < .3: lead = (bell, pluck, brass, strings)[int(r.integers(4))]
    bpm = 88 + danger * 5 + int(r.integers(0, 14)); three = r.random() < .22; beats = 3 if three else 4; six = 60 / bpm / 4; bars = 12; total = int(bars * beats * 4 * six * SR); mix = np.zeros(total); root = 33 + int(r.integers(0, 9)); prog = PROG[int(r.integers(len(PROG)))]; deg = lambda d, o=0: root + 12 * (d // 7 + o) + sc[d % 7]
    def put(x, at, v): i = int(at * six * SR); j = (np.arange(len(x)) + i) % total; np.add.at(mix, j, x * v)
    N = lambda k: int(k * six * SR); step = beats * 4; ost = [0, 0, 4, 0, 2, 0, 4, 7, 0, 0, 5, 4, 2, 4, 1, 2]; r.shuffle(ost[1:]); on = [i == 0 or r.random() < .45 + .035 * danger for i in range(step)]; kick = [i % (step // (2 if three is False else 1)) == 0 or r.random() < .1 + .02 * danger for i in range(step)]
    motif = []; at = 0; d = int(r.choice([0, 2, 4, 7]))          # melodía: un motivo de dos compases que luego responde
    while at < step * 2: k = int(r.choice([2, 3, 4, 6, 8], p=[.2, .1, .35, .2, .15])); k = min(k, step * 2 - at); motif.append((at, k, d)); at += k; d = int(np.clip(d + r.choice([-2, -1, 1, 2, 3, -3]), -1, 9))
    D, T = drum(r), tick(r)
    for b in range(bars):
        c = prog[b % 4]; B = b * step; full = b >= 4
        for q, v in ((0, .16), (2, .13), (4, .13)): put(pad(deg(c + q, 2), N(step + 2), r), B, v * (1 if full else .8))
        put(low(saw(deg(c), N(step), (-.05, .06)), 260) * env(N(step), .05, .3, .8), B, .42)
        for i in range(step):
            if on[i]: put(low(saw(deg(c + ost[i % 16] % 5, 1), N(1.6), (-.04, .05)), 1300) * env(N(1.6), .006, .09, .35), B + i, .3)
            if kick[i]: put(D, B + i, .75 if i == 0 else .5)
            if full and (i % 4 == 2 or danger > 5 and i % 2 == 0): put(T, B + i, .5)
        if b % 4 == 3: [put(D, B + step - 4 + i, .3 + .1 * i) for i in range(4)]
    for g in (4, 6, 8, 10):
        for at, k, d in motif: put(lead(deg(d + (2 if g == 10 else 0) + (prog[(g + at // step) % 4] % 3 if g >= 8 else 0), 3 if lead in (bell, pluck) else 2), N(k + (6 if lead in (bell, pluck) else 1)), r), g * step + at, .34)
    wet = np.fft.rfft(mix); t = np.arange(SR * 2) / SR; ir = np.zeros(total); ir[:len(t)] = r.normal(size=len(t)) * np.exp(-t * 3.2) * (t > .012); ir /= np.sqrt((ir ** 2).sum()); mix = mix + .3 * np.fft.irfft(wet * np.fft.rfft(low(ir, 3500)), total)   # sala, circular
    mix = np.tanh(mix / np.abs(mix).max() * 1.5); mix *= .8 / np.abs(mix).max(); p = OUT + f'sounds/music/{id}.ogg'
    subprocess.run(['ffmpeg', '-y', '-v', 'error', '-f', 's16le', '-ar', str(SR), '-ac', '1', '-i', '-', '-c:a', 'libvorbis', '-q:a', '0', '-map_metadata', '-1', '-fflags', '+bitexact', '-flags:a', '+bitexact', p], input=(mix * 32767).astype('<i2').tobytes(), check=True)
    return id, bpm, round(total / SR, 1), os.path.getsize(p)
def main(bosses):
    os.makedirs(OUT + 'sounds/music', exist_ok=True)
    with ProcessPoolExecutor() as ex: res = list(ex.map(theme, bosses))
    json.dump({f'music.{b[0]}': dict(sounds=[dict(name=f'potz:music/{b[0]}', stream=True)]) for b in bosses}, open(OUT + 'sounds.json', 'w'), indent=1); return res
if __name__ == '__main__':
    src = json.load(open(os.path.dirname(os.path.abspath(__file__)) + '/../src/main/resources/potz/ruins.json')); src = src['ruins'] + src['myths']
    res = main([(o['boss'], '%06x' % o['color'], o['rank']) for o in src] + [('origin', 'fff0c8', 10)]); print(len(res), 'temas', sum(x[3] for x in res) // 1024, 'KB', res[:3])
