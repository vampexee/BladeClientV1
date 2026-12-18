package dev.blade.modules.combat;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.notify.Notifications;
import dev.blade.notify.Notifications.Type;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class CombatNotifications extends Module {
	private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	private final BoolSetting lowHealth = add(new BoolSetting("Low health", true));
	private final NumberSetting healthLimit = add(new NumberSetting("Health limit", 6, 1, 19, 0.5, " HP").when(() -> lowHealth.on()));
	private final BoolSetting armor = add(new BoolSetting("Low armor durability", true));
	private final NumberSetting armorLimit = add(new NumberSetting("Durability limit", 15, 5, 50, 1, "%").when(() -> armor.on()));
	private final BoolSetting totems = add(new BoolSetting("Totem used", true).desc("Yours and those of players around you"));
	private final BoolSetting lastTotem = add(new BoolSetting("Out of totems", true));
	private final BoolSetting shield = add(new BoolSetting("Shield disabled", true));
	private final BoolSetting kills = add(new BoolSetting("Target defeated", true));
	private final BoolSetting playersOnly = add(new BoolSetting("Only for players", true).desc("Ignore defeated mobs").when(() -> kills.on()));
	private boolean healthWarned;
	private final boolean[] armorWarned = new boolean[ARMOR.length];
	private int previousTotems;
	private int totemMessageDelay;
	private boolean shieldWasCooling;

	public CombatNotifications() {
		super("Combat Notifications", "Alerts for health, armor, totems and shields", Icons.BELL, Category.COMBAT);
		enabledByDefault();
	}

	@Override
	public void tick() {
		if (totemMessageDelay > 0 && --totemMessageDelay == 0) {
			Notifications.push(Type.WARNING, "Totem used", TotemCounter.count() + " left");
		}
		// Creative and spectator players cannot take damage, so none of this applies.
		if (mc.player.getAbilities().invulnerable) {
			return;
		}
		float health = mc.player.getHealth() + mc.player.getAbsorptionAmount();
		boolean low = health > 0 && health <= healthLimit.f();
		if (low && !healthWarned && lowHealth.on()) {
			Notifications.push(Type.ERROR, "Low health", String.format("%.1f HP left", health));
		}
		healthWarned = low;

		for (int i = 0; i < ARMOR.length; i++) {
			ItemStack stack = mc.player.getEquippedStack(ARMOR[i]);
			float left = stack.isDamageable() ? 100 - stack.getDamage() * 100f / stack.getMaxDamage() : 100;
			boolean worn = left <= armorLimit.f();
			if (worn && !armorWarned[i] && armor.on()) {
				Notifications.push(Type.WARNING, stack.getName().getString(), Math.round(left) + "% durability left");
			}
			armorWarned[i] = worn;
		}

		int count = TotemCounter.count();
		if (count == 0 && previousTotems > 0 && lastTotem.on()) {
			Notifications.push(Type.ERROR, "Out of totems", "No totems left in your inventory");
		}
		previousTotems = count;

		ItemStack held = mc.player.getOffHandStack().isOf(Items.SHIELD) ? mc.player.getOffHandStack() : mc.player.getMainHandStack();
		boolean cooling = held.isOf(Items.SHIELD) && mc.player.getItemCooldownManager().isCoolingDown(held);
		if (cooling && !shieldWasCooling && shield.on()) {
			Notifications.push(Type.WARNING, "Shield disabled", "Your shield is on cooldown");
		}
		shieldWasCooling = cooling;
	}

	public void onTotem(Entity entity, int pops) {
		if (isEnabled() && totems.on()) {
			if (entity == mc.player) {
				// The server announces the pop before it removes the used totem from the inventory.
				totemMessageDelay = 3;
			} else {
				Notifications.push(Type.INFO, entity.getName().getString(), "Popped " + pops + (pops == 1 ? " totem" : " totems"));
			}
		}
	}

	public void onKill(LivingEntity target) {
		if (isEnabled() && kills.on() && (target instanceof PlayerEntity || !playersOnly.on())) {
			Notifications.push(Type.SUCCESS, "Target defeated", target.getName().getString());
		}
	}
}
