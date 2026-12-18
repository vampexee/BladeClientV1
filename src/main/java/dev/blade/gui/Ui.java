package dev.blade.gui;

import dev.blade.gui.components.Button;
import dev.blade.gui.components.Popup;
import dev.blade.gui.components.TextField;
import dev.blade.modules.settings.KeySetting;
import dev.blade.utils.Colors;
import dev.blade.utils.Draw;
import dev.blade.utils.Fonts;
import dev.blade.utils.KeyCombo;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

/**
 * Immediate-mode interface state for one screen: widgets are drawn and hit-tested in the same call. Input events
 * arriving between frames are stored and consumed by the next frame.
 */
public final class Ui {
	private static final float DEFAULT_SPEED = 16;

	public Draw d;
	public float width;
	public float height;
	public float mx;
	public float my;
	public float dt;

	private boolean down;
	private boolean pressed;
	private boolean rightPressed;
	private float pressX;
	private float pressY;
	private float scroll;
	private boolean inputBlocked;
	private String dragging;
	private TextField focused;
	private boolean focusTouched;
	private KeySetting capturing;
	private int pendingModifier = -1;
	private Popup popup;
	private Popup nextPopup;
	private float popupAge;
	private String tooltip;
	private String confirmId;
	private long confirmUntil;
	private final Map<String, Float> anims = new HashMap<>();
	private final Deque<float[]> clips = new ArrayDeque<>();

	// Frame

	void begin(Draw draw, float w, float h, float mouseX, float mouseY, float delta) {
		d = draw;
		width = w;
		height = h;
		mx = pressed || rightPressed ? pressX : mouseX;
		my = pressed || rightPressed ? pressY : mouseY;
		dt = delta;
		clips.clear();
		focusTouched = false;
		tooltip = null;
		inputBlocked = popup != null;
		popupAge += delta;
	}

	void end() {
		clips.clear();
		if (popup != null) {
			inputBlocked = false;
			Popup current = popup;
			if ((pressed || rightPressed) && !inside(current.x, current.y, current.w, current.h)) {
				popup = null;
			} else {
				d.ctx.createNewRootLayer();
				current.render(this);
			}
		}
		if (nextPopup != null) {
			popup = nextPopup;
			nextPopup = null;
			popupAge = 0;
		}
		if (tooltip != null && popup == null) {
			drawTooltip();
		}
		if (pressed && !focusTouched) {
			focused = null;
		}
		if (!down) {
			dragging = null;
		}
		pressed = false;
		rightPressed = false;
		scroll = 0;
	}

	private void drawTooltip() {
		d.ctx.createNewRootLayer();
		float w = width(Fonts.UI, tooltip, 7) + 12;
		float x = Math.clamp(mx + 8, 2, Math.max(2, width - w - 2));
		float y = my + 12 + 16 > height ? my - 20 : my + 12;
		d.round(x, y, w, 16, 4, Theme.control());
		d.border(x, y, w, 16, 4, 0.75f, Theme.line());
		text(Fonts.UI, tooltip, x + 6, y + 8, 7, Theme.text());
	}

	public void tooltip(String text) {
		tooltip = text;
	}

	// Raw input from the screen

	void onPress(float x, float y, int button) {
		pressX = x;
		pressY = y;
		if (button == 0) {
			pressed = true;
			down = true;
		} else if (button == 1) {
			rightPressed = true;
		}
	}

	void onRelease(int button) {
		if (button == 0) {
			down = false;
		}
	}

	void onScroll(float amount) {
		scroll += amount;
	}

	// Hit testing

	private boolean inside(float x, float y, float w, float h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	public boolean hovered(float x, float y, float w, float h) {
		if (inputBlocked || !inside(x, y, w, h)) {
			return false;
		}
		float[] clip = clips.peek();
		return clip == null || inside(clip[0], clip[1], clip[2], clip[3]);
	}

	/** Consumes the click so nothing underneath reacts to it as well. */
	public boolean clicked(float x, float y, float w, float h) {
		if (pressed && hovered(x, y, w, h)) {
			pressed = false;
			if (!focusTouched) {
				focused = null;
			}
			return true;
		}
		return false;
	}

	public boolean rightClicked(float x, float y, float w, float h) {
		if (rightPressed && hovered(x, y, w, h)) {
			rightPressed = false;
			return true;
		}
		return false;
	}

	/** True every frame while a drag that started inside the area continues. */
	public boolean drag(String id, float x, float y, float w, float h) {
		if (clicked(x, y, w, h)) {
			dragging = id;
			return true;
		}
		return down && id.equals(dragging);
	}

	public boolean isDragging(String id) {
		return id.equals(dragging);
	}

	public boolean isDraggingAnything() {
		return dragging != null;
	}

	public boolean isDown() {
		return down;
	}

	public float takeScroll(float x, float y, float w, float h) {
		if (scroll != 0 && hovered(x, y, w, h)) {
			float s = scroll;
			scroll = 0;
			return s;
		}
		return 0;
	}

	public void pushClip(float x, float y, float w, float h) {
		d.scissor(x, y, w, h);
		float[] outer = clips.peek();
		if (outer != null) {
			float x2 = Math.min(x + w, outer[0] + outer[2]);
			float y2 = Math.min(y + h, outer[1] + outer[3]);
			x = Math.max(x, outer[0]);
			y = Math.max(y, outer[1]);
			w = Math.max(0, x2 - x);
			h = Math.max(0, y2 - y);
		}
		clips.push(new float[] {x, y, w, h});
	}

	public void popClip() {
		clips.pop();
		d.endScissor();
	}

	/** Whether a row intersects the clip area; lets long lists skip off-screen rows. */
	public boolean visible(float y, float h) {
		float[] clip = clips.peek();
		return clip == null || y + h > clip[1] && y < clip[1] + clip[3];
	}

	// Animation

	public float anim(String id, float target) {
		return anim(id, target, DEFAULT_SPEED);
	}

	public float anim(String id, float target, float speed) {
		Float current = anims.get(id);
		// A widget seen for the first time starts in its final state.
		float value = current == null || !Theme.animationsOn() ? target
			: current + (target - current) * (1 - (float) Math.exp(-dt * speed * Theme.animation().speed.f()));
		if (Math.abs(value - target) < 0.002f) {
			value = target;
		}
		anims.put(id, value);
		return value;
	}

	/** Restarts an animation from a given value. */
	public void setAnim(String id, float value) {
		anims.put(id, value);
	}

	public float hoverAnim(String id, float x, float y, float w, float h) {
		float target = hovered(x, y, w, h) ? 1 : 0;
		return Theme.animation().hover.on() ? anim(id, target, 20) : target;
	}

	// Popups

	public Popup popup() {
		return popup;
	}

	public void open(Popup next) {
		nextPopup = next;
	}

	public void close() {
		popup = null;
	}

	public float popupProgress() {
		return Theme.animationsOn() ? 1 - (float) Math.pow(1 - Math.min(1, popupAge * 7 * Theme.animation().speed.f()), 3) : 1;
	}

	// Text with the theme's text size applied

	public float text(Fonts font, String text, float x, float cy, float size, int color) {
		return d.text(font, text, x, cy, size * Theme.textScale(), color);
	}

	public void textRight(Fonts font, String text, float right, float cy, float size, int color) {
		d.textRight(font, text, right, cy, size * Theme.textScale(), color);
	}

	public void textCentered(Fonts font, String text, float cx, float cy, float size, int color) {
		d.textCentered(font, text, cx, cy, size * Theme.textScale(), color);
	}

	public float width(Fonts font, String text, float size) {
		return d.width(font, text, size * Theme.textScale());
	}

	public String trim(Fonts font, String text, float size, float max) {
		return d.trim(font, text, size * Theme.textScale(), max);
	}

	public void sectionTitle(String title, float x, float y) {
		text(Fonts.BOLD, title, x + 2, y + 6, 8, Theme.subText());
	}

	public void panel(float x, float y, float w, float h) {
		d.round(x, y, w, h, Theme.radius() * 0.8f, Theme.card());
	}

	// Widgets

	public boolean button(String id, String label, String icon, float x, float y, float w, float h, Button.Style style) {
		return Button.render(this, id, label, icon, x, y, w, h, style);
	}

	/** Needs a second click within three seconds. */
	public boolean confirmButton(String id, String label, float x, float y, float w, float h) {
		boolean armed = id.equals(confirmId) && System.currentTimeMillis() < confirmUntil;
		if (!Button.render(this, id, armed ? "Confirm" : label, null, x, y, w, h, armed ? Button.Style.DANGER : Button.Style.NORMAL)) {
			return false;
		}
		confirmId = armed ? null : id;
		confirmUntil = System.currentTimeMillis() + 3000;
		return armed;
	}

	public boolean iconButton(String id, String icon, float x, float y, float size, int color) {
		float hover = hoverAnim("ib." + id, x, y, size, size);
		d.round(x, y, size, size, Theme.smallRadius(), Colors.mulAlpha(Theme.controlHover(), hover));
		d.icon(icon, x + size / 2, y + size / 2, size * 0.58f, Colors.lerp(color, Theme.text(), hover));
		return clicked(x, y, size, size);
	}

	public void textField(TextField field, float x, float y, float w, float h) {
		textField(field, x, y, w, h, null);
	}

	public void textField(TextField field, float x, float y, float w, float h, String icon) {
		boolean focus = focused == field;
		float t = anim("tf." + System.identityHashCode(field), focus ? 1 : 0);
		d.round(x, y, w, h, Theme.smallRadius(), Theme.control());
		d.border(x, y, w, h, Theme.smallRadius(), 0.75f, Colors.lerp(Theme.line(), Theme.accent(), t));
		float tx = x + 7;
		if (icon != null) {
			d.icon(icon, x + 11, y + h / 2, 9, Colors.lerp(Theme.subText(), Theme.accent2(), t));
			tx = x + 20;
		}
		pushClip(tx, y, w - (tx - x) - 5, h);
		float cy = y + h / 2;
		if (field.text().isEmpty()) {
			text(Fonts.UI, field.placeholder, tx, cy, 7.5f, Colors.mulAlpha(Theme.subText(), 0.8f));
		}
		if (focus && field.isAllSelected()) {
			d.rect(tx - 1, cy - 5, width(Fonts.UI, field.text(), 7.5f) + 2, 10, Colors.withAlpha(Theme.accent(), 0.45f));
		}
		text(Fonts.UI, field.text(), tx, cy, 7.5f, Theme.text());
		if (focus && System.currentTimeMillis() % 1000 < 550) {
			float caret = tx + width(Fonts.UI, field.text().substring(0, field.cursor()), 7.5f);
			d.rect(caret, cy - 4.5f, 0.75f, 9, Theme.text());
		}
		popClip();
		if (clicked(x, y, w, h)) {
			focus(field);
		}
	}

	public void focus(TextField field) {
		focused = field;
		focusTouched = true;
	}

	public boolean isFocused(TextField field) {
		return focused == field;
	}

	public TextField focusedField() {
		return focused;
	}

	public void keyButton(KeySetting setting, float x, float y, float w, float h) {
		boolean active = capturing == setting;
		float hover = hoverAnim("key." + System.identityHashCode(setting), x, y, w, h);
		d.round(x, y, w, h, Theme.smallRadius(), Colors.lerp(Theme.control(), Theme.controlHover(), hover));
		if (active) {
			d.border(x, y, w, h, Theme.smallRadius(), 0.75f, Theme.accent());
		}
		String label = active ? "Press a key" : setting.get().display();
		int color = active ? Theme.accent2() : setting.get().isNone() ? Theme.subText() : Theme.text();
		textCentered(Fonts.UI, trim(Fonts.UI, label, 7.5f, w - 6), x + w / 2, y + h / 2, 7.5f, color);
		if (hover > 0.5f && !active && !setting.vanilla) {
			tooltip("Click to rebind, right-click to clear");
		}
		if (clicked(x, y, w, h)) {
			capturing = setting;
			pendingModifier = -1;
		} else if (!setting.vanilla && rightClicked(x, y, w, h)) {
			setting.set(KeyCombo.NONE);
		}
	}

	// Keyboard. Each returns true when the event was used.

	boolean captureMouse(int button) {
		if (capturing == null) {
			return false;
		}
		// Modules are toggled from the keyboard; a click while waiting cancels instead.
		if (capturing.vanilla) {
			capturing.set(KeyCombo.of(KeyCombo.MOUSE_BASE - button));
		}
		capturing = null;
		return true;
	}

	boolean keyPressed(KeyInput input) {
		if (capturing != null) {
			int key = input.key();
			if (key == GLFW.GLFW_KEY_ESCAPE) {
				capturing = null;
			} else if (!capturing.vanilla && (key == GLFW.GLFW_KEY_DELETE || key == GLFW.GLFW_KEY_BACKSPACE)) {
				capturing.set(KeyCombo.NONE);
				capturing = null;
			} else if (!capturing.vanilla && KeyCombo.isModifierKey(key)) {
				// Could be the start of a combination; decided on release.
				pendingModifier = key;
			} else {
				capturing.set(new KeyCombo(key, capturing.vanilla ? 0 : KeyCombo.currentMods(input.modifiers())));
				capturing = null;
			}
			return true;
		}
		if (popup != null && input.key() == GLFW.GLFW_KEY_ESCAPE) {
			popup = null;
			focused = null;
			return true;
		}
		return focused != null && input.key() != GLFW.GLFW_KEY_ESCAPE && (focused.keyPressed(input) || !input.hasCtrlOrCmd() && input.key() < GLFW.GLFW_KEY_ESCAPE);
	}

	boolean keyReleased(KeyInput input) {
		if (capturing != null && input.key() == pendingModifier) {
			capturing.set(KeyCombo.of(pendingModifier));
			capturing = null;
			pendingModifier = -1;
			return true;
		}
		return false;
	}

	boolean charTyped(String text) {
		if (focused == null || capturing != null) {
			return false;
		}
		focused.insert(text);
		return true;
	}
}
