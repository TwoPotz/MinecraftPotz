package com.potz;

import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;

/** Árbol de talentos: un punto por cada jefe vencido por primera vez, otro por cada dificultad y uno cada diez pisos de la Torre. */
public final class Talents {
	public static final int LEVELS = 5;
	private Talents() { }

	static int level(ServerPlayer p, Systems.Node n) { return Quests.count(p, "talent:" + n.id()); }
	static int earned(ServerPlayer p) {
		int n = Quests.count(p, "tower:best") / 10 + (Quests.count(p, "kill:" + Origin.ID) > 0 ? 3 : 0);
		for (Ruins.Site s : Ruins.ALL) { if (Quests.count(p, "kill:" + s.boss()) > 0) n++; if (Quests.count(p, "heroic:" + s.boss()) > 0) n++; if (Quests.count(p, "mythic:" + s.boss()) > 0) n++; } return n;
	}
	static int spent(ServerPlayer p) { int n = 0; for (Systems.Branch b : Systems.TALENTS) n += spent(p, b); return n; }
	static int spent(ServerPlayer p, Systems.Branch b) { int n = 0; for (Systems.Node k : b.nodes()) n += level(p, k); return n; }
	/** Puntos que hay que llevar gastados en la rama para abrir ese nodo. */
	static int gate(int index) { return index * 3; }

	static boolean learn(ServerPlayer p, Systems.Branch b, int i) {
		Systems.Node n = b.nodes().get(i); if (level(p, n) >= LEVELS || earned(p) - spent(p) <= 0 || spent(p, b) < gate(i)) return false;
		Quests.bump(p, "talent:" + n.id(), 1); Quests.atLeast(p, "talents:*", spent(p)); Stats.refresh(p); Fx.sound(p.level(), p.position(), SoundEvents.PLAYER_LEVELUP, .7f, 1.5f); return true;
	}
	static void forget(ServerPlayer p) { for (Systems.Branch b : Systems.TALENTS) for (Systems.Node n : b.nodes()) Quests.set(p, "talent:" + n.id(), 0); Stats.refresh(p); }
	static void stats(ServerPlayer p, Map<String, Double> m) { for (Systems.Branch b : Systems.TALENTS) for (Systems.Node n : b.nodes()) { int v = level(p, n); if (v > 0) m.merge(n.stat(), v * n.per(), Double::sum); } }
}
