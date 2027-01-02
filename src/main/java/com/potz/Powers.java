package com.potz;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Biblioteca de habilidades. Todas avisan antes de golpear: difícil, pero esquivable. */
public final class Powers {
	/** Posturas que el modelo anima: golpe al suelo, conjuro, giro, carga, rugido, guardia. */
	public static final int SLAM = 1, CAST = 2, SPIN = 3, DASH = 4, ROAR = 5, GUARD = 6, BURIED = 7;

	public interface Act {
		void run(PotzMob m, ServerLevel l, LivingEntity t);
		default Act and(Act o) { return Powers.solo(this.solo() || o.solo(), (m, l, t) -> { run(m, l, t); o.run(m, l, t); }); }
		/** Solo tiene sentido en manos de un enemigo: llama esbirros, arrastra a su presa, habla a los jugadores… Los ecos no la usan. */
		default boolean solo() { return false; }
	}

	public record Power(int style, int windup, int cooldown, double min, double max, int phase, Act act) {
		Power from(int p) { return new Power(style, windup, cooldown, min, max, p, act); }
	}

	private record Solo(Act act) implements Act { @Override public void run(PotzMob m, ServerLevel l, LivingEntity t) { this.act.run(m, l, t); } @Override public boolean solo() { return true; } }
	static Act solo(boolean yes, Act a) { return yes && !a.solo() ? new Solo(a) : a; }
	static Act solo(Act a) { return solo(true, a); }

	private Powers() { }

	static Power p(int style, int windup, int cooldownSeconds, double min, double max, Act act) { return new Power(style, windup, cooldownSeconds * 20, min, max, 0, act); }
	static Act after(int ticks, Act a) { return solo(a.solo(), (m, l, t) -> Fx.later(l, ticks, () -> { if (Fx.here(l, m) && Fx.here(l, t)) a.run(m, l, t); })); }
	static Act fx(Holder<MobEffect> e, int seconds, int amp) { return (m, l, t) -> Fx.effect(t, e, seconds * 20, amp); }
	private static java.util.function.Consumer<LivingEntity> on(PotzMob m, ServerLevel l, Act a) { return a == null ? null : t -> a.run(m, l, t); }
	static final Act UP = (m, l, t) -> Fx.launch(t, 0, .95, 0), BURN = (m, l, t) -> t.igniteForSeconds(6), FREEZE = (m, l, t) -> { t.setTicksFrozen(Math.min(t.getTicksFrozen() + 160, 400)); Fx.effect(t, MobEffects.SLOWNESS, 60, 2); },
		BLEED = fx(MobEffects.WITHER, 5, 1), VENOM = fx(MobEffects.POISON, 6, 1), LEECH = (m, l, t) -> m.heal((float) (m.spec.dmg() * .8)), BACK = (m, l, t) -> Fx.shove(t, m.position(), 1.3, .4);

	/** Golpe en círculo alrededor propio. */
	static Act slam(double r, int delay, int color, double k, Act hit) {
		return (m, l, t) -> { Vec3 c = m.floor(); Fx.zone(l, m, c, r, delay, color, m.dmg(k), m.ruin(k), on(m, l, hit)); Fx.later(l, delay, () -> { if (Fx.here(l, m)) { Fx.sound(l, c, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.5f, .8f); Vfx.blast(l, c.add(0, .5, 0), Math.min(4.5, r * .5), color, Fx.light(color)); } }); };
	}
	/** Dona: solo es seguro pegarse al enemigo o alejarse mucho. */
	static Act donut(double in, double out, int delay, int color, double k) {
		return (m, l, t) -> {
			Vec3 c = m.floor(); ParticleOptions d = Fx.dust(color, 1.6f);
			for (int i = 0; i < delay; i += 5) Fx.later(l, i, () -> { if (Fx.here(l, m)) { if (in > 1) Fx.ring(l, Fx.dust(0x60ff80, 1.6f), c, in - .3, 0); Fx.ring(l, d, c, out, 0); Fx.ring(l, d, c, (in + out) / 2, .1); } });
			Fx.later(l, delay, () -> { if (!Fx.here(l, m)) return; Vfx.shock(l, c, out, 2, color, Fx.light(color), 14); for (int i = 0; i < 9; i++) { double a = i * .698, q = (in + out) / 2; Vfx.pillar(l, c.add(Math.cos(a) * q, 0, Math.sin(a) * q), .8, 5, color, Fx.light(color), 15); } Vfx.shake(l, c, 1.6, out + 8); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE.value(), 1.4f, .7f);
				for (LivingEntity e : Fx.foes(l, m, c, out)) { double q = Math.hypot(e.getX() - c.x, e.getZ() - c.z); if (q > in && Math.abs(e.getY() - c.y) < 4) Fx.hurt(m, e, m.dmg(k), m.ruin(k)); } });
		};
	}
	static Act wave(double max, double speed, int delay, int color, double k, int count, Act hit) {
		return (m, l, t) -> { for (int i = 0; i < count; i++) Fx.later(l, delay + i * 18, () -> { if (Fx.here(l, m)) { Fx.sound(l, m.position(), SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.6f, .6f); Fx.wave(l, m, m.floor(), max, speed, color, m.dmg(k), m.ruin(k), on(m, l, hit)); } }); };
	}
	static Act volley(Bolt.Kind kind, int n, double spread, double speed, int delay, int bursts, double k) {
		return (m, l, t) -> { charge(l, m, kind.color, delay); Fx.repeat(l, m, bursts, 9, b -> Fx.later(l, delay, () -> {
			if (!Fx.here(l, m) || !Fx.here(l, t)) return;
			Vec3 from = m.muzzle(), d = t.getBoundingBox().getCenter().add(t.getDeltaMovement().multiply(4, 0, 4)).subtract(from).normalize();
			for (int i = 0; i < n; i++) Bolt.fire(l, m, kind, from, d.yRot((float) ((i - (n - 1) / 2.0) * spread)), speed, m.dmg(k), m.ruin(k)); Fx.sound(l, from, SoundEvents.BLAZE_SHOOT, 1, .8f + m.getRandom().nextFloat() * .5f);
		})); };
	}
	/** Energía que se junta en la boca o la mano mientras carga el disparo. */
	static void charge(ServerLevel l, PotzMob m, int color, int ticks) { Vfx.charge(l, m.muzzle(), .55 + m.getBbWidth() * .2, color, Fx.light(color), Math.max(6, ticks), m); }
	/** Espiral de proyectiles: hay que moverse con ella. */
	static Act spiral(Bolt.Kind kind, int arms, int ticks, double speed, double k) {
		return (m, l, t) -> { charge(l, m, kind.color, 15); Vfx.sigil(l, m.floor(), new Vec3(0, 1, 0), 2.4 + m.getBbWidth(), Vfx.STARS, kind.color, Fx.light(kind.color), ticks + 10, m); Fx.repeat(l, m, ticks / 3, 3, i -> { Vec3 o = m.floor().add(0, 1.1, 0); if (i < 5) { Fx.ring(l, kind.trail, o, 3 - i * .4, i); return; } for (int a = 0; a < arms; a++) { double q = i * .21 + Math.PI * 2 * a / arms; Vec3 d = new Vec3(Math.cos(q), 0, Math.sin(q)); Bolt.fire(l, m, kind, o.add(d.scale(1.4)), d, speed, m.dmg(k), m.ruin(k)); } }); };
	}
	/** Impactos desde el cielo con zona de aviso, uno siempre sobre el objetivo. */
	static Act rain(ParticleOptions fall, int n, double area, double r, int delay, int gap, int color, double k, Act hit) {
		return (m, l, t) -> Fx.repeat(l, m, n, gap, i -> {
			if (!Fx.here(l, t)) return; double a = m.getRandom().nextDouble() * 6.283, q = i % 3 == 0 ? 0 : Math.sqrt(m.getRandom().nextDouble()) * area; Vec3 c = Fx.ground(l, t.position().add(Math.cos(a) * q, 1, Math.sin(a) * q));
			Fx.zone(l, m, c, r, delay, color, m.dmg(k), m.ruin(k), on(m, l, hit));
			boolean hot = fall == ParticleTypes.LAVA || fall == ParticleTypes.FLAME || fall == ParticleTypes.LARGE_SMOKE; Vec3 from = c.add(m.getRandom().nextGaussian() * 3, 17, m.getRandom().nextGaussian() * 3);
			Fx.later(l, delay - 13, () -> { if (Fx.here(l, m)) Vfx.meteor(l, from, c.add(0, .4, 0), .3 + r * .24, color, Fx.light(color), 13, hot ? 0 : 1); });
			Fx.later(l, delay, () -> { if (!Fx.here(l, m)) return; Fx.burst(l, fall, c.add(0, .6, 0), 10, .5, .06); Vfx.blast(l, c.add(0, .5, 0), .6 + r * .5, color, Fx.light(color)); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE.value(), .8f, 1.2f); });
		});
	}
	static Act beam(double len, double width, int delay, int color, double k, int count, double fan, Act hit) {
		return (m, l, t) -> { Vec3 from = m.muzzle(), d = t.getBoundingBox().getCenter().subtract(from).normalize(); charge(l, m, color, delay); for (int i = 0; i < count; i++) Fx.beam(l, m, from, from.add(d.yRot((float) ((i - (count - 1) / 2.0) * fan)).scale(len)), width, delay, color, m.dmg(k), m.ruin(k), on(m, l, hit)); };
	}
	/** Rayos en estrella que giran alrededor del jefe. */
	static Act sweep(int arms, int steps, double turn, double len, int color, double k) {
		return (m, l, t) -> { double a0 = Math.atan2(t.getZ() - m.getZ(), t.getX() - m.getX()) + .4; Fx.repeat(l, m, steps, 12, i -> { for (int a = 0; a < arms; a++) { double q = a0 + turn * i + Math.PI * 2 * a / arms; Vec3 o = m.floor().add(0, 1, 0); Fx.beam(l, m, o, o.add(Math.cos(q) * len, 0, Math.sin(q) * len), .8, 18, color, m.dmg(k), m.ruin(k), null); } }); };
	}
	static Act dash(double power, int delay, double k, Act hit) {
		return (m, l, t) -> { m.hold(DASH, Fx.slow(delay) + 18); Vec3 d = Fx.flat(t.position().subtract(m.position())); Fx.sound(l, m.position(), SoundEvents.GOAT_PREPARE_RAM, 1.2f, .7f); Vfx.warn(l, m.position().add(0, .3, 0), m.position().add(d.scale(power * 7)).add(0, .3, 0), .3 + m.getBbWidth() * .45, 0xff4040, Math.max(4, delay), m);
			Fx.later(l, delay, () -> { if (!Fx.here(l, m)) return; double lift = m.spec.is("fly") ? Math.clamp((t.getY() - m.getY()) * .12, -1, .4) : .25; m.setDeltaMovement(d.x * power, lift, d.z * power); m.needsSync = true; List<LivingEntity> done = new java.util.ArrayList<>(); Fx.sound(l, m.position(), SoundEvents.TRIDENT_RIPTIDE_3.value(), 1, .8f); Vfx.shock(l, m.position(), 1.6 + m.getBbWidth(), .9, 0xff6040, 0xffe0c0, 11); Vfx.aura(l, m, m.getBbWidth() * .7 + .3, m.getBbHeight(), 0xff5030, 0xffd0a0, 14); Vfx.crescent(l, m.getBoundingBox().getCenter(), d.scale(power * 6), .9 + m.getBbWidth() * .8, 0, 0xff5030, 0xffe0c0, 11);
				Fx.repeat(l, m, 12, 1, i -> { Fx.burst(l, ParticleTypes.CLOUD, m.position().add(0, .4, 0), 2, .2, .01); for (LivingEntity e : Fx.foes(l, m, m.getBoundingBox().getCenter(), m.getBbWidth() * .7 + .9)) if (!done.contains(e)) { done.add(e); if (Fx.hurt(m, e, m.dmg(k), m.ruin(k))) { Fx.shove(e, m.position(), .8, .35); if (hit != null) hit.run(m, l, e); } } }); }); };
	}
	static Act blink(int color, double k, Act hit) {
		return (m, l, t) -> Fx.later(l, 8, () -> { if (!Fx.here(l, m) || !Fx.here(l, t)) return; Vec3 b = t.position().subtract(Fx.flat(t.getLookAngle()).scale(1.6 + m.getBbWidth() / 2)); if (!l.noCollision(m, m.getBoundingBox().move(b.subtract(m.position())))) b = t.position();
			Vec3 from = m.getBoundingBox().getCenter(); Vfx.hole(l, from, .9 + m.getBbWidth() * .4, color, Fx.light(color), 12); Vfx.bolt(l, from, b.add(0, 1, 0), .16, color, 9); m.teleportTo(b.x, b.y, b.z); Fx.sound(l, b, SoundEvents.ENDERMAN_TELEPORT, 1, .8f); Vfx.puff(l, b.add(0, 1, 0), 1.6, 14, color, Fx.light(color), 12, Vfx.DOT); Fx.zone(l, m, b, 2.6 + m.getBbWidth() / 2, 11, color, m.dmg(k), m.ruin(k), on(m, l, hit)); });
	}
	static Act pull(double r, int ticks, double power, int color) {
		return (m, l, t) -> { Vfx.hole(l, m.position().add(0, m.getBbHeight() + 1.6, 0), 1.6 + r * .04, color, Fx.light(color), ticks); Vfx.sigil(l, m.floor(), new Vec3(0, 1, 0), Math.min(7, r * .35), Vfx.VOID, color, Fx.light(color), ticks, m); Fx.repeat(l, m, ticks / 2, 2, i -> { if (i % 3 == 0) Fx.ring(l, Fx.dust(color, 1.4f), m.position().add(0, .3, 0), r * (1 - (i % 15) / 15.0), i * .2); for (LivingEntity e : Fx.foes(l, m, m.position(), r)) if (e.distanceTo(m) > 2) Fx.shove(e, m.position(), -power, .02); }); };
	}
	static Act summon(String id, int n, int max) {
		return solo((m, l, t) -> { if (l.getEntitiesOfClass(PotzMob.class, m.getBoundingBox().inflate(40), e -> e.spec.id().equals(id) && e != m).size() >= max) return; Fx.sound(l, m.position(), SoundEvents.EVOKER_PREPARE_SUMMON, 1.5f, .8f);
			for (int i = 0; i < n; i++) { double a = m.getRandom().nextDouble() * 6.283, q = 3 + m.getRandom().nextDouble() * 4; Vec3 c = Fx.ground(l, m.position().add(Math.cos(a) * q, 2, Math.sin(a) * q)); Fx.later(l, 15, () -> { if (Fx.here(l, m)) if (spawn(l, m, id, c, t) != null) Vfx.pillar(l, c, .8, 5, 0xa050e0, 0xe8c8ff, 16); }); Vfx.sigil(l, c, 1.4, Vfx.ARCANE, 0xa050e0, 0xe8c8ff, 22); } });
	}
	/** Coloca un esbirro del lanzador, o null si no cabe. */
	static PotzMob spawn(ServerLevel l, PotzMob m, String id, Vec3 c, LivingEntity t) {
		PotzMob s = (PotzMob) Content.MOBS.get(id).create(l, EntitySpawnReason.MOB_SUMMONED); if (s == null) return null; s.snapTo(c.x, c.y, c.z, m.getRandom().nextFloat() * 360, 0); if (!l.noCollision(s)) return null;
		s.minion = true; l.addFreshEntity(s); s.setTarget(t); Fx.burst(l, ParticleTypes.POOF, c.add(0, 1, 0), 14, .4, .05); return s;
	}
	static Act heal(double r, double amount) { return solo((m, l, t) -> { for (PotzMob a : allies(m, r)) { a.heal((float) amount); Fx.burst(l, ParticleTypes.HAPPY_VILLAGER, a.getBoundingBox().getCenter(), 8, .5, 0); Vfx.aura(l, a, a.getBbWidth() * .7 + .2, a.getBbHeight(), 0x50ff80, 0xe0ffe8, 24); } }); }
	static Act rally(double r) { return solo((m, l, t) -> { Fx.sound(l, m.position(), SoundEvents.RAVAGER_ROAR, 1.5f, 1.1f); Vfx.shock(l, m.floor(), Math.min(12, r), 1.6, 0xff4030, 0xffd0a0, 18); for (PotzMob a : allies(m, r)) { Fx.effect(a, MobEffects.STRENGTH, 160, 0); a.setTarget(t); Vfx.aura(l, a, a.getBbWidth() * .7 + .2, a.getBbHeight(), 0xff4030, 0xffd0a0, 40); } }); }
	static List<PotzMob> allies(PotzMob m, double r) { return m.level().getEntitiesOfClass(PotzMob.class, m.getBoundingBox().inflate(r), a -> a.isAlive() && a instanceof Companion == m instanceof Companion && !(a.spec.boss() && a != m)); }
	static Act drain(double r, int pulses, int color, double k) {
		return (m, l, t) -> Fx.repeat(l, m, pulses, 8, i -> { for (LivingEntity e : Fx.foes(l, m, m.position(), r)) if (m.hasLineOfSight(e)) { if (i > 1) Vfx.beam(l, e.getBoundingBox().getCenter(), m.getBoundingBox().getCenter(), .16, color, Fx.light(color), 10); else Vfx.warn(l, e.getBoundingBox().getCenter(), m.getBoundingBox().getCenter(), .12, color, 8, m); if (i > 1 && Fx.hurt(m, e, 0, m.ruin(k))) m.heal((float) m.ruin(k) * 1.5f); } });
	}
	/** Se entierra (invulnerable) y emerge bajo el objetivo. */
	static Act burrow(int ticks, double r, int color, double k, Act hit) {
		return (m, l, t) -> { m.guard = ticks + 10; Fx.repeat(l, m, ticks / 3, 3, i -> { Vec3 c = m.position(); Fx.burst(l, ParticleTypes.DUST_PLUME, c, 6, .5, .02); if (i % 3 == 0) { Vfx.crack(l, c, 1.2 + m.getBbWidth() * .5, color, Fx.light(color), 18); Crater.rubble(l, c, .8); } if (Fx.here(l, t) && i * 3 < ticks - 16) { Vec3 g = Fx.ground(l, t.position()); m.teleportTo(g.x, g.y, g.z); } if (i * 3 >= ticks - 16 && i * 3 < ticks - 13) Fx.zone(l, m, m.position(), r, 14, color, m.dmg(k), m.ruin(k), on(m, l, hit)); }); };
	}
	/** Rejas de zonas que avanzan en línea hacia el objetivo. */
	static Act trail(int n, double r, int color, double k, int lines, Act hit) {
		return (m, l, t) -> { Vec3 o = m.position(), d = Fx.flat(t.position().subtract(o)); for (int s = 0; s < lines; s++) { Vec3 u = d.yRot((float) ((s - (lines - 1) / 2.0) * .5)); for (int i = 1; i <= n; i++) { Vec3 c = Fx.ground(l, o.add(u.scale(i * r * 1.7)).add(0, 1, 0)); Fx.later(l, i * 3, () -> { if (Fx.here(l, m)) Fx.zone(l, m, c, r, 14, color, m.dmg(k), m.ruin(k), on(m, l, hit)); }); } } };
	}
	/** Juicio: toda la arena estalla salvo unos pocos refugios marcados en verde. */
	static Act doom(double r, int safe, int delay, int color, double k) {
		return (m, l, t) -> {
			Vec3 c = m.arena(); double a0 = m.getRandom().nextDouble() * 6.283; Vec3[] s = new Vec3[safe]; for (int i = 0; i < safe; i++) { double a = a0 + Math.PI * 2 * i / safe, q = r * (.35 + m.getRandom().nextDouble() * .45); s[i] = Fx.ground(l, c.add(Math.cos(a) * q, 1, Math.sin(a) * q)); }
			Fx.sound(l, c, SoundEvents.WITHER_SPAWN, 1.5f, .6f); ParticleOptions good = Fx.dust(0x60ff80, 2f), bad = Fx.dust(color, 1.6f);
			for (int i = 0; i < delay; i += 6) { double f = (double) i / delay; Fx.later(l, i, () -> { if (!Fx.here(l, m)) return; if (f == 0) { Vfx.zone(l, c, r, color, delay, m); Vfx.sigil(l, m.floor(), new Vec3(0, 1, 0), 5, Vfx.SUN, color, Fx.light(color), delay, m); for (Vec3 q : s) { Vfx.dome(l, q, 3, 0x40ff70, 0xd0ffd8, delay * 2, null); Vfx.pillar(l, q, .35, 16, 0x40ff70, 0xd0ffd8, delay); } } for (Vec3 q : s) { Fx.ring(l, good, q, 3, f * 4); Fx.burst(l, ParticleTypes.HAPPY_VILLAGER, q.add(0, 2, 0), 5, .8, 0); } Fx.ring(l, bad, c, r * (1 - f), f * 6); Fx.ring(l, bad, c, r, 0); }); }
			Fx.later(l, delay, () -> { if (!Fx.here(l, m)) return; Vfx.shock(l, c, r + 4, 5, color, 0xffffff, 24); Vfx.shock(l, c, r * .6, 8, color, Fx.light(color), 18); Vfx.pillar(l, c, 4, 34, color, 0xffffff, 26); for (int i = 0; i < 7; i++) { double a = i * .8976; Vfx.blast(l, c.add(Math.cos(a) * r * .55, 1, Math.sin(a) * r * .55), 4, color, Fx.light(color)); } Vfx.shake(l, c, 4, r + 20); Fx.sound(l, c, SoundEvents.WARDEN_SONIC_BOOM, 3, .6f);
				out: for (LivingEntity e : Fx.foes(l, m, c, r + 6)) { for (Vec3 q : s) if (Math.hypot(e.getX() - q.x, e.getZ() - q.z) <= 3.3) continue out; Fx.hurt(m, e, m.dmg(k), m.ruin(k)); } });
		};
	}
	/** Detiene el tiempo a todos menos al jefe y siembra sentencias que caen al reanudarse. */
	static Act timeStop(double r, int ticks, int color, double k) {
		return (m, l, t) -> { Fx.sound(l, m.position(), SoundEvents.BEACON_DEACTIVATE, 2, .5f); Vfx.sigil(l, m.floor(), new Vec3(0, 1, 0), Math.min(11, r * .4), Vfx.CLOCK, color, Fx.light(color), ticks + 14, m); Vfx.shock(l, m.floor(), Math.min(24, r), 3, color, 0xffffff, 16); for (LivingEntity e : Fx.foes(l, m, m.position(), r)) { Fx.effect(e, MobEffects.SLOWNESS, ticks, 3); Fx.effect(e, MobEffects.MINING_FATIGUE, ticks, 2); Vec3 p = Fx.ground(l, e.position()); Fx.zone(l, m, p, 3.2, ticks + 14, color, m.dmg(k), m.ruin(k), null); Vfx.sigil(l, e.getBoundingBox().getCenter(), new Vec3(0, 1, 0), 1.3, Vfx.CLOCK, color, Fx.light(color), ticks, e); } };
	}
	/** Invierte la gravedad: todos suben y caen sobre zonas marcadas. */
	static Act flip(double r, int color, double k) {
		return (m, l, t) -> { for (LivingEntity e : Fx.foes(l, m, m.position(), r)) { Fx.effect(e, MobEffects.LEVITATION, 26, 9); Vec3 p = Fx.ground(l, e.position()); Vfx.tornado(l, p, Vec3.ZERO, 1.8, 8, color, Fx.light(color), 34); Fx.later(l, 30, () -> { if (Fx.here(l, e)) { Fx.effect(e, MobEffects.SLOW_FALLING, 40, 0); Fx.zone(l, m, p, 4, 34, color, m.dmg(k), m.ruin(k), null); } }); } };
	}
	static final Act GUARD_UP = (m, l, t) -> { m.guard = 50; Vfx.dome(l, m.position(), m.getBbWidth() * .8 + 1, 0x80b0ff, 0xf0f8ff, 50, m); Fx.sound(l, m.position(), SoundEvents.SHIELD_BLOCK.value(), 1, .6f); };
	/** Rayos reales (solo visuales) sobre zonas de aviso, encadenados entre jugadores. */
	static Act lightning(int n, double area, double r, int gap, double k) {
		return (m, l, t) -> Fx.repeat(l, m, n, gap, i -> { if (!Fx.here(l, t)) return; double a = m.getRandom().nextDouble() * 6.283, q = i % 2 == 0 ? 0 : m.getRandom().nextDouble() * area; Vec3 c = Fx.ground(l, t.position().add(Math.cos(a) * q, 1, Math.sin(a) * q)); Fx.zone(l, m, c, r, 20, 0x7fe0ff, m.dmg(k), m.ruin(k), null); Fx.later(l, 20, () -> { if (Fx.here(l, m)) bolt(l, c); }); });
	}
	static void bolt(ServerLevel l, Vec3 c) {
		var q = l.getRandom(); Vec3 top = c.add(q.nextGaussian() * 3, 24, q.nextGaussian() * 3); Vfx.bolt(l, top, c, .42, 0x80d8ff, 13); Vfx.bolt(l, top, c, .18, 0xd0f0ff, 9); Vfx.blast(l, c.add(0, .4, 0), 1.6, 0x80d8ff, 0xf0fbff); Vfx.crack(l, c, 1.8, 0x80d8ff, 0xffffff, 26);
		Fx.sound(l, c, SoundEvents.LIGHTNING_BOLT_THUNDER, 2.5f, .9f + q.nextFloat() * .3f); Fx.sound(l, c, SoundEvents.LIGHTNING_BOLT_IMPACT, 1.4f, .8f + q.nextFloat() * .3f);
	}
	static final Act CHAIN = (m, l, t) -> { LivingEntity from = t; for (LivingEntity e : Fx.foes(l, m, t.position(), 7)) if (e != t) { Fx.line(l, ParticleTypes.ELECTRIC_SPARK, from.getBoundingBox().getCenter(), e.getBoundingBox().getCenter(), .3); Fx.hurt(m, e, m.dmg(.5), m.ruin(.5)); from = e; } };
}
