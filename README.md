# Diez Ruinas

Mod de Fabric para **Minecraft 26.3**: 24 criaturas, 10 jefes, 10 monumentos, 10 reinos, 14 armas, 5 armaduras y 157 misiones. Está pensado para que el netherite completo no baste.

## Instalación

1. Java 25 y [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 o superior para 26.3.
2. Copia en `mods/` el jar de este mod y [Fabric API](https://modrinth.com/mod/fabric-api) 0.170.0+26.3 o superior.
3. En multijugador va en el servidor y en cada cliente.
4. Sirve en mundos ya creados, pero los monumentos solo salen en terreno sin explorar.

## Cómo se juega

Entras al mundo con la **Crónica de las Ruinas** (libro de misiones). El resto del camino:

1. Caza criaturas de noche: sueltan el material de su nivel (`4 material + 4 hierro/oro/etc. = lingote`; las recetas están en el libro del juego).
2. Usa la **Brújula de Ruinas**: señala la primera ruina cuyo jefe aún no has matado, con distancia y coordenadas.
3. Cruza el monumento. Tiene generadores, trampas y cofres cuyo botín depende de la dificultad.
4. Al final hay un **altar**. El monumento no es la mazmorra: es la puerta. Al tocar el altar se abre un reino con cielo y reglas propias, y ahí espera el jefe.
5. Si caes al vacío pierdes vida y vuelves a la arena. Al matar al jefe aparece su cofre y el altar te devuelve.
6. Para repetir un jefe, ofrece al altar un **Núcleo de Altar**. El Trono del Vacío exige haber matado a los otros nueve.

## Las diez ruinas

| # | Monumento | Dónde | Reino | Jefe | Peligro de la arena |
|---|---|---|---|---|---|
| 1 | Cripta Olvidada | Llanuras y bosques | El Cementerio Invertido | Guardián de la Cripta | Lápidas que caen del cielo invertido |
| 2 | Colmena de la Tejedora | Bosque oscuro, jungla, jardín pálido | El Telar Carmesí | Reina Tejedora | Hilos que bajan y te clavan al suelo |
| 3 | Templo Sepultado | Desierto, badlands, sabana | El Reloj del Eclipse | Faraón Carmesí | El tiempo se detiene al sonar la campana |
| 4 | Ciudadela de Escarcha | Biomas nevados | La Ola que Nunca Cayó | Rey Glacial | Quedarte quieto te congela |
| 5 | Santuario del Fango | Pantano y manglar | La Flor Ahogada | Madre del Fango | El polen envenena zonas del suelo |
| 6 | Bastión de la Tormenta | Montañas y colinas | El Ojo del Huracán | Señor de la Tormenta | El viento te empuja fuera de la arena |
| 7 | Minas de Obsidiana | Taiga, llanuras y sabana (bajo tierra) | La Palma del Titán | Coloso de Obsidiana | La mano se cierra: ondas que hay que saltar |
| 8 | Forja Infernal | Nether: páramos, basalto, bosque carmesí | La Fragua de la Estrella | Señor de la Forja | Llueve metal fundido |
| 9 | Catedral de Almas | Nether: valle de almas, bosque distorsionado | El Coro Hecho Añicos | Archilich | Las campanas trazan líneas de almas |
| 10 | Trono del Vacío | End exterior | El Iris del Devorador | Devorador del Vacío | El iris te arrastra al centro |

Los jefes tienen tres fases, tope de daño por golpe y más vida por cada jugador en la arena. Parte de su daño es **ruina**: ignora la armadura, así que hay que esquivar.

## Armas

Todas tienen habilidad con clic derecho.

| Arma | Nivel | Habilidad |
|---|---|---|
| Espada Ósea | 1 | Tajo Vampírico: golpea en cono y cura parte del daño |
| Daga de la Tejedora | 1 | Salto Letal: te lanza hacia delante y envenena al aterrizar |
| Guadaña del Segador | 1 | Torbellino: corta todo a tu alrededor |
| Hoja Glacial | 2 | Marea Helada: ola que congela en línea recta |
| Báculo de Escarcha | 2 | Ráfaga Glacial: cinco esquirlas en abanico |
| Lanza de la Tormenta | 3 | Juicio: rayo donde miras (30 bloques) |
| Martillo del Trueno | 3 | Terremoto: aplasta y lanza por los aires |
| Cetro del Faraón | 3 | Prisión de Arena: ciega y ralentiza a todos cerca |
| Mandoble Infernal | 4 | Muro de Fuego: tres olas ígneas |
| Guadaña de Almas | 4 | Cosecha: roba vida a todo lo que te rodea |
| Báculo de Meteoros | 4 | Meteoro: cae donde apuntas |
| Hoja del Vacío | 5 | Paso del Vacío: te teletransporta tras el objetivo y golpea |
| Báculo del Colapso | 5 | Colapso: atrae y tritura a los enemigos |
| Filo del Devorador | 5 | Horizonte de Sucesos: corte expansivo de 12 bloques que devora vida |

## Armaduras

| Set | Bono con las 4 piezas |
|---|---|
| Óseo | +4 corazones y robo de vida 5% |
| de Escarcha | inmune al frío y ralentiza a quien te golpea |
| de Tormenta | velocidad II y rayo en cadena al golpear |
| Infernal | inmune al fuego, +25% de daño |
| del Vacío | +10 corazones, 35% menos daño de las ruinas, caída lenta al agacharte |

## Criaturas

Acechador de la Cripta, Segador Óseo, Bruto Sepulcral, Rata Pestilente, Tejedora, Cría de Tejedora, Lobo Terrible, Ent Espinoso, Espectro de Arena, Escarabajo Acorazado, Caballero Glacial, Sombra Gélida, Acechador del Pantano, Hechicera del Fango, Arpía de la Tormenta, Gólem de la Tormenta, Reptador Profundo, Centinela de Cristal, Sabueso Ígneo, Bruto Magmático, Segador de Almas, Caballero Infernal, Caminante del Vacío, Ojo del Vacío.

## Comandos útiles

```
/locate structure potz:forgotten_crypt
/summon potz:void_devourer
/give @s potz:altar_core
```

Identificadores de los monumentos: `forgotten_crypt`, `weaver_hive`, `buried_temple`, `frost_citadel`, `mire_sanctum`, `storm_spire`, `obsidian_mines`, `infernal_forge`, `soul_cathedral`, `void_throne`.

## Desarrollo

```bash
./gradlew build
```

El jar queda en `build/libs/`. Texturas, modelos, monumentos, misiones y datos se generan con Python (requiere `numpy` y `pillow`):

```bash
python3 tools/generate.py
```

Pruebas dentro del juego, de servidor y de cliente (esta última hace capturas; `POTZ_TOUR` elige partes: `mobs`, `realms`, `dungeons`, `book`, `spawns`):

```bash
./gradlew runGameTest
```

```bash
./gradlew runClientGameTest
```
