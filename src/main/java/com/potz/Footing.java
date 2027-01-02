package com.potz;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Lo que las criaturas corrientes pueden hacerle a un jugador entre todas: cuánto lo empujan y cuántas lo atacan a la vez. Cada una por separado era soportable; seis juntas lo tenían en el aire sin poder contestar.
 * Los jefes quedan fuera: sus empujones son parte del combate y van avisados.
 */
public final class Footing {
	private Footing() { }
	private static final class State { double room = 1; long at, lift = -9999, held = -9999; final Map<UUID, Long> turns = new HashMap<>(); }
	private static final Map<LivingEntity, State> ALL = new WeakHashMap<>();
	/** Ticks que tarda en recuperarse del todo el aguante gastado, y fuerza que lo agota. */
	private static final double REST = 50, FULL = .6;
	/** Más que esto ningún empujón de criatura separa del suelo. */
	private static final double HOP = .28;

	/** Quién actúa ahora mismo; las tareas aplazadas de {@link Fx} lo recuerdan. */
	static PotzMob who;
	static void as(PotzMob m, Runnable r) { PotzMob was = who; who = m; try { r.run(); } finally { who = was; } }
	static void clear() { ALL.clear(); who = null; }

	private static boolean small(PotzMob m) { return m != null && !m.spec.boss() && !(m instanceof Companion); }
	private static State of(LivingEntity t) {
		State s = ALL.computeIfAbsent(t, k -> new State()); long now = t.level().getGameTime(); if (now < s.at) { s.turns.clear(); s.lift = s.held = -9999; } s.room = Math.min(1, s.room + Math.max(0, now - s.at) / REST); s.at = now; return s;
	}
	/** Parte de un empujón de esa fuerza que todavía admite; lo que concede, lo gasta. */
	private static double spend(LivingEntity t, double force) { if (force <= 0) return 0; State s = of(t); double cost = force / FULL, part = Math.min(1, s.room / cost); s.room = Math.max(0, s.room - cost); return part < .08 ? 0 : part; }

	/** Empujón de una habilidad, ya con la resistencia contada. */
	static Vec3 soften(LivingEntity t, Vec3 v) {
		if (!(t instanceof Player) || who == null) return v; Config c = Config.get(); if (!small(who)) return who instanceof Companion ? v : v.scale(c.boss_push);
		double k = .5 * c.creature_push, h = Math.hypot(v.x, v.z), flat = Math.min(h * k, .55 * Math.max(1, c.creature_push)), up = t.onGround() ? Math.clamp(v.y * k, 0, HOP * Math.max(1, c.creature_push)) : 0; double part = spend(t, flat + up); if (part == 0) return Vec3.ZERO;
		return new Vec3(h < 1e-6 ? 0 : v.x / h * flat * part, up * part, h < 1e-6 ? 0 : v.z / h * flat * part);
	}
	/** Retroceso normal de un golpe. Cero: ni lo mueve ni lo frena. */
	public static double recoil(LivingEntity t, PotzMob by, double power) { if (!(t instanceof Player) || by instanceof Companion) return power; if (!small(by)) return power * Config.get().boss_push; double p = power * .7 * Config.get().creature_push; return p * spend(t, p); }

	/** Levitar: un saltito de tres cuartos de segundo y como mucho cada ocho. */
	static boolean lift(LivingEntity t) { if (!(t instanceof Player) || !small(who)) return true; State s = of(t); if (s.at - s.lift < 160) return false; s.lift = s.at; return true; }
	static boolean gentle(LivingEntity t) { return t instanceof Player && small(who); }
	/** Agarrarlo: una criatura corriente solo puede cada diez segundos. */
	static boolean seize(LivingEntity t, PotzMob m) { if (!(t instanceof Player) || !small(m)) return true; State s = of(t); if (s.at - s.held < 200) return false; s.held = s.at; return true; }

	/** Cuántas criaturas corrientes pueden atacar a la vez a un jugador. */
	public static int crowd(Level l) { int n = Config.get().attackers; return n > 0 ? n : switch (l.getDifficulty()) { case PEACEFUL, EASY -> 2; case NORMAL -> 3; case HARD -> 4; }; }
	/** Pide turno para atacar durante esos ticks. Sin turno, rodea y espera. */
	static boolean turn(LivingEntity t, PotzMob m, int ticks) {
		if (!(t instanceof Player) || !small(m)) return true; State s = of(t); s.turns.values().removeIf(end -> end < s.at); if (!s.turns.containsKey(m.getUUID()) && s.turns.size() >= crowd(t.level())) return false; s.turns.merge(m.getUUID(), s.at + ticks, Math::max); return true;
	}
	/** Respiro entre ataques según la dificultad: en fácil, casi el doble. */
	static double breath(Level l) { return !Config.get().difficulty_scaling ? 1 : l.getDifficulty() == Difficulty.HARD ? 1 : l.getDifficulty() == Difficulty.NORMAL ? 1.3 : 1.8; }
}
