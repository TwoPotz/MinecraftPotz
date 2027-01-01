package com.potz;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;

/** Diagnóstico temporal: si un mundo tarda demasiado en abrirse, guarda en logs/potz-bloqueo.txt qué hace cada hilo. No cambia nada del juego. */
final class Watch {
	private static final int WAIT = Integer.getInteger("potz.bloqueo", 20);
	private static volatile Thread now;
	private Watch() { }

	static void register() {
		ServerLifecycleEvents.SERVER_STARTING.register(s -> { if (s.isDedicatedServer()) return; Thread t = new Thread(Watch::run, "potz-diagnostico"); t.setDaemon(true); now = t; t.start(); });
		ServerPlayerEvents.JOIN.register(p -> stop()); ServerLifecycleEvents.SERVER_STOPPED.register(s -> stop());
	}
	private static void stop() { Thread t = now; now = null; if (t != null) t.interrupt(); }

	private static void run() {
		Path file = FabricLoader.getInstance().getGameDir().resolve("logs").resolve("potz-bloqueo.txt");
		try {
			for (int i = 1; i <= 3; i++) { // tres fotos: si son iguales está bloqueado; si cambian, solo va lento
				Thread.sleep(WAIT * 1000L); if (now != Thread.currentThread()) return;
				Files.createDirectories(file.getParent()); Files.writeString(file, dump(i), StandardCharsets.UTF_8, StandardOpenOption.CREATE, i == 1 ? StandardOpenOption.TRUNCATE_EXISTING : StandardOpenOption.APPEND);
				Potz.LOG.warn("El mundo lleva {} s cargando. Diagnóstico {}/3 guardado en {}", WAIT * i, i, "logs/potz-bloqueo.txt");
			}
		} catch (InterruptedException e) { // el mundo terminó de abrirse
		} catch (Exception e) { Potz.LOG.error("No se pudo guardar el diagnóstico", e); }
	}

	private static String dump(int n) {
		var bean = ManagementFactory.getThreadMXBean(); StringBuilder o = new StringBuilder("===== foto " + n + " a los " + WAIT * n + " s =====\n"); long[] dead = bean.findDeadlockedThreads(); o.append("interbloqueo: ").append(dead == null ? "no" : java.util.Arrays.toString(dead)).append('\n');
		Runtime r = Runtime.getRuntime(); o.append("memoria MB: ").append((r.totalMemory() - r.freeMemory()) >> 20).append(" de ").append(r.maxMemory() >> 20).append("\n\n");
		for (ThreadInfo t : bean.dumpAllThreads(true, true)) {
			o.append('"').append(t.getThreadName()).append("\" #").append(t.getThreadId()).append(' ').append(t.getThreadState()); if (t.getLockName() != null) o.append(" espera ").append(t.getLockName()); if (t.getLockOwnerName() != null) o.append(" que tiene \"").append(t.getLockOwnerName()).append('"'); o.append('\n');
			for (StackTraceElement e : t.getStackTrace()) o.append("\tat ").append(e).append('\n'); o.append('\n');
		}
		return o.toString();
	}
}
