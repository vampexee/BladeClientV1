package dev.blade.modules.misc;

import dev.blade.config.ConfigManager;
import dev.blade.gui.Icons;
import dev.blade.hud.HudModule;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.settings.ActionSetting;
import dev.blade.notify.Notifications;

public final class ResetSettings extends Module {
	public ResetSettings() {
		super("Reset Settings", "Restore defaults for part or all of the client", Icons.ROTATE_CCW, Category.MISC);
		settingsOnly();
		reset("HUD positions", "Moves every element back; keeps colors and sizes", () -> ModuleManager.hud().forEach(HudModule::resetPosition));
		reset("HUD elements", "Positions, sizes, colors and options of every element", () -> ModuleManager.hud().forEach(hud -> {
			hud.resetAll();
			hud.resetPosition();
		}));
		reset("Theme", "Back to the default violet theme", () -> ModuleManager.in(Category.THEME).forEach(Module::resetSettings));
		reset("Keybinds", "Clears module keys and restores the menu keys", () -> {
			ModuleManager.all().forEach(m -> m.keybind.reset());
			KeybindManager.instance.resetSettings();
		});
		reset("Everything", "The whole active profile; other profiles are kept", ConfigManager::resetEverything);
	}

	private void reset(String name, String description, Runnable action) {
		add(new ActionSetting(name, "Reset", true, () -> {
			action.run();
			Notifications.push(Notifications.Type.INFO, name, "Restored to defaults");
		})).desc(description);
	}
}
