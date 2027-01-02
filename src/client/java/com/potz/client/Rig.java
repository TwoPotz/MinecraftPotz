package com.potz.client;

import com.potz.PotzMob;
import com.potz.Powers;
import net.minecraft.util.Mth;

/** Memoria de animación de una criatura: suaviza, retrasa y mezcla lo que llega del servidor. Se actualiza una vez por fotograma. */
final class Rig {
	/** Gestos de conjuro, deducidos de la ficha de la habilidad. */
	static final int THROW = 0, SKY = 1, SWEEP = 2, GROUND = 3, CALL = 4, CHANNEL = 5, BEAM = 6;

	private final Traits k;
	private double last = Double.NEGATIVE_INFINITY; private float clock, body, target, serverPhase = -1, wingClock;
	private boolean swung;
	float t, step, walk, fwd, side, vert, turn, look, nod, combat, asleep, stun, guard, rage, shift, hurt, spin, wing, glide, wake, dart, gallop;
	int cast, gesture, strikes; float castT, castW, wind = 14, strike = 1, hurtSide;
	float dying;
	/** Fases acumuladas: multiplicar el tiempo por un ritmo que cambia hacía dar vueltas de golpe a colas y campanas al entrar en combate. */
	float tailP, bellP, veinP, hangP, glowP, bodyYaw, rise; private double drawn;

	/** Lo que se giró cada punta para no hundirse, y cuánto se acerca este fotograma a la corrección nueva: recalcularla suelta hacía saltar tentáculos y faldas de un lado al otro. */
	float[] fix; float ease = 1;
	/** Zancada más larga cuando el cuerpo corre más de lo que dan las patas. */
	float span = 1; private float beat; private int foot;

	/** Jefes: tronco que sigue tarde a la cabeza, telas y colas con muelle amortiguado, calma entre golpes y llegada a la arena (1 encogido, 0 en pie). */
	float trunk, trailT, trailF, calm, poiseP, arrive; private float velT, velF;
	/** El gesto anterior se desvanece mientras empieza el siguiente. */
	int was, wasGesture; float wasT, wasW, wasWind;

	Rig(Traits k) { this.k = k; }

	private static float near(float a, float b, float k) { return a + (b - a) * k; }

	/** Ticks del mundo desde que se abrió; con la fracción del fotograma da una hora que nunca retrocede. */
	private static long ticks;
	static void register() { net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_LEVEL_TICK.register(l -> { if (l.tickRateManager().runsNormally()) ticks++; }); }
	static double clock(float partial) { return ticks + (double) partial; }

	/**
	 * @param time hora de este fotograma. Un minimapa, las sombras u otro mod pueden pedir la misma criatura varias veces por fotograma y con otra fracción de tick: antes cada petición hacía avanzar las patas
	 * (iban al doble y temblando). Ahora solo cuenta la primera; si la hora no avanza, la postura tampoco.
	 */
	void update(PotzMob e, double time, float partial, float bodyRot, float yaw, float pitch, float swing, float deathTime) {
		boolean fresh = this.last < time - 200 || this.last > time + 40; float now = e.tickCount + partial, real, dt = fresh ? 0 : (float) Math.clamp(time - this.last, 0, 6); if (dt <= 0 && !fresh) return; this.last = time; real = dt; this.ease = fresh ? 1 : 1 - (float) Math.exp(-dt * .3f);
		int mood = e.mood(), phase = mood & 3; boolean still = (mood & 4) != 0, mimic = this.k.plan == Traits.Plan.MIMIC, statue = still && e.spec.is("statue"); int c = e.cast();
		if (statue) dt = 0; // piedra: ni respira
		float k3 = 1 - (float) Math.exp(-dt * .3f), k1 = 1 - (float) Math.exp(-dt * .12f), kw = 1 - (float) Math.exp(-dt * Mth.lerp(this.k.weight, .14f, .07f)), kv = 1 - (float) Math.exp(-dt * .18f);
		// ---- el cuerpo gira con inercia y la cabeza conserva su rumbo; los escalones se suben sin saltos
		if (fresh) this.bodyYaw = bodyRot; else { float most = dt * Mth.lerp(this.k.weight, 20, 11); this.bodyYaw += Mth.clamp(Mth.wrapDegrees(bodyRot - this.bodyYaw) * (1 - (float) Math.exp(-dt * Mth.lerp(this.k.weight, .28f, .15f))), -most, most); } // media vuelta también se da, no se salta
		yaw = Mth.wrapDegrees(yaw + bodyRot - this.bodyYaw); bodyRot = this.bodyYaw;
		double y = Mth.lerp(partial, e.yo, e.getY()); if (fresh || deathTime > 0 || !e.onGround() || Math.abs(y - this.drawn) > 1.6) this.drawn += (y - this.drawn) * (fresh || Math.abs(y - this.drawn) > 1.6 ? 1 : 1 - Math.exp(-real * .9)); else this.drawn += (y - this.drawn) * (1 - Math.exp(-real * .38)); this.rise = (float) (this.drawn - y);
		// ---- fase del jefe: más rabia y más prisa; al cambiar, se transforma
		if (this.serverPhase < 0 || phase < this.serverPhase) { this.rage = phase / 2f; this.shift = 0; } else if (phase > this.serverPhase) this.shift = 1; this.serverPhase = phase; this.shift = Math.max(0, this.shift - dt / 48); this.rage = near(this.rage, phase / 2f, k1);
		// ---- velocidad propia, en bloques por tick y respecto a la mirada del cuerpo
		double dx = e.getX() - e.xo, dy = e.getY() - e.yo, dz = e.getZ() - e.zo; if (dx * dx + dz * dz > 9) dx = dz = dy = 0; float r = bodyRot * Mth.DEG_TO_RAD, sin = Mth.sin(r), cos = Mth.cos(r); if (deathTime > 0) dx = dy = dz = 0;
		this.fwd = near(this.fwd, (float) (-dx * sin + dz * cos), kv); this.side = near(this.side, (float) (-dx * cos - dz * sin), kv); this.vert = near(this.vert, (float) dy, kv);
		float spin = fresh || dt <= 0 ? 0 : Mth.wrapDegrees(bodyRot - this.body) / dt; if (fresh || dt > 0) this.body = bodyRot; this.turn = near(this.turn, Mth.clamp(spin / 14, -1, 1), k1 * 1.4f);
		float v = Mth.sqrt(this.fwd * this.fwd + this.side * this.side), pace = Math.max(Math.min(1, v * Mth.lerp(this.k.weight, 9, 13)), Math.min(.35f, Math.max(0, Math.abs(this.turn) - .12f) * .6f)); if (this.k.rooted) pace = 0; this.walk = near(this.walk, pace, kv);
		// el pie sigue al cuerpo hasta donde da su pierna; a partir de ahí alarga el paso en vez de correr más, y el ritmo cambia poco a poco
		float run = 6.283f * Math.max(v, Math.max(0, Math.abs(this.turn) - .12f) * .05f) / (this.k.stride * Math.max(this.walk, .35f)); this.gallop = near(this.gallop, Mth.clamp((v - .24f) / .12f, 0, 1), k1); this.span = near(this.span, Mth.clamp(run / this.k.cadence, 1, 1.3f), k1); this.beat = near(this.beat, Math.min(run, this.k.cadence) * (this.fwd < -.02f ? -1 : 1), k1 * 1.5f); float sp = (float) com.potz.Config.get().animation_speed; this.clock += dt * sp * this.beat; this.step = this.clock; this.tread(e);
		this.target += dt * sp * (.64f + .14f * this.rage) * (mimic && still ? .3f : 1); this.t = this.target;
		this.follow(e, now, dt, k1, fresh);
		// ---- alas: planea si va deprisa sin subir
		float gliding = this.k.air && !this.k.insect && v > .16f && this.vert < .06f ? .5f + .5f * Mth.sin(this.target * .045f) : 0; this.glide = near(this.glide, gliding, k1); this.wingClock += dt * sp * this.k.flap * (.72f + .18f * this.rage + Math.min(.4f, Math.max(0, this.vert) * 1.2f) + (c == Powers.DASH ? .2f : 0)); this.wing = this.wingClock;
		// ---- mirada con inercia: los nerviosos dan respingos
		if (fresh) { this.look = yaw; this.nod = pitch; } this.look = near(this.look, yaw, kw); this.nod = near(this.nod, pitch, kw); int beat = Mth.floor(this.target / 34); this.dart = near(this.dart, this.k.skittish && (beat * 7919 + e.getId() * 31 & 3) == 0 ? ((beat * 104729 & 1) == 0 ? .24f : -.24f) : 0, 1 - (float) Math.exp(-dt * .09f));
		// ---- habilidad: al acabar se sigue la inercia mientras se desvanece
		if (c != 0) {
			if (c != this.cast || this.castW < 1) { if (this.cast != 0) { this.was = this.cast; this.wasGesture = this.gesture; this.wasT = this.castT; this.wasW = this.castW; this.wasWind = this.wind; } this.cast = c; Powers.Power p = e.casting(); this.wind = p == null || p.style() != c ? 14 : Math.max(3, e.windup(p)); this.gesture = p == null ? THROW : gesture(p, e.spec.powers().indexOf(p)); }
			this.castT = e.castTicks + partial; this.castW = 1;
		} else if (this.cast != 0) { this.castT += dt; this.castW -= dt / (this.k.boss ? 22 : this.cast == Powers.DASH ? 18 : Mth.lerp(this.k.weight, 14, 20)); if (this.castW <= 0) { this.castW = 0; this.cast = 0; } }
		// ---- golpe cuerpo a cuerpo: el impacto dibujado, a la mitad del reloj, cae en el tick en que el servidor hace daño
		if (swing > 0 && !this.swung) { this.strikes++; this.strike = 0; } this.swung = swing > 0; if (this.strike < 1) this.strike = Math.min(1, this.strike + dt / (e.spec.beat() * (this.strike < .5f ? 2 : 3.2f)));
		if (e.isAggressive() || c != 0 || swing > 0) this.wake = 60; else this.wake = Math.max(0, this.wake - dt); this.combat = near(this.combat, this.wake > 0 ? 1 : 0, k1);
		this.asleep = near(this.asleep, still && mimic ? 1 : 0, fresh ? 1 : k3); this.stun = near(this.stun, still && !mimic && !statue ? 1 : 0, k3); this.guard = near(this.guard, (mood & 8) != 0 ? 1 : 0, 1 - (float) Math.exp(-dt * (this.k.boss ? .26f : .45f)));
		if (e.hurtTime > 0 && this.hurt <= .05f) this.hurtSide = (e.tickCount & 1) == 0 ? 1 : -1; this.hurt = e.hurtTime > 0 && deathTime == 0 ? Mth.sin(Math.max(0, e.hurtTime - partial) / 10 * Mth.PI * .9f) : near(this.hurt, 0, k3);
		this.tailP += dt * (.055f + .02f * this.rage + .02f * this.combat); this.bellP += dt * (.09f + .06f * this.walk); this.veinP += dt * (.026f + .012f * this.rage); this.hangP += dt * (.5f + .1f * this.rage); this.glowP += dt * (.07f + .06f * this.rage);
		this.spin += dt * (.035f + .06f * this.castW + .025f * this.rage + .05f * this.shift); this.dying = deathTime <= 0 ? 0 : Math.min(1, deathTime / (e.spec.boss() ? PotzMob.BOSS_DEATH : 20));
	}

	/** Los pesados levantan polvo cada vez que apoyan un pie. */
	private void tread(PotzMob e) {
		int n = Mth.floor(this.clock / Mth.PI); if (n == this.foot) return; this.foot = n; if (this.k.weight < .42f || this.k.air || this.walk < .4f || !e.onGround() || e.isNoAi() || this.k.plan != Traits.Plan.BIPED && this.k.plan != Traits.Plan.QUAD && this.k.plan != Traits.Plan.CHESS && this.k.plan != Traits.Plan.IDOL) return;
		var l = e.level(); var b = l.getBlockState(e.getOnPos()); if (b.isAir()) return; float r = e.getBbWidth() * .3f, a = this.body * Mth.DEG_TO_RAD; int s = (n & 1) == 0 ? 1 : -1; double x = e.getX() - Mth.cos(a) * r * s, z = e.getZ() - Mth.sin(a) * r * s; var p = new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, b); for (int i = 0; i < 3 + 7 * this.k.weight; i++) { double t = l.getRandom().nextDouble() * Math.PI * 2; l.addParticle(p, x + Math.cos(t) * r * .5, e.getY() + .1, z + Math.sin(t) * r * .5, Math.cos(t) * .12, .08, Math.sin(t) * .12); }
	}

	private void follow(PotzMob e, float now, float dt, float k1, boolean fresh) {
		if (fresh) { this.trunk = this.look; this.trailT = this.trailF = this.velT = this.velF = 0; } this.trunk = near(this.trunk, this.look, k1 * .8f);
		float w = Mth.lerp(this.k.weight, .32f, .2f); for (float q = dt; q > 0; q -= .5f) { float h = Math.min(q, .5f); this.velT += ((this.turn - this.trailT) * w - this.velT) * w * h; this.trailT += this.velT * h; this.velF += ((this.fwd - this.trailF) * w - this.velF) * w * h; this.trailF += this.velF * h; }
		boolean busy = this.cast != 0 || this.strike < 1 || this.walk > .25f || this.stun > .1f || this.guard > .1f || this.shift > 0; this.calm = near(this.calm, busy ? 0 : 1, k1 * (busy ? 1.2f : .5f));
		this.poiseP += dt * Mth.lerp(this.k.weight, .05f, .032f) * (.85f + .3f * this.k.seed) * (1 + .25f * this.rage); this.arrive = !this.k.boss || e.isNoAi() ? 0 : 1 - Mth.clamp(now / 50, 0, 1);
		if (this.was != 0) { this.wasT += dt; this.wasW -= dt / 10; if (this.wasW <= 0) { this.wasW = 0; this.was = 0; } }
	}

	/** Lanzar, clamar al cielo, barrer, golpear el suelo, invocar o canalizar, según alcance, espera y duración. */
	private static int gesture(Powers.Power p, int i) { return p.windup() >= 26 ? CHANNEL : p.cooldown() >= 320 && p.max() > 18 ? CALL : p.max() <= 14 ? GROUND : p.min() >= 2 ? i % 2 == 0 ? THROW : BEAM : i % 4 == 0 ? THROW : i % 4 == 1 ? SKY : i % 4 == 2 ? SWEEP : BEAM; }
}
