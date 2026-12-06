package com.inventorytweaks.remaked;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;


/**
 * The mod's key bindings. The sorting key stays configurable through Minecraft's controls screen, like in 1.12.
 */
public class InvTweaksKeys {

    public static final String CATEGORY = "key.categories.inventory";

    // 1.21.10 turned the key mapping category into a record instead of a translation key.
    public static final KeyMapping SORT = new KeyMapping("key.inventorytweaks.sort", InputConstants.Type.KEYBOARD,
            InputConstants.KEY_R, KeyMapping.Category.INVENTORY);

    private InvTweaksKeys() {
    }

    public static int getSortKeyCode() {
        return SORT.getKey().getValue();
    }
}
