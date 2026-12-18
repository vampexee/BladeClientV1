package dev.blade.modules.render;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.misc.ThemeLayout;
import dev.blade.modules.settings.ActionSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.utils.VanillaOptions;

public final class GuiScaleOptions extends Module {
	public GuiScaleOptions() {
		super("GUI Scale Options", "Size of the game's interface, the HUD and this menu", Icons.SCALING, Category.RENDER);
		settingsOnly();
		ModeSetting game = new ModeSetting("Game GUI scale", "Auto", "Auto", "1", "2", "3", "4", "5", "6");
		game.link(() -> {
			int scale = mc.options.getGuiScale().getValue();
			return scale <= 0 ? "Auto" : Integer.toString(Math.min(6, scale));
		}, v -> {
			mc.options.getGuiScale().setValue(v.equals("Auto") ? 0 : Integer.parseInt(v));
			mc.onResolutionChanged();
			VanillaOptions.markDirty();
		});
		add(game).desc("Also scales HUD elements; limited by window size");
		NumberSetting menu = new NumberSetting("Menu scale", 1, 0.7, 1.4, 0.05, "x");
		menu.link(() -> ModuleManager.get(ThemeLayout.class).uiScale.get(), v -> ModuleManager.get(ThemeLayout.class).uiScale.set(v));
		add(menu).desc("Size of the BLADE menu");
		group("HUD");
		for (double scale : new double[] {0.75, 1, 1.25, 1.5}) {
			add(new ActionSetting("All elements at " + scale + "x", "Apply", false,
				() -> ModuleManager.hud().forEach(hud -> hud.scale.set(scale))));
		}
	}
}
