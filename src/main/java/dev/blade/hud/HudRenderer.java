package dev.blade.hud;

import dev.blade.gui.HudEditorScreen;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.combat.PotionStatus;
import dev.blade.modules.visuals.DamageIndicators;
import dev.blade.notify.Notifications;
import dev.blade.utils.Draw;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;

/** The single HUD layer that draws every enabled element. */
public final class HudRenderer {
	private HudRenderer() {
	}

	public static void register() {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.of("blade", "hud"), HudRenderer::render);
		HudElementRegistry.replaceElement(VanillaHudElements.STATUS_EFFECTS, vanilla -> (context, ticks) -> {
			PotionStatus potions = ModuleManager.get(PotionStatus.class);
			if (!potions.isEnabled() || !potions.hideVanilla.on()) {
				vanilla.render(context, ticks);
			}
		});
	}

	/**
	 * The editor draws the elements itself, and the F3 screen covers the same space. Single debug options that are always
	 * on, such as hitboxes (F3+B), must not hide the HUD, so this asks for the F3 screen and not for any debug entry.
	 */
	public static boolean elementsVisible(MinecraftClient mc) {
		return !(mc.currentScreen instanceof HudEditorScreen) && !mc.debugHudEntryList.isF3Enabled();
	}

	private static void render(DrawContext context, RenderTickCounter ticks) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.world == null) {
			return;
		}
		Draw d = new Draw(context);
		float w = context.getScaledWindowWidth();
		float h = context.getScaledWindowHeight();
		DamageIndicators indicators = ModuleManager.get(DamageIndicators.class);
		if (indicators.isEnabled()) {
			indicators.render(d, w, h, ticks.getTickProgress(true));
		}
		if (elementsVisible(mc)) {
			for (HudModule module : ModuleManager.hud()) {
				if (module.isEnabled()) {
					module.render(d, w, h, false, 1, 0);
				}
			}
		}
		if (mc.currentScreen == null || !(mc.currentScreen instanceof dev.blade.gui.BladeScreen)) {
			Notifications.render(d, w, h);
		}
	}

	/** Draws one element for the editor with sample content; {@code ghost} fades disabled elements. */
	public static void renderPreview(HudModule module, Draw d, float w, float h, float ghost, float dt) {
		module.render(d, w, h, true, ghost, dt);
	}
}
