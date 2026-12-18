package dev.blade.mixin;

import dev.blade.tracker.InputTracker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
abstract class MouseMixin {
	@Shadow
	@Final
	private MinecraftClient client;

	@Inject(method = "onMouseButton", at = @At("HEAD"))
	private void blade$countClicks(long window, MouseInput input, int action, CallbackInfo ci) {
		if (action == GLFW.GLFW_PRESS && client.currentScreen == null && window == client.getWindow().getHandle()) {
			InputTracker.onMousePress(input.button());
		}
	}
}
