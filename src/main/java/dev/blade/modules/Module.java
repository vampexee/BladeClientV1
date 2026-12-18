package dev.blade.modules;

import dev.blade.config.ConfigManager;
import dev.blade.gui.CustomPage;
import dev.blade.modules.settings.KeySetting;
import dev.blade.modules.settings.Setting;
import dev.blade.notify.Notifications;
import dev.blade.utils.KeyCombo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;

/**
 * Base of every feature. To add one: subclass, register settings with {@link #add}, and list it in
 * {@link ModuleManager}. The GUI, search, keybinds and persistence pick it up automatically.
 */
public abstract class Module {
	protected static final MinecraftClient mc = MinecraftClient.getInstance();

	public final String id;
	public final String name;
	public final String description;
	public final String icon;
	public final List<Category> categories;
	public final KeySetting keybind = new KeySetting("Keybind", KeyCombo.NONE);
	private final List<Setting<?>> settings = new ArrayList<>();
	private String currentGroup = "General";
	private boolean enabled;
	private boolean enabledByDefault;
	private boolean toggleable = true;

	protected Module(String name, String description, String icon, Category... categories) {
		this.name = name;
		this.id = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
		this.description = description;
		this.icon = icon;
		this.categories = List.of(categories);
	}

	/** Marks a pure settings page: always active, no toggle or keybind. */
	protected void settingsOnly() {
		toggleable = false;
		enabledByDefault();
	}

	protected void enabledByDefault() {
		enabled = true;
		enabledByDefault = true;
	}

	protected void group(String name) {
		currentGroup = name;
	}

	protected <S extends Setting<?>> S add(S setting) {
		setting.setGroup(currentGroup);
		for (Setting<?> other : settings) {
			if (other.id.equals(setting.id)) {
				throw new IllegalStateException("Duplicate setting " + id + "." + setting.id);
			}
		}
		settings.add(setting);
		return setting;
	}

	public List<Setting<?>> settings() {
		return Collections.unmodifiableList(settings);
	}

	public boolean isEnabled() {
		return enabled;
	}

	public boolean isToggleable() {
		return toggleable;
	}

	public void setEnabled(boolean value) {
		if (!toggleable || enabled == value) {
			return;
		}
		enabled = value;
		if (value) {
			onEnable();
		} else {
			onDisable();
		}
		ConfigManager.markDirty();
	}

	/** Toggle initiated by a key press, which gets on-screen feedback. */
	public void toggleFromKeybind() {
		setEnabled(!enabled);
		Notifications.moduleToggled(this);
	}

	public void resetSettings() {
		for (Setting<?> setting : settings) {
			if (!setting.isLinked()) {
				setting.reset();
			}
		}
	}

	public void resetAll() {
		resetSettings();
		keybind.reset();
		setEnabled(enabledByDefault);
	}

	protected void onEnable() {
	}

	protected void onDisable() {
	}

	/** Called every client tick while enabled and in a world. */
	public void tick() {
	}

	/** Extra content below the settings on this module's page, or null. */
	public CustomPage customPage() {
		return null;
	}
}
