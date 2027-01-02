package com.potz;

import com.potz.client.Tremor;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** Cada criatura persigue a su señuelo, que camina en círculo, con su IA de verdad. POTZ_TOUR=temblor; POTZ_PART=i/n reparte; POTZ_FIGHT=1 deja usar habilidades. */
public class WalkTour implements FabricClientGameTest {
	private record Pair(PotzMob mob, Mob bait, Vec3 c) { }
	private static final List<Pair> PAIRS = new ArrayList<>(); private static int clock; private static boolean on, fight;
	@Override public void runTest(ClientGameTestContext c) {
		String tour = System.getenv("POTZ_TOUR"); if (tour == null || !tour.contains("temblor")) return; fight = System.getenv("POTZ_FIGHT") != null;
		List<Spec> all = new ArrayList<>(Spec.ALL.values()); String only = System.getenv("POTZ_N"), part = System.getenv().getOrDefault("POTZ_PART", "0/1"); int pi = Integer.parseInt(part.split("/")[0]), pn = Integer.parseInt(part.split("/")[1]);
		if (only != null) all.removeIf(s -> !List.of(only.split(",")).contains(s.id())); List<Spec> mine = new ArrayList<>(); for (int i = 0; i < all.size(); i++) if (i % pn == pi && !all.get(i).is("rooted")) mine.add(all.get(i));
		c.runOnClient(mc -> { mc.options.renderDistance().set(8); mc.options.simulationDistance().set(8); mc.options.enableVsync().set(false); mc.options.framerateLimit().set(260); });
		ServerTickEvents.START_SERVER_TICK.register(s -> { if (!on) return; clock++; for (int i = 0; i < PAIRS.size(); i++) { Pair p = PAIRS.get(i); double a = clock * .013 + i; Vec3 q = p.c.add(Math.cos(a) * 11, 0, Math.sin(a) * 11); p.bait.snapTo(q.x, q.y, q.z); p.bait.setHealth(p.bait.getMaxHealth()); p.mob.setTarget(p.bait); p.mob.setHealth(p.mob.getMaxHealth()); if (!fight) p.mob.pause(40); } });
		ClientTickEvents.END_CLIENT_TICK.register(mc -> { if (on) Tremor.sample(mc); });
		try (TestSingleplayerContext w = c.worldBuilder().create()) {
			c.waitTicks(20); for (String q : new String[] {"time set 18000", "gamerule spawn_mobs false", "gamerule advance_time false", "gamemode spectator @a", "difficulty hard"}) w.getServer().runCommand(q);
			w.getServer().runOnServer(s -> { var p = s.getPlayerList().getPlayers().getFirst(); p.teleportTo((ServerLevel) p.level(), 0, 150, 0, java.util.Set.of(), 0, -89, true); }); c.waitTicks(60);
			for (int b = 0; b * 16 < mine.size(); b++) {
				List<Spec> now = mine.subList(b * 16, Math.min(mine.size(), b * 16 + 16)); Tremor.clear();
				w.getServer().runOnServer(s -> { var p = s.getPlayerList().getPlayers().getFirst(); ServerLevel l = (ServerLevel) p.level(); PAIRS.clear();
					for (int i = 0; i < now.size(); i++) { double x = (i % 4 - 1.5) * 44, z = (i / 4 - 1.5) * 44; int y = 120; for (int dx = -18; dx <= 18; dx++) for (int dz = -18; dz <= 18; dz++) { l.setBlock(new net.minecraft.core.BlockPos((int) x + dx, y - 1, (int) z + dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2); }
						PotzMob m = (PotzMob) Content.MOBS.get(now.get(i).id()).create(l, EntitySpawnReason.COMMAND); m.snapTo(x, y, z, 0, 0); m.setPersistenceRequired(); Mob v = EntityTypes.VILLAGER.create(l, EntitySpawnReason.COMMAND); v.setNoAi(true); v.setSilent(true); v.snapTo(x + 11, y, z, 0, 0); l.addFreshEntity(m); l.addFreshEntity(v); PAIRS.add(new Pair(m, v, new Vec3(x, y, z))); } on = true; });
				c.waitTicks(Integer.parseInt(System.getenv().getOrDefault("POTZ_SEC", "10")) * 20); String tag = fight ? "lucha" : "anda"; c.runOnClient(mc -> Tremor.report(mc, tag));
				w.getServer().runOnServer(s -> { on = false; for (Pair p : PAIRS) { p.mob.discard(); p.bait.discard(); } PAIRS.clear(); }); c.waitTicks(3);
			}
		}
	}
}
