package dev.blade.gui.components;

import dev.blade.gui.Icons;
import dev.blade.gui.Theme;
import dev.blade.gui.Ui;
import dev.blade.modules.settings.ActionSetting;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ColorSetting;
import dev.blade.modules.settings.KeySetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.modules.settings.Setting;
import dev.blade.utils.Colors;
import dev.blade.utils.Fonts;

/** One labelled setting with the control that fits its type. */
public final class SettingRow {
	private SettingRow() {
	}

	public static float height(Setting<?> setting, boolean compact) {
		return compact ? 22 : setting.description().isEmpty() ? 24 : 32;
	}

	public static void render(Ui ui, Setting<?> setting, float x, float y, float w, boolean compact) {
		float h = height(setting, compact);
		float controlH = 15;
		float cy = y + h / 2;
		float right = x + w - 9;
		float controlW = switch (setting) {
			case BoolSetting b -> Toggle.WIDTH;
			case NumberSetting n -> compact ? 92 : 168;
			case ModeSetting m -> compact ? 82 : 122;
			case ColorSetting c -> 62;
			case KeySetting k -> 92;
			case ActionSetting a -> 62;
			default -> 0;
		};
		float left = right - controlW;
		boolean rowHover = ui.hovered(x, y, w, h);

		float labelW = left - x - (compact ? 12 : 30);
		boolean twoLines = !compact && !setting.description().isEmpty();
		ui.text(Fonts.UI, ui.trim(Fonts.UI, setting.name, 8, labelW), x + 10, twoLines ? cy - 5 : cy, compact ? 7.5f : 8, Theme.text());
		if (twoLines) {
			ui.text(Fonts.UI, ui.trim(Fonts.UI, setting.description(), 6.75f, labelW), x + 10, cy + 6, 6.75f, Theme.subText());
		}
		if (compact && !setting.description().isEmpty() && rowHover && !ui.isDraggingAnything()) {
			ui.tooltip(setting.description());
		}

		float top = cy - controlH / 2;
		switch (setting) {
			case BoolSetting b -> {
				if (Toggle.render(ui, "s" + System.identityHashCode(b), b.on(), left, cy - Toggle.HEIGHT / 2)) {
					b.toggle();
				}
			}
			case NumberSetting n -> Slider.render(ui, n, left, top, controlW, controlH, compact ? 32 : 46);
			case ModeSetting m -> Dropdown.render(ui, m, left, top, controlW, controlH);
			case ColorSetting c -> ColorPicker.render(ui, c, left, top, controlW, controlH);
			case KeySetting k -> ui.keyButton(k, left, top, controlW, controlH);
			case ActionSetting a -> {
				String id = "act." + System.identityHashCode(a);
				if (a.destructive ? ui.confirmButton(id, a.label, left, top, controlW, controlH)
					: ui.button(id, a.label, null, left, top, controlW, controlH, Button.Style.NORMAL)) {
					a.action.run();
				}
			}
			default -> {
			}
		}

		if (!(setting instanceof ActionSetting) && setting.isModified()) {
			if (rowHover && !compact) {
				if (ui.iconButton("rst." + System.identityHashCode(setting), Icons.ROTATE_CCW, left - 19, cy - 7, 14, Theme.subText())) {
					setting.reset();
				}
			} else {
				ui.d.circle(x + 4.5f, twoLines ? cy - 5 : cy, 1.25f, Colors.withAlpha(Theme.accent(), 0.9f));
			}
		}
		if (compact && setting.isModified() && ui.rightClicked(x, y, w, h)) {
			setting.reset();
		}
	}
}
