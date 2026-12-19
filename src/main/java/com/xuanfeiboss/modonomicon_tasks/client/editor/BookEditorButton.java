package com.xuanfeiboss.modonomicon_tasks.client.editor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/**
 * Parchment-styled button that blends into the Modonomicon open-book editor.
 */
class BookEditorButton extends Button {
    private final boolean primary;

    BookEditorButton(int x, int y, int width, int height, Component message, OnPress onPress) {
        this(x, y, width, height, message, onPress, false);
    }

    BookEditorButton(int x, int y, int width, int height, Component message, OnPress onPress, boolean primary) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.primary = primary;
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int fill;
        int border;
        int textColor;
        if (!this.active) {
            fill = 0x1A7A6240;
            border = 0x667A6240;
            textColor = 0x997A6A52;
        } else if (this.isHoveredOrFocused()) {
            fill = this.primary ? 0x66C49A55 : 0x55C7A76D;
            border = 0xFF6B421D;
            textColor = 0xFF24160A;
        } else {
            fill = this.primary ? 0x55A97B3E : 0x33B59862;
            border = this.primary ? 0xDD7A4A1E : 0xCC7A5B32;
            textColor = BookEditorTheme.COLOR_TEXT;
        }

        int x0 = this.getX();
        int y0 = this.getY();
        int x1 = x0 + this.getWidth();
        int y1 = y0 + this.getHeight();
        guiGraphics.fill(x0, y0, x1, y1, fill);
        guiGraphics.fill(x0, y0, x1, y0 + 1, border);
        guiGraphics.fill(x0, y1 - 1, x1, y1, border);
        guiGraphics.fill(x0, y0, x0 + 1, y1, border);
        guiGraphics.fill(x1 - 1, y0, x1, y1, border);
        if (this.isHoveredOrFocused() && this.active) {
            guiGraphics.fill(x0 + 1, y0 + 1, x1 - 1, y0 + 2, 0x66FFF0C8);
        }

        var font = Minecraft.getInstance().font;
        String text = font.plainSubstrByWidth(this.getMessage().getString(), Math.max(8, this.getWidth() - 4));
        int tx = x0 + (this.getWidth() - font.width(text)) / 2;
        int ty = y0 + (this.getHeight() - 8) / 2;
        guiGraphics.drawString(font, text, tx, ty, textColor, false);
    }
}
