package dev.blade.modules.misc;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.settings.ColorSetting;
import dev.blade.modules.settings.NumberSetting;

public final class ThemeColors extends Module {
	public final ColorSetting primary = add(new ColorSetting("Primary accent", 0xFF8B5CF6).desc("Toggles, sliders and highlights"));
	public final ColorSetting secondary = add(new ColorSetting("Secondary accent", 0xFFC084FC).desc("Second color of gradients"));
	public final ColorSetting background = add(new ColorSetting("Background", 0xFF0F0E14).desc("Panels and cards are derived from it"));
	public final NumberSetting transparency = add(new NumberSetting("Panel transparency", 4, 0, 60, 1, "%"));
	public final NumberSetting dim = add(new NumberSetting("World dimming", 45, 0, 90, 5, "%").desc("How dark the game gets behind the menu"));

	public ThemeColors() {
		super("Colors", "Accent, background and transparency", Icons.PALETTE, Category.THEME);
		settingsOnly();
	}
}
