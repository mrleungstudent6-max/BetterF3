package me.treyruffy.betterf3.clothcompat;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/**
 * One editable config value.
 *
 * @param <T> the value type
 */
public abstract class ConfigEntry<T> {

    private final Component name;
    private T value;
    private T defaultValue;
    private Component tooltip;
    private Consumer<T> saveConsumer = newValue -> {};

    protected ConfigEntry(final Component name, final T value) {
        this.name = name;
        this.value = value;
        this.defaultValue = value;
    }

    public final Component name() {
        return this.name;
    }

    public final T value() {
        return this.value;
    }

    protected void value(final T newValue) {
        this.value = newValue;
    }

    /**
     * Resets the entry to its default value.
     */
    public final void reset() {
        this.value(this.defaultValue);
    }

    /**
     * Whether the current input can be saved.
     *
     * @return true if the input is valid
     */
    public boolean valid() {
        return true;
    }

    final void save() {
        this.saveConsumer.accept(this.value);
    }

    protected final Tooltip tooltip() {
        return this.tooltip == null ? null : Tooltip.create(this.tooltip);
    }

    /**
     * Adds the widgets that edit this entry.
     *
     * @param screen the screen to add widgets to
     * @param x      the left position
     * @param y      the top position
     * @param width  the available width
     */
    protected abstract void addWidgets(ConfigEntryScreen screen, int x, int y, int width);

    /**
     * Shared builder methods.
     *
     * @param <T> the value type
     * @param <E> the entry type
     * @param <B> the builder type
     */
    public abstract static class Builder<T, E extends ConfigEntry<T>, B extends Builder<T, E, B>> {
        protected final E entry;

        protected Builder(final E entry) {
            this.entry = entry;
        }

        @SuppressWarnings("unchecked")
        protected final B self() {
            return (B) this;
        }

        public final B setDefaultValue(final T value) {
            ((ConfigEntry<T>) this.entry).defaultValue = value;
            return this.self();
        }

        public final B setTooltip(final Component component) {
            ((ConfigEntry<T>) this.entry).tooltip = component;
            return this.self();
        }

        public final B setSaveConsumer(final Consumer<T> consumer) {
            ((ConfigEntry<T>) this.entry).saveConsumer = consumer;
            return this.self();
        }

        public final E build() {
            return this.entry;
        }
    }
}
