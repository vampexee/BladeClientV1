package dev.blade.tracker;

public final class SessionTracker {
	private static long sessionStart = System.currentTimeMillis();
	private static long serverStart = System.currentTimeMillis();

	private SessionTracker() {
	}

	public static void onJoin() {
		serverStart = System.currentTimeMillis();
	}

	public static void resetSession() {
		sessionStart = System.currentTimeMillis();
		MovementTracker.distance = 0;
		CombatTracker.resetStats();
	}

	public static String sessionTime() {
		return format(System.currentTimeMillis() - sessionStart);
	}

	public static String serverTime() {
		return format(System.currentTimeMillis() - serverStart);
	}

	private static String format(long ms) {
		long s = ms / 1000;
		return s >= 3600 ? String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60) : String.format("%d:%02d", s / 60, s % 60);
	}
}
