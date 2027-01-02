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
	/** 0 normal, 1 heroico, 2 mítico. */
	public int rank;
	/** Convocado fuera de su reino (asedio, Torre): no abre cofres ni cuenta como ruina conquistada. */
	public boolean event;
	/** Refuerzo de los pisos altos de la Torre: 0.5 es la mitad más de vida y de daño. */
	double over;
	/** Rasgo mítico: tormenta, escarcha, sangre o hierro. */
	private int trait;
	private static final String[] TRAITS = {"storm", "frost", "blood", "iron"};
	double might() { return new double[] {1, 1.3, 1.65}[this.rank] * (1 + this.over); }
	/** Se elige antes de que entre al mundo. */
	void rank(int n) { this.rank = Math.clamp(n, 0, 2); this.trait = this.random.nextInt(TRAITS.length); if (this.rank == 2 && this.trait == 3) this.limit = 170; this.bar.setName(this.label()); if (this.rank > 0) this.xpReward *= 1 + this.rank; }
	private net.minecraft.network.chat.MutableComponent label() { var n = this.getType().getDescription().copy(); if (this.rank > 0) n.append(" · ").append(Component.translatable("potz.rank." + (this.rank == 1 ? "heroic" : "mythic")).withStyle(this.rank == 1 ? net.minecraft.ChatFormatting.AQUA : net.minecraft.ChatFormatting.LIGHT_PURPLE)); if (this.rank == 2) n.append(" · ").append(Component.translatable("potz.trait." + TRAITS[this.trait])); return n; }
	private void mythic(ServerLevel level, List<ServerPlayer> near) {
		if (this.rank < 2 || near.isEmpty() || this.staggered > 0) return;
		if (this.trait == 0 && this.age % 160 == 80) for (ServerPlayer p : near) Fx.zone(level, this, Fx.ground(level, p.position().add(0, 1, 0)), 3, 30, 0x80d8ff, this.dmg(.45), this.ruin(.5), t -> Vfx.bolt(level, t.position().add(0, 12, 0), t.position(), .3, 0x80d8ff, 12));
		if (this.trait == 1 && this.age % 20 == 0) for (ServerPlayer p : near) if (p.distanceTo(this) < 7 + this.getBbWidth()) p.setTicksFrozen(Math.min(300, p.getTicksFrozen() + 45));
	}
	private int phase, shield, age;
	/** Al cambiar de fase abre con la mecánica nueva. */
	private boolean opener;
	/** Último momento con alguien enfrente. Se guarda: si todos caen o huyen, el reino se descarga y nadie contaría el tiempo. */
	private long seen = -1;
	private Vec3 home;
	/** Postura: se llena a golpes hasta `limit` y entonces se rompe. Cada rotura cuesta un poco más que la anterior. */
	private static final int BROKEN = 80;
	private static final double FRAIL = 1.35;
	private double poise, limit = 100;
	private int staggered, exposed, poiseRest, calm, finale, opening;
	/** Último recurso ya gastado. */
	private boolean spent, busy;
	private Powers.Power last;
	/** Ticks que lleva cada jugador en el combate: a los pocos segundos se le presenta el jefe. */
	private final java.util.Map<UUID, Integer> met = new java.util.HashMap<>();

	/** Para la barra: centésimas de postura y, en centenas, qué le pasa: 1 vendido, 2 aturdido, 3 cambiando de fase. */
	private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> MEND = net.minecraft.network.syncher.SynchedEntityData.defineId(PotzBoss.class, net.minecraft.network.syncher.EntityDataSerializers.INT);
	public static final int SOLD = 1, DAZED = 2, WARDED = 3;
	@Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(MEND, 0); }
	public float poised() { return this.entityData.get(MEND) % 1000 / 100f; }
	public int plight() { return this.entityData.get(MEND) / 1000; }
	private void mend() { int n = (int) Math.round(this.poise / this.limit * 50) * 2 + 1000 * (this.staggered > 0 ? DAZED : this.shield > 0 ? WARDED : this.exposed > 0 ? SOLD : 0); if (n != this.entityData.get(MEND)) this.entityData.set(MEND, n); }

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
		this.mend(); if (this.shield > 0) { this.shield--; return; }
		super.customServerAiStep(level);
		List<ServerPlayer> near = this.fighters(level); this.balance(level); this.greet(near);
		long now = level.getGameTime(); if (this.seen >= 0 && now - this.seen > 100 && (this.age > 0 || this.getHealth() < this.getMaxHealth())) { this.setHealth(this.getMaxHealth()); this.phase = 0; this.age = 0; this.removeEffect(MobEffects.SPEED); this.poise = 0; this.limit = 100; this.spent = false; this.finale = 0; this.met.clear(); }
		if (!near.isEmpty()) {
			this.seen = now; this.age++; if (this.staggered <= 0) Realms.hazard(this, level, near, this.age); this.mythic(level, near);
			if (this.getTarget() == null || !this.getTarget().isAlive() || this.age % 200 == 0) this.setTarget(near.get(this.random.nextInt(near.size())));
			if (this.getTarget() instanceof ServerPlayer t && t.level() != level) this.setTarget(null);
		}
		float f = this.getHealth() / this.getMaxHealth(); this.bar.setProgress(f);
		int next = f < .33f ? 2 : f < .66f ? 1 : 0;
		if (next > this.phase && this.staggered <= 0) { this.phase = next; this.shield = 50; this.opener = true; this.announce(level); }
		if (this.opener && this.shield <= 0 && this.idle() && this.getTarget() instanceof LivingEntity t && t.level() == level) { this.opener = false; for (Powers.Power p : this.spec.powers()) if (p.phase() == this.phase) { this.use(level, p, t); break; } }
		this.lastStand(level, f);
		if (this.home != null && (this.position().distanceTo(this.home) > 34 || this.getY() < this.home.y - 6)) { this.teleportTo(this.home.x, this.home.y, this.home.z); this.setDeltaMovement(Vec3.ZERO); Fx.sound(level, this.home, SoundEvents.ENDERMAN_TELEPORT, 2, .5f); }
	}

	// ---------------------------------------------------------------- postura
	/** Suma rotura de postura: 100 la rompe entera la primera vez. La llaman los golpes y las armas que quiebran la guardia. */
	public void poise(ServerLevel level, double amount) {
		if (amount <= 0 || this.shield > 0 || this.poiseRest > 0 || !this.isAlive() || this.cast() == Powers.BURIED) return;
		double was = this.poise / this.limit; this.poise += amount * (this.exposed > 0 ? 1.6 : 1); this.calm = 0; double now = this.poise / this.limit;
		if (now >= 1) { this.shatter(level); return; }
		if (was < .7 && now >= .7) { Vfx.crack(level, this.floor(), 1.5 + this.getBbWidth(), 0xffd040, 0xfff4c0, 40); Fx.burst(level, ParticleTypes.CRIT, this.getBoundingBox().getCenter(), 18, this.getBbWidth() * .4, .2); Fx.sound(level, this.position(), SoundEvents.ANVIL_LAND, .8f, .6f); } // ya se tambalea
	}
	private void shatter(ServerLevel level) {
		this.poise = 0; this.limit = Math.min(200, this.limit + 20); this.staggered = BROKEN; this.poiseRest = BROKEN + 140; this.exposed = this.opening = 0; this.busy = false; this.stagger(BROKEN);
		Vec3 o = this.floor(), q = this.getBoundingBox().getCenter(); double w = this.getBbWidth(); int a = 0xffd040, b = 0xfff4c0;
		Vfx.blast(level, q, 1.6 + w, a, b); Vfx.shock(level, o, 7 + w, 1.6, a, b, 18); Vfx.crack(level, o, 3 + w, a, b, BROKEN); Vfx.aura(level, this, w * .7 + .3, this.getBbHeight(), a, b, BROKEN); Vfx.sigil(level, this.position().add(0, this.getBbHeight() + .5, 0), new Vec3(0, 1, 0), .7 + w * .4, Vfx.SUN, a, b, BROKEN, this); Vfx.broken(level, this, a); Vfx.shake(level, o, 1.8, 24);
		Fx.sound(level, q, SoundEvents.SHIELD_BREAK.value(), 2.5f, .6f); Fx.sound(level, q, SoundEvents.RAVAGER_STUNNED, 2.5f, .7f);
		for (ServerPlayer p : this.fighters(level)) p.sendOverlayMessage(Component.translatable("potz.boss.poise", this.getDisplayName()).withStyle(net.minecraft.ChatFormatting.GOLD));
	}
	/** Cuentas de cada tick: aturdimiento, ventana de castigo y postura que se recupera si lo dejan tranquilo. */
	private void balance(ServerLevel level) {
		if (this.poiseRest > 0) this.poiseRest--; if (++this.calm > 100) this.poise = Math.max(0, this.poise - .4);
		if (this.staggered > 0) { this.staggered--; if (this.spec.is("fly")) this.setDeltaMovement(0, this.onGround() ? 0 : -.16, 0); if (this.staggered == 0) { this.pause(24); Fx.sound(level, this.position(), SoundEvents.RAVAGER_ROAR, 1.6f, .7f); } } // quien vuela baja planeando
		else if (this.busy && this.idle()) { this.busy = false; if (this.opening > 0) { this.exposed = this.opening; this.opening = 0; Vfx.aura(level, this, this.getBbWidth() * .7 + .2, this.getBbHeight(), 0xffd040, 0xfff4c0, this.exposed); Fx.sound(level, this.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1.6f, .6f); } }
		else if (this.exposed > 0) { this.exposed--; this.getNavigation().stop(); if (this.spec.is("fly")) this.setDeltaMovement(this.getDeltaMovement().scale(.75)); }
	}
	/** Tras un mazazo o un giro largo queda vendido un momento. */
	private static int recovery(Powers.Power p) { return p.style() == Powers.SLAM ? 28 : p.style() == Powers.SPIN && p.windup() >= 18 ? 34 : 0; }
	@Override int breather(Powers.Power p) { return (int) ((34 - 5 * this.phase + recovery(p) + (p.windup() >= 34 ? 14 : 0)) * new double[] {1, .85, .7}[this.rank]); }
	@Override boolean stale(Powers.Power p) { return p == this.last; }
	@Override public void use(ServerLevel level, Powers.Power p, LivingEntity target) { super.use(level, p, target); this.last = p; this.busy = true; this.exposed = 0; this.opening = recovery(p); this.pause(this.breather(p)); }
	/** Vendido no muerde. */
	@Override public boolean isWithinMeleeAttackRange(LivingEntity t) { return this.exposed <= 0 && super.isWithinMeleeAttackRange(t); }
	@Override public boolean doHurtTarget(ServerLevel level, net.minecraft.world.entity.Entity t) { boolean ok = this.exposed <= 0 && super.doHurtTarget(level, t); if (ok && this.rank == 2 && this.trait == 2) this.heal(this.getMaxHealth() * .008f); return ok; }

	/** Último recurso: una sola vez, avisado con dos segundos, y después queda agotado un buen rato. */
	private void lastStand(ServerLevel level, float f) {
		if (this.phase < 2 || this.opener || this.shield > 0 || !this.idle() || !(this.getTarget() instanceof LivingEntity t) || t.level() != level) return;
		if (!this.spent && f < .12f) {
			this.spent = true; this.finale = 40; this.exposed = 0; int c = Ruins.get(this.spec.index()).color(), b = Fx.light(c); Vec3 o = this.floor(); double w = this.getBbWidth(); Vfx.sigil(level, o, new Vec3(0, 1, 0), 5 + w, this.crest(), c, b, 44, this); Vfx.charge(level, this.getBoundingBox().getCenter(), 1 + w * .5, c, 0xffffff, 40, this); Vfx.pillar(level, o, 1 + w * .5, 26, c, b, 40); Fx.sound(level, o, SoundEvents.WARDEN_ROAR, 2.5f, .8f);
			for (ServerPlayer p : this.fighters(level)) Realms.title(p, Component.translatable("potz.boss.last").withStyle(z -> z.withColor(b)), Component.translatable("potz.boss.last.hint", this.getDisplayName()), 5, 45, 15);
		}
		if (this.finale <= 0) return; this.pause(10); this.getNavigation().stop(); if (--this.finale > 0) return;
		Powers.Power end = null; for (Powers.Power p : this.spec.powers()) if (end == null || p.phase() >= end.phase()) end = p; if (end != null) { this.use(level, end, t); this.opening = 70; this.pause(90); }
	}

	/** Presentación: nombre y epíteto, cuando el rótulo del reino ya se ha ido. */
	private void greet(List<ServerPlayer> near) {
		for (ServerPlayer p : near) if (this.met.merge(p.getUUID(), 1, Integer::sum) == 120) { int c = Fx.light(Ruins.get(this.spec.index()).color()); Realms.title(p, this.getType().getDescription().copy().withStyle(z -> z.withColor(c)), Component.translatableWithFallback("boss.potz." + this.spec.id() + ".epithet", "").withStyle(net.minecraft.ChatFormatting.ITALIC), 12, 50, 18); }
	}

	private void announce(ServerLevel level) {
		Fx.sound(level, this.position(), SoundEvents.ENDER_DRAGON_GROWL, 3, .6f); int c = Ruins.get(this.spec.index()).color(), b = Fx.light(c); Vec3 o = this.floor(); double w = this.getBbWidth();
		Vfx.dome(level, this.position(), Math.max(w, this.getBbHeight()) + .8, c, 0xffffff, 50, this); Vfx.sigil(level, o, new Vec3(0, 1, 0), 6 + w, this.crest(), c, b, 54, this); Vfx.pillar(level, o, 1.4 + w * .7, 30, c, b, 40); Vfx.crack(level, o, 7, c, b, 90); Crater.rubble(level, o, 5); Vfx.shake(level, o, 3.4, 40);
		Fx.repeat(level, this, 3, 9, i -> Vfx.shock(level, o, 10 + i * 5, 2.4 + i, c, b, 20)); for (int i = 0; i < 6; i++) { double a = i * 1.0472; Vfx.bolt(level, o.add(Math.cos(a) * 9, 12, Math.sin(a) * 9), o.add(Math.cos(a) * 5, 0, Math.sin(a) * 5), .3, c, 16); }
		for (ServerPlayer p : this.fighters(level)) { p.sendOverlayMessage(Component.translatable("potz.boss.phase", this.getDisplayName(), this.phase + 1)); { ServerPlayer q = p; Footing.as(this, () -> Fx.shove(q, this.position(), 1.4, .5)); } }
		Fx.effect(this, MobEffects.SPEED, 99999, 0);
	}

	/** Al caer: la luz se hunde en un vacío y luego sale toda de golpe. */
	private void fall(ServerLevel level) {
		int c = Ruins.get(this.spec.index()).color(), b = Fx.light(c); Vec3 o = this.floor(), q = this.getBoundingBox().getCenter(); Vfx.hole(level, o.add(0, this.getBbHeight() + 2.6, 0), 3.8, c, b, 34); Vfx.sigil(level, o, 9, this.crest(), c, b, 60); Vfx.shake(level, o, 2, 40);
		Fx.later(level, 32, () -> { Vfx.pillar(level, o, 3.2, 44, c, 0xffffff, 44); Vfx.blast(level, q, 6.5, c, b); for (int i = 0; i < 3; i++) Vfx.shock(level, o, 12 + i * 7, 3 + i * 1.5, c, b, 22 + i * 6); Vfx.crack(level, o, 9, c, b, 120); Crater.rubble(level, o, 7); Vfx.shake(level, o, 4, 50); Fx.sound(level, o, SoundEvents.GENERIC_EXPLODE.value(), 3, .5f); });
	}

	public List<ServerPlayer> fighters(ServerLevel level) { Vec3 c = this.arena(); return level.getPlayers(p -> p.isAlive() && !p.isSpectator() && !p.isCreative() && p.position().distanceTo(c) < 64); }

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) { if (source.getEntity() instanceof Echo e && e.spent(this)) return false;
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, damage);
		if (this.shield > 0 || source.getEntity() == null || source.getEntity().distanceTo(this) > 40) return false;
		if (Ward.safe(source.getEntity())) { if (source.getEntity() instanceof ServerPlayer p) p.sendOverlayMessage(Component.translatable("potz.ward.boss")); return false; } // nada de matarlo desde donde no puede responder
		double team = 1 + Config.get().team_penalty * Math.max(0, this.fighters(level).size() - 1), k = Spec.taken(this.spec) * new double[] {1, .6, .4}[this.rank] / (1 + this.over) / Config.get().boss_health / team * Arcana.slayer(source);
		float was = this.getHealth(); boolean full = !(source.getEntity() instanceof ServerPlayer p) || p.getAttackStrengthScale(.5f) > .9f;
		if (!super.hurtServer(level, source, (float) (Math.min(damage, HIT_CAP) * k * (this.staggered > 0 ? FRAIL : 1)))) return false;
		// cada golpe pesa por lo que duele: los cargados y las habilidades rompen bastante más que el picoteo o las ráfagas
		if (source.getEntity() instanceof Echo e) e.dealt(was - this.getHealth());
		if (source.getEntity() instanceof ServerPlayer || source.getEntity() instanceof Companion) this.poise(level, ((this.calm < 5 ? .4 : full ? 3 : 1) / team + Math.max(0, was - this.getHealth()) / this.getMaxHealth() * 450) * (full ? 1.25 : 1)); return true;
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (this.level() instanceof ServerLevel level) {
			this.bar.removeAllPlayers(); this.fall(level); int s = this.fightSeconds(); List<ServerPlayer> team = level.getPlayers(p -> !p.isSpectator() && p.position().distanceTo(this.arena()) < 80);
			for (ServerPlayer p : team) { this.record(p, s); Quests.bossKilled(p, this.spec.id(), s, this.rank, this.event && !this.spec.id().equals(Origin.ID)); if (!this.event) Spoils.boss(p, this); }
			for (PotzMob m : level.getEntitiesOfClass(PotzMob.class, this.getBoundingBox().inflate(60), m -> m.minion)) m.kill(level);
			if (!this.event) Realms.conquered(level, this); else if (this.spec.id().equals(Origin.ID)) Origin.fallen(level, this, team);
		}
	}

	/** Tiempo del combate y, si ya lo había vencido, cómo queda frente a su récord. */
	private void record(ServerPlayer p, int s) {
		p.sendSystemMessage(Component.translatable("potz.boss.defeated", this.getDisplayName(), s)); int best = Quests.count(p, "time:" + this.spec.id()); if (best <= 0) return;
		p.sendSystemMessage(s < best ? Component.translatable("potz.boss.record", best).withStyle(net.minecraft.ChatFormatting.GOLD) : Component.translatable("potz.boss.best", best).withStyle(net.minecraft.ChatFormatting.GRAY));
	}

	@Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); this.bar.addPlayer(p); }
	@Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); this.bar.removePlayer(p); }
	@Override public void remove(RemovalReason why) { this.bar.removeAllPlayers(); super.remove(why); }
	@Override public boolean removeWhenFarAway(double d) { return false; }
	/** Los jefes de un asedio o de la Torre no sobreviven a la descarga: su combate tampoco. */
	@Override public boolean shouldBeSaved() { return !this.event && super.shouldBeSaved(); }
	@Override protected boolean shouldDropLoot(ServerLevel level) { return !this.event && super.shouldDropLoot(level); }
	@Override public boolean canUsePortal(boolean ignorePassenger) { return false; }
	@Override protected boolean canRide(net.minecraft.world.entity.Entity e) { return false; }
	@Override protected void addAdditionalSaveData(ValueOutput out) { super.addAdditionalSaveData(out); out.putInt("PotzRank", this.rank); out.putInt("PotzTrait", this.trait); out.putBoolean("PotzEvent", this.event); out.putDouble("PotzOver", this.over); out.putInt("PotzPhase", this.phase); out.putInt("PotzAge", this.age); out.putBoolean("PotzSpent", this.spent); out.putLong("PotzSeen", this.seen); if (this.home != null) out.store("PotzHome", Vec3.CODEC, this.home); }
	@Override protected void readAdditionalSaveData(ValueInput in) { super.readAdditionalSaveData(in); this.rank = Math.clamp(in.getIntOr("PotzRank", 0), 0, 2); this.trait = Math.floorMod(in.getIntOr("PotzTrait", 0), TRAITS.length); this.event = in.getBooleanOr("PotzEvent", false); this.over = in.getDoubleOr("PotzOver", 0); if (this.rank > 0) this.bar.setName(this.label()); this.phase = in.getIntOr("PotzPhase", 0); this.age = in.getIntOr("PotzAge", 0); this.spent = in.getBooleanOr("PotzSpent", false); this.seen = in.getLongOr("PotzSeen", -1); this.home = in.read("PotzHome", Vec3.CODEC).orElse(null); }
	static BlockPos under(PotzBoss b) { return BlockPos.containing(b.arena()); }
}
