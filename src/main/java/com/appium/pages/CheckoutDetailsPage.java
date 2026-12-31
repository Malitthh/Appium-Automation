package com.appium.pages;

import com.appium.app.Screen;
import com.appium.model.Customer;
import org.openqa.selenium.By;

/** Checkout, step 1: who the order is for. */
public final class CheckoutDetailsPage {

    private static final By FIRST_NAME = Screen.id("test-First Name");
    private static final By LAST_NAME = Screen.id("test-Last Name");
    private static final By POSTAL_CODE = Screen.id("test-Zip/Postal Code");
    private static final By CONTINUE = Screen.id("test-CONTINUE");
    private static final By ERROR = Screen.inside(
            "test-Checkout: Your Info", "//*[@content-desc='test-Error message']/android.widget.TextView");

    private final Screen screen;

    CheckoutDetailsPage(Screen screen) {
        this.screen = screen;
        screen.waitFor(FIRST_NAME);
    }

    public CheckoutOverviewPage continueAs(Customer customer) {
        submit(customer);
        return new CheckoutOverviewPage(screen);
    }

    /** Presses Continue and stays here, for details that must be refused. */
    public CheckoutDetailsPage submit(Customer customer) {
        screen.type(FIRST_NAME, customer.firstName());
        screen.type(LAST_NAME, customer.lastName());
        screen.type(POSTAL_CODE, customer.postalCode());
        screen.tap(CONTINUE);
        return this;
    }

    public String error() {
        return screen.waitFor(ERROR).getText();
    }
}
