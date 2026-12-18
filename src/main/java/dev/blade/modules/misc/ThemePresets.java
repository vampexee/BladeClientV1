package dev.blade.modules.misc;

import dev.blade.gui.CustomPage;
import dev.blade.gui.Icons;
import dev.blade.gui.Theme;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.ModuleManager;
import dev.blade.utils.Colors;
import dev.blade.utils.Fonts;

public final class ThemePresets extends Module {
	private record Preset(String name, int primary, int secondary, int background) {
	}

	private static final Preset[] PRESETS = {
		new Preset("Violet Edge", 0xFF8B5CF6, 0xFFC084FC, 0xFF0F0E14),
		new Preset("Midnight", 0xFF6366F1, 0xFF818CF8, 0xFF0B0D17),
		new Preset("Crimson", 0xFFE11D48, 0xFFFB7185, 0xFF130D10),
		new Preset("Ocean", 0xFF0EA5E9, 0xFF22D3EE, 0xFF0B1116),
		new Preset("Emerald", 0xFF10B981, 0xFF6EE7B7, 0xFF0C1210),
		new Preset("Ember", 0xFFF97316, 0xFFFBBF24, 0xFF14100C),
		new Preset("Sakura", 0xFFEC4899, 0xFFF9A8D4, 0xFF140E13),
		new Preset("Graphite", 0xFF9CA3AF, 0xFFE5E7EB, 0xFF101012),
		new Preset("Daylight", 0xFF7C3AED, 0xFFA855F7, 0xFFF1F0F6),
	};

	public ThemePresets() {
		super("Theme Presets", "Ready-made palettes", Icons.SPARKLES, Category.THEME);
		settingsOnly();
	}

	@Override
	public CustomPage customPage() {
		return (ui, x, y, width) -> {
			ThemeColors colors = ModuleManager.get(ThemeColors.class);
			float gap = 8;
			float w = (width - gap * 2) / 3;
			float h = 62;
			for (int i = 0; i < PRESETS.length; i++) {
				Preset p = PRESETS[i];
				float px = x + i % 3 * (w + gap);
				float py = y + i / 3 * (h + gap);
				boolean active = colors.primary.get() == p.primary && colors.secondary.get() == p.secondary && colors.background.get() == p.background;
				float hover = ui.anim("preset." + i, ui.hovered(px, py, w, h) ? 1 : 0);
				float r = Math.min(Theme.radius(), 10);
				ui.d.round(px, py, w, h, r, p.background);
				ui.d.border(px, py, w, h, r, active ? 1.25f : 0.75f, active ? p.primary : Colors.lerp(Theme.line(), p.primary, hover * 0.7f));
				ui.d.roundGradient(px + 10, py + 11, w - 20, 6, 3, p.primary, p.secondary, false);
				int text = Colors.luminance(p.background) > 0.5f ? 0xFF1B1823 : 0xFFFFFFFF;
				ui.d.round(px + 10, py + 23, (w - 20) * 0.7f, 3, 1.5f, Colors.withAlpha(text, 0.18f));
				ui.d.round(px + 10, py + 30, (w - 20) * 0.45f, 3, 1.5f, Colors.withAlpha(text, 0.10f));
				ui.text(Fonts.BOLD, p.name, px + 10, py + 48, 8, text);
				if (active) {
					ui.d.icon(Icons.CHECK, px + w - 15, py + 48, 9, p.primary);
				}
				if (ui.clicked(px, py, w, h)) {
					colors.primary.set(p.primary);
					colors.secondary.set(p.secondary);
					colors.background.set(p.background);
				}
			}
			return (float) Math.ceil(PRESETS.length / 3.0) * (h + gap);
		};
	}
}
