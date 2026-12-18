package dev.blade.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.render.FpsOptimization;
import net.minecraft.client.option.InactivityFpsLimiter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(InactivityFpsLimiter.class)
abstract class InactivityFpsLimiterMixin {
	@ModifyReturnValue(method = "update", at = @At("RETURN"))
	private int blade$limitUnfocused(int original) {
		return ModuleManager.get(FpsOptimization.class).limitFps(original);
	}
}
