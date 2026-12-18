package dev.blade.modules.settings;

import com.google.gson.JsonElement;
import dev.blade.config.ConfigManager;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * One configurable value of a module. Settings are persisted with the active profile unless they are
 * {@link #link linked} to a value that already lives somewhere else (for example a vanilla game option).
 */
public abstract class Setting<T> {
	public final String name;
	public final String id;
	private String description = "";
	private String group = "General";
	private BooleanSupplier visible = () -> true;
	private Consumer<T> listener;
	private Supplier<T> linkGet;
	private Consumer<T> linkSet;
	protected T value;
	protected final T defaultValue;

	protected Setting(String name, T defaultValue) {
		this.name = name;
		this.id = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
		this.value = defaultValue;
		this.defaultValue = defaultValue;
	}

	public T get() {
		return linkGet != null ? linkGet.get() : value;
	}

	public void set(T newValue) {
		T sanitized = sanitize(newValue);
		if (sanitized == null || Objects.equals(sanitized, get())) {
			return;
		}
		if (linkSet != null) {
			linkSet.accept(sanitized);
		} else {
			value = sanitized;
			ConfigManager.markDirty();
		}
		if (listener != null) {
			listener.accept(sanitized);
		}
	}

	/** Returns the nearest valid value, or null to reject. */
	protected T sanitize(T newValue) {
		return newValue;
	}

	public void reset() {
		set(defaultValue);
	}

	public boolean isModified() {
		return !Objects.equals(get(), defaultValue);
	}

	public boolean isLinked() {
		return linkGet != null;
	}

	public boolean isVisible() {
		return visible.getAsBoolean();
	}

	public String description() {
		return description;
	}

	public String group() {
		return group;
	}

	public void setGroup(String group) {
		this.group = group;
	}

	/** Null when the setting holds no data (action buttons). */
	public abstract JsonElement toJson();

	public abstract void fromJson(JsonElement json);

	// Fluent configuration. The unchecked self-cast keeps call sites typed without a second type parameter.

	@SuppressWarnings("unchecked")
	public <S extends Setting<T>> S desc(String text) {
		this.description = text;
		return (S) this;
	}

	@SuppressWarnings("unchecked")
	public <S extends Setting<T>> S when(BooleanSupplier condition) {
		this.visible = condition;
		return (S) this;
	}

	@SuppressWarnings("unchecked")
	public <S extends Setting<T>> S onChange(Consumer<T> callback) {
		this.listener = callback;
		return (S) this;
	}

	@SuppressWarnings("unchecked")
	public <S extends Setting<T>> S link(Supplier<T> getter, Consumer<T> setter) {
		this.linkGet = getter;
		this.linkSet = setter;
		return (S) this;
	}
}
