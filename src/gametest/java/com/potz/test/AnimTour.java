package com.potz.test;

import com.potz.Content;
import com.potz.PotzMob;
import com.potz.Powers;
import com.potz.Spec;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Tiras de animación; solo si POTZ_TOUR contiene «anim». POTZ_ANIM: escenas separadas por «;», cada una acción:id,id,…
 * Acciones: idle, walk, run, fight, swing, hurt, die, wake, guard, spent (agotado), phase (salta a la tercera fase) o p0, p1… (habilidad n).
 */
public class AnimTour implements FabricClientGameTest {
	private static final int SHOTS = 8;
	private static final String DEFAULT = "walk:crypt_stalker,ronin,grave_brute,dire_wolf,weaver,marionette;run:ice_mammoth,ember_hound,centaur,lava_serpent,chess_pawn;swing:hoplite,grave_brute,dire_wolf,weaver,lava_serpent;die:crypt_stalker,jade_guardian,frost_shade,weaver,dire_wolf,void_eye";

	@Override
	public void runTest(ClientGameTestContext c) {
		String on = System.getenv("POTZ_TOUR"); if (on == null || !on.contains("anim")) return;
		String plan = System.getenv("POTZ_ANIM"); if (plan == null || plan.isBlank()) plan = DEFAULT;
		c.runOnClient(mc -> { mc.options.renderDistance().set(5); mc.options.enableVsync().set(false); mc.options.framerateLimit().set(260); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); });
		if (on.contains("check")) com.potz.client.PoseCheck.run(c);
		try (TestSingleplayerContext w = c.worldBuilder().create()) {
			c.waitTicks(20); w.getServer().runCommand("time set 6000"); w.getServer().runCommand("gamemode spectator @a"); w.getServer().runCommand("gamerule spawn_mobs false"); int n = 0; if (on.contains("check")) com.potz.client.PoseCheck.run(c);
			for (String scene : plan.split(";")) { String[] q = scene.trim().split(":"); this.scene(c, w, n++, q[0], q[1].split(",")); }
		}
	}

	private void scene(ClientGameTestContext c, TestSingleplayerContext w, int n, String act, String[] ids) {
		boolean move = act.equals("walk") || act.equals("run"), live = act.matches("wake|phase|spent"); List<PotzMob> cast = new ArrayList<>(); double[] span = {0, 0};
		w.getServer().runOnServer(s -> {
			ServerLevel l = s.overworld(); for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(-90, -70, -90, 90, 60, 90), e -> !(e instanceof ServerPlayer))) e.discard();
			for (String id : ids) { Spec p = Spec.ALL.get(id); double r = Math.max(.7, p.w() * p.scale() * (p.is("fly") ? 1.1 : .85) + .15); PotzMob m = (PotzMob) Content.MOBS.get(id).create(l, EntitySpawnReason.COMMAND); float yaw = move ? -90 : 145; m.minion = true; m.snapTo(span[0] + r, -60 + (p.is("fly") ? .5 : 0), 0, yaw, 0); m.setYBodyRot(yaw); m.setYHeadRot(yaw); m.setNoAi(!live); span[0] += 2 * r; span[1] = Math.max(span[1], p.h() * p.scale()); cast.add(m); if (!live) l.addFreshEntity(m); }
		});
		double wide = span[0], tall = span[1] + 1, far = Math.max(wide * .41, tall * .78) + .9; this.look(w, wide / 2, tall, far); c.waitTicks(live ? 10 : 14);
		w.getServer().runOnServer(s -> { ServerLevel l = s.overworld(); for (PotzMob m : cast) switch (act) {
			case "wake" -> l.addFreshEntity(m); case "phase" -> { l.addFreshEntity(m); m.setHealth(m.getMaxHealth() * .3f); }
			case "spent" -> { l.addFreshEntity(m); m.stun(200); }
			case "fight" -> m.setAggressive(true); case "guard" -> { m.setAggressive(true); m.guard = 60; }
			case "die" -> m.kill(l); case "hurt" -> m.hurtServer(l, l.damageSources().generic(), 1);
			default -> { if (act.matches("p\\d+")) pose(m, power(m, act)); }
		} });
		int gap = switch (act) { case "swing", "hurt" -> 1; case "run" -> 2; case "die" -> 5; case "phase" -> 7; case "idle", "fight" -> 6; case "wake", "guard", "walk" -> 4; default -> 4; }; if (act.equals("swing")) w.getServer().runOnServer(s -> cast.forEach(m -> m.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT)));
		double[] at = {wide / 2}; if (move) for (int i = 0; i < 16; i++) this.step(c, w, cast, act, at);
		for (int i = 0; i < SHOTS; i++) { for (int k = 0; k < gap; k++) if (move) this.step(c, w, cast, act, at); else c.waitTicks(1); if (act.equals("swing") && i == SHOTS / 2) { c.waitTicks(12); w.getServer().runOnServer(s -> cast.forEach(m -> m.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT))); c.waitTicks(1); } if (move) { this.look(w, at[0], tall, far); } if (act.matches("p\\d+")) { int now = (i + 1) * gap; w.getServer().runOnServer(s -> { for (PotzMob m : cast) if (now >= m.spec.powers().get(power(m, act)).windup() + 8) pose(m, -1); }); } c.takeScreenshot("anim_%02d_%s_%d".formatted(n, act, i)); }
	}

	private static int power(PotzMob m, String act) { return Math.min(m.spec.powers().size() - 1, Integer.parseInt(act.substring(1))); }
	/** Solo la postura, sin lanzar la habilidad: así no la tapan las partículas. */
	private static void pose(PotzMob m, int i) { try { var f = PotzMob.class.getDeclaredMethod("setCast", int.class); f.setAccessible(true); f.invoke(m, i < 0 ? 0 : m.spec.powers().get(i).style() | i << 4); } catch (ReflectiveOperationException e) { throw new AssertionError(e); } }

	private void step(ClientGameTestContext c, TestSingleplayerContext w, List<PotzMob> cast, String act, double[] at) {
		double v = act.equals("run") ? .24 : .1; at[0] += v; w.getServer().runOnServer(s -> cast.forEach(m -> m.setPos(m.getX() + v, m.getY(), m.getZ()))); c.waitTicks(1);
	}
	private void look(TestSingleplayerContext w, double x, double tall, double far) { w.getServer().runOnServer(s -> { ServerPlayer p = s.getPlayerList().getPlayers().getFirst(); Vec3 eye = new Vec3(x, -60 + tall * .5 - 1.2, -far), d = new Vec3(x, -60 + tall * .42, 0).subtract(eye.add(0, 1.62, 0)); p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.level(), eye.x, eye.y, eye.z, java.util.Set.of(), 0, (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())), true); }); }
}
