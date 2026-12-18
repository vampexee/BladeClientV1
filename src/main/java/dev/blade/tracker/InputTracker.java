package dev.blade.tracker;

/** Sliding one-second click counters, fed by the mouse handler. */
public final class InputTracker {
	private static final class Counter {
		private final long[] times = new long[128];
		private int head;
		private int total;

		void add(long now) {
			times[head] = now;
			head = (head + 1) % times.length;
			total++;
		}

		int perSecond(long now) {
			int n = 0;
			for (int i = 1; i <= times.length; i++) {
				long t = times[(head - i + times.length) % times.length];
				if (t == 0 || now - t > 1000) {
					break;
				}
				n++;
			}
			return n;
		}
	}

	private static final Counter LEFT = new Counter();
	private static final Counter RIGHT = new Counter();

	private InputTracker() {
	}

	public static void onMousePress(int button) {
		long now = System.currentTimeMillis();
		if (button == 0) {
			LEFT.add(now);
		} else if (button == 1) {
			RIGHT.add(now);
		}
	}

	public static int leftCps() {
		return LEFT.perSecond(System.currentTimeMillis());
	}

	public static int rightCps() {
		return RIGHT.perSecond(System.currentTimeMillis());
	}

	public static int totalLeft() {
		return LEFT.total;
	}
}
