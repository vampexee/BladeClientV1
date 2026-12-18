package dev.blade.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.combat.AttackIndicatorHud;
import dev.blade.modules.visuals.CustomCrosshair;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.option.AttackIndicator;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(InGameHud.class)
abstract class InGameHudMixin {
	@WrapWithCondition(
		method = "renderCrosshair",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/util/Identifier;IIII)V",
			ordinal = 0
		)
	)
	private boolean blade$crosshair(DrawContext context, RenderPipeline pipeline, Identifier sprite, int x, int y, int w, int h) {
		CustomCrosshair crosshair = ModuleManager.get(CustomCrosshair.class);
		if (!crosshair.isEnabled()) {
			return true;
		}
		crosshair.render(context);
		return false;
	}

	@ModifyExpressionValue(
		method = {"renderCrosshair", "renderHotbar"},
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;", ordinal = 0)
	)
	private Object blade$attackIndicator(Object original) {
		return original instanceof AttackIndicator && ModuleManager.get(AttackIndicatorHud.class).isEnabled() ? AttackIndicator.OFF : original;
	}
}
