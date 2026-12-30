package com.potz;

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

/** Señala la mazmorra del capítulo actual: la del primer jefe que el jugador no ha vencido. */
public class RuinCompass extends Item {
	public RuinCompass(Properties p) { super(p); }

	@Override
	public InteractionResult use(Level level, Player who, InteractionHand hand) {
		if (!(level instanceof ServerLevel l) || !(who instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
		int n = 0; while (n < 9 && Quests.count(p, "kill:" + Spec.BOSSES.get(n)) > 0) n++;
		Component name = Component.translatable("dungeon.potz." + n); p.getCooldowns().addCooldown(p.getItemInHand(hand), 60);
		BlockPos at = l.findNearestMapStructure(TagKey.create(Registries.STRUCTURE, Potz.id(Worldgen.DUNGEONS.get(n))), p.blockPosition(), 40, false);
		if (at == null) { p.sendSystemMessage(Component.translatable("potz.compass.none", name, Component.translatable("potz.dim." + (n < 7 ? 0 : n < 9 ? 1 : 2)))); return InteractionResult.SUCCESS; }
		double dx = at.getX() - p.getX(), dz = at.getZ() - p.getZ(); int dir = Math.floorMod((int) Math.round(Math.atan2(-dx, dz) / (Math.PI / 4)), 8);
		p.sendSystemMessage(Component.translatable("potz.compass.found", name, (int) Math.hypot(dx, dz), Component.translatable("potz.dir." + dir), at.getX(), at.getZ()));
		Vec3 eye = p.getEyePosition().add(0, -.4, 0), d = new Vec3(dx, 0, dz).normalize(); Fx.repeat(l, null, 14, 1, i -> l.sendParticles(ParticleTypes.END_ROD, eye.x + d.x * (1 + i), eye.y, eye.z + d.z * (1 + i), 3, .05, .05, .05, .005)); Fx.sound(l, eye, SoundEvents.BEACON_ACTIVATE, .6f, 1.8f);
		return InteractionResult.SUCCESS;
	}
}
