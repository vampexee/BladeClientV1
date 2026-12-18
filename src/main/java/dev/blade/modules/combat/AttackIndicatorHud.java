package dev.blade.modules.combat;

import dev.blade.gui.Icons;
import dev.blade.hud.HudModule;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.utils.Colors;
import dev.blade.utils.Draw;

public final class AttackIndicatorHud extends HudModule {
	private final ModeSetting style = add(new ModeSetting("Style", "Bar", "Bar", "Ring", "Percent"));
	private final NumberSetting length = add(new NumberSetting("Size", 22, 10, 80, 1));
	private final NumberSetting thickness = add(new NumberSetting("Thickness", 2.5, 1, 8, 0.5).when(() -> !style.is("Percent")));
	private final BoolSetting hideFull = add(new BoolSetting("Hide when charged", true));

	public AttackIndicatorHud() {
		super("Attack Indicator", "Replaces the vanilla attack cooldown indicator", Icons.TIMER, AnchorX.CENTER, AnchorY.MIDDLE, 0, 14, Category.COMBAT, Category.HUD);
		appearance(false);
	}

	private float progress() {
		return mc.player == null ? 0.65f : mc.player.getAttackCooldownProgress(mc.getRenderTickCounter().getTickProgress(false));
	}

	@Override
	protected boolean hasContent() {
		return mc.player != null && !mc.player.isSpectator() && mc.options.getPerspective().isFirstPerson() && !(hideFull.on() && progress() >= 1);
	}

	private String label(boolean preview) {
		return Math.round((preview ? 0.65f : progress()) * 100) + "%";
	}

	@Override
	protected void layout(Draw d, boolean preview) {
		switch (style.get()) {
			case "Bar" -> {
				w = length.f();
				h = thickness.f();
			}
			case "Ring" -> w = h = length.f();
			default -> {
				w = d.width(boldFont(), "100%", textSize.f());
				h = textSize.f() * 1.2f;
			}
		}
	}

	@Override
	protected void paint(Draw d, boolean preview) {
		float t = preview ? 0.65f : progress();
		int track = Colors.withAlpha(0x000000, 0.45f);
		float size = length.f();
		float thick = thickness.f();
		switch (style.get()) {
			case "Bar" -> {
				d.round(0, 0, size, thick, thick / 2, track);
				if (t > 0) {
					d.round(0, 0, Math.max(thick, size * t), thick, thick / 2, accentColor());
				}
			}
			case "Ring" -> {
				d.arc(size / 2, size / 2, (size - thick) / 2, thick, 0, 1, track);
				d.arc(size / 2, size / 2, (size - thick) / 2, thick, 0, t, accentColor());
			}
			default -> textCentered(d, boldFont(), label(preview), (w - paddingX() * 2) / 2, textSize.f() * 0.6f, textSize.f(), t >= 1 ? accentColor() : textColor());
		}
	}
}
