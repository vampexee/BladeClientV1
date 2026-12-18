package dev.blade.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.blade.client.BladeClient;
import dev.blade.hud.HudModule;
import dev.blade.modules.Module;
import dev.blade.modules.ModuleManager;
import dev.blade.modules.settings.Setting;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Profile storage under {@code config/blade/}. Each profile is one JSON file; {@code client.json} remembers the
 * active one. Changes mark the config dirty and are flushed shortly after, so dragging a slider does not hit the disk.
 */
public final class ConfigManager {
	public static final String DEFAULT = "Default";
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("blade");
	private static final Path PROFILES = DIR.resolve("profiles");
	private static final Path CLIENT_FILE = DIR.resolve("client.json");
	private static final long SAVE_DELAY_MS = 1000;

	private static String active = DEFAULT;
	private static boolean loading = true;
	private static long dirtySince;
	private static List<String> cachedList;

	private ConfigManager() {
	}

	public static Path directory() {
		return DIR;
	}

	public static void init() {
		try {
			Files.createDirectories(PROFILES);
			if (Files.exists(CLIENT_FILE)) {
				String stored = JsonParser.parseString(Files.readString(CLIENT_FILE)).getAsJsonObject().get("profile").getAsString();
				if (isValidName(stored)) {
					active = stored;
				}
			}
		} catch (Exception e) {
			BladeClient.LOGGER.warn("Could not read {}, using the default profile", CLIENT_FILE, e);
		}
		loadActive();
	}

	private static void loadActive() {
		loading = true;
		Path file = file(active);
		try {
			resetEverything();
			if (Files.exists(file)) {
				try {
					apply(JsonParser.parseString(Files.readString(file)).getAsJsonObject());
				} catch (Exception e) {
					BladeClient.LOGGER.error("Profile {} is unreadable; keeping a copy and starting from defaults", file, e);
					backUp(file);
				}
			}
		} finally {
			loading = false;
			dirtySince = 0;
		}
		if (!Files.exists(file)) {
			save();
		}
	}

	private static void backUp(Path file) {
		try {
			Files.copy(file, file.resolveSibling(file.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			BladeClient.LOGGER.error("Could not back up {}", file, e);
		}
	}

	public static void resetEverything() {
		ModuleManager.all().forEach(Module::resetAll);
		ModuleManager.hud().forEach(HudModule::resetPosition);
	}

	private static void apply(JsonObject root) {
		JsonObject modules = root.getAsJsonObject("modules");
		for (Module module : ModuleManager.all()) {
			if (!modules.has(module.id)) {
				continue;
			}
			JsonObject json = modules.getAsJsonObject(module.id);
			if (json.has("key")) {
				readSetting(module, module.keybind, json.get("key"));
			}
			JsonObject settings = json.getAsJsonObject("settings");
			for (Setting<?> setting : module.settings()) {
				if (!setting.isLinked() && settings != null && settings.has(setting.id)) {
					readSetting(module, setting, settings.get(setting.id));
				}
			}
			if (module instanceof HudModule hud && json.has("position")) {
				try {
					hud.positionFromJson(json.getAsJsonObject("position"));
				} catch (RuntimeException e) {
					BladeClient.LOGGER.warn("Ignoring invalid position of {}", module.id, e);
				}
			}
			if (json.has("enabled")) {
				module.setEnabled(json.get("enabled").getAsBoolean());
			}
		}
	}

	private static void readSetting(Module module, Setting<?> setting, JsonElement json) {
		try {
			setting.fromJson(json);
		} catch (RuntimeException e) {
			// One bad value must not discard the rest of the profile.
			BladeClient.LOGGER.warn("Ignoring invalid value for {}.{}: {}", module.id, setting.id, json);
		}
	}

	private static JsonObject serialize() {
		JsonObject modules = new JsonObject();
		for (Module module : ModuleManager.all()) {
			JsonObject json = new JsonObject();
			if (module.isToggleable()) {
				json.addProperty("enabled", module.isEnabled());
				json.add("key", module.keybind.toJson());
			}
			JsonObject settings = new JsonObject();
			for (Setting<?> setting : module.settings()) {
				JsonElement value = setting.isLinked() ? null : setting.toJson();
				if (value != null) {
					settings.add(setting.id, value);
				}
			}
			json.add("settings", settings);
			if (module instanceof HudModule hud) {
				json.add("position", hud.positionToJson());
			}
			modules.add(module.id, json);
		}
		JsonObject root = new JsonObject();
		root.addProperty("version", 1);
		root.add("modules", modules);
		return root;
	}

	public static void markDirty() {
		if (!loading && dirtySince == 0) {
			dirtySince = System.currentTimeMillis();
		}
	}

	public static void tick() {
		if (dirtySince != 0 && System.currentTimeMillis() - dirtySince > SAVE_DELAY_MS) {
			save();
		}
	}

	/** Writes pending changes immediately. */
	public static void flush() {
		if (dirtySince != 0) {
			save();
		}
	}

	private static void save() {
		dirtySince = 0;
		write(file(active), serialize());
		JsonObject client = new JsonObject();
		client.addProperty("profile", active);
		write(CLIENT_FILE, client);
		cachedList = null;
	}

	/** Write-then-rename, so a crash mid-save cannot leave a truncated profile behind. */
	private static void write(Path target, JsonObject json) {
		try {
			Files.createDirectories(target.getParent());
			Path temp = target.resolveSibling(target.getFileName() + ".tmp");
			Files.writeString(temp, GSON.toJson(json), StandardCharsets.UTF_8);
			Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			BladeClient.LOGGER.error("Could not save {}", target, e);
		}
	}

	// Profiles

	public static String active() {
		return active;
	}

	public static List<String> profiles() {
		if (cachedList == null) {
			List<String> names = new ArrayList<>();
			try (Stream<Path> files = Files.list(PROFILES)) {
				files.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".json"))
					.map(n -> n.substring(0, n.length() - 5)).filter(ConfigManager::isValidName)
					.sorted(String.CASE_INSENSITIVE_ORDER).forEach(names::add);
			} catch (IOException e) {
				BladeClient.LOGGER.error("Could not list profiles", e);
			}
			if (!names.contains(active)) {
				names.addFirst(active);
			}
			cachedList = List.copyOf(names);
		}
		return cachedList;
	}

	public static boolean isValidName(String name) {
		return name.matches("[A-Za-z0-9][A-Za-z0-9 _-]{0,23}") && name.equals(name.strip())
			&& !name.matches("(?i)(con|prn|aux|nul|com\\d|lpt\\d)");
	}

	public static boolean exists(String name) {
		return profiles().stream().anyMatch(name::equalsIgnoreCase);
	}

	public static void switchTo(String name) {
		if (name.equals(active) || !profiles().contains(name)) {
			return;
		}
		save();
		active = name;
		loadActive();
		save();
	}

	/** Creates a profile from the current settings and makes it active. */
	public static boolean create(String name) {
		if (!isValidName(name) || exists(name)) {
			return false;
		}
		save();
		active = name;
		save();
		return true;
	}

	public static boolean delete(String name) {
		if (profiles().size() <= 1 || !profiles().contains(name)) {
			return false;
		}
		if (name.equals(active)) {
			switchTo(profiles().stream().filter(p -> !p.equals(name)).findFirst().orElseThrow());
		}
		try {
			Files.deleteIfExists(file(name));
			return true;
		} catch (IOException e) {
			BladeClient.LOGGER.error("Could not delete profile {}", name, e);
			return false;
		} finally {
			cachedList = null;
		}
	}

	public static String exportActive() {
		return GSON.toJson(serialize());
	}

	/** Applies exported JSON to the active profile. Returns false and changes nothing if the text is not a profile. */
	public static boolean importInto(String text) {
		JsonObject backup = serialize();
		try {
			JsonObject root = JsonParser.parseString(text).getAsJsonObject();
			if (!root.has("modules") || !root.get("modules").isJsonObject()) {
				return false;
			}
			apply(root);
		} catch (RuntimeException e) {
			apply(backup);
			return false;
		}
		save();
		return true;
	}

	private static Path file(String name) {
		return PROFILES.resolve(name + ".json");
	}
}
