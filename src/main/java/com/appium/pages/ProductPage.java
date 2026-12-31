package com.appium.pages;

import com.appium.app.Screen;
import com.appium.model.Money;
import java.math.BigDecimal;
import org.openqa.selenium.By;

/** One product with its picture, description and price. */
public final class ProductPage {

    private static final String SCREEN = "test-Inventory item page";
    private static final By BACK = Screen.id("test-BACK TO PRODUCTS");
    private static final By NAME =
            Screen.inside(SCREEN, "//*[@content-desc='test-Description']/android.widget.TextView[1]");
    private static final By PRICE = Screen.inside(SCREEN, "//*[@content-desc='test-Price']");

    private final Screen screen;

    ProductPage(Screen screen) {
        this.screen = screen;
        screen.waitFor(BACK);
    }

    public String name() {
        return screen.textOf(NAME);
    }

    public BigDecimal price() {
        return Money.parse(screen.textOf(PRICE));
    }
}
