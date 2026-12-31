package com.potz;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

/**
 * Un efecto visual. El servidor solo dice qué, dónde y de qué color; la malla la anima entera el cliente (VfxClient).
 * {@code a} es el color principal y {@code b} el del núcleo; {@code v} la variante y {@code e} la entidad a la que sigue (o -1).
 */
public record Vfx(Kind kind, double x, double y, double z, Vec3 d, float r, float s, int a, int b, int life, int e, int v, int[] data) implements CustomPacketPayload {
	public enum Kind { RING, LINE, SIGIL, ZONE, SLASH, SHOCK, PILLAR, BEAM, BOLT, PUFF, BLAST, METEOR, HOLE, TORNADO, SPIKES, CRESCENT, WALL, GHOST, DEBRIS, AURA, CHAIN, DOME, CHARGE, ORBIT, CRACK, NUMBER, SHAKE, POSE, BROKEN }
	/** Celdas del atlas que sirven de partícula. */
	public static final int DOT = 11, SMOKE = 5, FIRE = 6, FLARE = 1, SHARD = 9, PETAL = 14, CHAINS = 10, FOAM = 13, WISPS = 7;
	/** Sellos del atlas, en orden. */
	public static final int ARCANE = 0, SUN = 1, CLOCK = 2, GEAR = 3, BLOOM = 4, GREEK = 5, STARS = 6, BONE = 7, SNOW = 8, STORM = 9, EYE = 10, WEB = 11, WAVE = 12, BLOOD = 13, VOID = 14, MIND = 15;
	/** Movimientos del arma espectral: mazazo, caída desde el cielo, estocada, molinete, ida y vuelta, flotar, corona de copias. */
	public static final int SLAM = 0, DROP = 1, THRUST = 2, SPIN = 3, DISC = 4, HOVER = 5, CROWN = 6;
	/** Posturas del jugador al conjurar. */
	public static final int P_CAST = 0, P_SLAM = 1, P_SWEEP = 2, P_THRUST = 3, P_SPIN = 4, P_LIFT = 5, P_BOW = 6;
	private static final int[] NONE = {};
	public static final Type<Vfx> TYPE = new Type<>(Potz.id("vfx"));
	public static final StreamCodec<FriendlyByteBuf, Vfx> CODEC = CustomPacketPayload.codec(Vfx::write, Vfx::read);

	private void write(FriendlyByteBuf o) {
		o.writeByte(this.kind.ordinal()); o.writeDouble(this.x); o.writeDouble(this.y); o.writeDouble(this.z); o.writeFloat((float) this.d.x); o.writeFloat((float) this.d.y); o.writeFloat((float) this.d.z);
		o.writeFloat(this.r); o.writeFloat(this.s); o.writeInt(this.a); o.writeInt(this.b); o.writeVarInt(this.life); o.writeVarInt(this.e + 1); o.writeVarInt(this.v); o.writeVarIntArray(this.data);
	}
	private static Vfx read(FriendlyByteBuf i) {
		return new Vfx(Kind.values()[i.readByte()], i.readDouble(), i.readDouble(), i.readDouble(), new Vec3(i.readFloat(), i.readFloat(), i.readFloat()), i.readFloat(), i.readFloat(), i.readInt(), i.readInt(), i.readVarInt(), i.readVarInt() - 1, i.readVarInt(), i.readVarIntArray(64));
	}
	@Override public Type<Vfx> type() { return TYPE; }

	static void register() { PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC); }

	static void send(ServerLevel l, Kind k, Vec3 c, Vec3 d, double r, double s, int a, int b, int time, int e, int v, int... data) {
		int life = Fx.slow(time);
		Vfx f = null; double far = 80 + r;
		for (ServerPlayer p : l.players()) if (p.distanceToSqr(c) < far * far && ServerPlayNetworking.canSend(p, TYPE)) { if (f == null) f = new Vfx(k, c.x, c.y, c.z, d, (float) r, (float) s, a, b, Math.max(1, life), e, v, data); ServerPlayNetworking.send(p, f); }
	}
	private static final Vec3 UP = new Vec3(0, 1, 0);

	static void ring(ServerLevel l, Vec3 c, double r, double w, int a, int life) { send(l, Kind.RING, c, UP, r, w, a, a, life, -1, 0, NONE); }
	static void line(ServerLevel l, Vec3 p, Vec3 q, double w, int a, int life) { send(l, Kind.LINE, p, q.subtract(p), w, 0, a, a, life, -1, 0, NONE); }
	/** Trazo fino que se va encendiendo: aviso de un rayo. */
	static void warn(ServerLevel l, Vec3 p, Vec3 q, double w, int a, int life, Entity by) { send(l, Kind.LINE, p, q.subtract(p), w, 0, a, a, life, by == null ? -1 : by.getId(), 1, NONE); }
	/** Círculo mágico; {@code n} es hacia dónde mira. */
	static void sigil(ServerLevel l, Vec3 c, Vec3 n, double r, int which, int a, int b, int life, Entity by) { send(l, Kind.SIGIL, c, n, r, 0, a, b, life, by == null ? -1 : by.getId(), which, NONE); }
	static void sigil(ServerLevel l, Vec3 c, double r, int which, int a, int b, int life) { sigil(l, c, UP, r, which, a, b, life, null); }
	static void zone(ServerLevel l, Vec3 c, double r, int a, int life, Entity by) { send(l, Kind.ZONE, c, UP, r, 0, a, a, life, by == null ? -1 : by.getId(), 0, NONE); }
	/** Aviso en cono: {@code half} es la mitad del ángulo, en radianes. */
	static void cone(ServerLevel l, Vec3 c, Vec3 dir, double r, double half, int a, int life, Entity by) { send(l, Kind.ZONE, c, dir, r, half, a, a, life, by == null ? -1 : by.getId(), 1, NONE); }
	/** Aviso en dona: dentro de {@code in} se está a salvo. */
	static void donut(ServerLevel l, Vec3 c, double in, double out, int a, int life, Entity by) { send(l, Kind.ZONE, c, UP, out, in, a, a, life, by == null ? -1 : by.getId(), 2, NONE); }
	/** Aviso en franja sobre el suelo, de {@code p} a {@code q}, con medio ancho {@code w}. */
	static void lane(ServerLevel l, Vec3 p, Vec3 q, double w, int a, int life, Entity by) { send(l, Kind.LINE, p, q.subtract(p), w, 0, a, a, life, by == null ? -1 : by.getId(), 2, NONE); }
	/** Postura rota: esquirlas al partirse y estrellas girando sobre la cabeza durante unos 4 segundos. */
	static void broken(ServerLevel l, LivingEntity on, int color) { send(l, Kind.BROKEN, on.position(), UP, Math.clamp(on.getBbWidth() * .6, .4, 2.4), on.getBbHeight(), color, Fx.light(color), 80, on.getId(), 0, NONE); }
	/** Tajo en abanico: {@code roll} inclina el plano y {@code spread} es el ángulo total. */
	static void slash(ServerLevel l, Vec3 c, Vec3 dir, double r, double roll, double spread, int a, int b, int life) { send(l, Kind.SLASH, c, dir, r, spread, a, b, life, -1, 0, Float.floatToIntBits((float) roll)); }
	static void shock(ServerLevel l, Vec3 c, double r, double h, int a, int b, int life) { send(l, Kind.SHOCK, c, UP, r, h, a, b, life, -1, 0, NONE); }
	/** Onda de velocidad constante: su borde visible es exactamente el que hiere. */
	static void wave(ServerLevel l, Vec3 c, double r, double h, int a, int life) { send(l, Kind.SHOCK, c, UP, r, h, a, 0xffffff, life, -1, 1, NONE); }
	static void pillar(ServerLevel l, Vec3 c, double r, double h, int a, int b, int life) { send(l, Kind.PILLAR, c, UP, r, h, a, b, life, -1, 0, NONE); }
	static void beam(ServerLevel l, Vec3 p, Vec3 q, double w, int a, int b, int life) { send(l, Kind.BEAM, p, q.subtract(p), w, 0, a, b, life, -1, 0, NONE); }
	static void bolt(ServerLevel l, Vec3 p, Vec3 q, double w, int a, int life) { send(l, Kind.BOLT, p, q.subtract(p), w, 0, a, 0xffffff, life, -1, 0, NONE); }
	/** Destello con {@code n} chispas de la celda {@code cell}. */
	static void puff(ServerLevel l, Vec3 c, double r, int n, int a, int b, int life, int cell) { send(l, Kind.PUFF, c, UP, r, n, a, b, life, -1, cell, NONE); }
	static void blast(ServerLevel l, Vec3 c, double r, int a, int b) { send(l, Kind.BLAST, c, UP, r, 0, a, b, (int) (16 + r * 2), -1, 0, NONE); }
	/** Cae de {@code p} a {@code q}. Variante 0 roca ardiente, 1 estrella, 2 sol, 3 hielo. */
	static void meteor(ServerLevel l, Vec3 p, Vec3 q, double r, int a, int b, int life, int v) { send(l, Kind.METEOR, p, q.subtract(p), r, 0, a, b, life, -1, v, NONE); }
	static void hole(ServerLevel l, Vec3 c, double r, int a, int b, int life) { send(l, Kind.HOLE, c, UP, r, 0, a, b, life, -1, 0, NONE); }
	static void tornado(ServerLevel l, Vec3 c, Vec3 go, double r, double h, int a, int b, int life) { send(l, Kind.TORNADO, c, go, r, h, a, b, life, -1, 0, NONE); }
	static void spikes(ServerLevel l, Vec3 c, Vec3 lean, double r, double h, int n, int a, int b, int life) { send(l, Kind.SPIKES, c, lean, r, h, a, b, life, -1, n, NONE); }
	/** Media luna que viaja {@code go}. */
	static void crescent(ServerLevel l, Vec3 c, Vec3 go, double r, double roll, int a, int b, int life) { send(l, Kind.CRESCENT, c, go, r, roll, a, b, life, -1, 0, NONE); }
	/** Muro que avanza: {@code cell} FOAM (ola) o WISPS (fuego). */
	static void wall(ServerLevel l, Vec3 c, Vec3 go, double half, double h, int a, int b, int life, int cell) { send(l, Kind.WALL, c, go, half, h, a, b, life, -1, cell, NONE); }
	static void ghost(ServerLevel l, Vec3 c, Vec3 dir, double size, double reach, int mode, Item i, int a, int b, int life, Entity by, int n) { send(l, Kind.GHOST, c, dir, size, reach, a, b, life, by == null ? -1 : by.getId(), mode, BuiltInRegistries.ITEM.getId(i), n); }
	static void debris(ServerLevel l, Vec3 c, double power, int[] states) { if (states.length > 0) send(l, Kind.DEBRIS, c, UP, power, 0, -1, -1, 46, -1, 0, states); }
	static void aura(ServerLevel l, Entity on, double r, double h, int a, int b, int life) { send(l, Kind.AURA, on.position(), UP, r, h, a, b, life, on.getId(), 0, NONE); }
	static void chain(ServerLevel l, Vec3 p, Vec3 q, double w, int a, int b, int life) { send(l, Kind.CHAIN, p, q.subtract(p), w, 0, a, b, life, -1, 0, NONE); }
	static void dome(ServerLevel l, Vec3 c, double r, int a, int b, int life, Entity on) { send(l, Kind.DOME, c, UP, r, 0, a, b, life, on == null ? -1 : on.getId(), 0, NONE); }
	/** Energía que converge en un punto antes de soltarse. */
	static void charge(ServerLevel l, Vec3 c, double r, int a, int b, int life, Entity on) { send(l, Kind.CHARGE, c, UP, r, 0, a, b, life, on == null ? -1 : on.getId(), 0, NONE); }
	static void orbit(ServerLevel l, Entity on, double r, int life, int... cols) { send(l, Kind.ORBIT, on.position(), UP, r, 0, 0, 0, life, on.getId(), 0, cols); }
	static void crack(ServerLevel l, Vec3 c, double r, int a, int b, int life) { send(l, Kind.CRACK, c, UP, r, 0, a, b, life, -1, 0, NONE); }
	static void shake(ServerLevel l, Vec3 c, double power, double reach) { send(l, Kind.SHAKE, c, UP, reach, power, 0, 0, (int) (6 + power * 5), -1, 0, NONE); }
	static void pose(ServerLevel l, Entity on, int which, int life) { send(l, Kind.POSE, on.position(), UP, 0, 0, 0, 0, life, on.getId(), which, NONE); }
	/** Cifra de daño, solo para quien lo hace. */
	static void number(ServerPlayer to, Entity on, float dmg, int color) {
		if (dmg >= .05f && ServerPlayNetworking.canSend(to, TYPE)) ServerPlayNetworking.send(to, new Vfx(Kind.NUMBER, on.getX() + (on.getRandom().nextDouble() - .5) * (on.getBbWidth() + 1), on.getY() + on.getBbHeight() * (.75 + on.getRandom().nextDouble() * .45), on.getZ() + (on.getRandom().nextDouble() - .5) * (on.getBbWidth() + 1), UP, Math.min(2.2f, .9f + dmg / 60), 0, color, color, 26, -1, 0, new int[] {Math.round(dmg * 10)}));
	}
}
