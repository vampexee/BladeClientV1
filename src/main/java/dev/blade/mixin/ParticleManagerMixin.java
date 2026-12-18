package dev.blade.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.render.CustomParticles;
import dev.blade.modules.render.FpsOptimization;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
abstract class ParticleManagerMixin {
	@Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("HEAD"), cancellable = true)
	private void blade$filter(ParticleEffect effect, double x, double y, double z, double vx, double vy, double vz, CallbackInfoReturnable<Particle> cir) {
		if (ModuleManager.get(CustomParticles.class).isHidden(effect)) {
			cir.setReturnValue(null);
		}
	}

	@ModifyReturnValue(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("RETURN"))
	private Particle blade$restyle(Particle particle, ParticleEffect effect) {
		if (particle != null) {
			ModuleManager.get(CustomParticles.class).restyle(particle, effect);
		}
		return particle;
	}

	@Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
	private void blade$thin(Particle particle, CallbackInfo ci) {
		if (ModuleManager.get(FpsOptimization.class).dropParticle()) {
			ci.cancel();
		}
	}
}
