package dev.blade.tracker;

/** Measures real frame rate over a short window instead of vanilla's once-per-second figure. */
public final class FrameTracker {
	private static final long WINDOW_NS = 250_000_000L;
	private static long windowStart;
	private static long lastFrame;
	private static int frames;
	private static int fps;
	private static double frameMs;

	private FrameTracker() {
	}

	public static void onFrame() {
		long now = System.nanoTime();
		// A gap means the game was not rendering; restart rather than report a bogus low value.
		if (now - lastFrame > 1_000_000_000L) {
			windowStart = now;
			frames = 0;
		} else {
			frames++;
		}
		lastFrame = now;
		long elapsed = now - windowStart;
		if (elapsed >= WINDOW_NS && frames > 0) {
			fps = (int) Math.round(frames * 1.0e9 / elapsed);
			frameMs = elapsed / 1.0e6 / frames;
			windowStart = now;
			frames = 0;
		}
	}

	public static int fps() {
		return fps;
	}

	public static double frameMs() {
		return frameMs;
	}
}
