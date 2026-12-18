package dev.blade.modules.combat;

import dev.blade.gui.Icons;
import dev.blade.hud.TextHud;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.tracker.CombatTracker;
import java.util.List;

public final class ComboCounter extends TextHud {
	private final NumberSetting timeout = add(new NumberSetting("Reset after", 3, 1, 10, 0.5, " s").desc("Time without a hit before the combo ends"));
	private final NumberSetting minimum = add(new NumberSetting("Show from", 1, 0, 10, 1, " hits").desc("Hidden while the combo is shorter than this"));
	private final BoolSetting best = add(new BoolSetting("Show best combo", false));

	public ComboCounter() {
		super("Combo Counter", "Consecutive hits without being hit back", Icons.FLAME, AnchorX.CENTER, AnchorY.MIDDLE, 0, 28, Category.COMBAT, Category.HUD);
		textAppearance();
		enabledByDefault();
	}

	private int combo() {
		return CombatTracker.combo((long) (timeout.get() * 1000));
	}

	@Override
	protected boolean hasContent() {
		return mc.player != null && combo() >= minimum.i();
	}

	@Override
	protected void rows(List<Row> out, boolean preview) {
		int combo = combo();
		out.add(new Row("Combo", Integer.toString(preview && combo == 0 ? 5 : combo)));
		if (best.on()) {
			out.add(new Row("Best", Integer.toString(CombatTracker.bestCombo)));
		}
	}
}
