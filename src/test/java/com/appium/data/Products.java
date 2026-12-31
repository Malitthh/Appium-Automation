package com.appium.data;

import com.appium.model.Product;
import java.math.BigDecimal;
import java.util.List;

/** The products of the app with the price a customer must pay for each. */
public final class Products {

    public static final Product BACKPACK = product(0, "Sauce Labs Backpack", "29.99");
    public static final Product BIKE_LIGHT = product(1, "Sauce Labs Bike Light", "9.99");
    public static final Product BOLT_T_SHIRT = product(2, "Sauce Labs Bolt T-Shirt", "15.99");
    public static final Product FLEECE_JACKET = product(3, "Sauce Labs Fleece Jacket", "49.99");
    public static final Product ONESIE = product(4, "Sauce Labs Onesie", "7.99");
    public static final Product RED_T_SHIRT = product(5, "Test.allTheThings() T-Shirt (Red)", "15.99");

    public static final List<Product> ALL =
            List.of(BACKPACK, BIKE_LIGHT, BOLT_T_SHIRT, FLEECE_JACKET, ONESIE, RED_T_SHIRT);

    private Products() {}

    public static Product named(String name) {
        return ALL.stream()
                .filter(product -> product.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("The app shows a product that we don't sell: " + name));
    }

    private static Product product(int number, String name, String price) {
        return new Product(number, name, new BigDecimal(price));
    }
}
