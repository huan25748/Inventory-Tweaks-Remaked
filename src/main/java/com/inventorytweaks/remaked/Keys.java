package com.inventorytweaks.remaked;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;

import java.util.HashMap;
import java.util.Map;

/**
 * Platform key handling for Minecraft 26.3, where GLFW was replaced by SDL and the input layer exposes its own
 * {@link InputConstants} key codes.
 * Keyboard keys use their InputConstants key code, mouse buttons use -(100 + button).
 */
public final class Keys {
    /** Mouse buttons are stored as negative key codes, like Minecraft's InputConstants (left button = -100). */
    public static final int MOUSE_OFFSET = 100;
    public static final int MOUSE_BASE = -100;

    private static final Map<String, Integer> NAMES = new HashMap<>();

    static {
        for (int i = 0; i <= 12; i++) {
            NAMES.put("BUTTON" + i, MOUSE_BASE + i);
            NAMES.put("MOUSE" + i, MOUSE_BASE + i);
        }

        NAMES.put("SPACE", InputConstants.KEY_SPACE);
        NAMES.put("APOSTROPHE", InputConstants.KEY_APOSTROPHE);
        NAMES.put("COMMA", InputConstants.KEY_COMMA);
        NAMES.put("MINUS", InputConstants.KEY_MINUS);
        NAMES.put("PERIOD", InputConstants.KEY_PERIOD);
        NAMES.put("SLASH", InputConstants.KEY_SLASH);
        NAMES.put("SEMICOLON", InputConstants.KEY_SEMICOLON);
        NAMES.put("EQUALS", InputConstants.KEY_EQUALS);
        NAMES.put("LBRACKET", InputConstants.KEY_LBRACKET);
        NAMES.put("BACKSLASH", InputConstants.KEY_BACKSLASH);
        NAMES.put("RBRACKET", InputConstants.KEY_RBRACKET);
        NAMES.put("GRAVE", InputConstants.KEY_GRAVE);
        NAMES.put("ESCAPE", InputConstants.KEY_ESCAPE);
        NAMES.put("RETURN", InputConstants.KEY_RETURN);
        NAMES.put("ENTER", InputConstants.KEY_RETURN);
        NAMES.put("TAB", InputConstants.KEY_TAB);
        NAMES.put("BACK", InputConstants.KEY_BACKSPACE);
        NAMES.put("BACKSPACE", InputConstants.KEY_BACKSPACE);
        NAMES.put("INSERT", InputConstants.KEY_INSERT);
        NAMES.put("DELETE", InputConstants.KEY_DELETE);
        NAMES.put("RIGHT", InputConstants.KEY_RIGHT);
        NAMES.put("LEFT", InputConstants.KEY_LEFT);
        NAMES.put("DOWN", InputConstants.KEY_DOWN);
        NAMES.put("UP", InputConstants.KEY_UP);
        NAMES.put("PAGEUP", InputConstants.KEY_PAGEUP);
        NAMES.put("PAGEDOWN", InputConstants.KEY_PAGEDOWN);
        NAMES.put("HOME", InputConstants.KEY_HOME);
        NAMES.put("END", InputConstants.KEY_END);
        NAMES.put("CAPITAL", InputConstants.KEY_CAPSLOCK);
        NAMES.put("CAPSLOCK", InputConstants.KEY_CAPSLOCK);
        NAMES.put("NUMLOCK", InputConstants.KEY_NUMLOCK);
        NAMES.put("SCROLL", InputConstants.KEY_SCROLLLOCK);
        NAMES.put("PRINTSCREEN", InputConstants.KEY_PRINTSCREEN);
        NAMES.put("PAUSE", InputConstants.KEY_PAUSE);
        NAMES.put("ADD", InputConstants.KEY_ADD);
        NAMES.put("MULTIPLY", InputConstants.KEY_MULTIPLY);
        NAMES.put("LSHIFT", InputConstants.KEY_LSHIFT);
        NAMES.put("RSHIFT", InputConstants.KEY_RSHIFT);
        NAMES.put("LCONTROL", InputConstants.KEY_LCONTROL);
        NAMES.put("RCONTROL", InputConstants.KEY_RCONTROL);
        NAMES.put("LALT", InputConstants.KEY_LALT);
        NAMES.put("RALT", InputConstants.KEY_RALT);
        NAMES.put("LWIN", InputConstants.KEY_LGUI);
        NAMES.put("RWIN", InputConstants.KEY_RGUI);
        NAMES.put("A", InputConstants.KEY_A);
        NAMES.put("B", InputConstants.KEY_B);
        NAMES.put("C", InputConstants.KEY_C);
        NAMES.put("D", InputConstants.KEY_D);
        NAMES.put("E", InputConstants.KEY_E);
        NAMES.put("F", InputConstants.KEY_F);
        NAMES.put("G", InputConstants.KEY_G);
        NAMES.put("H", InputConstants.KEY_H);
        NAMES.put("I", InputConstants.KEY_I);
        NAMES.put("J", InputConstants.KEY_J);
        NAMES.put("K", InputConstants.KEY_K);
        NAMES.put("L", InputConstants.KEY_L);
        NAMES.put("M", InputConstants.KEY_M);
        NAMES.put("N", InputConstants.KEY_N);
        NAMES.put("O", InputConstants.KEY_O);
        NAMES.put("P", InputConstants.KEY_P);
        NAMES.put("Q", InputConstants.KEY_Q);
        NAMES.put("R", InputConstants.KEY_R);
        NAMES.put("S", InputConstants.KEY_S);
        NAMES.put("T", InputConstants.KEY_T);
        NAMES.put("U", InputConstants.KEY_U);
        NAMES.put("V", InputConstants.KEY_V);
        NAMES.put("W", InputConstants.KEY_W);
        NAMES.put("X", InputConstants.KEY_X);
        NAMES.put("Y", InputConstants.KEY_Y);
        NAMES.put("Z", InputConstants.KEY_Z);
        NAMES.put("0", InputConstants.KEY_0);
        NAMES.put("1", InputConstants.KEY_1);
        NAMES.put("2", InputConstants.KEY_2);
        NAMES.put("3", InputConstants.KEY_3);
        NAMES.put("4", InputConstants.KEY_4);
        NAMES.put("5", InputConstants.KEY_5);
        NAMES.put("6", InputConstants.KEY_6);
        NAMES.put("7", InputConstants.KEY_7);
        NAMES.put("8", InputConstants.KEY_8);
        NAMES.put("9", InputConstants.KEY_9);
        NAMES.put("F1", InputConstants.KEY_F1);
        NAMES.put("F2", InputConstants.KEY_F2);
        NAMES.put("F3", InputConstants.KEY_F3);
        NAMES.put("F4", InputConstants.KEY_F4);
        NAMES.put("F5", InputConstants.KEY_F5);
        NAMES.put("F6", InputConstants.KEY_F6);
        NAMES.put("F7", InputConstants.KEY_F7);
        NAMES.put("F8", InputConstants.KEY_F8);
        NAMES.put("F9", InputConstants.KEY_F9);
        NAMES.put("F10", InputConstants.KEY_F10);
        NAMES.put("F11", InputConstants.KEY_F11);
        NAMES.put("F12", InputConstants.KEY_F12);
        NAMES.put("F13", InputConstants.KEY_F13);
        NAMES.put("F14", InputConstants.KEY_F14);
        NAMES.put("F15", InputConstants.KEY_F15);
        NAMES.put("F16", InputConstants.KEY_F16);
        NAMES.put("F17", InputConstants.KEY_F17);
        NAMES.put("F18", InputConstants.KEY_F18);
        NAMES.put("F19", InputConstants.KEY_F19);
        NAMES.put("F20", InputConstants.KEY_F20);
        NAMES.put("F21", InputConstants.KEY_F21);
        NAMES.put("F22", InputConstants.KEY_F22);
        NAMES.put("F23", InputConstants.KEY_F23);
        NAMES.put("F24", InputConstants.KEY_F24);
        NAMES.put("NUMPAD0", InputConstants.KEY_NUMPAD0);
        NAMES.put("NUMPAD1", InputConstants.KEY_NUMPAD1);
        NAMES.put("NUMPAD2", InputConstants.KEY_NUMPAD2);
        NAMES.put("NUMPAD3", InputConstants.KEY_NUMPAD3);
        NAMES.put("NUMPAD4", InputConstants.KEY_NUMPAD4);
        NAMES.put("NUMPAD5", InputConstants.KEY_NUMPAD5);
        NAMES.put("NUMPAD6", InputConstants.KEY_NUMPAD6);
        NAMES.put("NUMPAD7", InputConstants.KEY_NUMPAD7);
        NAMES.put("NUMPAD8", InputConstants.KEY_NUMPAD8);
        NAMES.put("NUMPAD9", InputConstants.KEY_NUMPAD9);
        NAMES.put("NUMPADENTER", InputConstants.KEY_NUMPADENTER);
        NAMES.put("DECIMAL", InputConstants.KEY_NUMPADCOMMA);
    }

    private Keys() {
    }

    public static int getCode(String name) {
        if (name == null) {
            return 0;
        }
        String key = name.trim().toUpperCase();
        if (key.isEmpty()) {
            return 0;
        }
        if (key.startsWith("KEY_")) {
            key = key.substring(4);
        }
        if (key.equals("LMENU")) {
            key = "LALT";
        } else if (key.equals("RMENU")) {
            key = "RALT";
        }
        Integer code = NAMES.get(key);
        if (code != null) {
            return code;
        }
        try {
            return Integer.parseInt(key);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static String getName(int code) {
        for (Map.Entry<String, Integer> entry : NAMES.entrySet()) {
            if (entry.getValue() == code && !entry.getKey().startsWith("BUTTON") && !entry.getKey().startsWith("MOUSE")) {
                return entry.getKey();
            }
        }
        return String.valueOf(code);
    }

    public static boolean isDown(int code) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return false;
        }
        if (code < 0) {
            return switch (code - MOUSE_BASE) {
                case 0 -> mc.mouseHandler.isLeftPressed();
                case 1 -> mc.mouseHandler.isRightPressed();
                case 2 -> mc.mouseHandler.isMiddlePressed();
                default -> false;
            };
        }
        return code != 0 && InputConstants.isKeyDown(code);
    }

    public static boolean isMouseDown(int button) {
        return isDown(MOUSE_BASE + button);
    }
}
