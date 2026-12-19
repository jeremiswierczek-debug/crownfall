"""Procedural texture painting helpers for Crownfall."""
import numpy as np
from PIL import Image

RNG = np.random.default_rng(1337)


def value_noise(w, h, scale, seed=0, octaves=3):
    rng = np.random.default_rng(seed)
    out = np.zeros((h, w), np.float32)
    amp, total = 1.0, 0.0
    s = scale
    for _ in range(octaves):
        gw, gh = max(2, int(w / s) + 2), max(2, int(h / s) + 2)
        grid = rng.random((gh, gw)).astype(np.float32)
        ys = np.linspace(0, (h - 1) / s, h)
        xs = np.linspace(0, (w - 1) / s, w)
        y0 = np.floor(ys).astype(int); x0 = np.floor(xs).astype(int)
        fy = (ys - y0)[:, None]; fx = (xs - x0)[None, :]
        fy = fy * fy * (3 - 2 * fy); fx = fx * fx * (3 - 2 * fx)
        a = grid[y0][:, x0]; b = grid[y0][:, x0 + 1]
        c = grid[y0 + 1][:, x0]; d = grid[y0 + 1][:, x0 + 1]
        out += amp * (a * (1 - fx) * (1 - fy) + b * fx * (1 - fy) + c * (1 - fx) * fy + d * fx * fy)
        total += amp
        amp *= 0.5
        s = max(1.0, s / 2)
    return out / total


class Canvas:
    def __init__(self, w, h):
        self.w, self.h = w, h
        self.rgba = np.zeros((h, w, 4), np.float32)
        self.glow = np.zeros((h, w, 4), np.float32)

    def save(self, path, glow_path=None):
        Image.fromarray(np.clip(self.rgba, 0, 255).astype(np.uint8), 'RGBA').save(path)
        if glow_path:
            Image.fromarray(np.clip(self.glow, 0, 255).astype(np.uint8), 'RGBA').save(glow_path)


def lerp(a, b, t):
    a = np.asarray(a, np.float32); b = np.asarray(b, np.float32)
    t = np.asarray(t, np.float32)
    if t.ndim:
        t = t[..., None]
    return a + (b - a) * t


def shade_rect(arr, x, y, w, h, light=1.12, dark=0.72, px=1):
    """Bevel: lighter top/left edge, darker bottom/right edge."""
    if w <= 2 * px or h <= 2 * px:
        return
    r = arr[y:y + h, x:x + w, :3]
    r[:px, :] *= light
    r[:, :px] *= light
    r[-px:, :] *= dark
    r[:, -px:] *= dark


def put(arr, x, y, w, h, rgb, alpha=255):
    arr[y:y + h, x:x + w, :3] = rgb
    arr[y:y + h, x:x + w, 3] = alpha
