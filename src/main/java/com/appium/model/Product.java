package com.appium.model;

import java.math.BigDecimal;

/** A product of the shop. The number is the one that the links into the app use. */
public record Product(int number, String name, BigDecimal price) {}
