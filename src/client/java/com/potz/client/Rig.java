package com.potz.client;

import com.potz.PotzMob;
import com.potz.Powers;
import net.minecraft.util.Mth;

/** Memoria de animación de una criatura: suaviza, retrasa y mezcla lo que llega del servidor. Se actualiza una vez por fotograma. */
final class Rig {
	/** Gestos de conjuro, deducidos de la ficha de la habilidad. */
	static final int THROW = 0, SKY = 1, SWEEP = 2, GROUND = 3, CALL = 4, CHANNEL = 5, BEAM = 6;

	private final Traits k;
	private float last = -1, clock, body, target, serverPhase = -1, wingClock;
	private boolean swung;
	float t, step, walk, fwd, side, vert, turn, look, nod, combat, asleep, stun, guard, rage, shift, hurt, spin, wing, glide, wake, dart;
	int cast, gesture, strikes; float castT, castW, wind = 14, strike = 1, hurtSide;
	float dying;

	Rig(Traits k) { this.k = k; }

	/** Movimiento a saltos con frenazo: cada {@code n} ticks avanza de golpe y se queda quieto. */
	static float tick(float x, float n) { if (n <= 0) return x; float b = Mth.floor(x / n), f = Math.min(1, (x / n - b) * 3.2f); return (b + f * f * (3 - 2 * f)) * n; }
	private static float near(float a, float b, float k) { return a + (b - a) * k; }

	void update(PotzMob e, float partial, float bodyRot, float yaw, float pitch, float swing, float deathTime) {
		float now = e.tickCount + partial, dt = this.last < 0 || now < this.last ? 0 : Math.min(now - this.last, 6); boolean fresh = this.last < 0 || now < this.last; this.last = now;
		int mood = e.mood(), phase = mood & 3; boolean still = (mood & 4) != 0, mimic = this.k.plan == Traits.Plan.MIMIC, statue = still && e.spec.is("statue"); int c = e.cast();
		if (statue) dt = 0; // piedra: ni respira
		float k3 = 1 - (float) Math.exp(-dt * .3f), k1 = 1 - (float) Math.exp(-dt * .12f), kw = 1 - (float) Math.exp(-dt * Mth.lerp(this.k.weight, .55f, .16f));
		// ---- fase del jefe: más rabia y más prisa; al cambiar, se transforma
		if (this.serverPhase < 0 || phase < this.serverPhase) { this.rage = phase / 2f; this.shift = 0; } else if (phase > this.serverPhase) this.shift = 1; this.serverPhase = phase; this.shift = Math.max(0, this.shift - dt / 48); this.rage = near(this.rage, phase / 2f, k1);
		// ---- velocidad propia, en bloques por tick y respecto a la mirada del cuerpo
		double dx = e.getX() - e.xo, dy = e.getY() - e.yo, dz = e.getZ() - e.zo; if (dx * dx + dz * dz > 9) dx = dz = dy = 0; float r = bodyRot * Mth.DEG_TO_RAD, sin = Mth.sin(r), cos = Mth.cos(r); if (deathTime > 0) dx = dy = dz = 0;
		this.fwd = near(this.fwd, (float) (-dx * sin + dz * cos), k3); this.side = near(this.side, (float) (-dx * cos - dz * sin), k3); this.vert = near(this.vert, (float) dy, k3);
		float spin = fresh || dt <= 0 ? 0 : Mth.wrapDegrees(bodyRot - this.body) / dt; this.body = bodyRot; this.turn = near(this.turn, Mth.clamp(spin / 14, -1, 1), k1 * 1.4f);
		float v = Mth.sqrt(this.fwd * this.fwd + this.side * this.side), pace = Math.max(Math.min(1, v * Mth.lerp(this.k.weight, 9, 13)), Math.min(.35f, Math.abs(this.turn) * .6f)); if (this.k.rooted) pace = 0; this.walk = near(this.walk, pace, k3);
		// el pie avanza lo que avanza el cuerpo: nada de patinar
		float run = 6.283f * Math.max(v, Math.abs(this.turn) * .05f) / (this.k.stride * Math.max(this.walk, .35f)); this.clock += dt * Math.min(run, 1.15f) * (this.fwd < -.02f ? -1 : 1); this.step = this.k.jerk > 0 ? tick(this.clock, .785f) : this.clock;
		this.target += dt * (1 + .45f * this.rage) * (mimic && still ? .3f : 1); this.t = tick(this.target, this.k.jerk);
		// ---- alas: planea si va deprisa sin subir
		float gliding = this.k.air && !this.k.insect && v > .16f && this.vert < .06f ? .5f + .5f * Mth.sin(this.target * .045f) : 0; this.glide = near(this.glide, gliding, k1); this.wingClock += dt * this.k.flap * (1 + .5f * this.rage + Math.max(0, this.vert) * 2 + (c == Powers.DASH ? .5f : 0)); this.wing = this.wingClock;
		// ---- mirada con inercia: los autómatas miran a tirones y los nerviosos dan respingos
		if (fresh) { this.look = yaw; this.nod = pitch; } this.look = near(this.look, yaw, kw); this.nod = near(this.nod, pitch, kw); int beat = Mth.floor(this.target / 13); this.dart = near(this.dart, this.k.skittish && (beat * 7919 + e.getId() * 31 & 3) == 0 ? ((beat * 104729 & 1) == 0 ? .5f : -.5f) : 0, 1 - (float) Math.exp(-dt * .9f));
		// ---- habilidad: al acabar se sigue la inercia mientras se desvanece
		if (c != 0) {
			if (c != this.cast || this.castW < 1) { this.cast = c; Powers.Power p = e.casting(); this.wind = p == null || p.style() != c ? 14 : Math.max(3, p.windup()); this.gesture = p == null ? THROW : gesture(p, e.spec.powers().indexOf(p)); }
			this.castT = e.castTicks + partial; this.castW = 1;
		} else if (this.cast != 0) { this.castT += dt; this.castW -= dt / (this.cast == Powers.DASH ? 12 : 9); if (this.castW <= 0) { this.castW = 0; this.cast = 0; } }
		// ---- golpe cuerpo a cuerpo: reloj propio, más largo cuanto más pesa
		if (swing > 0 && !this.swung) { this.strikes++; this.strike = 0; } this.swung = swing > 0; if (this.strike < 1) this.strike = Math.min(1, this.strike + dt / Mth.lerp(this.k.weight, 8, 15));
		if (e.isAggressive() || c != 0 || swing > 0) this.wake = 60; else this.wake = Math.max(0, this.wake - dt); this.combat = near(this.combat, this.wake > 0 ? 1 : 0, k1);
		this.asleep = near(this.asleep, still && mimic ? 1 : 0, fresh ? 1 : k3); this.stun = near(this.stun, still && !mimic && !statue ? 1 : 0, k3); this.guard = near(this.guard, (mood & 8) != 0 ? 1 : 0, 1 - (float) Math.exp(-dt * .45f));
		if (e.hurtTime > 0 && this.hurt <= .05f) this.hurtSide = (e.tickCount & 1) == 0 ? 1 : -1; this.hurt = e.hurtTime > 0 && deathTime == 0 ? Mth.sin(Math.max(0, e.hurtTime - partial) / 10 * Mth.PI * .9f) : near(this.hurt, 0, k3);
		this.spin += dt * (.05f + .2f * this.castW + .07f * this.rage + .15f * this.shift); this.dying = deathTime <= 0 ? 0 : Math.min(1, deathTime / (e.spec.boss() ? PotzMob.BOSS_DEATH : 20));
	}

	/** Lanzar, clamar al cielo, barrer, golpear el suelo, invocar o canalizar, según alcance, espera y duración. */
	private static int gesture(Powers.Power p, int i) { return p.windup() >= 26 ? CHANNEL : p.cooldown() >= 320 && p.max() > 18 ? CALL : p.max() <= 14 ? GROUND : p.min() >= 2 ? i % 2 == 0 ? THROW : BEAM : i % 4 == 0 ? THROW : i % 4 == 1 ? SKY : i % 4 == 2 ? SWEEP : BEAM; }
}
