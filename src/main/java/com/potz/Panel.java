package com.potz;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;

/** Ventana de botones hecha con un cofre: el servidor decide todo y ningún objeto de la ventana se puede sacar. */
public final class Panel extends ChestMenu {
	/** Qué hace un botón. {@code right}: pulsado con el botón derecho. */
	public interface Click { void run(ServerPlayer p, boolean right); }
	/** Pulsar algo del inventario propio. */
	public interface Pick { void run(ServerPlayer p, int slot, ItemStack s); }

	private final SimpleContainer box; private final Click[] acts; private final Consumer<Panel> fill; final ServerPlayer who; Pick pick;

	private Panel(int id, Inventory inv, ServerPlayer who, int rows, SimpleContainer box, Consumer<Panel> fill) {
		super(switch (rows) { case 3 -> MenuType.GENERIC_9x3; case 4 -> MenuType.GENERIC_9x4; case 5 -> MenuType.GENERIC_9x5; default -> MenuType.GENERIC_9x6; }, id, inv, box, Math.clamp(rows, 3, 6)); this.box = box; this.acts = new Click[box.getContainerSize()]; this.fill = fill; this.who = who; this.redraw();
	}

	public static void open(ServerPlayer p, Component title, int rows, Consumer<Panel> fill) { p.openMenu(new SimpleMenuProvider((id, inv, who) -> new Panel(id, inv, p, rows, new SimpleContainer(rows * 9), fill), title)); }

	/** Vuelve a pintar la ventana con el estado actual. */
	public void redraw() { this.box.clearContent(); java.util.Arrays.fill(this.acts, null); this.pick = null; ItemStack bg = icon(Items.STAINED_GLASS_PANE.black(), Component.empty()); for (int i = 0; i < this.box.getContainerSize(); i++) this.box.setItem(i, bg); this.fill.accept(this); }
	public void set(int slot, ItemStack s, Click c) { this.box.setItem(slot, s); this.acts[slot] = c; }
	public void set(int slot, ItemStack s) { this.set(slot, s, null); }
	public ItemStack at(int slot) { return this.box.getItem(slot); }
	/** Pulsa un botón desde código; lo usan las pruebas. */
	public void press(int slot, boolean right) { if (this.acts[slot] != null) this.acts[slot].run(this.who, right); }

	@Override public void clicked(int slot, int button, ContainerInput how, Player p) {
		if (p != this.who || slot < 0 || how == ContainerInput.QUICK_CRAFT || how == ContainerInput.PICKUP_ALL) { this.sendAllDataToRemote(); return; }
		if (slot < this.box.getContainerSize()) { if (this.acts[slot] != null) { this.who.level().playSound(null, this.who.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), net.minecraft.sounds.SoundSource.PLAYERS, .35f, 1.2f); this.acts[slot].run(this.who, button == 1); } }
		else if (slot < this.slots.size() && this.pick != null && !this.slots.get(slot).getItem().isEmpty()) this.pick.run(this.who, this.slots.get(slot).getContainerSlot(), this.slots.get(slot).getItem());
		if (this.who.containerMenu == this) this.sendAllDataToRemote();
	}
	@Override public ItemStack quickMoveStack(Player p, int slot) { return ItemStack.EMPTY; }
	@Override public boolean stillValid(Player p) { return p.isAlive(); }

	// ---------------------------------------------------------------- iconos
	static MutableComponent t(String key, Object... a) { return Component.translatable(key, a); }
	private static Component plain(Component c, ChatFormatting f) { return Component.empty().append(c).withStyle(s -> s.withItalic(false).withColor(f)); }
	public static ItemStack icon(ItemStack base, Component name, List<Component> lore) {
		ItemStack s = base.copy(); if (name != null) s.set(DataComponents.CUSTOM_NAME, plain(name, ChatFormatting.WHITE)); if (!lore.isEmpty()) { java.util.ArrayList<Component> l = new java.util.ArrayList<>(); if (name == null) l.addAll(s.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines()); for (Component c : lore) l.add(plain(c, ChatFormatting.GRAY)); s.set(DataComponents.LORE, new ItemLore(l)); }
		if (name != null) s.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY); return s;
	}
	public static ItemStack icon(Item i, Component name, Component... lore) { return icon(new ItemStack(i), name, List.of(lore)); }
	static Component green(Component c) { return Component.empty().append(c).withStyle(ChatFormatting.GREEN); }
	static Component red(Component c) { return Component.empty().append(c).withStyle(ChatFormatting.RED); }
	static Component gold(Component c) { return Component.empty().append(c).withStyle(ChatFormatting.GOLD); }
	static void deny(ServerPlayer p) { p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_NO, net.minecraft.sounds.SoundSource.PLAYERS, .5f, 1); }
}
