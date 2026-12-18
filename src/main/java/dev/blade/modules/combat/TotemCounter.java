package dev.blade.modules.combat;

import dev.blade.gui.Icons;
import dev.blade.hud.HudModule;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.tracker.CombatTracker;
import dev.blade.utils.Colors;
import dev.blade.utils.Draw;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class TotemCounter extends HudModule {
	private final BoolSetting hideEmpty = add(new BoolSetting("Hide without totems", false));
	private final BoolSetting pops = add(new BoolSetting("Show totems used", false).desc("Totems you popped since joining"));
	private final NumberSetting low = add(new NumberSetting("Low warning", 1, 0, 10, 1).desc("Turns red at or below this count"));
	private static final ItemStack[] ICON = new ItemStack[1];

	public TotemCounter() {
		super("Totem Counter", "Totems of Undying left in your inventory", Icons.HEART_PULSE, AnchorX.CENTER, AnchorY.BOTTOM, -140, 4, Category.COMBAT, Category.HUD);
		appearance(true);
	}

	public static int count() {
		if (mc.player == null) {
			return 0;
		}
		PlayerInventory inventory = mc.player.getInventory();
		int n = 0;
		for (int i = 0; i < inventory.size(); i++) {
			ItemStack stack = inventory.getStack(i);
			if (stack.isOf(Items.TOTEM_OF_UNDYING)) {
				n += stack.getCount();
			}
		}
		return n;
	}

	@Override
	protected boolean hasContent() {
		return mc.player != null && !(hideEmpty.on() && count() == 0);
	}

	private String label() {
		int used = mc.player == null ? 0 : CombatTracker.pops(mc.player);
		return count() + (pops.on() ? " (-" + used + ")" : "");
	}

	@Override
	protected void layout(Draw d, boolean preview) {
		w = 18 + d.width(boldFont(), label(), textSize.f());
		h = 14;
	}

	@Override
	protected void paint(Draw d, boolean preview) {
		// Item stacks need a loaded world to render.
		if (mc.world != null) {
			if (ICON[0] == null) {
				ICON[0] = Items.TOTEM_OF_UNDYING.getDefaultStack();
			}
			d.item(ICON[0], 0, 0, 14);
		} else {
			d.icon(Icons.HEART_PULSE, 7, 7, 12, accentColor());
		}
		text(d, boldFont(), label(), 18, 7, textSize.f(), count() <= low.i() ? 0xFFF87171 : Colors.mulAlpha(textColor(), 1));
	}
}
