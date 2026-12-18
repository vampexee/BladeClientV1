package dev.blade.gui.components;

import dev.blade.gui.Theme;
import dev.blade.gui.Ui;
import dev.blade.utils.Colors;
import dev.blade.utils.Fonts;

public final class Button {
	public enum Style {
		NORMAL, PRIMARY, DANGER
	}

	private Button() {
	}

	/** Returns true on the frame the button is clicked. */
	public static boolean render(Ui ui, String id, String label, String icon, float x, float y, float w, float h, Style style) {
		float hover = ui.hoverAnim("btn." + id, x, y, w, h);
		float r = Theme.smallRadius();
		int text = Theme.text();
		switch (style) {
			case PRIMARY -> {
				int boost = Colors.lerp(Theme.accent(), 0xFFFFFFFF, hover * 0.12f);
				ui.d.roundGradient(x, y, w, h, r, boost, Colors.lerp(Theme.accent(), Theme.accent2(), 0.45f + hover * 0.2f), false);
				text = Theme.onAccent();
			}
			case DANGER -> {
				ui.d.round(x, y, w, h, r, Colors.lerp(Theme.control(), 0xFFDC2626, 0.25f + hover * 0.45f));
				text = hover > 0.5f ? 0xFFFFFFFF : Theme.text();
			}
			default -> ui.d.round(x, y, w, h, r, Colors.lerp(Theme.control(), Theme.controlHover(), hover));
		}
		String shown = ui.trim(Fonts.BOLD, label, 7.5f, w - (icon != null ? 18 : 6));
		float labelW = ui.width(Fonts.BOLD, shown, 7.5f);
		float total = labelW + (icon != null ? 12 : 0);
		float cx = x + (w - total) / 2;
		if (icon != null) {
			ui.d.icon(icon, cx + 4, y + h / 2, 9, text);
			cx += 12;
		}
		ui.text(Fonts.BOLD, shown, cx, y + h / 2, 7.5f, text);
		return ui.clicked(x, y, w, h);
	}
}
