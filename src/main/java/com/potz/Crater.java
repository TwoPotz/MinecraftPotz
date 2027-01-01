package com.potz;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;

/** Boquetes de las habilidades pesadas: solo terreno natural, nunca cofres, construcciones ni ruinas. */
final class Crater {
	static final GameRule<Boolean> RULE = GameRuleBuilder.forBoolean(true).category(GameRuleCategory.PLAYER).buildAndRegister(Potz.id("ability_craters"));
	private static final TagKey<Block> SOFT = TagKey.create(Registries.BLOCK, Potz.id("crater"));
	private static final TagKey<Structure> RUINS = TagKey.create(Registries.STRUCTURE, Potz.id("dungeons"));
	private Crater() { }
	static void register() { }

	/** Abre un cráter de radio {@code r} con cascotes. Si allí no se puede romper, los cascotes salen igual, sin tocar un bloque. */
	static void open(ServerLevel l, Player p, Vec3 c, double r) {
		List<Integer> bits = new ArrayList<>(); if (p instanceof ServerPlayer sp && p.mayBuild() && l.getGameRules().get(RULE) && Realms.of(l) < 0 && !Tower.in(l) && !Siege.near(l, BlockPos.containing(c))) {
			int n = (int) Math.ceil(r); BlockPos o = BlockPos.containing(c.x, c.y - .5, c.z); List<BlockPos> dig = new ArrayList<>();
			for (int y = 2; y >= -n; y--) for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) { double k = Math.sqrt(x * x + z * z + (y > 0 ? 0 : y * y * 3.2)) + l.getRandom().nextDouble() * .9; if (k > r) continue; BlockPos q = o.offset(x, y, z); if (breakable(l, sp, q)) dig.add(q); }
			for (BlockPos q : dig) { BlockState s = l.getBlockState(q); if (s.isAir() || held(l, q)) continue; if (Ward.safe(l, q)) continue; if (bits.size() < 26 && !s.canBeReplaced()) bits.add(Block.getId(s)); if (l.getRandom().nextInt(3) == 0) Block.dropResources(s, l, q); l.setBlock(q, Blocks.AIR.defaultBlockState(), 3); }
		}
		if (bits.size() < 6) rubble(l, c, r); else Vfx.debris(l, c.add(0, .3, 0), .55 + r * .16, bits.stream().mapToInt(i -> i).toArray());
	}
	/** Solo cascotes a la vista, del material del suelo. */
	static void rubble(ServerLevel l, Vec3 c, double r) {
		int n = (int) Math.min(18, 6 + r * 2); int[] s = new int[n]; int k = 0; for (int i = 0; i < n; i++) { double a = l.getRandom().nextDouble() * 6.283, q = l.getRandom().nextDouble() * r * .7; BlockPos o = BlockPos.containing(c.x + Math.cos(a) * q, c.y - .3, c.z + Math.sin(a) * q); BlockState b = l.getBlockState(o); if (b.isAir()) b = l.getBlockState(o.below()); if (!b.isAir() && b.getFluidState().isEmpty()) s[k++] = Block.getId(b); }
		Vfx.debris(l, c.add(0, .3, 0), .5 + r * .13, java.util.Arrays.copyOf(s, k));
	}
	private static boolean breakable(ServerLevel l, ServerPlayer p, BlockPos q) {
		BlockState s = l.getBlockState(q); if (s.isAir() || s.hasBlockEntity() || !s.getFluidState().isEmpty() || !(s.is(SOFT) || s.canBeReplaced())) return false;
		for (Direction d : Direction.values()) if (!l.getFluidState(q.relative(d)).isEmpty()) return false; // no abre paso a agua ni lava
		return l.mayInteract(p, q) && !l.structureManager().getStructureWithPieceAt(q, RUINS).isValid() && PlayerBlockBreakEvents.BEFORE.invoker().beforeBlockBreak(l, p, q, s, null);
	}
	/** Algo que no es terreno se apoya encima: se deja en su sitio. */
	private static boolean held(ServerLevel l, BlockPos q) { BlockState up = l.getBlockState(q.above()); return !up.isAir() && !up.is(SOFT) && !up.canBeReplaced(); }
}
