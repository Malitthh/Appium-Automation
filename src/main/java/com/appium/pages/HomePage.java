package com.appium.pages;

import com.appium.app.Screen;
import com.appium.model.SortOrder;
import java.util.List;
import org.openqa.selenium.By;

/** The list of products, the first screen after the login. */
public final class HomePage {

    private static final String SCREEN = "test-PRODUCTS";
    private static final By LIST = Screen.id(SCREEN);
    private static final By TITLES = Screen.inside(SCREEN, "//*[@content-desc='test-Item title']");
    private static final By SORT = Screen.id("test-Modal Selector Button");
    private static final String ADD = "test-ADD TO CART";
    private static final String REMOVE = "test-REMOVE";

    private final Screen screen;

    HomePage(Screen screen) {
        this.screen = screen;
        screen.waitFor(LIST);
    }

    public AppHeader header() {
        return new AppHeader(screen);
    }

    /** The names from top to bottom, also those that need scrolling. */
    public List<String> productNames() {
        return screen.readAll(TITLES);
    }

    public HomePage sortBy(SortOrder order) {
        By choice = Screen.text(order.label());
        screen.tap(SORT);
        screen.waitFor(choice).click();
        screen.waitUntilGone(choice);
        return this;
    }

    public HomePage add(String product) {
        screen.tap(buttonOf(product, ADD));
        screen.waitFor(buttonOf(product, REMOVE));
        return this;
    }

    public ProductPage open(String product) {
        screen.tap(titleOf(product));
        return new ProductPage(screen);
    }

    private static By titleOf(String product) {
        return Screen.inside(SCREEN, "//*[@content-desc='test-Item title'][@text='" + product + "']");
    }

    private static By buttonOf(String product, String button) {
        return Screen.inside(
                SCREEN,
                "//*[@content-desc='test-Item'][.//*[@content-desc='test-Item title'][@text='" + product
                        + "']]//*[@content-desc='" + button + "']");
    }
}
