package dev.blade.hud.elements;

import dev.blade.gui.Icons;
import dev.blade.hud.TextHud;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.tracker.MovementTracker;
import java.util.List;
import java.util.Locale;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class Coordinates extends TextHud {
	private final ModeSetting arrangement = add(new ModeSetting("Layout", "Single line", "Single line", "Stacked"));
	private final NumberSetting decimals = add(new NumberSetting("Decimals", 0, 0, 3, 1));
	private final BoolSetting facing = add(new BoolSetting("Show facing", false));
	private final BoolSetting nether = add(new BoolSetting("Show linked dimension", false).desc("Matching Nether or Overworld position"));

	public Coordinates() {
		super("Coordinates", "Your current position", Icons.MAP_PIN, AnchorX.LEFT, AnchorY.TOP, 6, 82, Category.HUD);
		textAppearance();
		enabledByDefault();
	}

	private String number(double v) {
		return decimals.i() == 0 ? Integer.toString((int) Math.floor(v)) : String.format(Locale.ROOT, "%." + decimals.i() + "f", v);
	}

	@Override
	protected void rows(List<Row> out, boolean preview) {
		Vec3d pos = mc.player != null ? mc.player.getEntityPos() : new Vec3d(128, 64, -256);
		if (arrangement.is("Stacked")) {
			out.add(new Row("X", number(pos.x)));
			out.add(new Row("Y", number(pos.y)));
			out.add(new Row("Z", number(pos.z)));
		} else {
			out.add(new Row("XYZ", number(pos.x) + ", " + number(pos.y) + ", " + number(pos.z)));
		}
		if (facing.on()) {
			out.add(new Row("Facing", mc.player == null ? "N" : MovementTracker.facing(mc.player.getYaw())));
		}
		if (nether.on()) {
			boolean inNether = mc.world != null && mc.world.getRegistryKey() == World.NETHER;
			if (inNether || mc.world == null || mc.world.getRegistryKey() == World.OVERWORLD) {
				double k = inNether ? 8 : 0.125;
				out.add(new Row(inNether ? "Overworld" : "Nether", number(pos.x * k) + ", " + number(pos.z * k)));
			}
		}
	}
}
