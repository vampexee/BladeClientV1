package dev.blade.modules.combat;

import dev.blade.gui.Icons;
import dev.blade.hud.HudModule;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.utils.Colors;
import dev.blade.utils.Draw;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.text.Text;

public final class PotionStatus extends HudModule {
	public final BoolSetting hideVanilla = add(new BoolSetting("Hide vanilla icons", true).desc("Removes the default icons in the top-right corner"));
	private final ModeSetting sort = add(new ModeSetting("Sort by", "Time left", "Time left", "Name"));
	private final BoolSetting names = add(new BoolSetting("Show names", true));
	private final BoolSetting numerals = add(new BoolSetting("Roman numerals", true).when(() -> names.on()));
	private final BoolSetting warn = add(new BoolSetting("Blink when ending", true).desc("During the last ten seconds"));
	private final BoolSetting ambient = add(new BoolSetting("Include beacon effects", true));
	private List<StatusEffectInstance> effects = List.of();

	public PotionStatus() {
		super("Potion Status", "Active effects with level and time left", Icons.FLASK_CONICAL, AnchorX.RIGHT, AnchorY.TOP, 6, 6, Category.COMBAT, Category.VISUALS, Category.HUD);
		appearance(true);
		enabledByDefault();
	}

	private List<StatusEffectInstance> collect(boolean preview) {
		List<StatusEffectInstance> list = new ArrayList<>();
		if (mc.player != null) {
			for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
				if (effect.shouldShowIcon() && (ambient.on() || !effect.isAmbient())) {
					list.add(effect);
				}
			}
		}
		if (list.isEmpty() && preview) {
			list.add(new StatusEffectInstance(StatusEffects.STRENGTH, 1800, 1));
			list.add(new StatusEffectInstance(StatusEffects.SPEED, 1800, 1));
			list.add(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 9600));
		}
		list.sort(sort.is("Name") ? Comparator.comparing(PotionStatus::name)
			: Comparator.comparingInt((StatusEffectInstance e) -> e.isInfinite() ? Integer.MAX_VALUE : e.getDuration()).reversed());
		return list;
	}

	private static String name(StatusEffectInstance effect) {
		return Text.translatable(effect.getTranslationKey()).getString();
	}

	private String title(StatusEffectInstance effect) {
		int level = effect.getAmplifier() + 1;
		if (level <= 1) {
			return name(effect);
		}
		String[] roman = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
		return name(effect) + " " + (numerals.on() && level < roman.length ? roman[level] : level);
	}

	private static String time(StatusEffectInstance effect) {
		if (effect.isInfinite()) {
			return "∞";
		}
		int s = effect.getDuration() / 20;
		return s >= 3600 ? String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60) : String.format("%d:%02d", s / 60, s % 60);
	}

	@Override
	protected boolean hasContent() {
		return mc.player != null && !collect(false).isEmpty();
	}

	private float rowHeight() {
		return names.on() ? Math.max(15, textSize.f() * 2.1f) : Math.max(13, textSize.f() * 1.4f);
	}

	@Override
	protected void layout(Draw d, boolean preview) {
		effects = collect(preview);
		w = 0;
		for (StatusEffectInstance effect : effects) {
			w = Math.max(w, d.width(font(), time(effect), textSize.f()));
			if (names.on()) {
				w = Math.max(w, d.width(boldFont(), title(effect), textSize.f()));
			}
		}
		w += 18;
		h = effects.size() * (rowHeight() + 2) - 2;
	}

	@Override
	protected void paint(Draw d, boolean preview) {
		boolean mirrored = anchorX() == AnchorX.RIGHT;
		float contentW = w - paddingX() * 2;
		float size = textSize.f();
		float y = 0;
		for (StatusEffectInstance effect : effects) {
			float mid = y + rowHeight() / 2;
			float blink = warn.on() && !effect.isInfinite() && effect.getDuration() < 200
				? 0.55f + 0.45f * (float) Math.cos(System.currentTimeMillis() % 1000 / 1000.0 * Math.PI * 2) : 1;
			float iconX = mirrored ? contentW - 14 : 0;
			d.push();
			d.translate(iconX, mid - 7);
			d.scale(14 / 18f);
			d.ctx.drawGuiTexture(RenderPipelines.GUI_TEXTURED, InGameHud.getEffectTexture(effect.getEffectType()), 0, 0, 18, 18, Colors.withAlpha(0xFFFFFF, d.alpha * blink));
			d.pop();
			String title = names.on() ? title(effect) : time(effect);
			float tx = mirrored ? contentW - 18 - d.width(names.on() ? boldFont() : font(), title, size) : 18;
			if (names.on()) {
				text(d, boldFont(), title, tx, mid - size * 0.52f, size, textColor());
				String time = time(effect);
				float timeX = mirrored ? contentW - 18 - d.width(font(), time, size * 0.9f) : 18;
				text(d, font(), time, timeX, mid + size * 0.55f, size * 0.9f, Colors.mulAlpha(accentColor(), blink));
			} else {
				text(d, font(), title, tx, mid, size, Colors.mulAlpha(textColor(), blink));
			}
			y += rowHeight() + 2;
		}
	}
}
