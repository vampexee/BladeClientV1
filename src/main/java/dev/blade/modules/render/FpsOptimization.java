package dev.blade.modules.render;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.NumberSetting;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.DisplayEntity;

public final class FpsOptimization extends Module {
	private final NumberSetting particles = add(new NumberSetting("Particle amount", 50, 0, 100, 5, "%").desc("Share of particles that are created"));
	private final BoolSetting limitUnfocused = add(new BoolSetting("Limit FPS in background", true).desc("Saves power while another window is active"));
	private final NumberSetting unfocusedFps = add(new NumberSetting("Background FPS", 30, 5, 120, 5).when(() -> limitUnfocused.on()));
	private final NumberSetting items;
	private final NumberSetting orbs;
	private final NumberSetting armorStands;
	private final NumberSetting frames;
	private final NumberSetting displays;

	public FpsOptimization() {
		super("FPS Optimization", "Skip drawing distant decorations and excess particles", Icons.ZAP, Category.RENDER);
		group("Entity draw distance");
		items = add(new NumberSetting("Dropped items", 32, 8, 128, 4, " m"));
		orbs = add(new NumberSetting("Experience orbs", 16, 8, 128, 4, " m"));
		armorStands = add(new NumberSetting("Armor stands", 32, 8, 128, 4, " m"));
		frames = add(new NumberSetting("Frames and paintings", 24, 8, 128, 4, " m"));
		displays = add(new NumberSetting("Display entities", 64, 8, 128, 4, " m"));
	}

	public boolean dropParticle() {
		return isEnabled() && particles.get() < 100 && ThreadLocalRandom.current().nextInt(100) >= particles.i();
	}

	public int limitFps(int original) {
		return isEnabled() && limitUnfocused.on() && !mc.isWindowFocused() ? Math.min(original, unfocusedFps.i()) : original;
	}

	public boolean shouldCull(Entity entity, double x, double y, double z) {
		if (!isEnabled()) {
			return false;
		}
		NumberSetting limit = switch (entity) {
			case ItemEntity e -> items;
			case ExperienceOrbEntity e -> orbs;
			case ArmorStandEntity e -> armorStands;
			case AbstractDecorationEntity e -> frames;
			case DisplayEntity e -> displays;
			default -> null;
		};
		return limit != null && entity.squaredDistanceTo(x, y, z) > limit.get() * limit.get();
	}
}
