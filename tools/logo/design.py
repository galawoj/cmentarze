"""Ikona aplikacji: Pomnik Powstańców Śląskich (Katowice) ze zniczem.

Kontur skrzydeł odrysowano ze zdjęcia pomnika (współrzędne w pikselach zdjęcia 625x591),
a następnie przeskalowano do pola ikony 108x108 (bezpieczne koło o promieniu 33 wokół środka).

    python design.py podglad.png   # podgląd + plik podglad.xml (do skopiowania jako ic_launcher_foreground.xml)
"""
import sys
import math
from vec import render, xml
from PIL import Image, ImageDraw

S = 0.105                 # skala: piksele zdjęcia -> jednostki ikony
CX, CY = 305, 305         # punkt zdjęcia trafiający w środek ikony (54, 54)


def T(p):
    return (54 + (p[0] - CX) * S, 54 + (p[1] - CY) * S)


def F(v):
    return ('%.2f' % v).rstrip('0').rstrip('.')


def poly(pts, photo=True):
    pts = [T(p) for p in pts] if photo else pts
    return 'M' + ' '.join(F(x) + ',' + F(y) for x, y in pts) + ' Z'


# --- Lewe skrzydło: wysokie, wąskie, czubek w lewym górnym rogu ---
LEFT = [
    (97, 73),                                   # czubek
    (140, 108), (185, 148), (230, 190), (272, 232),   # górna krawędź opadająca do środka
    (268, 262), (266, 300), (264, 345),         # styk ze skrzydłem prawym
    (257, 400), (252, 470), (250, 530), (249, 565),   # wewnętrzna krawędź „nogi”
    (138, 565),                                 # podstawa
    # zewnętrzna, poszarpana krawędź (od dołu do góry)
    (150, 535), (140, 505), (153, 480), (138, 455), (146, 425), (129, 395),
    (133, 365), (111, 336), (116, 310), (91, 286), (99, 262), (71, 241),
    (81, 216), (62, 204), (78, 180), (70, 152), (86, 126), (79, 101),
]
# --- Prawe skrzydło: szersze, niższe, z prawie poziomym górnym brzegiem ---
RIGHT = [
    (272, 232), (288, 198), (308, 180), (340, 172),   # „ramię” przy środku
    (400, 174), (470, 184), (530, 197), (558, 207),   # górny brzeg i czubek
    # prawa, poszarpana krawędź (z góry na dół)
    (549, 226), (553, 240), (540, 252), (545, 268), (522, 285), (526, 300),
    (498, 318), (502, 332), (470, 346), (458, 352), (463, 380), (451, 402),
    (463, 430), (448, 460), (459, 500), (451, 530), (464, 565),
    (293, 565),                                 # podstawa
    (289, 500), (291, 440), (283, 380), (275, 345),   # wewnętrzna krawędź „nogi”
]


def wedge(a, b, w):
    """Klin żłobienia: szeroki przy krawędzi a, zbiega się w punkcie b."""
    dx, dy = b[0] - a[0], b[1] - a[1]
    L = math.hypot(dx, dy)
    nx, ny = -dy / L * w, dx / L * w
    return [(a[0] + nx, a[1] + ny), b, (a[0] - nx, a[1] - ny)]


def lerp(a, b, t):
    return (a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t)


# Żłobienia lewego skrzydła: ukośne, od wcięć krawędzi zewnętrznej w stronę styku skrzydeł
LF = (262, 360)
LEFT_RIBS = [wedge(p, lerp(p, LF, k), 7) for p, k in (
    ((79, 101), 0.55), ((70, 152), 0.6), ((62, 204), 0.62), ((71, 241), 0.62),
    ((91, 286), 0.6), ((111, 336), 0.55), ((129, 395), 0.5), ((138, 455), 0.45),
    ((140, 108 + 0), 0.0),
) if k > 0]
# Żłobienia prawego skrzydła: poziome pasy u góry + promienie z jednego punktu
RF = (372, 305)
RIGHT_RIBS = [wedge(p, lerp(p, RF, k), 7) for p, k in (
    ((553, 222), 0.72), ((545, 252), 0.7), ((526, 285), 0.66), ((502, 318), 0.6),
    ((463, 380), 0.55), ((463, 430), 0.5), ((459, 500), 0.45),
)]
# poziome pasy „piór” wzdłuż górnego brzegu prawego skrzydła
for y in (198, 216):
    RIGHT_RIBS.append([(545, y - 3), (330, y + 6), (545, y + 4)])

GROUND = 565

# --- Znicz przed pomnikiem, pod szczeliną między skrzydłami ---
ZX = T((268, 0))[0]
ZB = T((0, GROUND))[1]          # dolna krawędź znicza = podstawa pomnika


def flame(cx, top, bot, w):
    h = bot - top
    pts = []
    for i in range(41):
        t = i / 40
        y = top + h * t
        r = w * math.sin(math.pi * min(1, t * 1.15) ** 0.9) * (0.35 + 0.65 * t ** 0.6)
        pts.append((cx + r, y))
    pts += [(2 * cx - x, y) for x, y in reversed(pts)]
    return poly(pts, photo=False)


def znicz_layers(k=0.78):
    cx, b = ZX, ZB

    def Z(pts):
        return [(cx + (x - cx) * k, b + (y - b) * k) for x, y in pts]

    body = Z([(cx - 4.4, b - 10.2), (cx + 4.4, b - 10.2), (cx + 5.2, b - 6), (cx + 4.4, b - 2.2),
              (cx - 4.4, b - 2.2), (cx - 5.2, b - 6)])
    lid = Z([(cx - 4.9, b - 10.2), (cx + 4.9, b - 10.2), (cx + 3.9, b - 12.6), (cx - 3.9, b - 12.6)])
    foot = Z([(cx - 5.4, b - 2.2), (cx + 5.4, b - 2.2), (cx + 5.4, b), (cx - 5.4, b)])
    shine = Z([(cx - 3.1, b - 9), (cx - 2.1, b - 9), (cx - 2.4, b - 3.4), (cx - 3.4, b - 3.4)])
    # cienki obrys w kolorze tła oddzielający znicz od złotych skrzydeł
    o = 0.9
    halo_body = Z([(cx - 5.4 - o, b + o), (cx + 5.4 + o, b + o), (cx + 5.4 + o, b - 6),
                   (cx + 4.9 + o, b - 12.6 - o), (cx - 4.9 - o, b - 12.6 - o), (cx - 5.4 - o, b - 6)])
    fl = lambda top, bot, w: flame(cx, b - (b - top) * k, b - (b - bot) * k, w * k)
    return [
        dict(name='obrys znicza', fill=BG, d=poly(halo_body, False)),
        dict(name='obrys płomienia', fill=BG, d=fl(b - 26.6, b - 12, 4.6)),
        dict(name='płomień', fill='#F2A443', d=fl(b - 25, b - 13.2, 3.4)),
        dict(name='jądro płomienia', fill='#FFF3D2', d=fl(b - 20.5, b - 13.6, 1.7)),
        dict(name='pokrywka znicza', fill=GOLD, d=poly(lid, False)),
        dict(name='szkło znicza', fill='#B3313B', d=poly(body, False)),
        dict(name='refleks', fill='#D65A62', d=poly(shine, False)),
        dict(name='stopka znicza', fill=GOLD_D, d=poly(foot, False)),
    ]


BG = '#18202F'
GOLD = '#D9B877'
GOLD_L = '#C9A464'      # lewe skrzydło nieco ciemniejsze – w cieniu, jak na zdjęciu
GOLD_D = '#7E6440'


def layers():
    ribs = ' '.join(poly(w) for w in LEFT_RIBS + RIGHT_RIBS)
    base = [(118, GROUND), (488, GROUND), (480, GROUND + 9), (126, GROUND + 9)]
    return [
        dict(name='lewe skrzydło', fill=GOLD_L, d=poly(LEFT)),
        dict(name='prawe skrzydło', fill=GOLD, d=poly(RIGHT)),
        dict(name='żłobienia skrzydeł', fill=GOLD_D, d=ribs),
        dict(name='cokół', fill=GOLD_D, d=poly(base)),
    ] + znicz_layers()


def sheet(L, out, photo=None):
    big = render(L, size=540, bg=BG)
    d = ImageDraw.Draw(big)
    s = 540 / 108
    for r, c in ((36, (255, 0, 0, 255)), (33, (0, 255, 0, 255))):
        d.ellipse([(54 - r) * s, (54 - r) * s, (54 + r) * s, (54 + r) * s], outline=c)
    W = 540 + 20 + 216 + 20 + 96 + 20 + 48 + 20 + (560 if photo else 0)
    sh = Image.new('RGBA', (W, 540), (235, 235, 235, 255))
    x = 0
    if photo:
        ph = Image.open(photo).convert('RGBA')
        ph.thumbnail((540, 540))
        sh.paste(ph, (0, (540 - ph.height) // 2))
        x = 560
    sh.paste(big, (x, 0))
    x += 560
    for sz in (216, 96, 48):
        c = int(round(sz * 108 / 72))
        im = render(L, size=c, bg=BG)
        off = (c - sz) // 2
        im = im.crop((off, off, off + sz, off + sz))
        m = Image.new('L', (sz, sz), 0)
        ImageDraw.Draw(m).rounded_rectangle([0, 0, sz - 1, sz - 1], radius=sz * 0.3, fill=255)
        sh.paste(im, (x, 0), m)
        m2 = Image.new('L', (sz, sz), 0)
        ImageDraw.Draw(m2).ellipse([0, 0, sz - 1, sz - 1], fill=255)
        sh.paste(im, (x, sz + 20), m2)
        x += sz + 20
    sh.save(out)


if __name__ == '__main__':
    L = layers()
    sheet(L, sys.argv[1], sys.argv[2] if len(sys.argv) > 2 else None)
    open(sys.argv[1].rsplit('.', 1)[0] + '.xml', 'w', encoding='utf-8').write(xml(L))
