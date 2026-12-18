package dev.blade.modules.misc;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.NumberSetting;

public final class GuiAnimationSettings extends Module {
	public final BoolSetting slide = add(new BoolSetting("Slide pages", true).desc("Pages glide in when switching category"));
	public final BoolSetting openFade = add(new BoolSetting("Fade menu in", true));
	public final BoolSetting hover = add(new BoolSetting("Hover transitions", true));
	public final NumberSetting speed = add(new NumberSetting("Animation speed", 1, 0.25, 3, 0.05, "x"));

	public GuiAnimationSettings() {
		super("GUI Animation Settings", "Motion in menus and the HUD editor", Icons.ACTIVITY, Category.MISC, Category.THEME);
		enabledByDefault();
	}
}
