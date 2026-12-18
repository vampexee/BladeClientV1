package dev.blade.hud.elements;

import dev.blade.gui.Icons;
import dev.blade.gui.Theme;
import dev.blade.hud.HudModule;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ColorSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.tracker.InputTracker;
import dev.blade.utils.Colors;
import dev.blade.utils.Draw;
import dev.blade.utils.Fonts;
import java.util.Locale;
import net.minecraft.client.option.KeyBinding;

public final class Keystrokes extends HudModule {
	private final NumberSetting keySize = add(new NumberSetting("Key size", 18, 12, 32, 1));
	private final NumberSetting gap = add(new NumberSetting("Key gap", 2, 0, 6, 0.5));
	private final BoolSetting mouse = add(new BoolSetting("Mouse buttons", true));
	private final BoolSetting cps = add(new BoolSetting("CPS on mouse buttons", true).when(() -> mouse.on()));
	private final BoolSetting space = add(new BoolSetting("Space bar", true));
	private final BoolSetting sneak = add(new BoolSetting("Sneak key", false));
	private final NumberSetting fade = add(new NumberSetting("Fade time", 120, 0, 500, 10, " ms"));
	private final BoolSetting ownPressed = add(new BoolSetting("Custom pressed color", false));
	private final ColorSetting pressedColor = add(new ColorSetting("Pressed color", 0xFF9D6BFF).when(() -> ownPressed.on()));
	private final float[] glow = new float[8];
	private long lastPaint;

	public Keystrokes() {
		super("Keystrokes", "Movement keys and mouse buttons as you press them", Icons.KEYBOARD, AnchorX.RIGHT, AnchorY.BOTTOM, 64, 6, Category.HUD);
		appearance(true);
		enabledByDefault();
	}

	@Override
	protected boolean hasContent() {
		return mc.player != null;
	}

	// Keys draw their own backgrounds.
	@Override
	protected void paintBackground(Draw d) {
	}

	@Override
	protected float paddingX() {
		return 0;
	}

	@Override
	protected float paddingY() {
		return 0;
	}

	@Override
	protected void layout(Draw d, boolean preview) {
		float k = keySize.f();
		float g = gap.f();
		w = k * 3 + g * 2;
		h = k * 2 + g;
		h += mouse.on() ? k + g : 0;
		h += space.on() ? k * 0.6f + g : 0;
		h += sneak.on() ? k * 0.7f + g : 0;
	}

	private void key(Draw d, int index, boolean down, float dt, String label, String sub, float x, float y, float kw, float kh) {
		float target = down ? 1 : 0;
		float step = fade.get() <= 0 ? 1 : dt * 1000 / fade.f();
		glow[index] += Math.clamp(target - glow[index], -step, step);
		float t = glow[index];
		int accent = ownPressed.on() ? pressedColor.get() : accentColor();
		float r = Math.min(radius.f(), kh / 2);
		if (background.on()) {
			d.round(x, y, kw, kh, r, Colors.lerp(backgroundColor(), Colors.withAlpha(accent, 0.85f), t));
		} else if (t > 0) {
			d.round(x, y, kw, kh, r, Colors.withAlpha(accent, 0.85f * t));
		}
		if (background.on() && border.on()) {
			d.border(x, y, kw, kh, r, 0.75f, Colors.mulAlpha(accentColor(), 0.6f));
		}
		int color = t > 0.5f && Colors.luminance(accent) > 0.7f ? 0xFF15131C : textColor();
		float cx = x + kw / 2;
		float cy = y + kh / 2;
		if (label == null) {
			d.round(cx - kw * 0.2f, cy - 0.6f, kw * 0.4f, 1.2f, 0.6f, color);
		} else if (sub == null) {
			textCentered(d, boldFont(), label, cx, cy, textSize.f(), color);
		} else {
			textCentered(d, boldFont(), label, cx, cy - textSize.f() * 0.4f, textSize.f() * 0.9f, color);
			textCentered(d, font(), sub, cx, cy + textSize.f() * 0.55f, textSize.f() * 0.65f, Colors.mulAlpha(color, 0.8f));
		}
	}

	private static String label(KeyBinding key) {
		String text = key.getBoundKeyLocalizedText().getString().toUpperCase(Locale.ROOT);
		return text.length() <= 3 ? text : text.substring(0, 3);
	}

	@Override
	protected void paint(Draw d, boolean preview) {
		long now = System.currentTimeMillis();
		float dt = Math.min(0.1f, (now - lastPaint) / 1000f);
		lastPaint = now;
		var o = mc.options;
		float k = keySize.f();
		float g = gap.f();
		key(d, 0, o.forwardKey.isPressed(), dt, label(o.forwardKey), null, k + g, 0, k, k);
		float y = k + g;
		key(d, 1, o.leftKey.isPressed(), dt, label(o.leftKey), null, 0, y, k, k);
		key(d, 2, o.backKey.isPressed(), dt, label(o.backKey), null, k + g, y, k, k);
		key(d, 3, o.rightKey.isPressed(), dt, label(o.rightKey), null, (k + g) * 2, y, k, k);
		y += k + g;
		if (mouse.on()) {
			float half = (w - g) / 2;
			key(d, 4, o.attackKey.isPressed(), dt, "LMB", cps.on() ? InputTracker.leftCps() + " CPS" : null, 0, y, half, k);
			key(d, 5, o.useKey.isPressed(), dt, "RMB", cps.on() ? InputTracker.rightCps() + " CPS" : null, half + g, y, half, k);
			y += k + g;
		}
		if (space.on()) {
			key(d, 6, o.jumpKey.isPressed(), dt, null, null, 0, y, w, k * 0.6f);
			y += k * 0.6f + g;
		}
		if (sneak.on()) {
			key(d, 7, o.sneakKey.isPressed(), dt, "Sneak", null, 0, y, w, k * 0.7f);
		}
	}
}
