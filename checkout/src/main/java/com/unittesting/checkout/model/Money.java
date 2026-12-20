package com.unittesting.checkout.model;

/** Formats an amount in cents: 130 -> "1,30 €", -180 -> "-1,80 €". */
public final class Money {
    private Money() {
    }

    public static String format(int cents) {
        String sign = cents < 0 ? "-" : "";
        int abs = Math.abs(cents);
        return String.format("%s%d,%02d €", sign, abs / 100, abs % 100);
    }
}
