package com.potz.test;

import com.potz.Altar;
import com.potz.Content;
import com.potz.Potz;
import com.potz.PotzBoss;
import com.potz.PotzMob;
import com.potz.Powers;
import com.potz.Quests;
import com.potz.Realms;
import com.potz.Spec;
import com.potz.Worldgen;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Recorrido con cliente real. POTZ_TOUR elige partes: mobs, realms, dungeons, book. */
public class PotzTour implements FabricClientGameTest {
	private final List<String> bad = new ArrayList<>();
	private static boolean on(String part) { String t = System.getenv("POTZ_TOUR"); return t == null || t.isBlank() || t.contains(part); }
	private static ServerPlayer me(MinecraftServer s) { return s.getPlayerList().getPlayers().getFirst(); }
	private static int[] range(String key, int n) { String v = System.getenv(key); if (v == null || v.isBlank()) return java.util.stream.IntStream.range(0, n).toArray(); return java.util.Arrays.stream(v.split(",")).mapToInt(Integer::parseInt).toArray(); }

	@Override
	public void runTest(ClientGameTestContext c) {
		c.runOnClient(mc -> { mc.options.renderDistance().set(on("dungeons") ? 10 : 8); mc.options.enableVsync().set(false); mc.options.framerateLimit().set(260); mc.gui.hud.toggle(); });
		if (on("gal_")) c.getInput().resizeWindow(960, 640);
		if (on("gal_m") || on("mobs") || on("gear") || on("realms") || on("book") || on("libro")) try (TestSingleplayerContext w = c.worldBuilder().create()) { c.waitTicks(20); if (on("gal_m")) this.retratos(c, w); if (on("mobs")) this.mobs(c, w); if (on("gear")) this.gear(c, w); if (on("book") || on("libro")) this.book(c, w); if (on("realms")) this.realms(c, w); }
		if (on("dungeons")) try (TestSingleplayerContext w = c.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("diezruinas")).create()) { c.waitTicks(20); this.dungeons(c, w); }
		if (on("spawns")) try (TestSingleplayerContext w = c.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("diezruinas")).create()) {
			w.getServer().runCommand("gamemode creative @a"); w.getServer().runCommand("difficulty hard"); w.getServer().runCommand("time set 16000"); c.waitTicks(500);
			w.getServer().runOnServer(s -> { int[] n = {0, 0}; java.util.Map<String, Integer> k = new java.util.TreeMap<>(); for (var e : s.overworld().getAllEntities()) { if (e instanceof PotzMob m) { n[0]++; k.merge(m.spec.id(), 1, Integer::sum); } else if (e instanceof net.minecraft.world.entity.monster.Enemy) n[1]++; } Potz.LOG.info("RECORRIDO noche: propias={} vanilla={} {}", n[0], n[1], k); if (n[0] < 8) this.bad.add("aparecen pocas: " + n[0]); });
		}
		if (on("placas")) try (TestSingleplayerContext w = c.worldBuilder().create()) { c.waitTicks(20); this.placas(c, w); }
		if (on("reparto")) try (TestSingleplayerContext w = c.worldBuilder().setUseConsistentSettings(false).adjustSettings(q -> q.setSeed("diezruinas")).create()) { w.getServer().runOnServer(s -> { this.reparto(s.overworld(), 64); this.reparto(s.getLevel(net.minecraft.world.level.Level.NETHER), 48); }); }
		if (on("romper")) try (TestSingleplayerContext w = c.worldBuilder().create()) { c.waitTicks(20); this.romper(c, w); }
		Potz.LOG.info("RECORRIDO fallos: {}", this.bad); if (!this.bad.isEmpty()) throw new AssertionError(String.join("; ", this.bad));
	}

	private void look(TestSingleplayerContext w, Vec3 eye, Vec3 at) { w.getServer().runOnServer(s -> { ServerPlayer p = me(s); Vec3 d = at.subtract(eye.add(0, 1.62, 0)); p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.level(), eye.x, eye.y, eye.z, java.util.Set.of(), (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())), true); }); }

	/** En los reinos se pica todo menos el altar y el suelo de llegada y del jefe; en una ruina del mundo, todo. */
	/** Placa de logro y barra de jefe, con el HUD a la vista. */
	private void placas(ClientGameTestContext c, TestSingleplayerContext w) {
		 c.runOnClient(mc -> { mc.gui.hud.toggle(); mc.getWindow().setGuiScale(3); mc.options.guiScale().set(3); }); c.waitTicks(60); w.getServer().runCommand("execute at @a run summon potz:minotaur ~ ~ ~6 {NoAI:1b}"); c.waitTicks(30); c.takeScreenshot("placa_0");
			w.getServer().runCommand("gamemode survival @a"); w.getServer().runCommand("item replace entity @a armor.head with potz:void_helmet"); w.getServer().runCommand("item replace entity @a armor.chest with potz:void_chestplate"); w.getServer().runCommand("item replace entity @a armor.legs with potz:void_leggings"); w.getServer().runCommand("item replace entity @a armor.feet with potz:void_boots");
			w.getServer().runCommand("advancement grant @a only potz:bosses_last"); w.getServer().runCommand("advancement grant @a only minecraft:story/root");
			for (int i = 0; i < 12; i++) { c.waitTicks(i < 4 ? 8 : 40); c.takeScreenshot("placa_" + (i + 1)); }
			w.getServer().runOnServer(s -> { for (String id : List.of("dressed_void", "dressed", "root")) { var a = s.getAdvancements().get(Potz.id(id)); Potz.LOG.info("RECORRIDO logro {} {}", id, a == null ? "NO EXISTE" : me(s).getAdvancements().getOrStartProgress(a).isDone()); } int n = 0; for (var a : s.getAdvancements().getAllAdvancements()) if (a.id().getNamespace().equals("potz")) n++; Potz.LOG.info("RECORRIDO logros cargados {}", n); });
	}

	/** Cuenta las ruinas y mitos que salen de verdad a menos de {@code r} chunks del origen y mide lo cerca que están. */
	private void reparto(ServerLevel l, int r) {
		var gs = l.getChunkSource().getGeneratorState(); List<BlockPos> at = new ArrayList<>(); List<String> who = new ArrayList<>();
		for (var set : gs.possibleStructureSets()) { if (!set.unwrapKey().get().identifier().getNamespace().equals("potz")) continue;
			for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) if (set.value().placement().isStructureChunk(gs, x, z)) for (var e : l.getChunk(x, z, net.minecraft.world.level.chunk.status.ChunkStatus.STRUCTURE_STARTS).getAllStarts().entrySet()) if (e.getValue().isValid() && e.getKey() instanceof com.potz.Worldgen.Dungeon) { BlockPos q = e.getValue().getBoundingBox().getCenter(); if (!at.contains(q)) { at.add(q); who.add(Worldgen.DUNGEONS.get(((com.potz.Worldgen.Dungeon) e.getKey()).index())); } } }
		double near = 1e9, home = 1e9; int close = 0; for (int i = 0; i < at.size(); i++) { double h = Math.hypot(at.get(i).getX(), at.get(i).getZ()); home = Math.min(home, h); if (h < 500) close++; for (int j = 0; j < i; j++) near = Math.min(near, Math.hypot(at.get(i).getX() - at.get(j).getX(), at.get(i).getZ() - at.get(j).getZ())); }
		Potz.LOG.info("RECORRIDO reparto {}: {} lugares en {} bloques, {} a menos de 500 del centro, el más cercano a {}, separación mínima {} {}", l.dimension().identifier(), at.size(), r * 16, close, (int) home, (int) near, who); if (near < 250) this.bad.add("ruinas pegadas: " + (int) near);
	}

	private void romper(ClientGameTestContext c, TestSingleplayerContext w) {
		for (String q : new String[] {"gamerule block_drops false", "gamerule spawn_mobs false", "gamemode survival @a", "effect give @a resistance infinite 5 true"}) w.getServer().runCommand(q); int[] n = {0, 0};
		for (int r : range("POTZ_N", 50)) { w.getServer().runOnServer(s -> {
			ServerLevel l = Realms.level(s, r); ServerPlayer p = me(s); int g = Realms.floor(r); String name = Realms.NAMES.get(r); p.teleportTo(l, .5, g, -16.5, java.util.Set.of(), 0, 0, true); int was = this.bad.size();
			for (int x = -20; x <= 20; x++) for (int z = -20; z <= 20; z++) for (int y = g - 3; y <= g + 3; y++) {
				if ((x + z * 3 + y * 5 & 15) != 0 && !(y == g - 1 && x == 0 && (z == 0 || z == -17))) continue; BlockPos q = new BlockPos(x, y, z); var b = l.getBlockState(q); if (b.isAir() || !b.getFluidState().isEmpty()) continue;
				boolean fixed = b.getDestroySpeed(l, q) < 0 || !b.hasBlockEntity() && y < g && (Math.abs(x) <= 5 && Math.abs(z) <= 5 || Math.abs(x) <= 6 && Math.abs(z + 17) <= 3); p.gameMode.destroyBlock(q); boolean gone = l.getBlockState(q) != b; if (!b.is(net.minecraft.world.level.block.Blocks.BEDROCK) && b.getDestroySpeed(l, q) < 0) continue;
				n[fixed ? 1 : 0]++; if (gone == fixed && this.bad.size() < was + 3) this.bad.add(name + " " + q + " " + b.getBlock() + (fixed ? " se rompe" : " no se rompe"));
			}
			BlockPos box = new BlockPos(3, g - 1, 3); l.setBlock(box, net.minecraft.world.level.block.Blocks.BARREL.defaultBlockState(), 2); p.gameMode.destroyBlock(box); if (!l.getBlockState(box).isAir()) this.bad.add(name + ": un barril en el suelo protegido no se rompe"); // vale para mochilas de otros mods
			for (int z : new int[] {0, -17}) if (!l.getBlockState(new BlockPos(0, g - 1, z)).getCollisionShape(l, new BlockPos(0, g - 1, z)).isEmpty() == false) this.bad.add(name + " sin suelo en z=" + z);
		}); c.waitTicks(1); }
		w.getServer().runOnServer(s -> { ServerPlayer p = me(s); p.teleportTo(s.overworld(), 200, -50, 200, java.util.Set.of(), 0, 0, true); }); w.getServer().runCommand("forceload add 130 130 270 270"); c.waitTicks(40); w.getServer().runCommand("place structure potz:amber_palace 200 -60 200"); c.waitTicks(5);
		int[] d = {0, 0}; w.getServer().runOnServer(s -> { ServerLevel l = s.overworld(); ServerPlayer p = me(s); for (BlockPos q : BlockPos.betweenClosed(150, -58, 150, 250, -45, 250)) { var b = l.getBlockState(q); if (b.isAir() || !b.getFluidState().isEmpty() || b.getDestroySpeed(l, q) < 0 || (q.getX() + q.getZ() * 3 & 7) != 0) continue; d[0]++; p.gameMode.destroyBlock(q.immutable()); if (l.getBlockState(q) == b) d[1]++; } });
		Potz.LOG.info("RECORRIDO romper: reinos {} rotos y {} fijos; ruina {} probados, {} no se rompen", n[0], n[1], d[0], d[1]); if (d[0] < 200 || d[1] > 0) this.bad.add("ruina: " + d[0] + "/" + d[1]);
	}

	private void retratos(ClientGameTestContext c, TestSingleplayerContext w) {
		w.getServer().runCommand("time set 6000"); w.getServer().runCommand("gamemode spectator @a"); List<String> ids = new ArrayList<>(Spec.ALL.keySet());
		for (int i : range("POTZ_N", 150)) { String id = ids.get(i);
			double[] q = w.getServer().computeOnServer(s -> { ServerLevel l = s.overworld(); for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(-60, -70, -60, 60, 60, 60), e -> !(e instanceof ServerPlayer))) e.discard(); PotzMob m = (PotzMob) Content.MOBS.get(id).create(l, EntitySpawnReason.COMMAND); m.snapTo(0, -60 + (m.spec.is("fly") ? .5 : 0), 0, 180, 0); m.setNoAi(true); m.setYBodyRot(180); m.setYHeadRot(180); l.addFreshEntity(m); float z = m.getScale() * (m.spec.boss() ? 1.12f : 1); return new double[] {m.getBbWidth() * z, m.getBbHeight() * z}; });
			double up = Spec.ALL.get(id).is("fly") ? q[1] * .3 + .5 : 0, k = Math.max(q[1], q[0] * 1.15) * (up > 0 ? 1.3 : 1.05), d = k * (Spec.ALL.get(id).boss() ? 1.15 : .95) + q[0] / 2 + .45; this.look(w, new Vec3(d * .5, -60 + q[1] * .75 - 1.32 + up, -d * .87), new Vec3(0, -60 + q[1] * .55 + up, 0)); c.waitTicks(id.isEmpty() ? 0 : Spec.ALL.get(id).boss() ? 14 : 9); c.takeScreenshot("mob_" + id); }
	}

	private void mobs(ClientGameTestContext c, TestSingleplayerContext w) {
		w.getServer().runCommand("time set 6000"); w.getServer().runCommand("gamemode spectator @a"); List<String> ids = new ArrayList<>(Spec.ALL.keySet());
		ids.sort(java.util.Comparator.comparing(x -> Spec.ALL.get(x).boss())); for (int page : range("POTZ_N", 24)) {
			boolean boss = page >= 10; int from = boss ? 80 + (page - 10) * 5 : page * 8, n = boss ? 5 : 8, pg = page; double gap = boss ? 6 : 2.7;
			w.getServer().runOnServer(s -> { ServerLevel l = s.overworld(); for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(-60, -70, -60, 60, 60, 60), e -> !(e instanceof ServerPlayer))) e.discard(); for (int i = 0; i < n; i++) { PotzMob m = (PotzMob) Content.MOBS.get(ids.get(from + i)).create(l, EntitySpawnReason.COMMAND); m.snapTo((i - (n - 1) / 2.0) * gap, -60 + (m.spec.is("fly") ? .4 : 0), 0, 180, 0); m.setNoAi(true); m.setYBodyRot(180); m.setYHeadRot(180); l.addFreshEntity(m); } });
			this.look(w, new Vec3(0, -60 + (boss ? 4 : 1.5), boss ? -13 : -8), new Vec3(0, -60 + (boss ? 3.5 : 1.1), 0)); c.waitTicks(15); c.takeScreenshot("mobs_" + pg);
		}
		w.getServer().runOnServer(s -> { ServerLevel l = s.overworld(); for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(-60, -70, -60, 60, 60, 60), e -> !(e instanceof ServerPlayer))) e.discard(); });
	}

	/** Sets y armas puestos en maniquíes: seis por página. */
	private void gear(ClientGameTestContext c, TestSingleplayerContext w) {
		w.getServer().runCommand("time set 6000"); w.getServer().runCommand("gamemode spectator @a"); List<String> sets = new ArrayList<>(List.of(Content.TIERS)); sets.addAll(Content.ESSENCES.keySet()); List<net.minecraft.world.item.Item> arms = new ArrayList<>(); Content.items().forEach(i -> { if (i instanceof com.potz.PotzWeapon) arms.add(i); });
		for (int page : range("POTZ_N", 9)) { int pg = page % 3, look = page / 3; // 0 sin adornos, 1 adornos de armadura, 2 adornos de arma en primer plano
			w.getServer().runOnServer(s -> { ServerLevel l = s.overworld(); for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(-60, -70, -60, 60, 60, 60), e -> !(e instanceof ServerPlayer))) e.discard();
				for (int i = 0; i < 6 && pg * 6 + i < sets.size(); i++) { String t = sets.get(pg * 6 + i); var a = net.minecraft.world.entity.EntityTypes.HUSK.create(l, EntitySpawnReason.COMMAND); a.setBaby(false); a.setNoAi(true); a.snapTo((i - 2.5) * 1.7, -60, 0, 180, 0); a.setYBodyRot(180); a.setYHeadRot(180); var slots = new net.minecraft.world.entity.EquipmentSlot[] {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET}; String[] parts = {"helmet", "chestplate", "leggings", "boots"}; for (int k = 0; k < 4; k++) a.setItemSlot(slots[k], new ItemStack(Content.item(t + "_" + parts[k]))); a.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(arms.get((pg * 6 + i) * 4 + 14))); if (look > 0) { var pats = s.registryAccess().lookupOrThrow(Registries.TRIM_PATTERN); var mats = s.registryAccess().lookupOrThrow(Registries.TRIM_MATERIAL).listElements().filter(m -> m.key().identifier().getNamespace().equals(Potz.ID)).toList(); int n = pg * 6 + i; for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) { ItemStack it = a.getItemBySlot(slot); if (it.isEmpty()) continue; boolean arm = slot == net.minecraft.world.entity.EquipmentSlot.MAINHAND; it.set(net.minecraft.core.component.DataComponents.TRIM, new net.minecraft.world.item.equipment.trim.ArmorTrim(mats.get((n * 5 + 3) % mats.size()), pats.getOrThrow(ResourceKey.create(Registries.TRIM_PATTERN, Potz.id(arm ? com.potz.Trims.WEAPON.get(n % 8) : com.potz.Trims.ARMOR.get(n % 10)))))); if (arm) a.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, new ItemStack(Content.item(com.potz.Trims.WEAPON.get(n % 8) + "_weapon_trim"))); } } l.addFreshEntity(a); } });
			this.look(w, look == 2 ? new Vec3(0, -59.9, -3.4) : new Vec3(0, -59.6, -5.2), new Vec3(0, look == 2 ? -59 : -58.7, 0)); c.waitTicks(15); c.takeScreenshot("gear_" + page);
		}
	}

	/** Ningún título del libro puede salir recortado, ni con el panel a su ancho normal ni en una ventana de 854 px. */
	private void titulos(ClientGameTestContext c, String lang) {
		c.runOnClient(mc -> { var f = mc.font; int n = 0; if (net.minecraft.client.resources.language.I18n.get("chapter.potz.50").contains("Greek") != lang.equals("en_us")) this.bad.add("idioma " + lang);
			for (int panel : new int[] {440, 415}) { int lw = (panel - 118) * 52 / 100, full = lw - 32;
				for (Quests.Quest q : Quests.ALL.values()) { String s = net.minecraft.client.resources.language.I18n.get("quest.potz." + q.id()); String[] l = com.potz.client.QuestScreen.lines(f, s, full);
					for (String x : l) if (f.width(x) > full) { n++; this.bad.add(lang + " " + panel + " cortado: " + s + " (" + (f.width(x) - full) + ")"); } }
				for (int i = 0; i < 53; i++) { String s = net.minecraft.client.resources.language.I18n.get("chapter.potz." + i); for (String l : com.potz.client.QuestScreen.lines(f, s, 88)) if (f.width(l) > 88) { n++; this.bad.add(lang + " capítulo cortado: " + s); } } }
			Potz.LOG.info("RECORRIDO títulos {} cortados {}", lang, n); });
	}

	private void book(ClientGameTestContext c, TestSingleplayerContext w) {
		if (on("libro")) {
			for (String lang : List.of("en_us", "es_es")) { c.runOnClient(mc -> { mc.getWindow().setGuiScale(2); mc.options.guiScale().set(2); mc.getLanguageManager().setSelected(lang); mc.options.languageCode = lang; mc.reloadResourcePacks(); }); c.waitTicks(200); this.titulos(c, lang); }
			w.getServer().runOnServer(s -> { ServerPlayer p = me(s); for (int i = 0; i < 30; i++) Quests.bump(p, "kill:crypt_stalker", 1); Quests.bump(p, "visit:0", 1); Quests.atLeast(p, "kill:crypt_warden", 1); Quests.bump(p, "kill:minotaur", 1); Quests.bump(p, "kill:hoplite", 6); }); c.waitTicks(10);
			for (int ch : new int[] {0, 13, 49, 50, 51, 52}) { c.runOnClient(mc -> { com.potz.QuestBook.open.run(); try { Class<?> k = Class.forName("com.potz.client.QuestScreen"); var a = k.getDeclaredField("chapter"); a.setAccessible(true); a.setInt(null, ch); var b = k.getDeclaredField("side"); b.setAccessible(true); b.setDouble(null, ch * 25 - 75); } catch (Exception e) { throw new RuntimeException(e); } }); c.waitTicks(10); c.takeScreenshot("libro_" + ch); }
			c.setScreen(() -> null); return; }
		w.getServer().runCommand("gamemode survival @a"); w.getServer().runOnServer(s -> { ServerPlayer p = me(s); if (!p.getInventory().contains(x -> x.is(Content.item("quest_book")))) this.bad.add("sin libro al entrar"); p.addItem(new ItemStack(Content.item("dungeon_compass"))); for (int i = 0; i < 9; i++) Quests.bump(p, "kill:crypt_stalker", 1); }); c.waitTicks(30);
		c.runOnClient(mc -> { com.potz.QuestBook.open.run(); if (mc.player != null && Quests.count(mc.player, "kill:crypt_stalker") != 9) this.bad.add("misiones sin sincronizar"); }); c.waitTicks(10); c.takeScreenshot("book_a");
		c.runOnClient(mc -> net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new Quests.Claim("*"))); c.waitTicks(10); c.takeScreenshot("book_b");
		w.getServer().runOnServer(s -> { if (Quests.of(me(s)).claimed().size() < 2) this.bad.add("no reclamó: " + Quests.of(me(s)).claimed()); }); c.setScreen(() -> null); c.waitTicks(5);
	}

	private void realms(ClientGameTestContext c, TestSingleplayerContext w) {
		BlockPos altar = new BlockPos(3, -60, 3);
		for (int r : range("POTZ_N", 50)) {
			w.getServer().runCommand("gamemode survival @a"); w.getServer().runCommand("effect give @a minecraft:resistance 9999 4 true"); w.getServer().runCommand("effect give @a minecraft:regeneration 9999 9 true");
			w.getServer().runOnServer(s -> { ServerPlayer p = me(s); ServerLevel l = s.overworld(); if (p.level() != l) this.bad.add("no volvió antes de " + r); if (r % 10 == 9) for (String b : Spec.BOSSES) Quests.atLeast(p, "kill:" + b, 1);
				l.setBlockAndUpdate(altar, Content.ALTAR.defaultBlockState().setValue(Altar.REALM, r).setValue(Altar.CHARGED, true)); p.teleportTo(3.5, -60, 5.5); l.getBlockState(altar).useWithoutItem(l, p, new BlockHitResult(Vec3.atCenterOf(altar), Direction.UP, altar, false)); if (p.containerMenu instanceof com.potz.Panel m) m.press(11, false); });
			c.waitTicks(150);
			w.getServer().runOnServer(s -> {
				ServerPlayer p = me(s); ServerLevel realm = Realms.level(s, r); if (p.level() != realm) { this.bad.add("no cruzó a " + r); return; } if (s.overworld().getBlockState(altar).getValue(Altar.CHARGED)) this.bad.add("altar sin gastar " + r);
				if (Math.abs(p.getY() - Realms.floor(r)) > 12) this.bad.add("altura " + r + " y=" + p.getY()); List<PotzBoss> bs = realm.getEntitiesOfClass(PotzBoss.class, new AABB(-80, 0, -80, 80, 256, 80)); if (bs.size() != 1 || bs.getFirst().spec.index() != r) this.bad.add("jefe en " + r + ": " + bs);
				Potz.LOG.info("RECORRIDO reino {} jugador y={} suelo={} jefe={}", r, p.getY(), Realms.floor(r), bs); for (PotzBoss b : bs) { b.setNoAi(true); if (on("gal_")) { b.snapTo(.5, Realms.floor(r) + (b.spec.is("fly") ? 1 : 0), 2, 180, 0); b.setYBodyRot(180); b.setYHeadRot(180); } } p.setGameMode(GameType.SPECTATOR); p.removeAllEffects();
			});
			int g = Realms.floor(r); this.look(w, on("gal_") ? new Vec3(9, g + 3, -21) : new Vec3(.5, g + 1, -17), new Vec3(.5, g + (on("gal_") ? 9 : 7), 0)); c.waitTicks(60); if (on("gal_")) w.getConnection().waitForChunksRender(false, 1200); c.takeScreenshot("realm_" + r + "_a");
			this.look(w, new Vec3(52, g + 26, -52), new Vec3(0, g + 8, 0)); c.waitTicks(20); c.takeScreenshot("realm_" + r + "_b");
			w.getServer().runOnServer(s -> { ServerPlayer p = me(s); p.setGameMode(GameType.SURVIVAL); p.teleportTo(.5, g, -16.5); ServerLevel realm = Realms.level(s, r); for (PotzBoss b : realm.getEntitiesOfClass(PotzBoss.class, new AABB(-80, 0, -80, 80, 256, 80))) b.kill(realm); }); c.waitTicks(8);
			w.getServer().runOnServer(s -> { ServerPlayer p = me(s); ServerLevel realm = Realms.level(s, r); boolean chest = false; for (int x = -4; x < 5; x++) chest |= realm.getBlockEntity(new BlockPos(x, g, 0)) instanceof ChestBlockEntity q && q.getLootTable() != null; if (!chest) this.bad.add("sin cofre " + r); if (Quests.count(p, "kill:" + Spec.BOSSES.get(r)) < 1 || Quests.count(p, "realm:" + r) < 1) this.bad.add("misiones reino " + r);
				BlockPos back = new BlockPos(0, g, -21); if (!realm.getBlockState(back).is(Content.ALTAR)) this.bad.add("altar de vuelta " + r); else realm.getBlockState(back).useWithoutItem(realm, p, new BlockHitResult(Vec3.atCenterOf(back), Direction.UP, back, false)); }); c.waitTicks(30);
		}
	}

	private void dungeons(ClientGameTestContext c, TestSingleplayerContext w) {
		w.getServer().runCommand("gamemode spectator @a"); w.getServer().runCommand("time set 1000"); w.getServer().runCommand("weather clear");
		for (int n : range("POTZ_N", 70)) {
			String id = Worldgen.DUNGEONS.get(n); int[] at = w.getServer().computeOnServer(s -> {
				ServerLevel l = !com.potz.Ruins.get(n).nether() && !com.potz.Ruins.get(n).end() ? s.overworld() : s.getLevel(com.potz.Ruins.get(n).nether() ? net.minecraft.world.level.Level.NETHER : net.minecraft.world.level.Level.END); long t = System.nanoTime();
				BlockPos p = l.findNearestMapStructure(net.minecraft.tags.TagKey.create(Registries.STRUCTURE, Potz.id(id)), com.potz.Ruins.get(n).end() ? new BlockPos(1200, 80, 0) : BlockPos.ZERO, 40, false); Potz.LOG.info("RECORRIDO {} natural en {} ({} ms)", id, p, (System.nanoTime() - t) / 1000000); if (p == null) return null;
				var st = l.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, Potz.id(id))).value(); var chunk = l.getChunk(p.getX() >> 4, p.getZ() >> 4, net.minecraft.world.level.chunk.status.ChunkStatus.STRUCTURE_STARTS); var start = chunk.getStartForStructure(st); if (start == null || !start.isValid()) return null; var bb = start.getBoundingBox();
				ServerPlayer me = me(s); me.teleportTo(l, bb.getCenter().getX(), bb.maxY(), bb.getCenter().getZ(), java.util.Set.of(), 0, 60, true); return new int[] {bb.minX(), bb.minY(), bb.minZ(), bb.maxX(), bb.maxY(), bb.maxZ(), bb.minY() + com.potz.Build.get(id).ground};
			});
			if (at == null) { this.bad.add(id + " no aparece"); continue; }
			c.waitTicks(100); double cx = (at[0] + at[3]) / 2.0, cz = (at[2] + at[5]) / 2.0, half = (at[3] - at[0]) / 2.0; int g = at[6], h = at[4] - g; boolean nether = com.potz.Ruins.get(n).nether();
			if (on("gal_clear")) { // elige entre 16 ángulos el que tiene la vista más despejada hacia la estructura
				double[] v = w.getServer().computeOnServer(s -> { ServerPlayer p = me(s); Vec3 to = new Vec3(cx, g + h * .5, cz); double[] best = null; double top = -1;
					for (int k = 0; k < 16; k++) for (double r : nether ? new double[] {.8, 1.1, 1.4} : new double[] {1.7}) for (double up : nether ? new double[] {.3, .6} : new double[] {.9, 1.3}) {
						double a = k * Math.PI / 8 + .4; Vec3 from = new Vec3(cx + Math.cos(a) * half * r, g + Math.max(h * up, nether ? 8 : 30), cz + Math.sin(a) * half * r); if (!p.level().getBlockState(BlockPos.containing(from)).isAir()) continue;
						double free = 0; for (int q = -2; q <= 2; q++) for (int e = -1; e <= 1; e++) { Vec3 aim = to.add(-Math.sin(a) * half * .3 * q, h * .25 * e, Math.cos(a) * half * .3 * q); var hit = p.level().clip(new net.minecraft.world.level.ClipContext(from, aim, net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, p)); free += Math.min(1, hit.getLocation().distanceTo(from) / (half * r * .6)) + Math.min(.3, hit.getLocation().distanceTo(from) / half * .1); }
						if (free > top) { top = free; best = new double[] {from.x, from.y, from.z}; } }
					return best; });
				if (v != null) this.look(w, new Vec3(v[0], v[1], v[2]), new Vec3(cx, g + h * .45, cz));
			} else if (n == 6) this.look(w, new Vec3(cx - half * .9, g + 40, cz - half * .9), new Vec3(cx, g - 20, cz)); else this.look(w, nether ? new Vec3(cx - half * .85, g + 14, cz - half * .85) : new Vec3(cx - half * 1.7, g + h * .45, cz - half * 1.7), new Vec3(cx, g + h * .4, cz)); c.waitTicks(40); if (on("gal_")) { w.getServer().runCommand("weather clear 999999"); w.getServer().runCommand("effect give @a minecraft:night_vision infinite 0 true"); c.waitTicks(160); } c.waitTicks(15); c.takeScreenshot("dungeon_" + n + "_a");
			w.getServer().runOnServer(s -> { ServerPlayer p = me(s); if (!p.level().structureManager().getStructureWithPieceAt(BlockPos.containing(cx, g + 1, cz), net.minecraft.tags.TagKey.create(Registries.STRUCTURE, Potz.id("dungeons"))).isValid()) this.bad.add(id + " no se reconoce al entrar"); });
		}
	}
}
