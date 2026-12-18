package dev.blade.gui.components;

import dev.blade.gui.Icons;
import dev.blade.gui.Theme;
import dev.blade.gui.Ui;
import dev.blade.modules.settings.ColorSetting;
import dev.blade.utils.Colors;
import dev.blade.utils.Fonts;

public final class ColorPicker extends Popup {
	private static final int[] SWATCHES = {0xFF8B5CF6, 0xFFC084FC, 0xFFEC4899, 0xFFF87171, 0xFFF97316, 0xFFFBBF24, 0xFF34D399, 0xFF22D3EE, 0xFF3B82F6, 0xFFFFFFFF};
	private static final float PAD = 8;

	private final ColorSetting setting;
	private final TextField hex = new TextField("", 9);
	// Kept here because hue and saturation are lost when converting greys and black to RGB.
	private float hue;
	private float sat;
	private float val;
	private int known;

	private ColorPicker(Ui ui, ColorSetting setting, float ax, float ay, float aw, float ah) {
		this.setting = setting;
		w = 152;
		h = PAD * 2 + 80 + 14 + (setting.hasAlpha ? 14 : 0) + 24 + 14;
		sync();
		placeAt(ui, ax, ay, aw, ah);
	}

	private void sync() {
		known = setting.get();
		float[] hsv = Colors.toHsv(known);
		if (hsv[1] > 0 && hsv[2] > 0) {
			hue = hsv[0];
		}
		sat = hsv[1];
		val = hsv[2];
		hex.setText(format(known));
	}

	private String format(int color) {
		return setting.hasAlpha ? String.format("#%08X", color) : String.format("#%06X", color & 0xFFFFFF);
	}

	public static void render(Ui ui, ColorSetting setting, float x, float y, float w, float h) {
		boolean open = ui.popup() instanceof ColorPicker p && p.setting == setting;
		float hover = ui.hoverAnim("col." + System.identityHashCode(setting), x, y, w, h);
		ui.d.round(x, y, w, h, Theme.smallRadius(), Colors.lerp(Theme.control(), Theme.controlHover(), hover));
		if (open) {
			ui.d.border(x, y, w, h, Theme.smallRadius(), 0.75f, Theme.accent());
		}
		float s = h - 7;
		swatch(ui, x + 4, y + 3.5f, s, setting.get());
		ui.text(Fonts.UI, String.format("#%06X", setting.get() & 0xFFFFFF), x + s + 9, y + h / 2, 7.5f, Theme.text());
		if (ui.clicked(x, y, w, h)) {
			ui.open(new ColorPicker(ui, setting, x, y, w, h));
		}
	}

	private static void swatch(Ui ui, float x, float y, float s, int color) {
		if (Colors.alpha(color) < 255) {
			ui.d.round(x, y, s, s, 2.5f, 0xFF8A8A92);
			ui.d.rect(x, y, s / 2, s / 2, 0xFFC8C8CE);
			ui.d.rect(x + s / 2, y + s / 2, s / 2, s / 2, 0xFFC8C8CE);
		}
		ui.d.round(x, y, s, s, 2.5f, color);
		ui.d.border(x, y, s, s, 2.5f, 0.5f, Colors.withAlpha(0xFFFFFF, 0.25f));
	}

	private void apply(int alpha) {
		int color = Colors.hsv(hue, sat, val) & 0xFFFFFF | alpha << 24;
		setting.set(color);
		known = setting.get();
		hex.setText(format(known));
	}

	@Override
	public void render(Ui ui) {
		if (setting.get() != known) {
			sync();
		}
		ui.d.shadow(x, y, w, h, 8, 14, 0x80000000);
		ui.d.round(x, y, w, h, Math.min(Theme.radius(), 9), Theme.cardHover());
		ui.d.border(x, y, w, h, Math.min(Theme.radius(), 9), 0.75f, Theme.line());
		float ix = x + PAD;
		float iy = y + PAD;
		float iw = w - PAD * 2;
		int alpha = Colors.alpha(setting.get());

		ui.d.gradient(ix, iy, iw, 80, 0xFFFFFFFF, Colors.hsv(hue, 1, 1), false);
		ui.d.gradient(ix, iy, iw, 80, 0x00000000, 0xFF000000, true);
		if (ui.drag("cp.sv", ix, iy, iw, 80)) {
			sat = Math.clamp((ui.mx - ix) / iw, 0f, 1f);
			val = 1 - Math.clamp((ui.my - iy) / 80, 0f, 1f);
			apply(alpha);
		}
		float kx = ix + sat * iw;
		float ky = iy + (1 - val) * 80;
		ui.d.circle(kx, ky, 4.5f, 0xFF000000);
		ui.d.circle(kx, ky, 4, 0xFFFFFFFF);
		ui.d.circle(kx, ky, 2.75f, Colors.hsv(hue, sat, val));
		iy += 86;

		for (int i = 0; i < 6; i++) {
			ui.d.gradient(ix + iw * i / 6, iy, iw / 6, 7, Colors.hsv(i / 6f, 1, 1), Colors.hsv((i + 1) / 6f, 1, 1), false);
		}
		if (ui.drag("cp.hue", ix, iy - 2, iw, 11)) {
			hue = Math.clamp((ui.mx - ix) / iw, 0f, 0.9999f);
			apply(alpha);
		}
		knob(ui, ix + hue * iw, iy);
		iy += 14;

		if (setting.hasAlpha) {
			ui.d.rect(ix, iy, iw, 7, 0xFF3A3A42);
			ui.d.gradient(ix, iy, iw, 7, setting.get() & 0xFFFFFF, setting.get() | 0xFF000000, false);
			if (ui.drag("cp.alpha", ix, iy - 2, iw, 11)) {
				alpha = Math.round(Math.clamp((ui.mx - ix) / iw, 0f, 1f) * 255);
				apply(alpha);
			}
			knob(ui, ix + alpha / 255f * iw, iy);
			iy += 14;
		}

		ui.textField(hex, ix, iy, iw - 24, 17);
		if (ui.isFocused(hex)) {
			String digits = hex.text().replace("#", "");
			if (digits.matches(setting.hasAlpha ? "[0-9A-Fa-f]{6}|[0-9A-Fa-f]{8}" : "[0-9A-Fa-f]{6}")) {
				int parsed = (int) Long.parseLong(digits, 16);
				int color = digits.length() == 6 ? parsed | alpha << 24 : parsed;
				if (color != setting.get()) {
					setting.set(color);
					String typed = hex.text();
					sync();
					hex.setText(typed);
				}
			}
		}
		if (ui.iconButton("cp.reset", Icons.ROTATE_CCW, ix + iw - 18, iy - 0.5f, 18, Theme.subText())) {
			setting.reset();
		}
		iy += 23;

		float step = iw / SWATCHES.length;
		for (int i = 0; i < SWATCHES.length; i++) {
			float cx = ix + step * i + step / 2;
			ui.d.circle(cx, iy + 5, ui.hovered(cx - step / 2, iy, step, 10) ? 5.5f : 4.75f, SWATCHES[i]);
			if (ui.clicked(cx - step / 2, iy, step, 10)) {
				setting.set(SWATCHES[i] & 0xFFFFFF | alpha << 24);
			}
		}
	}

	private static void knob(Ui ui, float cx, float y) {
		ui.d.round(cx - 2.5f, y - 1.5f, 5, 10, 2, 0xFF000000);
		ui.d.round(cx - 2, y - 1, 4, 9, 1.75f, 0xFFFFFFFF);
	}
}
