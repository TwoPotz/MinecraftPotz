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
	public boolean revive = true, boss_music = true;
	public int revive_seconds = 20;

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
	/** Usado también por las pruebas: ajustes en memoria, sin tocar el archivo. */
	public static void use(Config c) { now = c.clamp(); }

	private Config clamp() {
		this.boss_health = in(this.boss_health, .1, 10); this.boss_damage = in(this.boss_damage, 0, 10); this.creature_damage = in(this.creature_damage, 0, 10); this.creature_frequency = in(this.creature_frequency, 0, 3); this.horde_frequency = in(this.horde_frequency, 0, 10); this.event_frequency = in(this.event_frequency, 0, 10);
		this.experience = in(this.experience, 0, 20); this.team_penalty = in(this.team_penalty, 0, 2); this.ruin_density = in(this.ruin_density, .1, 1); this.revive_seconds = (int) in(this.revive_seconds, 5, 120); return this;
	}
	private static double in(double v, double a, double b) { return Double.isNaN(v) ? 1 : Math.clamp(v, a, b); }
}
