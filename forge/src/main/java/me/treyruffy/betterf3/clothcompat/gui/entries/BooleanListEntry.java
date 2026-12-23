package me.treyruffy.betterf3.clothcompat.gui.entries;

import me.treyruffy.betterf3.clothcompat.ConfigEntry;
import me.treyruffy.betterf3.clothcompat.ConfigEntryScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * A yes/no toggle.
 */
public final class BooleanListEntry extends ConfigEntry<Boolean> {

    public BooleanListEntry(final Component name, final boolean value) {
        super(name, value);
    }

    private Component text() {
        return this.value() ? CommonComponents.GUI_YES : CommonComponents.GUI_NO;
    }

    @Override
    protected void addWidgets(final ConfigEntryScreen screen, final int x, final int y, final int width) {
        screen.add(Button.builder(this.text(), button -> {
                    this.value(!this.value());
                    button.setMessage(this.text());
                })
                .bounds(x, y, width, 20)
                .tooltip(this.tooltip())
                .build());
    }

    /**
     * Builds the entry.
     */
    public static final class Builder extends ConfigEntry.Builder<Boolean, BooleanListEntry, Builder> {
        public Builder(final BooleanListEntry entry) {
            super(entry);
        }
    }
}
