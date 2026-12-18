package dev.blade.hud.elements;

import dev.blade.gui.Icons;
import dev.blade.hud.TextHud;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public final class Clock extends TextHud {
	private final BoolSetting military = add(new BoolSetting("24-hour clock", false));
	private final BoolSetting seconds = add(new BoolSetting("Show seconds", false));
	private final BoolSetting date = add(new BoolSetting("Show date", false));

	public Clock() {
		super("Clock", "Your local time", Icons.CLOCK, AnchorX.LEFT, AnchorY.TOP, 6, 120, Category.HUD);
		textAppearance();
	}

	@Override
	protected void rows(List<Row> out, boolean preview) {
		LocalDateTime now = LocalDateTime.now();
		String pattern = (military.on() ? "HH:mm" : "h:mm") + (seconds.on() ? ":ss" : "") + (military.on() ? "" : " a");
		out.add(new Row("Time", now.format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH))));
		if (date.on()) {
			out.add(new Row("Date", now.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH))));
		}
	}
}
