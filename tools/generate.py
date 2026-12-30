#!/usr/bin/env python3
"""Genera todos los recursos del mod en src/main/resources. Uso: python3 tools/generate.py [--fast: omite construcciones]"""
import json, os, sys, shutil
from concurrent.futures import ProcessPoolExecutor
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from content import *; import quests, item_art as art, mobs_models as mm, dungeons, realms
R = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), 'src/main/resources'); A = R + '/assets/potz/'; DT = R + '/data/potz/'; MC = R + '/data/minecraft/'
def J(p, o): os.makedirs(os.path.dirname(p), exist_ok=True); open(p, 'w', encoding='utf-8').write(json.dumps(o, ensure_ascii=False, indent=2) + '\n')
def P(p, im): os.makedirs(os.path.dirname(p), exist_ok=True); im.save(p)
es, en = {}, {}
TNAMES = [t[0] for t in TIERS]; PIECES = [('helmet', 'Yelmo', 'Helmet'), ('chestplate', 'Pechera', 'Chestplate'), ('leggings', 'Grebas', 'Leggings'), ('boots', 'Botas', 'Boots')]
ADJ = {('bone', 'chestplate'): 'Ósea', ('bone', 'leggings'): 'Óseas', ('bone', 'boots'): 'Óseas', ('infernal', 'leggings'): 'Infernales', ('infernal', 'boots'): 'Infernales'}
def item(id, img, e, n, handheld=False):
    P(A + f'textures/item/{id}.png', img); J(A + f'models/item/{id}.json', {'parent': 'minecraft:item/' + ('handheld' if handheld else 'generated'), 'textures': {'layer0': 'potz:item/' + id}})
    J(A + f'items/{id}.json', {'model': {'type': 'minecraft:model', 'model': 'potz:item/' + id}}); es['item.potz.' + id] = e; en['item.potz.' + id] = n
def items():
    for i, (id, sh, e, n, c) in enumerate(RAW): item(id, art.auto(id, art.ESS[sh], art.ramp(c), spark=.08), e, n)
    for i, (t, e, n, c, g) in enumerate(TIERS):
        item(t + '_ingot', art.ingot(t, c, g), INGOT[i], n + ' Ingot')
        for k, pe, pn in PIECES: item(f'{t}_{k}', art.armor_item(t + k, k, c, g), f'{pe} {ADJ.get((t, k), e)}', f'{n} {pn}')
        P(A + f'textures/entity/equipment/humanoid/{t}.png', art.armor_layer(t, c, g, False)); P(A + f'textures/entity/equipment/humanoid_leggings/{t}.png', art.armor_layer(t, c, g, True))
        L = [{'texture': 'potz:' + t}]; J(A + f'equipment/{t}.json', {'layers': {'humanoid': L, 'humanoid_leggings': L}})
    for w in WEAPONS: item(w[0], art.weapon(w[0], w[1], *w[3:6]), w[6], w[7], True)
    for n, c, k in BOLTS: item('bolt_' + n, art.bolt(n, c, k), 'Proyectil', 'Bolt')
    for i, b in enumerate(BOSSES): item('sigil_' + b[0], art.sigil(b[0], b[4], i), 'Sigilo: ' + b[1], 'Sigil: ' + b[2])
    for m in MOBS + BOSSES: item(m[0] + '_spawn_egg', art.egg(m[0], m[3], m[4]), 'Generar ' + m[1], m[2] + ' Spawn Egg'); es['entity.potz.' + m[0]] = m[1]; en['entity.potz.' + m[0]] = m[2]
    item('quest_book', art.book(), 'Crónica de las Ruinas', 'Chronicle of the Ruins'); item('dungeon_compass', art.compass(), 'Brújula de Ruinas', 'Ruin Compass'); item('vital_elixir', art.flask(), 'Elixir Vital', 'Vital Elixir'); item('altar_core', art.core(), 'Núcleo de Altar', 'Altar Core')
    for act in (True, False):
        s = '' if act else '_off'; P(A + f'textures/block/altar_top{s}.png', art.altar('top', act)); P(A + f'textures/block/altar_side{s}.png', art.altar('side', act))
        J(A + f'models/block/dungeon_altar{s}.json', {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': 'potz:block/altar_top' + s, 'side': 'potz:block/altar_side' + s, 'bottom': 'minecraft:block/polished_deepslate'}})
    J(A + 'blockstates/dungeon_altar.json', {'variants': {'charged=true': {'model': 'potz:block/dungeon_altar'}, 'charged=false': {'model': 'potz:block/dungeon_altar_off'}}})
    J(A + 'items/dungeon_altar.json', {'model': {'type': 'minecraft:model', 'model': 'potz:block/dungeon_altar'}}); es['block.potz.dungeon_altar'] = 'Altar del Velo'; en['block.potz.dungeon_altar'] = 'Veil Altar'
def models():
    for f in mm.REGULAR + mm.BOSSES:
        m = f(); img, glow = m.bake(); P(A + f'textures/entity/{m.name}.png', img); P(A + f'textures/entity/{m.name}_glow.png', glow); J(R + f'/potz/models/{m.name}.json', m.json())
# ------------------------------------------------------------ botin
def cnt(a, b): return {'type': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': a, 'max': b}}
def E(name, a=1, b=None, w=1, *mods):
    o = {'type': 'minecraft:item', 'name': name if ':' in name else 'potz:' + name, 'weight': w}; ms = ([cnt(a, b)] if b else [cnt(a, a)] if a > 1 else []) + list(mods)
    if ms: o['modifier'] = ms
    return o
def ench(a, b): return {'type': 'minecraft:enchant_with_levels', 'levels': {'type': 'minecraft:uniform', 'min': a, 'max': b}, 'options': '#minecraft:on_random_loot'}
def pool(rolls, *entries, chance=None):
    p = {'rolls': rolls if isinstance(rolls, int) else {'type': 'minecraft:uniform', 'min': rolls[0], 'max': rolls[1]}, 'entries': list(entries)}
    if chance: p['condition'] = {'type': 'minecraft:random_chance', 'chance': chance}
    return p
LOOK = {'type': 'minecraft:enchanted_count_increase', 'enchantment': 'minecraft:looting', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 1}}
BOSS_WEAPON = ['reaver_scythe', 'weaver_dagger', 'pharaoh_staff', 'frost_sword', 'frost_staff', 'storm_spear', 'storm_hammer', 'infernal_greatsword', 'soul_scythe', 'devourer_edge']
def loot():
    tier = {m: quests.TIER[c] for c, ms in enumerate(quests.CH_MOBS) for m in ms}
    for m, *_ in MOBS:
        t = tier[m]; k = {'type': 'minecraft:killed_by_player'}; J(DT + f'loot_table/entities/{m}.json', {'type': 'minecraft:entity', 'pools': [{'condition': k, 'rolls': 1, 'entries': [E(RAW[t][0], 0, 1 if m in ('broodling', 'plague_rat') else 2, 1, LOOK)]},
          {'condition': {'type': 'minecraft:all_of', 'terms': [k, {'type': 'minecraft:random_chance', 'chance': .05}]}, 'rolls': 1, 'entries': [E('vital_elixir', 1, None, 3), E('minecraft:golden_apple', 1, None, 2), E(TNAMES[t] + '_ingot', 1, None, 2)]}]})
    for i, (b, *_r) in enumerate(BOSSES):
        t = quests.TIER[i]; J(DT + f'loot_table/entities/{b}.json', {'type': 'minecraft:entity', 'pools': [pool(1, E('sigil_' + b)), pool(1, E(RAW[t][0], 8 + 2 * t, 14 + 2 * t))]})
        # cofre del reino: solo tras vencer al jefe
        J(DT + f'loot_table/chests/realm_{b}.json', {'type': 'minecraft:chest', 'pools': [pool(1, E(BOSS_WEAPON[i], 1, None, 1, *([] if i == 9 else [ench(20 + 2 * i, 30 + 2 * i)]))), pool(1, E(TNAMES[t] + '_ingot', 5 + t, 9 + t)), pool((2, 3), *[E(f'{TNAMES[t]}_{k}', 1, None, 2, ench(18 + 2 * i, 28 + 2 * i)) for k, *_ in PIECES], E('minecraft:enchanted_golden_apple', 1, 1 + t // 2 + 1, 3)),
          pool((3, 5), E('minecraft:diamond', 3 + i, 6 + i, 4), E('minecraft:experience_bottle', 10, 20 + i * 2, 3), E('vital_elixir', 2, 5, 3), E('altar_core', 1, None, 2), E('minecraft:netherite_scrap', 1, 2 + t, 1 + t), E('minecraft:totem_of_undying', 1, None, 1 + t // 2))]})
        # cofres del monumento: escalan con el capitulo
        hi = [E('minecraft:golden_apple', 1, 2, 3), E('minecraft:diamond', 1, 2 + i // 2, 2 + i // 2), E('minecraft:enchanted_golden_apple', 1, None, 1 + i // 4), E('minecraft:netherite_scrap', 1, 1 + t, max(1, i - 3)), E('altar_core', 1, None, 1 + t // 2)]
        J(DT + f'loot_table/chests/{DUNGEONS[i][0]}.json', {'type': 'minecraft:chest', 'pools': [pool((3, 5), E('minecraft:iron_ingot', 3, 8 + i, 8), E('minecraft:gold_ingot', 3, 7 + i, 6), E('minecraft:emerald', 1, 4 + i, 5), E('minecraft:cooked_beef', 3, 8, 6), E('minecraft:arrow', 8, 24, 4), E('minecraft:experience_bottle', 2, 6 + i, 4), E('minecraft:ender_pearl', 1, 3, 2)),
          pool((1, 2 + i // 4), E(RAW[t][0], 2 + t, 6 + t, 6), E('vital_elixir', 1, 2 + i // 4, 4), E(TNAMES[t] + '_ingot', 1, 2 + t // 2, 2)), pool(1 + i // 4, *hi), pool(1, *[E(f'{TNAMES[t]}_{k}', 1, None, 1, ench(5 + 2 * i, 15 + 2 * i)) for k, *_ in PIECES], *[E(w[0], 1, None, 1, ench(5 + 2 * i, 15 + 2 * i)) for w in WEAPONS if w[2] == t and w[0] != 'devourer_edge'], chance=.18 + .02 * i)]})
# ------------------------------------------------------------ recetas y etiquetas
def recipes():
    def shaped(id, pat, key, n=1, cat='equipment'): J(DT + f'recipe/{id}.json', {'type': 'minecraft:crafting_shaped', 'category': cat, 'pattern': pat, 'key': {k: v if ':' in v else 'potz:' + v for k, v in key.items()}, 'result': {'id': 'potz:' + id, **({'count': n} if n > 1 else {})}})
    def shapeless(id, ing, n=1): J(DT + f'recipe/{id}.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': [v if ':' in v else 'potz:' + v for v in ing], 'result': {'id': 'potz:' + id, **({'count': n} if n > 1 else {})}})
    ex = [['minecraft:iron_ingot'] * 4, ['bone_ingot', 'minecraft:diamond'], ['frost_ingot', 'minecraft:diamond'], ['storm_ingot', 'minecraft:netherite_scrap'], ['infernal_ingot', 'minecraft:netherite_ingot']]
    for i, t in enumerate(TNAMES):
        g = t + '_ingot'; shapeless(g, [RAW[i][0]] * 4 + ex[i])
        for k, p in (('helmet', ['XXX', 'X X']), ('chestplate', ['X X', 'XXX', 'XXX']), ('leggings', ['XXX', 'X X', 'X X']), ('boots', ['X X', 'X X'])): shaped(f'{t}_{k}', p, {'X': g})
    PT = dict(sword=[' X ', 'RXR', ' S '], dagger=[' X', 'R ', 'S '], great=['RXR', 'XXX', ' S '], staff=['RXR', ' S ', ' S '], spear=['  X', ' SR', 'S R'], hammer=['XXX', 'XSX', 'RSR'], scythe=['XXR', ' SX', 'S  '])
    for w in WEAPONS:
        if w[0] == 'devourer_edge': continue
        t = w[2]; key = {'X': TNAMES[t] + '_ingot', 'R': RAW[t][0], 'S': 'minecraft:stick' if t < 3 else 'minecraft:blaze_rod'}; pat = PT[w[1]]
        if w[0] == 'pharaoh_staff': pat = ['GXG', 'RSR', ' S ']; key['G'] = 'minecraft:gold_block'
        shaped(w[0], pat, key)
    shaped('altar_core', ['OMO', 'MEM', 'OMO'], {'O': 'minecraft:obsidian', 'M': '#potz:raw_materials', 'E': 'minecraft:ender_pearl'}, cat='misc'); shapeless('vital_elixir', ['minecraft:glass_bottle', 'minecraft:glass_bottle', 'minecraft:golden_carrot', '#potz:raw_materials', 'minecraft:sweet_berries'], 2); shapeless('quest_book', ['minecraft:book', 'minecraft:lapis_lazuli']); shapeless('dungeon_compass', ['minecraft:compass', 'minecraft:amethyst_shard', 'minecraft:gold_ingot'])
def T(base, kind, name, vals): J(f'{base}tags/{kind}/{name}.json', {'values': [v if ':' in v else 'potz:' + v for v in vals]})
def tags():
    T(DT, 'item', 'raw_materials', [r[0] for r in RAW])
    for t in TNAMES: T(DT, 'item', 'repairs_' + t, [t + '_ingot'])
    T(MC, 'item', 'swords', [w[0] for w in WEAPONS])
    for k, tg in (('helmet', 'head_armor'), ('chestplate', 'chest_armor'), ('leggings', 'leg_armor'), ('boots', 'foot_armor')): T(MC, 'item', tg, [f'{t}_{k}' for t in TNAMES])
    for n in ('bypasses_armor', 'bypasses_cooldown', 'no_knockback'): T(MC, 'damage_type', n, ['ruin'])
    J(DT + 'damage_type/ruin.json', {'exhaustion': .1, 'message_id': 'ruin', 'scaling': 'when_caused_by_living_non_player'})
    es.update({'death.attack.ruin': '%1$s fue consumido por la ruina', 'death.attack.ruin.player': '%1$s fue consumido por la ruina de %2$s'}); en.update({'death.attack.ruin': '%1$s was consumed by ruin', 'death.attack.ruin.player': "%1$s was consumed by %2$s's ruin"})
    B = [b[0] for b in BOSSES]; T(DT, 'entity_type', 'bosses', B); T(DT, 'entity_type', 'ruin_creatures', [m[0] for m in MOBS + BOSSES])
    T(MC, 'entity_type', 'fall_damage_immune', B + ['storm_harpy', 'void_eye', 'crystal_sentinel', 'sand_wraith', 'frost_shade', 'soul_reaper', 'void_walker', 'weaver', 'broodling'])
    T(MC, 'entity_type', 'undead', ['crypt_stalker', 'bone_reaver', 'grave_brute', 'soul_reaper', 'crypt_warden', 'crimson_pharaoh', 'archlich']); T(MC, 'entity_type', 'arthropod', ['weaver', 'broodling', 'scarab', 'deep_crawler', 'weaver_queen'])
    T(MC, 'entity_type', 'freeze_immune_entity_types', ['frost_knight', 'frost_shade', 'glacial_king']); T(MC, 'entity_type', 'cannot_be_pushed_onto_boats', B)
# ------------------------------------------------------------ mundo
BIOMES = [['plains', 'sunflower_plains', 'forest', 'birch_forest', 'flower_forest', 'meadow', 'old_growth_birch_forest', 'dappled_forest'], ['dark_forest', 'jungle', 'sparse_jungle', 'bamboo_jungle', 'pale_garden'], ['desert', 'badlands', 'wooded_badlands', 'savanna'], ['snowy_plains', 'ice_spikes', 'snowy_taiga'], ['swamp', 'mangrove_swamp'], ['windswept_hills', 'windswept_forest', 'windswept_gravelly_hills', 'stony_peaks', 'meadow', 'grove', 'cherry_grove', 'snowy_slopes', 'old_growth_spruce_taiga'], ['taiga', 'old_growth_pine_taiga', 'old_growth_spruce_taiga', 'plains', 'forest', 'savanna', 'savanna_plateau'], ['nether_wastes', 'basalt_deltas', 'crimson_forest'], ['soul_sand_valley', 'warped_forest'], ['end_highlands', 'end_midlands']]
SPREAD = [(26, 10), (24, 9), (24, 9), (26, 10), (22, 8), (28, 11), (34, 13), (18, 7), (18, 7), (26, 10)]
#          cielo      niebla     fin    luz amb.   tinte cielo particula                     prob   estrellas musica/ambiente
SKY = [('#1c4a30', '#3c7850', 210, '#88b090', '#c8ffd4', 'ash', .012, .9, 'soul_sand_valley'), ('#3a0410', '#5a0a1c', 160, '#7a4650', '#ff8090', 'crimson_spore', .02, .35, 'crimson_forest'), ('#c8741a', '#e8a040', 200, '#a08050', '#ffd080', 'white_ash', .03, .0, 'nether_wastes'),
 ('#04152e', '#8fc8ec', 170, '#8098b0', '#c8ecff', 'snowflake', .025, 1.0, None), ('#0a2a2c', '#1f5a4c', 170, '#6a9080', '#a0ffd8', 'spore_blossom_air', .02, .6, 'warped_forest'), ('#2c3a4c', '#74879a', 150, '#9098a4', '#c0dcff', 'rain', .02, .0, 'basalt_deltas'),
 ('#12061f', '#2c1244', 190, '#8a70a8', '#d8a0ff', 'glow', .004, .0, None), ('#1a0400', '#6a1a04', 210, '#a07050', '#ffb060', 'small_flame', .008, .5, 'basalt_deltas'), ('#060a26', '#122a4e', 180, '#6a80a0', '#90e0ff', 'soul', .004, 1.0, 'soul_sand_valley'), ('#050008', '#1c0428', 190, '#80609a', '#ff90f0', 'reverse_portal', .02, 1.0, 'warped_forest')]
REALM = [('inverted_graveyard', 'El Cementerio Invertido', 'The Inverted Graveyard'), ('crimson_loom', 'El Telar Carmesí', 'The Crimson Loom'), ('eclipse_hourglass', 'El Reloj del Eclipse', 'The Eclipse Hourglass'), ('frozen_tsunami', 'La Ola que Nunca Cayó', 'The Wave That Never Fell'), ('drowned_bloom', 'La Flor Ahogada', 'The Drowned Bloom'),
 ('hurricane_eye', 'El Ojo del Huracán', 'The Eye of the Hurricane'), ('titan_palm', 'La Palma del Titán', "The Titan's Palm"), ('star_forge', 'La Fragua de la Estrella', 'The Star Forge'), ('shattered_choir', 'El Coro Hecho Añicos', 'The Shattered Choir'), ('devourer_eye', 'El Iris del Devorador', "The Devourer's Iris")]
def world():
    for i, (d, e, n) in enumerate(DUNGEONS):
        T(DT, 'worldgen/biome', 'has_structure/' + d, ['minecraft:' + b for b in BIOMES[i]]); J(DT + f'worldgen/structure/{d}.json', {'type': 'potz:dungeon', 'biomes': f'#potz:has_structure/{d}', 'dungeon': i, 'spawn_overrides': {'monster': {'bounding_box': 'piece', 'spawns': [{'type': 'potz:' + m, 'weight': 10, 'count': {'type': 'minecraft:uniform', 'min_inclusive': 1, 'max_inclusive': 3}} for m in quests.CH_MOBS[i]]}}, 'step': 'surface_structures', 'terrain_adaptation': 'none'})
        J(DT + f'worldgen/structure_set/{d}.json', {'structures': [{'structure': 'potz:' + d, 'weight': 1}], 'placement': {'type': 'minecraft:random_spread', 'spacing': SPREAD[i][0], 'separation': SPREAD[i][1], 'salt': 74120011 + i * 7919}}); T(DT, 'worldgen/structure', d, [d]); es['dungeon.potz.' + str(i)] = e; en['dungeon.potz.' + str(i)] = n
    T(DT, 'worldgen/structure', 'dungeons', [d[0] for d in DUNGEONS])
    for i, (r, e, n) in enumerate(REALM):
        sky, fog, fend, amb, lt, part, prob, star, snd = SKY[i]; es[f'realm.potz.{i}'] = e; en[f'realm.potz.{i}'] = n
        at = {'minecraft:visual/sky_color': sky, 'minecraft:visual/fog_color': fog, 'minecraft:visual/fog_start_distance': 24.0, 'minecraft:visual/fog_end_distance': float(fend), 'minecraft:visual/ambient_light_color': amb, 'minecraft:visual/sky_light_color': lt, 'minecraft:visual/sky_light_factor': .75, 'minecraft:visual/star_brightness': star, 'minecraft:visual/cloud_color': '#00000000', 'minecraft:visual/sun_angle': 180.0, 'minecraft:visual/moon_angle': 180.0,
              'minecraft:gameplay/bed_rule': {'can_set_spawn': 'never', 'can_sleep': 'never'}, 'minecraft:gameplay/respawn_anchor_works': False, 'minecraft:audio/background_music': {}, 'minecraft:visual/ambient_particles': [{'particle': {'type': 'minecraft:' + part}, 'probability': prob}]}
        if snd: at['minecraft:audio/ambient_sounds'] = {'loop': f'minecraft:ambient.{snd}.loop', 'additions': {'sound': f'minecraft:ambient.{snd}.additions', 'tick_chance': .008}}
        J(DT + f'dimension_type/{r}.json', {'ambient_light': .35, 'attributes': at, 'coordinate_scale': 1.0, 'has_ceiling': False, 'has_ender_dragon_fight': False, 'has_fixed_time': True, 'has_skylight': True, 'height': 256, 'logical_height': 256, 'min_y': 0, 'infiniburn': '#minecraft:infiniburn_overworld', 'monster_spawn_block_light_limit': 0, 'monster_spawn_light_level': 0, 'skybox': 'overworld'})
        J(DT + f'worldgen/feature/{r}.json', {'type': 'potz:realm', 'realm': i}); J(DT + f'worldgen/placed_feature/{r}.json', {'feature': 'potz:' + r, 'placement': []})
        J(DT + f'worldgen/biome/{r}.json', {'attributes': {}, 'carvers': [], 'downfall': 0.0, 'effects': {'water_color': '#3f76e4'}, 'features': [['potz:' + r]], 'has_precipitation': False, 'temperature': .5}); es['biome.potz.' + r] = e; en['biome.potz.' + r] = n
        J(DT + f'dimension/{r}.json', {'type': 'potz:' + r, 'generator': {'type': 'minecraft:flat', 'settings': {'biome': 'potz:' + r, 'features': True, 'lakes': False, 'layers': [{'block': 'minecraft:structure_void', 'height': 1}], 'structure_overrides': []}}})
def icon():
    from PIL import Image
    im = Image.new('RGBA', (128, 128), (18, 14, 26, 255))
    for i in range(10):
        s = Image.open(A + f'textures/item/sigil_{BOSSES[i][0]}.png').convert('RGBA'); import math; a = i * math.pi / 5 - math.pi / 2; x, y = int(56 + 46 * math.cos(a)), int(56 + 46 * math.sin(a)); im.alpha_composite(s, (x, y))
    w = Image.open(A + 'textures/item/devourer_edge.png').convert('RGBA'); w = w.resize((64, 64), Image.NEAREST); im.alpha_composite(w, (32, 32)); P(A + 'icon.png', im)
def advancements():
    def adv(id, parent, icon, te, tn, de, dn, trig, cond, frame='task', bg=None):
        d = {'icon': {'id': 'potz:' + icon}, 'title': {'translate': f'advancements.potz.{id}.title'}, 'description': {'translate': f'advancements.potz.{id}.description'}, 'frame': frame}
        if bg: d['background'] = bg
        J(DT + f'advancement/{id}.json', {**({'parent': 'potz:' + parent} if parent else {}), 'display': d, 'criteria': {'done': {'trigger': trig, 'conditions': cond}}, 'requirements': [['done']]}); es[f'advancements.potz.{id}.title'] = te; en[f'advancements.potz.{id}.title'] = tn; es[f'advancements.potz.{id}.description'] = de; en[f'advancements.potz.{id}.description'] = dn
    adv('root', None, 'quest_book', 'Diez Ruinas', 'Ten Ruins', 'El mundo recuerda lo que enterró', 'The world remembers what it buried', 'minecraft:inventory_changed', {'items': [{'items': 'potz:quest_book'}]}, bg='minecraft:gui/advancements/backgrounds/stone'); prev = 'root'
    for i, (b, e, n, *_r) in enumerate(BOSSES): adv('realm_' + str(i), prev, 'dungeon_altar', REALM[i][1], REALM[i][2], 'Cruza el velo', 'Cross the veil', 'minecraft:changed_dimension', {'to': 'potz:' + REALM[i][0]}); adv('kill_' + b, f'realm_{i}', 'sigil_' + b, e, n, 'Vence al jefe en su propio reino', 'Defeat the boss in its own realm', 'minecraft:player_killed_entity', {'entity': {'type': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'minecraft:entity_type': 'potz:' + b}}}, 'challenge' if i > 6 else 'goal'); prev = 'kill_' + b
def text():
    Q, a, b = quests.build(REALM); es.update(a); en.update(b); J(R + '/potz/quests.json', Q)
    for k, e, n in TEXT: es[k] = e; en[k] = n
    for w, e, n in ABIL: es[f'item.potz.{w}.ability'] = e; en[f'item.potz.{w}.ability'] = n
    for t, e, n in SETB: es[f'set.potz.{t}'] = e; en[f'set.potz.{t}'] = n
    for l in ('es_es', 'es_mx', 'es_ar', 'es_cl', 'es_uy', 'es_ve', 'es_ec'): J(A + f'lang/{l}.json', es)
    J(A + 'lang/en_us.json', en); return len(Q)
def build(k):
    f = (dungeons.ALL + realms.REALMS)[k]; b = f()
    if k < 10: c, miss = b.reach(); assert not miss, (b.name, miss)
    b.connect(); os.makedirs(R + '/potz/builds', exist_ok=True); b.export(R + f'/potz/builds/{b.name}.dat'); return b.name, b.a.shape, list(b.start), b.pal
if __name__ == '__main__':
    if os.path.isdir(A): shutil.rmtree(A)
    for d in ('potz/models',): shutil.rmtree(R + '/' + d, ignore_errors=True)
    shutil.rmtree(DT, ignore_errors=True); shutil.rmtree(MC, ignore_errors=True)
    items(); models(); icon(); loot(); recipes(); tags(); world(); advancements(); print('misiones', text())
    if '--fast' not in sys.argv:
        with ProcessPoolExecutor(4) as ex:
            for r in ex.map(build, range(20)): print(*r[:3])
    print('archivos', sum(len(f) for _, _, f in os.walk(R)))
