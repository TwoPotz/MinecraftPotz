package com.potz;

import static com.potz.Panel.gold;
import static com.potz.Panel.green;
import static com.potz.Panel.icon;
import static com.potz.Panel.red;
import static com.potz.Panel.t;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Todas las ventanas: campamento base (tecla K), equipo, talentos, encargos, forja, altar y tiendas. */
public final class Menus {
	private Menus() { }
	static Component name(ItemStack s) { int l = Gear.level(s); return l == 0 ? s.getHoverName() : Component.empty().append(s.getHoverName()).append(" +" + l); }

	public static void hub(ServerPlayer p) {
		Panel.open(p, t("potz.ui.hub"), 3, m -> {
			m.set(10, icon(Content.item("ring_slayer"), t("potz.ui.trinkets"), t("potz.ui.trinkets.hint")), (q, r) -> trinkets(q));
			m.set(12, icon(Items.ENCHANTED_BOOK, t("potz.ui.talents"), t("potz.ui.talents.free", Talents.earned(p) - Talents.spent(p))), (q, r) -> talents(q));
			int ready = 0; for (int i = 0; i < 3; i++) if (!Contracts.paid(p, i) && Contracts.progress(p, i) >= Contracts.today(p).get(i).n()) ready++;
			m.set(14, icon(Items.WRITABLE_BOOK, t("potz.ui.contracts"), t("potz.ui.contracts.ready", ready)), (q, r) -> contracts(q));
			m.set(16, icon(Content.item("tower_key"), t("potz.ui.tower"), t("potz.ui.tower.best", Quests.count(p, "tower:best"))));
			List<Component> l = new ArrayList<>(); Stats.all(p).entrySet().stream().sorted(java.util.Map.Entry.comparingByKey()).forEach(e -> l.add(Systems.line(e.getKey(), e.getValue()))); if (l.isEmpty()) l.add(t("potz.ui.stats.none")); m.set(4, icon(new ItemStack(Items.NETHER_STAR), t("potz.ui.stats"), l));
			m.set(22, icon(Content.item("ruin_forge"), t("potz.ui.forge"), t("potz.ui.forge.where")));
		});
	}

	// ---------------------------------------------------------------- joyas y reliquias
	private static final int[] PLACE = {10, 11, 13, 14, 16, 17};
	public static void trinkets(ServerPlayer p) {
		Panel.open(p, t("potz.ui.trinkets"), 3, m -> {
			List<ItemStack> l = Trinkets.worn(p);
			for (int i = 0; i < l.size(); i++) { int k = i; ItemStack s = l.get(i); String slot = Trinkets.SLOTS.get(i);
				if (s.isEmpty()) m.set(PLACE[i], icon(Items.STAINED_GLASS_PANE.gray(), t("potz.slot." + slot), t("potz.ui.empty")));
				else m.set(PLACE[i], icon(s, null, List.of(t("potz.ui.takeoff"))), (q, r) -> { ItemStack was = Trinkets.worn(q).get(k); if (was.isEmpty()) return; Trinkets.put(q, k, ItemStack.EMPTY); Gear.give(q, was.copy()); m.redraw(); }); }
			m.pick = (q, slot, s) -> { ItemStack old = Trinkets.wear(q, s.copyWithCount(1)); if (old == null) { Panel.deny(q); return; } s.shrink(1); if (!old.isEmpty()) Gear.give(q, old.copy()); m.redraw(); };
			m.set(22, icon(Items.BOOK, t("potz.ui.trinkets.how"), t("potz.ui.trinkets.how1"), t("potz.ui.trinkets.how2"))); m.set(18, icon(Items.ARROW, t("potz.ui.back")), (q, r) -> hub(q));
		});
	}

	// ---------------------------------------------------------------- talentos
	public static void talents(ServerPlayer p) {
		Panel.open(p, t("potz.ui.talents"), 5, m -> {
			int free = Talents.earned(p) - Talents.spent(p); m.set(4, icon(Items.EXPERIENCE_BOTTLE, t("potz.ui.talents.free", free), t("potz.ui.talents.how")));
			for (int b = 0; b < Systems.TALENTS.size(); b++) { Systems.Branch br = Systems.TALENTS.get(b); int row = 9 * (b + 1), used = Talents.spent(p, br); m.set(row, icon(BuiltInRegistries.ITEM.getValue(Identifier.parse(br.icon())), t("talent.potz." + br.id()), t("potz.ui.talents.used", used)));
				for (int i = 0; i < br.nodes().size(); i++) { Systems.Node n = br.nodes().get(i); int k = i, v = Talents.level(p, n), gate = Talents.gate(i); boolean open = used >= gate; List<Component> l = new ArrayList<>(); l.add(Systems.line(n.stat(), n.per() * Math.max(1, v)));
					if (v > 0 && v < Talents.LEVELS) l.add(t("potz.ui.next", Systems.line(n.stat(), n.per() * (v + 1)))); l.add(v >= Talents.LEVELS ? gold(t("potz.ui.max")) : !open ? red(t("potz.ui.talents.gate", gate)) : free > 0 ? green(t("potz.ui.talents.learn")) : red(t("potz.ui.talents.nopoints")));
					ItemStack s = icon(new ItemStack(!open ? Items.IRON_BARS : v >= Talents.LEVELS ? Items.GOLD_BLOCK : v > 0 ? Items.EMERALD_BLOCK : Items.COAL_BLOCK), Component.empty().append(t("talent.potz." + br.id() + "." + n.id())).append(" " + v + "/" + Talents.LEVELS), l); if (v > 1) s.setCount(v);
					m.set(row + 2 + i, s, (q, r) -> { if (Talents.learn(q, br, k)) m.redraw(); else Panel.deny(q); }); } }
			m.set(40, icon(Items.WATER_BUCKET, t("potz.ui.talents.reset"), t("potz.ui.talents.reset.cost")), (q, r) -> { if (Talents.spent(q) == 0 || !Gear.pay(q, java.util.Map.of(Content.item("hunter_mark"), 10))) { Panel.deny(q); return; } Talents.forget(q); m.redraw(); }); m.set(36, icon(Items.ARROW, t("potz.ui.back")), (q, r) -> hub(q));
		});
	}

	// ---------------------------------------------------------------- encargos
	public static void contracts(ServerPlayer p) {
		Panel.open(p, t("potz.ui.contracts"), 3, m -> {
			List<Contracts.Task> l = Contracts.today(p); for (int i = 0; i < 3; i++) { int k = i, n = Contracts.progress(p, i); Contracts.Task c = l.get(i); boolean paid = Contracts.paid(p, i), done = n >= c.n(); Item it = switch (c.kind()) { case "hunt" -> Content.item(c.key().substring(5) + "_spawn_egg"); case "boss" -> Content.item("altar_core"); case "horde" -> Content.item("horde_horn"); case "spawner" -> Items.SPAWNER; case "forge" -> Content.item("ruin_forge"); case "tower" -> Content.item("tower_key"); default -> Items.IRON_SWORD; };
				m.set(11 + 2 * i, icon(it, c.text(), Component.literal(n + " / " + c.n()), t("potz.ui.contracts.pay", c.marks()), paid ? gold(t("potz.ui.contracts.paid")) : done ? green(t("potz.ui.contracts.claim")) : t("potz.ui.contracts.going")), (q, r) -> { if (Contracts.claim(q, k)) m.redraw(); else Panel.deny(q); }); }
			m.set(22, icon(Items.CLOCK, t("potz.ui.contracts.reset"), t("potz.ui.contracts.bonus"))); m.set(18, icon(Items.ARROW, t("potz.ui.back")), (q, r) -> hub(q));
		});
	}

	// ---------------------------------------------------------------- forja
	/** Un objeto elegido: de dónde sale ahora mismo y cómo se devuelve tras mejorarlo. */
	private record Chosen(Supplier<ItemStack> get, java.util.function.Consumer<ItemStack> put) { }
	public static void forge(ServerPlayer p) {
		Chosen[] on = {null};
		Panel.open(p, t("potz.ui.forge"), 4, m -> {
			ItemStack s = on[0] == null ? ItemStack.EMPTY : on[0].get.get(); List<ItemStack> worn = Trinkets.worn(p);
			for (int i = 0; i < worn.size(); i++) { int k = i; if (!worn.get(i).isEmpty()) m.set(27 + i, icon(worn.get(i), null, List.of(t("potz.ui.forge.pick"))), (q, r) -> { on[0] = new Chosen(() -> Trinkets.worn(q).get(k), n -> Trinkets.put(q, k, n)); m.redraw(); }); }
			m.pick = (q, slot, x) -> { if (Gear.kind(x) == Gear.Kind.NONE) { Panel.deny(q); return; } Item it = x.getItem(); on[0] = new Chosen(() -> { ItemStack y = q.getInventory().getItem(slot); return y.is(it) ? y : ItemStack.EMPTY; }, n -> q.getInventory().setItem(slot, n)); m.redraw(); };
			if (s.isEmpty() || Gear.kind(s) == Gear.Kind.NONE) { m.set(13, icon(Items.ANVIL, t("potz.ui.forge.choose"), t("potz.ui.forge.choose1"), t("potz.ui.forge.choose2"))); return; }
			m.set(10, icon(s, null, List.of())); int lv = Gear.level(s); if (lv >= Gear.MAX) { m.set(13, icon(Items.NETHER_STAR, gold(t("potz.ui.max")))); return; }
			ItemStack next = s.copy(); Gear.set(next, lv + 1); m.set(16, icon(next, null, List.of(green(t("potz.ui.forge.preview", lv + 1))))); Gear.Cost c = Gear.cost(s); boolean ok = p.isCreative() || p.experienceLevel >= c.levels(); List<Component> l = new ArrayList<>();
			for (var e : c.items().entrySet()) { int have = Gear.have(p, e.getKey()); boolean y = p.isCreative() || have >= e.getValue(); ok &= y; Component line = Component.empty().append(e.getKey().getDefaultInstance().getHoverName()).append(" " + have + "/" + e.getValue()); l.add(y ? green(line) : red(line)); }
			Component xp = t("potz.ui.forge.levels", c.levels()); l.add(p.isCreative() || p.experienceLevel >= c.levels() ? green(xp) : red(xp)); l.add(t("potz.ui.forge.safe"));
			m.set(13, icon(new ItemStack(ok ? Items.LAVA_BUCKET : Items.BUCKET), t("potz.ui.forge.up", lv, lv + 1), l), (q, r) -> { ItemStack x = on[0].get.get().copy(); if (x.isEmpty() || !Gear.upgrade(q, x)) { Panel.deny(q); return; } on[0].put.accept(x); Pets.refresh(q); m.redraw(); });
		});
	}

	// ---------------------------------------------------------------- altar
	private static final String[] RANKS = {"normal", "heroic", "mythic"};
	static boolean unlocked(ServerPlayer p, String boss, int rank) { return rank == 0 || p.isCreative() || Quests.count(p, (rank == 1 ? "kill:" : "heroic:") + boss) > 0; }
	/** Antes de cruzar se elige la dificultad. Vale para reinos y para mitos. */
	static void altar(ServerPlayer p, ServerLevel l, BlockPos pos, int site) {
		String boss = Ruins.get(site).boss();
		Panel.open(p, t("entity.potz." + boss), 3, m -> {
			Item[] it = {Items.IRON_SWORD, Items.DIAMOND_SWORD, Items.NETHERITE_SWORD};
			for (int i = 0; i < 3; i++) { int k = i; boolean open = unlocked(p, boss, i); int won = Quests.count(p, (i == 0 ? "kill:" : i == 1 ? "heroic:" : "mythic:") + boss); List<Component> d = new ArrayList<>(List.of(t("potz.rank." + RANKS[i] + ".1"), t("potz.rank." + RANKS[i] + ".2"))); if (won > 0) d.add(gold(t("potz.rank.won", won))); d.add(open ? green(t("potz.rank.enter")) : red(t("potz.rank.locked." + i)));
				m.set(11 + 2 * i, icon(new ItemStack(open ? it[i] : Items.BARRIER), t("potz.rank." + RANKS[i]), d), (q, r) -> { var st = l.getBlockState(pos); if (!unlocked(q, boss, k) || !st.is(Content.ALTAR) || q.level() != l || q.distanceToSqr(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5) > 100) { Panel.deny(q); return; } q.closeContainer(); Realms.open(l, pos, st, q, k); }); }
			boolean hot = l.getBlockState(pos).is(Content.ALTAR) && l.getBlockState(pos).getValue(Altar.CHARGED); m.set(22, icon(Content.item("altar_core"), t(hot ? "potz.rank.hot" : "potz.rank.cold"), t("potz.rank.party")));
		});
	}

	// ---------------------------------------------------------------- tiendas del campamento
	private record Offer(int marks, String item, int n) { }
	private static final List<Offer> TRADER = List.of(new Offer(2, "vital_elixir", 2), new Offer(3, "altar_core", 1), new Offer(4, "horde_horn", 1), new Offer(6, "siege_banner", 1), new Offer(8, "tower_key", 1), new Offer(12, "ascension_core", 1), new Offer(3, "cursed_bone", 8), new Offer(4, "frost_shard", 8), new Offer(5, "storm_core", 8), new Offer(6, "infernal_ember", 8), new Offer(8, "void_fragment", 8), new Offer(2, "minecraft:golden_apple", 2), new Offer(10, "minecraft:enchanted_golden_apple", 1), new Offer(15, "minecraft:totem_of_undying", 1));
	private static final List<Offer> TAMER = List.of(new Offer(6, "pet_saddle", 1), new Offer(8, "pet_collar_fang", 1), new Offer(8, "pet_collar_heart", 1), new Offer(8, "pet_collar_swift", 1), new Offer(5, "pet_armor_bone", 1), new Offer(8, "pet_armor_frost", 1), new Offer(12, "pet_armor_storm", 1), new Offer(16, "pet_armor_infernal", 1), new Offer(22, "pet_armor_void", 1), new Offer(25, "whistle_dire_wolf", 1), new Offer(25, "whistle_plumed_raptor", 1));
	static void shop(ServerPlayer p, boolean tamer) {
		Panel.open(p, t(tamer ? "potz.ui.tamer" : "potz.ui.trader"), 4, m -> {
			Item mark = Content.item("hunter_mark"); int have = Gear.have(p, mark); m.set(4, icon(mark, t("potz.ui.shop.have", have), t("potz.ui.shop.earn"))); List<Offer> l = tamer ? TAMER : TRADER;
			for (int i = 0; i < l.size(); i++) { Offer o = l.get(i); ItemStack s = new ItemStack(o.item.contains(":") ? BuiltInRegistries.ITEM.getValue(Identifier.parse(o.item)) : Content.item(o.item), o.n); Component price = t("potz.ui.shop.price", o.marks);
				m.set(10 + i % 7 + i / 7 * 9, icon(s, null, List.of(have >= o.marks || p.isCreative() ? green(price) : red(price))), (q, r) -> { if (!Gear.pay(q, java.util.Map.of(mark, o.marks))) { Panel.deny(q); return; } Gear.give(q, s.copy()); m.redraw(); }); }
		});
	}
	/** La cronista: encargos, siguiente ruina y un trozo de la historia, que avanza con los jefes vencidos. */
	static void scribe(ServerPlayer p) {
		int won = 0; for (Ruins.Site s : Ruins.ALL) if (Quests.count(p, "kill:" + s.boss()) > 0) won++; int part = Math.min(7, won / 10), n = won;
		Panel.open(p, t("potz.ui.scribe"), 3, m -> {
			m.set(11, icon(Items.WRITABLE_BOOK, t("potz.ui.contracts"), t("potz.ui.contracts.hint")), (q, r) -> contracts(q));
			m.set(13, icon(Items.WRITTEN_BOOK, t("potz.ui.scribe.tale", part + 1), t("potz.ui.scribe.tale.hint", n)), (q, r) -> { q.closeContainer(); q.sendSystemMessage(Component.translatable("potz.tale." + part).withStyle(net.minecraft.ChatFormatting.ITALIC, net.minecraft.ChatFormatting.LIGHT_PURPLE)); Quests.atLeast(q, "tale:*", part + 1); });
			Ruins.Site next = Ruins.ruins().stream().filter(s -> Quests.count(p, "kill:" + s.boss()) == 0).min(java.util.Comparator.comparingInt(Ruins.Site::rank)).orElse(null);
			if (next != null) m.set(15, icon(Content.item("dungeon_compass"), t("potz.ui.scribe.next", t("dungeon.potz." + next.index())), t("entity.potz." + next.boss()), t("boss.potz." + next.boss() + ".tip"))); else m.set(15, icon(Content.item("origin_key"), t("potz.ui.scribe.end"), t("potz.ui.scribe.end.hint")));
		});
	}
}
