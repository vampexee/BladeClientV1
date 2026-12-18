package dev.blade.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.render.WeatherCustomizer;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.WeatherRendering;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Only rendering is overridden. World.getRainGradient itself is left alone because gameplay (riptide) depends on it.
@Mixin(WeatherRendering.class)
abstract class WeatherRenderingMixin {
	@ModifyExpressionValue(method = "buildPrecipitationPieces", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getRainGradient(F)F"))
	private float blade$rainVisual(float original) {
		return ModuleManager.get(WeatherCustomizer.class).rain(original);
	}

	@ModifyExpressionValue(method = "addParticlesAndSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/world/ClientWorld;getRainGradient(F)F"))
	private float blade$rainSplashes(float original) {
		return ModuleManager.get(WeatherCustomizer.class).rain(original);
	}

	@Inject(method = "addParticlesAndSound", at = @At("HEAD"), cancellable = true)
	private void blade$hideSplashes(ClientWorld world, Camera camera, int ticks, ParticlesMode mode, int radius, CallbackInfo ci) {
		if (ModuleManager.get(WeatherCustomizer.class).hideSplashes()) {
			ci.cancel();
		}
	}

	@ModifyReturnValue(method = "getPrecipitationAt", at = @At("RETURN"))
	private Biome.Precipitation blade$precipitation(Biome.Precipitation original) {
		return ModuleManager.get(WeatherCustomizer.class).precipitation(original);
	}
}
