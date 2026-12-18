package dev.blade.mixin;

import dev.blade.tracker.CombatTracker;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
abstract class ClientPlayNetworkHandlerMixin {
	@Shadow
	private ClientWorld world;

	// TAIL is only reached on the client thread; the network thread leaves early through an exception.
	@Inject(method = "onEntityDamage", at = @At("TAIL"))
	private void blade$onDamage(EntityDamageS2CPacket packet, CallbackInfo ci) {
		CombatTracker.onDamage(packet.entityId(), packet.sourceCauseId());
	}

	@Inject(method = "onEntityStatus", at = @At("TAIL"))
	private void blade$onStatus(EntityStatusS2CPacket packet, CallbackInfo ci) {
		if (packet.getStatus() == EntityStatuses.USE_TOTEM_OF_UNDYING) {
			Entity entity = packet.getEntity(world);
			if (entity != null) {
				CombatTracker.onTotem(entity);
			}
		}
	}
}
