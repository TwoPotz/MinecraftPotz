package com.potz;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;

/** Tres encargos al día por jugador. Salen de la fecha y de su identidad: no hace falta guardarlos, solo por dónde iba al empezar el día. */
public final class Contracts {
	/** {@code key}: contador de misiones que mide; {@code n}: cuánto sube; {@code marks}: paga. */
	public record Task(String kind, String key, int n, int marks) { public Component text() { return this.kind.equals("hunt") ? Component.translatable("potz.contract.hunt", this.n, Component.translatable("entity.potz." + this.key.substring(5))) : Component.translatable("potz.contract." + this.kind, this.n); } }
	/** Dónde vive cada presa; el texto es potz.where.*. Tiene que decir lo mismo que {@link Spawns}. */
	private static final java.util.Map<String, String> WHERE = new java.util.HashMap<>();
	private static void where(String id, String mobs) { for (String m : mobs.split(" ")) WHERE.put(m, id); }
	static {
		where("any", "crypt_stalker bone_reaver plague_rat crystal_sentinel tin_soldier marionette jester pumpkin_imp spartoi plague_medic gargoyle empusa chess_pawn faceless paradox grave_brute deep_crawler ink_ghoul headsman chest_mimic porcelain_doll geode_beetle glass_knight bone_wyvern chess_knight sculk_howler gate_sentry"); where("flowers", "amber_wasp"); where("shore", "drowned_sailor deep_diver storm_jelly siren"); where("bog", "giant_leech bog_lurker"); where("sand", "sand_wraith scarab star_acolyte"); where("snow", "frost_knight frost_shade yeti ice_mammoth"); where("jungle", "plumed_raptor jade_guardian");
		where("damp", "myconid"); where("banks", "cannon_crab"); where("dunes", "sand_worm sun_fragment"); where("vines", "snapper_plant"); where("arena", "gladiator"); where("groves", "dryad"); where("stone", "petrified"); where("wilds", "thorn_ent"); where("marsh", "bog_witch"); where("warped", "warped_stalker"); where("basalt", "basalt_giant");
		where("woods", "satyr lantern_moth candle_monk"); where("farms", "scarecrow"); where("fields", "hoplite centaur"); where("wolves", "dire_wolf"); where("ronin", "ronin"); where("peaks", "storm_harpy stymphalian storm_golem"); where("weavers", "broodling weaver"); where("blood", "blood_bat crimson_mage"); where("nether", "ember_hound hell_knight fire_djinn gilded_brute lava_serpent magma_brute soul_reaper"); where("end", "void_walker architect_drone void_eye");
	}
	public static String where(String mob) { return WHERE.getOrDefault(mob, ""); }
	/** Cuándo sale: las peores del mundo normal, solo de noche. */
	public static String when(String mob) { String w = where(mob); return w.equals("nether") || w.equals("warped") || w.equals("basalt") || w.equals("end") ? "always" : w.equals("blood") ? "blood" : Spec.find(mob).tier() >= 3 ? "night" : "dark"; }
	static net.minecraft.world.item.ItemStack raw(ServerPlayer p) { int k = Quests.count(p, "contract:tier"); return new net.minecraft.world.item.ItemStack(Content.item(Content.RAW[k]), 4 + 2 * k); }
	static int xp(ServerPlayer p) { return 60 + 50 * Quests.count(p, "contract:tier"); }
	private Contracts() { }

	static int day(ServerPlayer p) { return (int) (p.level().getServer().overworld().getOverworldClockTime() / 24000) + 1; }
	/** Salen solo de los contadores, que el cliente también tiene: así los encargos fijados se pintan sin pedir nada. */
	public static List<Task> today(net.minecraft.world.entity.player.Player p) {
		Random r = new Random(Quests.count(p, "contract:day") * 341873128712L ^ p.getUUID().getLeastSignificantBits()); int t = Quests.count(p, "contract:tier"); List<String> prey = new ArrayList<>(); for (Horde.Band b : Horde.BANDS) if (b.tier() <= t && b.tier() >= t - 1) prey.addAll(b.mobs());
		List<Task> pool = new ArrayList<>(List.of(new Task("any", "kill:*", 25 + 5 * t, 4), new Task("boss", "bosses:*", 1, 8), new Task("horde", "horde:*", 1, 6), new Task("spawner", "spawner:*", 2, 5), new Task("forge", "forge:*", 1, 3), new Task("tower", "floors:*", 3, 6))); java.util.Collections.shuffle(pool, r);
		return List.of(new Task("hunt", "kill:" + prey.get(r.nextInt(prey.size())), 6 + t, 4), pool.get(0), pool.get(1));
	}
	/** Al cambiar el día se apunta por dónde iba cada contador. El nivel también queda fijo hasta mañana. */
	private static void roll(ServerPlayer p) {
		int d = day(p); if (Quests.count(p, "contract:day") == d) return; Quests.set(p, "contract:tier", Horde.reach(p)); Quests.set(p, "contract:day", d); List<Task> l = today(p);
		for (int i = 0; i < l.size(); i++) { Quests.set(p, "contract:base" + i, Quests.count(p, l.get(i).key())); Quests.set(p, "contract:paid" + i, 0); Quests.set(p, "contract:told" + i, 0); Quests.set(p, "pin:" + i, 0); }
	}
	public static int progress(net.minecraft.world.entity.player.Player p, int i) { Task t = today(p).get(i); return Math.clamp(Quests.count(p, t.key()) - Quests.count(p, "contract:base" + i), 0, t.n()); }
	public static boolean paid(net.minecraft.world.entity.player.Player p, int i) { return Quests.count(p, "contract:paid" + i) > 0; }
	static boolean claim(ServerPlayer p, int i) {
		roll(p); Task t = today(p).get(i); if (paid(p, i) || progress(p, i) < t.n()) return false; Quests.set(p, "contract:paid" + i, 1); Quests.set(p, "pin:" + i, 0); Quests.bump(p, "contracts:*", 1);
		Gear.give(p, "hunter_mark", t.marks()); Gear.give(p, raw(p)); p.giveExperiencePoints(xp(p)); Fx.sound(p.level(), p.position(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, .5f, 1.4f);
		if (paid(p, 0) && paid(p, 1) && paid(p, 2)) { Gear.give(p, "ascension_core", 1); p.sendSystemMessage(Component.translatable("potz.contract.all").withStyle(net.minecraft.ChatFormatting.GOLD)); } return true;
	}
	/** Avisa una vez cuando un encargo queda listo. */
	private static void tell(ServerPlayer p) { for (int i = 0; i < 3; i++) if (Quests.count(p, "contract:told" + i) == 0 && !paid(p, i) && progress(p, i) >= today(p).get(i).n()) { Quests.set(p, "contract:told" + i, 1); p.sendSystemMessage(Component.translatable("potz.contract.done", today(p).get(i).text(), Component.keybind("key.potz.hub")).withStyle(net.minecraft.ChatFormatting.GOLD)); Fx.sound(p.level(), p.position(), SoundEvents.NOTE_BLOCK_BELL.value(), .8f, 1.2f); } }
	static void register() { Quests.onPlayerSecond(p -> { roll(p); tell(p); }); }
}
