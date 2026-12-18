package dev.blade.gui;

import dev.blade.gui.components.Button;
import dev.blade.gui.components.SettingsList;
import dev.blade.gui.components.Toggle;
import dev.blade.hud.HudModule;
import dev.blade.hud.HudRenderer;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.misc.HudEditorSettings;
import dev.blade.modules.misc.KeybindManager;
import dev.blade.utils.Colors;
import dev.blade.utils.Draw;
import dev.blade.utils.Fonts;
import dev.blade.utils.KeyCombo;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

/** Live HUD layout editing: drag, resize, snap, restyle. */
public final class HudEditorScreen extends BladeScreen {
	private static final float PANEL_W = 196;
	private static final float HANDLE = 5;

	private final HudEditorSettings cfg = ModuleManager.get(HudEditorSettings.class);
	private HudModule selected;
	private HudModule dragged;
	private HudModule resized;
	private float grabX;
	private float grabY;
	private double startScale;
	private float startW;
	private float startH;
	private float guideX = Float.NaN;
	private float guideY = Float.NaN;
	private float panelX;
	private float panelY;
	private float panelH;
	private boolean panelRight = true;
	private float toolbarX;
	private float toolbarY;
	private float toolbarW;
	private float inspectorScroll;
	private float inspectorContent;
	private float openTime;

	public HudEditorScreen(Screen parent) {
		super("BLADE HUD editor", parent, 520, 320);
	}

	@Override
	protected float dim() {
		return 0.35f * (Theme.animationsOn() ? Math.min(1, openTime * 6) : 1);
	}

	@Override
	protected boolean wantsBlur() {
		return false;
	}

	@Override
	protected void renderContent(DrawContext context, float w, float h) {
		openTime += ui.dt;
		float toHud = 1 / unitsPerGui();
		float sw = width;
		float sh = height;
		float mx = ui.mx * toHud;
		float my = ui.my * toHud;

		// Move first, so that an element and its outline are drawn at the same spot.
		boolean overUi = ui.popup() != null || selected != null && ui.hovered(panelX, panelY, PANEL_W, panelH)
			|| ui.hovered(toolbarX, toolbarY, toolbarW, 26);
		boolean busy = dragged != null || resized != null;
		HudModule hover = busy ? null : overUi ? null : pick(mx, my);
		interact(hover, overUi, mx, my, sw, sh, w, h);

		Draw hud = new Draw(context);
		hud.push();
		// Elements live in GUI-scaled space, the panels in interface units.
		hud.scale(unitsPerGui());
		if (cfg.grid.on()) {
			grid(hud, sw, sh);
		}
		List<HudModule> modules = ModuleManager.hud();
		if (cfg.showDisabled.on()) {
			for (HudModule module : modules) {
				if (!module.isEnabled()) {
					HudRenderer.renderPreview(module, hud, sw, sh, module == selected ? 0.6f : 0.28f, ui.dt);
				}
			}
		}
		for (HudModule module : modules) {
			if (module.isEnabled()) {
				HudRenderer.renderPreview(module, hud, sw, sh, 1, ui.dt);
			}
		}
		context.createNewRootLayer();

		decorate(hud, hover, sw, sh);
		hud.pop();
		context.createNewRootLayer();

		toolbar(w, h, busy);
		if (selected != null) {
			inspector(w, h, sw, busy);
		}
	}

	private boolean editable(HudModule module) {
		return module.isEnabled() || cfg.showDisabled.on();
	}

	private HudModule pick(float mx, float my) {
		HudModule best = null;
		List<HudModule> modules = ModuleManager.hud();
		for (int i = modules.size() - 1; i >= 0; i--) {
			HudModule m = modules.get(i);
			if (!editable(m) || mx < m.x() - 1 || my < m.y() - 1 || mx > m.x() + m.width() + 1 || my > m.y() + m.height() + 1) {
				continue;
			}
			// Enabled elements win over faded ones stacked on top of them.
			if (m == selected) {
				return m;
			}
			if (best == null || m.isEnabled() && !best.isEnabled()) {
				best = m;
			}
		}
		return best;
	}

	private boolean onHandle(HudModule m, float mx, float my) {
		return m != null && Math.abs(mx - m.x() - m.width()) <= HANDLE && Math.abs(my - m.y() - m.height()) <= HANDLE;
	}

	private void interact(HudModule hover, boolean overUi, float mx, float my, float sw, float sh, float w, float h) {
		guideX = guideY = Float.NaN;
		if (!overUi && dragged == null && resized == null) {
			if (hover != null && ui.rightClicked(0, 0, w, h)) {
				hover.setEnabled(!hover.isEnabled());
			}
			float wheel = hover == null ? 0 : ui.takeScroll(0, 0, w, h);
			if (wheel != 0) {
				select(hover);
				hover.resizeTo(hover.scale.get() + Math.signum(wheel) * 0.05, sw, sh);
			}
			boolean handle = onHandle(selected, mx, my);
			if (ui.clicked(0, 0, w, h)) {
				if (handle) {
					resized = selected;
					startScale = resized.scale.get();
					startW = resized.width();
					startH = resized.height();
				} else if (hover != null) {
					select(hover);
					dragged = hover;
					grabX = mx - hover.x();
					grabY = my - hover.y();
				} else {
					select(null);
				}
			}
		}
		if (!ui.isDown()) {
			dragged = null;
			resized = null;
			return;
		}
		if (resized != null) {
			float factor = Math.max((mx - resized.x()) / startW, (my - resized.y()) / startH);
			resized.resizeTo(startScale * Math.max(0.1f, factor), sw, sh);
		} else if (dragged != null) {
			float x = mx - grabX;
			float y = my - grabY;
			if (cfg.snap.on() && (KeyCombo.currentMods(0) & GLFW.GLFW_MOD_SHIFT) == 0) {
				x = snap(x, dragged.width(), sw, true);
				y = snap(y, dragged.height(), sh, false);
			}
			dragged.moveTo(x, y, sw, sh);
		}
	}

	private void select(HudModule module) {
		if (module != selected) {
			selected = module;
			inspectorScroll = 0;
			if (module != null) {
				panelRight = module.x() + module.width() / 2 < width / 2f;
				ui.setAnim("inspector", 0);
			}
		}
	}

	/** Pulls a position to nearby screen edges, the centre line and other elements, and remembers the guide to draw. */
	private float snap(float pos, float size, float screen, boolean horizontal) {
		float m = cfg.margin.f();
		float best = cfg.snapDistance.f() + 0.001f;
		float result = pos;
		float guide = Float.NaN;
		float[][] fixed = {{m, m}, {0, 0}, {screen - size - m, screen - m}, {screen - size, screen}, {(screen - size) / 2, screen / 2}};
		for (float[] candidate : fixed) {
			float distance = Math.abs(pos - candidate[0]);
			if (distance < best) {
				best = distance;
				result = candidate[0];
				guide = candidate[1];
			}
		}
		// Screen edges and the center win over neighbours that happen to line up a little closer.
		boolean onScreenLine = !Float.isNaN(guide);
		for (HudModule other : ModuleManager.hud()) {
			if (onScreenLine || other == dragged || !other.isEnabled()) {
				continue;
			}
			float a = horizontal ? other.x() : other.y();
			float b = a + (horizontal ? other.width() : other.height());
			float[][] candidates = {{a, a}, {b - size, b}, {(a + b - size) / 2, (a + b) / 2}, {b + 2, b + 1}, {a - size - 2, a - 1}};
			for (float[] candidate : candidates) {
				float distance = Math.abs(pos - candidate[0]);
				if (distance < best) {
					best = distance;
					result = candidate[0];
					guide = candidate[1];
				}
			}
		}
		if (horizontal) {
			guideX = guide;
		} else {
			guideY = guide;
		}
		return result;
	}

	private void grid(Draw d, float sw, float sh) {
		int c = Colors.withAlpha(0xFFFFFF, 0.05f);
		float px = 1 / d.px();
		for (float x = 20; x < sw; x += 20) {
			d.rect(x, 0, px, sh, c);
		}
		for (float y = 20; y < sh; y += 20) {
			d.rect(0, y, sw, px, c);
		}
		d.rect(sw / 2, 0, px, sh, Colors.withAlpha(Theme.accent(), 0.35f));
		d.rect(0, sh / 2, sw, px, Colors.withAlpha(Theme.accent(), 0.35f));
	}

	private void decorate(Draw d, HudModule hover, float sw, float sh) {
		for (HudModule m : ModuleManager.hud()) {
			if (!editable(m)) {
				continue;
			}
			boolean sel = m == selected;
			int c = sel ? Theme.accent() : m == hover ? Colors.withAlpha(Theme.accent2(), 0.8f) : Colors.withAlpha(0xFFFFFF, m.isEnabled() ? 0.16f : 0.07f);
			d.border(m.shownX() - 1, m.shownY() - 1, m.width() + 2, m.height() + 2, 3, sel ? 1 : 0.5f, c);
			if (sel) {
				float hx = m.shownX() + m.width() + 1;
				float hy = m.shownY() + m.height() + 1;
				d.circle(hx, hy, 3, 0xFFFFFFFF);
				d.circle(hx, hy, 2, Theme.accent());
			}
		}
		HudModule named = dragged != null ? dragged : resized != null ? resized : hover;
		if (named != null) {
			String label = named == resized ? named.scale.display() : named == dragged ? Math.round(named.x()) + ", " + Math.round(named.y())
				: named.isEnabled() ? named.name : named.name + " (off)";
			float lw = d.width(Fonts.BOLD, label, 7) + 8;
			float lx = Math.clamp(named.shownX() - 1, 0, Math.max(0, sw - lw));
			float ly = named.shownY() > 16 ? named.shownY() - 15 : named.shownY() + named.height() + 4;
			d.round(lx, ly, lw, 12, 3, Theme.accent());
			d.text(Fonts.BOLD, label, lx + 4, ly + 6, 7, Theme.onAccent());
		}
		if (cfg.guides.on()) {
			float px = Math.max(0.5f, 1 / d.px());
			if (!Float.isNaN(guideX)) {
				d.rect(Math.min(guideX, sw - px), 0, px, sh, Theme.accent2());
			}
			if (!Float.isNaN(guideY)) {
				d.rect(0, Math.min(guideY, sh - px), sw, px, Theme.accent2());
			}
		}
	}

	private void toolbar(float w, float h, boolean busy) {
		float a = ui.anim("toolbar", busy ? 0 : 1);
		toolbarW = 378;
		toolbarX = (w - toolbarW) / 2;
		toolbarY = h * 0.80f - 26;
		if (a < 0.02f) {
			return;
		}
		ui.d.alpha = a;
		float x = toolbarX;
		float y = toolbarY;
		ui.d.shadow(x, y, toolbarW, 26, 8, 14, 0x70000000);
		ui.d.round(x, y, toolbarW, 26, Theme.radius(), Colors.withAlpha(Theme.background(), 0.97f));
		ui.d.border(x, y, toolbarW, 26, Theme.radius(), 0.75f, Theme.line());
		MenuScreen.logo(ui, x + 6, y + 6, 14);
		ui.text(Fonts.BOLD, "HUD editor", x + 26, y + 13, 8, Theme.text());
		float bx = x + 82;
		if (tool("snap", "Snap", Icons.MAGNET, cfg.snap.on(), bx, y + 4, 50)) {
			cfg.snap.toggle();
		}
		if (tool("grid", "Grid", Icons.GRID_3X3, cfg.grid.on(), bx + 53, y + 4, 48)) {
			cfg.grid.toggle();
		}
		if (tool("ghosts", "Show off", Icons.EYE, cfg.showDisabled.on(), bx + 104, y + 4, 64)) {
			cfg.showDisabled.toggle();
		}
		if (ui.confirmButton("hud.reset", "Reset layout", bx + 171, y + 4, 62, 18)) {
			ModuleManager.hud().forEach(HudModule::resetPosition);
		}
		if (ui.button("hud.done", "Done", Icons.CHECK, bx + 236, y + 4, 54, 18, Button.Style.PRIMARY)) {
			close();
		}
		ui.textCentered(Fonts.UI, "Drag to move. Pull the corner or scroll to resize. Right-click turns an element on or off.", w / 2, y + 36, 7, Colors.withAlpha(0xFFFFFF, 0.8f));
		ui.d.alpha = 1;
	}

	private boolean tool(String id, String label, String icon, boolean on, float x, float y, float w) {
		float hover = ui.hoverAnim("tool." + id, x, y, w, 18);
		float t = ui.anim("tool.on." + id, on ? 1 : 0);
		ui.d.round(x, y, w, 18, Theme.smallRadius(), Colors.lerp(Colors.lerp(Theme.card(), Theme.controlHover(), hover), Colors.lerp(Theme.background(), Theme.accent(), 0.35f), t));
		ui.d.icon(icon, x + 11, y + 9, 9, Colors.lerp(Theme.subText(), Theme.accent2(), t));
		ui.text(Fonts.UI, label, x + 20, y + 9, 7.5f, Colors.lerp(Theme.subText(), Theme.text(), t));
		return ui.clicked(x, y, w, 18);
	}

	private void inspector(float w, float h, float sw, boolean busy) {
		float t = ui.anim("inspector", busy ? 0.35f : 1);
		HudModule m = selected;
		panelH = Math.min(h - 24, Math.max(120, inspectorContent + 66));
		panelY = (h - panelH) / 2;
		panelX = panelRight ? w - PANEL_W - 12 + (1 - t) * 12 : 12 - (1 - t) * 12;
		float x = panelX;
		float y = panelY;
		ui.d.alpha = t;
		ui.d.shadow(x, y, PANEL_W, panelH, Theme.radius(), 18, 0x80000000);
		ui.d.round(x, y, PANEL_W, panelH, Theme.radius(), Colors.withAlpha(Theme.background(), 0.97f));
		ui.d.border(x, y, PANEL_W, panelH, Theme.radius(), 0.75f, Theme.line());
		ui.d.icon(m.icon, x + 16, y + 16, 11, Theme.accent2());
		ui.text(Fonts.BOLD, ui.trim(Fonts.BOLD, m.name, 9, PANEL_W - 80), x + 27, y + 16, 9, Theme.text());
		if (Toggle.render(ui, "insp." + m.id, m.isEnabled(), x + PANEL_W - 52, y + 16 - Toggle.HEIGHT / 2)) {
			m.setEnabled(!m.isEnabled());
		}
		if (ui.iconButton("insp.close", Icons.X, x + PANEL_W - 23, y + 8, 16, Theme.subText())) {
			selected = null;
			ui.d.alpha = 1;
			return;
		}
		float bw = (PANEL_W - 26) / 2;
		if (ui.button("insp.pos", "Reset position", null, x + 10, y + 31, bw, 16, Button.Style.NORMAL)) {
			m.resetPosition();
		}
		if (ui.confirmButton("insp.style." + m.id, "Reset settings", x + 16 + bw, y + 31, bw, 16)) {
			m.resetSettings();
		}
		float top = y + 54;
		float viewH = panelH - 60;
		float wheel = ui.takeScroll(x, y, PANEL_W, panelH);
		inspectorScroll = Math.clamp(inspectorScroll - wheel * 28, 0, Math.max(0, inspectorContent - viewH));
		float shown = ui.anim("insp.scroll", inspectorScroll, 22);
		ui.pushClip(x, top, PANEL_W, viewH);
		inspectorContent = SettingsList.render(ui, m, x + 8, top - shown, PANEL_W - 16, true, null, 0);
		ui.popClip();
		if (inspectorContent > viewH) {
			float thumb = Math.max(18, viewH * viewH / inspectorContent);
			ui.d.round(x + PANEL_W - 4, top + (viewH - thumb) * shown / (inspectorContent - viewH), 2, thumb, 1, Theme.controlHover());
		}
		ui.d.alpha = 1;
	}

	@Override
	protected boolean onKey(KeyInput input) {
		if (KeybindManager.instance.hudEditorKey.get().matches(input.key(), KeyCombo.currentMods(input.modifiers()))) {
			close();
			return true;
		}
		if (selected == null) {
			return false;
		}
		float step = (KeyCombo.currentMods(input.modifiers()) & GLFW.GLFW_MOD_SHIFT) != 0 ? 10 : 1;
		float dx = input.isLeft() ? -step : input.isRight() ? step : 0;
		float dy = input.isUp() ? -step : input.isDown() ? step : 0;
		if (dx != 0 || dy != 0) {
			selected.moveTo(selected.x() + dx, selected.y() + dy, width, height);
			return true;
		}
		if (input.key() == GLFW.GLFW_KEY_DELETE) {
			selected.setEnabled(false);
			return true;
		}
		return false;
	}
}
