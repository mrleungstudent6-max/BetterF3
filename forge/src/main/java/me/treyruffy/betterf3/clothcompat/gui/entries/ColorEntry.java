package me.treyruffy.betterf3.clothcompat.gui.entries;

import java.util.Locale;
import me.treyruffy.betterf3.clothcompat.ConfigEntry;
import me.treyruffy.betterf3.clothcompat.ConfigEntryScreen;
import me.treyruffy.betterf3.clothcompat.TextConfigEntry;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.network.chat.Component;

/**
 * A hexadecimal color field with a preview.
 */
public final class ColorEntry extends TextConfigEntry<Integer> {

    private boolean alpha;
    private StringWidget preview;

    public ColorEntry(final Component name, final int value) {
        super(name, value);
    }

    @Override
    protected Integer parse(final String input) {
        final String digits = input.trim().replaceFirst("^#", "");
        if (!digits.matches(this.alpha ? "[0-9a-fA-F]{8}" : "[0-9a-fA-F]{6}")) {
            return null;
        }
        return Integer.parseUnsignedInt(digits, 16);
    }

    @Override
    protected String format(final Integer value) {
        return this.alpha
                ? String.format(Locale.ROOT, "#%08X", value)
                : String.format(Locale.ROOT, "#%06X", value & 0xFFFFFF);
    }

    private Component block() {
        return Component.literal("\u2588\u2588").withColor(this.value() & 0xFFFFFF);
    }

    @Override
    protected void changed() {
        this.preview.setMessage(this.block());
    }

    @Override
    protected void addWidgets(final ConfigEntryScreen screen, final int x, final int y, final int width) {
        this.preview = screen.addText(this.block(), x - 22, y + 6, 22);
        super.addWidgets(screen, x, y, width);
    }

    /**
     * Builds the entry.
     */
    public static final class Builder extends ConfigEntry.Builder<Integer, ColorEntry, Builder> {
        public Builder(final ColorEntry entry) {
            super(entry);
        }

        public Builder setAlphaMode(final boolean value) {
            this.entry.alpha = value;
            return this;
        }
    }
}
