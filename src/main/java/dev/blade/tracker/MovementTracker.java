package dev.blade.tracker;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Speed and jump measurements from the player's real position changes. */
public final class MovementTracker {
	public static double horizontalSpeed;
	public static double totalSpeed;
	public static double verticalSpeed;
	public static double distance;
	public static int jumps;
	public static double lastJumpHeight;
	public static double lastJumpDistance;
	public static double bestJumpDistance;
	public static int airTicks;
	public static int lastAirTicks;

	private static final double[] SAMPLES_H = new double[10];
	private static final double[] SAMPLES_V = new double[10];
	private static int sample;
	private static Vec3d last;
	private static boolean wasOnGround = true;
	private static boolean jumping;
	private static Vec3d jumpStart = Vec3d.ZERO;
	private static double jumpApex;

	private MovementTracker() {
	}

	public static void reset() {
		last = null;
		jumping = false;
		wasOnGround = true;
		airTicks = 0;
		java.util.Arrays.fill(SAMPLES_H, 0);
		java.util.Arrays.fill(SAMPLES_V, 0);
	}

	public static void resetJumps() {
		jumps = lastAirTicks = 0;
		lastJumpHeight = lastJumpDistance = bestJumpDistance = 0;
	}

	public static void tick(MinecraftClient mc) {
		ClientPlayerEntity player = mc.player;
		Vec3d pos = player.hasVehicle() ? player.getVehicle().getEntityPos() : player.getEntityPos();
		if (last == null) {
			last = pos;
		}
		Vec3d delta = pos.subtract(last);
		last = pos;
		// Teleports and respawns are not movement.
		if (delta.lengthSquared() > 400) {
			reset();
			last = pos;
			return;
		}
		double step = Math.hypot(delta.x, delta.z);
		distance += step;
		SAMPLES_H[sample] = step * 20;
		SAMPLES_V[sample] = delta.y * 20;
		sample = (sample + 1) % SAMPLES_H.length;
		horizontalSpeed = average(SAMPLES_H, 4);
		verticalSpeed = average(SAMPLES_V, 2);
		totalSpeed = Math.sqrt(horizontalSpeed * horizontalSpeed + verticalSpeed * verticalSpeed);
		trackJump(player, pos);
	}

	private static double average(double[] values, int count) {
		double sum = 0;
		for (int i = 1; i <= count; i++) {
			sum += values[(sample - i + values.length) % values.length];
		}
		return sum / count;
	}

	private static void trackJump(ClientPlayerEntity player, Vec3d pos) {
		boolean onGround = player.isOnGround();
		boolean freeFlight = player.getAbilities().flying || player.isGliding() || player.isTouchingWater() || player.isClimbing() || player.hasVehicle();
		if (freeFlight) {
			jumping = false;
		} else if (wasOnGround && !onGround && player.getVelocity().y > 0 && player.input.playerInput.jump()) {
			jumping = true;
			jumps++;
			jumpStart = new Vec3d(player.lastX, player.lastY, player.lastZ);
			jumpApex = pos.y;
			airTicks = 0;
		}
		if (jumping) {
			airTicks++;
			jumpApex = Math.max(jumpApex, pos.y);
			lastJumpHeight = jumpApex - jumpStart.y;
			lastJumpDistance = Math.hypot(pos.x - jumpStart.x, pos.z - jumpStart.z);
			if (onGround) {
				jumping = false;
				lastAirTicks = airTicks;
				bestJumpDistance = Math.max(bestJumpDistance, lastJumpDistance);
			}
		}
		wasOnGround = onGround;
	}

	public static String facing(float yaw) {
		return new String[] {"S", "SW", "W", "NW", "N", "NE", "E", "SE"}[Math.floorMod(MathHelper.floor(yaw / 45f + 0.5f), 8)];
	}
}
