package com.potz.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.potz.Potz;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import org.jspecify.annotations.Nullable;

/** Aspecto de los adornos en los modelos de objeto: qué relieve se ve y de qué color. */
final class TrimLook {
	/** El color sale del material con el que se forjó el adorno. */
	record Tint() implements ItemTintSource {
		static final MapCodec<Tint> CODEC = MapCodec.unit(new Tint());
		@Override public int calculate(ItemStack s, @Nullable ClientLevel l, @Nullable LivingEntity e) { ArmorTrim t = s.get(DataComponents.TRIM); var c = t == null ? null : t.material().value().description().getStyle().getColor(); return c == null ? -1 : 0xFF000000 | c.getValue(); }
		@Override public MapCodec<Tint> type() { return CODEC; }
	}

	record Pattern() implements SelectItemModelProperty<Identifier> {
		static final SelectItemModelProperty.Type<Pattern, Identifier> TYPE = SelectItemModelProperty.Type.create(MapCodec.unit(new Pattern()), Identifier.CODEC);
		@Override public @Nullable Identifier get(ItemStack s, @Nullable ClientLevel l, @Nullable LivingEntity e, int seed, ItemDisplayContext c) { ArmorTrim t = s.get(DataComponents.TRIM); return t == null ? null : t.pattern().unwrapKey().map(ResourceKey::identifier).orElse(null); }
		@Override public SelectItemModelProperty.Type<Pattern, Identifier> type() { return TYPE; }
		@Override public Codec<Identifier> valueCodec() { return Identifier.CODEC; }
	}

	static void register() { ItemTintSources.ID_MAPPER.put(Potz.id("trim"), Tint.CODEC); SelectItemModelProperties.ID_MAPPER.put(Potz.id("trim_pattern"), Pattern.TYPE); }
	private TrimLook() { }
}
