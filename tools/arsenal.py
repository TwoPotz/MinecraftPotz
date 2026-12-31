"""Arsenal de la expansion: esencias, armaduras, varitas, armas de jefe y reliquias griegas. Va a potz/arsenal.json para Java."""
# esencia (y set): id, nivel, forma, color, gema, esencia es/en, armadura es/en, bono es/en, adorno del yelmo, criaturas que la sueltan
SETS = [
 ('wax', 0, 'candle', 'e8dcb0', 'ff9030', 'Cera Bendita', 'Blessed Wax', 'de Cera', 'Waxen', 'Set: visión nocturna y tus golpes prenden fuego', 'Set: night vision and your blows ignite', 'flame', 'lantern_moth candle_monk pumpkin_imp scarecrow'),
 ('amber', 1, 'drop', 'd8901c', 'ffe070', 'Gota de Ámbar', 'Amber Drop', 'de Ámbar', 'Amber', 'Set: inmune al veneno y regeneración por debajo de media vida', 'Set: poison immunity and regeneration below half health', 'antennae', 'amber_wasp myconid snapper_plant dryad'),
 ('gear', 1, 'gear', 'b08038', '70e0d0', 'Engranaje Eterno', 'Eternal Gear', 'de Relojería', 'Clockwork', 'Set: prisa II y las habilidades recargan un 30% antes', 'Set: haste II and abilities recharge 30% faster', 'tophat', 'tin_soldier marionette jester cannon_crab'),
 ('ink', 1, 'drop', '20202c', '7080ff', 'Tinta Viva', 'Living Ink', 'de Tinta', 'Ink', 'Set: invisible al agacharte', 'Set: invisible while sneaking', 'hood', 'ink_ghoul giant_leech plague_medic drowned_sailor'),
 ('bronze', 1, 'disc', 'b87830', 'd03030', 'Bronce Heroico', 'Heroic Bronze', 'de Hoplita', 'Hoplite', 'Set: 35% menos daño de frente', 'Set: 35% less damage from the front', 'crest', 'hoplite spartoi satyr petrified gladiator centaur stymphalian'),
 ('coral', 2, 'coral', 'f07090', '60f0e0', 'Coral de Tormenta', 'Storm Coral', 'de Coral', 'Coral', 'Set: respiras bajo el agua, nadas como un delfín y devuelves daño', 'Set: water breathing, dolphin swimming and thorns', 'branches', 'deep_diver storm_jelly siren'),
 ('jade', 2, 'gem', '2a9a62', 'f0e070', 'Jade Ancestral', 'Ancestral Jade', 'de Jade', 'Jade', 'Set: resistencia I, +6 de dureza e inamovible', 'Set: resistance I, +6 toughness and immovable', 'mask', 'jade_guardian sand_worm ronin'),
 ('porcelain', 2, 'shardp', 'f0e8e6', '4070d0', 'Esquirla de Porcelana', 'Porcelain Shard', 'de Porcelana', 'Porcelain', 'Set: 20% de probabilidad de esquivar cualquier golpe', 'Set: 20% chance to dodge any blow', 'bow', 'porcelain_doll glass_knight chest_mimic geode_beetle'),
 ('plume', 2, 'feather', '3a7ab0', 'ffd060', 'Pluma del Vendaval', 'Gale Plume', 'del Vendaval', 'Gale', 'Set: velocidad, gran salto y sin daño de caída', 'Set: speed, high jump and no fall damage', 'wings', 'plumed_raptor ice_mammoth yeti gargoyle'),
 ('stardust', 2, 'star', '283070', 'fff0a0', 'Polvo de Estrella', 'Stardust', 'Estelar', 'Astral', 'Set de mago: +35% de daño con habilidades', 'Mage set: +35% ability damage', 'wizard', 'star_acolyte gate_sentry paradox'),
 ('crimson', 3, 'drop', '90102a', 'ffb0a0', 'Sangre Cristalizada', 'Crystal Blood', 'Carmesí', 'Crimson', 'Set: 12% de robo de vida y +30% de daño con poca vida', 'Set: 12% lifesteal and +30% damage at low health', 'horns', 'blood_bat crimson_mage headsman empusa'),
 ('sun', 4, 'sun', 'f0a020', 'fffbd0', 'Piedra Solar', 'Sunstone', 'Solar', 'Solar', 'Set: inmune al fuego y abrasas a quien se acerque', 'Set: fire immunity and you scorch whoever comes near', 'halo', 'fire_djinn lava_serpent basalt_giant gilded_brute sun_fragment'),
 ('echo', 4, 'echo', '0c3a48', '40ffff', 'Eco Cristalizado', 'Crystallized Echo', 'del Eco', 'Echo', 'Set: +6 corazones y al recibir daño liberas una onda sónica', 'Set: +6 hearts and taking damage releases a sonic pulse', 'antlers', 'sculk_howler warped_stalker faceless bone_wyvern chess_pawn chess_knight architect_drone'),
 # sets de cazador de jefes: etapa avanzada, sin varita; su esencia cae ADEMÁS de la habitual y la sueltan también los jefes de rango 6 o más
 ('sentry', 3, 'eye', '4a5a6e', 'ffb830', 'Ojo Insomne', 'Sleepless Eye', 'del Vigía', 'Sentinel', 'Set: 40% menos daño de jefes. Las criaturas cercanas brillan, y sus ataques con aviso y proyectiles te hacen otro 40% menos', 'Set: 40% less boss damage. Nearby creatures glow, and their telegraphed attacks and projectiles deal a further 40% less', 'watcher', 'gate_sentry warped_stalker paradox'),
 ('medic', 3, 'cross', 'e4e8dc', '30c870', 'Savia Curativa', 'Healing Sap', 'del Sanador', 'Healer', 'Set: 40% menos daño de jefes. Cerca de uno curas 1 corazón por segundo a tu grupo, 2 a los malheridos, y quitas veneno y marchitamiento', 'Set: 40% less boss damage. Near one you heal your party 1 heart per second, 2 for the badly hurt, and cure poison and wither', 'laurel', 'crimson_mage blood_bat sun_fragment'),
 ('duelist', 3, 'blade', 'b8bccc', 'd02850', 'Temple de Duelo', "Duel's Temper", 'del Duelista', 'Duelist', 'Set: 40% menos daño de jefes. Agáchate justo antes de un golpe para esquivarlo y ganar 8 s de velocidad y +50% de daño', 'Set: 40% less boss damage. Crouch right before a blow to dodge it and gain 8 s of speed and +50% damage', 'fencer', 'gilded_brute fire_djinn chess_knight'),
 ('bulwark', 4, 'plate', '4c4e5a', 'ff7a30', 'Placa Inquebrantable', 'Unbreakable Plate', 'del Baluarte', 'Bulwark', 'Set: 50% menos daño de jefes, +5 corazones y nada te empuja. Cada 60 s sobrevives a un golpe mortal', 'Set: 50% less boss damage, +5 hearts and nothing pushes you. Every 60 s you survive a deadly blow', 'tower', 'basalt_giant lava_serpent architect_drone'),
 ('hunter', 4, 'fang', '34402e', 'd0ff50', 'Colmillo de Cazador', "Hunter's Fang", 'del Cazajefes', 'Bosshunter', 'Set: 50% menos daño de jefes. Junto a uno pegas un 20% más, y otro 2% por segundo de pelea hasta el 60%', 'Set: 50% less boss damage. Near one you deal 20% more damage, plus 2% per second of fighting up to 60%', 'trophy', 'bone_wyvern sculk_howler faceless')]
HUNT = [s for s in SETS if s[0] in ('sentry', 'medic', 'duelist', 'bulwark', 'hunter')]
# id, forma, nivel, hoja, mango, gema, dano, velocidad, enfriamiento (s), es, en, habilidad es, habilidad en, origen (esencia | jefe)
def _w(s): return [tuple(p.strip() for p in l.split('|')) for l in s.strip().splitlines()]
ARMS = _w("""
ember_wand|wand|0|e8dcb0|5a3a24|ff7a18|0|-2|1.6|Varita de Ascuas|Ember Wand|Bola de Fuego: estalla al impactar|Fireball: explodes on impact|wax
honey_wand|wand|1|d8901c|5a3410|ffe070|0|-2|3|Varita de Miel|Honey Wand|Enjambre Pegajoso: siete gotas que clavan al suelo|Sticky Swarm: seven globs that glue foes down|amber
gear_wand|wand|1|b08038|3a3a44|70e0d0|0|-2|2.5|Varita Mecánica|Clockwork Wand|Engranajes: tres ruedas que rebotan en las paredes|Gears: three wheels that bounce off walls|gear
ink_wand|quill|1|20202c|e8e0d0|7080ff|0|-2|6|Pluma de Tinta|Ink Quill|Borrón: ciega en cono y te vuelve invisible|Blot: blinds in a cone and turns you invisible|ink
caduceus|caduceus|1|b87830|6a4a20|60ff90|0|-2.2|14|Caduceo de Hermes|Hermes' Caduceus|Alivio: cura a tu grupo y da velocidad|Relief: heals your party and grants speed|bronze
tide_wand|wand|2|f07090|205a70|60f0e0|0|-2|5|Varita de Marea|Tide Wand|Maremoto: un muro de agua arrastra todo por delante|Tidal Wave: a wall of water sweeps all ahead|coral
jade_wand|wand|2|2a9a62|c0a040|f0e070|0|-2|7|Vara de Jade|Jade Rod|Mirada del Ídolo: rayo continuo que sigue tu vista|Idol's Gaze: a continuous beam that follows your eyes|jade
porcelain_wand|wand|2|f0e8e6|4070d0|ffb0d0|0|-2|4|Varita de Porcelana|Porcelain Wand|Nana Rota: nueve notas que rebotan|Broken Lullaby: nine bouncing notes|porcelain
gale_wand|fan|2|3a7ab0|e0c060|ffffff|0|-2|7|Abanico del Vendaval|Gale Fan|Tornado: avanza y levanta todo a su paso|Tornado: advances lifting everything in its path|plume
star_wand|wand|2|283070|d0d0e0|fff0a0|0|-2|4|Varita Estelar|Star Wand|Constelación: siete estrellas que persiguen|Constellation: seven homing stars|stardust
blood_wand|wand|3|90102a|2a1018|ffb0a0|0|-2|5|Vara de Sangre|Blood Rod|Pacto: pagas 2 corazones y lanzas nueve lanzas que te curan|Pact: pay 2 hearts to hurl nine lances that heal you|crimson
sun_wand|staff|4|f0a020|6a2a10|fffbd0|1|-2.4|12|Cetro Solar|Sun Scepter|Ocaso: un sol cae donde miras|Sunset: a sun falls where you look|sun
sonic_wand|fork|4|0c3a48|203038|40ffff|1|-2.2|6|Diapasón Sónico|Sonic Fork|Estampido: atraviesa muros y criaturas|Boom: pierces walls and creatures|echo
moth_lantern|lantern|0|8a6a40|4a3424|ffd060|1|-2|6|Farol de las Polillas|Moth Lantern|Polillas de Luz: seis te rodean y se lanzan solas|Light Moths: six circle you and strike by themselves|moth_abbot
rusted_anchor|anchor|0|5a7078|3a4a50|70e0c0|7|-3.2|7|Ancla Oxidada|Rusted Anchor|Levar Anclas: trae a todos los de delante a tus pies|Weigh Anchor: drags all ahead to your feet|drowned_admiral
spore_staff|mushroom|0|c04040|e8dcc0|ffe0c0|1|-2.6|8|Báculo Micelial|Mycelial Staff|Nube de Esporas: envenena la zona durante 6 s|Spore Cloud: poisons an area for 6 s|spore_king
clock_hand|spear|1|d8a850|3a3028|70e0d0|3.5|-2.5|12|Aguja del Reloj|Clock Hand|Rebobinar: vuelves a donde estabas hace 4 s con la vida de entonces|Rewind: return to where you were 4 s ago with that health|clockmaker
harvest_sickle|scythe|1|d87820|5a3a1c|ffe060|5.5|-2.8|6|Hoz de la Cosecha|Harvest Sickle|Siega: la hoja vuela y regresa|Reap: the blade flies out and returns|harvest_king
stinger|rapier|1|f0c040|2a1c0c|ff5030|2|-1.8|5|Aguijón de la Emperatriz|Empress's Stinger|Mil Picaduras: tres estocadas en carrera|Thousand Stings: three dashing thrusts|honey_empress
puppet_cross|cross|1|c09060|5a1a2a|ff5070|1|-2.2|8|Cruceta del Titiritero|Puppeteer's Cross|Hilos: ata hasta seis enemigos y los hace chocar|Strings: ties up to six foes and slams them together|puppeteer
eel_whip|whip|1|207080|102028|a0ff60|2.5|-2.2|5|Látigo Anguila|Eel Whip|Descarga: relámpago que salta entre siete cuerpos|Discharge: lightning that leaps through seven bodies|eel_queen
worm_tooth|great|2|e0c890|7a4030|ff5030|7.5|-3|10|Colmillo del Gusano|Worm Tooth|Devorar Tierra: te hundes ileso y emerges en erupción|Devour Earth: you sink unharmed and erupt|dune_worm
astrolabe|orb|2|c0a050|283070|90a0ff|1|-2.2|14|Astrolabio|Astrolabe|Órbita: cinco planetas giran a tu alrededor 8 s|Orbit: five planets circle you for 8 s|astronomer
mirror_blade|sword|2|d0f4fc|7090a8|ffffff|4.5|-2.4|11|Hoja del Reflejo|Mirror Blade|Espejo: devuelve proyectiles y golpes durante 4 s|Mirror: returns projectiles and blows for 4 s|mirror_twin
blank_book|tome|2|4a6a90|e8e4d8|b0d0ff|1|-2.2|4|El Libro en Blanco|The Blank Book|Página al Azar: uno de seis conjuros|Random Page: one of six spells|frozen_librarian
mammoth_maul|hammer|3|e8dcc0|5a4636|a0f0ff|9.5|-3.3|10|Maza de Colmillo|Tusk Maul|Estampida: cargas arrasando y congelando|Stampede: you charge, trampling and freezing|ancient_mammoth
idol_mask|mask|3|2a9a62|e8c840|50ff90|2|-2.4|9|Máscara del Ídolo|Idol's Mask|Ojos Abiertos: dos rayos que petrifican|Open Eyes: two petrifying beams|jade_idol
quetzal_spear|spear|3|20a088|d0a030|ff5040|5|-2.4|8|Lanza Quetzal|Quetzal Spear|Picado: subes al cielo y caes donde miras|Dive: soar up and crash where you look|plumed_serpent
thousand_edges|katana|3|e8e8f0|a02020|ff80a0|5|-2.1|9|Mil Filos|Thousand Edges|Iai: cortas a seis enemigos en un parpadeo|Iai: cut six foes in a blink|oni_general
angler_rod|rod|4|1a3038|0c1820|70ffff|2|-2.4|11|Caña del Abismo|Abyss Rod|Señuelo: atrae a todos a la luz y la luz muerde|Lure: draws all to the light, and the light bites|lantern_angler
coral_trident|trident|4|f07090|2a6070|50e0d0|6|-2.5|7|Tridente del Arrecife|Reef Trident|Arrecife: columnas de coral en abanico|Reef: a fan of coral pillars|coral_matriarch
geode_axe|axe|4|7a50b0|38303c|ffb0ff|8|-2.9|8|Hacha Geoda|Geode Axe|Siembra: diez cristales que estallan al pisarlos|Sow: ten crystals that burst when stepped on|geode_dragon
last_verdict|axe|4|a8b0b8|2a2020|ff3030|10|-3.1|9|Última Sentencia|Last Verdict|Ejecución: triple daño a quien tenga menos de un tercio de vida|Execution: triple damage below a third of health|headless_executioner
miasma_censer|lantern|2|4a5040|20241c|a0f040|1|-2.2|9|Incensario de Miasma|Miasma Censer|Contagio: una plaga que salta de cuerpo en cuerpo|Contagion: a plague that leaps from body to body|plague_doctor
champion_gladius|sword|2|d8b060|802020|ff4040|5|-2.2|16|Gladius Invicto|Undefeated Gladius|Ovación: fuerza II, velocidad y resistencia 8 s, y un golpe de arena|Ovation: strength II, speed and resistance 8 s, plus an arena slam|gladiator_champion
whale_horn|horn|2|d0dcec|5a7ab0|90c8ff|1|-2.4|11|Cuerno de Ballena|Whale Horn|Canto Celeste: lanza por los aires a todos en 12 bloques|Sky Song: launches everyone within 12 blocks|sky_whale
dancer_fan|fan|2|ffd0e0|f0e8e8|e06090|3|-1.8|10|Abanico de la Bailarina|Dancer's Fan|Pirueta: 4 s girando, nada te toca de frente|Pirouette: 4 s spinning blades around you|porcelain_dancer
dragon_skull|skullstaff|3|d0c8a8|4a4030|60ff90|2|-2.6|9|Cráneo del Dragón|Dragon Skull|Aliento: chorro de fuego verde mientras apuntas|Breath: a jet of green fire where you aim|bone_dragon
crimson_baton|wand|3|f0e0d8|700818|ff4060|1|-2|8|Batuta Carmesí|Crimson Baton|Crescendo: cinco telones de sangre barren el frente|Crescendo: five blood curtains sweep ahead|crimson_diva
warped_shears|shears|3|20a098|5a2a50|ff9a40|3|-1.7|7|Tijeras del Jardinero|Gardener's Shears|Poda: raíces clavan a todos y los cortan tres veces|Prune: roots pin all foes and cut three times|warped_gardener
organ_pipe|hammer|3|4a4a54|2a2a30|ff9050|9|-3.2|9|Tubo del Órgano|Organ Pipe|Acorde: tres anillos de lava cada vez mayores|Chord: three ever larger rings of lava|basalt_organist
count_rapier|rapier|3|d8dce4|1a1018|ff2040|4|-1.7|6|Estoque del Conde|The Count's Rapier|Beso de Sangre: atraviesas a tu presa y bebes|Blood Kiss: dash through your prey and drink|vampire_count
midas_hand|gauntlet|3|f0c838|703010|fff0a0|6|-2.6|8|Mano de Midas|Hand of Midas|Usura: cincuenta monedas como metralla|Usury: fifty coins as shrapnel|gilded_tyrant
train_whistle|horn|3|3a3a42|6a2a18|ff7030|2|-2.4|13|Silbato del Maquinista|Conductor's Whistle|Expreso: un tren fantasma cruza 34 bloques|Express: a ghost train crosses 34 blocks|ash_conductor
threshold_key|key|3|304080|1a1030|70a0ff|7|-2.8|9|Llave del Umbral|Threshold Key|Puertas: cinco portales disparan a donde miras|Doors: five portals fire where you look|gate_titan
nebula_orb|orb|4|302070|604090|ff90f0|2|-2.2|13|Orbe Nebular|Nebula Orb|Supernova: treinta estrellas caen en 14 bloques|Supernova: thirty stars rain over 14 blocks|nebula_manta
compass_blade|compass|4|e0e4f0|3040a0|6080ff|6|-2.4|8|Compás del Geómetra|Geometer's Compass|Teselado: el suelo estalla en cuadrícula|Tessellation: the floor bursts in a grid|geometer
faceless_mask|mask|4|e8e0ec|503060|e0b0ff|2|-2.4|12|Máscara sin Rostro|Faceless Mask|Olvido: durante 5 s nadie recuerda que existes|Oblivion: for 5 s no one remembers you exist|faceless_queen
queen_scepter|staff|4|f4f4f4|18181c|d0b050|3|-2.5|8|Cetro de la Reina|Queen's Scepter|Dama: ocho rayos en todas las direcciones|Queen: eight beams in every direction|black_king
echo_drum|drum|4|0c4050|1c2428|40ffff|5|-3|10|Tambor del Eco|Echo Drum|Latido: cuatro pulsos que atraviesan armaduras|Heartbeat: four armor-piercing pulses|echo_heart
stolen_second|dagger|4|ffe0a0|4a4060|ffffff|4|-1.5|16|El Segundo Robado|The Stolen Second|Alto: el tiempo se detiene 4 s para todos menos para ti|Halt: time stops for 4 s for everyone but you|chronophage
dead_sun_lance|spear|4|ffb020|401808|fff8c0|7|-2.5|11|Lanza del Sol Muerto|Dead Sun Lance|Mediodía: rayo solar continuo de 28 bloques|Noon: a continuous 28-block solar beam|dead_sun
architect_quill|quill|4|f4f8ff|2050d0|60a0ff|9|-2.2|10|Pluma del Arquitecto|The Architect's Quill|Plano Maestro: cuadrícula, columnas y jaula a la vez|Master Plan: grid, pillars and cage at once|architect
labrys|axe|1|c08838|5a3420|ff6030|7|-3|8|Labrys del Minotauro|Minotaur's Labrys|Embestida: carga en línea recta y corneas|Gore: charge in a straight line|minotaur
gorgon_head|mask|2|5a9a50|3a5a30|ffe040|1|-2.4|14|Cabeza de Medusa|Head of Medusa|Petrificar: convierte en piedra a quien tengas delante|Petrify: turns those before you to stone|medusa
hydra_fangs|claw|2|d8e0b0|2a5a4a|90ff50|3|-1.6|6|Colmillos de Hidra|Hydra Fangs|Nueve Mordiscos: ráfaga venenosa|Nine Bites: a venomous flurry|hydra
cyclops_club|club|1|8a6038|5a3a20|f0f0e0|8.5|-3.3|7|Garrote de Polifemo|Polyphemus' Club|Peñasco: lanza una roca enorme|Boulder: hurls a huge rock|cyclops
delphic_tripod|staff|1|c8a850|6a7a3a|d080ff|1|-2.5|9|Trípode de Delfos|Delphic Tripod|Profecía: siete golpes caen donde el enemigo va a estar|Prophecy: seven blows land where the foe will be|python
charon_oar|oar|2|4a4438|20242c|60ffc0|6|-2.9|8|Remo de Caronte|Charon's Oar|Travesía: una corriente de almas arrastra y drena|Crossing: a current of souls drags and drains|charon
icarus_wings|wingfeather|2|f0e0b8|c08030|ff9020|3|-1.9|9|Plumas de Ícaro|Icarus' Feathers|Alzar el Vuelo: te elevas y planeas dejando fuego|Take Flight: soar and glide, trailing fire|icarus
siren_lyre|lyre|2|e8c860|3a8aa0|ffb0d0|1|-2.2|10|Lira de la Sirena|Siren's Lyre|Canto: los enemigos caminan hacia ti sin defenderse|Song: foes walk to you defenceless|parthenope
pandora_box|box|3|d0a040|703060|d070ff|1|-2.2|7|Caja de Pandora|Pandora's Box|Calamidad: nunca sabes qué va a salir|Calamity: you never know what comes out|pandora
zeus_bolt|bolt|4|fff080|e0e0f0|80d0ff|6|-2.4|7|Rayo de Zeus|Bolt of Zeus|Fulgor: siete relámpagos en cadena|Fulgor: seven chained thunderbolts|zeus_echo
cerberus_chain|whip|3|503030|281818|ff5030|4|-2.3|8|Cadena de Cerbero|Cerberus' Chain|Tres Cabezas: fuego, alma y vacío en abanico|Three Heads: fire, soul and void in a fan|cerberus
nemean_claws|claw|1|f0d890|a06828|fff8d0|3|-1.5|8|Garras de Nemea|Nemean Claws|Piel Impenetrable: absorbes daño y rasgas alrededor|Impenetrable Hide: absorb damage and rend around|nemean_lion
talos_hammer|hammer|3|c88040|6a3a18|ff9040|10|-3.3|10|Martillo de Talos|Hammer of Talos|Bronce Fundido: onda sísmica y charcos de metal|Molten Bronze: shockwave and pools of metal|talos
arachne_spindle|spindle|1|e0d8e8|4a3050|ff70a0|1|-2|6|Huso de Aracne|Arachne's Spindle|Tapiz: una red que atrapa y desgarra|Tapestry: a web that traps and tears|arachne
odysseus_bow|bow|2|b08850|4a4a6a|d0b060|2|-2.2|5|Arco de Odiseo|Bow of Odysseus|Doce Anillos: una flecha lo atraviesa todo|Twelve Rings: one arrow pierces everything|odysseus_shade
atlas_globe|orb|3|80a0c8|8a8a98|80c0ff|4|-2.8|12|Globo de Atlas|Globe of Atlas|Peso del Cielo: eleva a todos y los aplasta|Weight of the Sky: lifts all and crushes them|atlas
chiron_bow|bow|1|6a9048|7a5030|90ff80|2|-2|4|Arco de Quirón|Bow of Chiron|Lección: nueve flechas en abanico|Lesson: nine arrows in a fan|chiron
chimera_staff|skullstaff|3|d08040|6a3a20|60e040|2|-2.6|9|Báculo de la Quimera|Chimera Staff|Tres Naturalezas: fuego, veneno y embestida|Three Natures: fire, venom and charge|chimera
sphinx_tablet|tome|2|d8c080|a07840|4060c0|1|-2.2|18|Tablilla de la Esfinge|Sphinx's Tablet|Acertijo: tres bendiciones al azar|Riddle: three random blessings|sphinx
scylla_trident|trident|3|2a6a8a|d0b060|60ffd0|6|-2.5|9|Tridente de Poseidón|Poseidon's Trident|Seis Bocas: remolino que devora y maremoto|Six Mouths: a devouring whirlpool and a tidal wave|scylla
sentinel_pike|pike|3|c8ccd4|6a4a2c|ff9030|5|-2.6|8|Pica del Centinela|Sentinel's Pike|Guardia: 3 s con un 40 % menos de daño; quien se te eche encima se ensarta|Guard: 3 s taking 40% less damage; whoever rushes you is impaled|forge_wax
shackle_chains|chains|3|5a5c70|20202c|7080ff|6|-2.4|10|Grilletes del Carcelero|Jailer's Shackles|Presidio: ata al suelo hasta a seis; los esbirros no se mueven en 5 s|Lockdown: chains up to six to the floor; minions cannot move for 5 s|forge_ink
posture_maul|breaker|4|a08050|3a3a44|70e0d0|11|-3.2|9|Mazo Rompeguardias|Guardbreaker Maul|Quebranto: un mazazo que destroza la postura de los jefes|Sunder: a blow that shatters a boss's posture|forge_gear
aegis_blade|aegis|4|c89040|802020|ffe0a0|7|-2.4|7|Hoja Égida|Aegis Blade|Contragolpe: si te golpean en el primer segundo, lo anulas todo, ruina incluida, y devuelves un tajo triple|Riposte: get hit within the first second and you negate it all, ruin included, and strike back threefold|forge_bronze
hunter_kris|kris|3|e0b040|4a2a10|ff5030|4|-1.6|8|Kris del Rastreador|Tracker's Kris|Marca: a los 3 s detona con parte del daño que la presa haya sufrido|Mark: after 3 s it detonates with a share of the damage the prey has taken|forge_amber
tide_standard|banner|3|f07090|7a5a3a|60f0e0|1|-2.4|20|Estandarte de la Marea|Tide Standard|Plantar Estandarte: 8 s en los que tu grupo se cura y sufre un 35 % menos de daño|Plant Standard: for 8 s your party heals and takes 35% less damage|forge_coral
bastion_rod|bastion|4|2a9a62|c0a040|f0f0a0|1|-2.4|20|Vara del Bastión|Bastion Rod|Barrera: cúpula de 6 s que borra proyectiles y quita al grupo un 65 % de todo daño|Barrier: a 6 s dome that erases projectiles and cuts all damage to your party by 65%|forge_jade
flaw_arbalest|arbalest|3|f0e8e6|4a5a80|4070d0|2|-2.4|6|Arbalesta del Defecto|Flaw Arbalest|Punto Débil: un virote pesado; en la cabeza pega el doble y quiebra la postura|Weak Point: a heavy bolt; headshots deal double and break posture|forge_porcelain
hourglass_orb|hourglass|4|8090d8|283070|fff0a0|1|-2.4|14|Orbe del Reloj de Arena|Hourglass Orb|Arena Lenta: 6 s en los que proyectiles y enemigos cercanos van a cámara lenta|Slow Sand: for 6 s nearby projectiles and foes move in slow motion|forge_stardust
reaper_moon|warscythe|3|b01838|2a1018|ffb0a0|8|-2.8|8|Luna Segadora|Reaper Moon|Última Luna: cuanta menos vida le quede a la presa, más hondo corta|Last Moon: the less life the prey has left, the deeper it cuts|forge_crimson
solar_flail|flail|4|f0a020|6a2a10|fffbd0|10|-2.9|10|Mangual del Mediodía|Noonday Flail|Tres Soles: dos vueltas abrasadoras y un mazazo que rompe la postura|Three Suns: two scorching swings and a slam that breaks posture|forge_sun
resonant_gong|gong|4|1a6070|203038|40ffff|8|-2.8|14|Gong Resonante|Resonant Gong|Resonancia: 3 s absorbiendo el 80 % de cada golpe, y luego los devuelve en una onda|Resonance: 3 s soaking up 80% of every blow, then returns them in a wave|forge_echo""")
KEYS = 'id kind tier blade hilt gem dmg speed cd es en aes aen src'.split()
ARMS = [dict(zip(KEYS, a)) for a in ARMS]
for a in ARMS: a['tier'] = int(a['tier'])
# matajefes: las que se forjan con esencias llevan daño extra contra jefes (Arcana.slayer)
for a in ARMS:
    if a['src'].startswith('forge_'): q = {3: 60, 4: 100}[a['tier']]; a['aes'] += f'. +{q} % de daño a jefes'; a['aen'] += f'. +{q}% boss damage'
SRC = {s[0] for s in SETS} | {'forge_' + s[0] for s in SETS}  # forge_x: arma matajefes de cada esencia, de etapa avanzada, que se fabrica
NEWBOLTS = [('star', 'ffe890', 'star'), ('feather', 'd8c8a0', 'shard'), ('blood', 'ff3050', 'shard'), ('honey', 'ffb020', 'orb'), ('ink', '2a2a50', 'orb'), ('note', 'ff90d0', 'note'), ('spore', 'e07070', 'orb'), ('sun', 'ffc030', 'sun'), ('rock', '8a8078', 'rock'), ('coin', 'ffd840', 'coin'), ('wind', 'd0f0f0', 'ring'), ('gear', 'c89040', 'gear')]
# varitas, báculos, arcos y reliquias de conjuro: pegan despacio, pero su golpe base (el que usa la habilidad) está a la altura de su nivel
FOCUS = {a['id'] for a in ARMS if float(a['dmg']) <= 2 and a['id'] != 'stinger'} | {'queen_scepter'}; FOCUS_DMG = [4.5, 6.5, 8.5, 10.5, 12.5]
def _hit(a): return (FOCUS_DMG[a['tier']], -3.0) if a['id'] in FOCUS else (float(a['dmg']), float(a['speed']))
def table(): return dict(sets=[dict(id=s[0], tier=s[1]) for s in SETS], arms=[dict(id=a['id'], tier=a['tier'], dmg=_hit(a)[0], speed=_hit(a)[1], cooldown=float(a['cd']), src=a['src']) for a in ARMS])
if __name__ == '__main__':
    from ruins import RUINS, MYTHS, C; B = [r['boss'] for r in RUINS + MYTHS]; have = [a['src'] for a in ARMS]
    print(len(ARMS), 'jefes sin arma', set(B) - set(have), 'raros', set(have) - set(B) - SRC, 'criaturas sin esencia', {c[0] for c in C} - {m for s in SETS for m in s[12].split()}, 'repetidas', [m for m in {m for s in SETS for m in s[12].split()} if sum(m in s[12].split() for s in SETS if s not in HUNT) > 1])
