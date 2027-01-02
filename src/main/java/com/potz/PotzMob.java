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
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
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
	/** Le acaban de golpear la guardia: lo consulta la parada con respuesta. */
	boolean parried;
	private int castLeft, rest = 30, held, strafe = 1, tired;
	private Vec3 mark;
	private boolean risen, awake, stinging, blind;
	private int stunned, stunRest;
	/** Detenida por magia. Los jefes solo un instante y con descanso entre paradas. */
	public void stun(int ticks) { if (this.cast() == Powers.BURIED) return; if (this.spec.boss()) { if (this.stunRest > 0) return; ticks = Math.min(ticks, 24); this.stunRest = 200; } this.stunned = Math.max(this.stunned, ticks); }
	private final int[] cooldowns;
	Vec3 roam;

	public PotzMob(EntityType<? extends PotzMob> type, Level level) {
		super(type, level);
		this.spec = Spec.find(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath());
		this.cooldowns = new int[this.spec.powers().size()];
		for (int i = 0; i < this.cooldowns.length; i++) this.cooldowns[i] = 20 + this.random.nextInt(60);
		this.xpReward = this.spec.boss() ? 400 + 160 * this.spec.rank() : 6 + this.spec.tier() * 6 + (int) (this.spec.hp() / 12);
		if (this.spec.is("fly")) this.setNoGravity(true);
		if (this.spec.is("fire")) { this.setPathfindingMalus(PathType.LAVA, 0); this.setPathfindingMalus(PathType.FIRE, 0); this.setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, 0); }
		if (this.spec.is("swim")) this.setPathfindingMalus(PathType.WATER, 0);
	}

	/** En tierra la velocidad real crece con el cuadrado del atributo: se comprime para que nadie persiga más rápido que un jugador andando. */
	static double pace(Spec s) { return Math.min(s.speed(), .19 + .2 * s.speed()); }

	public static AttributeSupplier.Builder attributes(Spec s) {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, s.hp()).add(Attributes.ATTACK_DAMAGE, s.dmg()).add(Attributes.MOVEMENT_SPEED, pace(s)).add(Attributes.ARMOR, s.armor())
			.add(Attributes.KNOCKBACK_RESISTANCE, s.boss() || s.is("rooted") ? 1 : s.hp() > 100 ? .8 : s.hp() > 40 ? .3 : 0).add(Attributes.FOLLOW_RANGE, s.boss() ? 64 : 32).add(Attributes.STEP_HEIGHT, s.boss() ? 2 : 1.1).add(Attributes.SCALE, s.scale()).add(Attributes.SAFE_FALL_DISTANCE, 24);
	}

	public static boolean canSpawn(EntityType<? extends PotzMob> type, ServerLevelAccessor level, EntitySpawnReason why, BlockPos pos, RandomSource random) {
		double rate = Config.get().creature_frequency * Config.crowding(level.getDifficulty()); if (rate < 1 && !EntitySpawnReason.isSpawner(why) && random.nextDouble() > rate) return false;
		if (why == EntitySpawnReason.NATURAL && full(level.getLevel(), pos)) return false;
		if (EntitySpawnReason.isSpawner(why)) return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
		Spec s = Spec.find(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath());
		if (level.getLevel().dimension() != Level.OVERWORLD) return checkAnyLightMonsterSpawnRules(type, level, why, pos, random);
		if (level.getLevel().getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), 128, false) instanceof net.minecraft.server.level.ServerPlayer p && !Horde.ready(p, s.tier() == 1 && s.dmg() + s.ruin() < 18 ? 0 : s.tier())) return false;
		if (s.is("day") && random.nextInt(6) == 0 && level.canSeeSky(pos)) return checkAnyLightMonsterSpawnRules(type, level, why, pos, random);
		if (s.tier() >= 3 && (!level.getLevel().isDarkOutside() || random.nextBoolean())) return false; // las peores solo salen de noche
		return checkMonsterSpawnRules(type, level, why, pos, random);
	}

	/** ¿Hay ya bastantes criaturas alrededor del jugador más cercano? Así no se juntan diez mientras explora. */
	static boolean full(ServerLevel l, BlockPos pos) { Player p = l.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), 128, false); return p != null && around(l, p) >= Config.cap(l.getDifficulty()); }
	static int around(ServerLevel l, Player p) { return l.getEntitiesOfClass(PotzMob.class, p.getBoundingBox().inflate(48), m -> !m.spec.boss() && !(m instanceof Companion) && !(m instanceof Townsfolk)).size(); }

	@Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(CAST, (byte) 0); b.define(MOOD, (byte) 0); }

	public int cast() { return this.entityData.get(CAST) & 15; }
	public int mood() { return this.entityData.get(MOOD); }
	/** Habilidad en curso según el cliente: de ella saca el modelo la duración del aviso y el gesto. */
	public Powers.Power casting() { int i = this.entityData.get(CAST) >> 4 & 15; return i < this.spec.powers().size() ? this.spec.powers().get(i) : null; }
	private void setCast(int style) { this.entityData.set(CAST, (byte) style); }

	@Override
	protected void registerGoals() {
		// registerGoals corre dentro del constructor de Mob, antes de que spec exista: se leen los rasgos por el tipo.
		Spec s = Spec.find(BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).getPath());
		if (!s.is("swim")) this.goalSelector.addGoal(0, new FloatGoal(this));
		if (s.is("rooted")) this.goalSelector.addGoal(3, new RootedGoal());
		else if (!s.is("fly")) {
			if (s.is("pack")) this.goalSelector.addGoal(2, new FlankGoal());
			this.goalSelector.addGoal(3, s.is("kite") ? new KiteGoal() : new Blows(this, 1.05));
			this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, .8));
		}
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 12));
		this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, PotzMob.class).setAlertOthers());
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, !s.boss(), false, (t, l) -> !(t instanceof Player p) || !Revive.down(p)));
	}

	@Override protected PathNavigation createNavigation(Level level) {
		return Spec.find(BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).getPath()).is("climb") ? new WallClimberNavigation(this, level) : super.createNavigation(level);
	}
	@Override public boolean onClimbable() { return this.spec != null && this.spec.is("climb") && this.horizontalCollision && this.getTarget() != null || super.onClimbable(); }

	// ---------------------------------------------------------------- datos que usan las habilidades
	public double dmg(double k) { return this.getAttributeValue(Attributes.ATTACK_DAMAGE) * k; }
	public double ruin(double k) { return this.spec.ruin() * k; }
	public Vec3 muzzle() { return new Vec3(this.getX(), this.getY() + this.getBbHeight() * .7, this.getZ()); }
	public Vec3 arena() { return this.floor(); }
	/** Suelo bajo sus pies: quien vuela también golpea a ras de tierra. */
	public Vec3 floor() { return this.spec.is("fly") && this.level() instanceof ServerLevel l ? Fx.ground(l, this.position()) : this.position(); }
	/** Libre para sumarse a un ataque en grupo. */
	boolean idle() { return this.castLeft <= 0 && this.stunned <= 0; }
	public int phase() { return 0; }

	// ---------------------------------------------------------------- combate
	@Override
	public void tick() {
		super.tick();
		if (this.cast() != 0) this.castTicks++; else this.castTicks = 0;
		if (this.level().isClientSide()) this.trailParticles(); else this.entityData.set(MOOD, (byte) (this.phase() | (this.still ? 4 : 0) | (this.guard > 0 && this.cast() != Powers.BURIED ? 8 : 0)));
		if (this.tickCount % 20 == 7 && this.level() instanceof ServerLevel l) this.noticed(l);
	}
	/** Apunta en el bestiario de quien la tiene delante que ya la ha visto: a menos de 32 bloques, mirando hacia ella y sin nada en medio. Un mímico cerrado o algo enterrado no cuenta. */
	private void noticed(ServerLevel l) {
		if (!this.isAlive() || this.isInvisible() || this.cast() == Powers.BURIED || this.spec.is("mimic") && !this.awake) return; String key = "seen:" + this.spec.id(); Vec3 c = this.getBoundingBox().getCenter();
		for (ServerPlayer p : l.players()) { if (p.isSpectator() || p.distanceToSqr(this) > 32 * 32 || Quests.count(p, key) > 0) continue; if (c.subtract(p.getEyePosition()).normalize().dot(p.getLookAngle()) > .7 && p.hasLineOfSight(this)) Quests.set(p, key, 1); }
	}

	/** Flotar, flamear, chispear: cada tema deja su rastro. */
	private static final java.util.Map<String, net.minecraft.core.particles.ParticleOptions> TRAIL = java.util.Map.ofEntries(java.util.Map.entry("lantern_moth", ParticleTypes.FIREFLY), java.util.Map.entry("moth_abbot", ParticleTypes.FIREFLY), java.util.Map.entry("candle_monk", ParticleTypes.SMALL_FLAME), java.util.Map.entry("myconid", ParticleTypes.SPORE_BLOSSOM_AIR), java.util.Map.entry("spore_king", ParticleTypes.SPORE_BLOSSOM_AIR),
		java.util.Map.entry("star_acolyte", ParticleTypes.END_ROD), java.util.Map.entry("astronomer", ParticleTypes.END_ROD), java.util.Map.entry("ink_ghoul", ParticleTypes.SQUID_INK), java.util.Map.entry("plague_medic", ParticleTypes.WITCH), java.util.Map.entry("plague_doctor", ParticleTypes.WITCH), java.util.Map.entry("honey_empress", ParticleTypes.FALLING_NECTAR), java.util.Map.entry("crimson_mage", ParticleTypes.CRIMSON_SPORE), java.util.Map.entry("crimson_diva", ParticleTypes.CRIMSON_SPORE), java.util.Map.entry("vampire_count", ParticleTypes.CRIMSON_SPORE),
		java.util.Map.entry("warped_stalker", ParticleTypes.WARPED_SPORE), java.util.Map.entry("warped_gardener", ParticleTypes.WARPED_SPORE), java.util.Map.entry("sculk_howler", ParticleTypes.SCULK_CHARGE_POP), java.util.Map.entry("echo_heart", ParticleTypes.SCULK_CHARGE_POP), java.util.Map.entry("paradox", ParticleTypes.ENCHANT), java.util.Map.entry("chronophage", ParticleTypes.ENCHANT), java.util.Map.entry("architect", ParticleTypes.ENCHANT), java.util.Map.entry("architect_drone", ParticleTypes.ENCHANT), java.util.Map.entry("gate_sentry", ParticleTypes.PORTAL), java.util.Map.entry("gate_titan", ParticleTypes.PORTAL),
		java.util.Map.entry("nebula_manta", ParticleTypes.REVERSE_PORTAL), java.util.Map.entry("bone_wyvern", ParticleTypes.SOUL), java.util.Map.entry("bone_dragon", ParticleTypes.SOUL_FIRE_FLAME), java.util.Map.entry("siren", ParticleTypes.NOTE), java.util.Map.entry("parthenope", ParticleTypes.NOTE), java.util.Map.entry("satyr", ParticleTypes.NOTE), java.util.Map.entry("charon", ParticleTypes.SOUL_FIRE_FLAME), java.util.Map.entry("zeus_echo", ParticleTypes.ELECTRIC_SPARK), java.util.Map.entry("eel_queen", ParticleTypes.ELECTRIC_SPARK), java.util.Map.entry("pandora", ParticleTypes.WITCH));

	private void trailParticles() {
		if (this.random.nextInt(this.spec.boss() ? 2 : 5) != 0 || this.isInvisible()) return;
		var p = TRAIL.containsKey(this.spec.look()) ? TRAIL.get(this.spec.look()) : this.spec.is("frost") ? ParticleTypes.SNOWFLAKE : this.spec.id().startsWith("soul") || this.spec.id().equals("archlich") ? ParticleTypes.SOUL_FIRE_FLAME : this.spec.id().startsWith("void") ? ParticleTypes.REVERSE_PORTAL
			: this.spec.is("fire") ? ParticleTypes.SMALL_FLAME : this.spec.id().startsWith("storm") ? ParticleTypes.ELECTRIC_SPARK : this.spec.id().startsWith("crystal") ? ParticleTypes.END_ROD : null;
		if (p != null) this.level().addParticle(p, this.getRandomX(.7), this.getRandomY(), this.getRandomZ(.7), 0, .02, 0);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.guard > 0) this.guard--; this.land(level);
		for (int i = 0; i < this.cooldowns.length; i++) if (this.cooldowns[i] > 0) this.cooldowns[i]--;
		LivingEntity target = this.getTarget(); if (target != null && target.level() != level) { this.setTarget(null); target = null; }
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
		else if (this.spec.is("swim") && this.isInWater() && target != null) { Vec3 d = target.getBoundingBox().getCenter().subtract(this.getBoundingBox().getCenter()).normalize(), v = this.getDeltaMovement().scale(.9).add(d.scale(.04)); this.setDeltaMovement(this.horizontalCollision ? v.with(net.minecraft.core.Direction.Axis.Y, .3) : v); } // contra la orilla, sube
		else if (target != null && this.tickCount % 40 == 0) this.unstick(target);
	}

	/** Dos segundos empujando contra un tronco o un escalón: salta por encima. */
	private void unstick(LivingEntity target) {
		Vec3 was = this.mark; this.mark = this.position(); if (was == null || this.castLeft > 0 || !this.onGround() || this.spec.is("rooted") || this.spec.is("kite") || this.distanceTo(target) < 3 + this.getBbWidth() || was.distanceTo(this.mark) > .8) return;
		Vec3 d = Fx.flat(target.position().subtract(this.mark)).yRot((this.random.nextFloat() - .5f) * 1.6f); this.setDeltaMovement(d.x * .3, .5, d.z * .3); this.needsSync = true;
	}

	/** Estatuas (quietas mientras alguien las mira) y mímicos (quietos hasta que te acercas). */
	private boolean dormant(ServerLevel level, LivingEntity target) {
		if (this.stunRest > 0) this.stunRest--; if (this.stunned > 0) { this.stunned--; if (this.stunned % 6 == 0) Fx.ring(level, ParticleTypes.ENCHANTED_HIT, this.position().add(0, this.getBbHeight() + .3, 0), .5, this.stunned); }
		boolean still = this.stunned > 0 || this.spec.is("statue") && this.watched(level) || this.spec.is("mimic") && !this.awake && !(this.awake = this.hurtTime > 0 || target != null && this.distanceTo(target) < 4.5);
		this.still = still;
		if (this.awake && this.held > 0) { this.held = 0; this.rest = Math.max(this.rest, 18); Fx.sound(level, this.position(), SoundEvents.CHEST_OPEN, 1.5f, .5f); Fx.burst(level, ParticleTypes.CRIT, this.getBoundingBox().getCenter(), 20, .5, .2); } // la tapa se abre antes del mordisco
		if (still) this.held++; else { if (this.held > 20 && this.spec.is("statue")) Fx.sound(level, this.position(), SoundEvents.GRINDSTONE_USE, .7f, .5f); this.held = 0; } // la piedra cruje al echar a andar
		if (still) { this.getNavigation().stop(); this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0); this.setYRot(this.yRotO); this.yBodyRot = this.yRotO; this.setYHeadRot(this.yRotO); }
		return still;
	}
	private boolean watched(ServerLevel level) {
		if (this.castLeft > 0) return false;
		for (var p : level.players()) if (!p.isSpectator() && p.distanceToSqr(this) < 900 && p.getLookAngle().dot(this.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize()) > .6 && p.hasLineOfSight(this)) return true;
		return false;
	}

	private void pickPower(ServerLevel level, LivingEntity target) {
		double d = this.distanceTo(target) - this.getBbWidth() / 2; int n = this.cooldowns.length, start = n == 0 ? 0 : this.random.nextInt(n), spare = -1;
		for (int k = 0; k < n; k++) {
			int i = (start + k) % n; Powers.Power p = this.spec.powers().get(i);
			if (this.cooldowns[i] > 0 || p.phase() > this.phase() || d < p.min() || d > p.max() || !this.spec.boss() && !this.hasLineOfSight(target)) continue;
			if (this.stale(p)) { spare = i; continue; } // la que acaba de usar, solo si no hay otra
			if (!Footing.turn(target, this, this.windup(p) + 30)) { this.rest = 10; return; } this.launch(level, i, target); return;
		}
		if (spare >= 0 && Footing.turn(target, this, this.windup(this.spec.powers().get(spare)) + 30)) this.launch(level, spare, target);
	}
	private void launch(ServerLevel level, int i, LivingEntity target) { Powers.Power p = this.spec.powers().get(i); this.use(level, p, target); this.cooldowns[i] = (int) (p.cooldown() * (this.spec.boss() ? 1 - .15 * this.phase() : 1)); this.rest = this.breather(p); }
	/** Respiro mínimo tras una habilidad, y si conviene no repetirla. Los jefes lo afinan. */
	int breather(Powers.Power p) { return (int) (25 * Footing.breath(this.level())); }
	boolean stale(Powers.Power p) { return false; }
	/** Entra en combate con todo listo. */
	void eager() { java.util.Arrays.fill(this.cooldowns, 0); this.rest = 12; }
	void pause(int ticks) { this.rest = Math.max(this.rest, ticks); }
	/** Postura rota: corta lo que estuviera haciendo y lo deja vendido sin el tope de las paradas normales. */
	private int gesture;
	/** Una embestida o un salto encadenados más tarde también llevan su gesto: el cuerpo nunca se desliza sin animación. */
	void hold(int style, int ticks) { if (this.stunned > 0) return; this.castLeft = Math.max(this.castLeft, ticks); if (this.cast() == 0) { this.castTicks = 0; this.blow = 0; this.setCast(style | this.gesture << 4); } }
	void stagger(int ticks) { this.castLeft = 0; this.setCast(0); this.setInvisible(false); this.guard = 0; this.stunned = ticks; this.stunRest = 200; }

	/** Lanza una habilidad ahora mismo (también la usan las pruebas). */
	public void use(ServerLevel level, Powers.Power p, LivingEntity target) {
		this.gesture = Math.max(0, this.spec.powers().indexOf(p)); this.setCast(p.style() | this.gesture << 4); this.castTicks = 0; this.blow = 0; this.castLeft = this.windup(p) + 9 + (int) (6 * this.spec.heft()); if (p.style() == Powers.BURIED) this.setInvisible(true);
		if (p.style() == Powers.CAST) this.playSound(SoundEvents.EVOKER_CAST_SPELL, .8f, .7f + this.spec.tier() * .1f); else if (p.style() == Powers.ROAR) this.playSound(this.voice("ambient"), 2, .6f);
		if (p.windup() >= 8 && (p.style() == Powers.CAST || p.style() == Powers.ROAR)) { int c = this.tint(), b = Fx.light(c); Vfx.sigil(level, this.floor(), new Vec3(0, 1, 0), (this.spec.boss() ? 1.8 : 1) + this.getBbWidth() * .7, this.crest(), c, b, this.windup(p) + 8, this); if (p.style() == Powers.ROAR) Vfx.shock(level, this.floor(), 2.5 + this.getBbWidth(), 1, c, b, 14); }
		double was = Fx.tempo; Fx.latest = 0; Fx.tempo = this.spec.tempo(p); try { Footing.as(this, () -> p.act().run(this, level, target)); } finally { Fx.tempo = was; } if (p.style() == Powers.DASH) this.castLeft = Math.clamp(Fx.latest + 10, this.castLeft, 140); // varias embestidas seguidas son un solo gesto
	}
	/** Espera real de una habilidad en este cuerpo. */
	public int windup(Powers.Power p) { return (int) Math.round(p.windup() * this.spec.tempo(p)); }

	// ---- cuerpo a cuerpo: primero se ve venir y luego duele
	private int blow, ready; private LivingEntity aim;
	/** Empieza un golpe si no hay otro gesto en marcha. El daño llega a los {@link Spec#beat} ticks y solo si la presa sigue a mano. */
	boolean strike(LivingEntity t) {
		if (this.blow > 0 || this.castLeft > 0 || this.stunned > 0 || this.tickCount < this.ready || !Footing.turn(t, this, this.spec.beat() * 2 + 16)) return false; this.aim = t; this.blow = this.spec.beat(); this.ready = this.tickCount + (int) (Math.max(20, Math.round(this.blow * 2.6f)) * (this.spec.boss() ? 1 : Footing.breath(this.level())));
		this.swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT); return true;
	}
	private void land(ServerLevel level) {
		if (this.blow <= 0 || --this.blow > 0) return; LivingEntity t = this.aim; this.aim = null;
		if (t != null && t.isAlive() && t.level() == level && (this.isWithinMeleeAttackRange(t) || this.getBoundingBox().inflate(1.1, .8, 1.1).intersects(t.getBoundingBox()))) this.doHurtTarget(level, t);
	}
	static final class Blows extends MeleeAttackGoal {
		private final PotzMob who; Blows(PotzMob m, double speed) { super(m, speed, true); this.who = m; }
		@Override protected void checkAndPerformAttack(LivingEntity t) { if (this.who.isWithinMeleeAttackRange(t) && this.who.getSensing().hasLineOfSight(t)) this.who.strike(t); }
	}
	/** Color y emblema con que conjura cada uno. */
	int tint() { return this.spec.boss() ? Ruins.get(this.spec.index()).color() : this.spec.is("frost") ? 0x90d8ff : this.spec.is("fire") ? 0xff8030 : this.spec.is("swim") ? 0x40c8d8 : this.spec.id().startsWith("void") ? 0xb060ff : this.spec.id().startsWith("storm") ? 0x80d8ff : new int[] {0xc080ff, 0xff6070, 0x70e090, 0xffd060, 0x80a8ff}[Math.floorMod(this.spec.id().hashCode(), 5)]; }
	int crest() { return this.spec.is("frost") ? Vfx.SNOW : this.spec.is("fire") ? Vfx.SUN : this.spec.is("swim") ? Vfx.WAVE : this.spec.id().startsWith("void") ? Vfx.VOID : this.spec.id().startsWith("storm") ? Vfx.STORM : Math.floorMod(this.spec.id().hashCode() / 7, 16); }

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		if (this.stunned > 0 || this.cast() == Powers.BURIED || this.spec.is("statue") && this.watched(level) || this.spec.is("mimic") && !this.awake) return false;
		boolean hit = super.doHurtTarget(level, target);
		if (hit && target instanceof LivingEntity t) { int c = this.tint(); Vfx.slash(level, t.getBoundingBox().getCenter().add(Fx.flat(this.position().subtract(t.position())).scale(1)), Fx.flat(t.position().subtract(this.position())), 1.2 + this.getBbWidth() * .6, (this.random.nextFloat() - .5) * 1.6, 2.2, c, Fx.light(c), 8); Fx.hurt(this, t, 0, this.spec.ruin() * this.packed()); if (this.spec.hit() != null && t.isAlive()) Footing.as(this, () -> this.spec.hit().run(this, level, t)); }
		return hit;
	}

	/** Bonificación de manada: +15% por aliado igual cercano, hasta +60%. */
	private double packed() { return this.spec.is("pack") ? 1 + .15 * Math.min(4, this.level().getEntitiesOfClass(PotzMob.class, this.getBoundingBox().inflate(9), m -> m != this && m.spec == this.spec).size()) : 1; }

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		boolean absolute = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
		if (!absolute) {
			if (source.getEntity() instanceof PotzMob o && o instanceof Companion == this instanceof Companion || this.cast() == Powers.BURIED) return false;
			Entity by = source.getDirectEntity();
			boolean front = by != null && Fx.flat(by.position().subtract(this.position())).dot(Fx.flat(Vec3.directionFromRotation(0, this.yBodyRot))) > .1;
			if (front && (this.cast() == Powers.GUARD || this.guard > 0)) { damage *= .15f; this.parried = true; this.playSound(SoundEvents.SHIELD_BLOCK.value(), 1, 1); }
			else if (front && this.spec.is("hide")) { damage *= .3f; this.playSound(SoundEvents.ANVIL_LAND, .4f, 1.8f); }
			else if (front && this.spec.is("shell")) damage *= .6f;
			if (this.spec.is("statue") && this.watched(level)) damage *= .6f;
			// sin el cerrojo, espinas contra espinas (o contra la Hoja del Reflejo) se responden sin fin
			if (this.spec.is("thorns") && !this.stinging && source.isDirect() && source.getEntity() instanceof LivingEntity a) { this.stinging = true; try { Fx.hurt(this, a, 0, 2); } finally { this.stinging = false; } }
		}
		return super.hurtServer(level, source, damage);
	}

	@Override
	public void die(DamageSource source) {
		if (this.level() instanceof ServerLevel l) {
			if (this.spec.is("rebirth") && !this.risen && !this.minion) { // se levanta una vez, con media vida y más rápido
				this.risen = true; this.setHealth(this.getMaxHealth() * .5f); Fx.effect(this, net.minecraft.world.effect.MobEffects.SPEED, 9999, 0); Fx.burst(l, ParticleTypes.SOUL, this.getBoundingBox().getCenter(), 40, .5, .08); Vfx.pillar(l, this.position(), .8, 7, 0x40e0e0, 0xe0ffff, 24); Vfx.sigil(l, this.position(), 2, Vfx.BONE, 0x40e0e0, 0xe0ffff, 30); Fx.sound(l, this.position(), SoundEvents.TOTEM_USE, .8f, .6f); return;
			}
			if (this.spec.is("burst")) { Vec3 c = this.position(); Spec s = this.spec; Fx.sound(l, c, SoundEvents.CREEPER_PRIMED, 1.2f, 1.2f); Vfx.zone(l, c, 3.6, 0xff4020, 15, null); Vfx.charge(l, c.add(0, .8, 0), 1, 0xff4020, 0xffd080, 15, null); for (int i = 0; i < 15; i += 3) { double r = 3.6 * i / 15 + .4; Fx.later(l, i, () -> { Fx.ring(l, Fx.dust(0xff4020, 1.4f), c, 3.6, r); Fx.ring(l, Fx.dust(0xffc040, 1.4f), c, r, r); }); }
				Fx.later(l, 15, () -> Footing.as(this, () -> { Fx.burst(l, ParticleTypes.EXPLOSION, c.add(0, .6, 0), 4, 1, 0); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE.value(), 1.2f, 1.1f); for (LivingEntity e : Fx.foes(l, this, c, 3.6)) { Fx.hurt(this, e, this.dmg(1.1), this.ruin(1.3)); Fx.shove(e, c, 1, .4); if (s.hit() != null && e.isAlive()) s.hit().run(this, l, e); } })); } // la mecha da tres cuartos de segundo para apartarse
		}
		super.die(source);
	}
	/** Los jefes tardan más en caer: su muerte se anima. */
	@Override protected void tickDeath() { if (!this.spec.boss()) { super.tickDeath(); return; } if (++this.deathTime >= BOSS_DEATH && !this.level().isClientSide() && !this.isRemoved()) { this.level().broadcastEntityEvent(this, (byte) 60); this.remove(RemovalReason.KILLED); } }
	public static final int BOSS_DEATH = 46;
	@Override public boolean removeWhenFarAway(double d) { return !this.horde && super.removeWhenFarAway(d); }
	/** Los esbirros y las copias no sobreviven a la descarga: volverían sueltos, sin dueño y con botín. */
	@Override public boolean shouldBeSaved() { return !this.minion && super.shouldBeSaved(); }
	@Override protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput out) { super.addAdditionalSaveData(out); out.putBoolean("PotzRisen", this.risen); }
	/** Si se guardó en pleno salto, vuelve a pesar. */
	@Override protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput in) { super.readAdditionalSaveData(in); this.risen = in.getBooleanOr("PotzRisen", false); if (!this.isNoAi()) this.setNoGravity(this.spec.is("fly")); }

	/** Los espejos devuelven el proyectil por donde vino. */
	private static final ProjectileDeflection MIRROR = (q, by, random, power) -> { q.setDeltaMovement(q.getDeltaMovement().scale(-1)); q.needsSync = true; if (by != null) by.playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1, 1.6f); };
	@Override public ProjectileDeflection deflection(Projectile q) { return this.spec.is("reflect") && q.getOwner() != this ? MIRROR : super.deflection(q); }

	/** Gira el cuerpo poco a poco. Sin esto el cliente dibuja a las voladoras avanzando de lado. */
	private void face(float yaw, float max) { this.setYRot(net.minecraft.util.Mth.approachDegrees(this.getYRot(), yaw, max)); this.yBodyRot = this.getYRot(); }
	/** Vuelo simple: rodea al objetivo a cierta altura; sin objetivo, deambula cerca del suelo. */
	private void fly(LivingEntity target) {
		if (this.castLeft > 0 && (this.cast() == Powers.DASH || this.cast() == Powers.SLAM)) { this.face(this.yHeadRot, 9); return; }
		Vec3 goal; double speed = this.getAttributeValue(Attributes.MOVEMENT_SPEED);
		if (target != null) {
			this.getLookControl().setLookAt(target, 12, 12); this.face(this.yHeadRot, 9); int beat = (this.tickCount + this.getId() * 13) % 100; // cada cual a su compás
			if (this.horizontalCollision && this.random.nextInt(10) == 0) this.strafe = -this.strafe; double a = Math.atan2(this.getZ() - target.getZ(), this.getX() - target.getX()) + .45 * this.strafe;
			boolean kite = this.spec.is("kite"); boolean low = kite && !this.spec.boss() && beat < 40; double r = low ? 2.6 + this.getBbWidth() : kite ? 7 + this.getBbWidth() : 0, h = low ? .4 : kite ? 2.6 : .3; // de vez en cuando baja a donde llega la espada
			if (!kite) { if (beat < 45 && !this.spec.look().equals("soul_reaper")) { r = 4 + this.getBbWidth(); h = 3 + this.getBbHeight() * .4; } else speed *= 1.25; // ronda en círculo y luego se lanza en picado
				 if (this.isWithinMeleeAttackRange(target) && this.tickCount % 18 == 0 && this.castLeft == 0) { this.strike(target); } }
			if (this.tickCount % 10 == 0) this.blind = !this.hasLineOfSight(target); if (this.horizontalCollision || this.blind) h += 3;
			goal = target.position().add(Math.cos(a) * r, h, Math.sin(a) * r); if (this.horizontalCollision) this.setDeltaMovement(this.getDeltaMovement().add(0, .08, 0));
		} else {
			if (this.roam == null || this.random.nextInt(100) == 0 || this.distanceToSqr(this.roam) < 2) { Vec3 g = Fx.ground((ServerLevel) this.level(), this.position().add(this.random.nextInt(17) - 8, 2, this.random.nextInt(17) - 8)); this.roam = g.add(0, 1.5 + this.random.nextInt(3), 0); }
			goal = this.roam; speed *= .5; Vec3 v = this.getDeltaMovement(); if (v.horizontalDistanceSqr() > .002) this.face((float) (Math.atan2(v.z, v.x) * 57.2958) - 90, 5);
		}
		Vec3 d = goal.subtract(this.position()); double len = d.length();
		Vec3 want = len < .4 ? Vec3.ZERO : d.scale(Math.min(speed * .8, len * .15) / len);
		this.setDeltaMovement(this.getDeltaMovement().scale(.88).add(want.scale(.17))); this.needsSync = true;
	}

	/** Rozarse con una criatura corriente apenas mueve al jugador: diez apretándolo lo llevaban en volandas. */
	@Override public void push(Entity e) { if (!(e instanceof Player p) || this.spec.boss()) { super.push(e); return; } Vec3 was = p.getDeltaMovement(); super.push(e); p.setDeltaMovement(was.lerp(p.getDeltaMovement(), .25)); }

	@Override public boolean causeFallDamage(double distance, float modifier, DamageSource source) { return false; }
	@Override public boolean canFreeze() { return !this.spec.is("frost") && super.canFreeze(); }
	@Override public boolean canBreatheUnderwater() { return this.spec.is("swim") || super.canBreatheUnderwater(); }
	@Override public boolean isSensitiveToWater() { return false; }
	@Override protected int getBaseExperienceReward(ServerLevel level) { return this.minion ? 0 : (int) Math.round(super.getBaseExperienceReward(level) * Config.get().experience); }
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
		@Override public void tick() { LivingEntity t = getTarget(); if (t == null) return; getNavigation().stop(); getLookControl().setLookAt(t, 30, 30); if (tickCount % 22 == 0 && distanceTo(t) < 3 + getBbWidth() / 2) { strike(t); } }
	}

	/** Mantiene distancia media mientras lanza conjuros. */
	private final class KiteGoal extends Goal {
		KiteGoal() { this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK)); }
		@Override public boolean canUse() { return getTarget() != null && getTarget().isAlive(); }
		@Override public boolean requiresUpdateEveryTick() { return true; }
		@Override public void tick() {
			LivingEntity t = getTarget(); if (t == null) return; double d = distanceTo(t); getLookControl().setLookAt(t, 30, 30);
			if (castLeft > 0 || tickCount % 10 != 0) return;
			tired = d < 6 ? tired + 1 : Math.max(0, tired - 1);
			if (d > 14 || !hasLineOfSight(t)) getNavigation().moveTo(t, 1);
			else if (d < 6 && tired > 6) { getNavigation().moveTo(t, 1); if (tired > 12) tired = 0; } // no huye sin fin: tras tres segundos planta cara
			else { if (random.nextInt(16) == 0) strafe = -strafe; Vec3 away = Fx.flat(position().subtract(t.position())); for (int i = 0; i < 2; i++) { Vec3 g = position().add(away.yRot((d < 6 ? .5f : 1.5f) * strafe).scale(5)); if (getNavigation().moveTo(g.x, g.y, g.z, d < 6 ? 1.1 : .9)) break; strafe = -strafe; } } // pared o barranco: prueba el otro lado
			if (d < 2.4 + getBbWidth() / 2 && tickCount % 20 == 0) { strike(t); }
		}
	}

	/** Manada: mientras uno distrae, los demás dan la vuelta para llegar por los lados. */
	private final class FlankGoal extends Goal {
		private int left;
		FlankGoal() { this.setFlags(EnumSet.of(Goal.Flag.MOVE)); }
		@Override public boolean canUse() { LivingEntity t = getTarget(); return t != null && t.isAlive() && castLeft <= 0 && tickCount % 20 < 2 && random.nextInt(3) == 0 && distanceTo(t) > 5 && distanceTo(t) < 16 && packed() > 1; }
		@Override public boolean canContinueToUse() { LivingEntity t = getTarget(); return t != null && t.isAlive() && --this.left > 0 && castLeft <= 0 && distanceTo(t) > 4 && !getNavigation().isDone(); }
		@Override public void start() { LivingEntity t = getTarget(); this.left = 30; Vec3 g = t.position().add(Fx.flat(position().subtract(t.position())).yRot((getId() & 1) == 0 ? 1.5f : -1.5f).scale(3.5)); getNavigation().moveTo(g.x, g.y, g.z, 1.1); }
	}

	static Heightmap.Types heightmap() { return Heightmap.Types.MOTION_BLOCKING_NO_LEAVES; }
}
