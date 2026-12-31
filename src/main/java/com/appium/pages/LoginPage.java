package com.appium.pages;

import com.appium.app.Screen;
import org.openqa.selenium.By;

public final class LoginPage {

    private static final By USERNAME = Screen.id("test-Username");
    private static final By PASSWORD = Screen.id("test-Password");
    private static final By LOGIN = Screen.id("test-LOGIN");
    private static final By ERROR =
            Screen.inside("test-Login", "//*[@content-desc='test-Error message']/android.widget.TextView");

    private final Screen screen;

    LoginPage(Screen screen) {
        this.screen = screen;
        screen.waitFor(LOGIN);
    }

    public HomePage login(String username, String password) {
        submit(username, password);
        return new HomePage(screen);
    }

    /** Presses Login and stays here, for a login that must be refused. */
    public LoginPage submit(String username, String password) {
        screen.type(USERNAME, username);
        screen.type(PASSWORD, password);
        screen.tap(LOGIN);
        return this;
    }

    public String error() {
        return screen.waitFor(ERROR).getText();
    }
}
