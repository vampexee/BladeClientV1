package dev.blade.gui.components;

import dev.blade.gui.Theme;
import dev.blade.gui.Ui;
import dev.blade.utils.Colors;

public final class Toggle {
	public static final float WIDTH = 23;
	public static final float HEIGHT = 12.5f;

	private Toggle() {
	}

	/** Returns true on the frame the switch is clicked. */
	public static boolean render(Ui ui, String id, boolean on, float x, float y) {
		float t = ui.anim("tgl." + id, on ? 1 : 0);
		float hover = ui.hoverAnim("tglh." + id, x, y, WIDTH, HEIGHT);
		if (Theme.glow() && t > 0.05f) {
			ui.d.shadow(x, y, WIDTH, HEIGHT, HEIGHT / 2, 5, Colors.withAlpha(Theme.accent(), 0.35f * t));
		}
		int off = Colors.lerp(Theme.control(), Theme.controlHover(), hover);
		ui.d.roundGradient(x, y, WIDTH, HEIGHT, HEIGHT / 2, Colors.lerp(off, Theme.accent(), t), Colors.lerp(off, Colors.lerp(Theme.accent(), Theme.accent2(), 0.5f), t), false);
		float r = HEIGHT / 2 - 2;
		float cx = x + HEIGHT / 2 + t * (WIDTH - HEIGHT);
		ui.d.circle(cx, y + HEIGHT / 2, r, Colors.lerp(Theme.subText(), 0xFFFFFFFF, t));
		return ui.clicked(x - 3, y - 3, WIDTH + 6, HEIGHT + 6);
	}
}
