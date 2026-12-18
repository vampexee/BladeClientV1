package dev.blade.modules.visuals;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.settings.ColorSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.utils.Colors;

/** One palette for the whole HUD, overriding per-element colours while enabled. */
public final class CustomHudColors extends Module {
	private final ModeSetting mode = add(new ModeSetting("Accent mode", "Solid", "Solid", "Gradient", "Rainbow"));
	private final ColorSetting first = add(new ColorSetting("Accent color", 0xFF9D6BFF).when(() -> !mode.is("Rainbow")));
	private final ColorSetting second = add(new ColorSetting("Second color", 0xFFE879F9).when(() -> mode.is("Gradient")));
	private final NumberSetting speed = add(new NumberSetting("Cycle speed", 30, 5, 100, 5, "%").when(() -> !mode.is("Solid")));
	private final NumberSetting saturation = add(new NumberSetting("Saturation", 55, 10, 100, 1, "%").when(() -> mode.is("Rainbow")));
	public final ColorSetting text = add(new ColorSetting("Text color", 0xFFFFFFFF));
	public final ColorSetting background = add(new ColorSetting("Background color", 0xA80E0D14, true));

	public CustomHudColors() {
		super("Custom HUD Colors", "One palette for every HUD element", Icons.PAINTBRUSH, Category.VISUALS);
	}

	public int accent(float x, float y) {
		if (mode.is("Solid")) {
			return first.get();
		}
		double period = 200_000.0 / speed.get();
		float phase = (float) ((System.currentTimeMillis() % (long) period) / period + (x + y) * 0.0015);
		phase -= (float) Math.floor(phase);
		return mode.is("Rainbow") ? Colors.hsv(phase, saturation.f() / 100f, 1)
			: Colors.lerp(first.get(), second.get(), 0.5f - 0.5f * (float) Math.cos(phase * Math.PI * 2));
	}
}
