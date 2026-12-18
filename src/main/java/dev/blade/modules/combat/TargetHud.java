package dev.blade.modules.combat;

import dev.blade.gui.Icons;
import dev.blade.gui.Theme;
import dev.blade.hud.HudModule;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.tracker.CombatTracker;
import dev.blade.utils.Colors;
import dev.blade.utils.Draw;
import java.util.Locale;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public final class TargetHud extends HudModule {
	private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};

	private final ModeSetting source = add(new ModeSetting("Target", "Attacked or aimed at", "Attacked or aimed at", "Attacked only"));
	private final NumberSetting keep = add(new NumberSetting("Keep for", 4, 1, 15, 0.5, " s").desc("How long the target stays after your last hit"));
	private final BoolSetting playersOnly = add(new BoolSetting("Players only", false));
	private final BoolSetting head = add(new BoolSetting("Show head", true));
	private final BoolSetting distance = add(new BoolSetting("Show distance", true));
	private final BoolSetting equipment = add(new BoolSetting("Show equipment", true));
	private final BoolSetting healthColor = add(new BoolSetting("Color bar by health", false));
	private final NumberSetting width = add(new NumberSetting("Width", 124, 90, 200, 2));
	private LivingEntity current;
	private float shownHealth = 1;
	private long lastPaint;

	public TargetHud() {
		super("Target HUD", "Health, distance and gear of the entity you are fighting", Icons.TARGET, AnchorX.CENTER, AnchorY.MIDDLE, 0, 62, Category.COMBAT, Category.HUD);
		appearance(true);
		enabledByDefault();
	}

	private LivingEntity find() {
		LivingEntity target = CombatTracker.target((long) (keep.get() * 1000));
		if (target == null && source.is("Attacked or aimed at") && mc.targetedEntity instanceof LivingEntity aimed) {
			target = aimed;
		}
		if (target == null || target.isInvisibleTo(mc.player) || playersOnly.on() && !(target instanceof PlayerEntity)) {
			return null;
		}
		return target;
	}

	@Override
	protected boolean hasContent() {
		return mc.player != null && find() != null;
	}

	@Override
	protected void layout(Draw d, boolean preview) {
		current = mc.player == null ? null : find();
		if (current == null && preview) {
			current = mc.player;
		}
		w = width.f();
		h = textSize.f() * 2.1f + 8 + (equipment.on() ? 13 : 0);
	}

	@Override
	protected void paint(Draw d, boolean preview) {
		float size = textSize.f();
		float contentW = width.f();
		float left = 0;
		float headSize = size * 2.1f + 8;
		if (head.on()) {
			if (current instanceof AbstractClientPlayerEntity player) {
				d.push();
				d.scale(headSize / 24);
				PlayerSkinDrawer.draw(d.ctx, player.getSkin(), 0, 0, 24);
				d.pop();
			} else {
				d.round(0, 0, headSize, headSize, 4, Colors.mulAlpha(accentColor(), 0.2f));
				d.icon(Icons.SKULL, headSize / 2, headSize / 2, headSize * 0.5f, accentColor());
			}
			left = headSize + 6;
		}
		String name = current == null ? "Target" : current.getName().getString();
		float health = current == null ? 14 : current.getHealth() + current.getAbsorptionAmount();
		float max = current == null ? 20 : current.getMaxHealth() + current.getAbsorptionAmount();
		String info = distance.on() ? String.format(Locale.ROOT, "%.1fm", current == null || mc.player == null ? 3 : mc.player.distanceTo(current)) : "";
		float infoW = d.width(font(), info, size * 0.85f);
		text(d, boldFont(), d.trim(boldFont(), name, size, contentW - left - infoW - 4), left, size * 0.6f, size, textColor());
		text(d, font(), info, contentW - infoW, size * 0.6f, size * 0.85f, Colors.mulAlpha(textColor(), 0.65f));

		String hp = String.format(Locale.ROOT, "%.1f", health);
		String hpText = hp + " / " + Math.round(max) + " HP";
		text(d, font(), hpText, left, size * 1.75f, size * 0.85f, Colors.mulAlpha(textColor(), 0.8f));
		int pops = current == null ? 0 : CombatTracker.pops(current);
		if (pops > 0) {
			String popText = pops + (pops == 1 ? " pop" : " pops");
			text(d, font(), popText, contentW - d.width(font(), popText, size * 0.85f), size * 1.75f, size * 0.85f, 0xFFFBBF24);
		}

		float fraction = Math.clamp(max <= 0 ? 0 : health / max, 0f, 1f);
		long now = System.currentTimeMillis();
		float dt = Math.min(0.1f, (now - lastPaint) / 1000f);
		lastPaint = now;
		shownHealth = Theme.animationsOn() ? shownHealth + (fraction - shownHealth) * (1 - (float) Math.exp(-dt * 12)) : fraction;
		float barY = headSize - 4;
		float barW = contentW - left;
		d.round(left, barY, barW, 4, 2, Colors.mulAlpha(textColor(), 0.12f));
		if (shownHealth > 0.005f) {
			int color = healthColor.on() ? Colors.health(fraction) : accentColor();
			d.roundGradient(left, barY, Math.max(4, barW * shownHealth), 4, 2, Colors.lerp(color, 0xFF000000, 0.25f), color, false);
		}

		if (equipment.on()) {
			float x = 0;
			for (EquipmentSlot slot : ARMOR) {
				ItemStack stack = current == null ? ItemStack.EMPTY : current.getEquippedStack(slot);
				if (!stack.isEmpty()) {
					d.item(stack, x, headSize + 3, 12);
					x += 14;
				}
			}
			if (x == 0) {
				text(d, font(), "No visible gear", 0, headSize + 8, size * 0.8f, Colors.mulAlpha(textColor(), 0.4f));
			}
		}
	}
}
