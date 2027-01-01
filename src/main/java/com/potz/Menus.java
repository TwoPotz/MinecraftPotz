package com.potz;

import static com.potz.Desk.t;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Qué ofrece cada ventana: la forja, el altar y la gente del campamento. Las dibuja DeskScreen; el Refugio (tecla K) es {@link Hub}. */
public final class Menus {
	private Menus() { }
	private static final Component NONE = Component.empty();

	// ---------------------------------------------------------------- forja
	/** Todo lo mejorable que lleva encima: "i3" es la casilla 3 del inventario y "t0" la primera joya puesta. El coste y las cifras las calcula el cliente con las mismas cuentas de {@link Gear}. */
	public static void forge(ServerPlayer p) {
		Desk.open(p, Desk.FORGE, t("potz.ui.forge"), "", 0xFF8838, d -> {
			var v = p.getInventory(); List<ItemStack> worn = Trinkets.worn(p);
			for (int i = 0; i < v.getContainerSize(); i++) { int k = i; ItemStack s = v.getItem(i); if (Gear.kind(s) == Gear.Kind.NONE) continue; Item it = s.getItem(); d.add(gear("i" + i, s), q -> { ItemStack x = q.getInventory().getItem(k).copy(); if (!x.is(it) || !Gear.upgrade(q, x)) { Desk.deny(q); return; } q.getInventory().setItem(k, x); Pets.refresh(q); }); }
			for (int i = 0; i < worn.size(); i++) { int k = i; ItemStack s = worn.get(i); if (s.isEmpty()) continue; Item it = s.getItem(); d.add(gear("t" + i, s), q -> { ItemStack x = Trinkets.worn(q).get(k).copy(); if (!x.is(it) || !Gear.upgrade(q, x)) { Desk.deny(q); return; } Trinkets.put(q, k, x); }); }
		});
	}
	private static Desk.Entry gear(String key, ItemStack s) { return new Desk.Entry(key, s.copy(), s.getHoverName(), List.of(), NONE, 0, 0, true); }

	// ---------------------------------------------------------------- altar
	private static final String[] RANKS = {"normal", "heroic", "mythic"};
	static boolean unlocked(ServerPlayer p, String boss, int rank) { return rank == 0 || p.isCreative() || Quests.count(p, (rank == 1 ? "kill:" : "heroic:") + boss) > 0; }
	/** Antes de cruzar se elige la dificultad. Vale para reinos y para mitos. */
	static void altar(ServerPlayer p, ServerLevel l, BlockPos pos, int site) {
		Ruins.Site at = Ruins.get(site); String boss = at.boss();
		Desk.open(p, Desk.ALTAR, t("entity.potz." + boss), boss, at.color(), d -> {
			for (int i = 0; i < 3; i++) { int k = i, won = Quests.count(p, (i == 0 ? "kill:" : i == 1 ? "heroic:" : "mythic:") + boss); boolean open = unlocked(p, boss, i); List<Component> n = new ArrayList<>(List.of(t("potz.rank." + RANKS[i] + ".1"), t("potz.rank." + RANKS[i] + ".2"))); if (won > 0) n.add(t("potz.rank.won", won));
				d.add(new Desk.Entry("r" + i, new ItemStack(new Item[] {Items.IRON_SWORD, Items.DIAMOND_SWORD, Items.NETHERITE_SWORD}[i]), t("potz.rank." + RANKS[i]), n, t(open ? "potz.rank.enter" : "potz.rank.locked." + i), 0, Herald.stars(at, i), open), q -> { var st = l.getBlockState(pos); if (!unlocked(q, boss, k) || !st.is(Content.ALTAR) || q.level() != l || q.distanceToSqr(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5) > 100) { Desk.deny(q); return; } Desk.close(q); Realms.open(l, pos, st, q, k); }); }
			boolean hot = l.getBlockState(pos).is(Content.ALTAR) && l.getBlockState(pos).getValue(Altar.CHARGED); d.note = Component.empty().append(t(hot ? "potz.rank.hot" : "potz.rank.cold")).append(" · ").append(t("potz.rank.party"));
		});
	}

	// ---------------------------------------------------------------- tiendas del campamento
	private record Offer(int marks, String item, int n) { }
	private static final List<Offer> TRADER = List.of(new Offer(2, "vital_elixir", 2), new Offer(3, "altar_core", 1), new Offer(4, "horde_horn", 1), new Offer(6, "siege_banner", 1), new Offer(8, "tower_key", 1), new Offer(12, "ascension_core", 1), new Offer(3, "cursed_bone", 8), new Offer(4, "frost_shard", 8), new Offer(5, "storm_core", 8), new Offer(6, "infernal_ember", 8), new Offer(8, "void_fragment", 8), new Offer(2, "minecraft:golden_apple", 2), new Offer(10, "minecraft:enchanted_golden_apple", 1), new Offer(15, "minecraft:totem_of_undying", 1));
	private static final List<Offer> TAMER = List.of(new Offer(6, "pet_saddle", 1), new Offer(8, "pet_collar_fang", 1), new Offer(8, "pet_collar_heart", 1), new Offer(8, "pet_collar_swift", 1), new Offer(5, "pet_armor_bone", 1), new Offer(8, "pet_armor_frost", 1), new Offer(12, "pet_armor_storm", 1), new Offer(16, "pet_armor_infernal", 1), new Offer(22, "pet_armor_void", 1), new Offer(25, "whistle_dire_wolf", 1), new Offer(25, "whistle_plumed_raptor", 1));
	static void shop(ServerPlayer p, boolean tamer) {
		Desk.open(p, Desk.SHOP, t(tamer ? "potz.ui.tamer" : "potz.ui.trader"), tamer ? "town_tamer" : "town_trader", tamer ? 0x70D888 : 0x68A8F0, d -> {
			Item mark = Content.item("hunter_mark"); d.note = t("potz.ui.shop.earn"); int i = 0;
			for (Offer o : tamer ? TAMER : TRADER) { ItemStack s = new ItemStack(o.item.contains(":") ? BuiltInRegistries.ITEM.getValue(Identifier.parse(o.item)) : Content.item(o.item), o.n);
				d.add(new Desk.Entry("o" + i++, s, s.getHoverName(), List.of(t("potz.shop." + (o.item.contains(":") ? o.item.substring(10) : o.item.startsWith("pet_armor") ? "pet_armor" : o.item.startsWith("whistle") ? "whistle" : List.of(Content.RAW).contains(o.item) ? "raw" : o.item))), t("potz.shop.buy"), o.marks, 0, p.isCreative() || Gear.have(p, mark) >= o.marks), q -> { if (!Gear.pay(q, Map.of(mark, o.marks))) { Desk.deny(q); return; } Gear.give(q, s.copy()); q.level().playSound(null, q.blockPosition(), net.minecraft.sounds.SoundEvents.VILLAGER_TRADE, net.minecraft.sounds.SoundSource.PLAYERS, .6f, 1.1f); }); }
		});
	}
	/** La cronista: encargos, siguiente ruina y un trozo de la historia, que avanza con los jefes vencidos. */
	static void scribe(ServerPlayer p) {
		int won = 0; for (Ruins.Site s : Ruins.ALL) if (Quests.count(p, "kill:" + s.boss()) > 0) won++; int part = Math.min(7, won / 10), n = won;
		Desk.open(p, Desk.CARDS, t("potz.ui.scribe"), "town_scribe", 0xB890F0, d -> {
			d.add(new Desk.Entry("jobs", new ItemStack(Items.WRITABLE_BOOK), t("potz.ui.contracts"), List.of(t("potz.ui.contracts.hint")), t("potz.desk.see"), 0, 0, true), q -> { leave(q); Hub.show(q, Hub.CONTRACTS); });
			d.add(new Desk.Entry("tale", new ItemStack(Items.WRITTEN_BOOK), t("potz.ui.scribe.tale", part + 1), List.of(t("potz.ui.scribe.tale.hint", n), t("potz.tale." + part)), t("potz.desk.heard"), 0, 0, Quests.count(p, "tale:*") < part + 1), q -> Quests.atLeast(q, "tale:*", part + 1));
			Ruins.Site next = Ruins.ruins().stream().filter(s -> Quests.count(p, "kill:" + s.boss()) == 0).min(java.util.Comparator.comparingInt(Ruins.Site::rank)).orElse(null);
			if (next != null) d.add(new Desk.Entry("next", new ItemStack(Content.item("dungeon_compass")), t("dungeon.potz." + next.index()), List.of(t("entity.potz." + next.boss()), t("boss.potz." + next.boss() + ".tip")), t("potz.lodge.path"), 0, Herald.stars(next, 0), true), q -> { leave(q); Hub.show(q, Hub.PATH); });
			else d.add(new Desk.Entry("next", new ItemStack(Content.item("origin_key")), t("potz.ui.scribe.end"), List.of(t("potz.ui.scribe.end.hint")), NONE, 0, 0, false), null);
		});
	}
	/** El cliente cambia de pantalla por su cuenta al llegarle el Refugio. */
	private static void leave(ServerPlayer p) { Desk.press(p, "x"); }
}
