package com.potz;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** Niveles del equipo: armas, armaduras (también las de vanilla), joyas, reliquias, mascotas y su equipo suben de +1 a +10 en la forja. */
public final class Gear {
	public static final int MAX = 10;
	public static DataComponentType<Integer> LEVEL;
	/** Nivel de material de los objetos del mod; lo rellena Content al registrarlos. */
	static final Map<Item, Integer> TIER = new java.util.IdentityHashMap<>();
	/** Objetos que suben de nivel sin ser arma ni armadura. */
	static final java.util.Set<Item> EXTRA = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

	public enum Kind { NONE, WEAPON, RANGED, ARMOR, EXTRA }
	public record Cost(Map<Item, Integer> items, int levels) { }

	private Gear() { }

	static void register() { LEVEL = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Potz.id("level"), DataComponentType.<Integer>builder().persistent(Codec.intRange(0, MAX)).networkSynchronized(ByteBufCodecs.VAR_INT).build()); }

	public static int level(ItemStack s) { return s.getOrDefault(LEVEL, 0); }

	public static Kind kind(ItemStack s) {
		if (s.isEmpty() || s.getMaxStackSize() > 1) return Kind.NONE; if (EXTRA.contains(s.getItem())) return Kind.EXTRA; if (s.getItem() instanceof ProjectileWeaponItem) return Kind.RANGED;
		boolean[] k = new boolean[2]; for (var e : s.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers()) { if (e.attribute().is(Attributes.ATTACK_DAMAGE) && e.modifier().is(Item.BASE_ATTACK_DAMAGE_ID)) k[0] = true; if (e.attribute().is(Attributes.ARMOR)) k[1] = true; }
		return k[0] ? Kind.WEAPON : k[1] ? Kind.ARMOR : Kind.NONE;
	}

	/** Nivel del material: el del mod, o lo que equivalga por su durabilidad. */
	public static int tier(ItemStack s) { Integer t = TIER.get(s.getItem()); if (t != null) return t; int d = s.getMaxDamage(); return kind(s) == Kind.ARMOR ? d >= 400 ? 3 : d >= 330 ? 2 : 1 : d >= 2000 ? 3 : d >= 1500 ? 2 : 1; }

	/** Deja el objeto en ese nivel. Los modificadores añadidos tienen identidad propia: no tocan los del objeto ni los de otros mods y repetirlo no los acumula. */
	public static void set(ItemStack s, int level) {
		int n = Math.clamp(level, 0, MAX); Kind k = kind(s); if (k == Kind.NONE) return; if (n == 0) s.remove(LEVEL); else s.set(LEVEL, n); if (k != Kind.WEAPON && k != Kind.ARMOR) return;
		ItemAttributeModifiers m = s.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY); List<ItemAttributeModifiers.Entry> keep = new ArrayList<>(m.modifiers()); keep.removeIf(e -> e.modifier().id().getNamespace().equals(Potz.ID) && e.modifier().id().getPath().startsWith("level_")); m = new ItemAttributeModifiers(List.copyOf(keep));
		if (n > 0 && k == Kind.WEAPON) { double base = 1; for (var e : keep) if (e.modifier().is(Item.BASE_ATTACK_DAMAGE_ID)) base += e.modifier().amount(); m = m.withModifierAdded(Attributes.ATTACK_DAMAGE, mod("level_damage", round(base * .06 * n)), EquipmentSlotGroup.MAINHAND); }
		if (n > 0 && k == Kind.ARMOR) { EquipmentSlotGroup g = EquipmentSlotGroup.ARMOR; String w = "body"; var q = s.get(DataComponents.EQUIPPABLE); if (q != null) { g = EquipmentSlotGroup.bySlot(q.slot()); w = q.slot().getName(); }
			m = m.withModifierAdded(Attributes.ARMOR, mod("level_armor_" + w, round(.4 * n)), g).withModifierAdded(Attributes.ARMOR_TOUGHNESS, mod("level_tough_" + w, round(.3 * n)), g).withModifierAdded(Attributes.MAX_HEALTH, mod("level_health_" + w, round(.5 * n)), g); }
		s.set(DataComponents.ATTRIBUTE_MODIFIERS, m);
	}
	private static double round(double v) { return Math.round(v * 100) / 100.0; }
	private static AttributeModifier mod(String id, double v) { return new AttributeModifier(Potz.id(id), v, AttributeModifier.Operation.ADD_VALUE); }

	/** Lo que cuesta pasar de {@code level} al siguiente. Nunca falla ni rompe el objeto. */
	public static Cost cost(ItemStack s) {
		int t = tier(s), n = level(s) + 1; Map<Item, Integer> m = new LinkedHashMap<>(); m.put(Content.item(Content.RAW[t]), 2 + 2 * n); m.put(Content.item(Content.TIERS[t] + "_ingot"), (n + 1) / 2);
		if (kind(s) == Kind.EXTRA) m.put(Content.item("hunter_mark"), n); if (n > 7) m.put(Content.item("ascension_core"), n - 7); return new Cost(m, 1 + 2 * n);
	}
	static int have(ServerPlayer p, Item i) { int n = 0; var v = p.getInventory(); for (int k = 0; k < v.getContainerSize(); k++) if (v.getItem(k).is(i)) n += v.getItem(k).getCount(); return n; }
	static boolean pay(ServerPlayer p, Map<Item, Integer> what) {
		if (p.isCreative()) return true; for (var e : what.entrySet()) if (have(p, e.getKey()) < e.getValue()) return false; var v = p.getInventory();
		for (var e : what.entrySet()) { int left = e.getValue(); for (int k = 0; k < v.getContainerSize() && left > 0; k++) { ItemStack s = v.getItem(k); if (s.is(e.getKey())) { int c = Math.min(left, s.getCount()); s.shrink(c); left -= c; } } } v.setChanged(); return true;
	}
	public static boolean upgrade(ServerPlayer p, ItemStack s) {
		if (kind(s) == Kind.NONE || level(s) >= MAX) return false; Cost c = cost(s); if (!p.isCreative() && p.experienceLevel < c.levels || !pay(p, c.items)) return false; if (!p.isCreative()) p.giveExperienceLevels(-c.levels);
		set(s, level(s) + 1); Quests.atLeast(p, "forge:level", level(s)); Quests.bump(p, "forge:*", 1); Fx.sound(p.level(), p.position(), SoundEvents.SMITHING_TABLE_USE, 1, .8f + level(s) * .06f); if (level(s) == MAX) Fx.sound(p.level(), p.position(), SoundEvents.TOTEM_USE, .6f, 1.4f); return true;
	}
	static void give(ServerPlayer p, ItemStack s) { if (!s.isEmpty() && !p.addItem(s)) p.drop(s, false, net.minecraft.util.Prediction.SERVER_ONLY); }
	static void give(ServerPlayer p, String id, int n) { Item i = Content.item(id); while (n > 0) { int k = Math.min(n, i.getDefaultMaxStackSize()); give(p, new ItemStack(i, k)); n -= k; } }
}
