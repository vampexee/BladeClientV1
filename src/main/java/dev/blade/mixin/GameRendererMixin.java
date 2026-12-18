package dev.blade.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.render.ViewBobbing;
import dev.blade.tracker.FrameTracker;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
	@Unique
	private boolean blade$renderingHand;

	// Not counted in the HUD: mods such as Exordium redraw the HUD less often than the game.
	@Inject(method = "render", at = @At("HEAD"))
	private void blade$countFrame(RenderTickCounter ticks, boolean tick, CallbackInfo ci) {
		FrameTracker.onFrame();
	}

	@Inject(method = "renderHand", at = @At("HEAD"))
	private void blade$beginHand(float tickProgress, boolean sleeping, Matrix4f matrix, CallbackInfo ci) {
		blade$renderingHand = true;
	}

	@Inject(method = "renderHand", at = @At("RETURN"))
	private void blade$endHand(float tickProgress, boolean sleeping, Matrix4f matrix, CallbackInfo ci) {
		blade$renderingHand = false;
	}

	@ModifyExpressionValue(method = "bobView", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerLikeState;lerpMovement(F)F"))
	private float blade$bobStrength(float original) {
		ViewBobbing bobbing = ModuleManager.get(ViewBobbing.class);
		return bobbing.isEnabled() ? original * (blade$renderingHand ? bobbing.hand : bobbing.world).f() / 100f : original;
	}
}
