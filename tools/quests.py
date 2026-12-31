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
 'storm_golem': ('Su descarga salta de un cuerpo a otro. Aléjate de tus aliados.', 'Its discharge chains between bodies. Spread out.'),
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
HAZ = dict(  # primer peligro del reino: lo que el jugador debe esperar al cruzar
 meteors=('Allí llueven meteoros: mira el suelo, no el cielo.', 'Meteors rain there: watch the floor, not the sky.'), vents=('Allí el suelo escupe veneno: no te quedes quieto.', 'The floor spits poison there: do not stand still.'),
 pools=('Allí aparecen charcos dañinos: busca siempre piso limpio.', 'Harmful pools appear there: always seek clean floor.'), wind=('Allí el viento empuja por rachas: aléjate del borde.', 'The wind shoves in gusts there: stay off the edge.'),
 grid=('Allí el suelo estalla por casillas, primero unas y luego otras.', 'The floor bursts by squares there, first one set and then the other.'), hands=('Allí una aguja gigante barre la arena: salta por encima.', 'A giant clock hand sweeps the arena there: jump over it.'),
 prism=('Allí la luz se parte en seis rayos: colócate entre dos colores.', 'Light splits into six beams there: stand between two colors.'), blades=('Allí cruzan la arena filos de luz: sal de la línea marcada.', 'Blades of light cross the arena there: leave the marked line.'),
 orbs=('Allí estallan astros en anillo: cuélate entre dos proyectiles.', 'Stars burst in rings there: slip between two projectiles.'), cannon=('Allí cae fuego de cañón: no dejes de moverte.', 'Cannon fire falls there: never stop moving.'),
 scythe=('Allí gira una guadaña inmensa: corre en su mismo sentido.', 'An immense scythe spins there: run the way it turns.'), threads=('Allí caen hilos del techo que te frenan: esquiva la marca.', 'Threads that slow you drop from the ceiling there: dodge the mark.'),
 storm=('Allí caen rayos donde pisas: no te detengas.', 'Lightning strikes where you step there: do not stop.'), freeze=('Allí quedarse quieto congela: muévete siempre.', 'Standing still freezes you there: keep moving.'),
 beams=('Allí un faro dispara haces de luz: apártate de lado.', 'A lighthouse fires beams of light there: sidestep them.'), petals=('Allí giran remolinos de pétalos afilados: rodéalos.', 'Whirls of razor petals spin there: go around them.'),
 dark=('Allí la luz se apaga cada poco: memoriza dónde está el jefe.', 'The light goes out every so often there: memorize where the boss is.'), rows=('Allí se cierran filas de luz: espera entre dos.', 'Rows of light close in there: wait between two of them.'),
 pillars=('Allí brotan pilares bajo tus pies: muévete sin parar.', 'Pillars burst beneath your feet there: keep moving.'), bats=('Allí acuden murciélagos de sangre: límpialos antes de seguir.', 'Blood bats gather there: clear them before going on.'),
 coins=('Allí llueven monedas que hieren: no te pares debajo.', 'Coins that wound rain there: do not stand beneath them.'), train=('Allí pasa un tren: cuando oigas el aviso, sal de la vía.', 'A train runs through there: when you hear the warning, leave the track.'),
 portals=('Allí se abren portales que disparan: vigila tu espalda.', 'Portals open and fire there: watch your back.'), gaze=('Allí algo te mira: aparta la vista cuando avise.', 'Something stares at you there: look away when warned.'),
 pulse=('Allí late un corazón: cada latido suelta una onda.', 'A heart beats there: every beat releases a wave.'), timestop=('Allí el tiempo se detiene: sal de tu marca en cuanto vuelva.', 'Time stops there: leave your mark as soon as it returns.'))
END = [('Que su especie aprenda tu nombre.', 'Let their kind learn your name.'), ('El botín de su nivel paga tu próxima armadura.', 'Their loot pays for your next armor.'), ('Los que queden se lo pensarán dos veces.', 'Those left will think twice.'),
 ('A estas alturas ya conoces todos sus gestos.', 'By now you know every one of their tells.'), ('La Crónica lleva la cuenta por ti.', 'The Chronicle keeps count for you.'), ('Una noche tranquila bien vale el esfuerzo.', 'A quiet night is well worth the effort.')]
PREP = [  # capítulo, id, objeto, cuántos, premio, xp, título es/en, texto es/en, requisitos
 (0, 'apples', 'minecraft:golden_apple', 8, [('vital_elixir', 3)], 120, 'Provisión dorada', 'Golden Provisions', 'Lleva 8 manzanas doradas. La absorción es la mejor ayuda contra el primer golpe de cada fase.', 'Carry 8 golden apples. Absorption is your best help against the first blow of each phase.', []),
 (0, 'milk', 'minecraft:milk_bucket', 1, [('minecraft:golden_carrot', 12)], 80, 'Antídoto de establo', 'Barnyard Antidote', 'Lleva un cubo de leche: limpia el veneno, la descomposición y las náuseas. También borra tus pociones, así que bébelo a tiempo.', 'Carry a milk bucket: it clears poison, wither and nausea. It also erases your potions, so pick the moment.', []),
 (0, 'flint', 'minecraft:flint_and_steel', 1, [('minecraft:fire_charge', 8)], 80, 'Contra lo que se regenera', 'Against What Regrows', 'Lleva un mechero. La Hidra, el Rey de las Esporas y otros jefes dejan de regenerarse mientras arden.', 'Carry flint and steel. The Hydra, the Spore King and other bosses stop regenerating while they burn.', []),
 (0, 'arrows', 'minecraft:arrow', 64, [('minecraft:spectral_arrow', 24)], 90, 'Pelear de lejos', 'Fight from Afar', 'Lleva 64 flechas. Son la respuesta a los jefes que vuelan o llevan espinas, pero El Reflejo y El Geómetra las devuelven.', 'Carry 64 arrows. They answer bosses that fly or bear thorns, but The Reflection and The Geometer send them back.', []),
 (0, 'water', 'minecraft:water_bucket', 1, [('minecraft:cooked_beef', 16)], 80, 'Caer de pie', 'Land on Your Feet', 'Lleva un cubo de agua. Muchos jefes te lanzan por los aires: fuera de los reinos, el agua corta la caída.', 'Carry a water bucket. Many bosses launch you skyward: outside the realms, water breaks the fall.', []),
 (0, 'pearls', 'minecraft:ender_pearl', 8, [('minecraft:diamond', 3)], 140, 'Salida de emergencia', 'Emergency Exit', 'Lleva 8 perlas de ender. Cuando el círculo del suelo es demasiado grande para correr, una perla te saca.', 'Carry 8 ender pearls. When the circle on the floor is too wide to outrun, a pearl gets you out.', ['boss_crypt_warden']),
 (0, 'magma', 'minecraft:magma_cream', 4, [('minecraft:blaze_powder', 4), ('vital_elixir', 2)], 160, 'Piel de salamandra', 'Salamander Skin', 'Reúne 4 cremas de magma para preparar resistencia al fuego antes del Señor de la Forja, Cerbero o El Sol Muerto.', 'Gather 4 magma creams to brew fire resistance before the Forge Lord, Cerberus or The Dead Sun.', ['boss_crypt_warden']),
 (0, 'elixirs', 'potz:vital_elixir', 12, [('altar_core', 1), ('minecraft:diamond', 4)], 220, 'Botiquín de campaña', 'Field Kit', 'Lleva 12 Elixires Vitales a la vez. Un jefe tiene tres fases: guarda la mitad para la última.', 'Carry 12 Vital Elixirs at once. A boss has three phases: keep half for the last one.', ['elixir']),
 (0, 'totem', 'minecraft:totem_of_undying', 1, [('minecraft:enchanted_golden_apple', 1)], 260, 'Una vida de repuesto', 'A Spare Life', 'Lleva un tótem de la inmortalidad y ponlo en la mano secundaria antes de tocar el altar.', 'Carry a totem of undying and place it in your off hand before touching the altar.', ['boss_crypt_warden']),
 (51, 'cores', 'potz:altar_core', 3, [('vital_elixir', 6), ('minecraft:diamond', 6)], 300, 'Tres revanchas', 'Three Rematches', 'Lleva 3 Núcleos de Altar. Cada uno despierta otra vez a un jefe ya vencido: más botín y otra oportunidad de aprender sus gestos.', 'Carry 3 Altar Cores. Each one awakens a beaten boss again: more loot and another chance to learn its tells.', [])]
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
            add(ch, f'slay_{m}', 'kill', m, 35, m + '_spawn_egg', [(ing, 2), ('minecraft:diamond', 1 + ch // 3)], 120 + 40 * ch, f'Exterminio: {me}', f'Extermination: {mn}', 'Derrota a 35 en total. ' + END[len(Q) // 2 % 6][0], 'Defeat 35 in total. ' + END[len(Q) // 2 % 6][1], [f'hunt_{m}'])
        n = 3 if ch != 9 else 4
        add(ch, f'purge_{did}', 'spawner', did, n, 'minecraft:spawner', [('altar_core', 1), (raw, 6)], 100 + 40 * ch, f'Purga: {des}', f'Purge: {den}', f'Destruye {n} generadores dentro de la mazmorra para cortar los refuerzos.', f'Destroy {n} spawners inside the dungeon to cut off reinforcements.', [f'visit_{did}'])
        add(ch, f'boss_{bid}', 'kill', bid, 1, f'sigil_{bid}', [(ing, 4 + t), ('vital_elixir', 3), ('minecraft:diamond', 3 + ch)], 300 + 120 * ch, f'Jefe: {bes}', f'Boss: {ben}', 'Cruza el velo, véncelo y abre su cofre. Desbloquea el siguiente capítulo.' if ch < 9 else 'Tres fases, sin piedad. Solo responde a quien venció a los otros nueve jefes.', 'Cross the veil, defeat it and open its chest. Unlocks the next chapter.' if ch < 9 else 'Three phases, no mercy. It answers only those who beat the other nine bosses.', [f'visit_{did}'])
        if realm: add(ch, 'realm_' + str(ch), 'realm', str(ch), 1, 'dungeon_altar', [('vital_elixir', 2), ('minecraft:golden_apple', 2)], 100 + 40 * ch, f'Cruzar el velo: {realm[ch][1]}', f'Cross the Veil: {realm[ch][2]}', 'Usa el altar del monumento. Al otro lado, el cielo no es el tuyo. Si caes, el reino te devuelve malherido.', 'Use the monument altar. On the other side, the sky is not yours. If you fall, the realm returns you wounded.', [f'visit_{did}'])
        lim = 180 + 20 * ch
        add(ch, f'swift_{bid}', 'boss_time', bid, lim, 'minecraft:clock', [(ing, 5), ('minecraft:enchanted_golden_apple', 1)], 400 + 120 * ch, f'Contrarreloj: {bes}', f'Against the Clock: {ben}', f'Véncelo en menos de {lim} segundos desde que despierta. Un Núcleo de Altar permite repetir el combate.', f'Defeat it within {lim} seconds of awakening. An Altar Core lets you repeat the fight.', [f'boss_{bid}'])
        add(ch, f'master_{bid}', 'kill', bid, 3, f'sigil_{bid}', [(ing, 8), ('minecraft:netherite_scrap', 1 + t)], 500 + 150 * ch, f'Maestría: {bes}', f'Mastery: {ben}', 'Derrótalo 3 veces en total. Un Núcleo de Altar lo despierta de nuevo.', 'Defeat it 3 times in total. An Altar Core awakens it again.', [f'boss_{bid}'])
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
        add(ch, 'set_' + tid, 'wear', tid, 4, tid + '_chestplate', [('minecraft:golden_apple', 4 + 2 * t), ('altar_core', 1)], 200 + 150 * t, f'Set completo: Armadura {te}', f'Full Set: {tn} Armor', 'Viste las cuatro piezas a la vez para activar la bonificación de set.', 'Wear all four pieces at once to activate the set bonus.')
    for n, e_, x in ((100, 'Cazador de ruinas', 'Ruin Hunter'), (500, 'Azote de las ruinas', 'Scourge of the Ruins'), (1500, 'Leyenda viva', 'Living Legend')):
        add(0, f'total_{n}', 'kill', '*', n, 'minecraft:diamond_sword', [('minecraft:diamond', n // 50), ('minecraft:enchanted_golden_apple', 1 + n // 500)], n * 2, e_, x, f'Derrota a {n} criaturas de las ruinas, de cualquier tipo.', f'Defeat {n} ruin creatures of any kind.')
    arm = {a['src']: a for a in ARMS}; lore = {c[0]: c for c in C}; told = set()
    for i, r in enumerate(RUINS):
        ch, k, t = 10 + i, r['rank'], r['tier']; raw, ing, w, bid = RAW[t][0], TIERS[t][0] + '_ingot', arm[r['boss']], r['boss']; gate = [] if k == 0 else [f'boss_{BOSSES[k - 1][0]}']; v = [f"visit_{r['id']}"]
        add(ch, v[0], 'visit', r['id'], 1, f'sigil_{bid}', [('vital_elixir', 2), (raw, 4)], 60 + 30 * k, f"Hallar: {r['es']}", f"Find: {r['en']}", r['les'], r['len'], gate)
        for m in r['mobs']:
            if m in told or m not in lore: continue
            told.add(m); c = lore[m]; add(ch, f'hunt_{m}', 'kill', m, 8, m + '_spawn_egg', [(raw, 4 + t), ('minecraft:iron_ingot', 6)], 40 + 20 * k, f'Caza: {c[1]}', f'Hunt: {c[2]}', f'Derrota a 8. {c[6]}', f'Defeat 8. {c[7]}', gate)
            add(ch, f'slay_{m}', 'kill', m, 30, m + '_spawn_egg', [(ing, 2), ('minecraft:diamond', 1 + k // 3)], 120 + 40 * k, f'Exterminio: {c[1]}', f'Extermination: {c[2]}', 'Derrota a 30 en total. ' + END[len(Q) // 2 % 6][0], 'Defeat 30 in total. ' + END[len(Q) // 2 % 6][1], [f'hunt_{m}'])
        add(ch, f"purge_{r['id']}", 'spawner', r['id'], 3, 'minecraft:spawner', [('altar_core', 1), (raw, 6)], 100 + 40 * k, f"Purga: {r['es']}", f"Purge: {r['en']}", 'Destruye 3 generadores dentro de la ruina: menos enemigos en el camino de vuelta.', 'Destroy 3 spawners inside the ruin: fewer enemies on the way back.', v)
        add(ch, f'realm_{ch}', 'realm', str(ch), 1, 'dungeon_altar', [('vital_elixir', 2), ('minecraft:golden_apple', 2)], 100 + 40 * k, f"Cruzar el velo: {r['res']}", f"Cross the Veil: {r['ren']}", 'Toca el altar al final de la ruina. ' + (HAZ[r['haz'].split()[0]][0] if r['haz'] else 'Al otro lado te espera el jefe.'), 'Touch the altar at the end of the ruin. ' + (HAZ[r['haz'].split()[0]][1] if r['haz'] else 'The boss awaits on the other side.'), v)
        last = ch == 49; add(ch, f'boss_{bid}', 'kill', bid, 1, f'sigil_{bid}', [(ing, 4 + t), ('vital_elixir', 3), ('minecraft:diamond', 3 + k)], (300 + 120 * k) * (4 if last else 1), f"Jefe: {r['bes']}", f"Boss: {r['ben']}", 'El verdadero final. Exige haber vencido al Devorador y a otros 24 jefes.' if last else f"Vence al jefe en su reino. En su cofre puede esperarte: {w['es']}.", 'The true ending. It demands that you have defeated the Devourer and 24 other bosses.' if last else f"Defeat the boss in its realm. Its chest may hold: {w['en']}.", v)
        add(ch, 'wield_' + w['id'], 'item', 'potz:' + w['id'], 1, w['id'], [(raw, 6)], 100 + 40 * k, f"Trofeo: {w['es']}", f"Trophy: {w['en']}", f"{w['aes']}. Solo aparece en el cofre del jefe.", f"{w['aen']}. Found only in the boss's chest.", [f'boss_{bid}'])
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
    # preparación contra jefes: siempre al final, para no mover lo que ya estaba
    for ch, k, item, n, rew, xp, te, tn, de, dn, req in PREP: add(ch, 'prep_' + k, 'item', item, n, 'minecraft:bundle' if k == 'elixirs' else item, rew, xp, te, tn, de, dn, req)
    for bid, lim, ico, te, tn in (('nemean_lion', 200, 'minecraft:recovery_compass', 'Contrarreloj: León de Nemea', 'Against the Clock: Nemean Lion'), ('zeus_echo', 300, 'minecraft:lightning_rod', 'Contrarreloj: Eco de Zeus', 'Against the Clock: Echo of Zeus')):
        add(50, 'swift_' + bid, 'boss_time', bid, lim, ico, [('bronze_essence', 8), ('minecraft:enchanted_golden_apple', 1)], 600, te, tn, f'Véncelo en menos de {lim} segundos. Un Núcleo de Altar permite repetir el combate.', f'Defeat it within {lim} seconds. An Altar Core lets you repeat the fight.', [f'boss_{bid}'])
    es['chapter.potz.24'] = '25. Serpiente Emplumada'; en['chapter.potz.43'] = '44. Impossible Staircase'  # caben en dos líneas del libro
    es['chapter.potz.50'] = '51. Mitos griegos'; en['chapter.potz.50'] = '51. Greek Myths'; es['chapter.potz.51'] = '52. Magia y hordas'; en['chapter.potz.51'] = '52. Magic and Hordes'
    Q.sort(key=lambda q: q['chapter'])
    ids = [q['id'] for q in Q]; assert len(ids) == len(set(ids)) and all(r in ids for q in Q for r in q['requires'])
    for i, (d, a, b) in enumerate(DUNGEONS): es[f'chapter.potz.{i}'] = f'{i + 1}. {a}'; en[f'chapter.potz.{i}'] = f'{i + 1}. {b}'
    return Q, es, en
if __name__ == '__main__':
    q = build()[0]; from collections import Counter; print(len(q), Counter(x['chapter'] for x in q), Counter(x['type'] for x in q))
