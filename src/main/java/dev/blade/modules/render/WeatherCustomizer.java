package dev.blade.modules.render;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.utils.VanillaOptions;
import net.minecraft.client.option.GameOptions;
import net.minecraft.world.attribute.WeatherAttributes;
import net.minecraft.world.biome.Biome;

/** Purely visual weather. The real weather, and everything that depends on it, is untouched. */
public final class WeatherCustomizer extends Module {
	private final ModeSetting mode = add(new ModeSetting("Weather", "Clear", "Server weather", "Clear", "Rain", "Thunder", "Snow"));
	private final NumberSetting strength = add(new NumberSetting("Strength", 100, 10, 100, 5, "%").when(() -> !mode.is("Clear") && !mode.is("Server weather")));
	private final BoolSetting splashes = add(new BoolSetting("Splashes and sound", true).desc("Rain particles and sound on the ground"));

	public WeatherCustomizer() {
		super("Weather Customization", "Choose the weather you see", Icons.CLOUD_RAIN, Category.RENDER);
		add(VanillaOptions.integer(new NumberSetting("Weather radius", 10, 3, 10, 1, " blocks"), GameOptions::getWeatherRadius)).desc("The game's rain and snow draw distance");
	}

	public float rain(float original) {
		if (!isEnabled() || mode.is("Server weather")) {
			return original;
		}
		return mode.is("Clear") ? 0 : strength.f() / 100f;
	}

	private float thunder(float original) {
		if (!isEnabled() || mode.is("Server weather")) {
			return original;
		}
		return mode.is("Thunder") ? strength.f() / 100f : 0;
	}

	public boolean hideSplashes() {
		return isEnabled() && !splashes.on();
	}

	public Biome.Precipitation precipitation(Biome.Precipitation original) {
		if (!isEnabled() || original == Biome.Precipitation.NONE && !mode.is("Snow")) {
			return original;
		}
		return mode.is("Snow") ? Biome.Precipitation.SNOW : original;
	}

	/** Sky, fog and cloud colours. Wraps the world's own access so toggling takes effect at once. */
	public record SkyAccess(WeatherAttributes.WeatherAccess original) implements WeatherAttributes.WeatherAccess {
		@Override
		public float getRainGradient() {
			return ModuleManager.get(WeatherCustomizer.class).rain(original.getRainGradient());
		}

		@Override
		public float getThunderGradient() {
			return ModuleManager.get(WeatherCustomizer.class).thunder(original.getThunderGradient());
		}
	}
}
