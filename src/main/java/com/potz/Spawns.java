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
		// la expansión: cada paisaje tiene su propia fauna y ninguna especie domina
		add(over, "tin_soldier", 22, 3, 5); add(over, "marionette", 18, 1, 2); add(over, "jester", 14, 1, 1); add(over, "pumpkin_imp", 22, 2, 4); add(over, "spartoi", 26, 2, 3); add(over, "ink_ghoul", 16, 1, 2); add(over, "headsman", 9, 1, 1); add(over, "plague_medic", 10, 1, 1); add(over, "gargoyle", 9, 1, 1); add(over, "chest_mimic", 6, 1, 1); add(over, "porcelain_doll", 8, 1, 2); add(over, "geode_beetle", 8, 1, 2); add(over, "empusa", 8, 1, 1); add(over, "glass_knight", 10, 1, 1);
		for (String s : new String[] {"bone_wyvern", "blood_bat", "faceless", "chess_pawn", "chess_knight", "sculk_howler", "paradox", "gate_sentry", "crimson_mage"}) add(over, s, s.equals("blood_bat") || s.equals("chess_pawn") ? 10 : 7, 1, s.equals("blood_bat") || s.equals("chess_pawn") ? 3 : 1);
		add(any("plains", "forest", "meadow", "birch", "flower"), "lantern_moth", 40, 1, 3); add(any("plains", "forest", "savanna"), "scarecrow", 34, 1, 2); add(any("plains", "forest", "meadow"), "candle_monk", 26, 1, 1); add(any("cherry", "flower", "meadow", "birch", "sunflower"), "amber_wasp", 50, 2, 4);
		add(any("dark_forest", "swamp", "taiga", "pale", "mushroom", "lush"), "myconid", 50, 1, 3); add(any("beach", "shore", "river", "swamp", "ocean"), "drowned_sailor", 70, 1, 3); add(any("beach", "shore", "river", "swamp"), "cannon_crab", 60, 1, 2); add(any("beach", "shore", "river", "ocean"), "deep_diver", 26, 1, 1); add(any("beach", "shore", "ocean", "swamp"), "storm_jelly", 22, 1, 2); add(any("beach", "shore", "ocean"), "siren", 26, 1, 1); add(any("swamp", "river", "mangrove"), "giant_leech", 40, 1, 2);
		add(any("desert", "badlands"), "sand_worm", 40, 1, 1); add(any("desert", "badlands", "savanna", "peaks"), "star_acolyte", 36, 1, 1); add(any("desert", "badlands"), "sun_fragment", 14, 1, 1); add(any("snowy", "ice", "frozen", "grove"), "ice_mammoth", 34, 1, 1); add(any("snowy", "ice", "frozen", "jagged", "grove"), "yeti", 50, 1, 2);
		add(any("jungle", "bamboo"), "jade_guardian", 50, 1, 1); add(any("jungle", "bamboo"), "plumed_raptor", 80, 2, 4); add(any("jungle", "swamp", "lush"), "snapper_plant", 60, 1, 2); add(any("cherry", "bamboo", "taiga", "windswept"), "ronin", 46, 1, 1); add(any("windswept", "peaks", "slopes"), "stymphalian", 50, 2, 4);
		add(any("plains", "savanna", "meadow", "stony"), "hoplite", 34, 2, 4); add(any("savanna", "plains", "badlands"), "gladiator", 20, 1, 2); add(any("savanna", "plains", "meadow"), "centaur", 24, 1, 2); add(any("forest", "meadow", "hills", "flower"), "satyr", 26, 1, 2); add(any("forest", "flower", "birch", "cherry"), "dryad", 28, 1, 2); add(any("stony", "windswept", "desert", "peaks"), "petrified", 34, 1, 3);
		add(any("dark_forest", "jungle", "forest", "pale", "dripstone", "lush"), "weaver", 120, 1, 2); add(any("dark_forest", "jungle", "forest", "pale", "lush"), "broodling", 80, 4, 7);
		add(any("taiga", "snowy", "forest", "grove", "plains", "meadow", "windswept"), "dire_wolf", 70, 3, 5); add(any("forest", "jungle", "taiga", "grove", "swamp"), "thorn_ent", 50, 1, 2);
		add(any("desert", "badlands", "savanna"), "sand_wraith", 160, 1, 3); add(any("desert", "badlands", "savanna"), "scarab", 130, 1, 3);
		add(any("snowy", "ice", "frozen", "jagged", "grove"), "frost_knight", 140, 1, 2); add(any("snowy", "ice", "frozen", "jagged", "grove"), "frost_shade", 120, 1, 2);
		add(any("swamp", "river", "mangrove"), "bog_lurker", 160, 1, 2); add(any("swamp", "mangrove"), "bog_witch", 120, 1, 1);
		add(any("windswept", "peaks", "slopes", "meadow", "cherry", "stony"), "storm_harpy", 140, 1, 3); add(any("windswept", "peaks", "slopes", "stony"), "storm_golem", 80, 1, 1);
		Predicate<BiomeSelectionContext> nether = BiomeSelectors.foundInTheNether(); add(nether, "ember_hound", 45, 2, 4); add(nether, "magma_brute", 22, 1, 1); add(nether, "hell_knight", 25, 1, 2);
		add(nether.and(c -> { String p = c.getBiomeKey().identifier().getPath(); return p.contains("soul") || p.contains("warped"); }), "soul_reaper", 45, 1, 2); add(nether, "soul_reaper", 10, 1, 1);
		add(nether, "fire_djinn", 16, 1, 1); add(nether, "lava_serpent", 14, 1, 1); add(nether, "gilded_brute", 14, 1, 1); add(nether, "bone_wyvern", 8, 1, 1); add(nether, "empusa", 10, 1, 1); add(BiomeSelectors.includeByKey(Biomes.CRIMSON_FOREST), "crimson_mage", 40, 1, 2); add(BiomeSelectors.includeByKey(Biomes.CRIMSON_FOREST), "blood_bat", 40, 2, 4); add(BiomeSelectors.includeByKey(Biomes.WARPED_FOREST), "warped_stalker", 40, 1, 2); add(BiomeSelectors.includeByKey(Biomes.BASALT_DELTAS), "basalt_giant", 40, 1, 1);
		for (String s : new String[] {"paradox", "architect_drone", "faceless", "gate_sentry", "storm_jelly", "chess_knight"}) add(BiomeSelectors.foundInTheEnd(), s, 2, 1, 1);
		add(BiomeSelectors.foundInTheEnd(), "void_walker", 6, 1, 2); add(BiomeSelectors.foundInTheEnd(), "void_eye", 5, 1, 2);
	}

}
