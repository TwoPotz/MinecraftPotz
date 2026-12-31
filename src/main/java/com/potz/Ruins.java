package com.potz;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Las 50 ruinas (0-49) y los 20 mitos griegos (50-69), leídos de /potz/ruins.json, que genera tools/ruins.py. */
public final class Ruins {
	/** {@code kind}: land, steep, nether o end. {@code rank}: dificultad de 0 a 9. */
	public record Site(int index, String id, String boss, String realm, int tier, int rank, String kind, double gravity, int color, List<String> hazards, List<String> mobs) {
		public boolean myth() { return this.index >= COUNT; }
		public boolean nether() { return this.kind.equals("nether"); }
		public boolean end() { return this.kind.equals("end"); }
		public int dim() { return this.nether() ? 1 : this.end() ? 2 : 0; }
	}
	public static final int COUNT = 50, DEVOURER = 9, ARCHITECT = 49;
	/** Ruinas y mitos seguidos: el índice es el que guardan las piezas de estructura. */
	public static final List<Site> ALL = load();
	private static final java.util.Map<String, Site> BY_BOSS = new java.util.HashMap<>();
	static { for (Site s : ALL) BY_BOSS.put(s.boss, s); }

	private Ruins() { }

	public static Site get(int i) { return i == Origin.INDEX ? Origin.SITE : ALL.get(i); }
	public static Site byBoss(String boss) { return Origin.ID.equals(boss) ? Origin.SITE : BY_BOSS.get(boss); }
	public static List<Site> ruins() { return ALL.subList(0, COUNT); }
	public static List<Site> myths() { return ALL.subList(COUNT, ALL.size()); }

	private static List<Site> load() {
		List<Site> out = new ArrayList<>();
		try (var in = new InputStreamReader(Ruins.class.getResourceAsStream("/potz/ruins.json"), StandardCharsets.UTF_8)) {
			JsonObject o = JsonParser.parseReader(in).getAsJsonObject();
			for (String part : new String[] {"ruins", "myths"}) for (JsonElement e : o.getAsJsonArray(part)) {
				JsonObject r = e.getAsJsonObject(); out.add(new Site(out.size(), r.get("id").getAsString(), r.get("boss").getAsString(), r.get("realm").getAsString(), r.get("tier").getAsInt(), r.get("rank").getAsInt(), r.get("kind").getAsString(), r.get("gravity").getAsDouble(), r.get("color").getAsInt(), list(r, "hazards"), list(r, "mobs")));
			}
		} catch (Exception e) { throw new IllegalStateException("ruins.json", e); }
		return List.copyOf(out);
	}
	private static List<String> list(JsonObject o, String k) { List<String> l = new ArrayList<>(); if (o.has(k)) for (JsonElement e : o.getAsJsonArray(k)) l.add(e.getAsString()); return List.copyOf(l); }
}
