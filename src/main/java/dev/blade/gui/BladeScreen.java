package dev.blade.gui;

import dev.blade.config.ConfigManager;
import dev.blade.notify.Notifications;
import dev.blade.utils.Draw;
import dev.blade.utils.VanillaOptions;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.Window;
import net.minecraft.text.Text;

/**
 * Base of the BLADE screens. Content is laid out in its own units that depend on the window size rather than the
 * game's GUI scale, so the interface looks the same at every GUI scale setting.
 */
public abstract class BladeScreen extends Screen {
	protected final Screen parent;
	protected final Ui ui = new Ui();
	private final float minWidth;
	private final float minHeight;
	private long lastFrame;

	protected BladeScreen(String title, Screen parent, float minWidth, float minHeight) {
		super(Text.literal(title));
		this.parent = parent;
		this.minWidth = minWidth;
		this.minHeight = minHeight;
	}

	/** Physical pixels per interface unit, kept small enough for the whole interface to fit the window. */
	private float pixelsPerUnit() {
		Window window = client.getWindow();
		float w = window.getFramebufferWidth();
		float h = window.getFramebufferHeight();
		float wanted = Math.min(w / 960f, h / 540f) * Theme.uiScale();
		return Math.min(wanted, Math.min(w / minWidth, h / minHeight));
	}

	/** Interface units per GUI-scaled unit. */
	protected float unitsPerGui() {
		return client.getWindow().getScaleFactor() / pixelsPerUnit();
	}

	protected abstract void renderContent(DrawContext context, float w, float h);

	/** World dimming between 0 and 1. */
	protected abstract float dim();

	protected abstract boolean wantsBlur();

	@Override
	public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
		if (client.world == null) {
			renderPanoramaBackground(context, delta);
		}
		if (wantsBlur()) {
			applyBlur(context);
		}
		context.fill(0, 0, width, height, Math.round(dim() * 255) << 24);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		long now = System.nanoTime();
		float dt = lastFrame == 0 ? 0 : Math.min(0.1f, (now - lastFrame) / 1.0e9f);
		lastFrame = now;
		float k = unitsPerGui();
		float w = client.getWindow().getFramebufferWidth() / pixelsPerUnit();
		float h = client.getWindow().getFramebufferHeight() / pixelsPerUnit();
		Draw d = new Draw(context);
		d.push();
		d.scale(1 / k);
		ui.begin(d, w, h, (float) client.mouse.getScaledX(client.getWindow()) * k, (float) client.mouse.getScaledY(client.getWindow()) * k, dt);
		renderContent(context, w, h);
		d.alpha = 1;
		ui.end();
		d.pop();
		context.createNewRootLayer();
		Notifications.render(new Draw(context), width, height);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (!ui.captureMouse(click.button())) {
			float k = unitsPerGui();
			ui.onPress((float) click.x() * k, (float) click.y() * k, click.button());
		}
		return true;
	}

	@Override
	public boolean mouseReleased(Click click) {
		ui.onRelease(click.button());
		return true;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		ui.onScroll((float) vertical);
		return true;
	}

	@Override
	public boolean keyPressed(KeyInput input) {
		if (ui.keyPressed(input)) {
			return true;
		}
		if (input.isEscape()) {
			close();
			return true;
		}
		return onKey(input);
	}

	protected boolean onKey(KeyInput input) {
		return false;
	}

	@Override
	public boolean keyReleased(KeyInput input) {
		return ui.keyReleased(input);
	}

	@Override
	public boolean charTyped(CharInput input) {
		return input.isValidChar() && ui.charTyped(input.asString());
	}

	@Override
	public void close() {
		client.setScreen(parent);
	}

	@Override
	public void removed() {
		VanillaOptions.flush();
		ConfigManager.flush();
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
