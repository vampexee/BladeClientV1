package dev.blade.modules;

import dev.blade.hud.HudModule;
import dev.blade.hud.elements.BiomeDisplay;
import dev.blade.hud.elements.Clock;
import dev.blade.hud.elements.Coordinates;
import dev.blade.hud.elements.DirectionHud;
import dev.blade.hud.elements.FpsCounter;
import dev.blade.hud.elements.Keystrokes;
import dev.blade.hud.elements.PingDisplay;
import dev.blade.hud.elements.ServerInformation;
import dev.blade.hud.elements.SessionStatistics;
import dev.blade.modules.combat.ArmorStatus;
import dev.blade.modules.combat.AttackIndicatorHud;
import dev.blade.modules.combat.CombatNotifications;
import dev.blade.modules.combat.ComboCounter;
import dev.blade.modules.combat.CpsCounter;
import dev.blade.modules.combat.HitCounter;
import dev.blade.modules.combat.PotionStatus;
import dev.blade.modules.combat.ProjectileInfo;
import dev.blade.modules.combat.TargetHud;
import dev.blade.modules.combat.TotemCounter;
import dev.blade.modules.misc.ConfigProfiles;
import dev.blade.modules.misc.GuiAnimationSettings;
import dev.blade.modules.misc.HudEditorSettings;
import dev.blade.modules.misc.KeybindManager;
import dev.blade.modules.misc.ModInformation;
import dev.blade.modules.misc.ModuleConfiguration;
import dev.blade.modules.misc.NotificationSettings;
import dev.blade.modules.misc.ResetSettings;
import dev.blade.modules.misc.ThemeColors;
import dev.blade.modules.misc.ThemeLayout;
import dev.blade.modules.misc.ThemePresets;
import dev.blade.modules.movement.JumpStatistics;
import dev.blade.modules.movement.KeybindCustomization;
import dev.blade.modules.movement.MovementInformation;
import dev.blade.modules.movement.SpeedDisplay;
import dev.blade.modules.movement.SprintDisplay;
import dev.blade.modules.render.CustomParticles;
import dev.blade.modules.render.FpsOptimization;
import dev.blade.modules.render.GuiScaleOptions;
import dev.blade.modules.render.TimeDisplay;
import dev.blade.modules.render.ViewBobbing;
import dev.blade.modules.render.VisualPerformance;
import dev.blade.modules.render.WeatherCustomizer;
import dev.blade.modules.visuals.CustomCrosshair;
import dev.blade.modules.visuals.CustomHudColors;
import dev.blade.modules.visuals.DamageIndicators;
import dev.blade.modules.visuals.EntityHighlight;
import dev.blade.modules.visuals.HitColor;
import dev.blade.modules.visuals.PlayerNametags;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Registry of all modules. New modules only need a line in {@link #init}. */
public final class ModuleManager {
	private static final List<Module> MODULES = new ArrayList<>();
	private static final List<HudModule> HUD = new ArrayList<>();
	private static final Map<Class<?>, Module> BY_CLASS = new HashMap<>();

	private ModuleManager() {
	}

	public static void init() {
		// Theme and shared settings first: other modules read them.
		register(new ThemePresets());
		register(new ThemeColors());
		register(new ThemeLayout());
		register(new HudEditorSettings());
		// Combat
		register(new CpsCounter());
		register(new HitCounter());
		register(new ComboCounter());
		register(new TargetHud());
		register(new ArmorStatus());
		register(new PotionStatus());
		register(new CustomCrosshair());
		register(new AttackIndicatorHud());
		register(new TotemCounter());
		register(new CombatNotifications());
		register(new ProjectileInfo());
		// Movement
		register(new SprintDisplay());
		register(new SpeedDisplay());
		register(new JumpStatistics());
		register(new MovementInformation());
		register(new DirectionHud());
		register(new KeybindCustomization());
		// Visuals
		register(new HitColor());
		register(new DamageIndicators());
		register(new PlayerNametags());
		register(new CustomHudColors());
		register(new EntityHighlight());
		// Render
		register(new FpsOptimization());
		register(new CustomParticles());
		register(new ViewBobbing());
		register(new WeatherCustomizer());
		register(new TimeDisplay());
		register(new GuiScaleOptions());
		register(new VisualPerformance());
		// HUD only
		register(new FpsCounter());
		register(new PingDisplay());
		register(new Coordinates());
		register(new Keystrokes());
		register(new Clock());
		register(new BiomeDisplay());
		register(new ServerInformation());
		register(new SessionStatistics());
		// Misc
		register(new ModuleConfiguration());
		register(new KeybindManager());
		register(new ConfigProfiles());
		register(new ResetSettings());
		register(new NotificationSettings());
		register(new GuiAnimationSettings());
		register(new ModInformation());
	}

	private static void register(Module module) {
		for (Module other : MODULES) {
			if (other.id.equals(module.id)) {
				throw new IllegalStateException("Duplicate module id " + module.id);
			}
		}
		MODULES.add(module);
		BY_CLASS.put(module.getClass(), module);
		if (module instanceof HudModule hud) {
			HUD.add(hud);
		}
	}

	public static List<Module> all() {
		return Collections.unmodifiableList(MODULES);
	}

	public static List<HudModule> hud() {
		return Collections.unmodifiableList(HUD);
	}

	public static <T extends Module> T get(Class<T> type) {
		return type.cast(BY_CLASS.get(type));
	}

	public static List<Module> in(Category category) {
		return MODULES.stream().filter(m -> m.categories.contains(category)).toList();
	}
}
