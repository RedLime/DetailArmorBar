package com.redlimerl.detailab.api;

import com.redlimerl.detailab.DetailArmorBar;
import com.redlimerl.detailab.api.render.CustomArmorBar;
import com.redlimerl.detailab.api.render.ItemBarRenderManager;
import org.apache.logging.log4j.Level;

import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemBarBuilder {
    private Item item;
    private Function<ItemStack, ItemBarRenderManager> predicate;


    /**
     * Specifies the {@link Item} on which the armor bar will appear when equipped.
     * @throws IllegalStateException If [item] is not Wearable, an error occurs.
     */
    public ItemBarBuilder item(Item item) {
        this.item = item;
        return this;
    }


    /**
     * Specifies the render options for the Armor Bar.
     * @see ItemBarRenderManager
     */
    public ItemBarBuilder render(Function<ItemStack, ItemBarRenderManager> renderManager) {
        predicate = renderManager;
        return this;
    }

    /**
     * Registers the Custom Armor Bar so that it can be displayed.
     * @throws IllegalStateException Not all items have been initialized. check out item, render.
     * @throws IllegalStateException If {@link #item} is not Wearable, an error occurs.
     */
    public void register() {
        try {
            DetailArmorBarAPI.itemList.put(item, new CustomArmorBar(predicate));
            DetailArmorBar.LOGGER.log(Level.INFO, "Successfully registered '"+ BuiltInRegistries.ITEM.getKey(item) + "'!");
        } catch (Exception e) {
            throw new IllegalStateException("Not all items have been initialized");
        }
    }
}
