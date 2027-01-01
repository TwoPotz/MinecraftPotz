package com.potz;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Suma joyas, reliquias y talentos de cada jugador y ajusta con ellos todo golpe que da o recibe. */
public final class Stats {
	private static final Map<Player, Map<String, Double>> SUM = new WeakHashMap<>();
	private static final Map<String, Double> CAP = Map.of("crit", 60.0, "steal", 12.0, "dodge", 30.0, "guard", 40.0, "bguard", 50.0, "haste", 45.0);
	private Stats() { }

	public static double of(Player p, String stat) { Map<String, Double> m = SUM.get(p); return m == null ? 0 : Math.min(m.getOrDefault(stat, 0.0), CAP.getOrDefault(stat, 1e9)); }
	static Map<String, Double> all(ServerPlayer p) { refresh(p); return SUM.get(p); }

	static void refresh(ServerPlayer p) {
		Map<String, Double> m = new HashMap<>(); Trinkets.stats(p, m); Talents.stats(p, m); SUM.put(p, m);
		put(p, Attributes.MAX_HEALTH, "stat_health", of(p, "health"), AttributeModifier.Operation.ADD_VALUE); put(p, Attributes.ARMOR, "stat_armor", of(p, "armor"), AttributeModifier.Operation.ADD_VALUE); put(p, Attributes.ARMOR_TOUGHNESS, "stat_tough", of(p, "tough"), AttributeModifier.Operation.ADD_VALUE);
		put(p, Attributes.ATTACK_DAMAGE, "stat_damage", of(p, "damage") / 100, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL); put(p, Attributes.ATTACK_SPEED, "stat_swing", of(p, "swing") / 100, AttributeModifier.Operation.ADD_MULTIPLIED_BASE); put(p, Attributes.MOVEMENT_SPEED, "stat_speed", of(p, "speed") / 100, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
		put(p, Attributes.FALL_DAMAGE_MULTIPLIER, "stat_fall", Trinkets.special(p, "feather") > 0 ? -1 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL); if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
	}
	private static void put(Player p, Holder<Attribute> a, String id, double v, AttributeModifier.Operation op) { var i = p.getAttribute(a); if (i == null) return; var old = i.getModifier(Potz.id(id)); if (v == 0) { if (old != null) i.removeModifier(Potz.id(id)); } else if (old == null || Math.abs(old.amount() - v) > 1e-6) i.addOrUpdateTransientModifier(new AttributeModifier(Potz.id(id), v, op)); }

	/** Paso obligado de todo daño (mixin de LivingEntity.hurtServer): ajustes, dificultad, joyas y talentos. */
	public static float scale(LivingEntity t, DamageSource src, float d) {
		if (d <= 0 || SetBonus.again || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !(t.level() instanceof ServerLevel l)) return d; Entity a = src.getEntity(); double k = 1;
		if (a instanceof ServerPlayer p && p != t) {
			boolean boss = t instanceof PotzBoss; if (boss) k += of(p, "boss") / 100; ItemStack s = p.getMainHandItem(); if (!src.isDirect() && Gear.kind(s) == Gear.Kind.RANGED) k *= 1 + .06 * Gear.level(s);
			double c = of(p, "crit"); if (c > 0 && l.getRandom().nextDouble() * 100 < c) { k *= 1.5; Fx.burst(l, ParticleTypes.CRIT, t.getBoundingBox().getCenter(), 10, .4, .2); Fx.sound(l, t.position(), SoundEvents.PLAYER_ATTACK_CRIT, .7f, 1.3f); }
			k *= Tower.edge(p, true);
		}
		if (a instanceof PotzMob m && !(m instanceof Companion)) { k *= m.spec.boss() ? Config.get().boss_damage : Config.get().creature_damage; if (m instanceof PotzBoss b) k *= b.might(); }
		if (t instanceof ServerPlayer p && a != p) { if (a != null) k *= 1 - of(p, "guard") / 100; if (a instanceof PotzBoss) k *= 1 - of(p, "bguard") / 100; if (a != null) k *= Tower.edge(p, false); }
		return (float) (d * k);
	}

	static void register() {
		Quests.onPlayerSecond(p -> { refresh(p); double r = of(p, "regen"); if (r > 0 && p.tickCount / 20 % 5 == 0 && p.getHealth() < p.getMaxHealth() && !Revive.down(p)) p.heal((float) r); });
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, src, amount) -> {
			if (SetBonus.again || !(e instanceof ServerPlayer p) || src.getEntity() == null || src.getEntity() == p || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return true; double c = of(p, "dodge"); if (c <= 0 || p.getRandom().nextDouble() * 100 >= c) return true;
			Fx.burst(p.level(), ParticleTypes.CLOUD, p.getBoundingBox().getCenter(), 10, .4, .02); Fx.sound(p.level(), p.position(), SoundEvents.PLAYER_ATTACK_SWEEP, .7f, 1.7f); return false;
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((e, src, base, taken, blocked) -> {
			if (src.getEntity() instanceof ServerPlayer p && p != e && taken > 0) { double s = of(p, "steal"); if (s > 0 && p.isAlive()) p.heal((float) Math.min(p.getMaxHealth() * .08, taken * s / 100)); }
			if (e instanceof ServerPlayer p && src.isDirect() && src.getEntity() instanceof LivingEntity a && a != p && taken > 0) { double s = of(p, "thorns"); if (s > 0) a.hurtServer(p.level(), p.level().damageSources().thorns(p), (float) (taken * s / 100)); }
		});
	}
}
