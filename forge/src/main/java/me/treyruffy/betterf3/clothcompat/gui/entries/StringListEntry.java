package me.treyruffy.betterf3.clothcompat.gui.entries;

import me.treyruffy.betterf3.clothcompat.ConfigEntry;
import me.treyruffy.betterf3.clothcompat.TextConfigEntry;
import net.minecraft.network.chat.Component;

/**
 * A text field.
 */
public final class StringListEntry extends TextConfigEntry<String> {

    public StringListEntry(final Component name, final String value) {
        super(name, value);
    }

    @Override
    protected String parse(final String input) {
        return input;
    }

    /**
     * Builds the entry.
     */
    public static final class Builder extends ConfigEntry.Builder<String, StringListEntry, Builder> {
        public Builder(final StringListEntry entry) {
            super(entry);
        }
    }
}
