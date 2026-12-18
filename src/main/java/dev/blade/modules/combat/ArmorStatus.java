package dev.blade.modules.combat;

import dev.blade.gui.Icons;
import dev.blade.hud.HudModule;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.utils.Colors;
import dev.blade.utils.Draw;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class ArmorStatus extends HudModule {
	private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	private final ModeSetting direction = add(new ModeSetting("Direction", "Vertical", "Vertical", "Horizontal"));
	private final ModeSetting durability = add(new ModeSetting("Durability", "Percent", "Percent", "Uses left", "Bar only", "Hidden"));
	private final BoolSetting bar = add(new BoolSetting("Durability bar", true).when(() -> !durability.is("Hidden")));
	private final BoolSetting colored = add(new BoolSetting("Color by durability", true));
	private final BoolSetting held = add(new BoolSetting("Held item", true));
	private final BoolSetting offhand = add(new BoolSetting("Off hand", false));
	private final List<ItemStack> stacks = new ArrayList<>();

	public ArmorStatus() {
		super("Armor Status", "Durability of your armor and held items", Icons.SHIELD, AnchorX.RIGHT, AnchorY.BOTTOM, 6, 6, Category.COMBAT, Category.HUD);
		appearance(true);
		enabledByDefault();
	}

	private void collect(boolean preview) {
		stacks.clear();
		if (mc.player != null) {
			for (EquipmentSlot slot : SLOTS) {
				addIfPresent(mc.player.getEquippedStack(slot));
			}
			if (held.on()) {
				addIfPresent(mc.player.getMainHandStack());
			}
			if (offhand.on()) {
				addIfPresent(mc.player.getOffHandStack());
			}
		}
		if (stacks.isEmpty() && preview && mc.world != null) {
			for (var item : List.of(Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS)) {
				ItemStack stack = item.getDefaultStack();
				stack.setDamage(stack.getMaxDamage() * stacks.size() / 4);
				stacks.add(stack);
			}
		}
	}

	private void addIfPresent(ItemStack stack) {
		if (!stack.isEmpty()) {
			stacks.add(stack);
		}
	}

	@Override
	protected boolean hasContent() {
		collect(false);
		return !stacks.isEmpty();
	}

	private String label(ItemStack stack) {
		if (!stack.isDamageable()) {
			return stack.getCount() > 1 ? "x" + stack.getCount() : "";
		}
		int left = stack.getMaxDamage() - stack.getDamage();
		return switch (durability.get()) {
			case "Percent" -> Math.round(left * 100f / stack.getMaxDamage()) + "%";
			case "Uses left" -> Integer.toString(left);
			default -> "";
		};
	}

	private float labelWidth(Draw d) {
		float widest = 0;
		for (ItemStack stack : stacks) {
			widest = Math.max(widest, d.width(boldFont(), label(stack), textSize.f()));
		}
		return widest;
	}

	@Override
	protected void layout(Draw d, boolean preview) {
		collect(preview);
		int n = Math.max(1, stacks.size());
		float label = labelWidth(d);
		if (direction.is("Vertical")) {
			w = 16 + (label > 0 ? label + 4 : 0);
			h = n * 17 - 1;
		} else {
			w = n * (Math.max(16, label) + 4) - 4;
			h = 16 + (label > 0 ? textSize.f() * 1.2f + 1 : 0);
		}
	}

	@Override
	protected void paint(Draw d, boolean preview) {
		boolean vertical = direction.is("Vertical");
		float label = labelWidth(d);
		boolean mirrored = vertical && anchorX() == AnchorX.RIGHT;
		float contentW = w - paddingX() * 2;
		float x = 0;
		float y = 0;
		for (ItemStack stack : stacks) {
			float fraction = stack.isDamageable() ? 1 - stack.getDamage() / (float) stack.getMaxDamage() : 1;
			int color = colored.on() && stack.isDamageable() ? Colors.health(fraction) : textColor();
			String text = label(stack);
			float cell = Math.max(16, label);
			float itemX = vertical ? mirrored ? contentW - 16 : 0 : x + (cell - 16) / 2;
			d.item(stack, itemX, y, 16);
			if (stack.isDamageable() && !durability.is("Hidden") && bar.on()) {
				d.round(itemX + 1, y + 14.5f, 14, 1.5f, 0.75f, 0xB0000000);
				d.round(itemX + 1, y + 14.5f, Math.max(1, 14 * fraction), 1.5f, 0.75f, Colors.health(fraction));
			}
			if (vertical) {
				float tx = mirrored ? contentW - 20 - d.width(boldFont(), text, textSize.f()) : 20;
				text(d, boldFont(), text, tx, y + 8, textSize.f(), color);
				y += 17;
			} else {
				textCentered(d, boldFont(), text, x + cell / 2, 17 + textSize.f() * 0.6f, textSize.f(), color);
				x += cell + 4;
			}
		}
	}
}
