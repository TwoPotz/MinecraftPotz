package com.potz;

import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Mascota o montura: pelea con las habilidades de su especie, sigue a su dueño y se deja montar si lleva silla. No se guarda en el mundo. */
public final class Companion extends PotzMob {
	private UUID owner; String whistle = ""; private boolean saddled; private double heal;
	public Companion(EntityType<? extends PotzMob> type, Level level) { super(type, level); this.xpReward = 0; this.setPersistenceRequired(); }

	ServerPlayer owner() { return this.owner != null && this.level() instanceof ServerLevel l && l.getServer().getPlayerList().getPlayer(this.owner) instanceof ServerPlayer p ? p : null; }
	public boolean owned(Player p) { return p.getUUID().equals(this.owner); }
	void bind(ServerPlayer p, String whistle) { this.owner = p.getUUID(); this.whistle = whistle; }

	/** Aplica nivel, barda, collar y las joyas del dueño. {@code full}: además la cura entera. */
	void outfit(ItemStack w, ServerPlayer p, boolean full) {
		int n = Gear.level(w); var l = Pets.tack(w); this.saddled = !l.get(Pets.SADDLE).isEmpty(); double hp = .18 * n, dmg = .14 * n, arm = 0, speed = .02 * n; this.heal = .5 + n * .1;
		if (l.get(Pets.ARMOR).getItem() instanceof Pets.Tack t) { double k = 1 + .12 * Gear.level(l.get(Pets.ARMOR)); arm = (4 + 3 * t.tier) * k; hp += (.15 + .15 * t.tier) * k; }
		if (l.get(Pets.SADDLE).getItem() instanceof Pets.Tack) speed += .02 * Gear.level(l.get(Pets.SADDLE));
		if (l.get(Pets.COLLAR).getItem() instanceof Pets.Tack t) { double k = 1 + .12 * Gear.level(l.get(Pets.COLLAR)); switch (t.kind) { case "fang" -> dmg += .2 * k; case "heart" -> this.heal += 2 * k; default -> speed += .15 * k; } }
		dmg = (1 + dmg) * (1 + Stats.of(p, "pet") / 100) - 1; float was = this.getHealth() / this.getMaxHealth();
		put(Attributes.MAX_HEALTH, hp, AttributeModifier.Operation.ADD_MULTIPLIED_BASE); put(Attributes.ATTACK_DAMAGE, dmg, AttributeModifier.Operation.ADD_MULTIPLIED_BASE); put(Attributes.ARMOR, arm, AttributeModifier.Operation.ADD_VALUE); put(Attributes.MOVEMENT_SPEED, speed, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
		this.setHealth(full ? this.getMaxHealth() : this.getMaxHealth() * was); this.label(w, n);
	}
	private void label(ItemStack w, int n) { var own = w.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME); this.setCustomName(net.minecraft.network.chat.Component.empty().append(own != null ? own : this.getType().getDescription()).append(n > 0 ? " +" + n : "")); }
	private void put(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double v, AttributeModifier.Operation op) { var i = this.getAttribute(a); if (i != null) i.addOrUpdateTransientModifier(new AttributeModifier(Potz.id("pet"), v, op)); }

	@Override public boolean canAttack(LivingEntity t) { return !(t instanceof Player) && !(t instanceof Companion) && super.canAttack(t); }
	@Override protected void registerGoals() {
		Spec s = Spec.find(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).getPath()); this.goalSelector.addGoal(0, new FloatGoal(this)); if (!s.is("fly")) { this.goalSelector.addGoal(2, new Blows(this, 1.15)); this.goalSelector.addGoal(5, new Follow()); }
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8)); this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
	}
	/** Vuelve junto a su dueño si se aleja; si se queda atascada, aparece a su lado. */
	private final class Follow extends Goal {
		Follow() { this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
		@Override public boolean canUse() { ServerPlayer p = owner(); return p != null && p.level() == level() && getTarget() == null && !isVehicle() && distanceTo(p) > 5 + getBbWidth(); }
		@Override public boolean canContinueToUse() { ServerPlayer p = owner(); return p != null && getTarget() == null && !isVehicle() && distanceTo(p) > 3 + getBbWidth(); }
		@Override public void tick() { ServerPlayer p = owner(); if (p != null && tickCount % 10 == 0) getNavigation().moveTo(p, 1.25); }
		@Override public void stop() { getNavigation().stop(); }
	}

	@Override protected void customServerAiStep(ServerLevel level) {
		ServerPlayer p = this.owner(); if (p == null) { this.discard(); return; } if (this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) this.heal((float) this.heal);
		if (this.spec.id().equals("pet_lantern_moth") && this.tickCount % 60 == 0 && this.distanceTo(p) < 12 && p.getHealth() < p.getMaxHealth()) { p.heal((float) (1 + this.getAttributeValue(Attributes.ATTACK_DAMAGE) * .1)); Fx.line(level, net.minecraft.core.particles.ParticleTypes.FIREFLY, this.position().add(0, .5, 0), p.position().add(0, 1, 0), .5); }
		if (this.tickCount % 10 == 0) this.aim(level, p);
		if (this.getControllingPassenger() != null) { this.setTarget(null); if (this.tickCount % 15 == 0) for (LivingEntity t : Fx.foes(level, this, this.position().add(Fx.flat(this.getLookAngle()).scale(this.getBbWidth())), 1.6 + this.getBbWidth())) { this.strike(t); break; } return; } // montada: embiste a lo que tenga delante
		if (this.spec.is("fly") && this.getTarget() == null) this.roam = p.position().add(Fx.flat(p.getLookAngle()).yRot(1.9f).scale(2.5 + this.getBbWidth())).add(0, 1.6, 0);
		super.customServerAiStep(level); if (!this.isVehicle() && this.distanceTo(p) > 24 && p.onGround()) { Vec3 q = p.position().add(Fx.flat(p.getLookAngle()).scale(-2)); this.teleportTo(q.x, p.getY(), q.z); this.setTarget(null); }
	}
	/** Lo que ataca a su dueño, lo que su dueño ataca y las criaturas que lo persiguen. */
	private void aim(ServerLevel l, ServerPlayer p) {
		LivingEntity t = this.getTarget(); if (t != null && (!t.isAlive() || t.level() != l || t.distanceTo(p) > 28)) { this.setTarget(null); t = null; } if (t != null) return;
		for (LivingEntity c : new LivingEntity[] {p.tickCount - p.getLastHurtByMobTimestamp() < 100 ? p.getLastHurtByMob() : null, p.tickCount - p.getLastHurtMobTimestamp() < 100 ? p.getLastHurtMob() : null}) if (c != null && ok(c, p)) { this.setTarget(c); return; }
		for (PotzMob m : l.getEntitiesOfClass(PotzMob.class, p.getBoundingBox().inflate(14), m -> m.getTarget() == p && ok(m, p))) { this.setTarget(m); return; }
	}
	private boolean ok(LivingEntity t, ServerPlayer p) { return t != this && t != p && t.isAlive() && t.level() == this.level() && t.distanceTo(p) < 28 && !(t instanceof Townsfolk) && !(t instanceof Companion c && c.owned(p)) && !(t instanceof net.minecraft.world.entity.TamableAnimal a && a.isOwnedBy(p)) && (!(t instanceof Player q) || p.canHarmPlayer(q)); }

	@Override public boolean hurtServer(ServerLevel level, DamageSource source, float damage) { if (source.getEntity() instanceof Player p && this.owned(p) || source.getEntity() instanceof Companion || source.is(net.minecraft.tags.DamageTypeTags.IS_FALL)) return false; return super.hurtServer(level, source, damage * .6f); }
	@Override public void die(DamageSource source) { super.die(source); if (!this.level().isClientSide()) Pets.fell(this); }
	@Override protected void dropAllDeathLoot(ServerLevel l, DamageSource s) { }
	@Override public boolean shouldBeSaved() { return false; }
	@Override public boolean removeWhenFarAway(double d) { return false; }
	/** Los gólems de hierro y otros guardianes atacan a todo monstruo: a esta no. */
	@Override public boolean canBeSeenAsEnemy() { return false; }
	@Override public boolean isPreventingPlayerRest(ServerLevel l, Player p) { return false; }
	@Override public boolean canUsePortal(boolean b) { return false; }

	// ---------------------------------------------------------------- montar
	@Override protected InteractionResult mobInteract(Player who, InteractionHand hand) {
		if (!(who instanceof ServerPlayer p)) return InteractionResult.SUCCESS; if (!this.owned(p)) return InteractionResult.PASS; if (p.isSecondaryUseActive()) { ItemStack w = Pets.whistle(p, this.whistle); if (!w.isEmpty()) Pets.equip(p, w); return InteractionResult.SUCCESS; }
		if (!Pets.MOUNTS.contains(this.spec.id().substring(4))) return InteractionResult.PASS; if (!this.saddled) { p.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("potz.pet.saddle")); return InteractionResult.SUCCESS; } this.getNavigation().stop(); p.startRiding(this); return InteractionResult.SUCCESS;
	}
	@Override public LivingEntity getControllingPassenger() { return this.getFirstPassenger() instanceof Player p ? p : null; }
	@Override protected boolean canAddPassenger(net.minecraft.world.entity.Entity e) { return this.getPassengers().isEmpty(); }
	@Override protected Vec3 getRiddenInput(Player p, Vec3 self) {
		float x = p.xxa * .5f, z = p.zza; if (z < 0) z *= .4f; if (!this.spec.is("fly")) return new Vec3(x, 0, z); float up = 0; if (z != 0) { up = -Mth.sin(p.getXRot() * Mth.DEG_TO_RAD) * z; z *= Mth.cos(p.getXRot() * Mth.DEG_TO_RAD); } if (p.isJumping()) up += .6f; return new Vec3(x, up, z);
	}
	@Override protected void tickRidden(Player p, Vec3 in) { super.tickRidden(p, in); float yaw = this.getYRot() + Mth.wrapDegrees(p.getYRot() - this.getYRot()) * .22f; this.setRot(yaw, p.getXRot() * .4f); this.yRotO = this.yBodyRot = this.yHeadRot = yaw; if (!this.spec.is("fly") && p.isJumping() && this.onGround()) this.jumpFromGround(); }
	@Override protected float getRiddenSpeed(Player p) { return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * (this.spec.id().equals("pet_ice_mammoth") ? .75f : 1.05f); }
	@Override public void travel(Vec3 in) { if (this.spec.is("fly") && this.getControllingPassenger() != null) { float s = (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * .19f; this.travelFlying(in, s, s, s); } else super.travel(in); }
}
