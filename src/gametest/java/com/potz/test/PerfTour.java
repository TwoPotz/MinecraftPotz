package com.potz.test;

import com.potz.Content;
import com.potz.Potz;
import com.potz.PotzMob;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;

/** Rendimiento de un combate; solo si POTZ_TOUR contiene «perf». POTZ_N: id del jefe. Graba un JFR y anota lo que hay vivo. */
public class PerfTour implements FabricClientGameTest {
	private static String env(String k, String d) { String v = System.getenv(k); return v == null || v.isBlank() ? d : v; }

	@Override
	public void runTest(ClientGameTestContext c) {
		if (!env("POTZ_TOUR", "").contains("perf")) return; int seconds = Integer.parseInt(env("POTZ_SEC", "60"));
		c.runOnClient(mc -> { mc.options.renderDistance().set(6); mc.options.enableVsync().set(false); mc.options.framerateLimit().set(260); });
		try (TestSingleplayerContext w = c.worldBuilder().create()) {
			c.waitTicks(20); for (String q : new String[] {"time set 18000", "gamerule spawn_mobs false", "gamerule advance_time false", "gamemode survival @a", "difficulty hard"}) w.getServer().runCommand(q);
			for (String id : env("POTZ_N", "moth_abbot").equals("all") ? com.potz.Spec.BOSSES.subList(0, 50) : java.util.List.of(env("POTZ_N", "moth_abbot").split(","))) {
			int r0 = com.potz.Spec.BOSSES.indexOf(id);
			w.getServer().runOnServer(s -> {
				var p = s.getPlayerList().getPlayers().getFirst(); var l = com.potz.Realms.level(s, r0);
				p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 100000, 4)); p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100000, 0));
				com.potz.Realms.enter(p, l, r0, 0); com.potz.Realms.awaken(l, r0, 1);
			});
			c.waitTicks(140);
			c.waitTicks(40);
			c.runOnClient(mc -> { // el atajo y el cálculo completo deben coincidir siempre
				var rnd = new java.util.Random(7); int fast = 0, bad = 0; var at = mc.player.position(); for (int i = 0; i < 20000; i++) {
					var q = at.add(rnd.nextGaussian() * 9, rnd.nextGaussian() * 4, rnd.nextGaussian() * 9); var go = new net.minecraft.world.phys.Vec3(rnd.nextGaussian() * .2, rnd.nextGaussian() * .3, rnd.nextGaussian() * .2); var box = net.minecraft.world.phys.AABB.ofSize(q, .2, .2, .2);
					if (!com.potz.client.Motes.clear(mc.level, box, go)) continue; fast++; if (!net.minecraft.world.entity.Entity.collideBoundingBox(net.minecraft.world.phys.shapes.CollisionContext.positionContext(q.y), go, box, mc.level, java.util.List.of()).equals(go)) bad++; }
				Potz.LOG.info("ATAJO {} rapidos={} distintos={}", id, fast, bad); });
			jdk.jfr.Recording r = new jdk.jfr.Recording(); r.enable("jdk.ExecutionSample").withPeriod(java.time.Duration.ofMillis(5)); r.enable("jdk.ObjectAllocationSample").with("throttle", "1000/s"); r.start();
			for (int i = 0; i < seconds / 2; i++) {
				// el jefe cambia de fase a lo largo de la medida, y el jugador lo sigue mirando
				if (i == seconds / 6 || i == seconds / 3) { float to = i == seconds / 6 ? .6f : .3f; w.getServer().runOnServer(s -> { for (var e : com.potz.Realms.level(s, r0).getAllEntities()) if (e instanceof PotzMob m && m.spec.id().equals(id)) m.setHealth(m.getMaxHealth() * to); }); }
				w.getServer().runOnServer(s -> { var p = s.getPlayerList().getPlayers().getFirst(); p.setHealth(p.getMaxHealth()); for (var e : com.potz.Realms.level(s, r0).getAllEntities()) if (e instanceof PotzMob m && m.spec.id().equals(id)) { m.setTarget(p); p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, m.position().add(0, 1, 0)); } });
				c.waitTicks(40);
				int[] n = new int[4]; c.runOnClient(mc -> { n[0] = com.potz.client.VfxClient.count(); for (var e : mc.level.entitiesForRendering()) { if (e instanceof com.potz.Bolt) n[1]++; if (e instanceof PotzMob) n[2]++; if (e instanceof net.minecraft.world.entity.item.ItemEntity) n[3]++; } });
				Potz.LOG.info("MEDIDA " + id + " t={} efectos={} proyectiles={} criaturas={} objetos={} particulas={}", i * 2, n[0], n[1], n[2], n[3], c.computeOnClient(mc -> mc.particleEngine.countParticles()));
				if (i % 5 == 1) c.takeScreenshot("perf_" + id + "_" + i);
			}
			r.stop(); try { r.dump(java.nio.file.Path.of(env("POTZ_JFR", "perf") + "_" + id + ".jfr")); } catch (java.io.IOException e) { throw new RuntimeException(e); }
			r.close();
			}
		}
	}
}
