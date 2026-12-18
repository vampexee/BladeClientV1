package dev.blade.modules.settings;

import com.google.gson.JsonElement;

/** A button. Destructive actions require a second confirming click in the GUI. */
public class ActionSetting extends Setting<Boolean> {
	public final String label;
	public final Runnable action;
	public final boolean destructive;

	public ActionSetting(String name, String label, boolean destructive, Runnable action) {
		super(name, false);
		this.label = label;
		this.action = action;
		this.destructive = destructive;
	}

	@Override
	public JsonElement toJson() {
		return null;
	}

	@Override
	public void fromJson(JsonElement json) {
	}
}
