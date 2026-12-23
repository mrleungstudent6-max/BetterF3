package me.treyruffy.betterf3;

import me.cominixo.betterf3.config.gui.ModConfigScreen;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;

/**
 * Used to create mod configuration in the Forge mod menu.
 */
public final class ForgeModMenu {

    private ForgeModMenu() {
        // Do nothing
    }

    /**
     * Registers BetterF3 in the mod menu.
     *
     * @param context the mod loading context
     */
    public static void registerModsPage(final ModLoadingContext context) {
        ConfigScreenHandler.ConfigScreenFactory.register(context, ModConfigScreen::new);
    }
}
