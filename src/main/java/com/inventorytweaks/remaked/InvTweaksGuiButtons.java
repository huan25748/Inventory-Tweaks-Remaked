package com.inventorytweaks.remaked;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * Adds the Inventory Tweaks buttons to container screens.
 * <p>
 * In 1.12 the buttons were GuiButton instances injected into the container's buttonList; 1.21 screens own their widgets,
 * so they are added during {@code ScreenEvent.Init.Post}. The buttons themselves are drawn by {@link InvTweaksButton}.
 * <p>
 * Layout: the sorting/settings row sits on the top-right title row; the two transfer arrows sit at the right end of
 * their section - an up arrow on the player inventory label row (inventory -> container) and a down arrow on the
 * container's first row (container -> inventory).
 */
public final class InvTweaksGuiButtons {

    private static final int SPACING = 12;
    private static final int BUTTON = InvTweaksButton.SIZE;

    /** Buttons we added per screen, with the position they were originally placed at. */
    private static final Map<Screen, List<Placed>> PLACED = new WeakHashMap<>();

    /**
     * Buttons of other mods are often drawn by the mod itself (not registered as screen widgets), so they cannot be
     * detected at runtime. Inventory Profiles Next ships per-screen offsets for exactly this reason; these are the
     * values from its ModIntegrationHintsNG.json, applied as "move our row this many pixels further left".
     */
    private static final Map<String, Integer> GUI_OFFSETS = Map.of(
            "net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen", -42,
            "net.p3pp3rf1y.sophisticatedstorage.client.gui.StorageScreen", -40);

    /** The two transfer arrows are positioned independently, so they can sit further right than the sort row. */
    private static final Map<String, Integer> TRANSFER_OFFSETS = Map.of(
            "net.p3pp3rf1y.sophisticatedbackpacks.client.gui.BackpackScreen", -18,
            "net.p3pp3rf1y.sophisticatedstorage.client.gui.StorageScreen", -18);

    private static int guiOffset(Screen screen) {
        return lookupOffset(screen, GUI_OFFSETS);
    }

    private static int transferOffset(Screen screen) {
        return lookupOffset(screen, TRANSFER_OFFSETS);
    }

    private static boolean isSophisticatedScreen(Screen screen) {
        for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
            if (TRANSFER_OFFSETS.containsKey(type.getName())) {
                return true;
            }
        }
        return false;
    }

    private static int lookupOffset(Screen screen, Map<String, Integer> table) {
        for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
            Integer offset = table.get(type.getName());
            if (offset != null) {
                return offset;
            }
        }
        return 0;
    }

    private static final class Placed {
        final InvTweaksButton button;
        int homeX;
        int homeY;

        Placed(InvTweaksButton button, int homeX, int homeY) {
            this.button = button;
            this.homeX = homeX;
            this.homeY = homeY;
        }
    }

    private InvTweaksGuiButtons() {
    }

    private static final class Spec {
        final String symbol;
        final String tooltipKey;
        final Runnable action;

        Spec(String symbol, String tooltipKey, Runnable action) {
            this.symbol = symbol;
            this.tooltipKey = tooltipKey;
            this.action = action;
        }
    }

    public static void addButtons(AbstractContainerScreen<?> screen, ScreenEvent.Init.Post event) {
        InvTweaksConfigManager manager = InvTweaks.getConfigManager();
        if (manager == null || manager.getConfig() == null) {
            return;
        }
        InvTweaksConfig config = manager.getConfig();
        AbstractContainerMenu menu = screen.getMenu();

        if (!InvTweaksPlatform.showButtons(menu)) {
            return;
        }

        int guiLeft = ScreenAccessor.getGuiLeft(screen);
        int guiTop = ScreenAccessor.getGuiTop(screen);
        int guiWidth = ScreenAccessor.getImageWidth(screen);
        int rightEdge = guiLeft + guiWidth;
        int titleRowY = guiTop + 5;

        Map<ContainerSection, List<Slot>> slotMap = SlotMaps.getSlotMap(menu);
        boolean isValidChest = InvTweaksPlatform.isValidChest(menu);
        boolean hasChest = slotMap.containsKey(ContainerSection.CHEST);

        // Sorting row (s, v, h, settings), aligned to the right end of the title row. When the transfer arrows are
        // shown the row stops one button width earlier so they do not collide.
        List<Spec> row = new ArrayList<>();
        if (isValidChest && !config.getProperty(InvTweaksConfig.PROP_SHOW_CHEST_BUTTONS).equals("false")) {
            int rowSize = SlotMaps.getRowSize(menu);
            row.add(new Spec("s", "invtweaks.button.chest1.tooltip",
                    () -> sortChest(screen, SortingMethod.DEFAULT, rowSize)));
            if (rowSize <= 9) {
                row.add(new Spec("v", "invtweaks.button.chest2.tooltip",
                        () -> sortChest(screen, SortingMethod.VERTICAL, rowSize)));
                row.add(new Spec("h", "invtweaks.button.chest3.tooltip",
                        () -> sortChest(screen, SortingMethod.HORIZONTAL, rowSize)));
            }
        }
        row.add(new Spec("...", "invtweaks.button.settings.tooltip",
                () -> Minecraft.getInstance().gui.setScreen(new InvTweaksGuiSettings(screen))));

        int offset = guiOffset(screen);
        int rowRight = (hasChest ? rightEdge - 18 : rightEdge - 16) + offset;
        int rowX = findFreeX(screen, rowRight - SPACING * (row.size() - 1), rowRight + BUTTON, titleRowY, row.size());
        List<Placed> placed = new ArrayList<>();
        for (int i = 0; i < row.size(); i++) {
            Spec spec = row.get(i);
            addPlaced(screen, event, placed, new InvTweaksButton(rowX + i * SPACING, titleRowY,
                    spec.symbol, spec.tooltipKey, spec.action));
        }

        // Sophisticated Backpacks/Storage ship their own deposit/restock buttons on the very same row, so our
        // transfer arrows would overlap them. Their buttons cover the same functionality, so ours are skipped.
        if (!hasChest || !slotMap.containsKey(ContainerSection.INVENTORY) || isSophisticatedScreen(screen)) {
            return;
        }

        // Both transfer arrows sit side by side at the right end of the "Inventory" label row:
        // the left one (up) puts items into the container, the right one (down) takes them out.
        // Slot coordinates are GUI relative - add guiTop to get screen space (this was why the arrows sat too high).
        int inventoryY = guiTop + firstSlotY(menu, ContainerSection.INVENTORY) - 12;
        if (inventoryY > guiTop) {
            int transferShift = transferOffset(screen);
            int downX = rightEdge - 18 + transferShift;
            int upX = downX - SPACING;
            int pairX = findFreeX(screen, upX, downX + BUTTON, inventoryY, 2);

            addPlaced(screen, event, placed, new InvTweaksButton(pairX, inventoryY, "transfer_up",
                    "invtweaks.button.transfer_up.tooltip", () -> {
                        boolean shift = Keys.isDown(Keys.getCode("LSHIFT")) || Keys.isDown(Keys.getCode("RSHIFT"));
                        boolean alt = Keys.isDown(Keys.getCode("LALT")) || Keys.isDown(Keys.getCode("RALT"));
                        InvTweaksTransferHandler.Mode mode = (shift && alt)
                                ? InvTweaksTransferHandler.Mode.ALL
                                : (shift ? InvTweaksTransferHandler.Mode.WITHOUT_HOTBAR : InvTweaksTransferHandler.Mode.MATCHING);
                        InvTweaksTransferHandler.transfer(ContainerSection.INVENTORY, ContainerSection.CHEST, mode);
                    }));

            addPlaced(screen, event, placed, new InvTweaksButton(pairX + SPACING, inventoryY, "transfer_down",
                    "invtweaks.button.transfer_down.tooltip", () -> {
                        boolean shift = Keys.isDown(Keys.getCode("LSHIFT")) || Keys.isDown(Keys.getCode("RSHIFT"));
                        InvTweaksTransferHandler.transfer(ContainerSection.CHEST, ContainerSection.INVENTORY,
                                shift ? InvTweaksTransferHandler.Mode.ALL : InvTweaksTransferHandler.Mode.MATCHING);
                    }));
        }
        PLACED.put(screen, placed);
    }

    private static void addPlaced(Screen screen, ScreenEvent.Init.Post event, List<Placed> placed, InvTweaksButton button) {
        event.addListener(button);
        placed.add(new Placed(button, button.getX(), button.getY()));
    }

    /**
     * Other mods (Sophisticated Backpacks for one) add their own buttons to the same corners, sometimes after our
     * init hook ran. Called every frame: when one of our rows collides with a foreign widget it slides left in
     * 12px steps (and then down) until it is clear again.
     */
    public static void relayout(Screen screen) {
        List<Placed> mine = PLACED.get(screen);
        if (mine == null || mine.isEmpty()) {
            return;
        }
        // group by the row they were placed on
        Map<Integer, List<Placed>> rows = new java.util.LinkedHashMap<>();
        for (Placed p : mine) {
            rows.computeIfAbsent(p.homeY, k -> new ArrayList<>()).add(p);
        }
        for (List<Placed> group : rows.values()) {
            if (!rowCollides(screen, mine, group, 0, 0)) {
                continue;
            }
            boolean solved = false;
            for (int step = 1; step <= 12 && !solved; step++) {
                if (!rowCollides(screen, mine, group, -step * SPACING, 0)) {
                    apply(group, -step * SPACING, 0);
                    solved = true;
                }
            }
            for (int dy = 14; dy <= 42 && !solved; dy += 14) {
                if (!rowCollides(screen, mine, group, 0, dy)) {
                    apply(group, 0, dy);
                    solved = true;
                }
            }
        }
    }

    private static void apply(List<Placed> group, int dx, int dy) {
        for (Placed p : group) {
            p.button.setX(p.homeX + dx);
            p.button.setY(p.homeY + dy);
        }
        for (Placed p : group) {
            p.homeX = p.homeX + dx;
            p.homeY = p.homeY + dy;
        }
    }

    private static boolean rowCollides(Screen screen, List<Placed> mine, List<Placed> group, int dx, int dy) {
        for (Placed p : group) {
            int x0 = p.homeX + dx;
            int y0 = p.homeY + dy;
            for (GuiEventListener child : screen.children()) {
                if (child instanceof AbstractWidget widget && widget.visible && !isOurs(mine, widget)) {
                    if (x0 < widget.getX() + widget.getWidth() && x0 + BUTTON > widget.getX()
                            && y0 < widget.getY() + widget.getHeight() && y0 + BUTTON > widget.getY()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isOurs(List<Placed> mine, AbstractWidget widget) {
        for (Placed p : mine) {
            if (p.button == widget) {
                return true;
            }
        }
        return false;
    }

    private static int firstSlotY(AbstractContainerMenu menu, ContainerSection section) {
        List<Slot> slots = SlotMaps.getSlotMap(menu).get(section);
        if (slots == null || slots.isEmpty()) {
            return Integer.MIN_VALUE;
        }
        return slots.get(0).y;
    }

    /**
     * Slides a button (or a row of buttons) left, and then down, until it does not overlap widgets that the screen
     * already has - that is what happens on modded GUIs which draw their own buttons in the same corner.
     */
    private static int findFreeX(AbstractContainerScreen<?> screen, int defaultX, int rowRight, int y, int count) {
        int rowWidth = SPACING * (count - 1) + BUTTON;
        for (int step = 0; step <= 10; step++) {
            int x = defaultX - step * SPACING;
            if (!overlapsWidgets(screen, x, y, x + rowWidth, y + BUTTON)) {
                return x;
            }
        }
        return defaultX;
    }

    private static boolean overlapsWidgets(AbstractContainerScreen<?> screen, int x0, int y0, int x1, int y1) {
        for (GuiEventListener child : screen.children()) {
            if (child instanceof AbstractWidget widget && widget.visible) {
                if (x0 < widget.getX() + widget.getWidth() && x1 > widget.getX()
                        && y0 < widget.getY() + widget.getHeight() && y1 > widget.getY()) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void sortChest(AbstractContainerScreen<?> screen, SortingMethod method, int rowSize) {
        InvTweaksConfigManager manager = InvTweaks.getConfigManager();
        if (manager == null || manager.getConfig() == null) {
            return;
        }
        try {
            new InvTweaksHandlerSorting(Minecraft.getInstance(), manager.getConfig(), ContainerSection.CHEST, method, rowSize).sort();
        } catch (Exception e) {
            InvTweaks.logInGameErrorStatic("invtweaks.sort.chest.error", e);
        }
    }

    /**
     * Kept for parity with the 1.12 layout code, which re-created the buttons when NEI/JEI or the recipe book toggled.
     * 1.21 screens keep their widgets, so nothing has to be done here.
     */
    public static void updateButtons(AbstractContainerScreen<?> screen) {
        // no-op
    }
}
