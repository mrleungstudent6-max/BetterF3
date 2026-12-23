package me.treyruffy.betterf3.clothcompat.gui.entries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import me.treyruffy.betterf3.clothcompat.ConfigEntry;
import me.treyruffy.betterf3.clothcompat.ConfigEntryScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/**
 * Selects one value of a list, with buttons to go backward and forward.
 *
 * @param <T> the value type
 */
public final class DropdownBoxEntry<T> extends ConfigEntry<T> {

    private final Function<T, Component> toText;
    private List<T> selections = List.of();

    public DropdownBoxEntry(final Component name, final T value, final Function<T, Component> toText) {
        super(name, value);
        this.toText = toText;
    }

    private void move(final int step) {
        if (!this.selections.isEmpty()) {
            // An initial value that is not in the list has index -1
            final int index = Math.max(this.selections.indexOf(this.value()), step > 0 ? -1 : 0);
            this.value(this.selections.get(Math.floorMod(index + step, this.selections.size())));
        }
    }

    @Override
    protected void addWidgets(final ConfigEntryScreen screen, final int x, final int y, final int width) {
        final Button current = Button.builder(this.toText.apply(this.value()), button -> {
                    this.move(1);
                    button.setMessage(this.toText.apply(this.value()));
                })
                .bounds(x + 20, y, width - 40, 20)
                .tooltip(this.tooltip())
                .build();
        screen.add(Button.builder(Component.literal("<"), button -> {
                    this.move(-1);
                    current.setMessage(this.toText.apply(this.value()));
                })
                .bounds(x, y, 20, 20)
                .build());
        screen.add(current);
        screen.add(Button.builder(Component.literal(">"), button -> {
                    this.move(1);
                    current.setMessage(this.toText.apply(this.value()));
                })
                .bounds(x + width - 20, y, 20, 20)
                .build());
    }

    /**
     * Builds the entry.
     *
     * @param <T> the value type
     */
    public static final class Builder<T> extends ConfigEntry.Builder<T, DropdownBoxEntry<T>, Builder<T>> {
        public Builder(final DropdownBoxEntry<T> entry) {
            super(entry);
        }

        public Builder<T> setSelections(final Iterable<T> values) {
            final List<T> list = new ArrayList<>();
            values.forEach(list::add);
            this.entry.selections = list;
            return this;
        }
    }
}
