#!/usr/bin/env python3
"""Reescribe README.md con las mismas tablas de las que sale el mod. Uso: python3 tools/readme.py"""
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import content as C, ruins, arsenal, trims, quests
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__))); es = json.load(open(ROOT + '/src/main/resources/assets/potz/lang/es_es.json', encoding='utf-8')); Q = json.load(open(ROOT + '/src/main/resources/potz/quests.json', encoding='utf-8'))
RU, MY = ruins.RUINS, ruins.MYTHS; N = lambda k: es[k]; SITES = [d[0] for d in C.DUNGEONS] + [r['id'] for r in RU + MY]; BOSS = [b[0] for b in C.BOSSES] + [r['boss'] for r in RU + MY]; RANK = list(range(10)) + [r['rank'] for r in RU + MY]
old = open(ROOT + '/README.md', encoding='utf-8').read(); where = ['Llanuras y bosques', 'Bosque oscuro, jungla, jardín pálido', 'Desierto, badlands, sabana', 'Biomas nevados', 'Pantano y manglar', 'Montañas y colinas', 'Taiga, llanuras y sabana (bajo tierra)', 'Nether', 'Nether', 'End exterior']
def table(head, rows): return '| ' + ' | '.join(head) + ' |\n|' + '---|' * len(head) + '\n' + '\n'.join('| ' + ' | '.join(str(c) for c in r) + ' |' for r in rows) + '\n'
arms = [w[0] for w in C.WEAPONS] + [a['id'] for a in arsenal.ARMS]; tier = {w[0]: w[2] for w in C.WEAPONS} | {a['id']: a['tier'] for a in arsenal.ARMS}
sets = [t[0] for t in C.TIERS] + [s[0] for s in arsenal.SETS]; mobs = [m[0] for m in C.MOBS] + [c[0] for c in ruins.C]
dim = lambda r: 'Nether' if r.get('dim') == 'nether' or r.get('nether') else 'End exterior' if r.get('dim') == 'end' or r.get('end') else 'Superficie'
txt = f'''# Cincuenta Ruinas

Mod de Fabric para **Minecraft 26.3**: {len(mobs) + len(BOSS)} criaturas ({len(BOSS)} jefes, más uno secreto), 50 ruinas con 50 reinos, 20 santuarios griegos, {len(arms)} armas y varitas, {len(sets)} armaduras, {len(trims.ARMOR + trims.WEAPON)} adornos y {len(Q)} misiones. Está pensado para que el netherite completo no baste.

## Instalación

1. Java 25 y [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 o superior para 26.3.
2. Copia en `mods/` el jar de este mod y [Fabric API](https://modrinth.com/mod/fabric-api) 0.170.0+26.3 o superior.
3. En multijugador va en el servidor y en cada cliente.
4. Sirve en mundos ya creados, pero las ruinas solo salen en terreno sin explorar.

## Cómo se juega

Entras al mundo con la **Crónica de las Ruinas** (libro de misiones, 53 capítulos, con una pestaña **Guía** que explica todo el mod, con historia y recetas).

1. Caza criaturas: sueltan el material de su nivel y **esencias** para las armaduras y varitas especiales. Cada bioma tiene su fauna.
2. Usa la **Brújula de Ruinas**: señala la siguiente ruina con distancia y coordenadas.
3. Cruza la ruina: generadores, trampas y cofres cuyo botín depende de la dificultad.
4. Al final hay un **altar**. La ruina no es la mazmorra: es la puerta. Al tocarlo se abre un reino con cielo y reglas propias, y ahí espera el jefe.
5. En los **santuarios griegos** no hay puerta: el guardián despierta allí mismo.
6. Para repetir un jefe, ofrece al altar un **Núcleo de Altar**. El Devorador exige a los otros nueve jefes antiguos, y El Arquitecto, jefe final, exige al Devorador y a 24 más.

## Progreso

- **Forja de las Ruinas**: armas, armaduras (también las de Minecraft), joyas, reliquias, mascotas y su equipo suben de +1 a +10.
- **Refugio del cazador** (tecla `K` o `/potz menu`): joyas y reliquias, talentos, encargos del día, forja y Torre.
- **Dificultad por jefe**: Normal, Heroico y Mítico, a elegir en el altar.
- **Mascotas y monturas**: viven en un silbato; llevan silla, barda y collar.
- **Torre sin Fin**: pisos con reglas propias, jefe cada cinco y punto de control cada diez.
- **Asedio**: solo ocurre si plantas el Estandarte de Asedio. No daña tus bloques ni tus cofres.
- **Zona segura**: cuatro Postes Guardianes en las esquinas protegen un terreno de cualquier tamaño. Dentro nada ataca y solo los jugadores rompen bloques.
- **Eventos del cielo**: Luna de Sangre, Eclipse y Lluvia de Estrellas.
- **Campamentos** con herrero, mercader, cronista y domadora. **Trofeos** y **música** propia de cada jefe.
- **Jugar con amigos**: un compañero puede levantarte antes de que mueras: a tu lado, manteniendo agacharse (Shift) tres segundos.
- **Un jefe secreto** para quien venza a los otros setenta.

Se ajusta dentro del juego: tecla K, **Ajustes** (o `/potz settings`). Se guarda en `config/potz.json`; si lo editas a mano, aplica con `/potz reload`.

## Hordas

De noche, y también dentro de las ruinas, puede encontrarte una horda: varias oleadas temáticas con capitán y premio. Hay 16. El **Cuerno de Horda** llama a una cuando quieras.

## Las 50 ruinas

''' + table(['#', 'Ruina', 'Reino', 'Jefe', 'Peligro (1-10)'], [(i + 1, N(f'dungeon.potz.{i}'), N(f'realm.potz.{i}'), N('entity.potz.' + BOSS[i]), RANK[i] + 1) for i in range(50)]) + '''
Los jefes tienen fases, tope de daño por golpe y más vida por cada jugador en la arena. Parte de su daño es **ruina**: ignora la armadura, así que hay que esquivar.

## Los 20 santuarios griegos

''' + table(['Santuario', 'Guardián', 'Peligro (1-10)', 'Arma'], [(N(f'dungeon.potz.{i}'), N('entity.potz.' + BOSS[i]), RANK[i] + 1, N('item.potz.' + next(a['id'] for a in arsenal.ARMS if a['src'] == BOSS[i]))) for i in range(50, 70)]) + '''
## Cómo vencer a cada jefe

El mismo consejo aparece en la Crónica, en la misión de cada jefe.

''' + table(['Jefe', 'Epíteto', 'Consejo'], [(N('entity.potz.' + b), N(f'boss.potz.{b}.epithet'), N(f'boss.potz.{b}.tip')) for b in BOSS]) + '''
## Armas y varitas

Todas tienen habilidad con clic derecho. El primer golpe de cada habilidad hace, como mínimo, el daño del arma, y cuentan sus encantamientos. Hiere a monstruos y a lo que tengas apuntado; una mascota o un aldeano que pase cerca no recibe daño.

Las habilidades pesadas (martillos, meteoros, explosiones) abren cráteres en terreno natural. Nunca rompen cofres, construcciones ni mazmorras. Se apaga con `/gamerule potz:ability_craters false`.

Con pico o a mano se rompe cualquier bloque, también en ruinas y reinos. En los reinos solo resisten el altar de salida y el suelo de la entrada y del centro, y sigue sin poderse construir.

''' + table(['Arma', 'Nivel', 'Habilidad'], [(N('item.potz.' + a), tier[a] + 1, N(f'item.potz.{a}.ability')) for a in sorted(arms, key=tier.get)]) + '''
## Armaduras

''' + table(['Set', 'Bono con las 4 piezas'], [(N(f'item.potz.{s}_chestplate').replace('Pechera ', '').capitalize(), N('set.potz.' + s).replace('Set: ', '')) for s in sets]) + '''
## Adornos

Se aplican en la mesa de herrería con la plantilla (cofres de ruinas y jefes; se duplican con 7 materiales de ruina y un diamante). Como material sirven los de siempre y también los lingotes de ruina y las esencias, que potencian el efecto. Los de arma valen para espadas y hachas normales.

''' + table(['Adorno de armadura', 'Efecto'], [(t[1], t[4]) for t in trims.ARMOR]) + '\n' + table(['Adorno de arma', 'Efecto'], [(t[1], t[4]) for t in trims.WEAPON]) + f'''
## Criaturas

{", ".join(N('entity.potz.' + m) for m in mobs)}.

## Comandos útiles

```
/locate structure potz:minotaur_labyrinth
/summon potz:architect
/give @s potz:altar_core
```

Identificadores: {", ".join('`' + s + '`' for s in SITES)}.
''' + old[old.index('\n## Desarrollo'):]
open(ROOT + '/README.md', 'w', encoding='utf-8').write(txt); print(len(txt), len(mobs), len(BOSS), len(arms), len(sets), len(Q))
