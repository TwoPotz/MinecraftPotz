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

	private static void mod(Player p, Holder<Attribute> a, String id, double v, AttributeModifier.Operation op, boolean on) {
		var i = p.getAttribute(a); if (i == null) return; if (on) { if (!i.hasModifier(Potz.id(id))) i.addTransientModifier(new AttributeModifier(Potz.id(id), v, op)); } else i.removeModifier(Potz.id(id));
	}

	static void register() {
		Quests.onPlayerSecond(p -> {
			String s = of(p); boolean bone = "bone".equals(s), frost = "frost".equals(s), storm = "storm".equals(s), fire = "infernal".equals(s), v = "void".equals(s);
			mod(p, Attributes.MAX_HEALTH, "set_health", v ? 20 : 8, AttributeModifier.Operation.ADD_VALUE, bone || v); if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
			mod(p, Attributes.ATTACK_DAMAGE, "set_damage", .25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, fire);
			if (frost) p.setTicksFrozen(0); if (storm) Fx.effect(p, MobEffects.SPEED, 60, 1); if (fire) Fx.effect(p, MobEffects.FIRE_RESISTANCE, 60, 0); if (v && p.isShiftKeyDown()) Fx.effect(p, MobEffects.SLOW_FALLING, 40, 0);
			if (s != null) Quests.atLeast(p, "wear:" + s, 4);
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((e, src, base, taken, blocked) -> {
			if (src.getEntity() instanceof Player p && e != p && src.isDirect() && taken > 1 && p.level() instanceof ServerLevel l) {
				String s = of(p); if ("bone".equals(s)) p.heal(taken * .05f);
				else if ("storm".equals(s) && l.getRandom().nextInt(3) == 0) { int n = 0; for (LivingEntity o : Fx.foes(l, p, e.position(), 6)) if (o != e && n++ < 3) { Fx.line(l, ParticleTypes.ELECTRIC_SPARK, e.getBoundingBox().getCenter(), o.getBoundingBox().getCenter(), .3); o.hurtServer(l, l.damageSources().indirectMagic(p, p), 6); } }
			}
			if (e instanceof Player p && src.getEntity() instanceof LivingEntity a && has(p, "frost")) { Fx.effect(a, MobEffects.SLOWNESS, 60, 2); a.setTicksFrozen(Math.max(a.getTicksFrozen(), 200)); }
		});
	}
}
