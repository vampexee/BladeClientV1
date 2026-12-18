package dev.blade.modules.combat;

import dev.blade.gui.Icons;
import dev.blade.hud.TextHud;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import java.util.List;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.tag.ItemTags;

public final class ProjectileInfo extends TextHud {
	private final BoolSetting ammo = add(new BoolSetting("Show ammunition", true));
	private final BoolSetting charge = add(new BoolSetting("Show draw strength", true));
	private final BoolSetting cooldown = add(new BoolSetting("Show cooldown", true).desc("Ender pearls and wind charges"));

	public ProjectileInfo() {
		super("Projectile Information", "Ammo, draw strength and cooldown of held projectiles", Icons.ROCKET, AnchorX.CENTER, AnchorY.MIDDLE, 0, -36, Category.COMBAT, Category.HUD);
		textAppearance();
	}

	private static boolean isThrowable(ItemStack stack) {
		return stack.isOf(Items.ENDER_PEARL) || stack.isOf(Items.WIND_CHARGE) || stack.isOf(Items.SNOWBALL) || stack.isOf(Items.EGG)
			|| stack.isOf(Items.SPLASH_POTION) || stack.isOf(Items.LINGERING_POTION) || stack.isOf(Items.EXPERIENCE_BOTTLE);
	}

	private static boolean isProjectile(ItemStack stack) {
		Item item = stack.getItem();
		return item instanceof BowItem || item instanceof CrossbowItem || item instanceof TridentItem || isThrowable(stack);
	}

	private ItemStack held() {
		if (mc.player == null) {
			return ItemStack.EMPTY;
		}
		ItemStack main = mc.player.getMainHandStack();
		return isProjectile(main) ? main : isProjectile(mc.player.getOffHandStack()) ? mc.player.getOffHandStack() : ItemStack.EMPTY;
	}

	@Override
	protected boolean hasContent() {
		return !held().isEmpty();
	}

	private static int count(java.util.function.Predicate<ItemStack> filter) {
		PlayerInventory inventory = mc.player.getInventory();
		int n = 0;
		for (int i = 0; i < inventory.size(); i++) {
			ItemStack stack = inventory.getStack(i);
			n += filter.test(stack) ? stack.getCount() : 0;
		}
		return n;
	}

	@Override
	protected void rows(List<Row> out, boolean preview) {
		ItemStack stack = held();
		if (stack.isEmpty()) {
			out.add(new Row("Arrows", "64"));
			out.add(new Row("Draw", "100%"));
			return;
		}
		Item item = stack.getItem();
		boolean shooter = item instanceof BowItem || item instanceof CrossbowItem;
		if (ammo.on()) {
			if (shooter) {
				out.add(new Row("Arrows", Integer.toString(count(s -> s.isIn(ItemTags.ARROWS)))));
			} else {
				out.add(new Row(stack.getName().getString(), Integer.toString(count(s -> s.isOf(item)))));
			}
		}
		if (charge.on()) {
			if (item instanceof CrossbowItem && CrossbowItem.isCharged(stack)) {
				out.add(new Row("Crossbow", "Loaded", 0xFF34D399));
			} else if (mc.player.isUsingItem() && mc.player.getActiveItem() == stack) {
				int used = mc.player.getItemUseTime();
				float power = item instanceof BowItem ? BowItem.getPullProgress(used)
					: item instanceof CrossbowItem ? used / (float) CrossbowItem.getPullTime(stack, mc.player) : used / (float) TridentItem.MIN_DRAW_DURATION;
				int percent = Math.round(Math.min(1, power) * 100);
				out.add(new Row("Draw", percent + "%", percent >= 100 ? 0xFF34D399 : 0));
			}
		}
		if (cooldown.on()) {
			float left = mc.player.getItemCooldownManager().getCooldownProgress(stack, 0);
			if (left > 0) {
				out.add(new Row("Cooldown", Math.round(left * 100) + "%", 0xFFFBBF24));
			}
		}
		if (out.isEmpty()) {
			out.add(new Row(null, stack.getName().getString()));
		}
	}
}
