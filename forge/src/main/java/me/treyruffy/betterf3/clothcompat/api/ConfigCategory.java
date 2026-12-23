package me.treyruffy.betterf3.clothcompat.api;

import java.util.List;
import me.treyruffy.betterf3.clothcompat.ConfigEntry;

/**
 * A group of config entries.
 */
public final class ConfigCategory {

    private final List<ConfigEntry<?>> entries;

    ConfigCategory(final List<ConfigEntry<?>> entries) {
        this.entries = entries;
    }

    public ConfigCategory addEntry(final ConfigEntry<?> entry) {
        this.entries.add(entry);
        return this;
    }
}
