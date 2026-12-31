package com.appium.pages;

import com.appium.app.AppSession;
import com.appium.app.Screen;
import com.appium.config.Config;
import com.appium.model.Product;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** The app as a whole: open it, log in, or jump into it with a link. Every test starts here. */
public final class SwagLabsApp {

    private final AndroidDriver driver;
    private final Config config;
    private final Screen screen;

    public SwagLabsApp(AndroidDriver driver, Config config) {
        this.driver = driver;
        this.config = config;
        this.screen = new Screen(driver, config.timeout());
    }

    /** Starts the app as if it was just installed: nobody is logged in and the cart is empty. */
    public LoginPage openFresh() {
        driver.executeScript("mobile: clearApp", Map.of("appId", AppSession.PACKAGE));
        driver.activateApp(AppSession.PACKAGE);
        return new LoginPage(screen);
    }

    public HomePage enter() {
        return enterAs(config.username());
    }

    public HomePage enterAs(String username) {
        return openFresh().login(username, config.password());
    }

    /** Opens the cart with these products already in it, by a link such as a shop sends in a mail. */
    public CartPage openCartWith(List<Product> products) {
        follow(CartPage.link(numbersOf(products)));
        return new CartPage(screen);
    }

    public CheckoutOverviewPage openOverviewWith(List<Product> products) {
        follow(CheckoutOverviewPage.link(numbersOf(products)));
        return new CheckoutOverviewPage(screen);
    }

    /** Follows a link to a filled cart, and tells whether the cart opens. */
    public boolean cartOpensByLink(List<Product> products) {
        follow(CartPage.link(numbersOf(products)));
        return screen.appears(CartPage.SCREEN);
    }

    /** Puts the app away and brings it back, as when a customer answers a message. */
    public void sendToBackground(Duration time) {
        driver.runAppInBackground(time);
    }

    private void follow(String link) {
        driver.executeScript("mobile: deepLink", Map.of("url", link, "package", AppSession.PACKAGE));
    }

    private static String numbersOf(List<Product> products) {
        return products.stream()
                .map(product -> String.valueOf(product.number()))
                .collect(Collectors.joining(","));
    }
}
