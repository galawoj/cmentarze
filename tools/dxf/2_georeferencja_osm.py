import ezdxf, sys, glob, json, math, os, time, urllib.request
import numpy as np, cv2

S = sys.argv[2]
Z = 17
CENTERS = {0: (50.2505, 19.0212), 1: (50.27035, 19.04359), 2: (50.27569, 19.06551), 3: (50.24824, 19.09653),
           5: (50.27091, 18.99029), 6: (50.24089, 19.01494), 7: (50.22495, 18.96162)}
TILE_DIR = os.path.join(S, 'tiles'); os.makedirs(TILE_DIR, exist_ok=True)


def deg2px(lat, lon, z):
    n = 256 * 2 ** z
    x = (lon + 180) / 360 * n
    y = (1 - math.asinh(math.tan(math.radians(lat))) / math.pi) / 2 * n
    return x, y


def px2deg(x, y, z):
    n = 256 * 2 ** z
    lon = x / n * 360 - 180
    lat = math.degrees(math.atan(math.sinh(math.pi * (1 - 2 * y / n))))
    return lat, lon


def tile(x, y, z):
    f = os.path.join(TILE_DIR, f"{z}_{x}_{y}.png")
    if not os.path.exists(f):
        req = urllib.request.Request(f"https://tile.openstreetmap.org/{z}/{x}/{y}.png", headers={'User-Agent': 'cemetery-georef-oneoff/1.0'})
        open(f, 'wb').write(urllib.request.urlopen(req, timeout=30).read())
        time.sleep(0.15)
    return cv2.imread(f, cv2.IMREAD_COLOR)


def mosaic(lat, lon, r=3):
    cx, cy = deg2px(lat, lon, Z)
    tx, ty = int(cx // 256), int(cy // 256)
    rows = []
    for y in range(ty - r, ty + r + 1):
        rows.append(np.hstack([tile(x, y, Z) for x in range(tx - r, tx + r + 1)]))
    return np.vstack(rows), (tx - r) * 256, (ty - r) * 256


def prep(img):
    g = cv2.cvtColor(img, cv2.COLOR_BGR2GRAY)
    e = cv2.Canny(g, 40, 120)
    return cv2.GaussianBlur(e.astype(np.float32), (5, 5), 0)


doc = ezdxf.readfile(sys.argv[1])
msp = doc.modelspace()
circles = [(e.dxf.center[0], e.dxf.center[1], e.dxf.radius) for e in msp.query('CIRCLE')]
texts = [(e.dxf.insert[0], e.dxf.insert[1], e.plain_text() if e.dxftype() == 'MTEXT' else e.dxf.text) for e in msp.query('TEXT MTEXT')]
results = {}
for i, e in enumerate(msp.query('OLE2FRAME')):
    if i not in CENTERS:
        continue
    bb = e.bbox(); mn, mx = bb.extmin, bb.extmax
    img = cv2.imread(glob.glob(f"{S}/ole_cm/ole{i}_bmp_*.png")[0])
    H, W = img.shape[:2]
    M, ox, oy = mosaic(*CENTERS[i])
    Mp = prep(M)
    Ip = prep(img)
    best = (-1, None, None)
    for s in np.arange(0.30, 2.6, 0.02):  # template scale factor (mosaic px per image px)
        w, h = int(W * s), int(H * s)
        if w >= M.shape[1] or h >= M.shape[0] or w < 50:
            continue
        T = cv2.resize(Ip, (w, h), interpolation=cv2.INTER_AREA)
        r = cv2.matchTemplate(Mp, T, cv2.TM_CCOEFF_NORMED)
        _, v, _, loc = cv2.minMaxLoc(r)
        if v > best[0]:
            best = (v, s, loc)
    v, s0, _ = best
    for s in np.arange(s0 - 0.02, s0 + 0.02, 0.002):
        w, h = int(W * s), int(H * s)
        T = cv2.resize(Ip, (w, h), interpolation=cv2.INTER_AREA)
        r = cv2.matchTemplate(Mp, T, cv2.TM_CCOEFF_NORMED)
        _, vv, _, loc = cv2.minMaxLoc(r)
        if vv > best[0]:
            best = (vv, s, loc)
    v, s, loc = best
    print(f"frame {i}: score={v:.3f} scale={s:.4f} loc={loc}")

    def img2ll(px, py):
        return px2deg(ox + loc[0] + px * s, oy + loc[1] + py * s, Z)

    def dxf2img(x, y):
        return (x - mn[0]) / (mx[0] - mn[0]) * W, (mx[1] - y) / (mx[1] - mn[1]) * H

    # verification image: blend
    w, h = int(W * s), int(H * s)
    crop = M[loc[1]:loc[1] + h, loc[0]:loc[0] + w]
    big = cv2.resize(crop, (W, H))
    blend = cv2.addWeighted(img, 0.5, big, 0.5, 0)
    inside = lambda x, y: mn[0] <= x <= mx[0] and mn[1] <= y <= mx[1]
    ftexts = [t for t in texts if inside(t[0], t[1])]
    nums = [t for t in ftexts if t[2].strip().isdigit()]
    names = [t for t in ftexts if not t[2].strip().isdigit()]
    marks = []
    for cx, cy, cr in circles:
        if not inside(cx, cy):
            continue
        # legend circle if a name text sits right of it within 8 units
        is_leg = any(0 < t[0] - cx < 8 and abs(t[1] - cy) < 4 for t in names)
        n = min(nums, key=lambda t: (t[0] - cx) ** 2 + (t[1] - cy) ** 2)
        d = math.hypot(n[0] - cx, n[1] - cy)
        px, py = dxf2img(cx, cy)
        lat, lon = img2ll(px, py)
        marks.append(dict(num=n[2].strip(), legend=is_leg, dist=round(d, 2), lat=round(lat, 6), lon=round(lon, 6), px=round(px), py=round(py)))
        cv2.circle(blend, (int(px), int(py)), 6, (0, 0, 255) if not is_leg else (255, 0, 0), 2)
        cv2.putText(blend, n[2].strip(), (int(px) + 7, int(py) - 4), cv2.FONT_HERSHEY_SIMPLEX, 0.5, (0, 0, 200), 1)
    cv2.imwrite(f"{S}/geo{i}.png", blend)
    corners = [img2ll(0, 0), img2ll(W, H)]
    results[i] = dict(score=round(v, 3), scale=s, corners=corners, marks=marks)
json.dump(results, open(f"{S}/georef.json", 'w'), indent=1)
for i, r in results.items():
    print(i, r['score'])
    for m in r['marks']:
        print('   ', m)
