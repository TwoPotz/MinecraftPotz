#!/usr/bin/env python3
"""Genera todos los recursos del mod en src/main/resources. Uso: python3 tools/generate.py [--fast: omite construcciones]"""
import json, os, sys, shutil
from concurrent.futures import ProcessPoolExecutor
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from content import *; import quests, item_art as art, item_art2 as art2, mobs_models as mm, mobs_new, mobs_lords, dungeons, dungeons2, dungeons3, myths, realms, realms2, ruins, arsenal, trims, vfx_art, systems, progress, mobs_allies, guide, re
R = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), 'src/main/resources'); A = R + '/assets/potz/'; DT = R + '/data/potz/'; MC = R + '/data/minecraft/'
def J(p, o): os.makedirs(os.path.dirname(p), exist_ok=True); open(p, 'w', encoding='utf-8').write(json.dumps(o, ensure_ascii=False, indent=2) + '\n')
def P(p, im): os.makedirs(os.path.dirname(p), exist_ok=True); im.save(p)
es, en = {}, {}
RU, MY = ruins.RUINS, ruins.MYTHS; NEW = [(c[0], c[1], c[2], c[3], c[4]) for c in ruins.C]; LORD = [(r['boss'], r['bes'], r['ben'], r['ea'], r['eb']) for r in RU + MY]
SITES = [d[0] for d in DUNGEONS] + [r['id'] for r in RU + MY]; ALLB = [b[0] for b in BOSSES] + [r['boss'] for r in RU + MY]; RANK = list(range(10)) + [r['rank'] for r in RU + MY]; ESSOF = {m: s[0] for s in arsenal.SETS if s not in arsenal.HUNT for m in s[12].split()}; ESSUP = {m: s[0] for s in arsenal.HUNT for m in s[12].split()}; ARMOF = {a['src']: a['id'] for a in arsenal.ARMS}
SPECS = {m[1]: m[3].split() for f in ('Bestiary', 'Creatures', 'Lords', 'Myths') for m in re.finditer(r'\b(?:mob|lord|boss)\("(\w+)",[^"]*"(\w+)", "([^"]*)"', open(R + '/../java/com/potz/' + f + '.java').read())}
TNAMES = [t[0] for t in TIERS]; PIECES = [('helmet', 'Yelmo', 'Helmet'), ('chestplate', 'Pechera', 'Chestplate'), ('leggings', 'Grebas', 'Leggings'), ('boots', 'Botas', 'Boots')]
ADJ = {('bone', 'chestplate'): 'Ósea', ('bone', 'leggings'): 'Óseas', ('bone', 'boots'): 'Óseas', ('infernal', 'leggings'): 'Infernales', ('infernal', 'boots'): 'Infernales', **{(k, p): v for k, v in (('stardust', 'Estelares'), ('sun', 'Solares'), ('crimson', 'Carmesíes')) for p in ('leggings', 'boots')}}
def item(id, img, e, n, handheld=False):
    P(A + f'textures/item/{id}.png', img); J(A + f'models/item/{id}.json', {'parent': 'minecraft:item/' + ('handheld' if handheld else 'generated'), 'textures': {'layer0': 'potz:item/' + id}})
    J(A + f'items/{id}.json', {'model': {'type': 'minecraft:model', 'model': 'potz:item/' + id}}); es['item.potz.' + id] = e; en['item.potz.' + id] = n
def items():
    progress.items(item, P, A, J, {**{m[0]: (m[3], m[4]) for m in MOBS + BOSSES + NEW + LORD}, 'origin': ('f4ead0', 'ffd860'), 'griffin': ('b8803c', 'f4ecd8')}, TIERS, RAW, es, en); item('origin_spawn_egg', art.egg('origin', 'f4ead0', 'ffd860'), 'Generar El Origen', 'The Origin Spawn Egg')
    for i, (id, sh, e, n, c) in enumerate(RAW): item(id, art.auto(id, art.ESS[sh], art.ramp(c), spark=.08), e, n)
    for i, (t, e, n, c, g) in enumerate(TIERS):
        item(t + '_ingot', art.ingot(t, c, g), INGOT[i], n + ' Ingot')
        for k, pe, pn in PIECES: item(f'{t}_{k}', art.armor_item(t + k, k, c, g), f'{pe} {ADJ.get((t, k), e)}', f'{n} {pn}')
        P(A + f'textures/entity/equipment/humanoid/{t}.png', art.armor_layer(t, c, g, False)); P(A + f'textures/entity/equipment/humanoid_leggings/{t}.png', art.armor_layer(t, c, g, True))
        L = [{'texture': 'potz:' + t}]; J(A + f'equipment/{t}.json', {'layers': {'humanoid': L, 'humanoid_leggings': L}})
    for w in WEAPONS: item(w[0], art.weapon(w[0], w[1], *w[3:6]), w[6], w[7], True)
    for (id, t, sh, c, g, e, n, ae, an, bs, bn, orn, _) in arsenal.SETS:
        item(id + '_essence', art2.essence(id, sh, c, g), e, n); es['set.potz.' + id] = bs; en['set.potz.' + id] = bn
        for k, pe, pn in PIECES: item(f'{id}_{k}', art2.helm_icon(id, c, g, orn) if k == 'helmet' else art.armor_item(id + k, k, c, g), f'{pe} {ADJ.get((id, k), ae)}', f'{an} {pn}')
        # el yelmo puesto es un modelo 3D propio; el resto usa la capa de armadura
        J(A + f'models/item/helm_{id}.json', art2.helm_model(id, orn)); P(A + f'textures/item/helm_{id}.png', art2.helm_texture(id, c, g)); J(A + f'items/{id}_helmet.json', {'model': {'type': 'minecraft:select', 'property': 'minecraft:display_context', 'cases': [{'when': 'head', 'model': {'type': 'minecraft:model', 'model': f'potz:item/helm_{id}'}}], 'fallback': {'type': 'minecraft:model', 'model': f'potz:item/{id}_helmet'}}})
        P(A + f'textures/entity/equipment/humanoid/{id}.png', art.armor_layer(id, c, g, False)); P(A + f'textures/entity/equipment/humanoid_leggings/{id}.png', art.armor_layer(id, c, g, True)); L = [{'texture': 'potz:' + id}]; J(A + f'equipment/{id}.json', {'layers': {'humanoid': L, 'humanoid_leggings': L}})
    for a in arsenal.ARMS: item(a['id'], art2.arm(a['id'], a['kind'], a['blade'], a['hilt'], a['gem']), a['es'], a['en'], True); es[f"item.potz.{a['id']}.ability"] = a['aes']; en[f"item.potz.{a['id']}.ability"] = a['aen']
    for n, c, k in arsenal.NEWBOLTS: item('bolt_' + n, art2.bolt(n, c, k), 'Proyectil', 'Bolt')
    item('horde_horn', art2.horn(), 'Cuerno de Horda', 'Horde Horn')
    for n, c, k in BOLTS: item('bolt_' + n, art.bolt(n, c, k), 'Proyectil', 'Bolt')
    for i, b in enumerate(BOSSES + LORD[:40]): item('sigil_' + b[0], art.sigil(b[0], b[4], i), 'Sigilo: ' + b[1], 'Sigil: ' + b[2]); es['entity.potz.eco_' + b[0]] = 'Eco: ' + b[1]; en['entity.potz.eco_' + b[0]] = 'Echo: ' + b[2]
    for m in MOBS + BOSSES + NEW + LORD: item(m[0] + '_spawn_egg', art.egg(m[0], m[3], m[4]), 'Generar ' + m[1], m[2] + ' Spawn Egg'); es['entity.potz.' + m[0]] = m[1]; en['entity.potz.' + m[0]] = m[2]
    item('quest_book', art.book(), 'Crónica de las Ruinas', 'Chronicle of the Ruins'); item('dungeon_compass', art.compass(), 'Brújula de Ruinas', 'Ruin Compass'); item('vital_elixir', art.flask(), 'Elixir Vital', 'Vital Elixir'); item('altar_core', art.core(), 'Núcleo de Altar', 'Altar Core')
    for act in (True, False):
        s = '' if act else '_off'; P(A + f'textures/block/altar_top{s}.png', art.altar('top', act)); P(A + f'textures/block/altar_side{s}.png', art.altar('side', act))
        J(A + f'models/block/dungeon_altar{s}.json', {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': 'potz:block/altar_top' + s, 'side': 'potz:block/altar_side' + s, 'bottom': 'minecraft:block/polished_deepslate'}})
    J(A + 'blockstates/dungeon_altar.json', {'variants': {'charged=true': {'model': 'potz:block/dungeon_altar'}, 'charged=false': {'model': 'potz:block/dungeon_altar_off'}}})
    J(A + 'items/dungeon_altar.json', {'model': {'type': 'minecraft:model', 'model': 'potz:block/dungeon_altar'}}); es['block.potz.dungeon_altar'] = 'Altar del Velo'; en['block.potz.dungeon_altar'] = 'Veil Altar'
TRIMAT = [(t[0], t[0] + '_ingot', t[4]) for t in TIERS] + [(x[0], x[0] + '_essence', x[4]) for x in arsenal.SETS]
def adornos():
    '''Patrones, materiales, plantillas y modelos con el relieve montado encima.'''
    M = lambda m, tint=False: {'type': 'minecraft:model', 'model': m, **({'tints': [{'type': 'potz:trim'}]} if tint else {})}; A0 = R + '/assets/minecraft/'
    P(A + 'textures/item/trim_shade.png', trims.shade()); disp = lambda k, rot, tr, sc: {k: {'rotation': rot, 'translation': tr, 'scale': [sc] * 3}}
    J(A + 'models/item/trim_base.json', {'gui_light': 'front', 'textures': {'0': 'potz:item/trim_shade', 'particle': 'potz:item/trim_shade'}, 'display': {**disp('ground', [0, 0, 0], [0, 2, 0], .5), **disp('head', [0, 180, 0], [0, 13, 7], 1), **disp('fixed', [0, 180, 0], [0, 0, 0], 1), **disp('thirdperson_righthand', [0, -90, 55], [0, 4, .5], .85), **disp('thirdperson_lefthand', [0, 90, -55], [0, 4, .5], .85), **disp('firstperson_righthand', [0, -90, 25], [1.13, 3.2, 1.13], .68), **disp('firstperson_lefthand', [0, 90, -25], [1.13, 3.2, 1.13], .68)}})
    for k, e, n, c, fe, fn in trims.ARMOR + trims.WEAPON:
        w = (k, e, n, c, fe, fn) in trims.WEAPON; id = k + ('_weapon_trim' if w else '_armor_trim'); item(id, trims.template(k, c, w), ('Adorno de arma: ' if w else 'Adorno de armadura: ') + e, n + (' Weapon Trim' if w else ' Armor Trim'))
        J(DT + f'trim_pattern/{k}.json', {'asset_id': 'potz:' + k, 'decal': False, 'description': {'translate': 'trim_pattern.potz.' + k}}); es['trim_pattern.potz.' + k] = f'{e}: {fe}'; en['trim_pattern.potz.' + k] = f'{n}: {fn}'
        if not w:
            for legs in (False, True): f = A + f"textures/trims/entity/humanoid{'_leggings' if legs else ''}/{k}.png"; P(f, trims.entity(k, legs)); J(f + '.mcmeta', {'palette': {'base_palette': 'trim_base'}})
            J(A + f'models/item/trim_band_{k}.json', trims.band(k))
    names = {**{t[0]: (INGOT[i], t[2] + ' Ingot') for i, t in enumerate(TIERS)}, **{x[0]: (x[5], x[6]) for x in arsenal.SETS}}
    for m, it, c in TRIMAT: P(A + f'textures/palettes/trim/{m}.png', trims.palette(c)); J(DT + f'trim_material/{m}.json', {'palette_id': 'potz:trim/' + m, 'description': {'color': '#' + c, 'translate': 'trim_material.potz.' + m}}); es['trim_material.potz.' + m], en['trim_material.potz.' + m] = names[m]
    # iconos de armadura
    from PIL import Image
    sets = TNAMES + [x[0] for x in arsenal.SETS]
    for piece, *_ in PIECES:
        P(A + f'textures/item/trim_{piece}.png', trims.piece_mask([Image.open(A + f'textures/item/{t}_{piece}.png').convert('RGBA') for t in sets])); J(A + f'models/item/trim_{piece}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'potz:item/trim_' + piece}})
        for t in sets:
            f = A + f'items/{t}_{piece}.json'; o = json.load(open(f))['model']; worn = o.get('cases'); flat = {'type': 'minecraft:composite', 'models': [M(f'potz:item/{t}_{piece}'), {'type': 'minecraft:condition', 'property': 'minecraft:has_component', 'component': 'minecraft:trim', 'on_true': M('potz:item/trim_' + piece, True), 'on_false': {'type': 'minecraft:empty'}}]}
            if worn: # yelmo 3D: cenefa en relieve; los patrones de vanilla usan la del laberinto
                B = lambda k: M('potz:item/trim_band_' + k, True); worn[0]['model'] = {'type': 'minecraft:composite', 'models': [worn[0]['model'], {'type': 'minecraft:condition', 'property': 'minecraft:has_component', 'component': 'minecraft:trim', 'on_true': {'type': 'minecraft:select', 'property': 'potz:trim_pattern', 'cases': [{'when': 'potz:' + a[0], 'model': B(a[0])} for a in trims.ARMOR], 'fallback': B('labyrinth')}, 'on_false': {'type': 'minecraft:empty'}}]}; o['fallback'] = flat; flat = o
            J(f, {'model': flat})
    # armas: relieve propio por silueta y patrón
    def deck(id, base, sil, out):
        for k, *_ in trims.WEAPON: f = A + f'models/item/trim/{id}_{k}.json'; os.makedirs(os.path.dirname(f), exist_ok=True); open(f, 'w').write(json.dumps(trims.relief(sil, k), separators=(',', ':')))
        J(out, {'model': {'type': 'minecraft:composite', 'models': [M(base), {'type': 'minecraft:select', 'property': 'potz:trim_pattern', 'cases': [{'when': 'potz:' + k, 'model': M(f'potz:item/trim/{id}_{k}', True)} for k, *_ in trims.WEAPON], 'fallback': {'type': 'minecraft:empty'}}]}})
    for w in [w[0] for w in WEAPONS] + [a['id'] for a in arsenal.ARMS]: deck(w, 'potz:item/' + w, Image.open(A + f'textures/item/{w}.png').convert('RGBA'), A + f'items/{w}.json')
    for kind, rows in (('sword', trims.SW), ('axe', trims.AX)):
        for k, *_ in trims.WEAPON: J(A + f'models/item/trim/{kind}_{k}.json', trims.relief(trims.silhouette(rows), k))
    for v in trims.VANILLA: kind = v.split('_')[1]; J(A0 + f'items/{v}.json', {'model': {'type': 'minecraft:composite', 'models': [M('minecraft:item/' + v), {'type': 'minecraft:select', 'property': 'potz:trim_pattern', 'cases': [{'when': 'potz:' + k, 'model': M(f'potz:item/trim/{kind}_{k}', True)} for k, *_ in trims.WEAPON], 'fallback': {'type': 'minecraft:empty'}}]}})
TEMPLATES = [k[0] + '_armor_trim' for k in trims.ARMOR] + [k[0] + '_weapon_trim' for k in trims.WEAPON]
def models():
    for f in mm.REGULAR + mm.BOSSES + mobs_new.COMMON + mobs_lords.LORDS + mobs_allies.ALLIES:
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
BOSS_WEAPON = ['reaver_scythe', 'weaver_dagger', 'pharaoh_staff', 'frost_sword', 'frost_staff', 'storm_spear', 'storm_hammer', 'infernal_greatsword', 'soul_scythe', 'devourer_edge'] + [ARMOF[b] for b in ALLB[10:]]
def loot():
    tier = {m: quests.TIER[c] for c, ms in enumerate(quests.CH_MOBS) for m in ms}; tier.update({c[0]: c[5] for c in ruins.C}); k = {'type': 'minecraft:killed_by_player'}
    for m, *_ in MOBS + NEW:
        t = tier[m]; ps = [{'condition': k, 'rolls': 1, 'entries': [E(RAW[t][0], 0, 1 if m in ('broodling', 'plague_rat') or m in ESSOF else 2, 1, LOOK)]},
          {'condition': {'type': 'minecraft:all_of', 'terms': [k, {'type': 'minecraft:random_chance', 'chance': .05}]}, 'rolls': 1, 'entries': [E('vital_elixir', 1, None, 3), E('minecraft:golden_apple', 1, None, 2), E(TNAMES[t] + '_ingot', 1, None, 2)]}]
        if m in ESSOF: ps.append({'condition': k, 'rolls': 1, 'entries': [E(ESSOF[m] + '_essence', 0, 2, 1, LOOK)]})
        if m in ESSUP: ps.append({'condition': k, 'rolls': 1, 'entries': [E(ESSUP[m] + '_essence', 0, 1, 1, LOOK)]})
        J(DT + f'loot_table/entities/{m}.json', {'type': 'minecraft:entity', 'pools': ps})
    for i, b in enumerate(ALLB):
        r = RANK[i]; t = quests.TIER[r]; near = [s for s in arsenal.SETS if abs(s[1] - t) <= 1]; own = sorted({ESSOF[m] for m in (RU + MY)[i - 10]['mobs'] if m in ESSOF}) if i > 9 else [s[0] for s in near if s[1] == t][:2]; own = own or [near[0][0]]
        J(DT + f'loot_table/entities/{b}.json', {'type': 'minecraft:entity', 'pools': ([pool(1, E('sigil_' + b))] if i < 50 else []) + [pool(1, E(RAW[t][0], 8 + 2 * t, 14 + 2 * t)), pool(1, *[E(e + '_essence', 6 + t, 12 + t) for e in own])] + ([pool(2, *[E(s[0] + '_essence', 6, 10) for s in arsenal.HUNT if s[1] <= (3 if r < 7 else 4)])] if r > 4 else [])})
        # cofre del jefe: solo tras vencerlo
        unique = i in (9, 49); J(DT + f'loot_table/chests/realm_{b}.json', {'type': 'minecraft:chest', 'pools': [pool(1, E(BOSS_WEAPON[i], 1, None, 1, *([] if unique else [ench(20 + 2 * r, 30 + 2 * r)]))), pool(1, E(TNAMES[t] + '_ingot', 5 + t, 9 + t)),
          pool((2, 3), *[E(f'{TNAMES[t]}_{p}', 1, None, 2, ench(18 + 2 * r, 28 + 2 * r)) for p, *_ in PIECES], *[E(f'{s[0]}_{p}', 1, None, 1, ench(18 + 2 * r, 28 + 2 * r)) for s in near for p, *_ in PIECES], E('minecraft:enchanted_golden_apple', 1, 1 + t // 2 + 1, 6)),
          pool((3, 5), E('minecraft:diamond', 3 + r, 6 + r, 4), E('minecraft:experience_bottle', 10, 20 + r * 2, 3), E('vital_elixir', 2, 5, 3), E('altar_core', 1, None, 2), E('horde_horn', 1, None, 1), E('minecraft:netherite_scrap', 1, 2 + t, 1 + t), E('minecraft:totem_of_undying', 1, None, 1 + t // 2)), pool(1, E(TEMPLATES[i % 18]), E(TEMPLATES[(i * 7 + 5) % 18]), chance=.6)]})
        # cofres de la ruina: escalan con su rango
        hi = [E('minecraft:golden_apple', 1, 2, 3), E('minecraft:diamond', 1, 2 + r // 2, 2 + r // 2), E('minecraft:enchanted_golden_apple', 1, None, 1 + r // 4), E('minecraft:netherite_scrap', 1, 1 + t, max(1, r - 3)), E('altar_core', 1, None, 1 + t // 2)]
        J(DT + f'loot_table/chests/{SITES[i]}.json', {'type': 'minecraft:chest', 'pools': [pool((3, 5), E('minecraft:iron_ingot', 3, 8 + r, 8), E('minecraft:gold_ingot', 3, 7 + r, 6), E('minecraft:emerald', 1, 4 + r, 5), E('minecraft:cooked_beef', 3, 8, 6), E('minecraft:arrow', 8, 24, 4), E('minecraft:experience_bottle', 2, 6 + r, 4), E('minecraft:ender_pearl', 1, 3, 2)),
          pool((1, 2 + r // 4), E(RAW[t][0], 2 + t, 6 + t, 6), E('vital_elixir', 1, 2 + r // 4, 4), E(TNAMES[t] + '_ingot', 1, 2 + t // 2, 2)), pool((1, 2), *[E(e + '_essence', 2, 5 + t) for e in own]), pool(1 + r // 4, *hi),
          pool(1, *[E(f'{TNAMES[t]}_{p}', 1, None, 2, ench(5 + 2 * r, 15 + 2 * r)) for p, *_ in PIECES], *[E(f'{e}_{p}', 1, None, 1, ench(5 + 2 * r, 15 + 2 * r)) for e in own for p, *_ in PIECES], *[E(w[0], 1, None, 1, ench(5 + 2 * r, 15 + 2 * r)) for w in WEAPONS if w[2] == t and w[0] != 'devourer_edge'], *[E(ARMOF[s[0]], 1, None, 2) for s in near if s[1] <= t and s[0] in ARMOF], chance=.18 + .02 * r), pool(1, E(TEMPLATES[i % 18]), chance=.15)]})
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
    for (id, t, *_) in arsenal.SETS:
        key = {'X': id + '_essence', 'I': TNAMES[t] + '_ingot'}
        for k, p in (('helmet', ['XIX', 'X X']), ('chestplate', ['X X', 'XIX', 'XXX']), ('leggings', ['XIX', 'X X', 'X X']), ('boots', ['X X', 'X X'])): shaped(f'{id}_{k}', p, key if any('I' in q for q in p) else {'X': id + '_essence'})
        if id in ARMOF: shaped(ARMOF[id], [' XI', ' SX', 'S  '], {**key, 'S': 'minecraft:stick' if t < 3 else 'minecraft:blaze_rod'})
    for a in arsenal.ARMS: # matajefes: su esencia, tres lingotes infernales o del vacío y una esencia de nivel alto
        if a['src'].startswith('forge_'): e = a['src'][6:]; shaped(a['id'], ['XIX', 'IRI', ' S '], {'X': e + '_essence', 'I': TNAMES[a['tier']] + '_ingot', 'R': ('crimson' if a['tier'] == 3 else 'echo' if e == 'sun' else 'sun') + '_essence', 'S': 'minecraft:blaze_rod'})
    shaped('horde_horn', ['RGR', ' B '], {'R': '#potz:raw_materials', 'G': 'minecraft:gold_ingot', 'B': 'minecraft:bone_block'}, cat='misc')
    shaped('altar_core', ['OMO', 'MEM', 'OMO'], {'O': 'minecraft:obsidian', 'M': '#potz:raw_materials', 'E': 'minecraft:ender_pearl'}, cat='misc'); shapeless('vital_elixir', ['minecraft:glass_bottle', 'minecraft:glass_bottle', 'minecraft:golden_carrot', '#potz:raw_materials', 'minecraft:sweet_berries'], 2); shapeless('quest_book', ['minecraft:book', 'minecraft:lapis_lazuli']); shapeless('dungeon_compass', ['minecraft:compass', 'minecraft:amethyst_shard', 'minecraft:gold_ingot'])
    progress.recipes(shaped, shapeless, TIERS, RAW)
    for k in TEMPLATES:
        w = k.endswith('_weapon_trim'); J(DT + f'recipe/{k}_smithing.json', {'type': 'minecraft:smithing_trim', 'template': 'potz:' + k, 'base': '#potz:trimmable_weapons' if w else '#minecraft:trimmable_armor', 'addition': '#minecraft:trim_materials', 'pattern': 'potz:' + k.split('_')[0]})
        shaped(k, ['#S#', '#C#', '###'], {'#': '#potz:raw_materials', 'S': k, 'C': 'minecraft:diamond'}, 2, 'misc')
def T(base, kind, name, vals): J(f'{base}tags/{kind}/{name}.json', {'values': [v if ':' in v else 'potz:' + v for v in vals]})
def tags():
    T(DT, 'item', 'raw_materials', [r[0] for r in RAW])
    T(DT, 'item', 'trimmable_weapons', ['#minecraft:swords', '#minecraft:axes']); T(MC, 'item', 'trim_materials', [m[1] for m in TRIMAT]); T(DT, 'item', 'trim_templates', TEMPLATES)
    for t in TNAMES: T(DT, 'item', 'repairs_' + t, [t + '_ingot'])
    for st in arsenal.SETS: T(DT, 'item', 'repairs_' + st[0], [st[0] + '_essence'])
    T(DT, 'item', 'essences', [st[0] + '_essence' for st in arsenal.SETS]); T(MC, 'item', 'swords', [w[0] for w in WEAPONS] + [a['id'] for a in arsenal.ARMS])
    for k, tg in (('helmet', 'head_armor'), ('chestplate', 'chest_armor'), ('leggings', 'leg_armor'), ('boots', 'foot_armor')): T(MC, 'item', tg, [f'{t}_{k}' for t in TNAMES + [x[0] for x in arsenal.SETS]])
    for n in ('wither_immune', 'dragon_immune'): T(MC, 'block', n, ['dungeon_altar'])
    for n in ('bypasses_armor', 'bypasses_cooldown', 'no_knockback'): T(MC, 'damage_type', n, ['ruin'])
    J(DT + 'damage_type/ruin.json', {'exhaustion': .1, 'message_id': 'ruin', 'scaling': 'when_caused_by_living_non_player'})
    es.update({'death.attack.ruin': '%1$s fue consumido por la ruina', 'death.attack.ruin.player': '%1$s fue consumido por la ruina de %2$s'}); en.update({'death.attack.ruin': '%1$s was consumed by ruin', 'death.attack.ruin.player': "%1$s was consumed by %2$s's ruin"})
    allm = [m[0] for m in MOBS + NEW] + ALLB + ['origin']; SPECS.setdefault('origin', ['boss', 'fly']); assert set(allm) == set(SPECS), set(allm) ^ set(SPECS); fl = lambda *f: [m for m in allm if set(f) & set(SPECS[m])]
    T(DT, 'entity_type', 'bosses', ALLB + ['origin']); T(DT, 'entity_type', 'ruin_creatures', allm)
    T(MC, 'entity_type', 'fall_damage_immune', sorted(set(ALLB + fl('fly') + ['sand_wraith', 'frost_shade', 'soul_reaper', 'void_walker', 'weaver', 'broodling', 'chess_knight', 'plumed_raptor', 'jester', 'marionette', 'ronin', 'paradox', 'gate_sentry'])))
    T(MC, 'entity_type', 'undead', ['crypt_stalker', 'bone_reaver', 'grave_brute', 'soul_reaper', 'crypt_warden', 'crimson_pharaoh', 'archlich', 'drowned_sailor', 'drowned_admiral', 'spartoi', 'bone_wyvern', 'bone_dragon', 'headless_executioner', 'vampire_count', 'charon', 'odysseus_shade', 'ash_conductor', 'headsman', 'empusa'])
    T(MC, 'entity_type', 'arthropod', ['weaver', 'broodling', 'scarab', 'deep_crawler', 'weaver_queen', 'lantern_moth', 'amber_wasp', 'geode_beetle', 'cannon_crab', 'moth_abbot', 'honey_empress', 'arachne'])
    T(MC, 'entity_type', 'freeze_immune_entity_types', ['frost_knight', 'frost_shade', 'glacial_king', 'ice_mammoth', 'yeti', 'ancient_mammoth', 'frozen_librarian']); T(MC, 'entity_type', 'cannot_be_pushed_onto_boats', ALLB + ['origin'])
# ------------------------------------------------------------ mundo
BIOMES = [['plains', 'sunflower_plains', 'forest', 'birch_forest', 'flower_forest', 'meadow', 'old_growth_birch_forest', 'dappled_forest'], ['dark_forest', 'jungle', 'sparse_jungle', 'bamboo_jungle', 'pale_garden'], ['desert', 'badlands', 'wooded_badlands', 'savanna'], ['snowy_plains', 'ice_spikes', 'snowy_taiga'], ['swamp', 'mangrove_swamp'], ['windswept_hills', 'windswept_forest', 'windswept_gravelly_hills', 'stony_peaks', 'meadow', 'grove', 'cherry_grove', 'snowy_slopes', 'old_growth_spruce_taiga'], ['taiga', 'old_growth_pine_taiga', 'old_growth_spruce_taiga', 'plains', 'forest', 'savanna', 'savanna_plateau'], ['nether_wastes', 'basalt_deltas', 'crimson_forest'], ['soul_sand_valley', 'warped_forest'], ['end_highlands', 'end_midlands']]
BIOMES += [ruins.G[r['bio']] for r in RU + MY]
#          cielo      niebla     fin    luz amb.   tinte cielo particula                     prob   estrellas musica/ambiente
SKY = [('#1c4a30', '#3c7850', 210, '#88b090', '#c8ffd4', 'ash', .012, .9, 'soul_sand_valley'), ('#3a0410', '#5a0a1c', 160, '#7a4650', '#ff8090', 'crimson_spore', .02, .35, 'crimson_forest'), ('#c8741a', '#e8a040', 200, '#a08050', '#ffd080', 'white_ash', .03, .0, 'nether_wastes'),
 ('#04152e', '#8fc8ec', 170, '#8098b0', '#c8ecff', 'snowflake', .025, 1.0, None), ('#0a2a2c', '#1f5a4c', 170, '#6a9080', '#a0ffd8', 'spore_blossom_air', .02, .6, 'warped_forest'), ('#2c3a4c', '#74879a', 150, '#9098a4', '#c0dcff', 'rain', .02, .0, 'basalt_deltas'),
 ('#12061f', '#2c1244', 190, '#8a70a8', '#d8a0ff', 'glow', .004, .0, None), ('#1a0400', '#6a1a04', 210, '#a07050', '#ffb060', 'small_flame', .008, .5, 'basalt_deltas'), ('#060a26', '#122a4e', 180, '#6a80a0', '#90e0ff', 'soul', .004, 1.0, 'soul_sand_valley'), ('#050008', '#1c0428', 190, '#80609a', '#ff90f0', 'reverse_portal', .02, 1.0, 'warped_forest')]
REALM = [('inverted_graveyard', 'El Cementerio Invertido', 'The Inverted Graveyard'), ('crimson_loom', 'El Telar Carmesí', 'The Crimson Loom'), ('eclipse_hourglass', 'El Reloj del Eclipse', 'The Eclipse Hourglass'), ('frozen_tsunami', 'La Ola que Nunca Cayó', 'The Wave That Never Fell'), ('drowned_bloom', 'La Flor Ahogada', 'The Drowned Bloom'),
 ('hurricane_eye', 'El Ojo del Huracán', 'The Eye of the Hurricane'), ('titan_palm', 'La Palma del Titán', "The Titan's Palm"), ('star_forge', 'La Fragua de la Estrella', 'The Star Forge'), ('shattered_choir', 'El Coro Hecho Añicos', 'The Shattered Choir'), ('devourer_eye', 'El Iris del Devorador', "The Devourer's Iris")]
SKY += [r['sky'] for r in RU]; REALM += [(r['realm'], r['res'], r['ren']) for r in RU]; KIND = ruins.OLD_KIND + [r['kind'] for r in RU + MY]
def world():
    names = [(e, n) for _, e, n in DUNGEONS] + [(r['es'], r['en']) for r in RU + MY]
    for i, d in enumerate(SITES):
        ms = quests.CH_MOBS[i] if i < 10 else (RU + MY)[i - 10]['mobs']; es['dungeon.potz.' + str(i)], en['dungeon.potz.' + str(i)] = names[i]
        T(DT, 'worldgen/biome', 'has_structure/' + d, ['minecraft:' + b for b in BIOMES[i]]); T(DT, 'worldgen/structure', d, [d])
        J(DT + f'worldgen/structure/{d}.json', {'type': 'potz:dungeon', 'biomes': f'#potz:has_structure/{d}', 'dungeon': i, 'spawn_overrides': {'monster': {'bounding_box': 'piece', 'spawns': [{'type': 'potz:' + m, 'weight': 10, 'count': {'type': 'minecraft:uniform', 'min_inclusive': 1, 'max_inclusive': 3}} for m in ms]}}, 'step': 'surface_structures', 'terrain_adaptation': 'none'})
    T(DT, 'worldgen/structure', 'dungeons', SITES)
    # un solo conjunto por dimensión, mitos incluidos: así la separación mínima vale entre todos los lugares, no solo entre los de su lista
    dim = lambda i: 'nether' if KIND[i] == 'nether' else 'end' if KIND[i] == 'end' else 'over'
    def sset(name, ids, sp, sep, salt, **k): J(DT + f'worldgen/structure_set/{name}.json', {'structures': [{'structure': 'potz:' + SITES[i], 'weight': 1} for i in ids], 'placement': {'type': 'minecraft:random_spread', 'spacing': sp, 'separation': sep, 'salt': salt, **k}})
    for q, sp, sep, far in ('over', 34, 22, {'exclusion_zone': {'other_set': 'minecraft:villages', 'chunk_count': 6}}), ('nether', 24, 14, {}), ('end', 26, 16, {}): sset('ruins_' + q, [i for i in range(70) if dim(i) == q], sp, sep, 74120011 + len(q) * 7919, **far)
    for old in ('myths_over', 'myths_nether'):
        if os.path.exists(DT + f'worldgen/structure_set/{old}.json'): os.remove(DT + f'worldgen/structure_set/{old}.json')
    for i, (r, e, n) in enumerate(REALM):
        sky, fog, fend, amb, lt, part, prob, star, snd = SKY[i]; es[f'realm.potz.{i}'] = e; en[f'realm.potz.{i}'] = n
        at = {'minecraft:visual/sky_color': sky, 'minecraft:visual/fog_color': fog, 'minecraft:visual/fog_start_distance': 24.0, 'minecraft:visual/fog_end_distance': float(fend), 'minecraft:visual/ambient_light_color': amb, 'minecraft:visual/sky_light_color': lt, 'minecraft:visual/sky_light_factor': .75, 'minecraft:visual/star_brightness': star, 'minecraft:visual/cloud_color': '#00000000', 'minecraft:visual/sun_angle': 180.0, 'minecraft:visual/moon_angle': 180.0,
              'minecraft:gameplay/bed_rule': {'can_set_spawn': 'never', 'can_sleep': 'never'}, 'minecraft:gameplay/respawn_anchor_works': False, 'minecraft:audio/background_music': {}, 'minecraft:visual/ambient_particles': [{'particle': {'type': 'minecraft:' + part}, 'probability': prob}]}
        if snd: at['minecraft:audio/ambient_sounds'] = {'loop': f'minecraft:ambient.{snd}.loop', 'additions': {'sound': f'minecraft:ambient.{snd}.additions', 'tick_chance': .008}}
        J(DT + f'dimension_type/{r}.json', {'ambient_light': .35, 'attributes': at, 'coordinate_scale': 1.0, 'has_ceiling': False, 'has_ender_dragon_fight': False, 'has_fixed_time': True, 'has_skylight': True, 'height': 256, 'logical_height': 256, 'min_y': 0, 'infiniburn': '#minecraft:infiniburn_overworld', 'monster_spawn_block_light_limit': 0, 'monster_spawn_light_level': 0, 'skybox': 'overworld'})
        J(DT + f'worldgen/feature/{r}.json', {'type': 'potz:realm', 'realm': i}); J(DT + f'worldgen/placed_feature/{r}.json', {'feature': 'potz:' + r, 'placement': []})
        J(DT + f'worldgen/biome/{r}.json', {'attributes': {}, 'carvers': [], 'downfall': 0.0, 'effects': {'water_color': '#3f76e4'}, 'features': [['potz:' + r]], 'has_precipitation': False, 'temperature': .5}); es['biome.potz.' + r] = e; en['biome.potz.' + r] = n
        J(DT + f'dimension/{r}.json', {'type': 'potz:' + r, 'generator': {'type': 'minecraft:flat', 'settings': {'biome': 'potz:' + r, 'features': True, 'lakes': False, 'layers': [{'block': 'minecraft:structure_void', 'height': 1}], 'structure_overrides': []}}})
    progress.world(J, T, DT, MC, pool, E)
def vfx():
    P(A + 'textures/vfx/atlas.png', vfx_art.atlas()); J(A + 'textures/vfx/atlas.png.mcmeta', {'texture': {'blur': True, 'clamp': True}})
    # terreno que una habilidad pesada puede hundir: nada de construcciones, menas ni troncos
    J(DT + 'tags/block/crater.json', {'values': ['#minecraft:' + t for t in 'base_stone_overworld base_stone_nether dirt sand badlands_terracotta ice snow leaves nylium'.split()] + ['minecraft:' + b for b in 'grass_block podzol mycelium mud gravel clay sandstone red_sandstone calcite dripstone_block pointed_dripstone moss_block pale_moss_block moss_carpet netherrack soul_sand soul_soil basalt magma_block end_stone snow snow_block powder_snow cobweb coarse_dirt rooted_dirt'.split()]})
    es['potz.ability_craters'], en['potz.ability_craters'] = 'Las habilidades pesadas rompen el terreno', 'Heavy abilities break terrain'
    for d, t in ((es, 'Cráteres de las habilidades'), (en, 'Ability craters')): d['gamerule.potz.ability_craters'] = t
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
    adv('root', None, 'quest_book', 'Cincuenta Ruinas', 'Fifty Ruins', 'El mundo recuerda lo que enterró', 'The world remembers what it buried', 'minecraft:inventory_changed', {'items': [{'items': 'potz:quest_book'}]}, bg='minecraft:gui/advancements/backgrounds/stone'); prev = 'root'
    for i, (b, e, n, *_r) in enumerate(BOSSES): adv('realm_' + str(i), prev, 'dungeon_altar', REALM[i][1], REALM[i][2], 'Cruza el velo', 'Cross the veil', 'minecraft:changed_dimension', {'to': 'potz:' + REALM[i][0]}); adv('kill_' + b, f'realm_{i}', 'sigil_' + b, e, n, 'Vence al jefe en su propio reino', 'Defeat the boss in its own realm', 'minecraft:player_killed_entity', {'entity': {'type': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'minecraft:entity_type': 'potz:' + b}}}, 'challenge' if i > 6 else 'goal'); prev = 'kill_' + b
    kill = lambda id, par, e, n, de, dn, icon, fr: adv('kill_' + id, par, icon, e, n, de, dn, 'minecraft:player_killed_entity', {'entity': {'type': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'minecraft:entity_type': 'potz:' + id}}}, fr)
    last = {}
    for i, r in enumerate(RU): kill(r['boss'], last.get(r['rank'], f"realm_{r['rank']}"), r['bes'], r['ben'], 'Vence al jefe en ' + r['res'], 'Defeat the boss in ' + r['ren'], 'sigil_' + r['boss'], 'challenge' if r['rank'] > 7 else 'goal'); last[r['rank']] = 'kill_' + r['boss']
    adv('myths', 'root', 'labrys', 'Mitos en pie', 'Living Myths', 'Consigue un arma de leyenda griega', 'Obtain a weapon of Greek legend', 'minecraft:inventory_changed', {'items': [{'items': 'potz:' + ARMOF[r['boss']]} for r in MY[:1]]})
    for i, r in enumerate(sorted(MY, key=lambda r: r['rank'])): kill(r['boss'], 'myths' if i % 5 == 0 else prev, r['bes'], r['ben'], r['es'], r['en'], ARMOF[r['boss']], 'challenge' if r['rank'] > 6 else 'goal'); prev = 'kill_' + r['boss']
    retos()
def retos():
    """Ramas de colección y retos: jefes, Grecia, armaduras puestas, armas y hordas."""
    B, T, KE = 'potz:', 'type', 'minecraft:player_killed_entity'; who = lambda **p: {T: 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'minecraft:' + k: v for k, v in p.items()}}
    def adv(id, parent, icon, te, tn, de, dn, crit, frame='task', xp=0, any=False):
        J(DT + f'advancement/{id}.json', {'parent': B + parent, 'display': {'icon': {'id': icon if ':' in icon else B + icon}, 'title': {'translate': f'advancements.potz.{id}.title'}, 'description': {'translate': f'advancements.potz.{id}.description'}, 'frame': frame}, 'criteria': crit, 'requirements': [list(crit)] if any else [[c] for c in crit], **({'rewards': {'experience': xp}} if xp else {})})
        for l, t, d in ((es, te, de), (en, tn, dn)): l[f'advancements.potz.{id}.title'] = t; l[f'advancements.potz.{id}.description'] = d
    kill = lambda t, **more: {'trigger': KE, 'conditions': {'entity': who(entity_type=t), **more}}; each = lambda ids: {i: kill(B + i) for i in ids}; BO = '#potz:bosses'
    has = lambda *ids: {i: {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': B + i}]}} for i in ids}
    SL = (('head', 'helmet'), ('chest', 'chestplate'), ('legs', 'leggings'), ('feet', 'boots')); none = {'count': {'max': 0}}
    worn = lambda *sets: {t: {'trigger': 'minecraft:location', 'conditions': {'player': who(equipment={s: {'items': f'potz:{t}_{p}'} for s, p in SL})}} for t in sets}; hand = lambda i: who(equipment={'mainhand': {'items': i}})
    mod = lambda m: {'done': {'trigger': KE, 'conditions': {'entity': who(nbt='{attributes:[{modifiers:[{id:"potz:%s"}]}]}' % m)}}}; one = lambda c: {'done': c}
    F10 = [b[0] for b in BOSSES]; G = [r['boss'] for r in MY]; R40 = [r['boss'] for r in RU]; SETS = TNAMES + [x[0] for x in arsenal.SETS]; ARMS = [a['id'] for a in arsenal.ARMS]; WAND = [a['id'] for a in arsenal.ARMS if a['kind'] == 'wand']; BASE = [w[0] for w in WEAPONS]
    # preparativos
    adv('compass', 'root', 'dungeon_compass', 'Norte magnético, sur maldito', 'Magnetic North, Cursed South', 'Consigue una Brújula de Ruinas', 'Obtain a Ruin Compass', has('dungeon_compass'))
    adv('elixir', 'compass', 'vital_elixir', 'Receta de la abuela', "Grandma's Recipe", 'Consigue un Elixir Vital: lo vas a necesitar', 'Obtain a Vital Elixir: you will need it', has('vital_elixir'))
    adv('essences', 'elixir', 'stardust_essence', 'El especiero', 'The Spice Rack', 'Reúne todas las esencias de las ruinas', 'Collect every essence of the ruins', has(*[x[0] + '_essence' for x in arsenal.SETS]), 'goal', 60)
    # jefes
    adv('first_boss', 'root', 'altar_core', 'Se acabó la siesta', 'Nap Time Is Over', 'Derrota a tu primer jefe de las ruinas', 'Defeat your first boss of the ruins', one(kill(BO)))
    adv('boss_arrow', 'first_boss', 'minecraft:arrow', 'Desde la grada', 'From the Cheap Seats', 'Remata a un jefe con un proyectil', 'Finish off a boss with a projectile', one(kill(BO, killing_blow={'tags': [{'id': '#minecraft:is_projectile', 'expected': True}]})), 'goal', 50)
    adv('boss_blind', 'boss_arrow', 'minecraft:ender_eye', 'Con los ojos cerrados', 'With My Eyes Closed', 'Derrota a un jefe mientras estás a ciegas o en la oscuridad', 'Defeat a boss while blinded or in darkness', {e: kill(BO, player=who(effects={'minecraft:' + e: {}})) for e in ('blindness', 'darkness')}, 'challenge', 100, True)
    adv('boss_fist', 'first_boss', 'minecraft:rabbit_foot', 'A puño limpio', 'Bare-Knuckle Bout', 'Remata a un jefe con la mano vacía', 'Finish off a boss with an empty hand', one(kill(BO, player=who(equipment={'mainhand': none}))), 'challenge', 150)
    adv('boss_bare', 'boss_fist', 'minecraft:leather_chestplate', 'El emperador va desnudo', 'The Emperor Has No Clothes', 'Derrota a un jefe sin llevar ni una pieza de armadura', 'Defeat a boss without wearing a single piece of armor', one(kill(BO, player=who(equipment={s: none for s, _ in SL}))), 'challenge', 250)
    adv('bosses_ten', 'first_boss', 'sigil_void_devourer', 'Diez velos rasgados', 'Ten Torn Veils', 'Derrota a los diez señores de los primeros reinos', 'Defeat the ten lords of the first realms', each(F10), 'challenge', 500)
    adv('bosses_last', 'bosses_ten', 'architect_quill', 'Se cierra el telón', 'Curtain Call', 'Derrota al Cronófago, al Sol Muerto y al Arquitecto', 'Defeat the Chronophage, the Dead Sun and the Architect', each(('chronophage', 'dead_sun', 'architect')), 'challenge', 800)
    adv('bosses_fifty', 'bosses_last', 'sigil_architect', 'Cincuenta de cincuenta', 'Fifty out of Fifty', 'Derrota a los jefes de las cincuenta ruinas', 'Defeat the bosses of all fifty ruins', each(F10 + R40), 'challenge', 2000)
    # Grecia
    adv('greek_labours', 'myths', 'nemean_claws', 'Trabajos atrasados', 'Overdue Labours', 'Derrota al León de Nemea, a la Hidra y a Cerbero, como hizo Heracles', 'Defeat the Nemean Lion, the Hydra and Cerberus, as Heracles did', each(('nemean_lion', 'hydra', 'cerberus')), 'goal', 150)
    adv('greek_sea', 'greek_labours', 'charon_oar', 'Mal de mar', 'Seasick', 'Derrota a Parténope, a Escila y a Caronte', 'Defeat Parthenope, Scylla and Charon', each(('parthenope', 'scylla', 'charon')), 'goal', 150)
    adv('greek_mirror', 'myths', 'mirror_blade', 'Mírate bien', 'Take a Good Look', 'Derrota a Medusa empuñando la Hoja Espejo', 'Defeat Medusa while wielding the Mirror Blade', one(kill('potz:medusa', player=hand('potz:mirror_blade'))), 'challenge', 150)
    adv('greek_nobody', 'greek_mirror', 'odysseus_bow', 'Ha sido Nadie', 'Nobody Did It', 'Derrota a Polifemo empuñando el arco de Odiseo', "Defeat Polyphemus while wielding Odysseus' bow", one(kill('potz:cyclops', player=hand('potz:odysseus_bow'))), 'challenge', 150)
    adv('greek_all', 'greek_sea', 'zeus_bolt', 'El ocaso del Olimpo', 'Twilight of Olympus', 'Derrota a todos los jefes de los mitos griegos', 'Defeat every boss of the Greek myths', each(G), 'challenge', 1200)
    # armaduras: hay que llevarlas puestas
    adv('dressed', 'root', 'bone_chestplate', 'De punta en blanco', 'Dressed to Kill', 'Lleva puesto un conjunto completo de las ruinas', 'Wear a full armor set of the ruins', worn(*SETS), any=True)
    adv('dressed_hoplite', 'dressed', 'bronze_helmet', 'Con el escudo o sobre él', 'With It or On It', 'Lleva puesto el conjunto de Hoplita', 'Wear the full Hoplite set', worn('bronze'), xp=30)
    adv('dressed_mage', 'dressed', 'stardust_helmet', 'Llego cuando me lo propongo', 'Never Late, Never Early', 'Lleva puesto el conjunto Estelar', 'Wear the full Astral set', worn('stardust'), xp=50)
    adv('dressed_sun', 'dressed_mage', 'sun_chestplate', 'Factor cincuenta', 'Factor Fifty Sunscreen', 'Lleva puesto el conjunto Solar', 'Wear the full Solar set', worn('sun'), 'goal', 80)
    adv('dressed_void', 'dressed_hoplite', 'void_chestplate', 'Nada que ponerme', 'Nothing to Wear', 'Lleva puesto el conjunto del Vacío', 'Wear the full Void set', worn('void'), 'goal', 80)
    adv('dressed_all', 'dressed_void', 'echo_helmet', 'Fondo de armario', 'Full Wardrobe', 'Estrena todos los conjuntos de armadura de las ruinas', 'Wear every armor set of the ruins at least once', worn(*SETS), 'challenge', 1000)
    # armas
    adv('arms_first', 'root', 'bone_sword', 'Tiene clic derecho', 'It Has a Right Click', 'Consigue un arma con habilidad', 'Obtain a weapon with an ability', has(*(BASE + ARMS)), any=True)
    adv('arms_wands', 'arms_first', 'star_wand', 'Agítese antes de usar', 'Shake Before Use', 'Consigue todas las varitas', 'Obtain every wand', has(*WAND), 'goal', 120)
    adv('arms_storm', 'arms_first', 'storm_spear', 'Pararrayos humano', 'Human Lightning Rod', 'Reúne la lanza y el martillo de la tormenta y el rayo de Zeus', "Gather the storm spear and hammer and Zeus' bolt", has('storm_spear', 'storm_hammer', 'zeus_bolt'), 'goal', 120)
    adv('arms_greek', 'arms_storm', 'labrys', 'Prohibido tocar las piezas', 'Do Not Touch the Exhibits', 'Consigue todas las armas de leyenda griega', 'Obtain every weapon of Greek legend', has(*[ARMOF[b] for b in G]), 'challenge', 800)
    adv('arms_all', 'arms_wands', 'devourer_edge', 'Arsenal con vistas al fin', 'Arsenal at the End of the World', 'Consigue todas las armas del mod', 'Obtain every weapon in the mod', has(*(BASE + ARMS)), 'challenge', 2000)
    # hordas: las criaturas de una horda llevan el modificador potz:horde y sus capitanes potz:captain
    adv('horde_horn', 'root', 'horde_horn', 'Llamada a cobro revertido', 'Collect Call', 'Consigue un Cuerno de Horda', 'Obtain a Horde Horn', has('horde_horn'))
    adv('horde_kill', 'horde_horn', 'minecraft:iron_sword', 'Uno menos, quedan muchos', 'One Down, Many to Go', 'Derrota a una criatura de una horda', 'Defeat a creature from a horde', mod('horde'))
    adv('horde_captain', 'horde_kill', 'minecraft:goat_horn', '¡Oh, capitán! ¡Mi capitán!', 'O Captain! My Captain!', 'Derrota al capitán de una horda', 'Defeat the captain of a horde', mod('captain'), 'goal', 80)
    c = mod('captain'); c['done']['conditions']['player'] = who(equipment={s: none for s, _ in SL}); adv('horde_bare', 'horde_captain', 'minecraft:golden_chestplate', 'Motín en ropa interior', 'Mutiny in Underwear', 'Derrota al capitán de una horda sin armadura', 'Defeat a horde captain while wearing no armor', c, 'challenge', 200)
def codex_():
    import codex; root = os.path.dirname(os.path.abspath(__file__)); global FICHAS; FICHAS = lambda: J(R + '/potz/codex.json', codex.build(DT, es, en, codex.offers(root + '/../src/main/java/com/potz/Menus.java')))
    # letra de los títulos: Cinzel (licencia OFL, va dentro del jar)
    os.makedirs(A + 'font', exist_ok=True); [shutil.copy(f'{root}/font/{f}', A + 'font/' + f) for f in ('cinzel.ttf', 'cinzel_ofl.txt')]
    J(A + 'font/rune.json', {'providers': [{'type': 'ttf', 'file': 'potz:cinzel.ttf', 'size': 10.0, 'oversample': 8.0, 'shift': [0.0, 0.5]}, {'type': 'reference', 'id': 'minecraft:default'}]})
def text():
    Q, a, b = quests.build(REALM[:10]); es.update(a); en.update(b); J(R + '/potz/quests.json', Q); J(R + '/potz/ruins.json', ruins.table()); J(R + '/potz/arsenal.json', arsenal.table()); J(R + '/potz/systems.json', systems.table()); J(R + '/potz/guide.json', guide.build(DT, es, en)); codex_()
    for k, e, n in TEXT: es[k] = e; en[k] = n
    import lore; lore.check(); [d.update({k: v[j] for k, *v in lore.TEXT}) for j, d in enumerate((es, en))]  # epítetos y consejos de jefes
    for w, e, n in ABIL: es[f'item.potz.{w}.ability'] = e; en[f'item.potz.{w}.ability'] = n
    for t, e, n in SETB: es[f'set.potz.{t}'] = e; en[f'set.potz.{t}'] = n
    for d in (es, en): d.update({'beast.potz.' + k[16:-5]: re.sub(r'^\D+\d+\. ', '', v) for k, v in list(d.items()) if k.startswith('quest.potz.hunt_') and k.endswith('.desc')})  # el bestiario usa el mismo consejo que la misión de caza
    FICHAS()  # al final: usa todos los nombres
    for l in ('es_es', 'es_mx', 'es_ar', 'es_cl', 'es_uy', 'es_ve', 'es_ec'): J(A + f'lang/{l}.json', es)
    J(A + 'lang/en_us.json', en); return len(Q)
PLACES = dungeons.ALL + dungeons2.FIRST + dungeons3.SECOND + myths.SHRINES; WORLDS = realms.REALMS + realms2.NEW
def build(k):
    f = (PLACES + WORLDS)[k]; b = f(); assert b.name == (SITES + [r[0] for r in REALM])[k], (k, b.name)
    if k < 70: c, miss = b.reach(); assert not miss, (b.name, miss)
    b.connect(); os.makedirs(R + '/potz/builds', exist_ok=True); b.export(R + f'/potz/builds/{b.name}.dat'); return b.name, b.a.shape, list(b.start), b.pal
if __name__ == '__main__':
    if os.path.isdir(A): shutil.rmtree(A)
    shutil.rmtree(R + '/assets/minecraft', ignore_errors=True)
    for d in ('potz/models',): shutil.rmtree(R + '/' + d, ignore_errors=True)
    shutil.rmtree(DT, ignore_errors=True); shutil.rmtree(MC, ignore_errors=True)
    import lodge_art; lodge_art.build(P, J, A + "textures/lodge/")
    import plaque_art; plaque_art.build(P, A + "textures/gui/sprites/plaque/")
    items(); adornos(); models(); icon(); vfx(); loot(); recipes(); tags(); world(); advancements(); print('misiones', text())
    if '--fast' not in sys.argv:
        with ProcessPoolExecutor(4) as ex:
            for r in ex.map(build, range(120)): print(*r[:3])
    print('archivos', sum(len(f) for _, _, f in os.walk(R)))
