package dev.blade.modules.combat;

import dev.blade.gui.Icons;
import dev.blade.hud.TextHud;
import dev.blade.modules.Category;
import dev.blade.modules.settings.ActionSetting;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.tracker.CombatTracker;
import java.util.List;
import java.util.Locale;

public final class HitCounter extends TextHud {
	private final BoolSetting accuracy = add(new BoolSetting("Show accuracy", true).desc("Confirmed hits out of attacks that reached an entity"));
	private final BoolSetting distance = add(new BoolSetting("Show last hit distance", false).desc("Blocks between your eyes and the target's hitbox"));

	public HitCounter() {
		super("Hit Counter", "Hits the server confirmed this session", Icons.HASH, AnchorX.LEFT, AnchorY.TOP, 84, 6, Category.COMBAT, Category.HUD);
		add(new ActionSetting("Reset counter", "Reset", false, () -> CombatTracker.hits = CombatTracker.attacks = 0));
		textAppearance();
	}

	@Override
	protected void rows(List<Row> out, boolean preview) {
		int hits = CombatTracker.hits;
		String value = Integer.toString(hits);
		if (accuracy.on() && CombatTracker.attacks > 0) {
			value += " (" + Math.min(100, Math.round(hits * 100f / CombatTracker.attacks)) + "%)";
		}
		out.add(new Row("Hits", value));
		if (distance.on()) {
			out.add(new Row("Distance", String.format(Locale.ROOT, "%.2f", CombatTracker.lastReach)));
		}
	}
}
