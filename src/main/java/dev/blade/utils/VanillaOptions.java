package dev.blade.utils;

import dev.blade.modules.settings.BoolSetting;
import dev.blade.modules.settings.ModeSetting;
import dev.blade.modules.settings.NumberSetting;
import java.util.function.Function;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;

/** Binds settings to the game's own options, which stay the single source of truth. */
public final class VanillaOptions {
	private static boolean dirty;

	private VanillaOptions() {
	}

	// Looked up on use: the options do not exist yet while mods are being initialised.
	private static <T> SimpleOption<T> option(Function<GameOptions, SimpleOption<T>> getter) {
		return getter.apply(MinecraftClient.getInstance().options);
	}

	public static BoolSetting bool(BoolSetting setting, Function<GameOptions, SimpleOption<Boolean>> getter) {
		return setting.link(() -> option(getter).getValue(), v -> {
			option(getter).setValue(v);
			markDirty();
		});
	}

	public static NumberSetting integer(NumberSetting setting, Function<GameOptions, SimpleOption<Integer>> getter) {
		return setting.link(() -> option(getter).getValue().doubleValue(), v -> {
			option(getter).setValue(v.intValue());
			markDirty();
		});
	}

	/** For 0..1 style options shown as percentages. */
	public static NumberSetting percent(NumberSetting setting, Function<GameOptions, SimpleOption<Double>> getter) {
		return setting.link(() -> option(getter).getValue() * 100, v -> {
			option(getter).setValue(v / 100);
			markDirty();
		});
	}

	public static <E extends Enum<E>> ModeSetting mode(ModeSetting setting, Class<E> type, Function<GameOptions, SimpleOption<E>> getter) {
		E[] values = type.getEnumConstants();
		return setting.link(() -> setting.options.get(option(getter).getValue().ordinal()), v -> {
			option(getter).setValue(values[setting.options.indexOf(v)]);
			markDirty();
		});
	}

	public static void markDirty() {
		dirty = true;
	}

	/** Writes options.txt once after editing instead of on every slider step. */
	public static void flush() {
		if (dirty) {
			dirty = false;
			MinecraftClient.getInstance().options.write();
		}
	}
}
