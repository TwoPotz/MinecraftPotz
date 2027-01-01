package com.potz;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;

/**
 * Un conjuro en marcha: con qué arma se lanzó, cuánto pega y a quién ha tocado ya. Viaja con las tareas diferidas y con los proyectiles,
 * así que un golpe que llega dos segundos después sigue siendo de esa arma.
 */
final class Strike {
	/** El conjuro cuyo código se ejecuta ahora mismo, o null. */
	static Strike now;

	final Player by; final ItemStack arm; final double dmg; final int a, b; final LivingEntity aimed; final Vec3 look; private final Set<LivingEntity> struck = new HashSet<>();

	Strike(ServerLevel l, Player p, ItemStack arm, int a, int b) { this.by = p; this.arm = arm.copy(); this.dmg = weapon(p, arm) * SetBonus.magic(p); this.a = a; this.b = b; this.look = p.getLookAngle(); this.aimed = sighted(l, p, 32); }

	/** Lo que pega el arma cuerpo a cuerpo, con los modificadores del jugador. */
	static double weapon(Player p, ItemStack arm) {
		var at = p.getAttribute(Attributes.ATTACK_DAMAGE); if (at == null) return 1; double[] want = {0}; arm.forEachModifier(EquipmentSlot.MAINHAND, (h, m) -> { if (h.is(Attributes.ATTACK_DAMAGE) && m.is(Item.BASE_ATTACK_DAMAGE_ID)) want[0] = m.amount(); });
		var on = at.getModifier(Item.BASE_ATTACK_DAMAGE_ID); return Math.max(1, at.getValue() + want[0] - (on == null ? 0 : on.amount()));
	}

	/** Criatura en la que está puesta la mira. */
	static LivingEntity sighted(ServerLevel l, Player p, double r) {
		Vec3 a = p.getEyePosition(), b = l.clip(new ClipContext(a, a.add(p.getLookAngle().scale(r)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation(); LivingEntity best = null; double near = 1e9;
		for (LivingEntity t : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().expandTowards(b.subtract(a)).inflate(1), e -> e != p && e.isAlive() && !e.isSpectator() && e != p.getVehicle())) { var box = t.getBoundingBox().inflate(.3); double d = box.contains(a) ? 0 : box.clip(a, b).map(a::distanceToSqr).orElse(1e9); if (d < near) { near = d; best = t; } }
		return best;
	}

	/** A quién busca un conjuro que elige solo: monstruos, quien ataque a un jugador y lo señalado o ya golpeado. */
	static boolean wants(Player p, LivingEntity t) { return !(t instanceof Townsfolk) && !(t instanceof Companion) && (t instanceof Enemy || chosen(p, t) || t instanceof Mob m && m.getTarget() instanceof Player); }
	private static boolean chosen(Player p, LivingEntity t) { return p.getLastHurtMob() == t || now != null && now.by == p && (now.aimed == t || now.struck.contains(t)); }

	/** Regla de objetivos de los jugadores. Los efectos pasivos (fuera de un conjuro) nunca tocan a un inocente. */
	static boolean may(Player p, LivingEntity t) {
		if (t instanceof Townsfolk || t instanceof Companion || t == p.getVehicle() || t.hasPassenger(p) || t instanceof TamableAnimal pet && pet.isOwnedBy(p)) return false;
		if (t instanceof Player q) return now != null && !q.isCreative() && !q.isSpectator() && p.canHarmPlayer(q) && chosen(p, t);
		boolean kept = t instanceof AbstractVillager || t instanceof IronGolem || t instanceof TamableAnimal a && a.isTame() || t instanceof AbstractHorse h && h.isTamed() || !(t instanceof Enemy) && (t.hasCustomName() || t instanceof Mob m && m.isLeashed());
		if (kept) return now != null && chosen(p, t);
		if (now == null || wants(p, t)) return wants(p, t);
		// el ganado que quede a la espalda y lejos no paga una habilidad de gran radio
		Vec3 d = t.position().subtract(p.position()); return d.lengthSqr() < 81 || Fx.flat(d).dot(Fx.flat(now.look)) > .5;
	}
	/** Primero lo señalado, luego los monstruos, luego lo más cercano. */
	static Comparator<LivingEntity> order(Player p, Vec3 c) { return Comparator.<LivingEntity>comparingInt(t -> now != null && now.aimed == t ? 0 : wants(p, t) ? 1 : 2).thenComparingDouble(t -> t.distanceToSqr(c)); }

	/** Golpe de habilidad: el primero a cada objetivo vale como mínimo lo que pega el arma, y cuentan sus encantamientos. */
	boolean hit(ServerLevel l, LivingEntity t, double want) {
		boolean first = this.struck.add(t); DamageSource src = l.damageSources().playerAttack(this.by); float d = EnchantmentHelper.modifyDamage(l, this.arm, t, src, (float) (first ? Math.max(want, this.dmg) : want));
		float was = t.getHealth() + t.getAbsorptionAmount(); t.damageCooldownTime = 0; Vec3 m = t.getBoundingBox().getCenter(); if (!t.hurtServer(l, src, d)) return false;
		this.by.setLastHurtMob(t); float lost = was - t.getHealth() - t.getAbsorptionAmount(); Vfx.puff(l, m, .55 + t.getBbWidth() * .45, first ? 11 : 6, this.a, this.b, 10, Vfx.DOT);
		if (this.by instanceof ServerPlayer s) Vfx.number(s, t, t.isAlive() ? lost : d, this.a); return true;
	}

	static void with(Strike s, Runnable run) { Strike old = now; now = s; try { run.run(); } finally { now = old; } }
}
