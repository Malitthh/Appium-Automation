package com.appium.pages;

import com.appium.app.Screen;
import java.util.List;
import org.openqa.selenium.By;

public final class CartPage {

    private static final String NAME = "test-Cart Content";
    static final By SCREEN = Screen.id(NAME);

    // After scrolling, a name can be off the screen while its description is still on it. The first text is then
    // the description, so a name is the text that has another one after it.
    private static final By PRODUCT_NAMES =
            Screen.inside(NAME, "//*[@content-desc='test-Description']/android.widget.TextView[following-sibling::*]");
    private static final By DELETE = Screen.inside(NAME, "//*[@content-desc='test-Delete']");
    private static final By CHECKOUT = Screen.id("test-CHECKOUT");

    private final Screen screen;

    CartPage(Screen screen) {
        this.screen = screen;
        screen.waitFor(SCREEN);
    }

    static String link(String productNumbers) {
        return "swaglabs://cart/" + productNumbers;
    }

    public AppHeader header() {
        return new AppHeader(screen);
    }

    public List<String> productNames() {
        return screen.readAll(PRODUCT_NAMES);
    }

    /** Swipes the only product in the cart to the left and taps the bin behind it. */
    public CartPage swipeAway(String product) {
        By row = rowOf(product);
        screen.swipeLeft(row);
        screen.waitFor(DELETE).click();
        screen.waitUntilGone(row);
        return this;
    }

    /** True when the customer can press Checkout. */
    public boolean canCheckOut() {
        return screen.scrollTo(CHECKOUT).isEnabled();
    }

    public CheckoutDetailsPage checkOut() {
        screen.tap(CHECKOUT);
        return new CheckoutDetailsPage(screen);
    }

    private static By rowOf(String product) {
        return Screen.inside(NAME, "//*[@content-desc='test-Item'][.//*[@text='" + product + "']]");
    }
}
