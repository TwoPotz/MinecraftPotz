"""Joyas, reliquias, talentos, mascotas, contratos y textos de los sistemas de progreso. Lo consume generate.py y el juego lo lee en /potz/systems.json."""
import math
# estadistica: (es, en, porcentaje)
STATS = dict(health=('Vida máxima', 'Max health', 0), armor=('Armadura', 'Armor', 0), tough=('Dureza', 'Toughness', 0), damage=('Daño', 'Damage', 1), swing=('Velocidad de ataque', 'Attack speed', 1), crit=('Prob. de golpe crítico', 'Critical chance', 1),
 steal=('Robo de vida', 'Life steal', 1), boss=('Daño a jefes', 'Damage to bosses', 1), guard=('Daño recibido', 'Damage taken', -1), bguard=('Daño recibido de jefes', 'Damage taken from bosses', -1), thorns=('Daño devuelto', 'Damage returned', 1), regen=('Vida cada 5 s', 'Health every 5 s', 0),
 magic=('Daño de habilidades', 'Ability damage', 1), haste=('Espera de habilidades', 'Ability cooldown', -1), xp=('Experiencia', 'Experience', 1), dodge=('Prob. de esquivar', 'Dodge chance', 1), speed=('Velocidad', 'Speed', 1), pet=('Daño de tu mascota', 'Pet damage', 1), luck=('Prob. de botín de jefe', 'Boss loot chance', 1), poise=('Rotura de postura', 'Posture damage', 1))
# id, ranura, nivel, metal, gema, {stats}, es, en, relato es, relato en
JEWELS = [
 ('ring_ember', 'ring', 0, 'c87838', 'ff6a20', dict(damage=6, crit=3), 'Anillo de Brasa', 'Ember Ring', 'Todavía quema a quien no lo merece.', 'It still burns the unworthy.'),
 ('ring_bone', 'ring', 0, 'd8d0b0', 'b6ff4a', dict(health=4, armor=1), 'Anillo de Hueso', 'Bone Ring', 'Tallado del primer guardián que cayó.', 'Carved from the first warden to fall.'),
 ('ring_leech', 'ring', 1, '6a2030', 'ff3050', dict(steal=3, health=2), 'Anillo Sanguíneo', 'Leech Ring', 'Bebe un poco de cada herida que abres.', 'It drinks a little of every wound you open.'),
 ('ring_gale', 'ring', 1, 'a8c0d0', '90e8ff', dict(swing=8, speed=4), 'Anillo del Vendaval', 'Gale Ring', 'Pesa menos que nada.', 'It weighs less than nothing.'),
 ('ring_duel', 'ring', 2, 'd0d4e0', 'ff4080', dict(crit=8, dodge=3), 'Anillo del Duelista', "Duelist's Ring", 'Su dueño nunca recibió la segunda estocada.', 'Its owner never took the second thrust.'),
 ('ring_seer', 'ring', 2, '8a70d0', '60f0ff', dict(magic=10, haste=4), 'Anillo del Vidente', "Seer's Ring", 'La gema parpadea antes que el peligro.', 'The gem blinks before danger does.'),
 ('ring_slayer', 'ring', 3, '40404c', 'ffb030', dict(boss=12, poise=10), 'Anillo del Matajefes', "Slayer's Ring", 'Setenta muescas. La última sigue vacía.', 'Seventy notches. The last is still empty.'),
 ('ring_void', 'ring', 4, '3a2060', 'd070ff', dict(damage=10, boss=10, crit=5), 'Anillo del Horizonte', 'Horizon Ring', 'Mirar dentro es mirar muy lejos.', 'Looking inside is looking very far.'),
 ('amulet_ward', 'amulet', 0, 'b89040', '60c0ff', dict(guard=4, health=2), 'Amuleto Guardián', 'Warding Amulet', 'Lo llevaban los que custodiaban los altares.', 'Worn by those who kept the altars.'),
 ('amulet_dawn', 'amulet', 1, 'e8c060', 'fff0a0', dict(regen=2, health=4), 'Amuleto del Alba', 'Dawn Amulet', 'Tibio incluso bajo tierra.', 'Warm even underground.'),
 ('amulet_mage', 'amulet', 2, '6a50b0', 'ff70f0', dict(magic=12, haste=6), 'Amuleto Arcano', 'Arcane Amulet', 'Susurra conjuros en un idioma sin vocales.', 'It whispers spells in a tongue without vowels.'),
 ('amulet_wall', 'amulet', 3, '707888', 'ff7a30', dict(bguard=10, tough=3), 'Amuleto del Coloso', 'Colossus Amulet', 'Quien lo lleva no retrocede.', 'Whoever wears it does not step back.'),
 ('amulet_beast', 'amulet', 2, '8a6030', '80ff80', dict(pet=25, health=4), 'Amuleto del Domador', "Tamer's Amulet", 'Colmillos regalados, no arrancados.', 'Fangs given, not taken.'),
 ('amulet_star', 'amulet', 4, '203060', 'ffffff', dict(guard=8, magic=12, health=6), 'Amuleto Estelar', 'Star Amulet', 'Una estrella caída, pulida durante cien años.', 'A fallen star, polished for a hundred years.'),
 ('belt_hunter', 'belt', 1, '6a4428', 'd8a030', dict(luck=6, xp=10), 'Cinturón del Cazador', "Hunter's Belt", 'Sitio para un trofeo más.', 'Room for one more trophy.'),
 ('belt_thorn', 'belt', 2, '3a6030', 'c0ff60', dict(thorns=20, armor=2), 'Cinturón de Zarzas', 'Bramble Belt', 'Abrazarte es mala idea.', 'Hugging you is a bad idea.'),
 ('belt_titan', 'belt', 3, 'a07840', 'ff5030', dict(health=10, tough=2), 'Cinturón del Titán', "Titan's Belt", 'Hecho con la correa de una sandalia de Atlas.', "Made from the strap of Atlas's sandal."),
 ('belt_void', 'belt', 4, '2a1848', '60a0ff', dict(health=8, bguard=8, regen=2), 'Cinturón del Arquitecto', "Architect's Belt", 'Mide exactamente lo que necesitas.', 'It measures exactly what you need.')]
SPECIAL = dict(gaze=('Frena a quien te mira de cerca', 'Slows nearby foes that look at you'), storm=('Tus golpes sueltan rayos a veces', 'Your hits sometimes unleash lightning'), frost=('Quien te golpea se congela', 'Attackers freeze'), ember=('Tus golpes prenden fuego', 'Your hits set foes ablaze'), venom=('Tus golpes envenenan', 'Your hits poison'),
 tide=('Respiras bajo el agua y nadas deprisa', 'Breathe underwater and swim fast'), feather=('No recibes daño por caída', 'No fall damage'), lantern=('Ves en la oscuridad', 'See in the dark'), quake=('Al recibir un golpe fuerte, una onda aparta a todos', 'A heavy hit releases a shockwave'), reap=('Matar te cura', 'Kills heal you'),
 veil=('Con poca vida te vuelves invisible un momento', 'At low health you turn invisible for a moment'), mirror=('Devuelve parte del daño a distancia', 'Returns part of ranged damage'))
# jefe: forma, especial, stat, valor, stat, valor, es, en
RELICS = {
 'crypt_warden': ('key', 'reap', 'health', 4, 'armor', 1, 'Llave de la Cripta', 'Crypt Key'), 'weaver_queen': ('eye', 'venom', 'crit', 4, 'swing', 4, 'Octavo Ojo', 'Eighth Eye'), 'crimson_pharaoh': ('mask', 'ember', 'magic', 6, 'health', 4, 'Máscara Funeraria', 'Funerary Mask'), 'glacial_king': ('crown', 'frost', 'guard', 3, 'armor', 2, 'Corona que no se Derrite', 'Unmelting Crown'),
 'mire_mother': ('heart', 'venom', 'regen', 1.5, 'health', 4, 'Corazón de Fango', 'Heart of Mire'), 'storm_lord': ('gem', 'storm', 'speed', 4, 'magic', 6, 'Rayo Embotellado', 'Bottled Lightning'), 'obsidian_colossus': ('gem', 'quake', 'tough', 2, 'guard', 4, 'Falange de Obsidiana', 'Obsidian Knuckle'), 'forge_lord': ('gear', 'ember', 'damage', 7, 'armor', 2, 'Remache de la Estrella', 'Star Rivet'),
 'archlich': ('skull', 'reap', 'magic', 9, 'haste', 5, 'Filacteria Rota', 'Broken Phylactery'), 'void_devourer': ('eye', 'veil', 'boss', 10, 'steal', 3, 'Iris del Devorador', "Devourer's Iris"), 'moth_abbot': ('feather', 'lantern', 'dodge', 2, 'speed', 3, 'Polvo de Ala', 'Wing Dust'), 'drowned_admiral': ('scroll', 'tide', 'armor', 1, 'luck', 3, 'Última Carta Náutica', 'Last Sea Chart'),
 'spore_king': ('crown', 'venom', 'regen', 1, 'health', 3, 'Sombrero del Rey', "King's Cap"), 'clockmaker': ('gear', 'veil', 'haste', 4, 'swing', 4, 'Engranaje de Medianoche', 'Midnight Gear'), 'harvest_king': ('mask', 'reap', 'damage', 4, 'luck', 3, 'Sonrisa de Calabaza', 'Pumpkin Grin'), 'honey_empress': ('gem', 'venom', 'regen', 1.5, 'health', 3, 'Jalea Real', 'Royal Jelly'),
 'puppeteer': ('key', 'veil', 'pet', 12, 'dodge', 2, 'Cruceta sin Hilos', 'Stringless Cross'), 'eel_queen': ('fang', 'tide', 'magic', 4, 'swing', 4, 'Colmillo Eléctrico', 'Electric Fang'), 'dune_worm': ('fang', 'quake', 'damage', 5, 'health', 4, 'Diente de las Dunas', 'Dune Tooth'), 'astronomer': ('eye', 'lantern', 'magic', 6, 'xp', 8, 'Lente del Ciego', "Blind Man's Lens"),
 'mirror_twin': ('gem', 'mirror', 'dodge', 3, 'crit', 4, 'Astilla de Ti', 'Shard of You'), 'frozen_librarian': ('scroll', 'frost', 'xp', 10, 'magic', 5, 'Página Helada', 'Frozen Page'), 'ancient_mammoth': ('horn', 'quake', 'health', 6, 'armor', 2, 'Marfil Primigenio', 'Primeval Ivory'), 'jade_idol': ('mask', 'mirror', 'tough', 2, 'guard', 3, 'Rostro de Jade', 'Jade Face'),
 'plumed_serpent': ('feather', 'feather', 'speed', 4, 'swing', 5, 'Pluma del Dios', "God's Plume"), 'oni_general': ('mask', 'ember', 'damage', 6, 'crit', 4, 'Media Máscara Oni', 'Half Oni Mask'), 'lantern_angler': ('gem', 'lantern', 'luck', 4, 'health', 4, 'Señuelo Vivo', 'Living Lure'), 'coral_matriarch': ('shell', 'tide', 'thorns', 10, 'health', 4, 'Rama Madre', 'Mother Branch'),
 'geode_dragon': ('gem', 'mirror', 'armor', 2, 'magic', 6, 'Huevo de Geoda', 'Geode Egg'), 'headless_executioner': ('fang', 'reap', 'crit', 6, 'damage', 5, 'Filo sin Nombre', 'Nameless Edge'), 'plague_doctor': ('mask', 'venom', 'regen', 2, 'guard', 4, 'Pico del Doctor', "Doctor's Beak"), 'gladiator_champion': ('crown', 'reap', 'damage', 7, 'swing', 5, 'Laurel Invicto', 'Undefeated Laurel'),
 'sky_whale': ('horn', 'feather', 'health', 8, 'regen', 1, 'Canto de Ballena', 'Whale Song'), 'porcelain_dancer': ('mask', 'mirror', 'dodge', 5, 'speed', 4, 'Sonrisa Agrietada', 'Cracked Smile'), 'bone_dragon': ('skull', 'reap', 'boss', 6, 'armor', 2, 'Cuerno de Dragón', 'Dragon Horn'), 'crimson_diva': ('shell', 'veil', 'magic', 8, 'steal', 2, 'Nota Sostenida', 'Held Note'),
 'warped_gardener': ('feather', 'venom', 'regen', 2, 'thorns', 12, 'Semilla Torcida', 'Warped Seed'), 'basalt_organist': ('gear', 'quake', 'magic', 7, 'tough', 2, 'Tubo Mayor', 'Great Pipe'), 'vampire_count': ('fang', 'veil', 'steal', 4, 'speed', 4, 'Colmillo del Conde', "Count's Fang"), 'gilded_tyrant': ('crown', 'reap', 'luck', 7, 'armor', 3, 'Corona Pesada', 'Heavy Crown'),
 'ash_conductor': ('key', 'ember', 'speed', 5, 'poise', 10, 'Billete de Ida', 'One-Way Ticket'), 'gate_titan': ('key', 'quake', 'health', 8, 'bguard', 5, 'Gozne del Umbral', 'Threshold Hinge'), 'nebula_manta': ('feather', 'feather', 'magic', 9, 'dodge', 3, 'Velo de Nebulosa', 'Nebula Veil'), 'geometer': ('gem', 'mirror', 'haste', 6, 'crit', 5, 'Ángulo Imposible', 'Impossible Angle'),
 'faceless_queen': ('mask', 'veil', 'dodge', 4, 'boss', 7, 'La Cara Vacía', 'The Empty Face'), 'black_king': ('crown', 'quake', 'bguard', 7, 'damage', 6, 'Pieza Coronada', 'Crowned Piece'), 'echo_heart': ('heart', 'quake', 'health', 8, 'magic', 7, 'Latido Prestado', 'Borrowed Heartbeat'), 'chronophage': ('gear', 'veil', 'haste', 8, 'swing', 7, 'Segundo Robado', 'Stolen Second'),
 'dead_sun': ('eye', 'ember', 'damage', 9, 'boss', 8, 'Brasa del Último Día', 'Ember of the Last Day'), 'architect': ('scroll', 'mirror', 'boss', 10, 'bguard', 8, 'Plano Original', 'Original Blueprint'),
 'minotaur': ('horn', 'quake', 'damage', 5, 'poise', 8, 'Cuerno del Laberinto', 'Labyrinth Horn'), 'medusa': ('eye', 'gaze', 'guard', 4, 'crit', 4, 'Ojo de Medusa', "Medusa's Eye"), 'hydra': ('fang', 'venom', 'regen', 2, 'health', 5, 'Novena Cabeza', 'Ninth Head'), 'cyclops': ('eye', 'quake', 'health', 5, 'damage', 5, 'Párpado de Polifemo', "Polyphemus's Eyelid"),
 'python': ('fang', 'venom', 'crit', 5, 'magic', 5, 'Colmillo del Oráculo', "Oracle's Fang"), 'charon': ('key', 'veil', 'reap', 0, 'steal', 3, 'Óbolo de Caronte', "Charon's Obol"), 'icarus': ('feather', 'feather', 'speed', 5, 'damage', 5, 'Pluma con Cera', 'Waxed Feather'), 'parthenope': ('shell', 'tide', 'magic', 6, 'dodge', 2, 'Canto en Caracola', 'Song in a Shell'),
 'pandora': ('key', 'storm', 'luck', 6, 'magic', 7, 'Lo Último en la Caja', 'Last in the Box'), 'zeus_echo': ('gem', 'storm', 'magic', 10, 'boss', 7, 'Chispa del Olimpo', 'Spark of Olympus'), 'cerberus': ('fang', 'ember', 'pet', 25, 'damage', 7, 'Tercer Collar', 'Third Collar'), 'nemean_lion': ('fang', 'mirror', 'armor', 3, 'guard', 3, 'Garra de Nemea', 'Nemean Claw'),
 'talos': ('gear', 'ember', 'tough', 3, 'armor', 2, 'Clavo de Talos', "Talos's Nail"), 'arachne': ('shell', 'gaze', 'swing', 7, 'crit', 4, 'Hebra de Aracne', "Arachne's Thread"), 'odysseus_shade': ('scroll', 'tide', 'luck', 5, 'dodge', 4, 'Vela de Regreso', 'Homeward Sail'), 'atlas': ('horn', 'quake', 'health', 10, 'tough', 2, 'Vértebra de Atlas', "Atlas's Vertebra"),
 'chiron': ('horn', 'feather', 'pet', 15, 'speed', 4, 'Flecha del Maestro', "Master's Arrow"), 'chimera': ('skull', 'ember', 'damage', 6, 'steal', 3, 'Tres Alientos', 'Three Breaths'), 'sphinx': ('scroll', 'gaze', 'xp', 15, 'magic', 6, 'Acertijo Resuelto', 'Solved Riddle'), 'scylla': ('shell', 'tide', 'steal', 3, 'boss', 6, 'Diente del Estrecho', 'Strait Tooth'),
 'origin': ('heart', 'storm', 'boss', 15, 'bguard', 12, 'Primera Piedra', 'First Stone')}
RELICS['charon'] = ('key', 'veil', 'health', 5, 'steal', 3, 'Óbolo de Caronte', "Charon's Obol")
# rama: nodos (id, stat, por nivel, es, en)
TALENTS = [
 ('warrior', 'Guerrero', 'Warrior', 'minecraft:netherite_sword', [('edge', 'damage', 3, 'Filo', 'Edge'), ('fury', 'swing', 3, 'Furia', 'Fury'), ('mark', 'crit', 2, 'Punto débil', 'Weak Spot'), ('breaker', 'poise', 6, 'Rompedor', 'Breaker'), ('thirst', 'steal', 1, 'Sed', 'Thirst'), ('slayer', 'boss', 4, 'Matagigantes', 'Giant Slayer')]),
 ('mage', 'Mago', 'Mage', 'minecraft:amethyst_shard', [('focus', 'magic', 4, 'Foco', 'Focus'), ('flow', 'haste', 2.5, 'Flujo', 'Flow'), ('study', 'xp', 6, 'Estudio', 'Study'), ('blur', 'dodge', 1.2, 'Desenfoque', 'Blur'), ('mend', 'regen', .6, 'Remiendo', 'Mend'), ('ruin', 'boss', 4, 'Ruina', 'Ruin')]),
 ('guardian', 'Guardián', 'Guardian', 'minecraft:shield', [('vigor', 'health', 2, 'Vigor', 'Vigor'), ('plate', 'armor', .8, 'Coraza', 'Plate'), ('stone', 'tough', .6, 'Piedra', 'Stone'), ('spikes', 'thorns', 6, 'Púas', 'Spikes'), ('bond', 'pet', 10, 'Vínculo', 'Bond'), ('bastion', 'bguard', 3, 'Bastión', 'Bastion')])]
# mascota: jefe que la suelta, nombre, es montura, vuela
PETS = [('dire_wolf', 'cerberus', 'Lobo Terrible', 'Dire Wolf', 'Muerde, salta y no se separa de ti.', 'Bites, leaps and never leaves your side.'), ('ember_hound', 'forge_lord', 'Sabueso de Ascuas', 'Ember Hound', 'Escupe fuego y prende a los tuyos… enemigos.', 'Spits fire and burns your foes.'), ('plumed_raptor', 'plumed_serpent', 'Raptor Emplumado', 'Plumed Raptor', 'Montura rápida de tierra.', 'Fast land mount.'),
 ('ice_mammoth', 'ancient_mammoth', 'Mamut de Hielo', 'Ice Mammoth', 'Montura lenta y durísima: pisotea lo que tenga delante.', 'Slow, very tough mount that tramples what is ahead.'), ('bone_wyvern', 'bone_dragon', 'Guiverno Óseo', 'Bone Wyvern', 'Montura voladora. Gasta tu enemigo antes que tus alas.', 'Flying mount with a bone breath.'), ('griffin', 'sphinx', 'Grifo', 'Griffin', 'La mejor montura voladora: ágil y con garras.', 'The best flying mount: nimble and clawed.'),
 ('lantern_moth', 'moth_abbot', 'Polilla Farol', 'Lantern Moth', 'Alumbra y te cura despacio.', 'Lights the way and slowly heals you.'), ('geode_beetle', 'geode_dragon', 'Escarabajo de Geoda', 'Geode Beetle', 'Aguanta los golpes por ti.', 'Takes the hits for you.')]
COLLARS = [('fang', 'ff6040', dict(dmg=20), 'Collar de Colmillo', 'Fang Collar', '+20 % de daño', '+20% damage'), ('heart', 'ff70a0', dict(regen=1), 'Collar de Corazón', 'Heart Collar', 'Se cura sola', 'Heals over time'), ('swift', '70e0ff', dict(speed=15), 'Collar Veloz', 'Swift Collar', '+15 % de velocidad', '+15% speed')]
FACTIONS = [('smith', 'Herrera del campamento', 'Camp Smith'), ('trader', 'Mercader del campamento', 'Camp Trader'), ('scribe', 'Cronista del campamento', 'Camp Chronicler'), ('tamer', 'Domadora del campamento', 'Camp Tamer')]
CURIOS = [('hunter_mark', 'Marca de Cazador', 'Hunter Mark'), ('ascension_core', 'Núcleo de Ascensión', 'Ascension Core'), ('star_fragment', 'Fragmento de Estrella', 'Star Fragment'), ('tower_key', 'Llave de la Torre', 'Tower Key'), ('origin_key', 'Llave del Origen', 'Origin Key'), ('pet_saddle', 'Silla de Montar de Ruina', 'Ruin Saddle')]
BLOCKS = [('ruin_forge', 'Forja de las Ruinas', 'Ruin Forge'), ('siege_banner', 'Estandarte de Asedio', 'Siege Banner'), ('trophy', 'Trofeo', 'Trophy'), ('ward_post', 'Poste Guardián', 'Ward Post'), ('tower_gate', 'Umbral de la Torre', 'Tower Gate')]
OMENS = [('blood', 'Luna de Sangre', 'Blood Moon'), ('eclipse', 'Eclipse', 'Eclipse'), ('stars', 'Lluvia de Estrellas', 'Star Shower')]
def table():
    return {'jewels': [dict(id=j[0], slot=j[1], tier=j[2], stats=j[5]) for j in JEWELS], 'relics': [dict(boss=b, special=r[1], stats={r[2]: r[3], r[4]: r[5]}) for b, r in RELICS.items()],
            'talents': [dict(id=t[0], icon=t[3], nodes=[dict(id=n[0], stat=n[1], per=n[2]) for n in t[4]]) for t in TALENTS], 'pets': [dict(id=p[0], boss=p[1]) for p in PETS], 'stats': {k: v[2] for k, v in STATS.items()}}

# ---------------------------------------------------------------- iconos
def _h(x, y): return math.hypot(x, y)
SHAPES = dict(
 key=lambda x, y: (2.2 < _h(x + 3, y + 3) < 4.4) or (abs(x - y) < 1.5 and x > -1 and x < 6) or (abs(x - 5.5) < 1.2 and 2 < y < 5) , eye=lambda x, y: abs(y) < 5 - x * x * .1 and not 2.2 < _h(x, y) < 3.1,
 mask=lambda x, y: abs(x) < 5.6 - max(0, y) * .6 and -6 < y < 6.5 and not (1.4 < abs(x) < 4 and -2.2 < y < .2), crown=lambda x, y: abs(x) < 6.6 and (y > 1 and y < 5 or -5 < y <= 1 and (abs(abs(x) - 5) < 1.7 + y * .3 or abs(x) < 1.8 + (y + 1) * .35)),
 heart=lambda x, y: (_h(abs(x) - 2.8, y + 2) < 3.6) or (y > -2 and abs(x) + y < 6.2), gem=lambda x, y: abs(x) + abs(y) * .75 < 6.2, gear=lambda x, y: 1.8 < _h(x, y) < 4.8 or (4 < _h(x, y) < 7 and math.cos(math.atan2(y, x) * 8) > .2),
 skull=lambda x, y: (_h(x, y + 1.6) < 5.2 or (abs(x) < 3 and 1 < y < 6 and int(x + 9) % 2)) and not (_h(abs(x) - 2.2, y + 1) < 1.5), feather=lambda x, y: abs(x + y) < 3.6 - abs(x - y - 2) * .22 or (abs(x + y) < .9 and x - y < 0 and x > -7),
 scroll=lambda x, y: (abs(x) < 4.6 and abs(y) < 5) or (abs(x) < 6.4 and 4 < abs(y) < 6.6), fang=lambda x, y: _h(x + 5, y + 5) > 7 and _h(x + 1, y + 1) < 7 and x + y > -3.5, horn=lambda x, y: 5 < _h(x - 5, y + 5) < 10 - (y + 7) * .22 and x < 6 and y > -7, shell=lambda x, y: _h(x, y - 1) < 6.2 and y < 5 and (math.cos(math.atan2(y - 6, x) * 14) > -.55 or y > 3))
def icons(art, item, P, A, J, ramp, auto, outline, Image):
    def ring(m, g):
        def f(x, y):
            d = _h(x, y - 1.8)
            if _h(x, y + 4.2) < 2.6: return ramp(g)[4 if x + y < -4.4 else 3 if x < .5 else 2]
            return True if 3.2 < d < 5.3 else None
        return f
    def amulet(m, g):
        def f(x, y):
            if _h(x, y - 3.2) < 3.3: return ramp(g)[4 if x + y < 2 else 3 if x < 1 else 2] if _h(x, y - 3.2) < 2.2 else True
            return True if y < 1 and 5 < _h(x, y + 3) < 6.2 else None
        return f
    def belt(m, g):
        def f(x, y):
            if abs(x) < 2.8 and abs(y) < 3.4: return ramp(g)[4 if x + y < 0 else 2] if abs(x) < 1.6 and abs(y) < 2 else True
            return ramp('5a3a24')[2 if abs(y) < 1.4 else 1] if abs(x) < 7.4 and abs(y - abs(x) * .12) < 2.4 else None
        return f
    kind = dict(ring=ring, amulet=amulet, belt=belt)
    for j in JEWELS: item(j[0], auto(j[0], kind[j[1]](j[3], j[4]), ramp(j[3])), j[6], j[7])
    return SHAPES
