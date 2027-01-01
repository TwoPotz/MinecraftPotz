package com.potz.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.potz.client.Motes;
import java.util.List;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Cada mota calculaba en cada tick su choque contra todos los bloques de alrededor: con las 3000 luciérnagas del Abad Polilla era la cuarta
 * parte del trabajo del hilo de dibujo. Si solo hay aire en su camino el resultado es siempre «no choca», y mirarlo cuesta mucho menos.
 */
@Mixin(Particle.class)
public class ParticleMixin {
	@WrapOperation(method = "move", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;collideBoundingBox(Lnet/minecraft/world/phys/shapes/CollisionContext;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Lnet/minecraft/world/level/Level;Ljava/util/List;)Lnet/minecraft/world/phys/Vec3;"))
	private Vec3 potz$air(CollisionContext how, Vec3 go, AABB box, Level level, List<?> others, Operation<Vec3> original) {
		return Motes.clear(level, box, go) ? go : original.call(how, go, box, level, others);
	}
}
