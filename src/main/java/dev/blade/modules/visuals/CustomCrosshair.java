package dev.blade.modules.visuals;

import dev.blade.gui.CustomPage;
import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ColorSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.tracker.CombatTracker;
import dev.blade.utils.Colors;
import dev.blade.utils.Draw;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;

/** Sizes are physical pixels, so lines stay sharp at every GUI scale. */
public final class CustomCrosshair extends Module {
	private final ModeSetting shape = add(new ModeSetting("Shape", "Cross", "Cross", "T shape", "Circle", "Dot only", "X shape"));
	private final NumberSetting length = add(new NumberSetting("Length", 9, 1, 40, 1, " px").when(() -> !shape.is("Dot only")));
	private final NumberSetting thickness = add(new NumberSetting("Thickness", 2, 1, 12, 1, " px").when(() -> !shape.is("Dot only")));
	private final NumberSetting gap = add(new NumberSetting("Gap", 4, 0, 30, 1, " px").when(() -> !shape.is("Dot only")));
	private final BoolSetting dot = add(new BoolSetting("Center dot", false).when(() -> !shape.is("Dot only")));
	private final NumberSetting dotSize = add(new NumberSetting("Dot size", 3, 1, 12, 1, " px").when(() -> dot.on() || shape.is("Dot only")));
	private final BoolSetting outline = add(new BoolSetting("Outline", true));

	private final ColorSetting color;
	private final BoolSetting highlight;
	private final ColorSetting targetColor;
	private final BoolSetting expand;
	private final BoolSetting hitMarker;
	private final ColorSetting hitColor;

	public CustomCrosshair() {
		super("Custom Crosshair", "Design your own crosshair with a live preview", Icons.CROSSHAIR, Category.COMBAT, Category.VISUALS);
		group("Colors");
		color = add(new ColorSetting("Color", 0xFFFFFFFF, true));
		highlight = add(new BoolSetting("Highlight targets", true).desc("Change color while aiming at an entity in reach"));
		targetColor = add(new ColorSetting("Target color", 0xFFB388FF, true).when(() -> highlight.on()));
		group("Feedback");
		expand = add(new BoolSetting("Expand on cooldown", false).desc("The gap widens until your attack is charged"));
		hitMarker = add(new BoolSetting("Hit marker", true).desc("Brief mark when the server confirms a hit"));
		hitColor = add(new ColorSetting("Hit marker color", 0xFFFFFFFF).when(() -> hitMarker.on()));
	}

	public void render(DrawContext context) {
		Draw d = new Draw(context);
		float scale = mc.getWindow().getScaleFactor();
		d.push();
		d.scale(1 / scale);
		boolean aiming = highlight.on() && mc.targetedEntity instanceof LivingEntity living && living.isAlive();
		float charge = expand.on() ? 1 - mc.player.getAttackCooldownProgress(mc.getRenderTickCounter().getTickProgress(false)) : 0;
		float cx = mc.getWindow().getFramebufferWidth() / 2;
		float cy = mc.getWindow().getFramebufferHeight() / 2;
		draw(d, cx, cy, aiming ? targetColor.get() : color.get(), charge);
		long since = System.currentTimeMillis() - CombatTracker.lastHitTime;
		if (hitMarker.on() && since < 250) {
			marker(d, cx, cy, Colors.mulAlpha(hitColor.get(), 1 - since / 250f));
		}
		d.pop();
	}

	private void marker(Draw d, float cx, float cy, int c) {
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sy = -1; sy <= 1; sy += 2) {
				d.line(cx + sx * 7, cy + sy * 7, cx + sx * 14, cy + sy * 14, 2, c);
			}
		}
	}

	private void bar(Draw d, float x, float y, float w, float h, int c, boolean outlinePass) {
		if (outlinePass) {
			d.rect(x - 1, y - 1, w + 2, h + 2, Colors.mulAlpha(0xC0000000, Colors.alpha(c) / 255f));
		} else {
			d.rect(x, y, w, h, c);
		}
	}

	private void draw(Draw d, float cx, float cy, int c, float charge) {
		int outlineColor = Colors.mulAlpha(0xC0000000, Colors.alpha(c) / 255f);
		float len = length.f();
		float t = thickness.f();
		float g = gap.f() + Math.round(charge * 8);
		// Whole-pixel offset keeps even and odd thicknesses sharp.
		float half = (float) Math.floor(t / 2);
		if (shape.is("Circle")) {
			float r = g + len / 2;
			if (outline.on()) {
				d.arc(cx, cy, r, t + 2, 0, 1, outlineColor);
			}
			d.arc(cx, cy, r, t, 0, 1, c);
		} else if (shape.is("X shape")) {
			for (int pass = outline.on() ? 0 : 1; pass < 2; pass++) {
				for (int sx = -1; sx <= 1; sx += 2) {
					for (int sy = -1; sy <= 1; sy += 2) {
						float a = g * 0.7071f;
						float b = (g + len) * 0.7071f;
						float e = pass == 0 ? 0.7f : 0;
						d.line(cx + sx * (a - e), cy + sy * (a - e), cx + sx * (b + e), cy + sy * (b + e), pass == 0 ? t + 2 : t, pass == 0 ? outlineColor : c);
					}
				}
			}
		} else if (!shape.is("Dot only")) {
			for (int pass = outline.on() ? 0 : 1; pass < 2; pass++) {
				boolean out = pass == 0;
				bar(d, cx - half - g - len, cy - half, len, t, c, out);
				bar(d, cx - half + t + g, cy - half, len, t, c, out);
				bar(d, cx - half, cy - half + t + g, t, len, c, out);
				if (!shape.is("T shape")) {
					bar(d, cx - half, cy - half - g - len, t, len, c, out);
				}
			}
		}
		if (dot.on() || shape.is("Dot only")) {
			float s = dotSize.f();
			float o = (float) Math.floor(s / 2);
			if (outline.on()) {
				d.rect(cx - o - 1, cy - o - 1, s + 2, s + 2, outlineColor);
			}
			d.rect(cx - o, cy - o, s, s, c);
		}
	}

	@Override
	public CustomPage customPage() {
		return (ui, x, y, width) -> {
			float h = 70;
			ui.sectionTitle("Preview", x, y);
			y += 16;
			ui.panel(x, y, width, h);
			Draw d = ui.d;
			float mid = width / 2;
			d.gradient(x + 1, y + 1, mid - 1, h - 2, 0xFF7FA8D8, 0xFF5E8C4A, true);
			d.gradient(x + mid, y + 1, mid - 1, h - 2, 0xFF1A1A24, 0xFF2A2433, true);
			float px = d.px();
			d.push();
			d.scale(1 / px);
			draw(d, Math.round((x + mid / 2) * px), Math.round((y + h / 2) * px), color.get(), 0);
			draw(d, Math.round((x + mid * 1.5f) * px), Math.round((y + h / 2) * px), highlight.on() ? targetColor.get() : color.get(), 0);
			d.pop();
			return h + 22;
		};
	}
}
