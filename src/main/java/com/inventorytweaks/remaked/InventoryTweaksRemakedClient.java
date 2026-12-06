package com.inventorytweaks.remaked;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Client side hooks. Replaces the 1.12 ClientProxy + Forge event bus handlers.
 */
@EventBusSubscriber(modid = InventoryTweaksRemaked.MODID, value = Dist.CLIENT)
public final class InventoryTweaksRemakedClient {

    private InventoryTweaksRemakedClient() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        InvTweaks invTweaks = InvTweaks.getInstance();
        if (invTweaks == null) {
            invTweaks = new InvTweaks(mc);
        }

        @Nullable Screen screen = mc.gui.screen();
        if (screen != null) {
            invTweaks.setTextboxMode(screen.getFocused() instanceof EditBox);
            if (screen instanceof AbstractContainerScreen<?> containerScreen) {
                invTweaks.onTickInGUI(containerScreen);
            } else {
                invTweaks.onTickInGUI(screen);
            }
        } else {
            invTweaks.setTextboxMode(false);
            invTweaks.onTickInGame();
        }
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> containerScreen) {
            InvTweaksGuiButtons.addButtons(containerScreen, event);
        }
    }

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        InvTweaksTooltipHandler.onRenderScreen(event);
        // Other mods may add their own buttons after our init hook, so keep the rows clear of them.
        InvTweaksGuiButtons.relayout(event.getScreen());
    }

    @SubscribeEvent
    public static void onMouseInput(InputEvent.MouseButton.Pre event) {
        if (event.getButton() != 2) {
            return;
        }
        if (!(InvTweaks.getInstance().getCurrentScreen() instanceof AbstractContainerScreen<?>)) {
            return;
        }
        // Swallow the middle button before any screen or other mod sees it, so mods that also sort on middle
        // click (Inventory Essentials and the like) cannot start a second, conflicting sort. Our own sorting
        // reads the physical button state on tick, so it still runs.
        InvTweaksConfigManager inputManager = InvTweaks.getConfigManager();
        if (inputManager != null && inputManager.getConfig() != null
                && inputManager.getConfig().getProperty(InvTweaksConfig.PROP_ENABLE_MIDDLE_CLICK)
                        .equals(InvTweaksConfig.VALUE_TRUE)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onMouseButtonPressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?>)) {
            return;
        }
        if (event.getButton() == 2) {
            // Middle click is used for sorting; cancel the vanilla click. In creative the vanilla "pick block"
            // would otherwise put a stack on the cursor, which the next sort then drops into the player inventory.
            InvTweaksConfigManager middleManager = InvTweaks.getConfigManager();
            if (middleManager != null && middleManager.getConfig() != null
                    && middleManager.getConfig().getProperty(InvTweaksConfig.PROP_ENABLE_MIDDLE_CLICK)
                            .equals(InvTweaksConfig.VALUE_TRUE)) {
                event.setCanceled(true);
            }
            return;
        }
        InvTweaksConfigManager manager = InvTweaks.getConfigManager();
        if (manager == null || manager.getConfig() == null || manager.getShortcutsHandler() == null) {
            return;
        }
        @Nullable InvTweaksConfig config = manager.getConfig();
        if (!config.getProperty(InvTweaksConfig.PROP_ENABLE_SHORTCUTS).equals("true")) {
            return;
        }
        if (manager.getShortcutsHandler().handleShortcut()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onItemPickup(ItemEntityPickupEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || event.getPlayer() != mc.player) {
            return;
        }
        InvTweaks invTweaks = InvTweaks.getInstance();
        if (invTweaks != null) {
            invTweaks.setItemPickupPending(true);
        }
    }
}
