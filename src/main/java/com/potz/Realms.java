package com.potz;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Los cincuenta reinos: entrada, salida, caídas, peligros del escenario y victoria. */
public final class Realms {
	public static final List<String> NAMES = Ruins.ruins().stream().map(Ruins.Site::realm).toList();
	private static final int SEALED = 0, ALIVE = 1, CLEARED = 2;

	public record Return(String dim, Vec3 pos) { static final Codec<Return> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.fieldOf("dim").forGetter(Return::dim), Vec3.CODEC.fieldOf("pos").forGetter(Return::pos)).apply(i, Return::new)); }
	private static final AttachmentType<Return> RETURN = AttachmentRegistry.create(Potz.id("return"), b -> b.persistent(Return.CODEC).copyOnDeath());
	private static final AttachmentType<Integer> STATE = AttachmentRegistry.create(Potz.id("realm_state"), b -> b.persistent(Codec.INT));

	private static final java.util.Map<String, Integer> INDEX = new java.util.HashMap<>();
	static { for (int i = 0; i < NAMES.size(); i++) INDEX.put(NAMES.get(i), i); }

	private Realms() { }

	/** Índice del reino de esta dimensión, o -1. */
	public static int of(Level l) { return l.dimension().identifier().getNamespace().equals(Potz.ID) ? INDEX.getOrDefault(l.dimension().identifier().getPath(), -1) : -1; }
	public static ServerLevel level(net.minecraft.server.MinecraftServer s, int i) { return s.getLevel(ResourceKey.create(Registries.DIMENSION, Potz.id(NAMES.get(i)))); }
	public static int floor(int i) { return Build.meta(NAMES.get(i)).ground(); }

	static void register() {
		ServerTickEvents.END_LEVEL_TICK.register(l -> { int r = of(l); if (r >= 0) tick(l, r); });
		PlayerBlockBreakEvents.BEFORE.register((l, p, pos, s, be) -> { int r; if (p.isCreative() || (r = of(l)) < 0 || be != null || !sealed(r, pos)) return true; if (p instanceof ServerPlayer sp) sp.sendOverlayMessage(Component.translatable("potz.realm.sealed")); return false; });
		// Nadie se encierra a construir en mitad del combate.
		UseBlockCallback.EVENT.register((p, l, hand, hit) -> { if (of(l) < 0 || p.isCreative()) return InteractionResult.PASS; BlockState s = l.getBlockState(hit.getBlockPos()); if (s.is(Content.ALTAR) || s.getBlock() instanceof ChestBlock) return p.isSecondaryUseActive() ? InteractionResult.FAIL : InteractionResult.PASS; var i = p.getItemInHand(hand).getItem(); return i instanceof net.minecraft.world.item.BlockItem || i instanceof net.minecraft.world.item.BucketItem || i instanceof net.minecraft.world.item.EndCrystalItem || i instanceof net.minecraft.world.item.FlintAndSteelItem || i instanceof net.minecraft.world.item.FireChargeItem ? InteractionResult.FAIL : InteractionResult.PASS; });
		Quests.onPlayerSecond(p -> { var g = p.getAttribute(Attributes.GRAVITY); int r = of(p.level()); if (g == null) return; if (r < 0 || Ruins.get(r).gravity() == 1) g.removeModifier(Potz.id("realm")); else g.addOrUpdateTransientModifier(new AttributeModifier(Potz.id("realm"), Ruins.get(r).gravity() - 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); });
	}

	/** Jefes que faltan para que responda el altar: el Devorador pide los nueve clásicos; el Arquitecto, al Devorador y otros 24. */
	static int missing(ServerPlayer p, int r) {
		if (r != Ruins.DEVOURER && r != Ruins.ARCHITECT) return 0; int n = 0;
		for (int i = 0; i < Ruins.COUNT; i++) if (i != r && (r == Ruins.ARCHITECT || i < 9) && Quests.count(p, "kill:" + Spec.BOSSES.get(i)) > 0) n++;
		if (r == Ruins.DEVOURER) return 9 - n; int need = 25 - n; return Quests.count(p, "kill:void_devourer") > 0 ? Math.max(0, need) : Math.max(1, need);
	}

	// ---------------------------------------------------------------- cruzar el velo
	static void open(ServerLevel from, BlockPos pos, BlockState state, ServerPlayer who) { open(from, pos, state, who, 0); }
	static void open(ServerLevel from, BlockPos pos, BlockState state, ServerPlayer who, int rank) {
		int r = state.getValue(Altar.REALM); if (r >= Ruins.COUNT) { Myths.challenge(from, pos, state, who, rank); return; } ServerLevel realm = level(from.getServer(), r); if (realm == null) { Potz.LOG.error("Falta la dimensión del reino {}", r); who.sendOverlayMessage(Component.translatable("potz.altar.missing")); return; }
		if (!who.isCreative()) { int left = missing(who, r); if (left > 0) { who.sendOverlayMessage(Component.translatable(r == Ruins.ARCHITECT ? "potz.altar.locked_architect" : "potz.altar.locked", left)); return; } }
		boolean fighting = realm.getAttachedOrElse(STATE, SEALED) == ALIVE, empty = realm.players().isEmpty();
		if (!fighting && !state.getValue(Altar.CHARGED)) { who.sendOverlayMessage(Component.translatable("potz.altar.uncharged")); return; }
		who.sendOverlayMessage(Component.translatable(fighting ? "potz.altar.busy" : "potz.altar.open"));
		if (!fighting) { from.setBlockAndUpdate(pos, state.setValue(Altar.CHARGED, false)); realm.setAttached(STATE, ALIVE); }
		Vec3 c = Vec3.atCenterOf(pos); Fx.sound(from, c, SoundEvents.END_PORTAL_SPAWN, 1.5f, .7f);
		Fx.repeat(from, null, 20, 2, i -> { for (int a = 0; a < 5; a++) { double q = i * .35 + a * 1.2566, rr = 6 - i * .28; from.sendParticles(ParticleTypes.REVERSE_PORTAL, c.x + Math.cos(q) * rr, c.y + i * .12, c.z + Math.sin(q) * rr, 4, .05, .05, .05, .01); } });
		Fx.later(from, 40, () -> { List<ServerPlayer> party = from.getPlayers(p -> p.isAlive() && !p.isSpectator() && p.position().distanceTo(c) < 12); int n = 0; for (ServerPlayer p : party) enter(p, realm, r, n++, rank); if (!party.isEmpty()) awaken(realm, r, party.size(), rank, empty); });
	}

	/** Apunta a dónde volver al salir de un reino, de la Torre o del Trono. */
	static void remember(ServerPlayer p) { if (of(p.level()) < 0 && !Tower.in(p.level())) p.setAttached(RETURN, new Return(p.level().dimension().identifier().toString(), p.position())); }
	public static void enter(ServerPlayer p, ServerLevel realm, int r, int slot) { enter(p, realm, r, slot, 0); }
	static void enter(ServerPlayer p, ServerLevel realm, int r, int slot, int rank) {
		remember(p);
		p.stopRiding(); p.teleport(new TeleportTransition(realm, entry(r).add((slot + 1) / 2 * (slot % 2 == 0 ? 1.2 : -1.2), 0, 0), Vec3.ZERO, 0, 0, TeleportTransition.PLAY_PORTAL_SOUND)); p.resetFallDistance(); Fx.effect(p, MobEffects.RESISTANCE, 60, 4);
		Quests.bump(p, "realm:" + r, 1); Herald.place(p, Ruins.get(r), Component.translatable("potz.sign.realm"), Component.translatable("realm.potz." + r), Component.translatable("potz.sign.boss", Component.translatable("entity.potz." + Spec.BOSSES.get(r))), rank);
	}
	/** Lo único que no se pica: el suelo donde se llega y se reaparece, y el del centro, donde vuelve el jefe. Sin ellos se caería al vacío en bucle. Lo que guarda cosas (cofres, mochilas de otros mods) se rompe siempre. */
	static boolean sealed(int r, BlockPos q) { int x = Math.abs(q.getX()); return q.getY() < floor(r) && (x <= 5 && Math.abs(q.getZ()) <= 5 || x <= 6 && Math.abs(q.getZ() + 17) <= 3); }
	static Vec3 entry(int r) { return new Vec3(.5, floor(r), -16.5); }
	static Vec3 heart(int r) { return new Vec3(.5, floor(r), .5); }

	/** Garantiza que haya un jefe esperando. Si quedó uno de un intento fallido, vuelve con toda la vida (lo decide él mismo: ver PotzBoss.seen). */
	public static void awaken(ServerLevel realm, int r, int newcomers) { awaken(realm, r, newcomers, 0, false); }
	/** {@code swap}: no había nadie peleando, así que un jefe de otra dificultad se cambia por el pedido. */
	static void awaken(ServerLevel realm, int r, int newcomers, int rank, boolean swap) {
		Vec3 c = heart(r); realm.getChunkAt(BlockPos.containing(c));
		Fx.later(realm, 60, () -> rise(realm, r, c, 0, rank, swap));
	}
	/** Las criaturas guardadas se cargan aparte de los bloques: sin esperarlas saldría un segundo jefe. */
	private static boolean loaded(ServerLevel l) { for (int x = -3; x < 3; x++) for (int z = -3; z < 3; z++) if (!l.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.pack(x, z))) return false; return true; }
	private static void rise(ServerLevel realm, int r, Vec3 c, int tries, int rank, boolean swap) {
		if (tries < 15 && !loaded(realm)) { Fx.later(realm, 20, () -> rise(realm, r, c, tries + 1, rank, swap)); return; }
		List<PotzBoss> old = realm.getEntitiesOfClass(PotzBoss.class, AABB.ofSize(c, 160, 160, 160), PotzBoss::isAlive); if (swap && old.removeIf(b -> { if (b.rank == rank) return false; b.discard(); return true; }) && old.isEmpty()) Potz.LOG.debug("cambio de dificultad en el reino {}", r); if (!old.isEmpty()) return;
		PotzBoss b = (PotzBoss) Content.MOBS.get(Spec.BOSSES.get(r)).create(realm, EntitySpawnReason.TRIGGERED); if (b == null) return;
		Fx.repeat(realm, null, 12, 3, i -> { Fx.ring(realm, ParticleTypes.END_ROD, c.add(0, i * .4, 0), 5 - i * .4, i * .3); }); Powers.bolt(realm, c); Fx.sound(realm, c, SoundEvents.WITHER_SPAWN, 3, .7f);
		b.snapTo(c.x, c.y, c.z, 180, 0); b.setHome(c); b.rank(rank); realm.addFreshEntity(b); realm.setAttached(STATE, ALIVE);
	}

	static void leave(ServerPlayer p, boolean quiet) {
		Return b = p.getAttached(RETURN); ServerLevel to = b == null ? null : p.level().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, net.minecraft.resources.Identifier.parse(b.dim())));
		if (to == null) p.teleport(TeleportTransition.createDefault(p, TeleportTransition.PLAY_PORTAL_SOUND)); else p.teleport(new TeleportTransition(to, b.pos(), Vec3.ZERO, p.getYRot(), 0, TeleportTransition.PLAY_PORTAL_SOUND));
		p.resetFallDistance(); if (!quiet) p.sendOverlayMessage(Component.translatable("potz.realm.exit"));
	}

	static void title(ServerPlayer p, Component big, Component small, int in, int stay, int out) { p.connection.send(new ClientboundSetTitlesAnimationPacket(in, stay, out)); p.connection.send(new ClientboundSetSubtitleTextPacket(small)); p.connection.send(new ClientboundSetTitleTextPacket(big)); }

	private static void tick(ServerLevel l, int r) {
		int g = floor(r);
		for (ServerPlayer p : List.copyOf(l.players())) if (p.isAlive() && !p.isSpectator() && !p.isCreative() && (p.getY() < g - 14 || Math.hypot(p.getX(), p.getZ()) > 80)) { Vec3 e = entry(r); p.teleportTo(e.x, e.y, e.z); p.setDeltaMovement(Vec3.ZERO); p.resetFallDistance(); Fx.effect(p, MobEffects.SLOW_FALLING, 20, 0); p.hurtServer(l, Fx.ruin(l, null), 9); p.sendOverlayMessage(Component.translatable("potz.realm.fall")); }
	}

	/** El jefe cayó en su reino: cofre único, altar abierto y silencio. */
	static void conquered(ServerLevel l, PotzBoss b) {
		int r = of(l), at = b.spec.index(); if (at < Ruins.COUNT && r != at) return;
		if (r >= 0) l.setAttached(STATE, CLEARED); BlockPos pos = r >= 0 ? new BlockPos(0, floor(r), 0) : BlockPos.containing(b.arena()); int n = Math.min(4, Math.max(1, l.getPlayers(p -> p.position().distanceTo(b.arena()) < 80).size())) + b.rank; // más dificultad, más cofres
		for (int i = 0; i < n; i++) { BlockPos at0 = pos.offset(i * 2 - n + 1, 0, 0), q = l.getBlockState(at0).is(Content.ALTAR) ? at0.above() : at0; l.setBlockAndUpdate(q, Blocks.AIR.defaultBlockState()); l.setBlockAndUpdate(q, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH)); RandomizableContainer.setBlockEntityLootTable(l, l.getRandom(), q, ResourceKey.create(Registries.LOOT_TABLE, Potz.id("chests/realm_" + b.spec.id()))); }
		Vec3 c = Vec3.atCenterOf(pos); Fx.sound(l, c, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 2, .8f); Fx.repeat(l, null, 30, 3, i -> { Fx.ring(l, ParticleTypes.TOTEM_OF_UNDYING, c.add(0, i * .3, 0), 3 + i * .2, i * .2); Fx.burst(l, ParticleTypes.END_ROD, c.add(0, i * .5, 0), 6, .3, .05); });
		for (ServerPlayer p : l.getPlayers(p -> p.position().distanceTo(c) < 80)) Herald.show(p, Herald.WON, Component.translatable("potz.sign.fallen"), Component.translatable("entity.potz." + b.spec.id()), Component.translatable(r >= 0 ? "potz.realm.cleared" : "potz.myth.cleared"), Herald.stars(b.spec, b.rank), b.spec.index() < 0 ? 0xFFD868 : Ruins.get(b.spec.index()).color(), Herald.emblem(b.spec.id()));
	}

	// ---------------------------------------------------------------- cada reino pelea a su manera
	static void hazard(PotzBoss b, ServerLevel l, List<ServerPlayer> ps, int age) {
		int r = of(l); if (r < 0 || r != b.spec.index()) return; int f = b.phase(); var rnd = l.getRandom(); Vec3 c = b.arena(); ServerPlayer any = ps.get(rnd.nextInt(ps.size()));
		switch (r) {
			case 0 -> { if (age % (150 - 30 * f) == 0) Powers.rain(ParticleTypes.SOUL, 4 + 2 * f, 7, 2.4, 30, 5, Bestiary.BONE, .8, Powers.UP).run(b, l, any); } // lápidas que caen del cielo invertido
			case 1 -> { if (age % (170 - 30 * f) == 0) for (ServerPlayer p : ps) Fx.beam(l, b, p.position().add(0, 26, 0), p.position(), 1.2, 26, Bestiary.WEB, b.dmg(.6), b.ruin(.8), t -> Fx.effect(t, MobEffects.SLOWNESS, 60, 3)); } // hilos del telar
			case 2 -> { if (age % 400 == 0) { Fx.sound(l, c, SoundEvents.BELL_RESONATE, 3, .5f); Powers.timeStop(40, 34, Bestiary.SAND, 1.1).run(b, l, any); } if (age % 120 == 60) Powers.rain(ParticleTypes.WHITE_ASH, 5, 9, 2.6, 26, 4, Bestiary.SAND, .8, Powers.fx(MobEffects.BLINDNESS, 2, 0)).run(b, l, any); }
			case 3 -> { for (ServerPlayer p : ps) if (!p.isSprinting() && p.getDeltaMovement().horizontalDistanceSqr() < .004) { if (age % 2 == 0) p.setTicksFrozen(Math.min(300, p.getTicksFrozen() + 5)); } if (age % 220 == 0) Powers.wave(28, .6, 24, Bestiary.ICE, 1, 1, Powers.FREEZE).run(b, l, any); } // quedarse quieto congela
			case 4 -> { if (age % (160 - 30 * f) == 0) for (int i = 0; i < 5; i++) { double a = rnd.nextDouble() * 6.283, q = rnd.nextDouble() * 18; Vec3 p = c.add(Math.cos(a) * q, 0, Math.sin(a) * q); Fx.zone(l, b, p, 3, 34, Bestiary.MIRE, b.dmg(.5), b.ruin(.6), t -> { Fx.effect(t, MobEffects.LEVITATION, 40, 3); Fx.effect(t, MobEffects.POISON, 80, 1); }); } }
			case 5 -> { double a = age * .004; Vec3 w = new Vec3(Math.cos(a), 0, Math.sin(a)); if (age % 200 > 110) for (ServerPlayer p : ps) if (age % 4 == 0) { Fx.launch(p, w.x * .085, 0, w.z * .085); l.sendParticles(ParticleTypes.CLOUD, p.getX() - w.x * 5, p.getY() + 1, p.getZ() - w.z * 5, 0, w.x, .02, w.z, .9); } if (age % (130 - 25 * f) == 0) Powers.lightning(3 + f, 8, 2.8, 6, .9).run(b, l, any); }
			case 6 -> { if (age % (240 - 40 * f) == 0) { Fx.sound(l, c, SoundEvents.WARDEN_HEARTBEAT, 3, .5f); Powers.wave(28, .55, 20, Bestiary.OBS, .9, 2 + f, Powers.UP).run(b, l, any); } } // la mano se cierra
			case 7 -> { if (age % (110 - 25 * f) == 0) Powers.rain(ParticleTypes.LAVA, 5 + 2 * f, 10, 3, 30, 4, Bestiary.FIRE, .9, Powers.BURN).run(b, l, any); }
			case 8 -> { if (age % (200 - 40 * f) == 0) { double a = rnd.nextDouble() * 6.283; Fx.sound(l, c, SoundEvents.BELL_BLOCK, 3, .5f); for (int i = -2; i <= 2; i++) { Vec3 s = new Vec3(-Math.sin(a), 0, Math.cos(a)).scale(i * 7), d = new Vec3(Math.cos(a), 0, Math.sin(a)).scale(24); Fx.beam(l, b, c.add(s).subtract(d).add(0, 1, 0), c.add(s).add(d).add(0, 1, 0), 1.3, 34, Bestiary.SOUL, b.dmg(.8), b.ruin(.9), null); } } } // filas del coro
			case 9 -> { if (age % 6 == 0) for (ServerPlayer p : ps) if (p.position().distanceTo(c) > 7) Fx.shove(p, c, -.035 * (1 + f), 0); if (age % (260 - 60 * f) == 0) Powers.volley(Bolt.Kind.VOID, 5, .3, .5, 10, 2, .8).run(b, l, any); if (age % 500 == 250) Powers.flip(40, 0xff60d0, 1).run(b, l, any); }
			default -> { List<String> hz = Ruins.get(r).hazards(); for (int i = 0; i < hz.size(); i++) Hazards.run(hz.get(i), b, l, ps, any, age + i * 97, f, Ruins.get(r).color()); }
		}
	}
}
