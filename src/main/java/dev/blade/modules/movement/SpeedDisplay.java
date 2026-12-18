package dev.blade.modules.movement;

import dev.blade.gui.Icons;
import dev.blade.hud.TextHud;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.tracker.MovementTracker;
import java.util.List;
import java.util.Locale;

public final class SpeedDisplay extends TextHud {
	private final ModeSetting unit = add(new ModeSetting("Unit", "Blocks per second", "Blocks per second", "Kilometers per hour", "Miles per hour"));
	private final BoolSetting vertical = add(new BoolSetting("Include vertical speed", false));
	private final NumberSetting decimals = add(new NumberSetting("Decimals", 2, 0, 3, 1));

	public SpeedDisplay() {
		super("Speed Display", "How fast you are moving", Icons.ACTIVITY, AnchorX.LEFT, AnchorY.TOP, 6, 63, Category.MOVEMENT, Category.HUD);
		textAppearance();
	}

	@Override
	protected void rows(List<Row> out, boolean preview) {
		double speed = vertical.on() ? MovementTracker.totalSpeed : MovementTracker.horizontalSpeed;
		String suffix = " b/s";
		if (unit.is("Kilometers per hour")) {
			speed *= 3.6;
			suffix = " km/h";
		} else if (unit.is("Miles per hour")) {
			speed *= 2.23694;
			suffix = " mph";
		}
		out.add(new Row("Speed", String.format(Locale.ROOT, "%." + decimals.i() + "f", speed) + suffix));
	}
}
