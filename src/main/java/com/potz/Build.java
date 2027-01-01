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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Construcción voxel generada por tools/generate.py. Celda 0 = conservar terreno. */
public final class Build {
	/** Las construcciones pesan varios MB: se sueltan solas si falta memoria. */
	private static final Map<String, java.lang.ref.SoftReference<Build>> CACHE = new ConcurrentHashMap<>();
	private static final Map<String, Meta> META = new ConcurrentHashMap<>();
	/** Medidas, sin cargar los bloques. */
	public record Meta(int w, int h, int d, int ground) { }
	public final int w, h, d, ground;
	final Cell[] palette;
	private final short[] cells;

	/** {@code kind}: 0 bloque, 'c' cofre, 's' generador, 'a' altar. */
	record Cell(char kind, BlockState state, String arg) { }

	public static Build get(String name) { var r = CACHE.get(name); Build b = r == null ? null : r.get(); if (b == null) synchronized (CACHE) { r = CACHE.get(name); b = r == null ? null : r.get(); if (b == null) CACHE.put(name, new java.lang.ref.SoftReference<>(b = new Build(name))); } return b; }
	public static Meta meta(String name) {
		return META.computeIfAbsent(name, n -> { try (InputStream raw = Build.class.getResourceAsStream("/potz/builds/" + n + ".dat"); DataInputStream in = new DataInputStream(new GZIPInputStream(raw))) {
			JsonObject o = JsonParser.parseString(new String(in.readNBytes(in.readInt()), StandardCharsets.UTF_8)).getAsJsonObject(); var s = o.getAsJsonArray("size"); return new Meta(s.get(0).getAsInt(), s.get(1).getAsInt(), s.get(2).getAsInt(), o.get("ground").getAsInt());
		} catch (Exception e) { throw new IllegalStateException("Construcción ilegible: " + n, e); } });
	}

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
		BlockState b = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK, s, false).blockState();
		if (b.hasProperty(BlockStateProperties.PERSISTENT)) b = b.setValue(BlockStateProperties.PERSISTENT, true); // hojas de decorado: no se pudren
		return new Cell('b', b, null);
	}

	Cell at(int x, int y, int z) { return this.palette[this.cells[(x * this.d + z) * this.h + y]]; }
}
