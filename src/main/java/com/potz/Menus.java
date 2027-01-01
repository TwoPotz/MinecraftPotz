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

/** Ventanas de la forja, el altar y la gente del campamento. El Refugio (tecla K) tiene pantalla propia: {@link Hub}. */
public final class Menus {
	private Menus() { }
	static Component name(ItemStack s) { int l = Gear.level(s); return l == 0 ? s.getHoverName() : Component.empty().append(s.getHoverName()).append(" +" + l); }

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
			m.set(11, icon(Items.WRITABLE_BOOK, t("potz.ui.contracts"), t("potz.ui.contracts.hint")), (q, r) -> { q.closeContainer(); Hub.show(q, Hub.CONTRACTS); });
			m.set(13, icon(Items.WRITTEN_BOOK, t("potz.ui.scribe.tale", part + 1), t("potz.ui.scribe.tale.hint", n)), (q, r) -> { q.closeContainer(); q.sendSystemMessage(Component.translatable("potz.tale." + part).withStyle(net.minecraft.ChatFormatting.ITALIC, net.minecraft.ChatFormatting.LIGHT_PURPLE)); Quests.atLeast(q, "tale:*", part + 1); });
			Ruins.Site next = Ruins.ruins().stream().filter(s -> Quests.count(p, "kill:" + s.boss()) == 0).min(java.util.Comparator.comparingInt(Ruins.Site::rank)).orElse(null);
			if (next != null) m.set(15, icon(Content.item("dungeon_compass"), t("potz.ui.scribe.next", t("dungeon.potz." + next.index())), t("entity.potz." + next.boss()), t("boss.potz." + next.boss() + ".tip"))); else m.set(15, icon(Content.item("origin_key"), t("potz.ui.scribe.end"), t("potz.ui.scribe.end.hint")));
		});
	}
}
