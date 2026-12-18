package dev.blade.modules.visuals;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ColorSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.tracker.CombatTracker;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Outlines entities in direct line of sight. The line-of-sight check is deliberate and not configurable: outlines
 * through walls are an unfair advantage and would get players banned.
 */
public final class EntityHighlight extends Module {
	private record Sight(int tick, boolean visible) {
	}

	private final NumberSetting range = add(new NumberSetting("Range", 32, 4, 64, 1, " blocks"));
	private final BoolSetting targetOnly = add(new BoolSetting("Current target only", false).desc("Only outline the entity you last attacked"));
	private final ColorSetting targetColor = add(new ColorSetting("Target color", 0xFFFF5C7A));
	private final BoolSetting players;
	private final ColorSetting playerColor;
	private final BoolSetting hostile;
	private final ColorSetting hostileColor;
	private final BoolSetting passive;
	private final ColorSetting passiveColor;
	private final BoolSetting items;
	private final ColorSetting itemColor;
	private final Map<Integer, Sight> sight = new HashMap<>();

	public EntityHighlight() {
		super("Entity Highlight", "Outline entities you can see directly", Icons.SCAN, Category.VISUALS);
		group("Entities");
		players = add(new BoolSetting("Players", true).when(() -> !targetOnly.on()));
		playerColor = add(new ColorSetting("Player color", 0xFF9D6BFF).when(() -> !targetOnly.on() && players.on()));
		hostile = add(new BoolSetting("Hostile mobs", true).when(() -> !targetOnly.on()));
		hostileColor = add(new ColorSetting("Hostile color", 0xFFF87171).when(() -> !targetOnly.on() && hostile.on()));
		passive = add(new BoolSetting("Passive mobs", false).when(() -> !targetOnly.on()));
		passiveColor = add(new ColorSetting("Passive color", 0xFF34D399).when(() -> !targetOnly.on() && passive.on()));
		items = add(new BoolSetting("Dropped items", false).when(() -> !targetOnly.on()));
		itemColor = add(new ColorSetting("Item color", 0xFFFBBF24).when(() -> !targetOnly.on() && items.on()));
	}

	@Override
	public void tick() {
		if (mc.player.age % 100 == 0) {
			sight.clear();
		}
	}

	/** Outline colour, or 0 for none. */
	public int colorFor(Entity entity) {
		if (mc.player == null || entity == mc.player || entity.isInvisible() || entity.squaredDistanceTo(mc.player) > range.get() * range.get()) {
			return 0;
		}
		int color = 0;
		if (entity instanceof LivingEntity && entity == CombatTracker.target(5000)) {
			color = targetColor.get();
		} else if (!targetOnly.on()) {
			if (entity instanceof PlayerEntity) {
				color = players.on() ? playerColor.get() : 0;
			} else if (entity instanceof Monster) {
				color = hostile.on() ? hostileColor.get() : 0;
			} else if (entity instanceof PassiveEntity) {
				color = passive.on() ? passiveColor.get() : 0;
			} else if (entity instanceof ItemEntity) {
				color = items.on() ? itemColor.get() : 0;
			}
		}
		return color != 0 && canSee(entity) ? color : 0;
	}

	/** One ray cast per entity every other tick, however many frames are drawn. */
	private boolean canSee(Entity entity) {
		int tick = mc.player.age;
		Sight known = sight.get(entity.getId());
		if (known == null || Math.abs(tick - known.tick) >= 2) {
			known = new Sight(tick, mc.player.canSee(entity));
			sight.put(entity.getId(), known);
		}
		return known.visible;
	}
}
