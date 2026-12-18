package dev.blade.modules.movement;

import dev.blade.gui.Icons;
import dev.blade.hud.TextHud;
import dev.blade.modules.Category;
import dev.blade.modules.settings.ActionSetting;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.tracker.MovementTracker;
import java.util.List;
import java.util.Locale;

public final class JumpStatistics extends TextHud {
	private final BoolSetting count = add(new BoolSetting("Jump count", true));
	private final BoolSetting height = add(new BoolSetting("Jump height", true));
	private final BoolSetting distance = add(new BoolSetting("Jump distance", true));
	private final BoolSetting best = add(new BoolSetting("Best distance", false));
	private final BoolSetting air = add(new BoolSetting("Air time", false));

	public JumpStatistics() {
		super("Jump Statistics", "Height, distance and count of your jumps", Icons.ARROW_UP, AnchorX.RIGHT, AnchorY.TOP, 6, 130, Category.MOVEMENT, Category.HUD);
		add(new ActionSetting("Reset jumps", "Reset", false, MovementTracker::resetJumps));
		textAppearance();
	}

	private static String meters(double v) {
		return String.format(Locale.ROOT, "%.2f m", v);
	}

	@Override
	protected void rows(List<Row> out, boolean preview) {
		if (count.on()) {
			out.add(new Row("Jumps", Integer.toString(MovementTracker.jumps)));
		}
		if (height.on()) {
			out.add(new Row("Height", meters(MovementTracker.lastJumpHeight)));
		}
		if (distance.on()) {
			out.add(new Row("Distance", meters(MovementTracker.lastJumpDistance)));
		}
		if (best.on()) {
			out.add(new Row("Best", meters(MovementTracker.bestJumpDistance)));
		}
		if (air.on()) {
			out.add(new Row("Air time", String.format(Locale.ROOT, "%.2f s", MovementTracker.lastAirTicks / 20.0)));
		}
	}
}
