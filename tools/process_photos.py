"""Wybór i optymalizacja zdjęć grobów.

Dla każdego wybranego zdjęcia tworzy:
  * app/src/main/assets/photos/<slug>.webp  – wersja do aplikacji (dłuższy bok 1280 px, WebP q78)
  * <folder źródłowy>/<slug>.jpg                   – zoptymalizowana kopia archiwalna (2048 px, JPEG q85)

Użycie:  python tools/process_photos.py [--delete-rest]
Z flagą --delete-rest usuwa z folderów źródłowych wszystkie pozostałe (niewybrane) zdjęcia.
"""
import os
import sys
from PIL import Image, ImageOps

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'app', 'src', 'main', 'assets', 'photos')
ARCHIVE = os.path.join(ROOT, 'zdjecia')

# (folder źródłowy, plik, slug)
SELECTED = [
    ('Biskupi (np. Kurpas)-20260930T092450Z-1-001/Biskupi (np. Kurpas)', 'DSCF0675.JPG', 'grob_biskupi_zganiacz'),
    ('Biskupi (np. Kurpas)-20260930T092450Z-1-001/Biskupi (np. Kurpas)', 'DSCF0679.JPG', 'grob_biskupi_kurpas'),
    ('Bochenek-20260930T092503Z-1-001/Bochenek', 'DSCF0741.JPG', 'grob_bochenek'),
    ('Bogucice-20260930T092509Z-1-001/Bogucice', 'IMG_1029.JPG', 'grob_hoppe'),
    ('Bogucice-20260930T092509Z-1-001/Bogucice', 'IMG_1036.JPG', 'grob_kus_lanuszny'),
    ('Bogucice-20260930T092509Z-1-001/Bogucice', 'IMG_1048.JPG', 'grob_luszcz'),
    ('Bogucice-20260930T092509Z-1-001/Bogucice', 'IMG_1064.JPG', 'grob_niemczyk'),
    ('Bogucice-20260930T092509Z-1-001/Bogucice', 'IMG_1075.JPG', 'grob_stawowy'),
    ('Bożek-20260930T092511Z-1-001/Bożek', 'DSCF0701.JPG', 'grob_bozek'),
    ('Cmentarz Bracka 05.08.2020-20260930T092514Z-1-001/Cmentarz Bracka 05.08.2020', 'IMG_1272.JPG', 'grob_bracka_powstancy'),
    ('Cmentarz Bracka 05.08.2020-20260930T092514Z-1-001/Cmentarz Bracka 05.08.2020', 'DSCF0909.JPG', 'grob_stula'),
    ('Polański-20260930T092602Z-1-001/Polański', 'DSCF0751.JPG', 'grob_polanski'),
    ('Steller-20260930T092608Z-1-001/Steller', 'DSCF0746.JPG', 'grob_steller'),
    ('Szklarski-20260930T092612Z-1-001/Szklarski', 'DSCF0709.JPG', 'grob_szklarski'),
    # Mogiła żołnierzy z 1939 r. (Bogucice) – nie ma jej na mapach, zachowana tylko w archiwum
    ('Bogucice-20260930T092509Z-1-001/Bogucice', 'IMG_1055.JPG', 'grob_bogucice_zolnierze_1939'),
]
ARCHIVE_ONLY = {'grob_bogucice_zolnierze_1939'}
# Zdjęcia wyciągnięte z Brief.pdf (brak osobnych folderów)
EXTRA = [
    ('brief_kilar.jpg', 'grob_kilar'),
    ('brief_dabrowka.jpg', 'grob_dabrowka_zbiorowy'),
]


def find(folder, fname):
    for dp, _, fs in os.walk(folder):
        if fname in fs:
            return os.path.join(dp, fname)
    return None


def save_versions(im, slug, archive_dir):
    im = ImageOps.exif_transpose(im).convert('RGB')
    if slug not in ARCHIVE_ONLY:
        app = im.copy(); app.thumbnail((1280, 1280), Image.LANCZOS)
        app.save(os.path.join(RES, slug + '.webp'), 'WEBP', quality=78, method=6)
    arc = im.copy(); arc.thumbnail((2048, 2048), Image.LANCZOS)
    arc.save(os.path.join(archive_dir, slug + '.jpg'), 'JPEG', quality=85, optimize=True, progressive=True)


def main():
    os.makedirs(RES, exist_ok=True)
    keep = {}
    for folder, fname, slug in SELECTED:
        d = os.path.join(ROOT, folder)
        src = find(d, fname)
        keep.setdefault(d, set()).add(slug + '.jpg')
        if src:
            save_versions(Image.open(src), slug, d)
            print('ok', slug)
        elif os.path.exists(os.path.join(d, slug + '.jpg')):
            print('already processed', slug)
        else:
            sys.exit(f'BRAK pliku {fname} w {d}')
    extra_dir = sys.argv[sys.argv.index('--extra') + 1] if '--extra' in sys.argv else None
    if extra_dir:
        os.makedirs(ARCHIVE, exist_ok=True)
        for fname, slug in EXTRA:
            save_versions(Image.open(os.path.join(extra_dir, fname)), slug, ARCHIVE)
            print('ok', slug)
    if '--delete-rest' in sys.argv:
        for d, names in keep.items():
            for dp, dirs, fs in os.walk(d, topdown=False):
                for f in fs:
                    if not (dp == d and f in names):
                        os.remove(os.path.join(dp, f))
                if dp != d and not os.listdir(dp):
                    os.rmdir(dp)
            print('cleaned', d, '->', sorted(os.listdir(d)))


if __name__ == '__main__':
    main()
