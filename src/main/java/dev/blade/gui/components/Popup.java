package dev.blade.gui.components;

import dev.blade.gui.Ui;

/** Floating content drawn above everything else. Input outside it closes it. */
public abstract class Popup {
	public float x;
	public float y;
	public float w;
	public float h;

	/** Positions the popup under an anchor, flipping above it when there is no room. */
	protected void placeAt(Ui ui, float anchorX, float anchorY, float anchorW, float anchorH) {
		x = Math.clamp(anchorX + anchorW - w, 4, Math.max(4, ui.width - w - 4));
		y = anchorY + anchorH + 3;
		if (y + h > ui.height - 4) {
			y = Math.max(4, anchorY - h - 3);
		}
	}

	public abstract void render(Ui ui);
}
