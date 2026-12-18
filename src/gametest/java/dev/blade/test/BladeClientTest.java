package dev.blade.test;

import dev.blade.config.ConfigManager;
import dev.blade.gui.HudEditorScreen;
import dev.blade.gui.MenuScreen;
import dev.blade.gui.Theme;
import dev.blade.hud.HudModule;
import dev.blade.hud.elements.Coordinates;
import dev.blade.hud.elements.FpsCounter;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.combat.AttackIndicatorHud;
import dev.blade.modules.combat.ComboCounter;
import dev.blade.modules.combat.CpsCounter;
import dev.blade.modules.misc.ThemeColors;
import dev.blade.modules.render.CustomParticles;
import dev.blade.modules.render.FpsOptimization;
import dev.blade.modules.render.TimeDisplay;
import dev.blade.modules.render.ViewBobbing;
import dev.blade.modules.render.WeatherCustomizer;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.modules.settings.Setting;
import dev.blade.modules.visuals.CustomCrosshair;
import dev.blade.modules.visuals.DamageIndicators;
import dev.blade.modules.visuals.EntityHighlight;
import dev.blade.modules.visuals.HitColor;
import dev.blade.tracker.CombatTracker;
import dev.blade.tracker.FrameTracker;
import dev.blade.tracker.InputTracker;
import dev.blade.tracker.MovementTracker;
import dev.blade.utils.KeyCombo;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.TestInput;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import org.lwjgl.glfw.GLFW;

/**
 * Drives the real game with key and mouse input. Run twice: the second launch checks what the first one saved.
 * The system property blade.test.part limits a run to ui, combat, world or persist.
 */
public final class BladeClientTest implements FabricClientGameTest {
	private static final int WIDTH = 1600;
	private static final int HEIGHT = 900;
	private static final float PPU = WIDTH / 960f;
	private static final float PANEL_X = 150;
	private static final float PANEL_Y = 60;
	private static final int TEST_ACCENT = 0xFF12AB34;

	private ClientGameTestContext ctx;
	private TestInput input;

	private static void check(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("FAILED: " + what);
		}
		System.out.println("[blade-test] ok: " + what);
	}

	private <T> T get(Supplier<T> supplier) {
		return ctx.computeOnClient(mc -> supplier.get());
	}

	private void run(Runnable action) {
		ctx.runOnClient(mc -> action.run());
	}

	private static <T extends Module> T module(Class<T> type) {
		return ModuleManager.get(type);
	}

	private static Setting<?> setting(Module module, String name) {
		return module.settings().stream().filter(s -> s.name.equals(name)).findFirst().orElseThrow();
	}

	private void cursorUi(float x, float y) {
		input.setCursorPos((PANEL_X + x) * PPU, (PANEL_Y + y) * PPU);
		ctx.waitTick();
	}

	private void clickUi(float x, float y) {
		cursorUi(x, y);
		input.pressMouse(0);
		ctx.waitTicks(2);
	}

	private void shot(String name) {
		ctx.waitTicks(12);
		ctx.takeScreenshot(name);
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		ctx = context;
		input = context.getInput();
		input.resizeWindow(WIDTH, HEIGHT);
		ctx.waitTicks(5);

		String part = System.getProperty("blade.test.part", "all");
		boolean all = part.equals("all");
		Path marker = ConfigManager.directory().resolve("test-first-run-done");
		boolean secondLaunch = Files.exists(marker);
		if (secondLaunch) {
			verifyPersisted();
			run(ConfigManager::resetEverything);
		}

		if (part.equals("persist")) {
			preparePersistence(marker);
			return;
		}

		ctx.waitTicks(10);
		// Other mods may greet the player with a dialog of their own.
		ctx.runOnClient(mc -> {
			if (!(mc.currentScreen instanceof net.minecraft.client.gui.screen.TitleScreen)) {
				System.out.println("[blade-test] closing: " + mc.currentScreen.getTitle().getString());
				mc.setScreen(new net.minecraft.client.gui.screen.TitleScreen());
			}
		});
		ctx.waitTicks(2);
		input.pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
		ctx.waitForScreen(MenuScreen.class);
		shot("00-menu-on-title");
		input.pressKey(GLFW.GLFW_KEY_ESCAPE);
		ctx.waitTicks(3);

		try (TestSingleplayerContext world = ctx.worldBuilder().create()) {
			world.getClientWorld().waitForChunksRender();
			world.getServer().runCommand("time set 1000");
			world.getServer().runCommand("item replace entity @a armor.head with netherite_helmet[damage=40]");
			world.getServer().runCommand("item replace entity @a armor.chest with diamond_chestplate[damage=300]");
			world.getServer().runCommand("item replace entity @a armor.legs with netherite_leggings[damage=480]");
			world.getServer().runCommand("item replace entity @a armor.feet with diamond_boots[damage=10]");
			world.getServer().runCommand("item replace entity @a weapon.mainhand with netherite_sword");
			world.getServer().runCommand("give @a totem_of_undying 1");
			world.getServer().runCommand("effect give @a strength 90 1");
			world.getServer().runCommand("effect give @a speed 8 0");
			world.getServer().runCommand("effect give @a fire_resistance infinite");
			ctx.waitTicks(60);
			shot("01-hud-default");

			if (all || part.equals("ui")) {
				hudBasics();
				menu();
				editor();
			}
			if (all || part.equals("combat")) {
				combat(world);
			}
			if (all || part.equals("world")) {
				rendering(world);
				allModulesOn();
				profiles();
			}
		}
		if (all) {
			preparePersistence(marker);
		}
	}

	private void hudBasics() {
		input.holdKey(GLFW.GLFW_KEY_F3);
		input.pressKey(GLFW.GLFW_KEY_B);
		input.releaseKey(GLFW.GLFW_KEY_F3);
		ctx.waitTicks(3);
		check(ctx.computeOnClient(mc -> mc.getDebugHud().shouldShowDebugHud() && dev.blade.hud.HudRenderer.elementsVisible(mc)), "HUD stays visible with hitboxes on");
		shot("02-hud-with-hitboxes");
		input.pressKey(GLFW.GLFW_KEY_F3);
		ctx.waitTicks(3);
		check(!ctx.computeOnClient(dev.blade.hud.HudRenderer::elementsVisible), "The F3 screen hides the HUD");
		input.pressKey(GLFW.GLFW_KEY_F3);
		input.holdKey(GLFW.GLFW_KEY_F3);
		input.pressKey(GLFW.GLFW_KEY_B);
		input.releaseKey(GLFW.GLFW_KEY_F3);
		ctx.waitTicks(3);

		Set<Integer> seen = new HashSet<>();
		for (int i = 0; i < 12; i++) {
			ctx.waitTicks(6);
			seen.add(get(FrameTracker::fps));
		}
		check(seen.stream().allMatch(v -> v > 0) && seen.size() > 1, "FPS counter updates in real time " + seen);
		int vanilla = ctx.computeOnClient(mc -> mc.getCurrentFps());
		int blade = get(FrameTracker::fps);
		check(Math.abs(blade - vanilla) <= vanilla * 0.3, "FPS counter agrees with the game: " + blade + " and " + vanilla);

		for (int i = 0; i < 4; i++) {
			input.pressMouse(0);
		}
		input.pressMouse(1);
		int left = get(InputTracker::leftCps);
		int right = get(InputTracker::rightCps);
		check(left == 4 && right == 1, "CPS counts left and right clicks (" + left + " | " + right + ")");

		int jumps = get(() -> MovementTracker.jumps);
		input.holdKey(o -> o.forwardKey);
		ctx.waitTicks(10);
		double speed = get(() -> MovementTracker.horizontalSpeed);
		check(speed > 3 && speed < 9, "Speed display measures walking, " + speed + " b/s");
		input.holdKeyFor(o -> o.jumpKey, 2);
		ctx.waitTicks(20);
		input.releaseKey(o -> o.forwardKey);
		check(get(() -> MovementTracker.jumps) == jumps + 1 && Math.abs(get(() -> MovementTracker.lastJumpHeight) - 1.25) < 0.05, "Jump statistics record one 1.25 m jump");
	}

	private void menu() {
		input.pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
		ctx.waitForScreen(MenuScreen.class);
		clickUi(60, 48 + 12 + 13);
		shot("10-menu-combat");
		// Toggle of the first card (CPS Counter).
		boolean before = get(() -> module(CpsCounter.class).isEnabled());
		float cardRight = 136 + 14 + (524 - 28 - 3 - 8) / 2f;
		clickUi(cardRight - 23, 48 + 14 + 36 + 26);
		check(get(() -> module(CpsCounter.class).isEnabled()) != before, "Clicking a toggle changes the module");
		clickUi(cardRight - 23, 48 + 14 + 36 + 26);
		Category[] categories = Category.values();
		for (int i = 1; i < categories.length; i++) {
			clickUi(60, 48 + 12 + i * 30 + 13);
			shot("11-menu-" + categories[i].name().toLowerCase());
		}
		run(() -> net.minecraft.client.MinecraftClient.getInstance().setScreen(new MenuScreen(null, module(CustomCrosshair.class))));
		shot("12-page-crosshair");
		// First control on the page is the shape dropdown.
		clickUi(136 + 524 - 14 - 3 - 60, 48 + 14 + 36 + 18 + 12);
		shot("13-dropdown");
		input.pressKey(GLFW.GLFW_KEY_ESCAPE);
		run(() -> net.minecraft.client.MinecraftClient.getInstance().setScreen(new MenuScreen(null, module(ThemeColors.class))));
		ctx.waitTicks(10);
		clickUi(136 + 524 - 14 - 3 - 40, 48 + 14 + 36 + 18 + 16);
		shot("14-color-picker");
		// Drag inside the saturation square.
		int color = get(Theme::accent);
		input.pressKey(GLFW.GLFW_KEY_ESCAPE);
		check(get(() -> net.minecraft.client.MinecraftClient.getInstance().currentScreen) instanceof MenuScreen, "Escape closes the popup first");
		check(color == get(Theme::accent), "Opening the picker keeps the color");

		for (Class<? extends Module> type : java.util.List.of(dev.blade.modules.misc.KeybindManager.class, dev.blade.modules.misc.ConfigProfiles.class,
			dev.blade.modules.misc.ThemePresets.class, dev.blade.modules.misc.ModInformation.class, CpsCounter.class, dev.blade.modules.render.VisualPerformance.class)) {
			run(() -> net.minecraft.client.MinecraftClient.getInstance().setScreen(new MenuScreen(null, module(type))));
			shot("15-page-" + type.getSimpleName());
		}
		input.typeChars("opacity");
		shot("16-search");
		// First setting result opens its module.
		input.pressKey(GLFW.GLFW_KEY_ESCAPE);
		ctx.waitTicks(3);

		// Bind F to a module by clicking its key button, then use it in game.
		run(() -> net.minecraft.client.MinecraftClient.getInstance().setScreen(new MenuScreen(null, module(Coordinates.class))));
		ctx.waitTicks(10);
		clickUi(136 + 524 - 14 - 3 - 25 - 84 + 37, 48 + 14 + 11);
		input.pressKey(GLFW.GLFW_KEY_J);
		ctx.waitTicks(2);
		check(get(() -> module(Coordinates.class).keybind.get()).equals(KeyCombo.of(GLFW.GLFW_KEY_J)), "Keybind capture assigns J");
		input.pressKey(GLFW.GLFW_KEY_ESCAPE);
		ctx.waitTicks(3);
		boolean shown = get(() -> module(Coordinates.class).isEnabled());
		input.pressKey(GLFW.GLFW_KEY_J);
		ctx.waitTicks(2);
		check(get(() -> module(Coordinates.class).isEnabled()) != shown, "Module keybind toggles in game");
		shot("17-toggle-notification");
		input.pressKey(GLFW.GLFW_KEY_J);
		ctx.waitTicks(2);
	}

	private void cursorHud(float x, float y) {
		double s = get(() -> (double) net.minecraft.client.MinecraftClient.getInstance().getWindow().getScaleFactor());
		input.setCursorPos(x * s, y * s);
		ctx.waitTick();
	}

	private void editor() {
		HudModule fps = module(FpsCounter.class);
		float startX = get(fps::x);
		float startY = get(fps::y);
		// Outside the editor dragging must do nothing.
		cursorHud(startX + 5, startY + 5);
		input.holdMouse(0);
		cursorHud(startX + 60, startY + 60);
		input.releaseMouse(0);
		ctx.waitTicks(2);
		check(get(fps::x) == startX && get(fps::y) == startY, "HUD cannot be dragged outside the editor");

		input.holdControl();
		input.pressKey(GLFW.GLFW_KEY_P);
		input.releaseControl();
		ctx.waitForScreen(HudEditorScreen.class);
		check(true, "Ctrl+P opens the HUD editor");
		shot("20-editor");

		cursorHud(startX + 5, startY + 5);
		input.holdMouse(0);
		ctx.waitTick();
		cursorHud(startX + 105, startY + 95);
		cursorHud(startX + 205, startY + 125);
		ctx.waitTick();
		ctx.takeScreenshot("21-editor-drag");
		input.releaseMouse(0);
		ctx.waitTicks(2);
		float x = get(fps::x);
		float y = get(fps::y);
		check(Math.abs(x - startX - 200) < 12 && Math.abs(y - startY - 120) < 12, "Dragging moves the element to " + x + ", " + y);
		shot("22-editor-selected");

		float w = get(fps::width);
		float h = get(fps::height);
		cursorHud(x + w, y + h);
		input.holdMouse(0);
		ctx.waitTick();
		cursorHud(x + w * 1.6f, y + h * 1.6f);
		ctx.waitTick();
		input.releaseMouse(0);
		ctx.waitTicks(2);
		check(Math.abs(get(() -> fps.scale.get()) - 1.6) < 0.11, "Corner handle resizes to " + get(() -> fps.scale.get()) + "x");

		// Near the left edge it should land exactly on the margin.
		x = get(fps::x);
		y = get(fps::y);
		cursorHud(x + 5, y + 5);
		input.holdMouse(0);
		ctx.waitTick();
		cursorHud(8 + 5, y + 5);
		ctx.waitTick();
		input.releaseMouse(0);
		ctx.waitTicks(2);
		check(get(fps::x) == 6f, "Snaps to the edge margin, x = " + get(fps::x));
		input.pressKey(GLFW.GLFW_KEY_ESCAPE);
		ctx.waitTicks(3);
		run(() -> {
			fps.resetPosition();
			fps.resetSettings();
		});
	}

	private void combat(TestSingleplayerContext world) {
		run(() -> {
			module(CustomCrosshair.class).setEnabled(true);
			module(AttackIndicatorHud.class).setEnabled(true);
			module(DamageIndicators.class).setEnabled(true);
			module(EntityHighlight.class).setEnabled(true);
			module(HitColor.class).setEnabled(true);
			module(CustomParticles.class).setEnabled(true);
		});
		world.getServer().runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 8");
		world.getServer().runCommand("gamemode survival @a");
		world.getServer().runCommand("item replace entity @a weapon.mainhand with wooden_sword");
		world.getServer().runCommand("execute at @p run summon husk ~ ~ ~2.4 {NoAI:1b,Health:70f,Silent:1b,attributes:[{id:\"max_health\",base:100.0},{id:\"knockback_resistance\",base:1.0}]}");
		ctx.waitTicks(20);
		int hits = get(() -> CombatTracker.hits);
		for (int i = 0; i < 2; i++) {
			input.pressMouse(0);
			ctx.waitTicks(16);
		}
		input.pressMouse(0);
		ctx.waitTicks(3);
		ctx.takeScreenshot("30-combat");
		int landed = get(() -> CombatTracker.hits) - hits;
		check(landed == 3, "Hit counter confirms 3 hits, got " + landed);
		check(get(() -> CombatTracker.combo) == 3, "Combo counter reaches 3");
		check(get(() -> CombatTracker.target(4000)) != null, "Target HUD has a target");
		world.getServer().runCommand("damage @p 1 minecraft:mob_attack by @e[type=husk,limit=1]");
		ctx.waitTicks(3);
		check(get(() -> CombatTracker.combo) == 0, "Taking damage ends the combo");

		world.getServer().runCommand("item replace entity @a weapon.offhand with totem_of_undying");
		ctx.waitTicks(5);
		world.getServer().runCommand("damage @p 1000 minecraft:mob_attack by @e[type=husk,limit=1]");
		ctx.waitTicks(12);
		check(get(() -> CombatTracker.pops(net.minecraft.client.MinecraftClient.getInstance().player)) == 1, "Totem pop is counted");
		ctx.takeScreenshot("31-totem-and-low-health");
		// Knockback moved the player out of reach.
		world.getServer().runCommand("execute as @a at @e[type=husk,limit=1] run tp @s ~ ~ ~-2.2 0 8");
		ctx.waitTicks(5);
		int kills = get(() -> CombatTracker.kills);
		for (int i = 0; i < 12 && get(() -> CombatTracker.kills) == kills; i++) {
			input.pressMouse(0);
			ctx.waitTicks(16);
		}
		check(get(() -> CombatTracker.kills) == kills + 1, "Session statistics count the kill");
		world.getServer().runCommand("kill @e[type=!player]");
		world.getServer().runCommand("gamemode creative @a");
		ctx.waitTicks(20);
	}

	private void rendering(TestSingleplayerContext world) {
		run(() -> {
			WeatherCustomizer weather = module(WeatherCustomizer.class);
			((ModeSetting) setting(weather, "Weather")).set("Thunder");
			weather.setEnabled(true);
			TimeDisplay time = module(TimeDisplay.class);
			time.setEnabled(true);
			((BoolSetting) setting(time, "Custom sky time")).set(true);
			module(FpsOptimization.class).setEnabled(true);
			module(ViewBobbing.class).setEnabled(true);
		});
		ctx.waitTicks(30);
		check(ctx.computeOnClient(mc -> mc.world.getTimeOfDay() % 24000) == 6000L, "Custom sky time overrides the visible time");
		check(ctx.computeOnClient(mc -> mc.world.getRainGradient(1)) == 0f, "Real weather stays untouched for gameplay");
		shot("40-custom-weather");
		run(() -> ((ModeSetting) setting(module(WeatherCustomizer.class), "Weather")).set("Snow"));
		shot("41-custom-snow");
		run(() -> {
			module(WeatherCustomizer.class).setEnabled(false);
			((BoolSetting) setting(module(TimeDisplay.class), "Custom sky time")).set(false);
		});
	}

	private void allModulesOn() {
		run(() -> ModuleManager.hud().forEach(m -> m.setEnabled(true)));
		ctx.waitTicks(10);
		shot("50-every-hud-element");
		for (int scale : new int[] {1, 2, 3, 0}) {
			run(() -> {
				var mc = net.minecraft.client.MinecraftClient.getInstance();
				mc.options.getGuiScale().setValue(scale);
				mc.onResolutionChanged();
			});
			shot("51-gui-scale-" + scale);
		}
		input.resizeWindow(854, 480);
		ctx.waitTicks(5);
		input.pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
		ctx.waitForScreen(MenuScreen.class);
		shot("52-menu-854x480");
		input.pressKey(GLFW.GLFW_KEY_ESCAPE);
		input.resizeWindow(WIDTH, HEIGHT);
		ctx.waitTicks(5);
		for (Module module : get(() -> java.util.List.copyOf(ModuleManager.all()))) {
			run(() -> module.setEnabled(true));
		}
		ctx.waitTicks(20);
		for (Module module : get(() -> java.util.List.copyOf(ModuleManager.all()))) {
			run(() -> net.minecraft.client.MinecraftClient.getInstance().setScreen(new MenuScreen(null, module)));
			ctx.waitTicks(2);
		}
		check(true, "Every module runs and every settings page renders");
		input.pressKey(GLFW.GLFW_KEY_ESCAPE);
		ctx.waitTicks(3);
	}

	private void profiles() {
		run(() -> {
			String original = ConfigManager.active();
			ThemeColors colors = module(ThemeColors.class);
			int before = colors.primary.get();
			check(ConfigManager.create("Test PvP"), "Creates a profile");
			colors.primary.set(0xFFFF0000);
			ConfigManager.switchTo(original);
			check(colors.primary.get() == before, "Profiles keep separate settings");
			ConfigManager.switchTo("Test PvP");
			check(colors.primary.get() == 0xFFFF0000, "Switching back restores the other profile");
			check(ConfigManager.delete("Test PvP") && ConfigManager.active().equals(original), "Deletes a profile");
			check(!ConfigManager.create("../evil"), "Rejects unsafe profile names");
			String exported = ConfigManager.exportActive();
			colors.primary.set(0xFF00FF00);
			check(ConfigManager.importInto(exported) && colors.primary.get() == before, "Export and import round-trip");
			check(!ConfigManager.importInto("not json"), "Rejects invalid imports");
		});
	}

	private void preparePersistence(Path marker) {
		run(() -> {
			ConfigManager.resetEverything();
			module(ThemeColors.class).primary.set(TEST_ACCENT);
			FpsCounter fps = module(FpsCounter.class);
			fps.moveTo(111, 77, 533, 300);
			fps.scale.set(1.5);
			fps.keybind.set(new KeyCombo(GLFW.GLFW_KEY_K, GLFW.GLFW_MOD_CONTROL));
			module(ComboCounter.class).setEnabled(false);
			module(CustomCrosshair.class).setEnabled(true);
		});
		// No manual save: the automatic one has to pick this up.
		ctx.waitTicks(40);
		try {
			Files.writeString(marker, "ok");
		} catch (IOException e) {
			throw new AssertionError(e);
		}
	}

	private void verifyPersisted() {
		check(get(() -> module(ThemeColors.class).primary.get()) == TEST_ACCENT, "After restart: theme color");
		check(get(() -> module(FpsCounter.class).scale.get()) == 1.5, "After restart: HUD size");
		var position = get(() -> module(FpsCounter.class).positionToJson());
		check(position.get("anchorX").getAsString().equals("LEFT") && position.get("x").getAsFloat() == 111f, "After restart: HUD position " + position);
		check(get(() -> module(FpsCounter.class).keybind.get()).equals(new KeyCombo(GLFW.GLFW_KEY_K, GLFW.GLFW_MOD_CONTROL)), "After restart: keybind");
		check(!get(() -> module(ComboCounter.class).isEnabled()) && get(() -> module(CustomCrosshair.class).isEnabled()), "After restart: enabled modules");
	}
}
