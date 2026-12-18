package dev.blade.gui.components;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

/** Single-line text state; drawn by {@link dev.blade.gui.Ui#textField}. */
public final class TextField {
	public final String placeholder;
	private final int maxLength;
	private String text = "";
	private int cursor;
	private boolean selected;
	private boolean submitted;

	public TextField(String placeholder, int maxLength) {
		this.placeholder = placeholder;
		this.maxLength = maxLength;
	}

	public String text() {
		return text;
	}

	public int cursor() {
		return cursor;
	}

	public boolean isAllSelected() {
		return selected && !text.isEmpty();
	}

	public void setText(String value) {
		text = value.length() > maxLength ? value.substring(0, maxLength) : value;
		cursor = text.length();
		selected = false;
	}

	public void clear() {
		setText("");
	}

	/** True once after Enter was pressed. */
	public boolean consumeSubmit() {
		boolean result = submitted;
		submitted = false;
		return result;
	}

	public void insert(String value) {
		if (selected) {
			clear();
		}
		String clean = value.replaceAll("\\p{Cntrl}", "");
		clean = clean.substring(0, Math.min(clean.length(), maxLength - text.length()));
		text = text.substring(0, cursor) + clean + text.substring(cursor);
		cursor += clean.length();
	}

	public boolean keyPressed(KeyInput input) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (input.isSelectAll()) {
			selected = true;
			return true;
		}
		if (input.isPaste()) {
			insert(mc.keyboard.getClipboard());
			return true;
		}
		if (input.isCopy() || input.isCut()) {
			mc.keyboard.setClipboard(text);
			if (input.isCut()) {
				clear();
			}
			return true;
		}
		switch (input.key()) {
			case GLFW.GLFW_KEY_BACKSPACE -> {
				if (selected || input.hasCtrlOrCmd()) {
					setText(selected ? "" : text.substring(cursor));
					cursor = 0;
				} else if (cursor > 0) {
					int start = text.offsetByCodePoints(cursor, -1);
					text = text.substring(0, start) + text.substring(cursor);
					cursor = start;
				}
			}
			case GLFW.GLFW_KEY_DELETE -> {
				if (selected) {
					clear();
				} else if (cursor < text.length()) {
					text = text.substring(0, cursor) + text.substring(text.offsetByCodePoints(cursor, 1));
				}
			}
			case GLFW.GLFW_KEY_LEFT -> cursor = cursor > 0 ? text.offsetByCodePoints(cursor, -1) : 0;
			case GLFW.GLFW_KEY_RIGHT -> cursor = cursor < text.length() ? text.offsetByCodePoints(cursor, 1) : cursor;
			case GLFW.GLFW_KEY_HOME -> cursor = 0;
			case GLFW.GLFW_KEY_END -> cursor = text.length();
			case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> submitted = true;
			default -> {
				return false;
			}
		}
		selected = false;
		return true;
	}
}
