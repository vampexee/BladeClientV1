package dev.blade.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.render.WeatherCustomizer;
import net.minecraft.client.render.SkyRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SkyRendering.class)
abstract class SkyRenderingMixin {
	@ModifyExpressionValue(method = "updateRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/world/ClientWorld;getRainGradient(F)F"))
	private float blade$rainSky(float original) {
		return ModuleManager.get(WeatherCustomizer.class).rain(original);
	}
}
