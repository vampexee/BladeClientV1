package dev.blade.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.render.TimeDisplay;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(World.class)
abstract class WorldMixin {
	@ModifyReturnValue(method = "getTimeOfDay", at = @At("RETURN"))
	private long blade$skyTime(long original) {
		return (Object) this instanceof ClientWorld ? ModuleManager.get(TimeDisplay.class).skyTime(original) : original;
	}
}
