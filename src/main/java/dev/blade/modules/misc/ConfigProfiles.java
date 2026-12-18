package dev.blade.modules.misc;

import dev.blade.config.ConfigManager;
import dev.blade.gui.CustomPage;
import dev.blade.gui.Icons;
import dev.blade.gui.Theme;
import dev.blade.gui.components.Button;
import dev.blade.gui.components.TextField;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.notify.Notifications;
import dev.blade.notify.Notifications.Type;
import dev.blade.utils.Colors;
import dev.blade.utils.Fonts;
import net.minecraft.util.Util;

public final class ConfigProfiles extends Module {
	private final TextField nameField = new TextField("New profile name", 24);

	public ConfigProfiles() {
		super("Configuration Profiles", "Separate setups for different servers or modes", Icons.USERS, Category.MISC);
		settingsOnly();
	}

	private void create() {
		String name = nameField.text().strip();
		if (ConfigManager.create(name)) {
			nameField.clear();
			Notifications.push(Type.SUCCESS, "Profile created", name);
		} else {
			Notifications.push(Type.ERROR, "Profile not created",
				ConfigManager.exists(name) ? "That name is already in use" : "Use letters, numbers, spaces, - and _");
		}
	}

	@Override
	public CustomPage customPage() {
		return (ui, x, y, width) -> {
			float start = y;
			ui.sectionTitle("Create from current settings", x, y);
			y += 16;
			ui.textField(nameField, x, y, width - 78, 20);
			if (ui.button("profile.create", "Create", Icons.PLUS, x + width - 72, y, 72, 20, Button.Style.PRIMARY) || nameField.consumeSubmit()) {
				create();
			}
			y += 30;

			ui.sectionTitle("Profiles", x, y);
			y += 16;
			var profiles = ConfigManager.profiles();
			float row = 26;
			ui.panel(x, y, width, profiles.size() * row);
			for (String name : profiles) {
				boolean active = name.equals(ConfigManager.active());
				ui.d.icon(active ? Icons.CIRCLE_CHECK : Icons.USER, x + 14, y + row / 2, 10, active ? Theme.accent() : Theme.subText());
				ui.text(active ? Fonts.BOLD : Fonts.UI, name, x + 26, y + row / 2, 8.5f, Theme.text());
				float right = x + width - 7;
				if (profiles.size() > 1) {
					right -= 54;
					if (ui.confirmButton("profile.delete." + name, "Delete", right, y + 5, 54, row - 10)) {
						ConfigManager.delete(name);
						Notifications.push(Type.INFO, "Profile deleted", name);
					}
					right -= 5;
				}
				if (active) {
					ui.textRight(Fonts.UI, "Active", right - 4, y + row / 2, 7.5f, Theme.accent());
				} else if (ui.button("profile.load." + name, "Load", null, right - 44, y + 5, 44, row - 10, Button.Style.NORMAL)) {
					ConfigManager.switchTo(name);
					Notifications.push(Type.SUCCESS, "Profile loaded", name);
				}
				y += row;
			}
			y += 10;

			ui.sectionTitle("Share", x, y);
			y += 16;
			float third = (width - 12) / 3;
			if (ui.button("profile.export", "Copy to clipboard", Icons.COPY, x, y, third, 20, Button.Style.NORMAL)) {
				mc.keyboard.setClipboard(ConfigManager.exportActive());
				Notifications.push(Type.SUCCESS, "Profile copied", "Paste it anywhere to share it");
			}
			if (ui.button("profile.import", "Paste into active", Icons.DOWNLOAD, x + third + 6, y, third, 20, Button.Style.NORMAL)) {
				boolean ok = ConfigManager.importInto(mc.keyboard.getClipboard());
				Notifications.push(ok ? Type.SUCCESS : Type.ERROR, ok ? "Profile imported" : "Nothing imported",
					ok ? "Applied to " + ConfigManager.active() : "The clipboard holds no BLADE profile");
			}
			if (ui.button("profile.folder", "Open folder", Icons.FOLDER_OPEN, x + (third + 6) * 2, y, third, 20, Button.Style.NORMAL)) {
				Util.getOperatingSystem().open(ConfigManager.directory());
			}
			y += 28;
			ui.text(Fonts.UI, "Changes save automatically to the active profile.", x + 2, y, 7, Colors.mulAlpha(Theme.subText(), 0.9f));
			return y - start + 10;
		};
	}
}
