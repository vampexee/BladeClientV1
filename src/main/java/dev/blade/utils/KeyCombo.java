package dev.blade.utils;

import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/** A key plus modifiers. Mouse buttons are stored as {@code MOUSE_BASE - button}. */
public record KeyCombo(int key, int mods) {
	public static final int MOUSE_BASE = -100;
	public static final KeyCombo NONE = new KeyCombo(GLFW.GLFW_KEY_UNKNOWN, 0);
	private static final int MOD_MASK = GLFW.GLFW_MOD_SHIFT | GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_ALT;

	public static KeyCombo of(int key) {
		return new KeyCombo(key, 0);
	}

	public static KeyCombo of(InputUtil.Key key) {
		return key.getCategory() == InputUtil.Type.MOUSE ? of(MOUSE_BASE - key.getCode()) : of(key.getCode());
	}

	public InputUtil.Key toInputKey() {
		if (isNone()) {
			return InputUtil.UNKNOWN_KEY;
		}
		return key <= MOUSE_BASE ? InputUtil.Type.MOUSE.createFromCode(MOUSE_BASE - key) : InputUtil.Type.KEYSYM.createFromCode(key);
	}

	public boolean isNone() {
		return key == GLFW.GLFW_KEY_UNKNOWN;
	}

	public boolean matches(int pressedKey, int pressedMods) {
		if (isNone() || pressedKey != key) {
			return false;
		}
		// A modifier used as the main key reports itself in the modifier bits, so ignore those there.
		return isModifierKey(key) ? mods == 0 : (pressedMods & MOD_MASK) == mods;
	}

	public static boolean isModifierKey(int key) {
		return key >= GLFW.GLFW_KEY_LEFT_SHIFT && key <= GLFW.GLFW_KEY_RIGHT_SUPER;
	}

	private static boolean down(int key) {
		return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow(), key);
	}

	/** Event modifiers merged with the live key state; some input paths do not report modifiers. */
	public static int currentMods(int eventMods) {
		int mods = eventMods & MOD_MASK;
		if (down(GLFW.GLFW_KEY_LEFT_CONTROL) || down(GLFW.GLFW_KEY_RIGHT_CONTROL)) {
			mods |= GLFW.GLFW_MOD_CONTROL;
		}
		if (down(GLFW.GLFW_KEY_LEFT_SHIFT) || down(GLFW.GLFW_KEY_RIGHT_SHIFT)) {
			mods |= GLFW.GLFW_MOD_SHIFT;
		}
		if (down(GLFW.GLFW_KEY_LEFT_ALT) || down(GLFW.GLFW_KEY_RIGHT_ALT)) {
			mods |= GLFW.GLFW_MOD_ALT;
		}
		return mods;
	}

	public String display() {
		if (isNone()) {
			return "None";
		}
		String name = toInputKey().getLocalizedText().getString();
		return ((mods & GLFW.GLFW_MOD_CONTROL) != 0 ? "Ctrl + " : "")
			+ ((mods & GLFW.GLFW_MOD_SHIFT) != 0 ? "Shift + " : "")
			+ ((mods & GLFW.GLFW_MOD_ALT) != 0 ? "Alt + " : "")
			+ (name.length() == 1 ? name.toUpperCase(Locale.ROOT) : name);
	}
}
