package dev.blade.modules.render;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.settings.ActionSetting;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.notify.Notifications;
import dev.blade.utils.VanillaOptions;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.particle.ParticlesMode;

/** The game's own quality options that matter most for frame rate, in one place. */
public final class VisualPerformance extends Module {
	private final NumberSetting viewDistance;
	private final NumberSetting entityDistance;
	private final ModeSetting clouds;
	private final ModeSetting particles;
	private final BoolSetting shadows;
	private final BoolSetting vignette;
	private final BoolSetting ao;
	private final NumberSetting biomeBlend;

	public VisualPerformance() {
		super("Visual Performance", "Quick access to the video settings that cost the most FPS", Icons.CPU, Category.RENDER);
		settingsOnly();
		group("Presets");
		add(new ActionSetting("Maximum FPS", "Apply", false, () -> preset("Maximum FPS", 8, 50, 0, 2, false, 0)));
		add(new ActionSetting("Balanced", "Apply", false, () -> preset("Balanced", 12, 100, 1, 1, true, 2)));
		add(new ActionSetting("Quality", "Apply", false, () -> preset("Quality", 16, 100, 2, 0, true, 5)));
		group("Video settings");
		viewDistance = add(VanillaOptions.integer(new NumberSetting("Render distance", 12, 2, 32, 1, " chunks"), GameOptions::getViewDistance));
		entityDistance = add(VanillaOptions.percent(new NumberSetting("Entity distance", 100, 50, 500, 25, "%"), GameOptions::getEntityDistanceScaling));
		clouds = add(VanillaOptions.mode(new ModeSetting("Clouds", "Fancy", "Off", "Fast", "Fancy"), CloudRenderMode.class, GameOptions::getCloudRenderMode));
		particles = add(VanillaOptions.mode(new ModeSetting("Particles", "All", "All", "Decreased", "Minimal"), ParticlesMode.class, GameOptions::getParticles));
		biomeBlend = add(VanillaOptions.integer(new NumberSetting("Biome blend", 2, 0, 7, 1), GameOptions::getBiomeBlendRadius));
		shadows = add(VanillaOptions.bool(new BoolSetting("Entity shadows", true), GameOptions::getEntityShadows));
		ao = add(VanillaOptions.bool(new BoolSetting("Smooth lighting", true), GameOptions::getAo));
		vignette = add(VanillaOptions.bool(new BoolSetting("Vignette", true), GameOptions::getVignette));
		add(VanillaOptions.bool(new BoolSetting("VSync", true), GameOptions::getEnableVsync));
	}

	private void preset(String name, int distance, int entities, int cloud, int particle, boolean fancy, int blend) {
		viewDistance.set((double) distance);
		entityDistance.set((double) entities);
		clouds.set(clouds.options.get(cloud));
		particles.set(particles.options.get(particle));
		shadows.set(fancy);
		ao.set(fancy);
		vignette.set(fancy);
		biomeBlend.set((double) blend);
		Notifications.push(Notifications.Type.SUCCESS, name, "Video settings applied");
	}
}
