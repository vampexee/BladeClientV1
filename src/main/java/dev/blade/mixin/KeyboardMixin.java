package dev.blade.mixin;

import dev.blade.client.BladeClient;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
abstract class KeyboardMixin {
	@Shadow
	@Final
	private MinecraftClient client;

	@Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
	private void blade$onKey(long window, int action, KeyInput input, CallbackInfo ci) {
		if (action == GLFW.GLFW_PRESS && window == client.getWindow().getHandle() && BladeClient.onKeyPress(input.key(), input.modifiers())) {
			ci.cancel();
		}
	}
}
