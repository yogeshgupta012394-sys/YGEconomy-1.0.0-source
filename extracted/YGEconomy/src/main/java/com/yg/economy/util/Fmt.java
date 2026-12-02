package com.yg.economy.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Money formatting. */
public final class Fmt {

    private static String symbol = "$";
    private static int decimals = 2;
    private static DecimalFormat format;

    private Fmt() {
    }

    public static void configure(String currencySymbol, int decimalPlaces) {
        symbol = currencySymbol == null ? "$" : currencySymbol;
        decimals = Math.max(0, Math.min(6, decimalPlaces));
        StringBuilder pattern = new StringBuilder("#,##0");
        if (decimals > 0) {
            pattern.append('.');
            for (int i = 0; i < decimals; i++) {
                pattern.append('0');
            }
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        format = new DecimalFormat(pattern.toString(), symbols);
    }

    public static String money(double amount) {
        if (format == null) {
            configure("$", 2);
        }
        return symbol + format.format(amount);
    }

    public static String plain(double amount) {
        if (format == null) {
            configure("$", 2);
        }
        return format.format(amount);
    }

    public static String symbol() {
        return symbol;
    }

    /** Parses "1k", "2.5m", "1b" or a plain number. Returns -1 on failure. */
    public static double parse(String input) {
        if (input == null) {
            return -1;
        }
        String s = input.trim().toLowerCase(Locale.ROOT).replace(",", "").replace("_", "");
        double multiplier = 1;
        if (s.endsWith("k")) {
            multiplier = 1_000;
            s = s.substring(0, s.length() - 1);
        } else if (s.endsWith("m")) {
            multiplier = 1_000_000;
            s = s.substring(0, s.length() - 1);
        } else if (s.endsWith("b")) {
            multiplier = 1_000_000_000;
            s = s.substring(0, s.length() - 1);
        }
        try {
            double value = Double.parseDouble(s) * multiplier;
            if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
                return -1;
            }
            return value;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static String duration(long millis) {
        long seconds = millis / 1000;
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;
        if (hours > 0) {
            return hours + "h " + minutes + "m";
        }
        if (minutes > 0) {
            return minutes + "m " + secs + "s";
        }
        return secs + "s";
    }
}
