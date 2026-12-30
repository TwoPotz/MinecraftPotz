package com.potz;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.GZIPInputStream;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Construcción voxel generada por tools/generate.py. Celda 0 = conservar terreno. */
public final class Build {
	private static final Map<String, Build> CACHE = new ConcurrentHashMap<>();
	public final int w, h, d, ground;
	final Cell[] palette;
	private final short[] cells;

	/** {@code kind}: 0 bloque, 'c' cofre, 's' generador, 'a' altar. */
	record Cell(char kind, BlockState state, String arg) { }

	public static Build get(String name) { return CACHE.computeIfAbsent(name, Build::new); }

	private Build(String name) {
		try (InputStream raw = Build.class.getResourceAsStream("/potz/builds/" + name + ".dat"); DataInputStream in = new DataInputStream(new ByteArrayInputStream(new GZIPInputStream(raw).readAllBytes()))) {
			byte[] head = in.readNBytes(in.readInt()); JsonObject o = JsonParser.parseString(new String(head, StandardCharsets.UTF_8)).getAsJsonObject(); var s = o.getAsJsonArray("size");
			this.w = s.get(0).getAsInt(); this.h = s.get(1).getAsInt(); this.d = s.get(2).getAsInt(); this.ground = o.get("ground").getAsInt();
			var p = o.getAsJsonArray("palette"); this.palette = new Cell[p.size()]; for (int i = 0; i < this.palette.length; i++) this.palette[i] = parse(p.get(i).getAsString());
			this.cells = new short[this.w * this.h * this.d]; int at = 0; while (at < this.cells.length) { short id = in.readShort(); int n = in.readUnsignedShort(); java.util.Arrays.fill(this.cells, at, at + n, id); at += n; }
		} catch (Exception e) { throw new IllegalStateException("Construcción ilegible: " + name + " (" + e.getMessage() + ")", e); }
	}

	private static Cell parse(String s) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		if (s.isEmpty()) return null;
		if (s.charAt(0) == '!') {
			String[] a = s.substring(1).split(":");
			return switch (a[0]) {
				case "chest" -> new Cell('c', Blocks.CHEST.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.byName(a[2])), a[1]);
				case "spawner" -> new Cell('s', Blocks.SPAWNER.defaultBlockState(), a[1]);
				case "altar" -> new Cell('a', Content.ALTAR.defaultBlockState().setValue(Altar.REALM, Integer.parseInt(a[1])).setValue(Altar.CHARGED, true), a[1]);
				default -> throw new IllegalArgumentException(s);
			};
		}
		return new Cell('b', BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK, s, false).blockState(), null);
	}

	Cell at(int x, int y, int z) { return this.palette[this.cells[(x * this.d + z) * this.h + y]]; }
}
