package me.treyruffy.betterf3.clothcompat;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * A paged list of config entries. It only uses vanilla widgets, so that it works without Cloth Config.
 */
public final class ConfigEntryScreen extends Screen {

    private static final int ROW_HEIGHT = 24;
    private static final int TOP = 36;
    private static final int BOTTOM = 36;
    private static final int RESET_WIDTH = 50;

    private final Screen parent;
    private final List<ConfigEntry<?>> entries;
    private final Runnable savingRunnable;
    private Button saveButton;
    private int firstEntry;

    /**
     * Instantiates a new config screen.
     *
     * @param parent         the screen to return to
     * @param title          the title
     * @param entries        the entries to show
     * @param savingRunnable called after all entries were saved
     */
    public ConfigEntryScreen(
            final Screen parent,
            final Component title,
            final List<ConfigEntry<?>> entries,
            final Runnable savingRunnable) {
        super(title);
        this.parent = parent;
        this.entries = entries;
        this.savingRunnable = savingRunnable;
    }

    Font textRenderer() {
        return Minecraft.getInstance().font;
    }

    /**
     * Adds a widget to the screen.
     *
     * @param widget the widget
     */
    public void add(final AbstractWidget widget) {
        this.addRenderableWidget(widget);
    }

    /**
     * Adds text to the screen.
     *
     * @param text     the text
     * @param x        the left position
     * @param y        the top position
     * @param maxWidth the width after which the text is cut off
     * @return the text widget
     */
    public StringWidget addText(final Component text, final int x, final int y, final int maxWidth) {
        final Font renderer = this.textRenderer();
        final Component shown = renderer.width(text) <= maxWidth
                ? text
                : Component.literal(renderer.plainSubstrByWidth(text.getString(), maxWidth - 6) + "...");
        final StringWidget widget = new StringWidget(shown, renderer);
        widget.setX(x);
        widget.setY(y);
        this.addRenderableWidget(widget);
        return widget;
    }

    @Override
    protected void init() {
        final int rows = Math.max(1, (this.height - TOP - BOTTOM) / ROW_HEIGHT);
        // Keeps the first visible entry on screen when the window is resized
        final int page = this.firstEntry / rows;
        final int pages = Math.max(1, (this.entries.size() + rows - 1) / rows);
        final int contentWidth = Math.min(420, this.width - 20);
        final int left = (this.width - contentWidth) / 2;
        final int controlWidth = 110;
        final int controlX = left + contentWidth - controlWidth - RESET_WIDTH - 4;

        final Component heading = pages == 1
                ? this.title
                : Component.empty().append(this.title).append(" (" + (page + 1) + "/" + pages + ")");
        final int headingWidth = Math.min(this.width, this.textRenderer().width(heading));
        this.addText(heading, (this.width - headingWidth) / 2, 14, this.width);

        for (int row = 0; row < rows && page * rows + row < this.entries.size(); row++) {
            final ConfigEntry<?> entry = this.entries.get(page * rows + row);
            final int y = TOP + row * ROW_HEIGHT;
            this.addText(entry.name(), left, y + 6, controlX - left - 24);
            entry.addWidgets(this, controlX, y, controlWidth);
            this.add(Button.builder(Component.translatable("controls.reset"), button -> {
                        entry.reset();
                        this.rebuildWidgets();
                    })
                    .bounds(left + contentWidth - RESET_WIDTH, y, RESET_WIDTH, 20)
                    .build());
        }

        final int buttonY = this.height - 28;
        final Button previous = Button.builder(Component.literal("<"), button -> this.openPage((page - 1) * rows))
                .bounds(this.width / 2 - 154, buttonY, 20, 20)
                .build();
        previous.active = page > 0;
        this.add(previous);
        this.add(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose())
                .bounds(this.width / 2 - 130, buttonY, 128, 20)
                .build());
        this.saveButton = Button.builder(CommonComponents.GUI_DONE, button -> this.save())
                .bounds(this.width / 2 + 2, buttonY, 128, 20)
                .build();
        this.add(this.saveButton);
        final Button next = Button.builder(Component.literal(">"), button -> this.openPage((page + 1) * rows))
                .bounds(this.width / 2 + 134, buttonY, 20, 20)
                .build();
        next.active = page < pages - 1;
        this.add(next);
        this.updateSaveButton();
    }

    private void openPage(final int first) {
        this.firstEntry = first;
        this.rebuildWidgets();
    }

    /**
     * Only allows saving when every entry is valid.
     */
    void updateSaveButton() {
        this.saveButton.active = this.entries.stream().allMatch(ConfigEntry::valid);
    }

    private void save() {
        this.entries.forEach(ConfigEntry::save);
        this.savingRunnable.run();
        this.onClose();
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(this.parent);
    }
}
