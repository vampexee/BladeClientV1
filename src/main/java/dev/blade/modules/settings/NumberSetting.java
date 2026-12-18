package dev.blade.modules.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Locale;

public class NumberSetting extends Setting<Double> {
	public final double min;
	public final double max;
	public final double step;
	public final String suffix;

	public NumberSetting(String name, double defaultValue, double min, double max, double step, String suffix) {
		super(name, defaultValue);
		this.min = min;
		this.max = max;
		this.step = step;
		this.suffix = suffix;
	}

	public NumberSetting(String name, double defaultValue, double min, double max, double step) {
		this(name, defaultValue, min, max, step, "");
	}

	public float f() {
		return get().floatValue();
	}

	public int i() {
		return (int) Math.round(get());
	}

	@Override
	protected Double sanitize(Double v) {
		if (v == null || v.isNaN()) {
			return null;
		}
		double snapped = min + Math.round((v - min) / step) * step;
		// Strip binary noise such as 0.30000000000000004 so values compare and print cleanly.
		snapped = Math.round(snapped * 1.0e6) / 1.0e6;
		return Math.max(min, Math.min(max, snapped));
	}

	public String display() {
		double v = get();
		String number = step >= 1 && v == Math.rint(v) ? Long.toString((long) v)
			: String.format(Locale.ROOT, step < 0.1 ? "%.2f" : "%.1f", v);
		return number + suffix;
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(value);
	}

	@Override
	public void fromJson(JsonElement json) {
		set(json.getAsDouble());
	}
}
