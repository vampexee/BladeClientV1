package dev.blade.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.blade.modules.render.WeatherCustomizer;
import net.minecraft.world.World;
import net.minecraft.world.attribute.WeatherAttributes;
import net.minecraft.world.attribute.WorldEnvironmentAttributeAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WorldEnvironmentAttributeAccess.class)
abstract class WorldEnvironmentMixin {
	@WrapOperation(
		method = "addModifiersFromWorld",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/attribute/WeatherAttributes$WeatherAccess;ofWorld(Lnet/minecraft/world/World;)Lnet/minecraft/world/attribute/WeatherAttributes$WeatherAccess;"
		)
	)
	private static WeatherAttributes.WeatherAccess blade$weatherSky(World world, Operation<WeatherAttributes.WeatherAccess> original) {
		WeatherAttributes.WeatherAccess access = original.call(world);
		return world.isClient() ? new WeatherCustomizer.SkyAccess(access) : access;
	}
}
