package com.potz;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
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
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Con un compañero cerca, un golpe mortal te deja en el suelo unos segundos: si alguien se agacha a tu lado, te levantas. A solas se muere como siempre. */
public final class Revive {
	/** Cuenta atrás en ticks y de cuánto partía, avance del rescate y quién lo hace (-1, nadie). */
	public record State(int left, int total, int help, int helper) {
		static final StreamCodec<ByteBuf, State> STREAM = StreamCodec.composite(ByteBufCodecs.VAR_INT, State::left, ByteBufCodecs.VAR_INT, State::total, ByteBufCodecs.VAR_INT, State::help, ByteBufCodecs.VAR_INT, State::helper, State::new);
	}
	/** Ausente si está en pie. Se envía a todos: tumba el cuerpo y alimenta los letreros. */
	private static final AttachmentType<State> DOWN = AttachmentRegistry.create(Potz.id("downed"), b -> b.syncWith(State.STREAM, AttachmentSyncPredicate.all()));
	public static final int RAISE = 60; public static final double REACH = 2.8;
	private static final int REST = 1200, RED = 0xff3028, GOLD = 0xffc848, PALE = 0xfff4c8;
	private static final class Case { int help; DamageSource by; Case(DamageSource by) { this.by = by; } }
	private static final Map<ServerPlayer, Case> CASES = new HashMap<>(); private static final Map<java.util.UUID, Long> LAST = new HashMap<>();
	private static boolean over;
	private Revive() { }

	public static boolean down(Player p) { return p.hasAttached(DOWN); }
	public static State state(Player p) { return p.getAttached(DOWN); }
	private static boolean friend(ServerPlayer p, ServerPlayer q) { return q != p && q.level() == p.level() && q.isAlive() && !q.isSpectator() && !down(q) && q.distanceTo(p) < 48; }

	/** Con un tótem en la mano no hace falta: lo gasta el propio juego. */
	static boolean totem(ServerPlayer p) { return p.getMainHandItem().has(net.minecraft.core.component.DataComponents.DEATH_PROTECTION) || p.getOffhandItem().has(net.minecraft.core.component.DataComponents.DEATH_PROTECTION); }
	/** También lo usan las pruebas. */
	static boolean fall(ServerPlayer p, DamageSource src) {
		if (over || totem(p) || !Config.get().revive || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || down(p)) return false; long now = p.level().getServer().overworld().getGameTime(); if (now < LAST.getOrDefault(p.getUUID(), -99999L) + REST && now >= LAST.getOrDefault(p.getUUID(), 0L)) return false;
		if (p.level().getPlayers(q -> friend(p, q)).isEmpty()) return false; p.setHealth(1); p.stopRiding(); p.stopUsingItem(); int span = Config.get().revive_seconds * 20; p.setAttached(DOWN, new State(span, span, 0, -1)); CASES.put(p, new Case(src)); p.clearFire();
		Fx.sound(p.level(), p.position(), SoundEvents.WITHER_HURT, 1, .6f); for (ServerPlayer q : p.level().getPlayers(q -> friend(p, q))) { q.sendSystemMessage(Component.translatable("potz.revive.friend", p.getDisplayName(), Config.get().revive_seconds).withStyle(ChatFormatting.RED)); } Vfx.shock(p.level(), p.position(), 5, 1.2, RED, 0xffb0a0, 18); Vfx.crack(p.level(), p.position(), 2.4, RED, 0xffb0a0, 60); return true;
	}
	private static void end(ServerPlayer p) { p.removeAttached(DOWN); LAST.put(p.getUUID(), p.level().getServer().overworld().getGameTime()); p.removeEffect(MobEffects.SLOWNESS); }

	/** @return true cuando el caso está cerrado. */
	private static boolean tick(ServerPlayer p, Case c) {
		if (p.isRemoved() || !p.isAlive() || !down(p)) { p.removeAttached(DOWN); return true; } ServerLevel l = p.level(); State was = state(p); Vec3 o = p.position(), up = new Vec3(0, 1, 0);
		ServerPlayer helper = null; for (ServerPlayer q : l.players()) if (friend(p, q) && q.isShiftKeyDown() && q.distanceTo(p) < REACH && (helper == null || q.distanceTo(p) < helper.distanceTo(p))) helper = q;
		int left = helper == null ? was.left - 1 : was.left; c.help = helper != null ? c.help + 1 : Math.max(0, c.help - 1); // mientras lo levantan, el tiempo se para
		if (helper != null) { if (c.help % 10 == 1) { Vfx.sigil(l, o.add(0, .06, 0), up, 1.2 + c.help / 40.0, Vfx.SUN, GOLD, PALE, 14, null); Vfx.beam(l, helper.position().add(0, .9, 0), o.add(0, .3, 0), .07, GOLD, PALE, 10); Fx.sound(l, o, SoundEvents.AMETHYST_BLOCK_CHIME, 1.2f, .7f + c.help / (float) RAISE); } if (c.help % 4 == 0) Fx.burst(l, ParticleTypes.END_ROD, o.add(0, .3, 0), 2, .5, .05); }
		else if (left % (left < 100 ? 10 : 20) == 0) { Fx.sound(l, o, SoundEvents.WARDEN_HEARTBEAT, 1.4f, left < 100 ? 1.3f : 1); if (left % 20 == 0) { Vfx.ring(l, o.add(0, .06, 0), 1.6, .12, RED, 18); Vfx.pillar(l, o, .16, 16, RED, 0xffb0a0, 22); } }
		if (c.help >= RAISE) { p.setAttached(DOWN, new State(left, was.total, c.help, helper == null ? -1 : helper.getId())); end(p); p.setHealth(p.getMaxHealth() * .4f); Fx.effect(p, MobEffects.RESISTANCE, 60, 3); Vfx.pillar(l, o, 1.1, 30, GOLD, PALE, 34); Vfx.shock(l, o, 7, 2, GOLD, PALE, 22); Vfx.sigil(l, o.add(0, .06, 0), up, 3.4, Vfx.SUN, GOLD, PALE, 40, null); Vfx.aura(l, p, .8, 2, GOLD, PALE, 50); Fx.burst(l, ParticleTypes.TOTEM_OF_UNDYING, o.add(0, 1, 0), 60, .5, .4); Fx.sound(l, o, SoundEvents.TOTEM_USE, .8f, 1.2f); Fx.sound(l, o, SoundEvents.BEACON_ACTIVATE, 1.4f, 1.4f); if (helper != null) Quests.bump(helper, "revive:*", 1); return true; }
		if (helper == null && left <= 0 || l.getPlayers(q -> friend(p, q)).isEmpty()) { end(p); over = true; try { p.damageCooldownTime = 0; p.hurtServer(l, c.by, Float.MAX_VALUE); if (p.isAlive()) p.hurtServer(l, l.damageSources().generic(), Float.MAX_VALUE); } finally { over = false; } return true; }
		p.setAttached(DOWN, new State(left, was.total, c.help, helper == null ? -1 : helper.getId())); if (p.tickCount % 10 == 0) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.SLOWNESS, 30, 5, false, false, false)); p.setHealth(1); p.setSprinting(false); return false;
	}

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
