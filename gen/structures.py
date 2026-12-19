"""Builds the Storm Spire and Crystal Islet structure templates (.nbt)."""
import gzip
import io
import math
import os
import struct

import numpy as np

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'src/main/resources/data/crownfall/structure')
DATA_VERSION = 3955  # Minecraft 1.21.1


# ---- minimal NBT writer -----------------------------------------------------------------------------------------------
class Byte(int): pass
class Int(int): pass
class Float(float): pass
class Double(float): pass


class NList:
    def __init__(self, tag, items):
        self.tag, self.items = tag, items


def tag_id(v):
    if isinstance(v, Byte): return 1
    if isinstance(v, Int): return 3
    if isinstance(v, Float): return 5
    if isinstance(v, Double): return 6
    if isinstance(v, str): return 8
    if isinstance(v, NList): return 9
    if isinstance(v, dict): return 10
    if isinstance(v, int): return 3
    if isinstance(v, float): return 6
    raise TypeError(type(v))


def wpayload(buf, v):
    t = tag_id(v)
    if t == 1: buf.write(struct.pack('>b', v))
    elif t == 3: buf.write(struct.pack('>i', v))
    elif t == 5: buf.write(struct.pack('>f', v))
    elif t == 6: buf.write(struct.pack('>d', v))
    elif t == 8:
        b = v.encode('utf-8'); buf.write(struct.pack('>H', len(b))); buf.write(b)
    elif t == 9:
        buf.write(struct.pack('>b', v.tag if v.items else 0)); buf.write(struct.pack('>i', len(v.items)))
        for it in v.items: wpayload(buf, it)
    elif t == 10:
        for k, val in v.items():
            buf.write(struct.pack('>b', tag_id(val)))
            kb = k.encode('utf-8'); buf.write(struct.pack('>H', len(kb))); buf.write(kb)
            wpayload(buf, val)
        buf.write(b'\x00')


def write_nbt(path, root):
    buf = io.BytesIO()
    buf.write(b'\x0a\x00\x00')
    wpayload(buf, root)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with gzip.open(path, 'wb') as fh:
        fh.write(buf.getvalue())


class Template:
    def __init__(self, sx, sy, sz):
        self.size = (sx, sy, sz)
        self.blocks = {}
        self.extra = {}
        self.entities = []

    def set(self, x, y, z, name, props=None, nbt=None):
        if 0 <= x < self.size[0] and 0 <= y < self.size[1] and 0 <= z < self.size[2]:
            key = (name, tuple(sorted((props or {}).items())))
            self.blocks[(x, y, z)] = key
            if nbt:
                self.extra[(x, y, z)] = nbt
            else:
                self.extra.pop((x, y, z), None)

    def get(self, x, y, z):
        return self.blocks.get((x, y, z), (None,))[0]

    def entity(self, x, y, z, eid, extra=None):
        nbt = {'id': eid, 'PersistenceRequired': Byte(1)}
        if extra: nbt.update(extra)
        self.entities.append({'pos': NList(6, [Double(x), Double(y), Double(z)]),
                              'blockPos': NList(3, [Int(int(math.floor(x))), Int(int(math.floor(y))), Int(int(math.floor(z)))]),
                              'nbt': nbt})

    def save(self, path):
        palette, index, blocks = [], {}, []
        for pos, key in sorted(self.blocks.items()):
            if key not in index:
                index[key] = len(palette)
                entry = {'Name': key[0]}
                if key[1]:
                    entry['Properties'] = {k: v for k, v in key[1]}
                palette.append(entry)
            b = {'state': Int(index[key]), 'pos': NList(3, [Int(pos[0]), Int(pos[1]), Int(pos[2])])}
            if pos in self.extra:
                b['nbt'] = self.extra[pos]
            blocks.append(b)
        write_nbt(path, {
            'DataVersion': Int(DATA_VERSION),
            'size': NList(3, [Int(s) for s in self.size]),
            'palette': NList(10, palette),
            'blocks': NList(10, blocks),
            'entities': NList(10, self.entities),
        })
        print('%s: %d blocks, %d palette, %d entities' % (os.path.relpath(path, ROOT), len(blocks), len(palette), len(self.entities)))


C = 'crownfall:'
STONE, BRICKS, CHISELED, ORE = C + 'stormstone', C + 'stormstone_bricks', C + 'chiseled_stormstone', C + 'skycrystal_ore'
SKYBLOCK, CRYSTAL, CLOUD = C + 'skycrystal_block', C + 'storm_crystal', C + 'storm_cloud'


def crystal(t, x, y, z, facing='up'):
    t.set(x, y, z, CRYSTAL, {'facing': facing, 'waterlogged': 'false'})


def island(t, cx, cz, top_y, radius, depth, rng, ore_chance=0.04, surface=STONE):
    """An upside-down cone of stormstone with a flat top at top_y."""
    sx, sy, sz = t.size
    for x in range(sx):
        for z in range(sz):
            dx, dz = x - cx, z - cz
            dist = math.sqrt(dx * dx + dz * dz)
            ang = math.atan2(dz, dx)
            wobble = 1.0 + 0.12 * math.sin(ang * 3 + rng.uniform(0, 0.3)) + 0.08 * math.sin(ang * 7)
            r_top = radius * wobble
            if dist > r_top:
                continue
            # depth below the top at this distance (deeper toward the centre, jagged)
            frac = 1.0 - dist / r_top
            local_depth = int(round(depth * (frac ** 0.6) + rng.uniform(0, 1.5)))
            bottom = max(0, top_y - max(1, local_depth))
            for y in range(bottom, top_y + 1):
                block = surface if y == top_y else STONE
                if y < top_y and rng.random() < ore_chance:
                    block = ORE
                t.set(x, y, z, block)
            # hanging crystals under the island
            if bottom > 0 and rng.random() < 0.06:
                crystal(t, x, bottom - 1, z, 'down')


def clouds(t, cx, cz, y0, r_in, r_out, rng, density=0.5):
    n = np.random.default_rng(int(rng.integers(0, 1 << 30)))
    for x in range(t.size[0]):
        for z in range(t.size[2]):
            dist = math.hypot(x - cx, z - cz)
            if r_in <= dist <= r_out:
                for y in range(y0 - 2, y0 + 2):
                    if t.get(x, y, z) is None and n.random() < density * (1 - abs(y - y0) / 3.0) * (1 - abs(dist - (r_in + r_out) / 2) / ((r_out - r_in) / 2 + 0.01)):
                        t.set(x, y, z, CLOUD)


def storm_spire():
    rng = np.random.default_rng(2024)
    t = Template(41, 48, 41)
    CX, CZ, TOP = 20, 20, 15
    island(t, CX, CZ, TOP, 17.5, 15, rng)
    # plaza: bricks with chiseled rings
    for x in range(41):
        for z in range(41):
            dist = math.hypot(x - CX, z - CZ)
            if t.get(x, TOP, z) is None:
                continue
            if dist <= 12.5:
                block = BRICKS
                if abs(dist - 6.5) < 0.55 or abs(dist - 12) < 0.5 or dist < 1.6:
                    block = CHISELED
                t.set(x, TOP, z, block)
            elif rng.random() < 0.08:
                crystal(t, x, TOP + 1, z, 'up')
            elif rng.random() < 0.05:
                t.set(x, TOP, z, ORE)
    # the Wyvern Roost at the centre
    t.set(CX, TOP + 1, CZ, C + 'wyvern_roost')
    # spire tower on the north side
    SX, SZ = 20, 7
    for y in range(TOP + 1, TOP + 27):
        h = y - TOP
        r = 3.6 - h * 0.08
        for x in range(SX - 5, SX + 6):
            for z in range(SZ - 5, SZ + 6):
                d = math.hypot(x - SX, z - SZ)
                if d <= r:
                    block = BRICKS
                    if h % 7 == 0:
                        block = CHISELED
                    elif d > r - 1 and rng.random() < 0.06:
                        block = ORE
                    t.set(x, y, z, block)
    # crystal crown on top of the spire
    top_y = TOP + 27
    for (dx, dz, hh) in ((0, 0, 6), (1, 0, 4), (-1, 0, 4), (0, 1, 3), (0, -1, 5)):
        for k in range(hh):
            t.set(SX + dx, top_y + k, SZ + dz, SKYBLOCK)
        crystal(t, SX + dx, top_y + hh, SZ + dz, 'up')
    for (dx, dz, f) in ((2, 0, 'east'), (-2, 0, 'west'), (0, 2, 'south'), (0, -2, 'north')):
        crystal(t, SX + dx, top_y + 1, SZ + dz, f)
    # door arch facing the plaza with a loot chest inside the niche
    for y in range(TOP + 1, TOP + 4):
        t.set(SX, y, SZ + 3, None) if False else None
    t.blocks.pop((SX, TOP + 1, SZ + 3), None)
    t.blocks.pop((SX, TOP + 2, SZ + 3), None)
    t.set(SX, TOP + 1, SZ + 3, 'minecraft:chest', {'facing': 'south', 'type': 'single', 'waterlogged': 'false'},
          nbt={'id': 'minecraft:chest', 'LootTable': 'crownfall:chests/storm_spire'})
    t.set(SX, TOP + 3, SZ + 4, 'minecraft:soul_lantern', {'hanging': 'false', 'waterlogged': 'false'})
    # ruined pillars around the plaza
    for i in range(7):
        ang = math.radians(i * (360 / 7) + 25)
        px, pz = int(round(CX + math.cos(ang) * 14)), int(round(CZ + math.sin(ang) * 14))
        if math.hypot(px - SX, pz - SZ) < 6:
            continue
        height = int(rng.integers(3, 8))
        for y in range(TOP + 1, TOP + 1 + height):
            t.set(px, y, pz, CHISELED if y == TOP + 1 or y == TOP + height else BRICKS)
        if height >= 5:
            t.set(px, TOP + 1 + height, pz, 'minecraft:soul_lantern', {'hanging': 'false', 'waterlogged': 'false'})
        else:
            crystal(t, px, TOP + 1 + height, pz, 'up')
        # fallen rubble
        for _ in range(3):
            rx, rz = px + int(rng.integers(-2, 3)), pz + int(rng.integers(-2, 3))
            if t.get(rx, TOP, rz) is not None and t.get(rx, TOP + 1, rz) is None and math.hypot(rx - CX, rz - CZ) > 9:
                t.set(rx, TOP + 1, rz, BRICKS if rng.random() < 0.6 else STONE)
    # cloud skirts
    clouds(t, CX, CZ, TOP - 3, 14, 21, rng, 0.55)
    clouds(t, CX, CZ, TOP - 9, 7, 14, rng, 0.35)
    # guards
    t.entity(13.5, TOP + 1, 17.5, 'crownfall:crowned_sentinel')
    t.entity(27.5, TOP + 1, 17.5, 'crownfall:crowned_sentinel')
    t.entity(20.5, TOP + 1, 12.5, 'crownfall:crowned_sentinel')
    t.entity(8.5, TOP + 1, 26.5, 'crownfall:shardling')
    t.entity(9.5, TOP + 1, 27.5, 'crownfall:shardling')
    t.entity(31.5, TOP + 1, 25.5, 'crownfall:shardling')
    t.entity(26.5, TOP + 4, 32.5, 'crownfall:crystal_wisp')
    t.save(os.path.join(OUT, 'storm_spire/main.nbt'))


def crystal_islet():
    rng = np.random.default_rng(77)
    t = Template(19, 14, 19)
    CX, CZ, TOP = 9, 9, 8
    island(t, CX, CZ, TOP, 7.5, 8, rng, ore_chance=0.12)
    for x in range(19):
        for z in range(19):
            if t.get(x, TOP, z) == STONE:
                r = rng.random()
                if r < 0.18:
                    t.set(x, TOP, z, ORE)
                elif r < 0.30:
                    crystal(t, x, TOP + 1, z, 'up')
    for k in range(4):
        t.set(CX, TOP + 1 + k, CZ, SKYBLOCK)
    crystal(t, CX, TOP + 5, CZ, 'up')
    clouds(t, CX, CZ, TOP - 2, 6, 10, rng, 0.5)
    t.entity(6.5, TOP + 1, 9.5, 'crownfall:shardling')
    t.entity(12.5, TOP + 1, 7.5, 'crownfall:shardling')
    t.entity(9.5, TOP + 4, 13.5, 'crownfall:crystal_wisp')
    t.save(os.path.join(OUT, 'crystal_islet/main.nbt'))


if __name__ == '__main__':
    storm_spire()
    crystal_islet()
