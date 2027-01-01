package com.potz;

import com.potz.client.Guide;
import com.potz.client.Lodge;
import com.potz.client.QuestScreen;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Sistemas nuevos con un cliente real. POTZ_TOUR: sis_guia, sis_menus, sis_mundo, sis_torre, sis_origen, sis_paso. */
public class SystemsTour implements FabricClientGameTest {
	private final List<String> bad = new ArrayList<>();
	private static boolean on(String p) { String t = System.getenv("POTZ_TOUR"); return t != null && t.contains(p); }
	private static ServerPlayer me(MinecraftServer s) { return s.getPlayerList().getPlayers().getFirst(); }
	private void is(boolean ok, String what) { if (!ok) this.bad.add(what); }
	private static void look(TestSingleplayerContext w, Vec3 eye, Vec3 at) { w.getServer().runOnServer(s -> { ServerPlayer p = me(s); Vec3 d = at.subtract(eye.add(0, 1.62, 0)); p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.level(), eye.x, eye.y, eye.z, java.util.Set.of(), (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())), true); }); }

	@Override public void runTest(ClientGameTestContext c) {
		if (!on("sis_")) return; c.runOnClient(mc -> { mc.options.renderDistance().set(8); mc.options.enableVsync().set(false); mc.options.framerateLimit().set(260); });
		try (TestSingleplayerContext w = c.worldBuilder().create()) { c.waitTicks(20); w.getServer().runCommand("gamerule spawn_mobs false"); w.getServer().runCommand("gamemode creative @a"); if (on("sis_guia")) this.guide(c); if (on("sis_menus")) this.menus(c, w); if (on("sis_mundo")) this.world(c, w); if (on("sis_torre")) this.tower(c, w); if (on("sis_origen")) this.origin(c, w); if (on("sis_zona")) this.ward(c, w); if (on("sis_rescate")) this.rescue(c, w); if (on("sis_paso")) this.gait(c, w); }
		Potz.LOG.info("RECORRIDO sistemas fallos: {}", this.bad); if (!this.bad.isEmpty()) throw new AssertionError(String.join("; ", this.bad));
	}
	private static void spanish(ClientGameTestContext c) { c.runOnClient(mc -> { mc.getWindow().setGuiScale(2); mc.options.guiScale().set(2); mc.getLanguageManager().setSelected("es_es"); mc.options.languageCode = "es_es"; mc.reloadResourcePacks(); }); c.waitTicks(200); }

	private void guide(ClientGameTestContext c) {
		spanish(c); c.runOnClient(mc -> { QuestScreen.guide = true; QuestBook.open.run(); }); c.waitTicks(5); int n = c.computeOnClient(mc -> Guide.count()); is(n >= 20, "páginas " + n);
		for (int i = 0; i < n; i++) { int k = i; c.runOnClient(mc -> Guide.page = k); c.waitTicks(3); c.takeScreenshot("guia_" + (i < 10 ? "0" : "") + i); } c.runOnClient(mc -> QuestScreen.guide = false); c.setScreen(() -> null);
	}

	private void menus(ClientGameTestContext c, TestSingleplayerContext w) {
		spanish(c); w.getServer().runOnServer(s -> { ServerPlayer p = me(s); for (int i = 0; i < 12; i++) Quests.bossKilled(p, Spec.BOSSES.get(i), 60); for (String i : List.of("ring_slayer", "ring_bone", "amulet_ward", "belt_hunter", "relic_crypt_warden", "relic_void_devourer")) { ItemStack x = new ItemStack(Content.item(i)); Gear.set(x, 3 + i.length() % 7); Trinkets.wear(p, x); } for (String i : List.of("hunter_mark", "ascension_core")) p.addItem(new ItemStack(Content.item(i), 40));
			for (int i = 0; i < 4; i++) Talents.learn(p, Systems.TALENTS.getFirst(), 0); Talents.learn(p, Systems.TALENTS.getFirst(), 1); ItemStack sw = new ItemStack(Content.item("void_blade")); Gear.set(sw, 7); p.getInventory().setItem(0, sw); ItemStack wh = new ItemStack(Content.item("whistle_griffin")); p.getInventory().setItem(1, wh); });
		w.getServer().runOnServer(s -> { ServerPlayer p = me(s); for (String i : List.of("ring_scholar", "amulet_wind", "belt_titan", "ring_slayer")) if (Systems.TRINKETS.containsKey(i)) p.addItem(new ItemStack(Content.item(i))); Quests.bump(p, Contracts.today(p).get(0).key(), 99); }); c.waitTicks(10);
		c.getInput().pressKey(com.mojang.blaze3d.platform.InputConstants.KEY_K); c.waitTicks(30); c.takeScreenshot("refugio_0"); is(c.computeOnClient(mc -> mc.gui.screen() instanceof Lodge), "la tecla K no abre"); this.point(c, .5, .2); c.waitTicks(12); c.takeScreenshot("refugio_1_arriba"); c.getInput().pressKey(x -> x.keyUp); c.waitTicks(30);
		this.point(c, .5 - 90 / 427.0, .535); c.waitTicks(10); c.takeScreenshot("refugio_2_talentos"); int had = w.getServer().computeOnServer(s -> Talents.spent(me(s))); this.point(c, .5 - 150 / 427.0, .535); c.waitTicks(3); c.getInput().pressMouse(0); c.waitTicks(6); c.takeScreenshot("refugio_3_aprende"); is(w.getServer().computeOnServer(s -> Talents.spent(me(s))) == had + 1, "el clic no aprende"); this.point(c, .5, .95);
		c.getInput().pressKey(x -> x.keyRight); c.waitTicks(30); c.takeScreenshot("refugio_4_mago"); c.getInput().pressKey(x -> x.keyRight); c.waitTicks(30); c.takeScreenshot("refugio_5_guardian"); c.getInput().pressKey(com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE); c.waitTicks(12); c.getInput().pressKey(x -> x.keyRight); c.waitTicks(30); c.takeScreenshot("refugio_6_equipo");
		this.point(c, 18 / 427.0, 72 / 240.0); c.waitTicks(8); c.takeScreenshot("refugio_7_bolsa"); c.getInput().pressMouse(0); c.waitTicks(8); c.takeScreenshot("refugio_8_puesta"); c.getInput().pressKey(com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE); c.waitTicks(10); c.getInput().pressKey(x -> x.keyLeft); c.waitTicks(30); c.takeScreenshot("refugio_9_encargos"); this.point(c, .5 + 10 / 427.0, 193 / 240.0); c.waitTicks(3); c.getInput().pressMouse(0); c.waitTicks(8); c.takeScreenshot("refugio_a_cobrado"); Hub.View real = w.getServer().computeOnServer(s -> Hub.view(me(s), -1)); String[][] fake = {{"any", ""}, {"boss", ""}, {"horde", ""}, {"spawner", ""}, {"forge", ""}, {"tower", ""}, {"hunt", "crimson_mage"}, {"hunt", "dire_wolf"}, {"hunt", "architect_drone"}}; for (int i = 0; i < fake.length; i += 3) { java.util.List<Hub.Job> l = new java.util.ArrayList<>(); for (int k = 0; k < 3; k++) { String[] q = fake[i + k]; boolean mob = !q[1].isEmpty(); l.add(new Hub.Job(q[0], net.minecraft.network.chat.Component.empty(), new ItemStack(Content.item(mob ? q[1] + "_spawn_egg" : "tower_key")), 1, 6, 8, false, q[1], mob ? Contracts.where(q[1]) : "", mob ? Contracts.when(q[1]) : "", new ItemStack(Content.item("void_fragment"), 12), 260)); }
			Hub.View v = new Hub.View(-1, 0, real.levels(), real.worn(), real.stats(), l, 9000, 0, 12, 12, 4); for (int k = 0; k < 3; k++) { if (k > 0) c.getInput().pressKey(x -> x.keyDown); else { c.getInput().pressKey(x -> x.keyUp); c.getInput().pressKey(x -> x.keyUp); } w.getServer().runOnServer(s -> net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(me(s), v)); c.waitTicks(6); c.takeScreenshot("refugio_a_" + i + k); } } is(w.getServer().computeOnServer(s -> Contracts.paid(me(s), 0)), "no cobra");
		c.getInput().pressKey(com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE); c.waitTicks(10); c.getInput().pressKey(x -> x.keyDown); c.waitTicks(30); c.takeScreenshot("refugio_b_camino"); c.getInput().pressKey(com.mojang.blaze3d.platform.InputConstants.KEY_K); c.waitTicks(3); is(c.computeOnClient(mc -> mc.gui.screen() == null), "la tecla K no cierra");
		for (int q : new int[] {1, 3}) { c.runOnClient(mc -> { mc.options.guiScale().set(q); mc.getWindow().setGuiScale(q); }); c.waitTicks(3); this.point(c, .5, .95); c.getInput().pressKey(com.mojang.blaze3d.platform.InputConstants.KEY_K); c.waitTicks(30); c.takeScreenshot("refugio_c_escala" + q); this.point(c, .5 + 150 / 427.0, .42); c.waitTicks(3); c.getInput().pressMouse(0); c.waitTicks(30); c.takeScreenshot("refugio_d_escala" + q); c.getInput().pressKey(com.mojang.blaze3d.platform.InputConstants.KEY_K); c.waitTicks(3); } c.runOnClient(mc -> { mc.options.guiScale().set(2); mc.getWindow().setGuiScale(2); });
		List<java.util.function.Consumer<ServerPlayer>> l = List.of(p -> { Menus.forge(p); ((Panel) p.containerMenu).pick.run(p, 0, p.getInventory().getItem(0)); }, p -> Menus.shop(p, true), p -> Menus.shop(p, false), Menus::scribe, p -> Menus.altar(p, p.level(), p.blockPosition(), 0), p -> Pets.equip(p, p.getInventory().getItem(1)));
		for (int i = 0; i < l.size(); i++) { int k = i; w.getServer().runOnServer(s -> l.get(k).accept(me(s))); c.waitTicks(8); c.takeScreenshot("menu_" + (i + 1)); } c.setScreen(() -> null);
	}

	/** Ratón en fracciones de la ventana. */
	private void point(ClientGameTestContext c, double x, double y) { int[] n = c.computeOnClient(mc -> new int[] {mc.getWindow().getScreenWidth(), mc.getWindow().getScreenHeight()}); c.getInput().setCursorPos(x * n[0], y * n[1]); }

	private void world(ClientGameTestContext c, TestSingleplayerContext w) {
		c.runOnClient(mc -> mc.gui.hud.toggle()); w.getServer().runCommand("time set 6000"); BlockPos o = new BlockPos(0, -60, 0);
		w.getServer().runOnServer(s -> { ServerLevel l = s.overworld(); int i = 0; for (Ruins.Site r : Ruins.ALL) { BlockPos q = o.offset(i % 12 * 2 - 11, i / 12, i++ / 12 * 2); for (int y = 0; y < q.getY() + 60; y++) l.setBlock(q.atY(-60 + y), net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3); l.setBlock(q, Content.block("trophy").defaultBlockState(), 3); l.getBlockEntity(q).applyComponentsFromItemStack(Trophy.of(r.boss())); l.sendBlockUpdated(q, l.getBlockState(q), l.getBlockState(q), 3); } });
		look(w, new Vec3(0, -57, -11), new Vec3(0, -57.5, 3)); c.waitTicks(40); c.takeScreenshot("mundo_trofeos"); look(w, new Vec3(-5, -59.6, -4), new Vec3(-5, -59, 1)); c.waitTicks(10); c.takeScreenshot("mundo_trofeos_cerca");
		String[] sky = {"blood", "eclipse", "stars"}; for (int i = 0; i < 3; i++) { w.getServer().runCommand("time set " + (i == 1 ? 3000 : 17000)); w.getServer().runCommand("potz event " + sky[i]); look(w, new Vec3(40, -58, -20), new Vec3(60, -50, 10)); c.waitTicks(130); c.takeScreenshot("mundo_cielo_" + sky[i]); } w.getServer().runCommand("potz event none"); w.getServer().runCommand("time set 6000"); c.waitTicks(100);
		w.getServer().runCommand("place structure potz:camp 80 -60 80"); w.getServer().runCommand("time set 13000"); look(w, new Vec3(80, -47, 50), new Vec3(84, -59, 84)); c.waitTicks(60); c.takeScreenshot("mundo_campamento"); w.getServer().runOnServer(s -> { var l = s.overworld().getEntitiesOfClass(Townsfolk.class, new AABB(40, -70, 40, 130, -30, 130)); is(l.size() == 4, "gente " + l.size()); if (!l.isEmpty()) { Vec3 q = l.getFirst().position(); Potz.LOG.info("RECORRIDO campamento {} {}", l.size(), l.stream().map(e -> e.blockPosition().toShortString()).toList()); } });
		Vec3 t = w.getServer().computeOnServer(s -> { var l = s.overworld().getEntitiesOfClass(Townsfolk.class, new AABB(40, -70, 40, 130, -30, 130)); return l.isEmpty() ? Vec3.ZERO : l.getFirst().position(); }); w.getServer().runOnServer(s -> { ServerLevel l = s.overworld(); int k = 0; for (Townsfolk e : l.getEntitiesOfClass(Townsfolk.class, new AABB(40, -70, 40, 130, -30, 130))) { e.setNoAi(true); e.snapTo(30 + k++ * 1.6, -60, 0, 180, 0); e.setYBodyRot(180); e.setYHeadRot(180); } }); look(w, new Vec3(32.4, -60, -4.2), new Vec3(32.4, -59, 0)); w.getServer().runCommand("time set 6000"); c.waitTicks(20); c.takeScreenshot("mundo_gente");
		int i = 0; for (String id : List.of("griffin", "ice_mammoth", "dire_wolf")) { w.getServer().runOnServer(s -> { ServerPlayer p = me(s); p.teleportTo(-60.5, -60, -60.5); p.getAbilities().flying = false; p.onUpdateAbilities(); ItemStack x = new ItemStack(Content.item("whistle_" + id)); Gear.set(x, 5); var g = Pets.tack(x); g.set(Pets.SADDLE, new ItemStack(Content.item("pet_saddle"))); g.set(Pets.ARMOR, new ItemStack(Content.item("pet_armor_void"))); Pets.tack(x, g); p.setItemInHand(InteractionHand.MAIN_HAND, x); is(Pets.call(p, x), "llamar " + id); is(p.startRiding(Pets.out(p)), "montar " + id); });
			c.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK)); c.waitTicks(25); Vec3 a = w.getServer().computeOnServer(s -> me(s).position()); c.getInput().holdKey(x -> x.keyUp); if (i == 0) c.getInput().holdKey(x -> x.keyJump); c.waitTicks(40); c.takeScreenshot("mundo_montura_" + id); c.getInput().releaseKey(x -> x.keyUp); c.getInput().releaseKey(x -> x.keyJump); int k = i;
			w.getServer().runOnServer(s -> { ServerPlayer p = me(s); double d = p.position().distanceTo(a); Potz.LOG.info("RECORRIDO montura {} avanza {} sube {}", id, String.format("%.1f", d), String.format("%.1f", p.getY() - a.y)); is(p.isPassenger() && d > 4, "no avanza montado " + id + " " + d); if (k == 0) is(p.getY() - a.y > 2, "el grifo no sube"); p.stopRiding(); Pets.call(p, p.getMainHandItem()); }); c.waitTicks(10); i++; }
		c.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
	}

	private static void strong(TestSingleplayerContext w) { w.getServer().runCommand("gamemode survival @a"); w.getServer().runCommand("attribute @p minecraft:max_health base set 1000"); w.getServer().runOnServer(s -> me(s).setHealth(1000)); }
	private void tower(ClientGameTestContext c, TestSingleplayerContext w) {
		strong(w); w.getServer().runOnServer(s -> is(Tower.start(me(s), 0) != null, "no abre")); c.waitTicks(40); boolean[] end = {false}; Tower.Run[] r = {null};
		for (int i = 0; i < 160 && !end[0]; i++) { int k = i; w.getServer().runOnServer(s -> { ServerPlayer p = me(s); is(Tower.in(p.level()), "fuera antes de tiempo"); p.setHealth(1000); ServerLevel l = p.level(); if (r[0] == null) r[0] = Tower.of(p); if (r[0] == null) { end[0] = true; is(false, "sin partida"); return; }
			if (r[0].fighting && r[0].floor < 7) { if (k % 3 == 0) for (PotzMob m : List.copyOf(r[0].foes())) { m.setHealth(1); m.damageCooldownTime = 0; m.hurtServer(l, l.damageSources().playerAttack(p), 500); } } else if (!r[0].fighting) r[0].climb(); else end[0] = true; }); c.waitTicks(5); if (i == 3 || end[0]) c.takeScreenshot("torre_" + i); }
		w.getServer().runOnServer(s -> { ServerPlayer p = me(s); is(Quests.count(p, "tower:best") == 6, "récord " + Quests.count(p, "tower:best")); is(Quests.count(p, "floors:*") == 6, "pisos"); p.damageCooldownTime = 0; p.hurtServer(p.level(), p.level().damageSources().generic(), 99999); }); c.waitTicks(40); w.getServer().runOnServer(s -> { ServerPlayer p = me(s); is(p.isAlive() && !Tower.in(p.level()), "caer no te devuelve vivo"); is(Tower.active() == 0, "partida abierta"); });
	}

	private void origin(ClientGameTestContext c, TestSingleplayerContext w) {
		strong(w); w.getServer().runOnServer(s -> { ServerPlayer p = me(s); is(!Origin.worthy(p), "digno sin nada"); for (Ruins.Site r : Ruins.ALL) if (!r.boss().equals("origin")) Quests.bossKilled(p, r.boss(), 60); is(Origin.worthy(p), "faltan " + Origin.left(p)); is(Talents.earned(p) == 70, "puntos " + Talents.earned(p)); is(Origin.open(p), "no abre"); }); PotzBoss[] b = {null};
		for (int i = 0; i < 60 && b[0] == null; i++) { c.waitTicks(5); w.getServer().runOnServer(s -> { ServerPlayer p = me(s); p.setHealth(1000); for (PotzBoss q : p.level().getEntitiesOfClass(PotzBoss.class, p.getBoundingBox().inflate(100), LivingEntity::isAlive)) if (q.spec.id().equals("origin")) b[0] = q; }); } if (b[0] == null) { is(false, "no aparece"); return; }
		c.waitTicks(60); w.getServer().runCommand("gamemode spectator @a"); Vec3 at = w.getServer().computeOnServer(s -> b[0].position()); look(w, at.add(6, 3, -13), at.add(0, b[0].getBbHeight() * .55, 0)); c.waitTicks(10); c.takeScreenshot("origen_0"); look(w, new Vec3(at.x + 1, Tower.Y, at.z - 9), at.add(0, 2, 0)); w.getServer().runCommand("gamemode survival @a");
		for (int i = 0; i < b[0].spec.powers().size(); i++) { int k = i; w.getServer().runOnServer(s -> { ServerPlayer p = me(s); p.setHealth(1000); if (b[0].isAlive()) { b[0].setHealth(b[0].getMaxHealth()); b[0].use(p.level(), b[0].spec.powers().get(k), p); } is(Tower.in(p.level()), "fuera de la isla en " + k); }); c.waitTicks(28); if (i % 3 == 0) c.takeScreenshot("origen_p" + i); }
		for (int i = 0; i < 40; i++) { w.getServer().runOnServer(s -> { ServerPlayer p = me(s); p.setHealth(1000); if (b[0].isAlive()) { b[0].setHealth(1); b[0].damageCooldownTime = 0; b[0].hurtServer(p.level(), p.level().damageSources().playerAttack(p), 500); } }); c.waitTicks(5); } c.waitTicks(100); c.takeScreenshot("origen_fin");
		w.getServer().runOnServer(s -> { ServerPlayer p = me(s); is(Quests.count(p, "kill:origin") == 1, "no cuenta"); is(Gear.have(p, Content.item("relic_origin")) == 1, "sin reliquia"); is(Origin.left(p) == 0, "quedan"); });
	}

	/** Andar de verdad: mide cuántos ticks dura un paso completo y saca una tira de fotos. */
	private void gait(ClientGameTestContext c, TestSingleplayerContext w) {
		c.runOnClient(mc -> mc.gui.hud.toggle()); w.getServer().runCommand("time set 6000"); w.getServer().runCommand("gamemode spectator @a"); StringBuilder out = new StringBuilder();
		String env = System.getenv("POTZ_N"); for (String id : (env == null || env.isBlank() ? "nemean_lion,dire_wolf,ice_mammoth,crypt_warden,plague_rat,cerberus" : env).split(",")) { PotzMob[] m = {null};
			w.getServer().runOnServer(s -> { ServerLevel l = s.overworld(); for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(-80, -70, -80, 80, 60, 80), e -> !(e instanceof ServerPlayer))) e.discard(); m[0] = (PotzMob) Content.MOBS.get(id).create(l, EntitySpawnReason.COMMAND); m[0].snapTo(-14, -60, 0, 270, 0); l.addFreshEntity(m[0]); var v = net.minecraft.world.entity.EntityTypes.VILLAGER.create(l, EntitySpawnReason.COMMAND); v.setNoAi(true); v.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000); v.setHealth(1000); v.snapTo(16, -60, 0, 0, 0); l.addFreshEntity(v); m[0].pause(400); m[0].setTarget(v); });
			look(w, new Vec3(-3, -58.5, -11), new Vec3(-3, -58.5, 0)); c.waitTicks(20); float[] a = c.computeOnClient(mc -> new float[] {com.potz.client.PotzRenderer.step(mc.level.getEntity(m[0].getId())), (float) mc.level.getEntity(m[0].getId()).getX()}); for (int i = 0; i < 6; i++) { c.waitTicks(5); if (i < 4) c.takeScreenshot("paso_" + id + "_" + i); }
			float[] b = c.computeOnClient(mc -> new float[] {com.potz.client.PotzRenderer.step(mc.level.getEntity(m[0].getId())), (float) mc.level.getEntity(m[0].getId()).getX()}); double turns = (b[0] - a[0]) / 6.283; out.append(String.format(" %s: %.1f ticks por paso, %.1f b/s;", id, turns <= 0 ? 0 : 30 / turns, (b[1] - a[1]) / 1.5)); if (turns > 30 / 12.0) is(false, id + " patalea"); }
		Potz.LOG.info("RECORRIDO paso{}", out);
	}

	/** Coloca los postes con clic, como un jugador, y retrata el borde y a quien rebota en él. */
	private void ward(ClientGameTestContext c, TestSingleplayerContext w) {
		w.getServer().runCommand("time set 6000"); BlockPos[] q = {new BlockPos(0, -60, 0), new BlockPos(14, -60, 12), new BlockPos(14, -60, 0), new BlockPos(0, -60, 12)}; w.getServer().runOnServer(s -> me(s).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Content.item("ward_post"), 8)));
		for (BlockPos b : q) { look(w, new Vec3(b.getX() + .5, -60, b.getZ() - 2), new Vec3(b.getX() + .5, -60, b.getZ() + .5)); c.waitTicks(5); c.getInput().pressKey(x -> x.keyUse); c.waitTicks(6); } w.getServer().runOnServer(s -> { ServerLevel l = s.overworld(); is(Ward.zones(l).size() == 1 && Ward.safe(l, new BlockPos(7, -60, 6)), "no se cierra colocando " + Ward.zones(l).stream().map(z -> z.posts.toString()).toList()); is(l.getBlockState(q[0]).getValue(Ward.Post.LIT), "apagado"); });
		look(w, new Vec3(-4, -56, -7), new Vec3(8, -60, 7)); c.waitTicks(20); c.takeScreenshot("zona_0"); look(w, new Vec3(1.9, -59.6, -2), new Vec3(.5, -59.3, .5)); c.waitTicks(40); c.takeScreenshot("zona_1");
		w.getServer().runOnServer(s -> { ServerLevel l = s.overworld(); for (int i = 0; i < 5; i++) { PotzMob m = (PotzMob) Content.MOBS.get(List.of("crypt_stalker", "dire_wolf", "hoplite", "grave_brute", "plague_rat").get(i)).create(l, EntitySpawnReason.COMMAND); m.snapTo(2 + i * 2.4, -60, -7, 0, 0); l.addFreshEntity(m); m.setPersistenceRequired(); } }); look(w, new Vec3(-6, -57, -6), new Vec3(7, -60, 0)); double[] in = {-99};
		for (int i = 0; i < 60; i++) { w.getServer().runOnServer(s -> { for (PotzMob m : s.overworld().getEntitiesOfClass(PotzMob.class, new AABB(-30, -64, -30, 40, -40, 40))) { m.getNavigation().moveTo(m.getX(), -60, 8, 1); in[0] = Math.max(in[0], m.getZ()); } }); c.waitTicks(3); if (i % 20 == 15) c.takeScreenshot("zona_m" + i); } Potz.LOG.info("RECORRIDO zona: lo más adentro z={}", in[0]); is(in[0] < 2.5 && in[0] > -2, "entran " + in[0]);
	}

	/** Rescatar y ser rescatado, con la tecla de verdad. */
	private void rescue(ClientGameTestContext c, TestSingleplayerContext w) {
		spanish(c); c.runOnClient(mc -> { if (mc.gui.hud.isHidden()) mc.gui.hud.toggle(); }); w.getServer().runCommand("time set 6000"); w.getServer().runCommand("gamemode survival @a"); ServerPlayer[] f = {null}; java.util.function.Consumer<ServerPlayer> kill = p -> { p.damageCooldownTime = 0; p.removeAllEffects(); p.hurtServer(p.level(), p.level().damageSources().generic(), 9999); };
		w.getServer().runOnServer(s -> { f[0] = com.potz.test.PotzTests.fake(s.overworld(), new Vec3(.5, -60, 8.5)); }); c.waitTicks(70); look(w, new Vec3(.5, -60, -2), new Vec3(.5, -59, 8)); c.waitTicks(5); w.getServer().runOnServer(s -> { me(s).getAbilities().flying = false; me(s).onUpdateAbilities(); kill.accept(f[0]); is(Revive.down(f[0]), "no cae"); f[0].setPose(net.minecraft.world.entity.Pose.SWIMMING); }); c.waitTicks(30); c.takeScreenshot("rescate_0_lejos");
		look(w, new Vec3(.5, -60, 4), new Vec3(-20, -58, -14)); c.waitTicks(8); c.takeScreenshot("rescate_1_detras"); look(w, new Vec3(.5, -60, 6.4), new Vec3(.5, -59.6, 8.5)); w.getServer().runOnServer(s -> { me(s).getAbilities().flying = false; me(s).onUpdateAbilities(); }); c.waitTicks(20); c.takeScreenshot("rescate_2_panel"); c.getInput().holdKey(x -> x.keyShift); c.waitTicks(35); c.takeScreenshot("rescate_3_levantando"); w.getServer().runOnServer(s -> { var q = Revive.state(f[0]); is(q != null && q.help() > 15 && q.helper() == me(s).getId(), "Shift no levanta"); }); int[] n = {0}; boolean[] up = {false};
		while (n[0]++ < 60 && !up[0]) { c.waitTicks(1); w.getServer().runOnServer(s -> up[0] = !Revive.down(f[0])); } c.waitTicks(6); c.takeScreenshot("rescate_4_salvado"); c.getInput().releaseKey(x -> x.keyShift); w.getServer().runOnServer(s -> { is(f[0].isAlive() && up[0], "no se levanta"); is(Quests.count(me(s), "revive:*") == 1, "no cuenta"); }); c.waitTicks(45);
		w.getServer().runOnServer(s -> { kill.accept(me(s)); is(Revive.down(me(s)), "yo no caigo"); }); c.waitTicks(40); c.takeScreenshot("rescate_5_caido"); w.getServer().runOnServer(s -> { f[0].teleportTo(me(s).getX() + 1, -60, me(s).getZ() + 1); f[0].setShiftKeyDown(true); }); c.waitTicks(35); c.takeScreenshot("rescate_6_ayuda"); c.waitTicks(32); c.takeScreenshot("rescate_7_de_vuelta"); w.getServer().runOnServer(s -> { is(me(s).isAlive() && !Revive.down(me(s)), "no vuelvo"); s.getPlayerList().remove(f[0]); });
	}
}
