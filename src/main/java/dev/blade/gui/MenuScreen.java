package dev.blade.gui;

import dev.blade.client.BladeClient;
import dev.blade.config.ConfigManager;
import dev.blade.gui.components.Button;
import dev.blade.gui.components.SettingsList;
import dev.blade.gui.components.TextField;
import dev.blade.gui.components.Toggle;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.misc.ConfigProfiles;
import dev.blade.modules.misc.KeybindManager;
import dev.blade.modules.settings.Setting;
import dev.blade.utils.Colors;
import dev.blade.utils.Fonts;
import dev.blade.utils.KeyCombo;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

/** Main menu: sidebar categories, module cards, per-module settings pages and search. */
public final class MenuScreen extends BladeScreen {
	private static final float W = 660;
	private static final float H = 420;
	private static final float HEADER = 48;
	private static final float SIDEBAR = 136;
	private static final float PAD = 14;

	private record SettingHit(Module module, Setting<?> setting) {
	}

	// Remembered while the game runs, so reopening the menu continues where it was left.
	private static Category category = Category.COMBAT;
	private static Module page;

	private final TextField search = new TextField("Search modules and settings", 40);
	private final Set<Category> filter = EnumSet.noneOf(Category.class);
	private String lastQuery = "";
	private List<Module> moduleHits = List.of();
	private List<SettingHit> settingHits = List.of();
	private float scroll;
	private float scrollTarget;
	private float contentHeight;
	private Setting<?> highlight;
	private float highlightTime;
	private float pageTime = 1;
	private float openTime;

	public MenuScreen(Screen parent) {
		super("BLADE", parent, W + 16, H + 16);
	}

	/** Opens directly on one module's settings. */
	public MenuScreen(Screen parent, Module module) {
		this(parent);
		category = module.categories.getFirst();
		page = module;
	}

	@Override
	protected float dim() {
		return Theme.dim() * opening();
	}

	@Override
	protected boolean wantsBlur() {
		return Theme.blur();
	}

	private float opening() {
		return Theme.animationsOn() && Theme.animation().openFade.on() ? 1 - (float) Math.pow(1 - Math.min(1, openTime * 5 * Theme.animation().speed.f()), 3) : 1;
	}

	private void show(Category next, Module module) {
		category = next;
		page = module;
		scroll = scrollTarget = 0;
		pageTime = 0;
		highlight = null;
	}

	@Override
	protected void renderContent(DrawContext context, float w, float h) {
		openTime += ui.dt;
		pageTime += ui.dt;
		highlightTime = Math.max(0, highlightTime - ui.dt);
		float open = opening();
		float x = Math.round((w - W) / 2);
		float y = Math.round((h - H) / 2) + (1 - open) * 14;
		var d = ui.d;
		d.alpha = open;
		float r = Theme.radius() * 1.4f;
		d.shadow(x, y, W, H, r, 26, 0x78000000);
		if (Theme.glow()) {
			d.shadow(x, y, W, H, r, 40, Colors.withAlpha(Theme.accent(), 0.10f));
		}
		d.round(x, y, W, H, r, Colors.withAlpha(Theme.background(), Theme.panelAlpha()));
		// Sidebar shares the panel's left corners; the overlap squares off its right side.
		d.ctx.createNewRootLayer();
		ui.pushClip(x, y + HEADER, SIDEBAR, H - HEADER);
		d.round(x, y, SIDEBAR + 30, H, r, Colors.withAlpha(Theme.sidebar(), Theme.panelAlpha() * 0.75f));
		ui.popClip();
		d.rect(x, y + HEADER - 0.5f, W, 0.5f, Theme.line());
		d.rect(x + SIDEBAR, y + HEADER, 0.5f, H - HEADER, Theme.line());

		header(x, y);
		sidebar(x, y + HEADER);
		content(x + SIDEBAR, y + HEADER, W - SIDEBAR, H - HEADER);
		d.border(x, y, W, H, r, 0.75f, Theme.line());
	}

	static void logo(Ui ui, float x, float y, float s) {
		if (Theme.glow()) {
			ui.d.shadow(x, y, s, s, s * 0.28f, s * 0.45f, Colors.withAlpha(Theme.accent(), 0.4f));
		}
		ui.d.roundGradient(x, y, s, s, s * 0.28f, Theme.accent(), Colors.lerp(Theme.accent(), Theme.accent2(), 0.6f), true);
		int c = Theme.onAccent();
		ui.d.line(x + s * 0.36f, y + s * 0.64f, x + s * 0.76f, y + s * 0.24f, s * 0.13f, c);
		ui.d.line(x + s * 0.27f, y + s * 0.52f, x + s * 0.48f, y + s * 0.73f, s * 0.085f, c);
		ui.d.line(x + s * 0.24f, y + s * 0.76f, x + s * 0.34f, y + s * 0.66f, s * 0.085f, c);
	}

	private void header(float x, float y) {
		float cy = y + HEADER / 2;
		logo(ui, x + 16, cy - 11.5f, 23);
		float nameW = ui.text(Fonts.BOLD, "BLADE", x + 47, cy, 16, Theme.text());
		ui.text(Fonts.UI, "v" + BladeClient.VERSION, x + 53 + nameW, cy + 2.5f, 7, Theme.subText());

		ui.textField(search, x + SIDEBAR + PAD, cy - 10, 250, 20, Icons.SEARCH);
		if (!search.text().isEmpty()) {
			if (ui.iconButton("search.clear", Icons.X, x + SIDEBAR + PAD + 233, cy - 7, 14, Theme.subText())) {
				search.clear();
			}
		}

		if (ui.iconButton("close", Icons.X, x + W - 32, cy - 9, 18, Theme.subText())) {
			close();
		}
		String profile = ConfigManager.active();
		float pw = ui.width(Fonts.BOLD, profile, 7.5f) + 30;
		float px = x + W - 40 - pw;
		float hover = ui.hoverAnim("profile", px, cy - 9, pw, 18);
		ui.d.round(px, cy - 9, pw, 18, Theme.smallRadius(), Colors.lerp(Theme.card(), Theme.controlHover(), hover));
		ui.d.icon(Icons.USER, px + 11, cy, 8.5f, Theme.accent2());
		ui.text(Fonts.BOLD, profile, px + 20, cy, 7.5f, Theme.text());
		if (ui.clicked(px, cy - 9, pw, 18)) {
			search.clear();
			show(Category.MISC, ModuleManager.get(ConfigProfiles.class));
		}
	}

	private void sidebar(float x, float y) {
		float rowH = 27;
		float top = y + 12;
		Category[] all = Category.values();
		boolean searching = !search.text().isBlank();
		float markerY = ui.anim("side.marker", top + category.ordinal() * (rowH + 3) - y, 20) + y;
		float markerA = ui.anim("side.markerA", searching ? 0 : 1);
		float r = Theme.radius() * 0.8f;
		if (markerA > 0) {
			ui.d.roundGradient(x + 9, markerY, SIDEBAR - 18, rowH, r, Colors.withAlpha(Theme.accent(), 0.30f * markerA), Colors.withAlpha(Theme.accent(), 0.10f * markerA), false);
			ui.d.round(x + 9, markerY + 7, 2, rowH - 14, 1, Colors.withAlpha(Theme.accent2(), markerA));
		}
		for (Category c : all) {
			float ry = top + c.ordinal() * (rowH + 3);
			float hover = ui.hoverAnim("side." + c, x + 9, ry, SIDEBAR - 18, rowH);
			float sel = ui.anim("side.sel." + c, c == category && !searching ? 1 : 0);
			ui.d.round(x + 9, ry, SIDEBAR - 18, rowH, r, Colors.mulAlpha(Theme.control(), hover * (1 - sel) * 0.8f));
			ui.d.icon(c.icon, x + 26, ry + rowH / 2, 11.5f, Colors.lerp(Colors.lerp(Theme.subText(), Theme.text(), hover * 0.6f), Theme.accent2(), sel));
			ui.text(sel > 0.5f ? Fonts.BOLD : Fonts.UI, c.title, x + 40, ry + rowH / 2, 8.5f, Colors.lerp(Theme.subText(), Theme.text(), Math.max(hover * 0.6f, sel)));
			if (ui.clicked(x + 9, ry, SIDEBAR - 18, rowH)) {
				search.clear();
				show(c, null);
			}
		}
		float by = y + H - HEADER - 52;
		if (ui.button("edit.hud", "Edit HUD", Icons.MOVE, x + 10, by, SIDEBAR - 20, 22, Button.Style.PRIMARY)) {
			client.setScreen(new HudEditorScreen(parent));
		}
		ui.textCentered(Fonts.UI, KeybindManager.instance.hudEditorKey.get().display(), x + SIDEBAR / 2, by + 33, 6.75f, Theme.subText());
	}

	private void content(float x, float y, float w, float h) {
		String query = search.text().strip().toLowerCase(Locale.ROOT);
		if (!query.equals(lastQuery)) {
			lastQuery = query;
			scroll = scrollTarget = 0;
			updateHits(query);
		}

		float wheel = ui.takeScroll(x, y, w, h);
		float maxScroll = Math.max(0, contentHeight - h);
		scrollTarget = Math.clamp(scrollTarget - wheel * 36, 0, maxScroll);
		scroll = Theme.animationsOn() ? scroll + (scrollTarget - scroll) * (1 - (float) Math.exp(-ui.dt * 18)) : scrollTarget;
		if (Math.abs(scroll - scrollTarget) < 0.1f) {
			scroll = scrollTarget;
		}

		float t = Theme.animationsOn() && Theme.animation().slide.on() ? Math.min(1, pageTime * 5 * Theme.animation().speed.f()) : 1;
		float ease = 1 - (float) Math.pow(1 - t, 3);
		float oldAlpha = ui.d.alpha;
		ui.pushClip(x, y, w, h - 1);
		ui.d.alpha = oldAlpha * ease;
		float cx = x + PAD + (1 - ease) * 18;
		float cy = y + PAD - scroll;
		float cw = w - PAD * 2 - 3;
		float used;
		if (!query.isEmpty()) {
			used = searchResults(cx, cy, cw);
		} else if (page != null) {
			used = modulePage(page, cx, cy, cw);
		} else {
			used = categoryPage(cx, cy, cw);
		}
		ui.d.alpha = oldAlpha;
		ui.popClip();
		contentHeight = used + PAD * 2;

		if (contentHeight > h) {
			float trackH = h - 12;
			float thumb = Math.max(24, trackH * h / contentHeight);
			float ty = y + 6 + (trackH - thumb) * (scroll / Math.max(1, contentHeight - h));
			float hover = ui.hoverAnim("scrollbar", x + w - 9, y, 9, h);
			if (ui.drag("scrollbar", x + w - 9, y, 9, h)) {
				scrollTarget = Math.clamp((ui.my - y - 6 - thumb / 2) / (trackH - thumb), 0f, 1f) * (contentHeight - h);
			}
			ui.d.round(x + w - 6 - hover, ty, 2.5f + hover, thumb, 1.5f, Colors.lerp(Theme.controlHover(), Theme.accent(), ui.isDragging("scrollbar") ? 1 : hover * 0.5f));
		}
	}

	private float categoryPage(float x, float y, float w) {
		float start = y;
		List<Module> modules = ModuleManager.in(category);
		ui.text(Fonts.BOLD, category.title, x, y + 7, 13, Theme.text());
		ui.text(Fonts.UI, category.description, x, y + 22, 7.5f, Theme.subText());
		long toggles = modules.stream().filter(Module::isToggleable).count();
		if (toggles > 0) {
			long on = modules.stream().filter(m -> m.isToggleable() && m.isEnabled()).count();
			ui.textRight(Fonts.UI, on + " of " + toggles + " on", x + w, y + 7, 7.5f, Theme.subText());
		}
		y += 36;
		return y - start + cards(modules, x, y, w);
	}

	private float cards(List<Module> modules, float x, float y, float w) {
		float gap = 8;
		float cardW = (w - gap) / 2;
		float cardH = 52;
		for (int i = 0; i < modules.size(); i++) {
			float cx = x + i % 2 * (cardW + gap);
			float cy = y + i / 2 * (cardH + gap);
			if (ui.visible(cy, cardH)) {
				card(modules.get(i), cx, cy, cardW, cardH);
			}
		}
		return (modules.size() + 1) / 2 * (cardH + gap);
	}

	private void card(Module module, float x, float y, float w, float h) {
		float hover = ui.hoverAnim("card." + module.id, x, y, w, h);
		boolean active = module.isToggleable() && module.isEnabled();
		float on = ui.anim("card.on." + module.id, active ? 1 : 0);
		float r = Theme.radius();
		ui.d.round(x, y, w, h, r, Colors.lerp(Theme.card(), Theme.cardHover(), hover));
		ui.d.border(x, y, w, h, r, 0.75f, Colors.lerp(Theme.line(), Colors.withAlpha(Theme.accent(), 0.45f), Math.max(on * 0.7f, hover * 0.6f)));
		float tile = 28;
		float ty = y + (h - tile) / 2;
		ui.d.round(x + 11, ty, tile, tile, Math.min(r, 8), Colors.lerp(Theme.control(), Colors.withAlpha(Theme.accent(), 0.24f), on));
		ui.d.icon(module.icon, x + 11 + tile / 2, y + h / 2, 13, Colors.lerp(Theme.subText(), Theme.accent2(), on));

		float tx = x + 48;
		float right = x + w - 12;
		if (module.isToggleable()) {
			right -= Toggle.WIDTH;
			if (Toggle.render(ui, module.id, module.isEnabled(), right, y + h / 2 - Toggle.HEIGHT / 2)) {
				module.setEnabled(!module.isEnabled());
			}
		} else {
			right -= 10;
			ui.d.icon(Icons.CHEVRON_RIGHT, right + 5, y + h / 2, 10, Colors.lerp(Theme.subText(), Theme.text(), hover));
		}
		float textW = right - tx - 8;
		ui.text(Fonts.BOLD, ui.trim(Fonts.BOLD, module.name, 8.5f, textW), tx, y + 14, 8.5f, Theme.text());
		List<String> lines = wrap(module.description, 7, textW);
		for (int i = 0; i < lines.size(); i++) {
			ui.text(Fonts.UI, lines.get(i), tx, y + 27 + i * 10, 7, Theme.subText());
		}
		if (ui.clicked(x, y, w, h) || ui.rightClicked(x, y, w, h)) {
			search.clear();
			lastQuery = "";
			show(search.text().isEmpty() && module.categories.contains(category) ? category : module.categories.getFirst(), module);
		}
	}

	/** At most two lines. */
	private List<String> wrap(String text, float size, float max) {
		if (ui.width(Fonts.UI, text, size) <= max) {
			return List.of(text);
		}
		int cut = text.length();
		while (cut > 0 && ui.width(Fonts.UI, text.substring(0, cut), size) > max) {
			cut = text.lastIndexOf(' ', cut - 1);
		}
		return cut <= 0 ? List.of(ui.trim(Fonts.UI, text, size, max))
			: List.of(text.substring(0, cut), ui.trim(Fonts.UI, text.substring(cut + 1), size, max));
	}

	private float modulePage(Module module, float x, float y, float w) {
		float start = y;
		if (ui.iconButton("back", Icons.ARROW_LEFT, x - 2, y, 22, Theme.subText())) {
			show(category, null);
		}
		ui.d.round(x + 28, y - 2, 26, 26, Math.min(Theme.radius(), 8), Colors.withAlpha(Theme.accent(), 0.2f));
		ui.d.icon(module.icon, x + 41, y + 11, 13, Theme.accent2());
		ui.text(Fonts.BOLD, module.name, x + 62, y + 5, 12, Theme.text());
		float right = x + w;
		if (module.isToggleable()) {
			right -= Toggle.WIDTH + 2;
			if (Toggle.render(ui, module.id, module.isEnabled(), right, y + 11 - Toggle.HEIGHT / 2)) {
				module.setEnabled(!module.isEnabled());
			}
			right -= 84;
			ui.keyButton(module.keybind, right, y + 3, 74, 16);
		}
		boolean resettable = module.settings().stream().anyMatch(s -> !s.isLinked() && s.isModified());
		if (resettable) {
			right -= 58;
			if (ui.confirmButton("reset." + module.id, "Reset", right, y + 3, 50, 16)) {
				module.resetSettings();
			}
		}
		ui.text(Fonts.UI, ui.trim(Fonts.UI, module.description, 7.5f, right - x - 70), x + 62, y + 18, 7.5f, Theme.subText());
		y += 36;

		y += SettingsList.render(ui, module, x, y, w, false, highlight, Math.min(1, highlightTime));
		CustomPage custom = module.customPage();
		if (custom != null) {
			y += custom.render(ui, x, y, w);
		}
		return y - start;
	}

	// Search

	private void updateHits(String query) {
		moduleHits = new ArrayList<>();
		settingHits = new ArrayList<>();
		if (query.isEmpty()) {
			return;
		}
		List<Module> weaker = new ArrayList<>();
		for (Module module : ModuleManager.all()) {
			if (!filter.isEmpty() && module.categories.stream().noneMatch(filter::contains)) {
				continue;
			}
			if (module.name.toLowerCase(Locale.ROOT).contains(query)) {
				moduleHits.add(module);
			} else if (module.description.toLowerCase(Locale.ROOT).contains(query)) {
				weaker.add(module);
			}
			for (Setting<?> setting : module.settings()) {
				if (setting.isVisible() && (setting.name + " " + setting.description()).toLowerCase(Locale.ROOT).contains(query)) {
					settingHits.add(new SettingHit(module, setting));
				}
			}
		}
		moduleHits.addAll(weaker);
	}

	private float searchResults(float x, float y, float w) {
		float start = y;
		float cx = x;
		for (Category c : Category.values()) {
			boolean on = filter.contains(c);
			float cw = ui.width(Fonts.UI, c.title, 7.5f) + 16;
			float hover = ui.hoverAnim("chip." + c, cx, y, cw, 16);
			float sel = ui.anim("chip.sel." + c, on ? 1 : 0);
			ui.d.round(cx, y, cw, 16, 8, Colors.lerp(Colors.lerp(Theme.card(), Theme.controlHover(), hover), Theme.accent(), sel));
			ui.textCentered(Fonts.UI, c.title, cx + cw / 2, y + 8, 7.5f, Colors.lerp(Theme.subText(), Theme.onAccent(), sel));
			if (ui.clicked(cx, y, cw, 16)) {
				if (!filter.remove(c)) {
					filter.add(c);
				}
				updateHits(lastQuery);
			}
			cx += cw + 5;
		}
		y += 28;

		if (moduleHits.isEmpty() && settingHits.isEmpty()) {
			ui.d.icon(Icons.SEARCH, x + w / 2, y + 70, 24, Colors.mulAlpha(Theme.subText(), 0.6f));
			ui.textCentered(Fonts.BOLD, "No results for “" + search.text().strip() + "”", x + w / 2, y + 96, 9, Theme.text());
			ui.textCentered(Fonts.UI, filter.isEmpty() ? "Try a shorter or different word" : "Clear the category filter to search everywhere", x + w / 2, y + 111, 7.5f, Theme.subText());
			return y - start + 130;
		}
		if (!moduleHits.isEmpty()) {
			ui.sectionTitle("Modules", x, y);
			y += 17;
			y += cards(moduleHits, x, y, w) + 6;
		}
		if (!settingHits.isEmpty()) {
			ui.sectionTitle("Settings", x, y);
			y += 17;
			float row = 24;
			ui.panel(x, y, w, settingHits.size() * row);
			SettingHit open = null;
			for (int i = 0; i < settingHits.size(); i++) {
				SettingHit hit = settingHits.get(i);
				if (ui.visible(y, row)) {
					float hover = ui.hoverAnim("hit." + i, x, y, w, row);
					ui.d.round(x + 2, y + 1, w - 4, row - 2, Theme.smallRadius(), Colors.mulAlpha(Theme.controlHover(), hover));
					ui.d.icon(hit.module.icon, x + 13, y + row / 2, 9, Theme.accent2());
					ui.text(Fonts.UI, hit.setting.name, x + 25, y + row / 2, 8, Theme.text());
					ui.textRight(Fonts.UI, hit.module.name, x + w - 24, y + row / 2, 7.5f, Theme.subText());
					ui.d.icon(Icons.CHEVRON_RIGHT, x + w - 13, y + row / 2, 8, Theme.subText());
					if (ui.clicked(x, y, w, row)) {
						open = hit;
					}
				}
				y += row;
			}
			if (open != null) {
				search.clear();
				show(open.module.categories.getFirst(), open.module);
				SettingsList.expand(open.module, open.setting);
				highlight = open.setting;
				highlightTime = 2.5f;
				scrollTarget = offsetOf(open.module, open.setting);
			}
		}
		return y - start;
	}

	/** Scroll position that brings a setting near the top of its page; clamped once the page height is known. */
	private static float offsetOf(Module module, Setting<?> target) {
		float y = 0;
		String group = null;
		for (Setting<?> setting : module.settings()) {
			if (!setting.isVisible()) {
				continue;
			}
			if (!setting.group().equals(group)) {
				group = setting.group();
				y += 26;
			}
			if (setting == target) {
				break;
			}
			y += dev.blade.gui.components.SettingRow.height(setting, false);
		}
		return Math.max(0, y - 100);
	}

	// Keyboard

	@Override
	protected boolean onKey(KeyInput input) {
		if (input.hasCtrlOrCmd() && input.key() == GLFW.GLFW_KEY_F) {
			ui.focus(search);
			return true;
		}
		int mods = KeyCombo.currentMods(input.modifiers());
		if (KeybindManager.instance.hudEditorKey.get().matches(input.key(), mods)) {
			client.setScreen(new HudEditorScreen(parent));
			return true;
		}
		if (KeybindManager.instance.menuKey.get().matches(input.key(), mods)) {
			close();
			return true;
		}
		if (input.key() == GLFW.GLFW_KEY_BACKSPACE && page != null) {
			show(category, null);
			return true;
		}
		return false;
	}

	/** Typing anywhere starts a search. */
	@Override
	public boolean charTyped(CharInput input) {
		if (ui.focusedField() == null && input.isValidChar() && !input.asString().isBlank() && ui.popup() == null) {
			ui.focus(search);
		}
		return super.charTyped(input);
	}
}
