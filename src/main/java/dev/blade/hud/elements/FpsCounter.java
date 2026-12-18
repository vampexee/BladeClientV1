package dev.blade.hud.elements;

import dev.blade.gui.Icons;
import dev.blade.hud.TextHud;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.tracker.FrameTracker;
import java.util.List;
import java.util.Locale;

public final class FpsCounter extends TextHud {
	private final BoolSetting frameTime = add(new BoolSetting("Show frame time", false).desc("Average milliseconds per frame"));
	private final BoolSetting colored = add(new BoolSetting("Color by performance", false).desc("Green above 120, red below 45"));

	public FpsCounter() {
		super("FPS Counter", "Live frame rate, updated four times a second", Icons.GAUGE, AnchorX.LEFT, AnchorY.TOP, 6, 6, Category.HUD);
		textAppearance();
		enabledByDefault();
	}

	@Override
	protected void rows(List<Row> out, boolean preview) {
		int fps = FrameTracker.fps();
		String value = Integer.toString(fps);
		if (frameTime.on()) {
			value += String.format(Locale.ROOT, " (%.1f ms)", FrameTracker.frameMs());
		}
		out.add(new Row("FPS", value, !colored.on() ? 0 : fps >= 120 ? 0xFF34D399 : fps >= 45 ? 0xFFFBBF24 : 0xFFF87171));
	}
}
