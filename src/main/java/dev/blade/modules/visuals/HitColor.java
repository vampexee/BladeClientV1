package dev.blade.modules.visuals;

import dev.blade.gui.Icons;
import dev.blade.mixin.OverlayTextureAccessor;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.settings.ColorSetting;
import dev.blade.modules.settings.NumberSetting;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;

public final class HitColor extends Module {
	/** The hurt half of the vanilla overlay texture. */
	private static final int VANILLA = 0xB2FF0000;

	private final ColorSetting color = add(new ColorSetting("Color", 0xFF9D6BFF).onChange(v -> apply()));
	private final NumberSetting strength = add(new NumberSetting("Strength", 50, 5, 100, 1, "%").onChange(v -> apply()));

	public HitColor() {
		super("Hit Color", "Tint of entities taking damage", Icons.DROPLET, Category.VISUALS);
	}

	@Override
	protected void onEnable() {
		apply();
	}

	@Override
	protected void onDisable() {
		apply();
	}

	private void apply() {
		if (mc.gameRenderer == null) {
			return;
		}
		// The shader keeps the overlay's alpha share of the original colour, so alpha is inverted strength.
		int argb = isEnabled() ? (color.get() & 0xFFFFFF) | Math.round(255 * (1 - strength.f() / 100f)) << 24 : VANILLA;
		NativeImageBackedTexture texture = ((OverlayTextureAccessor) mc.gameRenderer.getOverlayTexture()).blade$texture();
		NativeImage image = texture.getImage();
		if (image == null) {
			return;
		}
		for (int y = 0; y < 8; y++) {
			for (int x = 0; x < 16; x++) {
				image.setColorArgb(x, y, argb);
			}
		}
		texture.upload();
	}
}
