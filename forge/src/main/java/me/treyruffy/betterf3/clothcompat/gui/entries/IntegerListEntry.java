package me.treyruffy.betterf3.clothcompat.gui.entries;

import me.treyruffy.betterf3.clothcompat.ConfigEntry;
import me.treyruffy.betterf3.clothcompat.TextConfigEntry;
import net.minecraft.network.chat.Component;

/**
 * A whole number field.
 */
public final class IntegerListEntry extends TextConfigEntry<Integer> {

    public IntegerListEntry(final Component name, final int value) {
        super(name, value);
    }

    @Override
    protected Integer parse(final String input) {
        try {
            return Integer.valueOf(input.trim());
        } catch (final NumberFormatException ex) {
            return null;
        }
    }

    /**
     * Builds the entry.
     */
    public static final class Builder extends ConfigEntry.Builder<Integer, IntegerListEntry, Builder> {
        public Builder(final IntegerListEntry entry) {
            super(entry);
        }
    }
}
