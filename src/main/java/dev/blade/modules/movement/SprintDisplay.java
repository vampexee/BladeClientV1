package dev.blade.modules.movement;

import dev.blade.gui.Icons;
import dev.blade.hud.TextHud;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import java.util.List;

public final class SprintDisplay extends TextHud {
	private final BoolSetting toggled = add(new BoolSetting("Show toggle state", true).desc("Marks sprint or sneak set to toggle in the controls"));
	private final BoolSetting hideIdle = add(new BoolSetting("Hide when idle", false));

	public SprintDisplay() {
		super("Sprint Display", "Whether you are sprinting, sneaking, flying or gliding", Icons.FOOTPRINTS, AnchorX.LEFT, AnchorY.BOTTOM, 6, 6, Category.MOVEMENT, Category.HUD);
		textAppearance();
	}

	private String state() {
		if (mc.player == null) {
			return "Sprinting";
		}
		if (mc.player.isGliding()) {
			return "Gliding";
		}
		if (mc.player.getAbilities().flying) {
			return "Flying";
		}
		if (mc.player.isSwimming()) {
			return "Swimming";
		}
		if (mc.player.isSneaking()) {
			return toggled.on() && mc.options.getSneakToggled().getValue() ? "Sneaking (toggled)" : "Sneaking";
		}
		if (mc.player.isSprinting()) {
			return toggled.on() && mc.options.getSprintToggled().getValue() ? "Sprinting (toggled)" : "Sprinting";
		}
		return null;
	}

	@Override
	protected boolean hasContent() {
		return mc.player != null && !(hideIdle.on() && state() == null);
	}

	@Override
	protected void rows(List<Row> out, boolean preview) {
		String state = state();
		out.add(new Row(null, state != null ? state : preview ? "Sprinting" : "Walking"));
	}
}
