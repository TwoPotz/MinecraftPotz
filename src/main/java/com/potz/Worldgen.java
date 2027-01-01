package com.potz;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/** Coloca los monumentos en el mundo y los escenarios en los reinos. */
public final class Worldgen {
	/** Ruinas (0-49) y mitos (50-69), en el orden que guardan las estructuras. */
	public static final List<String> DUNGEONS = Ruins.ALL.stream().map(Ruins.Site::id).toList();
	static final int NETHER_FLOOR = 34;
	/** Chunks libres de ruinas alrededor del origen del mundo. */
	static final int HOME = 20;
	public static StructureType<Dungeon> DUNGEON;
	static StructurePieceType PIECE;

	private Worldgen() { }

	static void register() {
		Camp.register();
		DUNGEON = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Potz.id("dungeon"), () -> Dungeon.CODEC);
		PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, Potz.id("dungeon"), (StructurePieceType.ContextlessType) Piece::new);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Potz.id("realm"), RealmFeature.CODEC);
	}

	public static final class Dungeon extends Structure {
		public static final MapCodec<Dungeon> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(settingsCodec(i), Codec.intRange(0, 69).fieldOf("dungeon").forGetter(d -> d.index)).apply(i, Dungeon::new));
		final int index; public int index() { return this.index; }
		Dungeon(StructureSettings settings, int index) { super(settings); this.index = index; }

		@Override
		protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
			Ruins.Site site = Ruins.get(this.index); Build.Meta b = Build.meta(site.id());
			// alrededor del punto de aparición no hay ruinas: ahí se levanta la primera casa
			if (site.dim() == 0 && Math.max(Math.abs(c.chunkPos().x()), Math.abs(c.chunkPos().z())) < HOME) return Optional.empty();
			if (Config.get().ruin_density < 1 && new java.util.Random(c.seed() ^ c.chunkPos().pack() * 0x9E3779B97F4A7C15L).nextDouble() > Config.get().ruin_density) return Optional.empty();
			// descarta pronto los biomas ajenos: medir el terreno es lo caro
			if (!c.couldStructureExistInColumn(c.chunkPos().getMiddleBlockX(), c.chunkPos().getMiddleBlockZ(), site.nether() ? NETHER_FLOOR : 50, site.nether() ? NETHER_FLOOR : 150)) return Optional.empty();
			Rotation rot = Rotation.getRandom(c.random()); boolean turn = rot == Rotation.CLOCKWISE_90 || rot == Rotation.COUNTERCLOCKWISE_90; int w = turn ? b.d() : b.w(), d = turn ? b.w() : b.d();
			int cx = c.chunkPos().getMiddleBlockX(), cz = c.chunkPos().getMiddleBlockZ(), x0 = cx - w / 2, z0 = cz - d / 2, floor;
			if (site.nether()) floor = NETHER_FLOOR;
			else {
				int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE, sum = 0; for (int i = 0; i < 9; i++) { int h = c.chunkGenerator().getFirstFreeHeight(x0 + w * (1 + i % 3 * 2) / 6, z0 + d * (1 + i / 3 * 2) / 6, Heightmap.Types.OCEAN_FLOOR_WG, c.heightAccessor(), c.randomState()); min = Math.min(min, h); max = Math.max(max, h); sum += h; }
				if (site.end()) { if (max < 40) return Optional.empty(); floor = Math.min(max + 22, 150); }
				else { floor = Math.max(sum / 9, c.chunkGenerator().getSeaLevel()); if (max - min > (site.kind().equals("steep") ? 60 : site.myth() ? 24 : 26) || min < c.chunkGenerator().getSeaLevel() - 14) return Optional.empty(); }
			}
			int y0 = Math.max(floor - b.ground(), c.heightAccessor().getMinY() + 1);
			return Optional.of(new GenerationStub(new BlockPos(cx, y0 + b.ground(), cz), p -> p.addPiece(new Piece(this.index, rot, x0, y0, z0))));
		}

		@Override public StructureType<?> type() { return DUNGEON; }
	}

	public static final class Piece extends StructurePiece {
		private final int index; private final Rotation rot;

		public Piece(int index, Rotation rot, int x, int y, int z) { super(PIECE, 0, box(Build.meta(DUNGEONS.get(index)), rot, x, y, z)); this.index = index; this.rot = rot; }
		Piece(CompoundTag tag) { super(PIECE, tag); this.index = tag.getIntOr("Dungeon", 0); this.rot = Rotation.values()[tag.getIntOr("Rot", 0)]; }
		private static BoundingBox box(Build.Meta b, Rotation r, int x, int y, int z) { boolean t = r == Rotation.CLOCKWISE_90 || r == Rotation.COUNTERCLOCKWISE_90; return new BoundingBox(x, y, z, x + (t ? b.d() : b.w()) - 1, y + b.h() - 1, z + (t ? b.w() : b.d()) - 1); }
		@Override protected void addAdditionalSaveData(StructurePieceSerializationContext c, CompoundTag tag) { tag.putInt("Dungeon", this.index); tag.putInt("Rot", this.rot.ordinal()); }

		@Override
		public void postProcess(WorldGenLevel level, StructureManager sm, ChunkGenerator gen, RandomSource random, BoundingBox chunk, ChunkPos cp, BlockPos ref) {
			Build b = Build.get(DUNGEONS.get(this.index)); BoundingBox bb = this.getBoundingBox(); BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(); boolean nether = Ruins.get(this.index).nether(), end = Ruins.get(this.index).end(); int gy = bb.minY() + b.ground;
			double hx = (bb.maxX() - bb.minX()) / 2.0, hz = (bb.maxZ() - bb.minZ()) / 2.0;
			for (int x = Math.max(bb.minX(), chunk.minX()); x <= Math.min(bb.maxX(), chunk.maxX()); x++) for (int z = Math.max(bb.minZ(), chunk.minZ()); z <= Math.min(bb.maxZ(), chunk.maxZ()); z++) {
				int rx = x - bb.minX(), rz = z - bb.minZ(), lx, lz;
				switch (this.rot) { case CLOCKWISE_90 -> { lx = rz; lz = b.d - 1 - rx; } case CLOCKWISE_180 -> { lx = b.w - 1 - rx; lz = b.d - 1 - rz; } case COUNTERCLOCKWISE_90 -> { lx = b.w - 1 - rz; lz = rx; } default -> { lx = rx; lz = rz; } }
				int edge = Math.min(Math.min(rx, bb.maxX() - bb.minX() - rx), Math.min(rz, bb.maxZ() - bb.minZ() - rz)); double q = Math.hypot((rx - hx) / hx, (rz - hz) / hz); int base = -1;
				for (int y = 0; y < b.h; y++) {
					int wy = bb.minY() + y; if (wy > level.getMaxY()) break; pos.set(x, wy, z); Build.Cell c = b.at(lx, y, lz);
					if (c == null) { // despeja la colina o la roca del Nether, con talud hacia los bordes
						if (end || wy < gy) continue; int over = wy - gy;
						if (nether ? wy < 122 && q < 1.02 && over < (b.h - b.ground) * Math.sqrt(Math.max(0, 1.05 - q * q)) : over >= Math.max(0, 9 - edge) + (q > 1 ? 3 : 0)) { if (!level.getBlockState(pos).isAir()) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2); }
						continue;
					}
					if (base < 0) base = y;
					place(level, pos, c, this.rot, random, "chests/" + DUNGEONS.get(this.index));
				}
				if (!end && base >= 0 && base <= b.ground + 1) foundation(level, pos, x, bb.minY() + base, z, nether);
			}
		}

		/** Prolonga la base hasta tocar suelo firme para que nada flote en pendientes. */
		private static void foundation(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z, boolean nether) {
			BlockState base = level.getBlockState(pos.set(x, y, z)); if (base.isAir() || !base.canOcclude() || base.hasBlockEntity()) return;
			for (int i = 1; i <= 40; i++) { pos.set(x, y - i, z); if (pos.getY() <= level.getMinY()) return; BlockState s = level.getBlockState(pos); if (s.canOcclude() && s.getFluidState().isEmpty() && !s.is(net.minecraft.tags.BlockTags.LEAVES) && !s.is(net.minecraft.tags.BlockTags.LOGS)) return; level.setBlock(pos, i == 1 ? base : (nether ? Blocks.BLACKSTONE : Blocks.COBBLED_DEEPSLATE).defaultBlockState(), 2); }
		}
	}

	static void place(WorldGenLevel level, BlockPos pos, Build.Cell c, Rotation rot, RandomSource random, String loot) {
		BlockState s = rot == Rotation.NONE ? c.state() : c.state().rotate(rot);
		level.setBlock(pos, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE);
		if (!s.getFluidState().isEmpty() && s.liquid()) return;
		if (c.kind() == 'c') RandomizableContainer.setBlockEntityLootTable(level, random, pos, ResourceKey.create(Registries.LOOT_TABLE, Potz.id(loot)));
		else if (c.kind() == 's' && level.getBlockEntity(pos) instanceof SpawnerBlockEntity e) e.setEntityId(Content.MOBS.get(c.arg()), random);
	}

	/** Un reino completo: cada chunk copia su porción. El centro de la arena queda en x=0, z=0. */
	public record RealmFeature(int realm) implements Feature {
		public static final MapCodec<RealmFeature> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Codec.intRange(0, 49).fieldOf("realm").forGetter(RealmFeature::realm)).apply(i, RealmFeature::new));
		@Override public MapCodec<RealmFeature> codec() { return CODEC; }

		@Override
		public boolean place(WorldGenLevel level, ChunkGenerator gen, RandomSource random, BlockPos origin) {
			Build b = null; Build.Meta m = Build.meta(Realms.NAMES.get(this.realm)); int cx = origin.getX() & ~15, cz = origin.getZ() & ~15, ox = m.w() / 2, oz = m.d() / 2; BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(); boolean any = false;
			if (cx > ox || cz > oz || cx + 16 < -ox || cz + 16 < -oz) return false; b = Build.get(Realms.NAMES.get(this.realm));
			for (int x = Math.max(cx, -ox); x < Math.min(cx + 16, b.w - ox); x++) for (int z = Math.max(cz, -oz); z < Math.min(cz + 16, b.d - oz); z++) for (int y = 0; y < b.h; y++) { Build.Cell c = b.at(x + ox, y, z + oz); if (c != null && !c.state().isAir()) { any = true; Worldgen.place(level, pos.set(x, y, z), c, Rotation.NONE, random, "chests/realm_" + Spec.BOSSES.get(this.realm)); } }
			return any;
		}
	}
}
