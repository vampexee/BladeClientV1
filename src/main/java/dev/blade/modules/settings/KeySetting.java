package dev.blade.modules.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.blade.utils.KeyCombo;

public class KeySetting extends Setting<KeyCombo> {
	/** True for vanilla controls: may be a mouse button and takes no modifiers. */
	public final boolean vanilla;

	public KeySetting(String name, KeyCombo defaultValue, boolean vanilla) {
		super(name, defaultValue);
		this.vanilla = vanilla;
	}

	public KeySetting(String name, KeyCombo defaultValue) {
		this(name, defaultValue, false);
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(value.key() + ":" + value.mods());
	}

	@Override
	public void fromJson(JsonElement json) {
		String[] parts = json.getAsString().split(":");
		set(new KeyCombo(Integer.parseInt(parts[0]), Integer.parseInt(parts[1])));
	}
}
