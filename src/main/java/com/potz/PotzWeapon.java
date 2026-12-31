package com.potz;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Todas las armas. El clic derecho lanza su habilidad. */
public class PotzWeapon extends Item {
	private final String id; private final int cooldown;
	public PotzWeapon(Properties p, String id, int cooldown) { super(p); this.id = id; this.cooldown = cooldown; }

	@Override
	public InteractionResult use(Level level, Player p, InteractionHand hand) {
		if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
		ItemStack s = p.getItemInHand(hand);
		if (this.id.equals("weaver_dagger")) { Vec3 d = p.getLookAngle(); p.setDeltaMovement(d.x * 1.5, Math.max(.35, d.y * .9), d.z * 1.5); p.resetFallDistance(); }
		if (level instanceof ServerLevel l) { Arcana.cast(l, p, s, this.id); p.getCooldowns().addCooldown(s, (int) (this.cooldown * (SetBonus.has(p, "gear") ? .7 : 1) * Trims.haste(p) * (1 - Stats.of(p, "haste") / 100))); s.hurtAndBreak(2, p, EquipmentSlot.MAINHAND); }
		return InteractionResult.SUCCESS;
	}
}
