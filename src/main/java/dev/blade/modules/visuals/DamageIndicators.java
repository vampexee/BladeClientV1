package dev.blade.modules.visuals;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ColorSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.utils.Colors;
import dev.blade.utils.Draw;
import dev.blade.utils.Fonts;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

/** Floating numbers from health changes the server sends; hidden behind walls like any other entity detail. */
public final class DamageIndicators extends Module {
	private record Popup(Vec3d pos, String text, boolean heal, long start) {
	}

	private final NumberSetting range = add(new NumberSetting("Range", 24, 4, 48, 1, " blocks"));
	private final NumberSetting duration = add(new NumberSetting("Duration", 1, 0.4, 3, 0.1, " s"));
	private final NumberSetting size = add(new NumberSetting("Size", 10, 6, 20, 0.5));
	private final BoolSetting healing = add(new BoolSetting("Show healing", true));
	private final ColorSetting damageColor = add(new ColorSetting("Damage color", 0xFFFF5C7A));
	private final ColorSetting healColor = add(new ColorSetting("Healing color", 0xFF34D399).when(() -> healing.on()));
	private Map<Integer, Float> health = new HashMap<>();
	private Map<Integer, Float> nextHealth = new HashMap<>();
	private final List<Popup> popups = new ArrayList<>();

	public DamageIndicators() {
		super("Damage Indicators", "Floating damage and healing numbers", Icons.TRENDING_UP, Category.VISUALS);
	}

	@Override
	protected void onDisable() {
		health.clear();
		popups.clear();
	}

	@Override
	public void tick() {
		nextHealth.clear();
		double max = range.get() * range.get();
		for (Entity entity : mc.world.getEntities()) {
			if (!(entity instanceof LivingEntity living) || entity == mc.player || entity.squaredDistanceTo(mc.player) > max) {
				continue;
			}
			float now = living.getHealth() + living.getAbsorptionAmount();
			nextHealth.put(entity.getId(), now);
			Float before = health.get(entity.getId());
			if (before == null || Math.abs(before - now) < 0.05f) {
				continue;
			}
			boolean heal = now > before;
			if (heal && !healing.on() || entity.isInvisibleTo(mc.player) || !mc.player.canSee(entity)) {
				continue;
			}
			double spread = living.getWidth() * 0.6;
			Vec3d pos = entity.getEntityPos().add((Math.random() - 0.5) * spread, living.getHeight() * 0.85, (Math.random() - 0.5) * spread);
			popups.add(new Popup(pos, String.format(Locale.ROOT, heal ? "+%.1f" : "-%.1f", Math.abs(before - now)), heal, System.currentTimeMillis()));
		}
		// Swapping the maps drops entities that left without extra bookkeeping.
		Map<Integer, Float> swap = health;
		health = nextHealth;
		nextHealth = swap;
	}

	public void render(Draw d, float w, float h, float tickProgress) {
		long now = System.currentTimeMillis();
		long life = (long) (duration.get() * 1000);
		popups.removeIf(p -> now - p.start > life);
		Vec3d camera = mc.gameRenderer.getCamera().getCameraPos();
		for (Popup p : popups) {
			float t = (now - p.start) / (float) life;
			Vec3d world = p.pos.add(0, (1 - Math.pow(1 - t, 3)) * 0.7, 0);
			Vec3d ndc = mc.gameRenderer.project(world);
			if (ndc.z <= -1 || ndc.z >= 1) {
				continue;
			}
			float x = (float) (ndc.x + 1) / 2 * w;
			float y = (float) (1 - ndc.y) / 2 * h;
			float perspective = (float) Math.clamp(7 / Math.max(1, world.distanceTo(camera)), 0.55, 1.3);
			float s = size.f() * perspective * (t < 0.12f ? 1.35f - 0.35f * t / 0.12f : 1);
			float fade = t > 0.65f ? (1 - t) / 0.35f : 1;
			d.textCentered(Fonts.BOLD, p.text, x + 0.7f, y + 0.7f, s, Colors.withAlpha(0, 0.6f * fade));
			d.textCentered(Fonts.BOLD, p.text, x, y, s, Colors.withAlpha(p.heal ? healColor.get() : damageColor.get(), fade));
		}
	}
}
