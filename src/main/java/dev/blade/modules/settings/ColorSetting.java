package dev.blade.modules.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** ARGB colour. */
public class ColorSetting extends Setting<Integer> {
	public final boolean hasAlpha;

	public ColorSetting(String name, int defaultValue, boolean hasAlpha) {
		super(name, hasAlpha ? defaultValue : defaultValue | 0xFF000000);
		this.hasAlpha = hasAlpha;
	}

	public ColorSetting(String name, int defaultValue) {
		this(name, defaultValue, false);
	}

	@Override
	protected Integer sanitize(Integer v) {
		return hasAlpha ? v : (Integer) (v | 0xFF000000);
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(String.format("#%08X", value));
	}

	@Override
	public void fromJson(JsonElement json) {
		set((int) Long.parseLong(json.getAsString().replace("#", ""), 16));
	}
}
