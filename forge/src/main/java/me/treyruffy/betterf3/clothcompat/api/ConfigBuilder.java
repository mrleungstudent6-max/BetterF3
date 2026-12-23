package me.treyruffy.betterf3.clothcompat.api;

import java.util.ArrayList;
import java.util.List;
import me.treyruffy.betterf3.clothcompat.ConfigEntry;
import me.treyruffy.betterf3.clothcompat.ConfigEntryScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Builds a config screen.
 */
public final class ConfigBuilder {

    private final List<ConfigEntry<?>> entries = new ArrayList<>();
    private Screen parent;
    private Component title = Component.translatable("config.betterf3.title.config");
    private Runnable savingRunnable = () -> {};

    private ConfigBuilder() {}

    public static ConfigBuilder create() {
        return new ConfigBuilder();
    }

    public ConfigBuilder setParentScreen(final Screen screen) {
        this.parent = screen;
        return this;
    }

    public ConfigBuilder setTitle(final Component component) {
        this.title = component;
        return this;
    }

    public ConfigBuilder setSavingRunnable(final Runnable runnable) {
        this.savingRunnable = runnable;
        return this;
    }

    public ConfigBuilder transparentBackground() {
        return this;
    }

    public ConfigEntryBuilder entryBuilder() {
        return new ConfigEntryBuilder();
    }

    /**
     * BetterF3 only ever uses one category per screen, so all categories share one list.
     *
     * @param name the category name
     * @return the category
     */
    public ConfigCategory getOrCreateCategory(final Component name) {
        return new ConfigCategory(this.entries);
    }

    public Screen build() {
        return new ConfigEntryScreen(this.parent, this.title, this.entries, this.savingRunnable);
    }
}
