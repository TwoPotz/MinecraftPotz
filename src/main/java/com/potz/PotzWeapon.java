package com.potz;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Todas las armas. El clic derecho lanza su habilidad. */
public class PotzWeapon extends Item {
	private final String id; private final int tier, cooldown;
	public PotzWeapon(Properties p, String id, int tier, int cooldown) { super(p); this.id = id; this.tier = tier; this.cooldown = cooldown; }

	@Override
	public InteractionResult use(Level level, Player p, InteractionHand hand) {
		if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
		ItemStack s = p.getItemInHand(hand);
		if (this.id.equals("weaver_dagger")) { Vec3 d = p.getLookAngle(); p.setDeltaMovement(d.x * 1.5, Math.max(.35, d.y * .9), d.z * 1.5); p.resetFallDistance(); }
		if (level instanceof ServerLevel l) { this.cast(l, p); p.getCooldowns().addCooldown(s, (int) (this.cooldown * (SetBonus.has(p, "gear") ? .7 : 1) * Trims.haste(p))); s.hurtAndBreak(2, p, EquipmentSlot.MAINHAND); }
		return InteractionResult.SUCCESS;
	}

	private static void hit(Player p, LivingEntity t, double dmg) { t.damageCooldownTime = 0; Fx.hurt(p, t, dmg, 0); }
	private static List<LivingEntity> cone(ServerLevel l, Player p, double r, double width) { Vec3 d = p.getLookAngle(); return Fx.foes(l, p, p.getEyePosition(), r).stream().filter(t -> t.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize().dot(d) > width).toList(); }
	private static Vec3 aim(ServerLevel l, Player p, double r) {
		Vec3 a = p.getEyePosition(), b = a.add(p.getLookAngle().scale(r)); LivingEntity best = cone(l, p, r, .975).stream().min(java.util.Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
		if (best != null && p.hasLineOfSight(best)) return best.position(); return Fx.ground(l, l.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation().subtract(p.getLookAngle().scale(.3)));
	}

	void cast(ServerLevel l, Player p) {
		double k = (9 + this.tier * 4) * SetBonus.magic(p); Vec3 at = p.position(), mid = at.add(0, 1, 0), look = p.getLookAngle(), flat = Fx.flat(look);
		Arcana.Spell spell = Arcana.ALL.get(this.id); if (spell != null) { spell.cast(l, p, k); return; }
		switch (this.id) {
			case "bone_sword" -> { this.arc(l, p, 3.5, 0xd9cfae); for (LivingEntity t : cone(l, p, 5, .5)) { hit(p, t, k + 3); p.heal(2); } }
			case "weaver_dagger" -> Fx.repeat(l, p, 12, 1, i -> { for (LivingEntity t : Fx.foes(l, p, p.position().add(0, 1, 0), 2)) if (!t.hasEffect(MobEffects.POISON) || i == 11) { hit(p, t, k + 2); Fx.effect(t, MobEffects.POISON, 120, 2); Fx.effect(t, MobEffects.SLOWNESS, 60, 2); } Fx.burst(l, Fx.dust(0xff3060, 1), p.position().add(0, .8, 0), 3, .2, 0); });
			case "reaver_scythe" -> Fx.repeat(l, p, 3, 6, i -> { Vec3 c = p.position().add(0, .9, 0); Fx.ring(l, ParticleTypes.SWEEP_ATTACK, c, 2.4, i); Fx.sound(l, c, SoundEvents.PLAYER_ATTACK_SWEEP, 1, .8f + i * .2f); for (LivingEntity t : Fx.foes(l, p, c, 4)) hit(p, t, k * .6); });
			case "frost_sword" -> { Fx.sound(l, at, SoundEvents.GLASS_BREAK, 1, .6f); for (int i = 1; i <= 8; i++) { Vec3 c = Fx.ground(l, at.add(flat.scale(i * 1.7)).add(0, 1, 0)); Fx.later(l, i * 2, () -> { Fx.burst(l, ParticleTypes.SNOWFLAKE, c.add(0, .8, 0), 20, .7, .05); Fx.burst(l, Fx.dust(0xa8ecff, 2), c.add(0, .5, 0), 8, .6, 0); for (LivingEntity t : Fx.foes(l, p, c.add(0, .8, 0), 2)) { hit(p, t, k); t.setTicksFrozen(300); Fx.effect(t, MobEffects.SLOWNESS, 80, 4); } }); } }
			case "frost_staff" -> { for (int i = -2; i <= 2; i++) Bolt.fire(l, p, Bolt.Kind.ICE, p.getEyePosition().add(look.scale(.8)), look.yRot(i * .1f), 1.7, k * .75, 0); Fx.sound(l, at, SoundEvents.SNOWBALL_THROW, 1, .5f); }
			case "storm_spear" -> { Vec3 c = aim(l, p, 30); Powers.bolt(l, c); Fx.burst(l, ParticleTypes.ELECTRIC_SPARK, c.add(0, 1, 0), 60, 1.5, .3); for (LivingEntity t : Fx.foes(l, p, c, 4)) hit(p, t, k * 1.4); }
			case "storm_hammer" -> { Fx.sound(l, at, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.5f, .7f); Fx.burst(l, ParticleTypes.EXPLOSION, at.add(0, .5, 0), 5, 1.5, 0); for (int i = 1; i < 4; i++) { int n = i; Fx.later(l, i * 2, () -> Fx.ring(l, Fx.dust(0x9be8ff, 2), at, n * 2, 0)); } for (LivingEntity t : Fx.foes(l, p, at, 6.5)) { hit(p, t, k * 1.3); Fx.launch(t, 0, .9, 0); } }
			case "pharaoh_staff" -> { Fx.repeat(l, p, 10, 3, i -> Fx.ring(l, Fx.dust(0xe8c060, 2), p.position().add(0, i * .25, 0), 9 - i * .6, i * .3)); Fx.sound(l, at, SoundEvents.SAND_BREAK, 2, .5f); for (LivingEntity t : Fx.foes(l, p, at, 10)) { hit(p, t, k * .7); Fx.effect(t, MobEffects.BLINDNESS, 120, 0); Fx.effect(t, MobEffects.SLOWNESS, 100, 4); Fx.effect(t, MobEffects.WEAKNESS, 120, 1); } }
			case "infernal_greatsword" -> { Fx.sound(l, at, SoundEvents.BLAZE_SHOOT, 1.5f, .5f); for (int s = -1; s <= 1; s++) for (int i = 1; i <= 7; i++) { Vec3 c = Fx.ground(l, at.add(flat.yRot(s * .35f).scale(i * 1.8)).add(0, 1, 0)); Fx.later(l, i * 2, () -> { Fx.burst(l, ParticleTypes.FLAME, c.add(0, .8, 0), 18, .6, .04); Fx.burst(l, ParticleTypes.LAVA, c, 2, .4, 0); for (LivingEntity t : Fx.foes(l, p, c.add(0, .8, 0), 1.9)) { hit(p, t, k * .8); t.igniteForSeconds(8); } }); } }
			case "soul_scythe" -> { Fx.sound(l, at, SoundEvents.SOUL_ESCAPE.value(), 2, .6f); Fx.ring(l, ParticleTypes.SOUL_FIRE_FLAME, mid, 5, 0); for (LivingEntity t : Fx.foes(l, p, mid, 7)) { Fx.line(l, ParticleTypes.SOUL, t.getBoundingBox().getCenter(), mid, .5); hit(p, t, k); p.heal(3); } }
			case "ember_staff" -> { Vec3 c = aim(l, p, 32); for (int i = 0; i < 14; i++) { double y = 28 - i * 2; Fx.later(l, i, () -> { Fx.burst(l, ParticleTypes.LAVA, c.add(0, y, 0), 6, .5, 0); Fx.burst(l, ParticleTypes.FLAME, c.add(0, y, 0), 20, .6, .03); Fx.ring(l, Fx.dust(0xff7a18, 1.5f), c, 4, 0); }); } Fx.later(l, 14, () -> { Fx.burst(l, ParticleTypes.EXPLOSION_EMITTER, c.add(0, 1, 0), 1, 0, 0); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE.value(), 2, .7f); for (LivingEntity t : Fx.foes(l, p, c, 5)) { hit(p, t, k * 1.5); t.igniteForSeconds(8); } }); }
			case "void_blade" -> { LivingEntity t = cone(l, p, 18, .94).stream().filter(p::hasLineOfSight).min(java.util.Comparator.comparingDouble(e -> -e.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize().dot(look))).orElse(null); Vec3 to;
				if (t != null) { to = t.position().subtract(Fx.flat(t.getLookAngle()).scale(1.2 + t.getBbWidth() / 2)); if (!l.noCollision(p, p.getBoundingBox().move(to.subtract(at)))) to = t.position(); }
				else to = l.clip(new ClipContext(p.getEyePosition(), p.getEyePosition().add(look.scale(9)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation().subtract(look.scale(.6)).subtract(0, 1, 0);
				if (t == null && !l.noCollision(p, p.getBoundingBox().move(to.subtract(at)))) to = at;
				Fx.burst(l, ParticleTypes.REVERSE_PORTAL, mid, 40, .4, .1); p.teleportTo(to.x, to.y, to.z); p.resetFallDistance(); Fx.sound(l, to, SoundEvents.ENDERMAN_TELEPORT, 1, 1.2f); Fx.burst(l, ParticleTypes.REVERSE_PORTAL, to.add(0, 1, 0), 40, .4, .1); if (t != null) hit(p, t, k * 1.6); }
			case "void_staff" -> { Vec3 c = aim(l, p, 26).add(0, 1.5, 0); Fx.sound(l, c, SoundEvents.PORTAL_TRIGGER, .6f, 1.8f); Fx.repeat(l, p, 20, 3, i -> { Fx.ring(l, Fx.dust(0xc05cff, 1.6f), c, 6 - i % 6, i * .3); Fx.burst(l, ParticleTypes.PORTAL, c, 20, 1, .5); for (LivingEntity t : Fx.foes(l, p, c, 7)) { Vec3 d = c.subtract(t.position()).normalize(); Fx.launch(t, d.x * .35, d.y * .25, d.z * .35); if (i % 5 == 4) hit(p, t, k * .5); } }); Fx.later(l, 62, () -> { Fx.burst(l, ParticleTypes.EXPLOSION_EMITTER, c, 1, 0, 0); for (LivingEntity t : Fx.foes(l, p, c, 5)) hit(p, t, k); }); }
			case "devourer_edge" -> { Fx.sound(l, at, SoundEvents.WARDEN_SONIC_BOOM, 1.5f, .8f); java.util.Set<LivingEntity> done = new java.util.HashSet<>(); for (int i = 1; i <= 12; i++) { int r = i; Fx.later(l, i, () -> { for (int a = -10; a <= 10; a++) { Vec3 q = mid.add(flat.yRot(a * .09f).scale(r)); l.sendParticles(Fx.dust(a % 2 == 0 ? 0xff60d0 : 0x8a40ff, 2.4f), true, false, q.x, q.y, q.z, 1, .05, .15, .05, 0); } for (LivingEntity t : Fx.foes(l, p, mid, r + 1)) { Vec3 d = t.getBoundingBox().getCenter().subtract(mid); if (Fx.flat(d).dot(flat) > .55 && done.add(t)) { hit(p, t, k * 1.6); p.heal(4); } } }); } }
			default -> { }
		}
	}

	private void arc(ServerLevel l, Player p, double r, int color) { Vec3 m = p.position().add(0, 1, 0), f = Fx.flat(p.getLookAngle()); for (int i = -8; i <= 8; i++) { Vec3 q = m.add(f.yRot(i * .1f).scale(r)); l.sendParticles(Fx.dust(color, 1.8f), true, false, q.x, q.y, q.z, 2, .05, .05, .05, 0); } Fx.sound(l, m, SoundEvents.PLAYER_ATTACK_SWEEP, 1, .7f); }
}
