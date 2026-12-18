package dev.blade.gui.components;

import dev.blade.gui.Icons;
import dev.blade.gui.Theme;
import dev.blade.gui.Ui;
import dev.blade.hud.HudModule;
import dev.blade.modules.Module;
import dev.blade.modules.settings.Setting;
import dev.blade.utils.Colors;
import dev.blade.utils.Fonts;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** All settings of a module in collapsible groups. */
public final class SettingsList {
	private static final Set<String> COLLAPSED = new HashSet<>();

	private SettingsList() {
	}

	public static void expand(Module module, Setting<?> setting) {
		COLLAPSED.remove(module.id + "/" + setting.group());
	}

	/** Returns the height used. {@code highlight} flashes one setting, for search results. */
	public static float render(Ui ui, Module module, float x, float y, float w, boolean compact, Setting<?> highlight, float highlightAlpha) {
		Map<String, List<Setting<?>>> groups = new LinkedHashMap<>();
		for (Setting<?> setting : module.settings()) {
			if (setting.isVisible()) {
				groups.computeIfAbsent(setting.group(), g -> new ArrayList<>()).add(setting);
			}
		}
		float start = y;
		if (compact && groups.containsKey(HudModule.APPEARANCE)) {
			// Look settings matter most in the HUD editor.
			y += group(ui, module, HudModule.APPEARANCE, groups.remove(HudModule.APPEARANCE), x, y, w, true, highlight, highlightAlpha);
		}
		for (var entry : groups.entrySet()) {
			y += group(ui, module, entry.getKey(), entry.getValue(), x, y, w, compact, highlight, highlightAlpha);
		}
		return y - start;
	}

	private static float group(Ui ui, Module module, String name, List<Setting<?>> settings, float x, float y, float w, boolean compact,
		Setting<?> highlight, float highlightAlpha) {
		String key = module.id + "/" + name;
		float headerH = 18;
		float t = ui.anim("grp." + key, COLLAPSED.contains(key) ? 0 : 1, 18);
		ui.d.icon(t > 0.5f ? Icons.CHEVRON_DOWN : Icons.CHEVRON_RIGHT, x + 6, y + headerH / 2, 8, Theme.subText());
		ui.text(Fonts.BOLD, name, x + 14, y + headerH / 2, 8, Theme.subText());
		if (ui.clicked(x, y, w, headerH) && !COLLAPSED.remove(key)) {
			COLLAPSED.add(key);
		}

		float full = 0;
		for (Setting<?> setting : settings) {
			full += SettingRow.height(setting, compact);
		}
		float shown = full * t;
		if (shown > 1) {
			float top = y + headerH;
			ui.panel(x, top, w, shown);
			boolean clip = t < 0.999f;
			if (clip) {
				ui.pushClip(x, top, w, shown);
			}
			float rowY = top;
			boolean first = true;
			for (Setting<?> setting : settings) {
				float rowH = SettingRow.height(setting, compact);
				if (ui.visible(rowY, rowH)) {
					if (setting == highlight && highlightAlpha > 0) {
						ui.d.round(x + 1, rowY + 1, w - 2, rowH - 2, Theme.smallRadius(), Colors.withAlpha(Theme.accent(), 0.35f * highlightAlpha));
					}
					if (!first) {
						ui.d.rect(x + 10, rowY, w - 20, 0.5f, Theme.line());
					}
					SettingRow.render(ui, setting, x, rowY, w, compact);
				}
				first = false;
				rowY += rowH;
			}
			if (clip) {
				ui.popClip();
			}
		}
		return headerH + shown + 8;
	}
}
