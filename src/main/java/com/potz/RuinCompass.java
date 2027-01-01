package com.potz;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Señala la mazmorra del capítulo actual: la ruina más fácil que quede por conquistar en esta dimensión; agachado, el mito griego. */
public class RuinCompass extends Item {
	public RuinCompass(Properties p) { super(p); }

	/** El lugar pendiente de menor rango que exista en esta dimensión; si no queda ninguno aquí, el siguiente en general. */
	private static int next(ServerPlayer p, int from, int to) {
		int dim = p.level().dimension() == Level.NETHER ? 1 : p.level().dimension() == Level.END ? 2 : 0, best = -1, score = Integer.MAX_VALUE;
		for (int i = from; i < to; i++) { Ruins.Site s = Ruins.get(i); if (Quests.count(p, "kill:" + s.boss()) > 0) continue; int v = s.rank() * 100 + i + (s.dim() == dim ? 0 : 100000); if (v < score) { score = v; best = i; } }
		return best < 0 ? from + p.getRandom().nextInt(to - from) : best;
	}

	/** Última respuesta por dimensión y lugar: buscar una estructura rara puede congelar el servidor varios segundos. */
	private record Found(BlockPos from, BlockPos at) { }
	private static final Map<ServerLevel, Map<Integer, Found>> FOUND = new WeakHashMap<>();
	private static BlockPos find(ServerLevel l, int n, BlockPos from) {
		var m = FOUND.computeIfAbsent(l, k -> new HashMap<>()); Found f = m.get(n); if (f != null && f.from.closerThan(from, f.at == null ? 800 : 250)) return f.at;
		BlockPos at = l.findNearestMapStructure(TagKey.create(Registries.STRUCTURE, Potz.id(Ruins.get(n).id())), from, 40, false); m.put(n, new Found(from, at)); return at;
	}

	@Override
	public InteractionResult use(Level level, Player who, InteractionHand hand) {
		if (!(level instanceof ServerLevel l) || !(who instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
		boolean myth = p.isShiftKeyDown(); int n = myth ? next(p, Ruins.COUNT, Ruins.ALL.size()) : next(p, 0, Ruins.COUNT);
		Component name = Component.translatable("dungeon.potz." + n); p.getCooldowns().addCooldown(p.getItemInHand(hand), 60);
		BlockPos at = find(l, n, p.blockPosition());
		if (at == null) { p.sendSystemMessage(Component.translatable("potz.compass.none", name, Component.translatable("potz.dim." + Ruins.get(n).dim()))); return InteractionResult.SUCCESS; }
		double dx = at.getX() - p.getX(), dz = at.getZ() - p.getZ(); int dir = Math.floorMod((int) Math.round(Math.atan2(-dx, dz) / (Math.PI / 4)), 8);
		p.sendSystemMessage(Component.translatable("potz.compass.found", name, (int) Math.hypot(dx, dz), Component.translatable("potz.dir." + dir), at.getX(), at.getZ()));
		Vec3 eye = p.getEyePosition().add(0, -.4, 0), d = new Vec3(dx, 0, dz).normalize(); Fx.repeat(l, null, 14, 1, i -> l.sendParticles(ParticleTypes.END_ROD, eye.x + d.x * (1 + i), eye.y, eye.z + d.z * (1 + i), 3, .05, .05, .05, .005)); Fx.sound(l, eye, SoundEvents.BEACON_ACTIVATE, .6f, 1.8f);
		return InteractionResult.SUCCESS;
	}
}
