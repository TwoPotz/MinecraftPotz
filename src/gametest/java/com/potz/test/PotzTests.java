package com.potz.test;

import com.potz.Altar;
import com.potz.Content;
import com.potz.Fx;
import com.potz.Potz;
import com.potz.PotzBoss;
import com.potz.PotzMob;
import com.potz.PotzWeapon;
import com.potz.Powers;
import com.potz.Quests;
import com.potz.Realms;
import com.potz.Ruins;
import com.potz.SetBonus;
import com.potz.Spec;
import com.potz.Worldgen;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PotzTests {
	private static PotzMob spawn(ServerLevel l, String id, Vec3 at) { PotzMob m = (PotzMob) Content.MOBS.get(id).create(l, EntitySpawnReason.COMMAND); m.snapTo(at.x, at.y, at.z); l.addFreshEntity(m); return m; }
	private static ServerPlayer player(GameTestHelper h, Vec3 at) { return fake(h.getLevel(), at); }
	public static ServerPlayer fake(ServerLevel l, Vec3 at) {
		var cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "prueba"), false);
		ServerPlayer p = new ServerPlayer(l.getServer(), l, cookie.gameProfile(), cookie.clientInformation()) { @Override public GameType gameMode() { return GameType.SURVIVAL; } };
		var con = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND); new io.netty.channel.embedded.EmbeddedChannel(con); l.getServer().getPlayerList().placeNewPlayer(con, p, cookie); p.setGameMode(GameType.SURVIVAL); p.teleportTo(at.x, at.y, at.z); loaded(p); return p;
	}
	private static void loaded(ServerPlayer p) { p.connection.handleAcceptPlayerLoad(new net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket()); }

	@GameTest
	public void contenido(GameTestHelper h) {
		var server = h.getLevel().getServer(); List<String> bad = new ArrayList<>();
		h.assertTrue(Content.MOBS.size() == 151, "criaturas " + Content.MOBS.size()); h.assertTrue(Quests.ALL.size() >= 600, "misiones");
		for (Quests.Quest q : Quests.ALL.values()) {
			for (var r : q.rewards()) if (!BuiltInRegistries.ITEM.containsKey(r.item())) bad.add(q.id() + " premio " + r.item()); if (!BuiltInRegistries.ITEM.containsKey(q.icon())) bad.add(q.id() + " icono " + q.icon());
			boolean ok = switch (q.type()) { case "forge", "trinket", "talents", "contracts", "tower", "siege", "omen", "revive", "camp", "pet_level", "pet_kill", "tale", "heroic", "mythic" -> true; case "pet" -> com.potz.Pets.TYPES.containsKey(q.target()); case "kill" -> q.target().equals("*") || Content.MOBS.containsKey(q.target()); case "item", "kill_with" -> BuiltInRegistries.ITEM.containsKey(Identifier.parse(q.target())); case "visit", "spawner" -> Worldgen.DUNGEONS.contains(q.target()); case "boss_time" -> Ruins.byBoss(q.target()) != null; case "wear" -> List.of(Content.TIERS).contains(q.target()) || Content.ESSENCES.containsKey(q.target()); case "realm" -> Integer.parseInt(q.target()) < 50; case "horde" -> q.target().equals("*"); case "trim" -> List.of("armor", "weapon").contains(q.target()); default -> false; };
			if (!ok) bad.add(q.id() + " objetivo " + q.type() + ":" + q.target()); for (String r : q.requires()) if (!Quests.ALL.containsKey(r)) bad.add(q.id() + " requiere " + r);
		}
		List<String> tables = new ArrayList<>(); for (String m : Content.MOBS.keySet()) tables.add("entities/" + m); for (String d : Worldgen.DUNGEONS) tables.add("chests/" + d); for (var r : Ruins.ALL) tables.add("chests/realm_" + r.boss());
		for (String t : tables) if (server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, Potz.id(t))) == LootTable.EMPTY) bad.add("botín " + t);
		long recipes = server.getRecipeManager().getRecipes().stream().filter(r -> r.id().identifier().getNamespace().equals("potz")).count(); if (recipes != 5 + 20 + 13 + 4 + 13 * 5 + 5 * 4 + 12 + 1 + 18 * 2 + 31) bad.add("recetas " + recipes);
		for (String b : Worldgen.DUNGEONS) if (server.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(ResourceKey.create(Registries.STRUCTURE, Potz.id(b))).isEmpty()) bad.add("estructura " + b);
		h.assertTrue(Ruins.ruins().size() == 50 && Ruins.myths().size() == 20, "lugares"); lang(bad);
		for (String b : java.util.stream.Stream.concat(Worldgen.DUNGEONS.stream(), Realms.NAMES.stream()).toList()) try { com.potz.Build.get(b); } catch (Exception e) { bad.add(e.getMessage()); }
		h.assertTrue(bad.isEmpty(), String.join("; ", bad)); h.succeed();
	}

	/** Todo lo que se puede leer en el juego tiene texto en español e inglés. */
	private static void lang(List<String> bad) {
		for (String f : List.of("es_es", "en_us")) try (var in = new java.io.InputStreamReader(PotzTests.class.getResourceAsStream("/assets/potz/lang/" + f + ".json"), java.nio.charset.StandardCharsets.UTF_8)) {
			var o = com.google.gson.JsonParser.parseReader(in).getAsJsonObject(); List<String> k = new ArrayList<>(); Content.items().forEach(i -> { k.add(i.getDescriptionId()); if (i instanceof PotzWeapon) k.add(i.getDescriptionId() + ".ability"); }); Content.MOBS.values().forEach(m -> k.add(m.getDescriptionId()));
			for (int i = 0; i < 70; i++) k.add("dungeon.potz." + i); for (int i = 0; i < 50; i++) k.add("realm.potz." + i); for (int i = 0; i < 53; i++) k.add("chapter.potz." + i); for (String q : Quests.ALL.keySet()) { k.add("quest.potz." + q); k.add("quest.potz." + q + ".desc"); } for (int i = 0; i < 8; i++) { k.add("potz.riddle." + i); for (int j = 0; j < 3; j++) k.add("potz.riddle." + i + "." + j); }
			for (String s : Content.TIERS) k.add("set.potz." + s); for (String s : Content.ESSENCES.keySet()) k.add("set.potz." + s); for (String s : "grave circus swarm harvest phalanx winter hunt dunes olympus abyss plague thunder inferno blood oblivion gambit ambush".split(" ")) k.add("horde.potz." + s);
			for (String s : "horde.start horde.bar horde.captain horde.won warn.gaze warn.train riddle.title altar.locked altar.locked_architect altar.uncharged altar.open altar.busy myth.cleared realm.cleared realm.fall realm.exit".split(" ")) k.add("potz." + s); for (String s : k) if (!o.has(s)) bad.add(f + " sin " + s);
		} catch (Exception e) { bad.add(f + " " + e); }
	}

	/** Todas las criaturas viven, pelean y lanzan cada una de sus habilidades sin errores. */
	@GameTest(maxTicks = 2700, padding = 30)
	public void habilidades(GameTestHelper h) {
		ServerLevel l = h.getLevel(); Vec3 c = h.absoluteVec(new Vec3(4, 60, 4)); for (int x = -20; x <= 20; x++) for (int z = -20; z <= 20; z++) l.setBlock(BlockPos.containing(c).offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2);
		List<String> ids = new ArrayList<>(Spec.ALL.keySet()); int[] hits = {0}, cast = {0};
		for (int i = 0; i < ids.size(); i++) { int n = i; h.runAfterDelay(1 + i * 16L, () -> {
			for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, 90, 60, 90))) e.discard();
			LivingEntity golem = EntityTypes.IRON_GOLEM.create(l, EntitySpawnReason.COMMAND); golem.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1024); golem.setHealth(1024); golem.snapTo(c.x + 3, c.y, c.z); l.addFreshEntity(golem);
			PotzMob m = spawn(l, ids.get(n), c); m.setTarget(golem); for (Powers.Power p : m.spec.powers()) { m.use(l, p, golem); cast[0]++; } m.setInvisible(false); if (m.doHurtTarget(l, golem)) hits[0]++;
		}); }
		h.runAfterDelay(1 + ids.size() * 16L + 100, () -> { Potz.LOG.info("PRUEBA habilidades lanzadas={} golpes={}", cast[0], hits[0]); h.assertTrue(cast[0] > 550, "habilidades " + cast[0]); h.assertTrue(hits[0] >= 110, "golpes " + hits[0]); for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, 90, 60, 90))) e.discard(); h.succeed(); });
	}

	/** Mide cuántos golpes aguanta un jugador con netherite completo y Protección IV. */
	@GameTest(maxTicks = 200)
	public void dificultad(GameTestHelper h) {
		ServerLevel l = h.getLevel(); Vec3 c = h.absoluteVec(new Vec3(2, 3, 2)); ServerPlayer p = player(h, c); Holder<net.minecraft.world.item.enchantment.Enchantment> prot = l.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.PROTECTION), sharp = l.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS);
		var set = new net.minecraft.world.item.Item[] {Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS}; var slots = new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		for (int i = 0; i < 4; i++) { ItemStack s = new ItemStack(set[i]); s.enchant(prot, 4); p.setItemSlot(slots[i], s); } ItemStack sword = new ItemStack(Items.NETHERITE_SWORD); sword.enchant(sharp, 5); p.setItemInHand(InteractionHand.MAIN_HAND, sword);
		h.runAfterDelay(100, () -> {
			p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000); StringBuilder out = new StringBuilder(); List<String> weak = new ArrayList<>();
			for (Spec s : Spec.ALL.values()) {
				for (EquipmentSlot sl : slots) p.getItemBySlot(sl).setDamageValue(0); for (var at : List.of(Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS)) p.getAttribute(at).removeModifier(Potz.id("sunder")); PotzMob m = spawn(l, s.id(), c.add(1, 0, 0)); p.setHealth(1000); p.damageCooldownTime = 0; p.removeAllEffects(); m.doHurtTarget(l, p); float melee = 1000 - p.getHealth(); p.setHealth(1000); p.damageCooldownTime = 0; Fx.hurt(m, p, m.dmg(1.2), m.ruin(1.2)); float power = 1000 - p.getHealth(); p.removeAllEffects(); p.clearFire();
				m.damageCooldownTime = 0; m.yBodyRot = 0; float before = m.getHealth(); m.hurtServer(l, l.damageSources().playerAttack(p), 14); double perHit = before - m.getHealth(), blows = perHit <= 0 ? 999 : m.getMaxHealth() / perHit;
				out.append(String.format("%n%-18s golpe=%.1f habilidad=%.1f | vida=%.0f espadazos=%.0f", s.id(), melee, power, m.getMaxHealth(), blows)); if (power <= 0) weak.add(s.id()); m.discard();
			}
			Potz.LOG.info("PRUEBA dificultad (netherite + Prot IV):{}", out); h.getLevel().getServer().getPlayerList().remove(p); h.assertTrue(weak.isEmpty(), "sin daño: " + weak); h.succeed();
		});
	}

	/** Las 99 armas lanzan su habilidad y dañan. */
	@GameTest(maxTicks = 4200, padding = 20) public void armas_a(GameTestHelper h) { armas(h, 0); }
	@GameTest(maxTicks = 4200, padding = 20) public void armas_b(GameTestHelper h) { armas(h, 1); }
	private static void armas(GameTestHelper h, int half) {
		ServerLevel l = h.getLevel(); Vec3 c = h.absoluteVec(new Vec3(4, 90, 4)); for (int x = -14; x <= 14; x++) for (int z = -14; z <= 14; z++) l.setBlock(BlockPos.containing(c).offset(x, -1, z), Blocks.BEDROCK.defaultBlockState(), 2);
		ServerPlayer p = player(h, c); List<PotzWeapon> ws = new ArrayList<>(); Content.items().forEach(i -> { if (i instanceof PotzWeapon w) ws.add(w); }); int total = ws.size(); for (int i = total - 1; i >= 0; i--) if (i % 2 != half) ws.remove(i); List<String> dud = new ArrayList<>();
		for (int i = 0; i < ws.size(); i++) { int n = i; h.runAfterDelay(10 + i * 80L, () -> {
			for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, 60, 40, 60), e -> !(e instanceof ServerPlayer))) e.discard();
			p.teleportTo(c.x, c.y, c.z); p.setDeltaMovement(Vec3.ZERO); PotzMob m = spawn(l, "magma_brute", c.add(0, 0, 3.4)); m.setNoAi(true); p.setYRot(0); p.setYHeadRot(0); p.setXRot(5); ItemStack s = new ItemStack(ws.get(n)); p.setItemInHand(InteractionHand.MAIN_HAND, s); ws.get(n).use(l, p, InteractionHand.MAIN_HAND);
			h.runAfterDelay(74, () -> { if (m.getHealth() >= m.getMaxHealth()) dud.add(BuiltInRegistries.ITEM.getKey(ws.get(n)).getPath()); m.discard(); });
		}); }
		h.runAfterDelay(20 + ws.size() * 80L - 10, () -> { l.getServer().getPlayerList().remove(p); h.assertTrue(total == 99, "armas " + total); Potz.LOG.info("PRUEBA armas sin efecto: {}", dud); dud.removeAll(List.of("weaver_dagger", "caduceus", "clock_hand", "mirror_blade", "faceless_mask", "stolen_second", "sphinx_tablet", "icarus_wings", "champion_gladius")); h.assertTrue(dud.isEmpty(), "sin daño: " + dud); h.succeed(); });
	}

	/** El martillo abre el terreno natural y deja intactos cofre, tablas y cristal; con la regla apagada no toca nada. */
	@GameTest(maxTicks = 400, padding = 24) public void crateres(GameTestHelper h) {
		ServerLevel l = h.getLevel(); BlockPos o = h.absolutePos(new BlockPos(4, 6, 4)); var keep = java.util.Map.of(o.offset(0, 0, 4), Blocks.CHEST, o.offset(1, 0, 4), Blocks.OAK_PLANKS, o.offset(-1, 0, 5), Blocks.GLASS);
		Runnable floor = () -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(-9, -4, -9), o.offset(9, 6, 13))) l.setBlock(q, (q.getY() < o.getY() - 1 || q.getY() == o.getY() - 1 ? Blocks.DIRT : Blocks.AIR).defaultBlockState(), 2); keep.forEach((q, b) -> l.setBlock(q, b.defaultBlockState(), 2)); };
		java.util.function.IntSupplier dug = () -> { int n = 0; for (BlockPos q : BlockPos.betweenClosed(o.offset(-9, -4, -9), o.offset(9, -1, 13))) if (l.getBlockState(q).isAir()) n++; return n; };
		var rule = net.minecraft.core.registries.BuiltInRegistries.GAME_RULE.getValue(Potz.id("ability_craters")); h.assertTrue(rule != null, "sin regla");
		ServerPlayer p = fake(l, Vec3.atBottomCenterOf(o)); p.setYRot(0); p.setYHeadRot(0); p.setXRot(10); Runnable hit = () -> { ItemStack s = new ItemStack(Content.item("storm_hammer")); p.setItemInHand(InteractionHand.MAIN_HAND, s); p.getCooldowns().removeCooldown(p.getCooldowns().getCooldownGroup(s)); ((PotzWeapon) s.getItem()).use(l, p, InteractionHand.MAIN_HAND); };
		floor.run(); l.getServer().getCommands().performPrefixedCommand(l.getServer().createCommandSourceStack().withSuppressedOutput(), "gamerule potz:ability_craters false"); hit.run();
		h.runAfterDelay(50, () -> { int off = dug.getAsInt(); l.getServer().getCommands().performPrefixedCommand(l.getServer().createCommandSourceStack().withSuppressedOutput(), "gamerule potz:ability_craters true"); p.teleportTo(o.getX() + .5, o.getY(), o.getZ() + .5); hit.run();
			h.runAfterDelay(50, () -> { int on = dug.getAsInt(); Potz.LOG.info("PRUEBA cráteres: regla apagada {} bloques, encendida {}", off, on); keep.forEach((q, b) -> h.assertTrue(l.getBlockState(q).is(b), "rompió " + b)); l.getServer().getPlayerList().remove(p); h.assertTrue(off == 0, "rompió con la regla apagada"); h.assertTrue(on > 5, "no abrió cráter"); h.succeed(); }); });
	}
	/** Cualquier objetivo al que se apunta recibe, como mínimo, el daño del arma: con las 99 y sin excepciones. */
	@GameTest(maxTicks = 2600, padding = 20) public void dano_vaca(GameTestHelper h) { dano(h, "cow"); }
	@GameTest(maxTicks = 2600, padding = 20) public void dano_zombi(GameTestHelper h) { dano(h, "zombie"); }
	@GameTest(maxTicks = 2600, padding = 20) public void dano_aldeano(GameTestHelper h) { dano(h, "villager"); }
	/** Lo que dice la etiqueta del arma: 1 de la mano más su bono. */
	private static double weaponDamage(ItemStack s) { double[] d = {1}; s.forEachModifier(EquipmentSlot.MAINHAND, (a, m) -> { if (a.is(Attributes.ATTACK_DAMAGE)) d[0] += m.amount(); }); return d[0]; }
	private static void dano(GameTestHelper h, String who) {
		ServerLevel l = h.getLevel(); Vec3 o = h.absoluteVec(new Vec3(4, 110, 4)); List<PotzWeapon> ws = new ArrayList<>(); Content.items().forEach(i -> { if (i instanceof PotzWeapon w) ws.add(w); }); List<String> bad = new ArrayList<>(); int lanes = 8; ServerPlayer[] ps = new ServerPlayer[lanes];
		for (int a = 0; a < lanes; a++) { Vec3 c = o.add(a * 100, 0, 0); for (int x = -12; x <= 12; x++) for (int z = -12; z <= 12; z++) { if ((x & 7) == 0 && (z & 7) == 0) l.setChunkForced(BlockPos.containing(c).getX() + x >> 4, BlockPos.containing(c).getZ() + z >> 4, true); l.getChunk(BlockPos.containing(c).offset(x, 0, z)); l.setBlock(BlockPos.containing(c).offset(x, -1, z), Blocks.BEDROCK.defaultBlockState(), 2); } ps[a] = player(h, c); }
		for (int i = 0; i < ws.size(); i++) { int n = i, a = i % lanes; Vec3 c = o.add(a * 100, 0, 0); h.runAfterDelay(10 + i / lanes * 125L, () -> {
			for (var e : l.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, AABB.ofSize(c, 80, 60, 80), e -> !(e instanceof ServerPlayer))) e.discard();
			ServerPlayer p = ps[a]; p.removeAllEffects(); p.setHealth(p.getMaxHealth()); p.teleportTo(c.x, c.y, c.z); p.setDeltaMovement(Vec3.ZERO); LivingEntity t = (LivingEntity) BuiltInRegistries.ENTITY_TYPE.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(who)).create(l, EntitySpawnReason.COMMAND); t.snapTo(c.x, c.y, c.z + 3.4); if (t instanceof net.minecraft.world.entity.Mob m) m.setNoAi(true); t.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000); t.setHealth(1000); l.addFreshEntity(t);
			ItemStack s = new ItemStack(ws.get(n)); p.setItemInHand(InteractionHand.MAIN_HAND, s); p.setYRot(0); p.setYHeadRot(0); p.setXRot(8);
			h.runAfterDelay(2, () -> { double want = weaponDamage(s) * .98; float before = t.getHealth(); ws.get(n).use(l, p, InteractionHand.MAIN_HAND); h.runAfterDelay(115, () -> { double got = before - t.getHealth(); if (got < want) bad.add(String.format("%s %.1f/%.1f", BuiltInRegistries.ITEM.getKey(ws.get(n)).getPath(), got, want)); t.discard(); }); });
		}); }
		h.runAfterDelay(20 + (ws.size() / lanes + 1) * 125L, () -> { for (ServerPlayer p : ps) l.getServer().getPlayerList().remove(p); for (var k : l.getForceLoadedChunks().toLongArray()) l.setChunkForced(net.minecraft.world.level.ChunkPos.getX(k), net.minecraft.world.level.ChunkPos.getZ(k), false); Potz.LOG.info("PRUEBA daño a {}: {} de {} armas fallan {}", who, bad.size(), ws.size(), bad); h.assertTrue(bad.isEmpty(), who + " fallan " + bad.size()); h.succeed(); });
	}

	/** Cada monumento se coloca entero, con cofres, generadores y altar de su reino. */
	@GameTest(maxTicks = 2400) public void monumentos_a(GameTestHelper h) { monumentos(h, 0); }
	@GameTest(maxTicks = 2400) public void monumentos_b(GameTestHelper h) { monumentos(h, 35); }
	private static void monumentos(GameTestHelper h, int from) {
		ServerLevel l = h.getLevel(); List<String> bad = new ArrayList<>(); StringBuilder out = new StringBuilder(); var reg = l.registryAccess().lookupOrThrow(Registries.STRUCTURE);
		for (int i = from; i < from + 35; i++) { int n = i; h.runAfterDelay(5 + (i - from) * 4L, () -> { try {
			String id = Worldgen.DUNGEONS.get(n); var holder = reg.getOrThrow(ResourceKey.create(Registries.STRUCTURE, Potz.id(id))); net.minecraft.world.level.ChunkPos cp = new net.minecraft.world.level.ChunkPos(200 + n * 40, 200); var gen = l.getChunkSource().getGenerator();
			var start = holder.value().generate(holder, l.dimension(), l.registryAccess(), gen, gen.getBiomeSource(), l.getChunkSource().randomState().createClimateSampler(net.minecraft.world.level.levelgen.densityfunction.SamplerContext.EMPTY_UNCACHED), l.getChunkSource().randomState(), l.getStructureTemplateManager(), l.getSeed(), cp, 0, l, b -> true);
			if (Ruins.get(n).end() || n >= 10) start = new net.minecraft.world.level.levelgen.structure.StructureStart(holder.value(), cp, 0, new net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer(List.of(new Worldgen.Piece(n, net.minecraft.world.level.block.Rotation.CLOCKWISE_90, cp.getMinBlockX(), n < 10 ? 0 : -58, cp.getMinBlockZ())))); // en mundo plano no hay islas
			if (!start.isValid()) { bad.add(id + " sin punto (mundo plano)"); return; } BoundingBox bb = start.getBoundingBox();
			for (int x = bb.minX() >> 4; x <= bb.maxX() >> 4; x++) for (int z = bb.minZ() >> 4; z <= bb.maxZ() >> 4; z++) { l.getChunk(x, z); start.placeInChunk(l, l.structureManager(), gen, l.getRandom(), new BoundingBox(x << 4, l.getMinY(), z << 4, (x << 4) + 15, l.getMaxY(), (z << 4) + 15), new net.minecraft.world.level.ChunkPos(x, z)); }
			int chests = 0, spawners = 0, altars = 0; Set<String> kinds = new HashSet<>();
			for (BlockPos q : BlockPos.betweenClosed(bb.minX(), bb.minY(), bb.minZ(), bb.maxX(), Math.min(bb.maxY(), l.getMaxY()), bb.maxZ())) { var s = l.getBlockState(q); if (s.is(Content.ALTAR)) { altars++; if (s.getValue(Altar.REALM) != n) bad.add(id + " altar ajeno"); } else if (s.is(Blocks.CHEST) && l.getBlockEntity(q) instanceof ChestBlockEntity c && c.getLootTable() != null) chests++; else if (s.is(Blocks.SPAWNER) && l.getBlockEntity(q) instanceof SpawnerBlockEntity) spawners++; }
			out.append(String.format("%n%-16s cofres=%d generadores=%d altares=%d tamaño=%dx%dx%d", id, chests, spawners, altars, bb.getXSpan(), bb.getYSpan(), bb.getZSpan())); if (altars != 1 || chests < 3 || spawners < 3) bad.add(id + " c" + chests + " g" + spawners + " a" + altars);
		} catch (RuntimeException e) { Potz.LOG.error("PRUEBA monumento {}", Worldgen.DUNGEONS.get(n), e); throw e; } }); }
		h.runAfterDelay(160, () -> { Potz.LOG.info("PRUEBA monumentos:{}", out); h.assertTrue(bad.isEmpty(), String.join("; ", bad)); h.succeed(); });
	}

	@GameTest(maxTicks = 200)
	public void conjuntos(GameTestHelper h) {
		ServerPlayer p = player(h, h.absoluteVec(new Vec3(1, 2, 1))); String[] parts = {"helmet", "chestplate", "leggings", "boots"}; var slots = new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		for (String t : java.util.stream.Stream.concat(java.util.Arrays.stream(Content.TIERS), Content.ESSENCES.keySet().stream()).toList()) { for (int i = 0; i < 4; i++) p.setItemSlot(slots[i], new ItemStack(Content.item(t + "_" + parts[i]))); h.assertTrue(t.equals(SetBonus.of(p)), "set " + t + " -> " + SetBonus.of(p)); }
		p.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.NETHERITE_BOOTS)); h.assertTrue(SetBonus.of(p) == null, "set incompleto");
		// baluarte, duelista y cazajefes: actúan puestos y no dejan rastro al quitarlos
		ServerLevel l = h.getLevel(); java.util.function.Consumer<String> wear = t -> { for (int i = 0; i < 4; i++) p.setItemSlot(slots[i], t == null ? ItemStack.EMPTY : new ItemStack(Content.item(t + "_" + parts[i]))); };
		java.util.function.BiPredicate<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, String> on = (at, id) -> p.getAttribute(at).hasModifier(com.potz.Potz.id(id)); PotzMob boss = spawn(l, "minotaur", p.position().add(4, 0, 0)); boss.setNoAi(true); wear.accept("bulwark");
		h.runAfterDelay(25, () -> { h.assertTrue(on.test(Attributes.KNOCKBACK_RESISTANCE, "set_wall"), "baluarte sin aplomo"); p.hurtServer(l, l.damageSources().mobAttack(boss), 5000); h.assertTrue(p.isAlive() && p.getHealth() > 1, "baluarte no aguanta: " + p.getHealth()); p.removeAllEffects(); p.setHealth(p.getMaxHealth()); wear.accept("duelist"); });
		h.runAfterDelay(55, () -> { h.assertTrue(!on.test(Attributes.KNOCKBACK_RESISTANCE, "set_wall"), "queda el aplomo"); p.setShiftKeyDown(true); });
		h.runAfterDelay(60, () -> { float was = p.getHealth(); p.hurtServer(l, l.damageSources().mobAttack(boss), 8); h.assertTrue(p.getHealth() == was && on.test(Attributes.ATTACK_DAMAGE, "set_duel"), "duelista no esquiva"); p.setShiftKeyDown(false); wear.accept("hunter"); });
		h.runAfterDelay(90, () -> { h.assertTrue(!on.test(Attributes.ATTACK_DAMAGE, "set_duel") && on.test(Attributes.ATTACK_DAMAGE, "set_hunt"), "cazajefes"); wear.accept(null); });
		h.runAfterDelay(120, () -> { h.assertTrue(!on.test(Attributes.ATTACK_DAMAGE, "set_hunt"), "queda la caza"); boss.discard(); l.getServer().getPlayerList().remove(p); h.succeed(); });
	}

	/** Mesa de herrería: cada plantilla adorna lo suyo; cada adorno de arma actúa y los de armadura suman. */
	@GameTest(maxTicks = 700, padding = 16)
	public void adornos(GameTestHelper h) {
		ServerLevel l = h.getLevel(); Vec3 c = h.absoluteVec(new Vec3(3, 40, 3)); for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) l.setBlock(BlockPos.containing(c).offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2);
		ServerPlayer p = player(h, c); List<String> bad = new ArrayList<>(); var recipes = l.getServer().getRecipeManager();
		java.util.function.BiFunction<String, ItemStack, ItemStack> forge = (t, base) -> { var in = new net.minecraft.world.item.crafting.SmithingRecipeInput(new ItemStack(Content.item(t)), base, new ItemStack(Content.item("void_ingot"))); return recipes.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.SMITHING, in, l).map(r -> r.value().assemble(in)).orElse(ItemStack.EMPTY); };
		for (String t : com.potz.Trims.ARMOR) { for (var i : List.of(Items.NETHERITE_CHESTPLATE, Content.item("jade_helmet"), Content.item("void_boots"))) if (!t.equals(com.potz.Trims.of(forge.apply(t + "_armor_trim", new ItemStack(i))))) bad.add(t + " no adorna " + i); if (!forge.apply(t + "_armor_trim", new ItemStack(Items.DIAMOND_SWORD)).isEmpty()) bad.add(t + " adorna espadas"); }
		for (String t : com.potz.Trims.WEAPON) for (var i : List.of(Items.DIAMOND_SWORD, Items.NETHERITE_AXE, Content.item("frost_staff"))) if (!t.equals(com.potz.Trims.of(forge.apply(t + "_weapon_trim", new ItemStack(i))))) bad.add(t + " no adorna " + i);
		p.setItemSlot(EquipmentSlot.HEAD, forge.apply("abyss_armor_trim", new ItemStack(Items.NETHERITE_HELMET))); p.setItemSlot(EquipmentSlot.CHEST, forge.apply("abyss_armor_trim", new ItemStack(Items.NETHERITE_CHESTPLATE)));
		h.runAfterDelay(30, () -> { if (p.getMaxHealth() < 24) bad.add("abismo: vida " + p.getMaxHealth()); if (Quests.count(p, "trim:armor") != 2) bad.add("misión de adorno"); });
		StringBuilder out = new StringBuilder();
		for (int i = 0; i < 8; i++) { String t = com.potz.Trims.WEAPON.get(i); h.runAfterDelay(40 + i * 60L, () -> {
			PotzMob a = spawn(l, "magma_brute", c.add(0, 0, 2)), b = spawn(l, "magma_brute", c.add(2.5, 0, 2)); for (PotzMob m : List.of(a, b)) { m.setNoAi(true); m.setHealth(m.getMaxHealth() / 2); } p.setHealth(10); p.setItemInHand(InteractionHand.MAIN_HAND, forge.apply(t + "_weapon_trim", new ItemStack(Items.NETHERITE_SWORD))); Vec3 was = b.position();
			a.hurtServer(l, l.damageSources().playerAttack(p), 20); float first = a.getHealth(); float heal = p.getHealth(), other = b.getMaxHealth() / 2 - b.getHealth();
			h.runAfterDelay(50, () -> { out.append(String.format("%n%-8s extra=%.1f al lado=%.1f cura=%.1f hielo=%d", t, first - a.getHealth(), other, heal - 10, a.getTicksFrozen())); boolean ok = switch (t) { case "fang", "echo" -> a.getHealth() < first; case "rime" -> a.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS) || a.getTicksFrozen() > 0; case "arc" -> other > 0; case "siphon" -> heal > 10; default -> true; }; if (!ok) bad.add(t + " sin efecto"); a.discard(); b.discard(); });
		}); }
		h.runAfterDelay(560, () -> { Potz.LOG.info("PRUEBA adornos:{}", out); l.getServer().getPlayerList().remove(p); h.assertTrue(bad.isEmpty(), String.join("; ", bad)); h.succeed(); });
	}

	/** Ninguna criatura persigue más rápido que un jugador andando (4,3 bloques/s, 5 volando) ni gira a tirones; las voladoras miran hacia donde atacan. */
	@GameTest(maxTicks = 1900, padding = 20)
	public void movimiento(GameTestHelper h) {
		ServerLevel l = h.getLevel(); Vec3 o = h.absoluteVec(new Vec3(4, 60, 4)); List<Spec> all = new ArrayList<>(Spec.ALL.values()); all.removeIf(s -> s.is("rooted") || s.is("mimic")); int lanes = 10; List<String> bad = new ArrayList<>(); StringBuilder out = new StringBuilder();
		for (int a = 0; a < lanes; a++) { BlockPos c = BlockPos.containing(o.add(a * 48, 0, 0)); for (int x = -5; x <= 5; x++) for (int z = -5; z <= 42; z++) { l.setChunkForced(c.getX() + x >> 4, c.getZ() + z >> 4, true); l.getChunk(c.offset(x, 0, z)); l.setBlock(c.offset(x, -1, z), Blocks.BEDROCK.defaultBlockState(), 2); } }
		PotzMob[] m = new PotzMob[lanes]; LivingEntity[] t = new LivingEntity[lanes]; double[][] w = new double[lanes][2]; int[][] off = new int[lanes][2]; List<List<Double>> v = new ArrayList<>(); for (int a = 0; a < lanes; a++) v.add(new ArrayList<>()); int rounds = (all.size() + lanes - 1) / lanes, len = 105;
		for (int k = 0; k < rounds * len; k++) { int round = k / len, q = k % len; h.runAfterDelay(20 + k, () -> { for (int a = 0; a < lanes && round * lanes + a < all.size(); a++) {
			Spec s = all.get(round * lanes + a); Vec3 c = o.add(a * 48, 0, 0);
			if (q == 0) { var x = net.minecraft.world.entity.EntityTypes.VILLAGER.create(l, EntitySpawnReason.COMMAND); x.snapTo(c.x, c.y, c.z + 26); x.setNoAi(true); x.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000); x.setHealth(1000); l.addFreshEntity(x); t[a] = x; m[a] = (PotzMob) Content.MOBS.get(s.id()).create(l, EntitySpawnReason.COMMAND); m[a].minion = true; m[a].snapTo(c.x, c.y, c.z, 0, 0); l.addFreshEntity(m[a]); w[a][0] = c.x; w[a][1] = c.z; off[a][0] = off[a][1] = 0; v.get(a).clear(); }
			else if (q < 100) { m[a].setTarget(t[a]); double d = Math.hypot(m[a].getX() - w[a][0], m[a].getZ() - w[a][1]); w[a][0] = m[a].getX(); w[a][1] = m[a].getZ(); if (q > 15 && m[a].cast() == 0 && m[a].distanceTo(t[a]) > 5 && d > .01) { v.get(a).add(d * 20); if (s.is("fly")) { off[a][1]++; if (Math.abs(net.minecraft.util.Mth.wrapDegrees(m[a].getYRot() - m[a].getYHeadRot())) > 50) off[a][0]++; } } }
			else if (q == 100) { var z = v.get(a); z.sort(null); double med = z.isEmpty() ? 0 : z.get(z.size() / 2), top = z.isEmpty() ? 0 : z.get(z.size() * 9 / 10); out.append(String.format("%n%-20s %s med=%.1f p90=%.1f n=%d", s.id(), s.is("fly") ? "vuela" : "anda ", med, top, z.size())); if (med > (s.is("fly") ? 5 : 4.3)) bad.add(String.format("%s %.1f b/s", s.id(), med)); if (off[a][0] * 5 > off[a][1]) bad.add(s.id() + " vuela de lado " + off[a][0] + "/" + off[a][1]); m[a].discard(); t[a].discard(); }
		} }); }
		h.runAfterDelay(30 + rounds * len, () -> { for (var k : l.getForceLoadedChunks().toLongArray()) l.setChunkForced(net.minecraft.world.level.ChunkPos.getX(k), net.minecraft.world.level.ChunkPos.getZ(k), false); Potz.LOG.info("PRUEBA movimiento: {} fallos {}{}", bad.size(), bad, out); h.assertTrue(bad.isEmpty(), "movimiento: " + bad.size()); h.succeed(); });
	}

	/** Las armas y sets matajefes valen lo que dicen contra un jefe final, frente a la mejor netherite. */
	@GameTest(maxTicks = 100, padding = 24)
	public void ventaja(GameTestHelper h) {
		ServerLevel l = h.getLevel(); Vec3 c = h.absoluteVec(new Vec3(2, 3, 2)); ServerPlayer p = player(h, c); StringBuilder out = new StringBuilder(); List<String> bad = new ArrayList<>(); var slots = new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}; String[] parts = {"helmet", "chestplate", "leggings", "boots"};
		var prot = l.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.PROTECTION); float[] base = {0, 0};
		h.runAfterDelay(5, () -> {
			for (String id : List.of("netherite", "reaper_moon", "posture_maul")) { p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(id.equals("netherite") ? Items.NETHERITE_SWORD : Content.item(id))); PotzMob b = spawn(l, "architect", c.add(4, 0, 0)); b.setNoAi(true); float was = b.getHealth(); b.hurtServer(l, l.damageSources().playerAttack(p), 30); float d = was - b.getHealth(); b.discard(); if (base[0] == 0) base[0] = d; out.append(String.format(" %s=%.2f(x%.2f)", id, d, d / base[0])); if (d < base[0] * (id.equals("netherite") ? 1 : id.equals("reaper_moon") ? 1.5 : 1.9)) bad.add(id); }
			PotzMob b = spawn(l, "architect", c.add(4, 0, 0)); b.setNoAi(true); p.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
			for (String set : List.of("netherite", "duelist", "hunter")) { for (int i = 0; i < 4; i++) { ItemStack a = new ItemStack(set.equals("netherite") ? List.of(Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS).get(i) : Content.item(set + "_" + parts[i])); a.enchant(prot, 4); p.setItemSlot(slots[i], a); }
				p.removeAllEffects(); p.setHealth(p.getMaxHealth()); p.damageCooldownTime = 0; float was = p.getHealth(); Fx.hurt(b, p, b.spec.dmg(), b.spec.ruin()); float d = was - p.getHealth(); if (base[1] == 0) base[1] = d; out.append(String.format(" %s: recibe %.2f (%.0f%%)", set, d, 100 * d / base[1])); if (!set.equals("netherite") && d > base[1] * .7) bad.add(set + " protege poco"); }
			b.discard(); Potz.LOG.info("PRUEBA ventaja:{} fallos {}", out, bad); l.getServer().getPlayerList().remove(p); h.assertTrue(bad.isEmpty(), "ventaja " + bad); h.succeed();
		});
	}

	/** Toda criatura y jefe suelta experiencia si la mata un jugador, a golpes o con una habilidad; los esbirros no. */
	@GameTest(maxTicks = 100, padding = 24)
	public void experiencia(GameTestHelper h) {
		ServerLevel l = h.getLevel(); Vec3 c = h.absoluteVec(new Vec3(2, 3, 2)); ServerPlayer p = player(h, c); List<String> bad = new ArrayList<>(); StringBuilder out = new StringBuilder(); var box = new net.minecraft.world.phys.AABB(c, c).inflate(24);
		h.runAfterDelay(5, () -> {
			for (String id : Content.MOBS.keySet()) for (boolean arte : new boolean[] {false, true}) {
				l.getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class, box).forEach(net.minecraft.world.entity.Entity::discard);
				PotzMob b = spawn(l, id, c.add(4, 0, 0)); b.setNoAi(true);
				for (int i = 0; i < 400 && b.isAlive(); i++) { b.damageCooldownTime = 0; if (arte) Fx.hurt(p, b, 4000, 0); else b.hurtServer(l, l.damageSources().playerAttack(p), 4000); }
				int xp = l.getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class, box).stream().mapToInt(net.minecraft.world.entity.ExperienceOrb::getValue).sum();
				if (b.isAlive()) bad.add(id + " vivo"); else if (xp <= 0) bad.add(id + (arte ? " arte" : " golpe"));
				if (!arte && (b.spec.boss() || out.length() < 200)) out.append(' ').append(id).append('=').append(xp); b.discard();
			}
			Potz.LOG.info("PRUEBA experiencia:{} fallos {}", out, bad); l.getServer().getPlayerList().remove(p); h.assertTrue(bad.isEmpty(), "experiencia " + bad.size()); h.succeed();
		});
	}
}
