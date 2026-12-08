"""Zdjęcia grobów: kadrowanie i eksport do aplikacji.

Oryginały wybranych zdjęć leżą w folderze  zdjecia/  (pełna rozdzielczość, nazwa = slug + .jpg).
Skrypt kadruje każde zdjęcie do proporcji 4:3 tak, żeby płyta z imieniem, nazwiskiem i datami
była w środku kadru (aplikacja przycina zdjęcia od środka), zmniejsza je (dłuższy bok 1280 px)
i zapisuje jako WebP w  app/src/main/assets/photos/.

Użycie:
    python tools/process_photos.py            # eksport do aplikacji
    python tools/process_photos.py --review   # dodatkowo arkusz podglądu kadrów (tools/podglad_kadrow.jpg)

Nowe zdjęcie: zapisz oryginał jako zdjecia/<slug>.jpg, dopisz go poniżej i do graves.json.
Schemat: każdy grób ma dwa zdjęcia – główne to ZBLIŻENIE na napis (widać je w małych okienkach
na liście i na mapie), drugie (<slug>_calosc) to widok Z DALEKA na cały grób z płytą (tylko w galerii).

Kadr: (cx, cy, w) – środek kadru i jego szerokość jako ułamek szerokości zdjęcia (0–1),
po obróceniu wg EXIF. None = całe zdjęcie przycięte do 4:3 od środka.
'caly' = zdjęcie bez przycinania (np. cały grób z daleka w pionie).
"""
import os
import sys
from PIL import Image, ImageOps, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, 'zdjecia')
OUT = os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'photos')
ASPECT = 4 / 3
GALLERY = 4 / 3.4   # kształt galerii na ekranie grobu – dla zdjęć „z daleka”, żeby zmieścił się cały grób

# slug: (kadr, nazwa oryginalnego pliku z aparatu – dla porządku)
PHOTOS = {
    # --- Sienkiewicza ---
    'grob_gorecki':            ((0.48, 0.64, 0.78), 'DSCF0691.JPG'),
    'grob_gorecki_tablica':    (None,               'DSCF0684.JPG'),
    'grob_ligon':              ((0.52, 0.31, 0.62), 'DSCF0698.JPG'),
    'grob_bozek':              ((0.50, 0.30, 1.00), 'DSCF0701.JPG'),
    'grob_szklarski':          ((0.55, 0.50, 0.92), 'DSCF0709.JPG'),
    'grob_szklarski_napis':    (None,               'DSCF0706.JPG'),
    'grob_kilar':              ('caly',             'brief_kilar.jpg (zdjęcie z Briefu)'),
    'grob_kilar_napis':        (None,               'DSCF0714.JPG'),
    'grob_steller':            ((0.55, 0.80, 1.00), 'DSCF0746.JPG'),
    'grob_steller_napis':      (None,               'DSCF0749.JPG'),
    'grob_polanski':           ((0.52, 0.52, 0.88), 'DSCF0750.JPG'),
    'grob_biskupi_zganiacz':   ((0.50, 0.40, 1.00), 'DSCF0675.JPG'),
    'grob_biskupi_kurpas':     ((0.50, 0.70, 1.00), 'DSCF0679.JPG'),
    'grob_kutz':               ((0.50, 0.38, 1.00), 'DSCF0722.JPG'),
    'grob_kawalec':            ((0.33, 0.43, 0.70), 'Kawalec_new.JPG'),          # zbliżenie na napis
    'grob_kawalec_calosc':     ((0.50, 0.59, 1.00, GALLERY), 'Kawalec_new.JPG'), # cały grób z płytą
    'grob_cybulski':           ((0.50, 0.56, 1.00), 'DSCF0731.JPG'),
    'grob_cybulski_plyta':     ((0.50, 0.55, 0.90), 'DSCF0726.JPG'),
    'grob_bochenek':           (None,               'DSCF0742.JPG'),
    'grob_bochenek_calosc':    ((0.50, 0.50, 1.00), 'DSCF0744.JPG'),
    'grob_dudagracz':          ((0.50, 0.45, 0.80), 'Duda Gracz2_new.JPG'),     # zbliżenie na napisy
    'grob_dudagracz_calosc':   ((0.40, 0.50, 0.78, GALLERY), 'Duda Gracz_new.JPG'),  # cały grób z płytą
    # --- Bogucice ---
    'grob_hoppe':              (None,               'DSCF0807.JPG'),
    'grob_hoppe_calosc':       ((0.55, 0.50, 0.90), 'IMG_1028.JPG'),
    'grob_luszcz':             (None,               'DSCF0821.JPG'),
    'grob_luszcz_calosc':      ((0.50, 0.30, 1.00), 'IMG_1048.JPG'),
    'grob_kus_lanuszny':       ((0.50, 0.63, 1.00), 'DSCF0818.JPG'),
    'grob_kus_lanuszny_calosc': ((0.50, 0.50, 0.90), 'IMG_1036.JPG'),
    'grob_niemczyk':           (None,               'grob_niemczyk_new.JPG'),
    'grob_niemczyk_plyta':     (None,               'DSCF0844.JPG'),
    'grob_stawowy':            (None,               'DSCF0860.JPG'),
    'grob_stawowy_calosc':     ((0.50, 0.50, 0.90), 'IMG_1075.JPG'),
    'grob_bogucice_zolnierze_1939': (None,          'IMG_1055.JPG'),   # tylko archiwum (nie ma na mapach)
    # --- Dąbrówka Mała, Janów ---
    'grob_dabrowka_zbiorowy':  (None,               'grob_dabrowka_zbiorowy_new.JPG'),
    'grob_dabrowka_napis':     ((0.50, 0.55, 1.00), 'IMG_1135.JPG'),
    'grob_dabrowka_nazwiska':  (None,               'IMG_1137.JPG'),
    'grob_janow_zbiorowy':     ((0.50, 0.55, 0.80), 'IMG_1169.JPG'),
    'grob_janow_calosc':       ((0.50, 0.50, 1.00), 'IMG_1172.JPG'),
    # --- Bracka ---
    'grob_bracka_powstancy':   ((0.50, 0.50, 1.00), 'IMG_1272.JPG'),
    'grob_bracka_gorecki':     (None,               'DSCF0897.JPG'),
    'grob_stula':              ((0.50, 0.50, 1.00), 'DSCF0909.JPG'),
    # --- Meteorologów ---
    'grob_oszek':              ((0.50, 0.55, 1.00), 'IMG_1181.JPG'),
    'grob_oszek_calosc':       ((0.50, 0.50, 0.90), 'IMG_1178.JPG'),
    'grob_gawrych':            ((0.50, 0.62, 0.80), 'IMG_1205.JPG'),
    'grob_gawrych_plyta':      ((0.50, 0.45, 1.00), 'IMG_1218.JPG'),
    'grob_mastalerz':          ((0.50, 0.50, 0.60), 'IMG_1192.JPG'),
    'grob_mastalerz_calosc':   ((0.50, 0.50, 0.90), 'IMG_1191.JPG'),
    # --- Panewniki ---
    'grob_krawczyk':           ((0.50, 0.38, 1.00), 'IMG_1288.JPG'),
    'grob_wielebski':          ((0.50, 0.25, 0.90), 'IMG_1302.JPG'),
    'grob_blahut':             ((0.55, 0.55, 1.00), 'IMG_1309.JPG'),
    'grob_szabelski':          ((0.50, 0.50, 1.00), 'IMG_1316.JPG'),
}
ARCHIVE_ONLY = {'grob_bogucice_zolnierze_1939'}


def crop(im, spec):
    W, H = im.size
    if spec == 'caly':
        return im
    if spec is None:
        cx, cy, w, aspect = 0.5, 0.5, 1.0, ASPECT
    else:
        cx, cy, w, *a = spec
        aspect = a[0] if a else ASPECT
    cw = W * w
    ch = cw / aspect
    if ch > H:
        ch = H
        cw = ch * aspect
    x0 = min(max(cx * W - cw / 2, 0), W - cw)
    y0 = min(max(cy * H - ch / 2, 0), H - ch)
    return im.crop((round(x0), round(y0), round(x0 + cw), round(y0 + ch)))


def load(slug):
    # <slug>_calosc bez własnego pliku = drugi kadr z tego samego zdjęcia co <slug>
    p = os.path.join(SRC, slug + '.jpg')
    if not os.path.exists(p) and slug.endswith('_calosc'):
        p = os.path.join(SRC, slug[:-len('_calosc')] + '.jpg')
    return ImageOps.exif_transpose(Image.open(p)).convert('RGB')


def review(done):
    T, cols = 300, 6
    rh = int(T / ASPECT) + 24
    rows = (len(done) + cols - 1) // cols
    sheet = Image.new('RGB', (cols * (T + 6), rows * rh), (25, 25, 25))
    d = ImageDraw.Draw(sheet)
    for i, (slug, im) in enumerate(done):
        t = im.copy()
        t.thumbnail((T, T))
        x, y = (i % cols) * (T + 6), (i // cols) * rh
        sheet.paste(t, (x, y + 20))
        d.text((x + 2, y + 4), slug.replace('grob_', ''), fill=(255, 255, 0))
        # niebieska ramka: karta na liście (16:10); czerwona: dymek na mapie (~2:1)
        for a, c in ((16 / 10, (0, 200, 255)), (2.0, (255, 80, 80))):
            hh = T / a
            yy = y + 20 + (t.height - hh) / 2
            d.rectangle([x, yy, x + T - 1, yy + hh], outline=c)
    path = os.path.join(ROOT, 'tools', 'podglad_kadrow.jpg')
    sheet.save(path, quality=85)
    print('podgląd:', path)


def main():
    os.makedirs(OUT, exist_ok=True)
    done = []
    for slug, (spec, _) in PHOTOS.items():
        if slug in ARCHIVE_ONLY:
            continue
        im = crop(load(slug), spec)
        im.thumbnail((1280, 1280), Image.LANCZOS)
        im.save(os.path.join(OUT, slug + '.webp'), 'WEBP', quality=80, method=6)
        done.append((slug, im))
    print('zapisano', len(done), 'zdjęć do', OUT)
    if '--review' in sys.argv:
        review(done)


if __name__ == '__main__':
    main()
