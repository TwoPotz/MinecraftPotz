package com.potz;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.phys.Vec3;

/** Adornos de las ruinas: los de armadura suman por pieza y los de arma cambian cada golpe. El material de ruina los potencia. */
public final class Trims {
	public static final List<String> ARMOR = List.of("labyrinth", "constellation", "scales", "tempest", "runes", "thorns", "sunburst", "abyss", "gears", "laurel");
	public static final List<String> WEAPON = List.of("fang", "flame", "rime", "arc", "siphon", "gravity", "echo", "arcane");
	private static final EquipmentSlot[] WORN = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static boolean chain;

	private Trims() { }

	static ResourceKey<TrimMaterial> material(String id) { return ResourceKey.create(Registries.TRIM_MATERIAL, Potz.id(id)); }

	static Item template(Item.Properties p, boolean weapon) {
		String k = weapon ? "weapon" : "armor"; List<Identifier> base = (weapon ? List.of("sword", "axe") : List.of("helmet", "chestplate", "leggings", "boots")).stream().map(s -> Identifier.withDefaultNamespace("container/slot/" + s)).toList();
		return new SmithingTemplateItem(Component.translatable("potz.trim." + k + "_applies").withStyle(ChatFormatting.BLUE), Component.translatable("potz.trim.ingredients").withStyle(ChatFormatting.BLUE), Component.translatable("potz.trim." + k + "_slot"), Component.translatable("potz.trim.material_slot"), base, List.of(Identifier.withDefaultNamespace("container/slot/ingot"), Identifier.withDefaultNamespace("container/slot/diamond"), Identifier.withDefaultNamespace("container/slot/amethyst_shard")), p);
	}

	/** Patrón de este mod que lleva el objeto, o null. */
	public static String of(ItemStack s) { ArmorTrim t = s.get(DataComponents.TRIM); if (t == null) return null; var k = t.pattern().unwrapKey().orElse(null); return k == null || !k.identifier().getNamespace().equals(Potz.ID) ? null : k.identifier().getPath(); }
	/** Fuerza del material: 1 en los de vanilla y hasta 1.75 en los de ruina. */
	static double power(ItemStack s) {
		ArmorTrim t = s.get(DataComponents.TRIM); var k = t == null ? null : t.material().unwrapKey().orElse(null); if (k == null || !k.identifier().getNamespace().equals(Potz.ID)) return 1;
		String m = k.identifier().getPath(); int tier = List.of(Content.TIERS).indexOf(m); if (tier < 0) tier = Content.ESSENCES.getOrDefault(m, 0); return 1.15 + .15 * tier;
	}
	private static double worn(LivingEntity e, String pattern) { double n = 0; for (EquipmentSlot s : WORN) { ItemStack i = e.getItemBySlot(s); if (pattern.equals(of(i))) n += power(i); } return n; }
	static double magic(Player p) { return (1 + .04 * worn(p, "constellation")) * ("arcane".equals(of(p.getMainHandItem())) ? 1 + .15 * power(p.getMainHandItem()) : 1); }
	static double haste(Player p) { return (1 - .04 * worn(p, "runes")) * ("arcane".equals(of(p.getMainHandItem())) ? .85 : 1); }

	private static void mod(Player p, Holder<Attribute> a, String id, double v, AttributeModifier.Operation op) {
		var i = p.getAttribute(a); if (i == null) return; var old = i.getModifier(Potz.id(id)); if (v <= 0) { if (old != null) i.removeModifier(Potz.id(id)); } else if (old == null || Math.abs(old.amount() - v) > 1e-6) i.addOrUpdateTransientModifier(new AttributeModifier(Potz.id(id), v, op));
	}

	static void register() {
		Quests.onPlayerSecond(p -> {
			Map<String, Double> n = new HashMap<>(); int pieces = 0; for (EquipmentSlot s : WORN) { ItemStack i = p.getItemBySlot(s); String k = of(i); if (k != null) { pieces++; n.merge(k, power(i), Double::sum); } }
			mod(p, Attributes.ARMOR, "trim_armor", n.getOrDefault("labyrinth", 0.0), AttributeModifier.Operation.ADD_VALUE); mod(p, Attributes.ARMOR_TOUGHNESS, "trim_tough", n.getOrDefault("scales", 0.0), AttributeModifier.Operation.ADD_VALUE);
			mod(p, Attributes.MOVEMENT_SPEED, "trim_speed", .03 * n.getOrDefault("tempest", 0.0), AttributeModifier.Operation.ADD_MULTIPLIED_BASE); mod(p, Attributes.ATTACK_DAMAGE, "trim_damage", .03 * n.getOrDefault("sunburst", 0.0), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
			mod(p, Attributes.ATTACK_SPEED, "trim_haste", .04 * n.getOrDefault("gears", 0.0), AttributeModifier.Operation.ADD_MULTIPLIED_BASE); mod(p, Attributes.MAX_HEALTH, "trim_health", 1.5 * n.getOrDefault("abyss", 0.0), AttributeModifier.Operation.ADD_VALUE); if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
			double laurel = n.getOrDefault("laurel", 0.0); if (laurel > 0 && p.getHealth() < p.getMaxHealth()) p.heal((float) (.12 * laurel));
			if (pieces > 0) Quests.atLeast(p, "trim:armor", pieces); if (of(p.getMainHandItem()) != null) Quests.atLeast(p, "trim:weapon", 1);
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((e, src, base, taken, blocked) -> {
			if (chain || !(e.level() instanceof ServerLevel l)) return; chain = true;
			try {
				if (src.isDirect() && src.getEntity() instanceof ServerPlayer p && p != e && taken > 1) { ItemStack s = p.getMainHandItem(); String k = of(s); if (k != null) strike(l, p, e, k, power(s), taken); }
				if (e instanceof Player p && src.isDirect() && src.getEntity() instanceof LivingEntity a && a != p) { double t = worn(p, "thorns"); if (t > 0) a.hurtServer(l, l.damageSources().thorns(p), (float) (1.5 * t)); }
			} finally { chain = false; }
		});
	}

	private static void strike(ServerLevel l, ServerPlayer p, LivingEntity t, String k, double f, float taken) {
		Vec3 c = t.getBoundingBox().getCenter();
		switch (k) {
			case "fang" -> Fx.repeat(l, p, 4, 10, i -> { if (t.isAlive()) { Fx.burst(l, Fx.dust(0xb01020, 1.1f), t.getBoundingBox().getCenter(), 6, .3, 0); extra(l, p, t, taken * .08 * f); } });
			case "flame" -> { t.igniteForSeconds((float) (4 * f)); Fx.burst(l, ParticleTypes.FLAME, c, 10, .4, .04); extra(l, p, t, taken * .15 * f); }
			case "rime" -> { t.setTicksFrozen(Math.max(t.getTicksFrozen(), 240)); Fx.effect(t, MobEffects.SLOWNESS, (int) (50 * f), 2); Fx.burst(l, ParticleTypes.SNOWFLAKE, c, 12, .4, .03); }
			case "arc" -> { int n = 0; for (LivingEntity o : Fx.foes(l, p, t.position(), 6)) if (o != t && n++ < 3) { Fx.line(l, ParticleTypes.ELECTRIC_SPARK, c, o.getBoundingBox().getCenter(), .3); extra(l, p, o, taken * .3 * f); } if (n > 0) Fx.sound(l, c, SoundEvents.TRIDENT_THUNDER.value(), .25f, 2); }
			case "siphon" -> { p.heal((float) Math.min(4, taken * .07 * f)); Fx.line(l, Fx.dust(0xe03070, .8f), c, p.getBoundingBox().getCenter(), .4); }
			case "gravity" -> { for (LivingEntity o : Fx.foes(l, p, t.position(), 5)) if (o != t) { Vec3 d = c.subtract(o.position()).normalize(); Fx.launch(o, d.x * .45, .15, d.z * .45); } Fx.burst(l, ParticleTypes.PORTAL, c, 16, .5, .4); }
			case "echo" -> Fx.later(l, 10, () -> { if (t.isAlive() && t.level() == l) { Fx.burst(l, ParticleTypes.SWEEP_ATTACK, t.getBoundingBox().getCenter(), 1, 0, 0); Fx.sound(l, t.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.6f); extra(l, p, t, taken * .3 * f); } });
			default -> Fx.burst(l, ParticleTypes.ENCHANT, c, 12, .5, .3);
		}
	}
	/** Daño añadido: no reinicia la invulnerabilidad del objetivo ni encadena otros adornos. */
	private static void extra(ServerLevel l, ServerPlayer p, LivingEntity t, double dmg) { boolean was = chain; chain = true; int wait = t.damageCooldownTime; t.damageCooldownTime = 0; try { t.hurtServer(l, l.damageSources().indirectMagic(p, p), (float) dmg); } finally { t.damageCooldownTime = Math.max(wait, 0); chain = was; } }
}
