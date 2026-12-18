package dev.blade.modules.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.List;

/** A choice from a fixed list, shown as a dropdown. */
public class ModeSetting extends Setting<String> {
	public final List<String> options;

	public ModeSetting(String name, String defaultValue, String... options) {
		super(name, defaultValue);
		this.options = List.of(options);
		if (!this.options.contains(defaultValue)) {
			throw new IllegalArgumentException(name + ": default is not an option");
		}
	}

	public boolean is(String option) {
		return get().equals(option);
	}

	@Override
	protected String sanitize(String v) {
		return options.contains(v) ? v : null;
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(value);
	}

	@Override
	public void fromJson(JsonElement json) {
		set(json.getAsString());
	}
}
