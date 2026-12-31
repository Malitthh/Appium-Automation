package com.appium.model;

import java.math.BigDecimal;

/** The three amounts at the bottom of an order. */
public record OrderTotals(BigDecimal items, BigDecimal tax, BigDecimal total) {}
