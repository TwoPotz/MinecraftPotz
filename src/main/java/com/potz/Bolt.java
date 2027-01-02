package com.potz;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Proyectil único con veintiuna variantes; el objeto que muestra define la textura. */
public class Bolt extends ThrowableItemProjectile {
	public enum Kind {
		ICE(ParticleTypes.SNOWFLAKE), FIRE(ParticleTypes.FLAME), VOID(ParticleTypes.REVERSE_PORTAL), POISON(ParticleTypes.WITCH), WEB(ParticleTypes.WHITE_ASH), LIGHTNING(ParticleTypes.ELECTRIC_SPARK), SAND(ParticleTypes.ASH), SOUL(ParticleTypes.SOUL_FIRE_FLAME), BONE(ParticleTypes.CRIT),
		STAR(ParticleTypes.END_ROD), FEATHER(ParticleTypes.CRIT), BLOOD(ParticleTypes.CRIMSON_SPORE), HONEY(ParticleTypes.FALLING_HONEY), INK(ParticleTypes.SQUID_INK), NOTE(ParticleTypes.NOTE), SPORE(ParticleTypes.SPORE_BLOSSOM_AIR), SUN(ParticleTypes.SMALL_FLAME), ROCK(ParticleTypes.DUST_PLUME), COIN(ParticleTypes.WAX_ON), WIND(ParticleTypes.SMALL_GUST), GEAR(ParticleTypes.ELECTRIC_SPARK);
		final ParticleOptions trail; Kind(ParticleOptions trail) { this.trail = trail; }
		/** Color de la estela y del resplandor. */
		public final int color = new int[] {0x8fe4ff, 0xff7a20, 0xb050ff, 0x7dff50, 0xe8ecff, 0x8fd8ff, 0xe8c070, 0x40f0e0, 0xe8dcb8, 0xffe27a, 0xd8f0ff, 0xff2844, 0xffb020, 0x6a50c0, 0xff80d8, 0xff8a78, 0xffc030, 0xb09070, 0xffd040, 0xc8fff4, 0xffb060}[this.ordinal()];
		Item item() { return Content.item("bolt_" + this.name().toLowerCase(java.util.Locale.ROOT)); }
	}

	private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(Bolt.class, EntityDataSerializers.INT);
	private Kind kind = Kind.BONE;
	private double dmg, ruin; private Strike by;
	private int life, bounces;

	public Bolt(EntityType<? extends Bolt> type, Level level) { super(type, level); this.setNoGravity(true); }

	public static void fire(ServerLevel l, LivingEntity owner, Kind kind, Vec3 from, Vec3 dir, double speed, double dmg, double ruin) {
		Bolt b = new Bolt(Content.BOLT, l); b.setOwner(owner); b.kind = kind; b.dmg = dmg; b.ruin = ruin; b.by = Strike.now; b.getEntityData().set(KIND, kind.ordinal()); b.setItem(new ItemStack(kind.item())); b.snapTo(from.x, from.y, from.z); b.shoot(dir.x, dir.y, dir.z, (float) speed, 0); l.addFreshEntity(b);
	}

	@Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(KIND, Kind.BONE.ordinal()); }
	/** Variante, también en el cliente. */
	public Kind kind() { return Kind.values()[this.getEntityData().get(KIND)]; }
	@Override protected Item getDefaultItem() { return Content.item("bolt_bone"); }
	@Override protected double getDefaultGravity() { return 0; }
	@Override protected float getAirDrag() { return 1; }
	@Override protected boolean canHitEntity(Entity e) { return super.canHitEntity(e) && !(e instanceof Bolt) && (!(this.getOwner() instanceof LivingEntity o) || !(e instanceof LivingEntity) || Fx.hostileTo(o, e)); }
	@Override public boolean isPickable() { return this.homing(); }
	private boolean homing() { return this.kind == Kind.VOID || this.kind == Kind.STAR; }
	@Override public float getPickRadius() { return .6f; }
	@Override public boolean hurtServer(ServerLevel l, net.minecraft.world.damagesource.DamageSource s, float d) { if (!this.homing() || s.getEntity() == this.getOwner()) return false; this.pop(l); return true; }

	@Override
	public void tick() { Strike.with(this.by, this::step); }
	private void step() {
		// el rastreo del juego ignora un cuerpo si el tick empieza ya dentro de él: sin esto, algún disparo lo atraviesa
		if (this.level() instanceof ServerLevel w) for (Entity e : w.getEntities(this, this.getBoundingBox().inflate(.5), this::canHitEntity)) if (e != this.getOwner() && e.getBoundingBox().inflate(ProjectileUtil.computeMargin(this)).contains(this.position())) { this.hitTargetOrDeflectSelf(new EntityHitResult(e)); break; }
		if (this.isRemoved()) return;
		super.tick();
		if (!(this.level() instanceof ServerLevel l)) return;
		if (++this.life > 100 || !(this.getOwner() instanceof LivingEntity o)) { this.discard(); return; }
		if (this.life % 3 == 0) l.sendParticles(this.kind.trail, this.getX(), this.getY(), this.getZ(), 1, .05, .05, .05, .005);
		if (this.kind == Kind.ROCK) { Vec3 v = this.getDeltaMovement(); this.setDeltaMovement(v.x, v.y - .02, v.z); }
		if (this.homing() && this.life > 6 && this.life < 70) { // persigue, pero se puede derribar de un golpe
			LivingEntity t = o instanceof PotzMob m ? m.getTarget() : o instanceof Player p ? Fx.foes(l, o, this.position(), 10).stream().filter(e -> Strike.wants(p, e)).min(Strike.order(p, this.position())).orElse(null) : null;
			if (t != null) { Vec3 v = this.getDeltaMovement(); double s = v.length(); this.setDeltaMovement(v.normalize().scale(.9).add(t.getBoundingBox().getCenter().subtract(this.position()).normalize().scale(.13)).normalize().scale(s)); this.needsSync = true; }
		}
	}

	@Override protected void onHitEntity(EntityHitResult hit) { Footing.as(this.getOwner() instanceof PotzMob m ? m : null, () -> this.strike(hit)); }
	private void strike(EntityHitResult hit) {
		super.onHitEntity(hit); 
		if (!(this.level() instanceof ServerLevel l) || !(hit.getEntity() instanceof LivingEntity t) || !(this.getOwner() instanceof LivingEntity o) || !Fx.hurt(o, t, this.dmg, this.ruin)) return;
		switch (this.kind) {
			case ICE -> { t.setTicksFrozen(Math.min(400, t.getTicksFrozen() + 120)); Fx.effect(t, MobEffects.SLOWNESS, 60, 1); }
			case FIRE -> t.igniteForSeconds(5);
			case VOID -> Fx.effect(t, MobEffects.LEVITATION, 25, 1);
			case POISON -> Fx.effect(t, MobEffects.POISON, 100, 1);
			case WEB -> { Fx.effect(t, MobEffects.SLOWNESS, 70, 4); Fx.effect(t, MobEffects.WEAKNESS, 70, 0); }
			case SAND -> Fx.effect(t, MobEffects.BLINDNESS, 50, 0);
			case SOUL -> { Fx.effect(t, MobEffects.WITHER, 80, 1); o.heal(2); }
			case LIGHTNING -> { for (LivingEntity e : Fx.foes(l, o, t.position(), 5)) if (e != t) { Fx.line(l, ParticleTypes.ELECTRIC_SPARK, t.getBoundingBox().getCenter(), e.getBoundingBox().getCenter(), .3); Fx.hurt(o, e, this.dmg * .5, this.ruin * .5); } }
			case BLOOD -> { Fx.effect(t, MobEffects.WITHER, 60, 0); o.heal((float) (this.dmg * .25)); }
			case HONEY -> Fx.effect(t, MobEffects.SLOWNESS, 80, 3);
			case INK -> { Fx.effect(t, MobEffects.BLINDNESS, 60, 0); Fx.effect(t, MobEffects.DARKNESS, 80, 0); }
			case NOTE -> Fx.effect(t, MobEffects.NAUSEA, 100, 0);
			case SPORE -> { Fx.effect(t, MobEffects.POISON, 80, 0); Fx.effect(t, MobEffects.NAUSEA, 80, 0); }
			case ROCK -> Fx.shove(t, o.position(), 1, .4);
			case WIND -> Fx.launch(t, 0, .85, 0);
			case GEAR -> Fx.effect(t, MobEffects.MINING_FATIGUE, 80, 1);
			case BONE, STAR, FEATHER, SUN, COIN -> { }
		}
	}

	@Override protected void onHit(HitResult hit) {
		if (hit instanceof BlockHitResult b && (this.kind == Kind.GEAR || this.kind == Kind.NOTE) && this.bounces++ < 3) { // rebota en las paredes
			var n = b.getDirection().getUnitVec3(); Vec3 v = this.getDeltaMovement(); this.setDeltaMovement(v.subtract(n.scale(2 * v.dot(n)))); this.needsSync = true; return;
		}
		super.onHit(hit); if (!(this.level() instanceof ServerLevel l)) return;
		if ((this.kind == Kind.SUN || this.kind == Kind.FIRE && this.getOwner() instanceof net.minecraft.world.entity.player.Player) && this.getOwner() instanceof LivingEntity o) { // bola de fuego: estalla sin romper bloques
			Vfx.blast(l, this.position(), 2.6, this.kind.color, 0xffe8b0); Vfx.shake(l, this.position(), .8, 12); Fx.burst(l, ParticleTypes.FLAME, this.position(), 14, .6, .08); Fx.sound(l, this.position(), net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE.value(), .8f, 1.3f);
			for (LivingEntity e : Fx.foes(l, o, this.position(), 3)) { e.igniteForSeconds(5); if (!(hit instanceof EntityHitResult h && h.getEntity() == e)) Fx.hurt(o, e, this.dmg * .7, this.ruin * .7); }
		}
		this.pop(l);
	}
	/** Devuelto por un espejo: cambia de dueño, y así puede herir a quien lo lanzó. */
	@Override public boolean deflect(ProjectileDeflection how, Entity by, EntityReference<Entity> owner, boolean attack, Vec3 power) { return super.deflect(how, by, by instanceof PotzMob ? EntityReference.of(by) : owner, attack, power); }
	private void pop(ServerLevel l) { l.sendParticles(this.kind.trail, this.getX(), this.getY(), this.getZ(), 10, .15, .15, .15, .08); this.discard(); }
	@Override public boolean shouldBeSaved() { return false; }
}
