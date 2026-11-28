import ezdxf, sys, os, io
from PIL import Image
out = sys.argv[2]
os.makedirs(out, exist_ok=True)
doc = ezdxf.readfile(sys.argv[1])
msp = doc.modelspace()
for i, e in enumerate(msp.query('OLE2FRAME')):
    data = e.binary_data()
    bb = e.bbox(); ul = bb.extmin; lr = bb.extmax
    print(i, len(data), 'UL', tuple(round(v, 2) for v in ul), 'LR', tuple(round(v, 2) for v in lr))
    open(f"{out}/ole{i}.bin", 'wb').write(data)
    # scan for image signatures
    for sig, ext in [(b'\x89PNG\r\n\x1a\n', 'png'), (b'\xff\xd8\xff', 'jpg'), (b'BM', 'bmp')]:
        idx = data.find(sig)
        while idx != -1:
            try:
                im = Image.open(io.BytesIO(data[idx:]))
                im.load()
                if im.size[0] > 50:
                    im.convert('RGB').save(f"{out}/ole{i}_{ext}_{idx}.png")
                    print('   found', ext, idx, im.size)
            except Exception:
                pass
            idx = data.find(sig, idx + 1)
            if ext == 'bmp' and idx > 200000: break
for e in msp.query('CIRCLE'):
    c = e.dxf.center
    print(f"C {c[0]:.2f},{c[1]:.2f} r={e.dxf.radius:.2f} col={e.dxf.color}")
