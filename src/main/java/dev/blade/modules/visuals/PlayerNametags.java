package dev.blade.modules.visuals;

import dev.blade.gui.Icons;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.NumberSetting;
import dev.blade.tracker.CombatTracker;
import dev.blade.utils.Colors;
import java.util.Locale;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

/** Adds details to nametags the game already shows. Hidden and sneaking names keep their vanilla rules. */
public final class PlayerNametags extends Module {
	private final BoolSetting health = add(new BoolSetting("Show health", true));
	private final BoolSetting ping = add(new BoolSetting("Show ping", false));
	private final BoolSetting distance = add(new BoolSetting("Show distance", false));
	private final BoolSetting pops = add(new BoolSetting("Show totem pops", true));
	public final NumberSetting scale = add(new NumberSetting("Nametag scale", 1, 0.5, 2, 0.05, "x").desc("Applies to every nametag"));
	public final NumberSetting background = add(new NumberSetting("Background opacity", 25, 0, 100, 1, "%").desc("Applies to every nametag"));

	public PlayerNametags() {
		super("Player Nametags", "Health, ping and distance on visible nametags", Icons.TAG, Category.VISUALS);
	}

	public Text decorate(PlayerEntity player, Text name) {
		MutableText text = Text.empty();
		if (ping.on() && mc.getNetworkHandler() != null) {
			PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
			if (entry != null) {
				text.append(part(entry.getLatency() + "ms ", 0x9CA3AF));
			}
		}
		text.append(name);
		if (health.on()) {
			float hp = player.getHealth() + player.getAbsorptionAmount();
			text.append(part(String.format(Locale.ROOT, " %.1f❤", hp), Colors.health(hp / player.getMaxHealth()) & 0xFFFFFF));
		}
		if (distance.on() && mc.player != null) {
			text.append(part(" " + Math.round(mc.player.distanceTo(player)) + "m", 0x9CA3AF));
		}
		int popped = CombatTracker.pops(player);
		if (pops.on() && popped > 0) {
			text.append(part(" -" + popped, 0xFBBF24));
		}
		return text;
	}

	private static Text part(String text, int rgb) {
		return Text.literal(text).withColor(rgb);
	}
}
