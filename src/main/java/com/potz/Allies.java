package com.potz;

import static com.potz.Arts.*;
import static com.potz.Powers.*;

import java.util.List;

/** Fichas de las mascotas (calcadas de su especie) y de la gente del campamento. */
final class Allies {
	private Allies() { }
	/** Vida y daño de una mascota recién conseguida; la velocidad es algo mayor que la de su especie para que no se quede atrás. */
	private static void ally(String id, double hp, double dmg, double speed, double scale) { Spec s = Spec.ALL.get(id); Spec.EXTRA.put("pet_" + id, new Spec("pet_" + id, s.tier(), hp, dmg, 2, speed, s.armor(), s.w(), s.h(), (float) scale, s.voice(), s.flags().replace("day", "").trim(), s.hit(), s.powers())); }
	private static void town(String job) { String id = "town_" + job; Spec.EXTRA.put(id, new Spec(id, 0, 100, 1, 0, .2, 0, .6f, 1.9f, 1, "villager", "", null, List.of())); }

	static void register() {
		ally("dire_wolf", 120, 9, .5, 1.15); ally("ember_hound", 130, 11, .45, 1); ally("plumed_raptor", 110, 10, .55, 1.15); ally("ice_mammoth", 320, 14, .4, 1.2); ally("bone_wyvern", 190, 13, .42, 1.2); ally("lantern_moth", 70, 6, .4, 1); ally("geode_beetle", 240, 10, .4, 1);
		Spec.EXTRA.put("pet_griffin", new Spec("pet_griffin", 3, 220, 14, 2, .45, 6, 1.5f, 1.9f, 1.15f, "parrot", "fly", BLEED, List.of(p(DASH, 12, 6, 4, 20, dash(2, 10, 1.3, BACK)), p(ROAR, 12, 10, 0, 10, scream(9, .8)))));
		for (String j : Townsfolk.JOBS) town(j); Echo.specs();
	}
}
