package com.potz.client;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Atajo para el choque de las partículas: ver ParticleMixin. */
public final class Motes {
	private Motes() { }

	/** Solo aire en todo el recorrido. Se mira también un bloque por debajo: vallas y muros sobresalen de su casilla. */
	public static boolean clear(Level level, AABB box, Vec3 go) {
		int x0 = Mth.floor(box.minX + Math.min(0, go.x) - 1e-7), x1 = Mth.floor(box.maxX + Math.max(0, go.x) + 1e-7), y0 = Mth.floor(box.minY + Math.min(0, go.y) - 1e-7) - 1, y1 = Mth.floor(box.maxY + Math.max(0, go.y) + 1e-7), z0 = Mth.floor(box.minZ + Math.min(0, go.z) - 1e-7), z1 = Mth.floor(box.maxZ + Math.max(0, go.z) + 1e-7);
		var at = new BlockPos.MutableBlockPos(); if ((x1 - x0 + 1) * (y1 - y0 + 1) * (z1 - z0 + 1) > 24) return false;
		if (x0 >> 4 == x1 >> 4 && z0 >> 4 == z1 >> 4 && y0 >> 4 == y1 >> 4 && level.isInsideBuildHeight(y0) && level.getChunk(x0 >> 4, z0 >> 4).getSection(level.getSectionIndex(y0)).hasOnlyAir()) return true;
		for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) for (int y = y0; y <= y1; y++) if (!level.getBlockState(at.set(x, y, z)).isAir()) return false;
		return true;
	}
}
