package dev.blade.utils;

public final class Colors {
	private Colors() {
	}

	public static int alpha(int argb) {
		return argb >>> 24;
	}

	public static int withAlpha(int argb, float alpha) {
		return (argb & 0xFFFFFF) | Math.round(Math.clamp(alpha, 0f, 1f) * 255) << 24;
	}

	public static int mulAlpha(int argb, float factor) {
		return factor >= 1 ? argb : (argb & 0xFFFFFF) | Math.round((argb >>> 24) * Math.max(0, factor)) << 24;
	}

	public static int lerp(int a, int b, float t) {
		if (t <= 0) {
			return a;
		}
		if (t >= 1) {
			return b;
		}
		int result = 0;
		for (int shift = 0; shift < 32; shift += 8) {
			int ca = a >>> shift & 0xFF;
			int cb = b >>> shift & 0xFF;
			result |= Math.round(ca + (cb - ca) * t) << shift;
		}
		return result;
	}

	public static float luminance(int rgb) {
		return ((rgb >> 16 & 0xFF) * 0.299f + (rgb >> 8 & 0xFF) * 0.587f + (rgb & 0xFF) * 0.114f) / 255f;
	}

	/** Opaque RGB from hue/saturation/value in 0..1. */
	public static int hsv(float h, float s, float v) {
		return java.awt.Color.HSBtoRGB(h, s, v);
	}

	public static float[] toHsv(int rgb) {
		return java.awt.Color.RGBtoHSB(rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF, null);
	}

	/** Green to red as the fraction drops. */
	public static int health(float fraction) {
		float f = Math.clamp(fraction, 0f, 1f);
		return f > 0.5f ? lerp(0xFFFBBF24, 0xFF34D399, (f - 0.5f) * 2) : lerp(0xFFF87171, 0xFFFBBF24, f * 2);
	}
}
