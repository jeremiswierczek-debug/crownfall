"""Writes all JSON assets and data files for Crownfall."""
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'src/main/resources')
NS = 'crownfall'


def w(rel, obj):
    p = os.path.join(RES, rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w') as fh:
        json.dump(obj, fh, indent=2, ensure_ascii=False)


def a(rel, obj):
    w('assets/%s/%s' % (NS, rel), obj)


def d(rel, obj, ns=NS):
    w('data/%s/%s' % (ns, rel), obj)


# =====================================================================================================================
# blockstates + block models + item models
# =====================================================================================================================
SIMPLE = ['stormstone', 'stormstone_bricks', 'chiseled_stormstone', 'skycrystal_ore', 'skycrystal_block', 'storm_cloud']
for b in SIMPLE:
    a('blockstates/%s.json' % b, {'variants': {'': {'model': '%s:block/%s' % (NS, b)}}})
    a('models/block/%s.json' % b, {'parent': 'minecraft:block/cube_all', 'textures': {'all': '%s:block/%s' % (NS, b)}})
    a('models/item/%s.json' % b, {'parent': '%s:block/%s' % (NS, b)})

# storm crystal cluster (same facing rules as amethyst clusters)
facing = {'up': {}, 'down': {'x': 180}, 'north': {'x': 90}, 'south': {'x': 90, 'y': 180}, 'east': {'x': 90, 'y': 90}, 'west': {'x': 90, 'y': 270}}
variants = {}
for f, rot in facing.items():
    for wl in ('true', 'false'):
        v = {'model': '%s:block/storm_crystal' % NS}
        v.update(rot)
        variants['facing=%s,waterlogged=%s' % (f, wl)] = v
a('blockstates/storm_crystal.json', {'variants': variants})
a('models/block/storm_crystal.json', {'parent': 'minecraft:block/cross', 'render_type': 'cutout',
                                      'textures': {'cross': '%s:block/storm_crystal' % NS}})
a('models/item/storm_crystal.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': '%s:block/storm_crystal' % NS}})


def faces(tex, uv=None, cull=None, skip=()):
    out = {}
    for f in ('north', 'south', 'east', 'west', 'up', 'down'):
        if f in skip:
            continue
        t = tex[f] if isinstance(tex, dict) else tex
        e = {'texture': t}
        if uv:
            e['uv'] = uv[f] if isinstance(uv, dict) else uv
        out[f] = e
    return out


def el(frm, to, tex, uv=None, rotation=None, shade=True):
    e = {'from': frm, 'to': to, 'faces': faces(tex, uv)}
    if rotation:
        e['rotation'] = rotation
    if not shade:
        e['shade'] = False
    return e


roost = {
    'parent': 'minecraft:block/block', 'textures': {'particle': '%s:block/stormstone_bricks' % NS, 'bricks': '%s:block/stormstone_bricks' % NS,
                                                    'top': '%s:block/wyvern_roost_top' % NS, 'stone': '%s:block/stormstone' % NS,
                                                    'crystal': '%s:block/skycrystal_block' % NS},
    'elements': [
        el([0, 0, 0], [16, 4, 16], {'north': '#bricks', 'south': '#bricks', 'east': '#bricks', 'west': '#bricks', 'up': '#stone', 'down': '#stone'}),
        el([2, 4, 2], [14, 9, 14], {'north': '#bricks', 'south': '#bricks', 'east': '#bricks', 'west': '#bricks', 'up': '#top', 'down': '#stone'}),
        el([0.5, 4, 0.5], [2.5, 13, 2.5], '#crystal', rotation={'origin': [1.5, 4, 1.5], 'axis': 'x', 'angle': -22.5}),
        el([13.5, 4, 0.5], [15.5, 12, 2.5], '#crystal', rotation={'origin': [14.5, 4, 1.5], 'axis': 'z', 'angle': -22.5}),
        el([0.5, 4, 13.5], [2.5, 12, 15.5], '#crystal', rotation={'origin': [1.5, 4, 14.5], 'axis': 'z', 'angle': 22.5}),
        el([13.5, 4, 13.5], [15.5, 13, 15.5], '#crystal', rotation={'origin': [14.5, 4, 14.5], 'axis': 'x', 'angle': 22.5}),
    ]}
a('models/block/wyvern_roost.json', roost)
a('blockstates/wyvern_roost.json', {'variants': {'': {'model': '%s:block/wyvern_roost' % NS}}})
a('models/item/wyvern_roost.json', {'parent': '%s:block/wyvern_roost' % NS})

altar = {
    'parent': 'minecraft:block/block', 'textures': {'particle': '%s:block/hollow_altar_side' % NS, 'side': '%s:block/hollow_altar_side' % NS,
                                                    'top': '%s:block/hollow_altar_top' % NS, 'base': '%s:block/chiseled_stormstone' % NS,
                                                    'stone': '%s:block/stormstone' % NS, 'crystal': '%s:block/storm_crystal' % NS},
    'elements': [
        el([0, 0, 0], [16, 3, 16], {'north': '#stone', 'south': '#stone', 'east': '#stone', 'west': '#stone', 'up': '#base', 'down': '#stone'}),
        el([3, 3, 3], [13, 12, 13], {'north': '#side', 'south': '#side', 'east': '#side', 'west': '#side', 'up': '#stone', 'down': '#stone'}),
        el([1, 12, 1], [15, 15, 15], {'north': '#stone', 'south': '#stone', 'east': '#stone', 'west': '#stone', 'up': '#top', 'down': '#stone'}),
        el([1.5, 15, 1.5], [3.5, 20, 3.5], '#crystal', uv=[6, 2, 9, 16], rotation={'origin': [2.5, 15, 2.5], 'axis': 'x', 'angle': -22.5}),
        el([12.5, 15, 1.5], [14.5, 19, 3.5], '#crystal', uv=[6, 2, 9, 16], rotation={'origin': [13.5, 15, 2.5], 'axis': 'z', 'angle': -22.5}),
        el([1.5, 15, 12.5], [3.5, 19, 14.5], '#crystal', uv=[6, 2, 9, 16], rotation={'origin': [2.5, 15, 13.5], 'axis': 'z', 'angle': 22.5}),
        el([12.5, 15, 12.5], [14.5, 20, 14.5], '#crystal', uv=[6, 2, 9, 16], rotation={'origin': [13.5, 15, 13.5], 'axis': 'x', 'angle': 22.5}),
    ]}
a('models/block/hollow_altar.json', altar)
a('blockstates/hollow_altar.json', {'variants': {'': {'model': '%s:block/hollow_altar' % NS}}})
a('models/item/hollow_altar.json', {'parent': '%s:block/hollow_altar' % NS})

for item in ['skycrystal', 'gale_heart', 'crown_shard', 'stormseeker_sigil', 'skycrystal_helmet', 'skycrystal_chestplate',
             'skycrystal_leggings', 'skycrystal_boots']:
    a('models/item/%s.json' % item, {'parent': 'minecraft:item/generated', 'textures': {'layer0': '%s:item/%s' % (NS, item)}})
for egg in ['crowned_sentinel', 'shardling', 'crystal_wisp', 'galeborn_wyvern', 'hollow_queen']:
    a('models/item/%s_spawn_egg.json' % egg, {'parent': 'minecraft:item/template_spawn_egg'})

# Crownbreaker: a real 3D warhammer
T = '#t'
hammer = {
    'textures': {'t': '%s:item/crownbreaker' % NS, 'particle': '%s:item/crownbreaker' % NS},
    'elements': [
        el([7.25, -2, 7.25], [8.75, 13, 8.75], T, uv={'north': [0, 0, 1.5, 15], 'south': [0, 0, 1.5, 15], 'east': [0, 0, 1.5, 15],
                                                      'west': [0, 0, 1.5, 15], 'up': [0, 0, 1.5, 1.5], 'down': [0, 13.5, 1.5, 15]}),
        el([6.75, -3.5, 6.75], [9.25, -1.5, 9.25], T, uv=[2, 11, 4.5, 13]),
        el([6.5, 10.5, 6.5], [9.5, 12, 9.5], T, uv=[2, 11, 5, 12.5]),
        el([3, 12, 5.5], [13, 18, 10.5], T, uv={'north': [2, 0, 12, 6], 'south': [2, 0, 12, 6], 'east': [12, 0, 14.5, 6],
                                                 'west': [12, 0, 14.5, 6], 'up': [2, 6, 12, 11], 'down': [2, 6, 12, 11]}),
        el([1.5, 11.5, 5], [3, 18.5, 11], T, uv={'north': [12, 0, 13, 7], 'south': [12, 0, 13, 7], 'east': [12, 0, 16, 7],
                                                  'west': [12, 0, 16, 7], 'up': [12, 0, 13, 4], 'down': [12, 0, 13, 4]}),
        el([13, 11.5, 5], [14.5, 18.5, 11], T, uv={'north': [12, 0, 13, 7], 'south': [12, 0, 13, 7], 'east': [12, 0, 16, 7],
                                                    'west': [12, 0, 16, 7], 'up': [12, 0, 13, 4], 'down': [12, 0, 13, 4]}),
        el([7, 13.5, 4.75], [9, 16.5, 5.5], T, uv=[12, 7, 14, 10]),
        el([7, 13.5, 10.5], [9, 16.5, 11.25], T, uv=[12, 7, 14, 10]),
        el([5.5, 18, 7.25], [6.5, 20, 8.75], T, uv=[2, 11, 3, 13]),
        el([7.5, 18, 7.25], [8.5, 21.5, 8.75], T, uv=[3, 11, 4, 13]),
        el([9.5, 18, 7.25], [10.5, 20, 8.75], T, uv=[4, 11, 5, 13]),
    ],
    'display': {
        'thirdperson_righthand': {'rotation': [0, 90, 0], 'translation': [0, 6, 0.5], 'scale': [1, 1, 1]},
        'thirdperson_lefthand': {'rotation': [0, -90, 0], 'translation': [0, 6, 0.5], 'scale': [1, 1, 1]},
        'firstperson_righthand': {'rotation': [0, 90, 15], 'translation': [1.5, 4.5, -1], 'scale': [0.8, 0.8, 0.8]},
        'firstperson_lefthand': {'rotation': [0, -90, -15], 'translation': [1.5, 4.5, -1], 'scale': [0.8, 0.8, 0.8]},
        'gui': {'rotation': [0, 0, -45], 'translation': [0, -1, 0], 'scale': [0.7, 0.7, 0.7]},
        'ground': {'rotation': [0, 0, 0], 'translation': [0, 2, 0], 'scale': [0.5, 0.5, 0.5]},
        'fixed': {'rotation': [0, 0, -45], 'translation': [0, -1, 0], 'scale': [0.75, 0.75, 0.75]},
        'head': {'rotation': [0, 0, 0], 'translation': [0, 10, 0], 'scale': [1, 1, 1]},
    },
    'gui_light': 'front',
}
a('models/item/crownbreaker.json', hammer)

# particles
a('particles/crystal_spark.json', {'textures': ['%s:crystal_spark_%d' % (NS, i) for i in range(4)]})
a('particles/gale.json', {'textures': ['%s:gale_%d' % (NS, i) for i in range(4)]})
a('particles/warning_rune.json', {'textures': ['%s:warning_rune_%d' % (NS, i) for i in range(4)]})
a('particles/storm_ember.json', {'textures': ['%s:storm_ember_%d' % (NS, i) for i in range(2)]})
a('particles/shockwave.json', {'textures': ['%s:shockwave' % NS]})

# =====================================================================================================================
# sounds (remixes of vanilla sound events, so the mod stays small and sounds right in-game)
# =====================================================================================================================
SOUNDS = {
    'entity.galeborn_wyvern.ambient': ('entity.ender_dragon.ambient', 1.3, 1.0, 'Galeborn Wyvern rumbles'),
    'entity.galeborn_wyvern.roar': ('entity.ender_dragon.growl', 1.15, 1.0, 'Galeborn Wyvern roars'),
    'entity.galeborn_wyvern.hurt': ('entity.ender_dragon.hurt', 1.3, 1.0, 'Galeborn Wyvern hurts'),
    'entity.galeborn_wyvern.death': ('entity.wither.death', 1.3, 0.8, 'Galeborn Wyvern falls'),
    'entity.galeborn_wyvern.flap': ('entity.ender_dragon.flap', 1.2, 0.8, 'Wings beat'),
    'entity.galeborn_wyvern.gust': ('entity.breeze.shoot', 0.7, 1.0, 'Wyvern breathes a gale'),
    'entity.galeborn_wyvern.screech': ('entity.phantom.swoop', 0.6, 1.0, 'Wyvern screeches'),
    'entity.galeborn_wyvern.impact': ('item.mace.smash_ground_heavy', 0.7, 1.0, 'Wyvern crashes down'),
    'entity.hollow_queen.ambient': ('entity.allay.ambient_without_item', 0.5, 1.0, 'Hollow Queen whispers'),
    'entity.hollow_queen.hurt': ('entity.vex.hurt', 0.6, 1.0, 'Hollow Queen hurts'),
    'entity.hollow_queen.death': ('entity.elder_guardian.death', 1.3, 1.0, 'Hollow Queen shatters'),
    'entity.hollow_queen.cast': ('entity.evoker.cast_spell', 1.2, 1.0, 'Hollow Queen casts'),
    'entity.hollow_queen.teleport': ('entity.illusioner.mirror_move', 1.0, 1.0, 'Hollow Queen vanishes'),
    'entity.hollow_queen.scream': ('entity.ghast.scream', 0.6, 1.0, 'Hollow Queen screams'),
    'entity.hollow_queen.nova': ('block.amethyst_cluster.break', 0.5, 1.0, 'Crystal nova bursts'),
    'entity.crowned_sentinel.ambient': ('entity.wither_skeleton.ambient', 0.7, 0.8, 'Sentinel rattles'),
    'entity.crowned_sentinel.hurt': ('entity.iron_golem.hurt', 1.3, 1.0, 'Sentinel hurts'),
    'entity.crowned_sentinel.death': ('entity.iron_golem.death', 1.2, 1.0, 'Sentinel collapses'),
    'entity.crowned_sentinel.step': ('entity.iron_golem.step', 1.6, 0.5, 'Armored footsteps'),
    'entity.crowned_sentinel.swing': ('entity.player.attack.sweep', 0.8, 1.0, 'Sentinel swings'),
    'entity.shardling.ambient': ('block.amethyst_block.chime', 1.5, 1.0, 'Shardling chimes'),
    'entity.shardling.hurt': ('block.amethyst_block.hit', 1.4, 1.0, 'Shardling cracks'),
    'entity.shardling.death': ('block.amethyst_cluster.break', 1.3, 1.0, 'Shardling shatters'),
    'entity.crystal_wisp.ambient': ('block.amethyst_block.chime', 0.8, 0.8, 'Crystal Wisp hums'),
    'entity.crystal_wisp.hurt': ('entity.allay.hurt', 1.4, 1.0, 'Crystal Wisp hurts'),
    'entity.crystal_wisp.death': ('entity.allay.death', 1.2, 1.0, 'Crystal Wisp fades'),
    'entity.crystal_wisp.shoot': ('entity.evoker.cast_spell', 1.8, 0.8, 'Crystal Wisp fires'),
    'hazard.warn': ('block.respawn_anchor.charge', 1.5, 0.7, 'Danger gathers'),
    'hazard.storm_strike': ('entity.lightning_bolt.impact', 1.2, 1.0, 'Storm strike'),
    'hazard.eruption': ('block.amethyst_cluster.break', 0.6, 1.0, 'Crystals erupt'),
    'entity.crystal_shard.impact': ('block.amethyst_block.break', 1.4, 1.0, 'Crystal shard shatters'),
    'entity.gale_orb.impact': ('entity.wind_charge.wind_burst', 1.0, 1.0, 'Gale bursts'),
    'item.crownbreaker.slam': ('item.mace.smash_ground_heavy', 0.8, 1.0, 'Warhammer slams'),
    'item.relic.equip': ('block.end_portal_frame.fill', 1.3, 1.0, 'Relic attuned'),
    'item.stormseeker_sigil.use': ('block.beacon.activate', 1.6, 1.0, 'Sigil crumbles'),
    'boss.intro': ('entity.wither.spawn', 1.2, 0.5, 'A ruler awakens'),
    'boss.phase': ('entity.warden.sonic_boom', 1.2, 1.0, 'Boss grows stronger'),
    'boss.victory': ('ui.toast.challenge_complete', 1.0, 1.0, 'Victory'),
    'block.summon': ('block.respawn_anchor.set_spawn', 0.7, 1.0, 'Summoning'),
}
sounds = {}
lang_subs = {}
for key, (event, pitch, vol, sub) in SOUNDS.items():
    sounds[key] = {'subtitle': 'subtitles.%s.%s' % (NS, key),
                   'sounds': [{'name': 'minecraft:' + event, 'type': 'event', 'pitch': pitch, 'volume': vol}]}
    lang_subs['subtitles.%s.%s' % (NS, key)] = sub
a('sounds.json', sounds)

# =====================================================================================================================
# language
# =====================================================================================================================
lang = {
    'itemGroup.crownfall.main': 'Crownfall',
    'block.crownfall.stormstone': 'Stormstone',
    'block.crownfall.stormstone_bricks': 'Stormstone Bricks',
    'block.crownfall.chiseled_stormstone': 'Chiseled Stormstone',
    'block.crownfall.skycrystal_ore': 'Skycrystal Ore',
    'block.crownfall.skycrystal_block': 'Block of Skycrystal',
    'block.crownfall.storm_crystal': 'Storm Crystal',
    'block.crownfall.storm_cloud': 'Storm Cloud',
    'block.crownfall.wyvern_roost': 'Wyvern Roost',
    'block.crownfall.hollow_altar': 'Hollow Altar',
    'item.crownfall.skycrystal': 'Skycrystal',
    'item.crownfall.skycrystal.lore1': 'Lightning frozen into stone.',
    'item.crownfall.gale_heart': 'Gale Heart',
    'item.crownfall.gale_heart.lore1': 'Still beating with the storm.',
    'item.crownfall.gale_heart.lore2': 'Offer it at a Hollow Altar.',
    'item.crownfall.crown_shard': 'Crown Shard',
    'item.crownfall.crown_shard.lore1': 'A broken piece of the Hollow Crown.',
    'item.crownfall.crown_shard.effect': '+2 Attack Damage',
    'item.crownfall.crownbreaker': 'Crownbreaker',
    'item.crownfall.crownbreaker.lore1': 'Forged to shatter a queen\'s crown.',
    'item.crownfall.crownbreaker.ability': 'Right-click: Ground Slam. Shockwave hits and knocks back everything nearby.',
    'item.crownfall.stormseeker_sigil': 'Stormseeker Sigil',
    'item.crownfall.stormseeker_sigil.lore1': 'It hums toward the storm.',
    'item.crownfall.stormseeker_sigil.use': 'Right-click to turn it into a compass to the nearest Storm Spire.',
    'item.crownfall.stormseeker_compass': 'Stormseeker Compass',
    'item.crownfall.skycrystal_helmet': 'Skycrystal Helmet',
    'item.crownfall.skycrystal_chestplate': 'Skycrystal Chestplate',
    'item.crownfall.skycrystal_leggings': 'Skycrystal Leggings',
    'item.crownfall.skycrystal_boots': 'Skycrystal Boots',
    'item.crownfall.crowned_sentinel_spawn_egg': 'Crowned Sentinel Spawn Egg',
    'item.crownfall.shardling_spawn_egg': 'Shardling Spawn Egg',
    'item.crownfall.crystal_wisp_spawn_egg': 'Crystal Wisp Spawn Egg',
    'item.crownfall.galeborn_wyvern_spawn_egg': 'Galeborn Wyvern Spawn Egg',
    'item.crownfall.hollow_queen_spawn_egg': 'Hollow Queen Spawn Egg',
    'entity.crownfall.crowned_sentinel': 'Crowned Sentinel',
    'entity.crownfall.shardling': 'Shardling',
    'entity.crownfall.crystal_wisp': 'Crystal Wisp',
    'entity.crownfall.galeborn_wyvern': 'Galeborn Wyvern',
    'entity.crownfall.galeborn_wyvern.epithet': 'Tyrant of the Storm Spires',
    'entity.crownfall.hollow_queen': 'The Hollow Queen',
    'entity.crownfall.hollow_queen.epithet': 'The Shattered Crown',
    'entity.crownfall.gale_orb': 'Gale Orb',
    'entity.crownfall.crystal_shard': 'Crystal Shard',
    'entity.crownfall.telegraph_hazard': 'Storm Sigil',
    'tooltip.crownfall.set_bonus': 'Full set bonus:',
    'tooltip.crownfall.set_bonus.hearts': ' +4 hearts',
    'tooltip.crownfall.ability': 'Ability:',
    'tooltip.crownfall.relic': 'Relic',
    'tooltip.crownfall.relic.how': 'Equip in your Relic slot (press R, or right-click).',
    'container.crownfall.relics': 'Relic Slot',
    'container.crownfall.relics.empty': 'Place a relic here',
    'message.crownfall.boss_already_awake': 'Something here is already awake...',
    'message.crownfall.roost_hint': 'An empty roost. Offer a Skycrystal to call its master.',
    'message.crownfall.altar_hint': 'The altar hungers for a Gale Heart.',
    'message.crownfall.relic_equipped': 'Relic attuned.',
    'message.crownfall.sigil_found': 'The sigil crumbles into a compass. A Storm Spire floats about %s blocks away, high above the clouds.',
    'message.crownfall.sigil_nothing': 'The sigil stays silent. No Storm Spire is near.',
    'message.crownfall.sigil_wrong_dimension': 'The sigil only stirs in the Overworld.',
    'hud.crownfall.boss_awakens': 'A RULER OF THE SKY AWAKENS',
    'hud.crownfall.shielded': 'Shielded',
    'key.crownfall.relics': 'Open Relic Slot',
    'key.categories.crownfall': 'Crownfall',
}
lang.update(lang_subs)
a('lang/en_us.json', lang)

# =====================================================================================================================
# loot tables
# =====================================================================================================================
def self_drop(block):
    return {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'bonus_rolls': 0, 'entries': [{'type': 'minecraft:item', 'name': '%s:%s' % (NS, block)}],
                                                  'conditions': [{'condition': 'minecraft:survives_explosion'}]}]}


for b in ['stormstone', 'stormstone_bricks', 'chiseled_stormstone', 'skycrystal_block', 'storm_cloud', 'storm_crystal', 'wyvern_roost', 'hollow_altar']:
    d('loot_table/blocks/%s.json' % b, self_drop(b))
d('loot_table/blocks/skycrystal_ore.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'bonus_rolls': 0, 'entries': [{
    'type': 'minecraft:alternatives', 'children': [
        {'type': 'minecraft:item', 'name': 'crownfall:skycrystal_ore', 'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {
            'predicates': {'minecraft:enchantments': [{'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]},
        {'type': 'minecraft:item', 'name': 'crownfall:skycrystal', 'functions': [
            {'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune', 'formula': 'minecraft:ore_drops'},
            {'function': 'minecraft:explosion_decay'}]}]}]}]})


def item_entry(name, mn=1, mx=1, weight=None):
    e = {'type': 'minecraft:item', 'name': name}
    if mn != 1 or mx != 1:
        e['functions'] = [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': mn, 'max': mx}}]
    if weight:
        e['weight'] = weight
    return e


def pool(entries, rolls=1, chance=None, player=False):
    p = {'rolls': rolls, 'bonus_rolls': 0, 'entries': entries}
    conds = []
    if chance is not None:
        conds.append({'condition': 'minecraft:random_chance', 'chance': chance})
    if player:
        conds.append({'condition': 'minecraft:killed_by_player'})
    if conds:
        p['conditions'] = conds
    return p


def entity_loot(name, pools):
    d('loot_table/entities/%s.json' % name, {'type': 'minecraft:entity', 'pools': pools})


entity_loot('crowned_sentinel', [pool([item_entry('minecraft:iron_nugget', 1, 4)]), pool([item_entry('crownfall:stormstone', 1, 2)], chance=0.5),
                                 pool([item_entry('crownfall:skycrystal')], chance=0.15, player=True)])
entity_loot('shardling', [pool([item_entry('minecraft:amethyst_shard', 1, 2)]), pool([item_entry('crownfall:skycrystal')], chance=0.08, player=True)])
entity_loot('crystal_wisp', [pool([item_entry('minecraft:glowstone_dust', 0, 2)]), pool([item_entry('crownfall:skycrystal')], chance=0.12, player=True)])
entity_loot('galeborn_wyvern', [pool([item_entry('crownfall:gale_heart')]), pool([item_entry('crownfall:skycrystal', 4, 7)]),
                                pool([item_entry('minecraft:phantom_membrane', 2, 4)])])
entity_loot('hollow_queen', [pool([item_entry('crownfall:crownbreaker')]), pool([item_entry('crownfall:crown_shard')]),
                             pool([item_entry('crownfall:skycrystal', 6, 10)]), pool([item_entry('minecraft:amethyst_shard', 8, 16)])])

d('loot_table/chests/storm_spire.json', {'type': 'minecraft:chest', 'pools': [
    pool([item_entry('crownfall:skycrystal', 2, 5)]),
    {'rolls': {'type': 'minecraft:uniform', 'min': 3, 'max': 6}, 'bonus_rolls': 0, 'entries': [
        item_entry('minecraft:iron_ingot', 2, 6, 20), item_entry('minecraft:gold_ingot', 2, 5, 15), item_entry('minecraft:phantom_membrane', 1, 3, 12),
        item_entry('minecraft:ender_pearl', 1, 2, 10), item_entry('minecraft:golden_apple', 1, 1, 8), item_entry('minecraft:diamond', 1, 2, 5),
        item_entry('minecraft:amethyst_shard', 3, 8, 15), item_entry('crownfall:storm_crystal', 1, 3, 10),
        {'type': 'minecraft:item', 'name': 'minecraft:book', 'weight': 8, 'functions': [{'function': 'minecraft:enchant_randomly'}]},
        item_entry('crownfall:skycrystal_helmet', 1, 1, 3), item_entry('crownfall:skycrystal_boots', 1, 1, 3)]},
]})

# =====================================================================================================================
# recipes
# =====================================================================================================================
def shaped(name, pattern, key, result, count=1, category='misc'):
    d('recipe/%s.json' % name, {'type': 'minecraft:crafting_shaped', 'category': category, 'pattern': pattern,
                                'key': {k: {'item': v} for k, v in key.items()}, 'result': {'id': result, 'count': count}})


def stonecut(name, ingredient, result, count=1):
    d('recipe/%s.json' % name, {'type': 'minecraft:stonecutting', 'ingredient': {'item': ingredient}, 'result': {'id': result, 'count': count}})


SC = 'crownfall:skycrystal'
shaped('skycrystal_block', ['###', '###', '###'], {'#': SC}, 'crownfall:skycrystal_block', category='building')
d('recipe/skycrystal_from_block.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc',
                                        'ingredients': [{'item': 'crownfall:skycrystal_block'}], 'result': {'id': SC, 'count': 9}})
shaped('skycrystal_helmet', ['###', '# #'], {'#': SC}, 'crownfall:skycrystal_helmet', category='equipment')
shaped('skycrystal_chestplate', ['# #', '###', '###'], {'#': SC}, 'crownfall:skycrystal_chestplate', category='equipment')
shaped('skycrystal_leggings', ['###', '# #', '# #'], {'#': SC}, 'crownfall:skycrystal_leggings', category='equipment')
shaped('skycrystal_boots', ['# #', '# #'], {'#': SC}, 'crownfall:skycrystal_boots', category='equipment')
shaped('stormstone_bricks', ['##', '##'], {'#': 'crownfall:stormstone'}, 'crownfall:stormstone_bricks', 4, 'building')
stonecut('stormstone_bricks_from_stonecutting', 'crownfall:stormstone', 'crownfall:stormstone_bricks')
stonecut('chiseled_stormstone_from_stonecutting', 'crownfall:stormstone', 'crownfall:chiseled_stormstone')
shaped('stormseeker_sigil', [' A ', 'ACA', ' F '], {'A': 'minecraft:amethyst_shard', 'C': 'minecraft:compass', 'F': 'minecraft:feather'},
       'crownfall:stormseeker_sigil')
shaped('hollow_altar', ['SCS', 'BXB', 'BBB'], {'S': SC, 'C': 'crownfall:chiseled_stormstone', 'X': 'crownfall:skycrystal_block',
                                                'B': 'crownfall:stormstone_bricks'}, 'crownfall:hollow_altar')
shaped('wyvern_roost', ['S S', 'BXB', 'BBB'], {'S': SC, 'X': 'crownfall:skycrystal_block', 'B': 'crownfall:stormstone_bricks'},
       'crownfall:wyvern_roost')

# =====================================================================================================================
# tags
# =====================================================================================================================
def tag(path, values, ns='minecraft'):
    w('data/%s/tags/%s.json' % (ns, path), {'replace': False, 'values': values})


blocks_all = ['crownfall:%s' % b for b in ['stormstone', 'stormstone_bricks', 'chiseled_stormstone', 'skycrystal_ore', 'skycrystal_block',
                                           'storm_crystal', 'wyvern_roost', 'hollow_altar']]
tag('block/mineable/pickaxe', blocks_all)
tag('block/needs_iron_tool', ['crownfall:skycrystal_ore', 'crownfall:skycrystal_block'])
tag('item/relics', ['crownfall:crown_shard'], NS)
ARMOR = ['crownfall:skycrystal_helmet', 'crownfall:skycrystal_chestplate', 'crownfall:skycrystal_leggings', 'crownfall:skycrystal_boots']
tag('item/enchantable/head_armor', [ARMOR[0]])
tag('item/enchantable/chest_armor', [ARMOR[1]])
tag('item/enchantable/leg_armor', [ARMOR[2]])
tag('item/enchantable/foot_armor', [ARMOR[3]])
tag('item/enchantable/armor', ARMOR)
tag('item/enchantable/equippable', ARMOR)
tag('item/enchantable/durability', ARMOR + ['crownfall:crownbreaker'])
for t in ('sword', 'sharp_weapon', 'weapon', 'fire_aspect'):
    tag('item/enchantable/%s' % t, ['crownfall:crownbreaker'])
tag('worldgen/structure/storm_spires', ['crownfall:storm_spire'], NS)
LOW_BIOMES = ['plains', 'sunflower_plains', 'forest', 'flower_forest', 'birch_forest', 'old_growth_birch_forest', 'dark_forest', 'taiga',
              'snowy_plains', 'savanna', 'desert', 'swamp', 'mangrove_swamp', 'beach', 'river', 'ocean', 'deep_ocean', 'cold_ocean',
              'deep_cold_ocean', 'lukewarm_ocean', 'deep_lukewarm_ocean', 'warm_ocean', 'jungle', 'sparse_jungle', 'meadow']
tag('worldgen/biome/has_sky_islands', ['minecraft:' + b for b in LOW_BIOMES], NS)

# =====================================================================================================================
# worldgen: sky islands
# =====================================================================================================================
def structure(name, start_y, spawns):
    d('worldgen/structure/%s.json' % name, {
        'type': 'minecraft:jigsaw',
        'biomes': '#crownfall:has_sky_islands',
        'step': 'surface_structures',
        'spawn_overrides': {'monster': {'bounding_box': 'piece', 'spawns': spawns}},
        'terrain_adaptation': 'none',
        'start_pool': 'crownfall:%s/start' % name,
        'size': 1,
        'start_height': {'absolute': start_y},
        'max_distance_from_center': 80,
        'use_expansion_hack': False,
    })
    d('worldgen/template_pool/%s/start.json' % name, {'fallback': 'minecraft:empty', 'elements': [{'weight': 1, 'element': {
        'element_type': 'minecraft:single_pool_element', 'location': 'crownfall:%s/main' % name,
        'projection': 'rigid', 'processors': 'minecraft:empty'}}]})


structure('storm_spire', 140, [
    {'type': 'crownfall:crowned_sentinel', 'weight': 10, 'minCount': 1, 'maxCount': 2},
    {'type': 'crownfall:shardling', 'weight': 8, 'minCount': 2, 'maxCount': 4},
    {'type': 'crownfall:crystal_wisp', 'weight': 5, 'minCount': 1, 'maxCount': 1}])
structure('crystal_islet', 128, [
    {'type': 'crownfall:shardling', 'weight': 10, 'minCount': 2, 'maxCount': 4},
    {'type': 'crownfall:crystal_wisp', 'weight': 6, 'minCount': 1, 'maxCount': 2}])
d('worldgen/structure_set/storm_spires.json', {'structures': [{'structure': 'crownfall:storm_spire', 'weight': 1}],
                                               'placement': {'type': 'minecraft:random_spread', 'spacing': 32, 'separation': 12, 'salt': 748201933}})
d('worldgen/structure_set/crystal_islets.json', {'structures': [{'structure': 'crownfall:crystal_islet', 'weight': 1}],
                                                 'placement': {'type': 'minecraft:random_spread', 'spacing': 16, 'separation': 6, 'salt': 551029384}})
print('assets + data written')
