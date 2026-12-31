package com.potz;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

/** Con un compañero cerca, un golpe mortal te deja en el suelo unos segundos: si alguien se agacha a tu lado, te levantas. A solas se muere como siempre. */
public final class Revive {
	/** Ticks que le quedan en el suelo; ausente si está en pie. Se envía a todos para tumbar el cuerpo. */
	private static final AttachmentType<Integer> DOWN = AttachmentRegistry.create(Potz.id("downed"), b -> b.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.all()));
	private static final int RAISE = 60, REST = 1200;
	private static final class Case { int help; DamageSource by; Case(DamageSource by) { this.by = by; } }
	private static final Map<ServerPlayer, Case> CASES = new HashMap<>(); private static final Map<java.util.UUID, Long> LAST = new HashMap<>();
	private static boolean over;
	private Revive() { }

	public static boolean down(Player p) { return p.hasAttached(DOWN); }
	public static int left(Player p) { return p.getAttachedOrElse(DOWN, 0); }
	private static boolean friend(ServerPlayer p, ServerPlayer q) { return q != p && q.level() == p.level() && q.isAlive() && !q.isSpectator() && !down(q) && q.distanceTo(p) < 48; }

	/** Con un tótem en la mano no hace falta: lo gasta el propio juego. */
	static boolean totem(ServerPlayer p) { return p.getMainHandItem().has(net.minecraft.core.component.DataComponents.DEATH_PROTECTION) || p.getOffhandItem().has(net.minecraft.core.component.DataComponents.DEATH_PROTECTION); }
	/** También lo usan las pruebas. */
	static boolean fall(ServerPlayer p, DamageSource src) {
		if (over || totem(p) || !Config.get().revive || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || down(p)) return false; long now = p.level().getServer().overworld().getGameTime(); if (now < LAST.getOrDefault(p.getUUID(), -99999L) + REST && now >= LAST.getOrDefault(p.getUUID(), 0L)) return false;
		if (p.level().getPlayers(q -> friend(p, q)).isEmpty()) return false; p.setHealth(1); p.stopRiding(); p.stopUsingItem(); p.setAttached(DOWN, Config.get().revive_seconds * 20); CASES.put(p, new Case(src)); p.clearFire();
		Fx.sound(p.level(), p.position(), SoundEvents.WITHER_HURT, 1, .6f); for (ServerPlayer q : p.level().getPlayers(q -> friend(p, q))) { q.sendSystemMessage(Component.translatable("potz.revive.friend", p.getDisplayName(), Config.get().revive_seconds).withStyle(ChatFormatting.RED)); } Realms.title(p, Component.translatable("potz.revive.title").withStyle(ChatFormatting.RED), Component.translatable("potz.revive.wait"), 5, 60, 10); return true;
	}
	private static void end(ServerPlayer p) { p.removeAttached(DOWN); LAST.put(p.getUUID(), p.level().getServer().overworld().getGameTime()); p.removeEffect(MobEffects.SLOWNESS); }

	/** @return true cuando el caso está cerrado. */
	private static boolean tick(ServerPlayer p, Case c) {
		if (p.isRemoved() || !p.isAlive() || !down(p)) { p.removeAttached(DOWN); return true; } ServerLevel l = p.level(); int left = left(p) - 1; ServerPlayer helper = null; for (ServerPlayer q : l.players()) if (friend(p, q) && q.isShiftKeyDown() && q.distanceTo(p) < 2.8) helper = q;
		if (helper != null) { c.help++; if (c.help % 5 == 0) { Fx.burst(l, ParticleTypes.HAPPY_VILLAGER, p.position().add(0, .4, 0), 3, .5, 0); Component m = bar(c.help); helper.sendOverlayMessage(m); p.sendOverlayMessage(m); } } else { c.help = Math.max(0, c.help - 1); left = Math.max(0, left); if (left % 20 == 0) p.sendOverlayMessage(Component.translatable("potz.revive.left", left / 20).withStyle(ChatFormatting.RED)); }
		if (c.help >= RAISE) { end(p); p.setHealth(p.getMaxHealth() * .4f); Fx.effect(p, MobEffects.RESISTANCE, 60, 3); Fx.burst(l, ParticleTypes.TOTEM_OF_UNDYING, p.position().add(0, 1, 0), 40, .5, .3); Fx.sound(l, p.position(), SoundEvents.TOTEM_USE, .7f, 1.3f); if (helper != null) Quests.bump(helper, "revive:*", 1); return true; }
		if (helper == null && left <= 0 || l.getPlayers(q -> friend(p, q)).isEmpty()) { end(p); over = true; try { p.damageCooldownTime = 0; p.hurtServer(l, c.by, Float.MAX_VALUE); if (p.isAlive()) p.hurtServer(l, l.damageSources().generic(), Float.MAX_VALUE); } finally { over = false; } return true; }
		if (helper == null && left % 10 != 0 && left % 20 != 0) { p.setAttached(DOWN, left); } else if (helper == null) p.setAttached(DOWN, left); if (p.tickCount % 10 == 0) Fx.effect(p, MobEffects.SLOWNESS, 30, 5); p.setHealth(1); p.setSprinting(false); return false;
	}
	private static Component bar(int n) { int k = n * 20 / RAISE; return Component.translatable("potz.revive.raising").append(" ").append(Component.literal("|".repeat(k)).withStyle(ChatFormatting.GREEN)).append(Component.literal("|".repeat(20 - k)).withStyle(ChatFormatting.DARK_GRAY)); }

	static void register() {
		ServerLivingEntityEvents.ALLOW_DEATH.register((e, src, amount) -> !(e instanceof ServerPlayer p) || !fall(p, src));
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, src, amount) -> over || !(e instanceof ServerPlayer p) || !down(p) || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY));
		ServerTickEvents.END_SERVER_TICK.register(s -> { if (!CASES.isEmpty()) for (var e : new java.util.ArrayList<>(CASES.entrySet())) if (tick(e.getKey(), e.getValue())) CASES.remove(e.getKey()); });
		ServerPlayerEvents.LEAVE.register(p -> { if (CASES.remove(p) != null) p.removeAttached(DOWN); });
		AttackEntityCallback.EVENT.register((p, l, h, t, r) -> down(p) ? InteractionResult.FAIL : InteractionResult.PASS); AttackBlockCallback.EVENT.register((p, l, h, b, d) -> down(p) ? InteractionResult.FAIL : InteractionResult.PASS);
		UseItemCallback.EVENT.register((p, l, h) -> down(p) ? InteractionResult.FAIL : InteractionResult.PASS); UseBlockCallback.EVENT.register((p, l, h, r) -> down(p) ? InteractionResult.FAIL : InteractionResult.PASS); UseEntityCallback.EVENT.register((p, l, h, t, r) -> down(p) ? InteractionResult.FAIL : InteractionResult.PASS);
	}
	static void clear() { CASES.clear(); }
}
