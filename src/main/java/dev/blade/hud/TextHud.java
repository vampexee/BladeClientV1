package dev.blade.hud;

import dev.blade.modules.Category;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.utils.Draw;
import java.util.ArrayList;
import java.util.List;

/** HUD element made of label/value lines. Text is rebuilt once per tick rather than every frame. */
public abstract class TextHud extends HudModule {
	/** A null label draws the value alone; a zero colour means the default text colour. */
	public record Row(String label, String value, int color) {
		public Row(String label, String value) {
			this(label, value, 0);
		}
	}

	private ModeSetting format;
	private List<Row> rows = List.of();
	private boolean stale = true;
	private boolean lastPreview;

	protected TextHud(String name, String description, String icon, AnchorX ax, AnchorY ay, float ox, float oy, Category... categories) {
		super(name, description, icon, ax, ay, ox, oy, categories);
	}

	protected void textAppearance() {
		appearance(true);
		format = add(new ModeSetting("Label style", "Label first", "Label first", "Value first", "Value only"));
	}

	/** Adds the lines to show. {@code preview} asks for sample data when no real data exists. */
	protected abstract void rows(List<Row> out, boolean preview);

	@Override
	public void tick() {
		stale = true;
	}

	@Override
	protected void layout(Draw d, boolean preview) {
		if (stale || preview || lastPreview) {
			List<Row> fresh = new ArrayList<>(rows.size());
			rows(fresh, preview);
			rows = fresh;
			stale = false;
			lastPreview = preview;
		}
		w = 0;
		for (Row row : rows) {
			w = Math.max(w, rowWidth(d, row));
		}
		h = rows.size() * lineHeight();
	}

	@Override
	protected boolean hasContent() {
		return mc.player != null;
	}

	private float lineHeight() {
		return textSize.f() * 1.3f;
	}

	private boolean labelShown(Row row) {
		return row.label != null && !format.is("Value only");
	}

	private float rowWidth(Draw d, Row row) {
		float size = textSize.f();
		float width = d.width(boldFont(), row.value, size);
		return labelShown(row) ? width + size * 0.4f + d.width(boldFont(), row.label, size) : width;
	}

	@Override
	protected void paint(Draw d, boolean preview) {
		float size = textSize.f();
		float contentW = w - paddingX() * 2;
		float y = lineHeight() / 2;
		for (Row row : rows) {
			float free = contentW - rowWidth(d, row);
			float x = anchorX() == AnchorX.RIGHT ? free : anchorX() == AnchorX.CENTER ? free / 2 : 0;
			int valueColor = row.color == 0 ? textColor() : row.color;
			if (!labelShown(row)) {
				text(d, boldFont(), row.value, x, y, size, valueColor);
			} else if (format.is("Label first")) {
				x += text(d, boldFont(), row.label, x, y, size, accentColor()) + size * 0.4f;
				text(d, boldFont(), row.value, x, y, size, valueColor);
			} else {
				x += text(d, boldFont(), row.value, x, y, size, valueColor) + size * 0.4f;
				text(d, boldFont(), row.label, x, y, size, accentColor());
			}
			y += lineHeight();
		}
	}
}
