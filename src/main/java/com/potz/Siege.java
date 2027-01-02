package com.potz;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Asedio a la base: solo empieza al plantar el estandarte. Cinco oleadas y un jefe; quien cae es el estandarte, nunca los bloques del jugador. */
public final class Siege {
	private static final List<Siege> ACTIVE = new ArrayList<>();
	static final int WAVES = 5, COUNTDOWN = 600, SAFE = 72;

	/** El estandarte. Plantarlo empieza la cuenta atrás; romperlo la anula. */
	public static final class Banner extends Block {
		private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 16, 11);
		public Banner(BlockBehaviour.Properties p) { super(p); }
		@Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
		@Override public void setPlacedBy(Level l, BlockPos pos, BlockState s, LivingEntity by, ItemStack i) { super.setPlacedBy(l, pos, s, by, i); if (l instanceof ServerLevel sl && by instanceof ServerPlayer p) begin(sl, pos, p); }
		@Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player who, BlockHitResult h) { if (l instanceof ServerLevel sl && who instanceof ServerPlayer p) begin(sl, pos, p); return InteractionResult.SUCCESS; }
	}

	private final ServerLevel level; private final BlockPos pos; private final Vec3 c; private final int tier; private int wave, wait = COUNTDOWN, total, idle; private double hp = 100; private PotzBoss boss; private final List<PotzMob> alive = new ArrayList<>();
	private final ServerBossEvent bar = new ServerBossEvent(UUID.randomUUID(), Component.empty(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
	private Siege(ServerLevel l, BlockPos pos, int tier) { this.level = l; this.pos = pos.immutable(); this.c = Vec3.atBottomCenterOf(pos); this.tier = tier; }

	/** Empieza un asedio en ese estandarte si no hay otro cerca. */
	public static boolean begin(ServerLevel l, BlockPos pos, ServerPlayer p) {
		if (near(l, pos)) { p.sendOverlayMessage(Component.translatable("potz.siege.already")); return false; }
		if (Realms.of(l) >= 0 || Tower.in(l) || l.getDifficulty() == Difficulty.PEACEFUL) { p.sendOverlayMessage(Component.translatable("potz.siege.no")); return false; }
		if (Ward.safe(l, pos)) { p.sendOverlayMessage(Component.translatable("potz.siege.ward")); return false; }
		Siege s = new Siege(l, pos, Horde.reach(p)); ACTIVE.add(s); for (ServerPlayer q : s.crowd()) Herald.show(q, Herald.HORDE, Component.translatable("potz.siege.title"), Component.translatable("potz.sign.siege"), Component.translatable("potz.siege.soon", COUNTDOWN / 20), Math.min(10, Herald.tier(s.tier) + 1), 0xFF4A38, new ItemStack(Content.item("siege_banner"))); Fx.sound(l, s.c, SoundEvents.RAID_HORN.value(), 6, .6f); return true;
	}
	/** Zona protegida: ninguna habilidad abre cráteres cerca de un asedio. */
	static boolean near(ServerLevel l, BlockPos q) { for (Siege s : ACTIVE) if (s.level == l && s.pos.distSqr(q) < SAFE * SAFE) return true; return false; }
	public static int active() { return ACTIVE.size(); }
	static void clear() { ACTIVE.clear(); }
	static void register() { ServerTickEvents.END_SERVER_TICK.register(s -> ACTIVE.removeIf(Siege::tick)); }
	/** Para las pruebas: salta la espera. */
	public static void hurry() { for (Siege s : ACTIVE) s.wait = Math.min(s.wait, 1); }

	private List<ServerPlayer> crowd() { return this.level.getPlayers(p -> !p.isSpectator() && p.position().distanceTo(this.c) < 64); }

	private boolean tick() {
		if (!this.level.isLoaded(this.pos)) { return ++this.idle > 1200 && this.end(false); } if (!this.level.getBlockState(this.pos).is(Content.block("siege_banner"))) return this.end(false);
		this.alive.removeIf(m -> !m.isAlive() || m.isRemoved()); long t = this.level.getGameTime(); List<ServerPlayer> crowd = this.crowd();
		if (t % 10 == 0) { for (ServerPlayer p : List.copyOf(this.bar.getPlayers())) if (!crowd.contains(p)) this.bar.removePlayer(p); for (ServerPlayer p : crowd) this.bar.addPlayer(p); this.idle = crowd.stream().anyMatch(LivingEntity::isAlive) ? 0 : this.idle + 10; if (this.idle > 600) return this.end(false); }
		if (this.wait > 0) { this.wait--; if (this.wave == 0) { this.bar.setProgress(Math.min(1, (float) this.wait / COUNTDOWN)); if (this.wait % 20 == 0) this.bar.setName(Component.translatable("potz.horde.siege.soon", this.wait / 20)); if (this.wait > 0 && this.wait <= 100 && this.wait % 20 == 0) Fx.sound(this.level, this.c, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 3, .6f); } return false; }
		if (this.alive.isEmpty()) { if (this.wave > WAVES) return this.end(true); if (this.wave > 0 && this.total > 0) { this.total = 0; this.wait = 160; for (ServerPlayer p : crowd) p.sendOverlayMessage(Component.translatable("potz.siege.breath")); return false; } this.next(crowd); }
		if (t % 20 == 0) { this.march(); if (this.hp <= 0) return this.end(false); this.bar.setProgress(Math.clamp(this.boss != null && this.boss.isAlive() ? this.boss.getHealth() / this.boss.getMaxHealth() : (float) this.alive.size() / Math.max(1, this.total), 0, 1)); this.bar.setName(Component.translatable("potz.horde.siege.bar", Math.min(this.wave, WAVES + 1), WAVES + 1, (int) this.hp, Math.min(10, Herald.tier(this.tier) + 1))); }
		return false;
	}
	/** Quien no tiene presa va a por el estandarte; a su lado, lo desgasta. */
	private void march() {
		int gnaw = 0; for (PotzMob m : this.alive) { double d = m.position().distanceTo(this.c); if (d < 4 + m.getBbWidth()) gnaw += m.spec.boss() ? 3 : 1; if (d > 60 && !m.spec.boss()) { Vec3 q = Horde.spot(this.level, this.c, 14, 26); if (q != null) m.teleportTo(q.x, q.y, q.z); }
			if (m.getTarget() == null || !m.getTarget().isAlive()) { ServerPlayer p = null; for (ServerPlayer q : this.crowd()) if (q.isAlive() && !q.isCreative() && !Revive.down(q) && q.distanceTo(m) < 18 && (p == null || q.distanceTo(m) < p.distanceTo(m))) p = q; if (p != null) m.setTarget(p); else m.getNavigation().moveTo(this.c.x, this.c.y, this.c.z, 1); } }
		if (gnaw > 0) { this.hp -= gnaw * .7; Fx.burst(this.level, ParticleTypes.CRIT, this.c.add(0, 1, 0), 6, .4, .1); Fx.sound(this.level, this.c, SoundEvents.SHIELD_BLOCK.value(), .8f, .7f); }
	}
	private void next(List<ServerPlayer> crowd) {
		this.wave++; var rnd = this.level.getRandom(); int party = Math.max(1, crowd.size());
		if (this.wave > WAVES) { List<Ruins.Site> ok = Ruins.ruins().stream().filter(s -> s.tier() == this.tier && s.index() != Ruins.DEVOURER && s.index() != Ruins.ARCHITECT).toList(); Vec3 q = Horde.spot(this.level, this.c, 12, 20); if (q == null) q = this.c.add(8, 1, 0); this.boss = event(this.level, ok.get(rnd.nextInt(ok.size())).boss(), q, this.c); if (this.boss != null) this.alive.add(this.boss); }
		else { List<Horde.Band> ok = Horde.BANDS.stream().filter(b -> b.tier() <= this.tier && b.tier() >= this.tier - 1).toList(); Horde.Band b = ok.get(rnd.nextInt(ok.size())); int n = Config.pack(this.level.getDifficulty(), 5 + this.wave * 2 + (party - 1) * 3); for (int i = 0; i < n; i++) this.add(b.mobs().get(rnd.nextInt(b.mobs().size())), false); if (this.wave >= 3) this.add(b.captain(), true); }
		this.total = this.alive.size(); if (this.total == 0) { this.wave--; this.wait = 100; return; } for (ServerPlayer p : crowd) { if (this.boss != null) Herald.place(p, Ruins.byBoss(this.boss.spec.id()), Component.translatable("potz.siege.boss"), this.boss.getType().getDescription(), Component.translatable("potz.sign.siege"), 0); else p.sendOverlayMessage(Component.translatable("potz.siege.wave", this.wave, WAVES)); } Fx.sound(this.level, this.c, SoundEvents.RAID_HORN.value(), 5, .9f);
	}
	private void add(String id, boolean captain) { Vec3 q = Horde.spot(this.level, this.c, 14, 26); if (q == null) return; PotzMob m = Horde.make(this.level, id, q, captain); if (m != null) this.alive.add(m); }

	/** Jefe fuera de su reino: no deja cofres ni cambia bloques. */
	static PotzBoss event(ServerLevel l, String id, Vec3 at, Vec3 home) {
		if (!(Content.MOBS.get(id).create(l, EntitySpawnReason.EVENT) instanceof PotzBoss b)) return null; b.event = true; b.snapTo(at.x, at.y, at.z, 0, 0); b.setHome(home); l.addFreshEntity(b); return b;
	}

	private boolean end(boolean won) {
		this.bar.removeAllPlayers(); for (PotzMob m : this.alive) { m.horde = false; m.discard(); } if (this.level.isLoaded(this.pos) && this.level.getBlockState(this.pos).is(Content.block("siege_banner"))) this.level.removeBlock(this.pos, false); Fx.sound(this.level, this.c, won ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE : SoundEvents.SHIELD_BREAK.value(), 3, .8f);
		for (ServerPlayer p : this.crowd()) { Herald.show(p, won ? Herald.WON : Herald.LOST, Component.translatable("potz.sign.siege"), Component.translatable(won ? "potz.siege.won" : "potz.siege.lost"), Component.translatable(won ? "potz.siege.won.hint" : "potz.siege.lost.hint"), 0, won ? 0xFFD868 : 0xFF6050, new ItemStack(Content.item("siege_banner"))); if (!won || !p.isAlive()) continue;
			Quests.bump(p, "siege:*", 1); Quests.bump(p, "horde:*", 1); p.giveExperiencePoints(400 + 250 * this.tier); Gear.give(p, "hunter_mark", 12 + 4 * this.tier); Gear.give(p, "ascension_core", 1 + this.tier / 2); Gear.give(p, Content.TIERS[this.tier] + "_ingot", 4 + this.tier); Gear.give(p, "vital_elixir", 3); }
		return true;
	}
}
