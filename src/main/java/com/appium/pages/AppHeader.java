package com.appium.pages;

import com.appium.app.Screen;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** The bar on top of every screen behind the login: the menu and the cart icon. */
public final class AppHeader {

    private static final By MENU = Screen.id("test-Menu");
    private static final By LOGOUT = Screen.id("test-LOGOUT");
    private static final By CART = Screen.id("test-Cart");
    private static final By CART_COUNT = Screen.inside("test-Cart", "//android.widget.TextView");

    private final Screen screen;

    AppHeader(Screen screen) {
        this.screen = screen;
        screen.waitFor(CART);
    }

    /** The number on the cart icon. The app shows no number for an empty cart, so that counts as 0. */
    public int cartCount() {
        List<WebElement> count = screen.all(CART_COUNT);
        return count.isEmpty() ? 0 : Integer.parseInt(count.get(0).getText());
    }

    public CartPage openCart() {
        screen.tap(CART);
        return new CartPage(screen);
    }

    public LoginPage logout() {
        screen.tap(MENU);
        screen.waitFor(LOGOUT).click();
        return new LoginPage(screen);
    }
}
