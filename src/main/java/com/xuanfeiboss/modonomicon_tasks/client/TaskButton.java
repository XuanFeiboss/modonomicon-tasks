package com.xuanfeiboss.modonomicon_tasks.client;

import com.klikli_dev.modonomicon.client.gui.book.button.BookButton;
import com.klikli_dev.modonomicon.client.gui.book.entry.BookEntryScreen;
import com.klikli_dev.modonomicon.util.GuiGraphicsExt;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * Small paper-styled button built on top of Modonomicon's {@link BookButton}, so it participates in
 * the original book's widget lifecycle, paging cleanup and tooltip system.
 */
public class TaskButton extends BookButton {
    private final BookEntryScreen entryScreen;
    private final BooleanSupplier enabledSupplier;
    private final Supplier<Component> labelSupplier;
    private final Supplier<List<Component>> tooltipSupplier;

    public TaskButton(BookEntryScreen parent, int x, int y, int width, int height,
                      Supplier<Boolean> visibleSupplier,
                      BooleanSupplier enabledSupplier,
                      Supplier<Component> labelSupplier,
                      Supplier<List<Component>> tooltipSupplier,
                      OnPress onPress) {
        super(parent, x, y, 0, 0, width, height, visibleSupplier, Component.empty(), onPress, new Component[0]);
        this.entryScreen = parent;
        this.enabledSupplier = enabledSupplier;
        this.labelSupplier = labelSupplier;
        this.tooltipSupplier = tooltipSupplier;
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        boolean enabled = this.enabledSupplier.getAsBoolean();
        this.active = enabled;

        boolean hovered = enabled
                && mouseX >= this.getX() && mouseX < this.getX() + this.width
                && mouseY >= this.getY() && mouseY < this.getY() + this.height;

        int x = this.getX();
        int y = this.getY();
        int w = this.width;
        int h = this.height;

        int border = enabled ? 0xFF7A6240 : 0x66897A62;
        int fill = !enabled ? 0x55D6CCB5 : (hovered ? 0xFFF1E5C6 : 0xFFDCCBA6);
        guiGraphics.fill(x, y, x + w, y + h, border);
        guiGraphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
        if (hovered) {
            guiGraphics.fill(x + 1, y + 1, x + w - 1, y + 2, 0x55FFFFFF);
        }

        Component label = this.labelSupplier.get();
        int color = enabled ? 0xFF2E2418 : 0x88656565;
        int textWidth = this.entryScreen.getFont().width(label);
        float scale = textWidth > w - 4 ? (w - 4.0f) / textWidth : 1.0f;
        float textX = x + (w - textWidth * scale) / 2.0f;
        float textY = y + (h - 8 * scale) / 2.0f;

        guiGraphics.pose().pushPose();
        if (scale != 1.0f) {
            guiGraphics.pose().translate(textX, textY, 0);
            guiGraphics.pose().scale(scale, scale, 1.0f);
            GuiGraphicsExt.drawString(guiGraphics, this.entryScreen.getFont(), label, 0.0f, 0.0f, color, false);
        } else {
            GuiGraphicsExt.drawString(guiGraphics, this.entryScreen.getFont(), label, textX, textY, color, false);
        }
        guiGraphics.pose().popPose();

        if (hovered) {
            List<Component> tooltip = this.tooltipSupplier.get();
            if (tooltip != null && !tooltip.isEmpty()) {
                this.entryScreen.setTooltip(tooltip);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!this.visible || !this.enabledSupplier.getAsBoolean()) {
            return false;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}