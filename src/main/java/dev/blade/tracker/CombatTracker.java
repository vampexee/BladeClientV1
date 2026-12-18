package dev.blade.tracker;

import dev.blade.modules.ModuleManager;
import dev.blade.modules.combat.CombatNotifications;
import dev.blade.modules.render.CustomParticles;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

/**
 * Combat state derived from what the server already tells the client. A hit counts once the server confirms that the
 * target took damage from the player, so misses and blocked swings are not counted.
 */
public final class CombatTracker {
	private static final long KILL_WINDOW_MS = 5000;

	public static int hits;
	public static int attacks;
	public static int combo;
	public static int bestCombo;
	public static int kills;
	public static int deaths;
	public static long lastHitTime;
	public static float lastReach;
	private static LivingEntity target;
	private static long targetTime;
	private static boolean killCounted;
	private static boolean wasDead;
	private static final Map<Integer, Integer> TOTEM_POPS = new HashMap<>();

	private CombatTracker() {
	}

	public static void reset() {
		target = null;
		combo = 0;
		wasDead = false;
		TOTEM_POPS.clear();
	}

	public static void resetStats() {
		hits = attacks = combo = bestCombo = kills = deaths = 0;
	}

	public static void onAttack(Entity entity) {
		attacks++;
		MinecraftClient mc = MinecraftClient.getInstance();
		lastReach = (float) Math.sqrt(entity.getBoundingBox().squaredMagnitude(mc.player.getEyePos()));
		if (entity instanceof LivingEntity living) {
			setTarget(living);
		}
		ModuleManager.get(CustomParticles.class).onAttack(entity);
	}

	private static void setTarget(LivingEntity living) {
		if (living != target) {
			target = living;
			killCounted = false;
		}
		targetTime = System.currentTimeMillis();
	}

	public static void onDamage(int entityId, int causeId) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.world == null) {
			return;
		}
		int self = mc.player.getId();
		if (entityId == self) {
			if (causeId > 0 && causeId != self) {
				combo = 0;
			}
			return;
		}
		if (causeId == self && mc.world.getEntityById(entityId) instanceof LivingEntity living) {
			hits++;
			combo++;
			bestCombo = Math.max(bestCombo, combo);
			lastHitTime = System.currentTimeMillis();
			setTarget(living);
		}
	}

	public static void onTotem(Entity entity) {
		int pops = TOTEM_POPS.merge(entity.getId(), 1, Integer::sum);
		ModuleManager.get(CombatNotifications.class).onTotem(entity, pops);
	}

	public static int pops(Entity entity) {
		return TOTEM_POPS.getOrDefault(entity.getId(), 0);
	}

	public static void tick(MinecraftClient mc) {
		long now = System.currentTimeMillis();
		if (target != null) {
			boolean dead = target.isDead() || target.getHealth() <= 0;
			if (dead && !killCounted && now - targetTime < KILL_WINDOW_MS) {
				killCounted = true;
				kills++;
				ModuleManager.get(CombatNotifications.class).onKill(target);
			}
			if (target.isRemoved() && !target.isDead() || target.getEntityWorld() != mc.world) {
				target = null;
			}
		}
		boolean dead = mc.player.isDead();
		if (dead && !wasDead) {
			deaths++;
			combo = 0;
		}
		wasDead = dead;
	}

	/** The entity last fought, or null once {@code keepMs} passed without a hit. */
	public static LivingEntity target(long keepMs) {
		return target != null && System.currentTimeMillis() - targetTime <= keepMs ? target : null;
	}

	/** Combo that drops to zero after a pause. */
	public static int combo(long timeoutMs) {
		if (combo > 0 && System.currentTimeMillis() - lastHitTime > timeoutMs) {
			combo = 0;
		}
		return combo;
	}
}
