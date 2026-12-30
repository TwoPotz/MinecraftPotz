package com.potz;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Proyectil único con nueve variantes; el objeto que muestra define la textura. */
public class Bolt extends ThrowableItemProjectile {
	public enum Kind {
		ICE(ParticleTypes.SNOWFLAKE), FIRE(ParticleTypes.FLAME), VOID(ParticleTypes.REVERSE_PORTAL), POISON(ParticleTypes.WITCH), WEB(ParticleTypes.WHITE_ASH), LIGHTNING(ParticleTypes.ELECTRIC_SPARK), SAND(ParticleTypes.ASH), SOUL(ParticleTypes.SOUL_FIRE_FLAME), BONE(ParticleTypes.CRIT);
		final ParticleOptions trail; Kind(ParticleOptions trail) { this.trail = trail; }
		Item item() { return Content.item("bolt_" + this.name().toLowerCase(java.util.Locale.ROOT)); }
	}

	private Kind kind = Kind.BONE;
	private double dmg, ruin;
	private int life;

	public Bolt(EntityType<? extends Bolt> type, Level level) { super(type, level); this.setNoGravity(true); }

	public static void fire(ServerLevel l, LivingEntity owner, Kind kind, Vec3 from, Vec3 dir, double speed, double dmg, double ruin) {
		Bolt b = new Bolt(Content.BOLT, l); b.setOwner(owner); b.kind = kind; b.dmg = dmg; b.ruin = ruin; b.setItem(new ItemStack(kind.item())); b.snapTo(from.x, from.y, from.z); b.shoot(dir.x, dir.y, dir.z, (float) speed, 0); l.addFreshEntity(b);
	}

	@Override protected Item getDefaultItem() { return Content.item("bolt_bone"); }
	@Override protected double getDefaultGravity() { return 0; }
	@Override protected float getAirDrag() { return 1; }
	@Override protected boolean canHitEntity(Entity e) { return super.canHitEntity(e) && !(e instanceof Bolt) && (!(this.getOwner() instanceof LivingEntity o) || !(e instanceof LivingEntity) || Fx.hostileTo(o, e)); }
	@Override public boolean isPickable() { return this.kind == Kind.VOID; }
	@Override public float getPickRadius() { return .6f; }
	@Override public boolean hurtServer(ServerLevel l, net.minecraft.world.damagesource.DamageSource s, float d) { if (this.kind != Kind.VOID || s.getEntity() == this.getOwner()) return false; this.pop(l); return true; }

	@Override
	public void tick() {
		super.tick();
		if (!(this.level() instanceof ServerLevel l)) return;
		if (++this.life > 100 || !(this.getOwner() instanceof LivingEntity o)) { this.discard(); return; }
		if (this.life % 2 == 0) l.sendParticles(this.kind.trail, this.getX(), this.getY(), this.getZ(), 1, .05, .05, .05, .005);
		if (this.kind == Kind.VOID && this.life > 6 && this.life < 70) { // persigue, pero se puede derribar de un golpe
			LivingEntity t = o instanceof PotzMob m ? m.getTarget() : Fx.foes(l, o, this.position(), 10).stream().min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
			if (t != null) { Vec3 v = this.getDeltaMovement(); double s = v.length(); this.setDeltaMovement(v.normalize().scale(.9).add(t.getBoundingBox().getCenter().subtract(this.position()).normalize().scale(.13)).normalize().scale(s)); this.needsSync = true; }
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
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
			case BONE -> { }
		}
	}

	@Override protected void onHitBlock(BlockHitResult hit) { super.onHitBlock(hit); }
	@Override protected void onHit(HitResult hit) { super.onHit(hit); if (this.level() instanceof ServerLevel l) this.pop(l); }
	private void pop(ServerLevel l) { l.sendParticles(this.kind.trail, this.getX(), this.getY(), this.getZ(), 10, .15, .15, .15, .08); this.discard(); }
	@Override public boolean shouldBeSaved() { return false; }
}
