package com.appium.pages;

import com.appium.app.Screen;
import org.openqa.selenium.By;

/** Checkout, the last step: the shop has the order. */
public final class OrderCompletePage {

    private static final String SCREEN = "test-CHECKOUT: COMPLETE!";
    private static final By TITLE = Screen.inside(SCREEN, "//android.widget.TextView[1]");

    private final Screen screen;

    OrderCompletePage(Screen screen) {
        this.screen = screen;
        screen.waitFor(Screen.id(SCREEN));
    }

    public AppHeader header() {
        return new AppHeader(screen);
    }

    public String title() {
        return screen.waitFor(TITLE).getText();
    }
}
