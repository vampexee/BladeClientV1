package dev.blade.mixin;

import dev.blade.modules.ModuleManager;
import dev.blade.modules.visuals.EntityHighlight;
import dev.blade.modules.visuals.PlayerNametags;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
abstract class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {
	@Inject(method = "updateRenderState", at = @At("TAIL"))
	private void blade$updateState(T entity, S state, float tickProgress, CallbackInfo ci) {
		EntityHighlight highlight = ModuleManager.get(EntityHighlight.class);
		// A server-sent glow keeps its own colour.
		if (highlight.isEnabled() && state.outlineColor == 0) {
			state.outlineColor = highlight.colorFor(entity);
		}
		if (state.displayName != null && entity instanceof PlayerEntity player) {
			PlayerNametags nametags = ModuleManager.get(PlayerNametags.class);
			if (nametags.isEnabled()) {
				state.displayName = nametags.decorate(player, state.displayName);
			}
		}
	}
}
