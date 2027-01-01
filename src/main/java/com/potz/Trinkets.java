package com.potz;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Lo que se lleva puesto fuera de la armadura: dos anillos, amuleto, cinturón y dos reliquias. Se conserva al morir. */
public final class Trinkets {
	public static final List<String> SLOTS = List.of("ring", "ring", "amulet", "belt", "relic", "relic");
	/** Seis huecos; inmutable, cada cambio guarda una lista nueva. */
	private static final AttachmentType<List<ItemStack>> WORN = AttachmentRegistry.create(Potz.id("trinkets"), b -> b.persistent(ItemStack.OPTIONAL_CODEC.listOf()).copyOnDeath());
	/** Mejora de una joya por nivel sobre su valor base. */
	static final double PER_LEVEL = .12;
	private static final Map<Player, Map<String, Integer>> READY = new WeakHashMap<>();
	private static boolean busy;

	private Trinkets() { }

	/** Joya o reliquia: clic derecho para ponérsela. */
	public static final class Jewel extends Item {
		public final Systems.Trinket data;
		public Jewel(Properties p, Systems.Trinket data) { super(p); this.data = data; }
		@Override public InteractionResult use(Level level, Player who, InteractionHand hand) {
			if (who instanceof ServerPlayer p) { ItemStack s = p.getItemInHand(hand), old = wear(p, s.copyWithCount(1)); if (old == null) return InteractionResult.FAIL; s.shrink(1); if (!old.isEmpty()) Gear.give(p, old); p.sendOverlayMessage(Component.translatable("potz.trinket.worn", this.getDefaultInstance().getHoverName())); }
			return InteractionResult.SUCCESS;
		}
	}

	public static List<ItemStack> worn(Player p) { List<ItemStack> l = new ArrayList<>(p.getAttachedOrElse(WORN, List.of())); while (l.size() < SLOTS.size()) l.add(ItemStack.EMPTY); return l; }
	static void put(ServerPlayer p, int slot, ItemStack s) { List<ItemStack> l = worn(p); l.replaceAll(ItemStack::copy); l.set(slot, s); p.setAttached(WORN, List.copyOf(l)); Stats.refresh(p); }
	/** Se pone la joya en un hueco libre, o cambia la primera de su clase. @return lo que había, o null si no se puede (repetida o no es joya). */
	static ItemStack wear(ServerPlayer p, ItemStack s) {
		if (!(s.getItem() instanceof Jewel j)) return null; List<ItemStack> l = worn(p); int at = -1;
		for (int i = 0; i < l.size(); i++) { if (!SLOTS.get(i).equals(j.data.slot())) continue; if (l.get(i).is(s.getItem())) { at = i; break; } if (l.get(i).isEmpty() && (at < 0 || !l.get(at).isEmpty())) at = i; else if (at < 0) at = i; } // la misma joya no se lleva dos veces: se sustituye
		ItemStack old = l.get(at); put(p, at, s); Fx.sound(p.level(), p.position(), SoundEvents.ARMOR_EQUIP_GOLD.value(), 1, 1.2f); Quests.atLeast(p, "trinket:" + j.data.slot(), 1); return old;
	}

	static double scale(ItemStack s) { return 1 + PER_LEVEL * Gear.level(s); }
	static void stats(ServerPlayer p, Map<String, Double> sum) { for (ItemStack s : worn(p)) if (s.getItem() instanceof Jewel j) j.data.stats().forEach((k, v) -> sum.merge(k, v * scale(s), Double::sum)); }
	/** Fuerza de un poder de reliquia: 0 si no la lleva. */
	static double special(Player p, String k) { double n = 0; for (ItemStack s : p.getAttachedOrElse(WORN, List.<ItemStack>of())) if (s.getItem() instanceof Jewel j && k.equals(j.data.special())) n = Math.max(n, scale(s)); return n; }
	/** Cierto si ese poder ya descansó; lo pone otra vez a esperar. */
	private static boolean ready(Player p, String k, int ticks) { Map<String, Integer> m = READY.computeIfAbsent(p, q -> new HashMap<>()); if (m.getOrDefault(k, 0) > p.tickCount) return false; m.put(k, p.tickCount + ticks); return true; }

	static void register() {
		Quests.onPlayerSecond(p -> {
			ServerLevel l = p.level(); if (special(p, "tide") > 0) { Fx.effect(p, MobEffects.WATER_BREATHING, 60, 0); if (p.isInWater()) Fx.effect(p, MobEffects.DOLPHINS_GRACE, 40, 0); } if (special(p, "lantern") > 0) Fx.effect(p, MobEffects.NIGHT_VISION, 260, 0);
			double g = special(p, "gaze"); if (g > 0) for (LivingEntity t : Fx.foes(l, p, p.position(), 8 + 2 * g)) if (t instanceof net.minecraft.world.entity.monster.Enemy && t.getLookAngle().dot(p.getEyePosition().subtract(t.getEyePosition()).normalize()) > .85) { Fx.effect(t, MobEffects.SLOWNESS, 30, t instanceof PotzBoss ? 1 : 3); Fx.burst(l, Fx.dust(0xa0ff40, .7f), t.getBoundingBox().getCenter(), 3, .3, 0); }
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((e, src, base, taken, blocked) -> {
			if (busy || !(e.level() instanceof ServerLevel l)) return; busy = true;
			try {
				if (src.getEntity() instanceof ServerPlayer p && p != e && taken > 1 && !(src.is(net.minecraft.tags.DamageTypeTags.IS_FIRE))) {
					double k = special(p, "ember"); if (k > 0) e.igniteForSeconds((float) (3 * k)); k = special(p, "venom"); if (k > 0 && ready(p, "venom", 10)) Fx.effect(e, MobEffects.POISON, (int) (60 * k), 1);
					k = special(p, "storm"); if (k > 0 && l.getRandom().nextFloat() < .15 && ready(p, "storm", 20)) { var c = e.getBoundingBox().getCenter(); Vfx.bolt(l, c.add(0, 9, 0), c, .25, 0xa0e8ff, 12); Fx.sound(l, c, SoundEvents.TRIDENT_THUNDER.value(), .4f, 1.6f); int was = e.damageCooldownTime; e.damageCooldownTime = 0; e.hurtServer(l, l.damageSources().indirectMagic(p, p), (float) Math.max(4, taken * .5 * k)); e.damageCooldownTime = was; }
				}
				if (e instanceof ServerPlayer p && src.getEntity() instanceof LivingEntity a && a != p) {
					if (special(p, "frost") > 0 && src.isDirect()) { a.setTicksFrozen(Math.max(a.getTicksFrozen(), 200)); Fx.effect(a, MobEffects.SLOWNESS, 50, 1); }
					double k = special(p, "mirror"); if (k > 0 && !src.isDirect()) a.hurtServer(l, l.damageSources().thorns(p), (float) (taken * .5 * k));
					k = special(p, "quake"); if (k > 0 && taken > 4 && ready(p, "quake", 160)) { Vfx.shock(l, p.position(), 5, 1.4, 0xffb060, 0xfff0d0, 14); Fx.sound(l, p.position(), SoundEvents.MACE_SMASH_GROUND, 1, .8f); for (LivingEntity t : Fx.foes(l, p, p.position(), 5)) { Fx.shove(t, p.position(), 1.2, .35); t.hurtServer(l, l.damageSources().playerAttack(p), (float) (6 * k)); } }
					if (special(p, "veil") > 0 && p.isAlive() && p.getHealth() < p.getMaxHealth() * .3f && ready(p, "veil", 1200)) { Fx.effect(p, MobEffects.INVISIBILITY, 100, 0); Fx.effect(p, MobEffects.REGENERATION, 100, 2); Fx.burst(l, ParticleTypes.LARGE_SMOKE, p.getBoundingBox().getCenter(), 24, .5, .04); for (PotzMob m : l.getEntitiesOfClass(PotzMob.class, p.getBoundingBox().inflate(24), m -> m.getTarget() == p && !m.spec.boss())) m.setTarget(null); }
				}
			} finally { busy = false; }
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((e, src) -> { if (src.getEntity() instanceof ServerPlayer p && p != e) { double k = special(p, "reap"); if (k > 0) p.heal((float) (p.getMaxHealth() * .08 * k)); } });
	}
}
