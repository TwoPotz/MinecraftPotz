package com.potz;

import static com.potz.Arts.*;
import static com.potz.Powers.*;
import static com.potz.Spec.mob;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffects;

/** Las 56 criaturas de la expansión. Ninguna repite la combinación de otra. */
final class Creatures {
	private static final Act NIGHT = fx(MobEffects.DARKNESS, 4, 0), SLOW = fx(MobEffects.SLOWNESS, 4, 2), ROOT = fx(MobEffects.SLOWNESS, 2, 6), DIZZY = fx(MobEffects.NAUSEA, 6, 0), WEAK = fx(MobEffects.WEAKNESS, 6, 1);

	static void register() {
		// ---- nivel 0
		mob("lantern_moth", 0, 50, 6, 3, .3, 0, 1, .9, "phantom", "fly", BURN, p(DASH, 8, 5, 3, 14, dash(1.3, 8, 1.2, BURN)), p(CAST, 10, 9, 2, 14, strafe(4, 1.7, 0xffc860, .8, BURN)));
		mob("candle_monk", 0, 85, 6, 4, .26, 2, .6, 2.1, "evoker", "kite fire", BURN, p(CAST, 14, 4, 4, 22, volley(Bolt.Kind.FIRE, 1, 0, .9, 12, 2, 1)), p(CAST, 12, 11, 2, 16, pool(2, 5, 2.4, 100, 0xffe0a0, .4, SLOW)));
		mob("drowned_sailor", 0, 110, 9, 4, .26, 4, .7, 2.1, "drowned", "swim", null, p(CAST, 13, 7, 5, 18, hook(18, 0x70e0c0, .9, SLOW)), p(SPIN, 14, 8, 0, 5, slam(4.2, 14, 0x70e0c0, 1.1, BACK)));
		mob("cannon_crab", 0, 130, 8, 4, .24, 14, 1.3, 1.1, "turtle", "shell day", null, p(CAST, 18, 6, 5, 24, rain(ParticleTypes.LARGE_SMOKE, 1, 0, 3, 24, 1, 0xff7040, 1.4, BACK)), p(DASH, 8, 6, 2, 8, dash(1.1, 8, 1, null)), p(GUARD, 40, 11, 0, 6, riposte(44, 0xff7040, slam(4, 12, 0xff7040, 1.3, BACK))));
		mob("myconid", 0, 95, 7, 3, .25, 0, .9, 1.9, "mooshroom", "burst day", fx(MobEffects.POISON, 4, 0), p(CAST, 12, 7, 2, 14, volley(Bolt.Kind.SPORE, 5, .22, .8, 12, 1, .6)), p(CAST, 10, 14, 0, 16, heal(9, 15)));
		mob("tin_soldier", 0, 80, 7, 3, .28, 10, .6, 1.9, "iron_golem", "pack", null, p(CAST, 14, 5, 4, 20, volley(Bolt.Kind.COIN, 1, 0, 1.5, 12, 3, .6)), p(DASH, 8, 6, 2, 9, dash(1.2, 8, 1.2, null)), p(ROAR, 12, 13, 5, 20, chorus(14, 6, p(CAST, 12, 0, 0, 30, volley(Bolt.Kind.COIN, 3, .1, 1.4, 12, 1, .7)))));
		mob("scarecrow", 0, 120, 11, 5, .38, 2, .7, 2.3, "vindicator", "statue", fx(MobEffects.BLINDNESS, 2, 0), p(CAST, 10, 9, 4, 20, volley(Bolt.Kind.FEATHER, 7, .16, 1, 10, 1, .6)), p(SPIN, 14, 7, 0, 5, slam(4.5, 14, 0xff9030, 1.1, BLEED)));
		mob("pumpkin_imp", 0, 38, 5, 4, .4, 0, .7, 1.1, "vex", "burst fire", BURN, p(DASH, 6, 4, 3, 12, dash(1.3, 6, .8, BURN)));
		mob("amber_wasp", 0, 60, 7, 4, .36, 2, .9, .8, "bee", "fly pack day", VENOM, p(DASH, 7, 4, 3, 16, dash(1.7, 7, 1.3, VENOM)), p(CAST, 10, 9, 4, 16, volley(Bolt.Kind.HONEY, 3, .2, .9, 10, 1, .6)));
		mob("marionette", 0, 85, 7, 4, .32, 2, .6, 2, "skeleton", "", null, p(CAST, 12, 11, 2, 16, tether(5, 120, 0xff5070, .8)), p(DASH, 7, 5, 3, 9, dash(1.2, 7, 1.1, null)), p(SPIN, 12, 7, 0, 4, slam(3.6, 12, 0xff5070, 1, null)));
		mob("jester", 0, 80, 6, 4, .34, 0, .6, 2, "witch", "kite", null, p(CAST, 10, 13, 2, 18, clones("jester", 3, 160)), p(CAST, 8, 4, 3, 18, volley(Bolt.Kind.COIN, 3, .16, 1.3, 8, 2, .6)), p(CAST, 6, 8, 0, 6, hopTo(0xf0d030)));
		// ---- nivel 1
		mob("sand_worm", 1, 260, 14, 6, .26, 6, 1.3, 2.6, "ravager", "regen x1.4", BACK, p(BURIED, 36, 6, 3, 24, burrow(36, 4.2, 0xe8c060, 1.3, UP)), p(CAST, 14, 9, 3, 18, volley(Bolt.Kind.SAND, 7, .2, .9, 14, 1, .5)));
		mob("star_acolyte", 1, 110, 6, 5, .28, 2, .6, 2.1, "evoker", "kite", null, p(CAST, 12, 5, 4, 26, volley(Bolt.Kind.STAR, 2, .5, .6, 12, 2, .9)), p(CAST, 20, 12, 4, 24, colossus(4.5, 44, 0xffe890, 1.8, BURN)), p(CAST, 8, 9, 0, 6, hopTo(0x90a0ff)));
		mob("glass_knight", 1, 130, 11, 5, .29, 8, .7, 2.2, "allay", "reflect", BLEED, p(SPIN, 14, 6, 0, 5, slam(4.4, 14, 0xc0f0ff, 1.2, BLEED)), p(CAST, 14, 9, 3, 18, beam(20, .7, 20, 0xc0f0ff, 1.1, 3, .4, null)));
		mob("ink_ghoul", 1, 105, 9, 5, .32, 0, .8, 1.7, "slime", "climb", fx(MobEffects.BLINDNESS, 3, 0), p(CAST, 10, 5, 4, 18, volley(Bolt.Kind.INK, 3, .2, 1, 10, 1, .7)), p(BURIED, 26, 8, 3, 16, burrow(26, 2.8, 0x202060, 1.2, NIGHT)));
		mob("ice_mammoth", 1, 380, 16, 6, .24, 8, 2, 2.6, "ravager", "frost day x1.5", BACK.and(FREEZE), p(DASH, 20, 7, 5, 24, stampede(2, 2.2, 1.3, UP)), p(SLAM, 24, 8, 0, 8, slam(7, 24, 0xa8ecff, 1.1, FREEZE)));
		mob("jade_guardian", 1, 230, 13, 6, .23, 16, 1.2, 2.5, "iron_golem", "shell", BACK, p(CAST, 16, 10, 3, 22, track(90, 20, 0x50ff90, .6)), p(SLAM, 20, 7, 0, 7, slam(5.5, 20, 0x50ff90, 1.1, UP)));
		mob("plumed_raptor", 1, 95, 10, 5, .38, 4, .9, 1.5, "chicken", "pack day", BLEED, p(DASH, 8, 5, 5, 16, leap(2.6, 0xff6040, 1.2, BLEED)), p(DASH, 6, 4, 2, 7, dash(1.2, 6, 1, null)));
		mob("ronin", 1, 125, 12, 5, .32, 6, .6, 2, "vindicator", "", BLEED, p(DASH, 12, 5, 4, 18, dash(2.2, 12, 1.4, BLEED)), p(GUARD, 34, 9, 0, 7, riposte(38, 0xff80a0, trail(4, 1.7, 0xff3040, 1.5, 1, BLEED))), p(DASH, 8, 8, 4, 16, blink(0xff80a0, 1.2, null)));
		mob("yeti", 1, 270, 14, 6, .27, 6, 1.4, 2.7, "polar_bear", "frost day x1.2", FREEZE, p(SPIN, 10, 8, 0, 4.5, grab(28, 1.6, 1)), p(CAST, 18, 7, 5, 22, volley(Bolt.Kind.ROCK, 1, 0, 1.3, 16, 1, 1.5)), p(SLAM, 20, 9, 0, 7, slam(5.5, 20, 0xe0f4ff, 1, UP)));
		mob("snapper_plant", 1, 200, 13, 5, 0, 6, 1.3, 2.5, "hoglin", "rooted regen thorns day", VENOM, p(CAST, 12, 4, 3, 14, hook(14, 0xe04060, 1, VENOM)), p(CAST, 14, 8, 0, 12, rain(ParticleTypes.SPORE_BLOSSOM_AIR, 4, 3, 2.2, 20, 5, 0x60d040, .9, ROOT)));
		mob("hoplite", 1, 150, 11, 5, .27, 14, .7, 2.1, "vindicator", "shell pack", BACK, p(GUARD, 5, 8, 0, 12, GUARD_UP), p(SLAM, 14, 5, 2, 9, beam(8, .8, 13, 0xffc060, 1.3, 1, 0, SUNDER)), p(ROAR, 14, 14, 2, 14, chorus(12, 3, p(GUARD, 14, 0, 0, 20, GUARD_UP.and(after(16, beam(9, .8, 12, 0xffc060, 1.2, 1, 0, BACK)))))));
		mob("satyr", 1, 105, 8, 4, .34, 2, .7, 1.9, "goat", "kite day", DIZZY, p(ROAR, 14, 10, 0, 24, rally(18).and(heal(14, 12))), p(CAST, 10, 6, 3, 18, volley(Bolt.Kind.NOTE, 3, .3, .8, 10, 1, .8)), p(DASH, 8, 6, 1, 7, dash(1.6, 8, 1.1, BACK)));
		mob("dryad", 1, 115, 6, 5, .29, 2, .6, 2.2, "allay", "kite day regen", null, p(CAST, 14, 6, 3, 20, rain(ParticleTypes.CHERRY_LEAVES, 4, 3, 2.2, 20, 5, 0x90e060, 1, ROOT)), p(CAST, 10, 8, 0, 20, heal(14, 28)), p(CAST, 12, 12, 3, 16, cage(5, 70, 0x60c040, .8)));
		mob("spartoi", 1, 100, 10, 5, .33, 8, .6, 2, "skeleton", "rebirth pack", BLEED, p(DASH, 8, 5, 3, 11, dash(1.3, 8, 1.2, BLEED)), p(SPIN, 12, 7, 0, 4.5, slam(3.8, 12, 0xd8d0b0, 1.1, null)), p(ROAR, 10, 13, 3, 14, chorus(12, 7, p(DASH, 10, 0, 0, 20, leap(2.4, 0xd8d0b0, 1.1, BLEED)))));
		mob("petrified", 1, 210, 15, 6, .42, 16, .7, 2.1, "warden", "statue", STONE, p(SLAM, 16, 7, 0, 5, slam(4.5, 16, 0xa0a098, 1.1, STONE)));
		// ---- nivel 2
		mob("deep_diver", 2, 210, 13, 6, .25, 14, .9, 2.3, "drowned", "swim shell", null, p(CAST, 14, 6, 5, 22, hook(22, 0x50e0ff, 1.1, SLOW)), p(SLAM, 18, 8, 0, 6, slam(5, 18, 0x50e0ff, 1.1, NIGHT)), p(CAST, 12, 10, 4, 18, mines(4, 5, 0x50e0ff, 1.2, null)));
		mob("storm_jelly", 2, 150, 9, 7, .24, 0, 1.2, 1.7, "squid", "fly swim", CHAIN, p(CAST, 10, 10, 0, 9, halo(4, 4, 120, 0x90f0ff, .8)), p(CAST, 12, 7, 4, 20, lightning(3, 3, 2.2, 7, .9)));
		mob("geode_beetle", 2, 210, 12, 6, .28, 18, 1.3, 1.1, "silverfish", "shell", null, p(CAST, 10, 7, 2, 18, mines(5, 6, 0xe090ff, 1.2, BLEED)), p(DASH, 12, 7, 4, 14, dash(1.7, 12, 1.2, UP)));
		mob("headsman", 2, 220, 15, 6, .27, 6, .9, 2.5, "vindicator", "", EXECUTE, p(SLAM, 18, 5, 2, 9, trail(4, 1.9, 0xff4040, 1.3, 1, EXECUTE)), p(DASH, 14, 8, 5, 18, leap(3.4, 0xff4040, 1.4, BLEED)));
		mob("plague_medic", 2, 150, 8, 6, .29, 4, .6, 2.1, "witch", "kite", VENOM, p(CAST, 12, 6, 3, 20, pool(3, 5, 2.6, 130, 0xa0f040, .5, VENOM)), p(CAST, 10, 8, 0, 20, heal(14, 40)), p(CAST, 10, 6, 4, 18, volley(Bolt.Kind.POISON, 3, .25, .9, 10, 1, 1).and(DISPEL)));
		mob("giant_leech", 2, 170, 9, 7, .33, 2, 1.1, .8, "slime", "swim climb regen", LEECH.and(HUNGER), p(DASH, 7, 4, 2, 10, dash(1.3, 7, 1.1, LEECH)), p(ROAR, 10, 14, 0, 10, grow(.5, 160)), p(DASH, 10, 10, 1, 5, latch(70, 0xa02030, .35)));
		mob("gladiator", 2, 230, 14, 6, .3, 12, .7, 2.2, "piglin_brute", "", BLEED, p(CAST, 10, 9, 3, 14, volley(Bolt.Kind.WEB, 1, 0, 1.4, 10, 1, .4).and(after(24, dash(2, 6, 1.4, BLEED)))), p(SLAM, 12, 5, 2, 9, beam(8, .8, 12, 0xffd060, 1.2, 3, .35, null)), p(SPIN, 14, 7, 0, 5, slam(4.5, 14, 0xffd060, 1.1, BACK)));
		mob("porcelain_doll", 2, 90, 14, 7, .44, 8, .6, 1.6, "vex", "statue", disarm(50), p(DASH, 6, 5, 3, 14, blink(0xffb0d0, 1.2, BLEED)), p(CAST, 10, 10, 2, 14, scream(9, .8)));
		mob("gargoyle", 2, 240, 13, 7, .32, 18, 1.1, 2, "phantom", "statue fly", STONE, p(DASH, 10, 5, 4, 20, leap(3.6, 0xa0a0a0, 1.2, STONE)), p(CAST, 12, 8, 4, 16, strafe(5, 1.9, 0xff8040, .8, BURN)));
		mob("chest_mimic", 2, 240, 16, 7, .34, 12, 1, 1.1, "ravager", "mimic", BLEED, p(DASH, 8, 4, 2, 14, leap(2.8, 0xffd840, 1.3, BLEED)), p(CAST, 12, 7, 3, 14, hook(14, 0xe03050, 1.1, LEECH)), p(CAST, 10, 9, 3, 18, volley(Bolt.Kind.COIN, 9, .18, 1.1, 10, 2, .5)));
		mob("centaur", 2, 230, 13, 6, .36, 8, 1.3, 2.3, "horse", "kite day", BACK, p(CAST, 12, 4, 5, 28, volley(Bolt.Kind.FEATHER, 3, .1, 1.7, 12, 2, .8)), p(DASH, 14, 7, 5, 22, stampede(2, 2.3, 1.1, UP)));
		mob("empusa", 2, 175, 12, 7, .35, 4, .7, 2.1, "witch", "", LEECH.and(BURN), p(CAST, 10, 9, 2, 16, sing(16, 50, 0xff70a0).and(after(50, slam(4.5, 10, 0xffb040, 1.2, LEECH)))), p(DASH, 10, 5, 4, 14, dash(1.8, 10, 1.2, BURN)), p(CAST, 8, 12, 0, 20, clones("empusa", 2, 140)));
		mob("siren", 2, 160, 10, 7, .3, 2, .8, 2.1, "dolphin", "fly kite swim", DIZZY, p(CAST, 12, 8, 4, 26, sing(24, 80, 0x70d0ff)), p(CAST, 14, 5, 2, 20, volley(Bolt.Kind.NOTE, 5, .25, .8, 14, 1, .8)), p(CAST, 12, 11, 0, 8, scream(9, 1)));
		mob("stymphalian", 2, 130, 11, 6, .36, 12, 1, 1.2, "phantom", "fly pack day", BLEED, p(CAST, 10, 5, 4, 22, volley(Bolt.Kind.FEATHER, 7, .12, 1.4, 10, 1, .6)), p(DASH, 8, 6, 3, 18, dash(1.9, 8, 1.2, SUNDER)));
		// ---- nivel 3
		mob("bone_wyvern", 3, 280, 15, 8, .34, 8, 1.6, 2, "ender_dragon", "fly x1.3", BLEED, p(CAST, 14, 6, 4, 26, strafe(8, 2.2, 0x80ff80, 1, VENOM)), p(DASH, 12, 7, 5, 26, dash(2.4, 12, 1.3, BACK)), p(ROAR, 12, 12, 0, 12, scream(11, .8)));
		mob("blood_bat", 3, 75, 8, 6, .4, 0, .9, .9, "bat", "fly pack", LEECH, p(DASH, 6, 4, 2, 16, dash(1.8, 6, 1.2, LEECH)), p(DASH, 8, 10, 1, 5, latch(50, 0xff2040, .3)), p(ROAR, 8, 13, 3, 18, chorus(16, 6, p(DASH, 8, 0, 0, 24, dash(2, 8, 1.1, LEECH)))));
		mob("crimson_mage", 3, 190, 9, 9, .29, 4, .6, 2.2, "evoker", "kite fire", LEECH, p(CAST, 12, 5, 4, 24, volley(Bolt.Kind.BLOOD, 5, .14, 1.1, 12, 2, .8)), p(CAST, 14, 12, 2, 16, cage(6, 80, 0xff4060, 1)), p(CAST, 10, 10, 0, 10, drain(10, 4, 0xff4060, .5)));
		mob("warped_stalker", 3, 210, 15, 8, .34, 4, .7, 2.5, "enderman", "fire", SLOW, p(CAST, 12, 7, 3, 22, swap(3.4, 0x30ffd0, 1.3)), p(DASH, 10, 5, 2, 12, dash(1.6, 10, 1.2, null)), p(CAST, 12, 9, 2, 16, mines(4, 5, 0x30ffd0, 1.1, fx(MobEffects.LEVITATION, 2, 1))));
		mob("basalt_giant", 3, 620, 22, 9, .22, 16, 1.4, 2.9, "iron_golem", "fire x2.3", BACK.and(BURN), p(SLAM, 26, 6, 0, 12, wave(16, .6, 24, 0xff7020, 1, 2, UP)), p(CAST, 18, 8, 6, 28, volley(Bolt.Kind.ROCK, 3, .25, 1.3, 16, 1, 1.2)), p(CAST, 14, 10, 0, 26, pillars(9, 8, 0xff7020, 1)));
		mob("gilded_brute", 3, 330, 19, 8, .28, 18, 1.1, 2.4, "piglin_brute", "fire shell", SUNDER, p(SLAM, 18, 6, 0, 7, slam(5.5, 18, 0xffd840, 1.2, SUNDER)), p(SPIN, 10, 9, 0, 4.5, grab(24, 1.7, 1.1)), p(ROAR, 12, 13, 2, 20, grow(.4, 160)));
		mob("fire_djinn", 3, 210, 11, 9, .3, 4, .9, 2.3, "blaze", "fire fly kite", BURN, p(CAST, 14, 9, 4, 24, tornado(2, 120, .22, 0xff7030, 1)), p(CAST, 10, 5, 3, 24, volley(Bolt.Kind.SUN, 3, .3, .9, 10, 1, .8)), p(CAST, 12, 13, 0, 8, halo(5, 4.5, 100, 0xffa030, .8)));
		mob("lava_serpent", 3, 260, 15, 9, .34, 8, 1.1, 1.6, "strider", "fire regen", BURN, p(BURIED, 30, 6, 3, 22, burrow(30, 3.6, 0xff7a18, 1.4, BURN)), p(CAST, 12, 7, 2, 14, pool(3, 5, 2.6, 110, 0xff7a18, .5, BURN)), p(DASH, 8, 5, 3, 12, dash(1.7, 8, 1.1, BURN).and(wake(4, 5, 1.7, 80, 0xff7a18, .4, BURN))));
		mob("gate_sentry", 3, 250, 16, 9, .3, 10, .8, 2.6, "enderman", "", null, p(CAST, 12, 6, 4, 26, (m, l, t) -> { for (int i = 0; i < 3; i++) { double a = i * 2.094 + m.getRandom().nextDouble(); var o = t.position().add(Math.cos(a) * 7, 1.2, Math.sin(a) * 7); Fx.beam(l, m, o, t.position().add(0, 1, 0).add(t.position().add(0, 1, 0).subtract(o)), .9, 18 + i * 5, 0x70a0ff, m.dmg(1), m.ruin(1), null); } }), p(DASH, 10, 6, 4, 24, blink(0x70a0ff, 1.2, null)));
		// ---- nivel 4
		mob("faceless", 4, 260, 15, 10, .33, 6, .7, 2.3, "enderman", "kite", disarm(70), p(CAST, 14, 8, 2, 24, gaze(24, 50, 0xe0b0ff, .8)), p(CAST, 10, 11, 2, 20, clones("faceless", 3, 160)), p(DASH, 10, 5, 3, 20, blink(0xe0b0ff, 1.2, DISPEL)));
		mob("chess_pawn", 4, 220, 16, 9, .28, 16, .7, 1.9, "iron_golem", "pack", null, p(SLAM, 12, 4, 1, 8, beam(7, .9, 11, 0xffffff, 1.2, 2, 1.2, SUNDER)), p(ROAR, 14, 18, 0, 6, grow(.7, 240).and(heal(1, 60))));
		mob("chess_knight", 4, 310, 18, 10, .33, 14, 1.2, 2.4, "horse", "", BACK, p(DASH, 10, 4, 4, 22, combo(30, leap(3.4, 0xffffff, 1.2, UP), leap(3.4, 0xffd060, 1.2, BLEED))), p(SLAM, 16, 8, 0, 14, grid(3, 3, 26, 0xffffff, .9, 2)));
		mob("sculk_howler", 4, 290, 17, 11, .32, 8, 1, 2.5, "warden", "", NIGHT, p(ROAR, 14, 6, 0, 16, scream(14, 1.2)), p(CAST, 16, 8, 4, 24, beam(24, 1.2, 22, 0x30f0f0, 1.4, 1, 0, NIGHT)), p(CAST, 12, 11, 2, 18, haunt(6, 10, 2.4, 0x30f0f0, .9, null)));
		mob("paradox", 4, 230, 14, 11, .32, 4, .8, 2.2, "illusioner", "fly kite", fx(MobEffects.MINING_FATIGUE, 5, 2), p(CAST, 10, 5, 2, 26, haunt(7, 7, 2.2, 0xffe8b0, 1, null)), p(CAST, 12, 12, 0, 30, REWIND), p(CAST, 14, 10, 3, 20, timeStop(12, 30, 0xffe8b0, 1.2)));
		mob("sun_fragment", 4, 170, 12, 11, .34, 4, 1.1, 1.2, "blaze", "fly fire burst", BURN, p(CAST, 12, 5, 3, 22, volley(Bolt.Kind.SUN, 5, .3, .9, 12, 1, .8)), p(CAST, 12, 9, 0, 8, slam(5.5, 18, 0xffd040, 1.2, BURN)), p(CAST, 14, 12, 2, 20, track(80, 18, 0xffb020, .6)));
		mob("architect_drone", 4, 210, 12, 11, .32, 10, .8, 1.7, "allay", "fly kite reflect", null, p(CAST, 14, 7, 2, 26, grid(3, 3, 26, 0x60a0ff, 1, 2)), p(CAST, 12, 5, 4, 26, beam(26, .8, 20, 0x60a0ff, 1.2, 3, .5, null)), p(CAST, 12, 11, 2, 18, cage(5, 60, 0x60a0ff, 1)));
	}
}
