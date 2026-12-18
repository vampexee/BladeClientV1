package dev.blade.modules.movement;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.KeySetting;
import dev.blade.utils.KeyCombo;
import dev.blade.utils.VanillaOptions;
import java.util.function.Function;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;

/** Edits the game's own movement controls; nothing is stored by BLADE. */
public final class KeybindCustomization extends Module {
	public KeybindCustomization() {
		super("Keybind Customization", "Rebind movement keys without leaving the client", Icons.KEYBOARD, Category.MOVEMENT);
		settingsOnly();
		group("Movement keys");
		bind("Walk forward", GLFW.GLFW_KEY_W, o -> o.forwardKey);
		bind("Walk backward", GLFW.GLFW_KEY_S, o -> o.backKey);
		bind("Strafe left", GLFW.GLFW_KEY_A, o -> o.leftKey);
		bind("Strafe right", GLFW.GLFW_KEY_D, o -> o.rightKey);
		bind("Jump", GLFW.GLFW_KEY_SPACE, o -> o.jumpKey);
		bind("Sneak", GLFW.GLFW_KEY_LEFT_SHIFT, o -> o.sneakKey);
		bind("Sprint", GLFW.GLFW_KEY_LEFT_CONTROL, o -> o.sprintKey);
		group("Behaviour");
		add(VanillaOptions.bool(new BoolSetting("Toggle sprint", false), GameOptions::getSprintToggled)).desc("Press once to keep sprinting");
		add(VanillaOptions.bool(new BoolSetting("Toggle sneak", false), GameOptions::getSneakToggled)).desc("Press once to keep sneaking");
		add(VanillaOptions.bool(new BoolSetting("Auto-jump", false), GameOptions::getAutoJump));
	}

	private void bind(String name, int defaultKey, Function<GameOptions, KeyBinding> binding) {
		KeySetting setting = new KeySetting(name, KeyCombo.of(defaultKey), true);
		setting.link(() -> KeyCombo.of(net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.getBoundKeyOf(binding.apply(mc.options))), combo -> {
			binding.apply(mc.options).setBoundKey(combo.toInputKey());
			KeyBinding.updateKeysByCode();
			VanillaOptions.markDirty();
		});
		add(setting);
	}
}
