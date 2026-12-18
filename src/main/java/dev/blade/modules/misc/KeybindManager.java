package dev.blade.modules.misc;

import dev.blade.gui.CustomPage;
import dev.blade.gui.Icons;
import dev.blade.gui.Theme;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.settings.KeySetting;
import dev.blade.utils.Fonts;
import dev.blade.utils.KeyCombo;
import org.lwjgl.glfw.GLFW;

public final class KeybindManager extends Module {
	public static KeybindManager instance;

	public final KeySetting menuKey = add(new KeySetting("Open menu", KeyCombo.of(GLFW.GLFW_KEY_RIGHT_SHIFT)));
	public final KeySetting hudEditorKey = add(new KeySetting("Open HUD editor", new KeyCombo(GLFW.GLFW_KEY_P, GLFW.GLFW_MOD_CONTROL)));

	public KeybindManager() {
		super("Keybind Manager", "Every BLADE keybind in one list", Icons.KEYBOARD, Category.MISC);
		settingsOnly();
		instance = this;
		// The menu must stay reachable, otherwise there is no way to undo an unbind.
		menuKey.onChange(key -> {
			if (key.isNone()) {
				menuKey.reset();
			}
		});
	}

	/** Name of another BLADE binding using the same combination, or null. */
	public String conflict(KeySetting key) {
		KeyCombo combo = key.get();
		if (combo.isNone()) {
			return null;
		}
		for (KeySetting own : new KeySetting[] {menuKey, hudEditorKey}) {
			if (own != key && own.get().equals(combo)) {
				return own.name;
			}
		}
		for (Module module : ModuleManager.all()) {
			if (module.keybind != key && module.keybind.get().equals(combo)) {
				return module.name;
			}
		}
		return null;
	}

	@Override
	public CustomPage customPage() {
		return (ui, x, y, width) -> {
			float start = y;
			ui.sectionTitle("Module toggles", x, y);
			y += 16;
			var modules = ModuleManager.all().stream().filter(Module::isToggleable).toList();
			float row = 22;
			ui.panel(x, y, width, modules.size() * row);
			for (Module module : modules) {
				if (ui.visible(y, row)) {
					ui.d.icon(module.icon, x + 13, y + row / 2, 9, module.isEnabled() ? Theme.accent() : Theme.subText());
					float nameW = ui.text(Fonts.UI, module.name, x + 24, y + row / 2, 8, Theme.text());
					String conflict = conflict(module.keybind);
					if (conflict != null) {
						ui.text(Fonts.UI, "Also used by " + conflict, x + 32 + nameW, y + row / 2, 7, 0xFFFBBF24);
					}
					ui.keyButton(module.keybind, x + width - 78, y + 3.5f, 70, row - 7);
				}
				y += row;
			}
			return y - start + 6;
		};
	}
}
