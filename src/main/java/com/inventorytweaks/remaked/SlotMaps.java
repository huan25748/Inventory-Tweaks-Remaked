package com.inventorytweaks.remaked;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.StonecutterMenu;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Maps the slots of a container onto the sections used by Inventory Tweaks.
 * <p>
 * The 1.12 mod patched every Container class with ASM in order to get this information. NeoForge 1.21 does not allow
 * that any more, so the mapping is deduced from the vanilla menu classes, from the player's own inventory (which is
 * part of nearly every menu) and, as a last resort, from the slot positions.
 */
public final class SlotMaps {

    private SlotMaps() {
    }

    @NotNull
    public static Map<ContainerSection, List<Slot>> getSlotMap(@NotNull AbstractContainerMenu menu) {
        if (menu.getClass().isAnnotationPresent(IgnoreContainer.class)) {
            return new HashMap<>();
        }

        // Annotation based (modded) containers
        ChestContainer chestAnnotation = menu.getClass().getAnnotation(ChestContainer.class);
        if (chestAnnotation != null) {
            return chestSlots(menu.slots);
        }

        if (isCreativeMenu(menu)) {
            return playerInventorySlots(menu.slots);
        }

        if (menu instanceof InventoryMenu) {
            return containerPlayerSlots(menu.slots);
        }
        if (menu instanceof CraftingMenu) {
            return containerWorkbenchSlots(menu.slots);
        }
        if (menu instanceof FurnaceMenu) {
            return containerFurnaceSlots(menu.slots);
        }
        if (menu instanceof BrewingStandMenu) {
            return containerBrewingSlots(menu.slots);
        }
        if (menu instanceof EnchantmentMenu) {
            return containerEnchantmentSlots(menu.slots);
        }
        if (menu instanceof AnvilMenu) {
            return containerRepairSlots(menu.slots);
        }
        if (menu instanceof GrindstoneMenu) {
            return containerGrindstoneSlots(menu.slots);
        }
        if (menu instanceof SmithingMenu) {
            return containerSmithingSlots(menu.slots);
        }
        if (menu instanceof LoomMenu) {
            return containerLoomSlots(menu.slots);
        }
        if (menu instanceof StonecutterMenu) {
            return containerStonecutterSlots(menu.slots);
        }
        if (menu instanceof CartographyTableMenu) {
            return containerCartographySlots(menu.slots);
        }
        if (menu instanceof BeaconMenu) {
            return containerBeaconSlots(menu.slots);
        }
        if (menu instanceof MerchantMenu) {
            return containerMerchantSlots(menu.slots);
        }
        if (menu instanceof ChestMenu || menu instanceof ShulkerBoxMenu || menu instanceof DispenserMenu
                || menu instanceof HopperMenu || menu instanceof CrafterMenu) {
            return chestSlots(menu.slots);
        }

        // Modded or unknown containers: the player inventory is always placed at the end.
        return unknownContainerSlots(menu.slots);
    }

    private static boolean isCreativeMenu(@NotNull AbstractContainerMenu menu) {
        return menu.getClass().getName().startsWith("net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen");
    }

    /**
     * Uses the player's own inventory to locate INVENTORY / HOTBAR / ARMOR slots. Works for every menu that keeps the
     * vanilla player inventory slots.
     */
    @NotNull
    public static Map<ContainerSection, List<Slot>> playerInventorySlots(@NotNull List<Slot> slots) {
        @NotNull Map<ContainerSection, List<Slot>> slotRefs = new LinkedHashMap<>();
        @Nullable Inventory playerInventory = null;
        @Nullable net.minecraft.client.player.LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            playerInventory = player.getInventory();
        }

        @NotNull List<Slot> hotbar = new ArrayList<>();
        @NotNull List<Slot> main = new ArrayList<>();
        @NotNull List<Slot> armor = new ArrayList<>();

        if (playerInventory != null) {
            for (Slot slot : slots) {
                if (slot.container != playerInventory) {
                    continue;
                }
                int index = slot.getContainerSlot();
                if (index >= 0 && index < 9) {
                    hotbar.add(slot);
                } else if (index >= 9 && index < 36) {
                    main.add(slot);
                } else if (index >= 36 && index < 40) {
                    armor.add(slot);
                }
            }
        }

        if (hotbar.isEmpty() && main.isEmpty()) {
            // Fallback: the inventory always ends the menu.
            return unknownContainerSlots(slots);
        }

        hotbar.sort(Comparator.comparingInt(Slot::getContainerSlot));
        main.sort(Comparator.comparingInt(Slot::getContainerSlot));
        armor.sort(Comparator.comparingInt(Slot::getContainerSlot));

        // The 1.12 section order is: main inventory first, hotbar last (hotbar = indexes 27..35).
        @NotNull List<Slot> inventory = new ArrayList<>(main);
        inventory.addAll(hotbar);

        slotRefs.put(ContainerSection.INVENTORY, inventory);
        slotRefs.put(ContainerSection.INVENTORY_HOTBAR, hotbar);
        slotRefs.put(ContainerSection.INVENTORY_NOT_HOTBAR, main);
        if (!armor.isEmpty()) {
            slotRefs.put(ContainerSection.ARMOR, armor);
        }
        return slotRefs;
    }

    @NotNull
    public static Map<ContainerSection, List<Slot>> containerPlayerSlots(@NotNull List<Slot> slots) {
        @NotNull Map<ContainerSection, List<Slot>> slotRefs = new LinkedHashMap<>();
        slotRefs.put(ContainerSection.CRAFTING_OUT, slots.subList(0, 1));
        slotRefs.put(ContainerSection.CRAFTING_IN, slots.subList(1, 5));
        slotRefs.put(ContainerSection.ARMOR, slots.subList(5, 9));
        slotRefs.put(ContainerSection.INVENTORY, slots.subList(9, 45));
        slotRefs.put(ContainerSection.INVENTORY_NOT_HOTBAR, slots.subList(9, 36));
        slotRefs.put(ContainerSection.INVENTORY_HOTBAR, slots.subList(36, 45));
        return slotRefs;
    }

    @NotNull
    public static Map<ContainerSection, List<Slot>> chestSlots(@NotNull List<Slot> slots) {
        @NotNull Map<ContainerSection, List<Slot>> slotRefs = new LinkedHashMap<>();
        int size = slots.size();
        if (size < InvTweaksConst.INVENTORY_SIZE) {
            slotRefs.put(ContainerSection.CHEST, new ArrayList<>(slots));
            return slotRefs;
        }
        slotRefs.put(ContainerSection.CHEST, slots.subList(0, size - InvTweaksConst.INVENTORY_SIZE));
        slotRefs.put(ContainerSection.INVENTORY, slots.subList(size - InvTweaksConst.INVENTORY_SIZE, size));
        slotRefs.put(ContainerSection.INVENTORY_NOT_HOTBAR, slots.subList(size - InvTweaksConst.INVENTORY_SIZE, size - InvTweaksConst.HOTBAR_SIZE));
        slotRefs.put(ContainerSection.INVENTORY_HOTBAR, slots.subList(size - InvTweaksConst.HOTBAR_SIZE, size));
        return slotRefs;
    }

    @NotNull
    public static Map<ContainerSection, List<Slot>> containerFurnaceSlots(@NotNull List<Slot> slots) {
        @NotNull Map<ContainerSection, List<Slot>> slotRefs = new LinkedHashMap<>();
        slotRefs.put(ContainerSection.FURNACE_IN, slots.subList(0, 1));
        slotRefs.put(ContainerSection.FURNACE_FUEL, slots.subList(1, 2));
        slotRefs.put(ContainerSection.FURNACE_OUT, slots.subList(2, 3));
        addInventory(slotRefs, slots, 3);
        return slotRefs;
    }

    @NotNull
    public static Map<ContainerSection, List<Slot>> containerWorkbenchSlots(@NotNull List<Slot> slots) {
        @NotNull Map<ContainerSection, List<Slot>> slotRefs = new LinkedHashMap<>();
        slotRefs.put(ContainerSection.CRAFTING_OUT, slots.subList(0, 1));
        slotRefs.put(ContainerSection.CRAFTING_IN, slots.subList(1, 10));
        addInventory(slotRefs, slots, 10);
        return slotRefs;
    }

    @NotNull
    public static Map<ContainerSection, List<Slot>> containerEnchantmentSlots(@NotNull List<Slot> slots) {
        @NotNull Map<ContainerSection, List<Slot>> slotRefs = new LinkedHashMap<>();
        slotRefs.put(ContainerSection.ENCHANTMENT, slots.subList(0, 1));
        addInventory(slotRefs, slots, 2);
        return slotRefs;
    }

    @NotNull
    public static Map<ContainerSection, List<Slot>> containerBrewingSlots(@NotNull List<Slot> slots) {
        @NotNull Map<ContainerSection, List<Slot>> slotRefs = new LinkedHashMap<>();
        slotRefs.put(ContainerSection.BREWING_BOTTLES, slots.subList(0, 3));
        slotRefs.put(ContainerSection.BREWING_INGREDIENT, slots.subList(3, 4));
        addInventory(slotRefs, slots, 4);
        return slotRefs;
    }

    @NotNull
    public static Map<ContainerSection, List<Slot>> containerRepairSlots(@NotNull List<Slot> slots) {
        @NotNull Map<ContainerSection, List<Slot>> slotRefs = new LinkedHashMap<>();
        slotRefs.put(ContainerSection.CRAFTING_IN, slots.subList(0, 2));
        slotRefs.put(ContainerSection.CRAFTING_OUT, slots.subList(2, 3));
        addInventory(slotRefs, slots, 3);
        return slotRefs;
    }

    @NotNull
    public static Map<ContainerSection, List<Slot>> containerGrindstoneSlots(@NotNull List<Slot> slots) {
        @NotNull Map<ContainerSection, List<Slot>> slotRefs = new LinkedHashMap<>();
        slotRefs.put(ContainerSection.CRAFTING_IN, slots.subList(0, 2));
        slotRefs.put(ContainerSection.CRAFTING_OUT, slots.subList(2, 3));
        addInventory(slotRefs, slots, 3);
        return slotRefs;
    }

    @NotNull
    public static Map<ContainerSection, List<Slot>> containerSmithingSlots(@NotNull List<Slot> slots) {
        @NotNull Map<ContainerSection, List<Slot>> slotRefs = new LinkedHashMap<>();
        slotRefs.put(ContainerSection.CRAFTING_IN, slots.subList(0, 3));
        slotRefs.put(ContainerSection.CRAFTING_OUT, slots.subList(3, 4));
        addInventory(slotRefs, slots, 4);
        return slotRefs;
    }

    @NotNull
    public static Map<ContainerSection, List<Slot>> containerLoomSlots(@NotNull List<Slot> slots) {
        @NotNull Map<ContainerSection, List<Slot>> slotRefs = new LinkedHashMap<>();
        slotRefs.put(ContainerSection.CRAFTING_IN, slots.subList(0, 3));
        slotRefs.put(ContainerSection.CRAFTING_OUT, slots.subList(3, 4));
        addInventory(slotRefs, slots, 4);
        return slotRefs;
    }

    @NotNull
    public static Map<ContainerSection, List<Slot>> containerStonecutterSlots(@NotNull List<Slot> slots) {
        @NotNull Map<ContainerSection, List<Slot>> slotRefs = new LinkedHashMap<>();
        slotRefs.put(ContainerSection.CRAFTING_IN, slots.subList(0, 1));
        slotRefs.put(ContainerSection.CRAFTING_OUT, slots.subList(1, 2));
        addInventory(slotRefs, slots, 2);
        return slotRefs;
    }

    @NotNull
    public static Map<ContainerSection, List<Slot>> containerCartographySlots(@NotNull List<Slot> slots) {
        @NotNull Map<ContainerSection, List<Slot>> slotRefs = new LinkedHashMap<>();
        slotRefs.put(ContainerSection.CRAFTING_IN, slots.subList(0, 2));
        slotRefs.put(ContainerSection.CRAFTING_OUT, slots.subList(2, 3));
        addInventory(slotRefs, slots, 3);
        return slotRefs;
    }

    @NotNull
    public static Map<ContainerSection, List<Slot>> containerBeaconSlots(@NotNull List<Slot> slots) {
        @NotNull Map<ContainerSection, List<Slot>> slotRefs = new LinkedHashMap<>();
        slotRefs.put(ContainerSection.CHEST, slots.subList(0, 1));
        addInventory(slotRefs, slots, 1);
        return slotRefs;
    }

    @NotNull
    public static Map<ContainerSection, List<Slot>> containerMerchantSlots(@NotNull List<Slot> slots) {
        @NotNull Map<ContainerSection, List<Slot>> slotRefs = new LinkedHashMap<>();
        slotRefs.put(ContainerSection.CRAFTING_IN, slots.subList(0, 2));
        slotRefs.put(ContainerSection.CRAFTING_OUT, slots.subList(2, 3));
        addInventory(slotRefs, slots, 3);
        return slotRefs;
    }

    private static void addInventory(@NotNull Map<ContainerSection, List<Slot>> slotRefs, @NotNull List<Slot> slots, int start) {
        int size = slots.size();
        if (size - start < InvTweaksConst.INVENTORY_SIZE) {
            if (start < size) {
                slotRefs.put(ContainerSection.CHEST, slots.subList(start, size));
            }
            return;
        }
        slotRefs.put(ContainerSection.INVENTORY, slots.subList(size - InvTweaksConst.INVENTORY_SIZE, size));
        slotRefs.put(ContainerSection.INVENTORY_NOT_HOTBAR, slots.subList(size - InvTweaksConst.INVENTORY_SIZE, size - InvTweaksConst.HOTBAR_SIZE));
        slotRefs.put(ContainerSection.INVENTORY_HOTBAR, slots.subList(size - InvTweaksConst.HOTBAR_SIZE, size));
    }

    @NotNull
    public static Map<ContainerSection, List<Slot>> unknownContainerSlots(@NotNull List<Slot> slots) {
        @NotNull Map<ContainerSection, List<Slot>> slotRefs = new LinkedHashMap<>();

        // Many modded menus (Sophisticated Storage/Backpacks among them) add the player inventory in the middle of
        // the slot list and append extra/upgrade slots afterwards. Assuming "the last 36 slots are the inventory"
        // then mixes player slots into the chest section, so sorting can shuffle chest items into the player
        // inventory. Locate the player slots by their container instead and use everything before them as the chest.
        @Nullable Inventory playerInventory = null;
        @Nullable net.minecraft.client.player.LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            playerInventory = player.getInventory();
        }

        @Nullable List<Slot> playerSlots = null;
        int playerSlotsBefore = -1;
        if (playerInventory != null) {
            for (int i = 0; i < slots.size(); i++) {
                Slot slot = slots.get(i);
                if (slot.container == playerInventory && slot.getContainerSlot() >= 0 && slot.getContainerSlot() < 40) {
                    if (playerSlots == null) {
                        playerSlots = new ArrayList<>();
                        playerSlotsBefore = i;
                    }
                    playerSlots.add(slot);
                }
            }
        }

        if (playerSlots != null && !playerSlots.isEmpty()) {
            @NotNull List<Slot> hotbar = new ArrayList<>();
            @NotNull List<Slot> main = new ArrayList<>();
            @NotNull List<Slot> armor = new ArrayList<>();
            for (Slot slot : playerSlots) {
                int index = slot.getContainerSlot();
                if (index >= 0 && index < 9) {
                    hotbar.add(slot);
                } else if (index >= 9 && index < 36) {
                    main.add(slot);
                } else if (index >= 36 && index < 40) {
                    armor.add(slot);
                }
            }
            main.sort(Comparator.comparingInt(Slot::getContainerSlot));
            hotbar.sort(Comparator.comparingInt(Slot::getContainerSlot));

            @NotNull List<Slot> chest = new ArrayList<>();
            for (int i = 0; i < playerSlotsBefore; i++) {
                chest.add(slots.get(i));
            }
            if (chest.isEmpty()) {
                for (Slot slot : slots) {
                    if (slot.container != playerInventory) {
                        chest.add(slot);
                    }
                }
            }

            @NotNull List<Slot> inventory = new ArrayList<>(main);
            inventory.addAll(hotbar);
            slotRefs.put(ContainerSection.CHEST, chest);
            slotRefs.put(ContainerSection.INVENTORY, inventory);
            slotRefs.put(ContainerSection.INVENTORY_NOT_HOTBAR, main);
            slotRefs.put(ContainerSection.INVENTORY_HOTBAR, hotbar);
            if (!armor.isEmpty()) {
                slotRefs.put(ContainerSection.ARMOR, armor);
            }
            return slotRefs;
        }

        int size = slots.size();
        if (size >= InvTweaksConst.INVENTORY_SIZE) {
            slotRefs.put(ContainerSection.CHEST, slots.subList(0, size - InvTweaksConst.INVENTORY_SIZE));
            slotRefs.put(ContainerSection.INVENTORY, slots.subList(size - InvTweaksConst.INVENTORY_SIZE, size));
            slotRefs.put(ContainerSection.INVENTORY_NOT_HOTBAR, slots.subList(size - InvTweaksConst.INVENTORY_SIZE, size - InvTweaksConst.HOTBAR_SIZE));
            slotRefs.put(ContainerSection.INVENTORY_HOTBAR, slots.subList(size - InvTweaksConst.HOTBAR_SIZE, size));
        } else {
            slotRefs.put(ContainerSection.CHEST, new ArrayList<>(slots));
        }

        return slotRefs;
    }

    /**
     * @return the number of columns of the "chest" part of the container, deduced from the slot positions.
     */
    public static int getRowSize(@Nullable AbstractContainerMenu menu) {
        if (menu == null) {
            return InvTweaksConst.INVENTORY_ROW_SIZE;
        }
        Map<ContainerSection, List<Slot>> map = getSlotMap(menu);
        List<Slot> chest = map.get(ContainerSection.CHEST);
        if (chest == null || chest.isEmpty()) {
            return InvTweaksConst.INVENTORY_ROW_SIZE;
        }
        int rows = 0;
        int previousX = Integer.MIN_VALUE;
        for (Slot slot : chest) {
            if (slot.x != previousX) {
                rows++;
                previousX = slot.x;
            }
        }
        return Math.max(1, Math.min(InvTweaksConst.INVENTORY_ROW_SIZE, rows));
    }
}
