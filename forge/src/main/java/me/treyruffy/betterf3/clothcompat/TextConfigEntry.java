package me.treyruffy.betterf3.clothcompat;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/**
 * A config value that is edited in a text field.
 *
 * @param <T> the value type
 */
public abstract class TextConfigEntry<T> extends ConfigEntry<T> {

    private static final int VALID_COLOR = 0xFFE0E0E0;
    private static final int INVALID_COLOR = 0xFFFF5555;

    // Kept separately from the value so that unfinished input survives a page change or resize.
    private String text;
    private boolean valid = true;

    protected TextConfigEntry(final Component name, final T value) {
        super(name, value);
    }

    /**
     * Parses the input.
     *
     * @param input the text field content
     * @return the value, or null if the input is invalid
     */
    protected abstract T parse(String input);

    protected String format(final T value) {
        return String.valueOf(value);
    }

    protected void changed() {
        // Only needed by entries with a preview
    }

    @Override
    protected final void value(final T newValue) {
        super.value(newValue);
        this.text = this.format(newValue);
        this.valid = true;
    }

    @Override
    public final boolean valid() {
        return this.valid;
    }

    @Override
    protected void addWidgets(final ConfigEntryScreen screen, final int x, final int y, final int width) {
        final EditBox box = new EditBox(screen.textRenderer(), x, y, width, 20, this.name());
        box.setMaxLength(256);
        box.setValue(this.text == null ? this.format(this.value()) : this.text);
        box.setTextColor(this.valid ? VALID_COLOR : INVALID_COLOR);
        box.setTooltip(this.tooltip());
        box.setResponder(input -> {
            this.text = input;
            final T parsed = this.parse(input);
            this.valid = parsed != null;
            if (parsed != null) {
                super.value(parsed);
                this.changed();
            }
            box.setTextColor(this.valid ? VALID_COLOR : INVALID_COLOR);
            screen.updateSaveButton();
        });
        screen.add(box);
    }
}
