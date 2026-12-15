package com.redlimerl.detailab.api;

import com.redlimerl.detailab.api.render.CustomArmorBar;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.item.Item;

public class DetailArmorBarAPI {
    public static ArmorBarBuilder customArmorBarBuilder() {
        return new ArmorBarBuilder();
    }
    public static ItemBarBuilder customItemBarBuilder() {
        return new ItemBarBuilder();
    }

    static HashMap<Item, CustomArmorBar> armorList = new HashMap<>();
    static HashMap<Item, CustomArmorBar> itemList = new HashMap<>();

    public static Map<Item, CustomArmorBar> getArmorBarList() {
        return armorList;
    }
    public static Map<Item, CustomArmorBar> getItemBarList() {
        return itemList;
    }
}
