package me.treyruffy.betterf3.clothcompat.impl.builders;

import java.util.function.Function;
import net.minecraft.network.chat.Component;

/**
 * Holder for the dropdown cell description.
 */
public final class DropdownMenuBuilder {

    private DropdownMenuBuilder() {}

    /**
     * Describes the selected value of a dropdown.
     *
     * @param value  the initial value
     * @param toText turns a value into its display text
     * @param <T>    the value type
     */
    public record TopCellElementBuilder<T>(T value, Function<T, Component> toText) {
        public static <T> TopCellElementBuilder<T> of(
                final T value, final Function<String, T> toObject, final Function<T, Component> toText) {
            return new TopCellElementBuilder<>(value, toText);
        }
    }
}
