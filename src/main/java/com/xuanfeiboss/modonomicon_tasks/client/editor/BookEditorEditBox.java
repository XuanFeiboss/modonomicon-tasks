package com.xuanfeiboss.modonomicon_tasks.client.editor;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Borderless EditBox with a parchment-compatible inset frame and dark ink text.
 */
class BookEditorEditBox extends EditBox {
    private final int boxX;
    private final int boxY;
    private final int boxWidth;
    private final int boxHeight;
    private final Font inkFont;
    @Nullable
    private Component hintComponent;

    BookEditorEditBox(Font font, int x, int y, int width, int height, @Nullable Component hint) {
        // Inner EditBox is positioned so its unbordered text is vertically centered in the visual frame.
        super(font, x + 4, y + 4, Math.max(12, width - 8), 10, Component.empty());
        this.inkFont = font;
        this.boxX = x;
        this.boxY = y;
        this.boxWidth = width;
        this.boxHeight = height;
        this.hintComponent = hint;
        this.setBordered(false);
        this.setTextColor(BookEditorTheme.COLOR_TEXT);
        this.setTextColorUneditable(BookEditorTheme.COLOR_MUTED);
        this.setTextShadow(false);
    }

    @Override
    public void setHint(Component hint) {
        // Keep the hint in our own field so it can be drawn with parchment ink colors instead of the default EditBox color.
        this.hintComponent = hint;
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!this.isVisible()) {
            return;
        }
        int fill = this.active ? BookEditorTheme.COLOR_INPUT_FILL : 0x187A6240;
        int border = this.isFocused() ? BookEditorTheme.COLOR_INPUT_BORDER_FOCUSED : BookEditorTheme.COLOR_INPUT_BORDER;
        int x1 = this.boxX + this.boxWidth;
        int y1 = this.boxY + this.boxHeight;
        guiGraphics.fill(this.boxX, this.boxY, x1, y1, fill);
        guiGraphics.fill(this.boxX, this.boxY, x1, this.boxY + 1, border);
        guiGraphics.fill(this.boxX, y1 - 1, x1, y1, border);
        guiGraphics.fill(this.boxX, this.boxY, this.boxX + 1, y1, border);
        guiGraphics.fill(x1 - 1, this.boxY, x1, y1, border);

        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);

        if (this.getValue().isEmpty() && !this.isFocused() && this.hintComponent != null) {
            String hint = this.inkFont.plainSubstrByWidth(this.hintComponent.getString(), Math.max(8, this.getWidth()));
            guiGraphics.drawString(this.inkFont, hint, this.getX(), this.getY(), BookEditorTheme.COLOR_MUTED, false);
        }
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= this.boxX && mouseX < this.boxX + this.boxWidth
                && mouseY >= this.boxY && mouseY < this.boxY + this.boxHeight;
    }
}
