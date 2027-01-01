package com.potz;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Cura 5 corazones al instante y limpia veneno y marchitamiento. */
public class Elixir extends Item {
	public Elixir(Properties p) { super(p); }

	@Override
	public InteractionResult use(Level level, Player p, InteractionHand hand) {
		ItemStack s = p.getItemInHand(hand); if (p.getHealth() >= p.getMaxHealth()) return InteractionResult.PASS;
		if (level instanceof ServerLevel l) { p.heal(10); p.removeEffect(MobEffects.WITHER); p.removeEffect(MobEffects.POISON); Fx.effect(p, MobEffects.REGENERATION, 80, 1); Fx.burst(l, ParticleTypes.HEART, p.position().add(0, 1.4, 0), 8, .4, 0); l.playSound(null, p.blockPosition(), SoundEvents.GENERIC_DRINK.value(), SoundSource.PLAYERS, 1, 1.2f); p.getCooldowns().addCooldown(s, 160); s.consume(1, p); }
		return InteractionResult.SUCCESS;
	}
}
