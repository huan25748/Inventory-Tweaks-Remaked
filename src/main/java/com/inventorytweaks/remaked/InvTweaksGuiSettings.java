package com.inventorytweaks.remaked;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;

/**
 * The main options screen of the mod (the "..." button of the inventory and chests).
 */
public class InvTweaksGuiSettings extends Screen {

    protected final Screen parentScreen;
    @Nullable
    protected InvTweaksConfig config;
    private Button middleClickButton;
    private Button chestButtonsButton;
    private Button shortcutsButton;
    private Button autoRefillButton;
    private Button beforeBreakButton;

    public InvTweaksGuiSettings(@NotNull Screen parentScreen_) {
        super(Component.translatable("invtweaks.settings.title"));
        parentScreen = parentScreen_;
        InvTweaksConfigManager manager = InvTweaks.getConfigManager();
        config = (manager == null) ? null : manager.getConfig();
    }

    @Override
    protected void init() {
        if (config == null) {
            onClose();
            return;
        }
        int x = width / 2 - 155;
        int y = height / 4 + 8;

        middleClickButton = addRenderableWidget(Button.builder(Component.empty(), b -> toggle(InvTweaksConfig.PROP_ENABLE_MIDDLE_CLICK)).bounds(x, y, 150, 20).build());
        chestButtonsButton = addRenderableWidget(Button.builder(Component.empty(), b -> toggle(InvTweaksConfig.PROP_SHOW_CHEST_BUTTONS)).bounds(x + 160, y, 150, 20).build());
        shortcutsButton = addRenderableWidget(Button.builder(Component.empty(), b -> toggle(InvTweaksConfig.PROP_ENABLE_SHORTCUTS)).bounds(x, y + 24, 150, 20).build());
        autoRefillButton = addRenderableWidget(Button.builder(Component.empty(), b -> toggle(InvTweaksConfig.PROP_ENABLE_AUTO_REFILL)).bounds(x + 160, y + 24, 150, 20).build());
        beforeBreakButton = addRenderableWidget(Button.builder(Component.empty(), b -> toggle(InvTweaksConfig.PROP_AUTO_REFILL_BEFORE_BREAK)).bounds(x, y + 48, 150, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("invtweaks.settings.moreoptions"), b -> minecraft.gui.setScreen(new InvTweaksGuiSettingsAdvanced(this)))
                .bounds(x + 160, y + 48, 150, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("invtweaks.settings.rulesfile"), b -> openFile(InvTweaksConst.CONFIG_RULES_FILE, "invtweaks.settings.rulesfile.error"))
                .bounds(x, y + 84, 150, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("invtweaks.settings.treefile"), b -> openFile(InvTweaksConst.CONFIG_TREE_FILE, "invtweaks.settings.treefile.error"))
                .bounds(x + 160, y + 84, 150, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("invtweaks.settings.onlinehelp"), b -> openUrl(InvTweaksConst.HELP_URL))
                .bounds(x, y + 108, 150, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("invtweaks.help.shortcuts.title"), b -> minecraft.gui.setScreen(new InvTweaksGuiShortcutsHelp(this)))
                .bounds(x + 160, y + 108, 150, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("invtweaks.settings.exit"), b -> onClose())
                .bounds(width / 2 - 100, height / 4 + 168, 200, 20).build());

        refreshLabels();
    }

    protected void refreshLabels() {
        if (config == null) {
            return;
        }
        // The advanced screen inherits from this one but builds its own widgets, so every field can be null here.
        if (middleClickButton != null) {
            middleClickButton.setMessage(toggleLabel("invtweaks.settings.middleclick", InvTweaksConfig.PROP_ENABLE_MIDDLE_CLICK));
        }
        if (chestButtonsButton != null) {
            chestButtonsButton.setMessage(toggleLabel("invtweaks.settings.chestbuttons", InvTweaksConfig.PROP_SHOW_CHEST_BUTTONS));
        }
        if (shortcutsButton != null) {
            shortcutsButton.setMessage(toggleLabel("invtweaks.settings.shortcuts", InvTweaksConfig.PROP_ENABLE_SHORTCUTS));
        }
        if (autoRefillButton != null) {
            autoRefillButton.setMessage(toggleLabel("invtweaks.settings.autorefill", InvTweaksConfig.PROP_ENABLE_AUTO_REFILL));
        }
        if (beforeBreakButton != null) {
            beforeBreakButton.setMessage(toggleLabel("invtweaks.settings.beforebreak", InvTweaksConfig.PROP_AUTO_REFILL_BEFORE_BREAK));
        }
    }

    protected Component toggleLabel(String key, String property) {
        boolean enabled = config != null && !config.getProperty(property).equals(InvTweaksConfig.VALUE_FALSE);
        String state = enabled ? "invtweaks.settings.on" : "invtweaks.settings.off";
        return Component.translatable(key).append(": ").append(Component.translatable(state));
    }

    protected void toggle(String property) {
        if (config == null) {
            return;
        }
        boolean enabled = !config.getProperty(property).equals(InvTweaksConfig.VALUE_FALSE);
        config.setProperty(property, enabled ? InvTweaksConfig.VALUE_FALSE : InvTweaksConfig.VALUE_TRUE);
        refreshLabels();
    }

    protected void openFile(@NotNull File file, String errorKey) {
        try {
            if (!file.exists()) {
                file.getParentFile().mkdirs();
                file.createNewFile();
            }
            com.mojang.blaze3d.Blaze3D.openPath(file.toPath());
        } catch (Exception e) {
            InvTweaks.logInGameErrorStatic(errorKey, e);
        }
    }

    protected void openUrl(@NotNull String url) {
        try {
            com.mojang.blaze3d.Blaze3D.openUri(java.net.URI.create(url));
        } catch (Exception e) {
            InvTweaks.logInGameErrorStatic("invtweaks.settings.onlinehelp.error", e);
        }
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.centeredText(font, title, width / 2, 20, 0xFFFFFFFF);
        if (config != null) {
            String sortKey = net.minecraft.client.resources.language.I18n.get("invtweaks.settings.key") + " "
                    + Keys.getName(config.getSortKeyCode());
            guiGraphics.centeredText(font, sortKey, width / 2, height / 4 - 12, 0xFFAAAAAA);
        }
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parentScreen);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
