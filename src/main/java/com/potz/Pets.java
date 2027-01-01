package com.potz;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Silbatos: guardan el nivel, la experiencia y el equipo de la mascota. La criatura solo existe mientras está fuera. */
public final class Pets {
	public static final List<String> MOUNTS = List.of("dire_wolf", "plumed_raptor", "ice_mammoth", "bone_wyvern", "griffin");
	static final int SADDLE = 0, ARMOR = 1, COLLAR = 2;
	private static final int REST = 2400;
	public static final Map<String, EntityType<Companion>> TYPES = new LinkedHashMap<>();
	public static DataComponentType<Integer> XP; public static DataComponentType<String> ID; public static DataComponentType<Long> READY;
	private static final Map<UUID, Companion> OUT = new HashMap<>();

	private Pets() { }

	static void components() {
		XP = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Potz.id("pet_xp"), DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());
		ID = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Potz.id("pet_id"), DataComponentType.<String>builder().persistent(Codec.STRING).build());
		READY = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Potz.id("pet_ready"), DataComponentType.<Long>builder().persistent(Codec.LONG).build());
	}
	static void types() {
		for (String id : Systems.PETS.keySet()) { Spec s = Spec.find("pet_" + id); ResourceKey<EntityType<?>> k = ResourceKey.create(Registries.ENTITY_TYPE, Potz.id(s.id())); EntityType.Builder<Companion> b = EntityType.Builder.<Companion>of(Companion::new, MobCategory.MISC).sized(s.w(), s.h()).eyeHeight(s.h() * .85f).passengerAttachments(new Vec3(0, s.h() * .82, 0)).clientTrackingRange(10).noLootTable(); if (s.is("fire")) b.fireImmune();
			EntityType<Companion> t = Registry.register(BuiltInRegistries.ENTITY_TYPE, k, b.build(k)); TYPES.put(id, t); FabricDefaultAttributeRegistry.register(t, PotzMob.attributes(s)); }
	}

	public static final class Whistle extends Item {
		final String pet; public Whistle(Properties p, String pet) { super(p); this.pet = pet; }
		@Override public InteractionResult use(Level level, Player who, InteractionHand hand) {
			if (who instanceof ServerPlayer p) { ItemStack s = p.getItemInHand(hand); if (p.isSecondaryUseActive()) { equip(p, s); } else if (!call(p, s)) return InteractionResult.FAIL; p.getCooldowns().addCooldown(s, 20); } return InteractionResult.SUCCESS;
		}
	}
	/** Silla, barda o collar. */
	public static final class Tack extends Item { final int slot, tier; final String kind; public Tack(Properties p, int slot, int tier, String kind) { super(p); this.slot = slot; this.tier = tier; this.kind = kind; } }

	static NonNullList<ItemStack> tack(ItemStack w) { NonNullList<ItemStack> l = NonNullList.withSize(3, ItemStack.EMPTY); w.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(l); return l; }
	static void tack(ItemStack w, List<ItemStack> l) { w.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(l)); }
	private static String id(ItemStack w) { String i = w.get(ID); if (i == null) w.set(ID, i = UUID.randomUUID().toString()); return i; }
	/** El silbato de esa mascota, si su dueño lo lleva encima. */
	static ItemStack whistle(ServerPlayer p, String id) { var v = p.getInventory(); for (int i = 0; i < v.getContainerSize(); i++) if (id.equals(v.getItem(i).get(ID))) return v.getItem(i); return ItemStack.EMPTY; }
	public static Companion out(Player p) { Companion c = OUT.get(p.getUUID()); return c == null || c.isRemoved() || !c.isAlive() ? null : c; }

	/** Saca la mascota o la guarda si ya estaba fuera. */
	static boolean call(ServerPlayer p, ItemStack w) {
		if (!(w.getItem() instanceof Whistle k)) return false; String id = id(w); Companion c = out(p); if (c != null) { boolean same = id.equals(c.whistle); dismiss(c); if (same) return true; }
		long wait = w.getOrDefault(READY, 0L) - p.level().getServer().overworld().getGameTime(); if (wait > 0 && wait <= REST) { p.sendOverlayMessage(Component.translatable("potz.pet.resting", (wait + 19) / 20)); return false; }
		return spawn(p, w, k.pet) != null;
	}
	private static Companion spawn(ServerPlayer p, ItemStack w, String pet) {
		ServerLevel l = p.level(); Companion c = TYPES.get(pet).create(l, EntitySpawnReason.TRIGGERED); if (c == null) return null; Vec3 at = p.position().add(Fx.flat(p.getLookAngle()).scale(1.5 + c.getBbWidth())); c.snapTo(at.x, p.getY() + .2, at.z, p.getYRot(), 0); if (!l.noCollision(c)) c.snapTo(p.getX(), p.getY() + .2, p.getZ(), p.getYRot(), 0);
		c.bind(p, id(w)); c.outfit(w, p, true); l.addFreshEntity(c); OUT.put(p.getUUID(), c); Fx.burst(l, ParticleTypes.HAPPY_VILLAGER, c.getBoundingBox().getCenter(), 14, .6, .02); Fx.sound(l, c.position(), SoundEvents.NOTE_BLOCK_FLUTE.value(), 1, 1.4f); Quests.atLeast(p, "pet:" + pet, 1); return c;
	}
	static void dismiss(Companion c) { if (c.level() instanceof ServerLevel l) Fx.burst(l, ParticleTypes.POOF, c.getBoundingBox().getCenter(), 14, .5, .02); c.ejectPassengers(); c.discard(); }
	static void refresh(ServerPlayer p) { Companion c = out(p); if (c != null) { ItemStack w = whistle(p, c.whistle); if (!w.isEmpty()) c.outfit(w, p, false); } }
	/** Cayó en combate: descansa dos minutos. */
	static void fell(Companion c) { ServerPlayer p = c.owner(); if (p == null) return; ItemStack w = whistle(p, c.whistle); if (!w.isEmpty()) w.set(READY, p.level().getServer().overworld().getGameTime() + REST); p.sendSystemMessage(Component.translatable("potz.pet.fell", c.getDisplayName())); }

	/** Experiencia para la mascota: al llenar la barra sube un nivel, sin pasar por la forja. */
	static int need(int level) { return 60 + 60 * level * (level + 1) / 2; }
	static void learn(ServerPlayer p, int xp) {
		Companion c = out(p); if (c == null) return; ItemStack w = whistle(p, c.whistle); if (w.isEmpty() || Gear.level(w) >= Gear.MAX) return; int n = w.getOrDefault(XP, 0) + xp, lv = Gear.level(w);
		if (n >= need(lv)) { n -= need(lv); Gear.set(w, lv + 1); c.outfit(w, p, true); p.sendSystemMessage(Component.translatable("potz.pet.level", c.getDisplayName(), lv + 1).withStyle(net.minecraft.ChatFormatting.GREEN)); Fx.sound(p.level(), c.position(), SoundEvents.PLAYER_LEVELUP, .8f, 1.3f); Quests.atLeast(p, "pet_level:*", lv + 1); } w.set(XP, n);
	}

	/** Ventana del equipo: silla, barda y collar. */
	static void equip(ServerPlayer p, ItemStack given) {
		String id = id(given), pet = ((Whistle) given.getItem()).pet;
		Desk.open(p, Desk.PET, Component.translatable("entity.potz.pet_" + pet), "pet_" + pet, 0x80FF98, d -> {
			ItemStack w = whistle(p, id); if (w.isEmpty()) return; NonNullList<ItemStack> l = tack(w); String[] n = {"saddle", "barding", "collar"}; int lv = Gear.level(w); d.note = Component.empty().append(Desk.t("potz.pet.info", lv, lv >= Gear.MAX ? "-" : w.getOrDefault(XP, 0) + "/" + need(lv))).append(" · ").append(Desk.t("potz.pet.forge"));
			for (int i = 0; i < 3; i++) { int k = i; ItemStack s = l.get(i); boolean no = i == SADDLE && !MOUNTS.contains(pet); d.add(new Desk.Entry("s" + i, s.copy(), Desk.t("potz.slot." + n[i]), List.of(no ? Desk.t("potz.pet.nomount") : s.isEmpty() ? Desk.t("potz.ui.empty") : s.getHoverName()), Desk.t("potz.desk.take"), 0, 0, !s.isEmpty()), q -> { ItemStack x = whistle(q, id); NonNullList<ItemStack> o = tack(x); ItemStack was = o.get(k).copy(); if (was.isEmpty()) return; o.set(k, ItemStack.EMPTY); tack(x, o); Gear.give(q, was); refresh(q); }); }
			for (int i = 0; i < p.getInventory().getContainerSize(); i++) { int k = i; ItemStack s = p.getInventory().getItem(i); if (s.getItem() instanceof Tack t && (t.slot != SADDLE || MOUNTS.contains(pet))) d.add(new Desk.Entry("i" + i, s.copy(), s.getHoverName(), List.of(Desk.t("potz.slot." + n[t.slot])), Desk.t("potz.desk.put"), 0, 0, true), q -> fit(q, id, q.getInventory().getItem(k))); }
			d.add(new Desk.Entry("call", new ItemStack(net.minecraft.world.item.Items.GOAT_HORN), Desk.t("potz.pet.call"), List.of(), Desk.t("potz.pet.call"), 0, 0, true), q -> { Desk.close(q); call(q, whistle(q, id)); });
		});
	}
	/** Le pone esa pieza y devuelve la que llevara. */
	static boolean fit(ServerPlayer q, String id, ItemStack s) {
		ItemStack x = whistle(q, id); if (!(s.getItem() instanceof Tack t) || x.isEmpty() || t.slot == SADDLE && !MOUNTS.contains(((Whistle) x.getItem()).pet)) { Desk.deny(q); return false; }
		NonNullList<ItemStack> o = tack(x); ItemStack old = o.get(t.slot).copy(); o.set(t.slot, s.copyWithCount(1)); s.shrink(1); tack(x, o); if (!old.isEmpty()) Gear.give(q, old); refresh(q); return true;
	}

	static void register() {
		Quests.onPlayerSecond(p -> {
			Companion c = out(p); if (c == null) { OUT.remove(p.getUUID()); return; } ItemStack w = whistle(p, c.whistle); if (w.isEmpty()) { dismiss(c); return; }
			if (c.level() != p.level() || !c.isVehicle() && c.distanceTo(p) > 40) { float k = c.getHealth() / c.getMaxHealth(); String pet = ((Whistle) w.getItem()).pet; dismiss(c); Companion n = spawn(p, w, pet); if (n != null) n.setHealth(Math.max(1, n.getMaxHealth() * k)); } else if (p.tickCount / 20 % 5 == 0) c.outfit(w, p, false);
		});
		net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.LEAVE.register(p -> { Companion c = out(p); if (c != null) dismiss(c); OUT.remove(p.getUUID()); });
		ServerLivingEntityEvents.AFTER_DEATH.register((e, src) -> { if (!(e instanceof PotzMob m) || e instanceof Companion) return; ServerPlayer p = src.getEntity() instanceof ServerPlayer q ? q : src.getEntity() instanceof Companion c ? c.owner() : null; if (p != null) learn(p, m.spec.boss() ? 120 + 40 * m.spec.rank() : 5 + 4 * m.spec.tier()); });
	}
	static void clear() { OUT.clear(); }
}
