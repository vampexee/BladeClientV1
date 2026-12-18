package dev.blade.hud.elements;

import dev.blade.gui.Icons;
import dev.blade.hud.TextHud;
import dev.blade.modules.Category;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.tracker.SessionTracker;
import java.util.List;
import net.minecraft.client.network.ServerInfo;

public final class ServerInformation extends TextHud {
	private final BoolSetting address = add(new BoolSetting("Show address", true).desc("Turn off while streaming to keep it private"));
	private final BoolSetting players = add(new BoolSetting("Show players", true));
	private final BoolSetting time = add(new BoolSetting("Show time on server", false));
	private final BoolSetting brand = add(new BoolSetting("Show server software", false));

	public ServerInformation() {
		super("Server Information", "Address, player count and time connected", Icons.SERVER, AnchorX.LEFT, AnchorY.TOP, 6, 139, Category.HUD);
		textAppearance();
	}

	@Override
	protected void rows(List<Row> out, boolean preview) {
		if (address.on()) {
			ServerInfo info = mc.getCurrentServerEntry();
			out.add(new Row("Server", info != null ? info.address : mc.isInSingleplayer() || mc.world == null ? "Singleplayer" : "Multiplayer"));
		}
		if (players.on()) {
			out.add(new Row("Players", Integer.toString(mc.getNetworkHandler() == null ? 1 : mc.getNetworkHandler().getListedPlayerListEntries().size())));
		}
		if (time.on()) {
			out.add(new Row("Connected", SessionTracker.serverTime()));
		}
		if (brand.on()) {
			String name = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getBrand();
			out.add(new Row("Software", name == null ? "Unknown" : name));
		}
	}
}
