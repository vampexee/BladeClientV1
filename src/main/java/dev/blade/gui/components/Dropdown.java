package dev.blade.gui.components;

import dev.blade.gui.Icons;
import dev.blade.gui.Theme;
import dev.blade.gui.Ui;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.utils.Colors;
import dev.blade.utils.Fonts;

public final class Dropdown extends Popup {
	private static final float ROW = 17;
	private final ModeSetting setting;

	private Dropdown(Ui ui, ModeSetting setting, float ax, float ay, float aw, float ah) {
		this.setting = setting;
		for (String option : setting.options) {
			w = Math.max(w, ui.width(Fonts.UI, option, 7.5f) + 32);
		}
		w = Math.max(w, aw);
		h = setting.options.size() * ROW + 6;
		placeAt(ui, ax, ay, aw, ah);
	}

	public static void render(Ui ui, ModeSetting setting, float x, float y, float w, float h) {
		boolean open = ui.popup() instanceof Dropdown d && d.setting == setting;
		float hover = ui.hoverAnim("dd." + System.identityHashCode(setting), x, y, w, h);
		ui.d.round(x, y, w, h, Theme.smallRadius(), Colors.lerp(Theme.control(), Theme.controlHover(), hover));
		if (open) {
			ui.d.border(x, y, w, h, Theme.smallRadius(), 0.75f, Theme.accent());
		}
		ui.text(Fonts.UI, ui.trim(Fonts.UI, setting.get(), 7.5f, w - 24), x + 7, y + h / 2, 7.5f, Theme.text());
		ui.d.icon(Icons.CHEVRON_DOWN, x + w - 10, y + h / 2, 8, Theme.subText());
		if (ui.clicked(x, y, w, h)) {
			ui.open(new Dropdown(ui, setting, x, y, w, h));
		}
	}

	@Override
	public void render(Ui ui) {
		float t = ui.popupProgress();
		ui.d.shadow(x, y, w, h, 6, 12, 0x70000000);
		ui.d.round(x, y, w, h * t, Theme.smallRadius(), Theme.control());
		ui.d.border(x, y, w, h * t, Theme.smallRadius(), 0.75f, Theme.line());
		float oy = y + 3;
		for (String option : setting.options) {
			if (oy + ROW > y + h * t + 1) {
				break;
			}
			boolean selected = setting.is(option);
			if (ui.hovered(x + 3, oy, w - 6, ROW)) {
				ui.d.round(x + 3, oy, w - 6, ROW, Theme.smallRadius() * 0.8f, Colors.withAlpha(Theme.accent(), 0.22f));
			}
			ui.text(selected ? Fonts.BOLD : Fonts.UI, option, x + 9, oy + ROW / 2, 7.5f, selected ? Theme.accent2() : Theme.text());
			if (selected) {
				ui.d.icon(Icons.CHECK, x + w - 12, oy + ROW / 2, 8, Theme.accent2());
			}
			if (ui.clicked(x + 3, oy, w - 6, ROW)) {
				setting.set(option);
				ui.close();
			}
			oy += ROW;
		}
	}
}
