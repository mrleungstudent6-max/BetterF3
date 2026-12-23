package me.treyruffy.betterf3.clothcompat.gui.entries;

import me.treyruffy.betterf3.clothcompat.ConfigEntry;
import me.treyruffy.betterf3.clothcompat.TextConfigEntry;
import net.minecraft.network.chat.Component;

/**
 * A decimal number field.
 */
public final class DoubleListEntry extends TextConfigEntry<Double> {

    private double min = Double.NEGATIVE_INFINITY;
    private double max = Double.POSITIVE_INFINITY;

    public DoubleListEntry(final Component name, final double value) {
        super(name, value);
    }

    @Override
    protected Double parse(final String input) {
        try {
            final double parsed = Double.parseDouble(input.trim());
            return parsed >= this.min && parsed <= this.max ? parsed : null;
        } catch (final NumberFormatException ex) {
            return null;
        }
    }

    /**
     * Builds the entry.
     */
    public static final class Builder extends ConfigEntry.Builder<Double, DoubleListEntry, Builder> {
        public Builder(final DoubleListEntry entry) {
            super(entry);
        }

        // Cloth Config accepts an int literal here
        public Builder setDefaultValue(final double value) {
            return this.setDefaultValue(Double.valueOf(value));
        }

        public Builder setMin(final double value) {
            this.entry.min = value;
            return this;
        }

        public Builder setMax(final double value) {
            this.entry.max = value;
            return this;
        }
    }
}
