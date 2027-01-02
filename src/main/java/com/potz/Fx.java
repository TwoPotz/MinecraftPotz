package com.potz;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Piezas comunes de combate: tareas diferidas, avisos en el suelo, daño y objetivos. */
public final class Fx {
	public static final ResourceKey<DamageType> RUIN = ResourceKey.create(Registries.DAMAGE_TYPE, Potz.id("ruin"));
	private static final List<Task> TASKS = new ArrayList<>();
	private static final List<Task> ADDED = new ArrayList<>();

	private static final class Task {
		final ServerLevel level; final Runnable run; final Strike by = Strike.now; final PotzMob who = Footing.who; int left;
		Task(ServerLevel level, int left, Runnable run) { this.level = level; this.left = left; this.run = run; }
	}

	private Fx() { }

	/** Ejecuta {@code run} dentro de {@code ticks}. No se guarda en disco: son efectos de combate. */
	/** Lentitud del gesto que se está preparando: estira esperas y avisos por igual, así el golpe cae cuando el cuerpo lo da. */
	static double tempo = 1;
	/** La espera más larga pedida desde que se puso a cero. */
	static int latest;
	static int slow(int ticks) { return tempo == 1 ? ticks : (int) Math.round(ticks * tempo); }
	public static void later(ServerLevel level, int ticks, Runnable run) {
		ticks = slow(ticks); latest = Math.max(latest, ticks);
		if (ticks <= 0) run.run(); else ADDED.add(new Task(level, ticks, run));
	}

	/** Llama a {@code step} con i = 0..times-1, una vez cada {@code every} ticks, mientras {@code owner} siga vivo. */
	public static void repeat(ServerLevel level, Entity owner, int times, int every, IntConsumer step) {
		for (int i = 0; i < times; i++) { int n = i; later(level, i * every, () -> { if (here(level, owner)) step.accept(n); }); }
	}

	static void tick() {
		TASKS.addAll(ADDED); ADDED.clear();
		TASKS.removeIf(t -> { if (--t.left > 0) return false; Footing.as(t.who, () -> Strike.with(t.by, t.run)); return true; });
	}

	static void clear() { TASKS.clear(); ADDED.clear(); }

	public static boolean alive(Entity e) { return e == null || e.isAlive() && !e.isRemoved(); }
	/** Vivo y todavía en esta dimensión: un conjuro no sigue a quien ya cruzó a otra. */
	public static boolean here(ServerLevel l, Entity e) { return e == null || alive(e) && e.level() == l; }

	// ---------------------------------------------------------------- objetivos y daño
	public static boolean hostileTo(LivingEntity owner, Entity e) {
		if (!(e instanceof LivingEntity t) || t == owner || !t.isAlive() || t.level() != owner.level() || t instanceof ArmorStand || t.isAlliedTo(owner)) return false;
		if (owner instanceof Player o) return Strike.may(o, t); if (Ward.shields(t, owner)) return false;
		if (t instanceof Townsfolk) return false; if (owner instanceof Companion c) return c.getTarget() == t || t instanceof net.minecraft.world.entity.monster.Enemy && !(t instanceof Companion);
		if (t instanceof Player p) return !p.isCreative() && !p.isSpectator() && !Revive.down(p);
		if (t instanceof Companion) return true;
		return t instanceof AbstractVillager || t instanceof IronGolem || t instanceof TamableAnimal p && p.isTame() || owner instanceof PotzMob m && m.getTarget() == t;
	}

	public static List<LivingEntity> foes(ServerLevel l, LivingEntity owner, Vec3 c, double r) {
		return l.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, r * 2, r * 2, r * 2), e -> hostileTo(owner, e) && e.distanceToSqr(c) <= (r + e.getBbWidth() / 2) * (r + e.getBbWidth() / 2));
	}

	/** Daño normal (la armadura cuenta) mas ruina (ignora la armadura; Protección sí la reduce). */
	public static boolean hurt(LivingEntity owner, LivingEntity t, double dmg, double ruin) {
		if (!(t.level() instanceof ServerLevel l) || !hostileTo(owner, t)) return false;
		if (Strike.now != null && owner == Strike.now.by) return Strike.now.hit(l, t, dmg + ruin);
		boolean hit = dmg > 0 && t.hurtServer(l, owner instanceof Player p ? l.damageSources().playerAttack(p) : l.damageSources().mobAttack(owner), (float) dmg);
		if (ruin > 0 && t.isAlive()) hit |= t.hurtServer(l, ruin(l, owner), (float) (SetBonus.has(t, "void") ? ruin * .65 : ruin));
		return hit;
	}

	public static DamageSource ruin(ServerLevel l, Entity owner) { return new DamageSource(l.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(RUIN), owner); }

	public static void effect(LivingEntity t, Holder<MobEffect> e, int ticks, int amp) {
		if (Footing.gentle(t)) { if (e == net.minecraft.world.effect.MobEffects.LEVITATION) { if (!Footing.lift(t)) return; ticks = Math.min(ticks, 15); amp = Math.min(amp, 1); } else if (e == net.minecraft.world.effect.MobEffects.SLOWNESS) amp = Math.min(amp, 2); } // una criatura corriente estorba, pero no clava en el sitio ni manda a las nubes
		t.addEffect(new MobEffectInstance(e, ticks, amp));
	}

	public static void launch(LivingEntity t, double x, double y, double z) {
		double k = 1 - Math.min(1, t.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE)) * .7;
		if (t instanceof PotzMob m && m.spec.boss()) return;
		Vec3 v = Footing.soften(t, new Vec3(x * k, y * k, z * k)); if (v.lengthSqr() < 1e-8) return; t.push(v.x, v.y, v.z); t.syncVelocity = true;
	}

	/** Empuja {@code t} alejándolo de {@code c} (o acercándolo, con fuerza negativa). */
	public static void shove(LivingEntity t, Vec3 c, double power, double up) { Vec3 d = flat(t.position().subtract(c)); launch(t, d.x * power, up, d.z * power); }

	public static Vec3 flat(Vec3 v) { Vec3 f = new Vec3(v.x, 0, v.z); return f.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : f.normalize(); }

	// ---------------------------------------------------------------- partículas y sonido
	public static ParticleOptions dust(int color, float size) { return new DustParticleOptions(color, size); }

	/** Partícula forzada, solo para quien está cerca: el juego la mandaría a 512 bloques. */
	public static void send(ServerLevel l, ParticleOptions p, double x, double y, double z, int n, double dx, double dy, double dz, double speed) {
		for (ServerPlayer q : l.players()) if (q.distanceToSqr(x, y, z) < 96 * 96) l.sendParticles(q, p, true, false, x, y, z, n, dx, dy, dz, speed);
	}
	/** Estallido. El polvo de color y las explosiones se dibujan con el motor de efectos; el resto son partículas del juego. */
	public static void burst(ServerLevel l, ParticleOptions p, Vec3 c, int n, double spread, double speed) {
		if (p instanceof DustParticleOptions d && n >= 4) { int k = tone(d); Vfx.puff(l, c, .35 + spread * 1.1 + d.getScale() * .12, Math.min(16, n), k, light(k), 11, Vfx.DOT); }
		else if (p == ParticleTypes.EXPLOSION || p == ParticleTypes.EXPLOSION_EMITTER) { boolean big = p == ParticleTypes.EXPLOSION_EMITTER; double r = (big ? 3.4 : 1.6) + spread * .6; int a = Strike.now != null ? Strike.now.a : 0xff7a28; Vfx.blast(l, c, r, a, light(a)); if (big) Vfx.shake(l, c, 1.6, 22); }
		else send(l, p, c.x, c.y, c.z, n, spread, spread, spread, speed);
	}
	private static int tone(DustParticleOptions d) { var v = d.getColor(); return (int) (v.x() * 255) << 16 | (int) (v.y() * 255) << 8 | (int) (v.z() * 255); }
	/** El mismo tono, casi blanco: para los núcleos. */
	static int light(int c) { return (255 + (c >> 16 & 255)) / 2 << 16 | (255 + (c >> 8 & 255)) / 2 << 8 | (255 + (c & 255)) / 2; }

	public static void ring(ServerLevel l, ParticleOptions p, Vec3 c, double r, double phase) {
		if (p instanceof DustParticleOptions d) { Vfx.ring(l, c.add(0, .1, 0), r, d.getScale(), tone(d), 9); return; }
		int n = (int) Math.clamp(r * 6, 10, 56);
		for (int i = 0; i < n; i++) { double a = Math.PI * 2 * i / n + phase; send(l, p, c.x + Math.cos(a) * r, c.y + .15, c.z + Math.sin(a) * r, 1, 0, 0, 0, 0); }
	}

	public static void line(ServerLevel l, ParticleOptions p, Vec3 a, Vec3 b, double step) {
		if (p instanceof DustParticleOptions d) { Vfx.line(l, a, b, .07 + d.getScale() * .07, tone(d), 9); return; }
		if (p == ParticleTypes.ELECTRIC_SPARK) { Vfx.bolt(l, a, b, .1, 0x90dcff, 9); return; }
		Vec3 d = b.subtract(a); int n = (int) Math.min(120, d.length() / step);
		for (int i = 0; i <= n; i++) { Vec3 q = a.add(d.scale((double) i / Math.max(1, n))); send(l, p, q.x, q.y, q.z, 1, 0, 0, 0, 0); }
	}

	public static void sound(ServerLevel l, Vec3 c, SoundEvent s, float vol, float pitch) { l.playSound(null, c.x, c.y, c.z, s, SoundSource.HOSTILE, vol, pitch); }

	// ---------------------------------------------------------------- zonas con aviso
	/** Círculo que avisa durante {@code delay} ticks y luego golpea a quien siga dentro. */
	public static void zone(ServerLevel l, LivingEntity owner, Vec3 c, double r, int delay, int color, double dmg, double ruin, Consumer<LivingEntity> extra) {
		if (delay > 0) Vfx.zone(l, c, r, color, delay, owner);
		later(l, delay, () -> {
			if (!here(l, owner)) return;
			int b = light(color); Vfx.shock(l, c, r, .7 + r * .22, color, b, 18); Vfx.puff(l, c.add(0, .7, 0), .7 + r * .45, (int) Math.min(18, 6 + r * 2), color, b, 13, Vfx.DOT);
			if (r >= 2.5) { Vfx.crack(l, c, r * .85, color, b, 30); Vfx.shake(l, c, Math.min(2.2, r * .3), 8 + r * 2); if (r >= 3.5) Crater.rubble(l, c, r * .7); }
			for (LivingEntity t : foes(l, owner, c.add(0, 1, 0), r + 1.2)) {
				double dx = t.getX() - c.x, dz = t.getZ() - c.z, rr = r + t.getBbWidth() / 2;
				if (dx * dx + dz * dz <= rr * rr && Math.abs(t.getY() - c.y) < 3.2 && hurt(owner, t, dmg, ruin) && extra != null) extra.accept(t);
			}
		});
	}

	/** Onda que se expande por el suelo: se esquiva saltando. */
	public static void wave(ServerLevel l, LivingEntity owner, Vec3 c, double max, double speed, int color, double dmg, double ruin, Consumer<LivingEntity> extra) {
		List<LivingEntity> done = new ArrayList<>(); int steps = (int) (max / speed); Vfx.wave(l, c, max, 1.1, color, Math.max(1, steps));
		repeat(l, owner, steps, 1, i -> {
			double r = i * speed;
			for (LivingEntity t : foes(l, owner, c, r + 1.5)) {
				double d = Math.hypot(t.getX() - c.x, t.getZ() - c.z);
				if (Math.abs(d - r) < speed + .5 && t.getY() - c.y < .7 && t.getY() - c.y > -2 && !done.contains(t)) { done.add(t); if (hurt(owner, t, dmg, ruin) && extra != null) extra.accept(t); }
			}
		});
	}

	/** Rayo recto: línea de aviso y descarga. */
	public static void beam(ServerLevel l, LivingEntity owner, Vec3 from, Vec3 to, double width, int delay, int color, double dmg, double ruin, Consumer<LivingEntity> extra) {
		Vec3 dir = to.subtract(from); double len = dir.length(); Vec3 u = dir.normalize();
		if (delay > 0) {
			Vfx.warn(l, from, to, Math.max(.16, width * .3), color, delay, owner);
			if (Math.abs(u.y) < .15) { Vec3 a = ground(l, from), b = ground(l, to); if (from.y - a.y < 2.6 && to.y - b.y < 2.6) Vfx.lane(l, a, b, width, color, delay, owner); } // rasante: también se marca en el suelo, con su ancho real
		}
		later(l, delay, () -> {
			if (!here(l, owner)) return;
			Vfx.beam(l, from, to, Math.max(.3, width * .55), color, light(color), 13); Vfx.shake(l, to, 1, 14); sound(l, from, net.minecraft.sounds.SoundEvents.WARDEN_SONIC_BOOM, 1.2f, 1.5f);
			for (LivingEntity t : foes(l, owner, from.add(u.scale(len / 2)), len / 2 + 2)) {
				Vec3 q = t.getBoundingBox().getCenter().subtract(from); double along = q.dot(u);
				if (along > -1 && along < len + 1 && q.subtract(u.scale(along)).length() < width + t.getBbWidth() / 2 && hurt(owner, t, dmg, ruin) && extra != null) extra.accept(t);
			}
		});
	}

	/** Suelo bajo un punto (como mucho 12 bloques). */
	public static Vec3 ground(ServerLevel l, Vec3 p) {
		var pos = net.minecraft.core.BlockPos.containing(p).mutable();
		for (int i = 0; i < 12 && l.getBlockState(pos.below()).getCollisionShape(l, pos.below()).isEmpty(); i++) pos.move(0, -1, 0);
		return new Vec3(p.x, pos.getY(), p.z);
	}
}
