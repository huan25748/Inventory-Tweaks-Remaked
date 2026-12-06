package com.inventorytweaks.remaked;

import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mod entry point. Inventory Tweaks is a client-side mod: it never registers blocks, items or network payloads.
 */
@Mod(InventoryTweaksRemaked.MODID)
public class InventoryTweaksRemaked {

    public static final String MODID = "inventorytweaksremaked";
    public static final Logger LOGGER = LoggerFactory.getLogger("InventoryTweaks");

    public InventoryTweaksRemaked(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::registerKeyMappings);
        // Wire the version independent model to this platform layer.
        InvTweaksBridge.setLog(new InvTweaksBridge.Log() {
            @Override
            public void info(String message) {
                LOGGER.info(message);
            }

            @Override
            public void warn(String message) {
                LOGGER.warn(message);
            }

            @Override
            public void error(String message) {
                LOGGER.error(message);
            }
        });
        InvTweaksBridge.setGameLog(InvTweaks::logInGameStatic);
        InvTweaksBridge.setTreeFactory(InvTweaksItemTree::new);
    }

    private void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(InvTweaksKeys.SORT);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
