package com.potz;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Ajustes de config/potz.json. {@code /potz reload} los aplica sin reiniciar; la separación de ruinas solo cuenta en terreno nuevo. */
public final class Config {
	/** Los nombres de los campos son las claves del archivo. */
	public double boss_health = 1, boss_damage = 1, creature_damage = 1, creature_frequency = 1, horde_frequency = 1, event_frequency = 1, experience = 1;
	/** Cuánto menos daño hace cada jugador por cada compañero extra: con 0.5, dos jugadores pegan 1/1.5 cada uno. */
	public double team_penalty = .5;
	/** De 0.1 a 1: fracción de las ruinas que se generan. */
	public double ruin_density = 1;
	/** Empujones: 1 es lo recomendado, 0 los quita. Los de las criaturas se suman entre todas y tienen tope. */
	public double creature_push = 1, boss_push = 1;
	/** Criaturas que atacan a la vez a un jugador; 0 lo decide la dificultad (2, 3 o 4). */
	public int attackers = 0;
	/** La dificultad del mundo decide cuántas criaturas salen y cuánto descansan entre ataques. */
	public boolean difficulty_scaling = true;
	/** Solo en tu pantalla: ritmo de patas, alas y gestos. */
	public double animation_speed = 1;
	public boolean revive = true, boss_music = true;
	public int revive_seconds = 20;

	/** Un ajuste de la pantalla de Ajustes: entre qué valores se mueve y de cuánto en cuánto. {@code mine}: solo cuenta en el cliente de cada uno. */
	public record Knob(int page, String id, char kind, double min, double max, double step, boolean mine) { }
	public static final int FEW = 0, GOOD = 1, MANY = 2;
	/** Tipos: % multiplicador, n número, b sí o no. Los nombres son los de los campos. */
	public static final java.util.List<Knob> KNOBS = java.util.List.of(
		new Knob(0, "difficulty_scaling", 'b', 0, 1, 1, false), new Knob(0, "creature_frequency", '%', 0, 3, .05, false), new Knob(0, "creature_damage", '%', 0, 3, .05, false), new Knob(0, "attackers", 'n', 0, 12, 1, false), new Knob(0, "creature_push", '%', 0, 2, .05, false),
		new Knob(1, "boss_health", '%', .1, 5, .05, false), new Knob(1, "boss_damage", '%', 0, 3, .05, false), new Knob(1, "boss_push", '%', 0, 2, .05, false), new Knob(1, "team_penalty", '%', 0, 1.5, .05, false),
		new Knob(2, "horde_frequency", '%', 0, 3, .05, false), new Knob(2, "event_frequency", '%', 0, 3, .05, false), new Knob(2, "experience", '%', 0, 5, .05, false), new Knob(2, "ruin_density", '%', .1, 1, .05, false),
		new Knob(3, "revive", 'b', 0, 1, 1, false), new Knob(3, "revive_seconds", 'n', 5, 120, 5, false), new Knob(3, "animation_speed", '%', .4, 1.5, .05, true), new Knob(3, "boss_music", 'b', 0, 1, 1, true));
	/** Tres puntos de partida; no tocan lo de cada pantalla ni la cantidad de ruinas. */
	public static java.util.Map<String, Double> preset(int k) {
		var m = new java.util.LinkedHashMap<String, Double>(); Config d = new Config(); for (Knob q : KNOBS) if (!q.mine && !q.id.equals("ruin_density")) m.put(q.id, d.read(q.id));
		if (k == FEW) { m.put("creature_frequency", .6); m.put("creature_damage", .7); m.put("attackers", 2.0); m.put("creature_push", .5); m.put("boss_health", .75); m.put("boss_damage", .7); m.put("boss_push", .7); m.put("horde_frequency", .5); }
		if (k == MANY) { m.put("creature_frequency", 1.4); m.put("creature_damage", 1.3); m.put("attackers", 5.0); m.put("boss_health", 1.4); m.put("boss_damage", 1.3); m.put("horde_frequency", 1.5); } return m;
	}
	public double read(String id) { try { Object o = Config.class.getField(id).get(this); return o instanceof Boolean b ? b ? 1 : 0 : ((Number) o).doubleValue(); } catch (ReflectiveOperationException e) { throw new IllegalArgumentException(id, e); } }
	public void write(String id, double v) {
		try { var f = Config.class.getField(id); if (f.getType() == boolean.class) f.setBoolean(this, v >= .5); else if (f.getType() == int.class) f.setInt(this, (int) Math.round(v)); else f.setDouble(this, v); } catch (ReflectiveOperationException e) { throw new IllegalArgumentException(id, e); }
	}
	static Knob knob(String id) { for (Knob k : KNOBS) if (k.id.equals(id)) return k; return null; }

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static volatile Config now = new Config();
	public static Config get() { return now; }
	private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("potz.json"); }

	/** @return null si todo fue bien, o el motivo por el que se conservan los ajustes anteriores. */
	public static String load() {
		Path f = file();
		try {
			Config c = new Config(); if (Files.exists(f)) { JsonObject o = JsonParser.parseString(Files.readString(f)).getAsJsonObject(); c = GSON.fromJson(o, Config.class); }
			now = c.clamp(); Files.createDirectories(f.getParent()); Files.writeString(f, GSON.toJson(now)); return null;
		} catch (Exception e) { Potz.LOG.error("config/potz.json no se pudo leer; siguen los ajustes anteriores", e); return String.valueOf(e.getMessage()); }
	}
	/** Cambia los ajustes y los guarda. Se trabaja sobre una copia: quien esté leyendo los anteriores termina con ellos. */
	public static synchronized void edit(java.util.function.Consumer<Config> change) {
		Config c = GSON.fromJson(GSON.toJson(now), Config.class); change.accept(c); now = c.clamp();
		try { Files.createDirectories(file().getParent()); Files.writeString(file(), GSON.toJson(now)); } catch (Exception e) { Potz.LOG.error("No se pudo guardar config/potz.json; los ajustes valen hasta cerrar", e); }
	}
	/** Usado también por las pruebas: ajustes en memoria, sin tocar el archivo. */
	public static void use(Config c) { now = c.clamp(); }

	/** Parte de las criaturas que sale según la dificultad. */
	static double crowding(net.minecraft.world.Difficulty d) { return !now.difficulty_scaling ? 1 : switch (d) { case PEACEFUL -> 0; case EASY -> .45; case NORMAL -> .75; case HARD -> 1; }; }
	/** Tope de criaturas sueltas a menos de 48 bloques de un jugador. */
	static int cap(net.minecraft.world.Difficulty d) { return (int) Math.ceil((!now.difficulty_scaling ? 12 : switch (d) { case PEACEFUL -> 0; case EASY -> 5; case NORMAL -> 8; case HARD -> 12; }) * Math.max(1, now.creature_frequency)); }
	/** Tamaño de las oleadas. */
	static int pack(net.minecraft.world.Difficulty d, int n) { return !now.difficulty_scaling || d == net.minecraft.world.Difficulty.HARD ? n : Math.max(3, (int) Math.round(n * (d == net.minecraft.world.Difficulty.NORMAL ? .8 : .6))); }

	private Config clamp() {
		this.creature_push = in(this.creature_push, 0, 3); this.boss_push = in(this.boss_push, 0, 3); this.attackers = (int) in(this.attackers, 0, 12); this.animation_speed = in(this.animation_speed, .4, 1.5);
		this.boss_health = in(this.boss_health, .1, 10); this.boss_damage = in(this.boss_damage, 0, 10); this.creature_damage = in(this.creature_damage, 0, 10); this.creature_frequency = in(this.creature_frequency, 0, 3); this.horde_frequency = in(this.horde_frequency, 0, 10); this.event_frequency = in(this.event_frequency, 0, 10);
		this.experience = in(this.experience, 0, 20); this.team_penalty = in(this.team_penalty, 0, 2); this.ruin_density = in(this.ruin_density, .1, 1); this.revive_seconds = (int) in(this.revive_seconds, 5, 120); return this;
	}
	private static double in(double v, double a, double b) { return Double.isNaN(v) ? 1 : Math.clamp(v, a, b); }
}
