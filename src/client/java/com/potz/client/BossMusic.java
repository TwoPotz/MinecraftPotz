package com.potz.client;

import com.potz.Config;
import com.potz.Potz;
import com.potz.PotzBoss;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/** Un tema por jefe, en bucle, mientras está vivo y cerca. Va por el canal de música: su volumen se ajusta como siempre. */
final class BossMusic extends AbstractTickableSoundInstance {
	private static final double NEAR = 72;
	private static BossMusic now; private static int quiet;
	private final String boss; private boolean over;
	private BossMusic(String boss) {
		super(SoundEvent.createVariableRangeEvent(Potz.id("music." + boss)), SoundSource.MUSIC, SoundInstance.createUnseededRandom()); this.boss = boss; this.looping = true; this.delay = 0; this.relative = true; this.attenuation = SoundInstance.Attenuation.NONE; this.volume = .02f;
	}
	@Override public boolean canStartSilent() { return true; }
	@Override public void tick() { this.volume = Math.clamp(this.volume + (this.over ? -.02f : .025f), 0, .8f); if (this.over && this.volume <= 0) this.stop(); }

	static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(c -> { if (c.level == null || c.player == null) { if (now != null) { now.over = true; now = null; } return; } if (c.player.tickCount % 10 != 0) return; String id = Config.get().boss_music ? nearest(c) : null;
			if (id != null && now != null && id.equals(now.boss)) { quiet = 0; return; } if (id == null && now != null && ++quiet < 6) return; if (now != null) { now.over = true; now = null; } quiet = 0; if (id != null) { c.getMusicManager().stopPlaying(); now = new BossMusic(id); c.getSoundManager().play(now); } });
	}
	private static String nearest(Minecraft c) {
		String id = null; double best = NEAR; for (var e : c.level.entitiesForRendering()) if (e instanceof PotzBoss b && b.isAlive() && !b.isNoAi()) { double d = b.distanceTo(c.player); if (d < best) { best = d; id = b.spec.id(); } } return id;
	}
}
