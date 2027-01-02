package com.potz.client;

import com.potz.Potz;
import com.potz.Powers;
import com.potz.Spec;
import com.potz.client.Traits.Plan;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/**
 * Animación de todas las criaturas. {@link Skeleton} pone los huesos, {@link Traits} dice qué clase de cuerpo es y {@link Rig} recuerda
 * velocidades, fase y tiempos; aquí se traducen a giros. Signos: x negativo levanta un brazo o adelanta una pierna, x positivo
 * inclina el tronco adelante, y positivo gira a su derecha, z positivo abre el lado derecho. Las piezas que falten son {@link #NONE}.
 */
public class PotzModel extends EntityModel<PotzState> {
	/** Pieza ausente: se puede girar sin que pase nada. */
	private static final ModelPart NONE = new ModelPart(List.of(), Map.of());
	private static final float PI = Mth.PI, TAU = Mth.TWO_PI;

	/** Piezas que cuelgan y se mecen: prefijo, amplitud x, y, z, ritmo, desfase entre hermanas y arrastre al moverse. */
	private record Sway(String of, float x, float y, float z, float rate, float gap, float drag) { }
	private static final Sway[] SWAYS = {
		new Sway("tent", .2f, 0, .15f, .1f, 1.25f, .8f), new Sway("ten", .16f, .1f, .16f, .09f, 1.6f, .4f), new Sway("snake|sn", .2f, .1f, .2f, .13f, 1.7f, .6f), new Sway("snh|sh", .22f, 0, .22f, .17f, 2.1f, .6f), new Sway("vine|vin|mx", .07f, 0, .12f, .08f, 1.3f, .6f), new Sway("tr", .13f, 0, .1f, .07f, -.7f, .4f), new Sway("hr|lau", .1f, 0, .1f, .08f, 1.1f, .6f),
		new Sway("ant", .16f, 0, .12f, .19f, 1.1f, .7f), new Sway("ear[rl]?", .1f, 0, .1f, .11f, 2f, .4f), new Sway("plume", .06f, 0, .04f, .1f, .5f, .8f), new Sway("crest", .1f, 0, .05f, .14f, .6f, .8f), new Sway("leaf", .09f, 0, .04f, .06f, 1.26f, 0), new Sway("fr|fri", .06f, 0, .08f, .09f, 1.2f, .4f), new Sway("lg[rl]", .12f, 0, .05f, .12f, 1.3f, 1.2f), new Sway("tf", .05f, .06f, .05f, .1f, .5f, .3f),
		new Sway("blade", .03f, 0, .05f, .12f, .5f, .5f), new Sway("cap[bc]?", .2f, 0, .22f, .15f, 1.7f, .7f), new Sway("hood", 0, .12f, 0, .07f, 0, 0), new Sway("fin|tfin", 0, .22f, .1f, .16f, 0, .3f), new Sway("wv", .12f, 0, .1f, .22f, 1.4f, 0), new Sway("xa", .16f, .06f, .14f, .08f, 1.5f, .2f), new Sway("lamp|lantern|censer|doll", .16f, 0, .16f, .1f, 1.4f, .9f), new Sway("net|sash|banner|page|collar", .05f, 0, .04f, .09f, 0, .3f),
		new Sway("lost", .08f, 0, .08f, .1f, 0, .5f), new Sway("drip", .05f, .1f, .05f, .09f, 0, .3f), new Sway("cross", .06f, .05f, .1f, .09f, 0, 0), new Sway("arm", .1f, 0, .1f, .07f, 1.6f, .5f), new Sway("headr", .1f, .12f, .05f, .08f, 0, 0), new Sway("headl", .1f, .12f, .05f, .071f, 1.8f, 0), new Sway("nk|nkhead[rl]|nk[rl]|dog", .08f, .03f, .1f, .075f, 1.4f, 0), new Sway("crown|aura", .02f, .04f, .03f, .08f, 0, 0), new Sway("stalk|palp[rl]", .12f, 0, .12f, .13f, 1.6f, .3f), new Sway("crow|bird|little", 0, .3f, .04f, .06f, 1.9f, 0)};
	private record Dangler(ModelPart part, Sway sway, int i, float at, int hang) { }

	final Traits traits;
	private final ModelPart spine, waist, body, torso, head, jaw, abdomen, cape, skirt, skirt2, weapon, orbit, sting, key, tilt, globe, lid, gun, pole, wheel;
	/** Pares derecha-izquierda: brazo, antebrazo, pierna, espinilla, ala y sus tramos. */
	private final ModelPart[] arm, fore, thigh, shin, wing, wing1, wing2;
	private final ModelPart[] legs, legb, necks, tails, segs, chain, shards, rays, fangs, ghosts, bigs, veins, jaws, crawl;
	private final Dangler[] danglers;
	private final float half, segLen, armK, top, sole; private final float[] bent;
	private final boolean gear, knees, coiled, sideKey;
	/** Punta que no debe hundirse y la articulación que la levanta (eje z primero en las alas); {@code dead}: solo al caer muerto. */
	private record Tip(ModelPart joint, Reach at, boolean z, float max, boolean dead) { }
	/** Lo que pisa y lo que sostiene el cuerpo entero. */
	private final Reach[] feet, trunk; private final Reach hem; private final Tip[] tips; private final Map<ModelPart, Reach> pieces = new HashMap<>();
	private float lift; private boolean dead; private Rig rig;

	public PotzModel(ModelPart root, Spec spec) {
		super(root); Skeleton k = new Skeleton(spec.look()); this.traits = new Traits(spec, k); Map<String, ModelPart> m = new HashMap<>();
		for (Skeleton.Node n : k.nodes.values()) m.put(n.name, (n.up == null ? root : m.get(n.up.name)).getChild(n.name));
		this.spine = p(m, "spine"); this.waist = p(m, "waist"); this.body = p(m, "body"); this.torso = p(m, "torso"); boolean carried = k.has("head") && under(k.get("head"), "forearm|_arm"); this.head = carried ? NONE : p(m, "head"); this.jaw = p(m, "jaw"); this.abdomen = p(m, "abdomen"); this.cape = p(m, "cape"); this.skirt = p(m, "skirt"); this.skirt2 = p(m, "skirt2"); this.weapon = p(m, "weapon"); this.orbit = p(m, "orbit"); this.sting = p(m, "sting"); this.key = p(m, "key"); this.tilt = p(m, "tilt"); this.globe = p(m, "globe"); this.lid = p(m, "lid"); this.gun = p(m, "gun"); this.pole = p(m, "pole"); this.wheel = p(m, "wheel");
		this.arm = pair(m, "right_arm", "left_arm"); this.fore = pair(m, "right_forearm", "left_forearm"); this.thigh = pair(m, "right_leg", "left_leg"); this.shin = pair(m, "right_shin", "left_shin"); this.wing = pair(m, "wing_r", "wing_l"); this.wing1 = pair(m, "wing_r1", "wing_l1"); this.wing2 = pair(m, "wing_r2", "wing_l2");
		this.legs = row(m, "leg", 8); this.legb = new ModelPart[8]; for (int i = 0; i < 8; i++) this.legb[i] = m.getOrDefault("leg" + i + "b", m.containsKey("leg" + i + "m") ? m.get("leg" + i + "m") : m.getOrDefault("legb" + i / 2 + (i % 2 == 0 ? "-1" : "1"), NONE));
		this.tails = row(m, "tail", 5); this.segs = row(m, "seg", 8); this.chain = row(m, "n", 6); this.shards = row(m, "shard", 8); this.rays = row(m, "ray", 12); this.fangs = row(m, "fang", 4); this.ghosts = new ModelPart[] {p(m, "ghost"), p(m, "ghostb")}; this.bigs = row(m, "big", 4); this.veins = row(m, "vein", 3); this.jaws = named(k, m, "jaw[a-z0-9]*"); this.crawl = named(k, m, "lg\\d-?1");
		List<ModelPart> nk = new ArrayList<>(); if (k.has("head") && !carried) for (Skeleton.Node n = k.get("head").up; n != null; n = n.up) if (n.name.startsWith("n") && !n.name.matches("n\\d")) nk.add(m.get(n.name)); this.necks = nk.toArray(new ModelPart[0]);
		List<Dangler> d = new ArrayList<>(); for (Skeleton.Node n : k.nodes.values()) for (Sway s : SWAYS) if (n.name.matches("(" + s.of + ")(-?\\d+)?(x\\d+)?f?") && !nk.contains(m.get(n.name))) { String[] q = n.name.replaceAll("^\\D*|f$", "").split("x"); int i = (q[0].isEmpty() ? 0 : Integer.parseInt(q[0])) + (n.name.contains("-") ? 2 : 0), link = q.length > 1 ? Integer.parseInt(q[1]) : n.name.endsWith("f") ? 1 : 0; d.add(new Dangler(m.get(n.name), s, i, i * s.gap + link * .8f, n.hi[1] - n.lo[1] < Math.max(n.hi[0] - n.lo[0], n.hi[2] - n.lo[2]) ? 0 : n.hang())); break; } this.danglers = d.toArray(new Dangler[0]);
		Skeleton.Node b = k.get("body"), a = k.get("right_arm"); org.joml.Quaternionf held = new org.joml.Quaternionf(); float raise = a == null ? 0 : (float) Math.acos(Mth.clamp(a.world.getNormalizedRotation(held).transform(new org.joml.Vector3f(0, 1, 0)).y, -1, 1));
		this.half = b != null && b.solid() ? (b.hi[0] - b.lo[0]) / 2 : 6; this.segLen = k.has("seg1") ? k.get("seg1").z() - k.get("seg0").z() : 8; this.armK = raise > 2 ? .15f : raise > 1.2f || a != null && a.solid() && a.lo[2] < -12 ? .4f : 1; this.gear = k.has("orbit") && !k.has("shard0"); this.knees = k.has("right_shin"); this.coiled = k.has("coil0"); this.sideKey = k.has("key") && k.get("key").lo[0] >= 0; float hi = 24; for (Skeleton.Node n : k.nodes.values()) if (n.solid()) hi = Math.min(hi, n.y() + (n.hang() < 0 ? n.lo[1] : 0)); this.top = 24 - hi;
		this.bent = new float[] {this.fore[0].xRot, this.fore[1].xRot, this.shin[0].xRot, this.shin[1].xRot};
		// ---- puntos de apoyo y puntas
		boolean snake = this.traits.plan == Plan.SERPENT; this.feet = reach(k, m, snake ? "seg\\d|coil\\d" : "(right|left)_(leg|shin).*|leg.*|ro-?\\d+", false, "-"); float sole = -999; for (Reach r : this.feet) sole = Math.max(sole, r.rest); this.sole = sole; this.trunk = reach(k, m, "body|torso|head|abdomen", false, "-"); 
		this.hem = k.has("skirt") ? tip(k, m, k.has("skirt2") ? "skirt2" : "skirt", true, "bolt.*|orbit") : null; List<Tip> tips = new ArrayList<>(); String weapon = k.has("weapon") && under(k.get("weapon"), "left_(fore)?arm") ? "left_arm" : "right_arm", nape = this.necks.length > 0 ? k.nodes.keySet().stream().filter(n -> m.get(n) == this.necks[this.necks.length - 1]).findFirst().get() : "head";
		for (String n : k.nodes.keySet()) {
			if (n.matches("(right|left)_(fore)?arm")) this.watch(tips, k, m, n.replace("fore", ""), n, "weapon|(right|left)_forearm", false, 1.6f, false);
			else if (n.equals("weapon")) { this.watch(tips, k, m, n, n, "-", false, 1.3f, false); if (k.has(weapon)) this.watch(tips, k, m, weapon, n, "-", false, 1.2f, false); }
			else if (n.matches("wing_[rl]\\d?")) this.watch(tips, k, m, n.substring(0, 6), n, "wing_.\\d", true, 1.2f, false); else if (n.matches("tail\\d") && k.has("tail0")) this.watch(tips, k, m, "tail0", n, "tail\\d", false, 1, false); else if (n.equals("cape")) this.watch(tips, k, m, n, n, "-", false, 1.4f, false);
			else if (this.traits.plan != Plan.WORM && !carried && (n.equals("head") || n.matches("jaw.*") && k.get(n).up == k.get("head"))) { this.watch(tips, k, m, nape, n, "(?!fang).*", false, .8f, false); if (n.equals("head")) this.watch(tips, k, m, nape, n, "(tent|tr|ray|shard|aura|sn|cor|pet|hr|lau|fr).*", false, .9f, true); }
			else if (swings(d, m.get(n))) { Skeleton.Node top = k.get(n); while (top.up != null && swings(d, m.get(top.up.name))) top = top.up; Reach r = tip(k, m, n, false, "-"); if (r != null && r.rest > 12) tips.add(new Tip(m.get(top.name), r, false, 1.3f, false)); } // tentáculos, trompas y hojas que casi tocan el suelo
		} this.tips = tips.toArray(new Tip[0]);
		if (this.traits.end == Traits.End.CRUMBLE) for (String n : k.nodes.keySet()) if (n.matches("(right|left)_(arm|leg)|head|wing_[rl]|cape|torso|body|skirt|shard\\d|neck")) this.pieces.put(m.get(n), tip(k, m, n, true, "-"));
	}
	private void watch(List<Tip> to, Skeleton k, Map<String, ModelPart> m, String joint, String what, String skip, boolean z, float max, boolean dead) { Reach r = tip(k, m, what, true, skip); if (r != null) to.add(new Tip(m.get(joint), r, z, max, dead)); }
	private static boolean swings(List<Dangler> d, ModelPart p) { for (Dangler q : d) if (q.part == p) return true; return false; }
	private static boolean under(Skeleton.Node n, String what) { for (Skeleton.Node u = n.up; u != null; u = u.up) if (u.name.matches(".*(" + what + ")")) return true; return false; }
	private static ModelPart[] named(Skeleton k, Map<String, ModelPart> m, String regex) { return k.nodes.keySet().stream().filter(n -> n.matches(regex)).map(m::get).toArray(ModelPart[]::new); }
	private Reach tip(Skeleton k, Map<String, ModelPart> m, String name, boolean whole, String skip) { List<ModelPart> path = new ArrayList<>(); for (Skeleton.Node n = k.get(name); n != null; n = n.up) path.addFirst(m.get(n.name)); path.addFirst(this.root); List<org.joml.Vector3f> c = k.corners(k.get(name), whole, skip); return c.isEmpty() ? null : new Reach(path.toArray(new ModelPart[0]), c); }
	private Reach[] reach(Skeleton k, Map<String, ModelPart> m, String regex, boolean whole, String skip) { return k.nodes.keySet().stream().filter(n -> n.matches(regex)).map(n -> this.tip(k, m, n, whole, skip)).filter(java.util.Objects::nonNull).toArray(Reach[]::new); }
	private static ModelPart p(Map<String, ModelPart> m, String n) { return m.getOrDefault(n, NONE); }
	private static ModelPart[] pair(Map<String, ModelPart> m, String r, String l) { return new ModelPart[] {p(m, r), p(m, l)}; }
	/** Piezas numeradas hasta la última que exista. */
	private static ModelPart[] row(Map<String, ModelPart> m, String n, int max) { int c = 0; for (int i = 0; i < max; i++) if (m.containsKey(n + i)) c = i + 1; ModelPart[] r = new ModelPart[c]; for (int i = 0; i < c; i++) r[i] = p(m, n + i); return r; }

	static ModelLayerLocation layer(String id) { return new ModelLayerLocation(Potz.id(id), "main"); }
	static LayerDefinition load(String id) { return new Skeleton(id).layer(); }

	// ---------------------------------------------------------------- utilidades
	private static float sm(float x) { x = Mth.clamp(x, 0, 1); return x * x * (3 - 2 * x); }
	/** Sube con un poco de rebote. */
	private static float snap(float x) { x = Mth.clamp(x, 0, 1); return 1 + 2.2f * (x - 1) * (x - 1) * (x - 1) + 1.2f * (x - 1) * (x - 1); }
	/** Joroba suave: sale de 0, llega a 1 a la mitad y vuelve a 0. */
	private static float bump(float x) { x = sm(x); return 4 * x * (1 - x); }
	private static float sin(float x) { return Mth.sin(x); }
	private static float cos(float x) { return Mth.cos(x); }
	private static void rot(ModelPart p, float x, float y, float z) { p.xRot += x; p.yRot += y; p.zRot += z; }
	private static void size(ModelPart p, float x, float y, float z) { p.xScale *= x; p.yScale *= y; p.zScale *= z; }

	/** Brazo i (0 derecho): x lo levanta si es negativo; in lo cruza delante; out lo abre; elbow dobla el codo. */
	private void arm(int i, float x, float in, float out, float elbow) { int s = i == 0 ? 1 : -1; rot(this.arm[i], x * this.armK, -s * in, s * out * this.armK); this.fore[i].xRot -= elbow; }
	private void arms(float x, float in, float out, float elbow) { this.arm(0, x, in, out, elbow); this.arm(1, x, in, out, elbow); }
	/** Alas: up las alza, back las pliega hacia atrás; las puntas siguen con retraso. */
	private void wings(float up, float back) { for (int i = 0; i < 2; i++) { int s = i == 0 ? 1 : -1; rot(this.wing[i], 0, s * back, s * up); rot(this.wing2[i], 0, s * back * .5f, s * up * .4f); rot(this.wing1[i], 0, s * back * .3f, s * up * .4f); } }
	/** Agacha o levanta la cabeza repartiendo el giro por el cuello. */
	private void nod(float x) { if (this.necks.length == 0) { this.head.xRot += x; return; } for (ModelPart n : this.necks) n.xRot += x * .55f / this.necks.length; this.head.xRot += x * .45f; }
	private void turn(float y) { if (this.necks.length == 0) { this.head.yRot += y; return; } for (ModelPart n : this.necks) n.yRot += y * .5f / this.necks.length; this.head.yRot += y * .5f; }
	private void gape(float v) { if (this.traits.plan == Plan.MIMIC) this.head.xRot -= v * .55f; else for (ModelPart j : this.jaws) j.xRot += v * .75f; this.lid.xRot -= v * 1.1f; if (this.fangs.length == 4) { this.fangs[0].xRot -= v * .8f; this.fangs[1].xRot += v * .8f; this.fangs[2].yRot += v * .5f; this.fangs[3].yRot -= v * .5f; } }
	/** Inclina el tronco según el cuerpo: adelante si es positivo; atrás (o a dos patas) si es negativo. */
	private void bend(float v) {
		switch (this.traits.plan) {
			case QUAD, MIMIC -> { if (v < 0) { this.spine.xRot += v; this.nod(-v * .5f); } else this.nod(v * .5f); }
			case WORM, PLANT -> { for (ModelPart n : this.chain) n.xRot += v / this.chain.length; }
			case SERPENT -> { if (v < 0) this.rear(-v); else this.head.xRot += v * .4f; }
			case SPIDER -> { this.spine.xRot += v * .55f; this.waist.xRot += v * .5f; }
			case CHESS, IDOL -> this.spine.xRot += v * .4f;
			default -> this.spine.xRot += v;
		}
	}
	/** Yergue la parte delantera de una serpiente: con cuello, lo estira; sin él, levanta los primeros tramos ({@link #plant} apoya el resto). */
	private void rear(float v) {
		if (this.necks.length > 1) { int n = this.necks.length; this.necks[n - 1].xRot -= v * .75f; this.necks[0].xRot += v * .45f; this.head.xRot += v * .3f; return; }
		if (this.segs.length < 4) return; float a = Math.min(1.1f, v * 1.3f); this.segs[0].xRot -= a; this.segs[1].xRot -= a * .25f; this.segs[2].xRot += a * .55f; this.segs[3].xRot += a * .7f; this.root.z -= this.segLen * .4f * a;
	}
	/** Estocada: el cuerpo entero, o solo el cuello si está enroscada. */
	private void lunge(float z) { if (!this.coiled) { this.root.z -= z; if (this.necks.length < 2) return; z *= .5f; } int n = this.necks.length; if (n > 0) { this.necks[n - 1].xRot += z * .07f; this.head.xRot -= z * .05f; } }
	/** Encoge las piernas; {@link #plant} baja luego el cuerpo hasta que el pie apoya. */
	private void crouch(float v) { for (int i = 0; i < 2; i++) { this.thigh[i].xRot -= v * (this.knees ? .7f : i == 0 ? -.45f : .45f); this.shin[i].xRot += v * 1.35f; } }

	@Override
	public void setupAnim(PotzState s) {
		super.setupAnim(s); Rig g = s.rig; if (g == null) return; this.rig = g; this.lift = 0; this.dead = g.dying > 0; float d = g.dying, live = 1 - sm(d * 5);
		this.move(g, live); if (g.strike < 1 && d == 0) this.strike(g); if (g.cast != 0 && d == 0) this.cast(g); if (g.was != 0 && d == 0) this.act(g.was, g.wasT, g.wasWind, sm(g.wasW), g, g.wasGesture); if (g.shift > 0 && d == 0) if (this.traits.boss) this.transform(1 - g.shift, g); else this.act(Powers.ROAR, (1 - g.shift) * 48, 22, Math.min(1, g.shift * 6), g, Rig.SKY);
		float block = Math.max(g.guard, g.cast == Powers.GUARD ? (this.traits.boss ? sm(g.castT / 8) * sm(g.castW) * (1 + .12f * bump((g.castT - 5) / 10)) : sm(g.castT / 5) * g.castW) : 0) * live; if (block > .01f) this.guard(block, g);
		if (g.hurt > .01f) { float h = g.hurt * Mth.lerp(this.traits.weight, 1, .35f); this.bend(-.22f * h); rot(this.spine, 0, .25f * h * g.hurtSide, .12f * h * g.hurtSide); this.nod(-.3f * h); this.head.zRot += .25f * h * g.hurtSide; this.arms(-.35f * h, 0, .3f * h, .3f * h); this.gape(.4f * h); }
		if (g.stun > .01f && d == 0) this.slump(g.stun, g);
		if (d == 0 && g.asleep < .1f) this.poise(g, live); if (this.traits.boss && d == 0) { if (g.arrive > 0) this.arrive(1 - g.arrive, g); } else if (s.birth > 0) this.wake(sm(s.birth * 1.25f));
		this.limits(); this.plant(); if (d > 0) this.die(d); else if (!this.traits.air && g.cast != Powers.BURIED) this.clear();
	}

	// ---------------------------------------------------------------- andar, volar y estar quieto
	private void move(Rig g, float live) {
		Traits k = this.traits; float t = g.t, a = g.walk * live, w = k.weight, ph = g.step - .25f * w * sin(2 * g.step), c = cos(ph), n = sin(ph), rage = g.rage, fight = g.combat * live, breath = sin(t * Mth.lerp(w, .11f, .06f)) * (1 + rage) * live;
		float yaw = Mth.clamp(g.look, -65, 65) * Mth.DEG_TO_RAD * live, pitch = Mth.clamp(g.nod, -45, 50) * Mth.DEG_TO_RAD * live;
		float land = Mth.frac(ph / PI) / .13f, thump = a * w * land * (float) Math.exp(1 - land), tn = g.trailT, idle = 1 - a; // el pisotón de los pesados
		size(this.body, 1 + breath * .012f, 1, 1 + breath * .02f); this.gape(.12f + Math.max(0, sin(t * .05f)) * .08f + rage * .15f); this.abdomen.xRot += breath * .05f; this.torso.xRot += breath * .02f;
		switch (k.plan) {
			case BIPED -> this.biped(g, ph, c, n, a, idle, thump, breath, fight);
			case QUAD -> this.quad(g, a, breath, fight);
			case MIMIC -> { float hop = Math.abs(n) * a, z = g.asleep; this.lift += hop * 5; this.spine.xRot -= .12f * hop; this.head.xRot -= .25f * hop + (.08f + breath * .05f) * (1 - z); this.head.xRot += .49f * z; this.jaw.visible = z < .8f; this.jaw.yRot += sin(t * .17f) * .2f; for (ModelPart l : this.legs) { l.y -= 2.5f * z; l.xRot += c * .7f * a; } }
			case SPIDER -> {
				for (int i = 0; i < this.legs.length; i++) { int s = i % 2 == 0 ? 1 : -1, q = i / 2; float f = ph + ((q + i) % 2) * PI + q * .35f, up = Math.max(0, sin(f)); float idl = sin(t * .06f + i * 2.3f) > .96f ? .12f * idle : 0; rot(this.legs[i], 0, s * cos(f) * -.34f * a, s * (up * .32f * a + idl)); this.legb[i].zRot -= s * (up * .3f * a + idl); }
				if (this.legs.length > 1) for (int i = 0; i < 2; i++) { int s = i == 0 ? 1 : -1; float r = fight * (.55f + sin(t * .12f + i * 1.7f) * .12f) * (1 - a); rot(this.legs[i], 0, -s * .3f * r, s * r); this.legb[i].zRot -= s * .35f * r; } // amenaza con las delanteras
				this.lift += breath * .35f + .4f; this.spine.zRot += c * .03f * a; this.abdomen.xRot += .1f * fight; this.abdomen.yRot += sin(t * .07f) * .05f - g.turn * .25f + c * .07f * a; this.waist.xRot += .06f * a + .08f * fight; this.gun.xRot += breath * .02f;
				this.arms(sin(t * .08f) * .06f - .35f * fight, 0, .1f + .1f * fight, .25f + .3f * fight); if (k.air) { this.lift += 3 + breath * 1.5f; rot(this.root, g.fwd * .5f, 0, -g.turn * .2f); }
			}
			case SERPENT -> {
				float u = k.air ? .24f : .13f + .3f * a, f = (k.air ? t * .14f : t * .05f) + g.step; for (int i = 0; i < this.segs.length; i++) { rot(this.segs[i], k.air ? cos(f * .8f - i * .7f) * .1f + g.vert * .25f : 0, sin(f - i * .95f) * u * (.55f + i * .12f) - g.turn * .12f, 0); } this.head.yRot -= sin(f) * u * .5f; if (this.necks.length > 0) for (int i = 0; i < this.necks.length; i++) { this.necks[i].zRot += sin(f * .8f + i * .7f) * .07f; this.necks[i].xRot += cos(t * .06f + i) * .03f; } else if (this.segs.length > 0) { this.head.x += sin(f + .6f) * u * 2.5f; this.segs[0].x += sin(f + .6f) * u * 2.5f; }
				if (k.air) { this.lift += sin(f * .5f) * 2 + 2; this.root.xRot += Mth.clamp(-g.vert * 1.4f, -.5f, .5f); this.root.zRot -= g.turn * .3f; } else this.rear((.22f + breath * .03f) * fight * (1 - .5f * a) + rage * .12f);
			}
			case WORM, PLANT -> { float amp = k.plan == Plan.PLANT ? .07f : .05f + .06f * a; for (int i = 0; i < this.chain.length; i++) { rot(this.chain[i], sin(t * .07f - i * .8f) * amp + .05f * a, sin(t * .05f - i) * .04f, cos(t * .055f - i * .8f) * amp * 1.2f); float e = 1 + sin((k.rooted ? t * .06f : g.step + t * .07f) - i * 1.1f) * (.015f + .035f * a); size(this.chain[i], e, 2 - e, e); } this.bend(-.12f * fight + .1f * a); for (ModelPart f : this.fangs) f.zRot += breath * .02f; this.nod(-.06f + .06f * breath); }
			case CHESS -> { float h = Math.max(0, sin(g.step)); h = Mth.sqrt(h); this.lift += h * 6 * a; this.spine.xRot += (.12f * cos(g.step)) * a; rot(this.spine, 0, c * .06f * a, 0); this.arms(-.08f * breath - .35f * fight, .15f * fight, .08f, .3f + .4f * fight); } // salta de casilla en casilla
			case IDOL -> { this.spine.zRot += sin(g.step) * .11f * a; this.root.yRot += cos(g.step) * .13f * a; for (int i = 0; i < 2; i++) { this.arm[i].y += sin(t * .06f + i * 1.8f) * 1.4f - 1 - fight * 2; this.arm[i].z -= fight * 3; } this.arms(-.25f * fight, .12f * fight, .05f, 0); }
			case FLOATER -> this.floater(g, breath, fight);
			case JELLY -> { float f = g.bellP, p = sin(f), q = Math.max(0, p); if (this.veins.length > 0) { float u = Mth.frac(g.veinP); p = Math.max(pulse(u, .1f), .7f * pulse(u, .32f)) * 2; q = p * .4f; } size(this.body, 1 + p * .055f, 1 - p * .06f, 1 + p * .055f); for (int i = 0; i < this.veins.length; i++) size(this.veins[i], 1 + q * .3f, 1 + q * .1f, 1 + q * .3f); if (k.air) this.lift += cos(f - .6f) * 1.8f + 2; rot(this.root, Mth.clamp(g.fwd * .9f, -.4f, .4f), 0, sin(t * .05f) * .04f); }
			case FLYER -> { rot(this.root, Mth.clamp(g.fwd * .5f - g.vert * 1.3f, -.55f, .6f), 0, Mth.clamp(-g.turn * .7f, -.55f, .55f)); this.abdomen.xRot += .1f + sin(t * .13f) * .06f; this.arms(-.45f - .3f * fight + sin(t * .1f) * .06f, .1f, .08f, .5f); this.lift += 1; }
			case CORE -> { float p = sin(t * .09f); this.lift += p * 1.4f + 1.5f; for (int i = 0; i < this.rays.length; i++) { this.rays[i].zRot += t * .018f; size(this.rays[i], 1, 1 + sin(t * .16f + i * 2.1f) * .1f + rage * .15f, 1); } this.root.zRot -= g.turn * .3f + sin(t * .043f) * .05f; this.root.xRot += Mth.clamp(g.fwd * .6f, -.3f, .4f); for (int i = 0; i < 2; i++) this.arm[i].y += sin(t * .07f + i * 1.7f) * 2; this.arms(-.3f * fight + sin(t * .06f) * .08f, .1f, .05f, 0); }
		}
		// ---- mirada: el cuerpo acompaña y el cuello reparte
		boolean trunk = this.spine != NONE && (k.plan == Plan.BIPED || k.plan == Plan.FLOATER || this.waist != NONE); if (trunk) { float back = k.boss ? Mth.clamp(g.trunk, -65, 65) * Mth.DEG_TO_RAD * live * .3f : yaw * .22f; (this.waist != NONE ? this.waist : this.spine).yRot += back; yaw -= back; } if (k.plan == Plan.WORM || k.plan == Plan.PLANT) { this.spine.yRot += yaw * .6f; yaw *= .3f; pitch *= .7f; } this.turn(yaw + g.dart); this.nod(pitch + rage * .06f);
		if (g.dart != 0) this.head.zRot += g.dart * .35f;
		// ---- alas, colas, telas y colgantes
		if (this.wing[0] != NONE) this.fly(g, live); float drag = Mth.clamp(g.trailF * 2.2f, -.35f, .75f); if (!k.air && !k.rooted) this.root.xRot += Mth.clamp((g.fwd - g.trailF) * 1.6f, -.12f, .16f) * live; // se echa adelante al arrancar y atrás al frenar
		boolean fish = !k.beast && k.plan == Plan.FLOATER; for (int i = 0; i < this.tails.length; i++) { float up = this.traits.plan == Plan.QUAD || k.plan == Plan.FLYER ? 1 : .6f; if (fish) rot(this.tails[i], sin(t * .1f - i * .9f) * (.09f + .1f * a) + drag * .3f, 0, 0); else rot(this.tails[i], sin(t * .06f - i * .7f) * .05f * up - drag * .12f, sin(g.tailP - i * .85f) * (.13f + .12f * a + .08f * fight) - tn * (.22f + i * .07f), -tn * .1f); }
		this.sting.xRot += sin(t * .1f) * .15f + .3f * fight; this.cape.xRot += .07f + drag * 1.1f + Math.max(0, -g.vert) * 1.5f + sin(t * .06f) * .04f + sin(t * .13f) * drag * .12f + this.spine.xRot * -.3f; rot(this.cape, 0, 0, tn * .18f + sin(t * .045f) * .03f); this.cape.xRot = Math.max(this.cape.xRot, .02f);
		if (k.plan != Plan.FLOATER) { rot(this.skirt, drag * .3f + sin(t * .08f) * .03f, -c * .05f * a, sin(t * .06f) * .02f + n * .05f * a); }
		for (Dangler q : this.danglers) { Sway v = q.sway; float f = g.hangP * v.rate - q.at; rot(q.part, (sin(f) * v.x * (1 + .4f * a) + drag * v.drag * .6f * q.hang) * live, cos(f * .83f) * v.y * live - tn * v.drag * .15f, (cos(f * .9f) * v.z + tn * v.drag * .3f * q.hang) * live); }
		for (int i = 0; i < this.ghosts.length; i++) { int s = i == 0 ? 1 : -1; this.ghosts[i].x += s * (sin(t * .05f) * 2.5f - 1) + g.side * 14; this.ghosts[i].z += drag * 9; this.ghosts[i].y += sin(t * .07f + i * 2) * 1.5f; rot(this.ghosts[i], drag * .3f, sin(t * .04f + i) * .2f, s * .06f); }
		for (int i = 0; i < this.bigs.length; i++) { this.bigs[i].y += sin(t * .07f + i * 1.7f) * 2 - fight * 1.5f; rot(this.bigs[i], sin(t * .06f + i) * .15f - .4f * fight, 0, (i % 2 == 0 ? 1 : -1) * (.1f + sin(t * .05f + i * 2) * .1f)); }
		// ---- órbitas y mecanismos
		float o = g.spin; if (this.gear) this.orbit.zRot += o * 3; else this.orbit.yRot += o; for (int i = 0; i < this.shards.length; i++) { this.shards[i].y += sin(t * .11f + i * 1.05f) * 1.3f; this.shards[i].yRot += t * .04f; float r = 1 + .14f * rage + .06f * sin(t * .05f) - .25f * sin(Math.min(1, g.castT / g.wind) * PI) * g.castW; this.shards[i].x *= r; this.shards[i].z *= r; }
		for (int i = 0; i < this.crawl.length; i++) this.crawl[i].yRot += sin(g.step - i / 2 * .9f + i % 2 * PI) * .45f * a; this.wheel.zRot += sin(t * .03f) * .5f; if (this.sideKey) this.key.xRot += t * .05f; else this.key.zRot += t * .05f; this.tilt.yRot += t * .03f; this.globe.yRot += t * .012f;
	}
	private static float pulse(float u, float at) { float x = (u - at) / .09f; return (float) Math.exp(-x * x); }

	private void biped(Rig g, float ph, float c, float n, float a, float idle, float thump, float breath, float fight) {
		Traits k = this.traits; float t = g.t, w = k.weight, rage = g.rage;
		if (this.pole != NONE) { this.pole.yRot += sin(ph * .7f) * PI * a + sin(t * .045f) * .4f * idle * (1 - fight); this.lift += Math.abs(n) * 3 * a; this.thigh[0].zRot += sin(t * .045f) * .12f; c = n = thump = 0; a *= .3f; } // gira sobre su caja
		if (k.air) { // cuelga y se echa hacia delante al avanzar
			this.lift += sin(t * .08f) * 1.4f + 1.5f; this.root.xRot += Mth.clamp(g.fwd * 1.3f - g.vert * .6f, -.35f, .8f); this.root.zRot -= Mth.clamp(g.turn * .5f, -.4f, .4f);
			for (int i = 0; i < 2; i++) { rot(this.thigh[i], .1f + i * .16f + sin(t * .07f + i * 1.3f) * .07f + Math.max(0, g.fwd) * .8f, 0, (i == 0 ? 1 : -1) * .05f); this.shin[i].xRot += .35f + i * .15f + sin(t * .07f + i * 1.3f - .8f) * .08f; }
			this.nod(-this.root.xRot * .6f);
		} else for (int i = 0; i < 2; i++) {
			float s = i == 0 ? 1 : -1, limp = k.shamble && i == 1 ? .45f : 1; this.thigh[i].xRot += s * c * k.reach * g.span * a * limp; float up = Math.max(0, s * n) * a; this.shin[i].xRot += (up * (k.skittish ? 1.25f : .95f) + .06f * a) * limp; if (this.shin[i] == NONE) this.thigh[i].y -= up * 1.3f * limp;
			if (fight > 0 && !k.shamble) { float st = fight * idle * (k.knight ? .3f : k.weight > .5f ? .16f : .2f); this.thigh[i].xRot += s * st - (this.shin[i] == NONE ? 0 : st * .5f); this.shin[i].xRot += st * 1.1f; this.thigh[i].zRot += s * .07f * fight * idle; }
			if (k.weight > .4f) this.thigh[i].zRot += s * .04f; if (k.boss) { float load = Math.max(0, -s * n) * a * (.35f + .65f * w); this.thigh[i].xRot -= .1f * load; this.shin[i].xRot += .2f * load; this.thigh[i].zRot -= .05f * n * a; } // la pierna que carga cede un poco
		}
		if (k.skittish && !k.air) this.lift += Math.abs(n) * 1.8f * a + Math.max(0, sin(t * .22f)) * .5f * fight * idle;
		// tronco: contragiro con los pies, peso sobre la pierna que apoya y golpe seco en cada pisada
		if (!k.air) { this.root.x += n * (.35f + 1.3f * w) * a; rot(this.spine, (.04f + .12f * (1 - w)) * a + .1f * thump, -c * (k.grace ? .16f : .1f) * a, n * (.03f + .07f * w) * a + (k.grace ? sin(t * .05f) * .03f : 0)); this.turn(c * .08f * a); this.nod(.12f * thump); }
		rot(this.spine, breath * .018f + w * .05f + rage * .1f, sin(t * .037f) * .03f * idle, 0);
		float lag = ph - .55f * w - .15f, sw = (k.armed || k.shield ? .4f : .8f) * a * Mth.lerp(w, 1, .65f);
		for (int i = 0; i < 2; i++) { float s = i == 0 ? 1 : -1, m = t * Mth.lerp(w, .07f, .045f) + i * 1.9f; this.arm(i, -s * cos(lag) * sw + sin(m) * .045f + .1f * thump, 0, .05f + .07f * w + sin(m * 1.2f) * .035f + rage * .12f, .12f + .4f * a * (1 - .5f * w) + .12f * w + .1f * (s * cos(lag) + 1) * sw); }
		if (k.shamble) { this.spine.xRot += .2f + .05f * n * a; this.spine.zRot += .07f + n * .09f * a; this.nod(-.1f); this.head.zRot += .18f + sin(t * .04f) * .12f; float f = .25f + .75f * Math.max(fight, a); this.arm(0, -.95f * f + sin(t * .06f) * .08f, .1f, -.03f, .3f); this.arm(1, -.55f * f + sin(t * .05f + 1) * .1f, .05f, .02f, .5f); return; }
		if (k.mage || k.grace && !k.armed) { this.arm(0, -.25f - .35f * fight, .15f, .05f, .45f + .3f * fight); this.arm(1, -.12f - .5f * fight, .05f, .12f + sin(t * .055f) * .06f, .3f + .35f * fight); if (k.grace) this.head.zRot += sin(t * .05f) * .06f; return; }
		if (k.shield) { this.arm(1, -.2f - .75f * fight, .15f + .35f * fight, -.02f, .4f + .35f * fight); this.arm(0, -.1f - .3f * fight, -.05f, .1f, .15f + .55f * fight); this.spine.yRot += .22f * fight * idle; this.turn(-.2f * fight * idle); this.spine.xRot += .07f * fight; }
		else if (k.armed) { this.arm(0, -.08f - .4f * fight, 0, .06f + .05f * fight, .15f + .5f * fight); this.arm(1, -.35f * fight, .1f * fight, .08f, .15f + .7f * fight); this.spine.yRot -= .16f * fight * idle; this.turn(.14f * fight * idle); this.spine.xRot += .06f * fight; }
		else { float f = fight * Mth.lerp(w, 1, .7f); this.arms(-.4f * f, .05f, .16f * f + .06f * w, .75f * f); this.spine.xRot += (.05f + .09f * w) * f; }
	}

	private void quad(Rig g, float a, float breath, float fight) {
		Traits k = this.traits; float t = g.t, w = k.weight, ph = g.step, run = sm(g.gallop) * a * (1 - .6f * w), rage = g.rage;
		if (k.air) { this.lift += 2 + sin(t * .07f) * 1.5f; rot(this.root, Mth.clamp(g.fwd * .35f - g.vert * 1.2f, -.45f, .5f), 0, Mth.clamp(-g.turn * .55f, -.45f, .45f)); for (int i = 0; i < 4; i++) this.legs[i].xRot += (i < 2 ? .35f : .75f) + sin(t * .07f + i) * .06f; }
		else for (int i = 0; i < 4; i++) { // al paso, cuatro tiempos; al galope, traseras juntas y luego delanteras
			float at = Mth.lerp(run, i == 3 ? 0 : i == 1 ? .25f : i == 2 ? .5f : .75f, i == 3 ? 0 : i == 2 ? .12f : i == 1 ? .5f : .62f) * TAU, f = ph + at - .2f * w * sin(2 * (ph + at)), up = Math.max(0, sin(f)) * a; this.legs[i].xRot += cos(f) * k.reach * g.span * a; this.legs[i].y -= up * (1.4f + run); this.legs[i].zRot += (i % 2 == 0 ? 1 : -1) * .06f * fight * (1 - a); this.legb[i].xRot += up * .8f;
		}
		float rock = sin(ph + .6f); this.lift += run * Math.max(0, -rock) * 3; this.spine.xRot -= run * .07f * (1 + rock); rot(this.spine, 0, cos(ph) * .035f * a, sin(ph) * .035f * a * (1 + w)); this.nod(run * .07f * (1 + rock) + sin(2 * ph - .5f) * .06f * a * (1 - run)); this.head.zRot -= sin(ph) * .035f * a;
		boolean rider = this.waist != NONE; if (rider) { this.waist.xRot += .06f * a + breath * .015f - this.spine.xRot; this.waist.yRot -= cos(ph) * .06f * a; }
		for (int i = 0; i < 2; i++) this.arm(i, (i == 0 ? -1 : 1) * cos(ph) * .3f * a - (k.bow ? i == 1 ? .8f : .45f : .3f) * fight + sin(t * .06f + i) * .04f, .1f * fight, .07f, .25f + .5f * fight);
		if (!rider) { this.nod(breath * .03f + sin(t * .031f) * .06f * (1 - fight) + (.14f + .1f * rage) * fight * (1 - w * .5f)); this.head.xRot -= (.1f + .06f * rage) * fight; this.gape(.18f * fight); }
	}

	private void floater(Rig g, float breath, float fight) {
		Traits k = this.traits; float t = g.t, rage = g.rage, drag = Mth.clamp(g.trailF * 2.2f, -.35f, .8f), tn = g.trailT; boolean hover = k.air || this.skirt2 != NONE;
		if (hover) { this.lift += 1.6f + sin(t * .075f) * 1.3f + rage; rot(this.root, Mth.clamp(g.fwd * .7f, -.25f, .4f), 0, Mth.clamp(-g.turn * .35f + g.side * .6f, -.3f, .3f) + sin(t * .043f) * .025f); } else this.spine.xRot += .06f * drag;
		// la túnica llega tarde a todo
		rot(this.skirt, drag * .35f + sin(t * .07f) * .045f, 0, tn * .15f + cos(t * .055f) * .035f - g.side * .8f); rot(this.skirt2, drag * .55f + sin(t * .07f - 1) * .09f, 0, tn * .25f + cos(t * .055f - .9f) * .06f - g.side * 1.1f); if (!hover) { this.skirt.xRot *= .3f; this.skirt.zRot *= .3f; }
		rot(this.spine, .05f * rage + breath * .015f, sin(t * .04f) * .05f, sin(t * .05f) * .025f); this.head.zRot += sin(t * .045f + 1) * .05f; this.nod(-this.root.xRot * .5f);
		if (k.bow) { this.arm(1, -.2f - .9f * fight, .1f, .08f, .1f); this.arm(0, -.15f - .5f * fight, .2f, .06f, .4f + .4f * fight); return; }
		float up = .22f + .3f * fight + .12f * rage; this.arm(0, -up + sin(t * .065f) * .08f + drag * .25f, .06f, .12f + cos(t * .05f) * .05f + rage * .1f, .3f + .3f * fight); this.arm(1, -up * 1.2f + sin(t * .058f + 1.6f) * .1f + drag * .3f, .06f, .16f + cos(t * .047f + 2) * .06f + rage * .1f, .35f + .35f * fight);
	}

	private void fly(Rig g, float live) {
		Traits k = this.traits; float t = g.t, x = g.wing, rage = g.rage;
		if (k.folded) { float o = g.combat * .35f + rage * .35f; this.wings(-.15f + sin(t * .06f) * .04f + o * .4f, .75f - o * .6f + Mth.clamp(g.fwd * .8f, 0, .25f)); for (int i = 0; i < 2; i++) this.wing2[i].yRot += (i == 0 ? 1 : -1) * (.6f - o * .5f); return; }
		// bajada rápida, subida lenta; punta con retraso; al planear, casi quietas y abiertas
		float beat = sin(x + .4f * sin(x)), tip = sin(x - .95f), amp = (k.insect ? .55f : Mth.lerp(k.weight, .72f, .46f)) * (1 - .82f * g.glide) * live * (1 + .2f * rage), rest = .12f + .12f * g.glide + .1f * rage;
		for (int i = 0; i < 2; i++) { int s = i == 0 ? 1 : -1; rot(this.wing[i], cos(x) * .1f * amp, s * (-cos(x) * .28f * amp + .1f), s * (rest + beat * amp)); rot(this.wing1[i], 0, 0, s * sin(x - .55f) * amp * .55f); rot(this.wing2[i], 0, s * -cos(x - .9f) * .15f * amp, s * tip * amp * (this.wing1[i] == NONE ? .7f : .55f)); }
		if (!k.insect) this.lift += (1 - sin(x + .5f)) * amp * Math.min(4, 1.2f + k.size * .5f);
	}

	// ---------------------------------------------------------------- golpes cuerpo a cuerpo
	private void strike(Rig g) {
		Traits k = this.traits; float u = g.strike, hit = sm((u - .34f) / .2f), p = sm(u / .38f) * (1 - hit), q = hit * (1 - sm((u - .58f) / .42f)); int n = g.strikes, side = n % 2, s = side == 0 ? 1 : -1;
		switch (k.plan) {
			case BIPED, FLOATER, IDOL, CHESS -> {
				if (this.arm[0] == NONE) { // garras o pico
					this.bend(-.35f * p + .45f * q); this.nod(-.2f * p + .4f * q); this.gape(q); for (ModelPart l : this.thigh) l.xRot -= 1.1f * (p + q); this.wings(.7f * p - .3f * q, 0); return;
				}
				if (k.shamble && !k.armed) { this.arms(-.9f * p - .55f * q, .1f, 0, .2f * p); this.bend(-.1f * p + .25f * q); this.nod(-.2f * p + .15f * q); this.gape(q); return; }
				if (k.armed) switch (n % 3) {
					case 0 -> { this.arm(0, -2.3f * p - 1.05f * q, 0, .1f * p, .5f * p - .1f * q); this.weapon.xRot += .75f * q; this.arm(1, .3f * p + .4f * q, 0, .2f, .3f); this.bend(-.16f * p + .26f * q); this.spine.yRot += .2f * p - .2f * q; }
					case 1 -> { this.arm(0, -1.25f * (p + q), -.95f * p + .8f * q, 0, .35f * p); this.weapon.xRot += 1.1f * (p + q); this.arm(1, .2f * q, 0, .5f * q, 0); this.spine.yRot += .5f * p - .55f * q; this.turn(-.35f * p + .4f * q); this.bend(.1f * q); }
					default -> { this.arm(0, .55f * p - 1.1f * q, 0, 0, 1.1f * p - .3f * q); this.weapon.xRot += .95f * q; this.arm(1, -.5f * p + .5f * q, 0, .1f, .4f); this.spine.yRot += .35f * p - .4f * q; this.bend(.22f * q); this.root.z -= 2.5f * q; }
				} else if (k.weight > .4f && n % 3 == 2) { this.arms(-2.6f * p - .7f * q, .15f, -.1f * p, .4f * p); this.bend(-.25f * p + .4f * q); this.nod(-.2f * p + .15f * q); } // a dos manos
				else { this.arm(side, .35f * p - 1.45f * q, -.3f * p + .45f * q, .45f * p, 1.2f * p - .25f * q); this.arm(1 - side, .35f * q, 0, .1f, .5f); this.spine.yRot += s * (.4f * p - .5f * q); this.turn(s * (-.3f * p + .35f * q)); this.bend(.18f * q); this.root.z -= 1.5f * q; }
				if (this.thigh[0] != NONE && !k.air) { this.thigh[1 - side].xRot -= .45f * q; this.thigh[side].xRot += .35f * q; this.shin[1 - side].xRot += .4f * q; } this.gape(.5f * q);
			}
			case QUAD, MIMIC -> {
				if (this.waist != NONE) { this.arm(side, -1.9f * p - 1.1f * q, .2f * q, .1f, .5f * p); this.waist.xRot += -.2f * p + .3f * q; return; }
				if (n % 3 == 2 && k.plan == Plan.QUAD) { this.bend(-.28f * p - .1f * q); this.legs[side].xRot -= .7f * p + 1.25f * q; this.legs[side].zRot += s * (.5f * p - .3f * q); this.head.zRot += s * .2f * q; this.gape(.4f * q); } // zarpazo
				else { this.nod(-.4f * p + .28f * q); this.head.z += 1.5f * p - 3 * q; this.root.z += 1.5f * p - 3.5f * q; this.gape(1.1f * p + .15f * q); this.head.zRot += s * .22f * q; if (k.weight > .55f) this.nod(-.35f * q); } this.tail(-.3f * q);
			}
			case SPIDER -> { this.bend(-.5f * p + .35f * q); for (int i = 0; i < 2; i++) { int z = i == 0 ? 1 : -1; rot(this.legs[i], 0, -z * (.3f * p + .75f * q), z * (.95f * p + .1f * q)); this.legb[i].zRot -= z * (.6f * p - .3f * q); } this.root.z += 1.5f * p - 3 * q; this.arm(side, -1.6f * p - .9f * q, .4f * q, .3f * p, .5f * p); this.gape(q); this.abdomen.xRot += .35f * p; }
			case SERPENT -> { this.rear(.5f * p + .12f * q); this.lunge(-4 * p + 8 * q); this.nod(-.35f * p + .1f * q); this.gape(1.2f * p + .3f * q); if (this.segs.length > 2) { this.segs[1].yRot += s * .4f * p; this.segs[2].yRot -= s * .4f * p; } }
			case WORM, PLANT -> { this.bend(-.55f * p + .95f * q); this.nod(-.35f * p + .1f * q); this.gape(1.3f * p); }
			case FLYER -> { rot(this.root, -.3f * p + .45f * q, 0, 0); this.root.z -= 5 * q; this.abdomen.xRot -= .9f * q; this.gape(q); this.arm(side, -1.3f * q, .2f, .1f, .5f * p); this.wings(.5f * p, .35f * q); }
			case JELLY -> { size(this.body, 1 - .12f * p + .1f * q, 1 + .12f * p - .1f * q, 1 - .12f * p + .1f * q); for (Dangler d : this.danglers) if (d.hang > 0) d.part.xRot += .5f * p - 1.2f * q; }
			case CORE -> { this.root.z += 2 * p - 6 * q; this.root.xRot += -.25f * p + .35f * q; this.head.zRot += s * .4f * q; this.arm(side, -1.5f * q + .4f * p, .3f * q, .2f * p, 0); for (Dangler d : this.danglers) d.part.xRot -= .7f * q; }
		}
	}
	private void tail(float x) { for (ModelPart p : this.tails) p.xRot -= x / this.tails.length; }

	// ---------------------------------------------------------------- habilidades: anticipación, golpe y recuperación
	private void cast(Rig g) { float c = g.castT; this.act(g.cast, c, g.wind, sm(g.castW), g, g.gesture); }

	/** @param c ticks desde el inicio; @param wind tick del impacto; @param on mezcla de salida. */
	private void act(int cast, float c, float wind, float on, Rig g, int gesture) {
		Traits k = this.traits; Plan f = k.plan; if (cast == Powers.ROAR && wind > 30) { cast = Powers.CAST; gesture = Rig.CHANNEL; } // un rugido tan largo es un canto
		float ant = sm(c / Math.min(wind * .8f, 26)), hit = sm((c - wind + 3.4f) / 4.8f), rec = sm((c - wind - 5) / Mth.lerp(k.weight, 11, 16)), late = 0, back = 0; boolean boss = k.boss;
		if (boss) { // contragesto, carga que se pasa un poco y se asienta, golpe con peso, y el tronco vuelve antes que cabeza y manos
			float load = Math.min(wind * .84f, 34), len = 14 + 7 * k.weight; ant = sm((c - load * .1f) / (load * .9f)) - .07f * bump(c / (load * .4f)) + .08f * bump((c - load * .75f) / 11); hit = sm((c - wind + 4) / 5.8f); rec = sm((c - wind - 5) / len);
			late = hit * (rec - sm((c - wind - 9) / len)) * on; back = .1f * bump((c - wind - 3 - len * .7f) / len) * on;
		}
		float p = ant * (1 - hit) * on + back, q = hit * (1 - rec) * on * (boss ? 1 + .13f * bump((c - wind) / 9) : 1), tense = boss ? sin(c * .34f) * .45f * p * Math.min(1, c / wind) : sin(c * .4f) * .45f * p * c / wind; // tiembla más cuanto más cargado
		boolean human = this.arm[0] != NONE, legged = this.thigh[0] != NONE && !k.air; float w = k.weight; if (late > 0) { this.nod(.22f * late); if (this.arm[0] != NONE) this.arms(-.3f * late, .04f * late, .08f * late, .2f * late); } this.head.zRot += tense * .03f; this.spine.zRot += tense * .015f;
		switch (cast) {
			case Powers.SLAM -> {
				this.bend((human ? -.32f : -.62f) * p + (human ? .5f : .55f) * q); this.nod(-.25f * p + .25f * q); this.gape(.4f * p + .7f * q); this.wings(.75f * p - .35f * q, 0); this.tail(-.2f * p + .25f * q);
				if (human) { this.arms(-2.75f * p - .75f * q, .12f * p + .1f * q, -.12f * p, .55f * p - .1f * q); this.weapon.xRot += this.traits.armed ? .55f * q : 0; } if (legged) this.crouch(.35f * p + .75f * q);
				if (f == Plan.QUAD && !k.air) { for (int i = 0; i < 2; i++) this.legs[i].xRot -= (.75f + i * .25f + tense * .1f) * p; } if (f == Plan.SPIDER) for (int i = 0; i < 4 && i < this.legs.length; i++) { int s = i % 2 == 0 ? 1 : -1; rot(this.legs[i], 0, -s * .35f * p, s * (.9f - .25f * (i / 2)) * p); }
				if (f == Plan.CHESS || f == Plan.IDOL || k.skittish || f == Plan.MIMIC) this.lift += 11 * p * (f == Plan.IDOL ? .5f : 1); if (f == Plan.JELLY) size(this.body, 1 - .14f * p + .22f * q, 1 + .16f * p - .2f * q, 1 - .14f * p + .22f * q); if (k.air) this.lift += 7 * p - 2 * q;
				for (int i = 0; i < this.bigs.length; i++) this.bigs[i].y -= 6 * p - 7 * q;
			}
			case Powers.CAST -> this.conjure(c, wind, on, p, q, tense, gesture, human, legged, g);
			case Powers.SPIN -> { // se enrosca y suelta dos vueltas justas
				float turned = wind * .45f + (boss ? 15 : 12), coil = sm(c / (wind * .55f)) * on, u = sm((c - wind * .55f) / turned), away = u * (1 - sm((c - wind - 7) / 9)); boolean whole = f != Plan.SERPENT && f != Plan.WORM; this.root.yRot += (coil * (1 - u) * .7f) - u * TAU * (boss || k.weight > .3f ? 1 : 2) - (boss ? .24f * bump((c - wind * .55f - turned * .8f) / 12) * on : 0); float o = away * on;
				if (human) { this.arm(0, -1.25f * coil * (1 - rec), .5f * coil * (1 - u) - .3f * o, .25f * o, 0); this.arm(1, -.5f * coil * (1 - rec), .3f * coil * (1 - u), 1.15f * o, .2f); this.weapon.xRot += k.armed ? 1.1f * o : 0; } if (legged) { this.crouch(.55f * coil * (1 - rec)); for (int i = 0; i < 2; i++) this.thigh[i].zRot += (i == 0 ? 1 : -1) * .16f * o; } this.bend(.12f * o); size(this.skirt, 1 + .16f * o, 1 - .06f * o, 1 + .16f * o); size(this.skirt2, 1 + .22f * o, 1, 1 + .22f * o); this.cape.xRot += .8f * o; this.wings(.25f * o, .3f * coil * (1 - u)); for (int i = 0; i < this.tails.length; i++) this.tails[i].yRot += .45f * o; this.gape(.7f * o); if (!whole) this.bend(-.3f * o); for (Dangler d : this.danglers) d.part.zRot += .4f * o * (d.i % 2 == 0 ? 1 : -1);
			}
			case Powers.DASH -> { // el arrollón sigue tras el aviso
				q = hit * (1 - sm((c - wind - 9) / (boss ? 15 : 12))) * on; float hurry = sin(c * (boss ? .3f : .4f)) * q; if (boss) this.bend(-.12f * bump((c - wind - 12) / 13) * on);
				if (f == Plan.QUAD) { this.root.z += 3 * p; this.nod(.35f * p - .25f * q); this.gape(.3f * p + .8f * q); if (!k.air) for (int i = 0; i < 4; i++) { float z = i < 2 ? -1 : 1; this.legs[i].xRot += .38f * z * p * -1 + (.75f * z * -1 * -1 + hurry * .5f * (i % 2 == 0 ? 1 : -1)) * q; } this.lift += k.air ? 0 : 3.5f * q; this.tail(-.25f * q); if (this.waist != NONE) { this.waist.xRot += .4f * q; } }
				else { this.bend(-.22f * p + (f == Plan.FLYER || k.air ? .3f : .5f) * q); this.nod(-.3f * q + .1f * p); this.gape(.8f * q); }
				if (human) { if (k.armed) { this.arm(0, .55f * p - .95f * q, .1f * q, .15f, .9f * p); this.weapon.xRot += .75f * q; this.arm(1, -.5f * p + .95f * q, 0, .25f * q, .4f * p); } else { this.arms(-.7f * p + 1.05f * q, 0, .2f * p + .25f * q, .9f * p); } if (legged) { this.thigh[0].xRot += .3f * p + (.75f + hurry * .3f) * q; this.thigh[1].xRot -= .3f * p + (.75f + hurry * .3f) * q; this.shin[0].xRot += .5f * p + .3f * q; this.shin[1].xRot += .6f * p + .7f * q; } if (this.waist == NONE) this.spine.yRot += .2f * p; }
				if (f == Plan.SERPENT) { this.rear(.45f * p); this.lunge(-5 * p + 7 * q); for (int i = 0; i < this.segs.length; i++) this.segs[i].yRot += (i % 2 == 0 ? .42f : -.42f) * p; } if (f == Plan.SPIDER) { this.root.z += 3 * p; for (int i = 0; i < this.legs.length; i++) { int s = i % 2 == 0 ? 1 : -1; rot(this.legs[i], 0, s * (i / 2 - 1.2f) * .22f * q, s * (.12f * p + .3f * q)); } } if (f == Plan.CORE || f == Plan.JELLY) { this.root.z += 4 * p; size(this.head, 1 - .1f * q, 1 - .1f * q, 1 + .15f * q); }
				if (f == Plan.CHESS || f == Plan.IDOL || f == Plan.MIMIC) this.lift += 6 * q; if (k.air || f == Plan.FLYER) this.root.xRot += .28f * q; this.wings(.65f * p + .15f * q, -.1f * p + .75f * q); this.cape.xRot += .75f * q; this.skirt.xRot += .3f * q; this.skirt2.xRot += .35f * q;
			}
			case Powers.ROAR -> { // toma aire y lo suelta
				float shout = hit * (1 - sm((c - wind - 9) / (boss ? 18 : 14))) * on * (boss ? 1 + .1f * bump((c - wind) / 10) : 1), buzz = sin(c * (boss ? .36f : .46f)) * shout; this.gape(-.1f * p + 1.15f * shout); this.root.x += buzz * .25f; this.head.yRot += buzz * .05f; this.head.zRot += sin(c * .4f) * .05f * shout; size(this.body, 1 + .05f * p, 1, 1 + .09f * p);
				if (f == Plan.QUAD && !k.air) { this.nod(.45f * p - .55f * shout); this.legs[0].xRot -= .25f * shout; this.legs[1].xRot -= .25f * shout; this.legs[2].xRot += .15f * shout; this.legs[3].xRot += .15f * shout; this.tail(-.35f * shout); if (this.waist != NONE) this.arms(-.8f * p - .3f * shout, .3f * p, 1.1f * shout, .6f * p); }
				else if (human) { boolean call = gesture == Rig.CALL; this.bend(.2f * p - .24f * shout); this.nod(.4f * p - .5f * shout); if (legged) this.crouch(.5f * p + .2f * shout); if (k.pound && !call) { float b = Math.max(0, sin(c * .42f)) * shout, b2 = Math.max(0, -sin(c * .42f)) * shout; this.arm(0, -.9f * p - (.55f + .75f * b) * shout, .75f * p + .55f * shout, .3f * shout, 1.1f * p + 1.2f * shout); this.arm(1, -.9f * p - (.55f + .75f * b2) * shout, .75f * p + .55f * shout, .3f * shout, 1.1f * p + 1.2f * shout); } else if (k.mage || k.grace || f == Plan.FLOATER) this.arms(-.7f * p - 2.35f * shout, .5f * p, -.5f * shout, 1.1f * p + .15f * shout); else this.arms(-.95f * p - .35f * shout, .7f * p, 1.05f * shout, 1.2f * p + .5f * shout); }
				else if (f == Plan.SERPENT) { this.rear(.25f * p + .55f * shout); this.nod(.2f * p - .25f * shout); } else if (f == Plan.SPIDER) { this.bend(.1f * p - .55f * shout); for (int i = 0; i < 4 && i < this.legs.length; i++) { int s = i % 2 == 0 ? 1 : -1; rot(this.legs[i], 0, -s * .25f * shout, s * (1 - .35f * (i / 2)) * shout); this.legb[i].zRot -= s * .3f * shout; } }
				else if (f == Plan.JELLY || f == Plan.CORE) { float z = 1 - .16f * p + .2f * shout + buzz * .03f; size(f == Plan.CORE ? this.head : this.body, z, z, z); } else { this.bend(.3f * p - .35f * shout); this.nod(.35f * p - .4f * shout); }
				if (f == Plan.CHESS || f == Plan.IDOL) this.lift += 2 * Math.abs(buzz); this.wings(-.35f * p + .7f * shout + buzz * .04f, .55f * p - .55f * shout * (k.folded ? 1.3f : .3f)); if (k.air && f == Plan.BIPED) this.lift += 5 * shout; for (Dangler d : this.danglers) d.part.xRot -= d.hang * .35f * shout + buzz * .08f; for (ModelPart b : this.bigs) b.y -= 8 * shout;
			}
			case Powers.BURIED -> { // se hunde retorciéndose y sale disparado
				float down = sm(c / 9), up = sm((c - wind + 3) / 6); this.lift -= (this.top + 6) * down * (1 - up); this.root.yRot += down * (1 - up) * 1.6f; this.lift += sin(up * PI) * 7; this.gape(up * (1 - rec)); this.bend(-.4f * sin(up * PI)); if (human) this.arms(-2.6f * sin(Math.max(sm(c / 5) * (1 - up), up * (1 - rec)) * PI / 2) * on, 0, -.15f, 0);
			}
			default -> { }
		}
	}

	private void conjure(float c, float wind, float on, float p, float q, float tense, int gesture, boolean human, boolean legged, Rig g) {
		Traits k = this.traits; Plan f = k.plan; float t = c * .13f; int s = g.gesture % 2 == 0 ? 1 : -1;
		if (gesture == Rig.CHANNEL) { float hold = sm(c / 9) * on * (1 - .6f * q), wave = sin(t * 1.6f) * .12f * hold; // sostiene el conjuro hasta soltarlo
			if (human) { this.arm(0, -1.55f * hold + wave, -.35f * hold, .55f * hold, .25f * hold); this.arm(1, -1.55f * hold - wave, -.35f * hold, .55f * hold, .25f * hold); this.arms(-.5f * q, .55f * q, 0, 0); this.weapon.xRot += k.armed ? .6f * hold : 0; this.nod(-.25f * hold); this.spine.yRot += sin(t) * .12f * hold; } else { this.nod(-.3f * hold + .2f * q); this.turn(sin(t) * .35f * hold); this.gape(.9f * hold); this.bend(-.22f * hold); }
			if (k.air || !legged && f == Plan.FLOATER) this.lift += (3.5f + sin(t * 1.3f)) * hold; else if (legged) this.crouch(.3f * hold); this.wings(.35f * hold + wave, -.1f * hold); this.cape.xRot += .45f * hold + wave; this.skirt2.xRot += wave; if (f == Plan.JELLY || f == Plan.CORE) { float z = 1 + (sin(c * .45f) * .05f + .06f) * hold; size(f == Plan.CORE ? this.head : this.body, z, z, z); this.head.zRot += f == Plan.CORE ? c * .05f * hold : 0; } for (int i = 0; i < 2 && f == Plan.SPIDER; i++) rot(this.legs[i], 0, 0, (i == 0 ? 1 : -1) * (.8f + wave) * hold); return; }
		if (!human) {
			switch (gesture) {
				case Rig.SKY, Rig.CALL -> { this.bend(-.42f * p - .1f * q); this.nod(-.55f * p + .3f * q); this.gape(.8f * p + .4f * q); this.wings(.6f * p - .3f * q, 0); }
				case Rig.GROUND -> { this.bend(-.4f * p + .4f * q); if (f == Plan.QUAD && !k.air) this.legs[s > 0 ? 0 : 1].xRot -= .9f * p; this.nod(.35f * q); this.gape(.5f * q); this.wings(.4f * p, 0); }
				default -> { this.bend(-.24f * p + .22f * q); this.nod(-.4f * p + .3f * q); this.gape(.25f * p + 1.1f * q); this.root.z += 2.5f * p - 3 * q; this.turn(gesture == Rig.SWEEP ? s * (.5f * p - .6f * q) : 0); this.wings(.35f * p - .25f * q, 0); this.gun.z += 3 * q; this.gun.xRot -= .3f * p; }
			}
			if (f == Plan.JELLY || f == Plan.CORE) { float z = 1 - .13f * p + .18f * q; size(f == Plan.CORE ? this.head : this.body, z, z, z); for (ModelPart r : this.rays) size(r, 1, 1 - .3f * p + .45f * q, 1); for (Dangler d : this.danglers) d.part.xRot += (.35f * p - .6f * q) * d.hang; }
			if (f == Plan.SPIDER) { if (gesture != Rig.GROUND) this.abdomen.xRot += .75f * p + .4f * q; for (int i = 0; i < 2; i++) rot(this.legs[i], 0, 0, (i == 0 ? 1 : -1) * (.7f * p + .3f * q)); } this.sting.xRot += .6f * p - .8f * q; return;
		}
		if (k.bow && gesture != Rig.CALL && gesture != Rig.GROUND) { this.arm(1, -1.2f * (p + q), -.1f, 0, -.1f); this.arm(0, -1.4f * p - .9f * q, .45f * p - .2f * q, .3f * q, 1.2f * p + .3f * q); (this.waist != NONE ? this.waist : this.spine).yRot += .3f * (p + .6f * q); this.turn(-.3f * (p + .6f * q)); this.nod(-.05f); return; } // tensa y suelta
		switch (gesture) {
			case Rig.SKY -> { this.arms(-2.75f * p - .95f * q, .05f, -.4f * p + .1f * q, .2f * p + .2f * q); this.weapon.xRot += k.armed ? .4f * q : 0; this.nod(-.45f * p + .2f * q); this.bend(-.16f * p + .22f * q); this.lift += legged ? 0 : 3 * p; }
			case Rig.SWEEP -> { this.arm(0, -1.4f * p - 1.35f * q, .8f * p - 1.05f * q, .1f, .5f * p); this.arm(1, -.35f * p + .5f * q, .2f * p, .35f * q, .6f * p); this.spine.yRot += -.45f * p + .55f * q; this.turn(.35f * p - .4f * q); this.weapon.xRot += k.armed ? 1 * (p + q) : 0; }
			case Rig.GROUND -> { this.arms(-1.35f * p - .5f * q, .3f * p, .15f * p + .55f * q, .7f * p); this.nod(-.15f * p + .35f * q); this.bend(-.12f * p + .38f * q); if (legged) this.crouch(.25f * p + .8f * q); }
			case Rig.CALL -> { float r = p + q; this.arm(0, -.75f * p - 2.45f * q + tense * .06f, .2f * p, .7f * p - .45f * q, .3f * p + .15f * q); this.arm(1, -.75f * p - 2.45f * q - tense * .06f, .2f * p, .7f * p - .45f * q, .3f * p + .15f * q); this.nod(.3f * p - .4f * q); this.bend(.18f * p - .14f * q); if (legged) this.crouch(.4f * p); else this.lift += 3 * q; this.cape.xRot += .35f * r; }
			case Rig.BEAM -> { this.arms(-.55f * p - 1.5f * q, .55f * p + .3f * q, .1f * p, 1.35f * p - .1f * q); this.weapon.xRot += k.armed ? 1.1f * q : 0; this.nod(.12f * p - .08f * q); this.bend(-.1f * p + .24f * q); if (legged) this.crouch(.45f * p + .3f * q); this.root.z += 1.5f * p - 1.5f * q; }
			default -> { this.arm(0, -1.95f * p - 1.45f * q, -.35f * p + .15f * q, .15f * p, 1.05f * p - .1f * q); this.weapon.xRot += k.armed ? .95f * q : 0; this.arm(1, -.95f * p + .45f * q, .15f * p, .2f * q, .3f * p); this.spine.yRot += .42f * p - .4f * q; this.turn(-.32f * p + .3f * q); this.bend(-.12f * p + .22f * q); if (legged) { this.thigh[1].xRot -= .15f * p + .5f * q; this.thigh[0].xRot += .2f * p + .4f * q; this.shin[1].xRot += .45f * q; } }
		}
		this.gape(.2f * p + .7f * q); this.wings(.45f * p - .2f * q, -.1f * p); for (int i = 0; i < this.bigs.length; i++) { this.bigs[i].y -= 5 * p - 6 * q; this.bigs[i].xRot -= .6f * p; } this.root.x += tense * .15f; this.abdomen.xRot += .4f * p;
	}

	/** Guardia: dura lo que dura el bloqueo, no lo que dura el gesto. */
	private void guard(float u, Rig g) {
		Traits k = this.traits; float sway = sin(g.t * .09f) * u; this.spine.yRot += .06f * sway; this.arms(.05f * sway, 0, 0, .06f * sway); this.nod(.03f * sway); if (k.beast) { this.nod(.5f * u); if (k.plan == Plan.SPIDER) { this.lift -= 1.5f * u; for (int i = 0; i < this.legs.length; i++) { int s = i % 2 == 0 ? 1 : -1; rot(this.legs[i], 0, -s * .12f * u, s * .42f * u); this.legb[i].zRot -= s * .25f * u; } this.head.z += 2 * u; } this.wings(-.2f * u, .7f * u); return; }
		if (k.shield) { this.arm(1, -.55f * u, .5f * u, .05f * u, .35f * u); this.arm(0, .3f * u, 0, .15f * u, .5f * u); this.spine.yRot += .2f * u; this.turn(-.2f * u); } else { this.arm(0, -1.15f * u, .6f * u, 0, .8f * u); this.arm(1, -1.25f * u, .65f * u, 0, .7f * u); this.weapon.zRot += k.armed ? .9f * u : 0; }
		this.bend(.16f * u); this.nod(.14f * u); if (this.thigh[0] != NONE && !k.air) this.crouch(.6f * u); this.wings(-.15f * u, .8f * u);
	}

	/** Aturdido o agotado: se desploma sobre sí mismo, jadea y se tambalea; es el momento de pegarle. */
	private void slump(float u, Rig g) {
		Traits k = this.traits; float pant = sin(g.t * .3f) * u, reel = sin(g.t * .13f) * u; boolean legs = this.thigh[0] != NONE && !k.air; if (this.pole != NONE) legs = false;
		this.gape(.5f * u + .15f * pant); this.head.zRot += reel * .2f; size(this.body, 1 + .02f * pant, 1, 1 + .035f * pant); this.wings(-.5f * u, .3f * u); this.tail(-.2f * u); this.cape.xRot += .15f * u; if (k.air) this.lift -= 3 * u - pant;
		switch (k.plan) {
			case QUAD, MIMIC -> { this.spine.xRot += .16f * u + .02f * pant; this.nod(.5f * u + .05f * pant); rot(this.spine, 0, 0, reel * .05f); if (!k.air) for (int i = 0; i < 2 && i < this.legs.length; i++) { this.legs[i].xRot -= (.55f + i * .2f) * u; this.legs[i].zRot += (i == 0 ? 1 : -1) * .18f * u; } if (this.waist != NONE) { this.waist.xRot += .35f * u; this.arms(-.3f * u, 0, .1f * u, 0); } }
			case SPIDER -> { this.bend(.35f * u); this.nod(.3f * u); for (int i = 0; i < this.legs.length; i++) { int z = i % 2 == 0 ? 1 : -1; rot(this.legs[i], 0, 0, z * (.38f + .03f * pant) * u); } this.arms(.25f * u, 0, .15f * u, 0); }
			case SERPENT -> { if (this.necks.length > 1) { this.necks[this.necks.length - 1].xRot += .55f * u; this.necks[0].xRot += .3f * u; this.head.xRot -= .2f * u; } else this.head.xRot += .25f * u; rot(this.head, 0, reel * .25f, 0); }
			case WORM, PLANT -> { this.bend(.9f * u + .05f * pant); for (ModelPart n : this.chain) n.zRot += reel * .06f; }
			case JELLY, CORE -> { float z = 1 - .08f * u + .03f * pant; size(this.root, z, z, z); this.root.xRot += .3f * u; this.root.zRot += reel * .2f; }
			default -> { float lean = (.62f + .04f * pant) * u * (legs ? 1 : .75f); this.bend(lean); rot(this.spine, 0, 0, reel * .07f); this.nod(.4f * u); this.arm(0, -lean * .95f + .06f * pant, .05f * u, .03f * u, 0); this.arm(1, -lean * .8f - .06f * pant, .05f * u, .03f * u, .1f * u); if (legs) { this.crouch(.85f * u); this.thigh[1].xRot -= .15f * u; } }
		}
	}

	// ---------------------------------------------------------------- jefes: reposo, llegada y cambio de fase
	/** Quieto entre golpes: respira hondo, pasa el peso de un pie al otro y, cada tanto, un gesto propio; la semilla decide ritmo, turno y cuál. */
	private void poise(Rig g, float live) {
		Traits k = this.traits; float v = g.calm * live * (1 - g.arrive); if (v < .01f) return; Plan f = k.plan; float o = k.seed, w = k.weight, x = g.poiseP + o * TAU, lean = sin(x + .5f * sin(x)) * v, air = sin(x * 1.9f + o * 3) * v; boolean human = this.arm[0] != NONE, legged = this.thigh[0] != NONE && !k.air && this.pole == NONE;
		size(this.body, 1 + .012f * air, 1, 1 + .025f * air); this.nod(-.03f * air); if (human) this.arms(.02f * air, 0, .035f * air, .05f * air);
		if (legged && !k.shamble) { this.root.x += lean * (1 + w); this.spine.zRot += lean * .05f; this.head.zRot -= lean * .045f; for (int i = 0; i < 2; i++) { float s = i == 0 ? 1 : -1, free = Math.max(0, s * lean); this.thigh[i].zRot += lean * .05f; this.thigh[i].xRot -= .1f * free; this.shin[i].xRot += .18f * free; } }
		else if (f == Plan.QUAD && !k.air) { this.root.x += lean * (.6f + w); this.spine.zRot += lean * .03f; this.head.zRot -= lean * .05f; for (int i = 0; i < 4 && i < this.legs.length; i++) this.legs[i].zRot += lean * .035f; }
		else if (f == Plan.SERPENT) { this.turn(lean * .14f); this.head.zRot += lean * .08f; }
		else { this.root.zRot += lean * .03f; this.head.zRot -= lean * .05f; }
		// ---- gesto ocasional: ocupa un tercio de cada ciclo
		float beat = x / (7 + 3 * o) + o * 5, u = (Mth.frac(beat) - .6f) / .36f; if (u <= 0 || u >= 1) return; int pick = Math.floorMod(Mth.floor(beat) + (int) (o * 97), 3), s = (int) (o * 53) % 2 == 0 ? 1 : -1, side = s > 0 ? 0 : 1; float e = sm(u / .3f) * (1 - sm((u - .62f) / .38f)) * v, m = sin(u * TAU * 2) * e;
		switch (f) {
			case QUAD, MIMIC -> { switch (pick) { // escarba, sacude la cabeza u olfatea el aire
				case 0 -> { this.nod(.28f * e); if (!k.air && this.legs.length > 1) { this.legs[side].xRot += -.3f * e + .4f * m; this.legs[side].y -= .8f * e; } this.tail(.2f * e); }
				case 1 -> { this.head.zRot += .22f * m; this.turn(.14f * m); this.gape(.35f * e); }
				default -> { this.nod(-.35f * e); this.turn(s * .3f * e); this.gape(.2f * e); this.tail(-.2f * e); } } if (human) this.arm(side, -.7f * e, .1f * e, .1f * e, .3f * e); this.wings(.3f * e, -.2f * e); }
			case SERPENT, WORM, PLANT -> { if (pick == 0) { this.bend(-.25f * e); this.gape(.6f * e); } else if (pick == 1) { this.turn(.35f * m); this.head.zRot += .15f * m; } else { this.nod(.3f * e); this.turn(s * .3f * e); this.gape(.25f * e); } }
			case SPIDER -> { if (pick == 0) for (int i = 0; i < 2 && i < this.legs.length; i++) this.legs[i].zRot += (i == 0 ? 1 : -1) * (.3f * e + .15f * m * (i == 0 ? 1 : -1)); else if (pick == 1) { this.abdomen.xRot += .3f * e; this.abdomen.yRot += .12f * m; } else { this.bend(-.2f * e); this.gape(.6f * e); } this.arms(-.3f * e, 0, .2f * e, .2f * e); }
			case JELLY, CORE -> { float z = 1 + (pick == 0 ? .07f : -.06f) * e; size(f == Plan.CORE ? this.head : this.body, z, 2 - z, z); this.root.zRot += s * (pick == 1 ? .12f : .04f) * e; this.root.xRot += (pick == 2 ? .15f : 0) * e; this.arms(-.4f * e, 0, .25f * e, 0); }
			default -> { if (!human) { this.nod(-.25f * e); this.wings(.5f * e, -.2f * e); this.gape(.4f * e); return; }
				switch (pick) {
					case 0 -> { if (k.armed) { this.arm(0, -1.05f * e, .1f * e, .1f * e, -.1f * e); this.weapon.xRot += .6f * e; this.spine.yRot += .14f * e; this.turn(-.14f * e); } else if (k.pound) { this.arms(-.75f * e, .55f * e, .1f * e, .8f * e + .2f * m); this.bend(.07f * e); } else { this.arms(-.6f * e, -.1f * e, .4f * e + .06f * m, .3f * e); this.nod(-.12f * e); } } // apunta, choca los puños o abre los brazos
					case 1 -> { this.head.zRot += s * .32f * e; this.nod(.1f * e); this.spine.zRot -= s * .05f * e; this.arm(side, -.1f * e, 0, .16f * e, .3f * e); } // cruje el cuello
					default -> { this.bend(k.grace ? .3f * e : -.12f * e); this.nod(k.grace ? .2f * e : -.2f * e); this.arm(side, -.35f * e, k.grace ? .5f * e : 0, .3f * e, .7f * e); this.arm(1 - side, .15f * e, 0, .25f * e, .1f * e); this.gape(.4f * e); } } // reverencia o pecho fuera
				this.wings(.3f * e, -.25f * e); }
		}
	}

	/** Llegada: encogido y casi inmóvil; las piernas empujan, luego el tronco, los brazos y al final la cabeza, que se alza mirando al rival. */
	private void arrive(float u, Rig g) {
		Traits k = this.traits; float legs = 1 - sm((u - .28f) / .34f), trunk = 1 - sm((u - .36f) / .34f), hands = 1 - sm((u - .44f) / .32f), brow = 1 - sm((u - .56f) / .3f), proud = bump((u - .55f) / .45f), hum = sin(u * 15) * bump(u / .5f) * .5f;
		this.bend((k.beast ? -.1f : .6f) * trunk - .16f * proud); this.nod(.6f * brow - .22f * proud); this.arms(-1.05f * hands, .6f * hands, .5f * proud, 1.3f * hands); this.head.zRot += .02f * hum; if (this.thigh[0] != NONE && !k.air) this.crouch(1.15f * legs);
		if (k.plan == Plan.QUAD && !k.air) for (int i = 0; i < 2 && i < this.legs.length; i++) this.legs[i].xRot -= (.6f + .2f * i) * legs; if (k.plan == Plan.SPIDER) for (int i = 0; i < this.legs.length; i++) this.legs[i].zRot += (i % 2 == 0 ? 1 : -1) * (.35f * legs + .12f * proud); this.gape(.8f * proud);
		this.wings(-.2f * hands + .55f * proud, .95f * hands - .2f * proud); this.tail(.25f * trunk - .2f * proud); this.cape.xRot += .3f * proud; if (k.air) this.lift += -5 * trunk + 2 * proud; if (k.plan == Plan.JELLY || k.plan == Plan.CORE) { float z = 1 - .45f * trunk + .07f * proud; size(this.root, z, z, z); }
		this.orbit.xScale = this.orbit.zScale = 1 - .7f * hands + .1f * proud; if (k.plan == Plan.WORM) this.lift -= this.top * .8f * trunk;
	}

	/** Cambio de fase: se dobla sobre la herida, tiembla conteniendo la fuerza y la suelta abriéndose del todo; después se asienta. */
	private void transform(float u, Rig g) {
		Traits k = this.traits; Plan f = k.plan; float open = sm((u - .4f) / .2f), fold = (sm(u / .22f) + .1f * bump((u - .18f) / .22f)) * (1 - open), burst = open * (1 - sm((u - .72f) / .28f)) * (1 + .12f * bump((u - .55f) / .25f)), shake = sin(u * 17) * fold * sm(u / .4f); boolean human = this.arm[0] != NONE, legged = this.thigh[0] != NONE && !k.air; int s = (int) (k.seed * 53) % 2 == 0 ? 1 : -1;
		this.root.x += shake * .25f; this.head.zRot += shake * .03f + s * .12f * fold; this.nod(.45f * fold - .4f * burst); this.gape(1.05f * burst); this.bend(human ? .5f * fold - .26f * burst : .15f * fold - .4f * burst); size(this.body, 1 - .03f * fold + .06f * burst, 1, 1 - .03f * fold + .08f * burst);
		if (legged) this.crouch(.95f * fold + .18f * burst); if (k.air || f == Plan.FLOATER) this.lift += (k.air ? -3 * fold : 0) + 5 * burst;
		if (human) switch ((int) (k.seed * 3 * .999f)) {
			case 0 -> this.arms(-1f * fold - .35f * burst, .7f * fold, 1.1f * burst, 1.35f * fold + .35f * burst); // brazos en cruz
			case 1 -> this.arms(-.9f * fold - 2.3f * burst, .6f * fold, .35f * burst, 1.3f * fold + .15f * burst); // clama al cielo
			default -> { int i = s > 0 ? 0 : 1; this.arm(i, -.95f * fold - 2.2f * burst, .65f * fold, .2f * burst, 1.3f * fold); this.arm(1 - i, -.5f * fold + .35f * burst, .5f * fold, .6f * burst, 1.1f * fold + .5f * burst); this.spine.yRot += s * (.2f * fold - .2f * burst); } // alza un solo brazo
		}
		if (f == Plan.QUAD && !k.air) for (int i = 0; i < 4 && i < this.legs.length; i++) this.legs[i].xRot += i < 2 ? -.3f * fold - .35f * burst : .1f * burst; if (f == Plan.SPIDER) for (int i = 0; i < 4 && i < this.legs.length; i++) { int z = i % 2 == 0 ? 1 : -1; rot(this.legs[i], 0, 0, z * (.2f * fold + (.8f - .3f * (i / 2)) * burst)); }
		if (f == Plan.JELLY || f == Plan.CORE) { float z = 1 - .2f * fold + .14f * burst; size(f == Plan.CORE ? this.head : this.body, z, z, z); } this.wings(-.3f * fold + .75f * burst, .7f * fold - .4f * burst); this.tail(.3f * fold - .4f * burst); this.cape.xRot += .1f * fold + .6f * burst; this.skirt2.xRot += .15f * burst; for (Dangler d : this.danglers) d.part.xRot += d.hang * (.12f * fold - .3f * burst); for (ModelPart b : this.bigs) b.y -= 7 * burst - 2 * fold;
	}

	/** Un jefe recién llegado: encogido y a oscuras, se yergue. */
	private void wake(float u) { this.bend(this.traits.beast ? -.1f * u : .55f * u); this.nod(.5f * u); this.arms(-1.05f * u, .55f * u, 0, 1.3f * u); if (this.thigh[0] != NONE && !this.traits.air) this.crouch(1.1f * u); this.wings(-.2f * u, .95f * u); this.lift -= (this.traits.air ? 4 : 0) * u; if (this.traits.plan == Plan.JELLY || this.traits.plan == Plan.CORE) size(this.root, 1 - .4f * u, 1 - .4f * u, 1 - .4f * u); this.orbit.xScale = this.orbit.zScale = 1 - .7f * u; if (this.traits.plan == Plan.WORM) this.lift -= this.top * .8f * u; }

	/** Codos y rodillas doblan hasta donde las piezas siguen unidas, y los brazos no dan la vuelta por detrás. */
	private void limits() {
		for (int i = 0; i < 2; i++) { this.fore[i].xRot = Mth.clamp(this.fore[i].xRot, Math.min(-1.7f, this.bent[i]), Math.max(.1f, this.bent[i])); this.shin[i].xRot = Mth.clamp(this.shin[i].xRot, Math.min(-.05f, this.bent[2 + i]), Math.max(1.6f, this.bent[2 + i])); this.arm[i].xRot = Math.max(this.arm[i].xRot, -3.15f); }
	}
	private static float low(Reach[] r) { float v = -999; for (Reach q : r) v = Math.max(v, q.low()); return v; }
	private static float over(Reach[] r) { float v = -999; for (Reach q : r) v = Math.max(v, q.over()); return v; }

	/** Baja el cuerpo hasta que el pie más bajo toca el suelo: ninguna pierna flota ni lo atraviesa. */
	private void plant() {
		Plan p = this.traits.plan; float drop = 0; if (!this.traits.air) { if (p == Plan.CHESS || p == Plan.IDOL) drop = -this.half * (Math.abs(sin(this.spine.zRot)) + Math.abs(sin(this.spine.xRot))); else if (this.feet.length > 0 && p != Plan.WORM && p != Plan.PLANT) drop = this.sole - low(this.feet); }
		if (this.pole != NONE) { this.pole.y += drop; drop = 0; } this.root.y += drop - this.lift;
	}
	private float ease(float[] f, int i, float to, boolean first) { return f[i] = first || this.dead ? to : f[i] + (to - f[i]) * this.rig.ease; }
	/** Saca del suelo manos, armas, alas, colas y telas girando su articulación. */
	private void clear() {
		float[] f = this.rig.fix; boolean first = f == null; if (first) f = this.rig.fix = new float[this.tips.length * 2 + 2]; int n = 0;
		if (this.hem != null) { float x = this.skirt.xRot, z = this.skirt.yScale, o = this.hem.over(); if (o > .2f) { this.hem.lift(this.skirt, false, .3f); o = this.hem.over(); if (o > .2f) this.skirt.yScale *= Math.max(.55f, 1 - o / Math.max(6, 24 - this.skirt.getInitialPose().y())); } this.skirt.xRot = x + this.ease(f, n, this.skirt.xRot - x, first); this.skirt.yScale = z * (1 + this.ease(f, n + 1, this.skirt.yScale / z - 1, first)); }
		for (Tip q : this.tips) { n += 2; if (q.dead && !this.dead) continue; float x = q.joint.xRot, z = q.joint.zRot; q.at.free(q.joint, q.z, q.max); q.joint.xRot = x + this.ease(f, n, q.joint.xRot - x, first); q.joint.zRot = z + this.ease(f, n + 1, q.joint.zRot - z, first); }
		float o = this.traits.plan == Plan.WORM || this.traits.plan == Plan.PLANT ? 0 : over(this.trunk); if (o > .2f) this.root.y -= o;
	}
	/** Deja caer el cuerpo entero hasta que algo lo sostiene. */
	private void settle(float k) { this.root.y += (24 - Math.max(low(this.feet), low(this.trunk))) * k; this.clear(); }

	// ---------------------------------------------------------------- muerte
	/** Gira todo el modelo alrededor de un punto a {@code h} píxeles del suelo. */
	private void topple(float x, float z, float h) { float y = 24 - h; this.root.xRot += x; this.root.zRot += z; this.root.x += y * sin(z) * cos(x); this.root.y += y - y * cos(x) * cos(z); this.root.z -= y * sin(x); }
	private static float bounce(float x) { return x >= 1 ? 1 : x < .7f ? (x / .7f) * (x / .7f) : 1 - .06f * sin((x - .7f) / .3f * PI); }

	private void die(float d) {
		Traits k = this.traits; float soft = sm(d * 2.5f), fall = bounce(sm((d - .22f) / .5f));
		switch (k.end) {
			case FALL -> { float kneel = sm(d / .3f) * (1 - sm((d - .4f) / .3f)); this.crouch(1.6f * kneel); this.nod(.5f * soft); rot(this.spine, .25f * kneel, 0, .1f * kneel); this.arms(.15f * soft - .5f * fall, 0, .15f + .5f * fall, .2f * soft); this.limits(); this.topple(1.5f * fall, .12f * fall, 0); this.head.yRot += .7f * fall; this.settle(1); }
			case CRUMBLE -> { // se desmonta pieza a pieza
				float a = sm(d / .2f); rot(this.spine, tremble(d, a), 0, tremble(d + .3f, a)); this.drop(this.arm[0], .12f, d, -.6f, .9f); this.drop(this.arm[1], .22f, d, .5f, -1.1f); this.drop(this.head, .34f, d, 1.1f, .7f); this.drop(this.wing[0], .1f, d, 0, -.7f); this.drop(this.wing[1], .16f, d, 0, .7f); this.drop(this.cape, .3f, d, .4f, .2f); this.drop(this.torso, .4f, d, .5f, .3f); this.drop(this.body, .46f, d, this.thigh[0] == NONE ? .25f : 1.25f, .3f); for (int i = 0; i < 2; i++) this.drop(this.thigh[i], .5f + i * .08f, d, i == 0 ? 1.45f : -1.4f, 0); for (ModelPart q : this.legs) q.xRot += .2f * soft; for (int i = 0; i < this.shards.length; i++) this.drop(this.shards[i], .1f + i * .05f, d, 1, 1); if (this.skirt != NONE) this.drop(this.skirt, .5f, d, .3f, 0);
			}
			case DISSOLVE -> { this.root.y -= 9 * d * d + 2 * soft; this.arms(-.7f * soft - .6f * d, 0, .9f * soft, .3f * soft); this.nod(-.7f * soft); this.bend(-.2f * soft); this.root.yRot += d * d * 4; size(this.root, 1 - .55f * d * d, 1 + .5f * d * d, 1 - .55f * d * d); }
			case TUMBLE -> { this.wings(.9f * soft, .4f * soft); this.nod(.5f * soft); this.root.xRot += .7f * sm(d * 1.4f); this.root.zRot += 2.4f * d * d; this.root.y += 26 * d * d; for (ModelPart q : this.legs) q.xRot += .4f * soft; }
			case CURL -> { for (int i = 0; i < this.legs.length; i++) { int s = i % 2 == 0 ? 1 : -1; rot(this.legs[i], 0, 0, s * .75f * soft); this.legb[i].zRot += s * 1.5f * soft; } this.topple(0, PI * fall, this.spine.getInitialPose().y() < 20 ? 24 - this.spine.getInitialPose().y() : 6); this.arms(-.8f * soft, .5f * soft, 0, .8f * soft); this.settle(1); this.root.y -= 4 * sin(fall * PI); }
			case WILT -> { if (this.segs.length > 0) { this.nod(.25f * soft); this.gape(.6f * soft); if (!k.air) this.rear(.5f * sin(Math.min(1, d * 2.5f) * PI)); for (int i = 0; i < this.segs.length; i++) this.segs[i].zRot += .4f * fall / 1.5f; this.root.zRot += this.coiled ? 0 : .5f * fall; if (this.coiled) { for (ModelPart n : this.necks) rot(n, .5f * fall, .15f * fall, .12f * fall); } if (k.air) this.root.y += 20 * d * d; else { this.root.y -= Math.max(0, over(this.feet)); this.clear(); } } else { for (ModelPart n : this.chain) rot(n, (.55f * fall - .25f * soft * (1 - fall)) , 0, .12f * fall); this.root.y += k.rooted ? 0 : this.top * (this.coiled ? 0 : .65f) * sm((d - .4f) / .6f); this.nod(.4f * fall); } }
			case BURST -> { float z = d < .55f ? 1 + .28f * d / .55f + sin(d * 90) * .03f : 1.28f * (1 - .92f * sm((d - .55f) / .4f)); size(this.root, z, z, z); this.root.y += (1 - z) * (k.air ? 8 : 24); this.root.yRot += d * d * 5; for (int i = 0; i < this.shards.length; i++) { this.shards[i].x *= 1 + d * 2; this.shards[i].z *= 1 + d * 2; } this.arms(-.6f * soft, 0, .8f * soft, 0); }
			case BUCKLE -> { for (int i = 0; i < this.legs.length; i++) { this.legs[i].xRot += (i < 2 ? -1.25f : 1.25f) * sm(d / .35f) * (i % 2 == 0 ? 1 : .85f); } float side = 1.3f * fall; this.topple(0, side, 0); this.nod(.35f * soft); this.head.zRot += .3f * fall; this.gape(.7f * soft); if (this.waist != NONE) { this.waist.xRot += .4f * soft; this.arms(-.3f * soft, 0, .4f * soft, 0); } this.settle(1); }
		}
	}
	private static float tremble(float d, float a) { return sin(d * 130) * .03f * a * (1 - sm((d - .4f) / .3f)); }
	/** Suelta una pieza en el instante {@code at}: cae hasta el suelo y queda ladeada. */
	private void drop(ModelPart p, float at, float d, float x, float z) { Reach r = this.pieces.get(p); if (r == null || d <= at) return; float u = bounce(Mth.clamp((d - at) / .38f, 0, 1)); rot(p, x * u, 0, z * u); p.y += (24 - r.low()) * u; }
}
