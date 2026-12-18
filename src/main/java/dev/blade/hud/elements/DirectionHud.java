package dev.blade.hud.elements;

import dev.blade.gui.Icons;
import dev.blade.hud.HudModule;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.tracker.MovementTracker;
import dev.blade.utils.Colors;
import dev.blade.utils.Draw;
import net.minecraft.util.math.MathHelper;

public final class DirectionHud extends HudModule {
	private static final String[] POINTS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

	private final ModeSetting style = add(new ModeSetting("Style", "Compass", "Compass", "Text"));
	private final NumberSetting length = add(new NumberSetting("Compass width", 150, 80, 300, 5).when(() -> style.is("Compass")));
	private final NumberSetting fov = add(new NumberSetting("Visible angle", 160, 90, 360, 10, "°").when(() -> style.is("Compass")));
	private final BoolSetting degrees = add(new BoolSetting("Show degrees", true));

	public DirectionHud() {
		super("Direction HUD", "Compass strip or text heading", Icons.COMPASS, AnchorX.CENTER, AnchorY.TOP, 0, 4, Category.MOVEMENT, Category.HUD);
		appearance(true);
	}

	@Override
	protected boolean hasContent() {
		return mc.player != null;
	}

	private float yaw() {
		return mc.player == null ? 180 : MathHelper.floorMod(mc.player.getYaw(mc.getRenderTickCounter().getTickProgress(false)), 360f);
	}

	private String heading() {
		String text = MovementTracker.facing(yaw());
		return degrees.on() ? text + " " + Math.round(yaw()) % 360 + "°" : text;
	}

	@Override
	protected void layout(Draw d, boolean preview) {
		float size = textSize.f();
		if (style.is("Text")) {
			w = d.width(boldFont(), heading(), size);
			h = size * 1.3f;
		} else {
			w = length.f();
			h = size * (degrees.on() ? 2.7f : 1.7f);
		}
	}

	@Override
	protected void paint(Draw d, boolean preview) {
		float size = textSize.f();
		if (style.is("Text")) {
			text(d, boldFont(), heading(), 0, size * 0.65f, size, textColor());
			return;
		}
		float width = length.f();
		float yaw = yaw();
		float range = fov.f();
		float cy = size * 0.75f;
		for (int deg = 0; deg < 360; deg += 15) {
			float diff = MathHelper.wrapDegrees(deg - yaw);
			float t = Math.abs(diff) / (range / 2);
			if (t >= 1) {
				continue;
			}
			float x = width / 2 + diff / range * width;
			float fade = Math.min(1, (1 - t) * 2.5f);
			if (deg % 45 == 0) {
				boolean cardinal = deg % 90 == 0;
				int color = deg == 180 ? accentColor() : textColor();
				textCentered(d, cardinal ? boldFont() : font(), POINTS[deg / 45], x, cy, cardinal ? size : size * 0.8f,
					Colors.mulAlpha(color, fade * (cardinal ? 1 : 0.7f)));
			} else {
				d.line(x, cy - size * 0.2f, x, cy + size * 0.2f, 0.75f, Colors.mulAlpha(textColor(), fade * 0.35f));
			}
		}
		d.round(width / 2 - 0.75f, size * 1.45f, 1.5f, 2.5f, 0.75f, accentColor());
		if (degrees.on()) {
			textCentered(d, font(), Math.round(yaw) % 360 + "°", width / 2, size * 2.3f, size * 0.8f, Colors.mulAlpha(textColor(), 0.75f));
		}
	}
}
