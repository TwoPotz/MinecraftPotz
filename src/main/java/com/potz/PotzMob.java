package com.potz;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/** Toda criatura de las ruinas: la ficha {@link Spec} define estadísticas y habilidades. */
public class PotzMob extends Monster {
	/** CAST: postura (4 bits bajos) y número de habilidad (4 altos). MOOD: fase (2 bits), parada por estatua, mímico o aturdimiento (4) y en guardia (8). */
	private static final EntityDataAccessor<Byte> CAST = SynchedEntityData.defineId(PotzMob.class, EntityDataSerializers.BYTE), MOOD = SynchedEntityData.defineId(PotzMob.class, EntityDataSerializers.BYTE);
	/** Solo cliente: esqueleto animado de esta criatura. */
	public Object rig;
	private boolean still;
	public final Spec spec;
	/** Invocada por otro: no cuenta para misiones de jefe ni suelta tanto. */
	public boolean minion;
	/** Ticks de guardia o de estar enterrada. */
	public int guard;
	/** Ticks de la postura actual; el modelo la usa para animar. */
	public int castTicks;
	/** Miembro de una horda: no olvida a su presa ni desaparece. */
	public boolean horde;
	private int castLeft, rest = 30;
	private boolean risen, awake;
	private int stunned, stunRest;
	/** Detenida por magia. Los jefes solo un instante y con descanso entre paradas. */
	public void stun(int ticks) { if (this.spec.boss()) { if (this.stunRest > 0) return; ticks = Math.min(ticks, 24); this.stunRest = 200; } this.stunned = Math.max(this.stunned, ticks); }
	private final int[] cooldowns;
	private Vec3 roam;

	public PotzMob(EntityType<? extends PotzMob> type, Level level) {
		super(type, level);
		this.spec = Spec.ALL.get(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath());
		this.cooldowns = new int[this.spec.powers().size()];
		for (int i = 0; i < this.cooldowns.length; i++) this.cooldowns[i] = 20 + this.random.nextInt(60);
		this.xpReward = this.spec.boss() ? 400 + 160 * this.spec.rank() : 6 + this.spec.tier() * 6 + (int) (this.spec.hp() / 12);
		if (this.spec.is("fly")) this.setNoGravity(true);
		if (this.spec.is("fire")) { this.setPathfindingMalus(PathType.LAVA, 0); this.setPathfindingMalus(PathType.FIRE, 0); this.setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, 0); }
		if (this.spec.is("swim")) this.setPathfindingMalus(PathType.WATER, 0);
	}

	public static AttributeSupplier.Builder attributes(Spec s) {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, s.hp()).add(Attributes.ATTACK_DAMAGE, s.dmg()).add(Attributes.MOVEMENT_SPEED, s.speed()).add(Attributes.ARMOR, s.armor())
			.add(Attributes.KNOCKBACK_RESISTANCE, s.boss() || s.is("rooted") ? 1 : s.hp() > 100 ? .8 : s.hp() > 40 ? .3 : 0).add(Attributes.FOLLOW_RANGE, s.boss() ? 64 : 32).add(Attributes.STEP_HEIGHT, s.boss() ? 2 : 1.1).add(Attributes.SCALE, s.scale()).add(Attributes.SAFE_FALL_DISTANCE, 24);
	}

	public static boolean canSpawn(EntityType<? extends PotzMob> type, ServerLevelAccessor level, EntitySpawnReason why, BlockPos pos, RandomSource random) {
		if (EntitySpawnReason.isSpawner(why)) return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
		Spec s = Spec.ALL.get(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath());
		if (level.getLevel().dimension() != Level.OVERWORLD) return checkAnyLightMonsterSpawnRules(type, level, why, pos, random);
		if (s.is("day") && random.nextInt(6) == 0 && level.canSeeSky(pos)) return checkAnyLightMonsterSpawnRules(type, level, why, pos, random);
		if (s.tier() >= 3) { // las peores solo salen de noche y cerca de quien ya ha vencido a jefes serios
			if (level.getLevel().getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), 128, false) instanceof net.minecraft.server.level.ServerPlayer p && Horde.reach(p) + 1 < s.tier()) return false;
			if (!level.getLevel().isDarkOutside() || random.nextBoolean()) return false;
		}
		return checkMonsterSpawnRules(type, level, why, pos, random);
	}

	@Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(CAST, (byte) 0); b.define(MOOD, (byte) 0); }

	public int cast() { return this.entityData.get(CAST) & 15; }
	public int mood() { return this.entityData.get(MOOD); }
	/** Habilidad en curso según el cliente: de ella saca el modelo la duración del aviso y el gesto. */
	public Powers.Power casting() { int i = this.entityData.get(CAST) >> 4 & 15; return i < this.spec.powers().size() ? this.spec.powers().get(i) : null; }
	private void setCast(int style) { this.entityData.set(CAST, (byte) style); }

	@Override
	protected void registerGoals() {
		// registerGoals corre dentro del constructor de Mob, antes de que spec exista: se leen los rasgos por el tipo.
		Spec s = Spec.ALL.get(BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).getPath());
		if (!s.is("swim")) this.goalSelector.addGoal(0, new FloatGoal(this));
		if (s.is("rooted")) this.goalSelector.addGoal(3, new RootedGoal());
		else if (!s.is("fly")) {
			this.goalSelector.addGoal(3, s.is("kite") ? new KiteGoal() : new MeleeAttackGoal(this, 1.15, true));
			this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, .8));
		}
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 12));
		this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, PotzMob.class).setAlertOthers());
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, !s.boss()));
	}

	@Override protected PathNavigation createNavigation(Level level) {
		return Spec.ALL.get(BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).getPath()).is("climb") ? new WallClimberNavigation(this, level) : super.createNavigation(level);
	}
	@Override public boolean onClimbable() { return this.spec != null && this.spec.is("climb") && this.horizontalCollision && this.getTarget() != null || super.onClimbable(); }

	// ---------------------------------------------------------------- datos que usan las habilidades
	public double dmg(double k) { return this.getAttributeValue(Attributes.ATTACK_DAMAGE) * k; }
	public double ruin(double k) { return this.spec.ruin() * k; }
	public Vec3 muzzle() { return new Vec3(this.getX(), this.getY() + this.getBbHeight() * .7, this.getZ()); }
	public Vec3 arena() { return this.position(); }
	public int phase() { return 0; }

	// ---------------------------------------------------------------- combate
	@Override
	public void tick() {
		super.tick();
		if (this.cast() != 0) this.castTicks++; else this.castTicks = 0;
		if (this.level().isClientSide()) this.trailParticles(); else this.entityData.set(MOOD, (byte) (this.phase() | (this.still ? 4 : 0) | (this.guard > 0 && this.cast() != Powers.BURIED ? 8 : 0)));
	}

	/** Flotar, flamear, chispear: cada tema deja su rastro. */
	private static final java.util.Map<String, net.minecraft.core.particles.ParticleOptions> TRAIL = java.util.Map.ofEntries(java.util.Map.entry("lantern_moth", ParticleTypes.FIREFLY), java.util.Map.entry("moth_abbot", ParticleTypes.FIREFLY), java.util.Map.entry("candle_monk", ParticleTypes.SMALL_FLAME), java.util.Map.entry("myconid", ParticleTypes.SPORE_BLOSSOM_AIR), java.util.Map.entry("spore_king", ParticleTypes.SPORE_BLOSSOM_AIR),
		java.util.Map.entry("star_acolyte", ParticleTypes.END_ROD), java.util.Map.entry("astronomer", ParticleTypes.END_ROD), java.util.Map.entry("ink_ghoul", ParticleTypes.SQUID_INK), java.util.Map.entry("plague_medic", ParticleTypes.WITCH), java.util.Map.entry("plague_doctor", ParticleTypes.WITCH), java.util.Map.entry("honey_empress", ParticleTypes.FALLING_NECTAR), java.util.Map.entry("crimson_mage", ParticleTypes.CRIMSON_SPORE), java.util.Map.entry("crimson_diva", ParticleTypes.CRIMSON_SPORE), java.util.Map.entry("vampire_count", ParticleTypes.CRIMSON_SPORE),
		java.util.Map.entry("warped_stalker", ParticleTypes.WARPED_SPORE), java.util.Map.entry("warped_gardener", ParticleTypes.WARPED_SPORE), java.util.Map.entry("sculk_howler", ParticleTypes.SCULK_CHARGE_POP), java.util.Map.entry("echo_heart", ParticleTypes.SCULK_CHARGE_POP), java.util.Map.entry("paradox", ParticleTypes.ENCHANT), java.util.Map.entry("chronophage", ParticleTypes.ENCHANT), java.util.Map.entry("architect", ParticleTypes.ENCHANT), java.util.Map.entry("architect_drone", ParticleTypes.ENCHANT), java.util.Map.entry("gate_sentry", ParticleTypes.PORTAL), java.util.Map.entry("gate_titan", ParticleTypes.PORTAL),
		java.util.Map.entry("nebula_manta", ParticleTypes.REVERSE_PORTAL), java.util.Map.entry("bone_wyvern", ParticleTypes.SOUL), java.util.Map.entry("bone_dragon", ParticleTypes.SOUL_FIRE_FLAME), java.util.Map.entry("siren", ParticleTypes.NOTE), java.util.Map.entry("parthenope", ParticleTypes.NOTE), java.util.Map.entry("satyr", ParticleTypes.NOTE), java.util.Map.entry("charon", ParticleTypes.SOUL_FIRE_FLAME), java.util.Map.entry("zeus_echo", ParticleTypes.ELECTRIC_SPARK), java.util.Map.entry("eel_queen", ParticleTypes.ELECTRIC_SPARK), java.util.Map.entry("pandora", ParticleTypes.WITCH));

	private void trailParticles() {
		if (this.random.nextInt(this.spec.boss() ? 2 : 5) != 0 || this.isInvisible()) return;
		var p = TRAIL.containsKey(this.spec.id()) ? TRAIL.get(this.spec.id()) : this.spec.is("frost") ? ParticleTypes.SNOWFLAKE : this.spec.id().startsWith("soul") || this.spec.id().equals("archlich") ? ParticleTypes.SOUL_FIRE_FLAME : this.spec.id().startsWith("void") ? ParticleTypes.REVERSE_PORTAL
			: this.spec.is("fire") ? ParticleTypes.SMALL_FLAME : this.spec.id().startsWith("storm") ? ParticleTypes.ELECTRIC_SPARK : this.spec.id().startsWith("crystal") ? ParticleTypes.END_ROD : null;
		if (p != null) this.level().addParticle(p, this.getRandomX(.7), this.getRandomY(), this.getRandomZ(.7), 0, .02, 0);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.guard > 0) this.guard--;
		for (int i = 0; i < this.cooldowns.length; i++) if (this.cooldowns[i] > 0) this.cooldowns[i]--;
		LivingEntity target = this.getTarget();
		if (this.dormant(level, target)) return;
		if (this.spec.is("regen") && this.tickCount % 20 == 0 && this.getRemainingFireTicks() <= 0 && this.getHealth() < this.getMaxHealth()) this.heal(this.getMaxHealth() * (this.spec.boss() ? .004f : .02f));
		if (this.spec.is("burst") && !this.spec.boss() && target != null && this.distanceTo(target) < 1.6 + this.getBbWidth() / 2 && this.spec.speed() > .33) { this.kill(level); return; }
		if (this.castLeft > 0) {
			int style = this.cast(); if (style != Powers.DASH && style != Powers.GUARD) this.getNavigation().stop();
			if (target != null) this.getLookControl().setLookAt(target, 40, 40);
			if (--this.castLeft == 0) { if (this.cast() == Powers.BURIED) this.setInvisible(false); this.setCast(0); }
		} else if (this.rest > 0) this.rest--;
		else if (target != null && target.isAlive()) this.pickPower(level, target);
		if (this.spec.is("fly")) this.fly(target);
		if (this.spec.is("swim") && this.isInWater() && target != null) { Vec3 d = target.position().subtract(this.position()).normalize(); this.setDeltaMovement(this.getDeltaMovement().scale(.9).add(d.scale(.06))); }
	}

	/** Estatuas (quietas mientras alguien las mira) y mímicos (quietos hasta que te acercas). */
	private boolean dormant(ServerLevel level, LivingEntity target) {
		if (this.stunRest > 0) this.stunRest--; if (this.stunned > 0) { this.stunned--; if (this.stunned % 6 == 0) Fx.ring(level, ParticleTypes.ENCHANTED_HIT, this.position().add(0, this.getBbHeight() + .3, 0), .5, this.stunned); }
		boolean still = this.stunned > 0 || this.spec.is("statue") && this.watched(level) || this.spec.is("mimic") && !this.awake && !(this.awake = this.hurtTime > 0 || target != null && this.distanceTo(target) < 4.5);
		this.still = still; if (still) { this.getNavigation().stop(); this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0); this.setYRot(this.yRotO); this.yBodyRot = this.yRotO; this.setYHeadRot(this.yRotO); }
		return still;
	}
	private boolean watched(ServerLevel level) {
		if (this.castLeft > 0) return false;
		for (var p : level.players()) if (!p.isSpectator() && p.distanceToSqr(this) < 900 && p.getLookAngle().dot(this.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize()) > .6 && p.hasLineOfSight(this)) return true;
		return false;
	}

	private void pickPower(ServerLevel level, LivingEntity target) {
		double d = this.distanceTo(target) - this.getBbWidth() / 2; int n = this.cooldowns.length, start = n == 0 ? 0 : this.random.nextInt(n);
		for (int k = 0; k < n; k++) {
			int i = (start + k) % n; Powers.Power p = this.spec.powers().get(i);
			if (this.cooldowns[i] > 0 || p.phase() > this.phase() || d < p.min() || d > p.max() || !this.spec.boss() && !this.hasLineOfSight(target)) continue;
			this.use(level, p, target); this.cooldowns[i] = (int) (p.cooldown() * (this.spec.boss() ? 1 - .15 * this.phase() : 1)); this.rest = this.spec.boss() ? 26 - 8 * this.phase() : 25;
			return;
		}
	}

	/** Lanza una habilidad ahora mismo (también la usan las pruebas). */
	public void use(ServerLevel level, Powers.Power p, LivingEntity target) {
		this.setCast(p.style() | Math.max(0, this.spec.powers().indexOf(p)) << 4); this.castTicks = 0; this.castLeft = p.windup() + 8; if (p.style() == Powers.BURIED) this.setInvisible(true);
		if (p.style() == Powers.CAST) this.playSound(SoundEvents.EVOKER_CAST_SPELL, .8f, .7f + this.spec.tier() * .1f); else if (p.style() == Powers.ROAR) this.playSound(this.voice("ambient"), 2, .6f);
		p.act().run(this, level, target);
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		if (this.stunned > 0 || this.cast() == Powers.BURIED || this.spec.is("statue") && this.watched(level) || this.spec.is("mimic") && !this.awake) return false;
		boolean hit = super.doHurtTarget(level, target);
		if (hit && target instanceof LivingEntity t) { Fx.hurt(this, t, 0, this.spec.ruin() * this.packed()); if (this.spec.hit() != null && t.isAlive()) this.spec.hit().run(this, level, t); }
		return hit;
	}

	/** Bonificación de manada: +15% por aliado igual cercano, hasta +60%. */
	private double packed() { return this.spec.is("pack") ? 1 + .15 * Math.min(4, this.level().getEntitiesOfClass(PotzMob.class, this.getBoundingBox().inflate(9), m -> m != this && m.spec == this.spec).size()) : 1; }

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		boolean absolute = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
		if (!absolute) {
			if (source.getEntity() instanceof PotzMob || this.cast() == Powers.BURIED) return false;
			Entity by = source.getDirectEntity();
			if (this.spec.is("reflect") && by instanceof net.minecraft.world.entity.projectile.Projectile q) { if (q instanceof Bolt b) b.reflect(this); else { q.setOwner(this); q.setDeltaMovement(q.getDeltaMovement().scale(-1)); q.needsSync = true; } this.playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1, 1.6f); return false; }
			boolean front = by != null && Fx.flat(by.position().subtract(this.position())).dot(Fx.flat(Vec3.directionFromRotation(0, this.yBodyRot))) > .1;
			if (front && (this.cast() == Powers.GUARD || this.guard > 0)) { damage *= .15f; this.playSound(SoundEvents.SHIELD_BLOCK.value(), 1, 1); }
			else if (front && this.spec.is("hide")) { damage *= .3f; this.playSound(SoundEvents.ANVIL_LAND, .4f, 1.8f); }
			else if (front && this.spec.is("shell")) damage *= .6f;
			if (this.spec.is("statue") && this.watched(level)) damage *= .6f;
			if (this.spec.is("thorns") && source.isDirect() && source.getEntity() instanceof LivingEntity a) Fx.hurt(this, a, 0, 2);
		}
		return super.hurtServer(level, source, damage);
	}

	@Override
	public void die(DamageSource source) {
		if (this.level() instanceof ServerLevel l) {
			if (this.spec.is("rebirth") && !this.risen && !this.minion) { // se levanta una vez, con media vida y más rápido
				this.risen = true; this.setHealth(this.getMaxHealth() * .5f); Fx.effect(this, net.minecraft.world.effect.MobEffects.SPEED, 9999, 0); Fx.burst(l, ParticleTypes.SOUL, this.getBoundingBox().getCenter(), 40, .5, .08); Fx.sound(l, this.position(), SoundEvents.TOTEM_USE, .8f, .6f); return;
			}
			if (this.spec.is("burst")) { Vec3 c = this.position(); Spec s = this.spec; Fx.burst(l, ParticleTypes.EXPLOSION, c.add(0, .6, 0), 4, 1, 0); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE.value(), 1.2f, 1.1f); for (LivingEntity e : Fx.foes(l, this, c, 3.6)) { Fx.hurt(this, e, this.dmg(1.1), this.ruin(1.3)); Fx.shove(e, c, 1, .4); if (s.hit() != null) s.hit().run(this, l, e); } }
		}
		super.die(source);
	}
	/** Los jefes tardan más en caer: su muerte se anima. */
	@Override protected void tickDeath() { if (!this.spec.boss()) { super.tickDeath(); return; } if (++this.deathTime >= BOSS_DEATH && !this.level().isClientSide() && !this.isRemoved()) { this.level().broadcastEntityEvent(this, (byte) 60); this.remove(RemovalReason.KILLED); } }
	public static final int BOSS_DEATH = 46;
	@Override public boolean removeWhenFarAway(double d) { return !this.horde && super.removeWhenFarAway(d); }

	/** Vuelo simple: rodea al objetivo a cierta altura; sin objetivo, deambula cerca del suelo. */
	private void fly(LivingEntity target) {
		if (this.castLeft > 0 && (this.cast() == Powers.DASH || this.cast() == Powers.SLAM)) return;
		Vec3 goal; double speed = this.getAttributeValue(Attributes.MOVEMENT_SPEED);
		if (target != null) {
			this.getLookControl().setLookAt(target, 30, 30); this.yBodyRot = this.yHeadRot; double a = this.tickCount * .03 + this.getId();
			boolean kite = this.spec.is("kite"); double r = kite ? 8 : 0, h = kite ? 3.5 : .3;
			if (!kite) { if (this.tickCount % 80 < 30 && !this.spec.id().equals("soul_reaper")) { r = 5; h = 4; } if (this.isWithinMeleeAttackRange(target) && this.tickCount % 18 == 0 && this.castLeft == 0) { this.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT); this.doHurtTarget((ServerLevel) this.level(), target); } }
			goal = target.position().add(Math.cos(a) * r, h, Math.sin(a) * r);
		} else {
			if (this.roam == null || this.random.nextInt(100) == 0 || this.distanceToSqr(this.roam) < 2) { Vec3 g = Fx.ground((ServerLevel) this.level(), this.position().add(this.random.nextInt(17) - 8, 2, this.random.nextInt(17) - 8)); this.roam = g.add(0, 1.5 + this.random.nextInt(3), 0); }
			goal = this.roam; speed *= .5; Vec3 v = this.getDeltaMovement(); if (v.horizontalDistanceSqr() > .002) this.setYRot((float) (Math.atan2(v.z, v.x) * 57.2958) - 90); this.yBodyRot = this.getYRot();
		}
		Vec3 d = goal.subtract(this.position()); double len = d.length();
		Vec3 want = len < .4 ? Vec3.ZERO : d.scale(Math.min(speed * 1.15, len * .25) / len);
		this.setDeltaMovement(this.getDeltaMovement().scale(.8).add(want.scale(.28))); this.needsSync = true;
	}

	@Override public boolean causeFallDamage(double distance, float modifier, DamageSource source) { return false; }
	@Override public boolean canFreeze() { return !this.spec.is("frost") && super.canFreeze(); }
	@Override public boolean canBreatheUnderwater() { return this.spec.is("swim") || super.canBreatheUnderwater(); }
	@Override public boolean isSensitiveToWater() { return false; }
	@Override protected int getBaseExperienceReward(ServerLevel level) { return this.minion ? 0 : super.getBaseExperienceReward(level); }
	@Override protected boolean shouldDropLoot(ServerLevel level) { return !this.minion && super.shouldDropLoot(level); }

	private SoundEvent voice(String kind) { SoundEvent s = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.withDefaultNamespace("entity." + this.spec.voice() + "." + kind)); return s == null ? SoundEvents.HOSTILE_HURT : s; }
	@Override protected SoundEvent getAmbientSound() { return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.withDefaultNamespace("entity." + this.spec.voice() + ".ambient")); }
	@Override protected SoundEvent getHurtSound(DamageSource source) { return this.voice("hurt"); }
	@Override protected SoundEvent getDeathSound() { return this.voice("death"); }
	@Override public float getVoicePitch() { return (this.spec.boss() ? .55f : .8f) + this.random.nextFloat() * .15f; }
	@Override protected float getSoundVolume() { return this.spec.boss() ? 2.5f : 1; }

	/** Clavado al suelo: solo gira y muerde lo que llega a su alcance. */
	private final class RootedGoal extends Goal {
		RootedGoal() { this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK)); }
		@Override public boolean canUse() { return getTarget() != null && getTarget().isAlive(); }
		@Override public boolean requiresUpdateEveryTick() { return true; }
		@Override public void tick() { LivingEntity t = getTarget(); if (t == null) return; getNavigation().stop(); getLookControl().setLookAt(t, 30, 30); if (tickCount % 22 == 0 && distanceTo(t) < 3 + getBbWidth() / 2) { swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT); doHurtTarget((ServerLevel) level(), t); } }
	}

	/** Mantiene distancia media mientras lanza conjuros. */
	private final class KiteGoal extends Goal {
		KiteGoal() { this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK)); }
		@Override public boolean canUse() { return getTarget() != null && getTarget().isAlive(); }
		@Override public boolean requiresUpdateEveryTick() { return true; }
		@Override public void tick() {
			LivingEntity t = getTarget(); if (t == null) return; double d = distanceTo(t); getLookControl().setLookAt(t, 30, 30);
			if (castLeft > 0 || tickCount % 10 != 0) return;
			if (d > 14 || !hasLineOfSight(t)) getNavigation().moveTo(t, 1.1);
			else { Vec3 away = Fx.flat(position().subtract(t.position())), side = away.yRot(d < 6 ? .5f : 1.5f); Vec3 g = position().add(side.scale(5)); getNavigation().moveTo(g.x, g.y, g.z, d < 6 ? 1.3 : .9); }
			if (d < 2.4 + getBbWidth() / 2 && tickCount % 20 == 0) { swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT); doHurtTarget((ServerLevel) level(), t); }
		}
	}

	static Heightmap.Types heightmap() { return Heightmap.Types.MOTION_BLOCKING_NO_LEAVES; }
}
