"""Grafiki do Google Play: ikona 512x512 i grafika promocyjna 1024x500.

    python tools/logo/sklep.py      # zapisuje pliki w folderze sklep/
"""
import os
import sys
from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(__file__))
from vec import render  # noqa: E402
from design import layers, BG, GOLD  # noqa: E402

OUT = os.path.join(os.path.dirname(__file__), '..', '..', 'sklep')
os.makedirs(OUT, exist_ok=True)
L = layers()

# Ikona 512x512: Google Play sam zaokrągla rogi; kadr jak w ikonie na telefonie (72 z 108 jednostek)
c = int(round(512 * 108 / 72))
im = render(L, size=c, bg=BG)
off = (c - 512) // 2
im.crop((off, off, off + 512, off + 512)).convert('RGB').save(os.path.join(OUT, 'ikona_512.png'))


def font(names, size):
    for n in names:
        p = os.path.join(os.environ.get('WINDIR', 'C:/Windows'), 'Fonts', n)
        if os.path.exists(p):
            return ImageFont.truetype(p, size)
    return ImageFont.load_default()


# Grafika promocyjna 1024x500
W, H = 1024, 500
g = Image.new('RGB', (W, H), BG)
d = ImageDraw.Draw(g)
# delikatna poświata za pomnikiem
glow = Image.new('L', (W, H), 0)
ImageDraw.Draw(glow).ellipse([60, 20, 480, 480], fill=38)
from PIL import ImageFilter  # noqa: E402
glow = glow.filter(ImageFilter.GaussianBlur(70))
g.paste(Image.new('RGB', (W, H), GOLD), (0, 0), glow)
mon = render(L, size=560)            # przezroczyste tło
g.paste(mon, (-10, -40), mon)
d = ImageDraw.Draw(g)
serif = ['georgiab.ttf', 'georgia.ttf', 'timesbd.ttf']
d.text((500, 150), 'Katowickie', font=font(serif, 66), fill=GOLD)
d.text((500, 225), 'Cmentarze', font=font(serif, 66), fill=GOLD)
d.line([(502, 318), (640, 318)], fill='#7E6440', width=2)
sub = font(['segoeui.ttf', 'arial.ttf'], 26)
d.text((500, 340), 'Groby powstańców śląskich', font=sub, fill='#C9C4B8')
d.text((500, 376), 'i zasłużonych Katowiczan', font=sub, fill='#C9C4B8')
g.save(os.path.join(OUT, 'grafika_1024x500.png'))
print('ok')
