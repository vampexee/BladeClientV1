package dev.blade.gui;

/** Free-form page content. Draws from {@code y} downwards and returns the height used. */
@FunctionalInterface
public interface CustomPage {
	float render(Ui ui, float x, float y, float width);
}
