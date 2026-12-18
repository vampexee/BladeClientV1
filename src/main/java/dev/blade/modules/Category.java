package dev.blade.modules;

import dev.blade.gui.Icons;

public enum Category {
	COMBAT("Combat", Icons.SWORDS, "PvP trackers, targeting info and combat feedback"),
	MOVEMENT("Movement", Icons.WIND, "Sprint, speed, jump and direction tools"),
	VISUALS("Visuals", Icons.EYE, "Crosshair, hit effects, nametags and highlights"),
	RENDER("Render", Icons.MONITOR, "Performance, particles, weather and view options"),
	MISC("Misc", Icons.SETTINGS_2, "Profiles, keybinds, notifications and client info"),
	THEME("Theme", Icons.PALETTE, "Make the interface your own"),
	HUD("HUD Editor", Icons.LAYOUT_DASHBOARD, "Every HUD element in one place");

	public final String title;
	public final String icon;
	public final String description;

	Category(String title, String icon, String description) {
		this.title = title;
		this.icon = icon;
		this.description = description;
	}
}
