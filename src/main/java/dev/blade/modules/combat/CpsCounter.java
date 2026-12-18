package dev.blade.modules.combat;

import dev.blade.gui.Icons;
import dev.blade.hud.TextHud;
import dev.blade.modules.Category;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.tracker.InputTracker;
import java.util.List;

public final class CpsCounter extends TextHud {
	private final ModeSetting buttons = add(new ModeSetting("Buttons", "Left and right", "Left and right", "Left only", "Right only"));
	private final ModeSetting separator = add(new ModeSetting("Separator", "|", "|", "/", "-", "•").when(() -> buttons.is("Left and right")));

	public CpsCounter() {
		super("CPS Counter", "Clicks per second for both mouse buttons", Icons.MOUSE_POINTER_CLICK, AnchorX.LEFT, AnchorY.TOP, 6, 25, Category.COMBAT, Category.HUD);
		textAppearance();
		enabledByDefault();
	}

	@Override
	protected void rows(List<Row> out, boolean preview) {
		String value = switch (buttons.get()) {
			case "Left only" -> Integer.toString(InputTracker.leftCps());
			case "Right only" -> Integer.toString(InputTracker.rightCps());
			default -> InputTracker.leftCps() + " " + separator.get() + " " + InputTracker.rightCps();
		};
		out.add(new Row("CPS", value));
	}
}
