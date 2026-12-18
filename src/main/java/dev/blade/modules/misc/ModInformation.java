package dev.blade.modules.misc;

import dev.blade.client.BladeClient;
import dev.blade.gui.CustomPage;
import dev.blade.gui.Icons;
import dev.blade.gui.Theme;
import dev.blade.modules.Category;
import dev.blade.modules.Module;
import dev.blade.modules.ModuleManager;
import dev.blade.utils.Fonts;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;

public final class ModInformation extends Module {
	public ModInformation() {
		super("Mod Information", "Version, environment and credits", Icons.INFO, Category.MISC);
		settingsOnly();
	}

	private static String version(String mod) {
		return FabricLoader.getInstance().getModContainer(mod).map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("Not installed");
	}

	@Override
	public CustomPage customPage() {
		String[][] rows = {
			{"BLADE", BladeClient.VERSION},
			{"Minecraft", SharedConstants.getGameVersion().name()},
			{"Fabric Loader", version("fabricloader")},
			{"Fabric API", version("fabric-api")},
			{"Java", System.getProperty("java.version")},
			{"Modules", Integer.toString(ModuleManager.all().size())},
			{"HUD elements", Integer.toString(ModuleManager.hud().size())},
			{"Interface font", "Inter, SIL Open Font License"},
			{"Icons", "Lucide, ISC License"},
		};
		return (ui, x, y, width) -> {
			ui.panel(x, y, width, rows.length * 20);
			for (int i = 0; i < rows.length; i++) {
				float cy = y + i * 20 + 10;
				if (i > 0) {
					ui.d.rect(x + 8, y + i * 20, width - 16, 0.5f, Theme.line());
				}
				ui.text(Fonts.UI, rows[i][0], x + 10, cy, 8, Theme.subText());
				ui.textRight(Fonts.UI, rows[i][1], x + width - 10, cy, 8, Theme.text());
			}
			return rows.length * 20 + 8;
		};
	}
}
