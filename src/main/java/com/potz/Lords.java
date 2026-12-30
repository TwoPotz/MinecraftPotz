package com.potz;

import static com.potz.Arts.*;
import static com.potz.Powers.*;
import static com.potz.Spec.lord;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffects;

/** Los 40 jefes nuevos. Cada uno tiene una mecánica firma, dos fases que la cambian y un juicio final. */
final class Lords {
	private static final Act NIGHT = fx(MobEffects.DARKNESS, 4, 0), SLOW = fx(MobEffects.SLOWNESS, 4, 2), ROOT = fx(MobEffects.SLOWNESS, 2, 6), DIZZY = fx(MobEffects.NAUSEA, 6, 0), NOP = null;
	private static Power end(int col) { return p(ROAR, 20, 25, 0, 40, doom(22, 2, 72, col, 2.5)).from(2); }
	private static Power call(String id, int n) { return p(CAST, 14, 18, 0, 40, summon(id, n, n + 2)); }
	private static Act fall(ParticleOptions q, int n, int col, Act hit) { return rain(q, n, 10, 2.8, 24, 4, col, 1.05, hit); }

	static void register() {
		int c = 0xffc860;
		lord("moth_abbot", 2.1, .3, 1.2, 2.7, "phantom", "fly", BURN, p(DASH, 12, 6, 4, 30, dash(2.2, 12, 1.3, BURN)), p(CAST, 14, 7, 0, 40, strafe(9, 2.3, c, 1.1, BURN)), p(CAST, 12, 11, 0, 30, halo(5, 6, 140, c, .8)), call("lantern_moth", 4), p(CAST, 60, 14, 0, 40, spiral(Bolt.Kind.STAR, 3, 70, .5, .7)).from(1), p(ROAR, 20, 24, 0, 40, eye(5, 200, 0x302040, .8)).from(2));
		c = 0x50d0c0;
		lord("drowned_admiral", 2.2, .27, 1.1, 2.6, "drowned", "swim", BLEED, p(CAST, 14, 6, 6, 32, hook(30, c, 1.1, SLOW)), p(CAST, 16, 7, 0, 40, fall(ParticleTypes.LARGE_SMOKE, 8, 0xff7040, BACK)), p(SLAM, 20, 7, 0, 10, slam(8, 20, c, 1.2, UP)), call("drowned_sailor", 3), p(CAST, 18, 11, 0, 40, curtain(5, 22, c, 1)).from(1), end(c));
		c = 0xf07a6a;
		lord("spore_king", 2, .24, 1.5, 3, "mooshroom", "regen", fx(MobEffects.POISON, 5, 1), p(CAST, 14, 6, 3, 34, volley(Bolt.Kind.SPORE, 9, .2, .8, 14, 2, .7)), p(CAST, 14, 9, 0, 40, pool(5, 12, 3.2, 160, c, .5, VENOM)), p(SLAM, 22, 7, 0, 12, slam(9, 22, c, 1.2, UP)), call("myconid", 3), p(CAST, 14, 10, 0, 40, mines(10, 14, 0xffe0c0, 1.2, DIZZY)).from(1), end(c));
		c = 0xe0b050;
		lord("clockmaker", 2.1, .29, 1.2, 2.7, "illusioner", "kite", fx(MobEffects.MINING_FATIGUE, 6, 2), p(CAST, 12, 5, 3, 36, volley(Bolt.Kind.GEAR, 5, .24, 1, 12, 2, .8)), p(CAST, 18, 8, 0, 40, sweep(2, 9, .32, 24, c, 1.1)), p(CAST, 12, 12, 0, 40, REWIND.and(hopTo(c))), call("tin_soldier", 4), p(CAST, 34, 14, 0, 40, timeStop(30, 38, c, 1.5)).from(1), p(CAST, 14, 9, 0, 40, combo(16, donut(4, 10, 24, c, 1.2), donut(10, 18, 24, c, 1.2), slam(5, 24, c, 1.2, UP))).from(1), end(c));
		c = 0xff9030;
		lord("harvest_king", 2.2, .29, 1.1, 3, "vindicator", "", BLEED, p(SPIN, 20, 6, 0, 12, slam(8, 20, c, 1.2, BLEED)), p(CAST, 12, 7, 4, 34, disc(3, 18, c, 1.1, BLEED)), p(CAST, 14, 9, 0, 40, volley(Bolt.Kind.FEATHER, 11, .18, 1, 14, 3, .6)), call("scarecrow", 2), p(DASH, 12, 9, 4, 40, blink(c, 1.4, NIGHT)).from(1), call("pumpkin_imp", 5).from(1), end(c));
		c = 0xffb020;
		lord("honey_empress", 2, .33, 1.6, 2.7, "bee", "fly", VENOM, p(DASH, 10, 5, 4, 32, stampede(3, 2.2, 1.1, VENOM)), p(CAST, 14, 7, 3, 34, volley(Bolt.Kind.HONEY, 7, .22, .9, 14, 2, .7)), p(CAST, 14, 10, 0, 40, pool(5, 12, 3.4, 170, c, .4, ROOT)), call("amber_wasp", 5), p(CAST, 14, 11, 2, 30, cage(8, 110, c, 1.2)).from(1), p(CAST, 50, 13, 0, 40, spiral(Bolt.Kind.POISON, 6, 80, .55, .7)).from(1), end(c));
		c = 0xff5070;
		lord("puppeteer", 2.3, .27, 1.1, 2.7, "evoker", "kite", null, p(CAST, 14, 7, 0, 36, tether(6, 150, c, 1)), p(CAST, 14, 6, 0, 40, (m, l, t) -> { for (int i = 0; i < 5; i++) { double a = m.getRandom().nextDouble() * 6.283; var q = Fx.ground(l, t.position().add(Math.cos(a) * i * 2.2, 1, Math.sin(a) * i * 2.2)); Fx.beam(l, m, q.add(0, 22, 0), q, 1.4, 22 + i * 4, 0xff5070, m.dmg(1.1), m.ruin(1.1), null); } }), p(CAST, 12, 9, 2, 40, clones("marionette", 4, 200)), call("marionette", 3), p(CAST, 10, 12, 4, 40, swap(5, c, 1.4)).from(1), p(CAST, 18, 14, 0, 40, curtain(6, 22, c, 1.1)).from(1), end(c));
		c = 0x80ff80;
		lord("eel_queen", 2.2, .33, 1.4, 2.3, "elder_guardian", "swim", CHAIN, p(CAST, 12, 5, 0, 40, lightning(8, 8, 2.8, 5, 1.1)), p(BURIED, 34, 9, 0, 40, burrow(34, 6, c, 1.4, CHAIN.and(UP))), p(CAST, 14, 9, 0, 24, halo(6, 7, 160, c, .9)), call("drowned_sailor", 3), p(CAST, 40, 13, 0, 40, spiral(Bolt.Kind.LIGHTNING, 5, 90, .6, .8)).from(1), p(CAST, 18, 9, 0, 40, track(140, 26, c, .7)).from(1), end(c));
		c = 0xff7040;
		lord("dune_worm", 2.6, .28, 1.3, 3, "ravager", "", BACK, p(BURIED, 40, 5, 0, 40, burrow(40, 7, 0xe8c060, 1.4, UP)), p(CAST, 14, 7, 0, 40, volley(Bolt.Kind.SAND, 13, .2, .9, 14, 2, .7)), p(ROAR, 16, 11, 0, 32, pull(28, 44, .2, c).and(after(46, slam(8, 16, c, 1.6, LEECH)))), call("sand_worm", 1), p(SLAM, 22, 9, 0, 40, wave(27, .8, 20, c, 1.1, 3, UP)).from(1), p(CAST, 14, 10, 0, 40, pillars(16, 15, 0xe8c060, 1.1)).from(1), end(c));
		c = 0x90a0ff;
		lord("astronomer", 2.1, .27, 1.2, 2.9, "evoker", "kite fly", null, p(CAST, 12, 5, 0, 40, volley(Bolt.Kind.STAR, 5, .5, .6, 12, 2, .8)), p(CAST, 20, 9, 0, 40, colossus(8, 56, 0xffe890, 2, BURN)), p(CAST, 14, 7, 0, 40, fall(ParticleTypes.END_ROD, 12, c, UP)), call("star_acolyte", 2), p(CAST, 30, 13, 0, 40, flip(34, c, 1.3)).from(1), p(CAST, 18, 9, 0, 40, sweep(5, 8, .22, 26, c, 1.1)).from(1), end(c));
		c = 0xc0f0ff;
		lord("mirror_twin", 2, .33, 1, 2.6, "player", "reflect", BLEED, p(DASH, 10, 4, 3, 34, blink(c, 1.3, BLEED)), p(SPIN, 14, 5, 0, 10, slam(6, 14, c, 1.3, BACK)), p(CAST, 10, 10, 0, 40, clones("glass_knight", 4, 220)), p(CAST, 20, 8, 0, 40, beam(34, 1, 22, c, 1.2, 7, .5, null)), p(CAST, 10, 11, 2, 40, swap(5, c, 1.4)).from(1), p(CAST, 10, 14, 0, 40, REWIND).from(1), end(c));
		c = 0xb0d0ff;
		lord("frozen_librarian", 2.1, .28, 1.2, 2.7, "stray", "frost kite fly", FREEZE, p(CAST, 12, 5, 0, 40, volley(Bolt.Kind.INK, 9, .2, 1, 12, 2, .7)), p(CAST, 14, 7, 0, 40, fall(ParticleTypes.WHITE_ASH, 12, c, FREEZE)), p(CAST, 12, 11, 0, 40, (m, l, t) -> { for (var e : Fx.foes(l, m, m.arena(), 40)) DISPEL.run(m, l, e); disarm(60).run(m, l, t); }), call("ink_ghoul", 3), p(CAST, 14, 9, 0, 40, tornado(3, 160, .24, c, 1)).from(1), p(CAST, 34, 14, 0, 40, timeStop(30, 36, c, 1.5)).from(1), end(c));
		c = 0x80ffd0;
		lord("ancient_mammoth", 2.5, .28, 1.9, 2.7, "ravager", "frost", BACK.and(FREEZE), p(DASH, 18, 6, 4, 40, stampede(4, 2.5, 1.2, UP)), p(SLAM, 24, 7, 0, 16, slam(11, 24, 0xa8ecff, 1.3, FREEZE)), p(SPIN, 12, 9, 0, 8, grab(30, 2.2, 1.4)), call("yeti", 1), p(SLAM, 22, 9, 0, 40, wave(28, .85, 20, 0xa8ecff, 1.1, 4, FREEZE)).from(1), p(CAST, 14, 11, 0, 40, pillars(18, 16, 0xa8ecff, 1.1)).from(1), end(c));
		c = 0x50ff90;
		lord("jade_idol", 2.4, .22, 1.5, 2.8, "iron_golem", "shell", STONE, p(CAST, 18, 7, 0, 40, track(150, 28, c, .8)), p(SLAM, 26, 6, 0, 13, slam(10, 26, c, 1.4, UP)), p(CAST, 18, 10, 0, 40, gaze(40, 60, 0xe8d060, .9)), call("jade_guardian", 2), p(CAST, 18, 11, 0, 40, grid(5, 4, 32, c, 1.1, 3)).from(1), p(CAST, 28, 9, 0, 40, beam(36, 1.5, 26, 0xe8d060, 1.4, 6, .35, null)).from(1), end(c));
		c = 0x40ffc0;
		lord("plumed_serpent", 2.3, .35, 1.5, 2.6, "ender_dragon", "fly", VENOM, p(DASH, 12, 5, 3, 40, dash(2.7, 12, 1.3, VENOM)), p(CAST, 14, 6, 0, 40, strafe(11, 2.5, 0xff5040, 1.1, BURN)), p(CAST, 12, 7, 0, 40, volley(Bolt.Kind.FEATHER, 13, .16, 1.2, 12, 2, .7)), call("plumed_raptor", 3), p(CAST, 14, 10, 0, 40, tornado(3, 160, .27, c, 1)).from(1), p(CAST, 14, 12, 0, 40, combo(26, leap(6, c, 1.3, UP), leap(6, c, 1.3, UP), leap(8, 0xff5040, 1.5, BLEED))).from(1), end(c));
		c = 0xff80a0;
		lord("oni_general", 2.2, .33, 1.1, 2.6, "piglin_brute", "", BLEED.and(SUNDER), p(DASH, 10, 4, 4, 36, dash(2.6, 10, 1.3, BLEED)), p(SPIN, 14, 5, 0, 10, combo(12, slam(6, 14, c, 1, null), donut(5, 11, 16, c, 1.2))), p(GUARD, 6, 9, 0, 14, GUARD_UP.and(after(45, trail(12, 2.1, 0xff3040, 1.4, 3, BLEED)))), call("ronin", 2), p(CAST, 12, 9, 0, 40, disc(5, 22, c, 1.1, BLEED)).from(1), p(DASH, 8, 6, 3, 40, combo(12, blink(c, 1.1, null), blink(c, 1.1, null), blink(0xff3040, 1.4, BLEED))).from(1), end(c));
		c = 0x40e0ff;
		lord("lantern_angler", 2.6, .27, 1.7, 2.1, "elder_guardian", "swim fly", NIGHT, p(CAST, 14, 7, 0, 40, sing(34, 70, c).and(after(72, slam(8, 12, c, 1.7, BLEED)))), p(DASH, 14, 6, 5, 36, dash(2.5, 14, 1.4, BLEED)), p(CAST, 12, 7, 0, 40, volley(Bolt.Kind.STAR, 4, .6, .55, 12, 2, .9)), call("deep_diver", 2), p(ROAR, 16, 13, 0, 40, eye(5, 160, 0x103040, .8)).from(1), p(CAST, 14, 9, 0, 40, mines(12, 15, c, 1.3, null)).from(1), end(c));
		c = 0xff80b0;
		lord("coral_matriarch", 2.2, .25, 1.4, 2.6, "elder_guardian", "swim regen thorns", VENOM, p(CAST, 14, 6, 0, 40, pillars(14, 14, c, 1.1)), p(CAST, 12, 6, 3, 36, volley(Bolt.Kind.SPORE, 9, .24, .9, 12, 2, .8)), p(CAST, 14, 9, 0, 34, cage(8, 110, c, 1.2)), call("storm_jelly", 2), p(CAST, 18, 10, 0, 40, curtain(6, 22, 0x50e0d0, 1.1)).from(1), p(CAST, 16, 20, 0, 40, heal(1, 45)).from(1), end(c));
		c = 0xe080ff;
		lord("geode_dragon", 2.4, .3, 1.9, 2.6, "ender_dragon", "fly shell", BLEED, p(CAST, 26, 6, 0, 40, beam(36, 1.3, 24, c, 1.3, 7, .3, null)), p(DASH, 14, 7, 5, 40, leap(8, c, 1.4, UP)), p(CAST, 12, 9, 0, 40, mines(12, 15, 0xffb0ff, 1.2, BLEED)), call("geode_beetle", 2), p(CAST, 40, 12, 0, 40, spiral(Bolt.Kind.STAR, 5, 80, .5, .7)).from(1), p(CAST, 14, 9, 0, 40, fall(ParticleTypes.END_ROD, 18, c, BLEED)).from(1), end(c));
		c = 0xff4040;
		lord("headless_executioner", 2.2, .29, 1.3, 2.7, "vindicator", "", EXECUTE.and(BLEED), p(SLAM, 18, 5, 0, 24, trail(12, 2.2, c, 1.3, 1, EXECUTE)), p(CAST, 12, 7, 4, 36, disc(1, 24, 0xc0c0c8, 1.6, EXECUTE)), p(DASH, 14, 7, 4, 40, leap(7, c, 1.5, BLEED)), call("headsman", 2), p(CAST, 18, 11, 0, 40, curtain(7, 22, c, 1.2)).from(1), p(CAST, 12, 9, 0, 40, haunt(8, 9, 3, c, 1.2, null)).from(1), end(c));
		c = 0xa0f040;
		lord("plague_doctor", 2.1, .29, 1.1, 2.7, "witch", "kite regen", VENOM, p(CAST, 12, 5, 0, 40, pool(5, 11, 3.2, 180, c, .5, VENOM)), p(CAST, 12, 6, 3, 36, volley(Bolt.Kind.POISON, 7, .25, .9, 12, 2, .8)), p(CAST, 12, 10, 0, 40, (m, l, t) -> { for (var e : Fx.foes(l, m, m.arena(), 40)) DISPEL.run(m, l, e); }), call("plague_medic", 2), p(CAST, 12, 11, 0, 30, drain(30, 7, 0xff4050, .5)).from(1), call("giant_leech", 3).from(1), end(c));
		c = 0xffd060;
		lord("gladiator_champion", 2.2, .33, 1.2, 2.7, "piglin_brute", "shell", SUNDER, p(DASH, 12, 5, 4, 36, stampede(3, 2.3, 1.2, BACK)), p(CAST, 10, 7, 4, 34, volley(Bolt.Kind.WEB, 3, .2, 1.3, 10, 1, .4).and(after(26, leap(6, c, 1.5, SUNDER)))), p(SPIN, 14, 6, 0, 12, combo(14, slam(7, 14, c, 1, null), slam(9, 14, c, 1.2, UP))), call("gladiator", 2), p(CAST, 12, 9, 0, 40, disc(4, 22, c, 1.1, SUNDER)).from(1), p(ROAR, 12, 16, 0, 40, grow(.35, 220).and(rally(30))).from(1), end(c));
		c = 0x90c8ff;
		lord("sky_whale", 3, .27, 1.6, 1.9, "elder_guardian", "fly", BACK, p(CAST, 16, 6, 0, 40, strafe(12, 3, c, 1.2, UP)), p(CAST, 20, 9, 0, 40, leap(12, c, 1.7, UP)), p(CAST, 14, 8, 0, 40, tornado(3, 180, .24, 0xe0f0ff, 1)), call("storm_harpy", 3), p(ROAR, 16, 11, 0, 40, scream(30, 1)).from(1), p(CAST, 40, 13, 0, 40, spiral(Bolt.Kind.WIND, 5, 90, .6, .8)).from(1), end(c));
		c = 0xffb0d0;
		lord("porcelain_dancer", 2.1, .36, 1.1, 2.7, "vex", "", disarm(40), p(SPIN, 12, 5, 0, 40, combo(14, dash(2.2, 8, 1, BLEED), slam(6, 12, c, 1, null), dash(2.2, 8, 1, BLEED), slam(8, 14, c, 1.2, UP))), p(CAST, 12, 7, 3, 36, volley(Bolt.Kind.NOTE, 7, .3, .9, 12, 2, .8)), p(CAST, 16, 9, 0, 30, halo(6, 8, 160, c, .9)), call("porcelain_doll", 2), p(CAST, 18, 11, 0, 40, sweep(4, 10, .3, 24, c, 1.1)).from(1), p(CAST, 12, 12, 0, 40, clones("porcelain_doll", 4, 200)).from(1), end(c));
		c = 0x80ff80;
		lord("bone_dragon", 2.4, .31, 2, 3.2, "ender_dragon", "fly", BLEED, p(CAST, 16, 5, 0, 40, strafe(13, 2.9, c, 1.2, BLEED)), p(DASH, 14, 7, 5, 40, dash(2.8, 14, 1.4, BACK)), p(ROAR, 14, 10, 0, 30, scream(26, 1.1)), call("bone_wyvern", 1), p(CAST, 14, 9, 0, 40, volley(Bolt.Kind.BONE, 15, .15, 1.2, 14, 3, .7)).from(1), p(CAST, 18, 12, 0, 40, combo(34, leap(9, c, 1.4, UP), leap(9, c, 1.4, UP))).from(1), end(c));
		c = 0xff4060;
		lord("crimson_diva", 2.1, .28, 1.1, 2.8, "witch", "fire kite", DIZZY.and(LEECH), p(CAST, 14, 7, 0, 40, sing(36, 90, c)), p(CAST, 12, 5, 0, 40, volley(Bolt.Kind.BLOOD, 9, .2, 1, 12, 2, .8)), p(ROAR, 14, 8, 0, 30, scream(24, 1.2)), call("crimson_mage", 2), p(CAST, 18, 11, 0, 40, curtain(7, 22, c, 1.2)).from(1), p(CAST, 14, 12, 0, 30, drain(30, 8, c, .5)).from(1), end(c));
		c = 0x30ffd0;
		lord("warped_gardener", 2.2, .28, 1.2, 2.7, "enderman", "fire regen", ROOT, p(CAST, 14, 6, 0, 40, rain(ParticleTypes.WARPED_SPORE, 12, 10, 2.8, 24, 4, c, 1.1, ROOT)), p(CAST, 12, 7, 3, 40, swap(6, c, 1.4)), p(CAST, 12, 7, 4, 36, disc(2, 24, 0xff9a40, 1.3, BLEED)), call("snapper_plant", 2), p(CAST, 14, 9, 0, 36, tether(6, 160, c, 1.1)).from(1), p(CAST, 14, 11, 0, 40, mines(14, 16, 0xff9a40, 1.3, fx(MobEffects.LEVITATION, 2, 2))).from(1), end(c));
		c = 0xff9050;
		lord("basalt_organist", 2.3, .24, 1.3, 2.9, "blaze", "fire", BURN, p(CAST, 14, 6, 0, 40, pillars(16, 16, c, 1.2)), p(CAST, 16, 8, 0, 40, combo(16, donut(3, 9, 26, c, 1.1), donut(9, 15, 26, c, 1.1), donut(15, 22, 26, c, 1.1))), p(CAST, 12, 6, 0, 40, volley(Bolt.Kind.NOTE, 11, .25, .9, 12, 2, .8)), call("lava_serpent", 2), p(ROAR, 14, 10, 0, 34, scream(28, 1.2)).from(1), p(CAST, 14, 9, 0, 40, fall(ParticleTypes.LAVA, 20, c, BURN)).from(1), end(c));
		c = 0xff2040;
		lord("vampire_count", 2.2, .35, 1.1, 2.5, "evoker", "", LEECH.and(BLEED), p(DASH, 10, 5, 3, 40, blink(c, 1.3, LEECH)), p(CAST, 12, 6, 0, 40, volley(Bolt.Kind.BLOOD, 7, .18, 1.2, 12, 2, .8)), p(CAST, 12, 9, 0, 30, drain(28, 7, c, .5)), call("blood_bat", 4), p(CAST, 14, 11, 0, 34, cage(8, 110, c, 1.3)).from(1), p(ROAR, 16, 14, 0, 40, eye(5, 180, 0x500010, .9)).from(1), end(c));
		c = 0xffd840;
		lord("gilded_tyrant", 2.3, .27, 1.6, 3, "piglin_brute", "fire shell", SUNDER, p(CAST, 12, 5, 0, 40, volley(Bolt.Kind.COIN, 17, .16, 1.1, 12, 3, .6)), p(SLAM, 22, 6, 0, 14, slam(10, 22, c, 1.4, SUNDER)), p(SPIN, 12, 9, 0, 8, grab(30, 2.2, 1.4)), call("chest_mimic", 2), p(CAST, 20, 11, 0, 40, colossus(10, 54, c, 2, SUNDER)).from(1), p(SLAM, 20, 9, 0, 40, wave(28, .9, 20, c, 1.1, 4, SUNDER)).from(1), end(c));
		c = 0xff7030;
		lord("ash_conductor", 2.2, .3, 1.2, 2.8, "blaze", "fire", BURN, p(DASH, 16, 5, 4, 40, stampede(4, 2.7, 1.2, BURN.and(UP))), p(CAST, 14, 6, 0, 40, trail(13, 2.2, c, 1.1, 5, BURN)), p(CAST, 12, 8, 0, 40, volley(Bolt.Kind.SUN, 5, .3, 1, 12, 2, .8)), call("hell_knight", 2), p(CAST, 18, 11, 0, 40, curtain(8, 22, c, 1.2)).from(1), p(CAST, 14, 9, 0, 40, tornado(3, 160, .28, c, 1.1)).from(1), end(c));
		c = 0x70a0ff;
		lord("gate_titan", 2.4, .24, 1.7, 3.3, "warden", "", BACK, p(SLAM, 26, 6, 0, 16, slam(12, 26, c, 1.4, UP)), p(CAST, 14, 7, 0, 40, (m, l, t) -> Fx.repeat(l, m, 6, 7, i -> { if (!Fx.alive(t)) return; double a = m.getRandom().nextDouble() * 6.283; var o = t.position().add(Math.cos(a) * 14, 1, Math.sin(a) * 14); Fx.beam(l, m, o, o.add(t.position().add(0, 1, 0).subtract(o).normalize().scale(28)), 1.4, 22, 0x70a0ff, m.dmg(1.1), m.ruin(1.1), null); })), p(ROAR, 14, 10, 0, 34, pull(32, 44, .22, c).and(after(46, donut(0, 9, 18, c, 1.5)))), call("gate_sentry", 2), p(CAST, 10, 9, 0, 40, swap(8, c, 1.6)).from(1), p(CAST, 30, 13, 0, 40, flip(34, c, 1.4)).from(1), end(c));
		c = 0xff90f0;
		lord("nebula_manta", 2.9, .32, 1.7, 1.4, "phantom", "fly", fx(MobEffects.LEVITATION, 1, 1), p(CAST, 14, 5, 0, 40, strafe(13, 2.8, c, 1.2, UP)), p(CAST, 12, 6, 0, 40, volley(Bolt.Kind.STAR, 7, .5, .6, 12, 2, .8)), p(CAST, 18, 9, 0, 40, colossus(9, 54, 0xffffff, 2, BURN)), call("storm_jelly", 3), p(CAST, 40, 11, 0, 40, spiral(Bolt.Kind.STAR, 6, 90, .5, .7)).from(1), p(ROAR, 14, 12, 0, 40, pull(34, 60, .2, 0xa040ff).and(after(62, slam(11, 18, c, 1.7, UP)))).from(1), end(c));
		c = 0x6080ff;
		lord("geometer", 2.2, .29, 1.1, 2.7, "illusioner", "fly kite reflect", null, p(CAST, 16, 6, 0, 40, grid(5, 4, 30, c, 1.2, 3)), p(CAST, 18, 7, 0, 40, beam(38, 1.1, 22, c, 1.3, 8, .785, null)), p(CAST, 14, 9, 0, 40, combo(12, cage(7, 90, c, 1.2), hopTo(c))), call("paradox", 2), p(CAST, 30, 12, 0, 40, flip(36, c, 1.4)).from(1), p(CAST, 18, 9, 0, 40, sweep(8, 9, .2, 27, c, 1.1)).from(1), end(c));
		c = 0xe0b0ff;
		lord("faceless_queen", 2.2, .3, 1.1, 3, "enderman", "kite", disarm(80), p(CAST, 16, 7, 0, 40, gaze(40, 70, c, 1)), p(CAST, 10, 9, 0, 40, clones("faceless", 5, 220)), p(CAST, 12, 5, 0, 40, volley(Bolt.Kind.VOID, 5, .35, .55, 12, 2, .9)), call("faceless", 2), p(CAST, 12, 8, 0, 40, haunt(9, 8, 3, c, 1.2, DISPEL)).from(1), p(ROAR, 14, 11, 0, 40, scream(32, 1.3)).from(1), end(c));
		c = 0xffffff;
		lord("black_king", 2.4, .26, 1.1, 2.9, "wither_skeleton", "shell", SUNDER, p(CAST, 18, 6, 0, 40, grid(5, 4, 32, c, 1.3, 4)), p(SLAM, 20, 6, 0, 13, slam(9, 20, 0xd0b050, 1.4, SUNDER)), p(CAST, 18, 8, 0, 40, (m, l, t) -> { for (int i = 0; i < 4; i++) { double a = i * 1.5708; Fx.beam(l, m, m.position().add(0, 1, 0), m.position().add(Math.cos(a) * 28, 1, Math.sin(a) * 28), 2, 26, 0xffffff, m.dmg(1.2), m.ruin(1.2), null); int n = i; Fx.later(l, 20, () -> { if (Fx.alive(m)) { double q = n * 1.5708 + .7854; Fx.beam(l, m, m.position().add(0, 1, 0), m.position().add(Math.cos(q) * 28, 1, Math.sin(q) * 28), 2, 26, 0xd0b050, m.dmg(1.2), m.ruin(1.2), null); } }); } }), call("chess_pawn", 4), call("chess_knight", 2).from(1), p(CAST, 10, 9, 0, 40, swap(7, c, 1.5)).from(1), end(c));
		c = 0x30f0f0;
		lord("echo_heart", 2.5, .22, 1.4, 2.4, "warden", "regen", NIGHT, p(ROAR, 14, 5, 0, 36, scream(28, 1.1)), p(SLAM, 20, 6, 0, 40, wave(28, .7, 18, c, 1.1, 4, null)), p(CAST, 24, 7, 0, 40, beam(36, 1.6, 22, c, 1.5, 3, .4, NIGHT)), call("sculk_howler", 1), p(CAST, 12, 8, 0, 40, haunt(10, 8, 3, c, 1.2, null)).from(1), p(ROAR, 16, 15, 0, 40, eye(4.5, 180, 0x04303a, 1)).from(1), end(c));
		c = 0xffe0a0;
		lord("chronophage", 2.5, .3, 1.3, 2.6, "illusioner", "fly", fx(MobEffects.MINING_FATIGUE, 6, 2), p(CAST, 30, 8, 0, 40, timeStop(36, 34, c, 1.5)), p(CAST, 12, 5, 0, 40, haunt(10, 7, 3, c, 1.2, null)), p(CAST, 18, 7, 0, 40, sweep(3, 12, .22, 27, c, 1.2)), p(CAST, 10, 12, 0, 40, REWIND.and(hopTo(c))), call("paradox", 2), p(CAST, 14, 9, 0, 40, combo(16, donut(3, 9, 24, c, 1.3), donut(9, 16, 24, c, 1.3), donut(3, 9, 24, c, 1.3))).from(1), p(CAST, 40, 11, 0, 40, spiral(Bolt.Kind.GEAR, 7, 100, .6, .7)).from(1), end(c));
		c = 0xffb020;
		lord("dead_sun", 2.6, .28, 1.8, 2, "blaze", "fire fly", BURN, p(CAST, 14, 5, 0, 40, volley(Bolt.Kind.SUN, 7, .3, 1, 12, 2, .9)), p(CAST, 20, 8, 0, 40, colossus(11, 54, c, 2.1, BURN)), p(CAST, 18, 8, 0, 40, track(160, 30, 0xfff0a0, .8)), call("sun_fragment", 3), p(CAST, 14, 8, 0, 40, fall(ParticleTypes.LAVA, 24, c, BURN)).from(1), p(CAST, 18, 10, 0, 40, sweep(7, 10, .18, 28, c, 1.2)).from(1), p(ROAR, 16, 15, 0, 40, eye(4.5, 180, 0xff6000, 1)).from(2), end(c));
		c = 0x60a0ff;
		lord("architect", 2.6, .3, 1, 2.9, "wither", "fly shell", BLEED.and(SUNDER), p(CAST, 16, 5, 0, 40, grid(5, 4, 28, c, 1.3, 4)), p(CAST, 18, 6, 0, 40, beam(38, 1.2, 20, 0xffffff, 1.3, 9, .7, null)), p(CAST, 14, 7, 0, 40, combo(10, pillars(14, 16, c, 1.2), cage(8, 100, c, 1.2))), p(DASH, 10, 6, 3, 40, blink(c, 1.3, SUNDER)), call("architect_drone", 3),
			p(CAST, 18, 8, 0, 40, curtain(8, 22, c, 1.3)).from(1), p(CAST, 34, 13, 0, 40, timeStop(36, 32, 0xffffff, 1.6)).from(1), p(CAST, 30, 13, 0, 40, flip(38, c, 1.5)).from(1), p(CAST, 14, 14, 0, 40, clones("chess_knight", 3, 240)).from(1),
			p(CAST, 40, 10, 0, 40, spiral(Bolt.Kind.STAR, 8, 100, .6, .7)).from(2), p(ROAR, 16, 14, 0, 40, eye(4, 200, 0x1030a0, 1.1)).from(2), p(ROAR, 20, 20, 0, 40, doom(22, 1, 62, c, 3)).from(2));
	}
}
