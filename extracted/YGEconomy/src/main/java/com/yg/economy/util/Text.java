package com.yg.economy.util;

import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.List;

/** Small colour helpers. */
public final class Text {

    private Text() {
    }

    public static String c(String input) {
        return input == null ? "" : ChatColor.translateAlternateColorCodes('&', input);
    }

    public static List<String> c(List<String> input) {
        List<String> out = new ArrayList<>();
        if (input == null) {
            return out;
        }
        for (String line : input) {
            out.add(c(line));
        }
        return out;
    }

    public static String strip(String input) {
        return ChatColor.stripColor(c(input));
    }

    public static String bar() {
        return c("&8&m                                        ");
    }
}
