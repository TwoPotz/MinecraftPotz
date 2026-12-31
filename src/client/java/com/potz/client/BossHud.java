package com.potz.client;

import com.potz.Potz;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.BossEvent;

/** Barra de los jefes y hordas del mod: marco propio, rastro del daño y marcas de fase al 66 % y 33 %. */
public final class BossHud {
	private static final int[] LIGHT = {0xFFFF8AD0, 0xFF6CC4FF, 0xFFFF6A5A, 0xFF86F07A, 0xFFFFE070, 0xFFC68CFF, 0xFFF6F2FF}, DARK = {0xFF9C2070, 0xFF1C5AA8, 0xFF90141C, 0xFF1E7A2C, 0xFFB07410, 0xFF5A1E9C, 0xFF8A86A0};
	private static final Map<UUID, Float> TRAIL = new HashMap<>();
	private static long seen, last;
	private static int bottom;

	/** Hasta dónde llegan las barras de jefe ahora mismo. */
	public static int bottom(long ms) { return ms - seen < 200 ? bottom : 0; }
	/** Falso si la barra no es del mod: la pinta vanilla. */
	public static boolean draw(GuiGraphicsExtractor g, int x, int y, BossEvent e) {
		long ms = Util.getMillis(); if (ms != seen || y + 9 > bottom) bottom = y + 9; seen = ms;
		if (!(e.getName().getContents() instanceof TranslatableContents c)) return false;
		boolean boss = c.getKey().startsWith("entity.potz."); if (!boss && !c.getKey().startsWith("horde.potz.") && !c.getKey().startsWith("potz.horde.")) return false;
		float p = Mth.clamp(e.getProgress(), 0, 1), dt = Math.min(100, ms - last) / 1000f, tr = TRAIL.getOrDefault(e.getId(), p); last = ms; if (TRAIL.size() > 32) TRAIL.clear();
		tr = tr < p ? p : Math.max(p, tr - dt * .22f); TRAIL.put(e.getId(), tr);
		int k = e.getColor().ordinal(), w = Math.round(182 * p), wt = Math.round(182 * tr);
		g.fill(x, y, x + 182, y + 5, 0xE0120C18);
		if (wt > w) g.fill(x + w, y, x + wt, y + 5, 0xC0FFF0D0);
		if (w > 0) { g.fillGradient(x, y, x + w, y + 5, LIGHT[k], DARK[k]); g.fill(x, y, x + w, y + 1, 0x50FFFFFF); if (w > 1) g.fill(x + w - 1, y, x + w, y + 5, 0xB0FFFFFF); }
		g.blitSprite(RenderPipelines.GUI_TEXTURED, Potz.id("plaque/boss"), x - 12, y - 4, 206, 13);
		// una marca se apaga cuando esa fase ya ha empezado
		if (boss) for (int i = 1; i < 3; i++) { int m = x + Math.round(182 * i / 3f); boolean on = p > i / 3f; g.fill(m - 1, y - 2, m + 2, y + 7, 0xFF17101C); g.fill(m, y - 1, m + 1, y + 6, on ? 0xFFFFE9A0 : 0xFF6A5060); }
		return true;
	}
	private BossHud() { }
}
