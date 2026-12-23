package me.treyruffy.betterf3.clothcompat.api;

import me.treyruffy.betterf3.clothcompat.gui.entries.BooleanListEntry;
import me.treyruffy.betterf3.clothcompat.gui.entries.ColorEntry;
import me.treyruffy.betterf3.clothcompat.gui.entries.DoubleListEntry;
import me.treyruffy.betterf3.clothcompat.gui.entries.DropdownBoxEntry;
import me.treyruffy.betterf3.clothcompat.gui.entries.IntegerListEntry;
import me.treyruffy.betterf3.clothcompat.gui.entries.StringListEntry;
import me.treyruffy.betterf3.clothcompat.impl.builders.DropdownMenuBuilder;
import net.minecraft.network.chat.Component;

/**
 * Creates config entries.
 */
public final class ConfigEntryBuilder {

    ConfigEntryBuilder() {}

    public BooleanListEntry.Builder startBooleanToggle(final Component name, final boolean value) {
        return new BooleanListEntry.Builder(new BooleanListEntry(name, value));
    }

    public ColorEntry.Builder startColorField(final Component name, final int value) {
        return new ColorEntry.Builder(new ColorEntry(name, value));
    }

    public DoubleListEntry.Builder startDoubleField(final Component name, final double value) {
        return new DoubleListEntry.Builder(new DoubleListEntry(name, value));
    }

    public IntegerListEntry.Builder startIntField(final Component name, final int value) {
        return new IntegerListEntry.Builder(new IntegerListEntry(name, value));
    }

    public StringListEntry.Builder startStrField(final Component name, final String value) {
        return new StringListEntry.Builder(new StringListEntry(name, value));
    }

    public <T> DropdownBoxEntry.Builder<T> startDropdownMenu(
            final Component name, final DropdownMenuBuilder.TopCellElementBuilder<T> cell) {
        return new DropdownBoxEntry.Builder<>(new DropdownBoxEntry<>(name, cell.value(), cell.toText()));
    }
}
