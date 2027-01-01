# MinecraftPotz

**[Español](#español) · [English](#english)**

---

## Español

Port no oficial de [MrCrayfish's Furniture Mod: Refurbished](https://github.com/MrCrayfish/MrCrayfishFurnitureMod-Refurbished)
(1.0.25, Minecraft 26.2) a **Minecraft 26.3 sobre Fabric**. No está afiliado ni respaldado por MrCrayfish.

El repositorio contiene **solo parches y scripts**. No incluye el mod, sus assets ni binarios:
para compilar necesitas tu propia copia del jar original.

### Requisitos

| Para jugar | Versión |
|---|---|
| Minecraft | 26.3 |
| Fabric Loader | 0.19.5 o superior |
| Fabric API | para 26.3 (probado con 0.160.6+26.3) |
| Framework (dependencia del mod) | 0.13.27+26.3 (lo genera `build.sh`) |

| Para compilar | |
|---|---|
| Herramientas | bash, git, python3 |
| Java | JDK 25 en `JAVA_HOME` |
| Red | GitHub y repositorios Maven de Fabric y Maven Central |
| Archivo | `refurbished_furniture-fabric-26.2-1.0.25.jar` original |

Probado en Linux. En Windows habría que usar Git Bash o WSL; no está probado.

### Compilar

```bash
git clone https://github.com/TwoPotz/MinecraftPotz.git
```

```bash
cd MinecraftPotz/port
```

```bash
./build.sh /ruta/refurbished_furniture-fabric-26.2-1.0.25.jar
```

El resultado queda en `port/dist/`:

- `refurbished_furniture-fabric-1.0.25+26.3.jar`
- `framework-fabric-0.13.27+26.3.jar`

Para repetir la compilación, borra antes `port/work/`.

### Instalar

1. Haz una copia de seguridad de tus mundos.
2. Instala Fabric Loader para 26.3.
3. Copia en `mods/` los dos jar y Fabric API.
4. Arranca el juego. Si falla, revisa `logs/latest.log` y `crash-reports/`.

En un servidor, los tres jar van también en la carpeta `mods/` del servidor (no se ha probado
con un servidor de producción).

### Qué hace `build.sh`

1. Clona Framework y Furniture Mod desde GitHub, en los commits fijados en `patches/bases.env`.
2. Aplica los parches.
3. Extrae de tu jar los recursos que el código fuente no trae.
4. Adapta JSON y shaders al formato de 26.3.
5. Compila ambos mods.

### Cambios principales del port

| Área (26.3) | Adaptación |
|---|---|
| Renderizado | Nuevas clases `renderpearl`, render passes y firma de `LevelRenderer` |
| Shaders | `#include`, extensión `GL_ARB_separate_shader_objects` y `layout(location = N)` |
| Combustible | `FuelValues` eliminado; se usa el componente `COOKING_FUEL` |
| Bloques | Codecs de bloque eliminados |
| Entrada | Constantes GLFW sustituidas por `InputConstants` |
| Datos | Nuevo formato de advancements y loot tables |
| Modelos | `"shade": false` sustituido por `shade_direction_override` |

### Estado

**Probado** en un cliente 26.3 con renderizado por software (sin GPU): carga de mundo, mixins,
colocación de muebles, generador con combustible, lámpara alimentada, cables y área de alimentación.

**Sin probar:** interfaces (computadora, mesa de trabajo, buzón, etc.), animaciones de
herramientas, parrilla cocinando, backend OpenGL, shaders de Iris e instalación real con GPU.

**No incluido:** NeoForge, integración con JEI y CraftTweaker, y datagen.

El área de alimentación casi no se ve desde su centro: el radio por defecto es de 80 bloques y el
shader la desvanece con la distancia. Acércate al borde.

### Estructura

```text
port/
├── build.sh               compila todo
├── extract_resources.py   copia los recursos desde tu jar
├── convert_data.py        adapta JSON y shaders a 26.3
├── regen_patches.py       regenera los parches tras cambiar código
└── patches/               parches y commits base
```

Para modificar el port, consulta [port/README.md](port/README.md).

### Licencias y uso

- Código de Furniture Mod: MIT, © MrCrayfish.
- Assets de Furniture Mod: **All Rights Reserved** (`ASSETS_LICENSE` del proyecto original).
- Framework: LGPL-2.1, © MrCrayfish.

Usa los jar compilados solo para ti. **No los publiques ni los redistribuyas.** Los errores de este
port no deben reportarse al autor original.

---

## English

Unofficial port of [MrCrayfish's Furniture Mod: Refurbished](https://github.com/MrCrayfish/MrCrayfishFurnitureMod-Refurbished)
(1.0.25, Minecraft 26.2) to **Minecraft 26.3 on Fabric**. Not affiliated with or endorsed by MrCrayfish.

This repository contains **only patches and scripts**. It ships no mod, assets or binaries:
you need your own copy of the original jar to build it.

### Requirements

| To play | Version |
|---|---|
| Minecraft | 26.3 |
| Fabric Loader | 0.19.5 or newer |
| Fabric API | for 26.3 (tested with 0.160.6+26.3) |
| Framework (mod dependency) | 0.13.27+26.3 (built by `build.sh`) |

| To build | |
|---|---|
| Tools | bash, git, python3 |
| Java | JDK 25 in `JAVA_HOME` |
| Network | GitHub, the Fabric Maven and Maven Central |
| File | the original `refurbished_furniture-fabric-26.2-1.0.25.jar` |

Tested on Linux. On Windows you would need Git Bash or WSL; untested.

### Build

```bash
git clone https://github.com/TwoPotz/MinecraftPotz.git
```

```bash
cd MinecraftPotz/port
```

```bash
./build.sh /path/to/refurbished_furniture-fabric-26.2-1.0.25.jar
```

Output goes to `port/dist/`:

- `refurbished_furniture-fabric-1.0.25+26.3.jar`
- `framework-fabric-0.13.27+26.3.jar`

Delete `port/work/` before building again.

### Install

1. Back up your worlds.
2. Install Fabric Loader for 26.3.
3. Copy both jars and Fabric API into `mods/`.
4. Launch the game. If it fails, check `logs/latest.log` and `crash-reports/`.

On a server, the three jars also go in the server's `mods/` folder (not tested on a production server).

### What `build.sh` does

1. Clones Framework and Furniture Mod from GitHub at the commits pinned in `patches/bases.env`.
2. Applies the patches.
3. Extracts from your jar the resources missing from the source code.
4. Adapts JSON and shaders to the 26.3 format.
5. Builds both mods.

### Main porting changes

| Area (26.3) | Change |
|---|---|
| Rendering | New `renderpearl` classes, render passes and `LevelRenderer` signature |
| Shaders | `#include`, `GL_ARB_separate_shader_objects` extension and `layout(location = N)` |
| Fuel | `FuelValues` removed; uses the `COOKING_FUEL` component |
| Blocks | Block codecs removed |
| Input | GLFW constants replaced with `InputConstants` |
| Data | New advancement and loot table format |
| Models | `"shade": false` replaced with `shade_direction_override` |

### Status

**Tested** on a 26.3 client with software rendering (no GPU): world loading, mixins, furniture
placement, fuelled generator, powered lamp, cables and powerable area.

**Untested:** GUIs (computer, workbench, mailbox, etc.), tool animations, grill cooking, OpenGL
backend, Iris shaders and a real GPU install.

**Not included:** NeoForge, JEI and CraftTweaker integration, and datagen.

The powerable area is barely visible from its center: the default radius is 80 blocks and the
shader fades it with distance. Move closer to its edge.

### Layout

```text
port/
├── build.sh               builds everything
├── extract_resources.py   copies resources from your jar
├── convert_data.py        adapts JSON and shaders to 26.3
├── regen_patches.py       regenerates patches after code changes
└── patches/               patches and base commits
```

To modify the port, see [port/README.md](port/README.md) (Spanish).

### Licenses and use

- Furniture Mod code: MIT, © MrCrayfish.
- Furniture Mod assets: **All Rights Reserved** (`ASSETS_LICENSE` in the original project).
- Framework: LGPL-2.1, © MrCrayfish.

Use the built jars for yourself only. **Do not publish or redistribute them.** Do not report bugs
from this port to the original author.
