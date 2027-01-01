# Cincuenta Ruinas


Este repositorio incluye además un proyecto aparte: el [port de Furniture Mod: Refurbished a 26.3](port/GUIA.md), en `port/`.
Mod de Fabric para **Minecraft 26.3**: 150 criaturas (70 jefes, más uno secreto), 50 ruinas con 50 reinos, 20 santuarios griegos, 99 armas y varitas, 23 armaduras, 18 adornos y 693 misiones. Está pensado para que el netherite completo no baste.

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

Se ajusta en `config/potz.json` y se aplica con `/potz reload`.

## Hordas

De noche, y también dentro de las ruinas, puede encontrarte una horda: varias oleadas temáticas con capitán y premio. Hay 16. El **Cuerno de Horda** llama a una cuando quieras.

## Las 50 ruinas

| # | Ruina | Reino | Jefe | Peligro (1-10) |
|---|---|---|---|---|
| 1 | Cripta Olvidada | El Cementerio Invertido | Guardián de la Cripta | 1 |
| 2 | Colmena de la Tejedora | El Telar Carmesí | Reina Tejedora | 2 |
| 3 | Templo Sepultado | El Reloj del Eclipse | Faraón Carmesí | 3 |
| 4 | Ciudadela de Escarcha | La Ola que Nunca Cayó | Rey Glacial | 4 |
| 5 | Santuario del Fango | La Flor Ahogada | Madre del Fango | 5 |
| 6 | Bastión de la Tormenta | El Ojo del Huracán | Señor de la Tormenta | 6 |
| 7 | Minas de Obsidiana | La Palma del Titán | Coloso de Obsidiana | 7 |
| 8 | Forja Infernal | La Fragua de la Estrella | Señor de la Forja | 8 |
| 9 | Catedral de Almas | El Coro Hecho Añicos | Archilich | 9 |
| 10 | Trono del Vacío | El Iris del Devorador | Devorador del Vacío | 10 |
| 11 | Abadía de los Faroles | La Luna de las Polillas | Abad de las Polillas | 1 |
| 12 | Galeón Varado | El Mar Embotellado | Almirante Ahogado | 1 |
| 13 | Corte Micelial | El Cosmos de Esporas | Rey de las Esporas | 1 |
| 14 | Molino del Relojero | Dentro del Reloj | La Relojera | 2 |
| 15 | Campos del Espantapájaros | La Cosecha sin Fin | Rey de la Cosecha | 2 |
| 16 | Palacio de Ámbar | El Corazón de Ámbar | Emperatriz de la Miel | 2 |
| 17 | Teatro de Marionetas | El Último Acto | El Titiritero | 2 |
| 18 | Acueducto Roto | El Río Invertido | La Reina Anguila | 2 |
| 19 | Fauces del Gusano | La Garganta | Gusano de las Dunas | 3 |
| 20 | Observatorio del Astrónomo | El Planetario | El Astrónomo Ciego | 3 |
| 21 | Pirámide de Cristal | La Sala de los Espejos | El Reflejo | 3 |
| 22 | Biblioteca Congelada | La Tormenta de Papel | La Bibliotecaria | 3 |
| 23 | Cementerio de Mamuts | La Tundra de la Aurora | El Mamut Primigenio | 4 |
| 24 | Cabeza del Ídolo | El Dosel de Jade | Ídolo de Jade | 4 |
| 25 | Templo de la Serpiente Emplumada | El Cielo de Plumas | La Serpiente Emplumada | 4 |
| 26 | Pagoda de los Mil Filos | El Cerezo del Vacío | General Oni | 4 |
| 27 | Faro Abisal | La Fosa de Medianoche | El Rape Colosal | 5 |
| 28 | Ciudadela de Coral | La Cúpula del Arrecife | Matriarca de Coral | 5 |
| 29 | Grieta Geoda | El Prisma | Dragón de Geoda | 5 |
| 30 | Colina del Verdugo | El Cadalso | Verdugo sin Cabeza | 5 |
| 31 | Hospital de la Peste | La Vena Infectada | Doctor de la Peste | 6 |
| 32 | Coliseo de Hierro | La Grada de Mármol | Campeón Invicto | 6 |
| 33 | Ancla del Cielo | La Caída de la Ballena | La Ballena Celeste | 6 |
| 34 | Caja de Música | La Nana | Bailarina de Porcelana | 6 |
| 35 | Osario del Dragón | El Cielo del Dragón | Dragón Óseo | 7 |
| 36 | Ópera Carmesí | El Telón de Carne | La Diva | 7 |
| 37 | Jardín Retorcido | El Jardín Colgado | El Jardinero | 7 |
| 38 | Órgano de Basalto | El Coro del Volcán | Organista de Basalto | 7 |
| 39 | Castillo de la Luna Sangrienta | La Luna Sangrienta | El Conde | 8 |
| 40 | Bóveda del Usurero | El Mar de Oro | Tirano Dorado | 8 |
| 41 | Tren de Ceniza | La Vía sin Fin | El Maquinista | 8 |
| 42 | Puerta de los Titanes | El Pasillo de las Puertas | Titán del Umbral | 8 |
| 43 | Nido de la Nebulosa | La Nebulosa | Manta Nebular | 9 |
| 44 | La Escalera Imposible | La Geometría Rota | El Geómetra | 9 |
| 45 | Palacio de la Memoria | El Campo de Rostros | Reina sin Rostro | 9 |
| 46 | Tablero de los Dioses | Jaque Mate | El Rey Negro | 9 |
| 47 | Corazón de Sculk | El Latido | El Corazón Eco | 9 |
| 48 | Ruina del Último Minuto | El Último Segundo | El Cronófago | 10 |
| 49 | Tumba del Sol | La Corona Solar | El Sol Muerto | 10 |
| 50 | La Mesa del Arquitecto | El Plano Maestro | El Arquitecto | 10 |

Los jefes tienen fases, tope de daño por golpe y más vida por cada jugador en la arena. Parte de su daño es **ruina**: ignora la armadura, así que hay que esquivar.

## Los 20 santuarios griegos

| Santuario | Guardián | Peligro (1-10) | Arma |
|---|---|---|---|
| Laberinto del Minotauro | Minotauro | 4 | Labrys del Minotauro |
| Jardín de Medusa | Medusa | 5 | Cabeza de Medusa |
| Ciénaga de Lerna | Hidra de Lerna | 6 | Colmillos de Hidra |
| Cueva del Cíclope | Polifemo | 4 | Garrote de Polifemo |
| Oráculo de Delfos | Pitón | 5 | Trípode de Delfos |
| Embarcadero del Estigia | Caronte | 6 | Remo de Caronte |
| Torre de Ícaro | Ícaro Caído | 5 | Plumas de Ícaro |
| Arrecife de las Sirenas | Parténope | 5 | Lira de la Sirena |
| Cámara de Pandora | Pandora | 7 | Caja de Pandora |
| Escalinata del Olimpo | Eco de Zeus | 9 | Rayo de Zeus |
| Pozo del Tártaro | Cerbero | 8 | Cadena de Cerbero |
| Guarida de Nemea | León de Nemea | 4 | Garras de Nemea |
| Fundición de Talos | Talos | 7 | Martillo de Talos |
| Telar de Aracne | Aracne | 5 | Huso de Aracne |
| Caballo de Troya | Sombra de Odiseo | 6 | Arco de Odiseo |
| Los Hombros de Atlas | Atlas | 8 | Globo de Atlas |
| Arboleda de Quirón | Quirón | 4 | Arco de Quirón |
| Cubil de la Quimera | Quimera | 7 | Báculo de la Quimera |
| Umbral de la Esfinge | Esfinge | 6 | Tablilla de la Esfinge |
| Santuario de Poseidón | Escila | 8 | Tridente de Poseidón |

## Cómo vencer a cada jefe

El mismo consejo aparece en la Crónica, en la misión de cada jefe.

| Jefe | Epíteto | Consejo |
|---|---|---|
| Guardián de la Cripta | El que cerró la tumba por dentro | Cuando gira se forma un anillo de huesos: pégate a él, el centro es seguro. |
| Reina Tejedora | Madre de ocho mil hijas | Limpia primero las crías y no pares: brota bajo tus pies al desenterrarse. |
| Faraón Carmesí | El sol que nunca se pone | Al detener el tiempo deja una condena a tus pies: guarda fuerzas para salir en cuanto se reanude. |
| Rey Glacial | Corona del último invierno | Tras alzar la guardia hiela todo a su alrededor menos el centro: acércate en vez de huir. |
| Madre del Fango | La que traga aldeas | Si se detiene a sanar, golpéala sin descanso: con poco daño rompes la cura y queda aturdida. |
| Señor de la Tormenta | Voz de todos los truenos | No te juntes con tus aliados: sus golpes saltan en cadena de uno a otro. |
| Coloso de Obsidiana | La montaña que camina | Aguanta su cadena de anillos en la fase final: al acabar queda agotado y es tu momento. |
| Señor de la Forja | Martillo del mundo viejo | Lleva resistencia al fuego y sal de sus surcos hacia un lado, nunca hacia atrás. |
| Archilich | Mil almas en una garganta | Rompe la línea de visión con un pilar cuando te drene: sin verte no se cura. |
| Devorador del Vacío | El hambre antes de la luz | En el Juicio solo hay un refugio: corre a la cúpula verde antes de que se cierre el anillo. |
| Abad de las Polillas | Devoto de la última llama | En la fase final solo se respira dentro del círculo verde: síguelo aunque dejes de pegar. |
| Almirante Ahogado | Capitán de lo que se hundió | Su ancla viaja en línea recta: apártate a un lado en cuanto veas la marca. |
| Rey de las Esporas | El bosque que piensa | Se regenera sin parar salvo cuando arde: préndele fuego. |
| La Relojera | La que da cuerda al mundo | Cuando brille el reloj a sus pies, no gastes golpes: volverá a la vida que tenía. |
| Rey de la Cosecha | Siega todo lo que crece | Sus guadañas van y vuelven: no te relajes tras el primer pase. |
| Emperatriz de la Miel | Dulce trono, largo aguijón | La miel del suelo te clava en el sitio: pelea siempre sobre piso limpio. |
| El Titiritero | Todos los hilos llevan a su mano | Si te ata un hilo, quédate dentro del círculo: alejarte del nudo hiere y te arrastra. |
| La Reina Anguila | Relámpago bajo el agua | Espera a que se apaguen sus orbes para acercarte y no te detengas bajo los rayos. |
| Gusano de las Dunas | El desierto tiene dientes | Bajo la arena es invulnerable: corre, esquiva la marca y golpea cuando emerja. |
| El Astrónomo Ciego | El que mira sin ojos | La estrella gigante tarda en caer: sal de su círculo sin perder tiempo en atacar. |
| El Reflejo | Tu propia mano en tu contra | Devuelve flechas y proyectiles: pelea cuerpo a cuerpo. |
| La Bibliotecaria | Silencio, o será eterno | Borra tus pociones y se cura con ellas: no las bebas todas al empezar. |
| El Mamut Primigenio | Pisa y nace un valle | En la fase final embiste seis veces seguidas y queda exhausto: esquiva y luego castígalo. |
| Ídolo de Jade | El dios que nadie recuerda | De frente su piedra frena parte del daño: atácalo por la espalda y no lo mires a los ojos. |
| La Serpiente Emplumada | Cielo con escamas | Sus pasadas trazan una línea recta: crúzala hacia un lado, no corras por ella. |
| General Oni | Mil filos y ninguna duda | Cuando brille en guardia no lo golpees: contesta. Espera a que baje el sable. |
| El Rape Colosal | La única luz del abismo | Su luz tira mucho menos de quien no la ve: ponte tras un muro hasta que se apague. |
| Matriarca de Coral | El arrecife es su cuerpo | Sus púas hieren a quien la toca: pelea con arco o varita, siempre a distancia. |
| Dragón de Geoda | Corazón de cristal, alma de filo | Mira el suelo: siembra minas brillantes que solo estallan si las pisas. |
| Verdugo sin Cabeza | Aún busca su última cabeza | Sus tajos pegan más cuanta menos vida te queda: cúrate pronto, no al final. |
| Doctor de la Peste | La cura es peor | Préndele fuego para frenar su regeneración y no pelees dentro de sus charcos. |
| Campeón Invicto | Nunca ha oído un abucheo | Su escudo cubre el frente: rodéalo tras cada embestida. |
| La Ballena Celeste | La que sostiene las nubes | Cuando salte, sal del círculo: cada caída de la serie es más ancha que la anterior. |
| Bailarina de Porcelana | Baila hasta romperte | Pégate a ella en los anillos y aléjate en el giro que los cierra: siempre sigue ese compás. |
| Dragón Óseo | Murió y no hizo caso | Tras los pilares te encierra en una jaula: no toques el anillo y sal del centro en cuanto desaparezca. |
| La Diva | Nadie sale antes del último acto | Rompe la línea de visión: sin verte no puede drenarte y su canto apenas tira. |
| El Jardinero | Poda a los que crecen torcidos | Cambia de lugar contigo y ambos sitios estallan: muévete justo después del intercambio. |
| Organista de Basalto | Música que derrite la piedra | Sus anillos se abren del centro hacia fuera: entra en el que acaba de estallar. |
| El Conde | Anfitrión de la noche sin fin | Si se detiene a rehacerse, hazle mucho daño enseguida: lo interrumpes y queda aturdido. |
| Tirano Dorado | Todo tiene precio, incluso tú | Aléjate cuando gire a tu lado: agarra a quien tenga cerca y lo lanza por los aires. |
| El Maquinista | Próxima parada: ninguna | Embiste varias veces seguidas en línea recta: apártate de la vía, no retrocedas por ella. |
| Titán del Umbral | Llave y cerradura del mundo | No gastes la carrera contra su tirón: guárdala para salir de su círculo cuando cese. |
| Manta Nebular | Nada donde nacen los soles | Después de atraerte viene un golpe en círculo: corre hacia fuera en cuanto ceda el tirón. |
| El Geómetra | Dos rectas que sí se cruzan | Devuelve los proyectiles y su tablero alterna casillas: pisa la que acaba de estallar. |
| Reina sin Rostro | Olvidó su rostro y quiere el tuyo | Aparta la vista cuando avise la mirada y vigila tu mano: te cambia el arma empuñada. |
| El Rey Negro | Mueve último y gana | Sus rayos van en cruz y luego en diagonal: quédate entre ambos y pasa tras el primero. |
| El Corazón Eco | Late y el mundo se apaga | Salta las ondas de su latido: tras la serie final queda agotado y puedes castigarlo. |
| El Cronófago | Se comió el día de mañana | Golpea donde estabas hace un instante: no te detengas ni vuelvas sobre tus pasos. |
| El Sol Muerto | Brilla de pura rabia | Resistencia al fuego y paciencia: gira en el mismo sentido que sus rayos. |
| El Arquitecto | Dibujó tu final hace siglos | Su Juicio deja un solo refugio verde: tenlo siempre como prioridad sobre atacar. |
| Minotauro | Ningún hilo lleva de vuelta | Embiste tres veces seguidas: esquiva de lado y contesta después de la tercera. |
| Medusa | No le sostengas la mirada | Cuando avise la mirada, dale la espalda: solo petrifica a quien la observa. |
| Hidra de Lerna | Corta una y verás | Se regenera salvo cuando arde: préndele fuego y no dejes que se rehaga. |
| Polifemo | Un solo ojo, demasiada puntería | Lanza rocas a quien huye y agarra a quien se pega: rodéalo a media distancia. |
| Pitón | Respira bajo el oráculo | Golpea donde estabas hace un momento y luego se entierra: nunca te detengas. |
| Caronte | Acepta monedas o almas | Su remo engancha en línea recta: hazte a un lado o acabarás en la barca. |
| Ícaro Caído | Cayó y sigue ardiendo | Tras su serie de caídas queda agotado en el suelo: reserva ahí tus mejores golpes. |
| Parténope | La última canción del mar | Su canto arrastra mucho menos a quien está fuera de su vista: cúbrete tras una columna. |
| Pandora | Una rendija bastó | Nunca repite un orden: lee las marcas del suelo y guarda aire para la cúpula verde. |
| Eco de Zeus | Lo que queda de un dios | Sepárate de tus aliados y, en su Juicio, corre a una de las dos cúpulas verdes. |
| Cerbero | Tres cabezas, una sola salida | Muerde con una cabeza tras otra en línea recta: rodéalo en vez de retroceder. |
| León de Nemea | Piel que ningún filo abre | De frente su piel frena casi todo el daño: golpéalo por la espalda. |
| Talos | Bronce con sangre de fuego | Es lento y su frente aguanta: gira a su espalda y no pises su rastro ardiente. |
| Aracne | Tejió mejor que una diosa | Si te ata a un nudo, no tires: quédate en el círculo hasta que el hilo se suelte. |
| Sombra de Odiseo | Nadie, hijo de nadie | Hay copias, minas y una guardia que contesta: ataca solo cuando no esté brillando. |
| Atlas | Cansado de cargar el cielo | Deja caer tres cielos seguidos y queda agotado: esquívalos y aprovecha. |
| Quirón | Maestro de todos los héroes | No huyas en línea recta de sus flechas y, si se detiene a sanar, interrúmpelo a golpes. |
| Quimera | Tres bestias y un solo enojo | Escupe fuego en tres surcos: colócate entre ellos y cuidado con el veneno que sigue. |
| Esfinge | Responde o arrodíllate | En su acertijo corre al color de la respuesta correcta: es el único lugar seguro. |
| Escila | Seis cuellos y un remolino | Tras el remolino golpea lo que tiene pegado: sal del borde en cuanto deje de tirar. |

## Armas y varitas

Todas tienen habilidad con clic derecho. El primer golpe de cada habilidad hace, como mínimo, el daño del arma, y cuentan sus encantamientos. Hiere a monstruos y a lo que tengas apuntado; una mascota o un aldeano que pase cerca no recibe daño.

Las habilidades pesadas (martillos, meteoros, explosiones) abren cráteres en terreno natural. Nunca rompen cofres, construcciones ni mazmorras. Se apaga con `/gamerule potz:ability_craters false`.

Con pico o a mano se rompe cualquier bloque, también en ruinas y reinos. En los reinos solo resisten el altar de salida y el suelo de la entrada y del centro, y sigue sin poderse construir.

| Arma | Nivel | Habilidad |
|---|---|---|
| Espada Ósea | 1 | Tajo Vampírico: golpea en cono y cura parte del daño |
| Daga de la Tejedora | 1 | Salto Letal: te lanza hacia delante y envenena al aterrizar |
| Guadaña del Segador | 1 | Torbellino: corta todo a tu alrededor |
| Varita de Ascuas | 1 | Bola de Fuego: estalla al impactar |
| Farol de las Polillas | 1 | Polillas de Luz: seis te rodean y se lanzan solas |
| Ancla Oxidada | 1 | Levar Anclas: trae a todos los de delante a tus pies |
| Báculo Micelial | 1 | Nube de Esporas: envenena la zona durante 6 s |
| Hoja Glacial | 2 | Marea Helada: ola que congela en línea recta |
| Báculo de Escarcha | 2 | Ráfaga Glacial: cinco esquirlas en abanico |
| Varita de Miel | 2 | Enjambre Pegajoso: siete gotas que clavan al suelo |
| Varita Mecánica | 2 | Engranajes: tres ruedas que rebotan en las paredes |
| Pluma de Tinta | 2 | Borrón: ciega en cono y te vuelve invisible |
| Caduceo de Hermes | 2 | Alivio: cura a tu grupo y da velocidad |
| Aguja del Reloj | 2 | Rebobinar: vuelves a donde estabas hace 4 s con la vida de entonces |
| Hoz de la Cosecha | 2 | Siega: la hoja vuela y regresa |
| Aguijón de la Emperatriz | 2 | Mil Picaduras: tres estocadas en carrera |
| Cruceta del Titiritero | 2 | Hilos: ata hasta seis enemigos y los hace chocar |
| Látigo Anguila | 2 | Descarga: relámpago que salta entre siete cuerpos |
| Labrys del Minotauro | 2 | Embestida: carga en línea recta y corneas |
| Garrote de Polifemo | 2 | Peñasco: lanza una roca enorme |
| Trípode de Delfos | 2 | Profecía: siete golpes caen donde el enemigo va a estar |
| Garras de Nemea | 2 | Piel Impenetrable: absorbes daño y rasgas alrededor |
| Huso de Aracne | 2 | Tapiz: una red que atrapa y desgarra |
| Arco de Quirón | 2 | Lección: nueve flechas en abanico |
| Lanza de la Tormenta | 3 | Juicio: rayo donde miras (30 bloques) |
| Martillo del Trueno | 3 | Terremoto: aplasta y lanza por los aires |
| Cetro del Faraón | 3 | Prisión de Arena: ciega y ralentiza a todos cerca |
| Varita de Marea | 3 | Maremoto: un muro de agua arrastra todo por delante |
| Vara de Jade | 3 | Mirada del Ídolo: rayo continuo que sigue tu vista |
| Varita de Porcelana | 3 | Nana Rota: nueve notas que rebotan |
| Abanico del Vendaval | 3 | Tornado: avanza y levanta todo a su paso |
| Varita Estelar | 3 | Constelación: siete estrellas que persiguen |
| Colmillo del Gusano | 3 | Devorar Tierra: te hundes ileso y emerges en erupción |
| Astrolabio | 3 | Órbita: cinco planetas giran a tu alrededor 8 s |
| Hoja del Reflejo | 3 | Espejo: devuelve proyectiles y golpes durante 4 s |
| El Libro en Blanco | 3 | Página al Azar: uno de seis conjuros |
| Incensario de Miasma | 3 | Contagio: una plaga que salta de cuerpo en cuerpo |
| Gladius Invicto | 3 | Ovación: fuerza II, velocidad y resistencia 8 s, y un golpe de arena |
| Cuerno de Ballena | 3 | Canto Celeste: lanza por los aires a todos en 12 bloques |
| Abanico de la Bailarina | 3 | Pirueta: 4 s girando, nada te toca de frente |
| Cabeza de Medusa | 3 | Petrificar: convierte en piedra a quien tengas delante |
| Colmillos de Hidra | 3 | Nueve Mordiscos: ráfaga venenosa |
| Remo de Caronte | 3 | Travesía: una corriente de almas arrastra y drena |
| Plumas de Ícaro | 3 | Alzar el Vuelo: te elevas y planeas dejando fuego |
| Lira de la Sirena | 3 | Canto: los enemigos caminan hacia ti sin defenderse |
| Arco de Odiseo | 3 | Doce Anillos: una flecha lo atraviesa todo |
| Tablilla de la Esfinge | 3 | Acertijo: tres bendiciones al azar |
| Mandoble Infernal | 4 | Muro de Fuego: tres olas ígneas |
| Guadaña de Almas | 4 | Cosecha: roba vida a todo lo que te rodea |
| Báculo de Meteoros | 4 | Meteoro: cae donde apuntas |
| Vara de Sangre | 4 | Pacto: pagas 2 corazones y lanzas nueve lanzas que te curan |
| Maza de Colmillo | 4 | Estampida: cargas arrasando y congelando |
| Máscara del Ídolo | 4 | Ojos Abiertos: dos rayos que petrifican |
| Lanza Quetzal | 4 | Picado: subes al cielo y caes donde miras |
| Mil Filos | 4 | Iai: cortas a seis enemigos en un parpadeo |
| Cráneo del Dragón | 4 | Aliento: chorro de fuego verde mientras apuntas |
| Batuta Carmesí | 4 | Crescendo: cinco telones de sangre barren el frente |
| Tijeras del Jardinero | 4 | Poda: raíces clavan a todos y los cortan tres veces |
| Tubo del Órgano | 4 | Acorde: tres anillos de lava cada vez mayores |
| Estoque del Conde | 4 | Beso de Sangre: atraviesas a tu presa y bebes |
| Mano de Midas | 4 | Usura: cincuenta monedas como metralla |
| Silbato del Maquinista | 4 | Expreso: un tren fantasma cruza 34 bloques |
| Llave del Umbral | 4 | Puertas: cinco portales disparan a donde miras |
| Caja de Pandora | 4 | Calamidad: nunca sabes qué va a salir |
| Cadena de Cerbero | 4 | Tres Cabezas: fuego, alma y vacío en abanico |
| Martillo de Talos | 4 | Bronce Fundido: onda sísmica y charcos de metal |
| Globo de Atlas | 4 | Peso del Cielo: eleva a todos y los aplasta |
| Báculo de la Quimera | 4 | Tres Naturalezas: fuego, veneno y embestida |
| Tridente de Poseidón | 4 | Seis Bocas: remolino que devora y maremoto |
| Pica del Centinela | 4 | Guardia: 3 s con un 40 % menos de daño; quien se te eche encima se ensarta. +60 % de daño a jefes |
| Grilletes del Carcelero | 4 | Presidio: ata al suelo hasta a seis; los esbirros no se mueven en 5 s. +60 % de daño a jefes |
| Kris del Rastreador | 4 | Marca: a los 3 s detona con parte del daño que la presa haya sufrido. +60 % de daño a jefes |
| Estandarte de la Marea | 4 | Plantar Estandarte: 8 s en los que tu grupo se cura y sufre un 35 % menos de daño. +60 % de daño a jefes |
| Arbalesta del Defecto | 4 | Punto Débil: un virote pesado; en la cabeza pega el doble y quiebra la postura. +60 % de daño a jefes |
| Luna Segadora | 4 | Última Luna: cuanta menos vida le quede a la presa, más hondo corta. +60 % de daño a jefes |
| Hoja del Vacío | 5 | Paso del Vacío: te teletransporta tras el objetivo y golpea |
| Báculo del Colapso | 5 | Colapso: atrae y tritura a los enemigos |
| Filo del Devorador | 5 | Horizonte de Sucesos: corte expansivo de 12 bloques que devora vida |
| Cetro Solar | 5 | Ocaso: un sol cae donde miras |
| Diapasón Sónico | 5 | Estampido: atraviesa muros y criaturas |
| Caña del Abismo | 5 | Señuelo: atrae a todos a la luz y la luz muerde |
| Tridente del Arrecife | 5 | Arrecife: columnas de coral en abanico |
| Hacha Geoda | 5 | Siembra: diez cristales que estallan al pisarlos |
| Última Sentencia | 5 | Ejecución: triple daño a quien tenga menos de un tercio de vida |
| Orbe Nebular | 5 | Supernova: treinta estrellas caen en 14 bloques |
| Compás del Geómetra | 5 | Teselado: el suelo estalla en cuadrícula |
| Máscara sin Rostro | 5 | Olvido: durante 5 s nadie recuerda que existes |
| Cetro de la Reina | 5 | Dama: ocho rayos en todas las direcciones |
| Tambor del Eco | 5 | Latido: cuatro pulsos que atraviesan armaduras |
| El Segundo Robado | 5 | Alto: el tiempo se detiene 4 s para todos menos para ti |
| Lanza del Sol Muerto | 5 | Mediodía: rayo solar continuo de 28 bloques |
| Pluma del Arquitecto | 5 | Plano Maestro: cuadrícula, columnas y jaula a la vez |
| Rayo de Zeus | 5 | Fulgor: siete relámpagos en cadena |
| Mazo Rompeguardias | 5 | Quebranto: un mazazo que destroza la postura de los jefes. +100 % de daño a jefes |
| Hoja Égida | 5 | Contragolpe: si te golpean en el primer segundo, lo anulas todo, ruina incluida, y devuelves un tajo triple. +100 % de daño a jefes |
| Vara del Bastión | 5 | Barrera: cúpula de 6 s que borra proyectiles y quita al grupo un 65 % de todo daño. +100 % de daño a jefes |
| Orbe del Reloj de Arena | 5 | Arena Lenta: 6 s en los que proyectiles y enemigos cercanos van a cámara lenta. +100 % de daño a jefes |
| Mangual del Mediodía | 5 | Tres Soles: dos vueltas abrasadoras y un mazazo que rompe la postura. +100 % de daño a jefes |
| Gong Resonante | 5 | Resonancia: 3 s absorbiendo el 80 % de cada golpe, y luego los devuelve en una onda. +100 % de daño a jefes |

## Armaduras

| Set | Bono con las 4 piezas |
|---|---|
| Ósea | +4 corazones y robo de vida 5% |
| De escarcha | inmune al frío y ralentiza a quien te golpea |
| De tormenta | velocidad II y rayo en cadena al golpear |
| Infernal | inmune al fuego, +25% de daño |
| Del vacío | +10 corazones, 35% menos daño de las ruinas, caída lenta al agacharte |
| De cera | visión nocturna y tus golpes prenden fuego |
| De ámbar | inmune al veneno y regeneración por debajo de media vida |
| De relojería | prisa II y las habilidades recargan un 30% antes |
| De tinta | invisible al agacharte |
| De hoplita | 35% menos daño de frente |
| De coral | respiras bajo el agua, nadas como un delfín y devuelves daño |
| De jade | resistencia I, +6 de dureza e inamovible |
| De porcelana | 20% de probabilidad de esquivar cualquier golpe |
| Del vendaval | velocidad, gran salto y sin daño de caída |
| Estelar | Set de mago: +35% de daño con habilidades |
| Carmesí | 12% de robo de vida y +30% de daño con poca vida |
| Solar | inmune al fuego y abrasas a quien se acerque |
| Del eco | +6 corazones y al recibir daño liberas una onda sónica |
| Del vigía | 40% menos daño de jefes. Las criaturas cercanas brillan, y sus ataques con aviso y proyectiles te hacen otro 40% menos |
| Del sanador | 40% menos daño de jefes. Cerca de uno curas 1 corazón por segundo a tu grupo, 2 a los malheridos, y quitas veneno y marchitamiento |
| Del duelista | 40% menos daño de jefes. Agáchate justo antes de un golpe para esquivarlo y ganar 8 s de velocidad y +50% de daño |
| Del baluarte | 50% menos daño de jefes, +5 corazones y nada te empuja. Cada 60 s sobrevives a un golpe mortal |
| Del cazajefes | 50% menos daño de jefes. Junto a uno pegas un 20% más, y otro 2% por segundo de pelea hasta el 60% |

## Adornos

Se aplican en la mesa de herrería con la plantilla (cofres de ruinas y jefes; se duplican con 7 materiales de ruina y un diamante). Como material sirven los de siempre y también los lingotes de ruina y las esencias, que potencian el efecto. Los de arma valen para espadas y hachas normales.

| Adorno de armadura | Efecto |
|---|---|
| Laberinto | +1 de armadura por pieza |
| Constelación | +4% de poder de habilidades por pieza |
| Escamas | +1 de dureza por pieza |
| Tempestad | +3% de velocidad por pieza |
| Runas | Habilidades un 4% más rápidas por pieza |
| Zarzas | Devuelve 1,5 de daño por pieza |
| Solar | +3% de daño por pieza |
| Abismo | +1,5 de vida por pieza |
| Engranajes | +4% de velocidad de ataque por pieza |
| Laurel | Cura lentamente; más con cada pieza |

| Adorno de arma | Efecto |
|---|---|
| Colmillo | Los golpes hacen sangrar |
| Llama | Los golpes prenden y queman más |
| Escarcha | Los golpes congelan y ralentizan |
| Arco Voltaico | La descarga salta a tres enemigos |
| Sifón | Recuperas parte del daño |
| Gravedad | Atrae a los enemigos cercanos al golpeado |
| Eco | El golpe se repite medio segundo después |
| Arcano | Habilidad más fuerte y más rápida |

## Criaturas

Acechador de la Cripta, Segador Óseo, Bruto Sepulcral, Rata Pestilente, Tejedora, Cría de Tejedora, Lobo Terrible, Ent Espinoso, Espectro de Arena, Escarabajo Acorazado, Caballero Glacial, Sombra Gélida, Acechador del Pantano, Hechicera del Fango, Arpía de la Tormenta, Gólem de la Tormenta, Reptador Profundo, Centinela de Cristal, Sabueso Ígneo, Bruto Magmático, Segador de Almas, Caballero Infernal, Caminante del Vacío, Ojo del Vacío, Polilla de Farol, Monje de Cera, Marinero Ahogado, Cangrejo Cañón, Micónido, Soldado de Hojalata, Espantapájaros, Diablillo Calabaza, Avispa de Ámbar, Marioneta, Bufón, Gusano de Arena, Acólito Estelar, Caballero de Cristal, Necrófago de Tinta, Mamut Glacial, Guardián de Jade, Raptor Emplumado, Ronin Errante, Yeti, Dionea Gigante, Buzo Abisal, Medusa de Tormenta, Escarabajo Geoda, Verdugo, Médico de la Peste, Sanguijuela Gigante, Gladiador, Muñeca de Porcelana, Gárgola, Mímico, Guiverno Óseo, Murciélago Vampiro, Mago de Sangre, Acechador Distorsionado, Gigante de Basalto, Bruto Dorado, Genio de Fuego, Serpiente de Lava, Vigía del Umbral, Sin Rostro, Peón, Caballo Negro, Aullador de Sculk, Paradoja, Fragmento de Sol, Aprendiz del Arquitecto, Hoplita, Sátiro, Dríade, Centauro, Empusa, Espartos, Sirena, Ave del Estínfalo, Petrificado.

## Comandos útiles

```
/locate structure potz:minotaur_labyrinth
/summon potz:architect
/give @s potz:altar_core
```

Identificadores: `forgotten_crypt`, `weaver_hive`, `buried_temple`, `frost_citadel`, `mire_sanctum`, `storm_spire`, `obsidian_mines`, `infernal_forge`, `soul_cathedral`, `void_throne`, `lantern_abbey`, `sunken_galleon`, `mushroom_court`, `clockwork_mill`, `scarecrow_fields`, `amber_palace`, `puppet_theater`, `broken_aqueduct`, `worm_maw`, `star_dome`, `glass_pyramid`, `frozen_library`, `mammoth_graveyard`, `jade_head`, `serpent_temple`, `blade_pagoda`, `abyss_lighthouse`, `coral_citadel`, `geode_rift`, `gallows_hill`, `plague_hospital`, `iron_colosseum`, `sky_anchor`, `music_box`, `dragon_ossuary`, `crimson_opera`, `warped_garden`, `basalt_organ`, `blood_keep`, `gold_vault`, `ash_train`, `titan_gate`, `nebula_nest`, `impossible_stair`, `memory_palace`, `chess_board`, `sculk_heart`, `last_minute`, `sun_tomb`, `architect_table`, `minotaur_labyrinth`, `gorgon_garden`, `lernaean_marsh`, `cyclops_cave`, `oracle_of_delphi`, `styx_ferry`, `icarus_tower`, `siren_reef`, `pandora_vault`, `olympus_stair`, `tartarus_pit`, `nemean_den`, `talos_foundry`, `arachne_loom`, `trojan_horse`, `atlas_shoulders`, `chiron_grove`, `chimera_peak`, `sphinx_riddle`, `poseidon_shrine`.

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
