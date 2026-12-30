package com.potz;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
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
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Piezas comunes de combate: tareas diferidas, avisos en el suelo, daño y objetivos. */
public final class Fx {
	public static final ResourceKey<DamageType> RUIN = ResourceKey.create(Registries.DAMAGE_TYPE, Potz.id("ruin"));
	private static final List<Task> TASKS = new ArrayList<>();
	private static final List<Task> ADDED = new ArrayList<>();

	private static final class Task {
		final ServerLevel level; final Runnable run; int left;
		Task(ServerLevel level, int left, Runnable run) { this.level = level; this.left = left; this.run = run; }
	}

	private Fx() { }

	/** Ejecuta {@code run} dentro de {@code ticks}. No se guarda en disco: son efectos de combate. */
	public static void later(ServerLevel level, int ticks, Runnable run) {
		if (ticks <= 0) run.run(); else ADDED.add(new Task(level, ticks, run));
	}

	/** Llama a {@code step} con i = 0..times-1, una vez cada {@code every} ticks, mientras {@code owner} siga vivo. */
	public static void repeat(ServerLevel level, Entity owner, int times, int every, IntConsumer step) {
		for (int i = 0; i < times; i++) { int n = i; later(level, i * every, () -> { if (here(level, owner)) step.accept(n); }); }
	}

	static void tick() {
		TASKS.addAll(ADDED); ADDED.clear();
		TASKS.removeIf(t -> { if (--t.left > 0) return false; t.run.run(); return true; });
	}

	static void clear() { TASKS.clear(); ADDED.clear(); }

	public static boolean alive(Entity e) { return e == null || e.isAlive() && !e.isRemoved(); }
	/** Vivo y todavía en esta dimensión: un conjuro no sigue a quien ya cruzó a otra. */
	public static boolean here(ServerLevel l, Entity e) { return e == null || alive(e) && e.level() == l; }

	// ---------------------------------------------------------------- objetivos y daño
	public static boolean hostileTo(LivingEntity owner, Entity e) {
		if (!(e instanceof LivingEntity t) || t == owner || !t.isAlive() || t.level() != owner.level() || t instanceof ArmorStand || t.isAlliedTo(owner)) return false;
		// el ganado, los caballos y demás inocentes no pagan los conjuros: solo monstruos, quien persiga a un jugador o el animal al que ya se atacó a mano
		if (owner instanceof Player o) return !(t instanceof Player) && !(t instanceof AbstractVillager) && !(t instanceof IronGolem) && !(t instanceof TamableAnimal p && p.isTame()) && (t instanceof Enemy || o.getLastHurtMob() == t || t instanceof Mob m && m.getTarget() instanceof Player);
		if (t instanceof Player p) return !p.isCreative() && !p.isSpectator();
		return t instanceof AbstractVillager || t instanceof IronGolem || t instanceof TamableAnimal p && p.isTame() || owner instanceof PotzMob m && m.getTarget() == t;
	}

	public static List<LivingEntity> foes(ServerLevel l, LivingEntity owner, Vec3 c, double r) {
		return l.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, r * 2, r * 2, r * 2), e -> hostileTo(owner, e) && e.distanceToSqr(c) <= (r + e.getBbWidth() / 2) * (r + e.getBbWidth() / 2));
	}

	/** Daño normal (la armadura cuenta) mas ruina (ignora la armadura; Protección sí la reduce). */
	public static boolean hurt(LivingEntity owner, LivingEntity t, double dmg, double ruin) {
		if (!(t.level() instanceof ServerLevel l) || !hostileTo(owner, t)) return false;
		boolean hit = dmg > 0 && t.hurtServer(l, owner instanceof Player p ? l.damageSources().playerAttack(p) : l.damageSources().mobAttack(owner), (float) dmg);
		if (ruin > 0 && t.isAlive()) hit |= t.hurtServer(l, ruin(l, owner), (float) (SetBonus.has(t, "void") ? ruin * .65 : ruin));
		return hit;
	}

	public static DamageSource ruin(ServerLevel l, Entity owner) { return new DamageSource(l.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(RUIN), owner); }

	public static void effect(LivingEntity t, Holder<MobEffect> e, int ticks, int amp) { t.addEffect(new MobEffectInstance(e, ticks, amp)); }

	public static void launch(LivingEntity t, double x, double y, double z) {
		double k = 1 - Math.min(1, t.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE)) * .7;
		if (t instanceof PotzMob m && m.spec.boss()) return;
		t.push(x * k, y * k, z * k); t.syncVelocity = true;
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
	public static void burst(ServerLevel l, ParticleOptions p, Vec3 c, int n, double spread, double speed) { send(l, p, c.x, c.y, c.z, n, spread, spread, spread, speed); }

	public static void ring(ServerLevel l, ParticleOptions p, Vec3 c, double r, double phase) {
		int n = (int) Math.clamp(r * 6, 10, 56);
		for (int i = 0; i < n; i++) { double a = Math.PI * 2 * i / n + phase; send(l, p, c.x + Math.cos(a) * r, c.y + .15, c.z + Math.sin(a) * r, 1, 0, 0, 0, 0); }
	}

	public static void line(ServerLevel l, ParticleOptions p, Vec3 a, Vec3 b, double step) {
		Vec3 d = b.subtract(a); int n = (int) Math.min(120, d.length() / step);
		for (int i = 0; i <= n; i++) { Vec3 q = a.add(d.scale((double) i / Math.max(1, n))); send(l, p, q.x, q.y, q.z, 1, 0, 0, 0, 0); }
	}

	public static void sound(ServerLevel l, Vec3 c, SoundEvent s, float vol, float pitch) { l.playSound(null, c.x, c.y, c.z, s, SoundSource.HOSTILE, vol, pitch); }

	// ---------------------------------------------------------------- zonas con aviso
	/** Círculo que avisa durante {@code delay} ticks y luego golpea a quien siga dentro. */
	public static void zone(ServerLevel l, LivingEntity owner, Vec3 c, double r, int delay, int color, double dmg, double ruin, Consumer<LivingEntity> extra) {
		ParticleOptions edge = dust(color, 1.5f), core = dust(color, 1f);
		for (int t = 0; t < delay; t += 5) { double k = (double) t / delay; later(l, t, () -> { if (!here(l, owner)) return; ring(l, edge, c, r, k * 2); if (r > 1.5) ring(l, core, c, r * k, -k * 3); }); }
		later(l, delay, () -> {
			if (!here(l, owner)) return;
			for (double q = .5; q <= r; q += 1.5) ring(l, edge, c.add(0, .4, 0), q, q);
			burst(l, edge, c.add(0, .8, 0), (int) (12 * r), r / 2.5, .1);
			for (LivingEntity t : foes(l, owner, c.add(0, 1, 0), r + 1.2)) {
				double dx = t.getX() - c.x, dz = t.getZ() - c.z, rr = r + t.getBbWidth() / 2;
				if (dx * dx + dz * dz <= rr * rr && Math.abs(t.getY() - c.y) < 3.2 && hurt(owner, t, dmg, ruin) && extra != null) extra.accept(t);
			}
		});
	}

	/** Onda que se expande por el suelo: se esquiva saltando. */
	public static void wave(ServerLevel l, LivingEntity owner, Vec3 c, double max, double speed, int color, double dmg, double ruin, Consumer<LivingEntity> extra) {
		List<LivingEntity> done = new ArrayList<>(); ParticleOptions p = dust(color, 2f); int steps = (int) (max / speed);
		repeat(l, owner, steps, 1, i -> {
			double r = i * speed; if (i % 2 == 0) { ring(l, p, c, r, i * .1); ring(l, p, c.add(0, .5, 0), r, i * .1 + .05); }
			for (LivingEntity t : foes(l, owner, c, r + 1.5)) {
				double d = Math.hypot(t.getX() - c.x, t.getZ() - c.z);
				if (Math.abs(d - r) < speed + .5 && t.getY() - c.y < .7 && t.getY() - c.y > -2 && !done.contains(t)) { done.add(t); if (hurt(owner, t, dmg, ruin) && extra != null) extra.accept(t); }
			}
		});
	}

	/** Rayo recto: línea de aviso y descarga. */
	public static void beam(ServerLevel l, LivingEntity owner, Vec3 from, Vec3 to, double width, int delay, int color, double dmg, double ruin, Consumer<LivingEntity> extra) {
		ParticleOptions thin = dust(color, .7f), fat = dust(color, 2.4f); Vec3 dir = to.subtract(from); double len = dir.length(); Vec3 u = dir.normalize();
		for (int t = 0; t < delay; t += 4) later(l, t, () -> { if (here(l, owner)) line(l, thin, from, to, .8); });
		later(l, delay, () -> {
			if (!here(l, owner)) return;
			line(l, fat, from, to, .45); sound(l, from, net.minecraft.sounds.SoundEvents.WARDEN_SONIC_BOOM, 1.2f, 1.5f);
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
