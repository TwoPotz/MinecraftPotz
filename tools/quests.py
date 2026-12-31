"""Genera el libro de misiones (52 capitulos). Los contadores son globales: el progreso nunca se pierde."""
from content import *
from ruins import RUINS, MYTHS, C
from arsenal import ARMS, SETS, HUNT
LORE = {  # mob: (es, en)
 'crypt_stalker': ('Se funde con las sombras y salta por la espalda. No le des nunca la espalda.', 'It melts into shadow and leaps at your back. Never turn around.'),
 'bone_reaver': ('Su torbellino de guadaña abre heridas que sangran. Retrocede cuando levante el arma.', 'Its scythe whirl opens bleeding wounds. Back off when the weapon rises.'),
 'grave_brute': ('Golpea el suelo y lanza por los aires a quien esté cerca. El círculo de polvo avisa.', 'It slams the ground and launches anyone nearby. Watch the dust ring.'),
 'plague_rat': ('Una rata molesta; doce matan. Su mordisco pudre la sangre.', 'One rat annoys; twelve kill. Its bite rots the blood.'),
 'weaver': ('Dispara seda para inmovilizar y luego salta con veneno.', 'It spits silk to pin you, then pounces with venom.'),
 'broodling': ('Donde hay una cría hay un enjambre. Usa armas de área.', 'Where there is one there is a swarm. Bring area weapons.'),
 'dire_wolf': ('Su aullido enfurece a toda la manada. Mata primero al que aúlla.', 'Its howl enrages the pack. Kill the howler first.'),
 'thorn_ent': ('Sus raíces te clavan al suelo y sus espinas devuelven el daño.', 'Its roots pin you down and its thorns return damage.'),
 'sand_wraith': ('Ciega con arena y ataca cuando no ves.', 'It blinds you with sand and strikes while you cannot see.'),
 'scarab': ('Su caparazón frena casi todo golpe frontal. Rodéalo.', 'Its shell stops nearly every frontal blow. Flank it.'),
 'frost_knight': ('Alza el escudo y congela con cada tajo.', 'It raises its shield and freezes with every slash.'),
 'frost_shade': ('Dispara ráfagas de hielo desde lejos. Acorta distancia.', 'It fires ice volleys from afar. Close the distance.'),
 'bog_lurker': ('Te arrastra hacia sus fauces. No luches dentro del agua.', 'It drags you into its jaws. Never fight in water.'),
 'bog_witch': ('Cura a sus aliados y maldice a sus enemigos. Es la prioridad.', 'It heals allies and curses foes. Make it your priority.'),
 'storm_harpy': ('Cae en picado con el rayo entre las garras.', 'It dives with lightning in its talons.'),
 'storm_golem': ('Su descarga salta de un cuerpo a otro. Separaos.', 'Its discharge chains between bodies. Spread out.'),
 'deep_crawler': ('Excava bajo tierra y emerge a tus pies.', 'It burrows and bursts out beneath your feet.'),
 'crystal_sentinel': ('Refracta la luz en rayos que atraviesan la armadura.', 'It refracts light into beams that pierce armor.'),
 'ember_hound': ('Su aliento quema incluso con resistencia parcial.', 'Its breath burns through partial resistance.'),
 'magma_brute': ('Invoca meteoros. Si el suelo brilla, muévete.', 'It calls meteors. If the ground glows, move.'),
 'soul_reaper': ('Se cura con la vida que te roba.', 'It heals with the life it steals from you.'),
 'hell_knight': ('Carga en línea recta y deja un muro de fuego.', 'It charges in a line and leaves a wall of fire.'),
 'void_walker': ('Se teletransporta tras de ti antes de golpear.', 'It teleports behind you before striking.'),
 'void_eye': ('Sus proyectiles te persiguen y te elevan. Derríbalos o usa cobertura.', 'Its bolts chase and lift you. Swat them or take cover.')}
DLORE = [('Un mausoleo de agujas negras entre bosques y llanuras. La cripta está bajo la nave.', 'A black-spired mausoleum among forests and plains. The crypt lies beneath the nave.'),
 ('Un capullo colosal sostenido por patas de araña en bosques oscuros y junglas. Sube por la espiral.', 'A colossal cocoon held by spider legs in dark forests and jungles. Climb the spiral.'),
 ('Un zigurat del desierto. Se entra por la cima y se desciende hasta el trono.', 'A desert ziggurat. Enter at the summit and descend to the throne.'),
 ('Un castillo de hielo de nueve agujas en tierras nevadas. El rey espera arriba.', 'A nine-spired ice castle in snowy lands. The king waits above.'),
 ('Un templo de barro bajo un árbol colosal del pantano. Baja por el tronco.', 'A mud temple beneath a colossal swamp tree. Go down the trunk.'),
 ('Una torre de cobre en las montañas. La arena está en la cima, abierta al cielo.', 'A copper tower in the mountains. The arena is at the top, open to the sky.'),
 ('Un zigurat invertido excavado en la tierra, con una ciudadela suspendida en el fondo.', 'An inverted ziggurat carved into the earth, with a citadel suspended at the bottom.'),
 ('Una fortaleza del Nether coronada por un yunque titánico y cuatro chimeneas de lava.', 'A Nether fortress crowned by a titanic anvil and four lava stacks.'),
 ('Una catedral gótica en los valles de almas del Nether. El ábside es la arena.', 'A gothic cathedral in the Nether soul valleys. The apse is the arena.'),
 ('Una isla en el End exterior bajo un anillo titánico. El Devorador solo responde a quien ya venció a los otros nueve.', 'An island in the outer End beneath a titanic ring. The Devourer answers only those who defeated the other nine.')]
CH_MOBS = [['crypt_stalker', 'bone_reaver', 'plague_rat', 'grave_brute'], ['weaver', 'broodling'], ['sand_wraith', 'scarab'], ['frost_knight', 'frost_shade', 'dire_wolf'], ['bog_lurker', 'bog_witch', 'thorn_ent'],
 ['storm_harpy', 'storm_golem'], ['deep_crawler', 'crystal_sentinel'], ['ember_hound', 'magma_brute', 'hell_knight'], ['soul_reaper'], ['void_walker', 'void_eye']]
WCH = dict(bone_sword=0, reaver_scythe=0, weaver_dagger=1, frost_sword=3, frost_staff=3, storm_spear=5, storm_hammer=5, pharaoh_staff=2, infernal_greatsword=7, ember_staff=7, soul_scythe=8, void_blade=9, void_staff=9, devourer_edge=9)
TIER = [0, 0, 1, 1, 1, 2, 2, 3, 3, 4]
def build(realm=None):
    Q, es, en = [], {}, {}; M = {m[0]: m for m in MOBS}; W = {w[0]: w for w in WEAPONS}
    def add(ch, id, typ, target, n, icon, rew, xp, t_es, t_en, d_es, d_en, req=None):
        Q.append(dict(id=id, chapter=ch, type=typ, target=target, count=n, icon=icon if ':' in icon else 'potz:' + icon, rewards=[dict(item=i if ':' in i else 'potz:' + i, count=c) for i, c in rew], xp=xp, requires=([] if ch == 0 else [f'boss_{BOSSES[ch - 1][0]}']) if req is None else req))
        for L, t, d in ((es, t_es, d_es), (en, t_en, d_en)): L[f'quest.potz.{id}'] = t; L[f'quest.potz.{id}.desc'] = d
    add(0, 'welcome', 'item', 'potz:quest_book', 1, 'quest_book', [('minecraft:cooked_beef', 16), ('minecraft:golden_apple', 2)], 30, 'El primer paso', 'The First Step', 'Cincuenta ruinas despertaron a la vez, los mitos griegos con ellas, y sus criaturas ya caminan por el mundo. Este libro guía tu caza. Reclama las provisiones.', 'Fifty ruins awoke at once, the Greek myths with them, and their creatures walk the world. This book guides your hunt. Claim your supplies.')
    add(0, 'compass', 'item', 'potz:dungeon_compass', 1, 'dungeon_compass', [('minecraft:bread', 16)], 40, 'Orientarse', 'Find Your Bearings', 'Fabrica una Brújula de Ruinas. Al usarla señala la ruina más fácil que te quede; agachado, el siguiente mito griego.', 'Craft a Ruin Compass. Using it points to the easiest ruin you have left; while sneaking, to the next Greek myth.')
    add(0, 'elixir', 'item', 'potz:vital_elixir', 3, 'vital_elixir', [('minecraft:golden_apple', 3)], 60, 'Medicina de guerra', 'War Medicine', 'Prepara 3 Elixires Vitales. Curan al instante incluso con heridas abiertas.', 'Prepare 3 Vital Elixirs. They heal instantly even with open wounds.')
    for ch in range(10):
        t = TIER[ch]; raw, ing = RAW[t][0], TIERS[t][0] + '_ingot'; did, des, den = DUNGEONS[ch]; bid, bes, ben = BOSSES[ch][:3]; k = ch + 1
        add(ch, f'visit_{did}', 'visit', did, 1, f'sigil_{bid}', [('vital_elixir', 2), (raw, 4)], 60 + 30 * ch, f'Hallar: {des}', f'Find: {den}', *DLORE[ch])
        for i, m in enumerate(CH_MOBS[ch]):
            _, me, mn = M[m][:3]
            add(ch, f'hunt_{m}', 'kill', m, 8, m + '_spawn_egg', [(raw, 4 + t), ('minecraft:iron_ingot', 6)], 40 + 20 * ch, f'Caza: {me}', f'Hunt: {mn}', f'Derrota a 8. {LORE[m][0]}', f'Defeat 8. {LORE[m][1]}')
            add(ch, f'slay_{m}', 'kill', m, 35, m + '_spawn_egg', [(ing, 2), ('minecraft:diamond', 1 + ch // 3)], 120 + 40 * ch, f'Exterminio: {me}', f'Extermination: {mn}', f'Derrota a 35 en total. Que su especie aprenda tu nombre.', 'Defeat 35 in total. Let their kind learn your name.', [f'hunt_{m}'])
        n = 3 if ch != 9 else 4
        add(ch, f'purge_{did}', 'spawner', did, n, 'minecraft:spawner', [('altar_core', 1), (raw, 6)], 100 + 40 * ch, f'Purga: {des}', f'Purge: {den}', f'Destruye {n} generadores dentro de la mazmorra para cortar los refuerzos.', f'Destroy {n} spawners inside the dungeon to cut off reinforcements.', [f'visit_{did}'])
        add(ch, f'boss_{bid}', 'kill', bid, 1, f'sigil_{bid}', [(ing, 4 + t), ('vital_elixir', 3), ('minecraft:diamond', 3 + ch)], 300 + 120 * ch, f'Jefe: {bes}', f'Boss: {ben}', 'Cruza el velo, vence al jefe en su reino y abre su cofre. Completar esta misión abre el siguiente capítulo.' if ch < 9 else 'El final. Tres fases, sin piedad. Necesitas haber derrotado a los otros nueve jefes.', 'Cross the veil, defeat the boss in its realm and open its chest. Completing this opens the next chapter.' if ch < 9 else 'The end. Three phases, no mercy. You must have defeated the other nine bosses.', [f'visit_{did}'])
        if realm: add(ch, 'realm_' + str(ch), 'realm', str(ch), 1, 'dungeon_altar', [('vital_elixir', 2), ('minecraft:golden_apple', 2)], 100 + 40 * ch, f'Cruzar el velo: {realm[ch][1]}', f'Cross the Veil: {realm[ch][2]}', 'Usa el altar del monumento. Al otro lado, el cielo no es el tuyo. Si caes, el reino te devuelve malherido.', 'Use the monument altar. On the other side, the sky is not yours. If you fall, the realm returns you wounded.', [f'visit_{did}'])
        lim = 180 + 20 * ch
        add(ch, f'swift_{bid}', 'boss_time', bid, lim, 'minecraft:clock', [(ing, 5), ('minecraft:enchanted_golden_apple', 1)], 400 + 120 * ch, f'Contrarreloj: {bes}', f'Against the Clock: {ben}', f'Véncelo en menos de {lim} segundos desde que despierta. Un Núcleo de Altar permite repetir el combate.', f'Defeat it within {lim} seconds of awakening. An Altar Core lets you repeat the fight.', [f'boss_{bid}'])
        add(ch, f'master_{bid}', 'kill', bid, 3, f'sigil_{bid}', [(ing, 8), ('minecraft:netherite_scrap', 1 + t)], 500 + 150 * ch, f'Maestría: {bes}', f'Mastery: {ben}', 'Derrótalo 3 veces en total.', 'Defeat it 3 times in total.', [f'boss_{bid}'])
        for w, wc in WCH.items():
            if wc != ch: continue
            _, _, wt, _, _, _, wes, wen = W[w]
            if w == 'devourer_edge': add(ch, 'wield_' + w, 'item', 'potz:' + w, 1, w, [('minecraft:netherite_ingot', 4)], 2000, f'Legado: {wes}', f'Legacy: {wen}', 'No se fabrica: solo el Devorador del Vacío la suelta.', 'It cannot be crafted: only the Void Devourer drops it.')
            else: add(ch, 'wield_' + w, 'item', 'potz:' + w, 1, w, [(raw, 4)], 100 + 40 * ch, f'Forjar: {wes}', f'Forge: {wen}', 'Consíguela y prueba su habilidad con clic derecho.', 'Obtain it and try its ability with right click.')
            add(ch, 'master_' + w, 'kill_with', 'potz:' + w, 25, w, [(TIERS[wt][0] + '_ingot', 3), ('minecraft:experience_bottle', 8)], 150 + 50 * ch, f'Dominio: {wes}', f'Prowess: {wen}', 'Derrota a 25 criaturas de las ruinas empuñándola. También cuentan las muertes con su habilidad.', 'Defeat 25 ruin creatures while wielding it. Ability kills count too.', ['wield_' + w])
    for t, (tid, te, tn, *_r) in enumerate(TIERS):
        ch = [0, 3, 5, 7, 9][t]; raw = RAW[t]
        add(ch, 'gather_' + raw[0], 'item', 'potz:' + raw[0], 24, raw[0], [(tid + '_ingot', 3)], 80 + 60 * t, f'Acopio: {raw[2]}', f'Stockpile: {raw[3]}', 'Lleva 24 encima al mismo tiempo. No se consumen.', 'Carry 24 at the same time. They are not consumed.')
        add(ch, 'smelt_' + tid, 'item', f'potz:{tid}_ingot', 8, tid + '_ingot', [('minecraft:diamond', 2 + t)], 100 + 60 * t, f'Metalurgia: {INGOT[t]}', f'Metallurgy: {tn} Ingot', 'Lleva 8 lingotes encima. Cada nivel exige el metal del anterior.', 'Carry 8 ingots. Each tier demands the metal of the previous one.')
        add(ch, 'set_' + tid, 'wear', tid, 4, tid + '_chestplate', [('minecraft:golden_apple', 4 + 2 * t), ('altar_core', 1)], 200 + 150 * t, f'Set completo: Armadura {te}' if te[0].isupper() else f'Set completo: Armadura {te}', f'Full Set: {tn} Armor', 'Viste las cuatro piezas a la vez para activar la bonificación de set.', 'Wear all four pieces at once to activate the set bonus.')
    for n, e_, x in ((100, 'Cazador de ruinas', 'Ruin Hunter'), (500, 'Azote de las ruinas', 'Scourge of the Ruins'), (1500, 'Leyenda viva', 'Living Legend')):
        add(0, f'total_{n}', 'kill', '*', n, 'minecraft:diamond_sword', [('minecraft:diamond', n // 50), ('minecraft:enchanted_golden_apple', 1 + n // 500)], n * 2, e_, x, f'Derrota a {n} criaturas de las ruinas, de cualquier tipo.', f'Defeat {n} ruin creatures of any kind.')
    arm = {a['src']: a for a in ARMS}; lore = {c[0]: c for c in C}; told = set()
    for i, r in enumerate(RUINS):
        ch, k, t = 10 + i, r['rank'], r['tier']; raw, ing, w, bid = RAW[t][0], TIERS[t][0] + '_ingot', arm[r['boss']], r['boss']; gate = [] if k == 0 else [f'boss_{BOSSES[k - 1][0]}']; v = [f"visit_{r['id']}"]
        add(ch, v[0], 'visit', r['id'], 1, f'sigil_{bid}', [('vital_elixir', 2), (raw, 4)], 60 + 30 * k, f"Hallar: {r['es']}", f"Find: {r['en']}", r['les'], r['len'], gate)
        for m in r['mobs']:
            if m in told or m not in lore: continue
            told.add(m); c = lore[m]; add(ch, f'hunt_{m}', 'kill', m, 8, m + '_spawn_egg', [(raw, 4 + t), ('minecraft:iron_ingot', 6)], 40 + 20 * k, f'Caza: {c[1]}', f'Hunt: {c[2]}', f'Derrota a 8. {c[6]}', f'Defeat 8. {c[7]}', gate)
            add(ch, f'slay_{m}', 'kill', m, 30, m + '_spawn_egg', [(ing, 2), ('minecraft:diamond', 1 + k // 3)], 120 + 40 * k, f'Exterminio: {c[1]}', f'Extermination: {c[2]}', 'Derrota a 30 en total. Que su especie aprenda tu nombre.', 'Defeat 30 in total. Let their kind learn your name.', [f'hunt_{m}'])
        add(ch, f"purge_{r['id']}", 'spawner', r['id'], 3, 'minecraft:spawner', [('altar_core', 1), (raw, 6)], 100 + 40 * k, f"Purga: {r['es']}", f"Purge: {r['en']}", 'Destruye 3 generadores dentro de la ruina.', 'Destroy 3 spawners inside the ruin.', v)
        add(ch, f'realm_{ch}', 'realm', str(ch), 1, 'dungeon_altar', [('vital_elixir', 2), ('minecraft:golden_apple', 2)], 100 + 40 * k, f"Cruzar el velo: {r['res']}", f"Cross the Veil: {r['ren']}", 'Usa el altar de la ruina.', 'Use the altar of the ruin.', v)
        last = ch == 49; add(ch, f'boss_{bid}', 'kill', bid, 1, f'sigil_{bid}', [(ing, 4 + t), ('vital_elixir', 3), ('minecraft:diamond', 3 + k)], (300 + 120 * k) * (4 if last else 1), f"Jefe: {r['bes']}", f"Boss: {r['ben']}", 'El verdadero final. Exige haber vencido al Devorador y a otros 24 jefes.' if last else 'Vence al jefe en su reino y abre su cofre.', 'The true ending. It demands that you have defeated the Devourer and 24 other bosses.' if last else 'Defeat the boss in its realm and open its chest.', v)
        add(ch, 'wield_' + w['id'], 'item', 'potz:' + w['id'], 1, w['id'], [(raw, 6)], 100 + 40 * k, f"Trofeo: {w['es']}", f"Trophy: {w['en']}", 'Solo aparece en el cofre del jefe. Prueba su habilidad con clic derecho.', "Found only in the boss's chest. Try its ability with right click.", [f'boss_{bid}'])
        add(ch, 'master_' + w['id'], 'kill_with', 'potz:' + w['id'], 25, w['id'], [(ing, 3), ('minecraft:experience_bottle', 8)], 150 + 50 * k, f"Dominio: {w['es']}", f"Prowess: {w['en']}", 'Derrota a 25 criaturas de las ruinas empuñándola.', 'Defeat 25 ruin creatures while wielding it.', ['wield_' + w['id']])
        es[f'chapter.potz.{ch}'] = f"{ch + 1}. {r['es']}"; en[f'chapter.potz.{ch}'] = f"{ch + 1}. {r['en']}"
    for r in sorted(MYTHS, key=lambda r: r['rank']):
        k, t = r['rank'], r['tier']; ing, w, bid = TIERS[t][0] + '_ingot', arm[r['boss']], r['boss']; v = [f"visit_{r['id']}"]
        add(50, v[0], 'visit', r['id'], 1, w['id'], [('vital_elixir', 2), ('bronze_essence', 3)], 60 + 30 * k, f"Mito: {r['es']}", f"Myth: {r['en']}", r['les'], r['len'], [])
        add(50, f'boss_{bid}', 'kill', bid, 1, bid + '_spawn_egg', [(ing, 3 + t), ('minecraft:diamond', 2 + k), ('altar_core', 1)], 250 + 100 * k, f"Guardián: {r['bes']}", f"Guardian: {r['ben']}", 'Toca el altar del santuario: el guardián aparece ahí mismo, sin velo que cruzar.', 'Touch the shrine altar: the guardian appears right there, no veil to cross.', v)
        add(50, 'wield_' + w['id'], 'item', 'potz:' + w['id'], 1, w['id'], [('bronze_essence', 6)], 100 + 40 * k, f"Reliquia: {w['es']}", f"Relic: {w['en']}", f"{w['aes']}.", f"{w['aen']}.", [f'boss_{bid}'])
        for m in r['mobs']:
            if m in told or m not in lore: continue
            told.add(m); c = lore[m]; add(50, f'hunt_{m}', 'kill', m, 12, m + '_spawn_egg', [('bronze_essence', 4), (RAW[c[5]][0], 6)], 60 + 30 * k, f'Caza: {c[1]}', f'Hunt: {c[2]}', f'Derrota a 12. {c[6]}', f'Defeat 12. {c[7]}', [])
    assert told == {c[0] for c in C}, {c[0] for c in C} - told
    for (sid, t, _, _, _, e1, n1, ae, an, bs, bn, _, ms) in SETS:
        w = arm.get(sid); who = ms.split(); M2 = {**{c[0]: (c[1], c[2]) for c in C}, **{m[0]: (m[1], m[2]) for m in MOBS}}
        add(51, 'gather_' + sid, 'item', f'potz:{sid}_essence', 16, sid + '_essence', [(TIERS[t][0] + '_ingot', 3)], 80 + 60 * t, f'Esencia: {e1}', f'Essence: {n1}', 'Reúne 16. La sueltan: ' + ', '.join(M2[m][0] for m in who) + ('.' if sid not in {s[0] for s in HUNT} else ' y los jefes poderosos.'), 'Gather 16. Dropped by: ' + ', '.join(M2[m][1] for m in who) + ('.' if sid not in {s[0] for s in HUNT} else ' and mighty bosses.'), [])
        if w: add(51, 'wield_' + w['id'], 'item', 'potz:' + w['id'], 1, w['id'], [(sid + '_essence', 4)], 100 + 60 * t, f"Conjurar: {w['es']}", f"Conjure: {w['en']}", f"{w['aes']}. Se fabrica con esencias.", f"{w['aen']}. Crafted from essences.", ['gather_' + sid])
        if w: add(51, 'master_' + w['id'], 'kill_with', 'potz:' + w['id'], 25, w['id'], [('minecraft:experience_bottle', 12), ('altar_core', 1)], 200 + 60 * t, f"Archimago: {w['es']}", f"Archmage: {w['en']}", 'Derrota a 25 criaturas de las ruinas con ella.', 'Defeat 25 ruin creatures with it.', ['wield_' + w['id']])
        add(51, 'set_' + sid, 'wear', sid, 4, sid + '_chestplate', [('minecraft:golden_apple', 4 + 2 * t), ('minecraft:diamond', 3 + t)], 200 + 150 * t, f'Set completo: Armadura {ae}', f'Full Set: {an} Armor', bs + '.', bn + '.', ['gather_' + sid])
    add(51, 'horn', 'item', 'potz:horde_horn', 1, 'horde_horn', [('vital_elixir', 3)], 100, 'Llamar a la tormenta', 'Call the Storm', 'Fabrica un Cuerno de Horda. Las hordas también llegan solas de noche.', 'Craft a Horde Horn. Hordes also come on their own at night.', [])
    for n, e_, x in ((1, 'Primera horda', 'First Horde'), (5, 'Rompeolas', 'Breakwater'), (15, 'Muro humano', 'Human Wall'), (40, 'Señor de las hordas', 'Lord of Hordes')): add(51, f'horde_{n}', 'horde', '*', n, 'horde_horn', [('minecraft:diamond', 2 + n), ('minecraft:enchanted_golden_apple', 1 + n // 8)], 150 * n, e_, x, f'Sobrevive a {n} hordas completas.' if n > 1 else 'Sobrevive a una horda completa.', f'Survive {n} full hordes.' if n > 1 else 'Survive a full horde.', [])
    import trims
    for ch, k, e_, x, c, fe, fn, w in [(51, *t, False) for t in trims.ARMOR] + [(51, *t, True) for t in trims.WEAPON]:
        i_ = k + ('_weapon_trim' if w else '_armor_trim'); add(ch, 'trim_' + k, 'item', 'potz:' + i_, 1, i_, [('minecraft:diamond', 3), ('minecraft:experience_bottle', 8)], 120, 'Adorno: ' + e_, 'Trim: ' + x, f"Consigue la plantilla en cofres de ruinas y jefes. {fe}. Se aplica en la mesa de herrería a {'espadas, hachas y armas del mod' if w else 'cualquier armadura'}.", f"Find the template in ruin and boss chests. {fn}. Apply it at a smithing table to {'swords, axes and mod weapons' if w else 'any armor'}.", [])
    add(51, 'trim_first', 'trim', 'armor', 1, 'labyrinth_armor_trim', [('labyrinth_armor_trim', 1)], 100, 'Sastre de guerra', 'War Tailor', 'Lleva puesta una pieza con un adorno de las ruinas.', 'Wear a piece with a ruin trim.', [])
    add(51, 'trim_full', 'trim', 'armor', 4, 'sunburst_armor_trim', [('minecraft:netherite_ingot', 2), ('sunburst_armor_trim', 1)], 400, 'Alta costura', 'Haute Couture', 'Lleva las cuatro piezas con adornos de las ruinas. Sus efectos se suman.', 'Wear four pieces with ruin trims. Their effects add up.', ['trim_first'])
    add(51, 'trim_blade', 'trim', 'weapon', 1, 'fang_weapon_trim', [('fang_weapon_trim', 1), ('minecraft:diamond', 6)], 250, 'Acero con nombre', 'Named Steel', 'Empuña un arma con adorno. Cada adorno de arma cambia lo que hacen tus golpes.', 'Wield a trimmed weapon. Each weapon trim changes what your blows do.', [])
    es['chapter.potz.24'] = '25. Serpiente Emplumada'; en['chapter.potz.43'] = '44. Impossible Staircase'  # caben en dos líneas del libro
    es['chapter.potz.50'] = '51. Mitos griegos'; en['chapter.potz.50'] = '51. Greek Myths'; es['chapter.potz.51'] = '52. Magia y hordas'; en['chapter.potz.51'] = '52. Magic and Hordes'
    Q.sort(key=lambda q: q['chapter'])
    ids = [q['id'] for q in Q]; assert len(ids) == len(set(ids)) and all(r in ids for q in Q for r in q['requires'])
    for i, (d, a, b) in enumerate(DUNGEONS): es[f'chapter.potz.{i}'] = f'{i + 1}. {a}'; en[f'chapter.potz.{i}'] = f'{i + 1}. {b}'
    return Q, es, en
if __name__ == '__main__':
    q = build()[0]; from collections import Counter; print(len(q), Counter(x['chapter'] for x in q), Counter(x['type'] for x in q))
