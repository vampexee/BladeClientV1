package dev.blade.modules.movement;

import dev.blade.gui.Icons;
import dev.blade.hud.TextHud;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.tracker.MovementTracker;
import java.util.List;
import java.util.Locale;

public final class MovementInformation extends TextHud {
	private final BoolSetting horizontal = add(new BoolSetting("Horizontal speed", true));
	private final BoolSetting vertical = add(new BoolSetting("Vertical speed", true));
	private final BoolSetting ground = add(new BoolSetting("Ground state", true));
	private final BoolSetting fall = add(new BoolSetting("Fall distance", false));
	private final BoolSetting angles = add(new BoolSetting("Yaw and pitch", false));

	public MovementInformation() {
		super("Movement Information", "Velocity, ground state, fall distance and view angles", Icons.MOVE, AnchorX.RIGHT, AnchorY.TOP, 110, 74, Category.MOVEMENT, Category.HUD);
		textAppearance();
	}

	private static String format(String pattern, Object... args) {
		return String.format(Locale.ROOT, pattern, args);
	}

	@Override
	protected void rows(List<Row> out, boolean preview) {
		if (horizontal.on()) {
			out.add(new Row("Horizontal", format("%.2f b/s", MovementTracker.horizontalSpeed)));
		}
		if (vertical.on()) {
			out.add(new Row("Vertical", format("%.2f b/s", MovementTracker.verticalSpeed)));
		}
		if (ground.on()) {
			out.add(new Row("State", mc.player == null || mc.player.isOnGround() ? "On ground" : "In air"));
		}
		if (fall.on()) {
			out.add(new Row("Fall", format("%.1f m", mc.player == null ? 0.0 : (double) mc.player.fallDistance)));
		}
		if (angles.on()) {
			out.add(new Row("Yaw / pitch", mc.player == null ? "0 / 0"
				: format("%.1f / %.1f", net.minecraft.util.math.MathHelper.wrapDegrees(mc.player.getYaw()), mc.player.getPitch())));
		}
	}
}
