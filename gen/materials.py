"""Materials for entity textures. Each painter fills one face rectangle of a cube."""
import math
import numpy as np
from paint import value_noise, shade_rect

SEED = [100]


def nseed():
    SEED[0] += 1
    return SEED[0]


def noise_fill(c, x, y, w, h, base, amp=18, scale=3.0, octaves=3, alpha=255):
    if w <= 0 or h <= 0:
        return
    n = value_noise(w, h, scale, nseed(), octaves) - 0.5
    col = np.asarray(base, np.float32)[None, None, :] + n[..., None] * amp * 2
    c.rgba[y:y + h, x:x + w, :3] = col
    c.rgba[y:y + h, x:x + w, 3] = alpha


def vgrad(c, x, y, w, h, top, bottom):
    t = np.linspace(0, 1, h)[:, None, None]
    c.rgba[y:y + h, x:x + w, :3] *= 0  # reset
    c.rgba[y:y + h, x:x + w, :3] += np.asarray(top) * (1 - t) + np.asarray(bottom) * t


def mul(c, x, y, w, h, f):
    c.rgba[y:y + h, x:x + w, :3] *= f


def glow_rect(c, x, y, w, h, rgb, a=255):
    c.glow[y:y + h, x:x + w, :3] = rgb
    c.glow[y:y + h, x:x + w, 3] = a


def copy_to_glow(c, x, y, w, h, strength=1.0):
    c.glow[y:y + h, x:x + w, :3] = np.clip(c.rgba[y:y + h, x:x + w, :3] * strength, 0, 255)
    c.glow[y:y + h, x:x + w, 3] = 255


# ---------------------------------------------------------------------------------------------------------------
# metal / armor
# ---------------------------------------------------------------------------------------------------------------
def metal(base, rivets=True, brushed=True):
    def p(c, x, y, w, h, face, D, cube):
        noise_fill(c, x, y, w, h, base, amp=10, scale=2.5 * D)
        if brushed and w > 2 and h > 2:
            streak = value_noise(w, h, 1.0, nseed(), 1)
            streak = np.repeat(streak[:1, :], h, axis=0) if face in ('front', 'back', 'left', 'right') else streak
            c.rgba[y:y + h, x:x + w, :3] += (streak[..., None] - 0.5) * 14
        # top light gradient on sides
        if face in ('front', 'back', 'left', 'right') and h > 3:
            t = np.linspace(1.12, 0.82, h)[:, None, None]
            c.rgba[y:y + h, x:x + w, :3] *= t
        if face == 'top':
            mul(c, x, y, w, h, 1.12)
        if face == 'bottom':
            mul(c, x, y, w, h, 0.7)
        shade_rect(c.rgba, x, y, w, h, 1.25, 0.6, px=max(1, D // 2))
        if rivets and w >= 4 * D and h >= 4 * D:
            r = max(1, D // 2)
            for (rx, ry) in ((x + D, y + D), (x + w - D - r, y + D), (x + D, y + h - D - r), (x + w - D - r, y + h - D - r)):
                c.rgba[ry:ry + r, rx:rx + r, :3] = np.asarray(base) * 1.6
    return p


def gold(c, x, y, w, h, face, D, cube):
    noise_fill(c, x, y, w, h, (212, 166, 64), amp=14, scale=2 * D)
    if h > 2:
        t = np.linspace(1.25, 0.75, h)[:, None, None]
        c.rgba[y:y + h, x:x + w, :3] *= t
    # sparkle
    rng = np.random.default_rng(nseed())
    for _ in range(max(1, w * h // 40)):
        sx, sy = x + rng.integers(0, max(1, w)), y + rng.integers(0, max(1, h))
        c.rgba[sy, sx, :3] = (255, 236, 160)
    shade_rect(c.rgba, x, y, w, h, 1.2, 0.6, px=max(1, D // 2))


def crystal(top, bottom, glow_strength=0.85, facets=True):
    def p(c, x, y, w, h, face, D, cube):
        noise_fill(c, x, y, w, h, top, amp=8, scale=2 * D)
        if h > 1:
            t = np.linspace(0, 1, h)[:, None]
            col = np.asarray(top, np.float32) * (1 - t[..., None]) + np.asarray(bottom, np.float32) * t[..., None]
            c.rgba[y:y + h, x:x + w, :3] = col + (c.rgba[y:y + h, x:x + w, :3] - np.asarray(top)) * 0.5
        if facets and w > 2 and h > 2:
            # diagonal facet lines
            yy, xx = np.mgrid[0:h, 0:w]
            k = (xx + yy * 0.7) % (3 * D + 2)
            c.rgba[y:y + h, x:x + w, :3] = np.where((k < 1)[..., None], np.minimum(255, c.rgba[y:y + h, x:x + w, :3] * 1.35),
                                                    c.rgba[y:y + h, x:x + w, :3])
            # highlight streak
            hx = x + w // 3
            c.rgba[y:y + h, hx:hx + max(1, D // 2), :3] = np.minimum(255, c.rgba[y:y + h, hx:hx + max(1, D // 2), :3] * 1.5 + 30)
        shade_rect(c.rgba, x, y, w, h, 1.3, 0.75, px=max(1, D // 2))
        copy_to_glow(c, x, y, w, h, glow_strength)
    return p


def cloth(base, folds=True, fray=False, glow_hem=None):
    def p(c, x, y, w, h, face, D, cube):
        noise_fill(c, x, y, w, h, base, amp=7, scale=1.5 * D)
        if folds and w > 2:
            xs = np.arange(w)
            f = 0.82 + 0.18 * np.sin(xs / (2.2 * D) * math.pi + nseed() % 7)
            c.rgba[y:y + h, x:x + w, :3] *= f[None, :, None]
        if face in ('front', 'back', 'left', 'right') and h > 2:
            t = np.linspace(1.0, 0.8, h)[:, None, None]
            c.rgba[y:y + h, x:x + w, :3] *= t
        if fray and face in ('front', 'back', 'left', 'right') and h > 3 * D:
            rng = np.random.default_rng(nseed())
            for i in range(w):
                cut = rng.integers(0, 2 * D + 1)
                if cut:
                    c.rgba[y + h - cut:y + h, x + i, 3] = 0
                if glow_hem is not None:
                    gy = y + h - cut - 1
                    if gy >= y:
                        c.rgba[gy, x + i, :3] = glow_hem
                        c.glow[gy, x + i, :3] = glow_hem
                        c.glow[gy, x + i, 3] = 255
        shade_rect(c.rgba, x, y, w, h, 1.1, 0.75, px=max(1, D // 2))
    return p


def leather(c, x, y, w, h, face, D, cube):
    noise_fill(c, x, y, w, h, (78, 52, 38), amp=10, scale=1.5 * D)
    for i in range(0, h, max(2, D * 2)):
        c.rgba[y + i:y + i + 1, x:x + w, :3] *= 0.65
    shade_rect(c.rgba, x, y, w, h, 1.15, 0.7, px=1)


def blade(c, x, y, w, h, face, D, cube):
    noise_fill(c, x, y, w, h, (176, 188, 206), amp=6, scale=2 * D)
    if face in ('right', 'left', 'front', 'back') and w > 2:
        mid = x + w // 2
        c.rgba[y:y + h, mid:mid + max(1, D // 2), :3] *= 0.72  # fuller
        c.rgba[y:y + h, x:x + 1, :3] = (235, 242, 255)
        c.rgba[y:y + h, x + w - 1:x + w, :3] = (235, 242, 255)
        # faint rune glow along fuller
        for i in range(y + D, y + h - D, 3 * D):
            c.glow[i:i + D, mid:mid + max(1, D // 2), :3] = (120, 220, 255)
            c.glow[i:i + D, mid:mid + max(1, D // 2), 3] = 200
    shade_rect(c.rgba, x, y, w, h, 1.2, 0.75, px=1)


def stone(base, amp=16):
    def p(c, x, y, w, h, face, D, cube):
        noise_fill(c, x, y, w, h, base, amp=amp, scale=1.5 * D, octaves=4)
        rng = np.random.default_rng(nseed())
        for _ in range(max(1, w * h // 60)):
            sx, sy = x + rng.integers(0, max(1, w)), y + rng.integers(0, max(1, h))
            c.rgba[sy, sx, :3] *= 0.6
        if face == 'bottom':
            mul(c, x, y, w, h, 0.7)
        shade_rect(c.rgba, x, y, w, h, 1.15, 0.7, px=max(1, D // 2))
    return p


# ---------------------------------------------------------------------------------------------------------------
# sentinel specifics
# ---------------------------------------------------------------------------------------------------------------
def crown_emblem(c, cx, cy, s, col=(232, 190, 80), glow=None):
    """A small crown glyph centred at cx, cy with size s (pixels)."""
    pts = []
    base_y = cy + s // 2
    for i in range(-s // 2, s // 2 + 1):
        c.rgba[base_y:base_y + max(1, s // 6), cx + i, :3] = col
    for k in (-1, 0, 1):
        px = cx + k * (s // 3)
        height = s // 2 + (s // 4 if k == 0 else 0)
        for j in range(height):
            yy = base_y - j
            c.rgba[yy, px - (1 if j < 2 else 0):px + 1, :3] = col
    if glow:
        c.glow[cy - s // 2:cy + s // 2 + 1, cx - 1:cx + 1, :3] = glow
        c.glow[cy - s // 2:cy + s // 2 + 1, cx - 1:cx + 1, 3] = 255


def tabard(c, x, y, w, h, face, D, cube):
    cloth((58, 34, 96))(c, x, y, w, h, face, D, cube)
    if face == 'front' and w >= 6 and h >= 8:
        c.rgba[y:y + h, x:x + max(1, D // 2), :3] = (212, 166, 64)
        c.rgba[y:y + h, x + w - max(1, D // 2):x + w, :3] = (212, 166, 64)
        crown_emblem(c, x + w // 2, y + h // 3, max(5, w // 2))


def breastplate(c, x, y, w, h, face, D, cube):
    metal((112, 122, 152))(c, x, y, w, h, face, D, cube)
    if face == 'front' and w >= 8:
        # gold trim and crest
        t = max(1, D // 2)
        c.rgba[y:y + t, x:x + w, :3] = (222, 176, 72)
        c.rgba[y + h - t:y + h, x:x + w, :3] = (180, 132, 50)
        crown_emblem(c, x + w // 2, y + h // 2, max(6, w // 2), col=(236, 196, 92))


def pauldron(c, x, y, w, h, face, D, cube):
    metal((104, 114, 146))(c, x, y, w, h, face, D, cube)
    t = max(1, D // 2)
    if face in ('front', 'back', 'left', 'right'):
        c.rgba[y + h - t:y + h, x:x + w, :3] = (214, 168, 66)


def helm(c, x, y, w, h, face, D, cube):
    metal((86, 95, 124), rivets=False)(c, x, y, w, h, face, D, cube)
    if face == 'front':
        # visor slit with glowing eyes
        sy = y + int(h * 0.42)
        sh = max(1, D)
        c.rgba[sy:sy + sh, x + D:x + w - D, :3] = (12, 12, 20)
        ew = max(1, int(w * 0.18))
        for ex in (x + int(w * 0.22), x + w - int(w * 0.22) - ew):
            c.rgba[sy:sy + sh, ex:ex + ew, :3] = (150, 235, 255)
            glow_rect(c, ex, sy, ew, sh, (150, 235, 255))
        # breathing holes and nose guard
        cx = x + w // 2
        c.rgba[sy + sh:y + h - D, cx - max(1, D // 2):cx + max(1, D // 2), :3] *= 1.25
        for i in range(3):
            hy = y + h - 2 * D - i * D
            if hy > sy + sh:
                c.rgba[hy:hy + max(1, D // 2), x + 2 * D:x + 3 * D, :3] = (20, 20, 28)
                c.rgba[hy:hy + max(1, D // 2), x + w - 3 * D:x + w - 2 * D, :3] = (20, 20, 28)


def shield(c, x, y, w, h, face, D, cube):
    metal((70, 78, 104), rivets=False)(c, x, y, w, h, face, D, cube)
    if face in ('left', 'right') and w >= 8 and h >= 10:
        t = max(1, D)
        for (xx, yy, ww, hh) in ((x, y, w, t), (x, y + h - t, w, t), (x, y, t, h), (x + w - t, y, t, h)):
            c.rgba[yy:yy + hh, xx:xx + ww, :3] = (214, 168, 66)
        # violet field with crown
        c.rgba[y + t:y + h - t, x + t:x + w - t, :3] = c.rgba[y + t:y + h - t, x + t:x + w - t, :3] * 0.3 + np.array((62, 36, 104)) * 0.7
        crown_emblem(c, x + w // 2, y + h // 2, max(8, w // 2), col=(236, 196, 92), glow=None)
        cx, cy = x + w // 2, y + h // 2 - max(8, w // 2) // 2 - D
        c.rgba[cy:cy + D, cx - D // 2:cx + D // 2 + 1, :3] = (190, 140, 255)
        c.glow[cy:cy + D, cx - D // 2:cx + D // 2 + 1, :3] = (190, 140, 255)
        c.glow[cy:cy + D, cx - D // 2:cx + D // 2 + 1, 3] = 255


# ---------------------------------------------------------------------------------------------------------------
# creature materials
# ---------------------------------------------------------------------------------------------------------------
def scales(top, belly, glow_spots=None):
    def p(c, x, y, w, h, face, D, cube):
        base = belly if face == 'bottom' else top
        noise_fill(c, x, y, w, h, base, amp=9, scale=2 * D)
        if face != 'bottom':
            # scale rows
            s = max(2, 2 * D)
            yy, xx = np.mgrid[0:h, 0:w]
            off = ((yy // s) % 2) * (s // 2)
            fx = ((xx + off) % s) / s - 0.5
            fy = (yy % s) / s
            shade = 0.78 + 0.32 * np.clip(1.0 - (fx * fx * 3 + (fy - 0.25) ** 2 * 2), 0, 1)
            c.rgba[y:y + h, x:x + w, :3] *= shade[..., None]
            if face in ('left', 'right', 'front', 'back') and h > 4:
                # lighter belly gradient toward the bottom of side faces
                t = np.clip((np.arange(h) / h - 0.55) * 2.2, 0, 1)[:, None, None]
                c.rgba[y:y + h, x:x + w, :3] = c.rgba[y:y + h, x:x + w, :3] * (1 - t) + np.asarray(belly) * t
        else:
            for i in range(0, h, max(2, 2 * D)):
                c.rgba[y + i:y + i + 1, x:x + w, :3] *= 0.75
        if face == 'top' and glow_spots and w > 4:
            # glowing storm runes along the spine
            mid = x + w // 2
            for i in range(y + 2 * D, y + h - D, 4 * D):
                c.rgba[i:i + D, mid - D // 2:mid + D // 2 + 1, :3] = glow_spots
                glow_rect(c, mid - D // 2, i, D + 1 if D > 1 else 1, D, glow_spots)
        shade_rect(c.rgba, x, y, w, h, 1.12, 0.7, px=max(1, D // 2))
    return p


def wyv_head(c, x, y, w, h, face, D, cube):
    scales((44, 66, 94), (150, 168, 178))(c, x, y, w, h, face, D, cube)
    if face in ('left', 'right') and w >= 4:
        # glowing eye near the front of each side face
        ex = x + (D if face == 'right' else w - 3 * D)
        ey = y + int(h * 0.3)
        c.rgba[ey:ey + D, ex:ex + 2 * D, :3] = (150, 245, 255)
        glow_rect(c, ex, ey, 2 * D, D, (150, 245, 255))
        c.rgba[ey - max(1, D // 2):ey, ex - D:ex + 3 * D, :3] *= 0.5  # brow
    if face == 'front':
        ey = y + int(h * 0.3)
        for ex in (x + D, x + w - 3 * D):
            c.rgba[ey:ey + D, ex:ex + 2 * D, :3] = (150, 245, 255)
            glow_rect(c, ex, ey, 2 * D, D, (150, 245, 255))


def wyv_snout(c, x, y, w, h, face, D, cube):
    scales((48, 70, 98), (156, 172, 182))(c, x, y, w, h, face, D, cube)
    if face == 'top' and w > 4:
        for nx in (x + D, x + w - 2 * D):
            c.rgba[y + D:y + 2 * D, nx:nx + D, :3] = (12, 16, 24)
    if face in ('left', 'right', 'front') and h > 2:
        # teeth along the bottom edge
        for i in range(x, x + w, max(2, D)):
            c.rgba[y + h - max(1, D // 2):y + h, i:i + max(1, D // 2), :3] = (235, 230, 215)


def wyv_jaw(c, x, y, w, h, face, D, cube):
    scales((48, 70, 98), (156, 172, 182))(c, x, y, w, h, face, D, cube)
    if face in ('left', 'right', 'front'):
        for i in range(x, x + w, max(2, D)):
            c.rgba[y:y + max(1, D // 2), i:i + max(1, D // 2), :3] = (235, 230, 215)
    if face == 'top':
        noise_fill(c, x, y, w, h, (120, 40, 60), amp=10, scale=2)  # mouth


def horn(c, x, y, w, h, face, D, cube):
    noise_fill(c, x, y, w, h, (214, 204, 182), amp=10, scale=1.5 * D)
    if w > 2:
        t = np.linspace(0.75, 1.15, w)[None, :, None]
        c.rgba[y:y + h, x:x + w, :3] *= t
    for i in range(0, w, max(2, D * 2)):
        c.rgba[y:y + h, x + i:x + i + 1, :3] *= 0.8
    shade_rect(c.rgba, x, y, w, h, 1.1, 0.7, px=1)


def membrane(c, x, y, w, h, face, D, cube):
    noise_fill(c, x, y, w, h, (46, 78, 104), amp=10, scale=3 * D)
    if w > 2 and h > 2:
        # darker towards trailing edge
        t = np.linspace(1.15, 0.7, h)[:, None, None]
        c.rgba[y:y + h, x:x + w, :3] *= t
        # veins: lines radiating from the leading edge
        rng = np.random.default_rng(nseed())
        n = max(2, w // (5 * D))
        for k in range(n):
            x0 = x + int((k + 0.5) * w / n)
            drift = rng.uniform(-0.25, 0.25)
            for j in range(h):
                xx = int(x0 + drift * j)
                if x <= xx < x + w:
                    c.rgba[y + j, xx, :3] = (96, 190, 220)
                    c.glow[y + j, xx, :3] = (90, 210, 255)
                    c.glow[y + j, xx, 3] = 170
        # ragged trailing edge
        for i in range(w):
            cut = int(rng.integers(0, D * 2 + 1) if (i // (3 * D)) % 2 == 0 else rng.integers(0, D + 1))
            if cut:
                c.rgba[y + h - cut:y + h, x + i, 3] = 0
                c.glow[y + h - cut:y + h, x + i, 3] = 0


def wingbone(c, x, y, w, h, face, D, cube):
    scales((40, 60, 86), (120, 140, 150))(c, x, y, w, h, face, D, cube)


# ---------------------------------------------------------------------------------------------------------------
# shardling / wisp
# ---------------------------------------------------------------------------------------------------------------
def shell(c, x, y, w, h, face, D, cube):
    stone((58, 44, 86), amp=14)(c, x, y, w, h, face, D, cube)
    if face == 'top' and w > 6:
        # crystal cracks
        rng = np.random.default_rng(nseed())
        for _ in range(3):
            px, py = x + rng.integers(1, w - 1), y + rng.integers(1, h - 1)
            for _ in range(w // 2):
                if x <= px < x + w and y <= py < y + h:
                    c.rgba[py, px, :3] = (196, 140, 255)
                    c.glow[py, px, :3] = (196, 140, 255)
                    c.glow[py, px, 3] = 230
                px += rng.integers(-1, 2)
                py += rng.integers(-1, 2)


def shard_head(c, x, y, w, h, face, D, cube):
    shell(c, x, y, w, h, face, D, cube)
    if face == 'front':
        ey = y + int(h * 0.3)
        for ex in (x + int(w * 0.18), x + w - int(w * 0.18) - D):
            c.rgba[ey:ey + D, ex:ex + D, :3] = (255, 210, 255)
            glow_rect(c, ex, ey, D, D, (255, 200, 255))


def wisp_core(c, x, y, w, h, face, D, cube):
    yy, xx = np.mgrid[0:h, 0:w]
    d = np.sqrt(((xx - w / 2 + 0.5) / (w / 2)) ** 2 + ((yy - h / 2 + 0.5) / (h / 2)) ** 2)
    t = np.clip(d, 0, 1)[..., None]
    col = np.asarray((255, 255, 255)) * (1 - t) + np.asarray((120, 220, 255)) * t
    c.rgba[y:y + h, x:x + w, :3] = col
    c.rgba[y:y + h, x:x + w, 3] = 255
    if face == 'front':
        ey = y + int(h * 0.4)
        for ex in (x + int(w * 0.25), x + w - int(w * 0.25) - D):
            c.rgba[ey:ey + D, ex:ex + D, :3] = (40, 60, 120)
    copy_to_glow(c, x, y, w, h, 1.0)


# ---------------------------------------------------------------------------------------------------------------
# queen
# ---------------------------------------------------------------------------------------------------------------
def queen_head(c, x, y, w, h, face, D, cube):
    if face in ('front',):
        noise_fill(c, x, y, w, h, (214, 204, 236), amp=6, scale=2 * D)
        # dark hair frame on the top and sides of the face
        c.rgba[y:y + D, x:x + w, :3] = (40, 24, 62)
        c.rgba[y:y + h, x:x + D, :3] = (40, 24, 62)
        c.rgba[y:y + h, x + w - D:x + w, :3] = (40, 24, 62)
        ey = y + int(h * 0.42)
        for ex in (x + int(w * 0.2), x + w - int(w * 0.2) - 2 * D):
            c.rgba[ey - max(1, D // 2):ey, ex:ex + 2 * D, :3] = (60, 40, 90)
            c.rgba[ey:ey + D, ex:ex + 2 * D, :3] = (236, 160, 255)
            glow_rect(c, ex, ey, 2 * D, D, (236, 160, 255))
            # crystal tear line
            c.rgba[ey + D:ey + D + int(h * 0.25), ex + D:ex + D + max(1, D // 2), :3] = (190, 120, 255)
            c.glow[ey + D:ey + D + int(h * 0.25), ex + D:ex + D + max(1, D // 2), :3] = (190, 120, 255)
            c.glow[ey + D:ey + D + int(h * 0.25), ex + D:ex + D + max(1, D // 2), 3] = 200
        my = y + int(h * 0.78)
        c.rgba[my:my + max(1, D // 2), x + w // 2 - D:x + w // 2 + D, :3] = (120, 70, 140)
        shade_rect(c.rgba, x, y, w, h, 1.05, 0.85, px=1)
    else:
        hair(c, x, y, w, h, face, D, cube)


def hair(c, x, y, w, h, face, D, cube):
    noise_fill(c, x, y, w, h, (40, 24, 62), amp=8, scale=1.0 * D)
    if w > 2:
        xs = np.arange(w)
        f = 0.8 + 0.35 * (np.sin(xs * 1.3) * 0.5 + 0.5)
        c.rgba[y:y + h, x:x + w, :3] *= f[None, :, None]
        # violet sheen
        c.rgba[y:y + h, x:x + w, 2] += 18
    shade_rect(c.rgba, x, y, w, h, 1.15, 0.75, px=1)


def crown(c, x, y, w, h, face, D, cube):
    noise_fill(c, x, y, w, h, (196, 200, 214), amp=10, scale=2 * D)  # tarnished silver
    if h > 1:
        t = np.linspace(1.2, 0.75, h)[:, None, None]
        c.rgba[y:y + h, x:x + w, :3] *= t
    for i in range(x + D, x + w - D, 3 * D):
        c.rgba[y + h // 2:y + h // 2 + max(1, D // 2), i:i + D, :3] = (200, 130, 255)
        c.glow[y + h // 2:y + h // 2 + max(1, D // 2), i:i + D, :3] = (200, 130, 255)
        c.glow[y + h // 2:y + h // 2 + max(1, D // 2), i:i + D, 3] = 255
    shade_rect(c.rgba, x, y, w, h, 1.2, 0.6, px=1)


def dress(c, x, y, w, h, face, D, cube):
    cloth((64, 36, 104), folds=True)(c, x, y, w, h, face, D, cube)
    if face == 'front' and w >= 6:
        # silver lacing down the front
        cx = x + w // 2
        for i in range(y + D, y + h - D, 2 * D):
            c.rgba[i:i + max(1, D // 2), cx - D:cx + D, :3] = (186, 190, 210)


def dress_trim(c, x, y, w, h, face, D, cube):
    noise_fill(c, x, y, w, h, (176, 182, 204), amp=8, scale=2)
    t = max(1, D // 2)
    c.rgba[y:y + t, x:x + w, :3] = (225, 228, 240)
    shade_rect(c.rgba, x, y, w, h, 1.2, 0.6, px=1)


def skin(c, x, y, w, h, face, D, cube):
    noise_fill(c, x, y, w, h, (208, 196, 232), amp=6, scale=2 * D)
    shade_rect(c.rgba, x, y, w, h, 1.08, 0.82, px=1)


MATERIALS = {
    # sentinel
    'belt': metal((70, 56, 44), rivets=True, brushed=False),
    'plate': metal((86, 95, 124)),
    'plate_dark': metal((58, 63, 84)),
    'breastplate': breastplate,
    'pauldron': pauldron,
    'helm': helm,
    'gold': gold,
    'tabard': tabard,
    'cape': cloth((54, 30, 90), fray=True),
    'leather': leather,
    'blade': blade,
    'shield': shield,
    # crystals
    'crystal': crystal((214, 160, 255), (120, 64, 214)),
    'crystal_violet': crystal((226, 176, 255), (128, 70, 220)),
    'crystal_ice': crystal((210, 248, 255), (110, 180, 240)),
    'crystal_cyan': crystal((200, 250, 255), (70, 190, 240)),
    # shardling / wisp
    'shell': shell,
    'shell_dark': stone((40, 30, 60)),
    'shard_head': shard_head,
    'leg': stone((70, 54, 100)),
    'wisp_core': wisp_core,
    'wisp_tail': crystal((200, 240, 255), (120, 160, 255), glow_strength=0.9, facets=False),
    # wyvern
    'wyv_body': scales((42, 62, 90), (146, 164, 176), glow_spots=(120, 230, 255)),
    'wyv_head': wyv_head,
    'wyv_snout': wyv_snout,
    'wyv_jaw': wyv_jaw,
    'wyv_wingbone': wingbone,
    'membrane': membrane,
    'horn': horn,
    # queen
    'queen_head': queen_head,
    'hair': hair,
    'crown': crown,
    'dress': dress,
    'dress_trim': dress_trim,
    'robe': cloth((44, 24, 74)),
    'robe_hem': cloth((40, 22, 70), fray=True, glow_hem=(200, 130, 255)),
    'queen_skin': skin,
}
