package de.opalium.trade.util;

import net.md_5.bungee.api.ChatColor;

/**
 * Utility for translating legacy color codes and simple placeholder replacement.
 */
public final class MessageUtil {

    private MessageUtil() {
    }

    public static String color(String input) {
        if (input == null) {
            return "";
        }
        return ChatColor.translateAlternateColorCodes('&', input);
    }

    public static String replace(String input, String placeholder, String value) {
        if (input == null) {
            return "";
        }
        return input.replace(placeholder, value);
    }
}
