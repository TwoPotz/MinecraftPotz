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
	private Contracts() { }

	static int day(ServerPlayer p) { return (int) (p.level().getServer().overworld().getOverworldClockTime() / 24000) + 1; }
	static List<Task> today(ServerPlayer p) {
		Random r = new Random(day(p) * 341873128712L ^ p.getUUID().getLeastSignificantBits()); int t = Quests.count(p, "contract:tier"); List<String> prey = new ArrayList<>(); for (Horde.Band b : Horde.BANDS) if (b.tier() <= t && b.tier() >= t - 1) prey.addAll(b.mobs());
		List<Task> pool = new ArrayList<>(List.of(new Task("any", "kill:*", 25 + 5 * t, 4), new Task("boss", "bosses:*", 1, 8), new Task("horde", "horde:*", 1, 6), new Task("spawner", "spawner:*", 2, 5), new Task("forge", "forge:*", 1, 3), new Task("tower", "floors:*", 3, 6))); java.util.Collections.shuffle(pool, r);
		return List.of(new Task("hunt", "kill:" + prey.get(r.nextInt(prey.size())), 6 + t, 4), pool.get(0), pool.get(1));
	}
	/** Al cambiar el día se apunta por dónde iba cada contador. El nivel también queda fijo hasta mañana. */
	private static void roll(ServerPlayer p) {
		int d = day(p); if (Quests.count(p, "contract:day") == d) return; Quests.set(p, "contract:tier", Horde.reach(p)); Quests.set(p, "contract:day", d); List<Task> l = today(p);
		for (int i = 0; i < l.size(); i++) { Quests.set(p, "contract:base" + i, Quests.count(p, l.get(i).key())); Quests.set(p, "contract:paid" + i, 0); }
	}
	static int progress(ServerPlayer p, int i) { Task t = today(p).get(i); return Math.clamp(Quests.count(p, t.key()) - Quests.count(p, "contract:base" + i), 0, t.n()); }
	static boolean paid(ServerPlayer p, int i) { return Quests.count(p, "contract:paid" + i) > 0; }
	static boolean claim(ServerPlayer p, int i) {
		roll(p); Task t = today(p).get(i); if (paid(p, i) || progress(p, i) < t.n()) return false; Quests.set(p, "contract:paid" + i, 1); Quests.bump(p, "contracts:*", 1); int k = Quests.count(p, "contract:tier");
		Gear.give(p, "hunter_mark", t.marks()); Gear.give(p, Content.RAW[k], 4 + 2 * k); p.giveExperiencePoints(60 + 50 * k); Fx.sound(p.level(), p.position(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, .5f, 1.4f);
		if (paid(p, 0) && paid(p, 1) && paid(p, 2)) { Gear.give(p, "ascension_core", 1); p.sendSystemMessage(Component.translatable("potz.contract.all").withStyle(net.minecraft.ChatFormatting.GOLD)); } return true;
	}
	static void register() { Quests.onPlayerSecond(Contracts::roll); }
}
