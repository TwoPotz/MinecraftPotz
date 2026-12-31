package com.potz;

import com.potz.test.PotzTests;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Niveles, joyas, talentos, encargos, mascotas, dificultades, Torre, asedio, Origen y revivir, en un servidor de verdad. */
public class SystemsTests {
	private static void is(GameTestHelper h, boolean ok, String what) { h.assertTrue(ok, what); }
	private static boolean near(double a, double b) { return Math.abs(a - b) < .06; }
	private static PotzMob spawn(ServerLevel l, String id, Vec3 at) { PotzMob m = (PotzMob) Content.MOBS.get(id).create(l, EntitySpawnReason.COMMAND); m.snapTo(at.x, at.y, at.z); l.addFreshEntity(m); return m; }
	private static void bye(ServerPlayer p) { p.level().getServer().getPlayerList().remove(p); }
	private static Vec3 floor(GameTestHelper h, int y, int r) { Vec3 c = h.absoluteVec(new Vec3(4, y, 4)); for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) h.getLevel().setBlock(BlockPos.containing(c).offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2); return c; }

	@GameTest(maxTicks = 60) public void niveles(GameTestHelper h) {
		Vec3 c = floor(h, 40, 6); ServerPlayer p = PotzTests.fake(h.getLevel(), c); ItemStack s = new ItemStack(Items.DIAMOND_SWORD); is(h, Gear.kind(s) == Gear.Kind.WEAPON && Gear.kind(new ItemStack(Items.DIAMOND_CHESTPLATE)) == Gear.Kind.ARMOR && Gear.kind(new ItemStack(Items.BOW)) == Gear.Kind.RANGED && Gear.kind(new ItemStack(Items.DIAMOND_PICKAXE)) == Gear.Kind.WEAPON && Gear.kind(new ItemStack(Items.STICK)) == Gear.Kind.NONE, "tipos");
		is(h, !Gear.upgrade(p, s) && Gear.level(s) == 0, "gratis no"); p.giveExperienceLevels(400); for (String i : List.of("cursed_bone", "frost_shard", "storm_core", "infernal_ember", "void_fragment", "hunter_mark", "ascension_core")) for (int k = 0; k < 3; k++) p.addItem(new ItemStack(Content.item(i), 64)); for (String t : Content.TIERS) p.addItem(new ItemStack(Content.item(t + "_ingot"), 64));
		p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD)); int cores = Gear.have(p, Content.item("ascension_core")), lv = p.experienceLevel; for (int i = 0; i < 10; i++) is(h, Gear.upgrade(p, s), "subida " + i); is(h, !Gear.upgrade(p, s) && Gear.level(s) == 10, "tope"); is(h, cores - Gear.have(p, Content.item("ascension_core")) == 6, "núcleos 1+2+3"); is(h, lv - p.experienceLevel == 120, "niveles de experiencia " + (lv - p.experienceLevel));
		Gear.set(s, 10); double d = 1; for (var e : s.get(DataComponents.ATTRIBUTE_MODIFIERS).modifiers()) if (e.attribute().is(Attributes.ATTACK_DAMAGE)) d += e.modifier().amount(); is(h, near(d, 7 * 1.6), "daño +10 " + d);
		ItemStack a = new ItemStack(Items.DIAMOND_CHESTPLATE); Gear.set(a, 10); ItemStack w = new ItemStack(Content.item("void_chestplate")); is(h, Gear.kind(w) == Gear.Kind.ARMOR, "armadura del mod"); p.setItemSlot(EquipmentSlot.MAINHAND, s); p.setItemSlot(EquipmentSlot.CHEST, a);
		h.runAfterDelay(5, () -> { p.doTick(); is(h, near(p.getAttributeValue(Attributes.ATTACK_DAMAGE), 11.2), "ataque " + p.getAttributeValue(Attributes.ATTACK_DAMAGE)); is(h, near(p.getAttributeValue(Attributes.ARMOR), 12), "armadura " + p.getAttributeValue(Attributes.ARMOR)); is(h, near(p.getMaxHealth(), 25), "vida " + p.getMaxHealth());
			ItemStack back = ItemStack.CODEC.parse(p.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), ItemStack.CODEC.encodeStart(p.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), s).getOrThrow()).getOrThrow(); is(h, Gear.level(back) == 10, "se guarda"); bye(p); h.succeed(); });
	}

	@GameTest(maxTicks = 80) public void joyas(GameTestHelper h) {
		Vec3 c = floor(h, 40, 6); ServerPlayer p = PotzTests.fake(h.getLevel(), c); List<String> bad = new ArrayList<>(); int jewels = 0, relics = 0;
		for (var i : Content.items()) if (i instanceof Trinkets.Jewel j) { if (j.data.slot().equals("relic")) { relics++; if (Ruins.byBoss(j.data.id().substring(6)) == null) bad.add(j.data.id()); } else jewels++; if (j.data.stats().isEmpty() && j.data.special().isEmpty()) bad.add("vacía " + j.data.id()); }
		is(h, jewels == 18 && relics == 71, "joyas " + jewels + " reliquias " + relics); is(h, bad.isEmpty(), bad.toString());
		ItemStack r = new ItemStack(Content.item("ring_slayer")); is(h, Trinkets.wear(p, r.copy()).isEmpty(), "anillo 1"); double one = Stats.all(p).values().stream().mapToDouble(x -> x).sum(); is(h, one > 0, "sin efecto"); is(h, !Trinkets.wear(p, r.copy()).isEmpty() && near(Stats.all(p).values().stream().mapToDouble(x -> x).sum(), one), "la misma no se repite"); Gear.set(r, 10); Trinkets.wear(p, r); is(h, near(Stats.all(p).values().stream().mapToDouble(x -> x).sum(), one * 2.2), "nivel de joya"); is(h, Trinkets.wear(p, new ItemStack(Content.item("ring_bone"))).isEmpty() && Stats.all(p).values().stream().mapToDouble(x -> x).sum() > one * 2.2, "dos anillos suman");
		is(h, Trinkets.wear(p, new ItemStack(Items.STICK)) == null, "un palo no"); Menus.hub(p); Menus.trinkets(p); is(h, p.containerMenu instanceof Panel, "ventana"); ((Panel) p.containerMenu).press(10, false); is(h, Trinkets.worn(p).get(0).isEmpty(), "se quita"); Menus.contracts(p); Menus.forge(p); Menus.shop(p, true); Menus.shop(p, false); Menus.scribe(p);
		is(h, !Talents.learn(p, Systems.TALENTS.getFirst(), 0), "sin puntos"); for (int i = 0; i < 5; i++) Quests.bossKilled(p, Spec.BOSSES.get(i), 60); is(h, Talents.earned(p) == 5, "puntos " + Talents.earned(p)); is(h, !Talents.learn(p, Systems.TALENTS.getFirst(), 1), "cerrado"); for (int i = 0; i < 3; i++) is(h, Talents.learn(p, Systems.TALENTS.getFirst(), 0), "aprende"); is(h, Talents.learn(p, Systems.TALENTS.getFirst(), 1), "se abre"); Menus.talents(p); Talents.forget(p); is(h, Talents.spent(p) == 0, "reinicio");
		h.runAfterDelay(30, () -> { var l = Contracts.today(p); is(h, l.size() == 3 && l.equals(Contracts.today(p)), "encargos"); is(h, !Contracts.claim(p, 0), "sin cumplir"); int m = Gear.have(p, Content.item("hunter_mark")); for (int i = 0; i < 3; i++) { Quests.bump(p, l.get(i).key(), l.get(i).n()); is(h, Contracts.claim(p, i), "cobro " + i + " " + l.get(i)); is(h, !Contracts.claim(p, i), "doble cobro"); } is(h, Gear.have(p, Content.item("hunter_mark")) >= m + l.stream().mapToInt(Contracts.Task::marks).sum(), "marcas"); is(h, Gear.have(p, Content.item("ascension_core")) >= 1, "núcleo por los tres"); bye(p); h.succeed(); });
	}

	@GameTest(maxTicks = 700, padding = 40) public void mascotas(GameTestHelper h) {
		ServerLevel l = h.getLevel(); Vec3 c = floor(h, 60, 24); ServerPlayer p = PotzTests.fake(l, c); int[] i = {0}; List<String> ids = new ArrayList<>(Pets.TYPES.keySet()); is(h, ids.size() == 8, "especies");
		for (String id : ids) h.runAfterDelay(5 + 60L * i[0]++, () -> {
			for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, 60, 30, 60), e -> !(e instanceof ServerPlayer))) e.discard(); p.setHealth(p.getMaxHealth()); p.teleportTo(c.x, c.y, c.z);
			ItemStack w = new ItemStack(Content.item("whistle_" + id)); p.setItemInHand(InteractionHand.MAIN_HAND, w); is(h, Pets.call(p, w), "llamar " + id); Companion k = Pets.out(p); is(h, k != null && k.owned(p), "fuera " + id); float hp = k.getMaxHealth(); Pets.equip(p, w);
			((Panel) p.containerMenu).pick.run(p, 0, new ItemStack(Content.item("pet_armor_void"))); ((Panel) p.containerMenu).pick.run(p, 0, new ItemStack(Content.item("pet_collar_fang"))); ((Panel) p.containerMenu).pick.run(p, 0, new ItemStack(Content.item("pet_saddle"))); is(h, !Pets.tack(w).get(Pets.ARMOR).isEmpty(), "barda " + id); is(h, k.getMaxHealth() > hp, "la barda da vida " + id);
			boolean mount = Pets.MOUNTS.contains(id); is(h, mount == !Pets.tack(w).get(Pets.SADDLE).isEmpty(), "silla " + id); float bare = k.getMaxHealth(); Gear.set(w, 5); Pets.refresh(p); is(h, k.getMaxHealth() > bare, "nivel " + id);
			PotzMob foe = spawn(l, "crypt_warden", c.add(4, 0, 0)); foe.setNoAi(true); float a = foe.getHealth(), b = k.getHealth(); k.doHurtTarget(l, foe); is(h, foe.getHealth() < a, "la mascota pega " + id); is(h, k.getTarget() != p && !k.canAttack(p), "no ataca a su dueño " + id); k.damageCooldownTime = 0; k.hurtServer(l, l.damageSources().mobAttack(foe), 5); is(h, k.getHealth() < b, "el jefe la hiere " + id); foe.discard();
			float mine = k.getHealth(); k.damageCooldownTime = 0; k.hurtServer(l, l.damageSources().playerAttack(p), 5); is(h, k.getHealth() == mine, "su dueño no la hiere " + id);
			if (mount) { is(h, p.startRiding(k) && p.getVehicle() == k, "montar " + id); h.runAfterDelay(20, p::stopRiding); }
			h.runAfterDelay(50, () -> { is(h, k.isAlive(), "sigue viva " + id); k.damageCooldownTime = 0; k.hurtServer(l, l.damageSources().fellOutOfWorld(), 9999); is(h, Pets.out(p) == null, "cae " + id); is(h, !Pets.call(p, w), "descansa " + id); });
		}); h.runAfterDelay(5 + 60L * ids.size(), () -> { bye(p); h.succeed(); });
	}

	@GameTest(maxTicks = 500, padding = 40) public void rangos(GameTestHelper h) {
		ServerLevel l = h.getLevel(); Vec3 c = floor(h, 60, 20); ServerPlayer p = PotzTests.fake(l, c.add(6, 0, 0)); p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000); p.setHealth(1000); is(h, Menus.unlocked(p, "crypt_warden", 0) && !Menus.unlocked(p, "crypt_warden", 1) && !Menus.unlocked(p, "crypt_warden", 2), "cerrados"); double[] got = new double[3], took = new double[3];
		for (int i = 0; i < 3; i++) { int k = i; h.runAfterDelay(10 + 125L * i, () -> { PotzBoss b = (PotzBoss) Content.MOBS.get("crypt_warden").create(l, EntitySpawnReason.COMMAND); b.rank(k); b.snapTo(c.x, c.y, c.z); b.setHome(c); l.addFreshEntity(b); b.setNoAi(true); float a = b.getHealth(); b.damageCooldownTime = 0; b.hurtServer(l, l.damageSources().playerAttack(p), 14); took[k] = a - b.getHealth(); p.setHealth(1000); p.damageCooldownTime = 0; b.doHurtTarget(l, p); got[k] = 1000 - p.getHealth();
			for (int n = 1; n < 12; n++) h.runAfterDelay(n * 10L, () -> { if (!b.isAlive()) return; b.setNoAi(false); b.setHealth(1); b.damageCooldownTime = 0; b.hurtServer(l, l.damageSources().playerAttack(p), 400); }); }); }
		h.runAfterDelay(400, () -> { Potz.LOG.info("PRUEBA rangos pega={} recibe={} kill={} heroic={} mythic={}", java.util.Arrays.toString(got), java.util.Arrays.toString(took), Quests.count(p, "kill:crypt_warden"), Quests.count(p, "heroic:crypt_warden"), Quests.count(p, "mythic:crypt_warden")); is(h, got[1] > got[0] * 1.2 && got[2] > got[1] * 1.15, "pega más"); is(h, took[1] < took[0] * .75 && took[2] < took[1] * .8, "aguanta más"); is(h, Quests.count(p, "kill:crypt_warden") == 3 && Quests.count(p, "mythic:crypt_warden") == 1 && Menus.unlocked(p, "crypt_warden", 2), "cuenta"); is(h, Gear.have(p, Content.item("relic_crypt_warden")) >= 1 && Gear.have(p, Content.item("trophy")) >= 1 && Gear.have(p, Content.item("ascension_core")) >= 3, "botín"); bye(p); h.succeed(); });
	}

	@GameTest(maxTicks = 1500, padding = 60) public void asedio(GameTestHelper h) {
		ServerLevel l = h.getLevel(); Vec3 c = floor(h, 60, 30); BlockPos b = BlockPos.containing(c); ServerPlayer p = PotzTests.fake(l, c.add(2, 0, 0)); p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1024); p.setHealth(1024); is(h, Siege.active() == 0, "nadie lo pidió"); for (int i = 0; i < 5; i++) { l.setBlock(b.offset(4, i, 4), Blocks.OAK_PLANKS.defaultBlockState(), 2); l.setBlock(b.offset(-4, i, 4), Blocks.GLASS.defaultBlockState(), 2); }
		l.setBlock(b, Content.block("siege_banner").defaultBlockState(), 3); is(h, Siege.active() == 0, "sin plantarlo un jugador no empieza"); Content.block("siege_banner").setPlacedBy(l, b, l.getBlockState(b), p, new ItemStack(Content.item("siege_banner"))); is(h, Siege.active() == 1, "plantado empieza"); int[] n = {0}, most = {0}, boss = {0};
		h.onEachTick(() -> { if (Siege.active() == 0) { if (n[0]++ == 0) h.runAfterDelay(5, () -> { Potz.LOG.info("PRUEBA asedio ganado={} máximo={} jefe={}", Quests.count(p, "siege:*"), most[0], boss[0]); is(h, Quests.count(p, "siege:*") == 1, "ganado"); is(h, most[0] >= 10 && boss[0] > 0, "oleadas y jefe"); for (int i = 0; i < 5; i++) is(h, l.getBlockState(b.offset(4, i, 4)).is(Blocks.OAK_PLANKS) && l.getBlockState(b.offset(-4, i, 4)).is(Blocks.GLASS), "la casa sigue en pie"); is(h, Gear.have(p, Content.item("ascension_core")) >= 1, "premio"); bye(p); h.succeed(); }); return; }
			Siege.hurry(); p.setHealth(1024); if (l.getGameTime() % 12 != 0) return; List<PotzMob> f = l.getEntitiesOfClass(PotzMob.class, AABB.ofSize(c, 120, 60, 120), LivingEntity::isAlive); most[0] = Math.max(most[0], f.size()); for (PotzMob m : f) { if (m instanceof PotzBoss) boss[0]++; m.setHealth(1); m.damageCooldownTime = 0; m.hurtServer(l, l.damageSources().playerAttack(p), 500); } });
	}

	@GameTest(maxTicks = 400, padding = 60) public void revivir(GameTestHelper h) {
		ServerLevel l = h.getLevel(); Vec3 c = floor(h, 60, 6); ServerPlayer a = PotzTests.fake(l, c), b = PotzTests.fake(l, c.add(1, 0, 0)); h.runAfterDelay(100, () -> {
			a.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TOTEM_OF_UNDYING)); a.damageCooldownTime = 0; a.hurtServer(l, l.damageSources().generic(), 9999); is(h, a.isAlive() && !Revive.down(a) && a.getMainHandItem().isEmpty(), "el tótem va primero");
			a.damageCooldownTime = 0; a.removeAllEffects(); a.hurtServer(l, l.damageSources().generic(), 9999); is(h, a.isAlive() && Revive.down(a), "derribado"); a.damageCooldownTime = 0; a.hurtServer(l, l.damageSources().generic(), 50); is(h, a.isAlive(), "no se remata"); b.setShiftKeyDown(true); h.runAfterDelay(4, a::doTick); h.runAfterDelay(5, () -> is(h, a.getPose() == net.minecraft.world.entity.Pose.SWIMMING, "tumbado " + a.getPose()));
			h.runAfterDelay(75, () -> { is(h, a.isAlive() && !Revive.down(a) && a.getHealth() > 5, "levantado"); is(h, Quests.count(b, "revive:*") == 1, "cuenta"); b.setShiftKeyDown(false); a.removeAllEffects(); a.damageCooldownTime = 0; a.hurtServer(l, l.damageSources().generic(), 9999); is(h, !a.isAlive(), "una vez por minuto"); bye(a); b.damageCooldownTime = 0; b.hurtServer(l, l.damageSources().generic(), 9999); is(h, !b.isAlive(), "solo no hay a quién esperar"); bye(b); h.succeed(); }); });
	}

	@GameTest(maxTicks = 200, padding = 40) public void mundo(GameTestHelper h) {
		ServerLevel l = h.getLevel(); var reg = l.registryAccess(); is(h, reg.lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.STRUCTURE, Potz.id("camp"))).isPresent(), "campamento"); Config k = Config.get(); is(h, k.boss_health == 1 && k.revive, "ajustes de fábrica"); is(h, Config.load() == null, "recarga");
		Vec3 c = floor(h, 60, 12); BlockPos b = BlockPos.containing(c); int i = 0; for (Ruins.Site s : Ruins.ALL) { BlockPos q = b.offset(i % 9 - 4, 0, i++ / 9 - 4); ItemStack t = Trophy.of(s.boss()); l.setBlock(q, Content.block("trophy").defaultBlockState(), 3); l.getBlockEntity(q).applyComponentsFromItemStack(t); is(h, ((Trophy.Entity) l.getBlockEntity(q)).boss.equals(s.boss()), "trofeo " + s.boss()); } ServerPlayer p = PotzTests.fake(l, c.add(0, 0, 9)); l.destroyBlock(b.offset(-4, 0, -4), true, p);
		for (Omen.Kind o : Omen.Kind.values()) Omen.begin(l.getServer(), o); Omen.begin(l.getServer(), Omen.Kind.STARS); h.runAfterDelay(60, () -> { is(h, Omen.now() == Omen.Kind.STARS || Omen.now() == Omen.Kind.NONE, "evento"); Omen.begin(l.getServer(), Omen.Kind.NONE);
			var drop = l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, AABB.ofSize(c, 40, 20, 40), e -> e.getItem().is(Content.item("trophy"))); is(h, drop.size() == 1 && Ruins.ALL.iterator().next().boss().equals(drop.getFirst().getItem().get(Trophy.BOSS)), "el trofeo recuerda a su jefe"); bye(p); h.succeed(); });
	}

	/** El daño llega con el impacto del gesto, y apartarse a tiempo lo evita. */
	@GameTest(maxTicks = 260, padding = 40) public void golpes(GameTestHelper h) {
		ServerLevel l = h.getLevel(); Vec3 c = floor(h, 60, 12); ServerPlayer p = PotzTests.fake(l, c); p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000); List<String> bad = new ArrayList<>(); String[] ids = {"pumpkin_imp", "crypt_warden", "obsidian_colossus", "gate_titan"}; StringBuilder out = new StringBuilder();
		for (int i = 0; i < ids.length; i++) { String id = ids[i]; h.runAfterDelay(100 + 38L * i, () -> { PotzMob m = spawn(l, id, c); m.setNoAi(true); p.teleportTo(c.x + m.getBbWidth() / 2 + .8, c.y, c.z); p.setHealth(1000); p.damageCooldownTime = 0; m.pause(9999); int beat = m.spec.beat(); out.append(id).append(" golpe=").append(beat); for (Powers.Power w : m.spec.powers()) out.append(' ').append(w.windup()).append('>').append(m.windup(w)); out.append(" | "); is(h, m.strike(p), "empieza " + id); if (p.getHealth() < 1000) bad.add(id + " daño sin aviso");
			for (int k = 1; k < beat; k++) m.customServerAiStep(l); if (p.getHealth() < 1000) bad.add(id + " daño antes"); m.customServerAiStep(l); if (p.getHealth() >= 1000) bad.add(id + " no llega"); m.tickCount += 200; p.setHealth(1000); p.damageCooldownTime = 0; if (!m.strike(p)) bad.add(id + " segundo"); p.teleportTo(c.x + 11, c.y, c.z); for (int k = 0; k <= beat; k++) m.customServerAiStep(l); if (p.getHealth() < 1000) bad.add(id + " alcanza de lejos"); m.discard(); }); }
		h.runAfterDelay(255, () -> { Potz.LOG.info("PRUEBA golpes {}", out); is(h, bad.isEmpty(), bad.toString()); bye(p); h.succeed(); });
	}
}
