package me.cominixo.betterf3.mixin;

import static me.cominixo.betterf3.utils.Utils.START_X_POS;
import static me.cominixo.betterf3.utils.Utils.closingAnimation;
import static me.cominixo.betterf3.utils.Utils.lastAnimationUpdate;
import static me.cominixo.betterf3.utils.Utils.xPos;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import me.cominixo.betterf3.config.GeneralOptions;
import me.cominixo.betterf3.utils.DebugRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Debug Screen Overlay.
 */
@Mixin(DebugScreenOverlay.class)
@SuppressWarnings("NullAway.Init")
public abstract class DebugMixin {

    /**
     * Toggles the debug HUD.
     */
    @Final
    @Shadow
    private Minecraft minecraft;

    @Final
    @Shadow
    private Font font;

    @Unique
    // Never registered, so vanilla skips it. It only keeps the list of enabled entries from being empty, which would
    // stop the overlay (and its charts) from rendering at all.
    private static final List<ResourceKey<DebugScreenEntry>> BETTERF3_LIST = List.of(ResourceKey.create(
            ClientRegistries.DEBUG_SCREEN_ENTRY, Identifier.fromNamespaceAndPath("betterf3", "betterf3")));

    @Unique
    private boolean betterf3$posePushed;

    /**
     * Ensures that the TPS graph works.
     *
     * @param graphics Draw Context
     * @param ci Callback info
     */
    @Inject(method = "extractRenderState", at = @At(value = "HEAD"))
    public void renderBefore(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
        if (GeneralOptions.disableMod || !this.minecraft.debugEntries.isOverlayVisible()) {
            return;
        }
        this.betterf3$posePushed = true;
        graphics.pose().pushMatrix();
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void renderAfter(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
        if (this.betterf3$posePushed) {
            graphics.pose().popMatrix();
            this.betterf3$posePushed = false;
        }
    }

    @Redirect(
            method = "extractRenderState",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/components/debug/DebugScreenEntryList;getCurrentlyEnabled()Ljava/util/Collection;"))
    private Collection<ResourceKey<DebugScreenEntry>> currentlyEnabled(final DebugScreenEntryList instance) {
        if (!GeneralOptions.disableMod && this.minecraft.debugEntries.isOverlayVisible()) {
            return BETTERF3_LIST;
        }
        return instance.getCurrentlyEnabled();
    }

    @Redirect(
            method = "extractRenderState",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/components/debug/DebugScreenEntryList;isOverlayVisible()Z"))
    private boolean isF3Visible(final DebugScreenEntryList instance) {
        if (!GeneralOptions.disableMod && this.minecraft.debugEntries.isOverlayVisible()) {
            return false;
        }
        return instance.isOverlayVisible();
    }

    /**
     * Modifies the font scale.
     *
     * @param graphics Draw Context
     * @param ci Callback info
     */
    @Inject(
            method = "extractRenderState",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/components/debug/DebugScreenEntryList;getCurrentlyEnabled()Ljava/util/Collection;",
                            shift = At.Shift.AFTER))
    public void renderFontScaleBefore(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
        if (!GeneralOptions.disableMod && this.minecraft.debugEntries.isOverlayVisible()) {
            graphics.pose().scale((float) GeneralOptions.fontScale, (float) GeneralOptions.fontScale);
        }
    }

    /**
     * Renders the modules after vanilla laid out its (empty) columns and before the charts, so that the charts stay on
     * top. Nothing is modified, this is only used to read the scaled width of the debug overlay.
     *
     * @param width the scaled screen width
     * @param graphics Draw Context
     * @return the unmodified width
     */
    @ModifyVariable(
            method = "extractRenderState",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;nextStratum()V",
                            ordinal = 1),
            name = "scaledScreenWidth")
    private int renderModules(final int width, final GuiGraphicsExtractor graphics) {
        if (GeneralOptions.disableMod || !this.minecraft.debugEntries.isOverlayVisible()) {
            return width;
        }

        final List<Component> leftList =
                DebugRenderer.newText(this.minecraft, true, Collections.emptyList(), Collections.emptyList());
        DebugRenderer.drawLeftText(leftList, graphics, width, this.font, null);

        final List<Component> rightList =
                DebugRenderer.newText(this.minecraft, false, Collections.emptyList(), Collections.emptyList());
        DebugRenderer.drawRightText(rightList, graphics, width, this.font, null);
        return width;
    }

    /**
     * Renders the animation.
     *
     * @param graphics Draw Context
     * @param ci Callback info
     */
    @Inject(
            method = "extractRenderState",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/util/profiling/ProfilerFiller;push(Ljava/lang/String;)V"))
    public void renderAnimation(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {

        if (GeneralOptions.disableMod) {
            return;
        }
        if (!GeneralOptions.enableAnimations) {
            return;
        } // Only displays the animation if set to true

        final long time = Util.getMillis();
        if (time - lastAnimationUpdate >= 10 && (xPos != 0 || closingAnimation)) {

            int i = ((START_X_POS / 2 + xPos) / 10) - 9;

            if (xPos != 0 && !closingAnimation) {
                xPos = (int) (xPos / GeneralOptions.animationSpeed);
                xPos -= i;
            }

            if (i == 0) {
                i = 1;
            }

            if (closingAnimation) {

                xPos += i;
                xPos = (int) (xPos * GeneralOptions.animationSpeed);

                if (xPos >= 300) {
                    closingAnimation = false;
                    this.minecraft.debugEntries.isOverlayVisible = false;
                    this.minecraft.debugEntries.rebuildCurrentList();
                }
            }

            lastAnimationUpdate = time;
        }
    }
}
