package dev.blade.hud.elements;

import dev.blade.gui.Icons;
import dev.blade.hud.TextHud;
import dev.blade.modules.Category;
import java.util.List;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

public final class BiomeDisplay extends TextHud {
	public BiomeDisplay() {
		super("Biome Display", "The biome you are standing in", Icons.TREES, AnchorX.LEFT, AnchorY.TOP, 6, 101, Category.HUD);
		textAppearance();
	}

	@Override
	protected void rows(List<Row> out, boolean preview) {
		String name = "Plains";
		if (mc.world != null && mc.player != null) {
			name = mc.world.getBiome(mc.player.getBlockPos()).getKey()
				.map(key -> Text.translatable(Util.createTranslationKey("biome", key.getValue())).getString()).orElse("Unknown");
		}
		out.add(new Row("Biome", name));
	}
}
