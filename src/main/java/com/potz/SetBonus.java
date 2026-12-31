package com.potz;

import java.util.List;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

/** Bonificación por vestir las cuatro piezas del mismo nivel. */
public final class SetBonus {
	private SetBonus() { }

	/** Nivel del set completo, o null. */
	public static String of(LivingEntity e) {
		String set = null;
		for (EquipmentSlot s : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
			var id = BuiltInRegistries.ITEM.getKey(e.getItemBySlot(s).getItem()); if (!id.getNamespace().equals(Potz.ID) || id.getPath().indexOf('_') < 0) return null;
			String t = id.getPath().substring(0, id.getPath().indexOf('_')); if (set == null) set = t; else if (!set.equals(t)) return null;
		}
		return set;
	}
	public static boolean has(LivingEntity e, String tier) { return tier.equals(of(e)); }
	/** Multiplicador de las habilidades de armas. */
	static double magic(Player p) { String s = of(p); return Trims.magic(p) * (1 + Stats.of(p, "magic") / 100) * ("stardust".equals(s) ? 1.35 : "crimson".equals(s) && p.getHealth() < p.getMaxHealth() * .4 ? 1.3 : 1); }
	static boolean again; private static final java.util.Map<Player, Long> PULSE = new java.util.WeakHashMap<>();

	private static void mod(Player p, Holder<Attribute> a, String id, double v, AttributeModifier.Operation op, boolean on) {
		var i = p.getAttribute(a); if (i == null) return; if (on) { if (!i.hasModifier(Potz.id(id))) i.addTransientModifier(new AttributeModifier(Potz.id(id), v, op)); } else i.removeModifier(Potz.id(id));
	}

	// ---------------------------------------------------------------- sets para pelear contra jefes
	private static final int LAST_STAND = 1200;
	/** Parte del daño de un jefe que quita cada set de cazador completo, sea golpe, proyectil o ruina. */
	private static double ward(String s) { return s == null ? 0 : switch (s) { case "sentry", "medic", "duelist" -> .4; case "bulwark", "hunter" -> .5; default -> 0; }; }
	/** Repite el golpe rebajado. Deshace antes el ajuste de dificultad, que el juego vuelve a aplicar. */
	private static void soften(ServerLevel l, Player p, net.minecraft.world.damagesource.DamageSource src, double d) {
		if (src.scalesWithDifficulty()) d = switch (l.getDifficulty()) { case EASY -> d <= 2 ? d : 2 * (d - 1); case HARD -> d / 1.5; default -> d; }; again = true; try { p.hurtServer(l, src, (float) d); } finally { again = false; }
	}
	/** Duelista: último instante en que se agachó, fin del ímpetu y próxima esquiva. Solo tiene entradas de quien viste el set. */
	private static final class Duel { boolean low; int down = -99, until, next; }
	private static final java.util.Map<Player, Duel> DUEL = new java.util.WeakHashMap<>(); private static final java.util.Map<Player, Integer> HUNT = new java.util.WeakHashMap<>();
	/** Baluarte: por identidad y no por jugador, para que reconectar no lo recargue. */
	private static final java.util.Map<java.util.UUID, Long> STAND = new java.util.HashMap<>();
	private static boolean standing(Player p, long now) { long left = STAND.getOrDefault(p.getUUID(), 0L) - now; return left <= 0 || left > LAST_STAND; }
	private static List<PotzMob> near(ServerLevel l, Player p, double r, boolean boss) { return l.getEntitiesOfClass(PotzMob.class, p.getBoundingBox().inflate(r), m -> m.isAlive() && (!boss || m.spec.boss())); }
	private static void scale(Player p, String id, double v) { var i = p.getAttribute(Attributes.ATTACK_DAMAGE); if (i == null) return; if (v <= 0) i.removeModifier(Potz.id(id)); else i.addOrUpdateTransientModifier(new AttributeModifier(Potz.id(id), v, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); }

	/** Una vez por segundo, también sin set: así se retira lo que dio el anterior. */
	private static void hunters(net.minecraft.server.level.ServerPlayer p, String s) {
		ServerLevel l = p.level(); long now = l.getGameTime(); boolean duelist = "duelist".equals(s), hunter = "hunter".equals(s), wall = "bulwark".equals(s);
		Duel d = duelist ? DUEL.computeIfAbsent(p, k -> new Duel()) : null; if (!duelist) DUEL.remove(p); scale(p, "set_duel", d != null && d.until > p.tickCount ? .5 : 0);
		int hunt = 0; if (hunter) { if (!near(l, p, 32, true).isEmpty()) hunt = Math.min(21, HUNT.getOrDefault(p, 0) + 1); else hunt = Math.max(0, HUNT.getOrDefault(p, 0) - 4); HUNT.put(p, hunt); if (hunt == 21 && p.tickCount % 60 < 20) Fx.burst(l, Fx.dust(0xd0ff50, .8f), p.position().add(0, 1, 0), 4, .4, 0); } else HUNT.remove(p); scale(p, "set_hunt", hunt == 0 ? 0 : .18 + .02 * hunt);
		mod(p, Attributes.KNOCKBACK_RESISTANCE, "set_wall", 1, AttributeModifier.Operation.ADD_VALUE, wall); mod(p, Attributes.MAX_HEALTH, "set_bulk", 10, AttributeModifier.Operation.ADD_VALUE, wall); if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
		if (wall && STAND.containsKey(p.getUUID()) && standing(p, now)) { STAND.remove(p.getUUID()); Fx.sound(l, p.position(), net.minecraft.sounds.SoundEvents.ANVIL_LAND, .4f, 1.7f); Vfx.ring(l, p.position().add(0, .1, 0), 1.6, 1, 0xff7a30, 14); }
		if ("sentry".equals(s)) for (PotzMob m : near(l, p, 20, false)) if (!m.isInvisible()) Fx.effect(m, MobEffects.GLOWING, 30, 0);
		if ("medic".equals(s) && !near(l, p, 32, true).isEmpty()) for (Player o : l.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(10), o -> o.isAlive() && !o.isSpectator())) { o.removeEffect(MobEffects.POISON); o.removeEffect(MobEffects.WITHER); if (o.getHealth() < o.getMaxHealth()) { o.heal(o.getHealth() < o.getMaxHealth() * .4f ? 4 : 2); Fx.send(l, ParticleTypes.HAPPY_VILLAGER, o.getX(), o.getY() + 1, o.getZ(), 4, .4, .5, .4, 0); } }
	}
	/** Esquiva del duelista: vale agacharse en los 12 ticks antes del golpe; quedarse agachado o machacar la tecla, no. */
	private static boolean parry(ServerLevel l, Player p) {
		Duel d = DUEL.get(p); int t = p.tickCount; if (d == null || t - d.down > 12 || t < d.next) return false; d.next = t + 50; d.until = t + 160; scale(p, "set_duel", .5); Fx.effect(p, MobEffects.SPEED, 160, 1);
		Vfx.ring(l, p.position().add(0, .1, 0), 1.8, 1, 0xd02850, 10); Fx.burst(l, ParticleTypes.CRIT, p.getBoundingBox().getCenter(), 14, .5, .15); Fx.sound(l, p.position(), net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, 1, 1.6f); return true;
	}

	static void register() {
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(sv -> { if (!DUEL.isEmpty()) DUEL.forEach((p, d) -> { boolean low = p.isShiftKeyDown(); if (low && !d.low) d.down = p.tickCount - d.down > 20 ? p.tickCount : p.tickCount - 13; d.low = low; }); });
		// baluarte: encaja un golpe mortal y rechaza a los de alrededor
		ServerLivingEntityEvents.ALLOW_DEATH.register((e, src, amount) -> {
			if (!(e instanceof Player p) || !(e.level() instanceof ServerLevel l) || src.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) || !has(p, "bulwark") || !standing(p, l.getGameTime())) return true;
			STAND.put(p.getUUID(), l.getGameTime() + LAST_STAND); p.setHealth(p.getMaxHealth() * .5f); Fx.effect(p, MobEffects.RESISTANCE, 60, 2); Vfx.shock(l, p.position(), 5, 1.6, 0xff7a30, 0xffe0b0, 16); Vfx.shake(l, p.position(), 1.4, 12); Fx.sound(l, p.position(), net.minecraft.sounds.SoundEvents.TOTEM_USE, 1, .7f);
			for (LivingEntity t : Fx.foes(l, p, p.position(), 5)) Fx.shove(t, p.position(), 1.5, .4); return false;
		});
		Quests.onPlayerSecond(p -> {
			String s = of(p); boolean bone = "bone".equals(s), frost = "frost".equals(s), storm = "storm".equals(s), fire = "infernal".equals(s), v = "void".equals(s);
			mod(p, Attributes.MAX_HEALTH, "set_health", v ? 20 : 8, AttributeModifier.Operation.ADD_VALUE, bone || v); if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
			mod(p, Attributes.ATTACK_DAMAGE, "set_damage", .25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, fire);
			if (frost) p.setTicksFrozen(0); if (storm) Fx.effect(p, MobEffects.SPEED, 60, 1); if (fire) Fx.effect(p, MobEffects.FIRE_RESISTANCE, 60, 0); if (v && p.isShiftKeyDown()) Fx.effect(p, MobEffects.SLOW_FALLING, 40, 0);
			boolean jade = "jade".equals(s), plume = "plume".equals(s), echo = "echo".equals(s), sun = "sun".equals(s);
			mod(p, Attributes.MAX_HEALTH, "set_echo", 12, AttributeModifier.Operation.ADD_VALUE, echo); mod(p, Attributes.ARMOR_TOUGHNESS, "set_tough", 6, AttributeModifier.Operation.ADD_VALUE, jade); mod(p, Attributes.KNOCKBACK_RESISTANCE, "set_root", 1, AttributeModifier.Operation.ADD_VALUE, jade);
			mod(p, Attributes.JUMP_STRENGTH, "set_jump", .7, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, plume); mod(p, Attributes.FALL_DAMAGE_MULTIPLIER, "set_fall", -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, plume); mod(p, Attributes.ATTACK_DAMAGE, "set_blood", .3, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, "crimson".equals(s) && p.getHealth() < p.getMaxHealth() * .4);
			if (s != null) switch (s) {
				case "wax" -> Fx.effect(p, MobEffects.NIGHT_VISION, 260, 0);
				case "amber" -> { p.removeEffect(MobEffects.POISON); if (p.getHealth() < p.getMaxHealth() / 2) Fx.effect(p, MobEffects.REGENERATION, 60, 1); }
				case "gear" -> Fx.effect(p, MobEffects.HASTE, 60, 1);
				case "ink" -> { if (p.isShiftKeyDown()) Fx.effect(p, MobEffects.INVISIBILITY, 30, 0); }
				case "coral" -> { Fx.effect(p, MobEffects.WATER_BREATHING, 60, 0); Fx.effect(p, MobEffects.DOLPHINS_GRACE, 60, 0); if (p.isInWaterOrRain()) Fx.effect(p, MobEffects.REGENERATION, 60, 0); }
				case "jade" -> Fx.effect(p, MobEffects.RESISTANCE, 60, 0);
				case "plume" -> Fx.effect(p, MobEffects.SPEED, 60, 0);
				case "sun" -> { Fx.effect(p, MobEffects.FIRE_RESISTANCE, 60, 0); for (LivingEntity t : Fx.foes(p.level(), p, p.position(), 4)) if (t instanceof net.minecraft.world.entity.monster.Enemy) { t.igniteForSeconds(3); Fx.hurt(p, t, 4, 0); } }
				default -> { }
			}
			hunters(p, s); if (s != null) Quests.atLeast(p, "wear:" + s, 4);
		});
		// esquivar, reflejar y encajar de frente
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, src, amount) -> {
			if (again || !(e instanceof Player p) || !(e.level() instanceof ServerLevel l) || src.getEntity() == null || src.getEntity() == e) return true;
			if (Arcana.MIRROR.getOrDefault(p, 0) > p.tickCount && src.getEntity() instanceof LivingEntity a) { Fx.line(l, ParticleTypes.END_ROD, p.getBoundingBox().getCenter(), a.getBoundingBox().getCenter(), .5); Fx.sound(l, p.position(), net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_RESONATE, 1.5f, 1.5f); a.hurtServer(l, l.damageSources().indirectMagic(p, p), amount * .8f); return false; }
			String s = of(p); if ("porcelain".equals(s) && l.getRandom().nextInt(5) == 0) { Fx.burst(l, ParticleTypes.CLOUD, p.getBoundingBox().getCenter(), 10, .4, .02); return false; }
			if ("bronze".equals(s) && Fx.flat(src.getEntity().position().subtract(p.position())).dot(Fx.flat(p.getLookAngle())) > .2) { soften(l, p, src, amount * .65); return false; }
			if ("duelist".equals(s) && parry(l, p)) return false;
			// una pizca de resistencia que solo cubre este golpe
			if (src.getEntity() instanceof PotzMob m) { if ("sentry".equals(s) && (!src.isDirect() || m.cast() != 0)) { Fx.effect(p, MobEffects.RESISTANCE, 5, 1); Fx.burst(l, ParticleTypes.ENCHANTED_HIT, p.getBoundingBox().getCenter(), 6, .4, .1); } if (m.spec.boss() && ward(s) > 0) { soften(l, p, src, amount * (1 - ward(s))); return false; } }
			return true;
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((e, src, base, taken, blocked) -> {
			if (src.getEntity() instanceof Player p && e != p && src.isDirect() && taken > 1 && p.level() instanceof ServerLevel l) {
				String s = of(p); if ("bone".equals(s)) p.heal(taken * .05f); else if ("crimson".equals(s)) p.heal(taken * .12f); else if ("wax".equals(s)) e.igniteForSeconds(4);
				else if ("storm".equals(s) && l.getRandom().nextInt(3) == 0) { int n = 0; for (LivingEntity o : Fx.foes(l, p, e.position(), 6)) if (o != e && n++ < 3) { Fx.line(l, ParticleTypes.ELECTRIC_SPARK, e.getBoundingBox().getCenter(), o.getBoundingBox().getCenter(), .3); o.hurtServer(l, l.damageSources().indirectMagic(p, p), 6); } }
			}
			if (e instanceof Player p && src.getEntity() instanceof LivingEntity a && e != a && e.level() instanceof ServerLevel l) { String s = of(p);
				if ("coral".equals(s) && src.isDirect()) a.hurtServer(l, l.damageSources().thorns(p), 5);
				if ("echo".equals(s) && PULSE.getOrDefault(p, 0L) <= l.getGameTime()) { PULSE.put(p, l.getGameTime() + 80); Fx.sound(l, p.position(), net.minecraft.sounds.SoundEvents.WARDEN_SONIC_BOOM, 1.5f, 1.3f); for (int r = 1; r < 6; r++) Fx.ring(l, ParticleTypes.SCULK_CHARGE_POP, p.position().add(0, .6, 0), r, r); for (LivingEntity t : Fx.foes(l, p, p.position(), 6)) { Fx.shove(t, p.position(), 1.6, .4); t.hurtServer(l, l.damageSources().sonicBoom(p), 12); } }
			}
			if (e instanceof Player p && src.getEntity() instanceof LivingEntity a && has(p, "frost")) { Fx.effect(a, MobEffects.SLOWNESS, 60, 2); a.setTicksFrozen(Math.max(a.getTicksFrozen(), 200)); }
		});
	}
}
