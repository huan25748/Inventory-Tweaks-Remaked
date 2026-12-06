package com.inventorytweaks.remaked;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The "move items" buttons, modelled on Inventory Profiles Next's Move All / Move Matching feature.
 * <p>
 * Everything is done with vanilla {@link ContainerInput#QUICK_MOVE} clicks (the same click shift+click sends), so the server
 * performs the transfer: it merges into existing stacks, fills empty slots and never desyncs. Modded containers work
 * too, because their own {@code quickMoveStack} decides where the stack lands.
 * <p>
 * Modes:
 * <ul>
 *   <li>{@link Mode#MATCHING}: only stacks whose item type already exists on the other side (IPN's default),</li>
 *   <li>{@link Mode#WITHOUT_HOTBAR}: everything except the hotbar,</li>
 *   <li>{@link Mode#ALL}: everything, hotbar included.</li>
 * </ul>
 */
public final class InvTweaksTransferHandler {

    public enum Mode {
        MATCHING,
        WITHOUT_HOTBAR,
        ALL
    }

    private InvTweaksTransferHandler() {
    }

    public static void transfer(ContainerSection from, ContainerSection to, Mode mode) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) {
            return;
        }
        IContainerManager manager = InvTweaks.getCurrentContainerManager();
        if (manager == null) {
            return;
        }

        List<Slot> source = manager.getSlots(from);
        List<Slot> destination = manager.getSlots(to);
        if (source == null || destination == null || source.isEmpty() || destination.isEmpty()) {
            return;
        }

        AbstractContainerMenu menu = manager.getContainer();
        int hotbarStart = source.size() - InvTweaksConst.INVENTORY_HOTBAR_SIZE;

        for (int i = 0; i < source.size(); i++) {
            Slot slot = source.get(i);
            ItemStack stack = slot.getItem();
            if (stack.isEmpty()) {
                continue;
            }
            // Hotbar only matters when moving out of the player inventory.
            if (from == ContainerSection.INVENTORY && mode == Mode.WITHOUT_HOTBAR && i >= hotbarStart) {
                continue;
            }
            if (mode == Mode.MATCHING && !destinationContains(destination, stack)) {
                continue;
            }
            // A normal shift-click: the server moves the stack for us.
            mc.gameMode.handleContainerInput(menu.containerId, slot.index, 0, ContainerInput.QUICK_MOVE, mc.player);
        }
    }

    private static boolean destinationContains(List<Slot> destination, ItemStack stack) {
        for (Slot slot : destination) {
            ItemStack candidate = slot.getItem();
            if (!candidate.isEmpty() && ItemStack.isSameItemSameComponents(candidate, stack)) {
                return true;
            }
        }
        return false;
    }
}
