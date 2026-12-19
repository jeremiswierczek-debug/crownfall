"""Tiny modelling DSL -> Minecraft HierarchicalModel Java code + painted texture atlas."""
import math
import numpy as np
from paint import Canvas
from materials import MATERIALS


class Cube:
    def __init__(self, origin, size, mat, inflate=0.0):
        self.origin = origin
        self.size = size
        self.mat = mat
        self.inflate = inflate
        self.uv = (0, 0)


class Part:
    def __init__(self, name, pivot=(0, 0, 0), rot=(0, 0, 0), cubes=(), children=()):
        self.name = name
        self.pivot = pivot
        self.rot = rot
        self.cubes = list(cubes)
        self.children = list(children)

    def walk(self, parent=None, path=()):
        yield self, parent, path + (self.name,)
        for ch in self.children:
            yield from ch.walk(self, path + (self.name,))


def C(origin, size, mat, inflate=0.0):
    return Cube(origin, size, mat, inflate)


def P(name, pivot=(0, 0, 0), rot=(0, 0, 0), cubes=(), children=()):
    return Part(name, pivot, rot, cubes, children)


def mirror_x(part, suffix_from='_r', suffix_to='_l'):
    """Mirror a part tree across X (for left/right limbs)."""
    name = part.name.replace(suffix_from, suffix_to)
    cubes = [Cube((-(c.origin[0] + c.size[0]), c.origin[1], c.origin[2]), c.size, c.mat, c.inflate) for c in part.cubes]
    rot = (part.rot[0], -part.rot[1], -part.rot[2])
    return Part(name, (-part.pivot[0], part.pivot[1], part.pivot[2]), rot, cubes,
                [mirror_x(ch, suffix_from, suffix_to) for ch in part.children])


def pack(root, width):
    cubes = [c for p, _, _ in root.walk() for c in p.cubes]
    boxes = sorted(cubes, key=lambda c: -(c.size[2] + c.size[1]))
    x = y = shelf = 0
    for c in boxes:
        dx, dy, dz = c.size
        bw, bh = 2 * (dx + dz), dz + dy
        bw, bh = max(1, math.ceil(bw)), max(1, math.ceil(bh))
        if x + bw > width:
            x = 0
            y += shelf
            shelf = 0
        c.uv = (x, y)
        x += bw
        shelf = max(shelf, bh)
    height = y + shelf
    h2 = 16
    while h2 < height:
        h2 *= 2
    return h2


FACES = ('top', 'bottom', 'right', 'front', 'left', 'back')


def face_rects(c):
    u, v = c.uv
    dx, dy, dz = c.size
    return {
        'top': (u + dz, v, dx, dz),
        'bottom': (u + dz + dx, v, dx, dz),
        'right': (u, v + dz, dz, dy),
        'front': (u + dz, v + dz, dx, dy),
        'left': (u + dz + dx, v + dz, dz, dy),
        'back': (u + 2 * dz + dx, v + dz, dx, dy),
    }


def paint_model(root, tw, th, D, out_png, out_glow):
    cv = Canvas(tw * D, th * D)
    for p, _, _ in root.walk():
        for c in p.cubes:
            painter = MATERIALS[c.mat]
            for face, (x, y, w, h) in face_rects(c).items():
                if w <= 0 or h <= 0:
                    continue
                painter(cv, int(x * D), int(y * D), int(w * D), int(h * D), face, D, c)
    cv.save(out_png, out_glow)


def f(v):
    s = ('%.4f' % v).rstrip('0').rstrip('.')
    if s in ('-0', ''):
        s = '0'
    return s + 'F'


def java_layer(root, tw, th):
    lines = ['        MeshDefinition mesh = new MeshDefinition();', '        PartDefinition p_ROOT = mesh.getRoot();']
    for part, parent, path in root.walk():
        pvar = 'p_ROOT' if parent is None else 'p_' + parent.name
        cl = 'CubeListBuilder.create()'
        for c in part.cubes:
            cl += '\n                .texOffs(%d, %d).addBox(%s, %s, %s, %s, %s, %s, new CubeDeformation(%s))' % (
                c.uv[0], c.uv[1], f(c.origin[0]), f(c.origin[1]), f(c.origin[2]),
                f(c.size[0]), f(c.size[1]), f(c.size[2]), f(c.inflate))
        rx, ry, rz = (math.radians(a) for a in part.rot)
        lines.append('        PartDefinition p_%s = %s.addOrReplaceChild("%s", %s,\n                PartPose.offsetAndRotation(%s, %s, %s, %s, %s, %s));' % (
            part.name, pvar, part.name, cl, f(part.pivot[0]), f(part.pivot[1]), f(part.pivot[2]), f(rx), f(ry), f(rz)))
    lines.append('        return LayerDefinition.create(mesh, %d, %d);' % (tw, th))
    return '\n'.join(lines)


# ---- animations -------------------------------------------------------------------------------------------------------
def wave(length, amp, phase=0.0, cycles=1, offset=(0, 0, 0), samples=8):
    """Sampled sine wave keyframes for a channel: value = offset + amp * sin(2pi*(cycles*t/length + phase))."""
    keys = []
    for i in range(samples + 1):
        t = length * i / samples
        s = math.sin(2 * math.pi * (cycles * i / samples + phase))
        keys.append((t, tuple(o + a * s for o, a in zip(offset, amp))))
    return keys


def spin(length, axis_deg=(0, 360, 0), steps=4):
    return [(length * i / steps, tuple(a * i / steps for a in axis_deg), 'L') for i in range(steps + 1)]


def java_anim(name, spec):
    length = spec['length']
    s = '    public static final AnimationDefinition %s = AnimationDefinition.Builder.withLength(%s)' % (name, f(length))
    if spec.get('loop'):
        s += '.looping()'
    for bone, chans in spec['bones'].items():
        for chan, keys in chans.items():
            target = {'rot': 'ROTATION', 'pos': 'POSITION', 'scale': 'SCALE'}[chan]
            vec = {'rot': 'degreeVec', 'pos': 'posVec', 'scale': 'scaleVec'}[chan]
            kf = []
            for k in keys:
                t, v = k[0], k[1]
                interp = 'LINEAR' if (len(k) > 2 and k[2] == 'L') else 'CATMULLROM'
                kf.append('\n                    new Keyframe(%s, KeyframeAnimations.%s(%s, %s, %s), AnimationChannel.Interpolations.%s)' % (
                    f(t), vec, f(v[0]), f(v[1]), f(v[2]), interp))
            s += '\n            .addAnimation("%s", new AnimationChannel(AnimationChannel.Targets.%s,%s))' % (bone, target, ','.join(kf))
    s += '\n            .build();'
    return s


def part_getter(root, name):
    for part, _, path in root.walk():
        if part.name == name:
            expr = 'root'
            for p in path:
                expr += '.getChild("%s")' % p
            return expr
    raise KeyError(name)


def java_model(cls, entity_cls, entity_import, layer_id, root, tw, th, fields, setup, anims):
    field_decls = '\n'.join('    private final ModelPart %s;' % fn for fn in fields)
    field_inits = '\n'.join('        this.%s = %s;' % (fn, part_getter(root, fn)) for fn in fields)
    anim_code = '\n\n'.join(java_anim(n, s) for n, s in anims.items())
    return '''// GENERATED by gen/models.py - edit the generator, not this file.
package com.crownfall.client.model;

import com.crownfall.Crownfall;
import %(entity_import)s;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class %(cls)s extends HierarchicalModel<%(entity_cls)s> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Crownfall.id("%(layer_id)s"), "main");
    private final ModelPart root;
%(field_decls)s

    public %(cls)s(ModelPart root) {
        this.root = root;
%(field_inits)s
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    public static LayerDefinition createBodyLayer() {
%(layer)s
    }

    @Override
    public void setupAnim(%(entity_cls)s entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
%(setup)s
    }

%(anims)s
}
''' % dict(cls=cls, entity_cls=entity_cls, entity_import=entity_import, layer_id=layer_id, field_decls=field_decls,
           field_inits=field_inits, layer=java_layer(root, tw, th), setup=setup, anims=anim_code)
