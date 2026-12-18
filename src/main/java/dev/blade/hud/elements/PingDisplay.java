package dev.blade.hud.elements;

import dev.blade.gui.Icons;
import dev.blade.hud.TextHud;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import java.util.List;
import net.minecraft.client.network.PlayerListEntry;

public final class PingDisplay extends TextHud {
	private final BoolSetting colored = add(new BoolSetting("Color by latency", true).desc("Green below 80 ms, red above 180 ms"));

	public PingDisplay() {
		super("Ping Display", "Latency to the current server", Icons.WIFI, AnchorX.LEFT, AnchorY.TOP, 6, 44, Category.HUD);
		textAppearance();
		enabledByDefault();
	}

	public static int ping() {
		if (mc.player == null || mc.getNetworkHandler() == null) {
			return -1;
		}
		PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
		return entry == null ? -1 : entry.getLatency();
	}

	@Override
	protected void rows(List<Row> out, boolean preview) {
		int ping = ping();
		int color = !colored.on() || ping < 0 ? 0 : ping < 80 ? 0xFF34D399 : ping < 180 ? 0xFFFBBF24 : 0xFFF87171;
		out.add(new Row("Ping", ping < 0 ? "–" : ping + " ms", color));
	}
}
