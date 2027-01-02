package com.potz;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Ficha de una criatura. {@code flags}, separadas por espacios: fly fire kite swim day boss frost shell thorns climb statue mimic burst rebirth reflect pack regen rooted low, y x1.8 (escala). */
public record Spec(String id, int tier, double hp, double dmg, double ruin, double speed, double armor, float w, float h, float scale, String voice, String flags, Powers.Act hit, List<Powers.Power> powers) {
	public static final Map<String, Spec> ALL = new LinkedHashMap<>();

	/** Mascotas y gente del campamento: tienen ficha y modelo, pero no son criaturas del bestiario. */
	public static final Map<String, Spec> EXTRA = new LinkedHashMap<>();
	public static Spec find(String id) { Spec s = ALL.get(id); return s != null ? s : EXTRA.get(id); }
	/** Nombre del modelo y la textura: una mascota comparte los de su especie. */
	public String look() { return this.id.startsWith("pet_") ? this.id.substring(4) : this.id.startsWith("eco_") ? this.id.substring(4) : this.id; }

	/** Lo que pesa al moverse: 0 un diablillo, 1 un coloso. */
	public float heft() { return Math.clamp((this.h * this.scale - 1.2f) / 6 + (this.w / this.h - .4f) * .4f, 0, 1); }
	/** Cuánto se alarga una habilidad según el cuerpo; las que ya son un canto largo, poco. */
	public double tempo(Powers.Power p) { double k = p.windup() < 3 ? 1 : (this.boss() ? 1.4 : 1.35) + .35 * this.heft(); return p.windup() >= 28 ? 1 + (k - 1) * .3 : k; }
	/** Ticks desde que echa el brazo atrás hasta que el golpe hace daño. */
	public int beat() { return Math.round(10 + 9 * this.heft()); }

	public boolean is(String flag) { return (" " + this.flags + " ").contains(" " + flag + " "); }
	public boolean boss() { return is("boss"); }
	/** Lugar del jefe: 0-49 ruina, 50-69 mito; -1 si no es jefe. */
	public int index() { Ruins.Site s = Ruins.byBoss(this.id); return s == null ? -1 : s.index(); }
	public int rank() { Ruins.Site s = Ruins.byBoss(this.id); return s == null ? this.tier * 2 : s.rank(); }

	/** Los 50 jefes con reino, en el orden de sus ruinas. */
	public static final List<String> BOSSES = Ruins.ruins().stream().map(Ruins.Site::boss).toList();
	/** Parte del daño que cada jefe llega a recibir según su rango: MAX_HEALTH no pasa de 1024. */
	private static final double[] TAKEN = {1, .95, .9, .8, .72, .65, .58, .5, .44, .34};
	private static final float[] SCALE = {2f, 1.9f, 2f, 2.1f, 2f, 2f, 2.6f, 2.4f, 2.1f, 2.3f};
	static double taken(Spec s) { Ruins.Site r = Ruins.byBoss(s.id); return r.index() == Origin.INDEX ? .2 : r.index() == Ruins.ARCHITECT ? .28 : r.myth() ? 1 - .05 * r.rank() : TAKEN[r.rank()]; }

	static void mob(String id, int tier, double hp, double dmg, double ruin, double speed, double armor, double w, double h, String voice, String flags, Powers.Act hit, Powers.Power... p) {
		float scale = 1; for (String f : flags.split(" ")) if (f.matches("x[0-9.]+")) scale = Float.parseFloat(f.substring(1));
		ALL.put(id, new Spec(id, tier, hp, dmg, ruin, speed, armor, (float) w, (float) h, scale, voice, flags, hit, List.of(p)));
	}

	static void boss(String id, int tier, double hp, double dmg, double ruin, double speed, double w, double h, String voice, String flags, Powers.Act hit, Powers.Power... p) {
		ALL.put(id, new Spec(id, tier, hp, dmg, ruin, speed, 6, (float) w, (float) h, SCALE[BOSSES.indexOf(id)], voice, "boss " + flags, hit, List.of(p)));
	}

	/** Jefe de ruina nueva o guardián griego: vida y daño salen del rango de su lugar. */
	static void lord(String id, double scale, double speed, double w, double h, String voice, String flags, Powers.Act hit, Powers.Power... p) {
		Ruins.Site r = Ruins.byBoss(id); int k = r.rank(); boolean m = r.myth();
		ALL.put(id, new Spec(id, r.tier(), Math.min(1024, m ? 300 + 60 * k : 400 + 70 * k), m ? 12 + 1.4 * k : 14 + 1.55 * k, m ? 5 + .9 * k : 6 + k, speed, 6, (float) w, (float) h, (float) scale, voice, "boss " + flags, hit, List.of(p)));
	}

	static { Bestiary.register(); Creatures.register(); Lords.register(); Myths.register(); Origin.spec(); Allies.register(); }
}
