package com.potz;

import static com.potz.Arts.*;
import static com.potz.Powers.*;
import static com.potz.Spec.lord;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Los 20 guardianes griegos. Despiertan en su propio santuario, sin cruzar ningún velo. */
final class Myths {
	/** Ofrenda en el altar de un mito: aparece su guardián allí mismo. */
	static void challenge(ServerLevel l, BlockPos pos, BlockState state, ServerPlayer who, int rank) {
		Ruins.Site s = Ruins.get(state.getValue(Altar.REALM)); Vec3 c = Vec3.atBottomCenterOf(pos).add(0, 0, 0);
		if (!l.getEntitiesOfClass(PotzBoss.class, AABB.ofSize(c, 120, 80, 120), b -> b.isAlive() && b.spec.id().equals(s.boss())).isEmpty()) return;
		if (!state.getValue(Altar.CHARGED)) { who.sendOverlayMessage(Component.translatable("potz.altar.uncharged")); return; }
		l.setBlockAndUpdate(pos, state.setValue(Altar.CHARGED, false)); Vec3 at = stage(l, pos); Fx.sound(l, c, SoundEvents.RAID_HORN.value(), 6, .7f);
		for (ServerPlayer p : l.getPlayers(p -> p.position().distanceTo(c) < 48)) Herald.place(p, s, Component.translatable("dungeon.potz." + s.index()), Component.translatable("entity.potz." + s.boss()), Component.translatable("potz.sign.wakes"), rank);
		Fx.repeat(l, null, 14, 3, i -> { Fx.ring(l, Fx.dust(s.color(), 2.2f), at.add(0, i * .25, 0), 4 - i * .25, i * .3); Fx.burst(l, ParticleTypes.ENCHANT, at.add(0, 1, 0), 12, 1.5, .4); });
		Fx.later(l, 45, () -> { PotzBoss b = (PotzBoss) Content.MOBS.get(s.boss()).create(l, EntitySpawnReason.TRIGGERED); if (b == null) return; bolt(l, at); b.snapTo(at.x, at.y, at.z, 180, 0); b.setHome(at); b.rank(rank); l.addFreshEntity(b); b.setTarget(who); });
	}
	/** Centro de la sala: el altar está a 7 bloques al norte del centro en su plano; se busca el lado despejado. */
	private static Vec3 stage(ServerLevel l, BlockPos pos) {
		Vec3 best = Vec3.atBottomCenterOf(pos.above()); int score = -1;
		for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) { int n = 0; for (int i = 1; i <= 14; i++) { BlockPos q = pos.relative(d, i); if (!l.getBlockState(q).getCollisionShape(l, q).isEmpty() || !l.getBlockState(q.above(2)).getCollisionShape(l, q.above(2)).isEmpty() || l.getBlockState(q.below()).getCollisionShape(l, q.below()).isEmpty()) break; n++; } if (n > score) { score = n; best = Vec3.atBottomCenterOf(pos.relative(d, Math.min(7, Math.max(1, n / 2 + 1)))); } }
		return best;
	}

	static void register() {
		int c = 0xff6030; Act dizzy = fx(MobEffects.NAUSEA, 6, 0), root = fx(MobEffects.SLOWNESS, 2, 6), night = fx(MobEffects.DARKNESS, 4, 0);
		lord("minotaur", 2.2, .3, 1.4, 2.8, "ravager", "", BACK, p(DASH, 14, 4, 4, 32, stampede(3, 2.6, 1.2, UP)), p(SLAM, 18, 5, 0, 8, slam(6, 18, c, 1.2, UP)), p(SPIN, 10, 8, 0, 5, grab(26, 1.9, 1.2)), p(ROAR, 12, 14, 0, 30, grow(.3, 200)).from(1), p(ROAR, 18, 20, 0, 36, maze(3, 200, .035, 0xff6030, .7).and(after(50, stampede(3, 2.4, 1.2, UP)))).from(2));
		c = 0xa0ff40;
		lord("medusa", 2.2, .28, 1.2, 2.7, "witch", "kite", STONE, p(CAST, 14, 7, 0, 32, gaze(32, 60, c, 1)), p(CAST, 12, 5, 3, 28, volley(Bolt.Kind.FEATHER, 5, .14, 1.5, 12, 2, .8)), p(CAST, 12, 9, 0, 14, wave(14, .6, 14, c, 1, 2, VENOM)), p(CAST, 14, 18, 0, 32, summon("petrified", 2, 3)).from(1), p(CAST, 60, 16, 0, 36, spiral(Bolt.Kind.POISON, 5, 90, .5, .7).and(after(100, gaze(32, 50, 0xa0ff40, 1)))).from(2));
		c = 0x90ff50;
		lord("hydra", 2.1, .24, 2, 2.8, "ravager", "regen swim", VENOM, p(CAST, 12, 4, 2, 30, volley(Bolt.Kind.POISON, 3, .4, .9, 10, 5, .7)), p(SLAM, 14, 5, 0, 8, combo(9, slam(5, 14, c, .9, VENOM), slam(6, 14, c, .9, VENOM), slam(7, 14, c, 1, VENOM))), p(CAST, 12, 9, 0, 28, pool(5, 9, 3, 160, c, .5, VENOM)), p(CAST, 12, 9, 0, 28, beam(24, 1, 20, c, 1.1, 5, .4, null)).from(1), p(ROAR, 90, 22, 0, 36, bloom(90, .035, .1, 0x90ff50).and(volley(Bolt.Kind.POISON, 5, .35, .8, 14, 5, .6))).from(2));
		c = 0xffb060;
		lord("cyclops", 2.4, .25, 1.4, 2.9, "ravager", "", BACK, p(CAST, 18, 5, 5, 34, volley(Bolt.Kind.ROCK, 1, 0, 1.5, 16, 3, 1.5)), p(SLAM, 22, 6, 0, 10, slam(8, 22, c, 1.3, UP)), p(SPIN, 12, 9, 0, 6, grab(30, 2.1, 1.4)), p(CAST, 18, 10, 0, 34, pillars(12, 11, c, 1.1)).from(1), p(CAST, 18, 14, 0, 36, track(150, 28, 0xffe060, .8)).from(2));
		c = 0xc080ff;
		lord("python", 2.1, .31, 1.5, 2.5, "ravager", "", VENOM, p(CAST, 10, 4, 0, 34, haunt(6, 12, 2.8, c, 1.1, VENOM)), p(BURIED, 32, 8, 0, 34, burrow(32, 5, c, 1.3, UP)), p(CAST, 12, 9, 0, 20, cage(6, 90, c, 1.1)), p(CAST, 14, 10, 0, 30, pool(4, 10, 3, 150, 0xd0a0ff, .5, dizzy)).from(1), p(BURIED, 76, 16, 0, 36, combo(42, burrow(32, 5, 0xc080ff, 1.2, UP), burrow(32, 6.5, 0xc080ff, 1.4, UP.and(VENOM)))).from(2));
		c = 0x50e0b0;
		lord("charon", 2.1, .28, 1.1, 2.6, "wither_skeleton", "kite", LEECH, p(CAST, 12, 5, 0, 34, volley(Bolt.Kind.SOUL, 5, .25, .8, 12, 2, .8)), p(SLAM, 18, 6, 0, 30, trail(12, 2.1, c, 1.1, 3, BLEED)), p(CAST, 12, 9, 2, 28, hook(26, c, 1.2, night)), p(CAST, 12, 12, 0, 20, drain(22, 6, c, .5)).from(1), p(CAST, 14, 18, 0, 34, summon("soul_reaper", 1, 2)).from(1), p(ROAR, 18, 20, 0, 36, eye(4.5, 180, 0x104040, .9)).from(2));
		c = 0xffb040;
		lord("icarus", 2.1, .37, 1.1, 2.6, "phantom", "fly", BURN, p(DASH, 10, 4, 4, 36, dash(2.7, 10, 1.3, BURN)), p(CAST, 12, 5, 0, 34, volley(Bolt.Kind.FEATHER, 9, .15, 1.3, 12, 2, .7)), p(CAST, 14, 8, 0, 34, leap(6, c, 1.4, BURN)), p(CAST, 18, 11, 0, 34, colossus(7, 50, 0xffe060, 1.8, BURN)).from(1), p(DASH, 20, 18, 0, 36, combo(28, leap(5, 0xffb040, 1.2, BURN), leap(6, 0xffb040, 1.3, BURN), colossus(9, 48, 0xffe060, 2, BURN)).and(after(112, SPENT))).from(2));
		c = 0x70d0ff;
		lord("parthenope", 2.1, .31, 1.1, 2.6, "dolphin", "fly kite swim", dizzy, p(CAST, 12, 6, 0, 36, sing(34, 80, c)), p(CAST, 12, 5, 0, 30, volley(Bolt.Kind.NOTE, 7, .3, .9, 12, 2, .8)), p(ROAR, 14, 8, 0, 14, scream(14, 1.2)), p(CAST, 14, 18, 0, 34, summon("siren", 2, 2)).from(1), p(CAST, 14, 10, 0, 34, tornado(2, 140, .25, c, 1)).from(1), p(ROAR, 16, 16, 0, 36, pull(32, 60, .2, 0x70d0ff).and(after(62, donut(0, 9, 18, 0x70d0ff, 1.6)))).from(2));
		c = 0xd070ff;
		lord("pandora", 2, .3, 1.3, 2.5, "evoker", "kite", DISPEL, p(CAST, 14, 4, 0, 34, any(volley(Bolt.Kind.SPORE, 9, .25, .9, 12, 2, .7), rain(ParticleTypes.LAVA, 9, 9, 2.6, 24, 4, 0xff7a18, 1, BURN), haunt(8, 8, 2.6, 0xc05cff, 1, null), tornado(2, 120, .25, 0x7fe0ff, 1), pool(5, 9, 3, 140, 0xa0f040, .5, VENOM), scream(20, 1), mines(9, 10, 0xffe040, 1.1, null), cage(7, 90, 0xff4060, 1.1))), p(CAST, 12, 9, 0, 34, spiral(Bolt.Kind.VOID, 3, 60, .5, .7)), p(CAST, 14, 17, 0, 34, summon("blood_bat", 3, 6)), p(CAST, 16, 14, 0, 34, eye(5, 160, 0x401060, .9)).from(1), p(ROAR, 20, 22, 0, 36, doom(18, 1, 76, 0xd070ff, 2.3)).from(2));
		c = 0xfff080;
		lord("zeus_echo", 2.1, .31, 1.3, 2.9, "evoker", "fly", CHAIN, p(CAST, 12, 4, 0, 36, lightning(10, 8, 2.9, 5, 1.2)), p(CAST, 16, 7, 0, 36, beam(34, 1.2, 18, c, 1.4, 3, .35, CHAIN)), p(CAST, 16, 8, 0, 34, sweep(4, 8, .3, 24, c, 1.1)), p(CAST, 14, 9, 0, 20, halo(6, 6, 140, 0x7fe0ff, .9)).from(1), p(ROAR, 20, 22, 0, 36, doom(18, 2, 70, c, 2.4)).from(2));
		c = 0xff5030;
		lord("cerberus", 2.2, .34, 1.8, 2.5, "wolf", "fire", BURN.and(BLEED), p(CAST, 12, 4, 0, 30, combo(10, trail(8, 1.8, c, 1, 1, BURN), trail(8, 1.8, 0x50e0b0, 1, 1, BLEED), trail(8, 1.8, 0xc05cff, 1, 1, night))), p(DASH, 10, 5, 3, 34, dash(2.5, 10, 1.3, BLEED)), p(ROAR, 14, 9, 0, 24, scream(20, 1.1)), p(ROAR, 14, 17, 0, 34, summon("ember_hound", 3, 5).and(rally(30))).from(1), p(CAST, 12, 9, 0, 34, volley(Bolt.Kind.SUN, 5, .4, 1, 12, 2, .8)).from(1), p(CAST, 18, 14, 0, 36, combo(26, donut(3, 9, 22, 0xff5030, 1.2), slam(5, 22, 0x50e0b0, 1.2, BLEED), donut(5, 13, 22, 0xc05cff, 1.2))).from(2));
		c = 0xffd050;
		lord("nemean_lion", 2.2, .36, 1.6, 2.3, "ravager", "hide", BLEED, p(DASH, 9, 4, 3, 32, leap(4.5, c, 1.3, BLEED)), p(GUARD, 44, 11, 0, 12, riposte(48, c, leap(5, c, 1.4, BACK))), p(ROAR, 14, 9, 0, 20, scream(14, .9)), p(SPIN, 10, 5, 0, 6, combo(10, slam(5, 10, c, .9, BLEED), slam(6, 12, c, 1.1, BLEED))), p(DASH, 10, 9, 4, 34, stampede(3, 2.3, 1.1, BACK)).from(1), p(DASH, 14, 13, 0, 36, combo(22, leap(4, 0xffd050, 1.1, BLEED), leap(4.5, 0xffd050, 1.2, BLEED), leap(6, 0xff8030, 1.5, BACK)).and(after(76, SPENT))).from(2));
		c = 0xffa050;
		lord("talos", 2.3, .23, 1.5, 3, "iron_golem", "fire shell", SUNDER.and(BURN), p(SLAM, 24, 5, 0, 14, slam(9, 24, c, 1.4, UP)), p(SLAM, 22, 7, 0, 34, wave(24, .7, 20, c, 1.1, 3, BURN)), p(CAST, 16, 7, 5, 34, volley(Bolt.Kind.ROCK, 5, .2, 1.4, 14, 1, 1.2)), p(CAST, 14, 9, 0, 34, pool(6, 12, 3.2, 160, c, .6, BURN)).from(1), p(CAST, 18, 10, 0, 34, track(130, 26, c, .8)).from(1), p(ROAR, 16, 16, 0, 36, wake(16, 7, 2.6, 130, 0xffa050, .6, BURN).and(grow(.25, 200))).from(2));
		c = 0xff80c0;
		lord("arachne", 2, .33, 1.8, 2.5, "spider", "climb", VENOM, p(CAST, 12, 5, 0, 34, volley(Bolt.Kind.WEB, 7, .22, 1.2, 12, 2, .5)), p(CAST, 12, 7, 0, 28, tether(5, 140, c, 1)), p(DASH, 10, 5, 4, 32, leap(4.5, c, 1.2, VENOM)), p(ROAR, 12, 15, 0, 34, summon("broodling", 5, 10)), p(CAST, 16, 10, 0, 34, curtain(5, 16, c, 1)).from(1), p(CAST, 18, 14, 0, 36, loom(6, 5, 26, 3, 0xff80c0, 1.1)).from(2));
		c = 0xd0b070;
		lord("odysseus_shade", 2.1, .32, 1.1, 2.5, "wither_skeleton", "shell kite", BLEED, p(CAST, 14, 4, 5, 36, beam(34, .8, 16, c, 1.4, 1, 0, SUNDER)), p(CAST, 12, 6, 0, 36, volley(Bolt.Kind.FEATHER, 12, .1, 1.7, 12, 1, .6)), p(CAST, 10, 9, 0, 34, clones("hoplite", 4, 200)), p(DASH, 10, 7, 3, 34, blink(c, 1.3, BLEED)), p(GUARD, 40, 11, 0, 12, riposte(44, c, trail(8, 1.9, c, 1.4, 3, BLEED))), p(CAST, 14, 9, 0, 34, mines(10, 12, c, 1.2, root)).from(1), p(CAST, 16, 13, 0, 36, combo(24, crown(8, 5, 1.8, 0xd0b070, 1.1, SUNDER), crown(8, 5, 1.8, 0xd0b070, 1.1, SUNDER), leap(5, 0xffe0a0, 1.4, BLEED))).from(2));
		c = 0x80b0ff;
		lord("atlas", 2, .23, 1.4, 3.4, "iron_golem", "", BACK, p(CAST, 20, 7, 0, 36, colossus(8, 50, c, 1.9, UP)), p(SLAM, 24, 5, 0, 13, slam(9, 24, c, 1.4, UP)), p(CAST, 26, 11, 0, 36, flip(30, c, 1.3)), p(ROAR, 14, 9, 0, 30, pull(26, 40, .22, c).and(after(42, slam(8, 14, c, 1.5, UP)))).from(1), p(CAST, 14, 9, 0, 36, rain(ParticleTypes.END_ROD, 14, 11, 3, 26, 4, c, 1.1, UP)).from(1), p(ROAR, 20, 18, 0, 36, combo(26, colossus(7, 50, 0x80b0ff, 1.8, UP), colossus(7, 50, 0x80b0ff, 1.8, UP), colossus(9, 54, 0xffffff, 2.1, UP)).and(after(112, SPENT))).from(2));
		c = 0x80ff80;
		lord("chiron", 2.1, .36, 1.5, 2.9, "horse", "kite", null, p(CAST, 12, 3, 4, 38, volley(Bolt.Kind.FEATHER, 5, .1, 1.8, 12, 2, .7)), p(DASH, 12, 6, 4, 36, stampede(3, 2.6, 1.1, UP)), p(CAST, 12, 9, 0, 36, disc(2, 20, c, 1.1, BLEED)), p(CAST, 80, 20, 0, 36, bloom(80, .03, .07, c)).from(1), p(CAST, 14, 8, 0, 36, rain(ParticleTypes.CRIT, 14, 9, 2.4, 22, 3, c, 1, SUNDER)).from(1), p(CAST, 14, 13, 0, 36, combo(20, crown(9, 6, 1.7, 0x80ff80, 1, SUNDER), volley(Bolt.Kind.STAR, 5, .5, .6, 12, 2, .8), stampede(2, 2.6, 1.2, UP))).from(2));
		c = 0xff8040;
		lord("chimera", 2.1, .33, 1.8, 2.5, "ravager", "fire", BURN, p(CAST, 12, 4, 0, 30, trail(10, 2, c, 1.1, 3, BURN)), p(CAST, 12, 5, 0, 30, volley(Bolt.Kind.POISON, 7, .2, 1, 12, 2, .8)), p(DASH, 12, 6, 3, 32, dash(2.5, 12, 1.4, UP)), p(CAST, 14, 9, 0, 34, combo(18, leap(5, c, 1.2, BURN), pool(4, 8, 3, 130, 0x60e040, .5, VENOM), scream(18, 1))).from(1), p(ROAR, 16, 13, 0, 36, trail(11, 2, 0xff8040, 1.1, 5, BURN).and(after(20, volley(Bolt.Kind.POISON, 9, .2, 1, 12, 2, .8))).and(after(44, stampede(2, 2.5, 1.3, UP)))).from(2));
		c = 0xffe080;
		lord("sphinx", 2.1, .28, 1.8, 2.9, "ender_dragon", "fly", STONE, p(CAST, 20, 20, 0, 40, riddle(2.2)), p(CAST, 14, 6, 0, 34, beam(30, 1.1, 20, 0x60a0ff, 1.2, 5, .35, null)), p(DASH, 12, 6, 3, 34, leap(5.5, c, 1.3, BLEED)), p(CAST, 14, 8, 0, 34, volley(Bolt.Kind.SAND, 9, .2, 1, 14, 2, .7)), p(CAST, 16, 10, 0, 34, gaze(34, 50, c, .9)).from(1), p(ROAR, 16, 18, 0, 36, eye(4.5, 170, 0xc0a050, .9)).from(2));
		c = 0x50d0ff;
		lord("scylla", 2.1, .25, 1.9, 2.9, "elder_guardian", "swim regen", BLEED, p(CAST, 12, 4, 2, 32, combo(7, hook(28, c, .9, null), hook(28, c, .9, null), hook(28, c, .9, BLEED))), p(SLAM, 16, 5, 0, 10, slam(8, 16, c, 1.2, BLEED)), p(ROAR, 16, 9, 0, 34, pull(28, 50, .2, c).and(after(52, donut(0, 8, 16, c, 1.6)))), p(SLAM, 20, 8, 0, 36, wave(26, .8, 18, c, 1.1, 3, UP)).from(1), p(CAST, 14, 18, 0, 34, summon("siren", 2, 2)).from(1), p(ROAR, 16, 16, 0, 36, pull(32, 100, .13, 0x50d0ff).and(halo(8, 7, 110, 0x50d0ff, .9)).and(after(104, combo(8, hook(30, 0x50d0ff, 1, null), hook(30, 0x50d0ff, 1, BLEED))))).from(2));
	}
}
