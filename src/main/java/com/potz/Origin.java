package com.potz;

import static com.potz.Arts.*;
import static com.potz.Powers.*;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El Origen: jefe secreto que solo responde a quien venció a los setenta. Pelea con los ataques de varios de ellos. */
public final class Origin {
	public static final String ID = "origin";
	public static final int INDEX = 70;
	static final int COLOR = 0xfff0c8;
	private static final BlockPos THRONE = new BlockPos(8, Tower.Y, 100008);
	private static final Vec3 C = Vec3.atBottomCenterOf(THRONE);
	/** Sitio ficticio: le da color, rango y nivel sin contar entre las ruinas. */
	static final Ruins.Site SITE = new Ruins.Site(INDEX, "origin_throne", ID, "endless_tower", 4, 9, "end", 1, COLOR, List.of(), List.of());
	private Origin() { }

	static void spec() {
		int c = COLOR; lord(ID, 2.4, .3, 1.3, 2.9, "wither", "fly", CHAIN,
			p(CAST, 14, 5, 0, 36, beam(34, 1.2, 18, 0xfff080, 1.2, 5, .35, CHAIN)), p(SLAM, 18, 6, 0, 12, slam(8, 18, 0xa24dff, 1.2, UP)), p(CAST, 14, 7, 0, 34, volley(Bolt.Kind.VOID, 7, .25, .8, 12, 3, .8)), p(CAST, 14, 9, 0, 32, gaze(32, 60, 0xa0ff40, 1)), p(CAST, 14, 10, 0, 34, rain(net.minecraft.core.particles.ParticleTypes.LAVA, 12, 11, 3, 28, 3, 0xff7a18, 1.1, BURN)),
			p(CAST, 18, 14, 0, 36, grid(3, 6, 34, 0x6080ff, 1.1, 2)).from(1), p(ROAR, 18, 15, 0, 36, pull(32, 60, .18, 0xc05cff).and(after(62, donut(0, 10, 18, 0xc05cff, 1.5)))).from(1), p(CAST, 16, 16, 0, 34, halo(8, 7, 140, 0x7fe0ff, .9)).from(1), p(CAST, 16, 14, 0, 36, wave(28, .7, 18, 0xa8ecff, 1.1, 3, FREEZE)).from(1),
			p(CAST, 20, 18, 0, 36, sweep(5, 10, .3, 26, 0xffb020, 1.1)).from(2), p(ROAR, 20, 22, 0, 36, timeStop(36, 40, 0xffe0a0, 1.3)).from(2), p(ROAR, 20, 26, 0, 36, doom(18, 2, 76, c, 2.4)).from(2));
	}

	public static boolean worthy(ServerPlayer p) { return left(p) == 0; }
	static int left(ServerPlayer p) { int n = 0; for (Ruins.Site s : Ruins.ALL) if (Quests.count(p, "kill:" + s.boss()) == 0) n++; return n; }
	static boolean guest(Player p) { return p.position().distanceTo(C) < 90; }

	public static final class Key extends Item {
		public Key(Properties p) { super(p.component(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)); }
		@Override public InteractionResult use(Level level, Player who, InteractionHand hand) {
			if (!(who instanceof ServerPlayer p)) return InteractionResult.SUCCESS; if (Realms.of(level) >= 0 || Tower.in(level)) return InteractionResult.FAIL; int left = left(p); if (left > 0 && !p.isCreative()) { p.sendOverlayMessage(Component.translatable("potz.origin.locked", left)); return InteractionResult.FAIL; } open(p); return InteractionResult.SUCCESS;
		}
	}
	/** Cruza con quien esté cerca. Si ya hay combate, se suma a él. */
	public static boolean open(ServerPlayer p) {
		ServerLevel l = p.level().getServer().getLevel(Tower.DIM); if (l == null) return false; boolean busy = !l.getEntitiesOfClass(PotzBoss.class, AABB.ofSize(C, 120, 90, 120), PotzBoss::isAlive).isEmpty() && !l.getPlayers(Origin::guest).isEmpty(); if (!busy) { for (PotzBoss b : l.getEntitiesOfClass(PotzBoss.class, AABB.ofSize(C, 120, 90, 120))) b.discard(); Tower.arena(l, THRONE, 8); }
		int k = 0; for (ServerPlayer q : p.level().getPlayers(q -> q.isAlive() && !q.isSpectator() && q.distanceTo(p) < 12)) { Realms.remember(q); q.stopRiding(); q.teleport(new TeleportTransition(l, C.add(k++ * 1.4 - 2, 0, -13), Vec3.ZERO, 0, 0, TeleportTransition.PLAY_PORTAL_SOUND)); q.resetFallDistance(); Herald.place(q, SITE, Component.translatable("boss.potz.origin.epithet"), Component.translatable("entity.potz.origin"), Component.translatable("potz.sign.wakes"), 0); }
		if (busy) return true; Fx.sound(l, C, SoundEvents.END_PORTAL_SPAWN, 4, .5f); Fx.later(l, 80, () -> { if (l.getPlayers(Origin::guest).isEmpty()) return; Powers.bolt(l, C); Siege.event(l, ID, C.add(0, 3, 0), C); }); return true;
	}
	/** Al caer: cofre de la historia. El último acto se cuenta en el chat. */
	static void fallen(ServerLevel l, PotzBoss b, List<ServerPlayer> team) {
		for (ServerPlayer p : team) { Gear.give(p, "relic_origin", 1); Gear.give(p, "ascension_core", 6); Gear.give(p, "hunter_mark", 60); Gear.give(p, "void_ingot", 16); for (int i = 0; i < 4; i++) { int k = i; Fx.later(l, 60 + i * 90, () -> { if (!p.isRemoved()) p.sendSystemMessage(Component.translatable("potz.origin.end." + k).withStyle(net.minecraft.ChatFormatting.ITALIC, net.minecraft.ChatFormatting.LIGHT_PURPLE)); }); } Fx.later(l, 460, () -> { if (!p.isRemoved() && Tower.in(p.level())) Realms.leave(p, false); }); }
	}
	private static void lord(String id, double scale, double speed, double w, double h, String voice, String flags, Powers.Act hit, Powers.Power... p) { Spec.ALL.put(id, new Spec(id, 4, 1024, 32, 17, speed, 8, (float) w, (float) h, (float) scale, voice, "boss " + flags, hit, List.of(p))); }
}
