package dev.blade.utils;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.util.Identifier;

/**
 * The game samples glyph atlases with nearest filtering, so a TTF only looks sharp when one font texel covers exactly
 * one screen pixel. Each face is therefore shipped in many pixel sizes and the closest one is picked per draw.
 */
public enum Fonts {
	UI("ui"),
	BOLD("bold"),
	ICONS("icons"),
	MINECRAFT(null);

	/** Pixel sizes with a font definition in assets/blade/font. Nested so the enum constructor may read it. */
	private static final class Sizes {
		static final int[] VALUES = {8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 24, 26, 28, 30, 32, 36, 40, 44, 48, 56, 64};
	}

	private static final int CACHE_LIMIT = 2048;

	private final Style[] styles;

	Fonts(String face) {
		if (face == null) {
			styles = new Style[] {Style.EMPTY};
		} else {
			int[] sizes = Sizes.VALUES;
			styles = new Style[sizes.length];
			for (int i = 0; i < sizes.length; i++) {
				styles[i] = Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("blade", face + "_" + sizes[i])));
			}
		}
	}

	private record Key(Fonts font, int sizeIndex, String text) {
	}

	record Line(OrderedText text, int width) {
	}

	private static final Map<Key, Line> CACHE = new LinkedHashMap<>(256, 0.75f, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Key, Line> eldest) {
			return size() > CACHE_LIMIT;
		}
	};

	static int sizeIndex(float pixels) {
		int best = 0;
		for (int i = 1; i < Sizes.VALUES.length; i++) {
			if (Math.abs(Sizes.VALUES[i] - pixels) < Math.abs(Sizes.VALUES[best] - pixels)) {
				best = i;
			}
		}
		return best;
	}

	static int pixelSize(int index) {
		return Sizes.VALUES[index];
	}

	Line line(int sizeIndex, String text) {
		return CACHE.computeIfAbsent(new Key(this, sizeIndex, text), key -> {
			OrderedText ordered = OrderedText.styledForwardsVisitedString(text, styles[sizeIndex]);
			return new Line(ordered, MinecraftClient.getInstance().textRenderer.getWidth(ordered));
		});
	}
}
