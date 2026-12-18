package dev.blade.modules.misc;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.settings.ActionSetting;
import dev.blade.gui.CustomPage;
import dev.blade.utils.Fonts;
import dev.blade.gui.Theme;

public final class ModuleConfiguration extends Module {
	public ModuleConfiguration() {
		super("Module Configuration", "Turn whole categories on or off", Icons.BLOCKS, Category.MISC);
		settingsOnly();
		for (Category category : new Category[] {Category.COMBAT, Category.MOVEMENT, Category.VISUALS, Category.RENDER, Category.HUD}) {
			String title = category == Category.HUD ? "HUD elements" : category.title;
			group(title);
			add(new ActionSetting("Enable all: " + title, "Enable", false, () -> setAll(category, true)));
			add(new ActionSetting("Disable all: " + title, "Disable", true, () -> setAll(category, false)));
		}
	}

	private static void setAll(Category category, boolean enabled) {
		ModuleManager.in(category).forEach(module -> module.setEnabled(enabled));
	}

	@Override
	public CustomPage customPage() {
		return (ui, x, y, width) -> {
			long total = ModuleManager.all().stream().filter(Module::isToggleable).count();
			long on = ModuleManager.all().stream().filter(m -> m.isToggleable() && m.isEnabled()).count();
			ui.text(Fonts.UI, on + " of " + total + " modules enabled", x + 2, y + 6, 7.5f, Theme.subText());
			return 16;
		};
	}
}
