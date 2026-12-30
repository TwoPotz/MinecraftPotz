package com.potz;

import java.util.function.Predicate;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biomes;

/** Aparición natural. Los pesos compiten con los ~500 que suman los monstruos vanilla: cerca de la mitad de los monstruos serán nuestros. */
final class Spawns {
	private Spawns() { }

	private static Predicate<BiomeSelectionContext> any(String... parts) {
		return c -> { if (!BiomeSelectors.foundInOverworld().test(c) || none(c)) return false; String p = c.getBiomeKey().identifier().getPath(); for (String s : parts) if (p.contains(s)) return true; return false; };
	}
	private static boolean none(BiomeSelectionContext c) { return c.getBiomeKey() == Biomes.MUSHROOM_FIELDS || c.getBiomeKey() == Biomes.DEEP_DARK; }
	private static void add(Predicate<BiomeSelectionContext> where, String mob, int weight, int min, int max) { BiomeModifications.addSpawn(where, MobCategory.MONSTER, Content.MOBS.get(mob), weight, min, max); }

	static void register() {
		Predicate<BiomeSelectionContext> over = c -> BiomeSelectors.foundInOverworld().test(c) && !none(c);
		add(over, "crypt_stalker", 110, 1, 3); add(over, "bone_reaver", 90, 1, 2); add(over, "plague_rat", 90, 3, 6); add(over, "grave_brute", 36, 1, 1); add(over, "deep_crawler", 28, 1, 1); add(over, "crystal_sentinel", 16, 1, 1);
		add(any("dark_forest", "jungle", "forest", "pale", "dripstone", "lush"), "weaver", 120, 1, 2); add(any("dark_forest", "jungle", "forest", "pale", "lush"), "broodling", 80, 4, 7);
		add(any("taiga", "snowy", "forest", "grove", "plains", "meadow", "windswept"), "dire_wolf", 70, 3, 5); add(any("forest", "jungle", "taiga", "grove", "swamp"), "thorn_ent", 50, 1, 2);
		add(any("desert", "badlands", "savanna"), "sand_wraith", 160, 1, 3); add(any("desert", "badlands", "savanna"), "scarab", 130, 1, 3);
		add(any("snowy", "ice", "frozen", "jagged", "grove"), "frost_knight", 140, 1, 2); add(any("snowy", "ice", "frozen", "jagged", "grove"), "frost_shade", 120, 1, 2);
		add(any("swamp", "river", "mangrove"), "bog_lurker", 160, 1, 2); add(any("swamp", "mangrove"), "bog_witch", 120, 1, 1);
		add(any("windswept", "peaks", "slopes", "meadow", "cherry", "stony"), "storm_harpy", 140, 1, 3); add(any("windswept", "peaks", "slopes", "stony"), "storm_golem", 80, 1, 1);
		Predicate<BiomeSelectionContext> nether = BiomeSelectors.foundInTheNether(); add(nether, "ember_hound", 45, 2, 4); add(nether, "magma_brute", 22, 1, 1); add(nether, "hell_knight", 25, 1, 2);
		add(nether.and(c -> { String p = c.getBiomeKey().identifier().getPath(); return p.contains("soul") || p.contains("warped"); }), "soul_reaper", 45, 1, 2); add(nether, "soul_reaper", 10, 1, 1);
		add(BiomeSelectors.foundInTheEnd(), "void_walker", 6, 1, 2); add(BiomeSelectors.foundInTheEnd(), "void_eye", 5, 1, 2);
	}

}
