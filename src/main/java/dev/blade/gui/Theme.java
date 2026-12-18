package dev.blade.gui;

import dev.blade.modules.ModuleManager;
import dev.blade.modules.misc.GuiAnimationSettings;
import dev.blade.modules.misc.ThemeColors;
import dev.blade.modules.misc.ThemeLayout;
import dev.blade.utils.Colors;

/** Resolved interface colours. Surfaces and text are derived from the background so any base colour stays readable. */
public final class Theme {
	private Theme() {
	}

	private static ThemeColors colors() {
		return ModuleManager.get(ThemeColors.class);
	}

	private static ThemeLayout layout() {
		return ModuleManager.get(ThemeLayout.class);
	}

	public static int accent() {
		return colors().primary.get();
	}

	public static int accent2() {
		return colors().secondary.get();
	}

	public static int background() {
		return colors().background.get();
	}

	public static float panelAlpha() {
		return 1 - colors().transparency.f() / 100f;
	}

	public static float dim() {
		return colors().dim.f() / 100f;
	}

	public static boolean isLight() {
		return Colors.luminance(background()) > 0.5f;
	}

	private static int raise(float amount) {
		return Colors.lerp(background(), isLight() ? 0xFF000000 : 0xFFFFFFFF, amount);
	}

	public static int sidebar() {
		return Colors.lerp(background(), 0xFF000000, isLight() ? 0.04f : 0.22f);
	}

	public static int card() {
		return raise(0.035f);
	}

	public static int cardHover() {
		return raise(0.07f);
	}

	public static int control() {
		return raise(0.09f);
	}

	public static int controlHover() {
		return raise(0.14f);
	}

	public static int line() {
		return Colors.withAlpha(isLight() ? 0xFF000000 : 0xFFFFFFFF, 0.07f);
	}

	public static int text() {
		return isLight() ? 0xFF1B1823 : 0xFFF5F3FA;
	}

	public static int subText() {
		return Colors.lerp(background(), text(), 0.58f);
	}

	/** Text on top of the accent colour. */
	public static int onAccent() {
		return Colors.luminance(accent()) > 0.68f ? 0xFF15131C : 0xFFFFFFFF;
	}

	public static float radius() {
		return layout().radius.f();
	}

	public static float smallRadius() {
		return Math.min(radius(), 6) * 0.85f;
	}

	public static float textScale() {
		return layout().textSize.f() / 100f;
	}

	public static float uiScale() {
		return layout().uiScale.f();
	}

	public static boolean blur() {
		return layout().blur.on();
	}

	public static boolean glow() {
		return layout().glow.on();
	}

	public static GuiAnimationSettings animation() {
		return ModuleManager.get(GuiAnimationSettings.class);
	}

	public static boolean animationsOn() {
		return animation().isEnabled();
	}
}
