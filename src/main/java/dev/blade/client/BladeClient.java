package dev.blade.client;

import dev.blade.config.ConfigManager;
import dev.blade.gui.HudEditorScreen;
import dev.blade.gui.MenuScreen;
import dev.blade.gui.Theme;
import dev.blade.hud.HudRenderer;
import dev.blade.modules.Module;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.misc.KeybindManager;
import dev.blade.tracker.CombatTracker;
import dev.blade.tracker.MovementTracker;
import dev.blade.tracker.SessionTracker;
import dev.blade.utils.KeyCombo;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.util.ActionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BladeClient implements ClientModInitializer {
	public static final String MOD_ID = "blade";
	public static final Logger LOGGER = LoggerFactory.getLogger("BLADE");
	public static final String VERSION = FabricLoader.getInstance().getModContainer(MOD_ID)
		.map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("dev");

	@Override
	public void onInitializeClient() {
		ModuleManager.init();
		HudRenderer.register();
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> ConfigManager.init());
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.flush());
		ClientTickEvents.END_CLIENT_TICK.register(BladeClient::tick);
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			CombatTracker.reset();
			MovementTracker.reset();
			SessionTracker.onJoin();
		});
		AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
			if (world.isClient() && !player.isSpectator()) {
				CombatTracker.onAttack(entity);
			}
			return ActionResult.PASS;
		});
	}

	private static void tick(MinecraftClient client) {
		ConfigManager.tick();
		if (client.world == null || client.player == null) {
			return;
		}
		CombatTracker.tick(client);
		MovementTracker.tick(client);
		for (Module module : ModuleManager.all()) {
			if (module.isEnabled()) {
				module.tick();
			}
		}
	}

	/** Handles a key press before the game does. Returns true when the key was used by BLADE. */
	public static boolean onKeyPress(int key, int eventMods) {
		MinecraftClient client = MinecraftClient.getInstance();
		Screen screen = client.currentScreen;
		if (client.getOverlay() != null || screen != null && !(screen instanceof TitleScreen)) {
			return false;
		}
		int mods = KeyCombo.currentMods(eventMods);
		KeybindManager binds = KeybindManager.instance;
		if (binds.hudEditorKey.get().matches(key, mods)) {
			client.setScreen(new HudEditorScreen(screen));
			return true;
		}
		if (binds.menuKey.get().matches(key, mods)) {
			client.setScreen(new MenuScreen(screen));
			return true;
		}
		boolean used = false;
		if (screen == null) {
			for (Module module : ModuleManager.all()) {
				if (module.isToggleable() && module.keybind.get().matches(key, mods)) {
					module.toggleFromKeybind();
					used = true;
				}
			}
		}
		return used;
	}
}
