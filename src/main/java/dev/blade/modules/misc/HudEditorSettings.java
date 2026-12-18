package dev.blade.modules.misc;

import dev.blade.gui.HudEditorScreen;
import dev.blade.gui.Icons;
import dev.blade.hud.HudModule;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.settings.ActionSetting;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.NumberSetting;

public final class HudEditorSettings extends Module {
	public final BoolSetting snap;
	public final NumberSetting snapDistance;
	public final NumberSetting margin;
	public final BoolSetting guides;
	public final BoolSetting grid;
	public final BoolSetting showDisabled;

	public HudEditorSettings() {
		super("Editor Settings", "Open the editor and choose how snapping works", Icons.MOVE, Category.HUD);
		settingsOnly();
		add(new ActionSetting("HUD editor", "Open", false, () -> mc.setScreen(new HudEditorScreen(mc.currentScreen)))).desc("Drag, resize and restyle elements on screen");
		add(new ActionSetting("Default layout", "Restore", true, () -> ModuleManager.hud().forEach(HudModule::resetPosition))).desc("Puts every element back in its original place");
		group("Snapping");
		snap = add(new BoolSetting("Snap elements", true).desc("Hold Shift while dragging to place freely"));
		snapDistance = add(new NumberSetting("Snap distance", 5, 1, 15, 1).when(() -> snap.on()));
		margin = add(new NumberSetting("Edge margin", 6, 0, 20, 1).desc("Gap kept when snapping to a screen edge").when(() -> snap.on()));
		group("Display");
		guides = add(new BoolSetting("Alignment guides", true));
		grid = add(new BoolSetting("Grid", false));
		showDisabled = add(new BoolSetting("Show disabled elements", true).desc("Faded, so they can be placed and turned on"));
	}
}
