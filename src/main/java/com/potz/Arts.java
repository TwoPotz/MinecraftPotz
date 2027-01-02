package com.potz;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import com.potz.Powers.Act;

/** Segunda biblioteca de habilidades: agarres, espejismos, miradas, tableros, tornados y demás mecánicas de la expansión. */
final class Arts {
	private Arts() { }

	private static Vec3 around(PotzMob m, Vec3 c, double r) { double a = m.getRandom().nextDouble() * 6.283, q = Math.sqrt(m.getRandom().nextDouble()) * r; return new Vec3(c.x + Math.cos(a) * q, c.y, c.z + Math.sin(a) * q); }
	private static java.util.function.Consumer<LivingEntity> on(PotzMob m, ServerLevel l, Act a) { return a == null ? null : t -> a.run(m, l, t); }

	/** Rompe armadura: durante 6 s la víctima pierde un tercio de armadura y dureza. */
	static final Act SUNDER = (m, l, t) -> { weaken(l, t, "sunder", .35, 120, Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS); Fx.sound(l, t.position(), SoundEvents.SHIELD_BREAK.value(), 1, .7f); };
	/** Baja atributos un rato. Si se renueva, el plazo que cuenta es el último. */
	@SafeVarargs static void weaken(ServerLevel l, LivingEntity t, String id, double k, int ticks, Holder<Attribute>... what) {
		for (var a : what) { var i = t.getAttribute(a); if (i == null) continue; var mod = new AttributeModifier(Potz.id(id), -k, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL); i.addOrUpdateTransientModifier(mod); Fx.later(l, ticks, () -> { if (i.getModifier(mod.id()) == mod) i.removeModifier(mod.id()); }); }
	}
	/** Arma muda: el objeto en mano queda en enfriamiento. */
	static Act disarm(int ticks) { return (m, l, t) -> { if (t instanceof ServerPlayer p && !p.getMainHandItem().isEmpty()) { p.getCooldowns().addCooldown(p.getMainHandItem(), ticks); p.getInventory().setSelectedSlot((p.getInventory().getSelectedSlot() + 1 + m.getRandom().nextInt(8)) % 9); p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket(p.getInventory().getSelectedSlot())); Fx.sound(l, t.position(), SoundEvents.ITEM_BREAK.value(), 1, .8f); } else Fx.effect(t, MobEffects.WEAKNESS, ticks, 1); }; }
	/** Borra los efectos buenos de la víctima y se cura por cada uno. */
	static final Act DISPEL = (m, l, t) -> { for (var e : List.copyOf(t.getActiveEffects())) if (e.getEffect().value().isBeneficial()) { t.removeEffect(e.getEffect()); m.heal(6); } Fx.burst(l, ParticleTypes.ENCHANT, t.getBoundingBox().getCenter(), 40, .6, .5); };
	/** El golpe crece con la vida que le falta a la víctima. */
	static final Act EXECUTE = (m, l, t) -> { float f = 1 - t.getHealth() / t.getMaxHealth(); if (f > .35f) Fx.hurt(m, t, 0, m.ruin(1.6 * f)); };
	static final Act HUNGER = (m, l, t) -> { if (t instanceof ServerPlayer p) p.causeFoodExhaustion(12); Fx.effect(t, MobEffects.HUNGER, 160, 2); };
	static final Act STONE = (m, l, t) -> { Fx.effect(t, MobEffects.SLOWNESS, 70, 5); Fx.effect(t, MobEffects.MINING_FATIGUE, 70, 2); weaken(l, t, "stone", 1, 70, Attributes.JUMP_STRENGTH); Fx.burst(l, new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()), t.getBoundingBox().getCenter(), 40, .4, .1); };

	/** Salto gigante sobre la posición marcada. */
	static Act leap(double r, int color, double k, Act hit) {
		return (m, l, t) -> { m.hold(Powers.SLAM, Fx.slow(26) + 6); Vec3 a = m.position(), b = Fx.ground(l, t.position().add(0, 1, 0)); Fx.zone(l, m, b, r, 26, color, m.dmg(k), m.ruin(k), on(m, l, hit)); m.setNoGravity(true); Vfx.shock(l, a, 2 + m.getBbWidth(), 1.2, color, Fx.light(color), 12); Vfx.aura(l, m, m.getBbWidth() * .7 + .3, m.getBbHeight(), color, Fx.light(color), 26); Fx.sound(l, a, SoundEvents.GOAT_LONG_JUMP, 1.5f, .6f);
			Fx.repeat(l, m, 25, 1, i -> { double u = (i + 1) / 25.0; Vec3 q = a.lerp(b, u).add(0, Math.sin(u * Math.PI) * (4 + a.distanceTo(b) * .25), 0); m.setDeltaMovement(q.subtract(m.position())); m.needsSync = true; m.resetFallDistance(); });
			Fx.later(l, 26, () -> { if (Fx.here(l, m)) { m.setNoGravity(m.spec.is("fly")); m.setDeltaMovement(Vec3.ZERO); Vfx.blast(l, m.position().add(0, .5, 0), Math.min(5, r * .5), color, Fx.light(color)); Fx.sound(l, m.position(), SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.6f, .7f); } }); };
	}
	/** Agarra a quien tenga al lado y lo lanza. */
	static Act grab(int hold, double power, double k) {
		return Powers.solo((m, l, t) -> { double reach = 3.2 + m.getBbWidth(); boolean[] held = {false}; Fx.sound(l, m.position(), SoundEvents.RAVAGER_ROAR, 1, 1.4f); Fx.repeat(l, m, 4, 3, i -> Fx.ring(l, Fx.dust(0xff4040, 1.4f), m.floor(), reach, i));
			Fx.later(l, 5, () -> { if (Fx.here(l, m) && Fx.here(l, t) && m.distanceTo(t) > reach - .5) { Vec3 f = Fx.flat(t.position().subtract(m.position())); m.setDeltaMovement(f.x * .9, .1, f.z * .9); m.needsSync = true; } });
			Fx.later(l, 12, () -> held[0] = Fx.here(l, m) && Fx.here(l, t) && t.distanceTo(m) < reach + .5 && Footing.seize(t, m));
			Fx.repeat(l, m, hold / 2, 2, i -> { if (i < 7 || !held[0] || !Fx.here(l, t) || t.distanceTo(m) > 9) return; Vec3 f = Fx.flat(Vec3.directionFromRotation(0, m.yBodyRot)), q = m.position().add(f.scale(1 + m.getBbWidth() / 2)).add(0, m.getBbHeight() * .55, 0); if (l.noCollision(t, t.getBoundingBox().move(q.subtract(t.position())))) t.teleportTo(q.x, q.y, q.z); t.setDeltaMovement(Vec3.ZERO); if (i % 5 == 4) Fx.hurt(m, t, 0, m.ruin(k * .4)); });
			Fx.later(l, hold, () -> { if (held[0] && Fx.here(l, m) && Fx.here(l, t) && t.distanceTo(m) < 9) { Vec3 f = Fx.flat(Vec3.directionFromRotation(0, m.yBodyRot)); Fx.launch(t, f.x * power, .75, f.z * power); Fx.hurt(m, t, m.dmg(k), m.ruin(k)); } }); });
	}
	/** Hilo atado a un nudo: alejarse de él hace daño y tira de vuelta. */
	static Act tether(double r, int ticks, int color, double k) {
		return (m, l, t) -> { Vec3 c = Fx.ground(l, t.position()); ParticleOptions d = Fx.dust(color, 1.3f); Fx.repeat(l, m, ticks / 5, 5, i -> { if (!Fx.here(l, t)) return; Fx.ring(l, d, c, r, 0); Vfx.chain(l, c.add(0, .2, 0), t.getBoundingBox().getCenter(), .16, color, Fx.light(color), 9); if (t.position().distanceTo(c) > r && t.position().distanceTo(c) < r + 24) { Fx.shove(t, c, -.9, .15); Fx.hurt(m, t, 0, m.ruin(k * .5)); Fx.sound(l, t.position(), SoundEvents.TRIPWIRE_ATTACH, 1, .6f); } }); };
	}
	/** Copias de un golpe que se desvanecen; el original cambia de sitio con una. Las copias no se copian. */
	static Act clones(String id, int n, int ticks) {
		return Powers.solo((m, l, t) -> { if (m.minion) return; List<PotzMob> cs = new ArrayList<>(); Fx.sound(l, m.position(), SoundEvents.ILLUSIONER_PREPARE_MIRROR, 1.4f, 1); for (int i = 0; i < n; i++) { double a = 6.283 * i / n + m.getRandom().nextDouble(); Vec3 q = Fx.ground(l, t.position().add(Math.cos(a) * 4, 1, Math.sin(a) * 4)); PotzMob s = Powers.spawn(l, m, id, q, t); if (s != null) { s.setHealth(1); cs.add(s); Vfx.hole(l, q.add(0, 1, 0), 1.1, 0xb070ff, 0xf0e0ff, 14); } }
			if (!cs.isEmpty()) { PotzMob s = cs.get(m.getRandom().nextInt(cs.size())); Vec3 a = m.position(), b = s.position(); if (l.noCollision(m, m.getBoundingBox().move(b.subtract(a)))) { m.teleportTo(b.x, b.y, b.z); s.teleportTo(a.x, a.y, a.z); } }
			Fx.later(l, ticks, () -> { for (PotzMob s : cs) if (s.isAlive()) { Fx.burst(l, ParticleTypes.POOF, s.getBoundingBox().getCenter(), 12, .4, .02); s.discard(); } }); });
	}
	/** Mirarlo a los ojos petrifica. Se evita apartando la vista. */
	static Act gaze(double r, int ticks, int color, double k) {
		return (m, l, t) -> { Fx.sound(l, m.position(), SoundEvents.ELDER_GUARDIAN_CURSE, 1.5f, .7f); for (LivingEntity e : Fx.foes(l, m, m.position(), r)) if (e instanceof ServerPlayer p) p.sendOverlayMessage(Component.translatable("potz.warn.gaze"));
			Vfx.sigil(l, m.muzzle().add(Fx.flat(t.position().subtract(m.position())).scale(.8 + m.getBbWidth() * .7)), t.getEyePosition().subtract(m.muzzle()), 1.6 + m.getBbWidth() * .6, Vfx.EYE, color, Fx.light(color), ticks, m); Powers.charge(l, m, color, 20);
			Fx.repeat(l, m, ticks / 5, 5, i -> { if (i < 4) return; for (LivingEntity e : Fx.foes(l, m, m.position(), r)) { Vec3 d = m.muzzle().subtract(e.getEyePosition()).normalize(); if (e.getLookAngle().dot(d) > .72 && e.hasLineOfSight(m)) { Vfx.beam(l, m.muzzle(), e.getEyePosition(), .12, color, Fx.light(color), 8); STONE.run(m, l, e); if (i % 3 == 0) Fx.hurt(m, e, 0, m.ruin(k * .6)); } } }); };
	}
	/** Cambia su sitio con el del objetivo; los dos lugares estallan. */
	static Act swap(double r, int color, double k) {
		return Powers.solo((m, l, t) -> { Vfx.sigil(l, m.floor(), new Vec3(0, 1, 0), 2, Vfx.ARCANE, color, Fx.light(color), 12, m); Vfx.sigil(l, t.position(), new Vec3(0, 1, 0), 2, Vfx.ARCANE, color, Fx.light(color), 12, t); Fx.repeat(l, m, 3, 3, i -> { if (Fx.here(l, t)) { Fx.ring(l, Fx.dust(color, 1.4f), m.floor(), 1.4 - i * .3, i); Fx.ring(l, Fx.dust(color, 1.4f), t.position(), 1.4 - i * .3, i); } }); Fx.later(l, 10, () -> { if (!Fx.here(l, m) || !Fx.here(l, t)) return; Vec3 a = m.floor(), b = t.position(); t.teleportTo(a.x, a.y, a.z); m.teleportTo(b.x, b.y, b.z); Fx.sound(l, a, SoundEvents.CHORUS_FRUIT_TELEPORT, 1.5f, .7f); Vfx.beam(l, a.add(0, 1, 0), b.add(0, 1, 0), .3, color, Fx.light(color), 11); Vfx.hole(l, b.add(0, 1, 0), 1.3, color, Fx.light(color), 12); Fx.zone(l, m, a, r, 16, color, m.dmg(k), m.ruin(k), null); }); });
	}
	/** Minas que esperan quietas hasta que alguien las pisa. */
	static Act mines(int n, double area, int color, double k, Act hit) {
		return (m, l, t) -> { for (int i = 0; i < n; i++) { Vec3 c = Fx.ground(l, around(m, t.position(), area).add(0, 1.5, 0)); boolean[] done = {false}; ParticleOptions d = Fx.dust(color, 1.2f);
			Fx.repeat(l, m, 40, 5, s -> { if (done[0]) return; if (s % 2 == 0) { Fx.ring(l, d, c, .8, s); } if (s > 3) for (LivingEntity e : Fx.foes(l, m, c, 1.5)) { done[0] = true; Fx.zone(l, m, c, 2.6, 3, color, m.dmg(k), m.ruin(k), on(m, l, hit)); Vfx.blast(l, c.add(0, .5, 0), 1.7, color, Fx.light(color)); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE.value(), .9f, 1.4f); break; } }); } };
	}
	/** Orbes que giran alrededor del lanzador. */
	static Act halo(int n, double r, int ticks, int color, double k) {
		return (m, l, t) -> { Set<LivingEntity> soft = new HashSet<>(); ParticleOptions d = Fx.dust(color, 2.2f); Fx.repeat(l, m, ticks / 2, 2, i -> { if (i % 8 == 0) soft.clear(); for (int a = 0; a < n; a++) { double q = i * .16 + 6.283 * a / n, rr = r * (.75 + .25 * Math.sin(i * .12)); Vec3 c = m.floor().add(Math.cos(q) * rr, 1, Math.sin(q) * rr); double q2 = q + .24; Vfx.meteor(l, c, m.floor().add(Math.cos(q2) * rr, 1, Math.sin(q2) * rr), .34, color, Fx.light(color), 4, 1); if (i > 7) for (LivingEntity e : Fx.foes(l, m, c, .9)) if (soft.add(e)) Fx.hurt(m, e, m.dmg(k), m.ruin(k)); } }); };
	}
	/** Remolino que persigue y lanza por los aires. */
	static Act tornado(int n, int ticks, double speed, int color, double k) {
		return (m, l, t) -> { for (int j = 0; j < n; j++) { Vec3[] c = {around(m, m.position(), 4)}; Fx.repeat(l, m, ticks / 2, 2, i -> { if (Fx.here(l, t)) c[0] = Fx.ground(l, c[0].add(Fx.flat(t.position().subtract(c[0])).scale(speed * 2)).add(0, 1.5, 0)); if (i % 4 == 0) Vfx.tornado(l, c[0], Fx.here(l, t) ? Fx.flat(t.position().subtract(c[0])).scale(Math.min(speed * 22, t.position().distanceTo(c[0]))) : Vec3.ZERO, 1.7, 5.5, color, Fx.light(color), 22); if (i > 7 && i % 5 == 0) for (LivingEntity e : Fx.foes(l, m, c[0].add(0, 1, 0), 2)) { Fx.launch(e, 0, .8, 0); Fx.hurt(m, e, m.dmg(k), m.ruin(k)); } }); } };
	}
	/** Disco que va y vuelve. */
	static Act disc(int n, double range, int color, double k, Act hit) {
		return (m, l, t) -> { Vec3 o = m.floor().add(0, 1, 0); Vec3 f = Fx.flat(t.position().subtract(o)); for (int j = 0; j < n; j++) { Vec3 d = f.yRot((float) ((j - (n - 1) / 2.0) * .45)); Set<LivingEntity> hitOnce = new HashSet<>(); for (int w = 0; w < 10; w += 4) Fx.later(l, w, () -> { if (Fx.here(l, m)) Fx.line(l, Fx.dust(color, .7f), o, o.add(d.scale(range)), .9); }); Fx.repeat(l, m, 50, 1, s -> { int i = s - 10; if (i < 0) return; if (i == 0) Fx.sound(l, o, SoundEvents.TRIDENT_THROW.value(), 1, .6f); if (i == 20) hitOnce.clear(); Vec3 c = (i < 20 ? o : m.floor().add(0, 1, 0)).add(d.scale(Math.sin(i / 40.0 * Math.PI) * range)); Fx.ring(l, Fx.dust(color, 1.4f), c.add(0, -.15, 0), .6, i); Fx.send(l, ParticleTypes.CRIT, c.x, c.y, c.z, 1, .1, .1, .1, 0); for (LivingEntity e : Fx.foes(l, m, c, 1)) if (hitOnce.add(e) && Fx.hurt(m, e, m.dmg(k), m.ruin(k)) && hit != null) hit.run(m, l, e); }); } };
	}
	/** Muros de luz que barren la arena dejando un único hueco. */
	static Act curtain(int rows, double len, int color, double k) {
		return (m, l, t) -> { Vec3 c = m.arena(), f = Fx.flat(t.position().subtract(c)), s = new Vec3(-f.z, 0, f.x); double fit = Math.IEEEremainder(Math.hypot(t.getX() - c.x, t.getZ() - c.z) + len - len / rows, 2 * len / rows); /* una fila pasa siempre por el objetivo */ for (int i = 0; i < rows; i++) { int n = i; Fx.later(l, i * 14, () -> { if (!Fx.here(l, m)) return; double hole = (m.getRandom().nextDouble() - .5) * len * 1.1; Vec3 q = c.add(f.scale(fit - len + 2 * len * (n + .5) / rows)).add(0, 1, 0); Fx.beam(l, m, q.add(s.scale(-len)), q.add(s.scale(hole - 2.6)), 1.4, 26, color, m.dmg(k), m.ruin(k), null); Fx.beam(l, m, q.add(s.scale(hole + 2.6)), q.add(s.scale(len)), 1.4, 26, color, m.dmg(k), m.ruin(k), null); }); } };
	}
	/** Tablero de ajedrez: primero explotan unas casillas y después las otras. */
	static Act grid(int half, double cell, int delay, int color, double k, int turns) {
		return (m, l, t) -> { Vec3 c = m.arena(); for (int turn = 0; turn < turns; turn++) { int par = (turn + m.getRandom().nextInt(2)) & 1, col = turn % 2 == 0 ? color : 0xffffff; Fx.later(l, turn * (delay + 6), () -> { if (!Fx.here(l, m)) return; ParticleOptions d = Fx.dust(col, 1.6f);
			for (int x = -half; x < half; x++) for (int z = -half; z < half; z++) if (((x + z) & 1) == par) Vfx.zone(l, c.add((x + .5) * cell, 0, (z + .5) * cell), cell * .5, col, delay, m);
			for (int s = 0; s < delay; s += 6) Fx.later(l, s, () -> { if (Fx.here(l, m)) for (int x = -half; x < half; x++) for (int z = -half; z < half; z++) if (((x + z) & 1) == par) for (int e = 0; e < 6; e++) { double u = m.getRandom().nextDouble() * cell, v = m.getRandom().nextDouble() * cell; Fx.send(l, d, c.x + x * cell + u, c.y + .15, c.z + z * cell + v, 1, 0, 0, 0, 0); } });
			Fx.later(l, delay, () -> { if (!Fx.here(l, m)) return; for (int x = -half; x < half; x++) for (int z = -half; z < half; z++) if (((x + z) & 1) == par) Vfx.shock(l, c.add((x + .5) * cell, 0, (z + .5) * cell), cell * .55, 2.4, col, Fx.light(col), 14); Vfx.shake(l, c, 1.6, 30); Fx.sound(l, c, SoundEvents.AMETHYST_BLOCK_RESONATE, 2.5f, .6f);
				for (LivingEntity e : Fx.foes(l, m, c, half * cell * 1.45)) { int x = (int) Math.floor((e.getX() - c.x) / cell), z = (int) Math.floor((e.getZ() - c.z) / cell); if (x >= -half && x < half && z >= -half && z < half && ((x + z) & 1) == par && Math.abs(e.getY() - c.y) < 4) Fx.hurt(m, e, m.dmg(k), m.ruin(k)); } }); }); } };
	}
	/** Ojo del desastre: solo hay aire dentro de un círculo que se mueve. */
	static Act eye(double r, int ticks, int color, double k) {
		return (m, l, t) -> { Vec3 o = m.arena(); double a0 = m.getRandom().nextDouble() * 6.283; ParticleOptions good = Fx.dust(0x60ff80, 1.8f), badDust = Fx.dust(color, 2.4f); Fx.sound(l, o, SoundEvents.BEACON_DEACTIVATE, 2, .6f);
			Fx.repeat(l, m, ticks / 5, 5, i -> { Vec3 c = o.add(Math.cos(a0 + i * .05) * 9, 0, Math.sin(a0 + i * .05) * 9); Fx.ring(l, good, c, r, i * .1); Fx.ring(l, good, c.add(0, 1.2, 0), r, -i * .1); for (int j = 0; j < 14; j++) Fx.burst(l, badDust, around(m, o, 22).add(0, 1, 0), 1, .3, 0); if (i > 6 && i % 4 == 0) for (LivingEntity e : Fx.foes(l, m, o, 30)) if (Math.hypot(e.getX() - c.x, e.getZ() - c.z) > r + .5) Fx.hurt(m, e, 0, m.ruin(k)); }); };
	}
	/** Rayo continuo que gira despacio hacia el objetivo. */
	static Act track(int ticks, double len, int color, double k) {
		return (m, l, t) -> { Vec3[] d = {Fx.flat(t.position().subtract(m.position())).yRot(.9f)}; ParticleOptions thin = Fx.dust(color, .7f); Fx.repeat(l, m, ticks / 2, 2, i -> { if (!Fx.here(l, t)) return; Vec3 o = m.floor().add(0, Math.min(1.2, m.getBbHeight() * .6), 0), w = Fx.flat(t.position().subtract(o)); double cross = d[0].x * w.z - d[0].z * w.x; d[0] = d[0].yRot((float) Math.clamp(-cross * .3, -.055, .055)); Vec3 e = o.add(d[0].scale(len)); if (i < 8) Fx.line(l, thin, o, e, 1.2); else Vfx.beam(l, o, e, .42, color, Fx.light(color), 5); if (i >= 8 && i % 4 == 0) { if (i % 12 == 8) Fx.sound(l, o, SoundEvents.GUARDIAN_ATTACK, 1, .6f); for (LivingEntity x : Fx.foes(l, m, o.add(d[0].scale(len / 2)), len / 2 + 1)) { Vec3 q = x.getBoundingBox().getCenter().subtract(o); double al = q.dot(d[0]); if (al > 0 && al < len && Math.hypot(q.x - d[0].x * al, q.z - d[0].z * al) < .9 + x.getBbWidth() / 2) Fx.hurt(m, x, m.dmg(k), m.ruin(k)); } } }); };
	}
	/** Se agiganta y golpea más fuerte durante un rato. */
	static Act grow(double s, int ticks) {
		return (m, l, t) -> { var id = Potz.id("grow"); var a = m.getAttribute(Attributes.SCALE); var b = m.getAttribute(Attributes.ATTACK_DAMAGE); if (a.hasModifier(id)) return; Fx.sound(l, m.position(), SoundEvents.RAVAGER_ROAR, 2, .5f); Vfx.shock(l, m.floor(), 6, 2.4, 0xff5030, 0xffe0b0, 16); Vfx.pillar(l, m.floor(), 1 + m.getBbWidth(), 9, 0xff5030, 0xffe0b0, 22); Vfx.aura(l, m, m.getBbWidth() * .9 + .4, m.getBbHeight() * (1 + s), 0xff5030, 0xffe0b0, ticks);
			a.addTransientModifier(new AttributeModifier(id, s, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); b.addTransientModifier(new AttributeModifier(id, .3, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); Fx.later(l, ticks, () -> { a.removeModifier(id); b.removeModifier(id); }); };
	}
	/** Grito: empuja, ciega y atraviesa la armadura. */
	static Act scream(double r, double k) {
		return (m, l, t) -> { Fx.sound(l, m.position(), SoundEvents.WARDEN_SONIC_CHARGE, 1.5f, 1.3f); Powers.charge(l, m, 0x30e0e0, 16); Vfx.zone(l, m.floor(), r, 0x30e0e0, 16, m); Fx.repeat(l, m, 5, 3, i -> Fx.ring(l, ParticleTypes.SCULK_CHARGE_POP, m.muzzle(), 2.4 - i * .45, i)); Fx.later(l, 16, () -> { if (!Fx.here(l, m)) return; Fx.sound(l, m.position(), SoundEvents.WARDEN_SONIC_BOOM, 2, .8f); Vfx.shock(l, m.floor(), r, 3.4, 0x30e0e0, 0xe0ffff, 16); Vfx.shock(l, m.floor(), r * .6, 5, 0x30e0e0, 0xe0ffff, 12); Vfx.shake(l, m.position(), 2.4, r + 8); Fx.burst(l, ParticleTypes.SONIC_BOOM, m.muzzle(), 1, 0, 0); for (LivingEntity e : Fx.foes(l, m, m.position(), r)) if (m.hasLineOfSight(e)) { Fx.hurt(m, e, 0, m.ruin(k)); Fx.shove(e, m.position(), 1.5, .45); Fx.effect(e, MobEffects.DARKNESS, 90, 0); Fx.effect(e, MobEffects.NAUSEA, 90, 0); } }); };
	}
	/** Charco que se queda en el suelo. */
	static Act pool(int n, double area, double r, int ticks, int color, double k, Act hit) {
		return (m, l, t) -> { for (int j = 0; j < n; j++) puddle(l, m, Fx.ground(l, (j == 0 ? t.position() : around(m, t.position(), area)).add(0, 1.5, 0)), r, ticks, color, k, hit); };
	}
	private static void puddle(ServerLevel l, PotzMob m, Vec3 c, double r, int ticks, int color, double k, Act hit) { ParticleOptions d = Fx.dust(color, 2f); Fx.repeat(l, m, ticks / 5, 5, i -> { Fx.ring(l, d, c, r, i * .2); for (int q = 0; q < 5; q++) Fx.burst(l, d, around(m, c, r).add(0, .2, 0), 1, .1, 0); if (i > 3 && i % 2 == 0) for (LivingEntity e : Fx.foes(l, m, c, r)) if (Math.abs(e.getY() - c.y) < 1.5) { Fx.hurt(m, e, 0, m.ruin(k)); if (hit != null) hit.run(m, l, e); } }); }
	/** Rastro ardiente (o venenoso) que va dejando al andar. */
	static Act wake(int drops, int gap, double r, int last, int color, double k, Act hit) { return (m, l, t) -> Fx.repeat(l, m, drops, gap, i -> puddle(l, m, m.floor(), r, last, color, k, hit)); }
	/** Castiga quedarse o volver: cada poco golpea donde el objetivo estaba hace un instante. */
	static Act haunt(int n, int gap, double r, int color, double k, Act hit) { return (m, l, t) -> Fx.repeat(l, m, n, gap, i -> { if (Fx.here(l, t)) Fx.zone(l, m, Fx.ground(l, t.position().add(0, 1, 0)), r, 18, color, m.dmg(k), m.ruin(k), on(m, l, hit)); }); }
	/** Jaula: un anillo que daña al cruzarlo y al final se cierra. */
	static Act cage(double r, int ticks, int color, double k) {
		return (m, l, t) -> { Vec3 c = Fx.ground(l, t.position()); ParticleOptions d = Fx.dust(color, 1.8f); Fx.sound(l, c, SoundEvents.IRON_DOOR_CLOSE, 1.5f, .5f); Fx.repeat(l, m, ticks / 4, 4, i -> { double q = r * (1 - .55 * i * 4 / ticks); for (int y = 0; y < 3; y++) Fx.ring(l, d, c.add(0, y * .9, 0), q, i * .05); for (LivingEntity e : Fx.foes(l, m, c, r + 1.5)) { double x = Math.hypot(e.getX() - c.x, e.getZ() - c.z); if (Math.abs(x - q) < .7) { Fx.hurt(m, e, 0, m.ruin(k * .6)); Fx.shove(e, c, -.6, .1); } } }); for (int i = 0; i < 6; i++) { double a = i * 1.0472; Vfx.chain(l, c.add(Math.cos(a) * r, 0, Math.sin(a) * r), c.add(Math.cos(a) * r * .5, 6, Math.sin(a) * r * .5), .22, color, Fx.light(color), ticks); } Fx.later(l, ticks, () -> { if (Fx.here(l, m)) Fx.zone(l, m, c, r * .5, 10, color, m.dmg(k), m.ruin(k), null); }); };
	}
	/** Canto: arrastra hacia el cantor a quien lo oiga y tenga a la vista. */
	static Act sing(double r, int ticks, int color) {
		return (m, l, t) -> { Vfx.sigil(l, m.floor(), new Vec3(0, 1, 0), 3 + m.getBbWidth(), Vfx.WAVE, color, Fx.light(color), ticks, m); Fx.repeat(l, m, ticks / 4, 4, i -> { if (i % 4 == 0) Vfx.shock(l, m.floor(), Math.min(14, r * .5), .8, color, Fx.light(color), 22); if (i % 3 == 0) Fx.sound(l, m.position(), SoundEvents.NOTE_BLOCK_HARP.value(), 2, (float) Math.pow(2, new int[] {0, 3, 7, 10, 12, 10, 7, 3}[i / 3 % 8] / 12.0 - .5)); Fx.burst(l, ParticleTypes.NOTE, m.muzzle(), 2, .6, 1); for (LivingEntity e : Fx.foes(l, m, m.position(), r)) if (e.distanceTo(m) > 2.5) { Fx.shove(e, m.position(), e.hasLineOfSight(m) ? -.26 : -.1, .01); if (i % 5 == 0) { Fx.effect(e, MobEffects.NAUSEA, 60, 0); Fx.line(l, Fx.dust(color, .8f), e.getEyePosition(), m.muzzle(), 1); } } }); };
	}
	/** Gancho: trae de golpe al primero que toque la línea. */
	static Act hook(double len, int color, double k, Act hit) {
		return (m, l, t) -> { Vec3 o = m.muzzle(), d = t.getBoundingBox().getCenter().subtract(o).normalize(); Vfx.warn(l, o, o.add(d.scale(len)), .18, color, 13, m); Fx.later(l, 13, () -> { if (!Fx.here(l, m)) return; Vfx.chain(l, o, o.add(d.scale(len)), .3, color, Fx.light(color), 16); Fx.sound(l, o, SoundEvents.TRIDENT_THROW.value(), 1.5f, .7f); for (LivingEntity e : Fx.foes(l, m, o.add(d.scale(len / 2)), len / 2 + 1)) { Vec3 q = e.getBoundingBox().getCenter().subtract(o); double a = q.dot(d); if (a > 0 && a < len && q.subtract(d.scale(a)).length() < 1 + e.getBbWidth() / 2 && Fx.hurt(m, e, m.dmg(k), m.ruin(k))) { double s = Math.min(2.4, e.distanceTo(m) * .19); Fx.shove(e, m.position(), -s, .35); if (hit != null) hit.run(m, l, e); break; } } }); };
	}
	/** Fila de pilares que brotan en abanico y levantan. */
	static Act pillars(int n, double area, int color, double k) { return (m, l, t) -> Fx.repeat(l, m, n, 4, i -> { if (!Fx.here(l, t)) return; Vec3 c = Fx.ground(l, (i % 4 == 0 ? t.position() : around(m, m.arena(), area)).add(0, 1.5, 0)); Fx.zone(l, m, c, 1.8, 22, color, m.dmg(k), m.ruin(k), e -> Fx.launch(e, 0, 1.05, 0)); Fx.later(l, 22, () -> { if (Fx.here(l, m)) { Vfx.pillar(l, c, 1.2, 7, color, Fx.light(color), 17); Vfx.spikes(l, c, Vec3.ZERO, 1.4, 1.8, 6, color, Fx.light(color), 22); } }); }); }
	/** Tres pisadas que cruzan la arena en línea. */
	static Act stampede(int n, double power, double k, Act hit) { Act d = Powers.dash(power, 10, k, hit); return (m, l, t) -> Fx.repeat(l, m, n, 26, i -> { if (Fx.here(l, t)) d.run(m, l, t); }); }
	/** Bombardeo aéreo: sobrevuela dejando zonas en fila. */
	static Act strafe(int n, double r, int color, double k, Act hit) { return (m, l, t) -> { Vec3 f = Fx.flat(t.position().subtract(m.position())), o = t.position().subtract(f.scale(n * r * .8)); for (int i = 0; i < n; i++) { Vec3 c = Fx.ground(l, o.add(f.scale(i * r * 1.6)).add(0, 3, 0)); Fx.later(l, i * 3, () -> { if (Fx.here(l, m)) { Vfx.meteor(l, m.muzzle(), c, .3 + r * .16, color, Fx.light(color), 16, 1); Fx.zone(l, m, c, r, 16, color, m.dmg(k), m.ruin(k), on(m, l, hit)); } }); } }; }
	/** Bola enorme y lenta que cae: mucho aviso, daño brutal. */
	static Act colossus(double r, int delay, int color, double k, Act hit) { return (m, l, t) -> { Vec3 c = Fx.ground(l, t.position().add(0, 1, 0)); Fx.zone(l, m, c, r, delay, color, m.dmg(k), m.ruin(k), on(m, l, hit)); Vfx.meteor(l, c.add(6, 30, 6), c.add(0, r * .3, 0), r * .42, color, Fx.light(color), delay, 2); Fx.later(l, delay, () -> { if (Fx.here(l, m)) { Vfx.blast(l, c.add(0, 1, 0), r * .75, color, Fx.light(color)); Vfx.pillar(l, c, r * .35, 24, color, 0xffffff, 24); Vfx.shake(l, c, 3.6, r + 22); Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE.value(), 3, .5f); } }); }; }
	/** Pregunta con tres respuestas de color. Solo la correcta salva. */
	static Act riddle(double k) {
		return Powers.solo((m, l, t) -> { Vec3 c = m.arena(); int q = m.getRandom().nextInt(8), ok = m.getRandom().nextInt(3); int[] col = {0xff4040, 0x40ff60, 0x4080ff}; double a0 = m.getRandom().nextDouble() * 6.283; Vec3[] s = new Vec3[3]; for (int i = 0; i < 3; i++) s[i] = Fx.ground(l, c.add(Math.cos(a0 + i * 2.094) * 8, 1, Math.sin(a0 + i * 2.094) * 8)); Fx.sound(l, c, SoundEvents.BELL_BLOCK, 3, .5f); for (int i = 0; i < 3; i++) { Vfx.dome(l, s[i], 2.8, col[i], 0xffffff, 200, null); Vfx.pillar(l, s[i], .3, 12, col[i], 0xffffff, 200); }
			for (ServerPlayer p : l.getPlayers(p -> p.position().distanceTo(c) < 50)) { p.sendSystemMessage(Component.translatable("potz.riddle." + q).withStyle(net.minecraft.ChatFormatting.GOLD)); for (int i = 0; i < 3; i++) { int n = (i - ok + 3) % 3, v = col[i]; p.sendSystemMessage(Component.literal("  ⬤ ").append(Component.translatable("potz.riddle." + q + "." + n)).withStyle(z -> z.withColor(v))); } Realms.title(p, Component.translatable("potz.riddle.title"), Component.translatable("potz.riddle." + q), 5, 90, 10); }
			for (int i = 0; i < 180; i += 6) { int n = i; Fx.later(l, i, () -> { if (Fx.here(l, m)) for (int j = 0; j < 3; j++) { Fx.ring(l, Fx.dust(col[j], 2), s[j], 2.8, n * .02); Fx.burst(l, Fx.dust(col[j], 3), s[j].add(0, 3, 0), 4, .4, 0); } }); }
			Fx.later(l, 180, () -> { if (!Fx.here(l, m)) return; Fx.sound(l, c, SoundEvents.GENERIC_EXPLODE.value(), 3, .6f); for (LivingEntity e : Fx.foes(l, m, c, 34)) if (Math.hypot(e.getX() - s[ok].x, e.getZ() - s[ok].z) > 3.2) Fx.hurt(m, e, m.dmg(k), m.ruin(k)); else { Fx.burst(l, ParticleTypes.HAPPY_VILLAGER, e.position().add(0, 1, 0), 20, .5, 0); e.heal(6); m.hurtServer(l, Fx.ruin(l, e), 30); } }); });
	}
	/** Rebobina: vuelve a donde estaba hace tres segundos con la vida de entonces. */
	static final Act REWIND = (m, l, t) -> { Vec3 a = m.position(); float hp = m.getHealth(); Vfx.sigil(l, a, 2.4 + m.getBbWidth() * .4, Vfx.CLOCK, 0xffe090, 0xffffff, 66); Fx.later(l, 60, () -> { if (!Fx.here(l, m)) return; Vfx.beam(l, m.getBoundingBox().getCenter(), a.add(0, 1, 0), .3, 0xffe090, 0xffffff, 12); Vfx.shock(l, a, 4, 1.6, 0xffe090, 0xffffff, 14); m.teleportTo(a.x, a.y, a.z); if (m.getHealth() < hp) m.heal(Math.min(m.getMaxHealth() * .04f, hp - m.getHealth())); Fx.sound(l, a, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), 1.5f, 1.5f); }); };
	/** Coro: el lanzador y sus iguales cercanos repiten el mismo gesto, uno tras otro. */
	static Act chorus(double r, int gap, Powers.Power w) {
		return (m, l, t) -> { Fx.sound(l, m.position(), SoundEvents.RAID_HORN.value(), .8f, 1.7f); w.act().run(m, l, t); int i = 0; for (PotzMob a : Powers.allies(m, r)) if (a != m && a.spec == m.spec && a.idle() && i < 5) { Fx.burst(l, ParticleTypes.ANGRY_VILLAGER, a.muzzle().add(0, .5, 0), 1, 0, 0); Fx.later(l, ++i * gap, () -> { if (Fx.here(l, a) && Fx.here(l, t) && a.idle()) a.use(l, w, t); }); } };
	}
	/** Parada: en guardia de frente; si lo golpean, contesta. Se evita esperando o rodeándolo. */
	static Act riposte(int ticks, int color, Act answer) {
		return (m, l, t) -> { m.guard = ticks; m.parried = false; Vfx.aura(l, m, m.getBbWidth() * .7 + .3, m.getBbHeight(), color, Fx.light(color), ticks); boolean[] done = {false}; Fx.sound(l, m.position(), SoundEvents.TRIDENT_RETURN, 1.2f, .6f); Fx.repeat(l, m, ticks / 2, 2, i -> { if (done[0]) return; if (i % 3 == 0) Fx.ring(l, Fx.dust(color, 1.2f), m.floor(), 1 + m.getBbWidth() / 2, i * .3); if (!m.parried) return; done[0] = true; m.guard = 0; m.parried = false; Fx.sound(l, m.position(), SoundEvents.ANVIL_LAND, 1, 1.6f); Fx.burst(l, ParticleTypes.ENCHANTED_HIT, m.muzzle(), 20, .5, .2); if (Fx.here(l, t)) answer.run(m, l, t); }); };
	}
	/** Se rehace: si en ese tiempo no pierde {@code need} de su vida, sana {@code gain}; si la pierde, queda aturdido. */
	static Act bloom(int ticks, double need, double gain, int color) {
		return Powers.solo((m, l, t) -> { float hp = m.getHealth(), max = m.getMaxHealth(); boolean[] broken = {false}; Fx.sound(l, m.position(), SoundEvents.BEACON_ACTIVATE, 2, .7f); Vfx.sigil(l, m.floor(), new Vec3(0, 1, 0), 3 + m.getBbWidth(), Vfx.BLOOM, color, Fx.light(color), ticks, m);
			Fx.repeat(l, m, ticks / 4 + 1, 4, i -> { if (broken[0]) return; if (hp - m.getHealth() >= max * need) { broken[0] = true; m.stun(24); Fx.sound(l, m.position(), SoundEvents.GLASS_BREAK, 2, .6f); Fx.burst(l, ParticleTypes.CRIT, m.getBoundingBox().getCenter(), 50, 1, .3); return; }
				double f = i * 4.0 / ticks; Fx.ring(l, Fx.dust(color, 1.8f), m.floor().add(0, f * m.getBbHeight(), 0), 1.2 + m.getBbWidth(), i * .2); Fx.ring(l, ParticleTypes.HAPPY_VILLAGER, m.floor(), 4 * (1 - f) + 1, i); if (i == ticks / 4) { m.heal((float) (max * gain)); Fx.burst(l, ParticleTypes.HEART, m.getBoundingBox().getCenter(), 14, 1, 0); Fx.sound(l, m.position(), SoundEvents.BEACON_POWER_SELECT, 2, .8f); } }); });
	}
	/** Salta a la espalda y chupa hasta que se le golpee. */
	static Act latch(int ticks, int color, double k) {
		return (m, l, t) -> { boolean[] on = {false}; Fx.sound(l, m.position(), SoundEvents.SPIDER_AMBIENT, 1, 1.6f); Vfx.warn(l, m.getBoundingBox().getCenter(), t.getBoundingBox().getCenter(), .14, color, 10, m);
			Fx.repeat(l, m, ticks, 1, i -> { if (i < 10) return; if (i == 10) on[0] = Fx.here(l, t) && m.distanceTo(t) < 5; if (!on[0]) return; if (m.hurtTime > 0 || !Fx.here(l, t)) { on[0] = false; if (Fx.here(l, t)) Fx.shove(m, t.position(), .7, .35); return; }
				Vec3 b = t.position().subtract(Fx.flat(t.getLookAngle()).scale(.35 + (t.getBbWidth() + m.getBbWidth()) / 2)).add(0, t.getBbHeight() * .45, 0); if (l.noCollision(m, m.getBoundingBox().move(b.subtract(m.position())))) m.teleportTo(b.x, b.y, b.z); m.setDeltaMovement(Vec3.ZERO); if (i % 12 == 0) { Fx.burst(l, Fx.dust(color, 1.2f), m.getBoundingBox().getCenter(), 8, .3, 0); if (Fx.hurt(m, t, 0, m.ruin(k))) m.heal((float) m.ruin(k)); } }); };
	}
	/** Corona: brotan zonas alrededor y luego el centro. Quedarse quieto salva del primer golpe y mata en el segundo. */
	static Act crown(int n, double r, double size, int color, double k, Act hit) {
		return (m, l, t) -> { Vec3 c = Fx.ground(l, t.position().add(0, 1, 0)); for (int i = 0; i < n; i++) { double a = 6.283 * i / n; Fx.zone(l, m, Fx.ground(l, c.add(Math.cos(a) * r, 1.5, Math.sin(a) * r)), size, 18, color, m.dmg(k), m.ruin(k), on(m, l, hit)); } Fx.sound(l, c, SoundEvents.STONE_BREAK, 1.5f, .5f); Fx.later(l, 16, () -> { if (Fx.here(l, m)) Fx.zone(l, m, c, r - size * .5, 18, color, m.dmg(k), m.ruin(k), on(m, l, hit)); }); };
	}
	/** Laberinto: murallas concéntricas que giran, cada una con una sola puerta. */
	static Act maze(int walls, int ticks, double turn, int color, double k) {
		return (m, l, t) -> { Vec3 c = m.arena(); double[] gate = new double[walls]; for (int j = 0; j < walls; j++) gate[j] = m.getRandom().nextDouble() * 6.283; Fx.sound(l, c, SoundEvents.PISTON_EXTEND, 3, .5f);
			Fx.repeat(l, m, ticks / 4, 4, i -> { for (int j = 0; j < walls; j++) { double r = 5 + j * 4.5, g = gate[j] + i * turn * (j % 2 == 0 ? 1 : -1), half = 2.4 / r; int n = (int) (r * 2.6); double w = (6.2832 - 2 * half) / n; for (int s = 0; s < n; s++) { double a = g + half + w * s, b = a + w; Vfx.line(l, c.add(Math.cos(a) * r, i < 8 ? .3 : .9, Math.sin(a) * r), c.add(Math.cos(b) * r, i < 8 ? .3 : .9, Math.sin(b) * r), i < 8 ? .12 : .6, color, 7); if (i >= 8 && s % 2 == 0) { Vec3 u = c.add(Math.cos(a) * r, 0, Math.sin(a) * r); Vfx.line(l, u, u.add(0, 2.2, 0), .4, color, 7); } }
				if (i > 7) for (LivingEntity e : Fx.foes(l, m, c, r + 1.5)) { double x = e.getX() - c.x, z = e.getZ() - c.z, q = Math.hypot(x, z); if (Math.abs(q - r) < .6 && Math.abs(e.getY() - c.y) < 3 && Math.abs(Math.IEEEremainder(Math.atan2(z, x) - g, 6.2832)) > half && Fx.hurt(m, e, 0, m.ruin(k))) Fx.shove(e, c, q < r ? -.5 : .5, .1); } } }); };
	}
	/** Telar: primero la urdimbre y luego la trama, rayos paralelos que cruzan toda la sala. */
	static Act loom(int rows, double gap, int delay, int turns, int color, double k) {
		return (m, l, t) -> { Vec3 c = m.arena().add(0, 1, 0); double len = rows * gap / 2 + 2, a0 = m.getRandom().nextDouble() * 3.14; for (int v = 0; v < turns; v++) { double a = a0 + v * 1.5708, off = (m.getRandom().nextDouble() - .5) * gap; Fx.later(l, v * (delay / 2 + 6), () -> { if (!Fx.here(l, m)) return; Vec3 d = new Vec3(Math.cos(a), 0, Math.sin(a)), s = new Vec3(-d.z, 0, d.x); for (int i = 0; i < rows; i++) { Vec3 q = c.add(s.scale((i - (rows - 1) / 2.0) * gap + off)); Fx.beam(l, m, q.subtract(d.scale(len)), q.add(d.scale(len)), .7, delay, color, m.dmg(k), m.ruin(k), null); } }); } };
	}
	/** Agotado tras un esfuerzo: el momento de castigarlo. */
	static final Act SPENT = (m, l, t) -> { m.stun(24); Fx.sound(l, m.position(), SoundEvents.RAVAGER_STUNNED, 2, .7f); };
	/** Una habilidad al azar de la lista. */
	private static boolean solo(Act... a) { for (Act x : a) if (x.solo()) return true; return false; }
	static Act any(Act... a) { return Powers.solo(solo(a), (m, l, t) -> a[m.getRandom().nextInt(a.length)].run(m, l, t)); }
	/** Encadena habilidades con pausa entre ellas. */
	static Act combo(int gap, Act... a) { return Powers.solo(solo(a), (m, l, t) -> { for (int i = 0; i < a.length; i++) { Act x = a[i]; Fx.later(l, i * gap, () -> { if (Fx.here(l, m) && Fx.here(l, t)) x.run(m, l, t); }); } }); }
	/** Cambia de sitio a un punto al azar de la arena. */
	static Act hopTo(int color) { return (m, l, t) -> { Vec3 q = Fx.ground(l, around(m, m.arena(), 15).add(0, 2, 0)); if (!l.noCollision(m, m.getBoundingBox().move(q.subtract(m.position())))) return; Vfx.hole(l, m.getBoundingBox().getCenter(), 1.4, color, Fx.light(color), 13); m.teleportTo(q.x, q.y, q.z); Vfx.hole(l, m.getBoundingBox().getCenter(), 1.4, color, Fx.light(color), 13); Fx.sound(l, q, SoundEvents.ENDERMAN_TELEPORT, 1.5f, .6f); }; }
}
