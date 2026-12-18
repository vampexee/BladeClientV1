package dev.blade.modules.misc;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.NumberSetting;

public final class ThemeLayout extends Module {
	public final NumberSetting radius = add(new NumberSetting("Corner radius", 8, 0, 16, 0.5));
	public final NumberSetting textSize = add(new NumberSetting("Text size", 100, 85, 120, 1, "%"));
	public final NumberSetting uiScale = add(new NumberSetting("UI scale", 1, 0.7, 1.4, 0.05, "x").desc("Limited by the window size"));
	public final BoolSetting blur = add(new BoolSetting("Blur background", true).desc("Uses the game's menu blur strength"));
	public final BoolSetting glow = add(new BoolSetting("Accent glow", true));

	public ThemeLayout() {
		super("Layout", "Corner radius, text size and interface scale", Icons.SLIDERS_HORIZONTAL, Category.THEME);
		settingsOnly();
	}
}
