package com.potz;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** Jefe: barra, tres fases, tope de daño por golpe, escala por jugadores y peligros propios de su reino. */
public class PotzBoss extends PotzMob {
	/** Daño máximo por golpe antes de la reducción: anula mazas, TNT y camas. */
	static final float HIT_CAP = 42;
	/** El color de barra más parecido al del lugar. */
	private static BossEvent.BossBarColor color(int c) {
		int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255, hi = Math.max(r, Math.max(g, b)), lo = Math.min(r, Math.min(g, b)); if (hi - lo < 45) return BossEvent.BossBarColor.WHITE;
		if (r == hi) return g > 150 && b < 150 ? BossEvent.BossBarColor.YELLOW : b > 110 ? BossEvent.BossBarColor.PINK : BossEvent.BossBarColor.RED; if (g == hi) return BossEvent.BossBarColor.GREEN; return r > 130 ? BossEvent.BossBarColor.PURPLE : BossEvent.BossBarColor.BLUE;
	}
	private final ServerBossEvent bar = new ServerBossEvent(UUID.randomUUID(), Component.empty(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_6);
	private int phase, shield, age;
	/** Al cambiar de fase abre con la mecánica nueva. */
	private boolean opener;
	/** Último momento con alguien enfrente. Se guarda: si todos caen o huyen, el reino se descarga y nadie contaría el tiempo. */
	private long seen = -1;
	private Vec3 home;

	public PotzBoss(EntityType<? extends PotzBoss> type, Level level) {
		super(type, level); this.setPersistenceRequired(); this.bar.setColor(color(Ruins.get(this.spec.index()).color())); this.bar.setDarkenScreen(true); this.bar.setPlayBossMusic(true); this.bar.setName(this.getType().getDescription());
	}

	@Override public int phase() { return this.phase; }
	@Override public Vec3 arena() { return this.home == null ? this.position() : this.home; }
	public void setHome(Vec3 home) { this.home = home; }
	public int fightSeconds() { return this.age / 20; }

	@Override
	protected void customServerAiStep(ServerLevel level) {
		if (this.home == null) this.home = this.position();
		if (this.shield > 0) { this.shield--; if (this.shield % 5 == 0) Fx.ring(level, Fx.dust(0xffffff, 1.6f), this.position(), this.getBbWidth(), this.shield); return; }
		super.customServerAiStep(level);
		List<ServerPlayer> near = this.fighters(level);
		long now = level.getGameTime(); if (this.seen >= 0 && now - this.seen > 100 && (this.age > 0 || this.getHealth() < this.getMaxHealth())) { this.setHealth(this.getMaxHealth()); this.phase = 0; this.age = 0; this.removeEffect(MobEffects.SPEED); }
		if (!near.isEmpty()) {
			this.seen = now; this.age++; Realms.hazard(this, level, near, this.age);
			if (this.getTarget() == null || !this.getTarget().isAlive() || this.age % 200 == 0) this.setTarget(near.get(this.random.nextInt(near.size())));
			if (this.getTarget() instanceof ServerPlayer t && t.level() != level) this.setTarget(null);
		}
		float f = this.getHealth() / this.getMaxHealth(); this.bar.setProgress(f);
		int next = f < .33f ? 2 : f < .66f ? 1 : 0;
		if (next > this.phase) { this.phase = next; this.shield = 50; this.opener = true; this.announce(level); }
		if (this.opener && this.shield <= 0 && this.idle() && this.getTarget() instanceof LivingEntity t && t.level() == level) { this.opener = false; for (Powers.Power p : this.spec.powers()) if (p.phase() == this.phase) { this.use(level, p, t); break; } }
		if (this.home != null && (this.position().distanceTo(this.home) > 34 || this.getY() < this.home.y - 6)) { this.teleportTo(this.home.x, this.home.y, this.home.z); this.setDeltaMovement(Vec3.ZERO); Fx.sound(level, this.home, SoundEvents.ENDERMAN_TELEPORT, 2, .5f); }
	}

	private void announce(ServerLevel level) {
		Fx.sound(level, this.position(), SoundEvents.ENDER_DRAGON_GROWL, 3, .6f); Fx.burst(level, ParticleTypes.EXPLOSION_EMITTER, this.position().add(0, 1, 0), 2, 1, 0);
		int c = Ruins.get(this.spec.index()).color(); Fx.repeat(level, this, 12, 4, i -> { Fx.ring(level, Fx.dust(c, 2.4f), this.floor(), 1 + i * 1.6, i * .2); Fx.ring(level, Fx.dust(c, 1.6f), this.floor().add(0, i * .3, 0), 2.2 + this.getBbWidth() - i * .15, i * .5); });
		for (ServerPlayer p : this.fighters(level)) { p.sendOverlayMessage(Component.translatable("potz.boss.phase", this.getDisplayName(), this.phase + 1)); Fx.shove(p, this.position(), 1.4, .5); }
		Fx.effect(this, MobEffects.SPEED, 99999, this.phase - 1);
	}

	public List<ServerPlayer> fighters(ServerLevel level) { Vec3 c = this.arena(); return level.getPlayers(p -> p.isAlive() && !p.isSpectator() && !p.isCreative() && p.position().distanceTo(c) < 64); }

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, damage);
		if (this.shield > 0 || source.getEntity() == null || source.getEntity().distanceTo(this) > 40) return false;
		double k = Spec.taken(this.spec) / (1 + .5 * Math.max(0, this.fighters(level).size() - 1));
		return super.hurtServer(level, source, (float) (Math.min(damage, HIT_CAP) * k));
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (this.level() instanceof ServerLevel level) {
			this.bar.removeAllPlayers(); int s = this.fightSeconds(); List<ServerPlayer> team = level.getPlayers(p -> !p.isSpectator() && p.position().distanceTo(this.arena()) < 80);
			for (ServerPlayer p : team) { p.sendSystemMessage(Component.translatable("potz.boss.defeated", this.getDisplayName(), s)); Quests.bossKilled(p, this.spec.id(), s); }
			for (PotzMob m : level.getEntitiesOfClass(PotzMob.class, this.getBoundingBox().inflate(60), m -> m.minion)) m.kill(level);
			Realms.conquered(level, this);
		}
	}

	@Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); this.bar.addPlayer(p); }
	@Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); this.bar.removePlayer(p); }
	@Override public void remove(RemovalReason why) { this.bar.removeAllPlayers(); super.remove(why); }
	@Override public boolean removeWhenFarAway(double d) { return false; }
	@Override public boolean canUsePortal(boolean ignorePassenger) { return false; }
	@Override protected boolean canRide(net.minecraft.world.entity.Entity e) { return false; }
	@Override protected void addAdditionalSaveData(ValueOutput out) { super.addAdditionalSaveData(out); out.putInt("PotzPhase", this.phase); out.putInt("PotzAge", this.age); out.putLong("PotzSeen", this.seen); if (this.home != null) out.store("PotzHome", Vec3.CODEC, this.home); }
	@Override protected void readAdditionalSaveData(ValueInput in) { super.readAdditionalSaveData(in); this.phase = in.getIntOr("PotzPhase", 0); this.age = in.getIntOr("PotzAge", 0); this.seen = in.getLongOr("PotzSeen", -1); this.home = in.read("PotzHome", Vec3.CODEC).orElse(null); }
	static BlockPos under(PotzBoss b) { return BlockPos.containing(b.arena()); }
}
