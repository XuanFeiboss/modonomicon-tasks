package com.xuanfeiboss.modonomicon_tasks.client.editor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Shared parchment-book visual theme for the in-game task page editor.
 * Reuses Modonomicon's original open-book GUI texture so the editor matches the book shown by the mod.
 */
final class BookEditorTheme {
    static final ResourceLocation BOOK_TEXTURE = ResourceLocation.fromNamespaceAndPath("modonomicon", "textures/gui/book_content.png");

    static final int COLOR_TEXT = 0xFF2E2418;
    static final int COLOR_MUTED = 0xFF6F6455;
    static final int COLOR_ACCENT = 0xFF5B3B1C;
    static final int COLOR_ERROR = 0xFF8E2A22;
    static final int COLOR_SUCCESS = 0xFF2F6B2F;
    static final int COLOR_ROW_SELECTED = 0x337A6240;
    static final int COLOR_ROW_HOVER = 0x187A6240;
    static final int COLOR_INPUT_FILL = 0x26FFF4D8;
    static final int COLOR_INPUT_BORDER = 0xAA8A6A3E;
    static final int COLOR_INPUT_BORDER_FOCUSED = 0xE67A4A1E;

    private BookEditorTheme() {
    }

    static Layout layoutFor(int screenWidth, int screenHeight) {
        int availW = Math.max(272, screenWidth - 20);
        int availH = Math.max(180, screenHeight - 16);
        float scale = Math.min(availW / 272.0f, availH / 180.0f);
        scale = Math.min(scale, 3.2f);
        int bookW = Math.round(272.0f * scale);
        int bookH = Math.round(180.0f * scale);
        int bookX = (screenWidth - bookW) / 2;
        int bookY = (screenHeight - bookH) / 2;
        return new Layout(bookX, bookY, bookW, bookH);
    }

    static void renderBook(GuiGraphics guiGraphics, Layout layout) {
        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        // Modonomicon's book_content.png is a 512x256 atlas; the open book occupies 272x180 at its top-left.
        guiGraphics.blit(BOOK_TEXTURE, layout.bookX(), layout.bookY(), layout.bookWidth(), layout.bookHeight(),
                0.0f, 0.0f, 272, 180, 512, 256);
    }

    static void drawPageTitle(GuiGraphics guiGraphics, Font font, Layout layout, boolean leftPage, Component title) {
        int pageX = leftPage ? layout.leftPageX() : layout.rightPageX();
        int pageW = leftPage ? layout.leftPageWidth() : layout.rightPageWidth();
        int centerX = pageX + pageW / 2;
        String text = font.plainSubstrByWidth(title.getString(), Math.max(20, pageW - 4));
        guiGraphics.drawString(font, text, centerX - font.width(text) / 2, layout.pageTop() + 1, COLOR_ACCENT, false);

        int sepW = Math.min(110, Math.max(56, pageW - 16));
        int sepY = layout.pageTop() + 12;
        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 0.8f);
        guiGraphics.blit(BOOK_TEXTURE, centerX - sepW / 2, sepY, sepW, 3,
                253.0f, 0.0f, 110, 3, 512, 256);
        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
    }

    static void drawClipped(GuiGraphics guiGraphics, Font font, String text, int x, int y, int maxWidth, int color) {
        String clipped = font.plainSubstrByWidth(text == null ? "" : text, Math.max(10, maxWidth));
        guiGraphics.drawString(font, clipped, x, y, color, false);
    }

    static void renderWidgets(Screen screen, GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Same layer as Screen.render(), but without calling renderBackground() a second time (which would blur the book).
        for (Renderable renderable : screen.renderables) {
            renderable.render(guiGraphics, mouseX, mouseY, partialTick);
        }
    }

    static Minecraft minecraft() {
        return Minecraft.getInstance();
    }

    record Layout(int bookX, int bookY, int bookWidth, int bookHeight) {
        public int pageTop() {
            return this.bookY + Math.round(this.bookHeight * 14.0f / 180.0f);
        }

        public int pageBottom() {
            return this.bookY + Math.round(this.bookHeight * 168.0f / 180.0f);
        }

        public int pageHeight() {
            return this.pageBottom() - this.pageTop();
        }

        public int leftPageX() {
            return this.bookX + Math.round(this.bookWidth * 16.0f / 272.0f);
        }

        public int leftPageWidth() {
            return Math.round(this.bookWidth * 116.0f / 272.0f);
        }

        public int rightPageX() {
            return this.bookX + Math.round(this.bookWidth * 145.0f / 272.0f);
        }

        public int rightPageWidth() {
            return Math.round(this.bookWidth * 116.0f / 272.0f);
        }
    }
}
