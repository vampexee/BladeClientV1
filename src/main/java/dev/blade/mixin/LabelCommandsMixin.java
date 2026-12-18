package dev.blade.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.visuals.PlayerNametags;
import net.minecraft.client.render.command.LabelCommandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LabelCommandRenderer.Commands.class)
abstract class LabelCommandsMixin {
	@ModifyExpressionValue(method = "add", at = {
		@At(value = "CONSTANT", args = "floatValue=0.025"),
		@At(value = "CONSTANT", args = "floatValue=-0.025")
	})
	private float blade$labelScale(float original) {
		PlayerNametags nametags = ModuleManager.get(PlayerNametags.class);
		return nametags.isEnabled() ? original * nametags.scale.f() : original;
	}

	@ModifyExpressionValue(method = "add", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/option/GameOptions;getTextBackgroundOpacity(F)F"))
	private float blade$labelBackground(float original) {
		PlayerNametags nametags = ModuleManager.get(PlayerNametags.class);
		return nametags.isEnabled() ? nametags.background.f() / 100f : original;
	}
}
