package com.xuanfeiboss.modonomicon_tasks.client;

import com.klikli_dev.modonomicon.client.gui.book.entry.BookEntryScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.function.Supplier;

/**
 * Small pixel-art glyph button modeled after Modonomicon's original book buttons
 * (same cream/gold palette, icon-only rendering and hover swap, no rectangular panel).
 */
public class TaskButton extends Button {
    public static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("modonomicon_tasks", "textures/gui/task_buttons.png");
    public static final int TEXTURE_WIDTH = 96;
    public static final int TEXTURE_HEIGHT = 16;
    public static final int SIZE = 16;

    // Sprite cells in task_buttons.png (each 16x16, icon 16x16 inside the cell).
    public static final int U_CHECK_NORMAL = 0;
    public static final int U_CHECK_HOVER = 16;
    public static final int U_EDIT_NORMAL = 32;
    public static final int U_EDIT_HOVER = 48;
    public static final int U_CHECK_GREEN = 64;
    public static final int U_HOURGLASS = 80;

    private final BookEntryScreen entryScreen;
    private final int normalU;
    private final int hoverU;
    private final Supplier<Boolean> visibleSupplier;
    private final Supplier<List<Component>> tooltipSupplier;

    public TaskButton(BookEntryScreen parent, int x, int y,
                      int normalU, int hoverU,
                      Supplier<Boolean> visibleSupplier,
                      Supplier<List<Component>> tooltipSupplier,
                      OnPress onPress) {
        super(x, y, SIZE, SIZE, Component.empty(), onPress, Button.DEFAULT_NARRATION);
        this.entryScreen = parent;
        this.normalU = normalU;
        this.hoverU = hoverU;
        this.visibleSupplier = visibleSupplier;
        this.tooltipSupplier = tooltipSupplier;
    }

    /** Updates widget visibility/active state from the dynamic condition. Call every frame before rendering/handling input. */
    public void refresh() {
        boolean show = this.visibleSupplier.get();
        this.visible = show;
        this.active = show;
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.refresh();
        int u = this.isHovered() ? this.hoverU : this.normalU;
        guiGraphics.blit(TEXTURE, this.getX(), this.getY(), u, 0, SIZE, SIZE, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        if (this.isHovered()) {
            List<Component> tooltip = this.tooltipSupplier.get();
            if (tooltip != null && !tooltip.isEmpty()) {
                this.entryScreen.setTooltip(tooltip);
            }
        }
    }
}
