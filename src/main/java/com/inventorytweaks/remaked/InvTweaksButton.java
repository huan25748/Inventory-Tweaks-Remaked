package com.inventorytweaks.remaked;

import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/**
 * The 10x10 icon button of Inventory Tweaks.
 * <p>
 * The 1.12 mod drew its buttons by sampling the four corners of the vanilla button sprite
 * (textures/gui/widgets.png) and then painted the symbol with 1px rectangles. 1.21 replaced that sprite with an atlas,
 * so the exact 10x10 background that the corner sampling produced for the three button states is baked in below
 * (pixel for pixel, taken from the 1.12.2 texture).
 */
public class InvTweaksButton extends AbstractWidget {

    public static final int SIZE = 10;

    private static final int TEXT_NORMAL = 0xFFE0E0E0;
    private static final int TEXT_HOVER = 0xFFFFFFA0;
    private static final int TEXT_DISABLED = 0xFFA0A0A0;

    /** Vanilla button, state 1 (enabled). */
    private static final int[][] BG_NORMAL = {
            { 0xFFAAAAAA, 0xFFAAAAAA, 0xFFAAAAAA, 0xFFAAAAAA, 0xFFAAAAAA, 0xFFAAAAAA, 0xFFAAAAAA, 0xFFAAAAAA, 0xFFAAAAAA, 0xFF6F6F6F },
            { 0xFFAAAAAA, 0xFF6F6F6F, 0xFF6F6F6F, 0xFF6F6F6F, 0xFF6F6F6F, 0xFF707070, 0xFF757575, 0xFF6C6C6C, 0xFF686868, 0xFF525252 },
            { 0xFFAAAAAA, 0xFF6E6E6E, 0xFF6B6B6B, 0xFF6F6F6F, 0xFF6F6F6F, 0xFF6F6F6F, 0xFF6F6F6F, 0xFF6F6F6F, 0xFF6C6C6C, 0xFF555555 },
            { 0xFFA8A8A8, 0xFF6F6F6F, 0xFF707070, 0xFF6C6C6C, 0xFF6E6E6E, 0xFF717171, 0xFF757575, 0xFF6D6D6D, 0xFF696969, 0xFF545454 },
            { 0xFFAAAAAA, 0xFF6F6F6F, 0xFF707070, 0xFF717171, 0xFF6B6B6B, 0xFF6E6E6E, 0xFF6B6B6B, 0xFF6D6D6D, 0xFF6E6E6E, 0xFF595959 },
            { 0xFFAAAAAA, 0xFF737373, 0xFF757575, 0xFF707070, 0xFF6F6F6F, 0xFF707070, 0xFF777777, 0xFF717171, 0xFF717171, 0xFF565656 },
            { 0xFFAAAAAA, 0xFF6F6F6F, 0xFF6F6F6F, 0xFF6F6F6F, 0xFF717171, 0xFF6F6F6F, 0xFF6F6F6F, 0xFF707070, 0xFF747474, 0xFF575757 },
            { 0xFFA8A8A8, 0xFF6F6F6F, 0xFF6D6D6D, 0xFF6D6D6D, 0xFF6F6F6F, 0xFF6F6F6F, 0xFF707070, 0xFF757575, 0xFF717171, 0xFF595959 },
            { 0xFF737373, 0xFF565656, 0xFF565656, 0xFF545454, 0xFF505050, 0xFF565656, 0xFF565656, 0xFF565656, 0xFF565656, 0xFF565656 },
            { 0xFF6D6D6D, 0xFF565656, 0xFF565656, 0xFF5A5A5A, 0xFF5E5E5E, 0xFF565656, 0xFF565656, 0xFF585858, 0xFF565656, 0xFF525252 }
    };

    /** Vanilla button, state 2 (hovered). */
    private static final int[][] BG_HOVER = {
            { 0xFFBEC7FF, 0xFFBDC6FF, 0xFFBEC7FF, 0xFFBEC7FF, 0xFFBFC8FF, 0xFFBEC7FF, 0xFFBEC7FF, 0xFFBFC8FF, 0xFFBEC7FF, 0xFF7E88BF },
            { 0xFFBEC7FF, 0xFF7E88BF, 0xFF7E88BF, 0xFF7E88BF, 0xFF7E88BF, 0xFF808AC0, 0xFF8690C3, 0xFF7A84BC, 0xFF737DB9, 0xFF586299 },
            { 0xFFBEC7FF, 0xFF7D87BE, 0xFF7882BC, 0xFF7E88BF, 0xFF7E88BF, 0xFF7E88BF, 0xFF7E88BF, 0xFF7E88BF, 0xFF7983BC, 0xFF5B659C },
            { 0xFFBCC5FF, 0xFF7E88BF, 0xFF7F89BF, 0xFF7A84BC, 0xFF7D87BE, 0xFF808AC0, 0xFF8690C3, 0xFF7B85BD, 0xFF757FBA, 0xFF5A649B },
            { 0xFFBEC7FF, 0xFF7E88BF, 0xFF7F89BF, 0xFF828CC1, 0xFF7882BC, 0xFF7D87BE, 0xFF7882BC, 0xFF7C86BE, 0xFF7D87BE, 0xFF5F69A0 },
            { 0xFFBEC7FF, 0xFF838DC1, 0xFF8690C3, 0xFF7F89BF, 0xFF7E88BF, 0xFF808AC0, 0xFF8992C4, 0xFF818BC1, 0xFF818BC1, 0xFF5C669D },
            { 0xFFBEC7FF, 0xFF7E88BF, 0xFF7E88BF, 0xFF7E88BF, 0xFF808AC0, 0xFF7E88BF, 0xFF7E88BF, 0xFF7F89BF, 0xFF848EC2, 0xFF5D679E },
            { 0xFFBCC5FF, 0xFF7E88BF, 0xFF7C86BE, 0xFF7B85BD, 0xFF7E88BF, 0xFF7E88BF, 0xFF7F89BF, 0xFF8690C3, 0xFF808AC0, 0xFF606AA1 },
            { 0xFF828CC1, 0xFF5C669D, 0xFF5C669D, 0xFF5A649B, 0xFF576097, 0xFF5C669D, 0xFF5C669D, 0xFF5C669D, 0xFF5C669D, 0xFF5C669D },
            { 0xFF7C86BD, 0xFF5C669D, 0xFF5C669D, 0xFF616BA2, 0xFF646FA6, 0xFF5C669D, 0xFF5C669D, 0xFF5E689F, 0xFF5C669D, 0xFF586299 }
    };

    /** Vanilla button, state 0 (disabled). */
    private static final int[][] BG_DISABLED = {
            { 0xFF2B2B2B, 0xFF2B2B2B, 0xFF292929, 0xFF2C2C2C, 0xFF2D2D2D, 0xFF2B2B2B, 0xFF292929, 0xFF2A2A2A, 0xFF2C2C2C, 0xFF2C2C2C },
            { 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2D2D2D, 0xFF2F2F2F, 0xFF2A2A2A, 0xFF262626, 0xFF262626 },
            { 0xFF2B2B2B, 0xFF2B2B2B, 0xFF292929, 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2C2C2C, 0xFF292929, 0xFF292929 },
            { 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2A2A2A, 0xFF2B2B2B, 0xFF2D2D2D, 0xFF2F2F2F, 0xFF2A2A2A, 0xFF282828, 0xFF282828 },
            { 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2E2E2E, 0xFF292929, 0xFF2B2B2B, 0xFF292929, 0xFF2A2A2A, 0xFF2B2B2B, 0xFF2B2B2B },
            { 0xFF2E2E2E, 0xFF2E2E2E, 0xFF2F2F2F, 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2D2D2D, 0xFF313131, 0xFF2D2D2D, 0xFF2D2D2D, 0xFF2D2D2D },
            { 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2D2D2D, 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2F2F2F, 0xFF2F2F2F },
            { 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2A2A2A, 0xFF2A2A2A, 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2C2C2C, 0xFF2F2F2F, 0xFF2D2D2D, 0xFF2D2D2D },
            { 0xFF2B2B2B, 0xFF2B2B2B, 0xFF292929, 0xFF2C2C2C, 0xFF2D2D2D, 0xFF2B2B2B, 0xFF292929, 0xFF2A2A2A, 0xFF2C2C2C, 0xFF2C2C2C },
            { 0xFF2A2A2A, 0xFF2A2A2A, 0xFF2B2B2B, 0xFF2A2A2A, 0xFF282828, 0xFF2C2C2C, 0xFF282828, 0xFF2A2A2A, 0xFF2C2C2C, 0xFF2C2C2C }
    };

    private final String symbol;
    private final Component tooltip;
    private final Runnable action;
    private long hoverStart = 0L;

    public InvTweaksButton(int x, int y, String symbol, String tooltipKey, Runnable action) {
        super(x, y, SIZE, SIZE, Component.literal(symbol));
        this.symbol = symbol;
        this.tooltip = Component.translatable(tooltipKey);
        this.action = action;
    }

    @Override
    public void onClick(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        this.action.run();
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        int x = getX(), y = getY(), w = this.width, h = this.height;
        int[][] background = !this.active ? BG_DISABLED : (this.isHovered ? BG_HOVER : BG_NORMAL);
        drawBackground(guiGraphics, background, x, y);

        int color = !this.active ? TEXT_DISABLED : (this.isHovered ? TEXT_HOVER : TEXT_NORMAL);
        switch (this.symbol) {
            case "h":
                guiGraphics.fill(x + 3, y + 3, x + w - 3, y + 4, color);
                guiGraphics.fill(x + 3, y + 6, x + w - 3, y + 7, color);
                break;
            case "v":
                guiGraphics.fill(x + 3, y + 3, x + 4, y + h - 3, color);
                guiGraphics.fill(x + 6, y + 3, x + 7, y + h - 3, color);
                break;
            case "transfer_up":
                // Exactly Inventory Profiles Next's "move to container" glyph
                // (textures/gui/gui_buttons.png, sprite at 50,0; button chrome stays ours).
                guiGraphics.fill(x + 4, y + 2, x + 5, y + 3, color);   // tip
                guiGraphics.fill(x + 3, y + 3, x + 6, y + 4, color);   // head
                guiGraphics.fill(x + 2, y + 4, x + 3, y + 5, color);   // left dot
                guiGraphics.fill(x + 4, y + 4, x + 5, y + 5, color);   // stem
                guiGraphics.fill(x + 6, y + 4, x + 7, y + 5, color);   // right dot
                guiGraphics.fill(x + 4, y + 5, x + 5, y + 7, color);   // stem
                guiGraphics.fill(x + 4, y + 6, x + 8, y + 7, color);   // foot
                break;
            case "transfer_down":
                // Exactly IPN's "move to player" glyph (sprite at 60,0).
                guiGraphics.fill(x + 4, y + 3, x + 8, y + 4, color);   // foot
                guiGraphics.fill(x + 4, y + 4, x + 5, y + 5, color);   // stem
                guiGraphics.fill(x + 2, y + 5, x + 3, y + 6, color);   // left dot
                guiGraphics.fill(x + 4, y + 5, x + 5, y + 6, color);   // stem
                guiGraphics.fill(x + 6, y + 5, x + 7, y + 6, color);   // right dot
                guiGraphics.fill(x + 3, y + 6, x + 6, y + 7, color);   // head
                guiGraphics.fill(x + 4, y + 7, x + 5, y + 8, color);   // tip
                break;
            case "...":
                // 1.12 drew the settings label with the font, centered on x + 5, y - 1
                guiGraphics.text(Minecraft.getInstance().font, this.symbol,
                        x + 5 - (Minecraft.getInstance().font.width(this.symbol) / 2), y - 1, color, false);
                break;
            default:
                // "s": the original default-sorting glyph
                guiGraphics.fill(x + 3, y + 3, x + w - 3, y + 4, color);
                guiGraphics.fill(x + 5, y + 4, x + 6, y + 5, color);
                guiGraphics.fill(x + 4, y + 5, x + 5, y + 6, color);
                guiGraphics.fill(x + 3, y + 6, x + w - 3, y + 7, color);
                break;
        }

        drawDelayedTooltip(guiGraphics, mouseX, mouseY);
    }

    private static void drawBackground(GuiGraphicsExtractor guiGraphics, int[][] pixels, int x, int y) {
        for (int row = 0; row < pixels.length; row++) {
            int[] colors = pixels[row];
            for (int col = 0; col < colors.length; col++) {
                guiGraphics.fill(x + col, y + row, x + col + 1, y + row + 1, colors[col]);
            }
        }
    }

    /** Shows the tooltip after the same delay as the 1.12 buttons (800 ms). */
    private void drawDelayedTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        if (!this.isHovered) {
            this.hoverStart = 0L;
            return;
        }
        long now = Util.getMillis();
        if (this.hoverStart == 0L) {
            this.hoverStart = now;
        }
        if (now - this.hoverStart >= InvTweaksConst.TOOLTIP_DELAY) {
            // 1.21.8 replaced renderTooltip with the deferred setTooltipForNextFrame.
            guiGraphics.setTooltipForNextFrame(Minecraft.getInstance().font, this.tooltip, mouseX, mouseY);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        this.defaultButtonNarrationText(narrationElementOutput);
    }
}
