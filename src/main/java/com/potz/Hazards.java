package com.potz;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** El escenario también pelea: peligros que cada reino combina según tools/ruins.py. */
final class Hazards {
	private Hazards() { }

	private static Vec3 spot(PotzBoss b, double r) { double a = b.getRandom().nextDouble() * 6.283, q = Math.sqrt(b.getRandom().nextDouble()) * r; return b.arena().add(Math.cos(a) * q, 0, Math.sin(a) * q); }
	private static void zones(ServerLevel l, PotzBoss b, int n, double area, double r, int delay, int col, double k, Powers.Act hit) { for (int i = 0; i < n; i++) Fx.zone(l, b, spot(b, area), r, delay, col, b.dmg(.5 * k), b.ruin(.7 * k), hit == null ? null : t -> hit.run(b, l, t)); }

	static void run(String id, PotzBoss b, ServerLevel l, List<ServerPlayer> ps, ServerPlayer any, int age, int f, int col) {
		Vec3 c = b.arena(); var rnd = b.getRandom(); java.util.function.IntPredicate every = n -> age % Math.max(20, n - n * f / 5) == 0;
		switch (id) {
			case "embers" -> { if (every.test(130)) Powers.rain(ParticleTypes.FLAME, 5 + f, 9, 2.3, 28, 5, col, .7, Powers.BURN).run(b, l, any); }
			case "meteors" -> { if (every.test(170)) Powers.rain(ParticleTypes.END_ROD, 6 + 2 * f, 11, 3, 32, 5, col, .9, Powers.UP).run(b, l, any); }
			case "orbs" -> { if (every.test(150)) { Vec3 o = spot(b, 18).add(0, 5, 0); for (int i = 0; i < 6 + 2 * f; i++) { double a = 6.283 * i / (6 + 2 * f); Bolt.fire(l, b, Bolt.Kind.STAR, o, new Vec3(Math.cos(a), -.25, Math.sin(a)), .45, b.dmg(.5), b.ruin(.7)); } } }
			case "vents" -> { if (every.test(150)) zones(l, b, 6 + f, 18, 2.8, 32, col, .9, Powers.UP.and(Powers.VENOM)); }
			case "spikes" -> { if (every.test(140)) zones(l, b, 9 + 2 * f, 19, 1.9, 24, col, 1.1, Powers.BLEED); }
			case "pillars" -> { if (every.test(170)) Arts.pillars(8 + 3 * f, 17, col, .8).run(b, l, any); }
			case "pools" -> { if (every.test(230)) for (int i = 0; i < 3; i++) { Vec3 q = spot(b, 16); var d = Fx.dust(col, 2.2f); Vfx.zone(l, q, 3.2, col, 25, b); Fx.repeat(l, b, 34, 5, s -> { Fx.ring(l, d, q, 3.2, s * .2); for (int j = 0; j < 5; j++) Fx.burst(l, d, q.add(rnd.nextGaussian() * 1.3, .2, rnd.nextGaussian() * 1.3), 1, .1, 0); if (s > 4 && s % 3 == 0) for (LivingEntity e : Fx.foes(l, b, q, 3.2)) { Fx.hurt(b, e, 0, b.ruin(.45)); Fx.effect(e, MobEffects.SLOWNESS, 40, 2); } }); } }
			case "wave" -> { if (every.test(260)) { double a = rnd.nextDouble() * 6.283, hole = rnd.nextDouble() * 24 - 12; Vec3 d = new Vec3(Math.cos(a), 0, Math.sin(a)), s = new Vec3(-d.z, 0, d.x); var p = Fx.dust(col, 2.6f); Fx.sound(l, c, SoundEvents.GENERIC_SPLASH, 3, .5f); for (int e = -1; e < 2; e += 2) { double far = e * 22, near = hole + e * 4; if (Math.abs(far - near) > 1) Vfx.wall(l, c.add(d.scale(-24)).add(s.scale((far + near) / 2)), d.scale(48), Math.abs(far - near) / 2, 3.2, col, Fx.light(col), 72, Vfx.FOAM); }
				Fx.repeat(l, b, 24, 3, i -> { Vec3 q = c.add(d.scale(-24 + i * 2)); for (int j = -22; j <= 22; j += 2) if (Math.abs(j - hole) > 4) if (i % 2 == 0) Fx.send(l, p, q.x + s.x * j, q.y + .5, q.z + s.z * j, 1, .2, .3, .2, 0); for (LivingEntity e : Fx.foes(l, b, c, 32)) { Vec3 v = e.position().subtract(q); if (Math.abs(v.dot(d)) < 1.2 && Math.abs(v.dot(s) - hole) > 4 && Fx.hurt(b, e, b.dmg(.5), b.ruin(.7))) Fx.launch(e, d.x * 1.1, .6, d.z * 1.1); } }); } } // hay un hueco: búscalo
			case "wind" -> { double a = age * .006; Vec3 w = new Vec3(Math.cos(a), 0, Math.sin(a)); if (age % 240 > 140 && age % 4 == 0) for (ServerPlayer p : ps) { Fx.launch(p, w.x * .09, 0, w.z * .09); l.sendParticles(ParticleTypes.CLOUD, p.getX() - w.x * 5, p.getY() + 1, p.getZ() - w.z * 5, 0, w.x, .02, w.z, .9); } }
			case "pull" -> { if (age % 5 == 0 && age % 300 > 180) { Fx.ring(l, Fx.dust(col, 1.8f), c.add(0, .3, 0), 20 - age % 20, age); for (ServerPlayer p : ps) if (p.position().distanceTo(c) > 5) Fx.shove(p, c, -.06 - .015 * f, 0); } }
			case "dark" -> { if (age % 320 == 200) for (ServerPlayer p : ps) { Fx.effect(p, MobEffects.DARKNESS, 130, 0); Fx.effect(p, MobEffects.BLINDNESS, 50, 0); Fx.sound(l, p.position(), SoundEvents.WARDEN_HEARTBEAT, 2, .5f); } if (age % 320 == 260) Arts.haunt(4, 9, 2.6, col, .8, null).run(b, l, any); }
			case "storm" -> { if (every.test(150)) Powers.lightning(4 + f, 9, 2.6, 6, .9).run(b, l, any); }
			case "freeze" -> { for (ServerPlayer p : ps) if (age % 2 == 0 && !p.isSprinting() && p.getDeltaMovement().horizontalDistanceSqr() < .004) p.setTicksFrozen(Math.min(300, p.getTicksFrozen() + 5)); }
			case "quake" -> { if (every.test(260)) { Fx.sound(l, c, SoundEvents.WARDEN_HEARTBEAT, 3, .5f); Powers.wave(27, .6, 24, col, .8, 1 + f, Powers.UP).run(b, l, any); } }
			case "pulse" -> { if (age % 100 == 60) for (ServerPlayer p : ps) p.level().playSound(null, p.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, net.minecraft.sounds.SoundSource.HOSTILE, 1.5f, .8f); if (every.test(200)) { double r0 = 5 + rnd.nextInt(3) * 5; Powers.donut(r0, r0 + 6, 30, col, .9).run(b, l, any); } }
			case "hands" -> { double a = age * .017; if (age % 3 == 0) { Vec3 d = new Vec3(Math.cos(a), 0, Math.sin(a)); Fx.line(l, Fx.dust(col, 1.7f), c.add(d.scale(3)).add(0, .7, 0), c.add(d.scale(22)).add(0, .7, 0), 1.1); if (age % 9 == 0) for (LivingEntity e : Fx.foes(l, b, c, 23)) { Vec3 q = e.position().subtract(c); double al = q.dot(d); if (al > 3 && q.y < 1.3 && Math.hypot(q.x - d.x * al, q.z - d.z * al) < .9) { Fx.hurt(b, e, b.dmg(.4), b.ruin(.6)); Fx.shove(e, c, .5, .3); } } } } // la aguja se salta
			case "blades" -> { if (every.test(150)) { double a = rnd.nextDouble() * 3.14; for (int i = 0; i < 2 + f; i++) { Vec3 q = spot(b, 14), d = new Vec3(Math.cos(a + i * 1.1), 0, Math.sin(a + i * 1.1)).scale(26); Fx.beam(l, b, q.subtract(d).add(0, 1, 0), q.add(d).add(0, 1, 0), 1, 30, col, b.dmg(.7), b.ruin(.8), null); } } }
			case "rows" -> { if (every.test(230)) { double a = rnd.nextDouble() * 6.283; for (int i = -2; i <= 2; i++) { Vec3 s = new Vec3(-Math.sin(a), 0, Math.cos(a)).scale(i * 7), d = new Vec3(Math.cos(a), 0, Math.sin(a)).scale(24); Fx.beam(l, b, c.add(s).subtract(d).add(0, 1, 0), c.add(s).add(d).add(0, 1, 0), 1.3, 34, col, b.dmg(.7), b.ruin(.8), null); } } }
			case "curtain" -> { if (every.test(330)) Arts.curtain(3 + f, 22, col, .8).run(b, l, any); }
			case "threads" -> { if (every.test(200)) for (ServerPlayer p : ps) Fx.beam(l, b, p.position().add(0, 24, 0), p.position(), 1.3, 26, col, b.dmg(.6), b.ruin(.8), t -> Fx.effect(t, MobEffects.SLOWNESS, 60, 3)); }
			case "beams" -> { if (every.test(210)) { Vec3 e = c.add(0, 14, -22); for (int i = -1; i <= 1; i++) Fx.beam(l, b, e.add(i * 4, 0, 0), any.position().add(i * 3.5, .5, 0), 1.5, 30, col, b.dmg(.8), b.ruin(.9), null); } }
			case "prism" -> { if (every.test(220)) { double a = rnd.nextDouble() * 6.283; int[] rb = {0xff5050, 0xffb040, 0xf0ff50, 0x50ff70, 0x50b0ff, 0xc060ff}; for (int i = 0; i < 6; i++) { Vec3 d = new Vec3(Math.cos(a + i * 1.047), 0, Math.sin(a + i * 1.047)); int n = i; Fx.later(l, i * 6, () -> { if (Fx.alive(b)) Fx.beam(l, b, c.add(0, 1, 0), c.add(d.scale(24)).add(0, 1, 0), 1, 24, rb[n], b.dmg(.7), b.ruin(.8), null); }); } } }
			case "echo" -> { if (every.test(240)) Arts.haunt(6, 12, 2.4, col, .8, null).run(b, l, any); }
			case "portals" -> { if (every.test(220)) for (int i = 0; i < 2 + f; i++) { Vec3 o = spot(b, 20).add(0, 1.4, 0); Vfx.hole(l, o, 1.5, 0xb060ff, 0xf0e0ff, 40); Fx.later(l, 30, () -> { if (Fx.here(l, b) && Fx.here(l, any)) for (int j = -1; j <= 1; j++) Bolt.fire(l, b, Bolt.Kind.VOID, o, any.getEyePosition().subtract(o).normalize().yRot(j * .25f), .55, b.dmg(.6), b.ruin(.7)); }); } }
			case "flip" -> { if (every.test(520)) Powers.flip(40, col, .9).run(b, l, any); }
			case "grid" -> { if (every.test(330)) Arts.grid(5, 4, 34, col, .9, 1 + f).run(b, l, any); }
			case "timestop" -> { if (every.test(420)) { Fx.sound(l, c, SoundEvents.BELL_RESONATE, 3, .5f); Powers.timeStop(40, 34, col, 1.1).run(b, l, any); } }
			case "gaze" -> { if (every.test(420)) Arts.gaze(40, 60, col, .8).run(b, l, any); }
			case "scythe" -> { if (every.test(190)) Powers.sweep(1, 7, .9, 24, col, .8).run(b, l, any); }
			case "crows" -> { if (every.test(170)) { double a = rnd.nextDouble() * 6.283; Vec3 d = new Vec3(Math.cos(a), 0, Math.sin(a)), s = new Vec3(-d.z, 0, d.x); Fx.repeat(l, b, 12, 3, i -> { Vec3 q = c.subtract(d.scale(24)).add(s.scale(rnd.nextDouble() * 36 - 18)).add(0, 1.2, 0); Bolt.fire(l, b, Bolt.Kind.FEATHER, q, d, .9, b.dmg(.5), b.ruin(.6)); }); } }
			case "petals" -> { if (every.test(200)) { Vec3 o = c.add(0, 1.2, 0); Fx.repeat(l, b, 20, 3, i -> { for (int a = 0; a < 3; a++) { double q = i * .3 + a * 2.094; Bolt.fire(l, b, Bolt.Kind.FEATHER, o, new Vec3(Math.cos(q), 0, Math.sin(q)), .6, b.dmg(.45), b.ruin(.6)); } }); } }
			case "bats" -> { if (every.test(420)) Powers.summon("blood_bat", 2 + f, 6).run(b, l, any); }
			case "cannon" -> { if (every.test(150)) { Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE.value(), 2, 1.6f); Powers.rain(ParticleTypes.LARGE_SMOKE, 4 + f, 8, 2.8, 34, 8, col, 1, Powers.BACK).run(b, l, any); } }
			case "coins" -> { if (every.test(160)) { Vec3 o = spot(b, 8).add(0, 14, 0); Fx.repeat(l, b, 18, 2, i -> Bolt.fire(l, b, Bolt.Kind.COIN, o, new Vec3(rnd.nextGaussian() * .7, -1, rnd.nextGaussian() * .7), .9, b.dmg(.5), b.ruin(.6))); } }
			case "train" -> { if (every.test(340)) { double z = Math.clamp(any.getZ() - c.z, -14, 14); for (ServerPlayer p : ps) p.sendOverlayMessage(Component.translatable("potz.warn.train")); Fx.sound(l, c, SoundEvents.RAVAGER_ROAR, 3, .4f); Vec3 a = c.add(-26, 1.5, z), e = c.add(26, 1.5, z); Fx.beam(l, b, a, e, 3.6, 46, col, b.dmg(1.6), b.ruin(1.6), t -> Fx.launch(t, 1.6, .8, 0)); Fx.later(l, 40, () -> { if (Fx.here(l, b)) { Vfx.meteor(l, a, e, 2.6, col, 0xffe8b0, 14, 0); Vfx.shake(l, c, 3.4, 40); } }); Fx.later(l, 40, () -> Fx.repeat(l, b, 13, 1, i -> { Fx.burst(l, ParticleTypes.LARGE_SMOKE, a.add(i * 4, 2, 0), 25, 1.2, .02); Fx.burst(l, ParticleTypes.LAVA, a.add(i * 4, 0, 0), 8, 1.2, 0); })); } }
			default -> throw new IllegalArgumentException("peligro desconocido: " + id);
		}
	}
}
