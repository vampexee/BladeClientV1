package dev.blade.modules.misc;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.settings.ActionSetting;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.notify.Notifications;

public final class NotificationSettings extends Module {
	public static NotificationSettings instance;

	public final ModeSetting position = add(new ModeSetting("Position", "Bottom Right", "Top Left", "Top Right", "Bottom Left", "Bottom Right"));
	public final NumberSetting duration = add(new NumberSetting("Duration", 2.5, 1, 10, 0.5, " s"));
	public final NumberSetting maxVisible = add(new NumberSetting("Maximum shown", 4, 1, 8, 1));
	public final NumberSetting scale = add(new NumberSetting("Scale", 1, 0.5, 1.5, 0.05, "x"));
	public final BoolSetting moduleToggles = add(new BoolSetting("Module toggles", true).desc("When a keybind turns a module on or off"));
	public final BoolSetting sound = add(new BoolSetting("Sound", true));
	public final NumberSetting volume = add(new NumberSetting("Volume", 50, 5, 100, 5, "%").when(() -> sound.on()));

	public NotificationSettings() {
		super("Notification Settings", "Where, how long and how loud alerts appear", Icons.BELL, Category.MISC);
		add(new ActionSetting("Test notification", "Send", false, () -> Notifications.push(Notifications.Type.INFO, "Test notification", "This is how alerts look")));
		enabledByDefault();
		instance = this;
	}
}
