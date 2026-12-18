package dev.blade.notify;

import dev.blade.gui.Icons;
import dev.blade.gui.Theme;
import dev.blade.modules.Module;
import dev.blade.modules.misc.NotificationSettings;
import dev.blade.utils.Colors;
import dev.blade.utils.Draw;
import dev.blade.utils.Fonts;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

/** Small toasts for module toggles, combat alerts and config feedback. */
public final class Notifications {
	public enum Type {
		INFO(Icons.INFO, 0),
		SUCCESS(Icons.CIRCLE_CHECK, 0xFF34D399),
		WARNING(Icons.TRIANGLE_ALERT, 0xFFFBBF24),
		ERROR(Icons.CIRCLE_X, 0xFFF87171);

		final String icon;
		private final int color;

		Type(String icon, int color) {
			this.icon = icon;
			this.color = color;
		}

		int color() {
			return color == 0 ? Theme.accent() : color;
		}
	}

	private static final class Toast {
		Type type;
		String title;
		String message;
		long start;
		float y = Float.NaN;
	}

	private static final float WIDTH = 150;
	private static final float HEIGHT = 30;
	private static final List<Toast> ACTIVE = new ArrayList<>();
	private static long lastFrame;

	private Notifications() {
	}

	public static void moduleToggled(Module module) {
		if (NotificationSettings.instance.moduleToggles.on()) {
			push(module.isEnabled() ? Type.SUCCESS : Type.ERROR, module.name, module.isEnabled() ? "Enabled" : "Disabled");
		}
	}

	public static void push(Type type, String title, String message) {
		NotificationSettings cfg = NotificationSettings.instance;
		if (!cfg.isEnabled()) {
			return;
		}
		long now = System.currentTimeMillis();
		// Repeating the same alert refreshes it instead of stacking copies.
		for (Toast toast : ACTIVE) {
			if (toast.title.equals(title)) {
				toast.type = type;
				toast.message = message;
				toast.start = Math.max(toast.start, now - 250);
				return;
			}
		}
		Toast toast = new Toast();
		toast.type = type;
		toast.title = title;
		toast.message = message;
		toast.start = now;
		ACTIVE.add(toast);
		while (ACTIVE.size() > cfg.maxVisible.i()) {
			ACTIVE.removeFirst();
		}
		if (cfg.sound.on()) {
			MinecraftClient.getInstance().getSoundManager().play(
				PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK.value(), type == Type.ERROR ? 0.8f : 1.4f, cfg.volume.f() / 100f * 0.4f));
		}
	}

	/** Draws in GUI-scaled coordinates. */
	public static void render(Draw d, float screenW, float screenH) {
		if (ACTIVE.isEmpty()) {
			return;
		}
		NotificationSettings cfg = NotificationSettings.instance;
		long now = System.currentTimeMillis();
		float dt = Math.min(0.1f, (now - lastFrame) / 1000f);
		lastFrame = now;
		long life = (long) (cfg.duration.get() * 1000);
		ACTIVE.removeIf(t -> now - t.start > life + 250);

		boolean right = cfg.position.get().endsWith("Right");
		boolean top = cfg.position.get().startsWith("Top");
		float k = cfg.scale.f();
		d.push();
		d.scale(k);
		float sw = screenW / k;
		float sh = screenH / k;
		float y = top ? 8 : sh - 8 - HEIGHT;
		for (int i = ACTIVE.size() - 1; i >= 0; i--) {
			Toast t = ACTIVE.get(i);
			float age = now - t.start;
			float in = Theme.animationsOn() ? Math.min(1, age / 220f) : 1;
			float out = Math.clamp((life + 250 - age) / 250f, 0f, 1f);
			float vis = 1 - (float) Math.pow(1 - Math.min(in, out), 3);
			t.y = Float.isNaN(t.y) || !Theme.animationsOn() ? y : t.y + (y - t.y) * Math.min(1, dt * 14);
			float x = right ? sw - 8 - WIDTH + (1 - vis) * 40 : 8 - (1 - vis) * 40;
			float oldAlpha = d.alpha;
			d.alpha *= vis;
			int c = t.type.color();
			d.shadow(x, t.y, WIDTH, HEIGHT, 6, 8, 0x50000000);
			d.round(x, t.y, WIDTH, HEIGHT, 6, Colors.withAlpha(Theme.background(), 0.94f));
			d.border(x, t.y, WIDTH, HEIGHT, 6, 0.75f, Theme.line());
			d.round(x + 6, t.y + 6, 18, 18, 5, Colors.withAlpha(c, 0.16f));
			d.icon(t.type.icon, x + 15, t.y + 15, 10, c);
			d.text(Fonts.BOLD, d.trim(Fonts.BOLD, t.title, 8, WIDTH - 38), x + 30, t.y + 10.5f, 8, Theme.text());
			d.text(Fonts.UI, d.trim(Fonts.UI, t.message, 7, WIDTH - 38), x + 30, t.y + 20f, 7, Theme.subText());
			float left = 1 - age / life;
			if (left > 0.01f) {
				d.round(x + 6, t.y + HEIGHT - 2, (WIDTH - 12) * left, 1, 0.5f, Colors.withAlpha(c, 0.8f));
			}
			d.alpha = oldAlpha;
			y += top ? HEIGHT + 5 : -(HEIGHT + 5);
		}
		d.pop();
	}
}
