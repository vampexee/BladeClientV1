package dev.blade.hud.elements;

import dev.blade.gui.Icons;
import dev.blade.hud.TextHud;
import dev.blade.modules.Category;
import dev.blade.modules.settings.ActionSetting;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.tracker.CombatTracker;
import dev.blade.tracker.MovementTracker;
import dev.blade.tracker.SessionTracker;
import java.util.List;
import java.util.Locale;

public final class SessionStatistics extends TextHud {
	private final BoolSetting time = add(new BoolSetting("Play time", true));
	private final BoolSetting kills = add(new BoolSetting("Kills", true));
	private final BoolSetting deaths = add(new BoolSetting("Deaths", true));
	private final BoolSetting ratio = add(new BoolSetting("K/D ratio", true));
	private final BoolSetting combo = add(new BoolSetting("Best combo", false));
	private final BoolSetting distance = add(new BoolSetting("Distance", false));

	public SessionStatistics() {
		super("Session Statistics", "Kills, deaths and play time since launch", Icons.CHART_COLUMN, AnchorX.RIGHT, AnchorY.TOP, 6, 74, Category.HUD);
		add(new ActionSetting("Reset session", "Reset", true, SessionTracker::resetSession));
		textAppearance();
	}

	@Override
	protected void rows(List<Row> out, boolean preview) {
		if (time.on()) {
			out.add(new Row("Played", SessionTracker.sessionTime()));
		}
		if (kills.on()) {
			out.add(new Row("Kills", Integer.toString(CombatTracker.kills)));
		}
		if (deaths.on()) {
			out.add(new Row("Deaths", Integer.toString(CombatTracker.deaths)));
		}
		if (ratio.on()) {
			out.add(new Row("K/D", String.format(Locale.ROOT, "%.2f", CombatTracker.kills / (double) Math.max(1, CombatTracker.deaths))));
		}
		if (combo.on()) {
			out.add(new Row("Best combo", Integer.toString(CombatTracker.bestCombo)));
		}
		if (distance.on()) {
			double m = MovementTracker.distance;
			out.add(new Row("Distance", m >= 1000 ? String.format(Locale.ROOT, "%.2f km", m / 1000) : Math.round(m) + " m"));
		}
	}
}
