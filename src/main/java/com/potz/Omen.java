package com.potz;

import java.util.List;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Eventos raros del mundo normal: Luna de Sangre, Eclipse y Lluvia de Estrellas. */
public final class Omen {
	public enum Kind { NONE, BLOOD, ECLIPSE, STARS }
	/** Aviso al cliente para teñir el cielo. */
	public record Sky(int kind) implements CustomPacketPayload { public static final Type<Sky> TYPE = new Type<>(Potz.id("omen")); static final StreamCodec<RegistryFriendlyByteBuf, Sky> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Sky::kind, Sky::new); @Override public Type<Sky> type() { return TYPE; } }

	private static Kind now = Kind.NONE; private static long until, lastDusk = -1, lastDawn = -1;
	private Omen() { }
	public static Kind now() { return now; }
	static void clear() { now = Kind.NONE; lastDusk = lastDawn = -1; }

	/** Empieza (o termina, con NONE) un evento ahora mismo. */
	public static void begin(MinecraftServer s, Kind k) {
		Kind was = now; now = k; long t = s.overworld().getOverworldClockTime(); until = t + (k == Kind.ECLIPSE ? 9000 : 10500); for (ServerPlayer p : s.getPlayerList().getPlayers()) { ServerPlayNetworking.send(p, new Sky(k.ordinal())); if (p.level() != s.overworld()) continue;
			if (k != Kind.NONE) { String n = k.name().toLowerCase(java.util.Locale.ROOT); Realms.title(p, Component.translatable("omen.potz." + n), Component.translatable("omen.potz." + n + ".hint"), 20, 80, 30); p.level().playSound(null, p.blockPosition(), k == Kind.STARS ? SoundEvents.AMETHYST_BLOCK_RESONATE : SoundEvents.WARDEN_ROAR, net.minecraft.sounds.SoundSource.AMBIENT, 2, .5f); } else if (was != Kind.NONE) { p.sendSystemMessage(Component.translatable("omen.potz.over")); Quests.bump(p, "omen:*", 1); } }
	}

	private static void tick(MinecraftServer s) {
		ServerLevel l = s.overworld(); long t = l.getOverworldClockTime(), day = t / 24000, hour = t % 24000; double k = Config.get().event_frequency; if (now != Kind.NONE && (t > until || t < until - 12000)) begin(s, Kind.NONE);
		if (now == Kind.NONE && day >= 3 && s.getPlayerList().getPlayerCount() > 0) { if (hour >= 13000 && hour < 14000 && lastDusk != day) { lastDusk = day; double r = l.getRandom().nextDouble(); if (r < .1 * k) begin(s, Kind.BLOOD); else if (r < .22 * k) begin(s, Kind.STARS); } if (hour >= 500 && hour < 1500 && lastDawn != day) { lastDawn = day; if (l.getRandom().nextDouble() < .05 * k) begin(s, Kind.ECLIPSE); } }
		if (s.getTickCount() % 200 == 0) { double extra = Config.get().creature_frequency - 1; for (ServerPlayer p : l.players()) { if (!p.isAlive() || p.isSpectator() || p.isCreative() || !l.canSeeSky(p.blockPosition())) continue; if (now == Kind.BLOOD || now == Kind.ECLIPSE) surge(l, p, now == Kind.ECLIPSE ? 1 : 0, 2); else if (extra > 0 && l.isDarkOutside() && l.getRandom().nextDouble() < extra * .5) surge(l, p, 0, 1); } }
		if (now == Kind.STARS && s.getTickCount() % 160 == 0) for (ServerPlayer p : l.players()) if (p.isAlive() && !p.isSpectator() && l.canSeeSky(p.blockPosition())) star(l, p);
	}
	/** Un grupo pequeño cerca del jugador, con tope para no amontonarlos. */
	static void surge(ServerLevel l, ServerPlayer p, int up, int n) {
		if (l.getDifficulty() == Difficulty.PEACEFUL || l.getEntitiesOfClass(PotzMob.class, p.getBoundingBox().inflate(40), m -> !(m instanceof Companion)).size() > 14) return; int t = Math.min(4, Horde.reach(p) + up); List<Horde.Band> ok = Horde.BANDS.stream().filter(b -> b.tier() <= t && b.tier() >= t - 1).toList(); Horde.Band b = ok.get(l.getRandom().nextInt(ok.size()));
		for (int i = 0; i < n; i++) { Vec3 q = Horde.spot(l, p.position(), 18, 30); if (q == null) continue; PotzMob m = Horde.make(l, b.mobs().get(l.getRandom().nextInt(b.mobs().size())), q, false); if (m != null) m.horde = false; }
	}
	private static void star(ServerLevel l, ServerPlayer p) {
		double a = l.getRandom().nextDouble() * 6.283, r = 10 + l.getRandom().nextDouble() * 22; Vec3 q = Fx.ground(l, p.position().add(Math.cos(a) * r, 24, Math.sin(a) * r)); if (!l.isLoaded(net.minecraft.core.BlockPos.containing(q))) return; Vec3 from = q.add(14, 44, 9);
		for (int i = 0; i < 14; i++) { double k = i / 13.0; Fx.later(l, i, () -> Fx.burst(l, ParticleTypes.END_ROD, from.lerp(q, k), 6, .15, .01)); } Fx.later(l, 14, () -> { Vfx.blast(l, q, 1.8, 0xa0d0ff, 0xffffff); Vfx.shock(l, q, 5, 1, 0xa0d0ff, 0xffffff, 14); Fx.sound(l, q, SoundEvents.AMETHYST_BLOCK_BREAK, 2, .6f); ItemEntity e = new ItemEntity(l, q.x, q.y + .4, q.z, new ItemStack(Content.item("star_fragment"), 1 + l.getRandom().nextInt(2))); e.setGlowingTag(true); l.addFreshEntity(e); });
	}

	static void register() {
		PayloadTypeRegistry.clientboundPlay().register(Sky.TYPE, Sky.CODEC); ServerPlayerEvents.JOIN.register(p -> ServerPlayNetworking.send(p, new Sky(now.ordinal()))); ServerTickEvents.END_SERVER_TICK.register(Omen::tick);
		ServerLivingEntityEvents.AFTER_DEATH.register((e, src) -> { if (now == Kind.NONE || now == Kind.STARS || !(e instanceof PotzMob m) || m instanceof Companion || m.minion || e.level() != e.level().getServer().overworld() || !(src.getEntity() instanceof ServerPlayer || src.getEntity() instanceof Companion)) return; var r = e.getRandom(); boolean ec = now == Kind.ECLIPSE; ServerLevel l = (ServerLevel) e.level(); if (r.nextDouble() < (ec ? .45 : .3)) e.spawnAtLocation(l, new ItemStack(Content.item("hunter_mark"))); if (r.nextDouble() < (ec ? .05 : .02)) e.spawnAtLocation(l, new ItemStack(Content.item("ascension_core"))); });
	}
}
