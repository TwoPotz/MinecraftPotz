package com.potz;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;

/**
 * La magia de las 99 armas: un conjuro por arma. {@code k} es lo que pega el arma, {@code a} su color y {@code b} el del núcleo.
 * El primer golpe a cada objetivo nunca baja de {@code k} (lo garantiza {@link Strike}); los multiplicadores menores que uno son repeticiones.
 */
final class Arcana {
	interface Spell { void cast(ServerLevel l, Player p, double k, int a, int b); }
	record Look(int a, int b, int sigil, int pose, Spell spell) { }
	static final Map<String, Look> ALL = new HashMap<>();
	/** Hasta cuándo refleja golpes cada jugador (Hoja del Reflejo). */
	static final Map<Player, Integer> MIRROR = new WeakHashMap<>();
	/** Últimos segundos de cada portador de la Aguja del Reloj: posición y vida. */
	private static final Map<Player, java.util.ArrayDeque<Object[]>> PAST = new WeakHashMap<>();
	private static final int DOT = Vfx.DOT, FIRE = Vfx.FIRE, SHARD = Vfx.SHARD, PETAL = Vfx.PETAL;

	/** Contragolpe pendiente (Hoja Égida) y golpes absorbidos (Gong Resonante) de cada jugador. */
	private static final Map<Player, Riposte> RIPOSTE = new WeakHashMap<>(); private static final Map<Player, float[]> GONG = new WeakHashMap<>();
	private record Riposte(int until, Strike by, Consumer<LivingEntity> then) { }
	/** Amparo de las armas de guardia: hasta cuándo y qué parte del daño pasa. Vale para todo, también para la ruina. */
	private static final Map<Player, float[]> WARD = new WeakHashMap<>(); private static boolean warding;
	private static void ward(Player p, int ticks, double pass) { float[] w = WARD.get(p); if (w == null || w[0] < p.tickCount || pass <= w[1]) WARD.put(p, new float[] {p.tickCount + ticks, (float) pass}); }
	/** Matajefes y cuánto multiplican el daño a un jefe. */
	private static final Map<String, Double> SLAYERS = Map.ofEntries(Map.entry("sentinel_pike", 1.6), Map.entry("shackle_chains", 1.6), Map.entry("hunter_kris", 1.6), Map.entry("tide_standard", 1.6), Map.entry("flaw_arbalest", 1.6), Map.entry("reaper_moon", 1.6),
		Map.entry("posture_maul", 2.0), Map.entry("aegis_blade", 2.0), Map.entry("bastion_rod", 2.0), Map.entry("hourglass_orb", 2.0), Map.entry("solar_flail", 2.0), Map.entry("resonant_gong", 2.0));
	/** Multiplicador contra jefes del arma que da este golpe: la del conjuro en marcha o, si no lo hay, la de la mano. */
	static double slayer(net.minecraft.world.damagesource.DamageSource s) {
		if (!(s.getEntity() instanceof Player p)) return 1; ItemStack arm = Strike.now != null && Strike.now.by == p ? Strike.now.arm : p.getMainHandItem();
		return SLAYERS.getOrDefault(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(arm.getItem()).getPath(), 1.0);
	}

	private Arcana() { }
	private static java.lang.reflect.Method poise; private static boolean sought;
	/** Daña la postura de un jefe; no hace nada con lo demás. */
	static void poise(ServerLevel l, LivingEntity t, double amount) {
		if (!(t instanceof PotzBoss)) return; if (!sought) { sought = true; try { poise = PotzBoss.class.getMethod("poise", ServerLevel.class, double.class); } catch (NoSuchMethodException e) { poise = null; } }
		if (poise != null) try { poise.invoke(t, l, amount); } catch (ReflectiveOperationException e) { poise = null; }
	}
	/** Al repetir un golpe el juego vuelve a aplicarle la dificultad: esto la descuenta antes. */
	private static float unscaled(ServerLevel l, net.minecraft.world.damagesource.DamageSource src, float x) { return !src.scalesWithDifficulty() ? x : switch (l.getDifficulty()) { case EASY -> x > 2 ? (x - 1) * 2 : x; case HARD -> x / 1.5f; default -> x; }; }
	/** Un golpe recibido mientras el arma está en guardia: la égida lo devuelve; el gong lo amortigua y lo guarda. */
	private static boolean guard(LivingEntity e, net.minecraft.world.damagesource.DamageSource src, float dmg) {
		if (warding || !(e instanceof Player p) || !(p.level() instanceof ServerLevel l) || src.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
		if (src.getEntity() instanceof LivingEntity foe && foe != p) {
			float[] g = GONG.get(p); if (g != null && g[1] >= p.tickCount) { g[0] += dmg; Vfx.shock(l, p.position(), 2.4, 1, 0x40ffff, 0xffffff, 9); snd(l, chest(p), SoundEvents.AMETHYST_BLOCK_RESONATE, 1, .6); }
			// la ruina llega como segundo golpe del mismo ataque: tras el contragolpe nada pasa durante un segundo
			Riposte r = RIPOSTE.get(p); if (r != null && r.until >= p.tickCount) { RIPOSTE.remove(p); ward(p, 20, 0); Fx.later(l, 1, () -> { if (Fx.here(l, p) && foe.isAlive()) Strike.with(r.by, () -> r.then.accept(foe)); }); return false; }
		}
		float[] w = WARD.get(p); if (w == null || w[0] < p.tickCount) return true; if (w[1] > 0) { warding = true; try { p.hurtServer(l, src, unscaled(l, src, dmg * w[1])); } finally { warding = false; } } return false;
	}
	private static void put(String id, int a, int b, int sigil, int pose, Spell s) { ALL.put(id, new Look(a, b, sigil, pose, s)); }

	/** Lanza el conjuro de un arma: postura, sello y efecto. */
	static void cast(ServerLevel l, Player p, ItemStack arm, String id) {
		Look w = ALL.get(id); if (w == null) return; Strike s = new Strike(l, p, arm, w.a, w.b);
		Strike.with(s, () -> {
			Vfx.pose(l, p, w.pose, w.pose == Vfx.P_LIFT ? 28 : w.pose == Vfx.P_SLAM ? 20 : 15); Vec3 d = p.getLookAngle();
			if (w.pose == Vfx.P_CAST || w.pose == Vfx.P_BOW || w.pose == Vfx.P_THRUST) Vfx.sigil(l, eye(p).add(d.scale(2.6)).add(0, -.25, 0), d, .85, w.sigil, w.a, w.b, 13, null); else Vfx.sigil(l, Fx.ground(l, p.position().add(0, .3, 0)), 2.3, w.sigil, w.a, w.b, 26);
			w.spell.cast(l, p, s.dmg, w.a, w.b);
		});
	}
	/** El conjuro de otra arma, con el daño y los colores de aquella. */
	private static void borrow(ServerLevel l, Player p, String id, double k) { Look w = ALL.get(id); Vfx.sigil(l, eye(p).add(p.getLookAngle().scale(2.6)), p.getLookAngle(), 1, w.sigil, w.a, w.b, 18, null); w.spell.cast(l, p, k, w.a, w.b); }

	// ---------------------------------------------------------------- piezas
	static void hit(Player p, LivingEntity t, double dmg) { Fx.hurt(p, t, dmg, 0); }
	private static Vec3 eye(Player p) { return p.getEyePosition(); }
	private static Vec3 chest(Player p) { return p.position().add(0, 1.15, 0); }
	private static Vec3 flat(Player p) { return Fx.flat(p.getLookAngle()); }
	private static Vec3 mid(LivingEntity t) { return t.getBoundingBox().getCenter(); }
	private static Item arm(Player p) { return Strike.now != null ? Strike.now.arm.getItem() : p.getMainHandItem().getItem(); }
	private static void at(ServerLevel l, Player p, int t, Runnable r) { Fx.later(l, t, () -> { if (Fx.here(l, p)) r.run(); }); }
	private static List<LivingEntity> cone(ServerLevel l, Player p, double r, double w) { Vec3 d = p.getLookAngle(); return Fx.foes(l, p, eye(p), r).stream().filter(t -> mid(t).subtract(eye(p)).normalize().dot(d) > w || t.distanceTo(p) < 1.5).sorted(Strike.order(p, p.position())).toList(); }
	static Vec3 aim(ServerLevel l, Player p, double r) {
		if (Strike.now != null && Strike.now.aimed != null && Strike.now.aimed.isAlive() && Strike.now.aimed.distanceTo(p) <= r) return Strike.now.aimed.position();
		LivingEntity best = cone(l, p, r, .97).stream().filter(t -> Strike.wants(p, t) && p.hasLineOfSight(t)).findFirst().orElse(null); if (best != null) return best.position(); Vec3 a = eye(p);
		return Fx.ground(l, l.clip(new ClipContext(a, a.add(p.getLookAngle().scale(r)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation().subtract(p.getLookAngle().scale(.3)));
	}
	private static void shoot(ServerLevel l, Player p, Bolt.Kind kind, int n, double spread, double speed, double dmg) { Vec3 m = eye(p).add(p.getLookAngle().scale(1.4)).add(0, -.2, 0); Vfx.puff(l, m, 1, 9, kind.color, 0xffffff, 8, DOT); for (int i = 0; i < n; i++) { Vec3 d = p.getLookAngle().yRot((float) ((i - (n - 1) / 2.0) * spread)); Bolt.fire(l, p, kind, eye(p).add(d.scale(.7)).add(0, -.15, 0), d, speed, dmg, 0); } }
	private static void snd(ServerLevel l, Vec3 c, SoundEvent s, double v, double q) { Fx.sound(l, c, s, (float) v, (float) q); }
	private static void strike(ServerLevel l, Player p, Vec3 c, double r, double dmg, Consumer<LivingEntity> also) { for (LivingEntity t : Fx.foes(l, p, c.add(0, .8, 0), r)) { hit(p, t, dmg); if (also != null) also.accept(t); } }
	/** Golpe en área inmediato, sin romper nada. */
	private static void area(ServerLevel l, Player p, Vec3 c, double r, double dmg, int a, int b, Consumer<LivingEntity> also) { Vfx.shock(l, c, r, .8 + r * .22, a, b, 13); Vfx.puff(l, c.add(0, .9, 0), .6 + r * .4, (int) (7 + r * 2), a, b, 14, DOT); strike(l, p, c, r, dmg, also); }
	/** Impacto pesado: estallido, grieta, cascotes, temblor y boquete en el terreno. */
	private static void boom(ServerLevel l, Player p, Vec3 c, double r, double dmg, double hole, int a, int b, Consumer<LivingEntity> also) {
		Vfx.blast(l, c.add(0, .4, 0), r * .62, a, b); Vfx.shock(l, c, r * 1.15, 1 + r * .25, a, b, 15); Vfx.crack(l, c, r * .95, a, b, 50); Vfx.shake(l, c, Math.min(4.5, .8 + r * .45), 12 + r * 3); Crater.open(l, p, c, hole);
		snd(l, c, SoundEvents.GENERIC_EXPLODE.value(), 1 + r * .2, 1.1 - r * .06); strike(l, p, c, r, dmg, also);
	}
	/** Rayo recto inmediato; atraviesa cuerpos. */
	private static void ray(ServerLevel l, Player p, Vec3 o, Vec3 d, double len, double w, double dmg, int a, int b, int life, Consumer<LivingEntity> also) {
		Vfx.beam(l, o.add(d.scale(.9)), o.add(d.scale(len)), w * .42, a, b, life);
		for (LivingEntity t : Fx.foes(l, p, o.add(d.scale(len / 2)), len / 2 + 2)) { Vec3 q = mid(t).subtract(o); double v = q.dot(d); if (v > -.5 && v < len + 1 && q.subtract(d.scale(v)).length() < w + t.getBbWidth() / 2 + t.getBbHeight() * .2) { hit(p, t, dmg); if (also != null) also.accept(t); } }
	}
	private static double solid(ServerLevel l, Player p, double r) { Vec3 a = eye(p); return Math.max(2, l.clip(new ClipContext(a, a.add(p.getLookAngle().scale(r)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation().distanceTo(a)); }
	/** Tajo en abanico a la altura del pecho. */
	private static void cut(ServerLevel l, Player p, double r, double roll, double spread, int a, int b, int life) { Vfx.slash(l, eye(p).add(0, -.35, 0), p.getLookAngle(), r, roll, spread, a, b, life); }
	/** Mazazo de un arma espectral gigante: cae a los 8 ticks y devuelve el punto de impacto. */
	private static void smash(ServerLevel l, Player p, double size, int a, int b, Consumer<Vec3> then) {
		Vec3 o = p.position().add(0, .9, 0), d = flat(p); Vfx.ghost(l, o.add(d.scale(.4)), d, size, 0, Vfx.SLAM, arm(p), a, b, 22, null, 1); snd(l, o, SoundEvents.TRIDENT_THROW.value(), 1.6, .5); Vfx.charge(l, o.add(0, 2.4, 0), .8, a, b, 7, null);
		at(l, p, 8, () -> { Vec3 c = Fx.ground(l, o.add(d.scale(size * .82)).add(0, .6, 0)); snd(l, c, SoundEvents.MACE_SMASH_GROUND_HEAVY, 2, .7); then.accept(c); });
	}
	/** Carga hacia delante golpeando una vez a cada enemigo. */
	private static void charge(ServerLevel l, Player p, double power, int ticks, double dmg, int a, int b, Consumer<LivingEntity> also) {
		Vec3 d = flat(p); Set<LivingEntity> done = new HashSet<>(); Vfx.aura(l, p, 1, 2.1, a, b, ticks + 6);
		Fx.repeat(l, p, ticks, 1, i -> {
			if (i % 2 == 0) { p.setDeltaMovement(d.x * power, Math.max(-.2, p.getDeltaMovement().y), d.z * power); p.syncVelocity = true; } p.resetFallDistance(); Vec3 c = p.position().add(d.scale(.8)).add(0, 1, 0);
			if (i % 3 == 0) { Vfx.crescent(l, c, d.scale(2.2), 1.9, i % 2 == 0 ? .5 : -.5, a, b, 9); Vfx.shock(l, p.position(), 1.8, .8, a, b, 9); }
			for (LivingEntity t : Fx.foes(l, p, p.position().add(d).add(0, 1, 0), 2.3)) if (done.add(t)) { hit(p, t, dmg); Vfx.blast(l, mid(t), 1.5, a, b); Vfx.shake(l, mid(t), 1.2, 10); Fx.shove(t, p.position(), 1, .5); if (also != null) also.accept(t); }
		});
	}
	/** Detiene a un enemigo: los jefes resisten casi todo. */
	static void stun(LivingEntity t, int ticks) { if (t instanceof PotzMob m) m.stun(ticks); else { Fx.effect(t, MobEffects.SLOWNESS, ticks, 9); Fx.effect(t, MobEffects.WEAKNESS, ticks, 9); } }
	private static void drag(LivingEntity t, Vec3 c, double f) { Vec3 d = c.subtract(t.position()); if (d.length() > 1) { d = d.normalize().scale(f); Fx.launch(t, d.x, d.y * .5 + .03, d.z); } }
	private static void remember(ServerPlayer p) { var q = PAST.computeIfAbsent(p, x -> new java.util.ArrayDeque<>()); if (p.getMainHandItem().is(Content.item("clock_hand"))) q.addLast(new Object[] {p.level(), p.position(), p.getHealth()}); else q.clear(); while (q.size() > 5) q.removeFirst(); }
	private static double rnd(Player p) { return p.getRandom().nextDouble(); }
	/** Punto del suelo a distancia {@code r} en el ángulo {@code g}. */
	private static Vec3 spot(ServerLevel l, Vec3 c, double g, double r) { return Fx.ground(l, c.add(Math.cos(g) * r, 1.5, Math.sin(g) * r)); }

	// ---------------------------------------------------------------- conjuros
	static void register() {
		Quests.onPlayerSecond(Arcana::remember);
		// quien renace conserva su número de entidad: sin esto heredaría el espejo y el pasado del cuerpo anterior
		ServerPlayerEvents.AFTER_RESPAWN.register((old, now, alive) -> { MIRROR.remove(now); PAST.remove(now); RIPOSTE.remove(now); GONG.remove(now); WARD.remove(now); }); ServerLifecycleEvents.SERVER_STOPPED.register(s -> { MIRROR.clear(); PAST.clear(); RIPOSTE.clear(); GONG.clear(); WARD.clear(); });
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE.register(Arcana::guard);

		// ------------------------------------------------ las catorce primeras
		put("bone_sword", 0xd8ffa0, 0xffffff, Vfx.BONE, Vfx.P_SWEEP, (l, p, k, a, b) -> {
			snd(l, eye(p), SoundEvents.PLAYER_ATTACK_SWEEP, 1.4, .7); cut(l, p, 4.6, .25, 2.5, a, b, 13); at(l, p, 3, () -> cut(l, p, 5, -.4, 2.4, 0xb6ff4a, b, 12)); Vfx.crescent(l, chest(p), p.getLookAngle().scale(5), 2.2, .1, a, b, 9);
			for (LivingEntity t : cone(l, p, 5.4, .45)) { hit(p, t, k * 1.2); p.heal(2); Vfx.line(l, mid(t), chest(p), .16, 0xb6ff4a, 12); }
		});
		put("weaver_dagger", 0xff3060, 0xffc0d0, Vfx.WEB, Vfx.P_THRUST, (l, p, k, a, b) -> {
			Vfx.aura(l, p, .8, 1.8, a, b, 14); snd(l, eye(p), SoundEvents.SPIDER_AMBIENT, 1, 1.6); Set<LivingEntity> done = new HashSet<>();
			Fx.repeat(l, p, 13, 1, i -> { if (i % 3 == 1) cut(l, p, 2.4, i * 1.3, 2.4, a, b, 9); for (LivingEntity t : Fx.foes(l, p, p.position().add(0, 1, 0), 2.6)) if (done.add(t)) { hit(p, t, k * 1.3); Vfx.slash(l, mid(t), p.getLookAngle(), 1.8, .8, 3, a, b, 11); Vfx.slash(l, mid(t), p.getLookAngle(), 1.8, -.8, 3, a, b, 13); Fx.effect(t, MobEffects.POISON, 120, 2); Fx.effect(t, MobEffects.SLOWNESS, 60, 2); } });
			LivingEntity mark = Strike.now.aimed; at(l, p, 5, () -> { if (mark != null && mark.isAlive() && mark.distanceTo(p) < 6 && done.add(mark)) { hit(p, mark, k * 1.3); Vfx.slash(l, mid(mark), p.getLookAngle(), 1.8, .8, 3, a, b, 11); Fx.effect(mark, MobEffects.POISON, 120, 2); } });
		});
		put("reaver_scythe", 0xff5040, 0xffd8c0, Vfx.BLOOD, Vfx.P_SPIN, (l, p, k, a, b) -> { Vfx.ghost(l, p.position().add(0, 1, 0), flat(p), 3.4, .5, Vfx.SPIN, arm(p), a, b, 22, p, 1); Fx.repeat(l, p, 3, 6, i -> { Vec3 c = p.position().add(0, .9, 0); Vfx.shock(l, p.position(), 4, .6, a, b, 9); snd(l, c, SoundEvents.PLAYER_ATTACK_SWEEP, 1.3, .7 + i * .2); for (LivingEntity t : Fx.foes(l, p, c, 4.3)) hit(p, t, k * .6); }); });
		put("frost_sword", 0x8fe4ff, 0xffffff, Vfx.SNOW, Vfx.P_SWEEP, (l, p, k, a, b) -> {
			Vec3 o = p.position(), d = flat(p); snd(l, o, SoundEvents.GLASS_BREAK, 1.2, .6); cut(l, p, 4, 0, 2.6, a, b, 12);
			for (int i = 1; i <= 9; i++) { Vec3 c = Fx.ground(l, o.add(d.scale(i * 1.7)).add(0, 1, 0)); int n = i; at(l, p, i * 2, () -> { Vfx.spikes(l, c, d, 1.1 + n * .1, 1.9 + n * .16, 8, a, b, 34); Vfx.puff(l, c.add(0, .7, 0), 1.3, 8, a, b, 12, SHARD); if (n % 3 == 1) { snd(l, c, SoundEvents.GLASS_BREAK, 1, .7 + n * .05); Vfx.shake(l, c, .7, 10); } for (LivingEntity t : Fx.foes(l, p, c.add(0, .8, 0), 2.2)) { hit(p, t, k); t.setTicksFrozen(300); Fx.effect(t, MobEffects.SLOWNESS, 80, 4); } }); }
		});
		put("frost_staff", 0xa8ecff, 0xffffff, Vfx.SNOW, Vfx.P_CAST, (l, p, k, a, b) -> { shoot(l, p, Bolt.Kind.ICE, 5, .1, 1.7, k * .75); snd(l, eye(p), SoundEvents.SNOWBALL_THROW, 1, .5); snd(l, eye(p), SoundEvents.GLASS_BREAK, .8, 1.5); });
		put("storm_spear", 0x7fe0ff, 0xffffff, Vfx.STORM, Vfx.P_LIFT, (l, p, k, a, b) -> {
			Vec3 c = aim(l, p, 30); Vfx.sigil(l, c.add(0, 13, 0), new Vec3(0, -1, 0), 4.2, Vfx.STORM, a, b, 26, null); Vfx.zone(l, c, 4, a, 9, p); Vfx.bolt(l, eye(p).add(0, .8, 0), c.add(0, 13, 0), .1, a, 9); Vfx.ghost(l, c, flat(p), 4.5, 0, Vfx.DROP, arm(p), a, b, 24, null, 1);
			at(l, p, 9, () -> { Powers.bolt(l, c); for (int i = 0; i < 3; i++) Vfx.bolt(l, c.add(rnd(p) * 3 - 1.5, 13, rnd(p) * 3 - 1.5), c, .26, a, 11); Vfx.pillar(l, c, 1.1, 13, a, b, 14); boom(l, p, c, 4.4, k * 1.4, 2.2, a, b, null); });
		});
		put("storm_hammer", 0x9be8ff, 0xffffff, Vfx.STORM, Vfx.P_SLAM, (l, p, k, a, b) -> smash(l, p, 5, a, b, c -> {
			boom(l, p, c, 6.5, k * 1.3, 3.2, a, b, t -> Fx.launch(t, 0, .9, 0)); snd(l, c, SoundEvents.TRIDENT_THUNDER.value(), 1.5, .9); for (int i = 0; i < 7; i++) { double g = i * .9 + rnd(p); Vec3 q = spot(l, c, g, 5.5); int n = i; at(l, p, i / 2, () -> Vfx.bolt(l, c.add(0, .5, 0), q, .13, n % 2 == 0 ? a : b, 10)); } at(l, p, 5, () -> Vfx.shock(l, c, 8.5, 1.6, a, b, 14));
		}));
		put("pharaoh_staff", 0xe8c060, 0xfff0c0, Vfx.EYE, Vfx.P_LIFT, (l, p, k, a, b) -> {
			Vec3 o = p.position(); snd(l, o, SoundEvents.SAND_BREAK, 2, .5); snd(l, o, SoundEvents.HUSK_AMBIENT, 1.5, .5); Vfx.sigil(l, o, 9.5, Vfx.SUN, a, b, 40); Vfx.shock(l, o, 10, 2.4, a, b, 16);
			for (LivingEntity t : Fx.foes(l, p, o, 10)) { Vfx.tornado(l, t.position(), Vec3.ZERO, .7 + t.getBbWidth() * .7, t.getBbHeight() + 1.6, a, b, 50); Vfx.sigil(l, t.position(), 1.3, Vfx.EYE, a, b, 50); hit(p, t, k * .7); Fx.effect(t, MobEffects.BLINDNESS, 120, 0); Fx.effect(t, MobEffects.SLOWNESS, 100, 4); Fx.effect(t, MobEffects.WEAKNESS, 120, 1); }
		});
		put("infernal_greatsword", 0xff6a1c, 0xffe08a, Vfx.SUN, Vfx.P_SLAM, (l, p, k, a, b) -> smash(l, p, 4.6, a, b, h -> {
			Vec3 o = p.position(), d = flat(p); snd(l, h, SoundEvents.BLAZE_SHOOT, 1.8, .5); Vfx.shake(l, h, 2.2, 18); Vfx.crack(l, h, 3.4, a, b, 50); Crater.open(l, p, h, 2);
			for (int s = -1; s <= 1; s++) { Vec3 u = d.yRot(s * .35f); Vfx.wall(l, o.add(u.scale(1.5)), u.scale(11), 1.5, 2.8, a, b, 17, Vfx.WISPS); for (int i = 1; i <= 7; i++) { Vec3 c = Fx.ground(l, o.add(u.scale(i * 1.8)).add(0, 1, 0)); int n = i, side = s; at(l, p, i * 2, () -> { if (n % 2 == 1 || side == 0) Vfx.blast(l, c.add(0, .5, 0), 1.5, a, b); if (n % 3 == 0) Vfx.crack(l, c, 1.8, a, b, 60); Fx.burst(l, ParticleTypes.LAVA, c, 2, .4, 0); for (LivingEntity t : Fx.foes(l, p, c.add(0, .8, 0), 2)) { hit(p, t, k * .8); t.igniteForSeconds(8); } }); } }
		}));
		put("soul_scythe", 0x40f0e0, 0xe8fffc, Vfx.BONE, Vfx.P_SPIN, (l, p, k, a, b) -> {
			snd(l, eye(p), SoundEvents.SOUL_ESCAPE.value(), 2, .6); Vfx.ghost(l, p.position().add(0, 1.1, 0), flat(p), 5.4, .45, Vfx.SPIN, arm(p), a, b, 20, p, 2); Vfx.shock(l, p.position(), 7.5, 1.4, a, b, 14);
			for (LivingEntity t : Fx.foes(l, p, chest(p), 7)) { hit(p, t, k); p.heal(3); at(l, p, 3, () -> { Vfx.beam(l, mid(t), chest(p), .12, a, b, 12); Fx.burst(l, ParticleTypes.SOUL, mid(t), 6, .4, .04); }); } at(l, p, 8, () -> Vfx.aura(l, p, 1, 2.2, a, b, 24));
		});
		put("ember_staff", 0xff7a18, 0xffe6a0, Vfx.SUN, Vfx.P_LIFT, (l, p, k, a, b) -> {
			Vec3 c = aim(l, p, 32), s = c.add(9 - rnd(p) * 4, 27, 6 - rnd(p) * 12); Vfx.zone(l, c, 5, a, 16, p); Vfx.sigil(l, s, c.subtract(s).normalize(), 5, Vfx.SUN, a, b, 20, null); Vfx.meteor(l, s, c, 1.9, a, b, 16, 0); snd(l, c, SoundEvents.BLAZE_SHOOT, 3, .4);
			at(l, p, 16, () -> { boom(l, p, c, 5.6, k * 1.5, 4, a, b, t -> t.igniteForSeconds(8)); Vfx.pillar(l, c, 1.7, 10, a, b, 18); Fx.burst(l, ParticleTypes.LAVA, c.add(0, .5, 0), 26, 1.5, 0); });
		});
		put("void_blade", 0xb050ff, 0xf6d8ff, Vfx.VOID, Vfx.P_THRUST, (l, p, k, a, b) -> {
			Vec3 look = p.getLookAngle(), o = p.position(), m = chest(p); LivingEntity t = Strike.now.aimed != null && Strike.now.aimed.distanceTo(p) < 18 && Fx.hostileTo(p, Strike.now.aimed) ? Strike.now.aimed : cone(l, p, 18, .94).stream().filter(e -> Strike.wants(p, e) && p.hasLineOfSight(e)).findFirst().orElse(null); Vec3 to;
			if (t != null) { to = t.position().subtract(Fx.flat(t.getLookAngle()).scale(1.2 + t.getBbWidth() / 2)); if (!l.noCollision(p, p.getBoundingBox().move(to.subtract(o)))) to = t.position(); }
			else to = l.clip(new ClipContext(eye(p), eye(p).add(look.scale(9)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation().subtract(look.scale(.6)).subtract(0, 1, 0);
			if (t == null && !l.noCollision(p, p.getBoundingBox().move(to.subtract(o)))) to = o;
			Vfx.hole(l, m, 1.5, a, b, 16); p.teleportTo(to.x, to.y, to.z); p.resetFallDistance(); snd(l, to, SoundEvents.ENDERMAN_TELEPORT, 1, 1.2); Vfx.beam(l, m, chest(p), .22, a, b, 10); Vfx.puff(l, chest(p), 1.6, 16, a, b, 14, DOT);
			if (t != null) { hit(p, t, k * 1.6); Vec3 c = mid(t); for (int i = 0; i < 4; i++) { int n = i; at(l, p, 1 + i * 2, () -> { Vfx.slash(l, c, look.yRot(n * 1.4f), 2.6 + t.getBbWidth() * .5, n * .85 - 1.2, 3.1, n % 2 == 0 ? a : 0xff60d0, b, 11); snd(l, c, SoundEvents.PLAYER_ATTACK_SWEEP, .8, 1.3 + n * .15); }); } Vfx.shake(l, c, 1.4, 10); }
		});
		put("void_staff", 0xc05cff, 0xffd8ff, Vfx.VOID, Vfx.P_LIFT, (l, p, k, a, b) -> {
			Vec3 c = aim(l, p, 26).add(0, 2, 0); snd(l, c, SoundEvents.PORTAL_TRIGGER, .8, 1.6); Vfx.sigil(l, Fx.ground(l, c), 6.5, Vfx.VOID, a, b, 64); Vfx.hole(l, c, 3.4, a, b, 62);
			Fx.repeat(l, p, 20, 3, i -> { if (i % 4 == 0) { Vfx.ring(l, Fx.ground(l, c).add(0, .1, 0), 7 - i % 8 * .6, 2, a, 12); Crater.rubble(l, Fx.ground(l, c), 4); } for (LivingEntity t : Fx.foes(l, p, c, 7)) { Vec3 d = c.subtract(t.position()).normalize(); Fx.launch(t, d.x * .35, d.y * .25, d.z * .35); if (i % 5 == 4 || i == 0) hit(p, t, k * .5); } });
			at(l, p, 62, () -> { boom(l, p, Fx.ground(l, c), 6, k, 3.4, a, b, null); Vfx.puff(l, c, 4, 24, a, b, 18, DOT); });
		});
		put("devourer_edge", 0xff50d0, 0xffe0ff, Vfx.VOID, Vfx.P_SWEEP, (l, p, k, a, b) -> {
			Vec3 m = chest(p), d = flat(p); snd(l, m, SoundEvents.WARDEN_SONIC_BOOM, 1.5, .8); Vfx.shake(l, m, 2.4, 20); Set<LivingEntity> done = new HashSet<>(); cut(l, p, 5.5, 0, 2.9, a, b, 14);
			Vfx.crescent(l, m, d.scale(12.5), 7, 0, a, b, 15); Vfx.crescent(l, m, d.scale(12.5), 6, .4, 0x8a40ff, a, 15); Vfx.crescent(l, m, d.scale(12.5), 6, -.4, 0x8a40ff, a, 15);
			for (int i = 1; i <= 12; i++) { int r = i; at(l, p, i, () -> { if (r % 3 == 0) { Vec3 g = Fx.ground(l, m.add(d.scale(r))); Vfx.crack(l, g, 2.2, a, b, 40); Crater.rubble(l, g, 2.5); } for (LivingEntity t : Fx.foes(l, p, m, r + 1)) { Vec3 q = mid(t).subtract(m); if (Fx.flat(q).dot(d) > .55 && done.add(t)) { hit(p, t, k * 1.6); p.heal(4); Vfx.hole(l, mid(t), 1.6, a, b, 18); } } }); }
		});

		// ------------------------------------------------ varitas y objetos que se fabrican
		put("ember_wand", 0xff7a20, 0xffe8a0, Vfx.SUN, Vfx.P_CAST, (l, p, k, a, b) -> { shoot(l, p, Bolt.Kind.FIRE, 1, 0, 1.6, k); snd(l, eye(p), SoundEvents.BLAZE_SHOOT, 1, 1.3); });
		put("honey_wand", 0xffb020, 0xfff0a0, Vfx.WEB, Vfx.P_CAST, (l, p, k, a, b) -> { shoot(l, p, Bolt.Kind.HONEY, 7, .13, 1.3, k * .6); snd(l, eye(p), SoundEvents.HONEY_BLOCK_BREAK, 1, .8); });
		put("gear_wand", 0xffb060, 0xfff0d0, Vfx.GEAR, Vfx.P_CAST, (l, p, k, a, b) -> { shoot(l, p, Bolt.Kind.GEAR, 3, .2, 1.4, k * .8); snd(l, eye(p), SoundEvents.IRON_DOOR_OPEN, 1, 1.8); });
		put("ink_wand", 0x7a50e0, 0xd8c8ff, Vfx.WAVE, Vfx.P_CAST, (l, p, k, a, b) -> { shoot(l, p, Bolt.Kind.INK, 5, .16, 1.5, k * .6); Fx.effect(p, MobEffects.INVISIBILITY, 80, 0); Fx.burst(l, ParticleTypes.SQUID_INK, mid(p), 30, .5, .08); Vfx.puff(l, mid(p), 2.2, 14, a, b, 16, Vfx.SMOKE); for (LivingEntity t : cone(l, p, 9, .6)) { hit(p, t, k * .5); Fx.effect(t, MobEffects.BLINDNESS, 80, 0); if (t instanceof Mob m && !(t instanceof PotzBoss)) m.setTarget(null); } });
		put("caduceus", 0x60ff90, 0xfff0a0, Vfx.BLOOM, Vfx.P_LIFT, (l, p, k, a, b) -> {
			snd(l, eye(p), SoundEvents.BEACON_POWER_SELECT, 1, 1.6); Vfx.dome(l, p.position(), 5, a, b, 34, p); for (Player q : l.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(12))) { q.heal(9); Fx.effect(q, MobEffects.SPEED, 160, 1); Fx.effect(q, MobEffects.REGENERATION, 100, 1); Fx.burst(l, ParticleTypes.HEART, mid(q).add(0, .6, 0), 6, .4, 0); Vfx.aura(l, q, .9, 2.2, a, b, 34); }
			// las dos serpientes muerden a quien se señala
			LivingEntity t = Strike.now.aimed; if (t != null && t.distanceTo(p) < 20) for (int s = 0; s < 2; s++) { int n = s; at(l, p, 6 + s * 5, () -> { if (!t.isAlive()) return; Vfx.beam(l, chest(p).add(0, .5, 0), mid(t), .2, n == 0 ? a : b, 0xffffff, 12); hit(p, t, k * .5); Fx.effect(t, MobEffects.POISON, 80, 1); snd(l, mid(t), SoundEvents.FOX_BITE, 1, .7); }); }
		});
		put("tide_wand", 0x40b8ff, 0xe0faff, Vfx.WAVE, Vfx.P_SWEEP, (l, p, k, a, b) -> {
			Vec3 o = p.position(), d = flat(p); Set<LivingEntity> done = new HashSet<>(); snd(l, o, SoundEvents.GENERIC_SPLASH, 1.8, .6); Vfx.wall(l, o.add(d), d.scale(16), 4.2, 4, a, b, 18, Vfx.FOAM);
			Fx.repeat(l, p, 16, 1, i -> { Vec3 c = o.add(d.scale(1 + i)); if (i % 2 == 0) Fx.burst(l, ParticleTypes.SPLASH, c.add(0, 1, 0), 26, 2.2, .1); for (LivingEntity t : Fx.foes(l, p, c.add(0, 1, 0), 3.2)) { if (done.add(t)) hit(p, t, k * 1.1); Fx.launch(t, d.x * .35, .08, d.z * .35); t.clearFire(); } });
		});
		put("jade_wand", 0x50ff90, 0xe8fff0, Vfx.EYE, Vfx.P_CAST, (l, p, k, a, b) -> Fx.repeat(l, p, 12, 4, i -> { double len = solid(l, p, 24); if (i % 5 == 0) Vfx.pose(l, p, Vfx.P_CAST, 24); ray(l, p, eye(p).add(0, -.35, 0), p.getLookAngle(), len, .8, k * .45, a, b, 8, null); if (i % 3 == 0) snd(l, eye(p), SoundEvents.GUARDIAN_ATTACK, .8, 1.4); }));
		put("porcelain_wand", 0xff80d8, 0xffffff, Vfx.MIND, Vfx.P_CAST, (l, p, k, a, b) -> { int[] song = {0, 4, 7, 12, 11, 7, 4, 2, 0}; Fx.repeat(l, p, 9, 2, i -> { shoot(l, p, Bolt.Kind.NOTE, 1, 0, 1.2, k * .55); Fx.sound(l, eye(p), SoundEvents.NOTE_BLOCK_CHIME.value(), 1, (float) Math.pow(2, (song[i] - 6) / 12.0)); }); });
		put("gale_wand", 0xc0fff4, 0xffffff, Vfx.STORM, Vfx.P_CAST, (l, p, k, a, b) -> {
			Vec3 d = flat(p); Vec3[] c = {p.position().add(d.scale(1.5))}; snd(l, c[0], SoundEvents.BREEZE_SHOOT, 1.5, .7);
			Fx.repeat(l, p, 40, 2, i -> { Vec3 was = c[0]; c[0] = Fx.ground(l, was.add(d.scale(.55)).add(0, 1.2, 0)); if (i % 5 == 0) { Vfx.tornado(l, c[0], d.scale(3.3), 2.6, 8.5, a, b, 13); Crater.rubble(l, c[0], 2); snd(l, c[0], SoundEvents.BREEZE_IDLE_GROUND, 1.5, .6); } for (LivingEntity t : Fx.foes(l, p, c[0].add(0, 1, 0), 3.4)) { drag(t, c[0].add(0, 3, 0), .3); if (i % 5 == 0) { hit(p, t, k * .4); Fx.launch(t, 0, .55, 0); } } });
		});
		put("star_wand", 0xffe27a, 0xffffff, Vfx.STARS, Vfx.P_CAST, (l, p, k, a, b) -> { shoot(l, p, Bolt.Kind.STAR, 7, .3, .9, k * .6); snd(l, eye(p), SoundEvents.AMETHYST_BLOCK_RESONATE, 1.5, 1.6); });
		put("blood_wand", 0xff2844, 0xffc0c0, Vfx.BLOOD, Vfx.P_CAST, (l, p, k, a, b) -> { if (p.getHealth() > 5) p.setHealth(p.getHealth() - 4); Vfx.puff(l, chest(p), 1.4, 12, a, b, 12, DOT); shoot(l, p, Bolt.Kind.BLOOD, 9, .07, 1.9, k * .75); snd(l, eye(p), SoundEvents.TRIDENT_THROW.value(), 1, .6); });
		put("sun_wand", 0xffb020, 0xfff6c8, Vfx.SUN, Vfx.P_LIFT, (l, p, k, a, b) -> {
			Vec3 c = aim(l, p, 34); snd(l, c, SoundEvents.BEACON_ACTIVATE, 2, .6); Vfx.zone(l, c, 6.5, a, 28, p); Vfx.sigil(l, c.add(0, 21, 0), new Vec3(0, -1, 0), 7, Vfx.SUN, a, b, 34, null); Vfx.meteor(l, c.add(0, 20, 0), c.add(0, 1, 0), 2.6, a, b, 28, 2);
			at(l, p, 28, () -> { snd(l, c, SoundEvents.GENERIC_EXPLODE.value(), 3, .5); boom(l, p, c, 7, k * 2.4, 4.6, a, b, t -> t.igniteForSeconds(10)); Vfx.pillar(l, c, 3, 22, a, b, 26); at(l, p, 4, () -> Vfx.shock(l, c, 13, 3, a, b, 18)); });
		});
		put("sonic_wand", 0x40ffff, 0xffffff, Vfx.WAVE, Vfx.P_CAST, (l, p, k, a, b) -> {
			snd(l, eye(p), SoundEvents.WARDEN_SONIC_CHARGE, 1.5, 1.6); Vfx.charge(l, eye(p).add(p.getLookAngle().scale(1.8)), .8, a, b, 9, p);
			at(l, p, 9, () -> { Vec3 d = p.getLookAngle(), o = eye(p).add(0, -.2, 0); snd(l, o, SoundEvents.WARDEN_SONIC_BOOM, 2, 1); Vfx.shake(l, o, 2, 14); for (int i = 2; i < 24; i += 4) Vfx.sigil(l, o.add(d.scale(i)), d, 1.1 + i * .05, Vfx.WAVE, a, b, 10 + i / 3, null); ray(l, p, o, d, 26, 1.4, k * 1.6, a, b, 14, t -> Fx.shove(t, p.position(), 1.4, .4)); });
		});

		// ------------------------------------------------ armas de jefe
		put("moth_lantern", 0xffd060, 0xfff8d8, Vfx.MIND, Vfx.P_LIFT, (l, p, k, a, b) -> {
			snd(l, eye(p), SoundEvents.CANDLE_EXTINGUISH, 1.5, 1.5); Vfx.orbit(l, p, 1.9, 122, a, b, a, b, a, b); Vfx.aura(l, p, 1, 2, a, b, 30);
			Fx.repeat(l, p, 12, 10, i -> { LivingEntity t = Fx.foes(l, p, p.position(), 14).stream().filter(e -> Strike.wants(p, e) && p.hasLineOfSight(e)).min(Strike.order(p, p.position())).orElse(null); if (t == null) return; Vec3 c = p.position().add(Math.cos(i * 2.2) * 1.8, 1.6, Math.sin(i * 2.2) * 1.8); Vfx.puff(l, c, .8, 6, a, b, 8, DOT); Bolt.fire(l, p, Bolt.Kind.STAR, c, mid(t).subtract(c).normalize(), 1, k * .8, 0); snd(l, c, SoundEvents.AMETHYST_BLOCK_CHIME, .8, 1.5); });
		});
		put("rusted_anchor", 0x9ab8c8, 0xffc890, Vfx.WAVE, Vfx.P_THRUST, (l, p, k, a, b) -> {
			Vec3 d = p.getLookAngle(), o = chest(p); double len = solid(l, p, 15); snd(l, o, SoundEvents.ANVIL_LAND, 1, .6); snd(l, o, SoundEvents.CHAIN_PLACE, 2, .6); Vfx.chain(l, o, o.add(d.scale(len)), .22, a, b, 16); Vfx.ghost(l, o, d, 2.6, len - 1.5, Vfx.THRUST, arm(p), a, b, 16, null, 1);
			at(l, p, 4, () -> { Vfx.blast(l, o.add(d.scale(len)), 1.6, a, b); Vfx.shake(l, o, 1.2, 12); for (LivingEntity t : cone(l, p, 15, .8)) { hit(p, t, k * 1.1); Vfx.chain(l, o, mid(t), .16, a, b, 14); Vec3 v = p.position().add(d.scale(1.8)).subtract(t.position()); Fx.launch(t, v.x * .22, .35, v.z * .22); Fx.effect(t, MobEffects.SLOWNESS, 60, 3); } });
		});
		put("spore_staff", 0xff8a6a, 0xd8ff90, Vfx.BLOOM, Vfx.P_CAST, (l, p, k, a, b) -> {
			Vec3 c = aim(l, p, 20); snd(l, c, SoundEvents.FUNGUS_BREAK, 2, .6); Vfx.sigil(l, c, 4.8, Vfx.BLOOM, a, b, 122); Vfx.dome(l, c, 4.6, a, b, 122, null); Vfx.shock(l, c, 5, 1.4, a, b, 14);
			Fx.repeat(l, p, 24, 5, i -> { Vfx.puff(l, spot(l, c, rnd(p) * 6.283, rnd(p) * 3.6).add(0, .6, 0), 1.7, 9, i % 2 == 0 ? a : b, b, 18, i % 2 == 0 ? Vfx.SMOKE : PETAL); Fx.burst(l, ParticleTypes.SPORE_BLOSSOM_AIR, c.add(0, 1, 0), 14, 2.2, .01); for (LivingEntity t : Fx.foes(l, p, c.add(0, 1, 0), 4.6)) { if (i % 2 == 0) hit(p, t, k * .28); Fx.effect(t, MobEffects.POISON, 60, 1); Fx.effect(t, MobEffects.SLOWNESS, 30, 1); } });
		});
		put("clock_hand", 0xffd890, 0xffffff, Vfx.CLOCK, Vfx.P_SPIN, (l, p, k, a, b) -> {
			var q = PAST.get(p); snd(l, eye(p), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), 1, 1.6); Vfx.sigil(l, p.position(), 5, Vfx.CLOCK, a, b, 40); Vfx.ghost(l, p.position().add(0, .9, 0), flat(p), 4, .33, Vfx.SPIN, arm(p), a, b, 20, null, 2); area(l, p, p.position(), 4.4, k, a, b, t -> stun(t, 30));
			if (q != null && !q.isEmpty() && q.peekFirst()[0] == l) { Object[] s = q.peekFirst(); Vec3 v = (Vec3) s[1], from = chest(p); p.teleportTo(v.x, v.y, v.z); p.resetFallDistance(); if ((float) s[2] > p.getHealth()) p.setHealth(Math.min(p.getMaxHealth(), (float) s[2])); q.clear(); Vfx.beam(l, from, chest(p), .3, a, b, 18); Vfx.sigil(l, v, 4.5, Vfx.CLOCK, a, b, 40); Vfx.pillar(l, v, .9, 6, a, b, 20); area(l, p, v, 4, k, a, b, null); }
		});
		put("harvest_sickle", 0xff9030, 0xffe8b0, Vfx.BLOOM, Vfx.P_SWEEP, (l, p, k, a, b) -> disc(l, p, 13, k * .9, a, b));
		put("stinger", 0xffc030, 0x9cff40, Vfx.WEB, Vfx.P_THRUST, (l, p, k, a, b) -> Fx.repeat(l, p, 3, 8, i -> { snd(l, eye(p), SoundEvents.BEE_STING, 1.5, 1 + i * .2); Vfx.pose(l, p, Vfx.P_THRUST, 9); Vfx.ghost(l, chest(p), p.getLookAngle(), 2.8, 4, Vfx.THRUST, arm(p), a, b, 10, null, 1); charge(l, p, 1.1, 5, k * .7, a, b, t -> Fx.effect(t, MobEffects.POISON, 100, 1)); }));
		put("puppet_cross", 0xff5070, 0xffe0e8, Vfx.MIND, Vfx.P_LIFT, (l, p, k, a, b) -> {
			List<LivingEntity> ts = new ArrayList<>(cone(l, p, 18, .5)); while (ts.size() > 7) ts.removeLast(); if (ts.isEmpty()) return; Vec3 c = ts.stream().map(LivingEntity::position).reduce(Vec3.ZERO, Vec3::add).scale(1.0 / ts.size()), top = c.add(0, 10, 0); snd(l, c, SoundEvents.TRIPWIRE_ATTACH, 2, .6); Vfx.sigil(l, top, new Vec3(0, -1, 0), 4, Vfx.MIND, a, b, 40, null); Vfx.ghost(l, top.add(0, -1.5, 0), flat(p), 4, 0, Vfx.HOVER, arm(p), a, b, 36, null, 1);
			Fx.repeat(l, p, 16, 2, i -> { for (LivingEntity t : ts) if (t.isAlive()) { if (i % 2 == 0) { Vfx.line(l, mid(t).add(-.3, .3, 0), top.add(-.8, 0, 0), .07, a, 6); Vfx.line(l, mid(t).add(.3, .3, 0), top.add(.8, 0, 0), .07, b, 6); } if (i < 6) Fx.launch(t, 0, .12, 0); else drag(t, c, .5); } });
			at(l, p, 32, () -> { Vfx.blast(l, c.add(0, 1, 0), 3, a, b); Vfx.shake(l, c, 2, 16); snd(l, c, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, .8, 1.2); for (LivingEntity t : ts) if (t.isAlive()) hit(p, t, k * (1 + .2 * ts.size())); });
		});
		put("eel_whip", 0x80ff80, 0xffffff, Vfx.STORM, Vfx.P_SWEEP, (l, p, k, a, b) -> chain(l, p, k * 1.1, 7, a, b));
		put("worm_tooth", 0xe8c060, 0xfff0c8, Vfx.EYE, Vfx.P_SLAM, (l, p, k, a, b) -> {
			Fx.effect(p, MobEffects.RESISTANCE, 30, 4); Fx.effect(p, MobEffects.INVISIBILITY, 26, 0); snd(l, eye(p), SoundEvents.WARDEN_DIG, 1.5, 1.2); Vec3 d = flat(p); Vfx.shock(l, p.position(), 3, 1, a, b, 12);
			Fx.repeat(l, p, 12, 2, i -> { if (i % 2 == 0) { Vfx.crack(l, p.position(), 1.7, a, b, 26); Crater.rubble(l, p.position(), 1.5); p.setDeltaMovement(d.x * .7, p.getDeltaMovement().y, d.z * .7); p.syncVelocity = true; } });
			at(l, p, 26, () -> { Vec3 c = p.position(); snd(l, c, SoundEvents.WARDEN_EMERGE, 1.5, 1.4); Vfx.spikes(l, c, Vec3.ZERO, 5.5, 3.6, 22, a, b, 26); boom(l, p, c, 6, k * 1.7, 3, a, b, t -> Fx.launch(t, 0, 1.1, 0)); });
		});
		put("astrolabe", 0xffc060, 0xffffff, Vfx.STARS, Vfx.P_LIFT, (l, p, k, a, b) -> orbit(l, p, 3.4, 160, k * .6, new int[] {0xffc060, 0x60a0ff, 0xff6040, 0xb0ffb0, 0xe0b0ff}));
		put("mirror_blade", 0xc0f0ff, 0xffffff, Vfx.SNOW, Vfx.P_SPIN, (l, p, k, a, b) -> { MIRROR.put(p, p.tickCount + 80); snd(l, eye(p), SoundEvents.GLASS_PLACE, 2, .5); Vfx.dome(l, p.position(), 2.3, a, b, 80, p); Vfx.ghost(l, p.position(), flat(p), 1.9, 1.7, Vfx.CROWN, arm(p), a, b, 80, p, 6); area(l, p, p.position(), 4.4, k * .8, a, b, null); Fx.repeat(l, p, 4, 20, i -> Vfx.puff(l, chest(p), 2, 10, a, b, 14, SHARD)); });
		String[] page = {"ember_wand", "star_wand", "tide_wand", "jade_wand", "gale_wand", "sun_wand"};
		put("blank_book", 0xf0e0b0, 0x90c0ff, Vfx.ARCANE, Vfx.P_CAST, (l, p, k, a, b) -> { Fx.burst(l, ParticleTypes.ENCHANT, eye(p), 40, .8, .6); snd(l, eye(p), SoundEvents.BOOK_PAGE_TURN, 2, .7); Vfx.puff(l, chest(p), 1.8, 16, a, b, 16, PETAL); borrow(l, p, page[p.getRandom().nextInt(page.length)], k); });
		put("mammoth_maul", 0xa8e8ff, 0xffffff, Vfx.SNOW, Vfx.P_THRUST, (l, p, k, a, b) -> { snd(l, eye(p), SoundEvents.RAVAGER_ROAR, 1.5, .8); Fx.effect(p, MobEffects.RESISTANCE, 40, 2); Vec3 d = flat(p); Fx.repeat(l, p, 7, 3, i -> { Vfx.spikes(l, p.position().subtract(d.scale(.6)), d, 1.6, 1.9, 9, a, b, 26); Vfx.shake(l, p.position(), 1, 12); snd(l, p.position(), SoundEvents.RAVAGER_STEP, 2, .6); }); charge(l, p, .95, 22, k * 1.3, a, b, t -> { t.setTicksFrozen(300); Fx.effect(t, MobEffects.SLOWNESS, 100, 3); Fx.launch(t, 0, .5, 0); }); });
		put("idol_mask", 0x50ff90, 0xffe080, Vfx.EYE, Vfx.P_CAST, (l, p, k, a, b) -> Fx.repeat(l, p, 6, 5, i -> { Vec3 d = p.getLookAngle(), s = new Vec3(-flat(p).z, 0, flat(p).x).scale(.35); double len = solid(l, p, 26); for (int e = -1; e <= 1; e += 2) ray(l, p, eye(p).add(s.scale(e)).add(0, -.12, 0), d, len, .6, k * .32, a, b, 8, t -> { if (i == 5) stun(t, 50); }); snd(l, eye(p), SoundEvents.ELDER_GUARDIAN_HURT, .7, 1.6); }));
		put("quetzal_spear", 0x40ffc0, 0xff6050, Vfx.SUN, Vfx.P_LIFT, (l, p, k, a, b) -> {
			p.setDeltaMovement(p.getLookAngle().x * .4, 1.35, p.getLookAngle().z * .4); p.syncVelocity = true; Fx.effect(p, MobEffects.SLOW_FALLING, 14, 0); snd(l, eye(p), SoundEvents.TRIDENT_RIPTIDE_3.value(), 1.5, 1); Vfx.shock(l, p.position(), 3.4, 1.4, a, b, 14); Vfx.tornado(l, p.position(), Vec3.ZERO, 1.5, 5, a, b, 16); Vfx.aura(l, p, 1, 2, a, b, 20);
			at(l, p, 16, () -> { Vec3 c = aim(l, p, 22), o = p.position(); p.removeEffect(MobEffects.SLOW_FALLING); Vfx.beam(l, o.add(0, 1, 0), c, .5, a, b, 14); Vfx.ghost(l, o, c.subtract(o), 4, Math.max(2, c.distanceTo(o) - 2), Vfx.THRUST, arm(p), a, b, 12, null, 1); if (l.noCollision(p, p.getBoundingBox().move(c.subtract(o)))) p.teleportTo(c.x, c.y, c.z); p.resetFallDistance(); snd(l, c, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.5, .9); boom(l, p, p.position(), 5.5, k * 1.7, 2.6, a, b, t -> Fx.launch(t, 0, .8, 0)); });
		});
		put("thousand_edges", 0xff80a0, 0xffffff, Vfx.BLOOD, Vfx.P_SWEEP, (l, p, k, a, b) -> {
			List<LivingEntity> ts = cone(l, p, 12, -.2); int n = Math.min(6, ts.size()); snd(l, p.position(), SoundEvents.TRIDENT_RETURN, 2, 1.6); if (n == 0) { cut(l, p, 4, .3, 2.6, a, b, 12); cut(l, p, 4, -.7, 2.6, a, b, 14); }
			for (int i = 0; i < n; i++) { LivingEntity t = ts.get(i); int j = i; at(l, p, 2 + i * 2, () -> { if (!t.isAlive()) return; Vec3 q = t.position().add(Fx.flat(t.position().subtract(p.position())).scale(1.3)), o = chest(p); if (l.noCollision(p, p.getBoundingBox().move(q.subtract(p.position())))) p.teleportTo(q.x, q.y, q.z); p.resetFallDistance(); Vfx.beam(l, o, mid(t), .13, a, b, 12); hit(p, t, k * 1.3); snd(l, q, SoundEvents.PLAYER_ATTACK_SWEEP, 1, 1.4); for (int s = 0; s < 4; s++) { int m = s; at(l, p, s, () -> Vfx.slash(l, mid(t), new Vec3(Math.cos(m * 1.9 + j), .1, Math.sin(m * 1.9 + j)), 2.2, m * 1.1 - 1.4, 3, m % 2 == 0 ? a : b, b, 10)); } }); }
		});
		put("angler_rod", 0x40e0ff, 0xf0ffff, Vfx.WAVE, Vfx.P_THRUST, (l, p, k, a, b) -> {
			Vec3 c = aim(l, p, 18).add(0, 1.6, 0), g = Fx.ground(l, c); snd(l, c, SoundEvents.BEACON_AMBIENT, 2, 1.6); Vfx.chain(l, chest(p), c, .07, b, a, 20); Vfx.charge(l, c, 1.3, a, b, 48, null); Vfx.sigil(l, g, 6, Vfx.WAVE, a, b, 50);
			Fx.repeat(l, p, 24, 2, i -> { if (i % 5 == 0) Vfx.ring(l, g, 9 - i % 10 * .6, 2, a, 10); for (LivingEntity t : Fx.foes(l, p, c, 10)) drag(t, c, .28); });
			at(l, p, 50, () -> { snd(l, c, SoundEvents.EVOKER_FANGS_ATTACK, 2, .5); Vfx.spikes(l, g, Vec3.ZERO, 4.4, 4.4, 18, 0x207088, b, 18); Vfx.shake(l, c, 2, 14); area(l, p, g, 4.8, k * 1.9, a, b, t -> Fx.effect(t, MobEffects.WITHER, 80, 1)); });
		});
		put("coral_trident", 0xff80b0, 0x60f0e0, Vfx.BLOOM, Vfx.P_SLAM, (l, p, k, a, b) -> { Vec3 o = p.position(); snd(l, o, SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.5, .8); for (int s = -1; s <= 1; s++) for (int i = 1; i <= 7; i++) { Vec3 u = flat(p).yRot(s * .32f), c = Fx.ground(l, o.add(u.scale(i * 1.9)).add(0, 1, 0)); int q = s, n = i; at(l, p, i * 2, () -> { Vfx.spikes(l, c, u, 1, 2.2 + n * .14, 6, q == 0 ? b : a, q == 0 ? a : b, 32); if (q == 0) Fx.burst(l, ParticleTypes.SPLASH, c.add(0, .6, 0), 16, .6, .1); for (LivingEntity t : Fx.foes(l, p, c.add(0, 1, 0), 1.9)) { hit(p, t, k * .9); Fx.launch(t, 0, .7, 0); } }); } });
		put("geode_axe", 0xe080ff, 0xffffff, Vfx.STARS, Vfx.P_SLAM, (l, p, k, a, b) -> smash(l, p, 4.2, a, b, h -> {
			snd(l, h, SoundEvents.AMETHYST_BLOCK_BREAK, 2, .7); Vfx.spikes(l, h, Vec3.ZERO, 2.4, 2.6, 12, a, b, 40); boom(l, p, h, 3.4, k, 1.8, a, b, null);
			for (int i = 0; i < 9; i++) { Vec3 c = spot(l, h, i * .698, 2.5 + rnd(p) * 4); boolean[] done = {false}; at(l, p, 3 + i, () -> { Vfx.spikes(l, c, Vec3.ZERO, .5, 1.3, 5, a, b, 200); Vfx.puff(l, c.add(0, .5, 0), .9, 6, a, b, 10, SHARD); }); Fx.repeat(l, p, 40, 5, s -> { if (done[0] || s < 3) return; if (!Fx.foes(l, p, c, 2).isEmpty()) { done[0] = true; Vfx.blast(l, c.add(0, .5, 0), 1.8, a, b); area(l, p, c, 2.8, k * .8, a, b, null); snd(l, c, SoundEvents.GLASS_BREAK, 1, 1.4); } }); }
		}));
		put("last_verdict", 0xff3030, 0xffd8d0, Vfx.BLOOD, Vfx.P_SLAM, (l, p, k, a, b) -> {
			Vec3 c = Fx.ground(l, p.position().add(flat(p).scale(3.2)).add(0, 1, 0)); snd(l, eye(p), SoundEvents.ANVIL_LAND, 1, .5); Vfx.sigil(l, c, 3.6, Vfx.BLOOD, a, b, 34); Vfx.ghost(l, c, flat(p), 5.6, 0, Vfx.DROP, arm(p), a, b, 22, null, 1);
			at(l, p, 8, () -> { Vfx.crack(l, c, 4.2, a, b, 60); Vfx.shock(l, c, 5, 2, a, b, 14); Vfx.blast(l, c.add(0, .4, 0), 2.2, a, b); Vfx.shake(l, c, 3, 18); Crater.open(l, p, c, 1.8); for (LivingEntity t : cone(l, p, 6.5, .35)) { boolean low = t.getHealth() < t.getMaxHealth() / 3; hit(p, t, k * (low ? 3 : 1.1)); if (low) { Vfx.pillar(l, t.position(), 1, 9, a, b, 20); Fx.burst(l, ParticleTypes.DAMAGE_INDICATOR, mid(t), 20, .5, .3); } } });
		});
		put("miasma_censer", 0xa0f040, 0xf0ffb0, Vfx.BLOOM, Vfx.P_CAST, (l, p, k, a, b) -> {
			Set<LivingEntity> sick = new HashSet<>(cone(l, p, 12, .5)); snd(l, eye(p), SoundEvents.BREWING_STAND_BREW, 2, .7); for (int i = 1; i < 6; i++) { Vec3 c = eye(p).add(p.getLookAngle().scale(i * 2)); int n = i; at(l, p, i, () -> Vfx.puff(l, c, 1 + n * .4, 12, a, b, 24, Vfx.SMOKE)); }
			Fx.repeat(l, p, 12, 10, i -> { for (LivingEntity t : List.copyOf(sick)) if (t.isAlive()) { hit(p, t, k * .3); Fx.effect(t, MobEffects.WITHER, 30, 0); if (i % 2 == 0) Vfx.aura(l, t, .5 + t.getBbWidth() * .5, t.getBbHeight(), a, b, 22); Vfx.puff(l, mid(t), 1.2, 9, a, b, 18, Vfx.SMOKE); if (sick.size() < 16) for (LivingEntity o : Fx.foes(l, p, t.position(), 4)) if (Strike.wants(p, o) && sick.add(o)) Vfx.beam(l, mid(t), mid(o), .12, a, b, 12); } });
		});
		put("champion_gladius", 0xffd060, 0xffffff, Vfx.GREEK, Vfx.P_LIFT, (l, p, k, a, b) -> { Fx.effect(p, MobEffects.STRENGTH, 160, 1); Fx.effect(p, MobEffects.SPEED, 160, 1); Fx.effect(p, MobEffects.RESISTANCE, 160, 0); snd(l, eye(p), SoundEvents.RAID_HORN.value(), 4, 1.3); Vfx.pillar(l, p.position(), 1.4, 14, a, b, 26); Vfx.aura(l, p, 1.1, 2.2, a, b, 160); Vfx.ghost(l, p.position(), flat(p), 2.6, 1.9, Vfx.CROWN, arm(p), a, b, 46, p, 8); Vfx.shake(l, p.position(), 1.6, 14); area(l, p, p.position(), 5.4, k * 1.2, a, b, t -> Fx.shove(t, p.position(), .8, .4)); Fx.burst(l, ParticleTypes.TOTEM_OF_UNDYING, mid(p), 40, .6, .4); });
		put("whale_horn", 0x70b8ff, 0xe8f8ff, Vfx.WAVE, Vfx.P_LIFT, (l, p, k, a, b) -> { Vec3 o = p.position(); snd(l, eye(p), SoundEvents.ELDER_GUARDIAN_AMBIENT, 3, .5); Vfx.shake(l, o, 2.2, 24); for (int i = 0; i < 4; i++) { int n = i; at(l, p, i * 4, () -> { Vfx.shock(l, o, 12, 2.6 - n * .4, n % 2 == 0 ? a : b, b, 18); Vfx.dome(l, o, 5 + n * 2.3, a, b, 12, null); }); } for (LivingEntity t : Fx.foes(l, p, o, 12)) { hit(p, t, k * .9); Vfx.pillar(l, t.position(), .8 + t.getBbWidth() * .4, 6, a, b, 18); Fx.burst(l, ParticleTypes.SPLASH, mid(t), 20, .5, .2); Fx.launch(t, 0, 1.4, 0); Fx.effect(t, MobEffects.SLOWNESS, 60, 2); } });
		put("dancer_fan", 0xffa0c8, 0xffffff, Vfx.BLOOM, Vfx.P_SPIN, (l, p, k, a, b) -> { Fx.effect(p, MobEffects.RESISTANCE, 80, 1); Fx.effect(p, MobEffects.SPEED, 80, 1); Vfx.ghost(l, p.position().add(0, 1, 0), flat(p), 2.7, .55, Vfx.SPIN, arm(p), a, b, 80, p, 3); Fx.repeat(l, p, 20, 4, i -> { if (i % 2 == 0) { Vfx.puff(l, chest(p), 3, 12, a, b, 20, PETAL); Vfx.shock(l, p.position(), 3.6, .7, a, b, 10); snd(l, eye(p), SoundEvents.NOTE_BLOCK_CHIME.value(), .8, .8 + i % 8 * .12); } if (i % 5 == 0) Vfx.pose(l, p, Vfx.P_SPIN, 18); for (LivingEntity t : Fx.foes(l, p, p.position().add(0, 1, 0), 3.6)) hit(p, t, k * .3); }); });
		put("dragon_skull", 0x60ff90, 0xf0ffd8, Vfx.BONE, Vfx.P_CAST, (l, p, k, a, b) -> Fx.repeat(l, p, 20, 2, i -> {
			Vec3 o = eye(p).add(0, -.35, 0), d = p.getLookAngle(); for (int j = 0; j < 2; j++) { double q = 2 + (i * 2.7 + j * 4.6) % 9; Vfx.puff(l, o.add(d.scale(q)).add((rnd(p) - .5) * q * .25, (rnd(p) - .5) * q * .2, (rnd(p) - .5) * q * .25), .7 + q * .16, 8, j == 0 ? a : b, b, 12, FIRE); } if (i % 5 == 0) { Vfx.wall(l, o.add(d.scale(1.5)).add(0, -1.2, 0), d.scale(9), 2.2, 2.6, a, b, 10, Vfx.WISPS); Vfx.pose(l, p, Vfx.P_CAST, 24); }
			if (i % 4 == 0) { snd(l, o, SoundEvents.ENDER_DRAGON_SHOOT, .6, 1.4); for (LivingEntity t : cone(l, p, 11, .85)) { hit(p, t, k * .45); Fx.effect(t, MobEffects.WITHER, 60, 1); } }
		}));
		put("crimson_baton", 0xff3050, 0xffd0d8, Vfx.BLOOD, Vfx.P_SWEEP, (l, p, k, a, b) -> { Vec3 o = p.position(), d = flat(p), s = new Vec3(-d.z, 0, d.x); for (int i = 0; i < 5; i++) { Vec3 c = Fx.ground(l, o.add(d.scale(3 + i * 2.6)).add(0, 1, 0)); int n = i; at(l, p, i * 5, () -> { Vfx.pose(l, p, Vfx.P_SWEEP, 8); snd(l, c, SoundEvents.NOTE_BLOCK_BELL.value(), 1.5, .7 + n * .2); for (int j = -4; j <= 4; j++) Vfx.pillar(l, c.add(s.scale(j * 1.1)), .3, 3 + Math.abs((j + n) % 3) * 1.1, (j + n) % 2 == 0 ? a : b, b, 13); Vfx.crescent(l, c.add(0, 1, 0).subtract(d), d.scale(2), 4, 0, a, b, 9); for (LivingEntity t : Fx.foes(l, p, c.add(0, 1, 0), 5)) if (Math.abs(t.position().subtract(c).dot(d)) < 1.6) { hit(p, t, k * .85); p.heal(1); } }); } });
		put("warped_shears", 0x30e0c0, 0xe0fff8, Vfx.WEB, Vfx.P_THRUST, (l, p, k, a, b) -> {
			List<LivingEntity> ts = Fx.foes(l, p, p.position(), 8); Vfx.shock(l, p.position(), 8, 1, a, b, 14); Vfx.sigil(l, p.position(), 8, Vfx.WEB, a, b, 40); for (LivingEntity t : ts) { stun(t, 45); Vfx.sigil(l, t.position(), 1 + t.getBbWidth(), Vfx.WEB, a, b, 40); }
			Fx.repeat(l, p, 3, 11, i -> { snd(l, eye(p), SoundEvents.SHEARS_SNIP, 2, .6 + i * .3); for (LivingEntity t : ts) if (t.isAlive()) { hit(p, t, k * .6); Vec3 u = new Vec3(Math.cos(i * 2.1), 0, Math.sin(i * 2.1)); Vfx.slash(l, mid(t), u, 2.3, .55, 3, a, b, 11); Vfx.slash(l, mid(t), u, 2.3, -.55, 3, a, b, 11); } });
		});
		put("organ_pipe", 0xff9050, 0xffecc0, Vfx.MIND, Vfx.P_LIFT, (l, p, k, a, b) -> { Vec3 c = p.position(); for (int i = 0; i < 3; i++) { int n = i; at(l, p, i * 9, () -> { double r = 3 + n * 2.5; snd(l, c, SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 3, .5 + n * .25); Vfx.shake(l, c, 1.2 + n * .5, 16); int m = 6 + n * 4; for (int j = 0; j < m; j++) Vfx.pillar(l, spot(l, c, j * 6.2832 / m + n, r - .6), .45, 3.5 + n + (j % 3) * 1.3, a, b, 18); area(l, p, c, r, k * .75, a, b, t -> { t.igniteForSeconds(6); Fx.launch(t, 0, .45, 0); }); }); } });
		put("count_rapier", 0xff2040, 0xffc8d0, Vfx.BLOOD, Vfx.P_THRUST, (l, p, k, a, b) -> { snd(l, eye(p), SoundEvents.TRIDENT_RIPTIDE_2.value(), 1, 1.5); Vfx.ghost(l, chest(p), p.getLookAngle(), 3.4, 8, Vfx.THRUST, arm(p), a, b, 13, null, 1); Vfx.puff(l, chest(p), 1.8, 14, a, b, 14, Vfx.SMOKE); charge(l, p, 1.6, 7, k * 1.4, a, b, t -> { p.heal(5); Vfx.beam(l, mid(t), chest(p), .1, a, b, 14); Fx.effect(t, MobEffects.WITHER, 100, 1); }); });
		put("midas_hand", 0xffd040, 0xfffbd8, Vfx.SUN, Vfx.P_CAST, (l, p, k, a, b) -> { snd(l, eye(p), SoundEvents.GENERIC_EXPLODE.value(), 1, 1.6); Vfx.shake(l, eye(p), 1.4, 8); Vfx.blast(l, eye(p).add(p.getLookAngle().scale(2.2)), 1.7, a, b); for (int i = 0; i < 25; i++) { var r = p.getRandom(); Vec3 d = p.getLookAngle().add(r.nextGaussian() * .14, r.nextGaussian() * .1, r.nextGaussian() * .14).normalize(); Bolt.fire(l, p, Bolt.Kind.COIN, eye(p).add(d.scale(.7)), d, 1.7 + r.nextDouble() * .4, k * .35, 0); } for (LivingEntity t : cone(l, p, 5, .5)) hit(p, t, k * .8); });
		put("train_whistle", 0xff7030, 0xffe0a0, Vfx.GEAR, Vfx.P_LIFT, (l, p, k, a, b) -> {
			Vec3 d = flat(p), o = p.position().subtract(d.scale(4)).add(0, 1.4, 0); snd(l, o, SoundEvents.RAVAGER_ROAR, 4, .4); snd(l, o, SoundEvents.BELL_BLOCK, 3, .5); Vfx.sigil(l, o, d, 3, Vfx.GEAR, a, b, 24, null); Vfx.meteor(l, o, o.add(d.scale(36)), 1.7, a, b, 17, 0); Vfx.wall(l, o.add(0, -1.3, 0), d.scale(36), 2, 3.4, a, b, 17, Vfx.WISPS); Set<LivingEntity> done = new HashSet<>();
			Fx.repeat(l, p, 17, 1, i -> { Vec3 q = o.add(d.scale(i * 2.2)); if (i % 2 == 0) { Vfx.crack(l, Fx.ground(l, q), 1.8, a, b, 40); Vfx.shake(l, q, 1.8, 14); } if (i % 4 == 2) Crater.rubble(l, Fx.ground(l, q), 2); for (LivingEntity t : Fx.foes(l, p, q, 3)) if (done.add(t)) { hit(p, t, k * 2); Vfx.blast(l, mid(t), 2.2, a, b); Fx.launch(t, d.x * 1.8, .7, d.z * 1.8); } });
		});
		put("threshold_key", 0x70a0ff, 0xffffff, Vfx.ARCANE, Vfx.P_CAST, (l, p, k, a, b) -> { Vec3 c = aim(l, p, 26).add(0, 1, 0); snd(l, c, SoundEvents.PORTAL_TRIGGER, .6, 1.8); double g0 = rnd(p) * 6.283; for (int i = 0; i < 5; i++) { double g = g0 + i * 1.2566; Vec3 o = c.add(Math.cos(g) * 6, 2.5, Math.sin(g) * 6), u = c.subtract(o).normalize(); Vfx.sigil(l, o, u, 1.7, Vfx.ARCANE, a, b, 34, null); Vfx.warn(l, o, c, .12, a, 12 + i * 4, p); at(l, p, 12 + i * 4, () -> { snd(l, o, SoundEvents.WARDEN_SONIC_BOOM, .7, 1.8); ray(l, p, o, u, 10, 1, k * .6, a, b, 12, null); }); } });
		put("nebula_orb", 0xff90f0, 0xffffff, Vfx.STARS, Vfx.P_LIFT, (l, p, k, a, b) -> { Vec3 c = aim(l, p, 28); snd(l, c, SoundEvents.AMETHYST_BLOCK_RESONATE, 3, .5); int[] col = {0xff90f0, 0x90a0ff, 0xffe8a0}; Vfx.sigil(l, c.add(0, 17, 0), new Vec3(0, -1, 0), 9, Vfx.STARS, a, 0x90a0ff, 74, null); Vfx.sigil(l, c, 7.5, Vfx.STARS, 0x90a0ff, a, 74); Fx.repeat(l, p, 30, 2, i -> { Vec3 q = i % 4 == 0 ? c : spot(l, c, rnd(p) * 6.283, Math.sqrt(rnd(p)) * 7); Vfx.meteor(l, q.add(5, 17, 2), q, .5, col[i % 3], b, 9, 1); at(l, p, 9, () -> { area(l, p, q, 2.6, k * .55, col[i % 3], b, null); if (i % 3 == 0) { snd(l, q, SoundEvents.AMETHYST_CLUSTER_BREAK, 1.2, 1.2); Vfx.shake(l, q, .8, 10); } }); }); });
		put("compass_blade", 0x6080ff, 0xffffff, Vfx.CLOCK, Vfx.P_SLAM, (l, p, k, a, b) -> compass(l, p, k, a, b));
		put("faceless_mask", 0xb8a8d0, 0xffffff, Vfx.MIND, Vfx.P_LIFT, (l, p, k, a, b) -> { Fx.effect(p, MobEffects.INVISIBILITY, 100, 0); Fx.effect(p, MobEffects.SPEED, 100, 1); snd(l, eye(p), SoundEvents.ENDERMAN_STARE, 1, .5); Vfx.shock(l, p.position(), 14, 2, a, b, 22); Vfx.ghost(l, p.position().add(0, 2.4, 0), flat(p), 1.8, 0, Vfx.HOVER, arm(p), a, b, 90, p, 1); Fx.repeat(l, p, 20, 5, i -> { for (LivingEntity t : Fx.foes(l, p, p.position(), 20)) { boolean boss = t instanceof PotzBoss; if (!boss && t instanceof Mob m && (m.getTarget() == p || i % 5 == 0)) m.setTarget(null); if (i % 5 == 0) { hit(p, t, k * (boss ? .5 : .3)); Vfx.sigil(l, mid(t).add(0, t.getBbHeight() * .5 + .9, 0), p.position().subtract(t.position()).normalize(), .8, Vfx.EYE, a, b, 20, null); } } }); });
		put("queen_scepter", 0xf0d060, 0xffffff, Vfx.STARS, Vfx.P_SPIN, (l, p, k, a, b) -> { Vec3 o = p.position().add(0, 1, 0); snd(l, o, SoundEvents.BEACON_POWER_SELECT, 2, .6); snd(l, o, SoundEvents.WARDEN_SONIC_BOOM, 1.2, 1.5); Vfx.sigil(l, p.position(), 6, Vfx.STARS, a, b, 34); Vfx.pillar(l, p.position(), 1, 12, a, b, 20); Vfx.shake(l, o, 2, 16); for (int i = 0; i < 8; i++) ray(l, p, o, flat(p).yRot(i * .7854f), 18, 1.1, k * 1.2, i % 2 == 0 ? b : a, b, 16, null); });
		put("echo_drum", 0x20d0d8, 0xd8ffff, Vfx.WAVE, Vfx.P_SLAM, (l, p, k, a, b) -> Fx.repeat(l, p, 4, 14, i -> { Vec3 c = p.position(); snd(l, c, SoundEvents.WARDEN_HEARTBEAT, 4, .7); Vfx.pose(l, p, Vfx.P_SLAM, 12); Vfx.shock(l, c, 8.5, 2, a, b, 13); Vfx.dome(l, c, 3.2, a, b, 11, null); Vfx.crack(l, c, 3 + i, a, b, 26); Vfx.shake(l, c, 1.6, 16); Crater.rubble(l, c, 3); for (LivingEntity t : Fx.foes(l, p, c, 8)) { hit(p, t, k * .8); Fx.effect(t, MobEffects.DARKNESS, 60, 0); } }));
		put("stolen_second", 0xffe8a0, 0xffffff, Vfx.CLOCK, Vfx.P_LIFT, (l, p, k, a, b) -> {
			List<LivingEntity> ts = Fx.foes(l, p, p.position(), 16); snd(l, eye(p), SoundEvents.BELL_RESONATE, 3, .5); Vfx.sigil(l, p.position(), 13, Vfx.CLOCK, a, b, 86); Vfx.dome(l, p.position(), 15, a, b, 82, null); Vfx.shock(l, p.position(), 16, 2.4, a, b, 20);
			for (LivingEntity t : ts) { stun(t, 80); Vfx.sigil(l, t.position(), .9 + t.getBbWidth(), Vfx.CLOCK, a, b, 80); hit(p, t, k * .6); } for (Bolt q : l.getEntitiesOfClass(Bolt.class, p.getBoundingBox().inflate(16))) q.discard();
			at(l, p, 80, () -> { snd(l, eye(p), SoundEvents.GLASS_BREAK, 2, .6); Vfx.shake(l, p.position(), 1.8, 18); for (LivingEntity t : ts) if (t.isAlive()) { hit(p, t, k); for (int s = 0; s < 3; s++) Vfx.slash(l, mid(t), new Vec3(Math.cos(s * 2), 0, Math.sin(s * 2)), 2.2, s * .9 - .9, 3, a, b, 12); } });
		});
		put("dead_sun_lance", 0xffb030, 0xffffff, Vfx.SUN, Vfx.P_THRUST, (l, p, k, a, b) -> Fx.repeat(l, p, 15, 3, i -> { double len = solid(l, p, 28); Vec3 o = eye(p).add(0, -.35, 0), d = p.getLookAngle(); if (i % 5 == 0) { Vfx.pose(l, p, Vfx.P_CAST, 18); Vfx.sigil(l, o.add(d.scale(3)), d, 1.2, Vfx.SUN, a, b, 17, null); } ray(l, p, o, d, len, 1.3, k * .42, a, b, 8, t -> t.igniteForSeconds(6)); if (i % 3 == 0) { snd(l, o, SoundEvents.BLAZE_SHOOT, 1, .6); Vfx.blast(l, o.add(d.scale(len)), 1.4, a, b); Vfx.shake(l, o, .7, 8); } }));
		put("architect_quill", 0x60a0ff, 0xffffff, Vfx.GREEK, Vfx.P_LIFT, (l, p, k, a, b) -> {
			Vec3 c = aim(l, p, 22); compass(l, p, k, a, b); Vfx.sigil(l, c, 6.5, Vfx.GREEK, a, b, 40); for (int i = 0; i < 12; i++) { Vec3 q = spot(l, c, i * .5236, 4.8); at(l, p, i, () -> { Vfx.pillar(l, q, .4, 5.5, a, b, 26 - 0); snd(l, q, SoundEvents.STONE_PLACE, 1, 1.2); }); } for (LivingEntity t : Fx.foes(l, p, c, 6)) stun(t, 40);
			at(l, p, 22, () -> { snd(l, c, SoundEvents.WARDEN_SONIC_BOOM, 2, 1.4); Vfx.pillar(l, c, 3.6, 20, a, b, 22); boom(l, p, c, 6.5, k * 2, 3.4, a, b, t -> Fx.launch(t, 0, 1, 0)); });
		});

		// ------------------------------------------------ reliquias griegas
		put("labrys", 0xff6030, 0xffe0b0, Vfx.GREEK, Vfx.P_THRUST, (l, p, k, a, b) -> { snd(l, eye(p), SoundEvents.RAVAGER_ROAR, 1, 1.2); Vfx.ghost(l, p.position().add(0, 1, 0), flat(p), 3.2, .7, Vfx.SPIN, arm(p), a, b, 14, p, 1); Fx.repeat(l, p, 4, 3, i -> { Vfx.crack(l, p.position(), 2, a, b, 40); Vfx.shake(l, p.position(), 1, 12); }); charge(l, p, 1.15, 12, k * 1.4, a, b, t -> Fx.launch(t, 0, .4, 0)); });
		put("gorgon_head", 0xa0ff40, 0xf8ffd0, Vfx.EYE, Vfx.P_CAST, (l, p, k, a, b) -> { Vec3 d = p.getLookAngle(); snd(l, eye(p), SoundEvents.ELDER_GUARDIAN_CURSE, 1.5, 1.2); for (int i = 1; i < 6; i++) Vfx.sigil(l, eye(p).add(d.scale(i * 2.2)), d, .6 + i * .55, Vfx.EYE, a, b, 10 + i * 3, null); for (LivingEntity t : cone(l, p, 12, .7)) { hit(p, t, k * .8); stun(t, 90); Vfx.spikes(l, t.position(), Vec3.ZERO, .5 + t.getBbWidth() * .6, t.getBbHeight() * .8, 9, 0x9a9a90, a, 60); Fx.burst(l, new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()), mid(t), 40, .5, .1); } });
		put("hydra_fangs", 0x90ff50, 0xf4ffd8, Vfx.BLOOD, Vfx.P_THRUST, (l, p, k, a, b) -> Fx.repeat(l, p, 9, 3, i -> { snd(l, eye(p), SoundEvents.FOX_BITE, 1, .8 + i * .07); if (i % 3 == 0) Vfx.pose(l, p, i % 2 == 0 ? Vfx.P_THRUST : Vfx.P_SWEEP, 9); Vec3 d = p.getLookAngle().yRot((i % 3 - 1) * .3f); Vfx.ghost(l, chest(p).add(0, (i % 3) * .3 - .2, 0), d, 1.8, 4.4, Vfx.THRUST, arm(p), a, b, 9, null, 1); cut(l, p, 3.6, i * 1.9, 1.7, a, b, 9); for (LivingEntity t : cone(l, p, 4.8, .3)) { hit(p, t, k * .28); Fx.effect(t, MobEffects.POISON, 80, 1); } }));
		put("cyclops_club", 0xd0a070, 0xfff0d0, Vfx.EYE, Vfx.P_SLAM, (l, p, k, a, b) -> {
			Vec3 o = eye(p).add(0, 1.4, 0), d = p.getLookAngle(), c = aim(l, p, 26); int fall = (int) Math.clamp(c.distanceTo(o) * .6, 5, 14); snd(l, o, SoundEvents.STONE_BREAK, 2, .5); Crater.rubble(l, p.position().add(flat(p)), 2); Vfx.meteor(l, o.add(d), c, 1.3, a, b, fall, 0); Vfx.zone(l, c, 3.6, a, fall, p); at(l, p, fall, () -> boom(l, p, c, 3.8, k * 2, 2.8, a, b, t -> Fx.shove(t, p.position(), 1, .4)));
		});
		put("delphic_tripod", 0xc080ff, 0xf8e8ff, Vfx.EYE, Vfx.P_CAST, (l, p, k, a, b) -> { LivingEntity t = cone(l, p, 22, .8).stream().findFirst().orElse(null); if (t == null) return; Vfx.sigil(l, mid(t).add(0, t.getBbHeight() + 1.4, 0), new Vec3(0, -1, 0), 1.8, Vfx.EYE, a, b, 54, null); Fx.repeat(l, p, 7, 7, i -> { if (!t.isAlive()) return; Vec3 c = Fx.ground(l, t.position().add(t.getDeltaMovement().multiply(6, 0, 6)).add(0, 1, 0)); Vfx.zone(l, c, 2.4, a, 6, p); at(l, p, 6, () -> { Vfx.pillar(l, c, .9, 11, a, b, 13); area(l, p, c, 2.6, k * .6, a, b, null); snd(l, c, SoundEvents.ENCHANTMENT_TABLE_USE, 1, 1.5); }); }); });
		put("charon_oar", 0x50e0b0, 0xe0fff4, Vfx.BONE, Vfx.P_SWEEP, (l, p, k, a, b) -> { Vec3 o = p.position(), d = flat(p); snd(l, o, SoundEvents.SOUL_ESCAPE.value(), 3, .5); Vfx.wall(l, o.add(d), d.scale(14), 3.4, 3.2, a, b, 16, Vfx.FOAM); Vfx.wall(l, o, d.scale(14), 2.6, 2.4, 0x2a7a90, a, 17, Vfx.WISPS); cut(l, p, 4.4, .15, 2.8, a, b, 13); Set<LivingEntity> done = new HashSet<>(); Fx.repeat(l, p, 14, 1, i -> { Vec3 c = o.add(d.scale(1 + i)); if (i % 2 == 0) Fx.burst(l, ParticleTypes.SOUL, c.add(0, .8, 0), 12, 1.4, .02); for (LivingEntity t : Fx.foes(l, p, c.add(0, 1, 0), 2.9)) { if (done.add(t)) { hit(p, t, k * 1.2); p.heal(2); } Fx.launch(t, d.x * .3, .05, d.z * .3); } }); });
		put("icarus_wings", 0xffb040, 0xffffff, Vfx.SUN, Vfx.P_LIFT, (l, p, k, a, b) -> {
			Vec3 d = p.getLookAngle(); LivingEntity mark = Strike.now.aimed; p.setDeltaMovement(d.x * 1.3, 1.1, d.z * 1.3); p.syncVelocity = true; Fx.effect(p, MobEffects.SLOW_FALLING, 90, 0); snd(l, eye(p), SoundEvents.PHANTOM_FLAP, 2, .8); Vfx.blast(l, p.position().add(0, .3, 0), 2.4, a, b); area(l, p, p.position(), 4, k, a, b, t -> t.igniteForSeconds(5)); Vfx.aura(l, p, 1.3, 2, a, b, 60); if (mark != null && mark.distanceTo(p) < 24) { Vfx.beam(l, chest(p), mark.position().add(0, .5, 0), .2, a, b, 12); if (mark.distanceTo(p) > 4) { hit(p, mark, k); mark.igniteForSeconds(5); } }
			Fx.repeat(l, p, 30, 3, i -> { Vfx.puff(l, p.position(), 1, 5, a, b, 16, i % 2 == 0 ? PETAL : FIRE); Vec3 g = Fx.ground(l, p.position()); if (i % 3 == 0) Vfx.puff(l, g.add(0, .5, 0), 1.8, 8, a, b, 16, FIRE); for (LivingEntity t : Fx.foes(l, p, g.add(0, 1, 0), 2.6)) { hit(p, t, k * .35); t.igniteForSeconds(4); } });
		});
		put("siren_lyre", 0x60d8ff, 0xffd0f0, Vfx.MIND, Vfx.P_CAST, (l, p, k, a, b) -> { Vfx.aura(l, p, 1, 2, a, b, 100); int[] song = {0, 5, 9, 12, 9, 5}; Fx.repeat(l, p, 25, 4, i -> { if (i % 2 == 0) { snd(l, eye(p), SoundEvents.NOTE_BLOCK_HARP.value(), 1.5, Math.pow(2, song[i / 2 % 6] / 12.0 - .4)); Vfx.shock(l, p.position(), 14, .9, i % 4 == 0 ? a : b, b, 18); } Fx.burst(l, ParticleTypes.NOTE, eye(p).add(0, .6, 0), 1, .4, 1); for (LivingEntity t : Fx.foes(l, p, p.position(), 14)) { if (t.distanceTo(p) > 2.6) drag(t, p.position(), .16); if (t instanceof PotzMob m) m.stun(6); Fx.effect(t, MobEffects.WEAKNESS, 20, 3); if (i % 6 == 0) { hit(p, t, k * .3); Vfx.beam(l, chest(p), mid(t), .09, a, b, 16); } } }); });
		String[] ills = {"ember_wand", "spore_staff", "tide_wand", "gale_wand", "nebula_orb", "angler_rod", "charon_oar", "queen_scepter", "coral_trident", "organ_pipe", "crimson_baton", "threshold_key"};
		put("pandora_box", 0xb040ff, 0xffe080, Vfx.VOID, Vfx.P_LIFT, (l, p, k, a, b) -> { snd(l, eye(p), SoundEvents.CHEST_OPEN, 2, .5); Vfx.pillar(l, p.position().add(flat(p)), .7, 9, a, b, 22); Vfx.puff(l, eye(p), 2.4, 18, a, b, 18, Vfx.SMOKE); borrow(l, p, ills[p.getRandom().nextInt(ills.length)], k * 1.15); });
		put("zeus_bolt", 0xfff080, 0xffffff, Vfx.STORM, Vfx.P_LIFT, (l, p, k, a, b) -> {
			Vec3 c = aim(l, p, 32), top = c.add(0, 18, 0); LivingEntity mark = Strike.now.aimed; Vfx.sigil(l, top, new Vec3(0, -1, 0), 9, Vfx.STORM, a, b, 44, null); Vfx.sigil(l, top.add(0, -1.5, 0), new Vec3(0, -1, 0), 5, Vfx.GREEK, b, a, 44, null); snd(l, c, SoundEvents.TRIDENT_THUNDER.value(), 4, .6);
			Fx.repeat(l, p, 7, 4, i -> { var near = Fx.foes(l, p, c, 9).stream().sorted(Strike.order(p, c)).toList(); LivingEntity t = near.isEmpty() ? null : near.get(i % 3 < near.size() ? i % 3 : 0); if (i == 0 && mark != null && mark.isAlive()) t = mark; Vec3 q = t != null ? t.position() : Fx.ground(l, c.add(p.getRandom().nextGaussian() * 3, 1, p.getRandom().nextGaussian() * 3)); Powers.bolt(l, q); Vfx.bolt(l, top, q, .34, a, 12); Vfx.bolt(l, top.add(2, 0, 2), q, .16, b, 9); Vfx.pillar(l, q, .8, 14, a, b, 10); Vfx.crack(l, q, 2.4, a, b, 34); Vfx.shake(l, q, 1.8, 18); if (i % 3 == 0) Crater.open(l, p, q, 1.9); area(l, p, q, 3, k * .6, a, b, null); });
		});
		put("cerberus_chain", 0xff5030, 0xffd8a0, Vfx.BLOOD, Vfx.P_THRUST, (l, p, k, a, b) -> { Bolt.Kind[] ks = {Bolt.Kind.FIRE, Bolt.Kind.SOUL, Bolt.Kind.VOID}; int[] col = {0xff7a20, 0x40f0e0, 0xb050ff}; Vec3 o = chest(p); snd(l, eye(p), SoundEvents.RAVAGER_ROAR, 1.2, 1.4); for (int i = 0; i < 9; i++) { Vec3 d = p.getLookAngle().yRot((i / 3 - 1) * .4f + (i % 3 - 1) * .08f); if (i % 3 == 1) { Vfx.chain(l, o, o.add(d.scale(7)), .17, 0xc0c0c8, col[i / 3], 13); Vfx.puff(l, o.add(d.scale(1.6)), 1.3, 9, col[i / 3], 0xffffff, 11, FIRE); } Bolt.fire(l, p, ks[i / 3], eye(p).add(d.scale(.8)), d, 1.5, k * .5, 0); } for (LivingEntity t : cone(l, p, 5, .8)) hit(p, t, k * .5); });
		put("nemean_claws", 0xffd050, 0xffffff, Vfx.GREEK, Vfx.P_SWEEP, (l, p, k, a, b) -> { Fx.effect(p, MobEffects.ABSORPTION, 160, 3); Fx.effect(p, MobEffects.RESISTANCE, 100, 1); Vfx.aura(l, p, 1, 2, a, b, 60); Fx.repeat(l, p, 3, 5, i -> { snd(l, eye(p), SoundEvents.PLAYER_ATTACK_SWEEP, 1, 1.2 + i * .2); Vfx.pose(l, p, Vfx.P_SWEEP, 8); Vec3 d = p.getLookAngle(); for (int c = -1; c <= 1; c++) Vfx.slash(l, eye(p).add(0, -.35 + c * .42, 0), d, 3.8, (i % 2 == 0 ? .6 : -.6), 2.3, a, b, 11); strike(l, p, p.position(), 3.8, k * .6, null); }); });
		put("talos_hammer", 0xffa050, 0xfff0c0, Vfx.GEAR, Vfx.P_SLAM, (l, p, k, a, b) -> smash(l, p, 5.4, a, b, c -> {
			snd(l, c, SoundEvents.ANVIL_LAND, 2, .5); boom(l, p, c, 7, k * 1.4, 3.6, a, b, t -> Fx.launch(t, 0, .8, 0)); at(l, p, 5, () -> Vfx.shock(l, c, 10, 2, a, b, 16));
			for (int j = 0; j < 5; j++) { Vec3 q = spot(l, c, j * 1.257 + rnd(p), 4); at(l, p, 3 + j, () -> { Vfx.pillar(l, q, .8, 5, a, b, 18); Vfx.crack(l, q, 2.1, a, b, 86); }); Fx.repeat(l, p, 14, 6, i -> { if (i % 2 == 0) { Fx.burst(l, ParticleTypes.LAVA, q, 2, .6, 0); Vfx.puff(l, q.add(0, .4, 0), 1.3, 6, a, b, 14, FIRE); } for (LivingEntity t : Fx.foes(l, p, q, 2.2)) { hit(p, t, k * .2); t.igniteForSeconds(4); } }); }
		}));
		put("arachne_spindle", 0xf0f0ff, 0xff80c0, Vfx.WEB, Vfx.P_CAST, (l, p, k, a, b) -> { Vec3 c = aim(l, p, 20).add(0, .1, 0); snd(l, c, SoundEvents.SPIDER_AMBIENT, 1.5, .6); Vfx.line(l, chest(p), c, .1, a, 14); Vfx.sigil(l, c, 5.6, Vfx.WEB, a, b, 74); Vfx.shock(l, c, 5.4, .8, a, b, 12); Fx.repeat(l, p, 14, 5, i -> { for (LivingEntity t : Fx.foes(l, p, c, 5)) { t.setDeltaMovement(t.getDeltaMovement().multiply(.2, 1, .2)); Fx.effect(t, MobEffects.SLOWNESS, 20, 5); if (i % 3 == 0) { hit(p, t, k * .4); for (int s = 0; s < 3; s++) Vfx.line(l, mid(t), spot(l, c, s * 2.1 + i, 4.6), .06, s == 0 ? b : a, 14); } } }); });
		put("odysseus_bow", 0xffe0a0, 0xffffff, Vfx.GREEK, Vfx.P_BOW, (l, p, k, a, b) -> { Vfx.charge(l, eye(p).add(p.getLookAngle().scale(1.6)), .5, a, b, 6, p); at(l, p, 6, () -> { Vec3 o = eye(p).add(0, -.25, 0), d = p.getLookAngle(); snd(l, o, SoundEvents.CROSSBOW_SHOOT, 2, .6); snd(l, o, SoundEvents.TRIDENT_RIPTIDE_3.value(), 1, 1.4); Vfx.shake(l, o, 1.4, 8); for (int i = 0; i < 12; i++) { Vec3 c = o.add(d.scale(3 + i * 2.8)); int n = i; at(l, p, i / 3, () -> Vfx.sigil(l, c, d, 1.15, n % 3 == 0 ? Vfx.GREEK : Vfx.SUN, a, b, 16, null)); } ray(l, p, o, d, 36, .9, k * 1.9, a, b, 15, null); }); });
		put("atlas_globe", 0x80c0ff, 0xffffff, Vfx.STARS, Vfx.P_LIFT, (l, p, k, a, b) -> {
			List<LivingEntity> ts = Fx.foes(l, p, p.position(), 11); snd(l, eye(p), SoundEvents.BEACON_ACTIVATE, 2, .5); Vfx.sigil(l, p.position(), 10, Vfx.STARS, a, b, 34); Vfx.ghost(l, p.position().add(0, 3, 0), flat(p), 3, 0, Vfx.HOVER, arm(p), a, b, 30, null, 1); Vfx.hole(l, p.position().add(0, 6.5, 0), 2, a, b, 24); for (LivingEntity t : ts) Vfx.aura(l, t, .6 + t.getBbWidth() * .5, t.getBbHeight(), a, b, 24); Fx.repeat(l, p, 5, 4, i -> Crater.rubble(l, spot(l, p.position(), i * 1.3, 4), 2));
			Fx.repeat(l, p, 10, 2, i -> { for (LivingEntity t : ts) if (t.isAlive()) Fx.launch(t, 0, .22, 0); });
			at(l, p, 22, () -> { snd(l, eye(p), SoundEvents.MACE_SMASH_GROUND_HEAVY, 2, .6); int n = 0; for (LivingEntity t : ts) if (t.isAlive()) { Fx.launch(t, 0, -2.2, 0); hit(p, t, k * 1.8); Vec3 g = Fx.ground(l, t.position()); Vfx.beam(l, mid(t).add(0, 5, 0), g, .4, a, b, 11); Vfx.blast(l, g.add(0, .3, 0), 2, a, b); Vfx.crack(l, g, 2.4, a, b, 40); if (n++ < 4) Crater.open(l, p, g, 1.9); } Vfx.shake(l, p.position(), 3, 20); });
		});
		put("chiron_bow", 0xd8f0ff, 0x90ffb0, Vfx.STARS, Vfx.P_BOW, (l, p, k, a, b) -> { shoot(l, p, Bolt.Kind.FEATHER, 9, .09, 2.2, k * .65); Vfx.puff(l, chest(p), 1.8, 14, a, b, 18, PETAL); snd(l, eye(p), SoundEvents.ARROW_SHOOT, 1.5, .8); });
		put("chimera_staff", 0xff8040, 0xa0ff60, Vfx.EYE, Vfx.P_CAST, (l, p, k, a, b) -> { snd(l, eye(p), SoundEvents.RAVAGER_ROAR, 1, 1.3); shoot(l, p, Bolt.Kind.FIRE, 3, .18, 1.5, k * .7); at(l, p, 7, () -> { Vfx.pose(l, p, Vfx.P_CAST, 10); shoot(l, p, Bolt.Kind.POISON, 5, .16, 1.3, k * .5); }); at(l, p, 14, () -> { Vfx.pose(l, p, Vfx.P_THRUST, 12); charge(l, p, 1.2, 8, k, a, b, null); }); });
		put("sphinx_tablet", 0xffc860, 0xffffff, Vfx.EYE, Vfx.P_LIFT, (l, p, k, a, b) -> {
			var fx = new ArrayList<>(List.of(MobEffects.STRENGTH, MobEffects.SPEED, MobEffects.RESISTANCE, MobEffects.REGENERATION, MobEffects.ABSORPTION, MobEffects.HASTE, MobEffects.FIRE_RESISTANCE, MobEffects.LUCK)); for (int i = 0; i < 3; i++) Fx.effect(p, fx.remove(p.getRandom().nextInt(fx.size())), 300, 1); snd(l, eye(p), SoundEvents.ENCHANTMENT_TABLE_USE, 2, .7); Vfx.pillar(l, p.position(), .9, 7, a, b, 24); Vfx.aura(l, p, 1, 2.1, a, b, 60); Fx.burst(l, ParticleTypes.ENCHANT, eye(p), 60, .8, .8);
			// el ojo de la esfinge juzga a quien se señala
			LivingEntity t = Strike.now.aimed; if (t == null || t.distanceTo(p) > 24) return; Vec3 o = p.position().add(0, 4.2, 0); Vfx.sigil(l, o, mid(t).subtract(o).normalize(), 1.8, Vfx.EYE, a, b, 26, null); at(l, p, 10, () -> { if (!t.isAlive()) return; Vfx.beam(l, o, mid(t), .32, a, b, 14); Vfx.blast(l, mid(t), 1.8, a, b); snd(l, mid(t), SoundEvents.GUARDIAN_ATTACK, 1.5, .8); hit(p, t, k); });
		});
		put("scylla_trident", 0x50d0ff, 0x80ffd8, Vfx.WAVE, Vfx.P_SLAM, (l, p, k, a, b) -> {
			Vec3 c = aim(l, p, 20); snd(l, c, SoundEvents.TRIDENT_RIPTIDE_3.value(), 2, .6); Vfx.sigil(l, c, 7, Vfx.WAVE, a, b, 48); Vfx.tornado(l, c, Vec3.ZERO, 4.6, 3.2, a, b, 46);
			Fx.repeat(l, p, 22, 2, i -> { if (i % 4 == 0) { Vfx.ring(l, c, 7 - i % 12 * .4, 2, b, 11); Fx.burst(l, ParticleTypes.SPLASH, c.add(0, .8, 0), 26, 2.6, .1); } for (LivingEntity t : Fx.foes(l, p, c, 7)) { drag(t, c, .3); if (i % 5 == 4) hit(p, t, k * .35); } });
			at(l, p, 46, () -> { Vfx.spikes(l, c, Vec3.ZERO, 4, 6, 14, a, b, 20); Vfx.pillar(l, c, 2.2, 11, a, b, 20); boom(l, p, c, 6, k * 1.2, 2.6, a, b, t -> Fx.launch(t, 0, 1.1, 0)); });
		});
		// ------------------------------------------------ armas contra jefes
		put("sentinel_pike", 0xffa040, 0xfff0d0, Vfx.SUN, Vfx.P_THRUST, (l, p, k, a, b) -> {
			snd(l, eye(p), SoundEvents.TRIDENT_THROW.value(), 1.2, .8); Vfx.ghost(l, chest(p), p.getLookAngle(), 3, 2.6, Vfx.THRUST, arm(p), a, b, 12, null, 1); for (LivingEntity t : cone(l, p, 5, .7)) hit(p, t, k); ward(p, 60, .6); Vfx.aura(l, p, 1, 2.1, a, b, 60); Map<LivingEntity, Double> far = new HashMap<>(); Set<LivingEntity> done = new HashSet<>();
			Fx.repeat(l, p, 30, 2, i -> { if (i % 5 == 0) Vfx.crescent(l, chest(p).add(flat(p).scale(1.4)), flat(p).scale(.4), 1.7, 0, a, b, 11); for (LivingEntity t : Fx.foes(l, p, p.position().add(0, 1, 0), 7)) { double d = t.distanceTo(p); Double was = far.put(t, d); if (was == null || was - d < .16 || d > 4.6 + t.getBbWidth() / 2 || t.position().subtract(p.position()).dot(flat(p)) < 0 || !done.add(t)) continue;
				Vfx.ghost(l, chest(p), mid(t).subtract(chest(p)), 3.4, 2.8, Vfx.THRUST, arm(p), a, b, 13, null, 1); Vfx.blast(l, mid(t), 1.6, a, b); Vfx.shake(l, mid(t), 1.2, 10); snd(l, mid(t), SoundEvents.TRIDENT_HIT, 1.5, .7); hit(p, t, k * 1.7); poise(l, t, 18); Fx.shove(t, p.position(), .7, .25); } });
		});
		put("shackle_chains", 0x8090ff, 0xe0e4ff, Vfx.WEB, Vfx.P_CAST, (l, p, k, a, b) -> {
			List<LivingEntity> ts = cone(l, p, 14, .3).stream().limit(6).toList(); snd(l, eye(p), SoundEvents.CHAIN_PLACE, 2, .6); Vfx.shock(l, p.position(), 4, .8, a, b, 12);
			for (LivingEntity t : ts) { boolean boss = t instanceof PotzBoss; int hold = boss ? 30 : 100; hit(p, t, k * 1.1); if (boss) { Fx.effect(t, MobEffects.SLOWNESS, 100, 1); poise(l, t, 12); } else stun(t, hold); Vfx.sigil(l, t.position(), 1 + t.getBbWidth(), Vfx.WEB, a, b, hold); Vfx.chain(l, chest(p), mid(t), .14, a, b, 14); for (int i = 0; i < 4; i++) Vfx.chain(l, spot(l, t.position(), i * 1.571 + .6, 1.6 + t.getBbWidth()), mid(t), .1, a, b, hold); }
			at(l, p, 40, () -> { for (LivingEntity t : ts) if (t.isAlive()) { hit(p, t, k * .7); Vfx.puff(l, mid(t), 1.3, 9, a, b, 14, Vfx.CHAINS); snd(l, mid(t), SoundEvents.CHAIN_BREAK, 1.4, .8); } });
		});
		put("posture_maul", 0x70e0d0, 0xffe8b0, Vfx.GEAR, Vfx.P_SLAM, (l, p, k, a, b) -> smash(l, p, 4.8, a, b, c -> { snd(l, c, SoundEvents.ANVIL_LAND, 1.6, .6); boom(l, p, c, 4, k * 1.5, 1.6, a, b, t -> { poise(l, t, 45); if (!(t instanceof PotzBoss)) stun(t, 40); for (int s = 0; s < 3; s++) Vfx.slash(l, mid(t), new Vec3(Math.cos(s * 2.1), .2, Math.sin(s * 2.1)), 1.8, s * .9 - .9, 2.6, a, b, 12); }); }));
		put("aegis_blade", 0xffd070, 0xffffff, Vfx.GREEK, Vfx.P_THRUST, (l, p, k, a, b) -> {
			snd(l, eye(p), SoundEvents.SHIELD_BLOCK.value(), 1.4, 1.1); Vfx.sigil(l, chest(p).add(flat(p).scale(1.1)), flat(p), 1.3, Vfx.GREEK, a, b, 22, p); cut(l, p, 3.8, .3, 2.2, a, b, 11); for (LivingEntity t : cone(l, p, 4.4, .4)) { hit(p, t, k); Fx.shove(t, p.position(), .5, .2); }
			RIPOSTE.put(p, new Riposte(p.tickCount + 20, Strike.now, t -> { snd(l, eye(p), SoundEvents.SHIELD_BLOCK.value(), 2, .7); snd(l, eye(p), SoundEvents.ANVIL_LAND, .8, 1.7); Vfx.blast(l, chest(p).add(flat(p)), 2, a, b); Vfx.shake(l, p.position(), 1.6, 10); Vfx.pose(l, p, Vfx.P_SWEEP, 14); Vfx.beam(l, chest(p), mid(t), .24, a, b, 13); Vfx.slash(l, mid(t), flat(p), 2.8, .7, 3, a, b, 13); Vfx.slash(l, mid(t), flat(p), 2.8, -.7, 3, a, b, 13); hit(p, t, k * 3); poise(l, t, 40); p.heal(2); }));
		});
		put("hunter_kris", 0xffb030, 0xff7050, Vfx.EYE, Vfx.P_THRUST, (l, p, k, a, b) -> {
			snd(l, eye(p), SoundEvents.TRIDENT_THROW.value(), 1, 1.6); cut(l, p, 3.4, .6, 2.2, a, b, 10); LivingEntity t = cone(l, p, 16, .75).stream().filter(p::hasLineOfSight).findFirst().orElse(null); if (t == null) return; Vfx.beam(l, chest(p), mid(t), .1, a, b, 10); hit(p, t, k); float was = t.getHealth();
			Fx.repeat(l, p, 6, 10, i -> { if (t.isAlive()) { Vfx.sigil(l, mid(t).add(0, t.getBbHeight() * .5 + .8, 0), Fx.flat(p.position().subtract(t.position())), .6 + i * .12, Vfx.EYE, a, b, 11, null); snd(l, mid(t), SoundEvents.NOTE_BLOCK_HAT.value(), 1, .8 + i * .16); } });
			at(l, p, 60, () -> { if (!t.isAlive()) return; double lost = Math.max(0, was - t.getHealth()); Vfx.blast(l, mid(t), 2.6, a, b); Vfx.shock(l, t.position(), 3.6, 1.6, a, b, 14); Vfx.shake(l, mid(t), 1.6, 12); snd(l, mid(t), SoundEvents.GENERIC_EXPLODE.value(), 1.2, 1.5); hit(p, t, k + Math.min(k * 2.5, lost * .35)); poise(l, t, 15); for (LivingEntity o : Fx.foes(l, p, t.position(), 3.4)) if (o != t) hit(p, o, k * .6); });
		});
		put("tide_standard", 0x60f0e0, 0xff9ab8, Vfx.WAVE, Vfx.P_SLAM, (l, p, k, a, b) -> {
			Vec3 c = Fx.ground(l, p.position().add(flat(p).scale(1.2)).add(0, 1, 0)); snd(l, c, SoundEvents.RAID_HORN.value(), 3, 1.5); Vfx.ghost(l, c.add(0, 1.6, 0), flat(p), 3.4, 0, Vfx.HOVER, arm(p), a, b, 160, null, 1); Vfx.sigil(l, c, 6, Vfx.WAVE, a, b, 160); Vfx.pillar(l, c, .7, 7, a, b, 24); area(l, p, c, 6, k, a, b, t -> Fx.shove(t, c, .6, .3));
			Fx.repeat(l, p, 8, 20, i -> { Vfx.shock(l, c, 6, .8, a, b, 18); snd(l, c, SoundEvents.PLAYER_SPLASH, .7, 1.2); for (Player q : l.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(c, c).inflate(6))) { q.heal(3); ward(q, 25, .65); if (i % 4 == 0) Fx.effect(q, MobEffects.STRENGTH, 100, 0); Vfx.puff(l, chest(q), 1, 6, a, b, 14, PETAL); } if (i > 0) for (LivingEntity t : Fx.foes(l, p, c, 6)) { hit(p, t, k * .25); Fx.effect(t, MobEffects.SLOWNESS, 30, 0); } });
		});
		put("bastion_rod", 0x60ffa0, 0xf8ffd0, Vfx.ARCANE, Vfx.P_LIFT, (l, p, k, a, b) -> {
			Vec3 c = p.position(); snd(l, c, SoundEvents.BEACON_ACTIVATE, 2, 1.3); Vfx.dome(l, c, 5.5, a, b, 120, null); Vfx.sigil(l, c, 5.5, Vfx.ARCANE, a, b, 120); area(l, p, c, 5.5, k, a, b, t -> Fx.shove(t, c, 1, .35));
			Fx.repeat(l, p, 60, 2, i -> { var box = new net.minecraft.world.phys.AABB(c, c).inflate(6.5); for (Projectile q : l.getEntitiesOfClass(Projectile.class, box)) if (!(q.getOwner() instanceof Player)) { Vfx.blast(l, q.position(), .9, a, b); snd(l, q.position(), SoundEvents.SHIELD_BLOCK.value(), 1, 1.6); q.discard(); }
				if (i % 10 == 0) { for (Player q : l.getEntitiesOfClass(Player.class, box)) if (q.position().distanceTo(c) < 6) { ward(q, 25, .35); if (i == 0) Fx.effect(q, MobEffects.ABSORPTION, 160, 2); } if (i > 0) for (LivingEntity t : Fx.foes(l, p, c, 5.5)) { hit(p, t, k * .3); Fx.shove(t, c, .5, .15); } } });
		});
		put("flaw_arbalest", 0x80a8ff, 0xffffff, Vfx.EYE, Vfx.P_BOW, (l, p, k, a, b) -> {
			Vfx.charge(l, eye(p).add(p.getLookAngle().scale(1.6)), .5, a, b, 8, p); snd(l, eye(p), SoundEvents.CROSSBOW_LOADING_END.value(), 1.4, .8);
			at(l, p, 8, () -> { Vec3 o = eye(p), d = p.getLookAngle(); double len = solid(l, p, 40); LivingEntity t = Strike.sighted(l, p, 40); if (t != null && !Strike.may(p, t)) t = null; Vec3 e = t == null ? o.add(d.scale(len)) : t.getBoundingBox().inflate(.3).clip(o, o.add(d.scale(41))).orElse(mid(t)); snd(l, o, SoundEvents.CROSSBOW_SHOOT, 2, .7); Vfx.beam(l, o.add(d).add(0, -.2, 0), e, .16, a, b, 13); Vfx.shake(l, o, 1, 6); Vfx.blast(l, e, 1.2, a, b); if (t == null) return;
				boolean head = e.y > t.getY() + t.getBbHeight() * .7; hit(p, t, k * (head ? 2.8 : 1.4)); if (head) { poise(l, t, 30); Vfx.sigil(l, e, d.scale(-1), 1.4, Vfx.EYE, a, b, 20, null); Fx.burst(l, ParticleTypes.CRIT, e, 26, .3, .4); snd(l, e, SoundEvents.PLAYER_ATTACK_CRIT, 2, .8); } });
		});
		put("hourglass_orb", 0xfff0a0, 0x9ab0ff, Vfx.CLOCK, Vfx.P_LIFT, (l, p, k, a, b) -> {
			snd(l, eye(p), SoundEvents.BELL_RESONATE, 2, 1.3); Vfx.dome(l, p.position(), 8, a, b, 120, p); Vfx.sigil(l, p.position(), 7, Vfx.CLOCK, a, b, 120); area(l, p, p.position(), 8, k, a, b, null); Set<Projectile> slow = new HashSet<>();
			Fx.repeat(l, p, 120, 1, i -> { for (Projectile q : l.getEntitiesOfClass(Projectile.class, p.getBoundingBox().inflate(8))) if (!(q.getOwner() instanceof Player) && slow.add(q)) { q.setDeltaMovement(q.getDeltaMovement().scale(.3)); q.needsSync = true; Vfx.puff(l, q.position(), .7, 5, a, b, 14, DOT); } if (i % 20 == 0) for (LivingEntity t : Fx.foes(l, p, p.position(), 8)) { Fx.effect(t, MobEffects.SLOWNESS, 30, t instanceof PotzBoss ? 1 : 3); if (i > 0) hit(p, t, k * .25); } });
		});
		put("reaper_moon", 0xff3058, 0xffd0d0, Vfx.BLOOD, Vfx.P_SWEEP, (l, p, k, a, b) -> {
			snd(l, eye(p), SoundEvents.TRIDENT_THROW.value(), 1.4, .5); Vfx.ghost(l, p.position().add(0, 1, 0), flat(p), 4.2, .6, Vfx.SPIN, arm(p), a, b, 16, p, 1);
			at(l, p, 6, () -> { cut(l, p, 6, .2, 3, a, b, 14); Vfx.crescent(l, chest(p), flat(p).scale(4), 3, .1, a, b, 11); Vfx.shake(l, p.position(), 1.4, 12); for (LivingEntity t : cone(l, p, 6.5, .1)) { double left = t.getHealth() / t.getMaxHealth(); boolean end = left < .3; hit(p, t, k * (1.1 + 1.7 * (1 - left))); if (end) { Vfx.pillar(l, t.position(), .8 + t.getBbWidth() * .4, 7, a, b, 18); snd(l, mid(t), SoundEvents.BELL_BLOCK, 1.4, .5); } if (!t.isAlive()) { p.heal(6); Fx.effect(p, MobEffects.SPEED, 100, 1); Vfx.beam(l, mid(t), chest(p), .14, a, b, 16); } } });
		});
		put("solar_flail", 0xffb020, 0xfff8d0, Vfx.SUN, Vfx.P_SPIN, (l, p, k, a, b) -> {
			Vfx.ghost(l, p.position().add(0, 1, 0), flat(p), 3.6, .8, Vfx.SPIN, arm(p), a, b, 24, p, 1); Fx.repeat(l, p, 2, 10, i -> { snd(l, eye(p), SoundEvents.BLAZE_SHOOT, 1.2, .7 + i * .2); Vfx.puff(l, chest(p), 3.4, 14, a, b, 14, FIRE); area(l, p, p.position(), 4.6, k * .7, a, b, t -> { t.igniteForSeconds(5); poise(l, t, 10); }); });
			at(l, p, 20, () -> { Vfx.pose(l, p, Vfx.P_SLAM, 20); smash(l, p, 5, a, b, c -> { Vfx.pillar(l, c, 1.8, 13, a, b, 22); boom(l, p, c, 5, k * 1.8, 2.6, a, b, t -> { t.igniteForSeconds(8); poise(l, t, 40); }); }); });
		});
		put("resonant_gong", 0x40ffff, 0xffffff, Vfx.WAVE, Vfx.P_LIFT, (l, p, k, a, b) -> {
			float[] kept = {0, p.tickCount + 62}; GONG.put(p, kept); ward(p, 62, .2); snd(l, eye(p), SoundEvents.BELL_BLOCK, 3, .4); area(l, p, p.position(), 5, k * .8, a, b, null); Vfx.dome(l, p.position(), 2.4, a, b, 60, p); Vfx.charge(l, chest(p).add(0, 2, 0), 1, a, b, 58, p);
			at(l, p, 60, () -> { GONG.remove(p, kept); double back = Math.min(k * 4, kept[0] * 1.5); Vec3 c = p.position(); snd(l, c, SoundEvents.WARDEN_SONIC_BOOM, 2, .8); snd(l, c, SoundEvents.BELL_RESONATE, 3, .6); Vfx.pose(l, p, Vfx.P_SLAM, 18); Vfx.shake(l, c, 2.4, 18); for (int i = 0; i < 3; i++) Vfx.shock(l, c, 5 + i * 2.5, 2.4 - i * .5, a, b, 13 + i * 3); strike(l, p, c, 10, k * 1.4 + back, t -> { poise(l, t, 20 + back * .5); Fx.shove(t, c, .9, .35); }); });
		});
	}

	/** Tablero de luz: primero las casillas de un color y luego las del otro. */
	private static void compass(ServerLevel l, Player p, double k, int a, int b) {
		Vec3 c = p.position(); Vfx.sigil(l, c, 9.5, Vfx.CLOCK, a, b, 40); for (int turn = 0; turn < 2; turn++) { int w = turn; at(l, p, 8 + turn * 12, () -> { for (int x = -4; x < 4; x++) for (int z = -4; z < 4; z++) if (((x + z) & 1) == w && (x + .5) * (x + .5) + (z + .5) * (z + .5) < 21) Vfx.pillar(l, Fx.ground(l, c.add(x * 2 + 1, 1, z * 2 + 1)), .75, 2.8 + (x * 3 + z * 5 & 3) * .6, w == 0 ? a : b, b, 14); snd(l, c, SoundEvents.AMETHYST_BLOCK_RESONATE, 2, 1 + w * .4); Vfx.shock(l, c, 9.5, 1, a, b, 14); Vfx.shake(l, c, 1.2, 14); for (LivingEntity t : Fx.foes(l, p, c.add(0, 1, 0), 9.5)) hit(p, t, k * .85); }); }
	}
	private static void disc(ServerLevel l, Player p, double range, double dmg, int a, int b) {
		Vec3 o = p.position().add(0, 1, 0), d = p.getLookAngle(); Vfx.ghost(l, o, d, 3, range, Vfx.DISC, arm(p), a, b, 30, null, 1); cut(l, p, 3.6, .2, 2.4, a, b, 11); Set<LivingEntity> done = new HashSet<>();
		Fx.repeat(l, p, 30, 1, i -> { if (i == 15) done.clear(); Vec3 c = o.add(d.scale(Math.sin(i / 30.0 * Math.PI) * range)); if (i % 5 == 0) { snd(l, c, SoundEvents.PLAYER_ATTACK_SWEEP, .8, 1.4); Vfx.puff(l, c, 1.4, 7, a, b, 13, PETAL); } for (LivingEntity t : Fx.foes(l, p, c, 2)) if (done.add(t)) hit(p, t, dmg); });
	}
	private static void chain(ServerLevel l, Player p, double dmg, int max, int a, int b) {
		LivingEntity t = cone(l, p, 16, .6).stream().filter(p::hasLineOfSight).findFirst().orElse(null); Set<LivingEntity> done = new HashSet<>(); Vec3 from = eye(p).add(0, -.4, 0); snd(l, from, SoundEvents.TRIDENT_THUNDER.value(), 1, 1.8); cut(l, p, 4.5, .4, 2.2, a, b, 11); Vfx.shake(l, from, 1, 8);
		if (t == null) { Vfx.bolt(l, from, from.add(p.getLookAngle().scale(12)), .18, a, 12); return; }
		for (int i = 0; i < max && t != null; i++) { done.add(t); LivingEntity on = t; Vec3 q = from; at(l, p, i * 2, () -> { Vfx.bolt(l, q, mid(on), .2, a, 14); Vfx.bolt(l, q, mid(on), .1, b, 11); Vfx.shock(l, on.position(), 2, .8, a, b, 10); }); hit(p, t, dmg * (1 - i * .08)); from = mid(t); t = Fx.foes(l, p, from, 8).stream().filter(e -> !done.contains(e)).min(Strike.order(p, from)).orElse(null); }
	}
	private static void orbit(ServerLevel l, Player p, double r, int ticks, double dmg, int[] col) {
		int n = col.length; snd(l, eye(p), SoundEvents.BEACON_ACTIVATE, 1, 1.6); Vfx.orbit(l, p, r, ticks, col); Vfx.sigil(l, p.position(), 4, Vfx.STARS, col[0], 0xffffff, 40);
		Fx.repeat(l, p, ticks / 2, 2, i -> { for (int a = 0; a < n; a++) { double q = i * (.1 + a * .02) * 1.6 + a * 6.283 / n, rr = r * (.7 + .12 * a); Vec3 c = p.position().add(Math.cos(q) * rr, 1 + Math.sin(i * .1 + a) * .3, Math.sin(q) * rr); if (i % 5 == a % 5) for (LivingEntity t : Fx.foes(l, p, c, 1.6)) { hit(p, t, dmg); Vfx.blast(l, c, 1.1, col[a], 0xffffff); } } });
	}
}
