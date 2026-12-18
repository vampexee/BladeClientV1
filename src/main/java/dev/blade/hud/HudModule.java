package dev.blade.hud;

import com.google.gson.JsonObject;
import dev.blade.config.ConfigManager;
import dev.blade.gui.Theme;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ColorSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.modules.visuals.CustomHudColors;
import dev.blade.utils.Colors;
import dev.blade.utils.Draw;
import dev.blade.utils.Fonts;

/**
 * A module with an on-screen element. Positions are stored as an offset from the nearest screen anchor, so layouts
 * survive resolution and GUI scale changes.
 */
public abstract class HudModule extends Module {
	public static final String APPEARANCE = "Appearance";

	public enum AnchorX {
		LEFT, CENTER, RIGHT
	}

	public enum AnchorY {
		TOP, MIDDLE, BOTTOM
	}

	private final AnchorX defaultAx;
	private final AnchorY defaultAy;
	private final float defaultOx;
	private final float defaultOy;
	private AnchorX ax;
	private AnchorY ay;
	private float ox;
	private float oy;

	/** Unscaled size, set by {@link #layout}. */
	protected float w;
	protected float h;
	/** Last drawn rectangle in GUI coordinates. */
	private float drawnX;
	private float drawnY;
	private float smoothX = Float.NaN;
	private float smoothY = Float.NaN;

	public NumberSetting scale;
	public NumberSetting opacity;
	public NumberSetting textSize;
	protected ModeSetting font;
	protected BoolSetting themeColors;
	protected ColorSetting textColor;
	protected ColorSetting labelColor;
	protected BoolSetting background;
	protected ColorSetting backgroundColor;
	protected NumberSetting radius;
	protected BoolSetting border;
	protected BoolSetting textShadow;

	protected HudModule(String name, String description, String icon, AnchorX ax, AnchorY ay, float ox, float oy, Category... categories) {
		super(name, description, icon, categories);
		this.defaultAx = this.ax = ax;
		this.defaultAy = this.ay = ay;
		this.defaultOx = this.ox = ox;
		this.defaultOy = this.oy = oy;
	}

	/** Registers the shared look settings. Call at the end of the constructor so own settings come first. */
	protected void appearance(boolean withBackground) {
		group(APPEARANCE);
		scale = add(new NumberSetting("Scale", 1, 0.5, 3, 0.05, "x"));
		opacity = add(new NumberSetting("Opacity", 100, 10, 100, 1, "%"));
		textSize = add(new NumberSetting("Text size", 8, 5, 16, 0.5));
		font = add(new ModeSetting("Font", "Blade", "Blade", "Minecraft"));
		textShadow = add(new BoolSetting("Text shadow", false));
		themeColors = add(new BoolSetting("Use theme colors", true).desc("Follow the accent and background of the client theme"));
		textColor = add(new ColorSetting("Text color", 0xFFFFFFFF));
		labelColor = add(new ColorSetting("Accent color", 0xFF9D6BFF).when(() -> !themeColors.on()));
		background = add(new BoolSetting("Background", withBackground));
		backgroundColor = add(new ColorSetting("Background color", 0xA80E0D14, true).when(() -> background.on() && !themeColors.on()));
		radius = add(new NumberSetting("Corner radius", 4, 0, 12, 0.5).when(() -> background.on()));
		border = add(new BoolSetting("Border", false).when(() -> background.on()));
	}

	// Hooks

	/** Measures content and sets {@link #w} and {@link #h} excluding padding. */
	protected abstract void layout(Draw d, boolean preview);

	/** Draws content with the origin at the top-left corner. */
	protected abstract void paint(Draw d, boolean preview);

	/** False when there is nothing to show right now; ignored in the editor. */
	protected boolean hasContent() {
		return true;
	}

	// Colours

	protected int textColor() {
		CustomHudColors global = ModuleManager.get(CustomHudColors.class);
		return global.isEnabled() ? global.text.get() : textColor.get();
	}

	protected int accentColor() {
		CustomHudColors global = ModuleManager.get(CustomHudColors.class);
		if (global.isEnabled()) {
			return global.accent(drawnX, drawnY);
		}
		return themeColors.on() ? Theme.accent() : labelColor.get();
	}

	protected int backgroundColor() {
		CustomHudColors global = ModuleManager.get(CustomHudColors.class);
		if (global.isEnabled()) {
			return global.background.get();
		}
		return themeColors.on() ? Colors.withAlpha(Theme.background(), 0.66f) : backgroundColor.get();
	}

	protected Fonts font() {
		return font.is("Minecraft") ? Fonts.MINECRAFT : Fonts.UI;
	}

	protected Fonts boldFont() {
		return font.is("Minecraft") ? Fonts.MINECRAFT : Fonts.BOLD;
	}

	protected float text(Draw d, Fonts f, String text, float x, float centerY, float size, int color) {
		if (textShadow.on()) {
			float off = Math.max(1 / d.px(), size / 12);
			d.text(f, text, x + off, centerY + off, size, Colors.mulAlpha(0xB0000000, Colors.alpha(color) / 255f));
		}
		return d.text(f, text, x, centerY, size, color);
	}

	protected void textCentered(Draw d, Fonts f, String text, float centerX, float centerY, float size, int color) {
		text(d, f, text, centerX - d.width(f, text, size) / 2, centerY, size, color);
	}

	// Rendering

	protected float paddingX() {
		return background.on() ? 5 : 0;
	}

	protected float paddingY() {
		return background.on() ? 3.5f : 0;
	}

	/** Where the editor currently shows the element while it eases towards {@link #x()}. */
	public float shownX() {
		return Float.isNaN(smoothX) ? x() : smoothX;
	}

	public float shownY() {
		return Float.isNaN(smoothY) ? y() : smoothY;
	}

	final void render(Draw d, float screenW, float screenH, boolean editor, float ghost, float dt) {
		if (!editor && !hasContent()) {
			return;
		}
		float s = scale.f();
		d.push();
		d.scale(s);
		layout(d, editor);
		d.pop();
		w += paddingX() * 2;
		h += paddingY() * 2;

		float x = Math.clamp(resolveX(screenW), 0, Math.max(0, screenW - w * s));
		float y = Math.clamp(resolveY(screenH), 0, Math.max(0, screenH - h * s));
		drawnX = x;
		drawnY = y;
		if (editor && Theme.animationsOn() && !Float.isNaN(smoothX)) {
			float k = 1 - (float) Math.exp(-dt * 28);
			smoothX += (x - smoothX) * k;
			smoothY += (y - smoothY) * k;
			x = smoothX;
			y = smoothY;
		} else {
			smoothX = editor ? x : Float.NaN;
			smoothY = editor ? y : Float.NaN;
		}

		float oldAlpha = d.alpha;
		d.alpha *= opacity.f() / 100f * ghost;
		d.push();
		d.translate(x, y);
		d.scale(s);
		if (background.on()) {
			paintBackground(d);
		}
		d.translate(paddingX(), paddingY());
		paint(d, editor);
		d.pop();
		d.alpha = oldAlpha;
	}

	protected void paintBackground(Draw d) {
		d.round(0, 0, w, h, radius.f(), backgroundColor());
		if (border.on()) {
			d.border(0, 0, w, h, radius.f(), 0.75f, Colors.mulAlpha(accentColor(), 0.6f));
		}
	}

	// Position

	private float resolveX(float screenW) {
		float width = w * scale.f();
		return switch (ax) {
			case LEFT -> ox;
			case CENTER -> (screenW - width) / 2 + ox;
			case RIGHT -> screenW - width - ox;
		};
	}

	private float resolveY(float screenH) {
		float height = h * scale.f();
		return switch (ay) {
			case TOP -> oy;
			case MIDDLE -> (screenH - height) / 2 + oy;
			case BOTTOM -> screenH - height - oy;
		};
	}

	public float x() {
		return drawnX;
	}

	public float y() {
		return drawnY;
	}

	public float width() {
		return w * scale.f();
	}

	public float height() {
		return h * scale.f();
	}

	/** Places the top-left corner and re-anchors to whichever third of the screen the element's centre is in. */
	public void moveTo(float x, float y, float screenW, float screenH) {
		float width = width();
		float height = height();
		x = Math.clamp(x, 0, Math.max(0, screenW - width));
		y = Math.clamp(y, 0, Math.max(0, screenH - height));
		float cx = (x + width / 2) / screenW;
		float cy = (y + height / 2) / screenH;
		ax = cx < 1 / 3f ? AnchorX.LEFT : cx > 2 / 3f ? AnchorX.RIGHT : AnchorX.CENTER;
		ay = cy < 1 / 3f ? AnchorY.TOP : cy > 2 / 3f ? AnchorY.BOTTOM : AnchorY.MIDDLE;
		ox = ax == AnchorX.LEFT ? x : ax == AnchorX.RIGHT ? screenW - width - x : x - (screenW - width) / 2;
		oy = ay == AnchorY.TOP ? y : ay == AnchorY.BOTTOM ? screenH - height - y : y - (screenH - height) / 2;
		drawnX = x;
		drawnY = y;
		ConfigManager.markDirty();
	}

	/** Changes the scale while keeping the top-left corner where it is. */
	public void resizeTo(double newScale, float screenW, float screenH) {
		float x = drawnX;
		float y = drawnY;
		scale.set(newScale);
		moveTo(x, y, screenW, screenH);
	}

	public void resetPosition() {
		ax = defaultAx;
		ay = defaultAy;
		ox = defaultOx;
		oy = defaultOy;
		ConfigManager.markDirty();
	}

	protected AnchorX anchorX() {
		return ax;
	}

	public JsonObject positionToJson() {
		JsonObject json = new JsonObject();
		json.addProperty("anchorX", ax.name());
		json.addProperty("anchorY", ay.name());
		json.addProperty("x", ox);
		json.addProperty("y", oy);
		return json;
	}

	public void positionFromJson(JsonObject json) {
		AnchorX newAx = AnchorX.valueOf(json.get("anchorX").getAsString());
		AnchorY newAy = AnchorY.valueOf(json.get("anchorY").getAsString());
		float newX = json.get("x").getAsFloat();
		float newY = json.get("y").getAsFloat();
		if (!Float.isFinite(newX) || !Float.isFinite(newY)) {
			throw new IllegalArgumentException("position is not finite");
		}
		ax = newAx;
		ay = newAy;
		ox = newX;
		oy = newY;
	}
}
