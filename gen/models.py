"""Crownfall entity models, textures and animations."""
import os
from modelgen import C, P, mirror_x, pack, paint_model, java_model, wave, spin

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAVA = os.path.join(ROOT, 'src/main/java/com/crownfall/client/model')
TEX = os.path.join(ROOT, 'src/main/resources/assets/crownfall/textures/entity')


def build(cls, entity_cls, entity_import, name, root, uv_width, D, fields, setup, anims):
    th = pack(root, uv_width)
    os.makedirs(TEX, exist_ok=True)
    paint_model(root, uv_width, th, D, os.path.join(TEX, name + '.png'), os.path.join(TEX, name + '_glow.png'))
    with open(os.path.join(JAVA, cls + '.java'), 'w') as fh:
        fh.write(java_model(cls, entity_cls, entity_import, name, root, uv_width, th, fields, setup, anims))
    print('%-22s uv %dx%d  texture %dx%d' % (cls, uv_width, th, uv_width * D, th * D))


# =====================================================================================================================
# Crowned Sentinel
# =====================================================================================================================
def sentinel():
    leg_r = P('leg_r', (-2.2, 0, 0), cubes=[
        C((-2, 0, -2), (4, 14, 4), 'plate_dark'),
        C((-2.5, 5, -2.6), (5, 5, 1), 'plate'),
        C((-2.5, 11, -3), (5, 3, 5), 'plate'),
    ])
    sword = P('sword', (0, 9.5, -0.5), (95, 0, 0), cubes=[
        C((-0.5, -2, -0.5), (1, 4, 1), 'leather'),
        C((-1, 2, -1), (2, 1, 2), 'gold'),
        C((-3, -3, -1), (6, 1, 2), 'gold'),
        C((-1, -19, -0.5), (2, 16, 1), 'blade'),
    ])
    arm_r = P('arm_r', (-6.5, -10, 0), cubes=[
        C((-2, -1, -2), (4, 11, 4), 'plate_dark'),
        C((-2.5, 6, -2.5), (5, 5, 5), 'plate'),
    ], children=[sword])
    arm_l = P('arm_l', (6.5, -10, 0), cubes=[
        C((-2, -1, -2), (4, 11, 4), 'plate_dark'),
        C((-2.5, 6, -2.5), (5, 5, 5), 'plate'),
    ], children=[P('shield', (2.6, 5, 0), (0, 0, 0), cubes=[C((0, -7, -5), (1, 14, 10), 'shield')])])
    spikes = [
        C((-0.5, -13, -4.6), (1, 3, 1), 'gold'), C((-3.6, -12, -4.6), (1, 2, 1), 'gold'), C((2.6, -12, -4.6), (1, 2, 1), 'gold'),
        C((3.6, -12, -0.5), (1, 2, 1), 'gold'), C((-4.6, -12, -0.5), (1, 2, 1), 'gold'), C((-0.5, -12, 3.6), (1, 2, 1), 'gold'),
        C((-1, -10.6, -4.9), (2, 2, 1), 'crystal'),
    ]
    head = P('head', (0, -12, 0), cubes=[C((-4, -9, -4), (8, 9, 8), 'helm'), C((-4.5, -10, -4.5), (9, 2, 9), 'gold')] + spikes)
    torso = P('torso', (0, -1, 0), cubes=[
        C((-5, -12, -3), (10, 12, 6), 'plate'),
        C((-4.5, -11.5, -3.7), (9, 7, 1), 'breastplate'),
    ], children=[
        head,
        P('pauldron_r', (-5, -11, 0), (0, 0, 12), cubes=[C((-4, -2.5, -3.5), (5, 4, 7), 'pauldron')]),
        P('pauldron_l', (5, -11, 0), (0, 0, -12), cubes=[C((-1, -2.5, -3.5), (5, 4, 7), 'pauldron')]),
        arm_r, arm_l,
        P('cape', (0, -11.5, 3.2), (6, 0, 0), cubes=[C((-5, 0, 0), (10, 21, 1), 'cape')]),
    ])
    hips = P('hips', (0, -14, 0), cubes=[C((-4.5, -2, -2.5), (9, 3, 5), 'belt')], children=[
        leg_r, mirror_x(leg_r),
        P('tabard', (0, 1, -2.6), cubes=[C((-3.5, 0, -0.5), (7, 9, 1), 'tabard')]),
        torso,
    ])
    root = P('root', (0, 24, 0), children=[hips])

    anims = {
        'WALK': dict(length=1.0, loop=True, bones={
            'leg_r': {'rot': wave(1.0, (28, 0, 0))},
            'leg_l': {'rot': wave(1.0, (-28, 0, 0))},
            'arm_r': {'rot': wave(1.0, (-12, 0, 0))},
            'arm_l': {'rot': wave(1.0, (12, 0, 0))},
            'hips': {'pos': wave(1.0, (0, 0.6, 0), phase=0.25, cycles=2)},
            'cape': {'rot': wave(1.0, (6, 0, 0), offset=(8, 0, 0), cycles=2)},
            'tabard': {'rot': wave(1.0, (-10, 0, 0))},
        }),
        'IDLE': dict(length=4.0, loop=True, bones={
            'torso': {'rot': wave(4.0, (1.5, 0, 0))},
            'head': {'rot': wave(4.0, (-2, 3, 0), phase=0.2)},
            'cape': {'rot': wave(4.0, (3, 0, 2), phase=0.1, offset=(2, 0, 0))},
            'arm_r': {'rot': wave(4.0, (2, 0, 1.5))},
            'arm_l': {'rot': wave(4.0, (-2, 0, -1.5))},
        }),
        'ATTACK': dict(length=0.7, bones={
            'arm_r': {'rot': [(0, (0, 0, 0)), (0.18, (-150, 0, 12)), (0.32, (-25, 0, -12)), (0.7, (0, 0, 0))]},
            'torso': {'rot': [(0, (0, 0, 0)), (0.18, (-6, 22, 0)), (0.32, (6, -16, 0)), (0.7, (0, 0, 0))]},
            'arm_l': {'rot': [(0, (0, 0, 0)), (0.2, (-20, 0, -8)), (0.7, (0, 0, 0))]},
        }),
    }
    setup = '''        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD;
        this.animateWalk(WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);
        this.animate(entity.idleAnimation, IDLE, ageInTicks);
        this.animate(entity.attackAnimation, ATTACK, ageInTicks);'''
    build('CrownedSentinelModel', 'CrownedSentinel', 'com.crownfall.entity.CrownedSentinel', 'crowned_sentinel',
          root, 128, 2, ['head'], setup, anims)


# =====================================================================================================================
# Shardling
# =====================================================================================================================
def shardling():
    legs = []
    for i, (z, yaw) in enumerate(((-3, -32), (0, 0), (3, 32))):
        r = P('leg_r%d' % (i + 1), (-3.5, -6, z), (0, yaw, -52), cubes=[C((-7, -0.5, -0.5), (7, 1, 1), 'leg')])
        legs.append(r)
        legs.append(mirror_x(r))
    head = P('head', (0, -0.5, -5), cubes=[C((-3, -2, -4), (6, 4, 4), 'shard_head')], children=[
        P('mandible_r', (-1.6, 1.2, -3.6), (0, 20, 0), cubes=[C((-0.5, -0.5, -2.5), (1, 1, 3), 'crystal')]),
        P('mandible_l', (1.6, 1.2, -3.6), (0, -20, 0), cubes=[C((-0.5, -0.5, -2.5), (1, 1, 3), 'crystal')]),
    ])
    body = P('body', (0, -5, 0), cubes=[
        C((-4, -3, -5), (8, 5, 10), 'shell'),
        C((-3.5, 2, -4), (7, 1, 8), 'shell_dark'),
    ], children=[
        head,
        P('crystal_a', (0, -3, -1), (-12, 0, 8), cubes=[C((-1.5, -6, -1.5), (3, 6, 3), 'crystal')]),
        P('crystal_b', (-2.5, -3, 2), (15, 0, -28), cubes=[C((-1, -5, -1), (2, 5, 2), 'crystal')]),
        P('crystal_c', (2.6, -3, 1), (8, 0, 30), cubes=[C((-1, -4, -1), (2, 4, 2), 'crystal')]),
        P('crystal_d', (0.5, -3, 3.8), (35, 0, 6), cubes=[C((-1, -3, -1), (2, 3, 2), 'crystal')]),
    ])
    root = P('root', (0, 24, 0), children=[body] + legs)
    walk = {'body': {'pos': wave(0.5, (0, 0.4, 0), cycles=2)}}
    for i in range(3):
        ph = 0.0 if i % 2 == 0 else 0.5
        walk['leg_r%d' % (i + 1)] = {'rot': wave(0.5, (0, 16, 10), phase=ph)}
        walk['leg_l%d' % (i + 1)] = {'rot': wave(0.5, (0, 16, -10), phase=ph + 0.5)}
    anims = {
        'WALK': dict(length=0.5, loop=True, bones=walk),
        'IDLE': dict(length=2.0, loop=True, bones={
            'body': {'pos': wave(2.0, (0, 0.25, 0))},
            'crystal_a': {'rot': wave(2.0, (0, 0, 3))},
            'crystal_b': {'rot': wave(2.0, (0, 0, -3), phase=0.3)},
            'mandible_r': {'rot': wave(2.0, (0, 8, 0), cycles=2)},
            'mandible_l': {'rot': wave(2.0, (0, -8, 0), cycles=2)},
        }),
        'BITE': dict(length=0.4, bones={
            'head': {'rot': [(0, (0, 0, 0)), (0.1, (-22, 0, 0)), (0.2, (15, 0, 0)), (0.4, (0, 0, 0))]},
            'mandible_r': {'rot': [(0, (0, 0, 0)), (0.1, (0, 30, 0)), (0.2, (0, -15, 0)), (0.4, (0, 0, 0))]},
            'mandible_l': {'rot': [(0, (0, 0, 0)), (0.1, (0, -30, 0)), (0.2, (0, 15, 0)), (0.4, (0, 0, 0))]},
        }),
    }
    setup = '''        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD * 0.5F;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD * 0.5F;
        this.animateWalk(WALK, limbSwing, limbSwingAmount, 3.0F, 4.0F);
        this.animate(entity.idleAnimation, IDLE, ageInTicks);
        this.animate(entity.biteAnimation, BITE, ageInTicks);'''
    build('ShardlingModel', 'Shardling', 'com.crownfall.entity.Shardling', 'shardling', root, 64, 4, ['head'], setup, anims)


# =====================================================================================================================
# Crystal Wisp
# =====================================================================================================================
def wisp():
    orbit = P('orbit', (0, 0, 0), children=[
        P('frag_a', (5, 0, 0), (0, 0, 18), cubes=[C((-1, -3, -1), (2, 6, 2), 'crystal_ice')]),
        P('frag_b', (-5, 0.5, 0), (0, 0, -18), cubes=[C((-1, -3, -1), (2, 6, 2), 'crystal_ice')]),
        P('frag_c', (0, -0.5, 5), (18, 0, 0), cubes=[C((-1, -2.5, -1), (2, 5, 2), 'crystal_violet')]),
        P('frag_d', (0, 1, -5), (-18, 0, 0), cubes=[C((-1, -2.5, -1), (2, 5, 2), 'crystal_violet')]),
    ])
    core = P('core', (0, -9, 0), cubes=[C((-2.5, -2.5, -2.5), (5, 5, 5), 'wisp_core')], children=[
        orbit,
        P('crown_frag', (0, -4, 0), (0, 45, 0), cubes=[C((-1, -4, -1), (2, 4, 2), 'crystal_violet')]),
        P('tail1', (0, 2.5, 0), cubes=[C((-1.5, 0, -1.5), (3, 3, 3), 'wisp_tail')], children=[
            P('tail2', (0, 3, 0), cubes=[C((-1, 0, -1), (2, 3, 2), 'wisp_tail')], children=[
                P('tail3', (0, 3, 0), cubes=[C((-0.5, 0, -0.5), (1, 2, 1), 'wisp_tail')])])]),
    ])
    root = P('root', (0, 24, 0), children=[core])
    anims = {
        'IDLE': dict(length=4.0, loop=True, bones={
            'orbit': {'rot': spin(4.0, (0, 360, 0))},
            'crown_frag': {'rot': spin(4.0, (0, -360, 0))},
            'core': {'pos': wave(4.0, (0, 1.0, 0), cycles=2)},
            'tail1': {'rot': wave(4.0, (10, 0, 8), cycles=2)},
            'tail2': {'rot': wave(4.0, (12, 0, 10), cycles=2, phase=0.15)},
            'tail3': {'rot': wave(4.0, (15, 0, 12), cycles=2, phase=0.3)},
        }),
        'SHOOT': dict(length=0.5, bones={
            'core': {'scale': [(0, (1, 1, 1)), (0.12, (1.35, 1.35, 1.35)), (0.5, (1, 1, 1))]},
            'orbit': {'scale': [(0, (1, 1, 1)), (0.1, (0.7, 1, 0.7)), (0.25, (1.25, 1, 1.25)), (0.5, (1, 1, 1))]},
        }),
    }
    setup = '''        this.animate(entity.idleAnimation, IDLE, ageInTicks);
        this.animate(entity.shootAnimation, SHOOT, ageInTicks);'''
    build('CrystalWispModel', 'CrystalWisp', 'com.crownfall.entity.CrystalWisp', 'crystal_wisp', root, 64, 4, [], setup, anims)


# =====================================================================================================================
# Galeborn Wyvern
# =====================================================================================================================
def wyvern():
    horn_r = P('horn_r', (-2.5, -3.5, 0), (28, -18, 0), cubes=[C((-1, -1, 0), (2, 2, 9), 'horn')])
    head = P('head', (0, -0.5, -6.5), (10, 0, 0), cubes=[
        C((-4, -4, -6), (8, 6, 7), 'wyv_head'),
        C((-2.5, -2.5, -12), (5, 4, 6), 'wyv_snout'),
    ], children=[
        horn_r, mirror_x(horn_r),
        P('crown', (0, -4, -2), cubes=[
            C((-4.5, -1, -3.5), (9, 2, 7), 'gold'),
            C((-0.5, -4, -3.7), (1, 3, 1), 'gold'), C((-3.5, -3, -3.7), (1, 2, 1), 'gold'), C((2.5, -3, -3.7), (1, 2, 1), 'gold'),
            C((-1, -2.5, -4.2), (2, 2, 1), 'crystal_cyan'),
        ]),
        P('jaw', (0, 1.5, -5), cubes=[C((-2.5, 0, -7), (5, 2, 7), 'wyv_jaw')]),
    ])
    neck = P('neck1', (0, -1, -12), (-15, 0, 0), cubes=[C((-3.5, -3.5, -8), (7, 7, 8), 'wyv_body'), C((-0.5, -5.5, -7), (1, 2, 5), 'horn')], children=[
        P('neck2', (0, 0, -7.5), (10, 0, 0), cubes=[C((-3, -3, -7), (6, 6, 7), 'wyv_body')], children=[head])])
    wing_r = P('wing_r', (-6, -4, -7), cubes=[
        C((-18, -1.5, -1.5), (18, 3, 3), 'wyv_wingbone'),
        C((-18, 0, 1.5), (18, 0, 15), 'membrane'),
    ], children=[P('wing_r_tip', (-18, 0, 0), cubes=[
        C((-20, -1, -1), (20, 2, 2), 'wyv_wingbone'),
        C((-20, 0, 1), (20, 0, 13), 'membrane'),
        C((-1.5, -2.5, -1.5), (2, 3, 2), 'horn'),
    ])])
    tail = P('tail1', (0, -1, 10), cubes=[C((-4, -3.5, 0), (8, 7, 10), 'wyv_body')], children=[
        P('tail2', (0, 0, 9.5), cubes=[C((-3, -2.5, 0), (6, 5, 10), 'wyv_body')], children=[
            P('tail3', (0, 0, 9.5), cubes=[C((-2, -2, 0), (4, 4, 10), 'wyv_body')], children=[
                P('tail4', (0, 0, 9.5), cubes=[C((-1.5, -1.5, 0), (3, 3, 8), 'wyv_body'), C((-5, 0, 3), (10, 0, 7), 'membrane')])])])])
    leg_r = P('leg_r', (-4.5, 3, 4), cubes=[C((-2, -1, -3), (4, 7, 6), 'wyv_body')], children=[
        P('foot_r', (0, 6, 0), cubes=[C((-2, 0, -4), (4, 3, 6), 'wyv_body'), C((-2, 2, -5.5), (4, 1, 2), 'horn')])])
    body = P('body', (0, -14, 0), cubes=[
        C((-6, -5, -12), (12, 10, 22), 'wyv_body'),
        C((-0.5, -8, -10), (1, 3, 4), 'horn'), C((-0.5, -8, -3), (1, 3, 4), 'horn'), C((-0.5, -7.5, 4), (1, 3, 4), 'horn'),
    ], children=[neck, wing_r, mirror_x(wing_r), tail, leg_r, mirror_x(leg_r)])
    root = P('root', (0, 24, 0), children=[body])

    def tailsway(length, amp, cycles=1):
        return {
            'tail1': {'rot': wave(length, (0, amp, 0), cycles=cycles)},
            'tail2': {'rot': wave(length, (0, amp * 1.2, 0), cycles=cycles, phase=0.12)},
            'tail3': {'rot': wave(length, (0, amp * 1.4, 0), cycles=cycles, phase=0.24)},
            'tail4': {'rot': wave(length, (0, amp * 1.6, 0), cycles=cycles, phase=0.36)},
        }

    fly = {
        'wing_l': {'rot': wave(1.0, (0, 0, -34), offset=(0, 0, -2))},
        'wing_r': {'rot': wave(1.0, (0, 0, 34), offset=(0, 0, 2))},
        'wing_l_tip': {'rot': wave(1.0, (0, 0, -24), phase=0.1)},
        'wing_r_tip': {'rot': wave(1.0, (0, 0, 24), phase=0.1)},
        'body': {'pos': wave(1.0, (0, -1.5, 0))},
        'neck1': {'rot': wave(1.0, (4, 0, 0), phase=0.25)},
        'leg_r': {'rot': [(0, (55, 0, 0)), (1.0, (55, 0, 0))]},
        'leg_l': {'rot': [(0, (55, 0, 0)), (1.0, (55, 0, 0))]},
        'foot_r': {'rot': [(0, (35, 0, 0)), (1.0, (35, 0, 0))]},
        'foot_l': {'rot': [(0, (35, 0, 0)), (1.0, (35, 0, 0))]},
    }
    fly.update(tailsway(1.0, 6))
    anims = {
        'FLY': dict(length=1.0, loop=True, bones=fly),
        'DIVE': dict(length=0.5, loop=True, bones={
            'wing_l': {'rot': wave(0.5, (0, 2, 2), cycles=2, offset=(0, -55, 12))},
            'wing_r': {'rot': wave(0.5, (0, -2, -2), cycles=2, offset=(0, 55, -12))},
            'wing_l_tip': {'rot': [(0, (0, -70, 0)), (0.5, (0, -70, 0))]},
            'wing_r_tip': {'rot': [(0, (0, 70, 0)), (0.5, (0, 70, 0))]},
            'neck1': {'rot': [(0, (12, 0, 0)), (0.5, (12, 0, 0))]},
            'leg_r': {'rot': [(0, (70, 0, 0)), (0.5, (70, 0, 0))]},
            'leg_l': {'rot': [(0, (70, 0, 0)), (0.5, (70, 0, 0))]},
            'tail1': {'rot': wave(0.5, (0, 3, 0), cycles=2)},
        }),
        'GROUNDED': dict(length=2.0, loop=True, bones={
            'body': {'pos': [(0, (0, -2, 0)), (1.0, (0, -2.6, 0)), (2.0, (0, -2, 0))]},
            'wing_l': {'rot': wave(2.0, (0, 0, 3), offset=(0, -20, 38))},
            'wing_r': {'rot': wave(2.0, (0, 0, -3), offset=(0, 20, -38))},
            'wing_l_tip': {'rot': [(0, (0, -25, -70)), (2.0, (0, -25, -70))]},
            'wing_r_tip': {'rot': [(0, (0, 25, 70)), (2.0, (0, 25, 70))]},
            'neck1': {'rot': wave(2.0, (3, 0, 0), offset=(18, 0, 0))},
            'head': {'rot': wave(2.0, (3, 0, 0), offset=(-14, 0, 0), phase=0.2)},
            'jaw': {'rot': wave(2.0, (6, 0, 0), offset=(8, 0, 0), cycles=2)},
            'tail1': {'rot': wave(2.0, (0, 8, 0))},
            'tail2': {'rot': wave(2.0, (0, 10, 0), phase=0.15)},
        }),
        'ROAR': dict(length=1.6, bones={
            'neck1': {'rot': [(0, (0, 0, 0)), (0.3, (-32, 0, 0)), (1.3, (-30, 0, 0)), (1.6, (0, 0, 0))]},
            'head': {'rot': [(0, (0, 0, 0)), (0.3, (-18, 0, 0)), (0.8, (-14, 6, 0)), (1.3, (-18, -6, 0)), (1.6, (0, 0, 0))]},
            'jaw': {'rot': [(0, (0, 0, 0)), (0.35, (38, 0, 0)), (1.35, (34, 0, 0)), (1.6, (0, 0, 0))]},
            'wing_l': {'rot': [(0, (0, 0, 0)), (0.35, (0, 10, -30)), (1.3, (0, 10, -30)), (1.6, (0, 0, 0))]},
            'wing_r': {'rot': [(0, (0, 0, 0)), (0.35, (0, -10, 30)), (1.3, (0, -10, 30)), (1.6, (0, 0, 0))]},
        }),
        'GUST': dict(length=0.65, bones={
            'wing_l': {'rot': [(0, (0, 0, 0)), (0.2, (0, -30, -30)), (0.38, (0, 40, 25)), (0.65, (0, 0, 0))]},
            'wing_r': {'rot': [(0, (0, 0, 0)), (0.2, (0, 30, 30)), (0.38, (0, -40, -25)), (0.65, (0, 0, 0))]},
            'neck1': {'rot': [(0, (0, 0, 0)), (0.2, (-15, 0, 0)), (0.38, (12, 0, 0)), (0.65, (0, 0, 0))]},
            'jaw': {'rot': [(0, (0, 0, 0)), (0.3, (28, 0, 0)), (0.65, (0, 0, 0))]},
        }),
        'TAIL': dict(length=0.9, bones={
            'tail1': {'rot': [(0, (0, 0, 0)), (0.3, (0, 45, 0)), (0.5, (0, -50, 0)), (0.9, (0, 0, 0))]},
            'tail2': {'rot': [(0, (0, 0, 0)), (0.35, (0, 30, 0)), (0.55, (0, -35, 0)), (0.9, (0, 0, 0))]},
            'tail3': {'rot': [(0, (0, 0, 0)), (0.4, (0, 25, 0)), (0.6, (0, -30, 0)), (0.9, (0, 0, 0))]},
            'body': {'rot': [(0, (0, 0, 0)), (0.3, (0, -12, 0)), (0.5, (0, 14, 0)), (0.9, (0, 0, 0))]},
        }),
    }
    setup = '''        this.body.xRot += headPitch * Mth.DEG_TO_RAD * 0.8F;
        this.animate(entity.flyAnimation, FLY, ageInTicks);
        this.animate(entity.diveAnimation, DIVE, ageInTicks);
        this.animate(entity.groundedAnimation, GROUNDED, ageInTicks);
        this.animate(entity.roarAnimation, ROAR, ageInTicks);
        this.animate(entity.gustAnimation, GUST, ageInTicks);
        this.animate(entity.tailAnimation, TAIL, ageInTicks);'''
    build('GalebornWyvernModel', 'GalebornWyvern', 'com.crownfall.entity.boss.GalebornWyvern', 'galeborn_wyvern',
          root, 256, 2, ['body'], setup, anims)


# =====================================================================================================================
# Hollow Queen
# =====================================================================================================================
def queen():
    arm_r = P('arm_r', (-5, -10, 0), (0, 0, 8), cubes=[C((-1.5, -1, -1.5), (3, 9, 3), 'dress')], children=[
        P('forearm_r', (0, 8, 0), (-15, 0, 0), cubes=[
            C((-2, 0, -2), (4, 6, 4), 'robe'),
            C((-1, 6, -1), (2, 3, 2), 'queen_skin'),
        ])])
    crown = P('crown', (0, -8, 0), cubes=[
        C((-4, -2, -4), (8, 2, 8), 'crown'),
        C((-0.5, -6, -4.3), (1, 4, 1), 'crystal_violet'),
        C((-3, -4.5, -4.3), (1, 3, 1), 'crystal_violet'),
        C((2, -3.5, -4.3), (1, 2, 1), 'crystal_violet'),
        C((3.3, -4.5, -1), (1, 3, 1), 'crystal_violet'),
        C((-4.3, -5, 0.5), (1, 4, 1), 'crystal_violet'),
        C((-1, -4, 3.3), (1, 2, 1), 'crystal_violet'),
    ], children=[P('crown_shard', (2.5, -2, 2), (-20, 0, 35), cubes=[C((-1, -6, -1), (2, 6, 2), 'crystal_violet')])])
    head = P('head', (0, -13, 0), cubes=[C((-3.5, -8, -3.5), (7, 8, 7), 'queen_head')], children=[
        P('hair_back', (0, -7, 3.5), (8, 0, 0), cubes=[C((-4, 0, 0), (8, 14, 1), 'hair')]),
        crown,
    ])
    body = P('body', (0, -24, 0), cubes=[
        C((-4, -11, -2.5), (8, 11, 5), 'dress'),
        C((-1.5, -9, -3), (3, 3, 1), 'crystal_violet'),
        C((-5, -13, -3), (10, 2, 6), 'dress_trim'),
    ], children=[
        P('collar_r', (-4, -12, 1), (-10, 0, -28), cubes=[C((-0.5, -6, -0.5), (1, 6, 1), 'crystal_violet')]),
        P('collar_l', (4, -12, 1), (-10, 0, 28), cubes=[C((-0.5, -6, -0.5), (1, 6, 1), 'crystal_violet')]),
        P('collar_b', (0, -12, 2.5), (-25, 0, 0), cubes=[C((-0.5, -7, -0.5), (1, 7, 1), 'crystal_violet')]),
        P('robe_upper', (0, 0, 0), cubes=[C((-5, 0, -3.5), (10, 8, 7), 'robe')], children=[
            P('robe_lower', (0, 8, 0), cubes=[C((-6, 0, -4.5), (12, 8, 9), 'robe')], children=[
                P('robe_hem', (0, 8, 0), cubes=[C((-7, 0, -5.5), (14, 6, 11), 'robe_hem')])])]),
        head, arm_r, mirror_x(arm_r),
    ])
    orbit = P('orbit', (0, -34, 0), children=[
        P('orb1', (11, 0, 0), (0, 0, 20), cubes=[C((-1, -3, -1), (2, 6, 2), 'crystal_violet')]),
        P('orb2', (-5.5, -2, 9.5), (15, 0, -15), cubes=[C((-1, -3, -1), (2, 6, 2), 'crystal_violet')]),
        P('orb3', (-5.5, 2, -9.5), (-15, 0, 15), cubes=[C((-1, -3, -1), (2, 6, 2), 'crystal_violet')]),
    ])
    root = P('root', (0, 24, 0), children=[body, orbit])
    anims = {
        'IDLE': dict(length=4.0, loop=True, bones={
            'body': {'pos': wave(4.0, (0, 1.0, 0), cycles=2)},
            'orbit': {'rot': spin(4.0, (0, 360, 0)), 'pos': wave(4.0, (0, 1.0, 0), cycles=2, phase=0.1)},
            'robe_lower': {'rot': wave(4.0, (2.5, 0, 1.5), cycles=2, phase=0.1)},
            'robe_hem': {'rot': wave(4.0, (5, 0, 3), cycles=2, phase=0.2)},
            'arm_r': {'rot': wave(4.0, (3, 0, 4), offset=(0, 0, 4))},
            'arm_l': {'rot': wave(4.0, (3, 0, -4), offset=(0, 0, -4), phase=0.5)},
            'forearm_r': {'rot': wave(4.0, (-6, 0, 0), offset=(-6, 0, 0))},
            'forearm_l': {'rot': wave(4.0, (-6, 0, 0), offset=(-6, 0, 0), phase=0.5)},
            'head': {'rot': wave(4.0, (3, 0, 2), phase=0.3)},
            'hair_back': {'rot': wave(4.0, (4, 0, 0), cycles=2, offset=(3, 0, 0))},
        }),
        'CAST': dict(length=1.0, bones={
            'arm_r': {'rot': [(0, (0, 0, 0)), (0.3, (-105, 10, 0)), (0.6, (-100, 0, 0)), (1.0, (0, 0, 0))]},
            'forearm_r': {'rot': [(0, (0, 0, 0)), (0.3, (15, 0, 0)), (1.0, (0, 0, 0))]},
            'body': {'rot': [(0, (0, 0, 0)), (0.3, (0, -15, 0)), (0.6, (0, -10, 0)), (1.0, (0, 0, 0))]},
            'head': {'rot': [(0, (0, 0, 0)), (0.3, (-8, 10, 0)), (1.0, (0, 0, 0))]},
        }),
        'CAST_GROUND': dict(length=1.1, bones={
            'arm_r': {'rot': [(0, (0, 0, 0)), (0.35, (-165, 0, -10)), (0.55, (-30, 0, 15)), (1.1, (0, 0, 0))]},
            'arm_l': {'rot': [(0, (0, 0, 0)), (0.35, (-165, 0, 10)), (0.55, (-30, 0, -15)), (1.1, (0, 0, 0))]},
            'body': {'pos': [(0, (0, 0, 0)), (0.35, (0, 2.5, 0)), (0.55, (0, -1.5, 0)), (1.1, (0, 0, 0))],
                     'rot': [(0, (0, 0, 0)), (0.35, (-8, 0, 0)), (0.55, (12, 0, 0)), (1.1, (0, 0, 0))]},
        }),
        'SCREAM': dict(length=1.5, bones={
            'head': {'rot': [(0, (0, 0, 0)), (0.25, (-32, 0, 0)), (1.2, (-28, 0, 0)), (1.5, (0, 0, 0))]},
            'body': {'rot': [(0, (0, 0, 0)), (0.25, (-10, 0, 0)), (1.2, (-8, 0, 0)), (1.5, (0, 0, 0))]},
            'arm_r': {'rot': [(0, (0, 0, 0)), (0.3, (-20, 0, 65)), (1.2, (-20, 0, 60)), (1.5, (0, 0, 0))]},
            'arm_l': {'rot': [(0, (0, 0, 0)), (0.3, (-20, 0, -65)), (1.2, (-20, 0, -60)), (1.5, (0, 0, 0))]},
            'orbit': {'scale': [(0, (1, 1, 1)), (0.3, (1.5, 1.2, 1.5)), (1.2, (1.4, 1.2, 1.4)), (1.5, (1, 1, 1))]},
        }),
        'NOVA': dict(length=1.0, loop=True, bones={
            'arm_r': {'rot': [(0, (-35, 0, 70)), (1.0, (-35, 0, 70))]},
            'arm_l': {'rot': [(0, (-35, 0, -70)), (1.0, (-35, 0, -70))]},
            'orbit': {'rot': spin(1.0, (0, 360, 0)), 'scale': wave(1.0, (0.15, 0, 0.15), offset=(0.7, 1, 0.7), cycles=2)},
            'body': {'pos': wave(1.0, (0.2, 0.3, 0), cycles=4, offset=(0, 1, 0))},
        }),
    }
    setup = '''        this.head.yRot += netHeadYaw * Mth.DEG_TO_RAD * 0.5F;
        this.head.xRot += headPitch * Mth.DEG_TO_RAD * 0.5F;
        this.animate(entity.idleAnimation, IDLE, ageInTicks);
        this.animate(entity.castAnimation, CAST, ageInTicks);
        this.animate(entity.castGroundAnimation, CAST_GROUND, ageInTicks);
        this.animate(entity.screamAnimation, SCREAM, ageInTicks);
        this.animate(entity.novaAnimation, NOVA, ageInTicks);'''
    build('HollowQueenModel', 'HollowQueen', 'com.crownfall.entity.boss.HollowQueen', 'hollow_queen', root, 128, 2, ['head'], setup, anims)


if __name__ == '__main__':
    os.makedirs(JAVA, exist_ok=True)
    sentinel()
    shardling()
    wisp()
    wyvern()
    queen()
