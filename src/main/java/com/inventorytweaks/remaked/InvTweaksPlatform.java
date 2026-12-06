package com.inventorytweaks.remaked;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/**
 * Minecraft 1.21.1 platform layer, replacing the 1.3-1.12 obfuscation layer of the original mod.
 *
 * @author Jimeo Wan
 */
public class InvTweaksPlatform {

    public final Minecraft mc;

    public InvTweaksPlatform(Minecraft mc_) {
        mc = mc_;
    }

    // Minecraft members

    @Nullable
    public static String getNamespacedID(@Nullable String id) {
        if (id == null) {
            return null;
        } else if (id.indexOf(':') == -1) {
            return "minecraft:" + id;
        }
        return id;
    }

    public static boolean areItemStacksEqual(@NotNull ItemStack itemStack1, @NotNull ItemStack itemStack2) {
        return ItemStack.isSameItemSameComponents(itemStack1, itemStack2) && itemStack1.getCount() == itemStack2.getCount();
    }

    @NotNull
    public static ItemStack getSlotStack(@NotNull AbstractContainerMenu menu, int i) {
        Slot slot = menu.slots.get(i);
        return (slot == null) ? ItemStack.EMPTY : slot.getItem();
    }

    public static int getSlotNumber(Slot slot) {
        return slot.index;
    }

    @Nullable
    public static Slot getSlotAtMousePosition(@Nullable AbstractContainerScreen<?> guiContainer) {
        if (guiContainer == null) {
            return null;
        }
        int mouseX = (int) getScaledMouseX();
        int mouseY = (int) getScaledMouseY();
        return getSlotAtPosition(guiContainer, mouseX, mouseY);
    }

    @Nullable
    public static Slot getSlotAtPosition(@NotNull AbstractContainerScreen<?> guiContainer, int mouseX, int mouseY) {
        AbstractContainerMenu menu = guiContainer.getMenu();
        int x = mouseX - ScreenAccessor.getGuiLeft(guiContainer);
        int y = mouseY - ScreenAccessor.getGuiTop(guiContainer);
        for (int k = 0; k < menu.slots.size(); k++) {
            Slot slot = menu.slots.get(k);
            if (!slot.isActive()) {
                continue;
            }
            if (x >= slot.x - 1 && x < slot.x + 16 + 1 && y >= slot.y - 1 && y < slot.y + 16 + 1) {
                return slot;
            }
        }
        return null;
    }

    public static double getScaledMouseX() {
        Minecraft mc = Minecraft.getInstance();
        return mc.mouseHandler.xpos() * (double) mc.getWindow().getGuiScaledWidth() / (double) mc.getWindow().getScreenWidth();
    }

    public static double getScaledMouseY() {
        Minecraft mc = Minecraft.getInstance();
        return mc.mouseHandler.ypos() * (double) mc.getWindow().getGuiScaledHeight() / (double) mc.getWindow().getScreenHeight();
    }

    public static int getSpecialChestRowSize(@NotNull AbstractContainerMenu menu) {
        return SlotMaps.getRowSize(menu);
    }

    public static boolean isValidChest(@Nullable AbstractContainerMenu menu) {
        if (menu == null) {
            return false;
        }
        Map<ContainerSection, List<Slot>> map = SlotMaps.getSlotMap(menu);
        List<Slot> chest = map.get(ContainerSection.CHEST);
        return chest != null && !chest.isEmpty();
    }

    /**
     * The "large chest" layout (buttons stacked outside the GUI's right edge) is only used for containers that
     * explicitly ask for it, exactly like 1.12: the vanilla double chest was <b>not</b> flagged as large chest, so it
     * uses the normal horizontal button row. In 1.12 the flag came from the ASM compatibility file / annotations;
     * without ASM the annotation is the only remaining source of truth.
     */
    public static boolean isLargeChest(@Nullable AbstractContainerMenu menu) {
        if (menu == null) {
            return false;
        }
        ChestContainer annotation = menu.getClass().getAnnotation(ChestContainer.class);
        return annotation != null && annotation.isLargeChest();
    }

    public static boolean isValidInventory(@Nullable AbstractContainerMenu menu) {
        return menu instanceof net.minecraft.world.inventory.InventoryMenu;
    }

    public static boolean showButtons(@Nullable AbstractContainerMenu menu) {
        return menu != null;
    }

    @Nullable
    public static Map<ContainerSection, List<Slot>> getContainerSlotMap(@NotNull AbstractContainerMenu menu) {
        return SlotMaps.getSlotMap(menu);
    }

    public static boolean isGuiContainer(@Nullable Object o) {
        return o instanceof AbstractContainerScreen;
    }

    public static boolean isGuiInventoryCreative(@Nullable Object o) {
        return o != null && o.getClass().equals(CreativeModeInventoryScreen.class);
    }

    public static boolean isGuiInventory(@Nullable Object o) {
        return o != null && o.getClass().equals(InventoryScreen.class);
    }

    public static boolean isGuiEditSign(@Nullable Object o) {
        return o instanceof net.minecraft.client.gui.screens.inventory.SignEditScreen;
    }

    public static boolean isItemArmor(@Nullable Object o) {
        return o instanceof ItemStack stack && isArmor(stack);
    }

    /** True when the stack can be equipped in an armor slot (1.21.5 is fully data driven). */
    public static boolean isArmor(@NotNull ItemStack stack) {
        net.minecraft.world.item.equipment.Equippable equippable =
                stack.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
        if (equippable == null) {
            return false;
        }
        return switch (equippable.slot()) {
            case HEAD, CHEST, LEGS, FEET -> true;
            default -> false;
        };
    }

    @Nullable
    public static String getArmorSlotName(@NotNull ItemStack stack) {
        net.minecraft.world.item.equipment.Equippable equippable =
                stack.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
        return equippable == null ? null : equippable.slot().getName();
    }

    public static boolean isBasicSlot(@Nullable Object o) {
        // Only vanilla slots are used as intermediate slots.
        return o != null && o.getClass().equals(Slot.class);
    }

    public static boolean isShield(@NotNull ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ShieldItem;
    }

    @Nullable
    public static AbstractContainerMenu getCurrentContainer() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return null;
        }
        AbstractContainerMenu currentContainer = mc.player.inventoryMenu;
        if (mc.gui.screen() instanceof AbstractContainerScreen<?> containerScreen) {
            currentContainer = containerScreen.getMenu();
        }
        return currentContainer;
    }

    // Slot members

    public static boolean areSameItemType(@NotNull ItemStack itemStack1, @NotNull ItemStack itemStack2) {
        return !itemStack1.isEmpty() && !itemStack2.isEmpty()
                && (ItemStack.isSameItem(itemStack1, itemStack2) && (itemStack1.isDamageableItem() || ItemStack.isSameItemSameComponents(itemStack1, itemStack2)));
    }

    /**
     * Maximum stack size of the given slot. Modded containers (Sophisticated Storage/Backpacks and
     * similar) can hold more than a stack's vanilla limit, so the slot's own capacity is used.
     */
    public static int getMaxStackSize(Slot slot, ItemStack stack) {
        int fallback = Math.max(1, stack.getMaxStackSize());
        if (slot == null) {
            return fallback;
        }
        int max = slot.getMaxStackSize(stack);
        return max > 0 ? max : fallback;
    }

    public static boolean areItemsStackable(@NotNull ItemStack itemStack1, @NotNull ItemStack itemStack2) {
        return !itemStack1.isEmpty() && !itemStack2.isEmpty()
                && ItemStack.isSameItemSameComponents(itemStack1, itemStack2)
                && itemStack1.isStackable()
                && itemStack1.isStackable() == itemStack2.isStackable();
    }

    public void addChatMessage(@NotNull String message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui != null) {
            if (mc.player != null) {
                mc.player.sendSystemMessage(Component.literal(message));
            }
        }
    }

    @Nullable
    public LocalPlayer getThePlayer() {
        return mc.player;
    }

    @Nullable
    public Screen getCurrentScreen() {
        return mc.gui.screen();
    }

    public void displayGuiScreen(@Nullable Screen parentScreen) {
        mc.gui.setScreen(parentScreen);
    }

    public int getKeyBindingForwardKeyCode() {
        return Keys.getCode("W");
    }

    public int getKeyBindingBackKeyCode() {
        return Keys.getCode("S");
    }

    @NotNull
    public NonNullList<ItemStack> getMainInventory() {
        if (mc.player == null) {
            return NonNullList.create();
        }
        return mc.player.getInventory().getNonEquipmentItems();
    }

    @NotNull
    public ItemStack getHeldStack() {
        if (mc.player == null) {
            return ItemStack.EMPTY;
        }
        return mc.player.containerMenu.getCarried();
    }

    @NotNull
    public ItemStack getFocusedStack() {
        if (mc.player == null) {
            return ItemStack.EMPTY;
        }
        return mc.player.getInventory().getSelectedItem();
    }

    public int getFocusedSlot() {
        if (mc.player == null) {
            return -1;
        }
        return mc.player.getInventory().getSelectedSlot();
    }

    public boolean hasTexture(@NotNull Identifier texture) {
        try {
            return Minecraft.getInstance().getResourceManager().getResource(texture).isPresent();
        } catch (Exception e) {
            return false;
        }
    }

    @NotNull
    public ItemStack getOffhandStack() {
        if (mc.player == null) {
            return ItemStack.EMPTY;
        }
        return mc.player.getOffhandItem();
    }

    public void playClick() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    /** Armor points of a stack (1.21.2+ moved them into the attribute modifiers component). */
    public static int getArmorValue(@NotNull net.minecraft.world.item.ItemStack stack) {
        net.minecraft.world.item.component.ItemAttributeModifiers modifiers =
                stack.getOrDefault(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS,
                        net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY);
        double value = 0;
        for (net.minecraft.world.item.component.ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (entry.attribute().value() == net.minecraft.world.entity.ai.attributes.Attributes.ARMOR.value()) {
                value += entry.modifier().amount();
            }
        }
        return (int) Math.round(value);
    }

    @Nullable
    public static net.minecraft.world.item.Item getItem(@Nullable String id) {
        if (id == null) {
            return null;
        }
        Identifier key = Identifier.tryParse(id);
        if (key == null) {
            return null;
        }
        return BuiltInRegistries.ITEM.get(key).map(net.minecraft.core.Holder::value).orElse(null);
    }
}
