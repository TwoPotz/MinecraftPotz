package com.potz;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Ficha de una criatura. {@code flags}: fly, fire, kite, swim, day, boss, frost. */
public record Spec(String id, int tier, double hp, double dmg, double ruin, double speed, double armor, float w, float h, float scale, String voice, String flags, Powers.Act hit, List<Powers.Power> powers) {
	public static final Map<String, Spec> ALL = new LinkedHashMap<>();

	public boolean is(String flag) { return flags.contains(flag); }
	public boolean boss() { return is("boss"); }
	/** Índice del jefe (0-9), que coincide con su mazmorra y su reino. */
	public int index() { return BOSSES.indexOf(id); }

	public static final List<String> BOSSES = List.of("crypt_warden", "weaver_queen", "crimson_pharaoh", "glacial_king", "mire_mother", "storm_lord", "obsidian_colossus", "forge_lord", "archlich", "void_devourer");
	/** Parte del daño que cada jefe llega a recibir: MAX_HEALTH no pasa de 1024. */
	static final double[] TAKEN = {1, .95, .9, .8, .72, .65, .58, .5, .44, .34};
	static final float[] SCALE = {2f, 1.9f, 2f, 2.1f, 2f, 2f, 3f, 2.4f, 2.1f, 2.7f};

	static void mob(String id, int tier, double hp, double dmg, double ruin, double speed, double armor, double w, double h, String voice, String flags, Powers.Act hit, Powers.Power... p) {
		ALL.put(id, new Spec(id, tier, hp, dmg, ruin, speed, armor, (float) w, (float) h, 1, voice, flags, hit, List.of(p)));
	}

	static void boss(String id, int tier, double hp, double dmg, double ruin, double speed, double w, double h, String voice, String flags, Powers.Act hit, Powers.Power... p) {
		ALL.put(id, new Spec(id, tier, hp, dmg, ruin, speed, 6, (float) w, (float) h, SCALE[BOSSES.indexOf(id)], voice, "boss " + flags, hit, List.of(p)));
	}

	static { Bestiary.register(); }
}
