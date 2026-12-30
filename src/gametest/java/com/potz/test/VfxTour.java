package com.potz.test;

import com.potz.Content;
import com.potz.PotzMob;
import com.potz.Potz;
import com.potz.PotzWeapon;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.CameraType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Habilidades en marcha; solo si POTZ_TOUR contiene «vfx». POTZ_N: ids de arma o «mob/n» separados por comas (vacío = las 87; «a-b» = tramo).
 * POTZ_VIEW: back, first o side; POTZ_TIME: hora del mundo; POTZ_TICKS: instantes de las fotos.
 */
public class VfxTour implements FabricClientGameTest {
	private static String env(String k, String d) { String v = System.getenv(k); return v == null || v.isBlank() ? d : v; }

	@Override
	public void runTest(ClientGameTestContext c) {
		if (!env("POTZ_TOUR", "").contains("vfx")) return; String view = env("POTZ_VIEW", "back"), only = env("POTZ_N", ""); int[] ticks = java.util.Arrays.stream(env("POTZ_TICKS", "3,8,12,18,30").split(",")).mapToInt(Integer::parseInt).toArray(); int px = Integer.parseInt(env("POTZ_PX", "640"));
		List<String> all = java.util.stream.StreamSupport.stream(Content.items().spliterator(), false).filter(i -> i instanceof PotzWeapon).map(i -> BuiltInRegistries.ITEM.getKey(i).getPath()).toList(), ids = only.isEmpty() ? all : only.matches("\\d+-\\d+") ? all.subList(Integer.parseInt(only.split("-")[0]), Math.min(all.size(), Integer.parseInt(only.split("-")[1]))) : List.of(only.split(","));
		c.runOnClient(mc -> { mc.options.renderDistance().set(5); mc.options.enableVsync().set(false); mc.options.framerateLimit().set(260); mc.options.fov().set(80); if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle(); });
		try (TestSingleplayerContext w = c.worldBuilder().create()) {
			c.waitTicks(20); for (String q : new String[] {"time set " + env("POTZ_TIME", "13500"), "gamerule spawn_mobs false", "gamerule advance_time false", "gamerule random_tick_speed 0", "gamemode survival @a", "fill -30 -61 -30 30 -61 60 grass_block"}) w.getServer().runCommand(q);
			c.runOnClient(mc -> mc.options.setCameraType(!view.equals("back") || only.contains("/") ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_BACK));
			for (String id : ids) {
				boolean mob = id.contains("/"); LivingEntity[] foe = {null}; ServerPlayer[] fake = {null};
				w.getServer().runOnServer(s -> {
					ServerLevel l = s.overworld(); ServerPlayer p = s.getPlayerList().getPlayers().getFirst(); for (var e : l.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(-90, -70, -90, 90, 60, 90), e -> !(e instanceof ServerPlayer))) e.discard();
					for (ServerPlayer o : List.copyOf(s.getPlayerList().getPlayers())) if (o != p) s.getPlayerList().remove(o); boolean side = view.equals("side"); p.setGameMode(mob || side ? GameType.SPECTATOR : GameType.SURVIVAL); p.removeAllEffects(); p.setHealth(20); p.getCooldowns().tick(); p.setItemInHand(InteractionHand.MAIN_HAND, mob ? ItemStack.EMPTY : new ItemStack(Content.item(id)));
					for (int x = -14; x <= 14; x++) for (int z = -10; z <= 26; z++) for (int y = -64; y <= -58; y++) { var q = new net.minecraft.core.BlockPos(x, y, z); var b = y < -61 ? net.minecraft.world.level.block.Blocks.DIRT : y == -61 ? net.minecraft.world.level.block.Blocks.GRASS_BLOCK : net.minecraft.world.level.block.Blocks.AIR; if (!l.getBlockState(q).is(b)) l.setBlock(q, b.defaultBlockState(), 2); }
					p.setDeltaMovement(Vec3.ZERO); p.teleportTo(l, 0, -60, 0, java.util.Set.of(), 0, 6, true);
					if (mob || side) { boolean big = env("POTZ_FAR", "").length() > 0; Vec3 eye = big ? new Vec3(-13, -52, -4) : new Vec3(-7, -56.6, -2.6), to = new Vec3(.3, -58.3, 4.6), d = to.subtract(eye.add(0, 1.62, 0)); p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(l, eye.x, eye.y, eye.z, java.util.Set.of(), (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())), true); }
					if (side && !mob) { fake[0] = PotzTests.fake(l, new Vec3(0, -60, 0)); fake[0].setYRot(0); fake[0].setYHeadRot(0); fake[0].setYBodyRot(0); fake[0].setXRot(6); fake[0].setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Content.item(id))); }
					if (mob) { String[] m = id.split("/"); PotzMob b = (PotzMob) Content.MOBS.get(m[0]).create(l, EntitySpawnReason.COMMAND); b.minion = true; b.snapTo(0, -60, 9, 180, 0); b.setNoAi(true); l.addFreshEntity(b); foe[0] = b; return; }
					String[] who = {"zombie", "cow", "zombie", "skeleton"}; double[][] at = {{0, 6}, {-2.6, 7.4}, {2.4, 7.8}, {.8, 10.5}};
					for (int i = 0; i < 4; i++) { Mob t = (Mob) BuiltInRegistries.ENTITY_TYPE.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(who[i])).create(l, EntitySpawnReason.COMMAND); t.snapTo(at[i][0], -60, at[i][1], 180, 0); t.setYBodyRot(180); t.setYHeadRot(180); t.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, i == 1 ? ItemStack.EMPTY : new ItemStack(net.minecraft.world.item.Items.LEATHER_HELMET)); t.getAttribute(Attributes.MAX_HEALTH).setBaseValue(400); t.setHealth(400); t.setSilent(true); t.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0); l.addFreshEntity(t); }
				});
				c.waitTicks(id.equals(ids.getFirst()) ? 40 : 14);
				w.getServer().runOnServer(s -> { ServerLevel l = s.overworld(); ServerPlayer p = fake[0] != null ? fake[0] : s.getPlayerList().getPlayers().getFirst();
					if (!mob) { ItemStack a = p.getMainHandItem(); ((PotzWeapon) a.getItem()).use(l, p, InteractionHand.MAIN_HAND); return; }
					PotzMob b = (PotzMob) foe[0]; int n = Integer.parseInt(id.split("/")[1]); LivingEntity t = net.minecraft.world.entity.EntityTypes.VILLAGER.create(l, EntitySpawnReason.COMMAND); t.snapTo(0, -60, 2.5, 0, 0); ((Mob) t).setNoAi(true); t.getAttribute(Attributes.MAX_HEALTH).setBaseValue(400); t.setHealth(400); l.addFreshEntity(t); b.setTarget(t); if (n == 90) { b.setNoAi(false); b.setHealth(b.getMaxHealth() * .6f); return; } if (n == 91) { b.kill(l); return; } b.use(l, b.spec.powers().get(Math.min(n, b.spec.powers().size() - 1)), t); });
				int was = 0; for (int t : ticks) { c.waitTicks(t - was); was = t; String shot = id.replace('/', '_') + "_" + String.format("%03d", t); if (px > 0) c.takeScreenshot(TestScreenshotOptions.of(shot).withSize(px, px * 9 / 16)); else c.takeScreenshot(shot); }
				int[] n = {0}; c.runOnClient(mc -> n[0] = com.potz.client.VfxClient.count()); Potz.LOG.info("RECORRIDO {} efectos {}", id, n[0]); c.waitTicks(4);
			}
		}
	}
}
