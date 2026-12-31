package com.appium.pages;

import com.appium.app.Screen;
import com.appium.model.Money;
import com.appium.model.OrderTotals;
import java.math.BigDecimal;
import org.openqa.selenium.By;

/** Checkout, step 2: what the customer is about to pay. */
public final class CheckoutOverviewPage {

    private static final String SCREEN = "test-CHECKOUT: OVERVIEW";
    private static final By FINISH = Screen.id("test-FINISH");

    private final Screen screen;

    CheckoutOverviewPage(Screen screen) {
        this.screen = screen;
        screen.waitFor(Screen.id(SCREEN));
    }

    static String link(String productNumbers) {
        return "swaglabs://checkout-overview/" + productNumbers;
    }

    public OrderTotals totals() {
        return new OrderTotals(amount("Item total: "), amount("Tax: "), amount("Total: "));
    }

    public OrderCompletePage finish() {
        screen.tap(FINISH);
        return new OrderCompletePage(screen);
    }

    private BigDecimal amount(String label) {
        By line = Screen.inside(SCREEN, "//android.widget.TextView[starts-with(@text,'" + label + "')]");
        return Money.parse(screen.textOf(line));
    }
}
