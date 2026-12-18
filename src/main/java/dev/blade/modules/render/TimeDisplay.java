package dev.blade.modules.render;

import dev.blade.gui.Icons;
import dev.blade.hud.TextHud;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.NumberSetting;
import java.util.List;

public final class TimeDisplay extends TextHud {
	private final BoolSetting military = add(new BoolSetting("24-hour clock", true));
	private final BoolSetting day = add(new BoolSetting("Show day", true));
	private final BoolSetting custom;
	private final NumberSetting time;

	public TimeDisplay() {
		super("Time Display", "World time and day, with an optional fixed sky", Icons.SUN, AnchorX.LEFT, AnchorY.TOP, 84, 44, Category.RENDER, Category.HUD);
		group("Sky");
		custom = add(new BoolSetting("Custom sky time", false).desc("Only changes what you see"));
		time = add(new NumberSetting("Sky time", 6000, 0, 23900, 100, " ticks").desc("0 sunrise, 6000 noon, 13000 night, 18000 midnight").when(() -> custom.on()));
		textAppearance();
	}

	public long skyTime(long real) {
		return isEnabled() && custom.on() ? Math.floorDiv(real, 24000L) * 24000L + time.get().longValue() : real;
	}

	@Override
	protected void rows(List<Row> out, boolean preview) {
		long ticks = mc.world == null ? 6000 : mc.world.getLevelProperties().getTimeOfDay();
		long minutes = Math.floorMod(ticks + 6000, 24000L) * 60 / 1000;
		long hour = minutes / 60;
		String text = military.on() ? String.format("%02d:%02d", hour, minutes % 60)
			: String.format("%d:%02d %s", hour % 12 == 0 ? 12 : hour % 12, minutes % 60, hour < 12 ? "AM" : "PM");
		out.add(new Row("World", day.on() ? text + ", day " + Math.floorDiv(ticks, 24000L) : text));
	}
}
