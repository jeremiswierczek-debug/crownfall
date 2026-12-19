"""Block, item, GUI, particle and misc textures for Crownfall (32x32 HD style)."""
import math
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
A = os.path.join(ROOT, 'src/main/resources/assets/crownfall/textures')
for d in ('block', 'item', 'gui', 'particle', 'entity', 'models/armor'):
    os.makedirs(os.path.join(A, d), exist_ok=True)


def save(img, rel):
    img.save(os.path.join(A, rel))


# ---------------------------------------------------------------------------------------------------------------
# tileable noise
# ---------------------------------------------------------------------------------------------------------------
def tnoise(size, cells, seed, octaves=3):
    rng = np.random.default_rng(seed)
    out = np.zeros((size, size), np.float32)
    amp, tot = 1.0, 0.0
    for o in range(octaves):
        c = cells * (2 ** o)
        g = rng.random((c, c)).astype(np.float32)
        coords = np.arange(size) * c / size
        i0 = np.floor(coords).astype(int) % c
        i1 = (i0 + 1) % c
        f = coords - np.floor(coords)
        f = f * f * (3 - 2 * f)
        fy = f[:, None]; fx = f[None, :]
        a = g[i0][:, i0]; b = g[i0][:, i1]; cc = g[i1][:, i0]; d = g[i1][:, i1]
        out += amp * (a * (1 - fx) * (1 - fy) + b * fx * (1 - fy) + cc * (1 - fx) * fy + d * fx * fy)
        tot += amp
        amp *= 0.5
    return out / tot


def to_img(rgb, alpha=None):
    rgb = np.clip(rgb, 0, 255).astype(np.uint8)
    if alpha is None:
        alpha = np.full(rgb.shape[:2], 255, np.uint8)
    return Image.fromarray(np.dstack([rgb, np.clip(alpha, 0, 255).astype(np.uint8)]), 'RGBA')


def colorize(n, dark, light):
    n = n[..., None]
    return np.asarray(dark, np.float32) * (1 - n) + np.asarray(light, np.float32) * n


S = 32
STONE_DARK, STONE_LIGHT = (46, 50, 66), (104, 112, 134)


def stormstone_arr(seed=1):
    n = tnoise(S, 4, seed, 4)
    n2 = tnoise(S, 8, seed + 7, 2)
    # faint horizontal strata
    yy = np.arange(S)[:, None]
    strata = 0.06 * np.sin(yy / S * 2 * math.pi * 3 + n * 4)
    v = np.clip(0.15 + n * 0.75 + (n2 - 0.5) * 0.25 + strata, 0, 1)
    rgb = colorize(v, STONE_DARK, STONE_LIGHT)
    rng = np.random.default_rng(seed)
    for _ in range(26):
        x, y = rng.integers(0, S, 2)
        rgb[y, x] *= 0.72
    for _ in range(10):
        x, y = rng.integers(0, S, 2)
        rgb[y, x] = rgb[y, x] * 0.6 + np.array((150, 220, 255)) * 0.4  # storm-glint specks
    return rgb


def stormstone():
    save(to_img(stormstone_arr(1)), 'block/stormstone.png')


def bricks(base_seed=3, glow=False):
    rgb = stormstone_arr(base_seed) * 0.95 + 6
    rng = np.random.default_rng(base_seed)
    bh = 8
    for row in range(S // bh):
        off = 0 if row % 2 == 0 else 8
        y0 = row * bh
        for col in range(-1, 3):
            x0 = col * 16 + off
            tint = rng.uniform(0.88, 1.1)
            for y in range(y0, y0 + bh):
                for x in range(x0, x0 + 16):
                    xx = x % S
                    rgb[y, xx] *= tint
                    if y == y0 or x == x0:  # mortar
                        rgb[y, xx] = (26, 26, 36)
                    elif y == y0 + 1 or x == x0 + 1:
                        rgb[y, xx] = np.minimum(255, rgb[y, xx] * 1.22)
                    elif y == y0 + bh - 1 or x == x0 + 15:
                        rgb[y, xx] *= 0.7
    # a few cracks
    for _ in range(3):
        x, y = rng.integers(0, S, 2)
        for _ in range(7):
            rgb[y % S, x % S] *= 0.55
            x += rng.integers(-1, 2); y += 1
    return rgb


def chiseled():
    rgb = stormstone_arr(5) * 1.0 + 8
    # frame
    for i in range(S):
        for t, f in ((0, (26, 26, 36)), (1, None), (S - 1, (26, 26, 36)), (S - 2, None)):
            pass
    rgb[0, :] = rgb[:, 0] = rgb[S - 1, :] = rgb[:, S - 1] = (26, 26, 36)
    rgb[1, 1:-1] *= 1.25; rgb[1:-1, 1] *= 1.25
    rgb[S - 2, 1:-1] *= 0.7; rgb[1:-1, S - 2] *= 0.7
    rgb[4:28, 4] = rgb[4:28, 27] = (40, 42, 56)
    rgb[4, 4:28] = rgb[27, 4:28] = (40, 42, 56)
    rgb[5:27, 5] *= 0.75; rgb[5, 5:27] *= 0.75
    # carved crown with cyan glow
    img = to_img(rgb)
    d = ImageDraw.Draw(img)
    glow = (120, 225, 255, 255)
    d.polygon([(9, 21), (9, 12), (12.5, 16), (16, 9), (19.5, 16), (23, 12), (23, 21)], fill=(30, 34, 48, 255))
    d.line([(9, 21), (9, 12), (12.5, 16), (16, 9), (19.5, 16), (23, 12), (23, 21), (9, 21)], fill=glow, width=1)
    d.line([(10, 19), (22, 19)], fill=glow)
    for p in ((16, 13), (12, 18), (20, 18)):
        d.point(p, fill=(220, 250, 255, 255))
    save(img, 'block/chiseled_stormstone.png')


def crystal_cluster_px(d, cx, cy, size, top, bottom, rng):
    """Draw a little faceted crystal gem at cx,cy."""
    h = size
    w = size * 0.6
    pts = [(cx, cy - h / 2), (cx + w / 2, cy - h / 6), (cx + w / 2, cy + h / 4), (cx, cy + h / 2), (cx - w / 2, cy + h / 4), (cx - w / 2, cy - h / 6)]
    d.polygon(pts, fill=bottom)
    d.polygon([(cx, cy - h / 2), (cx + w / 2, cy - h / 6), (cx, cy + h / 8), (cx - w / 2, cy - h / 6)], fill=top)
    d.line([pts[0], pts[3]], fill=(255, 255, 255, 220))
    d.line(pts + [pts[0]], fill=(20, 40, 70, 255))


def ore():
    img = to_img(stormstone_arr(9))
    big = img.resize((S * 4, S * 4), Image.NEAREST)
    d = ImageDraw.Draw(big)
    rng = np.random.default_rng(4)
    for (cx, cy, s) in ((30, 34, 34), (88, 26, 26), (70, 84, 40), (24, 96, 24), (104, 104, 22)):
        crystal_cluster_px(d, cx, cy, s, (220, 252, 255, 255), (80, 190, 240, 255), rng)
    img = big.resize((S, S), Image.LANCZOS)
    arr = np.array(img).astype(np.float32)
    arr[..., 3] = 255
    save(Image.fromarray(arr.astype(np.uint8)), 'block/skycrystal_ore.png')


def skycrystal_block():
    n = tnoise(S, 4, 21, 3)
    yy, xx = np.mgrid[0:S, 0:S]
    facets = ((xx + yy) // 8 + (xx - yy + 64) // 8) % 3
    v = 0.35 + 0.3 * n + 0.15 * facets
    rgb = colorize(np.clip(v, 0, 1), (40, 120, 190), (200, 250, 255))
    edge = ((xx + yy) % 8 == 0) | ((xx - yy + 64) % 8 == 0)
    rgb[edge] = np.minimum(255, rgb[edge] * 1.35 + 20)
    rgb[0, :] = rgb[:, 0] = (230, 252, 255)
    rgb[S - 1, :] = rgb[:, S - 1] = (40, 100, 160)
    save(to_img(rgb), 'block/skycrystal_block.png')


def storm_crystal():
    big = Image.new('RGBA', (S * 4, S * 4), (0, 0, 0, 0))
    d = ImageDraw.Draw(big)
    spikes = [(64, 120, 18, 104, 0), (36, 124, 13, 70, -16), (92, 124, 13, 78, 14), (50, 126, 9, 44, -30), (80, 126, 9, 50, 32)]
    for (bx, by, hw, h, lean) in sorted(spikes, key=lambda s: s[3]):
        tip = (bx + lean, by - h)
        left, right = (bx - hw, by), (bx + hw, by)
        midl, midr = (bx - hw + lean * 0.3, by - h * 0.55), (bx + hw + lean * 0.3, by - h * 0.55)
        d.polygon([left, midl, tip, midr, right], fill=(120, 64, 210, 255))
        d.polygon([(bx, by), midl, tip, (bx + lean * 0.5, by - h * 0.5)], fill=(200, 150, 255, 255))
        d.line([tip, (bx + lean * 0.2, by)], fill=(245, 225, 255, 255), width=3)
        d.line([left, midl, tip, midr, right], fill=(60, 30, 110, 255), width=3)
    img = big.resize((S, S), Image.LANCZOS)
    arr = np.array(img)
    arr[..., 3] = np.where(arr[..., 3] > 100, 255, 0)
    save(Image.fromarray(arr), 'block/storm_crystal.png')


def storm_cloud():
    n = tnoise(S, 3, 31, 4)
    n2 = tnoise(S, 6, 32, 2)
    v = np.clip(n * 0.8 + n2 * 0.3, 0, 1)
    rgb = colorize(v, (92, 96, 120), (214, 216, 232))
    alpha = 150 + 80 * v
    save(to_img(rgb, alpha), 'block/storm_cloud.png')


def roost_top():
    rgb = bricks(11) * 0.85
    img = to_img(rgb)
    d = ImageDraw.Draw(img)
    d.ellipse((5, 5, 26, 26), fill=(22, 26, 40, 255), outline=(150, 230, 255, 255))
    for k in range(3):
        a0 = k * 120
        pts = []
        for i in range(12):
            a = math.radians(a0 + i * 18)
            r = 2 + i * 0.75
            pts.append((16 + math.cos(a) * r, 16 + math.sin(a) * r))
        d.line(pts, fill=(140, 235, 255, 255), width=1)
    d.point((16, 16), fill=(255, 255, 255, 255))
    save(img, 'block/wyvern_roost_top.png')


def altar_side():
    rgb = bricks(13) * 0.8
    rgb[..., 0] *= 0.95; rgb[..., 2] *= 1.08
    img = to_img(rgb)
    d = ImageDraw.Draw(img)
    for x in (8, 16, 24):
        d.line([(x, 6), (x, 26)], fill=(176, 110, 255, 255))
        d.point((x, 16), fill=(240, 210, 255, 255))
    d.line([(4, 4), (28, 4)], fill=(196, 200, 214, 255))
    d.line([(4, 28), (28, 28)], fill=(196, 200, 214, 255))
    save(img, 'block/hollow_altar_side.png')


def altar_top():
    rgb = stormstone_arr(17) * 0.8
    img = to_img(rgb)
    d = ImageDraw.Draw(img)
    d.rectangle((2, 2, 29, 29), outline=(196, 200, 214, 255))
    d.ellipse((7, 7, 24, 24), fill=(30, 16, 48, 255), outline=(200, 130, 255, 255))
    d.ellipse((11, 11, 20, 20), outline=(230, 180, 255, 255))
    for a in range(0, 360, 45):
        r = math.radians(a)
        d.point((15.5 + math.cos(r) * 13, 15.5 + math.sin(r) * 13), fill=(220, 160, 255, 255))
    save(img, 'block/hollow_altar_top.png')


# ---------------------------------------------------------------------------------------------------------------
# items (drawn at 8x then downsampled, with a crisp dark outline)
# ---------------------------------------------------------------------------------------------------------------
K = 8


def canvas():
    return Image.new('RGBA', (S * K, S * K), (0, 0, 0, 0))


def finish(big, outline=(18, 14, 30)):
    img = big.resize((S, S), Image.LANCZOS)
    arr = np.array(img).astype(np.int32)
    mask = arr[..., 3] > 110
    arr[..., 3] = np.where(mask, 255, 0)
    # outline
    m = mask
    out = np.zeros_like(m)
    for dy, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        out |= np.roll(np.roll(m, dy, 0), dx, 1)
    out &= ~m
    arr[out] = (*outline, 255)
    return Image.fromarray(arr.astype(np.uint8))


def P(pts):
    return [(x * K, y * K) for x, y in pts]


def gem(d, pts_outer, top_pts, light, mid, dark):
    d.polygon(P(pts_outer), fill=dark)
    d.polygon(P(top_pts), fill=mid)


def item_skycrystal():
    big = canvas(); d = ImageDraw.Draw(big)
    outer = [(16, 3), (25, 12), (16, 29), (7, 12)]
    d.polygon(P(outer), fill=(40, 130, 200))
    d.polygon(P([(16, 3), (25, 12), (16, 14), (7, 12)]), fill=(150, 230, 255))
    d.polygon(P([(16, 3), (20, 12), (16, 14), (12, 12)]), fill=(220, 250, 255))
    d.polygon(P([(16, 14), (25, 12), (16, 29)]), fill=(70, 170, 230))
    d.line(P([(10, 11), (14, 7)]), fill=(255, 255, 255), width=K)
    save(finish(big, (14, 30, 60)), 'item/skycrystal.png')


def item_gale_heart():
    big = canvas(); d = ImageDraw.Draw(big)
    d.ellipse(P([(5, 5), (27, 27)]), fill=(30, 90, 140))
    d.ellipse(P([(7, 7), (25, 25)]), fill=(70, 170, 220))
    d.ellipse(P([(10, 9), (22, 21)]), fill=(170, 240, 255))
    for k in range(3):
        pts = []
        for i in range(30):
            a = math.radians(k * 120 + i * 12)
            r = 1 + i * 0.32
            pts.append((16 + math.cos(a) * r, 16 + math.sin(a) * r))
        d.line(P(pts), fill=(255, 255, 255), width=int(K * 0.9))
    # silver claw setting
    for a in (45, 135, 225, 315):
        r = math.radians(a)
        x, y = 16 + math.cos(r) * 11, 16 + math.sin(r) * 11
        d.polygon(P([(x - 2, y - 2), (x + 2, y - 2), (16 + math.cos(r) * 14.5, 16 + math.sin(r) * 14.5)]), fill=(210, 214, 230))
    save(finish(big, (10, 24, 44)), 'item/gale_heart.png')


def item_crown_shard():
    big = canvas(); d = ImageDraw.Draw(big)
    # broken crown arc
    d.polygon(P([(4, 24), (6, 16), (10, 19), (14, 9), (18, 18), (22, 13), (23, 20), (27, 17), (24, 27), (6, 28)]), fill=(206, 158, 56))
    d.polygon(P([(5, 23), (6, 17), (10, 20), (14, 11), (17, 19), (21, 15), (22, 21), (25, 19), (23, 24)]), fill=(240, 200, 96))
    d.line(P([(6, 25), (24, 25)]), fill=(150, 104, 36), width=K)
    # jagged break on the right
    d.polygon(P([(24, 27), (27, 17), (29, 23), (26, 22), (28, 28)]), fill=(0, 0, 0, 0))
    # violet gems
    for (x, y, s) in ((14, 20, 3.2), (8, 23, 2), (20, 22, 2)):
        d.polygon(P([(x, y - s), (x + s * 0.8, y), (x, y + s), (x - s * 0.8, y)]), fill=(150, 80, 230))
        d.polygon(P([(x, y - s), (x + s * 0.8, y), (x, y), (x - s * 0.8, y)]), fill=(225, 180, 255))
    d.point((14 * K, 9 * K), fill=(255, 255, 255))
    save(finish(big, (40, 22, 10)), 'item/crown_shard.png')


def item_sigil():
    big = canvas(); d = ImageDraw.Draw(big)
    d.ellipse(P([(4, 4), (28, 28)]), fill=(60, 66, 86))
    d.ellipse(P([(6, 6), (26, 26)]), fill=(96, 104, 128))
    d.ellipse(P([(8, 8), (24, 24)]), fill=(48, 52, 70))
    # compass star rune
    d.polygon(P([(16, 8.5), (17.6, 15), (16, 16), (14.4, 15)]), fill=(150, 235, 255))
    d.polygon(P([(16, 23.5), (17.6, 17), (16, 16), (14.4, 17)]), fill=(80, 150, 200))
    d.polygon(P([(8.5, 16), (15, 14.4), (16, 16), (15, 17.6)]), fill=(80, 150, 200))
    d.polygon(P([(23.5, 16), (17, 14.4), (16, 16), (17, 17.6)]), fill=(150, 235, 255))
    for a in range(0, 360, 30):
        r = math.radians(a)
        d.ellipse(P([(16 + math.cos(r) * 10 - 0.5, 16 + math.sin(r) * 10 - 0.5), (16 + math.cos(r) * 10 + 0.5, 16 + math.sin(r) * 10 + 0.5)]), fill=(210, 220, 240))
    save(finish(big, (16, 18, 28)), 'item/stormseeker_sigil.png')


STEEL_D, STEEL_M, STEEL_L = (54, 64, 92), (96, 112, 150), (160, 176, 210)
CYAN = (130, 230, 255)
GOLD = (222, 176, 72)


def item_helmet():
    big = canvas(); d = ImageDraw.Draw(big)
    d.polygon(P([(6, 26), (5, 15), (9, 7), (16, 4), (23, 7), (27, 15), (26, 26), (21, 26), (21, 18), (11, 18), (11, 26)]), fill=STEEL_M)
    d.polygon(P([(8, 14), (10, 8), (16, 5.5), (22, 8), (24, 14), (16, 12)]), fill=STEEL_L)
    d.rectangle(P([(10, 18), (22, 20)]), fill=(20, 24, 36))
    d.line(P([(6, 25.5), (11, 25.5)]), fill=GOLD, width=K); d.line(P([(21, 25.5), (26, 25.5)]), fill=GOLD, width=K)
    d.polygon(P([(16, 1.5), (18, 7), (16, 10), (14, 7)]), fill=CYAN)
    save(finish(big), 'item/skycrystal_helmet.png')


def item_chestplate():
    big = canvas(); d = ImageDraw.Draw(big)
    d.polygon(P([(3, 6), (11, 4), (16, 8), (21, 4), (29, 6), (28, 14), (24, 13), (24, 28), (8, 28), (8, 13), (4, 14)]), fill=STEEL_M)
    d.polygon(P([(9, 9), (16, 11), (23, 9), (23, 20), (16, 24), (9, 20)]), fill=STEEL_L)
    d.polygon(P([(16, 12), (19, 16), (16, 21), (13, 16)]), fill=CYAN)
    d.line(P([(8, 27.5), (24, 27.5)]), fill=GOLD, width=K)
    d.line(P([(3, 6), (11, 4)]), fill=GOLD, width=K); d.line(P([(21, 4), (29, 6)]), fill=GOLD, width=K)
    save(finish(big), 'item/skycrystal_chestplate.png')


def item_leggings():
    big = canvas(); d = ImageDraw.Draw(big)
    d.polygon(P([(7, 4), (25, 4), (26, 29), (19, 29), (16, 13), (13, 29), (6, 29)]), fill=STEEL_M)
    d.rectangle(P([(7, 4), (25, 8)]), fill=STEEL_L)
    d.line(P([(7, 4.5), (25, 4.5)]), fill=GOLD, width=K)
    d.polygon(P([(16, 5), (17.5, 6.5), (16, 8), (14.5, 6.5)]), fill=CYAN)
    d.line(P([(9, 14), (9, 26)]), fill=STEEL_L, width=K); d.line(P([(23, 14), (23, 26)]), fill=STEEL_L, width=K)
    save(finish(big), 'item/skycrystal_leggings.png')


def item_boots():
    big = canvas(); d = ImageDraw.Draw(big)
    for ox in (0, 14):
        d.polygon(P([(4 + ox, 8), (12 + ox, 8), (12 + ox, 22), (16 + ox, 24), (16 + ox, 28), (3 + ox, 28)]), fill=STEEL_M)
        d.rectangle(P([(4 + ox, 8), (12 + ox, 12)]), fill=STEEL_L)
        d.line(P([(3 + ox, 27.5), (16 + ox, 27.5)]), fill=GOLD, width=K)
        d.polygon(P([(8 + ox, 14), (9.5 + ox, 16), (8 + ox, 18), (6.5 + ox, 16)]), fill=CYAN)
    save(finish(big), 'item/skycrystal_boots.png')


def crownbreaker_tex():
    """Texture atlas for the 3D warhammer model (uv units are 0-16 over 32px)."""
    img = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    a = np.zeros((S, S, 4), np.float32); a[..., 3] = 255
    n = tnoise(S, 4, 41, 3)
    # A handle 0-4 x 0-30: dark wood with leather wraps
    a[0:30, 0:4, :3] = colorize(n[0:30, 0:4], (46, 30, 24), (92, 62, 44))
    for y in range(18, 30, 3):
        a[y, 0:4, :3] = (30, 20, 16)
    # B head sides 4-24 x 0-12: dark steel with a cyan rune channel
    a[0:12, 4:24, :3] = colorize(n[0:12, 4:24], (48, 54, 76), (104, 116, 150))
    a[0, 4:24, :3] = (170, 184, 214); a[11, 4:24, :3] = (30, 34, 48)
    a[5:7, 6:22, :3] = (120, 225, 255)
    for x in (6, 21):
        a[2:10, x, :3] = (30, 34, 48)
    # C head top/bottom 4-24 x 12-22
    a[12:22, 4:24, :3] = colorize(n[12:22, 4:24], (60, 68, 92), (120, 132, 166))
    a[12, 4:24, :3] = (170, 184, 214)
    # D head caps 24-32 x 0-14: steel face with gold rim
    a[0:14, 24:32, :3] = colorize(n[0:14, 24:32], (70, 78, 104), (130, 142, 176))
    a[0, 24:32, :3] = a[13, 24:32, :3] = GOLD
    a[0:14, 24, :3] = a[0:14, 31, :3] = GOLD
    a[5:9, 26:30, :3] = (120, 225, 255)
    # E gold 4-32 x 22-26
    a[22:26, 4:32, :3] = colorize(n[22:26, 4:32], (170, 120, 40), (250, 214, 120))
    # F crystal 24-32 x 14-22
    yy, xx = np.mgrid[14:22, 24:32]
    a[14:22, 24:32, :3] = colorize(((xx + yy) % 5) / 5.0, (60, 170, 230), (225, 252, 255))
    save(to_img(a[..., :3], a[..., 3]), 'item/crownbreaker.png')


# ---------------------------------------------------------------------------------------------------------------
# armor layers (humanoid UV at 2x density: 128x64)
# ---------------------------------------------------------------------------------------------------------------
def armor_layers():
    D = 2

    def box_faces(u, v, dx, dy, dz):
        return {
            'top': (u + dz, v, dx, dz), 'bottom': (u + dz + dx, v, dx, dz), 'right': (u, v + dz, dz, dy),
            'front': (u + dz, v + dz, dx, dy), 'left': (u + dz + dx, v + dz, dz, dy), 'back': (u + 2 * dz + dx, v + dz, dx, dy)}

    def paint(arr, faces, kind):
        n = tnoise(128, 8, 51, 3)
        for face, (x, y, w, h) in faces.items():
            X, Y, W, H = x * D, y * D, w * D, h * D
            sub = n[Y:Y + H, X:X + W]
            arr[Y:Y + H, X:X + W, :3] = colorize(sub, STEEL_D, STEEL_L)
            arr[Y:Y + H, X:X + W, 3] = 255
            arr[Y:Y + 1, X:X + W, :3] = np.minimum(255, arr[Y:Y + 1, X:X + W, :3] * 1.3)
            arr[Y + H - 1:Y + H, X:X + W, :3] *= 0.6
            arr[Y:Y + H, X + W - 1:X + W, :3] *= 0.7
            if kind == 'head' and face == 'front':
                arr[Y + 7:Y + 9, X + 2:X + W - 2, :3] = (16, 20, 30)
                arr[Y + 7:Y + 9, X + 3:X + 6, :3] = CYAN
                arr[Y + 7:Y + 9, X + W - 6:X + W - 3, :3] = CYAN
                arr[Y + 1:Y + 5, X + W // 2 - 1:X + W // 2 + 1, :3] = CYAN
                arr[Y + H - 2:Y + H, X:X + W, :3] = GOLD
            if kind == 'body' and face in ('front', 'back'):
                cx = X + W // 2
                arr[Y + 6:Y + 14, cx - 2:cx + 2, :3] = CYAN if face == 'front' else STEEL_L
                arr[Y + H - 3:Y + H - 1, X:X + W, :3] = GOLD
            if kind in ('arm', 'leg', 'boot') and face in ('front', 'back', 'left', 'right'):
                arr[Y + H - 2:Y + H, X:X + W, :3] = GOLD
                if kind == 'arm':
                    arr[Y:Y + 6, X:X + W, :3] = np.minimum(255, arr[Y:Y + 6, X:X + W, :3] * 1.2)
                if kind == 'leg':
                    arr[Y + 9:Y + 12, X + 2:X + W - 2, :3] = STEEL_L

    l1 = np.zeros((64, 128, 4), np.float32)
    paint(l1, box_faces(0, 0, 8, 8, 8), 'head')
    paint(l1, box_faces(16, 16, 8, 12, 4), 'body')
    paint(l1, box_faces(40, 16, 4, 12, 4), 'arm')
    paint(l1, box_faces(0, 16, 4, 12, 4), 'boot')
    l2 = np.zeros((64, 128, 4), np.float32)
    paint(l2, box_faces(16, 16, 8, 12, 4), 'body')
    paint(l2, box_faces(0, 16, 4, 12, 4), 'leg')
    save(to_img(l1[..., :3], l1[..., 3]), 'models/armor/skycrystal_layer_1.png')
    save(to_img(l2[..., :3], l2[..., 3]), 'models/armor/skycrystal_layer_2.png')


# ---------------------------------------------------------------------------------------------------------------
# particles / effects
# ---------------------------------------------------------------------------------------------------------------
def particles():
    for i in range(4):
        img = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
        r = [7, 5, 6, 4][i]
        d.line([(8, 8 - r), (8, 8 + r)], fill=(255, 255, 255, 255))
        d.line([(8 - r, 8), (8 + r, 8)], fill=(255, 255, 255, 255))
        if i % 2 == 0:
            d.line([(5, 5), (11, 11)], fill=(255, 255, 255, 140)); d.line([(5, 11), (11, 5)], fill=(255, 255, 255, 140))
        d.rectangle((7, 7, 8, 8), fill=(255, 255, 255, 255))
        img.save(os.path.join(A, 'particle/crystal_spark_%d.png' % i))
    for i in range(4):
        img = Image.new('RGBA', (32, 32), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
        for k in range(2):
            a0 = i * 30 + k * 180
            d.arc((4 + i, 4 + i, 28 - i, 28 - i), a0, a0 + 120 - i * 15, fill=(255, 255, 255, 200 - i * 30), width=2)
        img.save(os.path.join(A, 'particle/gale_%d.png' % i))
    glyphs = [
        [(4, 2), (4, 13), (11, 7)], [(3, 3), (12, 12), (3, 12), (12, 3)], [(8, 2), (3, 13), (13, 13), (8, 2)], [(3, 8), (8, 2), (13, 8), (8, 14), (3, 8)]]
    for i, g in enumerate(glyphs):
        img = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
        d.line(g, fill=(255, 255, 255, 255), width=2)
        img.save(os.path.join(A, 'particle/warning_rune_%d.png' % i))
    for i in range(2):
        img = Image.new('RGBA', (8, 8), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
        d.ellipse((2 - i, 2 - i, 5 + i, 5 + i), fill=(255, 255, 255, 255))
        img.save(os.path.join(A, 'particle/storm_ember_%d.png' % i))
    # shockwave ring
    yy, xx = np.mgrid[0:64, 0:64]
    r = np.sqrt((xx - 31.5) ** 2 + (yy - 31.5) ** 2) / 31.5
    a = np.clip(1 - np.abs(r - 0.88) / 0.12, 0, 1) ** 1.5 * 255 + np.clip(1 - np.abs(r - 0.7) / 0.05, 0, 1) * 90
    to_img(np.full((64, 64, 3), 255.0), a).save(os.path.join(A, 'particle/shockwave.png'))


def effects():
    # telegraph ring: white ring with rune ticks
    N = 128
    yy, xx = np.mgrid[0:N, 0:N]
    cx = (N - 1) / 2
    r = np.sqrt((xx - cx) ** 2 + (yy - cx) ** 2) / cx
    ang = np.arctan2(yy - cx, xx - cx)
    ring = np.clip(1 - np.abs(r - 0.93) / 0.045, 0, 1)
    inner = np.clip(1 - np.abs(r - 0.78) / 0.02, 0, 1) * 0.8
    ticks = ((np.abs(((ang * 12 / (2 * math.pi)) % 1) - 0.5) < 0.12) & (r > 0.8) & (r < 0.9)).astype(np.float32) * 0.9
    glow = np.clip(1 - np.abs(r - 0.93) / 0.12, 0, 1) * 0.35
    a = np.clip(ring + inner + ticks + glow, 0, 1) * 255
    a[r > 1] = 0
    to_img(np.full((N, N, 3), 255.0), a).save(os.path.join(A, 'entity/telegraph_ring.png'))
    # fill: soft disc
    N = 64
    yy, xx = np.mgrid[0:N, 0:N]
    cx = (N - 1) / 2
    r = np.sqrt((xx - cx) ** 2 + (yy - cx) ** 2) / cx
    a = np.clip(0.35 + 0.65 * r ** 3, 0, 1) * 255
    a[r > 1] = 0
    to_img(np.full((N, N, 3), 255.0), a).save(os.path.join(A, 'entity/telegraph_fill.png'))
    # gale orb
    N = 32
    yy, xx = np.mgrid[0:N, 0:N]
    cx = 15.5
    r = np.sqrt((xx - cx) ** 2 + (yy - cx) ** 2) / 15.5
    ang = np.arctan2(yy - cx, xx - cx)
    swirl = 0.5 + 0.5 * np.sin(ang * 3 + r * 9)
    a = np.clip((1 - r) * 1.6, 0, 1) * (0.55 + 0.45 * swirl) * 255
    rgb = colorize(np.clip(1 - r + swirl * 0.3, 0, 1), (70, 170, 230), (255, 255, 255))
    to_img(rgb, a).save(os.path.join(A, 'entity/gale_orb.png'))
    # crystal shard sprite
    big = Image.new('RGBA', (256, 256), (0, 0, 0, 0)); d = ImageDraw.Draw(big)
    d.polygon([(128, 10), (176, 128), (128, 246), (80, 128)], fill=(140, 70, 230, 255))
    d.polygon([(128, 10), (176, 128), (128, 128), (80, 128)], fill=(225, 180, 255, 255))
    d.line([(128, 20), (128, 236)], fill=(255, 240, 255, 255), width=10)
    big = big.filter(ImageFilter.GaussianBlur(2))
    big.resize((32, 32), Image.LANCZOS).save(os.path.join(A, 'entity/crystal_shard.png'))
    # boss shield swirl (additive: black = invisible)
    N = 64
    n = tnoise(N, 4, 61, 3)
    yy, xx = np.mgrid[0:N, 0:N]
    streak = (np.sin((xx + yy) / N * 2 * math.pi * 4 + n * 6) * 0.5 + 0.5) ** 6
    rgb = np.dstack([streak * 200, streak * 140, streak * 255])
    to_img(rgb).save(os.path.join(A, 'entity/boss_shield.png'))


# ---------------------------------------------------------------------------------------------------------------
# GUI
# ---------------------------------------------------------------------------------------------------------------
def gui():
    # boss bar frame 216x18, inner window at (8,6) 200x6 transparent
    W, H = 216, 18
    img = Image.new('RGBA', (W, H), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    d.rectangle((4, 3, W - 5, H - 4), fill=(28, 24, 40, 255), outline=(10, 8, 16, 255))
    d.rectangle((5, 4, W - 6, H - 5), outline=(120, 110, 150, 255))
    d.line([(6, 5), (W - 7, 5)], fill=(170, 160, 200, 255))
    d.rectangle((8, 6, 8 + 199, 6 + 5), fill=(0, 0, 0, 0))
    for x in (0, W - 12):
        d.polygon([(x + 6, 1), (x + 11, 9), (x + 6, 17), (x + 1, 9)], fill=(206, 160, 60, 255), outline=(70, 45, 10, 255))
        d.point((x + 6, 6), fill=(255, 240, 180, 255))
    cx = W // 2
    d.polygon([(cx - 9, 4), (cx - 9, 0), (cx - 5, 2), (cx, -1), (cx + 5, 2), (cx + 9, 0), (cx + 9, 4)], fill=(206, 160, 60, 255), outline=(70, 45, 10, 255))
    img.save(os.path.join(A, 'gui/boss_bar_frame.png'))
    # fill (white, tinted in game)
    a = np.zeros((6, 200, 3), np.float32)
    shade = np.array([1.0, 0.95, 0.85, 0.78, 0.7, 0.6])[:, None, None]
    n = tnoise(200, 20, 71, 2)[:6] * 0.15 + 0.85
    a[:] = 255 * shade * n[..., None]
    a[0] = 255
    to_img(a).save(os.path.join(A, 'gui/boss_bar_fill.png'))
    # intro flourish 16x16
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
    d.polygon([(8, 1), (14, 8), (8, 15), (2, 8)], fill=(206, 160, 60, 255), outline=(255, 230, 150, 255))
    d.polygon([(8, 5), (11, 8), (8, 11), (5, 8)], fill=(255, 245, 210, 255))
    img.save(os.path.join(A, 'gui/intro_flourish.png'))
    # relic menu 176x166 on a 256x256 sheet
    img = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    W, H = 176, 166
    n = tnoise(256, 8, 81, 3)[:H, :W]
    bg = colorize(n, (30, 24, 44), (52, 44, 72))
    panel = to_img(bg)
    d = ImageDraw.Draw(panel)
    d.rectangle((0, 0, W - 1, H - 1), outline=(8, 6, 12, 255))
    d.rectangle((1, 1, W - 2, H - 2), outline=(150, 120, 70, 255))
    d.rectangle((2, 2, W - 3, H - 3), outline=(70, 56, 40, 255))
    for (x, y) in ((1, 1), (W - 6, 1), (1, H - 6), (W - 6, H - 6)):
        d.rectangle((x, y, x + 4, y + 4), fill=(206, 160, 60, 255))

    def slot(x, y):
        d.rectangle((x - 1, y - 1, x + 16, y + 16), fill=(20, 16, 28, 255))
        d.line([(x - 1, y - 1), (x + 16, y - 1)], fill=(12, 10, 18, 255))
        d.line([(x - 1, y - 1), (x - 1, y + 16)], fill=(12, 10, 18, 255))
        d.line([(x + 16, y), (x + 16, y + 16)], fill=(96, 84, 120, 255))
        d.line([(x, y + 16), (x + 16, y + 16)], fill=(96, 84, 120, 255))
    for row in range(3):
        for col in range(9):
            slot(8 + col * 18, 84 + row * 18)
    for col in range(9):
        slot(8 + col * 18, 142)
    # relic altar circle
    cx, cy = 88, 41
    d.ellipse((cx - 22, cy - 22, cx + 22, cy + 22), outline=(150, 100, 230, 255), width=1)
    d.ellipse((cx - 18, cy - 18, cx + 18, cy + 18), outline=(90, 60, 140, 255), width=1)
    for a_ in range(0, 360, 30):
        r = math.radians(a_)
        d.point((cx + math.cos(r) * 20, cy + math.sin(r) * 20), fill=(220, 180, 255, 255))
    d.rectangle((cx - 10, cy - 10, cx + 9, cy + 9), fill=(16, 12, 24, 255), outline=(206, 160, 60, 255))
    # side ornaments
    for x in (30, 146):
        d.polygon([(x, 30), (x + 6, 41), (x, 52), (x - 6, 41)], outline=(120, 90, 180, 255))
        d.point((x, 41), fill=(220, 180, 255, 255))
    img.paste(panel, (0, 0))
    img.save(os.path.join(A, 'gui/relic_menu.png'))


def icon():
    N = 128
    yy, xx = np.mgrid[0:N, 0:N]
    n = tnoise(N, 4, 91, 3)
    sky = colorize(np.clip(yy / N * 0.8 + n * 0.3, 0, 1), (40, 26, 70), (16, 12, 28))
    img = to_img(sky)
    d = ImageDraw.Draw(img)
    # floating island + spire
    d.polygon([(22, 84), (106, 84), (88, 100), (70, 118), (56, 104), (36, 98)], fill=(60, 64, 84, 255))
    d.polygon([(22, 84), (106, 84), (100, 78), (28, 78)], fill=(96, 104, 128, 255))
    d.polygon([(56, 78), (60, 36), (64, 24), (68, 36), (72, 78)], fill=(74, 80, 100, 255))
    d.polygon([(64, 24), (70, 8), (74, 30)], fill=(200, 140, 255, 255))
    d.polygon([(64, 24), (58, 10), (56, 32)], fill=(150, 90, 230, 255))
    # crown
    d.polygon([(34, 62), (34, 44), (44, 54), (52, 40), (60, 54), (70, 44), (70, 62)], fill=(222, 176, 72, 255), outline=(80, 50, 10, 255))
    d.ellipse((48, 50, 56, 58), fill=(180, 110, 255, 255))
    # lightning
    d.line([(96, 10), (88, 30), (96, 30), (86, 54)], fill=(160, 235, 255, 255), width=3)
    img.save(os.path.join(ROOT, 'src/main/resources/assets/crownfall/icon.png'))


if __name__ == '__main__':
    stormstone()
    save(to_img(bricks(3)), 'block/stormstone_bricks.png')
    chiseled(); ore(); skycrystal_block(); storm_crystal(); storm_cloud(); roost_top(); altar_side(); altar_top()
    item_skycrystal(); item_gale_heart(); item_crown_shard(); item_sigil()
    item_helmet(); item_chestplate(); item_leggings(); item_boots(); crownbreaker_tex()
    armor_layers(); particles(); effects(); gui(); icon()
    print('textures done')
