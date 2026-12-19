package com.xuanfeiboss.modonomicon_tasks.bookscript;

import com.klikli_dev.modonomicon.book.BookCategory;
import com.klikli_dev.modonomicon.book.BookDisplayMode;
import com.klikli_dev.modonomicon.book.BookIcon;
import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.book.conditions.BookCondition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Fluent editor for a Modonomicon category (chapter). */
public final class CategoryEditor extends BaseEditor {
    private final BookCategory category;

    public CategoryEditor(BookCategory category) {
        super(category.getId());
        this.category = category;
    }

    public String getId() {
        return this.category.getId().toString();
    }

    public String getName() {
        return this.category.getName();
    }

    public CategoryEditor setName(String name) {
        BookScriptService.setProperty(this.category, "name", name == null ? "" : name);
        return this;
    }

    public CategoryEditor setDescription(String description) {
        BookScriptService.setProperty(this.category, "description", new BookTextHolder(description == null ? "" : description));
        return this;
    }

    public CategoryEditor setIconItem(String itemId) {
        BookScriptService.setProperty(this.category, "icon", new BookIcon(new ItemStack(BaseEditor.parseItem(itemId))));
        return this;
    }

    public CategoryEditor setIconTexture(String texture, int width, int height) {
        ResourceLocation id = BaseEditor.parseLocation(texture, "category icon texture");
        BookScriptService.setProperty(this.category, "icon", new BookIcon(id, width, height));
        return this;
    }

    public CategoryEditor setSortNumber(int sortNumber) {
        BookScriptService.setProperty(this.category, "sortNumber", sortNumber);
        return this;
    }

    public CategoryEditor setDisplayMode(String mode) {
        BookDisplayMode displayMode = BookDisplayMode.byName(mode == null ? "" : mode.trim());
        if (displayMode == null) {
            throw new IllegalArgumentException("Unknown category display mode: '" + mode + "' (expected 'node' or 'index')");
        }
        BookScriptService.setProperty(this.category, "displayMode", displayMode);
        return this;
    }

    public CategoryEditor setBackground(String texture) {
        BookScriptService.setProperty(this.category, "background", BaseEditor.parseLocation(texture, "category background"));
        return this;
    }

    public CategoryEditor setBackgroundSize(int width, int height) {
        BookScriptService.setProperty(this.category, "backgroundWidth", width);
        BookScriptService.setProperty(this.category, "backgroundHeight", height);
        return this;
    }

    public CategoryEditor setMaxScroll(int x, int y) {
        BookScriptService.setProperty(this.category, "maxScrollX", x);
        BookScriptService.setProperty(this.category, "maxScrollY", y);
        return this;
    }

    public CategoryEditor setBackgroundTextureZoomMultiplier(float multiplier) {
        BookScriptService.setProperty(this.category, "backgroundTextureZoomMultiplier", multiplier);
        return this;
    }

    public CategoryEditor setEntryTextures(String texture) {
        BookScriptService.setProperty(this.category, "entryTextures", BaseEditor.parseLocation(texture, "entry textures"));
        return this;
    }

    public CategoryEditor setShowCategoryButton(boolean show) {
        BookScriptService.setProperty(this.category, "showCategoryButton", show);
        return this;
    }

    public CategoryEditor setEntryToOpen(String entryId) {
        BookScriptService.setProperty(this.category, "entryToOpen", this.resolve(entryId));
        return this;
    }

    public CategoryEditor clearEntryToOpen() {
        BookScriptService.setProperty(this.category, "entryToOpen", null);
        return this;
    }

    public CategoryEditor setOpenEntryToOpenOnlyOnce(boolean value) {
        BookScriptService.setProperty(this.category, "openEntryToOpenOnlyOnce", value);
        return this;
    }

    @Override
    public BookCondition getCondition() {
        return this.category.getCondition();
    }

    @Override
    protected void storeCondition(BookCondition condition) {
        BookScriptService.setProperty(this.category, "condition", condition);
    }
}
