package com.potz.client;

import com.potz.Content;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Varias fichas de objeto a la vez, para mirarlas. */
public final class TipShow extends Screen {
	private final String[] ids; /** Una por columna, sin taparse. */ public TipShow(String... ids) { super(Component.empty()); this.ids = ids; }
	@Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float p) {
		g.fill(0, 0, this.width, this.height, 0xFF30343C); for (int i = 0; i < this.ids.length; i++) { ItemStack s = new ItemStack(Content.item(this.ids[i])); g.tooltip(this.font, lines(s), 2 + i * (this.width / this.ids.length), 20, DefaultTooltipPositioner.INSTANCE, null, true); }
	}
	private static List<net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent> lines(ItemStack s) { return Screen.getTooltipFromItem(net.minecraft.client.Minecraft.getInstance(), s).stream().map(c -> net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent.create(c.getVisualOrderText())).toList(); }
	/** Las fichas abiertas más largas: ninguna debe salirse de una pantalla de 240 de alto. */
	public static String tallest() {
		List<Component> l = new ArrayList<>(); String best = ""; int most = 0; var f = net.minecraft.client.Minecraft.getInstance().font; int wide = 0; var bad = new java.util.LinkedHashSet<String>(); for (var it : net.minecraft.core.registries.BuiltInRegistries.ITEM) { var key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(it); if (!key.getNamespace().equals("potz")) continue; l = Screen.getTooltipFromItem(net.minecraft.client.Minecraft.getInstance(), new ItemStack(it)); for (Component c : l) if (c.getString().matches(".*((potz|minecraft)\\.[a-z_]+|Format error|%%).*")) bad.add(c.getString()); for (Component c : l) wide = Math.max(wide, f.width(c)); if (l.size() > most) { most = l.size(); best = key.getPath(); } } return best + " " + most + " líneas, ancho " + wide + " claves sin texto " + bad;
	}
}
