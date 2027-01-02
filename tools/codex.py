"""Ficha de cada objeto: para qué sirve y cómo se consigue. Los orígenes salen de las recetas y los botines ya generados, así nunca mienten; aquí solo se escribe lo que decide el código."""
import json, os, re, glob, collections
import systems as S, arsenal, trims
from content import *
TX = [l.split('|') for l in '''
potz.codex.hint|Mantén Shift: para qué sirve y de dónde sale|Hold Shift: what it does and where it comes from
potz.codex.use|Para qué sirve|What it is for
potz.codex.get|Cómo se consigue|How to get it
potz.codex.more|%s y %s más|%s and %s more
potz.codex.craft|Mesa de trabajo: %s|Crafting table: %s
potz.codex.drop|Lo sueltan: %s|Dropped by: %s
potz.codex.boss|Lo suelta al morir: %s|Dropped on death by: %s
potz.codex.realm|Cofre que deja al caer: %s|Chest left behind by: %s
potz.codex.chest|Cofres de: %s|Chests in: %s
potz.codex.camp|Cofres de los campamentos|Hunter camp chests
potz.codex.trader|Mercader del campamento: por %s marcas te da %s|Camp Trader: for %s marks you get %s
potz.codex.tamer|Domadora del campamento: %s marcas|Camp Tamer: %s marks
potz.codex.quest|Recompensa de %s misiones de la Crónica|Reward of %s Chronicle quests
potz.codex.into|Se fabrica con él: %s|Used to craft: %s
potz.codex.creative|Solo en modo creativo|Creative mode only
potz.codex.any_boss|cualquier jefe|any boss
potz.codex.any_ruin|cualquier ruina|any ruin
potz.codex.any_raw|material crudo del mod|raw material of the mod
potz.codex.u.raw|Material base de su nivel: se convierte en lingotes y mejora equipo en la Forja de las Ruinas.|Base material of its tier: turns into ingots and upgrades gear at the Ruin Forge.
potz.codex.u.ingot|Para armas y armaduras de su nivel, para repararlas y para subirlas en la Forja.|For weapons and armor of its tier, for repairing them and for leveling them at the Forge.
potz.codex.u.essence|Para la armadura y las armas de este conjunto. También las repara.|For this set's armor and weapons. It also repairs them.
potz.codex.u.sigil.1|Con un enemigo cerca, clic derecho llama al eco de este jefe (%s): pelea 20 segundos con sus habilidades y se despide con un estallido. Descanso de 3 minutos, compartido por todos los sigilos.|With an enemy near, right click calls the echo of this boss (%s): it fights for 20 seconds with its abilities and leaves with a blast. 3 minute rest, shared by all sigils.
potz.codex.u.sigil.2|Júntalos: cada sigilo igual en el montón le da +15 %% de daño, hasta 5. Con 3 usa también su golpe de última fase.|Stack them: each equal sigil in the pile gives it +15%% damage, up to 5. With 3 it also uses its last phase attack.
potz.codex.u.sigil.4|Contra un jefe ayuda, pero no le quita más del 15 %% de su vida en cada llamada.|Against a boss it helps, but it takes no more than 15%% of its health per call.
potz.codex.u.sigil.3|Clic derecho en el altar frío de ese jefe: lo enciende otra vez. Ahí sí se gasta uno.|Right click the cold altar of that boss: it lights again. That does spend one.
potz.codex.u.weapon.1|Clic derecho lanza su habilidad, que hace el daño de un golpe del arma.|Right click casts its ability, which deals the damage of one hit.
potz.codex.u.weapon.2|Sube de +1 a +10 en la Forja y admite adornos de arma.|Goes from +1 to +10 at the Forge and accepts weapon trims.
potz.codex.u.armor.1|Las cuatro piezas puestas a la vez activan el efecto del conjunto.|Wearing all four pieces at once turns on the set effect.
potz.codex.u.armor.2|Sube de +1 a +10 en la Forja y admite adornos de armadura.|Goes from +1 to +10 at the Forge and accepts armor trims.
potz.codex.u.jewel|Clic derecho para ponértela, o tecla K, Equipo. Sus bonificaciones suben en la Forja.|Right click to wear it, or K key, Gear. Its bonuses grow at the Forge.
potz.codex.u.relic|Clic derecho para ponértela: caben dos a la vez. Da bonificaciones y el poder escrito arriba.|Right click to wear it: two fit at once. Gives bonuses and the power written above.
potz.codex.u.whistle|Clic derecho llama o guarda a tu mascota. Agachado y clic derecho: su equipo.|Right click calls or stores your pet. Sneak and right click: its gear.
potz.codex.u.tack|Con el silbato en la mano, agáchate y haz clic derecho: se pone en la ranura de la mascota.|With the whistle in hand, sneak and right click: it goes in the pet's slot.
potz.codex.u.armor_trim|Mesa de herrería: plantilla, pieza de armadura y un material. El efecto crece con cada pieza que lo lleve.|Smithing table: template, armor piece and a material. The effect grows with every piece that has it.
potz.codex.u.weapon_trim|Mesa de herrería: plantilla, espada o hacha y un material. Cambia lo que hace cada golpe.|Smithing table: template, sword or axe and a material. It changes what every hit does.
potz.codex.u.effect|%s.|%s.
potz.codex.u.egg|Hace aparecer a %s.|Spawns %s.
potz.codex.u.quest_book|Clic derecho: misiones, recompensas y la guía completa del mod.|Right click: quests, rewards and the full guide to the mod.
potz.codex.g.quest_book|Te la dan la primera vez que entras al mundo|Given to you the first time you join the world
potz.codex.u.dungeon_compass|Clic derecho: busca la ruina que te toca y te dice hacia dónde. Agachado busca un santuario griego.|Right click: finds your next ruin and tells you which way. Sneaking finds a Greek shrine.
potz.codex.u.vital_elixir|Te cura al momento. Lleva varios a cada jefe.|Heals you at once. Bring several to every boss.
potz.codex.u.altar_core|Úsalo sobre un altar frío: lo enciende para volver a llamar a su jefe.|Use it on a cold altar: it lights it so you can call its boss again.
potz.codex.u.horde_horn|Clic derecho: llama a una horda. Más riesgo, más botín.|Right click: calls a horde. More risk, more loot.
potz.codex.u.dungeon_altar|Clic derecho en una ruina: eliges dificultad y entras a pelear con su jefe.|Right click in a ruin: pick a difficulty and go in to fight its boss.
potz.codex.g.dungeon_altar|Hay uno en cada ruina. No se puede picar|There is one in every ruin. It cannot be mined
potz.codex.u.hunter_mark|Moneda de los cazadores: compra en los campamentos, mejora joyas y mascotas y reinicia talentos.|Hunters' coin: buys at camps, upgrades jewels and pets and resets talents.
potz.codex.g.hunter_mark|Jefes, encargos diarios, asedios y pisos de la Torre|Bosses, daily contracts, sieges and Tower floors
potz.codex.u.ascension_core|La Forja lo pide para pasar cualquier objeto de +7.|The Forge needs it to take any item past +7.
potz.codex.g.ascension_core|Completar los tres encargos del día, jefes en Heroico o Mítico, asedios y cada diez pisos de la Torre|Finishing all three daily contracts, Heroic or Mythic bosses, sieges and every ten Tower floors
potz.codex.u.star_fragment|Para Núcleos de Ascensión y las mejores joyas.|For Ascension Cores and the best jewels.
potz.codex.g.star_fragment|Cae cerca de ti las noches de Lluvia de Estrellas|Falls near you on Star Shower nights
potz.codex.u.tower_key|Clic derecho: abre la Torre sin Fin para ti y quien esté a tu lado. Se gasta al entrar.|Right click: opens the Endless Tower for you and anyone beside you. Spent on entry.
potz.codex.u.origin_key|Clic derecho: abre el último combate. Ve con tu mejor equipo.|Right click: opens the last fight. Go with your best gear.
potz.codex.g.origin_key|Al vencer a los cincuenta jefes de las ruinas y a los veinte guardianes griegos|By beating the fifty ruin bosses and the twenty Greek guardians
potz.codex.u.ruin_forge|Colócala y haz clic derecho: sube tu equipo de +1 a +10. Nunca falla ni lo rompe.|Place it and right click: takes your gear from +1 to +10. It never fails or breaks anything.
potz.codex.g.ruin_forge|La Herrera de cada campamento tiene una que puedes usar|The Smith in every camp has one you can use
potz.codex.u.siege_banner|Plántalo en tu base: cinco oleadas y un jefe van a por él. Tus bloques no sufren daño.|Plant it at your base: five waves and a boss come for it. Your blocks take no damage.
potz.codex.u.ward_post|Uno en cada esquina de tu terreno cierra una zona segura: dentro no nacen monstruos ni se rompe nada.|One at each corner of your land closes a safe zone: no monsters spawn inside and nothing breaks.
potz.codex.u.trophy|Decoración: la figura del jefe. Se coloca y se recoge sin perderla.|Decoration: the boss's figure. Place it and pick it up without losing it.
potz.codex.g.trophy|La primera vez que vences a cada jefe; después, con suerte|The first time you beat each boss; after that, with luck
potz.codex.g.ingot_hero|Jefes de su nivel en Heroico o Mítico|Bosses of its tier on Heroic or Mythic
potz.codex.g.relic|Seguro la primera vez que vences a: %s|Guaranteed the first time you beat: %s
potz.codex.g.again|Después, 15 %% en Normal, 30 %% en Heroico y 60 %% en Mítico|After that, 15%% on Normal, 30%% on Heroic and 60%% on Mythic
potz.codex.g.tower|Pisos de la Torre sin Fin|Endless Tower floors
potz.altar.wrong_sigil|Ese sigilo es de otro jefe: aquí no enciende nada.|That sigil belongs to another boss: it lights nothing here.
'''.strip().split('\n')]
def build(DT, es, en, offers):
    for k, e, n in TX: es[k], en[k] = e, n
    import lore
    for l in lore.T.strip().split('\n'):  # la frase de cada reliquia es el epíteto de su jefe
        b, e, n = l.split('|')[:3]
        if f'item.potz.relic_{b}' in es: es[f'item.potz.relic_{b}.lore'], en[f'item.potz.relic_{b}.lore'] = f'«{e}»', f'“{n}”'
    miss = [k for k in es if re.fullmatch(r'item\.potz\.(relic|ring|amulet|belt|whistle)_\w+', k) and k + '.lore' not in es]; assert not miss, miss
    items = [m[1] for k in es if (m := re.fullmatch(r'(?:item|block)\.potz\.([a-z0-9_]+)', k))]; RW = [r[0] for r in RAW]; TN = [t[0] for t in TIERS]; ES = [x[0] for x in arsenal.SETS]; ruins_ = {}
    import ruins; tab = ruins.table(); sites = [r['id'] for r in tab['ruins'] + tab['myths']]; BO = {r['boss'] for r in tab['ruins'] + tab['myths']} | {'origin'}
    q = lambda i: i if ':' in i else 'potz:' + i
    def some(l, n=3): l = list(dict.fromkeys(l)); return dict(l=l[:n], more=max(0, len(l) - n)) if len(l) != n + 1 else dict(l=l, more=0)
    craft, into, drop, boss, chest = {}, collections.defaultdict(list), collections.defaultdict(list), collections.defaultdict(list), collections.defaultdict(list)
    for p in sorted(glob.glob(DT + 'recipe/*.json')):
        o = json.load(open(p))
        if 'crafting' not in o['type']: continue
        out = o['result']['id']; c = collections.Counter(o['key'][x] for r in o['pattern'] for x in r if x != ' ') if 'pattern' in o else collections.Counter(o['ingredients'])
        if out in c: continue  # copiar una plantilla no es conseguirla
        craft.setdefault(out, c); [into[i].append(out) for i in c]
    def names(x):
        if isinstance(x, dict):
            if x.get('type') == 'minecraft:item': yield q(x['name'])
            for v in x.values(): yield from names(v)
        elif isinstance(x, list):
            for v in x: yield from names(v)
    for p in sorted(glob.glob(DT + 'loot_table/entities/*.json')):
        m = os.path.basename(p)[:-5]; [(boss if m in BO else drop)[i].append('e:' + m) for i in set(names(json.load(open(p))))]
    realm = collections.defaultdict(list); camp = set()
    for p in sorted(glob.glob(DT + 'loot_table/chests/*.json')):
        m = os.path.basename(p)[:-5]
        for i in set(names(json.load(open(p)))):
            if m == 'camp': camp.add(i)
            elif m.startswith('realm_'): realm[i].append('e:' + m[6:])
            elif m in sites: chest[i].append(f'k:dungeon.potz.{sites.index(m)}')
            else: assert False, m
    gift = collections.Counter(r['item'] for x in json.load(open(os.path.dirname(DT.rstrip('/')) + '/../potz/quests.json')) for r in x['rewards'])
    pets = {p[0]: p[1] for p in S.PETS}; res = {}; C = 'potz.codex.'; ing = lambda i: 'k:' + C + 'any_raw' if i == '#potz:raw_materials' else 'i:' + i
    special = {k[len(C) + 2:] for k, *_ in TX if re.match(r'potz\.codex\.u\.[a-z_]+$', k)}
    for id in dict.fromkeys(items):
        if id.startswith('bolt_') or id == 'tower_gate': continue
        u, g, f = [], [], q(id); add = lambda l, k, *a: l.append([C + k, *a])
        m = re.match(r'(.+)_(helmet|chestplate|leggings|boots)$', id)
        if id.endswith('_spawn_egg'): add(u, 'u.egg', 'e:' + id[:-10]); add(g, 'creative'); res[id] = dict(u=u, g=g); continue
        if id in RW: add(u, 'u.raw')
        elif id.endswith('_ingot'): add(u, 'u.ingot'); add(g, 'g.ingot_hero')
        elif id.endswith('_essence'): add(u, 'u.essence')
        elif id.startswith('sigil_'): add(u, 'u.sigil.1', 'e:' + id[6:]); add(u, 'u.sigil.2'); add(u, 'u.sigil.4'); add(u, 'u.sigil.3')
        elif id.startswith('relic_'): add(u, 'u.relic'); add(g, 'g.relic', 'e:' + id[6:]); id != 'relic_origin' and add(g, 'g.again')
        elif id.startswith('whistle_'): add(u, 'u.whistle'); add(g, 'g.relic', 'e:' + pets[id[8:]]); add(g, 'g.again')
        elif re.match(r'(ring|amulet|belt)_', id): add(u, 'u.jewel')
        elif id.startswith('pet_'): add(u, 'u.tack')
        elif id.endswith('_armor_trim'): add(u, 'u.effect', 'k:trim_pattern.potz.' + id.split('_')[0]); add(u, 'u.armor_trim')
        elif id.endswith('_weapon_trim'): add(u, 'u.effect', 'k:trim_pattern.potz.' + id.split('_')[0]); add(u, 'u.weapon_trim')
        elif m: add(u, 'u.armor.1'); add(u, 'u.armor.2')
        elif f'item.potz.{id}.ability' in es: add(u, 'u.weapon.1'); add(u, 'u.weapon.2')
        else: assert id in special, id; add(u, 'u.' + id)
        if C + 'g.' + id in es: add(g, 'g.' + id)
        if f in into and id not in RW and not id.endswith('_ingot'): add(u, 'into', some(['i:' + i for i in into[f]]))
        if f in craft: add(g, 'craft', dict(l=[['n', n, ing(i)] for i, n in craft[f].items()], more=0))
        if f in boss: add(g, 'boss', some(boss[f]))
        if f in drop: add(g, 'drop', some(drop[f]))
        if f in realm: add(g, 'realm', some(realm[f], 2) if len(realm[f]) < 50 else 'k:' + C + 'any_boss')
        if f in chest: add(g, 'chest', some(chest[f], 2) if len(chest[f]) < 50 else 'k:' + C + 'any_ruin')
        if f in camp: add(g, 'camp')
        if id in offers: add(g, *(('trader', offers[id][1], offers[id][2]) if offers[id][0] else ('tamer', offers[id][1])))
        if gift[f] > 1: add(g, 'quest', gift[f])
        if id in RW: add(g, 'g.tower')
        assert u and g, id; res[id] = dict(u=u, g=g)
    return res
def offers(java):
    """Precios leídos de Menus.java: lo que dice la ficha es lo que cobra el mercader."""
    s = open(java, encoding='utf-8').read(); res = {}
    for name in ('TAMER', 'TRADER'):
        for m, i, n in re.findall(r'new Offer\((\d+), "([a-z0-9_:]+)", (\d+)\)', re.search(name + r' = List\.of\((.*?)\);\n', s)[1]): res[i] = (name == 'TRADER', int(m), int(n))
    return res
