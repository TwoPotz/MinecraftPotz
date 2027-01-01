# Furniture Mod: Refurbished en Minecraft 26.3 (Fabric)

Port no oficial. Aquí solo hay parches y scripts; no se redistribuyen assets de MrCrayfish
("All Rights Reserved"). Los recursos salen de tu copia del jar original. Úsalo para ti y
no publiques los jar compilados.

## Compilar

Requisitos: git, python3, JDK 25 en `JAVA_HOME` y acceso a los repositorios Maven.

```bash
./build.sh /ruta/refurbished_furniture-fabric-26.2-1.0.25.jar
```

En `dist/` quedan los dos jar. Cópialos a `mods/` junto con Fabric API para 26.3
(Fabric Loader 0.19.5 o superior).

## Limitaciones

- Solo Fabric. NeoForge no está portado.
- Sin integración con JEI ni CraftTweaker.
- Sin datagen: recetas, advancements y loot tables se convierten desde el jar (`convert_data.py`).

## Regenerar los parches

Tras cambiar código en los árboles de trabajo (Furniture sobre `origin/26.2`, Framework sobre
`multiloader/26.3`; Framework sin commits propios):

```bash
python3 -I regen_patches.py /ruta/MrCrayfishFurnitureMod-Refurbished /ruta/Framework
```

No modifica esos árboles. Filtra el código de prueba, actualiza `patches/bases.env` y se
detiene si detecta restos de depuración. Si cambias el conversor de JSON, cópialo a
`convert_data.py`.
