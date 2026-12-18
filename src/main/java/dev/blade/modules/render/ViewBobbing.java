package dev.blade.modules.render;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.utils.VanillaOptions;
import net.minecraft.client.option.GameOptions;

public final class ViewBobbing extends Module {
	public final NumberSetting world = add(new NumberSetting("Camera bobbing", 0, 0, 150, 5, "%").desc("Movement of the world while walking"));
	public final NumberSetting hand = add(new NumberSetting("Hand bobbing", 100, 0, 150, 5, "%").desc("Movement of your held item while walking"));

	public ViewBobbing() {
		super("View Bobbing", "Separate camera and hand bobbing strength", Icons.VIBRATE, Category.RENDER);
		group("Game options");
		add(VanillaOptions.bool(new BoolSetting("View bobbing", true), GameOptions::getBobView)).desc("The game's master switch; must be on for any bobbing");
		add(VanillaOptions.percent(new NumberSetting("Damage tilt", 100, 0, 100, 1, "%"), GameOptions::getDamageTiltStrength)).desc("Camera shake when you are hurt");
	}
}
