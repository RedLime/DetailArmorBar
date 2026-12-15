package com.redlimerl.detailab.api;

import com.redlimerl.detailab.DetailArmorBar;
import com.redlimerl.detailab.api.render.ArmorBarRenderManager;
import com.redlimerl.detailab.api.render.CustomArmorBar;
import org.apache.logging.log4j.Level;

import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ArmorBarBuilder {
    private Item[] armor;
    private Function<ItemStack, ArmorBarRenderManager> predicate;

    /**
     * Specifies the armor {@link Item}s on which the armor bar will appear when equipped.
     */
    public ArmorBarBuilder armor(Item... armorItem) {
        try {
            armor = armorItem;
            return this;
        } catch (Exception e) {
            throw new IllegalStateException("This is not an armor item");
        }
    }

    /**
     * Specifies the render options for the Armor Bar.
     * @see ArmorBarRenderManager
     */
    public ArmorBarBuilder render(Function<ItemStack, ArmorBarRenderManager> renderManager) {
        predicate = renderManager;
        return this;
    }

    /**
     * Registers the Custom Armor Bar so that it can be displayed.
     * @throws IllegalStateException Not all items have been initialized. check out {@link #armor(Item...)}, {@link #render(Function)}
     */
    public void register() {
        try {
            CustomArmorBar armorBar = new CustomArmorBar(predicate);
            for (Item armorItem : armor) {
                DetailArmorBarAPI.armorList.put(armorItem, armorBar);
            }
            if (armor.length != 0) {
                DetailArmorBar.LOGGER.log(Level.INFO, "Successfully registered '"+ BuiltInRegistries.ITEM.getKey(armor[0]) + (armor.length > 1 ? "' and "+(armor.length-1)+" more items" : "'") + "!");
            }
        } catch (Exception e) {
            throw new IllegalStateException("Not all items have been initialized");
        }
    }
}
