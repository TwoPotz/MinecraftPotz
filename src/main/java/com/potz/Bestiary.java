package com.potz;

import static com.potz.Arts.*;
import static com.potz.Powers.*;
import static com.potz.Spec.boss;
import static com.potz.Spec.mob;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffects;

/** Las 24 criaturas y los 10 jefes. {@code k} de cada habilidad multiplica el daño base de la ficha. */
final class Bestiary {
	static final int BONE = 0xb6ff4a, WEB = 0xff3060, SAND = 0xe8c060, ICE = 0xa8ecff, MIRE = 0x90e030, BOLT = 0x7fe0ff, OBS = 0xa24dff, FIRE = 0xff7a18, SOUL = 0x45f0e0, VOID = 0xc05cff;

	static void register() {
		// ---- nivel 0: hueso y seda
		mob("crypt_stalker", 0, 75, 7, 3, .31, 4, .6, 1.95, "husk", "", fx(MobEffects.DARKNESS, 3, 0), p(DASH, 10, 5, 4, 12, dash(1.1, 10, 1.2, BLEED)), p(ROAR, 8, 14, 5, 16, (m, l, t) -> { Fx.effect(m, MobEffects.INVISIBILITY, 50, 0); Fx.effect(m, MobEffects.SPEED, 50, 1); Fx.burst(l, ParticleTypes.LARGE_SMOKE, m.muzzle(), 20, .4, .02); after(46, blink(BONE, 1.3, BLEED)).run(m, l, t); }));
		mob("bone_reaver", 0, 95, 8, 4, .27, 8, .7, 2.3, "skeleton", "", null, p(SPIN, 18, 6, 0, 4.5, slam(4, 18, BONE, 1.3, BLEED)), p(CAST, 12, 8, 5, 16, volley(Bolt.Kind.BONE, 3, .18, 1.1, 12, 1, .8)), p(SLAM, 16, 12, 3, 14, crown(7, 3.4, 1.4, BONE, .8, null)));
		mob("grave_brute", 0, 185, 12, 5, .23, 6, 1.2, 2.5, "zombie", "", BACK, p(SLAM, 22, 7, 0, 6, slam(5.5, 22, BONE, 1.2, UP)), p(DASH, 14, 12, 6, 18, dash(1.3, 14, 1.1, null)), p(ROAR, 14, 11, 3, 16, haunt(5, 9, 1.8, 0x7a6a50, .5, fx(MobEffects.SLOWNESS, 2, 5))));
		mob("plague_rat", 0, 26, 4, 2, .36, 0, .7, .75, "silverfish", "day", fx(MobEffects.HUNGER, 8, 1).and(fx(MobEffects.POISON, 3, 0)), p(DASH, 5, 4, 2, 6, dash(.8, 5, 1, null)), p(ROAR, 8, 11, 3, 12, chorus(12, 5, p(DASH, 6, 0, 0, 16, dash(1, 6, 1.2, HUNGER)))));
		mob("weaver", 0, 85, 7, 3, .32, 4, 1.4, .95, "spider", "climb", VENOM, p(CAST, 10, 6, 4, 16, volley(Bolt.Kind.WEB, 1, 0, 1.3, 10, 2, .4)), p(DASH, 8, 5, 3, 9, dash(1.1, 8, 1.2, VENOM)));
		mob("broodling", 0, 19, 3, 2, .38, 0, .7, .45, "cave_spider", "climb", fx(MobEffects.POISON, 3, 0), p(DASH, 4, 4, 2, 6, dash(.9, 4, 1, null)), p(CAST, 8, 12, 0, 9, wake(4, 8, 1.3, 60, WEB, .3, fx(MobEffects.SLOWNESS, 2, 2))));
		// ---- nivel 1: hielo, arena y fango
		mob("dire_wolf", 1, 80, 8, 4, .37, 2, .9, 1.4, "wolf", "day", BLEED, p(ROAR, 12, 15, 3, 24, rally(20).and(after(16, chorus(16, 9, p(DASH, 8, 0, 0, 24, dash(1.4, 8, 1.2, BLEED)))))), p(DASH, 7, 5, 3, 9, dash(1.2, 7, 1.2, BLEED)));
		mob("thorn_ent", 1, 220, 13, 5, .22, 10, 1.4, 2.7, "creaking", "day thorns", BACK, p(CAST, 16, 7, 3, 16, rain(ParticleTypes.CHERRY_LEAVES, 4, 3, 2, 18, 6, 0x4f8a34, .9, fx(MobEffects.SLOWNESS, 3, 5))), p(SLAM, 20, 8, 0, 6, slam(5, 20, 0x6b4a2c, 1.1, UP)));
		mob("sand_wraith", 1, 100, 8, 5, .3, 2, .7, 2.1, "husk", "day", fx(MobEffects.BLINDNESS, 3, 0), p(CAST, 12, 6, 4, 18, volley(Bolt.Kind.SAND, 3, .15, 1.1, 12, 1, .7)), p(BURIED, 30, 9, 4, 18, burrow(30, 3, SAND, 1.3, fx(MobEffects.BLINDNESS, 4, 0))));
		mob("scarab", 1, 135, 8, 4, .28, 14, 1.2, .95, "silverfish", "day shell", null, p(GUARD, 5, 8, 0, 10, GUARD_UP), p(DASH, 10, 6, 3, 10, dash(1.3, 10, 1.4, UP)));
		mob("frost_knight", 1, 155, 11, 5, .26, 14, .7, 2.2, "stray", "frost shell", FREEZE, p(GUARD, 5, 9, 0, 12, GUARD_UP), p(SLAM, 16, 7, 2, 12, trail(6, 1.6, ICE, 1.1, 1, FREEZE)));
		mob("frost_shade", 1, 95, 6, 5, .3, 0, .7, 2.3, "vex", "frost kite fly", FREEZE, p(CAST, 12, 5, 4, 22, volley(Bolt.Kind.ICE, 5, .13, 1.0, 12, 1, .8)), p(CAST, 14, 11, 0, 14, rain(ParticleTypes.SNOWFLAKE, 5, 4, 2, 20, 5, ICE, 1, FREEZE)));
		mob("bog_lurker", 1, 145, 10, 5, .25, 8, 1.3, 1.05, "drowned", "swim", BLEED, p(ROAR, 10, 8, 4, 14, pull(14, 24, .22, MIRE)), p(SPIN, 14, 7, 0, 4.5, slam(4, 14, MIRE, 1.1, VENOM)));
		mob("bog_witch", 1, 100, 6, 4, .28, 0, .6, 2.1, "witch", "kite", null, p(CAST, 12, 5, 3, 18, volley(Bolt.Kind.POISON, 2, .2, .9, 12, 2, .9)), p(CAST, 10, 7, 0, 24, heal(14, 25)), p(CAST, 12, 12, 3, 20, rain(ParticleTypes.WITCH, 3, 3, 2.4, 22, 6, 0xa040ff, .8, fx(MobEffects.WEAKNESS, 8, 1))));
		// ---- nivel 2: tormenta y profundidad
		mob("storm_harpy", 2, 120, 10, 6, .32, 4, .8, 1.9, "phantom", "fly", null, p(DASH, 10, 4, 3, 20, dash(1.7, 10, 1.3, CHAIN)), p(CAST, 12, 9, 5, 22, lightning(2, 3, 2.2, 8, .9)));
		mob("storm_golem", 2, 290, 15, 7, .23, 14, 1.4, 2.7, "iron_golem", "", BACK.and(CHAIN), p(SLAM, 22, 7, 0, 7, slam(6, 22, BOLT, 1.1, CHAIN)), p(CAST, 14, 9, 5, 20, lightning(4, 4, 2.4, 7, .9)), p(GUARD, 50, 13, 0, 10, riposte(54, BOLT, donut(0, 7, 14, BOLT, 1.4).and(lightning(3, 5, 2.2, 5, .8)))));
		mob("deep_crawler", 2, 155, 11, 6, .33, 10, 1.2, .8, "endermite", "climb", VENOM, p(BURIED, 34, 7, 3, 20, burrow(34, 3.2, 0x30f0c0, 1.4, UP)), p(DASH, 8, 6, 2, 8, dash(1.1, 8, 1.1, VENOM)));
		mob("crystal_sentinel", 2, 155, 8, 7, .26, 10, .9, 1.9, "allay", "fly kite", null, p(CAST, 24, 5, 3, 26, beam(26, .7, 24, 0xf0a0ff, 1.4, 1, 0, null)), p(CAST, 26, 11, 3, 24, beam(24, .7, 26, 0xf0a0ff, 1.1, 5, .35, null)));
		// ---- nivel 3: fuego y almas
		mob("ember_hound", 3, 145, 12, 7, .35, 6, 1, 1.5, "wolf", "fire", BURN, p(ROAR, 10, 5, 2, 9, trail(5, 1.4, FIRE, .8, 3, BURN)), p(DASH, 7, 5, 4, 11, dash(1.4, 7, 1.2, BURN)));
		mob("magma_brute", 3, 325, 17, 8, .23, 12, 1.4, 2.8, "magma_cube", "fire", BACK.and(BURN), p(CAST, 14, 9, 4, 22, rain(ParticleTypes.LAVA, 6, 5, 2.6, 26, 6, FIRE, 1.1, BURN)), p(SLAM, 22, 7, 0, 7, wave(12, .7, 20, FIRE, 1, 1, BURN)));
		mob("soul_reaper", 3, 185, 13, 9, .31, 4, .7, 2.1, "wither_skeleton", "fire fly", LEECH.and(BLEED), p(SPIN, 14, 6, 0, 5, slam(4.5, 14, SOUL, 1.2, LEECH)), p(CAST, 10, 9, 0, 10, drain(10, 4, SOUL, .5)));
		mob("hell_knight", 3, 255, 16, 8, .28, 16, .8, 2.4, "wither_skeleton", "fire shell", BURN, p(DASH, 14, 7, 5, 16, dash(1.9, 14, 1.4, BURN).and(trail(7, 1.3, FIRE, .7, 1, BURN))), p(GUARD, 5, 10, 0, 8, GUARD_UP));
		// ---- nivel 4: vacío
		mob("void_walker", 4, 240, 17, 10, .33, 8, .7, 2.8, "enderman", "", fx(MobEffects.DARKNESS, 4, 0), p(DASH, 10, 4, 3, 24, blink(VOID, 1.3, BLEED)), p(CAST, 12, 9, 2, 14, pull(14, 26, .24, VOID).and(after(26, slam(4, 14, VOID, 1.2, null)))));
		mob("void_eye", 4, 185, 12, 10, .3, 6, 1.2, 1.3, "shulker", "fly kite", null, p(CAST, 12, 5, 3, 26, volley(Bolt.Kind.VOID, 3, .25, .55, 12, 2, .9)), p(CAST, 26, 9, 3, 26, beam(28, .9, 26, VOID, 1.5, 3, .3, fx(MobEffects.LEVITATION, 2, 1))));

		// ==== JEFES: cada uno con un lenguaje propio y tres fases ====
		boss("crypt_warden", 0, 400, 14, 6, .27, 1.1, 2.5, "wither_skeleton", "", BLEED,
			p(SLAM, 22, 6, 0, 9, slam(8, 22, BONE, 1.2, UP)), p(SPIN, 26, 9, 0, 14, donut(4.5, 13, 26, BONE, 1.3)), p(DASH, 14, 7, 6, 22, dash(2, 14, 1.3, BLEED)), p(CAST, 14, 18, 0, 40, summon("crypt_stalker", 3, 5)),
			p(CAST, 14, 9, 4, 30, rain(ParticleTypes.SOUL, 9, 8, 2.6, 24, 4, BONE, 1, null)).from(1), p(ROAR, 20, 22, 0, 40, summon("crypt_stalker", 4, 7).and(maze(2, 170, .03, BONE, .7)).and(after(60, crown(8, 5, 2, BONE, 1.1, UP)))).from(2));
		boss("weaver_queen", 0, 480, 14, 7, .33, 1.9, 2.5, "spider", "climb", VENOM,
			p(DASH, 12, 6, 5, 24, dash(2, 12, 1.2, VENOM)), p(CAST, 12, 7, 4, 30, volley(Bolt.Kind.WEB, 7, .2, 1.1, 12, 2, .5)), p(ROAR, 14, 16, 0, 40, summon("broodling", 6, 12)), p(CAST, 16, 8, 0, 30, trail(9, 2, WEB, 1.1, 5, VENOM)),
			p(BURIED, 40, 12, 0, 40, burrow(40, 5.5, WEB, 1.5, VENOM.and(UP))).from(1), p(CAST, 60, 16, 0, 40, spiral(Bolt.Kind.POISON, 4, 90, .5, .8)).from(1), p(ROAR, 20, 23, 0, 40, loom(7, 4.6, 30, 3, WEB, 1.1).and(after(100, leap(8, WEB, 1.5, VENOM)))).from(2));
		boss("crimson_pharaoh", 1, 560, 16, 8, .27, 1.1, 2.7, "husk", "kite", fx(MobEffects.BLINDNESS, 3, 0),
			p(CAST, 14, 6, 3, 32, volley(Bolt.Kind.SAND, 5, .16, 1.1, 14, 3, .8)), p(CAST, 40, 13, 0, 40, timeStop(30, 40, SAND, 1.6)), p(CAST, 18, 8, 0, 40, sweep(4, 6, .26, 22, 0xff4030, 1.1)), p(SPIN, 24, 9, 0, 12, donut(4, 12, 24, SAND, 1.3)),
			p(CAST, 14, 18, 0, 40, summon("scarab", 3, 4)).from(1), p(BURIED, 36, 12, 0, 40, burrow(36, 6, SAND, 1.5, UP)).from(1), p(ROAR, 20, 23, 0, 40, combo(26, colossus(8, 50, 0xff4030, 1.7, BURN), donut(8, 15, 26, SAND, 1.2), beam(34, 1.2, 26, 0xff4030, 1.2, 8, .785, null))).from(2));
		boss("glacial_king", 1, 650, 18, 9, .28, 1.1, 2.9, "stray", "frost", FREEZE,
			p(SLAM, 20, 6, 0, 24, trail(12, 2, ICE, 1.1, 3, FREEZE)), p(CAST, 14, 7, 4, 32, volley(Bolt.Kind.ICE, 9, .14, 1.2, 14, 2, .8)), p(SLAM, 24, 9, 0, 22, wave(24, .75, 22, ICE, 1.2, 2, FREEZE)), p(CAST, 12, 18, 0, 40, summon("frost_shade", 2, 4)),
			p(CAST, 16, 10, 0, 40, rain(ParticleTypes.SNOWFLAKE, 14, 10, 2.8, 24, 3, ICE, 1.1, FREEZE)).from(1), p(GUARD, 8, 14, 0, 20, GUARD_UP.and(after(40, donut(5, 16, 20, ICE, 1.4)))).from(1), p(ROAR, 20, 23, 0, 40, eye(5.5, 150, 0xb0e8ff, .8).and(after(60, crown(9, 6, 2, ICE, 1, FREEZE))).and(after(152, wave(28, .9, 16, ICE, 1.2, 3, FREEZE)))).from(2));
		boss("mire_mother", 1, 720, 19, 10, .27, 1.8, 2.6, "ravager", "swim", VENOM,
			p(CAST, 14, 6, 3, 32, volley(Bolt.Kind.POISON, 3, .3, 1, 14, 5, .8)), p(ROAR, 16, 10, 0, 26, pull(24, 40, .2, MIRE).and(after(44, slam(7, 16, MIRE, 1.4, VENOM)))), p(SPIN, 22, 7, 0, 10, slam(9, 22, MIRE, 1.2, BACK)), p(CAST, 14, 17, 0, 40, summon("bog_lurker", 2, 4)),
			p(CAST, 60, 14, 0, 40, spiral(Bolt.Kind.POISON, 5, 100, .45, .8)).from(1), p(BURIED, 40, 13, 0, 40, burrow(40, 7, MIRE, 1.5, UP)).from(1), p(CAST, 90, 22, 0, 40, bloom(90, .03, .07, MIRE)).from(1), p(ROAR, 20, 23, 0, 40, pool(12, 16, 3.2, 170, MIRE, .5, VENOM).and(after(50, pull(26, 50, .16, MIRE))).and(after(102, slam(9, 18, MIRE, 1.6, VENOM)))).from(2));
		boss("storm_lord", 2, 800, 21, 11, .36, 1.1, 2.7, "phantom", "fly", CHAIN,
			p(DASH, 12, 5, 4, 30, dash(2.4, 12, 1.3, CHAIN)), p(CAST, 12, 7, 0, 40, lightning(9, 8, 2.8, 5, 1.1)), p(CAST, 18, 9, 0, 40, sweep(3, 8, .3, 24, BOLT, 1.1)), p(CAST, 14, 18, 0, 40, summon("storm_harpy", 2, 4)),
			p(ROAR, 14, 12, 0, 30, (m, l, t) -> Fx.repeat(l, m, 25, 2, i -> { for (var e : Fx.foes(l, m, m.arena(), 30)) Fx.shove(e, m.arena(), .11, .01); if (i % 3 == 0) Fx.ring(l, ParticleTypes.CLOUD, m.arena().add(0, .5, 0), 3 + i, i); })).from(1), p(CAST, 30, 13, 0, 40, spiral(Bolt.Kind.LIGHTNING, 4, 80, .7, .8)).from(1), p(ROAR, 20, 22, 0, 40, tornado(4, 170, .24, 0xe0f0ff, .9).and(lightning(14, 12, 2.8, 8, 1.1)).and(after(130, combo(16, dash(2.6, 12, 1.3, CHAIN), lightning(8, 6, 2.8, 4, 1.2))))).from(2));
		boss("obsidian_colossus", 2, 880, 26, 13, .25, 1.6, 3, "iron_golem", "fire", BACK,
			p(SLAM, 26, 6, 0, 30, wave(26, .8, 24, OBS, 1.1, 3, null)), p(SLAM, 26, 8, 0, 12, slam(11, 26, OBS, 1.3, UP)), p(CAST, 18, 8, 6, 40, rain(ParticleTypes.PORTAL, 10, 9, 3.2, 28, 5, OBS, 1.1, UP)), p(DASH, 20, 10, 8, 30, dash(2.4, 20, 1.4, UP)),
			p(CAST, 28, 11, 0, 40, beam(34, 1.4, 28, OBS, 1.4, 5, .3, null)).from(1), p(CAST, 14, 18, 0, 40, summon("crystal_sentinel", 2, 3)).from(1), p(SPIN, 26, 9, 0, 40, donut(8, 22, 34, OBS, 1.5)).from(1), p(SLAM, 26, 23, 0, 40, combo(30, slam(8, 26, OBS, 1.2, UP), donut(8, 15, 28, OBS, 1.3), donut(15, 23, 28, OBS, 1.4), wave(28, .95, 16, OBS, 1.2, 4, UP)).and(after(150, SPENT))).from(2));
		boss("forge_lord", 3, 950, 25, 13, .28, 1.5, 3.2, "blaze", "fire", BURN.and(BACK),
			p(SLAM, 22, 6, 0, 24, trail(12, 2.2, FIRE, 1.1, 5, BURN)), p(CAST, 16, 8, 0, 40, rain(ParticleTypes.LAVA, 16, 11, 3, 26, 3, FIRE, 1.1, BURN)), p(DASH, 14, 7, 5, 28, dash(2.3, 14, 1.3, BURN)), p(SPIN, 24, 9, 0, 14, donut(6, 15, 24, FIRE, 1.4)),
			p(CAST, 40, 12, 0, 40, spiral(Bolt.Kind.FIRE, 6, 90, .6, .7)).from(1), p(CAST, 14, 18, 0, 40, summon("ember_hound", 3, 5)).from(1), p(SLAM, 22, 10, 0, 40, wave(26, .9, 20, FIRE, 1.1, 4, BURN)).from(1), p(ROAR, 20, 22, 0, 40, combo(24, grid(5, 4, 24, FIRE, 1.1, 2), trail(14, 2.2, FIRE, 1.2, 5, BURN), slam(11, 24, 0xfff0a0, 1.7, BURN))).from(2));
		boss("archlich", 3, 1000, 24, 14, .29, 1.1, 2.9, "wither", "fire kite fly", BLEED,
			p(CAST, 14, 5, 3, 40, volley(Bolt.Kind.SOUL, 5, .2, .8, 14, 3, .8)), p(CAST, 18, 8, 0, 40, sweep(6, 7, .18, 26, SOUL, 1.1)), p(CAST, 12, 11, 0, 24, drain(24, 6, SOUL, .45)), p(CAST, 14, 16, 0, 40, summon("soul_reaper", 2, 3)), p(DASH, 10, 8, 4, 40, blink(SOUL, 1.4, BLEED)),
			p(CAST, 34, 14, 0, 40, timeStop(30, 34, SOUL, 1.5)).from(1), p(CAST, 40, 12, 0, 40, spiral(Bolt.Kind.SOUL, 6, 100, .5, .7)).from(1), p(CAST, 14, 9, 0, 40, rain(ParticleTypes.SCULK_SOUL, 16, 10, 2.8, 22, 3, SOUL, 1.1, BLEED)).from(1), p(ROAR, 20, 21, 0, 40, clones("soul_reaper", 4, 160).and(maze(3, 190, .035, SOUL, .8)).and(after(60, volley(Bolt.Kind.SOUL, 11, .57, .6, 14, 4, .7)))).from(2));
		boss("void_devourer", 4, 1024, 28, 15, .31, 1.8, 3.4, "ender_dragon", "fire", BLEED.and(BACK),
			p(SLAM, 22, 6, 0, 13, slam(12, 22, VOID, 1.2, UP)), p(DASH, 10, 6, 5, 40, blink(VOID, 1.3, BLEED)), p(CAST, 26, 7, 0, 40, beam(38, 1.5, 26, VOID, 1.3, 7, .28, null)), p(ROAR, 14, 11, 0, 30, pull(28, 44, .23, VOID).and(after(46, donut(0, 9, 16, VOID, 1.5)))), p(CAST, 14, 20, 0, 40, summon("void_walker", 2, 3)),
			p(CAST, 30, 13, 0, 40, flip(32, 0xff60d0, 1.5)).from(1), p(CAST, 40, 11, 0, 40, spiral(Bolt.Kind.VOID, 7, 110, .5, .7)).from(1), p(SLAM, 20, 8, 0, 40, wave(28, .95, 18, 0xff60d0, 1.1, 4, null)).from(1), p(CAST, 14, 9, 0, 40, rain(ParticleTypes.REVERSE_PORTAL, 18, 11, 3, 20, 3, VOID, 1.1, null)).from(1),
			p(CAST, 18, 10, 0, 40, sweep(8, 9, .16, 28, 0xff60d0, 1.1)).from(2), p(CAST, 34, 16, 0, 40, timeStop(34, 34, VOID, 1.7)).from(2), p(ROAR, 20, 20, 0, 40, doom(22, 1, 64, 0xff60d0, 3)).from(2));
	}
}
