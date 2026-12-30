package com.potz;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Registro de objetos, bloque y criaturas. */
public final class Content {
	/** Armaduras de esencia, además de las cinco de lingote: {id, nivel}. */
	public static final Map<String, Integer> ESSENCES = new LinkedHashMap<>();
	public static final String[] TIERS = {"bone", "frost", "storm", "infernal", "void"};
	static final String[] RAW = {"cursed_bone", "frost_shard", "storm_core", "infernal_ember", "void_fragment"};
	static final Rarity[] RARITY = {Rarity.COMMON, Rarity.UNCOMMON, Rarity.RARE, Rarity.EPIC, Rarity.EPIC};
	private static final Map<String, Item> ITEMS = new LinkedHashMap<>();
	public static final Map<String, EntityType<? extends PotzMob>> MOBS = new LinkedHashMap<>();
	public static EntityType<Bolt> BOLT;
	public static Block ALTAR;
	static final ToolMaterial[] TOOLS = new ToolMaterial[5];
	static final ArmorMaterial[] ARMOR = new ArmorMaterial[5];

	private Content() { }

	public static Item item(String id) { return ITEMS.get(id); }
	public static Iterable<Item> items() { return ITEMS.values(); }
	private static TagKey<Item> itemTag(String n) { return TagKey.create(Registries.ITEM, Potz.id(n)); }

	private static Item add(String id, Function<Item.Properties, Item> make, Item.Properties p) {
		Item i = Registry.register(BuiltInRegistries.ITEM, Potz.id(id), make.apply(p.setId(ResourceKey.create(Registries.ITEM, Potz.id(id))))); ITEMS.put(id, i); return i;
	}
	private static ItemLore lore(Component... c) { return new ItemLore(List.of(c)); }
	private static Component gray(String key) { return Component.translatable(key).withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false)); }

	static void register() {
		ALTAR = Registry.register(BuiltInRegistries.BLOCK, Potz.id("dungeon_altar"), new Altar(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, Potz.id("dungeon_altar"))).strength(-1, 3600000).lightLevel(s -> s.getValue(Altar.CHARGED) ? 12 : 3).sound(SoundType.LODESTONE).noLootTable()));
		add("quest_book", QuestBook::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)); add("dungeon_compass", RuinCompass::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)); add("vital_elixir", Elixir::new, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)); add("altar_core", Item::new, new Item.Properties().stacksTo(16).rarity(Rarity.RARE).fireResistant());
		add("horde_horn", HordeHorn::new, new Item.Properties().stacksTo(16).rarity(Rarity.RARE));
		add("dungeon_altar", p -> new BlockItem(ALTAR, p), new Item.Properties().useBlockDescriptionPrefix().rarity(Rarity.EPIC));
		for (int i = 0; i < 5; i++) add(RAW[i], Item::new, i > 2 ? new Item.Properties().fireResistant() : new Item.Properties());
		for (int i = 0; i < 5; i++) add(TIERS[i] + "_ingot", Item::new, i > 2 ? new Item.Properties().trimMaterial(Trims.material(TIERS[i])).rarity(RARITY[i]).fireResistant() : new Item.Properties().trimMaterial(Trims.material(TIERS[i])).rarity(RARITY[i]));
		int[] uses = {900, 1500, 2100, 2700, 3600}, ench = {14, 16, 18, 20, 24}; float[] atk = {3, 4, 5, 6.5f, 8.5f};
		int[][] def = {{3, 6, 7, 3, 9}, {3, 6, 8, 3, 11}, {4, 7, 8, 4, 12}, {4, 7, 9, 4, 13}, {5, 8, 10, 5, 15}}; int[] dur = {24, 33, 38, 44, 55}; float[] tough = {1, 2.5f, 3.5f, 4.5f, 6}, kb = {0, 0, .05f, .12f, .18f};
		for (int i = 0; i < 5; i++) {
			TOOLS[i] = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, uses[i], 9, atk[i], ench[i], itemTag("repairs_" + TIERS[i])); int[] d = def[i];
			ARMOR[i] = new ArmorMaterial(dur[i], ArmorMaterials.makeDefense(d[0], d[1], d[2], d[3], d[4]), ench[i], SoundEvents.ARMOR_EQUIP_NETHERITE, tough[i], kb[i], itemTag("repairs_" + TIERS[i]), ResourceKey.create(EquipmentAssets.ROOT_ID, Potz.id(TIERS[i])));
			for (ArmorType t : new ArmorType[] {ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS}) { Item.Properties p = new Item.Properties().humanoidArmor(ARMOR[i], t).rarity(RARITY[i]).component(DataComponents.LORE, lore(gray("set.potz." + TIERS[i]))); add(TIERS[i] + "_" + t.getName(), Item::new, i > 2 ? p.fireResistant() : p); }
		}
		var arsenal = arsenal();
		for (var e : arsenal.getAsJsonArray("sets")) { String id = e.getAsJsonObject().get("id").getAsString(); int i = e.getAsJsonObject().get("tier").getAsInt(); ESSENCES.put(id, i); add(id + "_essence", Item::new, new Item.Properties().trimMaterial(Trims.material(id)).rarity(RARITY[i]).fireResistant()); int[] d = def[i];
			ArmorMaterial m = new ArmorMaterial(dur[i] + 4, ArmorMaterials.makeDefense(d[0], d[1], d[2], d[3], d[4]), ench[i] + 4, SoundEvents.ARMOR_EQUIP_NETHERITE, tough[i], kb[i], itemTag("repairs_" + id), ResourceKey.create(EquipmentAssets.ROOT_ID, Potz.id(id)));
			for (ArmorType t : new ArmorType[] {ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS}) { Item.Properties p = new Item.Properties().humanoidArmor(m, t).rarity(RARITY[i]).component(DataComponents.LORE, lore(gray("set.potz." + id))); if (t == ArmorType.HELMET) p.component(DataComponents.EQUIPPABLE, net.minecraft.world.item.equipment.Equippable.builder(net.minecraft.world.entity.EquipmentSlot.HEAD).setEquipSound(SoundEvents.ARMOR_EQUIP_NETHERITE).build()); // sin capa: se ve su modelo 3D
				 add(id + "_" + t.getName(), Item::new, i > 2 ? p.fireResistant() : p); }
		}
		// daño base (sin contar el material) y velocidad: el total supera al netherite solo desde el nivel 2
		weapon("bone_sword", 0, 3.5f, -2.4f, 5); weapon("weaver_dagger", 0, 1.5f, -1.4f, 5); weapon("reaver_scythe", 0, 5.5f, -2.9f, 7);
		weapon("frost_sword", 1, 3.5f, -2.4f, 7); weapon("frost_staff", 1, 1, -2.6f, 4); weapon("storm_spear", 2, 3, -2.5f, 7); weapon("storm_hammer", 2, 8, -3.2f, 9); weapon("pharaoh_staff", 2, 1.5f, -2.6f, 10);
		weapon("infernal_greatsword", 3, 7, -2.9f, 10); weapon("soul_scythe", 3, 5.5f, -2.8f, 9); weapon("ember_staff", 3, 2, -2.6f, 6); weapon("void_blade", 4, 4, -2.3f, 6); weapon("void_staff", 4, 2, -2.6f, 11); weapon("devourer_edge", 4, 9, -2.4f, 10);
		for (var e : arsenal.getAsJsonArray("arms")) { var o = e.getAsJsonObject(); weapon(o.get("id").getAsString(), o.get("tier").getAsInt(), o.get("dmg").getAsFloat(), o.get("speed").getAsFloat(), o.get("cooldown").getAsFloat()); }
		for (String t : Trims.ARMOR) add(t + "_armor_trim", p -> Trims.template(p, false), new Item.Properties().rarity(Rarity.RARE)); for (String t : Trims.WEAPON) add(t + "_weapon_trim", p -> Trims.template(p, true), new Item.Properties().rarity(Rarity.EPIC));
		for (Bolt.Kind k : Bolt.Kind.values()) add("bolt_" + k.name().toLowerCase(java.util.Locale.ROOT), Item::new, new Item.Properties());
		for (String b : Spec.BOSSES) add("sigil_" + b, Item::new, new Item.Properties().rarity(Rarity.EPIC).fireResistant().component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
		for (Spec s : Spec.ALL.values()) mob(s);
		ResourceKey<EntityType<?>> bolt = ResourceKey.create(Registries.ENTITY_TYPE, Potz.id("bolt"));
		BOLT = Registry.register(BuiltInRegistries.ENTITY_TYPE, bolt, EntityType.Builder.<Bolt>of(Bolt::new, MobCategory.MISC).sized(.5f, .5f).clientTrackingRange(6).updateInterval(2).build(bolt));
		List<Item> shown = new ArrayList<>(ITEMS.values()); shown.removeIf(i -> BuiltInRegistries.ITEM.getKey(i).getPath().startsWith("bolt_"));
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Potz.id("main"), FabricCreativeModeTab.builder().title(Component.translatable("itemGroup.potz")).icon(() -> new ItemStack(item("devourer_edge"))).displayItems((c, out) -> shown.forEach(out::accept)).build());
	}

	private static com.google.gson.JsonObject arsenal() {
		try (var in = new java.io.InputStreamReader(Content.class.getResourceAsStream("/potz/arsenal.json"), java.nio.charset.StandardCharsets.UTF_8)) { return com.google.gson.JsonParser.parseReader(in).getAsJsonObject(); } catch (Exception e) { throw new IllegalStateException("arsenal.json", e); }
	}

	private static void weapon(String id, int tier, float dmg, float speed, float cooldown) {
		Item.Properties p = new Item.Properties().sword(TOOLS[tier], dmg, speed).rarity(id.equals("devourer_edge") || id.equals("architect_quill") ? Rarity.EPIC : RARITY[tier]).component(DataComponents.LORE, lore(Component.translatable("potz.ability").append(Component.translatable("item.potz." + id + ".ability")).withStyle(s -> s.withColor(ChatFormatting.AQUA).withItalic(false))));
		add(id, q -> new PotzWeapon(q, id, tier, (int) (cooldown * 20)), tier > 2 ? p.fireResistant() : p);
	}

	@SuppressWarnings("unchecked")
	private static void mob(Spec s) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Potz.id(s.id()));
		EntityType.Builder<PotzMob> b = EntityType.Builder.<PotzMob>of(s.boss() ? (t, l) -> new PotzBoss((EntityType<? extends PotzBoss>) (EntityType<?>) t, l) : PotzMob::new, MobCategory.MONSTER).sized(s.w(), s.h()).eyeHeight(s.h() * .85f).notInPeaceful().clientTrackingRange(s.boss() ? 12 : 8);
		if (s.is("fire")) b.fireImmune();
		EntityType<PotzMob> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key, b.build(key)); MOBS.put(s.id(), type);
		FabricDefaultAttributeRegistry.register(type, PotzMob.attributes(s)); SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, PotzMob.heightmap(), PotzMob::canSpawn);
		add(s.id() + "_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(type));
	}
}
