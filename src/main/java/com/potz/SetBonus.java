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
	static double magic(Player p) { String s = of(p); return Trims.magic(p) * ("stardust".equals(s) ? 1.35 : "crimson".equals(s) && p.getHealth() < p.getMaxHealth() * .4 ? 1.3 : 1); }
	private static boolean again; private static final java.util.Map<Player, Long> PULSE = new java.util.WeakHashMap<>();

	private static void mod(Player p, Holder<Attribute> a, String id, double v, AttributeModifier.Operation op, boolean on) {
		var i = p.getAttribute(a); if (i == null) return; if (on) { if (!i.hasModifier(Potz.id(id))) i.addTransientModifier(new AttributeModifier(Potz.id(id), v, op)); } else i.removeModifier(Potz.id(id));
	}

	static void register() {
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
			if (s != null) Quests.atLeast(p, "wear:" + s, 4);
		});
		// esquivar, reflejar y encajar de frente
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, src, amount) -> {
			if (again || !(e instanceof Player p) || !(e.level() instanceof ServerLevel l) || src.getEntity() == null || src.getEntity() == e) return true;
			if (Arcana.MIRROR.getOrDefault(p, 0) > p.tickCount && src.getEntity() instanceof LivingEntity a) { Fx.line(l, ParticleTypes.END_ROD, p.getBoundingBox().getCenter(), a.getBoundingBox().getCenter(), .5); Fx.sound(l, p.position(), net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_RESONATE, 1.5f, 1.5f); a.hurtServer(l, l.damageSources().indirectMagic(p, p), amount * .8f); return false; }
			String s = of(p); if ("porcelain".equals(s) && l.getRandom().nextInt(5) == 0) { Fx.burst(l, ParticleTypes.CLOUD, p.getBoundingBox().getCenter(), 10, .4, .02); return false; }
			if ("bronze".equals(s) && Fx.flat(src.getEntity().position().subtract(p.position())).dot(Fx.flat(p.getLookAngle())) > .2) { again = true; try { p.hurtServer(l, src, amount * .65f); } finally { again = false; } return false; }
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
