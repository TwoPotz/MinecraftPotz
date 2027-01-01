package com.potz.client;

import com.potz.Spec;
import java.util.Set;
import net.minecraft.util.Mth;

/** Cómo se mueve cada criatura: sale de sus piezas, su ficha y su tamaño; los nombres solo matizan el carácter. */
final class Traits {
	enum Plan { BIPED, QUAD, SPIDER, SERPENT, WORM, PLANT, CHESS, IDOL, MIMIC, FLOATER, JELLY, FLYER, CORE }
	/** Formas de morir. */
	enum End { FALL, CRUMBLE, DISSOLVE, TUMBLE, CURL, WILT, BURST, BUCKLE }

	private static final Set<String> SHAMBLE = Set.of("crypt_stalker", "grave_brute", "drowned_sailor", "ink_ghoul", "warped_stalker", "deep_diver", "drowned_admiral", "myconid", "petrified", "headless_executioner"),
		KNIGHT = Set.of("glass_knight", "frost_knight", "hell_knight", "hoplite", "spartoi", "ronin", "gladiator", "gladiator_champion", "odysseus_shade", "crypt_warden", "glacial_king", "oni_general", "bone_reaver", "mirror_twin", "tin_soldier", "chess_pawn", "gate_sentry", "gate_titan", "talos"),
		SKITTISH = Set.of("pumpkin_imp", "plague_rat", "broodling", "jester", "satyr", "plumed_raptor", "faceless", "empusa", "storm_harpy"),
		GRACE = Set.of("porcelain_dancer", "crimson_diva", "dryad", "faceless_queen", "vampire_count", "pandora", "empusa", "mirror_twin", "odysseus_shade"),
		HARD = Set.of("storm_golem", "obsidian_colossus", "jade_guardian", "jade_idol", "basalt_giant", "talos", "petrified", "gargoyle", "porcelain_doll", "porcelain_dancer", "glass_knight", "chess_pawn", "chess_knight", "black_king", "scarecrow", "tin_soldier", "spartoi", "gilded_brute", "marionette", "crystal_sentinel", "architect_drone", "bone_reaver", "gate_titan");

	final Plan plan; final End end; final boolean air, shamble, knight, skittish, grace, armed, shield, bow, insect, mage, beast, folded, rooted, boss, pound;
	/** weight: 0 ligero, 1 coloso. flap: radianes por tick. */
	final float weight, size, flap, stride, leg, reach;
	/** Lo más deprisa que mueve las patas, en radianes por tick: una pierna es un péndulo, y cuanto más larga, más tarda en volver. */
	final float cadence;
	/** Carácter propio de cada jefe, de 0 a 1: reparte ritmos y gestos para que dos cuerpos iguales no se muevan igual. */
	final float seed;

	Traits(Spec s, Skeleton k) {
		this.seed = (s.look().hashCode() * 0x9E3779B1 >>> 16 & 1023) / 1023f; String id = s.look(); boolean legs = k.has("right_leg"); Skeleton.Node body = k.get("body");
		this.plan = k.has("leg4") ? Plan.SPIDER : s.is("mimic") ? Plan.MIMIC : k.has("leg0") ? Plan.QUAD : legs ? Plan.BIPED : k.has("seg0") || k.has("coil0") && !k.has("right_arm") ? Plan.SERPENT : k.has("n0") ? s.is("rooted") ? Plan.PLANT : Plan.WORM
			: id.contains("idol") ? Plan.IDOL : body != null && body.y() > 20 && (k.has("right_arm") || id.startsWith("chess")) ? Plan.CHESS : k.has("right_arm") && body != null && !k.has("abdomen") ? Plan.FLOATER : k.has("wing_r") ? Plan.FLYER : k.has("tent4") && body != null ? Plan.JELLY : Plan.CORE;
		this.air = s.is("fly"); this.boss = s.boss(); this.size = s.h() * s.scale(); this.shamble = SHAMBLE.contains(id); this.knight = KNIGHT.contains(id); this.skittish = SKITTISH.contains(id) || s.is("burst") && this.size < 1.5f; this.grace = GRACE.contains(id); this.rooted = s.is("rooted");
		// el torso ancho pesa más que el uniforme de un humanoide alto
		float broad = body != null && body.solid() ? (body.hi[0] - body.lo[0]) / 20 : .5f; this.weight = this.skittish || this.grace ? .05f : Mth.clamp((this.size - 1.4f) / 6 + (broad - .5f) * .8f, 0, 1);
		this.armed = k.has("weapon") && k.get("weapon").up != null && k.get("weapon").up.name.startsWith("right"); this.shield = k.has("shield"); this.bow = k.has("weapon") && !this.armed && (id.equals("centaur") || id.equals("chiron") || id.equals("medusa")); this.mage = s.is("kite") && !this.bow;
		this.insect = id.contains("wasp") || id.contains("honey"); this.beast = !k.has("right_arm"); this.folded = k.has("wing_r") && !this.air; this.pound = this.plan == Plan.BIPED && !this.armed && this.weight > .4f;
		this.flap = this.insect ? .7f : id.contains("moth") ? .32f : id.contains("bat") ? .4f : Mth.clamp(.36f / Mth.sqrt(Math.max(.6f, s.w() * s.scale())), .075f, .36f);
		Skeleton.Node l = k.get(legs ? "right_leg" : "leg0"); this.leg = l == null ? 12 : Math.max(4, Math.min(24, 24 - l.y())); float px = s.scale() / 16;
		this.reach = this.plan == Plan.QUAD ? Mth.lerp(this.weight, .75f, .42f) : this.plan == Plan.BIPED ? Mth.lerp(this.weight, .82f, .55f) : .5f;
		this.stride = px * switch (this.plan) { case BIPED, QUAD, MIMIC -> 4 * this.leg * Mth.sin(this.reach); case SPIDER -> 26; case SERPENT -> 40; case CHESS, IDOL -> 34; default -> 60; };
		this.cadence = Mth.clamp(.25f / Mth.sqrt(Math.max(.2f, this.leg * px) / .75f), .15f, .26f) * (this.plan == Plan.SERPENT || this.plan == Plan.CHESS || this.plan == Plan.IDOL || this.plan == Plan.MIMIC ? .75f : 1);
		this.end = this.plan == Plan.SPIDER ? End.CURL : HARD.contains(id) ? End.CRUMBLE : this.plan == Plan.QUAD || this.plan == Plan.MIMIC ? this.air ? End.TUMBLE : End.BUCKLE : this.plan == Plan.FLYER ? End.TUMBLE : this.plan == Plan.CORE || this.plan == Plan.JELLY || s.is("burst") ? End.BURST : this.plan == Plan.SERPENT || this.plan == Plan.WORM || this.plan == Plan.PLANT ? End.WILT
			: this.plan == Plan.FLOATER || this.air || this.grace ? End.DISSOLVE : this.plan == Plan.BIPED ? End.FALL : End.CRUMBLE;
	}
}
