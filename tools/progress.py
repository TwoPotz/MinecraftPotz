"""Recursos de los sistemas de progreso: iconos, bloques, recetas, dimensión de la Torre, campamento y textos. Lo llama generate.py."""
import math
from PIL import Image
import systems as S, item_art as art
from modelkit import ramp, mix
TX = {}  # clave: (es, en)
def tx(block):
    for l in block.strip().split('\n'):
        if l.strip(): k, e, n = l.split('|'); TX[k] = (e, n)
# ---------------------------------------------------------------- textos
tx('''
potz.level.tip|Nivel de forja %s/10|Forge level %s/10
potz.slot.ring|Anillo|Ring
potz.slot.amulet|Amuleto|Amulet
potz.slot.belt|Cinturón|Belt
potz.slot.relic|Reliquia|Relic
potz.slot.saddle|Silla|Saddle
potz.slot.barding|Barda|Barding
potz.slot.collar|Collar|Collar
potz.trinket.worn|Equipado: %s|Equipped: %s
potz.ui.hub|Refugio del cazador|Hunter's Lodge
potz.lodge.talents|Talentos|Talents
potz.lodge.gear|Equipo|Gear
potz.lodge.path|Tu camino|Your Path
potz.lodge.jobs|Encargos|Contracts
potz.lodge.talents.what|Gasta puntos en constelaciones para ser más fuerte para siempre|Spend points on constellations to grow stronger for good
potz.lodge.gear.what|Ponte anillos, amuleto, cinturón y reliquias, y mira cuánto te dan|Wear rings, an amulet, a belt and relics, and see what they give you
potz.lodge.path.what|Tu siguiente ruina, la Torre y la forja: qué hacer ahora|Your next ruin, the Tower and the forge: what to do now
potz.lodge.jobs.what|Tres trabajos nuevos cada día a cambio de marcas y materiales|Three new jobs every day for marks and materials
potz.lodge.pick|Elige un camino|Choose a path
potz.lodge.free|Puntos por gastar: %s|Points to spend: %s
potz.lodge.nofree|Sin puntos por gastar|No points to spend
potz.lodge.worn|%s de 6 joyas puestas|%s of 6 jewels worn
potz.lodge.won|%s de %s ruinas vencidas|%s of %s ruins beaten
potz.lodge.ready|¡Para cobrar: %s!|Ready to claim: %s
potz.lodge.alldone|Todo cobrado por hoy|All claimed for today
potz.lodge.left|Quedan %s por hacer|%s left to do
potz.lodge.keys.home|WASD o clic: elegir · ESC: salir|WASD or click: choose · ESC: leave
potz.lodge.keys.talents|A y D: otra constelación · ESC: volver|A and D: other constellation · ESC: back
potz.lodge.keys.back|ESC: volver · K: cerrar|ESC: back · K: close
potz.lodge.warrior.what|Pega más fuerte, más rápido y más a los jefes|Hit harder, faster and harder on bosses
potz.lodge.mage.what|Habilidades más fuertes y más seguidas|Stronger and more frequent abilities
potz.lodge.guardian.what|Aguanta más golpes y refuerza a tu mascota|Take more hits and empower your pet
potz.lodge.level|Nivel %s de %s|Level %s of %s
potz.lodge.gives|Te da: %s|Gives you: %s
potz.lodge.now|Tienes: %s|You have: %s
potz.lodge.nownext|Ahora: %s   →   Siguiente: %s|Now: %s   →   Next: %s
potz.lodge.locked|Cerrado: gasta %s puntos más en %s|Locked: spend %s more points in %s
potz.lodge.learn|Clic para aprender por 1 punto|Click to learn for 1 point
potz.lodge.point|Señala una estrella para ver qué da|Point at a star to see what it gives
potz.lodge.forget|Olvidar todo|Forget all
potz.lodge.sure|¿Seguro? 10 marcas|Sure? 10 marks
potz.lodge.gear.how|Las joyas funcionan puestas aquí y no se pierden al morir|Jewels work while worn here and are kept on death
potz.lodge.gear.hint|Señala una joya para ver qué hace|Point at a jewel to see what it does
potz.lodge.bag|Tu bolsa|Your Bag
potz.lodge.nobag|No llevas joyas encima. Se fabrican o las sueltan los jefes|You carry no jewels. Craft them or get them from bosses
potz.lodge.wear|Clic para ponértela|Click to wear it
potz.lodge.empty|Hueco libre: pulsa una joya de tu bolsa|Free slot: click a jewel in your bag
potz.lodge.stats|Bonificaciones|Bonuses
potz.lodge.dawn|Cóbralos antes del amanecer, en %s min: luego cambian|Claim them before dawn, in %s min: then they change
potz.lodge.claim|¡Cobrar!|Claim!
potz.lodge.keys.jobs|W y S o clic: otro encargo · ESC: volver|W and S or click: other contract · ESC: back
potz.lodge.what|Qué hacer:|What to do:
potz.lodge.where|Dónde:|Where:
potz.lodge.howto|Cómo:|How:
potz.lodge.note|Ojo:|Note:
potz.lodge.pays|Te pagan:|You get:
potz.lodge.going|Llevas %s de %s|%s of %s done
potz.lodge.guide|Más en la guía|More in the guide
potz.lodge.job.hunt|Caza|Hunt
potz.lodge.job.any|Limpieza de criaturas|Creature Cleanup
potz.lodge.job.boss|Vencer a un jefe|Defeat a Boss
potz.lodge.job.horde|Resistir una horda|Withstand a Horde
potz.lodge.job.spawner|Romper generadores|Break Spawners
potz.lodge.job.forge|Mejorar en la forja|Upgrade at the Forge
potz.lodge.job.tower|Subir la Torre|Climb the Tower
potz.job.hunt.do|Mata %s de estas: %s.|Kill %s of these: %s.
potz.job.hunt.tip|También cuentan las de hordas y ruinas, y las que mate tu mascota.|Those from hordes and ruins count too, and the ones your pet kills.
potz.job.any.do|Mata %s criaturas del mod, de la clase que sea.|Kill %s creatures from the mod, of any kind.
potz.job.any.how|Salen en todos los biomas, de noche o en cuevas. En ruinas y hordas hay muchas juntas.|They appear in every biome, at night or in caves. Ruins and hordes hold many at once.
potz.job.any.tip|Los monstruos normales de Minecraft no cuentan.|Regular Minecraft monsters do not count.
potz.job.boss.do|Vence a %s jefe del mod, el que quieras.|Defeat %s boss from the mod, any of them.
potz.job.boss.how|Busca una ruina con la Brújula, carga su altar con un Núcleo de Altar y entra. En "Tu camino" ves cuál te toca.|Find a ruin with the Compass, charge its altar with an Altar Core and go in. "Your Path" shows which one is next.
potz.job.boss.tip|También valen el jefe de un asedio y los de la Torre.|Siege and Tower bosses count too.
potz.job.horde.do|Aguanta vivo todas las oleadas de %s horda.|Stay alive through every wave of %s horde.
potz.job.horde.how|Usa un Cuerno de Horda para llamarla. De noche, a cielo abierto, también puede venir sola.|Use a Horde Horn to call it. At night, under open sky, one may also come on its own.
potz.job.horde.tip|Si mueres, no cuenta. Rechazar un asedio también vale.|If you die, it does not count. Repelling a siege counts too.
potz.job.spawner.do|Rompe %s generadores dentro de una ruina.|Break %s spawners inside a ruin.
potz.job.spawner.how|Son las jaulas de las que salen criaturas. Pícalas con un pico.|They are the cages creatures come out of. Mine them with a pickaxe.
potz.job.spawner.tip|Los de las mazmorras normales de Minecraft no cuentan.|Those in regular Minecraft dungeons do not count.
potz.job.forge.do|Sube de nivel %s objeto en una Forja de las Ruinas.|Level up %s item at a Ruin Forge.
potz.job.forge.how|Clic derecho en la Forja, elige arma, armadura, joya o silbato y pulsa mejorar. Gasta materiales y experiencia.|Right click the Forge, choose a weapon, armor, jewel or whistle and upgrade it. It costs materials and experience.
potz.job.forge.tip|Si no tienes Forja, usa la de la Herrera de un campamento.|If you have no Forge, use the Smith's at a hunter camp.
potz.job.tower.do|Supera %s pisos de la Torre sin Fin.|Clear %s floors of the Endless Tower.
potz.job.tower.how|Usa una Llave de la Torre para entrar. Al limpiar cada piso eliges si subir o salir.|Use a Tower Key to enter. After each floor you choose to climb or leave.
potz.job.tower.tip|No tienen que ser seguidos: suman todos los de hoy.|They need not be in a row: every floor today counts.
potz.when.dark|De noche o en cuevas.|At night or in caves.
potz.when.night|Solo de noche.|Only at night.
potz.when.blood|Allí a cualquier hora; en lo demás, solo de noche.|There at any time; elsewhere, only at night.
potz.when.always|A cualquier hora.|At any time.
potz.where.any|Cualquier bioma del mundo normal|Any Overworld biome
potz.where.flowers|Praderas, cerezos y bosques de flores o abedules|Meadows, cherry groves, flower and birch forests
potz.where.shore|Playas, costas y océanos|Beaches, shores and oceans
potz.where.bog|Pantanos, manglares y ríos|Swamps, mangroves and rivers
potz.where.sand|Desiertos, badlands y sabanas|Deserts, badlands and savannas
potz.where.snow|Tierras nevadas y heladas|Snowy and frozen lands
potz.where.jungle|Selvas y bosques de bambú|Jungles and bamboo forests
potz.where.woods|Bosques y praderas|Forests and meadows
potz.where.farms|Llanuras, bosques y sabanas|Plains, forests and savannas
potz.where.fields|Llanuras, praderas y sabanas|Plains, meadows and savannas
potz.where.wolves|Bosques, llanuras, taigas y tierras nevadas|Forests, plains, taigas and snowy lands
potz.where.ronin|Cerezos, bambú, taigas y colinas ventosas|Cherry groves, bamboo, taigas and windswept hills
potz.where.peaks|Montañas y colinas ventosas|Mountains and windswept hills
potz.where.weavers|Bosques, bosques oscuros y selvas|Forests, dark forests and jungles
potz.where.blood|Cualquier bioma, y sobre todo el Bosque Carmesí del Nether|Any biome, and above all the Nether's Crimson Forest
potz.where.nether|El Nether|The Nether
potz.where.end|El End|The End
potz.where.damp|Bosques oscuros, pantanos y taigas|Dark forests, swamps and taigas
potz.where.banks|Playas, ríos y pantanos|Beaches, rivers and swamps
potz.where.dunes|Desiertos y badlands|Deserts and badlands
potz.where.vines|Selvas, pantanos y cuevas frondosas|Jungles, swamps and lush caves
potz.where.arena|Llanuras, badlands y sabanas|Plains, badlands and savannas
potz.where.groves|Bosques y arboledas de cerezos|Forests and cherry groves
potz.where.stone|Montañas, costas de piedra y desiertos|Mountains, stony shores and deserts
potz.where.wilds|Bosques, selvas, taigas y pantanos|Forests, jungles, taigas and swamps
potz.where.marsh|Pantanos y manglares|Swamps and mangroves
potz.where.warped|El Bosque Distorsionado del Nether|The Nether's Warped Forest
potz.where.basalt|Los Deltas de Basalto del Nether|The Nether's Basalt Deltas
potz.sign.ruin|Entras en una ruina|You enter a ruin
potz.sign.myth|Entras en un santuario griego|You enter a Greek shrine
potz.sign.realm|Cruzas el velo|You cross the veil
potz.sign.boss|Jefe: %s|Boss: %s
potz.sign.wakes|Despierta para enfrentarte|It wakes to face you
potz.sign.fallen|Ha caído|Has fallen
potz.sign.horde|Una horda viene a por ti|A horde is coming for you
potz.sign.waves|%s oleadas · Capitán: %s|%s waves · Captain: %s
potz.sign.spoils|Has aguantado. El botín es tuyo|You held out. The spoils are yours
potz.sign.siege|Asedio|Siege
potz.sign.level.0|Fácil|Easy
potz.sign.level.1|Media|Medium
potz.sign.level.2|Difícil|Hard
potz.sign.level.3|Mortal|Deadly
potz.sign.level.4|Pesadilla|Nightmare
potz.bar.phase|Fase %s de 3|Phase %s of 3
potz.bar.poise|Postura|Poise
potz.bar.dazed|¡Aturdido! Golpea ahora|Dazed! Strike now
potz.bar.sold|Está vendido: pégale|It is open: hit it
potz.bar.warded|Cambia de fase: no recibe daño|Changing phase: takes no damage
potz.bar.style.1|¡Golpe al suelo! Aléjate|Ground slam! Get away
potz.bar.style.2|¡Hechizo! No te quedes quieto|Spell! Keep moving
potz.bar.style.3|¡Giro! Retrocede|Spin! Back off
potz.bar.style.4|¡Embestida! Hazte a un lado|Charge! Sidestep
potz.bar.style.5|¡Rugido! Prepárate|Roar! Brace yourself
potz.bar.style.6|En guardia: pégale por la espalda|On guard: hit its back
potz.bar.style.7|Bajo tierra: no te pares|Underground: keep moving
potz.tune.title|Ajustes|Settings
potz.tune.sub|Se guardan al momento y valen para todo el mundo|Saved at once, for the whole world
potz.tune.locked|Solo el dueño del mundo o un operador puede cambiarlos|Only the world owner or an operator can change these
potz.tune.keys|Arrastra, usa la rueda o las flechas · Clic derecho: valor recomendado|Drag, use the wheel or the arrows · Right click: recommended value
potz.tune.page.0|Criaturas|Creatures
potz.tune.page.1|Jefes|Bosses
potz.tune.page.2|Mundo|World
potz.tune.page.3|Partida|Game
potz.tune.preset|Empezar desde:|Start from:
potz.tune.preset.0|Tranquilo|Relaxed
potz.tune.preset.1|Recomendado|Recommended
potz.tune.preset.2|Brutal|Brutal
potz.tune.on|Sí|On
potz.tune.off|No|Off
potz.tune.auto|Auto|Auto
potz.tune.mine|solo para ti|only for you
potz.tune.difficulty_scaling|Seguir la dificultad del mundo|Follow world difficulty
potz.tune.difficulty_scaling.d|En Fácil salen menos de la mitad de criaturas; en Normal, tres de cada cuatro.|On Easy less than half the creatures appear; on Normal, three out of four.
potz.tune.creature_frequency|Cuántas criaturas salen|How many creatures appear
potz.tune.creature_frequency.d|Las del mundo normal. A cero no sale ninguna; las de las ruinas siguen.|Those of the normal world. At zero none appear; ruins keep theirs.
potz.tune.creature_damage|Daño de las criaturas|Creature damage
potz.tune.creature_damage.d|No cuenta a los jefes.|Bosses are not included.
potz.tune.attackers|Cuántas te atacan a la vez|How many attack you at once
potz.tune.attackers.d|Las demás esperan su turno. En Auto son 2 en Fácil, 3 en Normal y 4 en Difícil.|The rest wait for their turn. On Auto: 2 on Easy, 3 on Normal and 4 on Hard.
potz.tune.creature_push|Empujones de las criaturas|Creature knockback
potz.tune.creature_push.d|Entre todas tienen un tope: nunca te lanzan por los aires. A cero no te mueven.|They share one limit, so they never launch you into the air. At zero they do not move you.
potz.tune.boss_health|Vida de los jefes|Boss health
potz.tune.boss_health.d|Cuenta para los jefes que aparezcan a partir de ahora.|Applies to bosses that appear from now on.
potz.tune.boss_damage|Daño de los jefes|Boss damage
potz.tune.boss_damage.d|Golpes y habilidades.|Hits and abilities.
potz.tune.boss_push|Empujones de los jefes|Boss knockback
potz.tune.boss_push.d|Forman parte de sus ataques. Bájalos si te sacan de la arena.|They are part of their attacks. Lower them if they throw you out of the arena.
potz.tune.team_penalty|Aguante por cada compañero|Endurance per teammate
potz.tune.team_penalty.d|Cuánto menos daño hace cada uno al jugar juntos. A cero, pelear en grupo es mucho más fácil.|How much less damage each player deals when playing together. At zero, group fights are much easier.
potz.tune.horde_frequency|Hordas nocturnas|Night hordes
potz.tune.horde_frequency.d|A cero solo vienen si tocas el Cuerno de Horda.|At zero they only come if you blow the Horde Horn.
potz.tune.event_frequency|Eventos del cielo|Sky events
potz.tune.event_frequency.d|Luna de Sangre, Eclipse y Lluvia de Estrellas.|Blood Moon, Eclipse and Star Shower.
potz.tune.experience|Experiencia|Experience
potz.tune.experience.d|La que dan las criaturas y los jefes del mod.|What the mod's creatures and bosses give.
potz.tune.ruin_density|Cantidad de ruinas|Amount of ruins
potz.tune.ruin_density.d|Solo cambia el terreno que aún no hayas explorado.|Only changes terrain you have not explored yet.
potz.tune.revive|Caer en vez de morir|Go down instead of dying
potz.tune.revive.d|Con un compañero cerca, un golpe mortal te deja en el suelo y puede levantarte.|With a teammate nearby, a fatal blow leaves you on the ground and they can revive you.
potz.tune.revive_seconds|Segundos para levantarte|Seconds to be revived
potz.tune.revive_seconds.d|Lo que aguantas en el suelo antes de morir.|How long you last on the ground before dying.
potz.tune.animation_speed|Ritmo de las animaciones|Animation pace
potz.tune.animation_speed.d|Patas, alas y respiración de las criaturas. No cambia su velocidad real.|Legs, wings and breathing of creatures. It does not change their real speed.
potz.tune.boss_music|Música de los jefes|Boss music
potz.tune.boss_music.d|Cada jefe tiene su tema.|Every boss has its own theme.
potz.hud.title|Interfaz|Interface
potz.hud.boss|Barra de jefe y horda|Boss and horde bar
potz.hud.sign|Rótulos de ruina y horda|Ruin and horde titles
potz.hud.track|Encargos y misiones fijadas|Pinned contracts and quests
potz.hud.skill|Habilidad del arma|Weapon ability
potz.hud.rescue|Rescate de compañeros|Teammate rescue
potz.hud.off|Oculto|Hidden
potz.hud.how|Arrástralo a su sitio · Rueda: tamaño|Drag it into place · Wheel: size
potz.hud.hide|Ocultar|Hide
potz.hud.show|Mostrar|Show
potz.hud.reset|Restablecer|Reset
potz.hud.done|Listo|Done
potz.hud.pin|Fijar en pantalla|Pin to screen
potz.hud.unpin|Quitar de la pantalla|Unpin from screen
potz.hud.pin.short|Fijar|Pin
potz.hud.unpin.short|Soltar|Unpin
potz.hud.ready|¡Listo para cobrar!|Ready to claim!
potz.hud.use|Lista: clic derecho|Ready: right click
potz.beast.title|Bestiario|Bestiary
potz.beast.count|Vencidos: %s de %s · Solo vistos: %s|Defeated: %s of %s · Only seen: %s
potz.beast.state.0|Sin encontrar|Not found
potz.beast.state.1|Visto|Seen
potz.beast.state.2|¡Vencido!|Defeated!
potz.beast.tab.0|Criaturas|Creatures
potz.beast.tab.1|Jefes|Bosses
potz.beast.tab.2|Mitos|Myths
potz.beast.keys|WASD o clic: elegir · Rueda: bajar · ESC: volver|WASD or click: choose · Wheel: scroll · ESC: back
potz.beast.tip|Consejo:|Tip:
potz.beast.ruins|Ruinas:|Ruins:
potz.beast.won|Vencido:|Defeated:
potz.beast.ranks|%s (en heroico %s, en mítico %s)|%s (heroic %s, mythic %s)
potz.beast.best|Mejor tiempo:|Best time:
potz.beast.power|Poder:|Power:
potz.beast.stats|%s de vida, %s de daño|%s health, %s damage
potz.beast.drops|Suelta:|Drops:
potz.beast.origin|El Trono, con la Llave del Origen|The Throne, with the Origin Key
potz.desk.keys|ESC: cerrar|ESC: close
potz.altar.missing|Falta el reino de este jefe: el servidor no lo cargó. Revisa el registro|This boss realm is missing: the server did not load it. Check the log
potz.desk.keys.altar|Enter: entrar · 1, 2, 3 o clic: elegir dificultad · ESC: cerrar|Enter: go in · 1, 2, 3 or click: choose difficulty · ESC: close
potz.desk.close|Cerrar|Close
potz.desk.wheel|Rueda: ver más|Wheel: see more
potz.desk.see|Ver encargos|See contracts
potz.desk.heard|Entendido|Understood
potz.desk.enter|Entrar|Enter
potz.desk.climb|Subir|Climb
potz.desk.leave|Salir|Leave
potz.desk.take|Quitar|Take off
potz.desk.put|Poner|Put on
potz.forge.yours|Tu equipo|Your gear
potz.forge.none|No llevas armas, armaduras, joyas ni silbatos.|You carry no weapons, armor, jewels or whistles.
potz.forge.level|Nivel %s de %s|Level %s of %s
potz.forge.now|Da ahora|Gives now
potz.forge.gain|Al mejorar|When upgraded
potz.forge.cost|Cuesta|Costs
potz.forge.up|Mejorar a +%s|Upgrade to +%s
potz.forge.lack|Te falta lo que sale en rojo|You lack what is shown in red
potz.forge.damage|Daño del golpe y la habilidad|Hit and ability damage
potz.forge.shot|Daño a distancia|Ranged damage
potz.forge.petlife|Vida de la mascota|Pet health
potz.forge.pethit|Daño de la mascota|Pet damage
potz.forge.tack|Efecto de la pieza|Piece effect
potz.pet.worn|Lleva puesto|Wearing
potz.pet.bag|En tu bolsa|In your bag
potz.pet.nobag|No llevas sillas, bardas ni collares. Los vende la Domadora.|You carry no saddles, barding or collars. The Tamer sells them.
potz.pet.puthow|Clic para ponérselo|Click to put it on
potz.shop.buy|Comprar|Buy
potz.shop.buyfor|Comprar por %s|Buy for %s
potz.shop.lack|Te faltan %s marcas|You need %s more marks
potz.shop.vital_elixir|Cura al momento. Llévalo siempre a un jefe.|Heals at once. Always bring some to a boss.
potz.shop.altar_core|Carga el altar de una ruina para llamar a su jefe.|Charges a ruin's altar to call its boss.
potz.shop.horde_horn|Llama a una horda cuando tú quieras.|Calls a horde whenever you want.
potz.shop.siege_banner|Plántalo en tu base para empezar un asedio: seis oleadas y mucho botín.|Plant it at your base to start a siege: six waves and plenty of loot.
potz.shop.tower_key|Abre la Torre sin Fin. Se gasta al entrar.|Opens the Endless Tower. Used up on entry.
potz.shop.ascension_core|Hace falta en la forja para pasar de +7.|Needed at the forge to go beyond +7.
potz.shop.raw|Material para lingotes y para mejorar equipo de su nivel en la forja.|Material for ingots and for upgrading gear of its tier at the forge.
potz.shop.golden_apple|La de siempre: regeneración y corazones extra.|The usual one: regeneration and extra hearts.
potz.shop.enchanted_golden_apple|Resistencia, regeneración y muchos corazones extra.|Resistance, regeneration and many extra hearts.
potz.shop.totem_of_undying|Te salva de morir una vez.|Saves you from death once.
potz.shop.pet_saddle|Para montar a las mascotas grandes.|To ride large pets.
potz.shop.pet_collar_fang|Tu mascota pega más fuerte.|Your pet hits harder.
potz.shop.pet_collar_heart|Tu mascota se cura más deprisa.|Your pet heals faster.
potz.shop.pet_collar_swift|Tu mascota corre más.|Your pet runs faster.
potz.shop.pet_armor|Más vida y armadura para tu mascota. Cuanto mejor el material, más da.|More health and armor for your pet. The better the material, the more it gives.
potz.shop.whistle|Llama a esta mascota para siempre: pelea a tu lado y se puede montar.|Calls this pet forever: it fights beside you and can be ridden.
potz.contract.done|Encargo cumplido: %s. Pulsa %s para cobrarlo|Contract done: %s. Press %s to claim it
potz.lodge.next|Tu siguiente ruina|Your next ruin
potz.lodge.see|Ver misiones|See quests
potz.lodge.how|Cómo funciona|How it works
potz.lodge.tower|Pisos sin fin, cada vez más duros. Cada 10 ganas un punto de talento|Endless floors, harder each time. Every 10 grants a talent point
potz.lodge.forge|Sube de nivel armas, armaduras y joyas en la Forja de las Ruinas. Nunca falla|Level up weapons, armor and jewels at the Ruin Forge. It never fails
potz.ui.empty|Vacío|Empty
potz.ui.takeoff|Pulsa para quitar|Click to take off
potz.ui.back|Volver|Back
potz.ui.max|Nivel máximo|Max level
potz.ui.talents.nopoints|Sin puntos: vence a un jefe nuevo|No points: defeat a new boss
potz.ui.talents.reset.cost|Devuelve todos los puntos por 10 Marcas de Cazador|Refunds every point for 10 Hunter Marks
potz.ui.contracts|Encargos del día|Daily Contracts
potz.ui.contracts.hint|Tres trabajos nuevos cada día|Three new jobs every day
potz.ui.contracts.paid|Cobrado|Paid
potz.ui.contracts.going|En curso|In progress
potz.ui.contracts.bonus|Si cobras los tres hoy: 1 Núcleo de Ascensión de regalo|Claim all three today: 1 free Ascension Core
potz.ui.tower|La Torre sin Fin|The Endless Tower
potz.ui.tower.best|Tu mejor piso: %s|Your best floor: %s
potz.ui.stats.none|Aún nada: ponte joyas o aprende talentos|Nothing yet: wear jewels or learn talents
potz.ui.forge|Forja de las Ruinas|Ruin Forge
potz.ui.forge.pick|Pulsa para mejorarla|Click to upgrade it
potz.ui.forge.choose|Elige qué mejorar|Choose what to upgrade
potz.ui.forge.choose1|Pulsa un arma, armadura, joya o silbato de tu inventario|Click a weapon, armor, jewel or whistle in your inventory
potz.ui.forge.choose2|Lo que llevas puesto en las ranuras de joyas sale abajo|Jewels you are wearing appear below
potz.ui.forge.preview|Así quedará: +%s|Result: +%s
potz.ui.forge.levels|Niveles de experiencia: %s|Experience levels: %s
potz.ui.forge.safe|Nunca falla ni rompe el objeto|It never fails nor breaks the item
potz.ui.forge.up|Mejorar de +%s a +%s|Upgrade from +%s to +%s
potz.ui.tamer|Domadora|Tamer
potz.ui.trader|Mercader|Trader
potz.ui.shop.have|Marcas de Cazador: %s|Hunter Marks: %s
potz.ui.shop.earn|Se ganan con jefes, encargos, asedios y la Torre|Earned from bosses, contracts, sieges and the Tower
potz.ui.shop.price|Precio: %s marcas|Price: %s marks
potz.ui.scribe|Cronista|Chronicler
potz.ui.scribe.tale|La historia, parte %s de 8|The story, part %s of 8
potz.ui.scribe.tale.hint|Avanza cada diez jefes. Llevas %s|It advances every ten bosses. You have %s
potz.ui.scribe.next|Tu siguiente ruina: %s|Your next ruin: %s
potz.ui.scribe.end|No queda ninguna|None remain
potz.ui.scribe.end.hint|Solo falta quien soñó todo esto|Only the one who dreamt it all is left
potz.contract.hunt|Caza %s: %s|Hunt %s: %s
potz.contract.any|Derrota a %s criaturas de las ruinas|Defeat %s ruin creatures
potz.contract.boss|Vence a %s jefe|Defeat %s boss
potz.contract.horde|Sobrevive a %s horda|Survive %s horde
potz.contract.spawner|Destruye %s generadores de ruina|Destroy %s ruin spawners
potz.contract.forge|Mejora %s objeto en la forja|Upgrade %s item at the forge
potz.contract.tower|Supera %s pisos de la Torre|Clear %s Tower floors
potz.contract.all|Los tres encargos cumplidos: Núcleo de Ascensión extra|All three contracts done: extra Ascension Core
potz.rank.normal|Normal|Normal
potz.rank.normal.1|El combate de siempre|The usual fight
potz.rank.normal.2|Botín de siempre|The usual loot
potz.rank.heroic|Heroico|Heroic
potz.rank.heroic.1|Más vida, más daño y un rasgo nuevo|More health, more damage and a new trait
potz.rank.heroic.2|Cofre extra, doble de marcas y Núcleo de Ascensión|Extra chest, double marks and an Ascension Core
potz.rank.mythic|Mítico|Mythic
potz.rank.mythic.1|Dos rasgos y ataques más seguidos: solo para equipo mejorado|Two traits and faster attacks: upgraded gear only
potz.rank.mythic.2|Dos cofres extra, triple de marcas y varios Núcleos|Two extra chests, triple marks and several Cores
potz.rank.won|Victorias: %s|Victories: %s
potz.rank.enter|Pulsa para cruzar el velo|Click to cross the veil
potz.rank.locked.1|Vence antes al jefe en Normal|Defeat the boss on Normal first
potz.rank.locked.2|Vence antes al jefe en Heroico|Defeat the boss on Heroic first
potz.rank.hot|El altar está cargado|The altar is charged
potz.echo.use|Clic derecho: su eco pelea a tu lado 20 s. No se gasta.|Right click: its echo fights beside you for 20 s. Not spent.
potz.echo.name|Eco: %s · %s s|Echo: %s · %s s
potz.echo.come|%s responde a tu llamada|%s answers your call
potz.echo.ready|Los ecos vuelven a escucharte|The echoes can hear you again
potz.echo.resting|Los ecos callan: %s s|The echoes are silent: %s s
potz.echo.nobody|El eco solo acude si hay un enemigo cerca|The echo only comes if an enemy is near
potz.echo.tight|Aquí no cabe ningún eco|There is no room for an echo here
potz.rank.cold|Altar frío: usa un Núcleo de Altar o su sigilo|Cold altar: use an Altar Core or its sigil
potz.rank.party|Cruza todo el que esté a tu lado|Everyone next to you crosses too
potz.trait.storm|Tormenta|Storm
potz.trait.frost|Escarcha|Frost
potz.trait.blood|Sangre|Blood
potz.trait.iron|Hierro|Iron
potz.pet.resting|Tu mascota descansa: %s s|Your pet is resting: %s s
potz.pet.fell|%s ha caído. Volverá en dos minutos|%s has fallen. It returns in two minutes
potz.pet.level|%s sube al nivel %s|%s reaches level %s
potz.pet.nomount|Esta mascota no se puede montar|This pet cannot be ridden
potz.pet.info|Nivel %s · experiencia %s|Level %s · experience %s
potz.pet.forge|También sube de nivel en la forja|It also levels up at the forge
potz.pet.call|Llamar o guardar|Call or dismiss
potz.pet.saddle|Necesita una silla de montar: agáchate y púlsala|It needs a saddle: sneak and click it
potz.pet.use|Clic derecho: llamar o guardar|Right click: call or dismiss
potz.pet.use2|Agachado: silla, barda y collar|Sneaking: saddle, barding and collar
potz.pet.armor|Barda: más vida y armadura para tu mascota|Barding: more health and armor for your pet
potz.revive.friend|¡%s ha caído! Tienes %s s para levantarle|%s is down! You have %s s to raise them
potz.revive.title|Has caído|You are down
potz.revive.wait|Un compañero puede levantarte: que mantenga %s a tu lado|A teammate can raise you: have them hold %s next to you
potz.revive.near|Más cerca: %s, a %s m|Closest: %s, %s m away
potz.revive.up|¡Aguanta!|Hold on!
potz.revive.by|%s te está levantando|%s is raising you
potz.revive.raise|Levanta a %s|Raise %s
potz.revive.hold|Mantén para levantar|Hold to raise
potz.revive.hold.on|¡No sueltes!|Don't let go!
potz.revive.sec|segundos|seconds
potz.revive.far|A %s m|%s m away
potz.revive.raising|Levantando|Raising
potz.revive.back|¡De vuelta a la lucha!|Back in the fight!
potz.revive.saved|Has salvado a %s|You saved %s
potz.siege.already|Ya hay un asedio cerca|There is already a siege nearby
potz.siege.no|Aquí nadie vendrá a pelear|Nobody will come to fight here
potz.siege.ward|Planta el estandarte fuera de la zona segura|Plant the banner outside the safe zone
potz.ward.corner|Esquina %s de %s|Corner %s of %s
potz.ward.on|Zona segura|Safe zone
potz.ward.size|Zona segura de %s × %s bloques|Safe zone of %s × %s blocks
potz.ward.off|Zona segura abierta: falta el poste de %s, %s|Safe zone open: the post at %s, %s is missing
potz.ward.flat|Los cuatro postes tienen que encerrar un terreno|The four posts must enclose some land
potz.ward.no|Aquí no se puede crear una zona segura|You cannot create a safe zone here
potz.ward.enter|Entras en una zona segura|You enter a safe zone
potz.ward.leave|Sales de la zona segura|You leave the safe zone
potz.ward.boss|Un jefe no recibe daño de quien está en una zona segura|A boss takes no damage from someone in a safe zone
potz.siege.title|El estandarte está plantado|The banner is planted
potz.siege.soon|El asedio empieza en %s s. Rompe el estandarte para anularlo|The siege begins in %s s. Break the banner to call it off
potz.siege.breath|Un respiro. La siguiente oleada ya viene|A moment to breathe. The next wave is coming
potz.siege.boss|Último asalto|Final assault
potz.siege.wave|Oleada %s de %s|Wave %s of %s
potz.siege.won|Asedio rechazado|Siege repelled
potz.siege.won.hint|Tu base sigue en pie|Your base still stands
potz.siege.lost|El estandarte ha caído|The banner has fallen
potz.siege.lost.hint|Tu casa está intacta. Fabrica otro cuando quieras|Your home is untouched. Craft another whenever you want
potz.horde.siege.soon|Asedio en %s s|Siege in %s s
potz.horde.siege.bar|Asedio: oleada %s de %s · estandarte %s %%|Siege: wave %s of %s · banner %s%%
potz.horde.tower|La Torre sin Fin: piso %s|The Endless Tower: floor %s
potz.tower.rules1|Cada piso es más duro. Cada cinco, un jefe|Each floor is harder. Every five, a boss
potz.tower.rules2|Desde el piso 4, cada uno trae su propia regla|From floor 4 on, each brings its own rule
potz.tower.rules3|Caer no te quita nada: vuelves a donde estabas|Falling costs you nothing: you return where you were
potz.tower.from|Empezar en el piso %s|Start at floor %s
potz.tower.floor|Piso %s|Floor %s
potz.tower.up|Subir al piso %s|Climb to floor %s
potz.tower.up.hint|No hay vuelta atrás hasta ganarlo|No way back until you win it
potz.tower.out|Salir con lo ganado|Leave with your loot
potz.tower.out.hint|Vuelves a donde usaste la llave|You return where you used the key
potz.tower.clear|Piso %s superado|Floor %s cleared
potz.tower.gate|Usa el umbral del centro|Use the threshold at the center
potz.tower.check|Punto de control: la próxima llave puede empezar en el piso %s|Checkpoint: your next key can start at floor %s
potz.tower.fell|La Torre te expulsa|The Tower casts you out
potz.tower.fell.hint|Llegaste al piso %s|You reached floor %s
potz.tower.rule.none|Sin reglas|No rules
potz.tower.rule.no_heal|Piso seco: no te puedes curar|Dry floor: no healing
potz.tower.rule.glass|Cristal: todos pegan un 35 %% más|Glass: everyone hits 35%% harder
potz.tower.rule.swarm|Enjambre: muchos y frágiles|Swarm: many and frail
potz.tower.rule.giants|Gigantes: pocos y enormes|Giants: few and huge
potz.tower.rule.dark|A oscuras|In the dark
potz.tower.rule.light|Poca gravedad|Low gravity
potz.tower.rule.storm|Tormenta: sal de los círculos|Storm: leave the circles
potz.tower.rule.frost|Escarcha: no te quedes quieto|Frost: do not stand still
potz.origin.locked|El Origen no te oye todavía. Te faltan %s jefes|The Origin cannot hear you yet. %s bosses to go
potz.origin.fell|El Origen vuelve a dormirse. La llave sigue siendo tuya|The Origin goes back to sleep. The key is still yours
potz.origin.call|Setenta sellos rotos. Alguien, muy lejos, acaba de despertar|Seventy seals broken. Someone, very far away, has just woken up
potz.origin.end.0|El Origen baja las alas. «Creí que eras otra pesadilla.»|The Origin lowers its wings. "I thought you were another nightmare."
potz.origin.end.1|«Soñé el mundo, y soñé setenta cerrojos para que nadie me despertara. El Arquitecto solo obedecía.»|"I dreamt the world, and I dreamt seventy locks so no one would wake me. The Architect only obeyed."
potz.origin.end.2|«Pensaba que al despertar todo se apagaría. Y aquí sigues tú, de pie.»|"I believed that if I woke, everything would go dark. And here you are, still standing."
potz.origin.end.3|«Entonces ya no es mi sueño. Es vuestro. Cuidadlo.»|"Then it is no longer my dream. It is yours. Take care of it."
entity.potz.origin|El Origen|The Origin
boss.potz.origin.epithet|Quien soñó las setenta ruinas|The One Who Dreamt the Seventy Ruins
boss.potz.origin.tip|Usa los ataques de otros jefes que ya conoces. En la última fase busca siempre el círculo seguro antes de golpear.|It uses attacks of bosses you already know. In the final phase, always find the safe circle before striking.
dungeon.potz.70|El Trono del Origen|The Throne of the Origin
realm.potz.70|El Trono del Origen|The Throne of the Origin
omen.potz.blood|Luna de Sangre|Blood Moon
omen.potz.blood.hint|Salen más criaturas y sueltan Marcas de Cazador|More creatures come out and they drop Hunter Marks
omen.potz.eclipse|Eclipse|Eclipse
omen.potz.eclipse.hint|Es de día, pero cazan como si no lo fuera. Mejor botín|It is daytime, but they hunt as if it were not. Better loot
omen.potz.stars|Lluvia de Estrellas|Star Shower
omen.potz.stars.hint|Caen Fragmentos de Estrella cerca de ti|Star Fragments fall near you
omen.potz.over|El cielo vuelve a la normalidad|The sky returns to normal
potz.spoils|Botín del jefe: %s|Boss loot: %s
potz.trophy.of|Trofeo: %s|Trophy: %s
potz.reload.ok|Ajustes de config/potz.json recargados|config/potz.json settings reloaded
potz.reload.bad|No se pudo leer config/potz.json: %s|Could not read config/potz.json: %s
potz.quest.tab|Misiones|Quests
potz.guide.tab|Guía|Guide
key.category.potz.potz|Cincuenta Ruinas|Fifty Ruins
key.potz.hub|Abrir el Refugio del cazador|Open Hunter's Lodge
potz.tale.0|«Las ruinas no se cayeron: las pusieron así. Alguien las dibujó ya rotas.»|"The ruins did not collapse: they were placed that way. Someone drew them already broken."
potz.tale.1|«Cada altar es una cerradura, y cada jefe, la llave que alguien se tragó para que nadie la usara.»|"Every altar is a lock, and every boss is the key someone swallowed so no one could use it."
potz.tale.2|«He visto los planos. Los firma un Arquitecto, pero la letra de los márgenes es de otra mano.»|"I have seen the plans. An Architect signs them, but the writing in the margins is from another hand."
potz.tale.3|«Los griegos ya conocían los cerrojos. Les pusieron nombres de monstruos y les contaron cuentos.»|"The Greeks already knew the locks. They gave them monster names and told tales about them."
potz.tale.4|«El Devorador no quería comerse el mundo. Quería comerse la cama donde alguien duerme.»|"The Devourer did not want to eat the world. It wanted to eat the bed where someone sleeps."
potz.tale.5|«En los márgenes pone siempre lo mismo: que no despierte.»|"The margins always say the same thing: do not let it wake."
potz.tale.6|«El Arquitecto no guarda un tesoro. Guarda el sueño de alguien. Tú eres el ruido.»|"The Architect is not guarding a treasure. It is guarding someone's sleep. You are the noise."
potz.tale.7|«Setenta cerrojos. Cuando se abra el último, llévate la llave y hazle una pregunta de mi parte: ¿por qué?»|"Seventy locks. When the last one opens, take the key and ask a question for me: why?"
item.potz.hunter_mark.lore|Moneda de los cazadores. Se gasta en los campamentos y en la forja.|Hunters' currency. Spend it at camps and at the forge.
item.potz.ascension_core.lore|Imprescindible para pasar de +7.|Required to go beyond +7.
item.potz.star_fragment.lore|Cae del cielo en la Lluvia de Estrellas.|It falls from the sky during a Star Shower.
item.potz.tower_key.lore|Clic derecho: abre la Torre sin Fin para ti y quien esté a tu lado.|Right click: opens the Endless Tower for you and anyone next to you.
item.potz.origin_key.lore|Solo pesa cuando se han abierto los setenta cerrojos.|It only has weight once all seventy locks are open.
item.potz.pet_saddle.lore|Para lobo, raptor, mamut, guiverno y grifo.|For wolf, raptor, mammoth, wyvern and griffin.
item.potz.ward_post.lore|Pon uno en cada una de las cuatro esquinas de tu terreno.|Place one at each of the four corners of your land.
item.potz.ward_post.lore2|Dentro nada ataca y solo los jugadores rompen bloques.|Inside, nothing attacks and only players break blocks.
item.potz.siege_banner.lore|Plántalo en tu base para llamar a un asedio.|Plant it at your base to call a siege.
item.potz.siege_banner.lore2|Sin estandarte no hay asedio. Tus bloques no sufren daño.|No banner, no siege. Your blocks take no damage.
''')
for k, v in S.STATS.items():
    TX['stat.potz.' + k] = (v[0], v[1])
for k, v in S.SPECIAL.items(): TX['special.potz.' + k] = v
for j in S.JEWELS: TX[f'item.potz.{j[0]}.lore'] = (j[8], j[9])
for t in S.TALENTS:
    TX['talent.potz.' + t[0]] = t[1:3]
    for n in t[4]: TX[f'talent.potz.{t[0]}.{n[0]}'] = n[3:5]
for p in S.PETS: TX[f'item.potz.whistle_{p[0]}.lore'] = p[4:6]; TX['entity.potz.pet_' + p[0]] = p[2:4]
for c in S.COLLARS: TX[f'item.potz.pet_collar_{c[0]}.lore'] = c[5:7]
for f in S.FACTIONS: TX['entity.potz.town_' + f[0]] = f[1:3]
for b in S.BLOCKS: TX['block.potz.' + b[0]] = b[1:3]
TX['item.potz.relic_origin.lore'] = ('Con ella se construyó todo lo demás.', 'Everything else was built with it.')
# ---------------------------------------------------------------- iconos
def relic(id, shape, a, b, name):
    f = S.SHAPES[shape]; gem = ramp(b)
    def inside(x, y):
        if not f(x, y): return None
        return gem[3 if x + y < 0 else 2] if math.hypot(x, y) < 1.7 and shape not in ('key', 'gear', 'horn', 'mask', 'eye') or shape == 'eye' and math.hypot(x, y) < 1.9 else True
    return art.auto(name, inside, ramp(a), gem, .07)
def whistle(id, a, b):
    g, w = ramp(b), ramp('e8dcc0')
    def f(x, y):
        u, v = (x - y) / 1.414, (x + y) / 1.414  # u: a lo largo del silbato
        if math.hypot(u + 4.6, v) < 2.6: return None if math.hypot(u + 4.6, v) < 1 else g[3]
        if -3 < u < 7.4 and abs(v) < 1.9: return g[1] if u > 5.4 else ramp(a)[1] if int(u + 9) in (9, 12) and abs(v) < .9 else True
        return None
    return art.auto('whistle' + id, f, w)
def barding(id, c, g):
    G = ramp(g)
    def f(x, y):
        body = abs(x) < 6.8 - max(0, y - 1) * .3 and -5 < y < 5.5 - abs(x) * .35; neck = x > 3 and -7 < y <= -4 and x < 7
        if not (body or neck): return None
        if abs(y - 3.4 + abs(x) * .3) < .7 or abs(y + 4) < .6: return G[3]
        return G[4] if math.hypot(x, y + .5) < 1.6 else ramp(c)[1] if int(x + 12) % 4 == 0 else True
    return art.auto('bard' + id, f, ramp(c))
def collar(id, g):
    G, M = ramp(g), ramp('e0b850')
    def f(x, y):
        if math.hypot(x, y - 5) < 2.3: return G[4 if x + y < 4.6 else 3 if x < .8 else 2]
        d = math.hypot(x, (y + 1.5) * 1.25)
        return (M[3] if int(math.atan2(y + 1.5, x) * 3 + 20) % 2 else True) if 4.2 < d < 6.6 else None
    return art.auto('collar' + id, f, ramp('6a3a22'))
def curio(id):
    M, B, V = ramp('d8a030'), ramp('6a2028'), ramp('b45cff')
    f = {
     'hunter_mark': (ramp('c8782c'), lambda x, y: (ramp('4a2410')[1] if abs(x) < 1 and abs(y) < 3.6 or abs(y) < 1 and abs(x) < 3.6 or 2.2 < math.hypot(x, y) < 3.2 else True) if math.hypot(x, y) < 6.4 else None),
     'ascension_core': (ramp('7a30d0'), lambda x, y: (ramp('ffe080')[4] if math.hypot(x, y) < 1.8 else ramp('ff90f0')[3] if abs(x) < .8 or abs(y) < .8 else True) if abs(x) + abs(y) < 7 - .5 * abs(abs(x) - abs(y)) * 0 and (abs(x) + abs(y) < 5.4 or abs(x) < .8 or abs(y) < .8) else (M[3] if 5.6 < math.hypot(x, y) < 6.8 else None)),
     'star_fragment': (ramp('a8d8ff'), lambda x, y: (ramp('ffffff')[3] if math.hypot(x, y) < 1.6 else True) if math.hypot(x, y) < 2.6 + 4.6 * max(0, math.cos(math.atan2(y, x) * 2.5 + .8)) ** 3 else None),
     'tower_key': (ramp('9a6cf0'), lambda x, y: (V[4] if math.hypot(x, y + 4) < 1.2 else True) if math.hypot(x, y + 4) < 3.4 and not 1.6 < math.hypot(x, y + 4) < 2.1 or abs(x) < 1.1 and -1 < y < 7 or 0 < x < 3.6 and (3.4 < y < 4.8 or 5.6 < y < 7) else None),
     'origin_key': (ramp('ffe9b0'), lambda x, y: (ramp('ffffff')[4] if math.hypot(x, y + 3.6) < 1.2 else True) if 1.9 < math.hypot(x, y + 3.6) < 3.6 or math.hypot(x, y + 3.6) < 1.2 or abs(x) < 1.1 and 0 < y < 7.4 or abs(x) < 3.6 and (3.6 < y < 4.8 or 6 < y < 7.4) or 3 < abs(x) < 7 and abs(y + 5.6 - abs(x) * .4) < 1 else None),
     'pet_saddle': (ramp('8a4a24'), lambda x, y: (M[3] if abs(y - 5.6) < 1.2 and 3 < abs(x) < 5.4 else ramp('c03030')[2] if abs(y + 1 + abs(x) * .1) < .8 else True) if (abs(x) < 6.6 and -3 + abs(x) * -.35 < y < 2.4 and y > -5.5) or 3 < abs(x) < 5.4 and 2 < y < 6.9 and not (3.6 < abs(x) < 4.8 and 4.6 < y < 5.8) else None)}[id]
    return art.auto(id, f[1], f[0], ramp('ffffff'), .05)
# ---------------------------------------------------------------- bloques
def tile(name, fn):
    r = art.rngof(name); im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            c = fn(x, y, r)
            if c: im.putpixel((x, y), tuple(c) + (255,))
    return im
def tiles():
    D, L, A, V, W = ramp('34303e'), ramp('ff7a18'), ramp('d8a030'), ramp('8a50e0'), ramp('d8d2c4'); n = lambda r, R, b=2: R[max(0, min(4, b + r.choice((-1, 0, 0, 0, 1))))]
    def ftop(x, y, r):
        d = max(abs(x - 7.5), abs(y - 7.5)); q = math.hypot(x - 7.5, y - 7.5)
        if d > 6.6: return A[3 if x + y < 15 else 1]
        if q < 4.6: return L[4 if q < 2 + r.random() else 3 if q < 3.6 else 2]
        return D[0] if q < 5.4 else n(r, D)
    def fside(x, y, r):
        if y < 2: return A[3 if y == 0 else 1]
        if y > 13: return n(r, D, 1)
        if x in (0, 15): return D[1]
        if 5 <= y <= 11 and abs(x - 7.5) < 4.6 - max(0, 7 - y) * 1.1: return D[0] if y == 11 and x % 2 or abs(x - 7.5) > 3.6 - max(0, 7 - y) * 1.1 else L[min(4, max(1, (y - 4) // 2 + r.choice((0, 1))))]
        return D[0] if (y % 4 == 1 or (x + y // 4 * 4) % 8 == 0) else n(r, D)
    def cloth(x, y, r):
        if y > 13 - (0 if x // 2 % 2 else 2): return None
        R = ramp('a01820'); sk = '..####..|.######.|##.##.##|########|.##..##.|..####..|..#.#...'.split('|')
        if x in (0, 15) or y == 0: return A[2]
        if 4 <= y < 11 and 4 <= x < 12 and sk[y - 4][x - 4] == '#': return W[3]
        return R[2 if (x + r.choice((0, 0, 1))) % 5 else 1]
    def gate(x, y, r):
        q = math.hypot(x - 7.5, y - 7.5); a = math.atan2(y - 7.5, x - 7.5)
        if max(abs(x - 7.5), abs(y - 7.5)) > 6.6: return A[3 if x + y < 15 else 1]
        s = (a * 3 / 6.283 + q * .28) % 1; return V[4] if q < 1.6 else V[3] if s < .28 else V[1] if s < .6 else D[0]
    def ped(x, y, r): return A[3 if y == 5 else 2] if y in (5, 9) else W[1] if x in (0, 15) else W[max(0, min(4, 3 - y // 7 + r.choice((-1, 0, 0, 0))))]
    def ptop(x, y, r): q = math.hypot(x - 7.5, y - 7.5); return A[3] if 5 < q < 6.2 else D[2] if q <= 5 else W[3 if (x + y) % 5 else 2]
    return dict(forge_top=tile('ft', ftop), forge_side=tile('fs', fside), forge_bottom=tile('fb', lambda x, y, r: n(r, D, 1)), siege_cloth=tile('sc', cloth), siege_pole=tile('sp', lambda x, y, r: ramp('6a4426')[2 if (x + r.choice((0, 1))) % 3 else 1]), siege_gold=tile('sg', lambda x, y, r: n(r, A, 3)), tower_gate=tile('tg', gate), ward_gem=tile('wg', lambda x, y, r: ramp('40e0d0')[4 if (x + y) % 7 == 0 else 3 if (x + y) % 7 < 4 else 2]), ward_gem_off=tile('wo', lambda x, y, r: ramp('3a5a68')[2 if (x + y) % 7 < 3 else 1]), trophy_side=tile('ts', ped), trophy_top=tile('tt', ptop))
def box(a, b, t, uv=None, faces='north south east west up down'): return {'from': a, 'to': b, 'faces': {f: {'texture': '#' + (t if isinstance(t, str) else t.get(f, t['*'])), **({'uv': uv} if uv and f in ('north', 'south') else {})} for f in faces.split()}}
def blocks(J, P, A):
    for k, im in tiles().items(): P(A + f'textures/block/{k}.png', im)
    one = lambda id: J(A + f'blockstates/{id}.json', {'variants': {'': {'model': 'potz:block/' + id}}})
    J(A + 'models/block/ruin_forge.json', {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': 'potz:block/forge_top', 'side': 'potz:block/forge_side', 'bottom': 'potz:block/forge_bottom'}})
    J(A + 'models/block/tower_gate.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': 'potz:block/tower_gate'}})
    J(A + 'models/block/siege_banner.json', {'parent': 'minecraft:block/block', 'textures': {'pole': 'potz:block/siege_pole', 'cloth': 'potz:block/siege_cloth', 'gold': 'potz:block/siege_gold', 'particle': 'potz:block/siege_pole'},
      'elements': [box([5, 0, 5], [11, 2, 11], 'gold'), box([7, 2, 7], [9, 30, 9], 'pole'), box([6.5, 30, 6.5], [9.5, 32, 9.5], 'gold'), box([0, 27, 7.25], [16, 28.5, 8.75], 'gold'), box([1, 12, 6.7], [15, 27.5, 6.9], 'cloth', [0, 0, 16, 16], 'north south'), box([1, 12, 9.1], [15, 27.5, 9.3], 'cloth', [0, 0, 16, 16], 'north south')],
      'display': {'gui': {'rotation': [20, 200, 0], 'translation': [0, -3.4, 0], 'scale': [.5] * 3}, 'fixed': {'rotation': [0, 0, 0], 'translation': [0, -4, 0], 'scale': [.5] * 3}, 'ground': {'translation': [0, 1, 0], 'scale': [.3] * 3}, 'thirdperson_righthand': {'rotation': [0, 0, 0], 'translation': [0, 2, 1], 'scale': [.5] * 3}, 'firstperson_righthand': {'rotation': [0, 40, 0], 'translation': [0, -1, 0], 'scale': [.45] * 3}}})
    st = {'*': 'side', 'up': 'top', 'down': 'top'}; J(A + 'models/block/trophy.json', {'parent': 'minecraft:block/block', 'textures': {'side': 'potz:block/trophy_side', 'top': 'potz:block/trophy_top', 'particle': 'potz:block/trophy_side'}, 'elements': [box([2, 0, 2], [14, 2, 14], st), box([3.5, 2, 3.5], [12.5, 4, 12.5], st), box([3, 4, 3], [13, 5, 13], st)]})
    for on in ('', '_on'): J(A + f'models/block/ward_post{on}.json', {'parent': 'minecraft:block/block', 'textures': {'side': 'potz:block/trophy_side', 'top': 'potz:block/trophy_top', 'gem': 'potz:block/ward_gem' + ('' if on else '_off'), 'gold': 'potz:block/siege_gold', 'particle': 'potz:block/trophy_side'},
      'elements': [box([3, 0, 3], [13, 3, 13], st), box([5, 3, 5], [11, 12, 11], st), box([4, 12, 4], [12, 14, 12], 'gold'), box([6, 15, 6], [10, 23, 10], 'gem'), box([7, 14, 7], [9, 24, 9], 'gem'), *[box([x, 14, z], [x + 1.5, 19, z + 1.5], 'gold') for x in (4, 10.5) for z in (4, 10.5)]],
      'display': {'gui': {'rotation': [30, 225, 0], 'translation': [0, -2, 0], 'scale': [.52] * 3}, 'fixed': {'translation': [0, -2, 0], 'scale': [.5] * 3}, 'ground': {'translation': [0, 2, 0], 'scale': [.3] * 3}, 'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [.375] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [.4] * 3}}})
    for b in S.BLOCKS:
        one(b[0])
        if b[0] == 'ward_post': J(A + 'blockstates/ward_post.json', {'variants': {'lit=false': {'model': 'potz:block/ward_post'}, 'lit=true': {'model': 'potz:block/ward_post_on'}}}); J(A + 'items/ward_post.json', {'model': {'type': 'minecraft:model', 'model': 'potz:block/ward_post_on'}})
        elif b[0] != 'tower_gate': J(A + f'items/{b[0]}.json', {'model': {'type': 'minecraft:model', 'model': 'potz:block/' + b[0]}})
def items(item, P, A, J, colors, tiers, raw, es, en):
    S.icons(art, item, P, A, J, ramp, art.auto, art.outline, Image); names = colors
    for b, r in S.RELICS.items():
        a, c = names[b]; item('relic_' + b, relic(b, r[0], a, c, 'relic_' + b), r[6], r[7])
    for p in S.PETS: a, c = names[p[0]]; item('whistle_' + p[0], whistle(p[0], a, c), 'Silbato: ' + p[2], 'Whistle: ' + p[3])
    for t in tiers: item('pet_armor_' + t[0], barding(t[0], t[3], t[4]), 'Barda ' + {'bone': 'Ósea', 'infernal': 'Infernal'}.get(t[0], t[1]), t[2] + ' Barding')
    for c in S.COLLARS: item('pet_collar_' + c[0], collar(c[0], c[1]), c[3], c[4])
    for c in S.CURIOS: item(c[0], curio(c[0]), c[1], c[2])
    blocks(J, P, A)
    for k, (e, n) in TX.items(): es[k] = e; en[k] = n
# ---------------------------------------------------------------- recetas
GEM = dict(ring_ember='minecraft:magma_cream', ring_bone='minecraft:emerald', ring_leech='minecraft:fermented_spider_eye', ring_gale='plume_essence', ring_duel='minecraft:diamond', ring_seer='minecraft:ender_eye', ring_slayer='crimson_essence', ring_void='star_fragment', amulet_ward='minecraft:diamond', amulet_dawn='minecraft:golden_apple', amulet_mage='stardust_essence', amulet_wall='minecraft:netherite_scrap', amulet_beast='hunter_mark', amulet_star='star_fragment', belt_hunter='minecraft:emerald', belt_thorn='jade_essence', belt_titan='minecraft:netherite_scrap', belt_void='star_fragment')
def recipes(shaped, shapeless, tiers, raw):
    PAT = dict(ring=[' G ', 'I I', ' I '], amulet=['SSS', 'I I', ' G '], belt=['LLL', 'IGI'])
    for j in S.JEWELS:
        key = {'G': GEM[j[0]], 'I': tiers[j[2]][0] + '_ingot'}
        if j[1] == 'amulet': key['S'] = 'minecraft:string'
        if j[1] == 'belt': key['L'] = 'minecraft:leather'
        shaped(j[0], PAT[j[1]], key)
    shaped('ruin_forge', ['IAI', 'RFR', 'OOO'], {'I': 'minecraft:iron_ingot', 'A': 'minecraft:anvil', 'R': '#potz:raw_materials', 'F': 'minecraft:blast_furnace', 'O': 'minecraft:obsidian'}, cat='building')
    shaped('ward_post', ['GRG', 'DED', 'OOO'], {'G': 'minecraft:gold_ingot', 'R': '#potz:raw_materials', 'D': 'minecraft:diamond', 'E': 'minecraft:ender_pearl', 'O': 'minecraft:obsidian'}, 4, cat='building')
    shaped('siege_banner', ['WHW', 'RSR', ' S '], {'W': 'minecraft:red_wool', 'H': 'horde_horn', 'R': '#potz:raw_materials', 'S': 'minecraft:stick'}, cat='misc')
    shaped('tower_key', [' C ', 'MEM', ' G '], {'C': 'altar_core', 'M': 'hunter_mark', 'E': 'minecraft:ender_eye', 'G': 'minecraft:gold_ingot'}, cat='misc')
    shaped('ascension_core', ['SMS', 'MDM', 'SMS'], {'S': 'star_fragment', 'M': 'hunter_mark', 'D': 'minecraft:diamond_block'}, cat='misc')
    shaped('pet_saddle', ['LLL', 'RSR'], {'L': 'minecraft:leather', 'R': '#potz:raw_materials', 'S': 'minecraft:saddle'})
    for t in tiers: shaped('pet_armor_' + t[0], ['I I', 'ILI', 'I I'], {'I': t[0] + '_ingot', 'L': 'minecraft:leather'})
    for k, g in (('fang', 'infernal_ember'), ('heart', 'minecraft:ghast_tear'), ('swift', 'plume_essence')): shaped('pet_collar_' + k, ['LLL', 'L L', 'MGM'], {'L': 'minecraft:leather', 'G': g, 'M': 'hunter_mark'})
# ---------------------------------------------------------------- mundo, botín y etiquetas
def world(J, T, DT, MC, pool, E):
    J(DT + 'dimension_type/endless_tower.json', {'ambient_light': .3, 'attributes': {'minecraft:visual/sky_color': '#1a1238', 'minecraft:visual/fog_color': '#3a2a60', 'minecraft:visual/fog_start_distance': 30.0, 'minecraft:visual/fog_end_distance': 190.0, 'minecraft:visual/ambient_light_color': '#9080b8', 'minecraft:visual/sky_light_color': '#e0d0ff', 'minecraft:visual/sky_light_factor': .75, 'minecraft:visual/star_brightness': 1.0, 'minecraft:visual/cloud_color': '#00000000', 'minecraft:visual/sun_angle': 180.0, 'minecraft:visual/moon_angle': 180.0,
      'minecraft:gameplay/bed_rule': {'can_set_spawn': 'never', 'can_sleep': 'never'}, 'minecraft:gameplay/respawn_anchor_works': False, 'minecraft:audio/background_music': {}, 'minecraft:visual/ambient_particles': [{'particle': {'type': 'minecraft:end_rod'}, 'probability': .002}]}, 'coordinate_scale': 1.0, 'has_ceiling': False, 'has_ender_dragon_fight': False, 'has_fixed_time': True, 'has_skylight': True, 'height': 256, 'logical_height': 256, 'min_y': 0, 'infiniburn': '#minecraft:infiniburn_overworld', 'monster_spawn_block_light_limit': 0, 'monster_spawn_light_level': 0, 'skybox': 'overworld'})
    J(DT + 'worldgen/biome/endless_tower.json', {'attributes': {}, 'carvers': [], 'downfall': 0.0, 'effects': {'water_color': '#8060e0'}, 'features': [], 'has_precipitation': False, 'temperature': .5}); TX['biome.potz.endless_tower'] = ('La Torre sin Fin', 'The Endless Tower')
    J(DT + 'dimension/endless_tower.json', {'type': 'potz:endless_tower', 'generator': {'type': 'minecraft:flat', 'settings': {'biome': 'potz:endless_tower', 'features': False, 'lakes': False, 'layers': [{'block': 'minecraft:structure_void', 'height': 1}], 'structure_overrides': []}}})
    T(DT, 'worldgen/biome', 'has_structure/camp', ['minecraft:' + b for b in 'plains sunflower_plains forest birch_forest flower_forest meadow savanna taiga snowy_plains cherry_grove old_growth_birch_forest dappled_forest old_growth_pine_taiga old_growth_spruce_taiga snowy_taiga savanna_plateau'.split()])
    J(DT + 'worldgen/structure/camp.json', {'type': 'potz:camp', 'biomes': '#potz:has_structure/camp', 'spawn_overrides': {'monster': {'bounding_box': 'piece', 'spawns': []}}, 'step': 'surface_structures', 'terrain_adaptation': 'none'})
    J(DT + 'worldgen/structure_set/camps.json', {'structures': [{'structure': 'potz:camp', 'weight': 1}], 'placement': {'type': 'minecraft:random_spread', 'spacing': 30, 'separation': 14, 'salt': 61208843, 'exclusion_zone': {'other_set': 'potz:ruins_over', 'chunk_count': 6}}})
    J(DT + 'loot_table/chests/camp.json', {'type': 'minecraft:chest', 'pools': [pool((3, 5), E('minecraft:bread', 3, 8, 6), E('minecraft:cooked_beef', 3, 7, 5), E('minecraft:arrow', 8, 24, 5), E('minecraft:iron_ingot', 2, 6, 5), E('minecraft:emerald', 1, 4, 3), E('minecraft:leather', 2, 6, 4)), pool(1, E('hunter_mark', 2, 5)), pool(1, E('vital_elixir', 1, 2, 3), E('cursed_bone', 3, 6, 3), E('siege_banner', 1, None, 1), E('dungeon_compass', 1, None, 2))]})
    J(DT + 'loot_table/entities/origin.json', {'type': 'minecraft:entity', 'pools': [pool(1, E('void_fragment', 24, 40))]})
    for b in ('ruin_forge', 'siege_banner', 'ward_post'): J(DT + f'loot_table/blocks/{b}.json', {'type': 'minecraft:block', 'pools': [pool(1, E(b))]})
    J(DT + 'tags/worldgen/structure/camp.json', {'values': ['potz:camp']})
    T(MC, 'block', 'mineable/pickaxe', ['ruin_forge', 'trophy', 'dungeon_altar', 'ward_post']); T(MC, 'block', 'mineable/axe', ['siege_banner'])
