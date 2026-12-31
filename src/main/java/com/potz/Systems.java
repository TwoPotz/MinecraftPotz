package com.potz;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;

/** Joyas, reliquias, talentos y mascotas leídos de /potz/systems.json, que genera tools/systems.py. */
public final class Systems {
	/** Joya o reliquia. {@code slot}: ring, amulet, belt o relic. */
	public record Trinket(String id, String slot, int tier, Map<String, Double> stats, String special) { }
	public record Node(String id, String stat, double per) { }
	public record Branch(String id, String icon, List<Node> nodes) { }
	/** id de la mascota -> jefe que la suelta. */
	public static final Map<String, String> PETS = new LinkedHashMap<>();
	public static final Map<String, Trinket> TRINKETS = new LinkedHashMap<>();
	public static final List<Branch> TALENTS = new ArrayList<>();
	/** 1: porcentaje; -1: porcentaje que resta; 0: cantidad. */
	private static final Map<String, Integer> STATS = new LinkedHashMap<>();

	private Systems() { }

	static {
		try (var in = new InputStreamReader(Systems.class.getResourceAsStream("/potz/systems.json"), StandardCharsets.UTF_8)) {
			JsonObject o = JsonParser.parseReader(in).getAsJsonObject(); o.getAsJsonObject("stats").entrySet().forEach(e -> STATS.put(e.getKey(), e.getValue().getAsInt()));
			for (JsonElement e : o.getAsJsonArray("jewels")) { JsonObject j = e.getAsJsonObject(); String id = j.get("id").getAsString(); TRINKETS.put(id, new Trinket(id, j.get("slot").getAsString(), j.get("tier").getAsInt(), stats(j), null)); }
			for (JsonElement e : o.getAsJsonArray("relics")) { JsonObject j = e.getAsJsonObject(); String b = j.get("boss").getAsString(), id = "relic_" + b; TRINKETS.put(id, new Trinket(id, "relic", b.equals(Origin.ID) ? 4 : Ruins.byBoss(b).tier(), stats(j), j.get("special").getAsString())); }
			for (JsonElement e : o.getAsJsonArray("talents")) { JsonObject j = e.getAsJsonObject(); List<Node> n = new ArrayList<>(); for (JsonElement x : j.getAsJsonArray("nodes")) { JsonObject k = x.getAsJsonObject(); n.add(new Node(k.get("id").getAsString(), k.get("stat").getAsString(), k.get("per").getAsDouble())); } TALENTS.add(new Branch(j.get("id").getAsString(), j.get("icon").getAsString(), List.copyOf(n))); }
			for (JsonElement e : o.getAsJsonArray("pets")) PETS.put(e.getAsJsonObject().get("id").getAsString(), e.getAsJsonObject().get("boss").getAsString());
		} catch (Exception e) { throw new IllegalStateException("systems.json", e); }
	}
	private static Map<String, Double> stats(JsonObject j) { Map<String, Double> m = new LinkedHashMap<>(); j.getAsJsonObject("stats").entrySet().forEach(e -> m.put(e.getKey(), e.getValue().getAsDouble())); return m; }
	static { for (Trinket t : TRINKETS.values()) for (String s : t.stats.keySet()) if (!STATS.containsKey(s)) throw new IllegalStateException(t.id + ": " + s); }

	/** "+6 % Daño": así se lee una estadística en cualquier ventana. */
	public static Component line(String stat, double v) {
		int k = STATS.getOrDefault(stat, 0); String n = java.math.BigDecimal.valueOf(v).setScale(1, java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
		return Component.literal((k < 0 ? "-" : "+") + n + (k == 0 ? " " : "% ")).append(Component.translatable("stat.potz." + stat));
	}
}
