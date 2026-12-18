package dev.blade.gui.components;

import dev.blade.gui.Theme;
import dev.blade.gui.Ui;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.utils.Colors;
import dev.blade.utils.Fonts;

public final class Slider {
	private Slider() {
	}

	public static void render(Ui ui, NumberSetting setting, float x, float y, float w, float h, float valueWidth) {
		String id = "sld." + System.identityHashCode(setting);
		float trackW = w - valueWidth - 6;
		float cy = y + h / 2;
		if (ui.drag(id, x - 4, y, trackW + 8, h)) {
			setting.set(setting.min + Math.clamp((ui.mx - x) / trackW, 0f, 1f) * (setting.max - setting.min));
		}
		boolean active = ui.isDragging(id);
		float target = (float) Math.clamp((setting.get() - setting.min) / (setting.max - setting.min), 0, 1);
		float t = ui.anim(id, target, 24);
		float hover = active ? 1 : ui.hoverAnim(id + ".h", x - 4, y, trackW + 8, h);
		ui.d.round(x, cy - 1.75f, trackW, 3.5f, 1.75f, Theme.controlHover());
		ui.d.roundGradient(x, cy - 1.75f, Math.max(3.5f, trackW * t), 3.5f, 1.75f, Theme.accent(), Colors.lerp(Theme.accent(), Theme.accent2(), 0.7f), false);
		float kx = x + trackW * t;
		if (Theme.glow() && hover > 0.05f) {
			ui.d.circle(kx, cy, 4 + hover * 4, Colors.withAlpha(Theme.accent(), 0.25f * hover));
		}
		ui.d.circle(kx, cy, 4 + hover * 0.6f, 0xFFFFFFFF);
		ui.d.circle(kx, cy, 2, Theme.accent());
		ui.textRight(Fonts.BOLD, setting.display(), x + w, cy, 7.5f, active ? Theme.accent2() : Theme.text());
	}
}
