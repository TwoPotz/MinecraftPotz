package com.potz;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/** Campamento de cazadores: claro redondo con hoguera, cuatro tiendas de colores y su gente. */
public final class Camp extends Structure {
	public static final MapCodec<Camp> CODEC = simpleCodec(Camp::new);
	static StructureType<Camp> TYPE; static StructurePieceType PIECE; private static final int R = 13, H = 9;
	public Camp(StructureSettings s) { super(s); }
	static void register() { TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Potz.id("camp"), () -> CODEC); PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, Potz.id("camp"), (StructurePieceType.ContextlessType) Piece::new); }
	@Override public StructureType<?> type() { return TYPE; }
	@Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
		int x = c.chunkPos().getMiddleBlockX(), z = c.chunkPos().getMiddleBlockZ(), lo = 9999, hi = -9999, sum = 0; for (int i = 0; i < 9; i++) { int h = c.chunkGenerator().getFirstFreeHeight(x + (i % 3 - 1) * 10, z + (i / 3 - 1) * 10, Heightmap.Types.OCEAN_FLOOR_WG, c.heightAccessor(), c.randomState()); lo = Math.min(lo, h); hi = Math.max(hi, h); sum += h; }
		int y = sum / 9; if (hi - lo > 7 || lo < c.chunkGenerator().getSeaLevel()) return Optional.empty(); return Optional.of(new GenerationStub(new BlockPos(x, y, z), p -> p.addPiece(new Piece(x, y, z))));
	}

	static final class Piece extends StructurePiece {
		Piece(int x, int y, int z) { super(PIECE, 0, new BoundingBox(x - R, y - 1, z - R, x + R, y + H, z + R)); }
		Piece(CompoundTag t) { super(PIECE, t); }
		@Override protected void addAdditionalSaveData(StructurePieceSerializationContext c, CompoundTag t) { }

		private WorldGenLevel l; private BoundingBox clip; private int cx, cy, cz;
		private void put(int x, int y, int z, BlockState s) { BlockPos p = new BlockPos(this.cx + x, this.cy + y, this.cz + z); if (this.clip.isInside(p)) this.l.setBlock(p, s, 2); }
		private void put(int x, int y, int z, Block b) { this.put(x, y, z, b.defaultBlockState()); }

		@Override public void postProcess(WorldGenLevel level, StructureManager sm, ChunkGenerator gen, RandomSource rnd, BoundingBox chunk, ChunkPos cp, BlockPos ref) {
			this.l = level; this.clip = chunk; BoundingBox b = this.getBoundingBox(); this.cx = b.minX() + R; this.cy = b.minY() + 1; this.cz = b.minZ() + R;
			for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) { double d = Math.hypot(x, z); if (d > R + .3) continue; BlockPos q = new BlockPos(this.cx + x, this.cy, this.cz + z); if (!chunk.isInside(q)) continue; int noise = Math.floorMod(x * 73 + z * 151 + x * z * 7, 10);
				for (int y = 0; y < H; y++) if (y < H - Math.max(0, d - 9)) this.put(x, y, z, Blocks.AIR); boolean path = d < 4 || Math.abs(x) < 2 && z < 0 || Math.abs(Math.abs(x) - Math.abs(z)) < 1.5 && d < 9; this.put(x, -1, z, path ? noise < 6 ? Blocks.DIRT_PATH : noise < 8 ? Blocks.COARSE_DIRT : Blocks.GRAVEL : Blocks.GRASS_BLOCK);
				for (int i = 2; i < 14; i++) { BlockPos u = q.below(i); if (level.getBlockState(u).canOcclude()) break; level.setBlock(u, Blocks.DIRT.defaultBlockState(), 2); } }
			// hoguera con bancos
			for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) this.put(x, -1, z, Blocks.COBBLESTONE); this.put(0, 0, 0, Blocks.CAMPFIRE); for (Direction d : Direction.Plane.HORIZONTAL) for (int i = -1; i <= 1; i++) if (d != Direction.NORTH || i != 0) this.put(d.getStepX() * 3 + d.getStepZ() * i, 0, d.getStepZ() * 3 + d.getStepX() * i, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, d));
			// cuatro tiendas, una por oficio
			this.tent(-8, -7, 1, Blocks.WOOL.orange(), Blocks.WOOL.gray(), "smith"); this.tent(8, -7, -1, Blocks.WOOL.blue(), Blocks.WOOL.white(), "trader"); this.tent(-8, 6, 1, Blocks.WOOL.purple(), Blocks.WOOL.lightGray(), "scribe"); this.tent(8, 6, -1, Blocks.WOOL.green(), Blocks.WOOL.brown(), "tamer");
			// postes con farol y torre de vigía al fondo
			for (int[] p : new int[][] {{-3, -11}, {3, -11}, {-12, 0}, {12, 0}, {0, 11}}) { for (int y = 0; y < 3; y++) this.put(p[0], y, p[1], Blocks.SPRUCE_FENCE); this.put(p[0], 3, p[1], Blocks.LANTERN); }
			for (int i = 0; i < 4; i++) for (int y = 0; y < 5; y++) this.put(i % 2 * 3 - 1, y, 8 + i / 2 * 2, Blocks.SPRUCE_LOG); for (int x = -2; x <= 3; x++) for (int z = 7; z <= 11; z++) { this.put(x, 5, z, Blocks.SPRUCE_PLANKS); if (x == -2 || x == 3 || z == 7 || z == 11) this.put(x, 6, z, Blocks.SPRUCE_FENCE); } for (int y = 0; y < 6; y++) this.put(0, y, 7, Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)); for (int y = 0; y < 5; y++) this.put(0, y, 8, Blocks.SPRUCE_LOG); this.put(0, 6, 7, Blocks.AIR); this.put(1, 6, 9, Blocks.LANTERN);
			this.chest(-1, 6, 10, rnd);
		}
		private void chest(int x, int y, int z, RandomSource rnd) { BlockPos p = new BlockPos(this.cx + x, this.cy + y, this.cz + z); if (!this.clip.isInside(p)) return; this.l.setBlock(p, Blocks.CHEST.defaultBlockState(), 2); RandomizableContainer.setBlockEntityLootTable(this.l, rnd, p, ResourceKey.create(Registries.LOOT_TABLE, Potz.id("chests/camp"))); }
		/** Tienda a dos aguas de 5x6 abierta hacia el centro ({@code f}: hacia dónde mira en x). */
		private void tent(int x, int z, int f, Block a, Block b, String job) {
			for (int i = -3; i <= 3; i++) for (int k = -2; k <= 2; k++) { int top = 4 - Math.abs(k); if (Math.abs(k) == 2) { this.put(x + i, 0, z + k, Math.floorMod(i, 2) == 0 ? a : b); this.put(x + i, 1, z + k, Math.floorMod(i, 2) == 0 ? a : b); } this.put(x + i, top, z + k, Math.floorMod(i, 2) == 0 ? a : b); this.put(x + i, -1, z + k, Blocks.SPRUCE_PLANKS); }
			int back = x - 3 * f; for (int k = -1; k <= 1; k++) for (int y = 0; y < 4 - Math.abs(k); y++) this.put(back, y, z + k, b); this.put(x, 3, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
			Block[] goods = switch (job) { case "smith" -> new Block[] {Content.block("ruin_forge"), Blocks.SMITHING_TABLE, Blocks.BLAST_FURNACE}; case "trader" -> new Block[] {Blocks.BARREL, Blocks.EMERALD_BLOCK, Blocks.BARREL}; case "scribe" -> new Block[] {Blocks.BOOKSHELF, Blocks.CARTOGRAPHY_TABLE, Blocks.BOOKSHELF}; default -> new Block[] {Blocks.HAY_BLOCK, Blocks.HAY_BLOCK, Blocks.TARGET}; }; for (int k = 0; k < 3; k++) this.put(back + f, 0, z + k - 1, goods[k]);
			BlockPos p = new BlockPos(this.cx + x + f, this.cy, this.cz + z); if (this.clip.isInside(p)) { Townsfolk t = Townsfolk.TYPES.get(job).create(this.l.getLevel(), EntitySpawnReason.STRUCTURE); if (t != null) { t.snapTo(p.getX() + .5, p.getY(), p.getZ() + .5, f > 0 ? -90 : 90, 0); t.yBodyRot = t.yHeadRot = t.getYRot(); this.l.addFreshEntityWithPassengers(t); } }
		}
	}
}
