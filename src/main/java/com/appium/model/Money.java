package com.appium.model;

import java.math.BigDecimal;

/** Reads the prices on the page. BigDecimal keeps 0.1 + 0.2 exactly 0.3, and a double does not. */
public final class Money {

    private Money() {}

    /** Reads the amount after the dollar sign, for example 29.99 from "Item total: $29.99". */
    public static BigDecimal parse(String text) {
        int dollar = text.indexOf('$');
        if (dollar < 0) {
            throw new IllegalArgumentException("No price in: " + text);
        }
        return new BigDecimal(text.substring(dollar + 1));
    }
}
