package dev.blade.modules.render;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ColorSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.modules.settings.NumberSetting;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.SimpleParticleType;

public final class CustomParticles extends Module {
	private final ModeSetting style;
	private final NumberSetting amount;
	private final NumberSetting size;
	private final BoolSetting recolor;
	private final ColorSetting color;
	private final BoolSetting hideExplosions;
	private final BoolSetting hideTotem;
	private final BoolSetting hideEffects;
	private final BoolSetting hideSmoke;
	private boolean spawning;

	public CustomParticles() {
		super("Custom Particles", "Extra hit particles, size, color and filters", Icons.SPARKLES, Category.RENDER);
		group("Hit particles");
		style = add(new ModeSetting("Extra particle", "Enchanted hit", "Critical", "Enchanted hit", "Heart", "Flame", "Soul flame", "End rod", "Snowflake", "None"));
		amount = add(new NumberSetting("Amount per hit", 8, 1, 40, 1).when(() -> !style.is("None")));
		size = add(new NumberSetting("Size", 100, 25, 300, 5, "%"));
		recolor = add(new BoolSetting("Custom color", false).desc("Tints critical and extra hit particles"));
		color = add(new ColorSetting("Particle color", 0xFF9D6BFF).when(() -> recolor.on()));
		group("Hide particles");
		hideExplosions = add(new BoolSetting("Explosions", false));
		hideTotem = add(new BoolSetting("Totem", false));
		hideEffects = add(new BoolSetting("Potion effects", false));
		hideSmoke = add(new BoolSetting("Smoke", false));
	}

	private SimpleParticleType effect() {
		return switch (style.get()) {
			case "Critical" -> ParticleTypes.CRIT;
			case "Enchanted hit" -> ParticleTypes.ENCHANTED_HIT;
			case "Heart" -> ParticleTypes.HEART;
			case "Flame" -> ParticleTypes.FLAME;
			case "Soul flame" -> ParticleTypes.SOUL_FIRE_FLAME;
			case "End rod" -> ParticleTypes.END_ROD;
			case "Snowflake" -> ParticleTypes.SNOWFLAKE;
			default -> null;
		};
	}

	public void onAttack(Entity entity) {
		SimpleParticleType effect = effect();
		if (!isEnabled() || effect == null) {
			return;
		}
		ThreadLocalRandom random = ThreadLocalRandom.current();
		boolean slow = effect != ParticleTypes.CRIT && effect != ParticleTypes.ENCHANTED_HIT;
		double speed = slow ? 0.12 : 0.6;
		spawning = true;
		for (int i = 0; i < amount.i(); i++) {
			mc.particleManager.addParticle(effect, entity.getX() + random.nextGaussian() * entity.getWidth() * 0.35, entity.getBodyY(random.nextDouble(0.3, 0.9)),
				entity.getZ() + random.nextGaussian() * entity.getWidth() * 0.35, random.nextGaussian() * speed, random.nextGaussian() * speed, random.nextGaussian() * speed);
		}
		spawning = false;
	}

	public void restyle(Particle particle, ParticleEffect effect) {
		ParticleType<?> type = effect.getType();
		if (!isEnabled() || !spawning && type != ParticleTypes.CRIT && type != ParticleTypes.ENCHANTED_HIT && type != ParticleTypes.DAMAGE_INDICATOR) {
			return;
		}
		if (size.get() != 100) {
			particle.scale(size.f() / 100f);
		}
		if (recolor.on() && particle instanceof BillboardParticle billboard) {
			int c = color.get();
			billboard.setColor((c >> 16 & 0xFF) / 255f, (c >> 8 & 0xFF) / 255f, (c & 0xFF) / 255f);
		}
	}

	public boolean isHidden(ParticleEffect effect) {
		if (!isEnabled() || spawning) {
			return false;
		}
		ParticleType<?> type = effect.getType();
		return hideExplosions.on() && (type == ParticleTypes.EXPLOSION || type == ParticleTypes.EXPLOSION_EMITTER || type == ParticleTypes.POOF)
			|| hideTotem.on() && type == ParticleTypes.TOTEM_OF_UNDYING
			|| hideEffects.on() && (type == ParticleTypes.ENTITY_EFFECT || type == ParticleTypes.EFFECT || type == ParticleTypes.INSTANT_EFFECT)
			|| hideSmoke.on() && (type == ParticleTypes.SMOKE || type == ParticleTypes.LARGE_SMOKE || type == ParticleTypes.CAMPFIRE_COSY_SMOKE || type == ParticleTypes.CAMPFIRE_SIGNAL_SMOKE);
	}
}
